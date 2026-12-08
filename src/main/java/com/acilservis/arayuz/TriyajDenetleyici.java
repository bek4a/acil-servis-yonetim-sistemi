package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/*
 * DOSYA  : TriyajDenetleyici.java
 * GÖREVİ : "Triyaj" ekranının denetleyicisidir. Triyaj bekleyen başvuruları listeler, seçilen
 *          hastanın bilgilerini gösterir, girilen ölçümlerden AcilServisYonetimi.triyajOner
 *          ile bir ÖNERİ alır ve hemşirenin seçtiği düzeyi triyajYap ile kaydeder.
 * KAYNAK : Triyaj düzeyleri ve "ambulansla gelen hastaya yeşil verilmez" kuralı: Sağlık
 *          Bakanlığı Tebliği (Resmî Gazete 13.09.2022, sayı 31952), madde 8 ve Ek-4.
 *          Öneri yalnızca yardımcıdır; düzeyi her zaman hemşire seçer.
 * KAVRAM : Integer.parseInt / Double.parseDouble ve NumberFormatException yakalama  NYP_4 s.5-8
 * KAVRAM : Java'nın istisnasını yakalayıp kendi özel istisnamızı atma (alan adını taşısın
 *          diye)                                                       Slide03 s.16-17, s.40-41
 * KAVRAM : Çoklu catch -> triyajYap'ın attığı her istisna türü kendi bloğunda yakalanır
 *          (genel AcilServisHatasi bloğu neden yok: EkranDenetleyici'deki NEDEN)
 *                                                                      Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : Anonim iç sınıf dinleyici -> listede seçim değişince; ölçüm alanlarından biri
 *          değişince (tek dinleyici nesnesi altı alana birden eklenir)  Slide05 s.23-24
 * KAVRAM : static metot çağrısı -> AcilServisYonetimi.triyajOner(...) nesnesiz çağrılır
 *                                                                      Slide01 s.41-43
 * KAVRAM : Nesne dizisi -> altı alan ve beş düğme dizide; döngüyle işlenir  Slide01 s.70-73
 * SLAYT DIŞI: ListView, ToggleButton ve VBox (nedeni triyaj.fxml'de), ChangeListener
 *          (nedeni initialize'da), initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : triyaj.fxml (görünüm), AcilServisYonetimi (listele, triyajYap, triyajOner),
 *          VitalBulgu (ölçüm değerlerinin sınırlarını kendisi denetler), Triyaj, Bicim
 */
public class TriyajDenetleyici extends EkranDenetleyici {

    /**
     * Vital bulgu alanlarının adları, vitalAlanlari dizisiyle aynı sırada. VitalBulgu
     * sınıfının hata mesajlarında kullandığı adların aynısıdır; böylece çekirdeğin
     * bildirdiği alan adıyla ekrandaki alan eşleştirilir.
     */
    private static final String[] VITAL_ADLARI = {
            "Ateş", "Nabız", "Büyük tansiyon", "Küçük tansiyon", "Solunum sayısı", "Oksijen satürasyonu"
    };

    @FXML
    private ListView<String> bekleyenListesi;

    @FXML
    private Label secimYok;

    @FXML
    private VBox hastaBilgisi;

    @FXML
    private Label hastaAdi;

    @FXML
    private Label gelisEtiketi;

    @FXML
    private Label protokolNo;

    @FXML
    private Label hastaTcNo;

    @FXML
    private Label hastaYasKan;

    @FXML
    private Label hastaSikayeti;

    @FXML
    private Label hastaAlerjisi;

    @FXML
    private VBox vitalKarti;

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
    private VBox oneriKutusu;

    @FXML
    private Label oneriEtiketi;

    @FXML
    private Label oneriAciklamasi;

    @FXML
    private VBox duzeyKarti;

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

    /** Listede görünen başvurular, listeyle aynı sırada. */
    private ArrayList<Basvuru> bekleyenler = new ArrayList<Basvuru>();

    /** Listede seçili başvuru; seçim yoksa null. */
    private Basvuru seciliBasvuru;

    /** Altı vital bulgu alanı, VITAL_ADLARI ile aynı sırada (initialize'da doldurulur). */
    private TextField[] vitalAlanlari;

