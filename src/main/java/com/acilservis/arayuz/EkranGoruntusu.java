package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : EkranGoruntusu.java
 * GÖREVİ : Belge aracı: rapordaki, sitedeki ve sunumdaki ekran görüntülerini komut satırından,
 *          her seferinde aynı veriyle çeker (fareyle tek tek ekran açıp kırpmak gerekmez).
 *          Yalnızca program -Dekran.goruntusu=... ile başlatıldığında çalışır; normal kullanımda
 *          hiçbir metodu çağrılmaz. Dersin bir konusunu göstermez; *EkranOrnekleri sınıfları da
 *          aynı araca aittir.
 *
 * KULLANIM:
 *   java -Dekran.goruntusu=cikti.png -Dekran.adi=<ekran> [-Dekran.durum=<durum>[,<durum>...]]
 *        [-Dekran.kullanici=<kullanıcı>] [-Dsunum=true] ... com.acilservis.AcilServisUygulamasi
 *   1) Gerçek "veri" klasörüne HİÇ dokunulmaz: geçici bir klasör açılır ve
 *      AcilServisYonetimi.sunumVerisiOlustur onu doldurur (her seferinde aynı nöbet: 30 başvuru,
 *      her düzey ve aşama, kimliği bilinmeyen bir hasta, süre hedefini aşan iki hasta ...).
 *   2) ekran.adi "giris" ise oturum açma ekranı; değilse o ekranı görebilen kullanıcıyla oturum
 *      açılır ve ana pencerede "<ekran.adi>.fxml" açılır (ör. ozet -> ozet.fxml). Kullanıcı
 *      kullaniciBul'daki tablodan gelir; -Dekran.kullanici ile değiştirilebilir.
 *   3) ekran.durum virgülle ayrılmış adlardır. Her ad sırasıyla şu üç yerden birine gider:
 *        a) VERİ DURUMLARI (veri yüklenmeden ÖNCE, klasorHazirla):
 *             bos-veri      sunum verisi eklenmez; yalnızca varsayılan personel olur (boş liste,
 *                           boş istatistik görüntüleri için)
 *             kilitli       klasöre 9 saat önceki "ayse.nobet" adına eski bir kilit konur: giriş
 *                           ekranı kilit sahibini gösterir, "Kilidi devral" de sunulur
 *             kilitli-taze  klasörü aynı anda açık tutan ikinci bir program taklit edilir: yalnızca
 *                           "Yalnızca çık" sunulur
 *             uyarili       eski kilit + hastalar.txt'ye bozuk bir satır; veri eski kilit
 *                           devralınarak açılır, giriş ekranında yükleme uyarıları görünür
 *        b) PENCERE DURUMLARI (ana pencere, AnaPencereDenetleyici.ekranGoruntusuIcinHazirla):
 *             yardim, sifre, sifre-hatali, nobet-raporu, nobet-raporu-yazildi
 *           ve yazı boyutu (sahne kurulmadan önce): yazi-en-buyuk (%125), yazi-en-kucuk (%90)
 *        c) EKRAN DURUMLARI: geri kalan her ad açılan ekranın ekranGoruntusuIcinHazirla(durum)
 *           metoduna verilir. Ekran durumu verilmezse ekranGoruntusuIcinHazirla("") çağrılır.
 *           Ekranın tanımadığı ad konsola yazılır ve varsayılan durum hazırlanır. Ekranların
 *           tanıdığı adlar kendi denetleyicilerinin başında da yazılıdır:
 *             giris       temiz, devral-onayi (kilitli ile birlikte)
 *             yonetim     ayarlar, ayarlar-hatali, yedekler, geri-yukle-onayi, raporlar, gunluk, ornek
 *             istatistik  son-8-saat, bugun (boş görünüm için veri durumu bos-veri)
 *             kurulum     kurallar
 *           Öbür ekranlar kendi adlarını kendi denetleyicilerinin başında listeler.
 *   YENİ BİR DURUM EKLEMEK: ekranın denetleyicisinde ekranGoruntusuIcinHazirla(String durum)
 *     override edilir; tanınan adda örnek seçim yapılır, tanınmayan adda
 *     super.ekranGoruntusuIcinHazirla(durum) çağrılır. Alt pencere açan durumda pencere
 *     beklemeden açılır (AltPencere.goster), görüntüye üstüne çizilmiş olarak girer.
 *   Örnekler:
 *     ekran.sh <klasör> giris-kilitli.png giris -Dekran.durum=kilitli
 *     ekran.sh <klasör> ozet-sunum.png ozet -Dsunum=true
 *     ekran.sh <klasör> sifre.png ozet -Dekran.durum=sifre-hatali
 *     ekran.sh <klasör> yonetim-buyuk.png yonetim -Dekran.durum=yazi-en-buyuk,ayarlar
 *   4) Görüntü PNG olarak yazılır. Açık alt pencereler (yardım, onay, gerekçe ...) ana pencerenin
 *      üstüne, durdukları yere çizilir. Sonra uygulama kapanır, geçici klasör silinir.
 *
 * KAVRAM : static metot ve static alan -> sınıf nesnesiz kullanılır       Slide01 s.41-43
 * KAVRAM : File, PrintWriter ile dosyaya yazma                            Slide03 s.43-46, s.48
 * KAVRAM : Anonim iç sınıf dinleyici -> bekleme bitince görüntü alınır    Slide05 s.23-24
 * KAVRAM : finally -> görüntü yazılsa da yazılmasa da program kapanır     Slide03 s.24
 * SLAYT DIŞI: System.getProperty (-D ile verilen ayarlar), PauseTransition (kısa bekleme),
 *          Scene.snapshot ve ImageIO (görüntüyü PNG olarak yazmak), Window.getWindows (açık
 *          pencerelerin listesi), FileWriter(dosya, true) (dosyanın sonuna ekleme).
 * İLİŞKİ : AcilServisUygulamasi (init'te klasorHazirla, start'ta hazirlaVeAl, stop'ta kapat),
 *          AnaPencereDenetleyici, GirisDenetleyici, EkranDenetleyici, OlcekliKok, VeriKilidi
 *          (yalnızca kilit dosyasının adı ve satır biçimi: "kimlik;kullanıcı;zaman(ms)").
 * NEDEN  : Bu kodun bir kısmı (kilit dosyası yazmak, bozuk satır eklemek) normalde bir ekranın
 *          yapmaması gereken dosya işleridir. Hepsi yalnızca geçici klasörde ve yalnızca bu kipte
 *          çalışır; amaç, kilit ve uyarı ekranlarını gerçek bir arıza beklemeden göstermektir.
 */
public final class EkranGoruntusu {

    /** PNG dosyasının yolu; bu ayar verildiyse program ekran görüntüsü kipindedir. */
    public static final String DOSYA_AYARI = "ekran.goruntusu";
    /** Açılacak ekranın adı (FXML dosyasının uzantısız adı). */
    public static final String EKRAN_AYARI = "ekran.adi";
    /** İstenen durumlar, virgülle ayrılmış. */
    public static final String DURUM_AYARI = "ekran.durum";
    /** Oturumu açacak kullanıcıyı değiştirmek için (isteğe bağlı). */
    public static final String KULLANICI_AYARI = "ekran.kullanici";

    /** Görüntü alınmadan önce pencerenin çizilmesi için beklenen süre. */
    private static final int BEKLEME_MS = 900;

    /** "kilitli-taze" durumunda klasörü açık tutan ikinci program; yoksa null. */
    private static AcilServisYonetimi kilitTutan;

    /** Yapıcı private: nesnesi oluşturulmaz. */
    private EkranGoruntusu() {
    }

    /** @return program -Dekran.goruntusu=... ile başlatıldıysa true */
    public static boolean kipMi() {
        return System.getProperty(DOSYA_AYARI) != null;
    }

    /** @return açılacak ekranın adı; verilmediyse "giris" */
    public static String ekranAdi() {
        return System.getProperty(EKRAN_AYARI, "giris");
    }

    /**
     * @return -Dekran.durum ile verilen adlar, baştaki ve sondaki boşluklar atılmış; verilmediyse boş liste
     */
    public static ArrayList<String> durumlar() {
        ArrayList<String> liste = new ArrayList<String>();
        String deger = System.getProperty(DURUM_AYARI, "");
        String[] parcalar = deger.split(",");
        for (int i = 0; i < parcalar.length; i++) {
            if (!parcalar[i].trim().isEmpty()) {
                liste.add(parcalar[i].trim());
            }
        }
        return liste;
    }

    /**
     * @param ad aranan durum adı
     * @return bu durum istendiyse true
     */
    public static boolean durumVarMi(String ad) {
        return durumlar().contains(ad);
    }

    /** @return veri yüklenirken eski kilit devralınsın mı ("uyarili" durumunda true) */
    public static boolean eskiKilidiDevralsinMi() {
        return durumVarMi("uyarili");
    }

    /**
     * Veri yüklenmeden ÖNCE geçici klasörü istenen veri durumuna getirir (bkz. dosya başı, 3a).
     *
     * @param klasor geçici veri klasörü
     * @throws AcilServisHatasi sunum verisi yazılamazsa ya da ikinci program klasörü açamazsa
     * @throws IOException      kilit dosyası ya da bozuk satır yazılamazsa
     */
    public static void klasorHazirla(File klasor) throws AcilServisHatasi, IOException {
        if (!durumVarMi("bos-veri")) {
            AcilServisYonetimi.sunumVerisiOlustur(klasor);
        }
        if (durumVarMi("kilitli") || durumVarMi("uyarili")) {
            eskiKilitYaz(klasor);
        }
        if (durumVarMi("uyarili")) {
            bozukSatirEkle(new File(klasor, "hastalar.txt"));
        }
        if (durumVarMi("kilitli-taze")) {
            kilitTutan = new AcilServisYonetimi(klasor);
            kilitTutan.veriyiYukle();
        }
    }

    /**
     * Yazı boyutu durumunu uygular; ana pencerenin sahnesi kurulmadan önce çağrılır.
     */
    public static void yaziBoyutunuAyarla() {
        if (durumVarMi("yazi-en-buyuk")) {
            OlcekliKok.setSecilenAdim(OlcekliKok.olcekSayisi() - 1);
        }
        else if (durumVarMi("yazi-en-kucuk")) {
            OlcekliKok.setSecilenAdim(0);
        }
    }

    /**
     * İstenen ekranı ve durumu hazırlar, sonra görüntüyü alıp programı kapatır.
     * AKIŞ:
     *   1) ekran "giris" ise giriş ekranının denetleyicisi kullanılır; değilse kullanıcıyla oturum
     *      açılır, ana pencere sahneye konur ve ekran açılır,
     *   2) yerleşim hemen yaptırılır (seçili satıra kaydırma doğru hesaplansın),
     *   3) durum adları ana pencereye ya da ekrana verilir (bkz. dosya başı, 3b ve 3c),
     *   4) kısa bir beklemeden sonra görüntü alınır (goruntuAlVeKapat).
     *
     * @param pencere ana pencere
     * @param sahne   ana pencerenin sahnesi
     * @param giris   giriş ekranının denetleyicisi
     * @throws IOException ana pencere ya da ekran yüklenemezse
     */
    public static void hazirlaVeAl(Stage pencere, Scene sahne, GirisDenetleyici giris) throws IOException {
        String ad = ekranAdi();
        AnaPencereDenetleyici anaPencere = null;
        EkranDenetleyici ekran = giris;
        if (!ad.equals("giris")) {
            try {
                Oturum.getYonetim().girisYap(System.getProperty(KULLANICI_AYARI, kullaniciBul(ad)), "1234");
            }
            catch (KayitBulunamadiHatasi ex) {
                // Veri açılamadıysa (ör. kilitli) oturum da açılamaz; giriş ekranının görüntüsü alınır.
                System.out.println("Ekran görüntüsü için oturum açılamadı: " + ex.getMessage());
                goruntuAlVeKapat(pencere, sahne, System.getProperty(DOSYA_AYARI));
                return;
            }
            anaPencere = AnaPencereDenetleyici.sahneyeYerlestir(sahne);
            ekran = anaPencere.ekranAc(ad + ".fxml");
        }
        // SLAYT DIŞI: applyCss ve layout; JavaFX'in bir sonraki çizimde yapacağı yerleşimi o anda
        // yaptırır. Yeni yüklenen ekran örnek seçim yapmadan önce yerleşmiş olmalıdır.
        sahne.getRoot().applyCss();
        sahne.getRoot().layout();
        durumlariUygula(anaPencere, ekran);
        goruntuAlVeKapat(pencere, sahne, System.getProperty(DOSYA_AYARI));
    }

    /**
     * Durum adlarını ana pencereye ve ekrana dağıtır. Ana pencerenin tanıdığı adlar (yardım, şifre,
     * rapor penceresi) ekran hazırlandıktan SONRA uygulanır: pencere ekranın son halinin üstünde
     * açılsın.
     *
     * @param anaPencere ana pencere; giriş ekranındaysa null
     * @param ekran      açılan ekran; açılamadıysa null
     */
    private static void durumlariUygula(AnaPencereDenetleyici anaPencere, EkranDenetleyici ekran) {
        ArrayList<String> adlar = durumlar();
        ArrayList<String> pencereDurumlari = new ArrayList<String>();
        boolean ekranaVerildi = false;
        for (int i = 0; i < adlar.size(); i++) {
            String durum = adlar.get(i);
            if (veriDurumuMu(durum) || durum.startsWith("yazi-")) {
                continue;
            }
            if (anaPencere != null && AnaPencereDenetleyici.pencereDurumuMu(durum)) {
                pencereDurumlari.add(durum);
            }
            else if (ekran != null) {
                ekran.ekranGoruntusuIcinHazirla(durum);
                ekranaVerildi = true;
            }
        }
        if (!ekranaVerildi && ekran != null) {
            ekran.ekranGoruntusuIcinHazirla("");
        }
        for (int i = 0; i < pencereDurumlari.size(); i++) {
            anaPencere.ekranGoruntusuIcinHazirla(pencereDurumlari.get(i));
        }
    }

    /**
     * @param durum durum adı
     * @return veri yüklenmeden önce uygulanan bir durumsa true (bkz. dosya başı, 3a)
     */
    private static boolean veriDurumuMu(String durum) {
        return durum.equals("bos-veri") || durum.equals("kilitli") || durum.equals("kilitli-taze")
                || durum.equals("uyarili");
    }

    /**
     * Her ekranın görüntüsünün hangi deneme hesabıyla alınacağını söyler. Ekranı görebilen
     * rol seçilir: hasta kaydını kayıt görevlisi, triyajı hemşire açar.
     *
     * @param ekranAdi FXML dosyasının uzantısız adı
     * @return kullanıcı adı (şifresi her hesapta "1234")
     */
    public static String kullaniciBul(String ekranAdi) {
        switch (ekranAdi) {
            case "kayit":
                return "gokhan";
            case "triyaj":
            case "yatak":
                // Triyajı hemşire yapar; yataklar ekranının hemşireye de açık olduğu böylece görünür.
                return "isil";
            default:
                // Özet, Bekleme listesi ve İstatistik herkese açık; Muayene doktor, Personel,
                // Yönetim ve Sistem bilgisi yönetici ister. Yönetici doktor hepsini görür.
                return "elif";
        }
    }

    /** Ekran görüntüsü kipinin açtığı ikinci programı (varsa) kapatır; stop() çağırır. */
    public static void kapat() {
        if (kilitTutan != null) {
            kilitTutan.kapat();
            kilitTutan = null;
        }
    }

    /**
     * Kısa bir beklemeden sonra pencerenin görüntüsünü (açık alt pencerelerle birlikte) PNG
     * olarak yazar ve uygulamayı kapatır.
     *
     * @param pencere    ana pencere
     * @param sahne      ana pencerenin sahnesi
     * @param hedefDosya PNG dosyasının yolu
     */
    private static void goruntuAlVeKapat(final Stage pencere, final Scene sahne, final String hedefDosya) {
        // Anonim iç sınıfın içinden kullanılan parametreler final yazılır: sonradan değişmezler.
        PauseTransition bekleme = new PauseTransition(Duration.millis(BEKLEME_MS));
        // KAVRAM: Anonim iç sınıf dinleyici (Slide05 s.23-24). Bekleme bitince JavaFX,
        //         aşağıda yerinde tanımlanan adsız sınıfın handle metodunu çağırır.
        bekleme.setOnFinished(new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: bekleme bitince ana sahnenin görüntüsü alınır, açık alt pencereler üstüne
             * çizilir, PNG olarak yazılır; sonra uygulama kapatılır (stop çalışır).
             *
             * @param olay bekleme bitti olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                try {
                    BufferedImage resim = resmeCevir(sahne.snapshot(null));
                    altPencereleriCiz(resim, pencere);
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
     * JavaFX görüntüsünü piksel piksel BufferedImage'a kopyalar (ImageIO onu yazabilir).
     *
     * @param goruntu sahnenin görüntüsü
     * @return aynı görüntü, BufferedImage olarak
     */
    private static BufferedImage resmeCevir(WritableImage goruntu) {
        int en = (int) goruntu.getWidth();
        int boy = (int) goruntu.getHeight();
        PixelReader okuyucu = goruntu.getPixelReader();
        BufferedImage resim = new BufferedImage(en, boy, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < boy; y++) {
            for (int x = 0; x < en; x++) {
                resim.setRGB(x, y, okuyucu.getArgb(x, y));
            }
        }
        return resim;
    }

    /**
     * Ana pencerenin üstünde açık duran öbür pencereleri (alt pencereler, açılır listeler)
     * durdukları yere, ince bir kenarla çizer.
     *
     * @param resim   ana pencerenin görüntüsü (üstüne çizilir)
     * @param pencere ana pencere
     */
    private static void altPencereleriCiz(BufferedImage resim, Stage pencere) {
        for (int i = 0; i < Window.getWindows().size(); i++) {
            Window diger = Window.getWindows().get(i);
            if (diger == pencere || !diger.isShowing() || diger.getScene() == null) {
                continue;
            }
            BufferedImage alt = resmeCevir(diger.getScene().snapshot(null));
            int x0 = (int) Math.round(diger.getX() + diger.getScene().getX() - pencere.getX() - pencere.getScene().getX());
            int y0 = (int) Math.round(diger.getY() + diger.getScene().getY() - pencere.getY() - pencere.getScene().getY());
            for (int y = 0; y < alt.getHeight(); y++) {
                for (int x = 0; x < alt.getWidth(); x++) {
                    int rx = x0 + x;
                    int ry = y0 + y;
                    if (rx >= 0 && ry >= 0 && rx < resim.getWidth() && ry < resim.getHeight()) {
                        boolean kenar = x == 0 || y == 0 || x == alt.getWidth() - 1 || y == alt.getHeight() - 1;
                        // Kenar lacivert (#1B365D); pencere çerçevesi olmayan görüntüde sınırı belli eder.
                        resim.setRGB(rx, ry, kenar ? 0xFF1B365D : alt.getRGB(x, y));
                    }
                }
            }
        }
    }

    /**
     * Klasöre 9 saat önce yenilenmiş, başka bir programa ait (eski) bir kilit dosyası yazar.
     * Satır biçimi VeriKilidi'nin dosya başında yazılıdır: kimlik;kullanıcı;zaman(ms).
     *
     * @param klasor veri klasörü
     * @throws IOException dosya yazılamazsa
     */
    private static void eskiKilitYaz(File klasor) throws IOException {
        long dokuzSaatOnce = new Date().getTime() - 9 * 3600000L;
        try (PrintWriter yazici = new PrintWriter(new File(klasor, VeriKilidi.DOSYA_ADI), "UTF-8")) {
            yazici.println("424242;ayse.nobet;" + dokuzSaatOnce);
        }
    }

    /**
     * Veri dosyasının sonuna okunamayacak bir satır ekler (yüklemede atlanır, uyarı verilir).
     *
     * @param dosya veri dosyası
     * @throws IOException dosya yazılamazsa
     */
    private static void bozukSatirEkle(File dosya) throws IOException {
        // FileWriter'ın ikinci parametresi true: dosya silinmez, sonuna eklenir.
        try (PrintWriter yazici = new PrintWriter(new FileWriter(dosya, true))) {
            yazici.println("HASTA;bu satir bozuk");
        }
    }
}
