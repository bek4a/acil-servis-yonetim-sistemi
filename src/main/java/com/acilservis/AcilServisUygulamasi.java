package com.acilservis;

import com.acilservis.arayuz.AnaPencereDenetleyici;
import com.acilservis.arayuz.EkranDenetleyici;
import com.acilservis.arayuz.FontSecici;
import com.acilservis.arayuz.GirisDenetleyici;
import com.acilservis.arayuz.Oturum;
import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.OrnekVeriUretici;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/*
 * DOSYA  : AcilServisUygulamasi.java
 * GÖREVİ : JavaFX uygulamasının kendisidir. Açılırken verileri okur, pencereyi (Stage) açıp
 *          oturum açma ekranını (Scene) gösterir, kapanırken verileri kaydeder ve veri
 *          klasörünün kilidini bırakır (AcilServisYonetimi.kapat).
 * KAVRAM : Kalıtım  -> bu sınıf Application sınıfından türer (extends)   Slide02 s.3
 * KAVRAM : Override -> init, start ve stop üst sınıftan yeniden yazılır  Slide02 s.21-23
 * KAVRAM : JavaFX yaşam döngüsü: init -> start -> stop; labdaki açıklamayla init "pencere
 *          gösterilmeden önce veriyi getirme", stop "kapanmadan önce veriyi kaydetme" yeridir
 *                                                                        NYP_JavaFx s.7
 * KAVRAM : Çoklu catch, özelden genele                                   Slide03 s.18-19
 * İLİŞKİ : giris.fxml / GirisDenetleyici (ilk ekran), AnaPencereDenetleyici (oturumdan sonra),
 *          Oturum (tek AcilServisYonetimi nesnesi burada oluşturulup oraya konur),
 *          FontSecici (yazı tipini seçer), OrnekVeriUretici (yalnızca ekran görüntüsü kipinde)
 *
 * EKRAN GÖRÜNTÜSÜ KİPİ (rapordaki görüntüler için):
 *   java -Dekran.goruntusu=ozet.png -Dekran.adi=ozet ... com.acilservis.AcilServisUygulamasi
 *   1) Gerçek "veri" klasörüne HİÇ dokunulmaz: geçici bir klasör açılır, OrnekVeriUretici
 *      sabit tohumla (her seferinde aynı uydurma veri) onu doldurur.
 *   2) ekran.adi "giris" ise oturum açma ekranı, değilse o ekrana uygun kullanıcıyla oturum
 *      açılıp ana pencerede "<ekran.adi>.fxml" açılır (ör. ozet -> ozet.fxml).
 *   3) Ekranın ekranGoruntusuIcinHazirla() metodu anlamlı bir durum hazırlar.
 *   4) Görüntü PNG olarak yazılır, uygulama kapanır, geçici klasör silinir.
 */
public class AcilServisUygulamasi extends Application {

    /** Pencerenin genişliği ve yüksekliği; FXML'deki boyutla aynı tutulur (NYP_JavaFx s.16 notu). */
    private static final int GENISLIK = 1280;
    private static final int YUKSEKLIK = 800;

    /** Ekran görüntüsü kipinde örnek veri üreticisinin tohumu; aynı tohum hep aynı veriyi verir. */
    private static final long ORNEK_VERI_TOHUMU = 2005;

    /** Ekran görüntüsü kipinde üretilecek örnek başvuru sayısı. */
    private static final int ORNEK_BASVURU_SAYISI = 30;

    /**
     * Veriler sorunsuz okunduysa true. Okunamadıysa stop() kaydetmez; yoksa bellekteki boş
     * listeler dosyaların üzerine yazılır ve okunamayan veriler tamamen silinirdi.
     */
    private boolean veriYuklendi = false;

    /** Ekran görüntüsü kipindeki geçici veri klasörü; normal çalışmada null. */
    private File geciciKlasor;

