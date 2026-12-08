package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.site.SiteDuyurusu;
import com.acilservis.yonetim.OrnekVeriUretici;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : YonetimDenetleyici.java
 * GÖREVİ : "Yönetim" ekranının denetleyicisidir (yönetici). Veri dosyalarının bilgisini
 *          gösterir, yedek alır, günlük raporu veri klasörüne yazar, işlem günlüğünü en yeni
 *          kayıt üstte olacak biçimde listeler, örnek veri üretir ve projenin sitesindeki
 *          duyuruyu okur.
 * KAVRAM : File sınıfı -> rapor dosyasının yolu File nesnesiyle kurulur, getAbsolutePath()
 *          ile gösterilir                                               Slide03 s.43-46
 * KAVRAM : Web'den okuma -> SiteDuyurusu, URL ve Scanner ile duyuru dosyasını okur  Slide03 s.52-53
 * KAVRAM : Integer.parseInt ve NumberFormatException                   NYP_4 s.5-8
 * KAVRAM : String.split -> günlük satırı ";" işaretinden parçalanır (veri paketindeki
 *          depoların dosya satırını okuma biçimiyle aynı)
 * KAVRAM : GregorianCalendar ile tarihin parçalarını okuma              Slide04 s.12-16
 * KAVRAM : ArrayList'i sondan başa dolaşan for döngüsü (en yeni kayıt üstte)  Slide01 s.81-88
 * KAVRAM : Çoklu catch; özel türler genel türden (AcilServisHatasi) önce   Slide03 s.18-19, NYP_4 s.4
 * SLAYT DIŞI: GridPane ve ListView (nedeni yonetim.fxml'de), initialize() (nedeni
 *          EkranDenetleyici'de).
 * İLİŞKİ : yonetim.fxml (görünüm), AcilServisYonetimi (dosyaBilgileri, yedekAl,
 *          getSonYedekKlasoru, gunlukRaporYaz, islemGunluguOku, getVeriKlasoru),
 *          OrnekVeriUretici (sistemiDoldur), SiteDuyurusu ve WebOkuyucu (site paketi)
 * NEDEN  : Duyuru ayrı bir iş parçacığında okunmaz; ders iş parçacıklarını kapsamıyor.
 *          Bunun yerine WebOkuyucu bağlanma ve okuma için kısa bir zaman aşımı koyar; site
 *          yanıt vermezse pencere en çok bu süre kadar bekler, sonra sonuç etiketine
 *          duyurunun alınamadığı yazılır.
 * NEDEN  : "Denetleyici dosya biçimini bilmez" kuralının bilerek bırakılmış iki istisnası var,
 *          çünkü çekirdekte gösterime hazır bir karşılık yok:
 *          (1) islemGunluguOku dosyadaki satırları olduğu gibi verir; gunluguYaz ve
 *          gunlukSatiri, IslemGunlugu'nun satır biçimini ("# " ile başlık, "zaman;kullanıcı;mesaj")
 *          burada da bilir. Biçim IslemGunlugu'nda değişirse bu iki metot da değişmelidir.
 *          (2) gunlukRaporYaz(File) raporun nereye yazılacağını çağırana bırakır; dosyanın adı
 *          (gunluk-rapor-yyyy-aa-gg.txt) ve yeri (veri klasörü) onRaporYazClick'te seçilir.
 *          Dosyaya yazan yine çekirdektir; ekran yalnızca File nesnesini kurar.
 */
public class YonetimDenetleyici extends EkranDenetleyici {

    /** Örnek veri üretiminde bir seferde izin verilen en çok başvuru sayısı. */
    private static final int EN_COK_ORNEK = 50;

    @FXML
    private Label veriKlasoru;

    @FXML
    private GridPane dosyaTablosu;

    @FXML
    private TextField ornekSayisi;

    @FXML
    private Label ornekSonucu;

    @FXML
    private Label gunlukSayisi;

    @FXML
    private ListView<String> gunlukListesi;

    @FXML
    private Label duyuruMetni;

    @FXML
    private Label duyuruSonucu;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: dosya bilgileri ve işlem günlüğü
     * çekirdekten alınıp yazılır. Duyuru, ağa çıkmak gerektiği için yalnızca düğmeyle okunur.
     */
    @FXML
    public void initialize() {
        veriKlasoru.setText(getYonetim().getVeriKlasoru().getAbsolutePath());
        dosyaBilgileriniYaz();
        gunluguYaz();
        duyuruMetni.setText("Duyurular henüz denetlenmedi.");
    }

    /**
     * AKIŞ: "Yedek al" düğmesine basılınca
     *   1) AcilServisYonetimi.yedekAl() çağrılır; çekirdek yönetici yetkisini denetler,
     *      VeriYedekleyici veri dosyalarını tarihli bir klasöre kopyalar, günlüğe yazar,
     *   2) kopyalanan dosya sayısı ve yedek klasörünün yolu mavi mesajla gösterilir,
     *   3) dosya bilgileri ve günlük yenilenir.
     * FXML'deki onAction="#onYedekAlClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYedekAlClick() {
        try {
            int kopyalanan = getYonetim().yedekAl();
            File klasor = getYonetim().getSonYedekKlasoru();
            // Yedek klasörü veri klasörünün içindeki "yedekler" klasöründedir; tam yol yerine
            // kısa yol yazılır, veri klasörünün yeri kartın başlığında görünür.
            basariGoster(kopyalanan + " dosya yedeklendi: " + klasor.getParentFile().getName() + "/" + klasor.getName());
            dosyaBilgileriniYaz();
            gunluguYaz();
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Yedek alınamadı: " + ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Günlük rapor yaz" düğmesine basılınca
     *   1) veri klasöründe "gunluk-rapor-yyyy-aa-gg.txt" adlı bir File nesnesi kurulur
     *      (aynı gün yeniden yazılırsa dosyanın üzerine yazılır),
     *   2) AcilServisYonetimi.gunlukRaporYaz(dosya) çağrılır; çekirdek özet sayıları, bütün
     *      personeli ve bugünkü başvuruları PrintWriter ile dosyaya yazar, yazılan kayıt
     *      sayısını döndürür,
     *   3) dosyanın tam yolu mavi mesajla gösterilir; günlük yenilenir.
     * FXML'deki onAction="#onRaporYazClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onRaporYazClick() {
        File hedef = new File(getYonetim().getVeriKlasoru(), "gunluk-rapor-" + dosyaTarihi(new Date()) + ".txt");
        try {
            int kayit = getYonetim().gunlukRaporYaz(hedef);
            basariGoster("Günlük rapor yazıldı (" + kayit + " kayıt): " + hedef.getAbsolutePath());
            gunluguYaz();
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Rapor yazılamadı: " + ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Örnek veri üret" düğmesine basılınca
     *   1) başvuru sayısı Integer.parseInt ile okunur; sayı değilse ya da 1-50 dışındaysa
     *      alan işaretlenir ve söylenir,
     *   2) new OrnekVeriUretici() (her seferinde farklı veri) sistemiDoldur(yonetim, adet)
     *      ile uydurma hastaları farklı aşamalarda sisteme ekler; çekirdek yönetici doktor
     *      değilse YetkisizIslemHatasi atar,
     *   3) eklenen sayı mavi mesajla gösterilir; dosya bilgileri ve günlük yenilenir.
     * FXML'deki onAction="#onOrnekVeriClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOrnekVeriClick() {
        alanIsaretle(ornekSayisi, false);
        String metin = ornekSayisi.getText().trim();
        int adet;
        try {
            adet = Integer.parseInt(metin);
        }
        catch (NumberFormatException ex) {
            alanIsaretle(ornekSayisi, true);
            mesajYaz(ornekSonucu, "Başvuru sayısı geçersiz: tam sayı olmalı (ör. 10).", true);
            return;
        }
        if (adet < 1 || adet > EN_COK_ORNEK) {
            alanIsaretle(ornekSayisi, true);
            mesajYaz(ornekSonucu, "Başvuru sayısı geçersiz: 1 ile " + EN_COK_ORNEK + " arasında olmalı.", true);
            return;
        }
        try {
            OrnekVeriUretici uretici = new OrnekVeriUretici();
            int eklenen = uretici.sistemiDoldur(getYonetim(), adet);
            String not = "";
            if (eklenen < adet) {
                not = " " + (adet - eklenen) + " tanesi, T.C. numarası kayıtlı bir hastaya denk geldiği için atlandı.";
            }
            mesajYaz(ornekSonucu, eklenen + " örnek başvuru eklendi." + not, false);
            dosyaBilgileriniYaz();
            gunluguYaz();
        }
        catch (YetkisizIslemHatasi ex) {
            mesajYaz(ornekSonucu, ex.getMessage() + ".", true);
        }
        catch (VeriDosyasiHatasi ex) {
            mesajYaz(ornekSonucu, "Örnek veri dosyaya yazılamadı: " + ex.getMessage(), true);
        }
        catch (AcilServisHatasi ex) {
            mesajYaz(ornekSonucu, ex.getMessage(), true);
        }
    }

    /**
     * AKIŞ: günlük kartındaki "Yenile" düğmesine basılınca
     *   1) gunluguYaz() AcilServisYonetimi.islemGunluguOku()'yu yeniden çağırır,
     *   2) liste en yeni kayıt üstte olacak biçimde yeniden yazılır.
     * FXML'deki onAction="#onGunluguYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGunluguYenileClick() {
        gunluguYaz();
        dosyaBilgileriniYaz();
    }

    /**
     * AKIŞ: "Duyuruları denetle" düğmesine basılınca
     *   1) SiteDuyurusu nesnesi oluşturulur ve oku() çağrılır. WebOkuyucu adresi URL ile
     *      açar, bağlanma ve okuma için kısa bir zaman aşımı koyar, satırları Scanner ile
     *      okur. Bu sırada pencere bekler (ayrı iş parçacığı yoktur),
     *   2) okunan satırlar kartta gösterilir,
     *   3) isAlindi() false ise (adres yanlış, site kapalı, internet yok, süre doldu) sonuç
     *      etiketine siteye ulaşılamadığı kırmızıyla yazılır; program çalışmaya devam eder.
     * FXML'deki onAction="#onDuyuruDenetleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onDuyuruDenetleClick() {
        SiteDuyurusu duyuru = new SiteDuyurusu();
        ArrayList<String> satirlar = duyuru.oku();
        String metin = "";
        for (int i = 0; i < satirlar.size(); i++) {
            if (i > 0) {
                metin = metin + "\n";
            }
            metin = metin + satirlar.get(i);
        }
        if (duyuru.isAlindi()) {
            duyuruMetni.setText(metin);
            mesajYaz(duyuruSonucu, "Duyuru okundu: " + duyuru.getAdres(), false);
        }
        else {
            duyuruMetni.setText("Gösterilecek duyuru yok.");
            // SiteDuyurusu, okunamayan duyuruyu "Duyuru alınamadı (neden)" satırıyla bildirir.
            mesajYaz(duyuruSonucu, metin + ". Program çalışmaya devam ediyor; daha sonra yeniden deneyebilirsiniz.", true);
        }
    }

    /**
     * Rapor görüntüsü için: yedek alınır ki sonuç mesajı ve günlükteki yeni satır görünsün.
     * Duyuru denetlenmez; görüntü kipinde ağa çıkılmaz.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        onYedekAlClick();
    }

    // ================================================================== yardımcı metotlar

    /**
     * Veri dosyalarının bilgisini çekirdekten alıp iki sütunlu tabloya yazar. Çekirdeğin
     * satırı "hastalar.txt: 412 bayt, son değişiklik ..." biçimindedir (dosyaBilgileri'nin
     * Javadoc'unda yazılı); ilk ": " işaretinden önce dosya adı, sonrası bilgidir.
     */
    private void dosyaBilgileriniYaz() {
        dosyaTablosu.getChildren().clear();
        try {
            ArrayList<String> satirlar = getYonetim().dosyaBilgileri();
            for (int i = 0; i < satirlar.size(); i++) {
                String satir = satirlar.get(i);
                int ayrac = satir.indexOf(": ");
                String ad = satir;
                String bilgi = "";
                if (ayrac >= 0) {
                    ad = satir.substring(0, ayrac);
                    bilgi = satir.substring(ayrac + 2);
                }
                Label adEtiketi = new Label(ad);
                adEtiketi.getStyleClass().addAll("alan-adi", "kucuk-yazi");
                Label bilgiEtiketi = new Label(bilgi);
                bilgiEtiketi.getStyleClass().addAll("sayi", "kucuk-sayi");
                dosyaTablosu.add(adEtiketi, 0, i);
                dosyaTablosu.add(bilgiEtiketi, 1, i);
            }
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * İşlem günlüğünü çekirdekten alıp listeye yazar. Dosyada en eski satır en üsttedir;
     * liste sondan başa dolaşılarak en yeni kayıt en üste konur.
     */
    private void gunluguYaz() {
        // NEDEN: IslemGunlugu satır biçimi (# ile başlık, zaman;kullanıcı;mesaj) burada da
        // biliniyor; biçim değişirse bu metot ve gunlukSatiri da değişmeli (dosya başındaki NEDEN).
        gunlukListesi.getItems().clear();
        try {
            ArrayList<String> satirlar = getYonetim().islemGunluguOku();
            int kayitSayisi = 0;
            for (int i = satirlar.size() - 1; i >= 0; i--) {
                String satir = satirlar.get(i);
                // "#" ile başlayan satır, alanların sırasını anlatan başlıktır; kayıt değildir.
                if (satir.startsWith("#") || satir.trim().isEmpty()) {
                    continue;
                }
                gunlukListesi.getItems().add(gunlukSatiri(satir));
                kayitSayisi++;
            }
            gunlukSayisi.setText(kayitSayisi + " kayıt, en yenisi üstte");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("İşlem günlüğü okunamadı: " + ex.getMessage());
        }
    }

    /**
     * Günlükteki "zaman;kullanıcı;mesaj" satırını iki satırlık liste metnine çevirir.
     *
     * @param satir dosyadaki satır
     * @return üstte "08.12.2026 14:05:09 · elif", altta mesaj; parça sayısı tutmazsa satırın kendisi
     */
    private static String gunlukSatiri(String satir) {
        // split'in ikinci parametresi en çok kaç parça olacağını söyler; mesajın içinde ";"
        // olsa bile (çekirdek bunu engeller) üçüncü parça bölünmez.
        String[] parcalar = satir.split(";", 3);
        if (parcalar.length < 3) {
            return satir;
        }
        return parcalar[0] + " · " + parcalar[1] + "\n" + parcalar[2];
    }

    /**
     * @param zaman dosya adına yazılacak an
     * @return "2026-12-08" biçiminde tarih (dosya adlarında sıralanabilsin diye yıl önce)
     */
    private static String dosyaTarihi(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        // Calendar.MONTH 0'dan başlar (0 = Ocak); bu yüzden 1 eklenir.
        return takvim.get(Calendar.YEAR) + "-" + Bicim.ikiHane(takvim.get(Calendar.MONTH) + 1) + "-"
                + Bicim.ikiHane(takvim.get(Calendar.DAY_OF_MONTH));
    }
}
