package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.IstatistikHesaplayici;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : OzetDenetleyici.java
 * GÖREVİ : "Özet" ekranının denetleyicisidir; oturum açılınca ilk görünen ekrandır. Bütün sayıları
 *          her seferinde AcilServisYonetimi'nin şu anki listelerinden alır:
 *            bekleyenSayilari          triyaj bekleyenler ve beş düzeyin sayaçları
 *            hedefiAsanBekleyenler     "SÜRE HEDEFİ AŞILDI" kartı (Tebliğ Ek-4 hedefi)
 *            uzunBekleyenler           "UZUN BEKLEME" kartı (yerel ayar / proje varsayımı eşiği)
 *            muayeneSirasi             muayene sırasının ilk beş hastası
 *            triyajSirasi              triyaj bekleyenlerin ayrı satırı
 *            yatakDolulugu, ortalamaBeklemeDakikasi
 *            sonSaatlerinIstatistigi   son 24 saatte gelen ve kapanan başvurular (yeni kapanışlar dahil)
 *          Kartlardaki bağlantılar Bekleme listesini ilgili görünümle açar. Ekran veri değişince
 *          (yenile) ve her 30 saniyede kendiliğinden yenilenir.
 * KAVRAM : Nesne dizisi -> beş sayı etiketi bir Label dizisinde tutulur; dizinin indisi triyaj
 *          koduyla eşleşir, tek bir for döngüsü beşini birden doldurur  Slide01 s.70-73
 * KAVRAM : ArrayList üzerinde klasik for döngüsü                          Slide01 s.81-88
 * KAVRAM : Kalıtım ve soyut metodu yazma (EkranDenetleyici)              Slide02 s.3, Slide04 s.4-10
 * KAVRAM : toString -> Oran nesnesi "7/12 (%58)" biçiminde yazılır       Slide02 s.27-28
 * KAVRAM : instanceof ve tür dönüşümü -> açılan ekranın denetleyicisi BeklemeDenetleyici mi  Slide02 s.34-36, s.37
 * KAVRAM : Anonim iç sınıf dinleyici -> zamanlayıcı                      Slide05 s.23-24
 * SLAYT DIŞI: GridPane, HBox ve ProgressBar (nedeni ozet.fxml'de); Pos, Priority ve Control.USE_PREF_SIZE
 *          (kart satırında adın genişleyip sürenin kesilmemesi için); Tooltip (satırın üstüne
 *          gelince Tebliğ hedefinin tam cümlesi; kart 1280x800'e sığsın diye satırda kısa yazılır). Tablo satırları kodda eklenir
 *          çünkü sayıları her yenilemede değişir. initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : ozet.fxml (görünüm), AcilServisYonetimi, IstatistikHesaplayici (son 24 saat), Bicim ve
 *          TakipMetinleri (metinler), OtomatikYenileme (zamanlayıcı), BeklemeDenetleyici (bağlantılar).
 * NEDEN  : Ekran kendi sayacını tutmaz; her yenilemede çekirdeğe sorar. Böylece başka ekranda
 *          yapılan bir kapanış (ör. "muayene olmadan ayrıldı") buraya da hemen yansır.
 */
public class OzetDenetleyici extends EkranDenetleyici {

    /** Muayene sırası tablosunda gösterilecek en çok hasta sayısı. */
    private static final int TABLODAKI_HASTA_SAYISI = 5;

    /** Uyarı kartlarında adı yazılacak en çok hasta sayısı. */
    private static final int KARTTAKI_HASTA_SAYISI = 3;

    /** Son kaç saatin gelen ve kapanan sayıları gösterilir. */
    private static final int SON_SAAT = 24;

    /** "Son 24 saat" kartındaki kapanış türleri ve adları (aynı sırada). */
    private static final int[] KAPANISLAR = {Durum.TABURCU, Durum.SEVK, Durum.YATIS, Durum.AYRILDI,
            Durum.TEDAVI_RET, Durum.HATALI_KAYIT};
    private static final String[] KAPANIS_ADLARI = {"Taburcu", "Sevk", "Yatış", "Ayrıldı", "Tedavi reddi",
            "Hatalı kayıt"};

    @FXML
    private Label sonYenileme;

    @FXML
    private Label triyajBekleyenSayisi;

    @FXML
    private Label kirmizi1Sayisi;

    @FXML
    private Label kirmizi2Sayisi;

    @FXML
    private Label sari1Sayisi;

    @FXML
    private Label sari2Sayisi;

    @FXML
    private Label yesilSayisi;

    @FXML
    private Label hedefSayisi;

    @FXML
    private VBox hedefSatirlari;

    @FXML
    private Label hedefNotu;

    @FXML
    private Label uzunSayisi;

    @FXML
    private VBox uzunSatirlari;

    @FXML
    private Label esikNotu;

    @FXML
    private Label siraAciklamasi;

    @FXML
    private GridPane siraTablosu;

    @FXML
    private Label bosSira;

    @FXML
    private Label triyajSirasiBilgisi;

    @FXML
    private Label yatakDolulugu;

    @FXML
    private ProgressBar yatakCubugu;

    @FXML
    private Label bosYatak;

    @FXML
    private Label ortalamaBekleme;

    @FXML
    private Label ortalamaNotu;

    @FXML
    private Label gelenSayisi;

    @FXML
    private GridPane kapanisTablosu;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: ekran ilk kez doldurulur ve her 30
     * saniyede bir yeniden dolduran zamanlayıcı başlar.
     */
    @FXML
    public void initialize() {
        OtomatikYenileme.baslat(sonYenileme, new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: zamanlayıcı her çalıştığında ozetiDoldur bütün sayıları yeniden ister;
             * bekleme süreleri ve aşılan hedefler "şimdi"ye göre yeniden hesaplanır.
             *
             * @param olay zamanlayıcının olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                ozetiDoldur();
            }
        });
        ozetiDoldur();
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca ozetiDoldur bütün sayıları AcilServisYonetimi'nden
     * yeniden ister; kartlar ve tablo yeni değerlerle yazılır, son yenileme saati güncellenir.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        ozetiDoldur();
    }

    /**
     * AKIŞ: "SÜRE HEDEFİ AŞILDI" kartındaki bağlantıya basılınca ana pencere Bekleme listesini
     * açar ve "Süre hedefi aşıldı" görünümü seçilir (beklemeListesiniAc).
     * FXML'deki onAction="#onHedefListesiClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onHedefListesiClick() {
        beklemeListesiniAc(BeklemeDenetleyici.GORUNUM_HEDEF);
    }

    /**
     * AKIŞ: "UZUN BEKLEME" kartındaki bağlantıya basılınca Bekleme listesi "Uzun bekleyenler"
     * görünümüyle açılır.
     * FXML'deki onAction="#onUzunListesiClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onUzunListesiClick() {
        beklemeListesiniAc(BeklemeDenetleyici.GORUNUM_UZUN);
    }

    /**
     * AKIŞ: muayene sırası kartındaki "Tamamı" bağlantısına basılınca Bekleme listesi "Muayene
     * sırası" görünümüyle açılır.
     * FXML'deki onAction="#onMuayeneSirasiClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onMuayeneSirasiClick() {
        beklemeListesiniAc(BeklemeDenetleyici.GORUNUM_MUAYENE);
    }

    /**
     * AKIŞ: "Triyaj sırası" bağlantısına basılınca Bekleme listesi "Triyaj sırası" görünümüyle açılır.
     * FXML'deki onAction="#onTriyajSirasiClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTriyajSirasiClick() {
        beklemeListesiniAc(BeklemeDenetleyici.GORUNUM_TRIYAJ);
    }

    /** Veri değişince (ana pencerenin dinleyicisi çağırır) ya da F5'te sayılar yeniden doldurulur. */
    @Override
    public void yenile() {
        ozetiDoldur();
    }

    /**
     * @return F1 yardım penceresinde görünen metin
     */
    @Override
    public String yardimMetni() {
        return "Özet acil servisin şu anki durumunu gösterir; sayılar her açılışta, her işlemden sonra ve 30 "
                + "saniyede bir çekirdekten yeniden alınır.\n\n"
                + "SÜRE HEDEFİ AŞILDI kartı, Tebliğ Ek-4'teki hedefi (Kırmızı 1 hiç bekletilmeden, Kırmızı 2 10 "
                + "dakika içinde) aşmış bekleyenleri gösterir; süre gelişten ölçülür (proje yorumu). UZUN BEKLEME "
                + "kartındaki eşik bir yerel ayardır (proje varsayımı; Tebliğ'de yoktur). Kartlardaki \"Bekleme listesinde "
                + "göster\" bağlantısı Bekleme listesini o görünümle açar.\n\n"
                + "Muayene sırası tablosu doktorun çağıracağı ilk beş hastadır; triyaj bekleyenler düzey almadan bu "
                + "sıraya girmez, onlar tablonun altında ayrıca sayılır. \"Son 24 saat\" kartı gelen başvuruları ve "
                + "kapanışları gösterir; hatalı kayıtlar gelenlere sayılmaz.";
    }

    /** Rapor görüntüsü için ek bir şey gerekmez: ekran açılışta zaten dolu gelir. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        ozetiDoldur();
    }

    // ================================================================== yardımcı metotlar

    /**
     * Kartları ve tabloyu doldurur. Sayılar her seferinde çekirdekten yeniden alınır.
     * AKIŞ: sayaçlar -> uyarı kartları -> muayene sırası ve triyaj satırı -> yatak ve bekleme ->
     * son 24 saat; en sonda son yenileme saati yazılır.
     */
    private void ozetiDoldur() {
        AcilServisYonetimi yonetim = getYonetim();
        try {
            sayaclariYaz(yonetim.bekleyenSayilari());
            uyariKartlariniYaz(yonetim);
            tabloyuDoldur(yonetim.muayeneSirasi());
            triyajSatiriniYaz(yonetim.triyajSirasi());
            yatakVeBeklemeyiYaz(yonetim);
            kapanislariYaz(yonetim.sonSaatlerinIstatistigi(SON_SAAT));
            sonYenileme.setText(Bicim.saatMetni(new Date()));
            mesajTemizle();
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage());
        }
        catch (GecersizVeriHatasi ex) {
            // Saat sayısı çekirdeğin sınırları içinde sabittir; bu hata beklenmez.
            hataGoster(ex.getMessage());
        }
    }

    /**
     * Altı sayacı yazar.
     *
     * @param sayilar bekleyenSayilari sonucu: indis triyaj kodudur; [0] triyaj bekleyenler
     */
    private void sayaclariYaz(int[] sayilar) {
        triyajBekleyenSayisi.setText(String.valueOf(sayilar[Triyaj.YAPILMADI]));
        // Dizinin 0. elemanı boş bırakılır ki indis triyaj koduyla aynı olsun.
        Label[] duzeyEtiketleri = {null, kirmizi1Sayisi, kirmizi2Sayisi, sari1Sayisi, sari2Sayisi, yesilSayisi};
        for (int kod = Triyaj.KIRMIZI_1; kod <= Triyaj.YESIL; kod++) {
            duzeyEtiketleri[kod].setText(String.valueOf(sayilar[kod]));
        }
    }

    /**
     * İki uyarı kartını yazar: sayı, ilk birkaç hasta ve açıklama (Tebliğ hedefi ya da yerel ayar).
     *
     * @param yonetim yönetim nesnesi
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    private void uyariKartlariniYaz(AcilServisYonetimi yonetim) throws YetkisizIslemHatasi {
        Date simdi = new Date();
        ArrayList<Basvuru> asanlar = yonetim.hedefiAsanBekleyenler();
        hedefSayisi.setText(String.valueOf(asanlar.size()));
        hedefSatirlari.getChildren().clear();
        for (int i = 0; i < asanlar.size() && i < KARTTAKI_HASTA_SAYISI; i++) {
            Basvuru b = asanlar.get(i);
            HBox satir = kartSatiri(b, TakipMetinleri.asimArtiMetni(TakipMetinleri.hedefAsimDakikasi(b, simdi)));
            Tooltip.install(satir, new Tooltip(TakipMetinleri.hedefAsimMetni(b, simdi)));
            hedefSatirlari.getChildren().add(satir);
        }
        kalanSatiriEkle(hedefSatirlari, asanlar.size(), "Süre hedefi aşılan bekleyen yok.");
        // Düzeyin hedef cümlesi (Triyaj.hedefMetni) her satırın ipucundadır; burada kaynak ve ölçüm yazılır.
        hedefNotu.setText("Hedefler Tebliğ Ek-4'ten. " + TakipMetinleri.GELISTEN_OLCULUR);

        ArrayList<Basvuru> uzunlar = yonetim.uzunBekleyenler();
        uzunSayisi.setText(String.valueOf(uzunlar.size()));
        uzunSatirlari.getChildren().clear();
        for (int i = 0; i < uzunlar.size() && i < KARTTAKI_HASTA_SAYISI; i++) {
            Basvuru b = uzunlar.get(i);
            uzunSatirlari.getChildren().add(kartSatiri(b, Bicim.dakikaMetni(b.beklemeDakikasi())));
        }
        kalanSatiriEkle(uzunSatirlari, uzunlar.size(), "Eşikten uzun bekleyen yok.");
        esikNotu.setText(TakipMetinleri.uzunBeklemeEsigiMetni(yonetim.getUzunBeklemeEsigiDakika()) + ".");
    }

    /**
     * Uyarı kartının bir hasta satırı: "25 · Ilgaz Kurt · Kırmızı 2   +31 dk".
     *
     * @param b    satırdaki başvuru
     * @param sure sağda yazılacak süre metni
     * @return satır kutusu
     */
    private static HBox kartSatiri(Basvuru b, String sure) {
        Label ad = new Label(b.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(b.getHasta())
                + Bicim.AYRAC + Bicim.kisaDuzeyAdi(b.getTriyajKodu()));
        ad.getStyleClass().add("ozet-satiri");
        ad.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(ad, Priority.ALWAYS);
        // Süre ("1 sa 9 dk") düz yazıyla: eşit aralıklı yazı tipi sözcükleri dağıtırdı.
        Label sureEtiketi = new Label(sure);
        sureEtiketi.getStyleClass().add("ozet-satiri");
        sureEtiketi.setMinWidth(Control.USE_PREF_SIZE);
        return new HBox(8, ad, sureEtiketi);
    }

    /**
     * Uyarı kartında yazılmayan hastaları ("ve 2 hasta daha") ya da boş kartın cümlesini ekler.
     *
     * @param satirlar    kartın satır kutusu
     * @param toplam      listedeki hasta sayısı
     * @param bosCumlesi  liste boşsa yazılacak cümle
     */
    private static void kalanSatiriEkle(VBox satirlar, int toplam, String bosCumlesi) {
        String metin = null;
        if (toplam == 0) {
            metin = bosCumlesi;
        }
        else if (toplam > KARTTAKI_HASTA_SAYISI) {
            metin = "ve " + (toplam - KARTTAKI_HASTA_SAYISI) + " hasta daha";
        }
        if (metin != null) {
            Label etiket = new Label(metin);
            etiket.getStyleClass().add("ipucu");
            satirlar.getChildren().add(etiket);
        }
    }

    /**
     * Muayene sırasının ilk hastalarını tabloya yazar. Liste zaten öncelik sırasıyla gelir
     * (Basvuru.compareTo: önce triyaj düzeyi, sonra geliş).
     *
     * @param sira AcilServisYonetimi.muayeneSirasi() sonucu
     */
    private void tabloyuDoldur(ArrayList<Basvuru> sira) {
        siraTablosu.getChildren().clear();
        String[] basliklar = {"Sıra", "Düzey", "Protokol", "Hasta", "Şikâyet", "Bekleme"};
        for (int sutun = 0; sutun < basliklar.length; sutun++) {
            Label baslik = new Label(basliklar[sutun]);
            baslik.getStyleClass().add("tablo-baslik");
            baslik.setMaxWidth(Double.MAX_VALUE);
            siraTablosu.add(baslik, sutun, 0);
        }
        for (int i = 0; i < sira.size() && i < TABLODAKI_HASTA_SAYISI; i++) {
            satirEkle(sira.get(i), i + 1);
        }
        boolean bos = sira.isEmpty();
        // Liste boşsa tablo gizlenir, yerine ne yapılacağını söyleyen cümle görünür.
        gosterGizle(siraTablosu, !bos);
        gosterGizle(bosSira, bos);
        if (sira.size() > TABLODAKI_HASTA_SAYISI) {
            siraAciklamasi.setText("ilk " + TABLODAKI_HASTA_SAYISI + " / " + sira.size() + " hasta");
        }
        else {
            siraAciklamasi.setText(sira.size() + " hasta");
        }
    }

    /**
     * Tabloya bir başvurunun satırını ekler.
     *
     * @param basvuru gösterilecek başvuru
     * @param satir   tablodaki satır numarası (0. satır başlıktır); aynı zamanda sıradaki yeri
     */
    private void satirEkle(Basvuru basvuru, int satir) {
        Label yer = new Label(String.valueOf(satir));
        yer.getStyleClass().add("sayi");
        Label duzey = new Label(Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu()));
        duzey.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        Label protokol = new Label(String.valueOf(basvuru.getProtokolNo()));
        protokol.getStyleClass().add("sayi");
        // Süre düz yazıyla; "sayi" (eşit aralıklı) yalnızca sıra ve protokol numarasında.
        Label bekleme = new Label(Bicim.dakikaMetni(basvuru.beklemeDakikasi()));

        hucreEkle(yer, 0, satir);
        hucreEkle(duzey, 1, satir);
        hucreEkle(protokol, 2, satir);
        hucreEkle(new Label(Bicim.kisaKimlik(basvuru.getHasta())), 3, satir);
        hucreEkle(new Label(basvuru.getSikayet()), 4, satir);
        hucreEkle(bekleme, 5, satir);
    }

    /**
     * Triyaj bekleyenlerin satırını yazar: kaç hasta, en uzun bekleyen kim. Bu hastalar düzey
     * almadan muayene sırasına girmez; bu yüzden tablodan ayrı sayılır.
     *
     * @param triyajSirasi AcilServisYonetimi.triyajSirasi() sonucu (geliş sırasıyla)
     */
    private void triyajSatiriniYaz(ArrayList<Basvuru> triyajSirasi) {
        if (triyajSirasi.isEmpty()) {
            triyajSirasiBilgisi.setText("Triyaj bekleyen hasta yok.");
            return;
        }
        // Liste geliş sırasıyla gelir: ilk eleman en uzun bekleyendir.
        Basvuru ilk = triyajSirasi.get(0);
        triyajSirasiBilgisi.setText("Ayrıca " + triyajSirasi.size() + " hasta triyaj bekliyor; en uzun bekleyen "
                + Bicim.dakikaMetni(ilk.beklemeDakikasi()) + " (protokol " + ilk.getProtokolNo() + ").");
        Tooltip.install(triyajSirasiBilgisi, new Tooltip("Triyajı yapılmamış hasta düzey almadan muayene sırasına girmez."));
    }

    /**
     * Yatak doluluğunu ve ortalama beklemeyi yazar; açık başvuru yoksa ortalamanın yerine
     * "Bekleyen yok" yazılır.
     *
     * @param yonetim yönetim nesnesi
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    private void yatakVeBeklemeyiYaz(AcilServisYonetimi yonetim) throws YetkisizIslemHatasi {
        Oran doluluk = yonetim.yatakDolulugu();
        // Oran sınıfı toString metodunu override eder: "7/12 (%58)".
        yatakDolulugu.setText(doluluk.toString());
        yatakCubugu.setProgress(doluluk.doubleValue());
        int bos = doluluk.getPayda() - doluluk.getPay();
        if (bos == 0) {
            bosYatak.setText("Boş yatak kalmadı");
        }
        else {
            bosYatak.setText(bos + " yatak boş");
        }
        // Açık başvuru yoksa ortalama "0 dk" yazılmaz: hastalar hiç beklemedi gibi okunurdu.
        if (yonetim.listele().isEmpty()) {
            ortalamaBekleme.setText("Bekleyen yok");
            ortalamaNotu.setText("Açık başvuru yok");
        }
        else {
            ortalamaBekleme.setText(Bicim.dakikaMetni(yonetim.ortalamaBeklemeDakikasi()));
            ortalamaNotu.setText("Açık başvurular, gelişten beri");
        }
    }

    /**
     * "Son 24 saat" kartını yazar: gelen başvuru sayısı ve her kapanış türünün sayısı (muayene
     * olmadan ayrılan, tedaviyi reddeden ve hatalı kayıt dahil).
     *
     * @param istatistik son 24 saatin istatistiği
     */
    private void kapanislariYaz(IstatistikHesaplayici istatistik) {
        gelenSayisi.setText(istatistik.getGelisSayisi() + " başvuru geldi (hatalı kayıtlar hariç)");
        int[] sonuclar = istatistik.sonucaGoreSayilar();
        kapanisTablosu.getChildren().clear();
        // Üç sütun, iki satır: kart dar pencerede de sığsın. i. kapanış (i % 3). sütunda, (i / 3). satırda.
        for (int i = 0; i < KAPANISLAR.length; i++) {
            Label ad = new Label(KAPANIS_ADLARI[i]);
            ad.getStyleClass().add("ipucu");
            Label sayi = new Label(String.valueOf(sonuclar[KAPANISLAR[i]]));
            sayi.getStyleClass().addAll("sayi", "ozet-satiri");
            HBox hucre = new HBox(6, ad, sayi);
            hucre.setAlignment(Pos.BASELINE_LEFT);
            kapanisTablosu.add(hucre, i % 3, i / 3);
        }
    }

    /**
     * Hücre içeriğini bir kutuya koyup tabloya ekler. Kutu, satırın alt çizgisini ve iç boşluğunu
     * taşır; böylece bütün hücreler aynı yükseklikte hizalanır.
     *
     * @param icerik hücrede gösterilecek öğe
     * @param sutun  sütun numarası
     * @param satir  satır numarası
     */
    private void hucreEkle(Node icerik, int sutun, int satir) {
        HBox hucre = new HBox(icerik);
        hucre.getStyleClass().add("tablo-hucre");
        hucre.setMaxWidth(Double.MAX_VALUE);
        siraTablosu.add(hucre, sutun, satir);
    }

    /**
     * Ana pencerede Bekleme listesini açar ve verilen görünümü seçer.
     *
     * @param gorunum BeklemeDenetleyici.GORUNUM_ sabitlerinden biri
     */
    private void beklemeListesiniAc(int gorunum) {
        EkranDenetleyici acilan = Oturum.getAnaPencere().ekranAc("bekleme.fxml");
        // instanceof: dönüşüm ancak gerçek tür buysa güvenlidir (Slide02 s.37).
        if (acilan instanceof BeklemeDenetleyici) {
            ((BeklemeDenetleyici) acilan).gorunumSec(gorunum);
        }
    }
}