    /**
     * Pencere gösterilmeden ÖNCE bir kez çalışır.
     * AKIŞ:
     *   1) yazı tipleri yüklenir,
     *   2) AcilServisYonetimi oluşturulur (normalde "veri" klasörüyle, ekran görüntüsü
     *      kipinde geçici klasörle) ve Oturum'a konur,
     *   3) veriyiYukle() veri klasörünü kilitler ve dosyaları okur; klasör başka bir programda
     *      açıksa ya da dosyalar okunamazsa mesaj Oturum'a yazılır, oturum açma ekranı onu
     *      gösterir ve program kayıt yapmadan açılır,
     *   4) ekran görüntüsü kipindeyse örnek veri eklenir.
     */
    @Override
    public void init() throws Exception {
        super.init();
        System.out.println("init: uygulama hazırlanıyor");
        // Yazı tipleri pencere açılmadan önce yüklenir; denetleyiciler hangi ailenin
        // seçildiğini FontSecici'den öğrenir.
        FontSecici.yukle();

        AcilServisYonetimi yonetim;
        if (ekranGoruntusuKipiMi()) {
            geciciKlasor = new File(System.getProperty("java.io.tmpdir"),
                    "acil-servis-ekran-" + System.currentTimeMillis());
            yonetim = new AcilServisYonetimi(geciciKlasor);
        }
        else {
            yonetim = new AcilServisYonetimi();
        }
        Oturum.setYonetim(yonetim);

        try {
            yonetim.veriyiYukle();
            veriYuklendi = true;
            if (ekranGoruntusuKipiMi()) {
                ornekVeriEkle(yonetim);
            }
        }
        // Çoklu catch, özelden genele: VeriKilitliHatasi, VeriDosyasiHatasi'nın alt sınıfıdır,
        // bu yüzden önce yazılır (Slide03 s.18-19).
        catch (VeriKilitliHatasi ex) {
            Oturum.setYuklemeHatasi("Veri klasörü başka bir programda açık, program kayıt yapmadan açıldı. "
                    + cumleBitir(ex.getMessage()));
            System.out.println("Veri klasörü kilitli: " + ex.getMessage());
        }
        catch (VeriDosyasiHatasi ex) {
            Oturum.setYuklemeHatasi("Veri dosyaları okunamadı, program kayıt yapmadan açıldı. "
                    + cumleBitir(ex.getMessage()));
            System.out.println("Veri dosyaları okunamadı: " + ex.getMessage());
        }
        catch (AcilServisHatasi ex) {
            Oturum.setYuklemeHatasi("Veriler hazırlanamadı: " + cumleBitir(ex.getMessage()));
            System.out.println("Veriler hazırlanamadı: " + ex.getMessage());
        }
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
        Scene scene = new Scene(fxmlLoader.load(), GENISLIK, YUKSEKLIK);

        // AKIŞ 2: Yazı tipi seçilir. Bilgisayarda Frutiger kuruluysa o, değilse
        //         projeye gömülü Hind kullanılır.
        FontSecici.uygula(scene);

        // AKIŞ 3: Pencerenin başlığı, içeriği ve en küçük boyutu ayarlanıp gösterilir.
        stage.setTitle("Acil Servis Yönetim Sistemi");
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(700);
        stage.show();

        // AKIŞ 4: Ekran görüntüsü kipindeyse istenen ekran hazırlanır ve dosyaya yazılır.
        if (ekranGoruntusuKipiMi()) {
            String ekranAdi = System.getProperty("ekran.adi", "giris");
            EkranDenetleyici ekran;
            if (ekranAdi.equals("giris")) {
                ekran = fxmlLoader.getController();
            }
            else {
                ekran = ekraniAc(scene, ekranAdi);
            }
            if (ekran != null) {
                // Yeni yüklenen ekran henüz hiç yerleştirilmedi: içerik alanı (ScrollPane) onu
                // ancak ilk çizimde sahneye bağlar. Ekran örnek seçim yapmadan önce yerleşim
                // hemen yaptırılır; yoksa ör. listedeki seçili satıra kaydırma yanlış hesaplanır.
                // SLAYT DIŞI: applyCss ve layout; JavaFX'in bir sonraki çizimde yapacağı işi
                // o anda yaptırır.
                scene.getRoot().applyCss();
                scene.getRoot().layout();
                ekran.ekranGoruntusuIcinHazirla();
            }
            ekranGoruntusuAlVeKapat(scene, System.getProperty("ekran.goruntusu"));
        }
    }

