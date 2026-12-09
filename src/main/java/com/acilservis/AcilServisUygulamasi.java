package com.acilservis;

import com.acilservis.arayuz.Bicim;
import com.acilservis.arayuz.EkranGoruntusu;
import com.acilservis.arayuz.FontSecici;
import com.acilservis.arayuz.GirisDenetleyici;
import com.acilservis.arayuz.OlcekliKok;
import com.acilservis.arayuz.Oturum;
import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

/*
 * DOSYA  : AcilServisUygulamasi.java
 * GÖREVİ : JavaFX uygulamasının kendisidir. Açılırken verileri okur (veri klasörünü yazmak için
 *          kilitler), pencereyi (Stage) açıp oturum açma ekranını (Scene) gösterir, kapanırken
 *          verileri kaydeder ve veri klasörünün kilidini bırakır (AcilServisYonetimi.kapat).
 * KAVRAM : Kalıtım  -> bu sınıf Application sınıfından türer (extends)   Slide02 s.3
 * KAVRAM : Override -> init, start ve stop üst sınıftan yeniden yazılır  Slide02 s.21-23
 * KAVRAM : JavaFX yaşam döngüsü: init -> start -> stop; labdaki açıklamayla init "pencere
 *          gösterilmeden önce veriyi getirme", stop "kapanmadan önce veriyi kaydetme" yeridir
 *                                                                        NYP_JavaFx s.7
 * KAVRAM : Çoklu catch, özelden genele                                   Slide03 s.18-19
 * KAVRAM : finally -> kapanışta kayıt başarısız olsa da kilit bırakılır  Slide03 s.24
 * KAVRAM : İç sınıf -> KapanisKancasi, dış sınıfın geciciKlasor alanını kullanır  Slide05 s.18-22
 * İLİŞKİ : giris.fxml / GirisDenetleyici (ilk ekran; kilit ve yükleme uyarılarını o gösterir),
 *          AnaPencereDenetleyici (oturumdan sonra), Oturum (tek AcilServisYonetimi nesnesi burada
 *          oluşturulup oraya konur), FontSecici (yazı tipi), OlcekliKok (yazı boyutu, Ctrl + artı /
 *          eksi / 0), EkranGoruntusu (yalnızca ekran görüntüsü kipinde), Baslatici ("sunum" argümanı).
 *
 * ÜÇ ÇALIŞMA KİPİ:
 *   1) NORMAL: "veri" klasörü kullanılır. Klasör başka bir programda yazmak için açıksa
 *      (VeriKilitliHatasi) program kayıt yapmadan açılır; giriş ekranı kilidin sahibini, zamanını
 *      ve kilit dosyasının yolunu gösterir, "Yalnızca çık" ya da kilit eskiyse açık onayla
 *      "Kilidi devral" sunar.
 *   2) SUNUM KİPİ: program "sunum" argümanıyla (java -jar ... sunum, Baslatici) ya da
 *      -Dsunum=true ile başlatılır. Sistemin geçici klasöründe YENİ bir klasör açılır,
 *      AcilServisYonetimi.sunumVerisiOlustur onu her seferinde aynı görünen bir nöbetle doldurur ve
 *      program o klasörle çalışır. Gerçek "veri" klasörüne hiç dokunulmaz. Giriş ekranının sol
 *      şeridinde, ana pencerenin alt çubuğunda ve pencere başlığında sürekli "SUNUM KİPİ: geçici
 *      veri" yazar. Kapanırken kapat() çağrılır ve geçici klasör içindekilerle birlikte silinir:
 *      sunumda yapılan değişiklikler saklanmaz.
 *   3) EKRAN GÖRÜNTÜSÜ KİPİ: -Dekran.goruntusu=dosya.png ile başlatılır; sunum kipi gibi geçici
 *      klasörle çalışır, istenen ekranı ve durumu hazırlar, görüntüyü yazıp kapanır. Ayarların
 *      ve durum adlarının tam listesi EkranGoruntusu sınıfının başında yazılıdır.
 * NEDEN  : Program pencereden değil de IntelliJ'in Stop düğmesiyle ya da konsolda Ctrl+C ile
 *          durdurulursa JavaFX stop() metodunu çağırmaz; veri.kilit klasörde kalır ve sonraki açılış
 *          klasörü "başka bir programda açık" sanardı. Bu yüzden init() bir kapanış kancası
 *          (KapanisKancasi) kaydeder: Java kapanırken kilidi bırakır ve geçici klasörü siler.
 * NEDEN  : Pencere ekrana sığacak boyutta açılır (pencereBoyutu): 1366x768 dizüstünde ya da
 *          projektörde 800 piksellik pencerenin altı ekranın dışında kalıyordu.
 */
