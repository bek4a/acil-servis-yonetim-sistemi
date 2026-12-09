package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Durum;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.yonetim.IstatistikHesaplayici;
import com.acilservis.yonetim.SureIstatistigi;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : IstatistikDenetleyici.java
 * GÖREVİ : "İstatistik" ekranının denetleyicisidir (her rol görür). Seçilen zaman aralığı için
 *          (son 8 saat, son 24 saat, bugün) çekirdekten bir IstatistikHesaplayici ister ve şunları
 *          gösterir: gelen başvuru sayısı (112 ambulans / ayaktan), hatalı kayıt sayısı, Kırmızı 2
 *          hastaların 10 dakika içinde muayeneye alınma oranı, gözlem yatağı doluluğu, saatlere
 *          göre gelişler (24 çubuk), triyaj düzeyine göre sayılar ve gelişten triyaja / muayeneye
 *          kadar geçen sürelerin medyanı ve ortalaması, sonuca göre sayılar.
 * KAVRAM : Değişmez sonuç nesnesi -> IstatistikHesaplayici oluştuğu andaki sayıları verir;
 *          yenilemek için çekirdekten YENİ bir nesne istenir             Slide01 s.57-59
 * KAVRAM : Dizi -> saatlikGelisler 24, duzeyeGoreSayilar 6, sonucaGoreSayilar 10 elemanlı
 *          int dizisidir; ekran onları for döngüsüyle dolaşır          NYP_Hafta3.1 s.6
 * KAVRAM : Number'dan türeyen sınıf -> Oran (yüzde, pay/payda)          Slide04 s.11
 * KAVRAM : null denetimi -> kirmizi2HedefOrani() değerlendirilecek hasta yoksa null döner  Slide01 s.28-31
 * KAVRAM : GregorianCalendar ile günün başlangıcı                      Slide04 s.12-16
 * KAVRAM : Çoklu catch                                                  Slide03 s.18-19
 * KAVRAM : Olay kaynağı ve instanceof -> aralık düğmesine yeniden basılınca seçili kalsın diye
 *          basılan düğme olay.getSource() ile bulunur                    Slide05 s.25, Slide02 s.37
 * SLAYT DIŞI: ToggleButton ve ToggleGroup (aralık seçimi; nedeni istatistik.fxml'de), GridPane,
 *          Region ve Pos (çubuklar ve tablolar kodda kurulur), initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : istatistik.fxml (görünüm), AcilServisYonetimi (sonSaatlerinIstatistigi, istatistik),
 *          yonetim.IstatistikHesaplayici ve SureIstatistigi (sayılar), Bicim (düzey adları, renkler).
 * NEDEN  : Çubuklar BarChart yerine düz Region'larla çizilir: her çubuğun yüksekliği
 *          "sayı / en büyük sayı * en yüksek çubuk" diye tek satırda hesaplanır ve öğrenci bunu
 *          bir for döngüsüyle anlatabilir; renkleri de stil.css'teki paletten gelir (BarChart'ın
 *          kendi renklerini ve eksenlerini ayrıca düzeltmek gerekirdi).
 * NEDEN  : Kırmızı 2 oranının etiketi ekranda tam olarak "Tebliğ Ek-4: 10 dakika içinde; gelişten
 *          ölçmek proje yorumu" yazar: süre hedefi Tebliğ'den, sürenin gelişten başlatılması
 *          projenin yorumudur (bkz. Triyaj.hedefDakika).
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI: (boş) son 24 saat, son-8-saat, bugun. Boş görünüm için veri durumu
 *   bos-veri kullanılır (-Dekran.durum=bos-veri).
 */
public class IstatistikDenetleyici extends EkranDenetleyici {

    /** En yüksek çubuğun boyu (piksel); öbürleri buna oranla çizilir. */
    private static final double EN_YUKSEK_CUBUK = 40;

    /** Tablolarda süresi bilinen başvuru olmayan hücrede yazan işaret. */
    private static final String VERI_YOK = "—";