    /**
     * Pencere kapanırken bir kez çalışır: açık oturum kapatılır, veriler kaydedilir ve veri
     * kilidi bırakılır. Labdaki açıklama: "uygulama kapanmadan önce yapılacak işler,
     * veritabanına veri eklemek".
     */
    @Override
    public void stop() throws Exception {
        System.out.println("stop: uygulama kapanıyor");
        AcilServisYonetimi yonetim = Oturum.getYonetim();
        if (yonetim != null && veriYuklendi) {
            yonetim.cikisYap();
            try {
                // Her işlem zaten kaydedildi; bu son kayıt, kapanırken bir şey kaybolmasın diye.
                yonetim.veriyiKaydet();
            }
            catch (VeriDosyasiHatasi ex) {
                System.out.println("Veriler kaydedilemedi: " + ex.getMessage());
            }
        }
        if (yonetim != null) {
            // Kilit bırakılmazsa bir sonraki açılış klasörü "başka programda açık" sanar.
            yonetim.kapat();
        }
        if (geciciKlasor != null) {
            geciciKlasoruSil();
        }
        super.stop();
    }

    /**
     * Mesajın sonunda nokta yoksa ekler (istisna mesajları noktasız yazılır).
     *
     * @param mesaj istisnanın mesajı
     * @return noktayla biten cümle
     */
    private static String cumleBitir(String mesaj) {
        if (mesaj == null || mesaj.endsWith(".")) {
            return mesaj;
        }
        return mesaj + ".";
    }

    // ================================================================== ekran görüntüsü kipi

    /** @return uygulama -Dekran.goruntusu=... ile başlatıldıysa true */
    private static boolean ekranGoruntusuKipiMi() {
        return System.getProperty("ekran.goruntusu") != null;
    }

    /**
     * Geçici veri klasörünü sabit tohumlu örnek veriyle doldurur. Örnek veriyi yalnızca
     * yönetici doktor ekleyebildiği için "elif" ile oturum açılır, iş bitince kapatılır.
     *
     * @param yonetim doldurulacak sistem
     * @throws AcilServisHatasi oturum açılamazsa ya da veri eklenemezse
     */
    private void ornekVeriEkle(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.girisYap("elif", "1234");
        OrnekVeriUretici uretici = new OrnekVeriUretici(ORNEK_VERI_TOHUMU);
        int eklenen = uretici.sistemiDoldur(yonetim, ORNEK_BASVURU_SAYISI);
        yonetim.cikisYap();
        System.out.println("Ekran görüntüsü için " + eklenen + " örnek başvuru eklendi: "
                + geciciKlasor.getAbsolutePath());
    }

    /**
     * Ekranı görmeye yetkili kullanıcıyla oturum açar ve ana pencerede o ekranı açar.
     *
     * @param scene    pencerenin sahnesi
     * @param ekranAdi FXML dosyasının uzantısız adı, ör. "triyaj"
     * @return açılan ekranın denetleyicisi; açılamadıysa null
     * @throws IOException ana pencere yüklenemezse
     */
    private EkranDenetleyici ekraniAc(Scene scene, String ekranAdi) throws IOException {
        try {
            Oturum.getYonetim().girisYap(ekranGoruntusuKullanicisi(ekranAdi), "1234");
        }
        catch (AcilServisHatasi ex) {
            System.out.println("Ekran görüntüsü için oturum açılamadı: " + ex.getMessage());
            return null;
        }
        AnaPencereDenetleyici anaPencere = AnaPencereDenetleyici.sahneyeYerlestir(scene);
        return anaPencere.ekranAc(ekranAdi + ".fxml");
    }