public class AcilServisUygulamasi extends Application {

    /** Pencerenin genişliği ve yüksekliği; FXML'deki boyutla aynı tutulur (NYP_JavaFx s.16 notu). */
    private static final int GENISLIK = 1280;
    private static final int YUKSEKLIK = 800;

    /** Pencerenin en küçük boyutu; ekranlar en az bu boyuta göre tasarlandı. */
    private static final int EN_KUCUK_GENISLIK = 1024;
    private static final int EN_KUCUK_YUKSEKLIK = 700;

    /** Pencerenin başlık çubuğu ve kenarları için ayrılan yükseklik (sahnenin dışındadır). */
    private static final int PENCERE_CERCEVESI = 40;

    /** Sunum kipini açan program argümanı ve -D ayarının adı. */
    public static final String SUNUM = "sunum";

    /** Sunum ya da ekran görüntüsü kipindeki geçici veri klasörü; normal çalışmada null. */
    private File geciciKlasor;

    /**
     * Pencere gösterilmeden ÖNCE bir kez çalışır.
     * AKIŞ:
     *   0) kapanış kancası kaydedilir (KapanisKancasi),
     *   1) yazı tipleri yüklenir, kip belirlenir (Oturum'a yazılır),
     *   2) AcilServisYonetimi oluşturulur: normalde "veri" klasörüyle, sunum ya da ekran görüntüsü
     *      kipinde sunum verisiyle doldurulmuş yeni bir geçici klasörle; Oturum'a konur,
     *   3) veriyiAc veri klasörünü kilitler ve dosyaları okur; sorun çıkarsa nedeni Oturum'a
     *      yazılır, oturum açma ekranı onu gösterir.
     */
    @Override
    public void init() throws Exception {
        super.init();
        System.out.println("init: uygulama hazırlanıyor");
        // Program Stop düğmesiyle ya da Ctrl+C ile durdurulsa da kilit bırakılsın (bkz. NEDEN).
        Runtime.getRuntime().addShutdownHook(new KapanisKancasi());
        // Yazı tipleri pencere açılmadan önce yüklenir; denetleyiciler hangi ailenin
        // seçildiğini FontSecici'den öğrenir.
        FontSecici.yukle();
        Oturum.setEkranGoruntusuKipi(EkranGoruntusu.kipMi());
        Oturum.setSunumKipi(sunumKipiMi());

        AcilServisYonetimi yonetim;
        if (Oturum.isSunumKipi() || Oturum.isEkranGoruntusuKipi()) {
            geciciKlasor = new File(System.getProperty("java.io.tmpdir"),
                    "acil-servis-sunum-" + System.currentTimeMillis());
            yonetim = new AcilServisYonetimi(geciciKlasor);
            if (!geciciKlasoruDoldur()) {
                Oturum.setYonetim(yonetim);
                return;
            }
        }
        else {
            yonetim = new AcilServisYonetimi();
        }
        Oturum.setYonetim(yonetim);
        veriyiAc(yonetim, EkranGoruntusu.eskiKilidiDevralsinMi());
    }

