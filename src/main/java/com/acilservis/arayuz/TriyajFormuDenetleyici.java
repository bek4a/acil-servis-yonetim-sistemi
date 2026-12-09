package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.triyaj.TriyajOnerisi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/*
 * DOSYA  : TriyajFormuDenetleyici.java
 * GÖREVİ : Triyaj ekranının formunun denetleyicisidir: altı ölçüm alanı, sistemin önerisi ve
 *          gerekçeleri, beş düzey düğmesi ve gerektiğinde görünen "Gerekçe" alanı. Ölçümler
 *          yazıldıkça öneriyi AcilServisYonetimi.triyajOnerisiVer ile yeniden hesaplar; seçilen
 *          düzey Ek-4 önerisinden az acilse (AcilServisYonetimi.gerekceGerekirMi) gerekçe alanını
 *          nedeniyle birlikte açar. Kaydetmez: okunan değerleri TriyajDenetleyici'ye verir.
 * KAVRAM : Anonim iç sınıf dinleyici -> TEK dinleyici nesnesi altı ölçüm alanına birden eklenir;
 *          hangi alan değişirse değişsin aynı changed metodu çalışır      Slide05 s.23-24
 * KAVRAM : static metot çağrısı -> AcilServisYonetimi.triyajOnerisiVer(...) nesnesiz çağrılır
 *                                                                         Slide01 s.41-43
 * KAVRAM : Çok biçimlilik -> eşleşen kuralların hepsi TriyajKurali'dır; isProjeVarsayimi ve
 *          isProjeYorumu her kuralın kendi sınıfındaki gövdeyle cevaplanır  Slide02 s.29, s.30-33
 * KAVRAM : Nesne dizisi -> altı alan ve beş düğme dizide; döngüyle işlenir  Slide01 s.70-73
 * SLAYT DIŞI: ToggleButton ve ToggleGroup (nedeni triyaj-formu.fxml'de), ChangeListener (bir
 *          değerin değiştiğini bildiren dinleyici; slayttaki ActionListener gibi tek metodu vardır),
 *          initialize() (nedeni EkranDenetleyici'de), Priority (gerekçe metninin satırda kalan
 *          genişliği alması için).
 * İLİŞKİ : triyaj-formu.fxml (görünüm), TriyajDenetleyici (formu fx:include ile alır, kaydeder),
 *          KayitTriyajYardimcisi (ölçüm okuma, kural işareti, gerekçe nedeni), Bicim, EkranDenetleyici
 *          (isaretOlustur, alanIsaretle, gosterGizle), çekirdekten TriyajOnerisi ve TriyajKurali.
 * NEDEN  : Öneri bir düğmeyle değil, yazdıkça güncellenir: düğmeli eski ekranda bir ölçüm değişince
 *          öneri gizleniyor, yeniden "Öneri al"a basmak gerekiyordu; basılmazsa kaydedilen düzey hangi
 *          öneriye karşı seçildi belli olmuyordu. Şimdi ekrandaki öneri her an ekrandaki ölçümlerin
 *          önerisidir ve gerekçe alanı da aynı ölçümlere göre açılır. Yazarken yarım kalan ölçüm hata
 *          sayılmaz (alan kırmızı olmaz); yalnızca kaydederken alan adıyla bildirilir.
 * NEDEN  : Hiçbir düzey kendiliğinden seçilmez (Tebliğ madde 8/2: triyajı eğitimli personel yapar).
 */
public class TriyajFormuDenetleyici {

    @FXML
    private TextField ates;

    @FXML
    private TextField nabiz;

    @FXML
    private TextField sistolik;

    @FXML
    private TextField diyastolik;

    @FXML
    private TextField solunum;

    @FXML
    private TextField spo2;

    @FXML
    private Label oneriEtiketi;

    @FXML
    private Label oneriOzeti;

    @FXML
    private Label oneriDurumu;

    @FXML
    private VBox gerekceSatirlari;

    @FXML
    private Label isaretAciklamasi;

    @FXML
    private Label yalnizcaOneri;

    @FXML
    private ToggleGroup duzeyGrubu;

    @FXML
    private HBox duzeySatiri;

    @FXML
    private ToggleButton kirmizi1Dugmesi;