    /**
     * Her ekranın görüntüsünün hangi deneme hesabıyla alınacağını söyler. Ekranı görebilen
     * rol seçilir: hasta kaydını kayıt görevlisi, triyajı hemşire açar. Yeni ekran eklenince
     * buraya bir case yazılır.
     *
     * @param ekranAdi FXML dosyasının uzantısız adı
     * @return kullanıcı adı
     */
    private static String ekranGoruntusuKullanicisi(String ekranAdi) {
        switch (ekranAdi) {
            case "kayit":
                return "gokhan";
            case "triyaj":
            case "yatak":
                // Triyajı hemşire yapar; yataklar ekranının hemşireye de açık olduğu böylece görünür.
                return "isil";
            default:
                // Özet ve Bekleme listesi herkese açık; Muayene doktor, Personel, Yönetim ve
                // Sistem bilgisi yönetici ister. Yönetici doktor hepsini görür.
                return "elif";
        }
    }

    /**
     * Pencerenin o anki görüntüsünü PNG dosyasına yazar ve uygulamayı kapatır.
     * Yalnızca rapordaki ekran görüntülerini aynı boyutta üretmek için kullanılır.
     *
     * @param scene      görüntüsü alınacak sahne
     * @param hedefDosya PNG dosyasının yolu
     */
    private void ekranGoruntusuAlVeKapat(final Scene scene, final String hedefDosya) {
        // Anonim iç sınıfın içinden kullanılan parametreler sonradan değişmemelidir; final
        // yazılarak bu açıkça gösterilir (AnaPencereDenetleyici.ekranEkle'deki gibi).
        // Pencerenin çizilmesi için kısa bir süre beklenir, sonra görüntü alınır.
        PauseTransition bekleme = new PauseTransition(Duration.millis(900));
        // KAVRAM: Anonim iç sınıf dinleyici (Slide05 s.23-24). Bekleme bitince JavaFX,
        //         aşağıda yerinde tanımlanan adsız sınıfın handle metodunu çağırır.
        bekleme.setOnFinished(new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: bekleme bitince sahnenin görüntüsü alınır, piksel piksel BufferedImage'a
             * kopyalanıp PNG olarak yazılır, sonra uygulama kapatılır (stop çalışır).
             *
             * @param olay bekleme bitti olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                try {
                    WritableImage goruntu = scene.snapshot(null);
                    int en = (int) goruntu.getWidth();
                    int boy = (int) goruntu.getHeight();
                    PixelReader okuyucu = goruntu.getPixelReader();
                    BufferedImage resim = new BufferedImage(en, boy, BufferedImage.TYPE_INT_ARGB);
                    for (int y = 0; y < boy; y++) {
                        for (int x = 0; x < en; x++) {
                            resim.setRGB(x, y, okuyucu.getArgb(x, y));
                        }
                    }
                    ImageIO.write(resim, "png", new File(hedefDosya));
                    System.out.println("Ekran görüntüsü yazıldı: " + hedefDosya);
                }
                catch (IOException ex) {
                    System.out.println("Ekran görüntüsü yazılamadı: " + ex.getMessage());
                }
                finally {
                    // Görüntü yazılsa da yazılmasa da uygulama kapatılır (Slide03 s.24).
                    Platform.exit();
                }
            }
        });
        bekleme.play();
    }

    /**
     * Ekran görüntüsü kipinde açılan geçici veri klasörünü içindekilerle birlikte siler.
     * Yedekler iki düzey içeridedir (yedekler/yedek-.../hastalar.txt; Yönetim ekranının
     * görüntüsü yedek alır); bu yüzden silme her düzeyde aynı işi yapan sil metoduna verilir.
     */
    private void geciciKlasoruSil() {
        sil(geciciKlasor);
    }

    /**
     * Dosyayı siler; klasörse önce içindekileri siler (File.delete boş olmayan klasörü
     * silmez). Metot iç klasörler için kendisini çağırır.
     * SLAYT DIŞI: özyineleme (metodun kendini çağırması); klasörlerin kaç düzey iç içe
     * olduğu önceden bilinmediği için sabit sayıda iç içe for döngüsü yetmez.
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

    /** JavaFX uygulamasını başlatır; launch() sırasıyla init, start ve (kapanışta) stop'u çağırır. */
    public static void main(String[] args) {
        launch(args);
    }
}