    /**
     * Pencereyi kurar ve oturum açma ekranını gösterir. JavaFX bu metodu init'ten sonra
     * kendisi çağırır.
     *
     * @param stage JavaFX'in hazırlayıp verdiği ana pencere
     * @throws IOException FXML dosyası bulunamaz ya da okunamazsa
     */
    @Override
    public void start(Stage stage) throws IOException {
        // AKIŞ 1: oturum açma ekranının FXML dosyası yüklenir; yükleme sırasında denetleyici
        //         (GirisDenetleyici) oluşturulur ve @FXML alanları doldurulur.
        FXMLLoader fxmlLoader = new FXMLLoader(
                AcilServisUygulamasi.class.getResource("arayuz/" + GirisDenetleyici.FXML_DOSYASI));
        Parent girisEkrani = fxmlLoader.load();
        // Rapor klasörünü dosya yöneticisinde açmak için (bkz. Oturum.klasoruAc).
        Oturum.setHostServices(getHostServices());

        // AKIŞ 2: Sahne kurulur. Kök öğe OlcekliKok'tur (yazı boyutu); yazı tipi de orada
        //         uygulanır (Frutiger kuruluysa o, değilse gömülü Hind). Ctrl + artı / eksi / 0
        //         bütün sahnede dinlenir.
        if (Oturum.isEkranGoruntusuKipi()) {
            EkranGoruntusu.yaziBoyutunuAyarla();
        }
        //         Boyut ekrana göre seçilir (pencereBoyutu): büyük ekranda 1280x800.
        double[] boyut = pencereBoyutu();
        Scene scene = OlcekliKok.sahneOlustur(girisEkrani, boyut[0], boyut[1], true);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, new OlcekliKok.YaziBoyutuKisayolu(scene));

        // AKIŞ 3: Pencerenin başlığı, içeriği ve en küçük boyutu ayarlanıp gösterilir.
        String baslik = "Acil Servis Yönetim Sistemi";
        if (Oturum.isSunumKipi()) {
            baslik = baslik + " (sunum kipi: geçici veri)";
        }
        stage.setTitle(baslik);
        stage.setScene(scene);
        // En küçük boyut ekrandan büyük olamaz; yoksa küçük ekranda pencere yine taşardı.
        stage.setMinWidth(Math.min(EN_KUCUK_GENISLIK, boyut[0]));
        stage.setMinHeight(Math.min(EN_KUCUK_YUKSEKLIK, boyut[1] + PENCERE_CERCEVESI));
        stage.show();