    @FXML
    private ToggleButton kirmizi2Dugmesi;

    @FXML
    private ToggleButton sari1Dugmesi;

    @FXML
    private ToggleButton sari2Dugmesi;

    @FXML
    private ToggleButton yesilDugmesi;

    @FXML
    private Label yesilUyarisi;

    @FXML
    private VBox gerekceKutusu;

    @FXML
    private Label gerekceNedeni;

    @FXML
    private Label gerekceAlanAdi;

    @FXML
    private TextField gerekce;

    @FXML
    private Label altSecimNotu;

    /** Altı ölçüm alanı, KayitTriyajYardimcisi.VITAL_ADLARI ile aynı sırada. */
    private TextField[] vitalAlanlari;

    /** Beş düzey düğmesi; i. düğmenin triyaj kodu i + 1'dir (Triyaj.KIRMIZI_1 = 1). */
    private ToggleButton[] duzeyDugmeleri;

    /** Son okunabilen ölçüm; ölçüm yoksa ya da okunamadıysa null. */
    private VitalBulgu sonVital;

    /** Ölçümler okunabildiyse son öneri; okunamadıysa null. */
    private TriyajOnerisi sonOneri;

    /** Yeniden triyajda false: değişiklik nedeni gerekçe yerine geçer, alan gösterilmez. */
    private boolean gerekceAlaniKullanilir = true;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) alanlar ve düğmeler dizilere konur (FXML alanları ancak şimdi doludur),
     *   2) altı ölçüm alanına aynı dinleyici eklenir: metin değişince öneri yeniden hesaplanır,
     *   3) düzey seçimi değişince gerekçe alanının gerekip gerekmediğine yeniden bakılır,
     *   4) "yalnızca öneri" cümlesi yazılır ve boş formun önerisi ("ölçüm girilmedi") gösterilir.
     */
    @FXML
    public void initialize() {
        TextField[] alanlar = {ates, nabiz, sistolik, diyastolik, solunum, spo2};
        vitalAlanlari = alanlar;
        ToggleButton[] dugmeler = {kirmizi1Dugmesi, kirmizi2Dugmesi, sari1Dugmesi, sari2Dugmesi, yesilDugmesi};
        duzeyDugmeleri = dugmeler;
        // Anonim iç sınıfın TEK nesnesi altı alana da eklenir (Slide05 s.23-24).
        ChangeListener<String> olcumDinleyicisi = new ChangeListener<String>() {
            /**
             * AKIŞ: ölçüm alanlarından birinin metni değişince oneriyiGuncelle ölçümleri okur,
             * öneriyi ve gerekçe alanını yeniler.
             *
             * @param deger     değişen özellik (alanın metni)
             * @param eskiMetin değişiklikten önceki metin
             * @param yeniMetin yeni metin
             */
            @Override
            public void changed(ObservableValue<? extends String> deger, String eskiMetin, String yeniMetin) {
                oneriyiGuncelle();
            }
        };
        for (int i = 0; i < vitalAlanlari.length; i++) {
            vitalAlanlari[i].textProperty().addListener(olcumDinleyicisi);
        }
        duzeyGrubu.selectedToggleProperty().addListener(new ChangeListener<Toggle>() {
            /**
             * AKIŞ: düzey seçimi değişince "düzey seçilmedi" işareti kalkar, gerekceAlaniniGuncelle
             * gerekçe alanını açar ya da kapatır.
             *
             * @param deger  değişen özellik (seçili düğme)
             * @param eskisi önceki seçili düğme
             * @param yenisi yeni seçili düğme; seçim yoksa null
             */
            @Override
            public void changed(ObservableValue<? extends Toggle> deger, Toggle eskisi, Toggle yenisi) {
                duzeyIsaretiniKaldir();
                gerekceAlaniniGuncelle();
            }
        });
        yalnizcaOneri.setText(KayitTriyajYardimcisi.YALNIZCA_ONERI);
        gerekceAlanAdi.setText("Gerekçe (zorunlu, en az " + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakter)");
        oneriyiGuncelle();
    }

    /**
     * Seçilen başvuruya göre formu ayarlar: 112 ambulansıyla gelen hastada yeşil düğmesi kapanır
     * (Tebliğ madde 8/5; çekirdek de reddeder, düğme kullanıcıyı baştan uyarır).
     *
     * @param basvuru seçilen başvuru
     */
    public void hastayiAyarla(Basvuru basvuru) {
        boolean ambulansla = basvuru.getGelisSekli() == Basvuru.AMBULANS;
        if (ambulansla && yesilDugmesi.isSelected()) {
            yesilDugmesi.setSelected(false);
        }
        yesilDugmesi.setDisable(ambulansla);
        EkranDenetleyici.gosterGizle(yesilUyarisi, ambulansla);
    }

    /**
     * @param kullanilir false ise (yeniden triyaj) gerekçe alanı hiç gösterilmez; değişiklik nedeni
     *                   kaydederken ayrıca istenir ve çekirdek onu gerekçe sayar
     */
    public void setGerekceAlaniKullanilir(boolean kullanilir) {
        this.gerekceAlaniKullanilir = kullanilir;
        gerekceAlaniniGuncelle();
    }

    /** Ölçüm alanlarını, düzey seçimini ve gerekçeyi temizler; öneri boş formunkine döner. */
    public void temizle() {
        isaretleriKaldir();
        for (int i = 0; i < vitalAlanlari.length; i++) {
            vitalAlanlari[i].clear();
        }
        duzeyGrubu.selectToggle(null);
        gerekce.clear();
        oneriyiGuncelle();
    }

    /**
     * Altı ölçüm alanını okur (kaydederken).
     *
     * @return ölçümler; altısı da boşsa null (gözlemle triyaj)
     * @throws GecersizVeriHatasi alanlar kısmen doluysa, bir alan sayı değilse ya da sınır dışındaysa
     */
    public VitalBulgu vitalleriOku() throws GecersizVeriHatasi {
        return KayitTriyajYardimcisi.vitalleriOku(metinler());
    }

    /**
     * @return seçili düğmenin triyaj kodu; hiçbiri seçili değilse Triyaj.YAPILMADI
     */
    public int seciliDuzey() {
        for (int i = 0; i < duzeyDugmeleri.length; i++) {
            if (duzeyDugmeleri[i].isSelected()) {
                return Triyaj.KIRMIZI_1 + i;
            }
        }
        return Triyaj.YAPILMADI;
    }

    /** @return gerekçe alanındaki metin (alan görünmüyorsa boş olabilir) */
    public String getGerekce() {
        return gerekce.getText();
    }

    /**
     * Çekirdeğin bildirdiği alan adına karşılık gelen kontrolü verir (çağıran onu işaretler ve imleci
     * oraya götürür). Tansiyonda iki alan, düzey seçilmediyse düğme satırı da burada işaretlenir.
     *
     * @param alanAdi GecersizVeriHatasi.getAlanAdi() değeri ya da "Triyaj düzeyi"
     * @return alan; adı formda bir alana karşılık gelmiyorsa ("Durum" gibi) null
     */
    public Control alanBul(String alanAdi) {
        for (int i = 0; i < KayitTriyajYardimcisi.VITAL_ADLARI.length; i++) {
            if (KayitTriyajYardimcisi.VITAL_ADLARI[i].equals(alanAdi)) {
                return vitalAlanlari[i];
            }
        }
        if ("Tansiyon".equals(alanAdi)) {
            // VitalBulgu, küçük tansiyon büyükten küçük değilse "Tansiyon" adıyla bildirir.
            EkranDenetleyici.alanIsaretle(diyastolik, true);
            return sistolik;
        }
        if ("Gerekçe".equals(alanAdi)) {
            EkranDenetleyici.gosterGizle(gerekceKutusu, true);
            return gerekce;
        }
        if ("Triyaj düzeyi".equals(alanAdi)) {
            // Seçilmeyen şey tek bir düğme değil, beş düğmelik satırdır: satır işaretlenir, imleç ilk düğmeye.
            duzeySatiri.getStyleClass().remove("hatali");
            duzeySatiri.getStyleClass().add("hatali");
            return kirmizi1Dugmesi;
        }
        return null;
    }

    /** Ölçüm ve gerekçe alanlarındaki kırmızı çerçeveleri kaldırır. */
    public void isaretleriKaldir() {
        for (int i = 0; i < vitalAlanlari.length; i++) {
            EkranDenetleyici.alanIsaretle(vitalAlanlari[i], false);
        }
        EkranDenetleyici.alanIsaretle(gerekce, false);
        duzeyIsaretiniKaldir();
    }

    /** "Triyaj düzeyi seçilmedi" işaretini (düğme satırının kırmızı çevresi) kaldırır. */
    private void duzeyIsaretiniKaldir() {
        duzeySatiri.getStyleClass().remove("hatali");
        EkranDenetleyici.alanIsaretle(kirmizi1Dugmesi, false);
    }

    /**
     * Ekran görüntüsü için ölçüm alanlarına değer yazar ve (varsa) düzeyi seçer.
     *
     * @param degerler altı metin, VITAL_ADLARI sırasıyla (ateş, nabız, büyük, küçük tansiyon, solunum, SpO2)
     * @param kod      seçilecek düzey; seçilmeyecekse Triyaj.YAPILMADI
     */
    public void ornekDoldur(String[] degerler, int kod) {
        for (int i = 0; i < vitalAlanlari.length; i++) {
            vitalAlanlari[i].setText(degerler[i]);
        }
        if (Triyaj.gecerliMi(kod)) {
            duzeyDugmeleri[kod - Triyaj.KIRMIZI_1].setSelected(true);
        }
    }

    // ================================================================== öneri

    /**
     * Ölçümleri okur ve öneriyi yeniden gösterir. Okunamayan ölçüm (yarım ya da yanlış yazılmış)
     * burada hata sayılmaz: alan kırmızı olmaz, kartta neden öneri olmadığı yazar.
     */
    private void oneriyiGuncelle() {
        try {
            sonVital = KayitTriyajYardimcisi.vitalleriOku(metinler());
            sonOneri = AcilServisYonetimi.triyajOnerisiVer(sonVital);
            oneriyiGoster(sonOneri);
        }
        catch (GecersizVeriHatasi ex) {
            sonVital = null;
            sonOneri = null;
            String durum = "Öneri hesaplanamadı: " + ex.getMessage() + ".";
            if (ex.getGirilenDeger() == null || ex.getGirilenDeger().isEmpty()) {
                durum = "Ölçümler yazılıyor: öneri, altı ölçümün hepsi yazılınca hesaplanır.";
            }
            etiketiYaz("Öneri bekleniyor", Triyaj.YAPILMADI);
            oneriOzeti.setText("");
            gerekceSatirlari.getChildren().clear();
            EkranDenetleyici.gosterGizle(isaretAciklamasi, false);
            oneriDurumu.setText(durum);
            EkranDenetleyici.gosterGizle(oneriDurumu, true);
        }
        gerekceAlaniniGuncelle();
    }

    /**
     * Öneriyi karta yazar: etiket (renk ve yazılı ad), çekirdeğin özet cümlesi (ozet: öneri ya da
     * ONERI_YOK / OLCUM_YOK) ve her eşleşen kural için bir satır, en acil önce.
     *
     * @param oneri ölçümden gelen öneri
     */
    private void oneriyiGoster(TriyajOnerisi oneri) {
        EkranDenetleyici.gosterGizle(oneriDurumu, false);
        if (oneri.oneriVarMi()) {
            etiketiYaz(Bicim.kisaDuzeyAdi(oneri.getOnerilenDuzey()), oneri.getOnerilenDuzey());
        }
        else {
            etiketiYaz("Öneri yok", Triyaj.YAPILMADI);
        }
        oneriOzeti.setText(oneri.ozet());
        gerekceSatirlari.getChildren().clear();
        ArrayList<TriyajKurali> kurallar = oneri.getEslesenKurallar();
        for (int i = 0; i < kurallar.size(); i++) {
            gerekceSatirlari.getChildren().add(kuralSatiri(kurallar.get(i)));
        }
        String isaretler = KayitTriyajYardimcisi.isaretAciklamasi(kurallar);
        isaretAciklamasi.setText(isaretler);
        EkranDenetleyici.gosterGizle(isaretAciklamasi, !isaretler.isEmpty());
    }

    /**
     * Bir eşleşen kuralın satırını kurar. Satır, TriyajOnerisi.gerekceler()'deki satırın parçalarıdır:
     * düzey (renk etiketi ve yazılı adıyla), gerekçe (TriyajKurali.getGerekce) ve kaynak
     * (TriyajKurali.getKaynak). Kural proje varsayımı ya da proje yorumuysa kaynağın önünde çerçeveli
     * işaret durur; işaretlerin anlamı kartın altındaki açıklamada yazar (isaretAciklamasi).
     *
     * @param kural eşleşen kural
     * @return satır
     */
    private HBox kuralSatiri(TriyajKurali kural) {
        Label duzey = new Label(Bicim.kisaDuzeyAdi(kural.getDuzey()));
        duzey.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(kural.getDuzey()), "kural-duzeyi");
        duzey.setMinWidth(Control.USE_PREF_SIZE);
        Label metin = new Label(kural.getGerekce());
        metin.setWrapText(true);
        metin.getStyleClass().add("kucuk-yazi");
        Label kaynak = new Label("Kaynak: " + kural.getKaynak());
        kaynak.setWrapText(true);
        kaynak.getStyleClass().add("ipucu");
        HBox kaynakSatiri = new HBox(kaynak);
        kaynakSatiri.setSpacing(8);
        String isaret = KayitTriyajYardimcisi.kuralIsareti(kural);
        if (!isaret.isEmpty()) {
            kaynakSatiri.getChildren().add(0, EkranDenetleyici.isaretOlustur(isaret,
                    KayitTriyajYardimcisi.kuralIsaretAciklamasi(kural)));
        }
        VBox aciklama = new VBox(metin, kaynakSatiri);
        aciklama.setSpacing(3);
        HBox satir = new HBox(duzey, aciklama);
        satir.setSpacing(12);
        HBox.setHgrow(aciklama, Priority.ALWAYS);
        satir.getStyleClass().add("kural-satiri");
        return satir;
    }

    /**
     * Öneri etiketinin yazısını ve renk sınıfını değiştirir.
     *
     * @param metin etikette yazacak söz
     * @param kod   renk sınıfının düzeyi (Bicim.triyajSinifi); öneri yoksa Triyaj.YAPILMADI
     */
    private void etiketiYaz(String metin, int kod) {
        oneriEtiketi.setText(metin);
        oneriEtiketi.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
        oneriEtiketi.getStyleClass().add(Bicim.triyajSinifi(kod));
    }

    /**
     * Gerekçe alanını açar ya da kapatır. Gerekip gerekmediğine çekirdek karar verir
     * (AcilServisYonetimi.gerekceGerekirMi: seçilen düzey Ek-4 ölçütüne dayanan öneriden az acilse).
     * Öneri yalnızca proje varsayımlarından geliyorsa alan açılmaz, nedeni altta not olarak yazar.
     */
    private void gerekceAlaniniGuncelle() {
        int kod = seciliDuzey();
        boolean gerekli = sonOneri != null && Triyaj.gecerliMi(kod)
                && AcilServisYonetimi.gerekceGerekirMi(kod, sonVital);
        String not = "";
        if (gerekli) {
            gerekceNedeni.setText(KayitTriyajYardimcisi.gerekceNedeni(sonOneri, kod));
            if (!gerekceAlaniKullanilir) {
                not = "Seçilen düzey Tebliğ Ek-4 ölçütüne dayanan öneriden (" + Bicim.kisaDuzeyAdi(
                        sonOneri.getEk4OnerilenDuzey()) + ") daha az acil. Kaydederken yazacağınız değişiklik "
                        + "nedeni bunun gerekçesi de sayılır.";
            }
        }
        else if (sonOneri != null) {
            not = KayitTriyajYardimcisi.gerekcesizAltSecimNotu(sonOneri, kod);
        }
        EkranDenetleyici.gosterGizle(gerekceKutusu, gerekli && gerekceAlaniKullanilir);
        altSecimNotu.setText(not);
        EkranDenetleyici.gosterGizle(altSecimNotu, !not.isEmpty());
    }

    /** @return altı ölçüm alanının metni, VITAL_ADLARI sırasıyla */
    private String[] metinler() {
        String[] metinler = new String[vitalAlanlari.length];
        for (int i = 0; i < vitalAlanlari.length; i++) {
            metinler[i] = vitalAlanlari[i].getText();
        }
        return metinler;
    }
}