    @FXML
    private ToggleButton son8Saat;

    @FXML
    private ToggleButton son24Saat;

    @FXML
    private ToggleButton bugun;

    @FXML
    private Label aralikMetni;

    @FXML
    private Label gelisSayisi;

    @FXML
    private Label gelisAyrintisi;

    @FXML
    private Label hataliSayisi;

    @FXML
    private Label k2Orani;

    @FXML
    private Label k2Ayrintisi;

    @FXML
    private Label doluluk;

    @FXML
    private HBox saatCubuklari;

    @FXML
    private Label bosGelisMesaji;

    @FXML
    private GridPane duzeyTablosu;

    @FXML
    private GridPane sonucTablosu;

    /** FXML yüklendikten sonra JavaFX tarafından çağrılır: varsayılan aralık (son 24 saat) gösterilir. */
    @FXML
    public void initialize() {
        son24Saat.setSelected(true);
        yenile();
    }

    /**
     * AKIŞ: aralık düğmelerinden birine (Son 8 saat, Son 24 saat, Bugün) ya da "Yenile"ye basılınca
     *   1) basılan düğme olay.getSource() ile bulunur (Slide05 s.25); zaten seçili bir aralık
     *      düğmesine yeniden basıldıysa ToggleGroup seçimi kaldırmıştır: düğme yeniden seçilir
     *      (bir aralık her zaman seçilidir; yoksa ekran sessizce "Son 24 saat"e geçerdi),
     *   2) yenile() çekirdekten seçilen aralık için YENİ bir IstatistikHesaplayici ister ve bütün
     *      kartları yeniden doldurur.
     * FXML'deki üç ToggleButton'ın ve "Yenile" düğmesinin onAction="#onAralikClick" özelliği bu
     * metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği düğme olayı; getSource() basılan düğmedir
     */
    @FXML
    protected void onAralikClick(ActionEvent olay) {
        // instanceof: kaynak bir aralık düğmesiyse dönüşüm güvenlidir ("Yenile" sıradan Button'dır).
        if (olay.getSource() instanceof ToggleButton) {
            ((ToggleButton) olay.getSource()).setSelected(true);
        }
        yenile();
    }