        // AKIŞ 4: Ekran görüntüsü kipindeyse istenen ekran hazırlanır ve dosyaya yazılır.
        if (Oturum.isEkranGoruntusuKipi()) {
            EkranGoruntusu.hazirlaVeAl(stage, scene, fxmlLoader.getController());
        }
    }

    /**
     * Pencere kapanırken (ya da "Yalnızca çık" ile) bir kez çalışır. Labdaki açıklama:
     * "uygulama kapanmadan önce yapılacak işler, veritabanına veri eklemek".
     * AKIŞ:
     *   1) açık ana pencere varsa saatini durdurur ve dinleyicisini çıkarır (dinleyiciCikar),
     *   2) veri bu programda yazmaya açıksa oturum kapanır ve son bir kayıt yapılır,
     *   3) finally: kayıt başarısız olsa da kapat() kilidi bırakır; sunum ya da ekran görüntüsü
     *      kipindeyse geçici klasör silinir.
     */
    @Override
    public void stop() throws Exception {
        System.out.println("stop: uygulama kapanıyor");
        if (Oturum.getAnaPencere() != null) {
            Oturum.getAnaPencere().kapanirkenTemizle();
        }
        AcilServisYonetimi yonetim = Oturum.getYonetim();
        try {
            // Kilit başka bir programdaysa ya da veri okunamadıysa kayıt yapılmaz; yoksa bellekteki
            // boş listeler dosyaların üzerine yazılırdı.
            if (yonetim != null && yonetim.isYazmayaAcik()) {
                yonetim.cikisYap();
                // Her işlem zaten kaydedildi; bu son kayıt, kapanırken bir şey kaybolmasın diye.
                yonetim.veriyiKaydet();
            }
        }
        catch (VeriDosyasiHatasi ex) {
            System.out.println("Veriler kaydedilemedi: " + ex.getMessage());
        }
        finally {
            if (yonetim != null) {
                // Kilit bırakılmazsa bir sonraki açılış klasörü "başka programda açık" sanar.
                yonetim.kapat();
            }
            EkranGoruntusu.kapat();
            if (geciciKlasor != null) {
                sil(geciciKlasor);
                System.out.println("Geçici veri klasörü silindi: " + !geciciKlasor.exists());
            }
        }
        super.stop();
    }

    /**
     * Pencerenin sahne boyutunu ekrana göre seçer. Ekran yeterince büyükse 1280x800 olur; küçük
     * dizüstünde ya da projektörde (ör. 1366x768, görev çubuğuyla kullanılabilir yükseklik
     * yaklaşık 728 piksel) kullanılabilir alana sığacak kadar küçülür. Sığmayan kısım ekranın
     * kaydırma çubuğuyla görülür; pencerenin altı ekranın dışında kalmaz.
     * SLAYT DIŞI: Screen ve Rectangle2D (javafx.stage, javafx.geometry); ekranın görev çubuğu
     * dışında kalan alanını (getVisualBounds) öğrenmek için.
     *
     * @return {genişlik, yükseklik} piksel olarak
     */
    private static double[] pencereBoyutu() {
        Rectangle2D alan = Screen.getPrimary().getVisualBounds();
        double genislik = Math.min(GENISLIK, alan.getWidth());
        double yukseklik = Math.min(YUKSEKLIK, alan.getHeight() - PENCERE_CERCEVESI);
        double[] boyut = {genislik, yukseklik};
        return boyut;
    }

    /**
     * Veri klasörünü yazmak için açar ve okur; sorun çıkarsa nedenini Oturum'a yazar.
     *
     * @param yonetim          açılacak sistem
     * @param eskiKilidiDevral true ise eski kilit devralınır (yalnızca ekran görüntüsü kipinin
     *                         "uyarili" durumunda; normalde kullanıcı giriş ekranında açıkça seçer)
     */
    private static void veriyiAc(AcilServisYonetimi yonetim, boolean eskiKilidiDevral) {
        try {
            yonetim.veriyiYukle(eskiKilidiDevral);
        }
        // Çoklu catch, özelden genele: VeriKilitliHatasi, VeriDosyasiHatasi'nın alt sınıfıdır,
        // bu yüzden önce yazılır (Slide03 s.18-19).
        catch (VeriKilitliHatasi ex) {
            Oturum.setKilitHatasi(ex);
            System.out.println("Veri klasörü kilitli: " + ex.getMessage());
        }
        catch (VeriDosyasiHatasi ex) {
            // Kilit dosyası yazılamadıysa sorun okumak değil, klasöre yazma iznidir (ör. JAR
            // "Program Files" gibi yazılamayan bir klasörden açıldı).
            if (VeriKilidi.DOSYA_ADI.equals(ex.getDosyaAdi())) {
                Oturum.setYuklemeHatasi("Veri klasörüne yazılamıyor, program kayıt yapmadan açıldı. "
                        + Bicim.cumleBitir(ex.getMessage()) + " Programı yazılabilir bir klasöre (ör. Belgeler) "
                        + "taşıyıp oradan açın.");
            }
            else {
                Oturum.setYuklemeHatasi("Veri dosyaları okunamadı, program kayıt yapmadan açıldı. "
                        + Bicim.cumleBitir(ex.getMessage()));
            }
            System.out.println("Veri dosyaları açılamadı: " + ex.getMessage());
        }
        catch (GecersizVeriHatasi ex) {
            Oturum.setYuklemeHatasi("Veriler hazırlanamadı: " + Bicim.cumleBitir(ex.getMessage()));
            System.out.println("Veriler hazırlanamadı: " + ex.getMessage());
        }
    }

    /**
     * Sunum ya da ekran görüntüsü kipinde geçici klasörü sunum verisiyle doldurur.
     *
     * @return doldurulduysa true; doldurulamadıysa false (neden Oturum'a yazılır)
     */
    private boolean geciciKlasoruDoldur() {
        try {
            if (Oturum.isEkranGoruntusuKipi()) {
                EkranGoruntusu.klasorHazirla(geciciKlasor);
            }
            else {
                int eklenen = AcilServisYonetimi.sunumVerisiOlustur(geciciKlasor);
                System.out.println("Sunum kipi: " + eklenen + " başvuru, " + geciciKlasor.getAbsolutePath());
            }
            return true;
        }
        catch (AcilServisHatasi ex) {
            Oturum.setYuklemeHatasi("Sunum verisi hazırlanamadı: " + Bicim.cumleBitir(ex.getMessage()));
        }
        catch (IOException ex) {
            Oturum.setYuklemeHatasi("Ekran görüntüsü verisi hazırlanamadı: " + Bicim.cumleBitir(ex.getMessage()));
        }
        return false;
    }

    /**
     * @return program "sunum" argümanıyla ya da -Dsunum=true ile başlatıldıysa true
     */
    private boolean sunumKipiMi() {
        // getRaw(): komut satırı argümanlarının listesi (main'e gelen args).
        return Boolean.getBoolean(SUNUM) || getParameters().getRaw().contains(SUNUM);
    }

    /**
     * Dosyayı siler; klasörse önce içindekileri siler (File.delete boş olmayan klasörü
     * silmez). Metot iç klasörler için kendisini çağırır.
     * SLAYT DIŞI: özyineleme (metodun kendini çağırması); klasörlerin kaç düzey iç içe
     * olduğu önceden bilinmediği için (yedekler/yedek-.../hastalar.txt, raporlar/...) sabit
     * sayıda iç içe for döngüsü yetmez.
     *
     * @param dosya silinecek dosya ya da klasör
     */
    private static void sil(File dosya) {
        // listFiles(), dosya bir klasör değilse null döndürür (Slide03 s.43-46'daki File metotları).
        File[] icindekiler = dosya.listFiles();
        if (icindekiler != null) {
            for (int i = 0; i < icindekiler.length; i++) {
                sil(icindekiler[i]);
            }
        }
        dosya.delete();
    }

    /**
     * Java kapanırken çalışan iş parçacığı. Program pencereden kapatılınca stop() kilidi zaten
     * bırakmış ve geçici klasörü silmiştir; o zaman bu sınıf bir şey yapmaz. Program Stop düğmesiyle
     * ya da Ctrl+C ile durdurulursa stop() çağrılmaz; kilidi ve geçici klasörü bu sınıf temizler.
     * Görev Yöneticisi'nden "görevi sonlandır" ya da elektrik kesilmesi kancayı da çalıştırmaz; o
     * durumda giriş ekranının kilit kartında yazdığı gibi veri.kilit dosyası elle silinir.
     * SLAYT DIŞI: Thread ve Runtime.addShutdownHook; Java'nın kapanışında kod çalıştırmanın yolu.
     * Kaydetme yapılmaz: her işlem zaten anında kaydedildi; yalnızca kilit bırakılır.
     */
    private class KapanisKancasi extends Thread {

        /** Kilit hâlâ bu programdaysa bırakır, geçici klasör duruyorsa siler. */
        @Override
        public void run() {
            AcilServisYonetimi yonetim = Oturum.getYonetim();
            if (yonetim != null && yonetim.isYazmayaAcik()) {
                yonetim.kapat();
                System.out.println("Kapanış: veri kilidi bırakıldı");
            }
            // geciciKlasor dış sınıfın alanıdır; iç sınıf ona doğrudan ulaşır (Slide05 s.18-22).
            if (geciciKlasor != null && geciciKlasor.exists()) {
                sil(geciciKlasor);
            }
        }
    }

    /**
     * JavaFX uygulamasını başlatır; launch() sırasıyla init, start ve (kapanışta) stop'u çağırır.
     *
     * @param args komut satırı argümanları; "sunum" sunum kipini açar
     */
    public static void main(String[] args) {
        launch(args);
    }
}