    /** Beş düzey düğmesi; i. düğmenin triyaj kodu i + 1'dir (Triyaj.KIRMIZI_1 = 1). */
    private ToggleButton[] duzeyDugmeleri;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) alanlar ve düğmeler dizilere konur (FXML alanları ancak şimdi doludur),
     *   2) listede seçim değişince haber veren dinleyici eklenir,
     *   3) ölçüm alanlarından biri değişince öneriyi kaldıran dinleyici eklenir,
     *   4) liste AcilServisYonetimi'nden doldurulur; form seçim yapılana kadar kapalıdır.
     */
    @FXML
    public void initialize() {
        TextField[] alanlar = {ates, nabiz, sistolik, diyastolik, solunum, spo2};
        vitalAlanlari = alanlar;
        ToggleButton[] dugmeler = {kirmizi1Dugmesi, kirmizi2Dugmesi, sari1Dugmesi, sari2Dugmesi, yesilDugmesi};
        duzeyDugmeleri = dugmeler;

        // Anonim iç sınıf dinleyici (Slide05 s.23-24). Seçim fareyle de klavyenin ok
        // tuşlarıyla da değişebilir; FXML'deki onAction bunların ikisini birden yakalamaz.
        // SLAYT DIŞI: ChangeListener; JavaFX'te bir değerin değiştiğini bildiren dinleyici
        // arayüzüdür. Slayttaki ActionListener gibi tek metodu vardır: changed.
        bekleyenListesi.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: listede seçim değişince çağrılır; secimDegisti yeni seçilen hastayı
             * gösterir, formu temizleyip açar (seçim kalktıysa formu kapatır).
             *
             * @param deger     değişen özellik (seçili satırın sırası)
             * @param eskiSira  önceki seçili sıra
             * @param yeniSira  yeni seçili sıra; seçim yoksa -1
             */
            @Override
            public void changed(ObservableValue<? extends Number> deger, Number eskiSira, Number yeniSira) {
                secimDegisti(yeniSira.intValue());
            }
        });

        // Öneri, alındığı andaki ölçümlere göredir. Hemşire bir değeri değiştirirse eski öneri
        // ekranda kalmamalı (ör. SpO2 98'den 80'e inince "Yeşil" görünmeye devam etmemeli).
        // Aynı anonim sınıfın TEK nesnesi altı alana da eklenir; hangi alan değişirse değişsin
        // aynı changed metodu çalışır.
        ChangeListener<String> olcumDinleyicisi = new ChangeListener<String>() {
            /**
             * AKIŞ: ölçüm alanlarından birinin metni değişince çağrılır; oneriyiGizle öneri
             * kutusunu kaldırır. Yeni öneri için "Öneri al"a yeniden basılır.
             *
             * @param deger     değişen özellik (alanın metni)
             * @param eskiMetin değişiklikten önceki metin
             * @param yeniMetin yeni metin
             */
            @Override
            public void changed(ObservableValue<? extends String> deger, String eskiMetin, String yeniMetin) {
                oneriyiGizle();
            }
        };
        for (int i = 0; i < vitalAlanlari.length; i++) {
            vitalAlanlari[i].textProperty().addListener(olcumDinleyicisi);
        }

        listeyiYenile();
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca
     *   1) AcilServisYonetimi.listele(Durum.TRIYAJ_BEKLIYOR) yeniden çağrılır,
     *   2) liste yeniden yazılır; seçim ve form temizlenir.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        listeyiYenile();
        mesajTemizle();
    }

    /**
     * AKIŞ: "Öneri al" düğmesine basılınca
     *   1) önceki hata işaretleri ve öneri silinir,
     *   2) vitalleriOku() altı alanı sayıya çevirip VitalBulgu nesnesi oluşturur
     *      (boş, eksik ya da sayı olmayan alan alan adıyla bildirilir),
     *   3) hiç ölçüm yoksa öneri verilemeyeceği söylenir,
     *   4) static AcilServisYonetimi.triyajOner(vital) bir düzey kodu döndürür; ölçümler
     *      hiçbir öneri kuralına uymuyorsa Triyaj.YAPILMADI döner ("öneri yok"),
     *   5) düzey rengi ve adıyla (ya da "Öneri yok" olarak) gösterilir, altında kararın
     *      hemşirede olduğu yazılır. Düzey düğmelerinden hiçbiri kendiliğinden seçilmez.
     * FXML'deki onAction="#onOneriAlClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOneriAlClick() {
        isaretleriKaldir();
        mesajTemizle();
        oneriyiGizle();
        try {
            VitalBulgu vital = vitalleriOku();
            if (vital == null) {
                hataGoster("Öneri için altı ölçümün hepsi gerekir. Gözlemle triyajda düzeyi doğrudan seçin.");
                return;
            }
            int kod = AcilServisYonetimi.triyajOner(vital);
            oneriEtiketi.setText(Triyaj.adiniVer(kod));
            oneriEtiketi.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
            oneriEtiketi.getStyleClass().add(Bicim.triyajSinifi(kod));

            String aciklama = "Yalnızca öneridir; düzeyi hemşire hastayı görerek seçer.";
            if (kod == Triyaj.YAPILMADI) {
                // Sistem kendiliğinden "Yeşil" demez: ölçüm hiçbir kurala uymuyorsa öneri yoktur.
                oneriEtiketi.setText("Öneri yok");
                aciklama = "Ölçümler Ek-4'teki sayısal ölçütlere uymuyor; düzeyi hemşire hastayı görerek seçer.";
                if (seciliBasvuru != null && seciliBasvuru.getGelisSekli() == Basvuru.AMBULANS) {
                    // Nedeni "Yeşil kapalı" satırında zaten yazıyor; burada kısaca hatırlatılır.
                    aciklama = aciklama + " Ambulansla gelen hastaya yeşil verilmez.";
                }
            }
            oneriAciklamasi.setText(aciklama);
            oneriKutusu.setVisible(true);
            oneriKutusu.setManaged(true);
        }
        catch (GecersizVeriHatasi ex) {
            vitalAlaniIsaretle(ex.getAlanAdi());
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * AKIŞ: "Triyajı kaydet" düğmesine basılınca
     *   1) listede seçili hasta ve seçili düzey var mı bakılır; yoksa söylenir,
     *   2) vitalleriOku() ölçümleri okur (hepsi boşsa null: gözlemle triyaj),
     *   3) AcilServisYonetimi.triyajYap(protokolNo, kod, vital) çağrılır; çekirdek yetkiyi
     *      denetler, Basvuru.triyajUygula ile düzeyi işler (ambulansla gelene yeşil
     *      verilmesini burada da reddeder), geri alma kaydı tutar, dosyalara yazar,
     *   4) başarılıysa liste yenilenir (hasta artık muayene sırasındadır), mesaj mavi yazılır;
     *      hata varsa ilgili alan işaretlenir, mesaj kırmızı yazılır.
     * FXML'deki onAction="#onTriyajiKaydetClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTriyajiKaydetClick() {
        isaretleriKaldir();
        if (seciliBasvuru == null) {
            hataGoster("Önce soldaki listeden bir hasta seçin.");
            return;
        }
        int kod = seciliDuzey();
        if (kod == Triyaj.YAPILMADI) {
            hataGoster("Triyaj düzeyi seçilmedi: beş düzeyden birini seçin.");
            return;
        }
        try {
            VitalBulgu vital = vitalleriOku();
            int protokol = seciliBasvuru.getProtokolNo();
            String adSoyad = seciliBasvuru.getHasta().getAdSoyad();

            getYonetim().triyajYap(protokol, kod, vital);

            String olcumBilgisi = "";
            if (vital == null) {
                olcumBilgisi = " Ölçüm girilmedi (gözlemle triyaj).";
            }
            listeyiYenile();
            basariGoster("Triyaj kaydedildi: protokol " + protokol + ", " + adSoyad + ", "
                    + Triyaj.adiniVer(kod) + ". Hasta muayene sırasına alındı." + olcumBilgisi);
        }
        catch (GecersizVeriHatasi ex) {
            vitalAlaniIsaretle(ex.getAlanAdi());
            hataGoster(ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Listeyi yenileyin.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Triyaj dosyaya yazılamadı: " + ex.getMessage());
        }
    }

    /**
     * Rapor görüntüsü için: listede (varsa) ambulansla gelen bir hasta seçilir ki yeşilin
     * neden kapalı olduğu görünsün; örnek ölçümler yazılır, öneri alınır ve hemşirenin
     * seçimi olarak önerilen düzey işaretlenir.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        if (bekleyenler.isEmpty()) {
            return;
        }
        int secilecek = 0;
        for (int i = 0; i < bekleyenler.size(); i++) {
            if (bekleyenler.get(i).getGelisSekli() == Basvuru.AMBULANS) {
                secilecek = i;
                break;
            }
        }
        bekleyenListesi.getSelectionModel().select(secilecek);
        ates.setText("38,6");
        nabiz.setText("112");
        solunum.setText("22");
        sistolik.setText("150");
        diyastolik.setText("90");
        spo2.setText("95");
        onOneriAlClick();
        sari1Dugmesi.setSelected(true);
        // Seçim ve öneri kutusu sağ sütunu uzattı, dolayısıyla listenin yüksekliği değişti.
        // Kaydırma yeni yüksekliğe göre yapılsın diye yerleşim önce yeniden hesaplatılır;
        // yoksa seçili satır listenin altında yarım kalır.
        // SLAYT DIŞI: applyCss ve layout; JavaFX'in bir sonraki çizimde yapacağı işi o anda yaptırır.
        Parent kok = bekleyenListesi.getScene().getRoot();
        kok.applyCss();
        kok.layout();
        bekleyenListesi.scrollTo(secilecek);
    }

    // ================================================================== yardımcı metotlar

    /**
     * Triyaj bekleyen başvuruları çekirdekten alıp listeye yazar. Her satır iki satırlıktır:
     * üstte hastanın adı, altta protokol no ve geliş şekli (geliş saati ve şikâyet, seçilince
     * alttaki kartta görünür).
     */
    private void listeyiYenile() {
        bekleyenListesi.getItems().clear();
        try {
            // Liste zaten sıralı gelir: triyaj bekleyenlerin düzeyi aynı (0) olduğu için
            // Basvuru.compareTo onları geliş zamanına göre dizer.
            bekleyenler = getYonetim().listele(Durum.TRIYAJ_BEKLIYOR);
            for (int i = 0; i < bekleyenler.size(); i++) {
                Basvuru basvuru = bekleyenler.get(i);
                // "\n" satır sonudur; liste hücresi metni iki satır halinde gösterir.
                String satir = basvuru.getHasta().getAdSoyad() + "\n"
                        + "Protokol " + basvuru.getProtokolNo() + " · " + Bicim.gelisSekliAdi(basvuru.getGelisSekli());
                bekleyenListesi.getItems().add(satir);
            }
        }
        catch (YetkisizIslemHatasi ex) {
            bekleyenler = new ArrayList<Basvuru>();
            hataGoster(ex.getMessage() + ".");
        }
        secimDegisti(-1);
    }

    /**
     * Listede seçim değişince çağrılır; seçilen hastayı gösterir ve formu açar.
     *
     * @param sira seçilen satırın sırası; seçim yoksa -1
     */
    private void secimDegisti(int sira) {
        formuTemizle();
        if (sira < 0 || sira >= bekleyenler.size()) {
            seciliBasvuru = null;
            secimYok.setVisible(true);
            secimYok.setManaged(true);
            hastaBilgisi.setVisible(false);
            hastaBilgisi.setManaged(false);
            vitalKarti.setDisable(true);
            duzeyKarti.setDisable(true);
            return;
        }
        seciliBasvuru = bekleyenler.get(sira);
        mesajTemizle();
        hastayiGoster(seciliBasvuru);
        vitalKarti.setDisable(false);
        duzeyKarti.setDisable(false);
    }

    /**
     * Seçilen başvurunun hasta bilgilerini sol alttaki karta yazar ve ambulansla gelen
     * hasta için yeşil düğmesini kapatır.
     *
     * @param basvuru gösterilecek başvuru
     */
    private void hastayiGoster(Basvuru basvuru) {
        Hasta hasta = basvuru.getHasta();
        hastaAdi.setText(hasta.getAdSoyad());
        gelisEtiketi.setText(Bicim.gelisSekliAdi(basvuru.getGelisSekli()));
        protokolNo.setText("Protokol " + basvuru.getProtokolNo() + " · geliş "
                + Bicim.saatDakikaMetni(basvuru.getGelisZamani()) + " (" + basvuru.beklemeDakikasi() + " dk önce)");
        hastaTcNo.setText(hasta.getTcNo());

        hastaYasKan.setText(Bicim.yasKanMetni(hasta));
        hastaSikayeti.setText(basvuru.getSikayet());
        hastaAlerjisi.setText(Bicim.alerjiMetni(hasta));

        secimYok.setVisible(false);
        secimYok.setManaged(false);
        hastaBilgisi.setVisible(true);
        hastaBilgisi.setManaged(true);

        // Tebliğ madde 8/5: 112 ambulansıyla gelen hastaya yeşil verilmez. Çekirdek de
        // reddeder; düğme burada kapatılarak kullanıcı baştan uyarılır.
        boolean ambulansla = basvuru.getGelisSekli() == Basvuru.AMBULANS;
        if (ambulansla && yesilDugmesi.isSelected()) {
            yesilDugmesi.setSelected(false);
        }
        yesilDugmesi.setDisable(ambulansla);
        yesilUyarisi.setVisible(ambulansla);
        yesilUyarisi.setManaged(ambulansla);
    }

    /** Ölçüm alanlarını, düzey seçimini ve öneriyi temizler. */
    private void formuTemizle() {
        isaretleriKaldir();
        for (int i = 0; i < vitalAlanlari.length; i++) {
            vitalAlanlari[i].clear();
        }
        for (int i = 0; i < duzeyDugmeleri.length; i++) {
            duzeyDugmeleri[i].setSelected(false);
        }
        oneriyiGizle();
    }

    /** Öneri kutusunu gizler. */
    private void oneriyiGizle() {
        oneriKutusu.setVisible(false);
        oneriKutusu.setManaged(false);
    }

    /**
     * @return seçili düğmenin triyaj kodu; hiçbiri seçili değilse Triyaj.YAPILMADI
     */
    private int seciliDuzey() {
        for (int i = 0; i < duzeyDugmeleri.length; i++) {
            if (duzeyDugmeleri[i].isSelected()) {
                return Triyaj.KIRMIZI_1 + i;
            }
        }
        return Triyaj.YAPILMADI;
    }

    /**
     * Altı ölçüm alanını okur.
     * AKIŞ:
     *   1) dolu alanlar sayılır; hiçbiri dolu değilse null döner (gözlemle triyaj),
     *   2) bir kısmı doluysa boş olanlar işaretlenir, hepsinin adıyla hata atılır,
     *   3) hepsi doluysa sayıya çevrilir (çevrilemeyen alan adıyla bildirilir),
     *   4) VitalBulgu yapıcısı değerlerin sınırlarını denetler.
     *
     * @return ölçümler; altı alanın hepsi boşsa null
     * @throws GecersizVeriHatasi alanlar kısmen doluysa, bir alan sayı değilse ya da değer
     *                            sınır dışındaysa
     */
    private VitalBulgu vitalleriOku() throws GecersizVeriHatasi {
        int doluSayisi = 0;
        for (int i = 0; i < vitalAlanlari.length; i++) {
            if (!vitalAlanlari[i].getText().trim().isEmpty()) {
                doluSayisi++;
            }
        }
        if (doluSayisi == 0) {
            return null;
        }
        if (doluSayisi < vitalAlanlari.length) {
            // Boş alanların hepsi işaretlenir ve adları virgülle sıralanır.
            String bosAlanlar = "";
            for (int i = 0; i < vitalAlanlari.length; i++) {
                if (vitalAlanlari[i].getText().trim().isEmpty()) {
                    alanIsaretle(vitalAlanlari[i], true);
                    if (!bosAlanlar.isEmpty()) {
                        bosAlanlar = bosAlanlar + ", ";
                    }
                    bosAlanlar = bosAlanlar + VITAL_ADLARI[i];
                }
            }
            throw new GecersizVeriHatasi("Vital bulgular", bosAlanlar, bosAlanlar + " boş. Ölçüm girilecekse "
                    + "altı değerin hepsi yazılmalı; gözlemle triyajda altısı da boş bırakılır");
        }
        // Sıra VITAL_ADLARI ile aynıdır: 0 ateş, 1 nabız, 2 büyük, 3 küçük tansiyon, 4 solunum, 5 SpO2.
        double olculenAtes = ondalikOku(0);
        int olculenNabiz = tamSayiOku(1);
        int buyukTansiyon = tamSayiOku(2);
        int kucukTansiyon = tamSayiOku(3);
        int olculenSolunum = tamSayiOku(4);
        int olculenSpo2 = tamSayiOku(5);
        return new VitalBulgu(olculenAtes, olculenNabiz, buyukTansiyon, kucukTansiyon, olculenSolunum, olculenSpo2);
    }

    /**
     * Alandaki metni tam sayıya çevirir.
     *
     * @param sira alanın vitalAlanlari dizisindeki sırası
     * @return okunan sayı
     * @throws GecersizVeriHatasi metin tam sayı değilse (alan adıyla)
     */
    private int tamSayiOku(int sira) throws GecersizVeriHatasi {
        String metin = vitalAlanlari[sira].getText().trim();
        try {
            return Integer.parseInt(metin);
        }
        catch (NumberFormatException ex) {
            // Java'nın istisnası, alan adını taşıyan kendi istisnamıza çevrilir.
            alanIsaretle(vitalAlanlari[sira], true);
            throw new GecersizVeriHatasi(VITAL_ADLARI[sira], metin, "tam sayı olmalı (ör. 82)");
        }
    }

    /**
     * Alandaki metni ondalıklı sayıya çevirir. Virgül de nokta da kabul edilir.
     * AKIŞ:
     *   1) metnin her karakteri for döngüsüyle denetlenir: yalnızca rakam ve en çok bir
     *      ondalık ayırıcı (virgül ya da nokta) olabilir,
     *   2) virgül noktaya çevrilir ve Double.parseDouble ile sayıya çevrilir.
     *
     * @param sira alanın vitalAlanlari dizisindeki sırası
     * @return okunan sayı
     * @throws GecersizVeriHatasi metin rakam ve tek ayırıcıdan oluşan bir sayı değilse (alan adıyla)
     */
    private double ondalikOku(int sira) throws GecersizVeriHatasi {
        String metin = vitalAlanlari[sira].getText().trim();
        // Double.parseDouble Java'ya özgü yazımları da kabul eder: "36.8d", "3.68e1", "NaN",
        // "Infinity". Hemşirenin yazım hatası sessizce bir değere dönüşmesin diye metin önce
        // yalnızca rakam ve tek ayırıcıdan oluşuyor mu diye denetlenir.
        int ayiriciSayisi = 0;
        boolean gecerli = !metin.isEmpty();
        for (int i = 0; i < metin.length(); i++) {
            char karakter = metin.charAt(i);
            if (karakter == ',' || karakter == '.') {
                ayiriciSayisi++;
            }
            else if (karakter < '0' || karakter > '9') {
                // char bir sayı kodudur; '0' ile '9' arasındaki kodlar rakamlardır.
                gecerli = false;
            }
        }
        if (!gecerli || ayiriciSayisi > 1) {
            alanIsaretle(vitalAlanlari[sira], true);
            throw new GecersizVeriHatasi(VITAL_ADLARI[sira], metin, "sayı olmalı (ör. 36,8)");
        }
        // Türkçede ondalık ayırıcı virgüldür; Double.parseDouble yalnızca noktayı tanır.
        String noktali = metin.replace(',', '.');
        try {
            return Double.parseDouble(noktali);
        }
        catch (NumberFormatException ex) {
            // Yukarıdaki denetimden yalnızca "," ya da "." tek başına geçer; o da sayı değildir.
            alanIsaretle(vitalAlanlari[sira], true);
            throw new GecersizVeriHatasi(VITAL_ADLARI[sira], metin, "sayı olmalı (ör. 36,8)");
        }
    }

    /**
     * Çekirdeğin bildirdiği alan adına göre ölçüm alanını işaretler.
     *
     * @param alanAdi GecersizVeriHatasi.getAlanAdi() değeri
     */
    private void vitalAlaniIsaretle(String alanAdi) {
        for (int i = 0; i < VITAL_ADLARI.length; i++) {
            if (VITAL_ADLARI[i].equals(alanAdi)) {
                alanIsaretle(vitalAlanlari[i], true);
            }
        }
        // VitalBulgu, küçük tansiyon büyükten küçük değilse "Tansiyon" adıyla bildirir.
        if ("Tansiyon".equals(alanAdi)) {
            alanIsaretle(sistolik, true);
            alanIsaretle(diyastolik, true);
        }
    }

    /** Ölçüm alanlarındaki kırmızı çerçeveleri kaldırır. */
    private void isaretleriKaldir() {
        for (int i = 0; i < vitalAlanlari.length; i++) {
            alanIsaretle(vitalAlanlari[i], false);
        }
    }
}