    /**
     * Seçilen aralığın istatistiğini çekirdekten alıp ekrana yazar. Veri değişince ana pencere de
     * bunu çağırır (yeni başvuru, triyaj ...).
     * AKIŞ:
     *   1) hesaplayiciAl seçili düğmeye göre AcilServisYonetimi.sonSaatlerinIstatistigi ya da
     *      istatistik(günün başı, şimdi) çağırır,
     *   2) özet kartları, çubuklar, düzey (sayı ve süreler) ve sonuç tabloları doldurulur.
     */
    @Override
    public void yenile() {
        try {
            IstatistikHesaplayici hesap = hesaplayiciAl();
            aralikMetni.setText(Bicim.tarihSaatMetni(hesap.getBaslangic()) + " – "
                    + Bicim.tarihSaatMetni(new Date()) + " arasında gelenler");
            ozetKartlariniYaz(hesap);
            cubuklariCiz(hesap.saatlikGelisler(), hesap.getGelisSayisi());
            duzeyTablosunuYaz(hesap);
            sonuclariYaz(hesap.sonucaGoreSayilar());
            mesajTemizle();
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * @return F1 penceresinde gösterilecek metin
     */
    @Override
    public String yardimMetni() {
        return "İstatistik, seçilen aralıkta GELEN başvuruların sayılarını gösterir. Aralığı üstteki düğmelerle "
                + "seçin (son 8 saat, son 24 saat, bugün); sayılar her veri değişikliğinde ve F5'te yeniden hesaplanır."
                + "\n\nHatalı kayıt olarak kapatılan başvurular gelişlere sayılmaz, ayrı gösterilir. Süreler gelişten "
                + "ölçülür (dakika; medyan ve ortalama). Kırmızı 2 oranı, Tebliğ Ek-4'teki \"10 dakika içinde\" hedefine "
                + "uyanların payıdır; sürenin gelişten ölçülmesi proje yorumudur. Hâlâ 10 dakikanın içinde bekleyen "
                + "Kırmızı 2 hasta henüz sayılmaz. Gözlem yatakları şu anki doluluktur.";
    }

    /** Rapor görüntüsü için varsayılan durum: son 24 saat. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        son24Saat.setSelected(true);
        yenile();
    }

    /**
     * @param durum "son-8-saat", "bugun" ya da boş (son 24 saat)
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("son-8-saat")) {
            son8Saat.setSelected(true);
            yenile();
        }
        else if (durum.equals("bugun")) {
            bugun.setSelected(true);
            yenile();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== hesap ve kartlar

    /**
     * Seçili aralık düğmesine göre çekirdekten yeni bir hesaplayıcı ister. Seçili düğme yoksa
     * (seçili düğmeye yeniden basılınca seçim kalkar) "Son 24 saat" yeniden seçilir.
     *
     * @return yeni hesaplayıcı
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  aralık geçersizse (beklenmez)
     */
    private IstatistikHesaplayici hesaplayiciAl() throws YetkisizIslemHatasi, GecersizVeriHatasi {
        if (son8Saat.isSelected()) {
            return getYonetim().sonSaatlerinIstatistigi(8);
        }
        if (bugun.isSelected()) {
            GregorianCalendar takvim = new GregorianCalendar();
            takvim.set(Calendar.HOUR_OF_DAY, 0);
            takvim.set(Calendar.MINUTE, 0);
            takvim.set(Calendar.SECOND, 0);
            takvim.set(Calendar.MILLISECOND, 0);
            // Bitiş bir dakika sonrası: tam bu anda gelen başvuru da aralığa girsin.
            return getYonetim().istatistik(takvim.getTime(), new Date(new Date().getTime() + 60000L));
        }
        son24Saat.setSelected(true);
        return getYonetim().sonSaatlerinIstatistigi(24);
    }

    /**
     * Üstteki dört kartı doldurur: gelenler, hatalı kayıt, Kırmızı 2 oranı, yatak doluluğu.
     *
     * @param hesap hesaplayıcı
     */
    private void ozetKartlariniYaz(IstatistikHesaplayici hesap) {
        gelisSayisi.setText(String.valueOf(hesap.getGelisSayisi()));
        gelisAyrintisi.setText("112 ambulans " + hesap.ambulansSayisi() + " · ayaktan " + hesap.ayaktanSayisi());
        hataliSayisi.setText(String.valueOf(hesap.getHataliKayitSayisi()));
        Oran oran = hesap.kirmizi2HedefOrani();
        // null: muayeneye alınmış ya da 10 dakikayı aşmış Kırmızı 2 hasta yok; oran hesaplanamaz.
        if (oran == null) {
            k2Orani.setText(VERI_YOK);
            k2Ayrintisi.setText("Değerlendirilecek Kırmızı 2 hasta yok");
        }
        else {
            k2Orani.setText("%" + oran.yuzde());
            k2Ayrintisi.setText(oran.getPay() + " / " + oran.getPayda() + " hasta 10 dakika içinde muayenede");
        }
        doluluk.setText(hesap.yatakDolulugu().toString());
    }

    /**
     * Saatlere göre gelişleri 24 çubukla çizer. Her çubuğun üstünde sayısı, altında saati yazar.
     * Aralıkta hiç geliş yoksa çubuklar yerine ne yapılacağını söyleyen cümle gösterilir.
     *
     * @param sayilar 24 elemanlı dizi: [s] = s:00-s:59 arasında gelenler
     * @param toplam  aralıktaki geliş sayısı
     */
    private void cubuklariCiz(int[] sayilar, int toplam) {
        gosterGizle(saatCubuklari, toplam > 0);
        gosterGizle(bosGelisMesaji, toplam == 0);
        saatCubuklari.getChildren().clear();
        int enBuyuk = 1;
        for (int i = 0; i < sayilar.length; i++) {
            enBuyuk = Math.max(enBuyuk, sayilar[i]);
        }
        for (int saat = 0; saat < sayilar.length; saat++) {
            // Sıfır olan saatin sayısı yazılmaz (yalnızca ince çizgi): 24 tane "0" okumayı zorlaştırırdı.
            Label sayi = new Label("");
            if (sayilar[saat] > 0) {
                sayi.setText(String.valueOf(sayilar[saat]));
            }
            sayi.getStyleClass().addAll("sayi", "cubuk-sayisi");
            Region cubuk = new Region();
            cubuk.getStyleClass().add("istatistik-cubugu");
            // Sıfır olan saatte de ince bir çizgi kalır: "veri yok" değil "0" olduğu görülsün.
            double boy = Math.max(2, sayilar[saat] * EN_YUKSEK_CUBUK / enBuyuk);
            cubuk.setMinHeight(boy);
            cubuk.setPrefHeight(boy);
            cubuk.setMaxHeight(boy);
            Label saatEtiketi = new Label(Bicim.ikiHane(saat));
            saatEtiketi.getStyleClass().addAll("sayi", "cubuk-saati");
            VBox sutun = new VBox(4, sayi, cubuk, saatEtiketi);
            sutun.setAlignment(Pos.BOTTOM_CENTER);
            HBox.setHgrow(sutun, Priority.ALWAYS);
            saatCubuklari.getChildren().add(sutun);
        }
    }

    // ================================================================== tablolar

    /**
     * Sonuca (şimdiki duruma) göre sayıları iki yana yazar: solda hâlâ açık durumlar, sağda
     * kapanışlar (Durum.kapaliMi). Hatalı kayıt, gelişlere sayılmadığı söylenerek yazılır.
     *
     * @param sayilar [durum] = o durumdaki başvuru sayısı; [HATALI_KAYIT] hatalı kayıt sayısı
     */
    private void sonuclariYaz(int[] sayilar) {
        sonucTablosu.getChildren().clear();
        Label acikBaslik = new Label("Hâlâ açık");
        Label kapaliBaslik = new Label("Kapandı");
        acikBaslik.getStyleClass().add("tablo-baslik");
        kapaliBaslik.getStyleClass().add("tablo-baslik");
        sonucTablosu.add(acikBaslik, 0, 0);
        sonucTablosu.add(kapaliBaslik, 2, 0);
        int acikSatir = 1;
        int kapaliSatir = 1;
        for (int durum = 0; durum < sayilar.length; durum++) {
            Label ad = sarmaliEtiket(Durum.adiniVer(durum));
            ad.getStyleClass().add("kucuk-yazi");
            if (durum == Durum.HATALI_KAYIT) {
                ad.setText("Hatalı kayıt (sayılmaz)");
            }
            Label sayi = sayiEtiketi(sayilar[durum]);
            if (Durum.kapaliMi(durum)) {
                sonucTablosu.add(ad, 2, kapaliSatir);
                sonucTablosu.add(sayi, 3, kapaliSatir);
                kapaliSatir++;
            }
            else {
                sonucTablosu.add(ad, 0, acikSatir);
                sonucTablosu.add(sayi, 1, acikSatir);
                acikSatir++;
            }
        }
    }

    /**
     * Triyaj düzeyi tablosunu yazar. Her satırda: renkli düzey etiketi (adıyla), o düzeyde gelen
     * başvuru sayısı, gelişten triyaja ve gelişten muayeneye kadar geçen sürenin medyanı ve
     * ortalaması. En acil düzey üstte; en altta bütün gelenler (triyaj bekleyenler dahil).
     *
     * @param hesap hesaplayıcı
     */
    private void duzeyTablosunuYaz(IstatistikHesaplayici hesap) {
        duzeyTablosu.getChildren().clear();
        String[] basliklar = {"Düzey", "Sayı", "Triyaja kadar (dk)", "Muayeneye kadar (dk)"};
        for (int i = 0; i < basliklar.length; i++) {
            Label baslik = sarmaliEtiket(basliklar[i]);
            baslik.getStyleClass().add("tablo-baslik");
            // Başlığın alt çizgisi sütunun tamamı boyunca uzasın; sayı sütunlarında yazı sağa dayalı.
            baslik.setMaxWidth(Double.MAX_VALUE);
            if (i > 0) {
                baslik.setAlignment(Pos.CENTER_RIGHT);
            }
            duzeyTablosu.add(baslik, i, 0);
        }
        int[] sayilar = hesap.duzeyeGoreSayilar();
        int satir = 1;
        for (int kod = Triyaj.KIRMIZI_1; kod <= Triyaj.YESIL; kod++) {
            duzeySatiriEkle(satir, duzeyEtiketi(kod), sayilar[kod], hesap.triyajaKadarSure(kod),
                    hesap.muayeneyeKadarSure(kod));
            satir++;
        }
        // Triyaj bekleyenlerin ([0]) süresi henüz yoktur; sayıları "Sonuca göre" tablosunda yazar.
        Label tumu = new Label("Bütün gelenler");
        tumu.getStyleClass().add("alan-adi");
        duzeySatiriEkle(satir, tumu, hesap.getGelisSayisi(), hesap.triyajaKadarSure(IstatistikHesaplayici.TUM_DUZEYLER),
                hesap.muayeneyeKadarSure(IstatistikHesaplayici.TUM_DUZEYLER));
    }

    /**
     * Düzey tablosuna bir satır ekler.
     *
     * @param satir     satır numarası
     * @param ad        satırın ilk hücresi (düzey etiketi)
     * @param sayi      o düzeyde gelen başvuru sayısı
     * @param triyaja   gelişten triyaja kadar süreler
     * @param muayeneye gelişten muayeneye kadar süreler
     */
    private void duzeySatiriEkle(int satir, Label ad, int sayi, SureIstatistigi triyaja, SureIstatistigi muayeneye) {
        duzeyTablosu.add(ad, 0, satir);
        duzeyTablosu.add(sayiEtiketi(sayi), 1, satir);
        duzeyTablosu.add(sureEtiketi(triyaja), 2, satir);
        duzeyTablosu.add(sureEtiketi(muayeneye), 3, satir);
    }

    /**
     * @param istatistik süre istatistiği
     * @return "12 / 15" (medyan / ortalama, dakika) yazan etiket; süre yoksa "—"
     */
    private static Label sureEtiketi(SureIstatistigi istatistik) {
        String metin = VERI_YOK;
        if (istatistik.veriVarMi()) {
            // Tablo dar olduğu için yalnızca dakika sayısı yazılır; birim sütun başlığındadır.
            metin = Math.round(istatistik.getMedyan()) + " / " + Math.round(istatistik.getOrtalama());
        }
        Label etiket = new Label(metin);
        etiket.getStyleClass().add("sayi");
        return etiket;
    }

    /**
     * @param metin etiketin metni
     * @return dar alanda kesilmek yerine satıra kırılan etiket (yazı büyütülünce tablolar daralır)
     */
    private static Label sarmaliEtiket(String metin) {
        Label etiket = new Label(metin);
        etiket.setWrapText(true);
        etiket.setMinHeight(Label.USE_PREF_SIZE);
        return etiket;
    }

    /**
     * @param sayi yazılacak sayı
     * @return sayıyı eş genişlikli yazı tipiyle yazan etiket
     */
    private static Label sayiEtiketi(int sayi) {
        Label etiket = new Label(String.valueOf(sayi));
        etiket.getStyleClass().add("sayi");
        return etiket;
    }

    /**
     * @param kod triyaj kodu
     * @return düzeyin rengini ve kısa adını taşıyan etiket (renk hiçbir zaman adsız değil)
     */
    private static Label duzeyEtiketi(int kod) {
        Label etiket = new Label(Bicim.kisaDuzeyAdi(kod));
        etiket.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(kod));
        return etiket;
    }
}
