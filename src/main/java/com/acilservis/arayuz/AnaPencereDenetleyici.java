package com.acilservis.arayuz;

import com.acilservis.model.Islem;
import com.acilservis.model.Personel;
import com.acilservis.yonetim.DegisiklikDinleyicisi;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : AnaPencereDenetleyici.java
 * GÖREVİ : Oturum açıldıktan sonraki ana pencerenin (kabuğun) denetleyicisidir. Sol menüyü
 *          oturum açan personelin rolüne göre kurar, üst çubuğa adını, rolünü, saati ve
 *          kaydedilen son işlemi yazar, menüde seçilen ekranın FXML dosyasını içerik alanına
 *          yükler. Bütün rollerin ortak işlerini de buradan açar: nöbet devir raporu, şifre
 *          değiştirme, yardım penceresi (F1), oturumu kapatma. Klavye kısayollarını dinler.
 * KAVRAM : Çok biçimlilik ve dinamik bağlama -> menü kurulurken her ekran için
 *          kullanici.yapabilirMi(islem) çağrılır. "kullanici" değişkeninin türü Personel'dir,
 *          ama çalışan gövde nesnenin gerçek sınıfınınkidir: doktor, hemşire ya da kayıt
 *          görevlisi kendi yapabilirMi metoduyla "evet/hayır" der. Bu sınıfta hiçbir yerde
 *          "doktor ise şu menü" diye if yazılmaz                           Slide02 s.29, s.30-33
 * KAVRAM : Dinamik bağlama -> F5'te acikEkran.yenile(), F1'de acikEkran.yardimMetni()
 *          çağrılır; hangi ekran açıksa onun override ettiği gövde çalışır  Slide02 s.30-33
 * KAVRAM : Anonim iç sınıf dinleyici -> menü düğmeleri ve saat         Slide05 s.23-24
 * KAVRAM : İsimli iç sınıf dinleyiciler -> DegisiklikGostergesi çekirdeğin DegisiklikDinleyicisi
 *          arayüzünü uygular (kaynak AcilServisYonetimi, olay "kaydedilmiş bir değişiklik");
 *          KisayolDinleyicisi klavye olaylarını dinler (KeyListener'ın JavaFX karşılığı)
 *                                                                       Slide05 s.11-13, s.18-22, s.33-36
 * KAVRAM : instanceof ve tür dönüşümü (casting)                         Slide02 s.34-36, s.37
 * KAVRAM : ArrayList -> menü düğmeleri, ekran dosyaları, ekran başlıkları  Slide01 s.81-88
 * KAVRAM : FXMLLoader ile ekran yükleme                                NYP_JavaFx s.3, s.16
 * İLİŞKİ : ana-pencere.fxml (görünüm), Oturum (yönetim nesnesi; kendini setAnaPencere ile
 *          tanıtır), EkranDenetleyici (içerik ekranlarının üst sınıfı), GirisDenetleyici (çıkışta
 *          dönülen ekran), OlcekliKok (yazı boyutu), YardimPenceresiDenetleyici,
 *          SifreDegistirDenetleyici, NobetRaporuDenetleyici (alt pencereler),
 *          yonetim.DegisiklikDinleyicisi ("Son işlem" ve açık ekranın yenilenmesi),
 *          EkranGoruntusu (pencereDurumuMu, ekranGoruntusuIcinHazirla).
 * SLAYT DIŞI: ScrollPane ve VBox (nedeni ana-pencere.fxml'de), Timeline (saat; nedeni
 *          saatiBaslat'ta), Tooltip (menü düğmesinin üstünde kısayolu gösteren küçük kutu),
 *          addEventFilter (tuş, odaktaki metin alanına ulaşmadan önce yakalanır; F1 ve Ctrl+1
 *          imleç bir alandayken de çalışsın diye).
 * SLAYT DIŞI: initialize(). Labdaki denetleyicide yalnızca @FXML alanları ve olay metodu
 *          var. FXMLLoader, FXML'deki öğeleri oluşturup @FXML alanlarına koyduktan SONRA
 *          "initialize" adlı metodu kendiliğinden çağırır. Yapıcı çalışırken alanlar henüz
 *          null olduğundan menü ve üst çubuk yapıcıda değil burada kurulur. (Bu sınıf
 *          EkranDenetleyici'den türemez; öbür ekranlar aynı açıklamayı oradan alır.)
 * NEDEN  : Menü düğmeleri FXML'e tek tek yazılsaydı her yeni ekran için üç yer (FXML'deki
 *          düğme, olay metodu, yetki satırı) değiştirilmek zorunda kalırdı. Burada her ekran
 *          ekranlariKaydet() içinde TEK satırla tanıtılır; düğme, olayı ve kısayolu kodda oluşur.
 * NEDEN  : Kısayollar Ctrl + rakamdır, Alt + rakam değil: Windows'ta Alt tuşu düğme ve menü
 *          harflerini (mnemonic) çağırır, karışırdı. Ctrl + 0 yazı boyutunu sıfırladığı için
 *          ekran kısayolları 1-9'dur; menüde dokuzdan fazla ekran olursa onuncusu fareyle açılır.
 *
 * KISAYOLLAR (yardım penceresinde ve alt çubukta da yazar):
 *   Ctrl + 1 ... 9   menüdeki 1. ... 9. ekran (sıra role göre değişir; menü ipucunda yazar)
 *   F1               açık ekranın yardımı ve bu liste
 *   F5               açık ekranı yenile (EkranDenetleyici.yenile)
 *   Ctrl + D         nöbet devir raporu
 *   Ctrl + artı / eksi / 0   yazı boyutu (OlcekliKok)
 *   Esc              açık ekranın formunu temizler (EkranDenetleyici.escTusunaBasildi);
 *                    alt pencerede pencereyi kapatır (AltPencere)
 *
 * ======================================================================================
 * YENİ EKRAN NASIL EKLENİR (tek kayıt noktası: ekranlariKaydet metodu)
 *   1) src/main/resources/com/acilservis/arayuz/ altına ekranın FXML dosyası yazılır,
 *      ör. "yatak.fxml". Kök öğe: VBox, styleClass="ekran", stylesheets="@stil.css",
 *      fx:controller="com.acilservis.arayuz.YatakDenetleyici". Formun altında
 *      fx:id="sonuc" olan bir Label bulunur.
 *   2) src/main/java/com/acilservis/arayuz/ altına denetleyici yazılır:
 *      "public class YatakDenetleyici extends EkranDenetleyici". Yönetim nesnesine
 *      getYonetim() ile ulaşır, mesajları basariGoster / hataGoster ile yazar,
 *      ekranGoruntusuIcinHazirla() ve yardimMetni() metotlarını doldurur.
 *   3) ekranlariKaydet() içine menüdeki yerine bir satır eklenir, ör.:
 *          ekranEkle("Yataklar", "yatak.fxml", Islem.YATAK_YONETIMI);
 *      Üçüncü parametre, ekranı görebilmek için gereken işlemdir (Islem sınıfı);
 *      herkesin görebileceği ekran için HERKES yazılır.
 *   4) Rapor görüntüsü için EkranGoruntusu.kullaniciBul içine ekranın adıyla bir case
 *      eklenir (hangi kullanıcıyla açılacağı); varsayılan kullanıcı yönetici doktordur.
 * ======================================================================================
 */
public class AnaPencereDenetleyici {

    /** Ekranın dosya adı. */
    public static final String FXML_DOSYASI = "ana-pencere.fxml";

    /**
     * Yetki gerektirmeyen ekranlar için işlem kodu. Islem sınıfındaki kodlar 1'den başladığı
     * için 0 hiçbir işlemle karışmaz.
     */
    public static final int HERKES = 0;

    /** Ctrl + rakam kısayolu verilebilen en çok ekran sayısı (1-9). */
    public static final int EN_COK_KISAYOL = 9;

    /** Ekran görüntüsü kipinde ana pencerenin tanıdığı durum adları (bkz. EkranGoruntusu). */
    private static final String[] PENCERE_DURUMLARI = {
            "yardim", "sifre", "sifre-hatali", "nobet-raporu", "nobet-raporu-yazildi"
    };

    @FXML
    private VBox menuKutusu;

    @FXML
    private Label tarih;

    @FXML
    private Label kullaniciAdi;

    @FXML
    private Label kullaniciRolu;

    @FXML
    private Label saat;

    /** Üst çubukta kaydedilen son işlemi gösteren etiket. */
    @FXML
    private Label sonIslem;

    @FXML
    private ScrollPane icerikAlani;

    /** Alt çubuktaki "SUNUM KİPİ: geçici veri" işareti; yalnızca sunum kipinde görünür. */
    @FXML
    private Label sunumIsareti;

    /** Alt çubuktaki kısayol ipucu (yazı boyutu da burada yazar). */
    @FXML
    private Label kisayolIpucu;

    /** Oturum açmış personel; menü bu nesnenin yetkilerine göre kurulur. */
    private Personel kullanici;

    /** Menüdeki düğmeler; i. düğme i. ekran dosyasını açar. */
    private ArrayList<Button> menuDugmeleri = new ArrayList<Button>();

    /** Menüdeki ekranların FXML dosya adları, düğmelerle aynı sırada. */
    private ArrayList<String> ekranDosyalari = new ArrayList<String>();

    /** Menüdeki ekranların başlıkları, düğmelerle aynı sırada (yardım penceresi için). */
    private ArrayList<String> ekranBasliklari = new ArrayList<String>();

    /** Üst çubuktaki saati her saniye güncelleyen zamanlayıcı. */
    private Timeline saatZamanlayicisi;

    /** İçerik alanında açık olan ekranın denetleyicisi; veri değişince yenilenir. */
    private EkranDenetleyici acikEkran;

    /** Açık ekranın menüdeki başlığı, ör. "Özet". */
    private String acikEkranBasligi = "";

    /** Yönetim nesnesine eklenen değişiklik dinleyicisi; oturum kapanırken çıkarılır. */
    private DegisiklikGostergesi degisiklikGostergesi = new DegisiklikGostergesi();

    /** Sahneye eklenen klavye dinleyicisi; oturum kapanırken sahneden çıkarılır. */
    private KisayolDinleyicisi kisayolDinleyicisi = new KisayolDinleyicisi();

    /** Klavye dinleyicisinin eklendiği sahne; eklenmediyse null. */
    private Scene dinlenenSahne;

    /**
     * FXML yüklendikten sonra JavaFX tarafından kendiliğinden çağrılır.
     * AKIŞ:
     *   1) oturum açmış personel Oturum -> AcilServisYonetimi.getAktifPersonel'den alınır,
     *   2) üst çubuğa adı ve rolü yazılır,
     *   3) ekranlariKaydet() menüyü rol yetkisine göre kurar,
     *   4) saat başlatılır, değişiklik dinleyicisi yönetim nesnesine eklenir, pencere kendini
     *      Oturum'a tanıtır, alt çubuk (sunum işareti, kısayollar) yazılır,
     *   5) menüdeki ilk ekran (Özet) açılır.
     */
    @FXML
    public void initialize() {
        kullanici = Oturum.getYonetim().getAktifPersonel();
        // Oturum açılmadan bu pencere açılmamalı; açıldıysa boş menüyle kalır, çökmez.
        if (kullanici == null) {
            kullaniciAdi.setText("Oturum açılmadı");
            return;
        }
        kullaniciAdi.setText(kullanici.getAdSoyad());
        String rol = kullanici.rolAdi();
        if (kullanici.isYonetici()) {
            rol = rol + " · yönetici";
        }
        kullaniciRolu.setText(rol);

        ekranlariKaydet();
        saatiBaslat();
        // Kaynağa dinleyici ekleme: düğmedeki addActionListener'ın karşılığı (Slide05 s.11-13).
        Oturum.getYonetim().dinleyiciEkle(degisiklikGostergesi);
        Oturum.setAnaPencere(this);
        EkranDenetleyici.gosterGizle(sunumIsareti, Oturum.isSunumKipi());
        kisayolIpucunuYaz();

        if (!ekranDosyalari.isEmpty()) {
            ekranAc(ekranDosyalari.get(0));
        }
    }

    /**
     * EKRAN KAYIT NOKTASI. Menüde görünebilecek bütün ekranlar burada, menüdeki sırasıyla
     * yazılır. ekranEkle, oturum açan personel o ekranın işlemini yapamıyorsa düğmeyi
     * eklemez; bu yüzden aynı liste her rol için ayrı bir menü verir.
     */
    private void ekranlariKaydet() {
        // Sıra, hastanın acil servisteki yolunu izler: kayıt -> triyaj -> muayene -> gözlem yatağı.
        ekranEkle("Özet", "ozet.fxml", HERKES);
        ekranEkle("Bekleme listesi", "bekleme.fxml", HERKES);
        ekranEkle("Hasta kayıt", "kayit.fxml", Islem.HASTA_KAYDI);
        ekranEkle("Triyaj", "triyaj.fxml", Islem.TRIYAJ);
        ekranEkle("Muayene", "muayene.fxml", Islem.MUAYENE);
        ekranEkle("Yataklar", "yatak.fxml", Islem.YATAK_YONETIMI);
        // İstatistik herkese açık: çekirdekte istatistik() yalnızca oturum ister.
        ekranEkle("İstatistik", "istatistik.fxml", HERKES);
        // Yönetici ekranları: PERSONEL_YONETIMI yalnızca yönetici yetkisi olan personelde "evet" der.
        ekranEkle("Personel", "personel.fxml", Islem.PERSONEL_YONETIMI);
        ekranEkle("Yönetim", "yonetim.fxml", Islem.PERSONEL_YONETIMI);
        ekranEkle("Sistem bilgisi", "kurulum.fxml", Islem.PERSONEL_YONETIMI);
    }

    /**
     * Personelin yetkisi varsa menüye bir düğme ekler; ilk dokuz düğmeye Ctrl + rakam kısayolu
     * verilir ve düğmenin ipucunda (Tooltip) yazılır.
     *
     * @param baslik       menüde görünecek ad
     * @param fxmlDosyasi  düğmeye basılınca yüklenecek dosya (bu sınıfın paketine göre)
     * @param gerekenIslem ekranı görmek için gereken Islem kodu; herkes görebilirse HERKES
     */
    private void ekranEkle(String baslik, String fxmlDosyasi, int gerekenIslem) {
        // Çok biçimlilik: yapabilirMi'nin hangi gövdesinin çalışacağını "kullanici"
        // nesnesinin gerçek sınıfı (Doktor, Hemsire, KayitGorevlisi) belirler.
        if (gerekenIslem != HERKES && !kullanici.yapabilirMi(gerekenIslem)) {
            return;
        }
        Button dugme = new Button(baslik);
        dugme.getStyleClass().add("menu-dugme");
        dugme.setMnemonicParsing(false);
        int sira = menuDugmeleri.size() + 1;
        if (sira <= EN_COK_KISAYOL) {
            dugme.setTooltip(new Tooltip(baslik + " (Ctrl + " + sira + ")"));
        }
        // Anonim iç sınıfın içinden kullanılan yerel değişken sonradan değişmemelidir;
        // final yazılarak bu açıkça gösterilir.
        final String acilacakDosya = fxmlDosyasi;
        // Anonim iç sınıf dinleyici (Slide05 s.23-24): düğmeler kodda oluştuğu için
        // FXML'deki onAction kullanılamaz. Her düğmenin dinleyicisi kendi dosya adını bilir.
        dugme.setOnAction(new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: menü düğmesine basılınca ekranAc bu düğmenin FXML dosyasını içerik
             * alanına yükler ve düğmeyi seçili gösterir.
             *
             * @param olay JavaFX'in verdiği düğme olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                ekranAc(acilacakDosya);
            }
        });
        menuDugmeleri.add(dugme);
        ekranDosyalari.add(fxmlDosyasi);
        ekranBasliklari.add(baslik);
        menuKutusu.getChildren().add(dugme);
    }

    /**
     * Verilen ekranı içerik alanına yükler ve menüde onun düğmesini seçili gösterir.
     * AKIŞ:
     *   1) dosyanın menüde olup olmadığına bakılır (rolün göremediği ekran açılmaz),
     *   2) FXMLLoader dosyayı yükler; bu sırada ekranın denetleyicisi oluşur ve
     *      initialize() metodu çalışır,
     *   3) yüklenen ekran içerik alanına konur, kaydırma en üste alınır,
     *   4) menüde bu ekranın düğmesi "secili" sınıfını alır, öbürlerinden kaldırılır,
     *   5) denetleyici EkranDenetleyici ise döndürülür.
     *
     * @param fxmlDosyasi açılacak ekranın dosya adı, ör. "triyaj.fxml"
     * @return açılan ekranın denetleyicisi; ekran açılamadıysa null
     */
    public EkranDenetleyici ekranAc(String fxmlDosyasi) {
        int sira = ekranDosyalari.indexOf(fxmlDosyasi);
        if (sira == -1) {
            icerigeMesajYaz("Bu ekran sizin rolünüz için açık değil: " + fxmlDosyasi);
            return null;
        }
        URL adres = AnaPencereDenetleyici.class.getResource(fxmlDosyasi);
        // getResource dosyayı bulamazsa null döndürür; FXMLLoader'a verilmeden denetlenir.
        if (adres == null) {
            icerigeMesajYaz("Ekran dosyası bulunamadı: " + fxmlDosyasi);
            return null;
        }
        try {
            FXMLLoader yukleyici = new FXMLLoader(adres);
            Parent ekranKoku = yukleyici.load();
            icerikAlani.setContent(ekranKoku);
            icerikAlani.setVvalue(0);
            seciliDugmeyiIsaretle(sira);
            acikEkranBasligi = ekranBasliklari.get(sira);

            Object denetleyici = yukleyici.getController();
            acikEkran = null;
            // instanceof: denetleyici gerçekten EkranDenetleyici'den mi türüyor? Öyleyse
            // dönüşüm güvenlidir (Slide02 s.37); değilse dönüşüm ClassCastException atardı.
            if (denetleyici instanceof EkranDenetleyici) {
                acikEkran = (EkranDenetleyici) denetleyici;
            }
            return acikEkran;
        }
        catch (IOException ex) {
            // FXMLLoader, FXML'deki ya da initialize() içindeki hatayı IOException türünden
            // (LoadException) bildirir; kullanıcıya yığın izi değil mesaj gösterilir.
            icerigeMesajYaz("Ekran açılamadı (" + fxmlDosyasi + "): " + ex.getMessage());
            return null;
        }
    }

    // ================================================================== olay metotları

    /**
     * AKIŞ: "Oturumu kapat" düğmesine basılınca oturumuKapat(null) çağrılır: saat ve
     * dinleyiciler durur, AcilServisYonetimi.cikisYap oturumu kapatır, giriş ekranı açılır.
     * FXML'deki onAction="#onOturumuKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOturumuKapatClick() {
        oturumuKapat(null);
    }

    /**
     * AKIŞ: "Nöbet devir raporu" düğmesine (ya da Ctrl + D'ye) basılınca
     *   1) NobetRaporuDenetleyici.ac nobet-raporu.fxml'i alt pencerede açar,
     *   2) kullanıcı biçimi ve nöbet süresini seçip raporu yazar; pencere dosyanın yolunu gösterir
     *      (raporu AcilServisYonetimi.nobetDevirRaporuYaz yazar, her rol yazabilir).
     * FXML'deki onAction="#onNobetRaporuClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onNobetRaporuClick() {
        NobetRaporuDenetleyici.ac(saat);
    }

    /**
     * AKIŞ: "Şifre değiştir" düğmesine basılınca
     *   1) SifreDegistirDenetleyici.ac sifre-degistir.fxml'i alt pencerede açar,
     *   2) kullanıcı eski şifreyi ve yeni şifreyi (iki kez) yazar; pencere
     *      AcilServisYonetimi.sifreDegistir'i çağırır,
     *   3) şifre değiştiyse pencere kapanır; çekirdek değişikliği kaydedince değişiklik dinleyicisi
     *      üst çubukta "Son işlem saat: Şifre değiştirildi" gösterir,
     *   4) pencere isDegisti() ile true derse açık ekranın sonuç etiketine mavi "Şifreniz
     *      değiştirildi" yazılır (EkranDenetleyici.basariGoster; geri bildirim kuralı).
     * FXML'deki onAction="#onSifreDegistirClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onSifreDegistirClick() {
        SifreDegistirDenetleyici pencere = SifreDegistirDenetleyici.ac(saat);
        if (pencere != null && pencere.isDegisti() && acikEkran != null) {
            acikEkran.basariGoster("Şifreniz değiştirildi. Bir sonraki girişte yeni şifrenizi kullanın.");
        }
    }

    /**
     * AKIŞ: "Yardım" düğmesine (ya da F1'e) basılınca
     *   1) açık ekranın yardimMetni() çağrılır (dinamik bağlama: hangi ekran açıksa onun metni),
     *   2) YardimPenceresiDenetleyici.ac metni ve kısayol listesini alt pencerede gösterir.
     * FXML'deki onAction="#onYardimClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYardimClick() {
        String metin = "Bu ekran için yardım metni yok.";
        if (acikEkran != null) {
            metin = acikEkran.yardimMetni();
        }
        ArrayList<String> tuslar = new ArrayList<String>();
        ArrayList<String> isler = new ArrayList<String>();
        kisayollariDoldur(tuslar, isler);
        YardimPenceresiDenetleyici.ac(saat, acikEkranBasligi, metin, tuslar, isler);
    }

    /**
     * Oturumu kapatır ve giriş ekranına döner. Yedekten geri yüklemeden sonra Yönetim ekranı da
     * bunu çağırır (çekirdek oturumu zaten kapatmıştır).
     * AKIŞ:
     *   1) kapanirkenTemizle saati durdurur, dinleyicileri çıkarır,
     *   2) AcilServisYonetimi.cikisYap oturumu kapatır (günlüğe satır yazar),
     *   3) giriş ekranında bir kez gösterilecek mesaj Oturum'a yazılır,
     *   4) GirisDenetleyici.sahneyeYerlestir oturum açma ekranını aynı pencereye koyar.
     *
     * @param girisMesaji giriş ekranında gösterilecek bilgi; yoksa null
     */
    public void oturumuKapat(String girisMesaji) {
        Scene sahne = saat.getScene();
        kapanirkenTemizle();
        Oturum.getYonetim().cikisYap();
        Oturum.setGirisMesaji(girisMesaji);
        try {
            GirisDenetleyici.sahneyeYerlestir(sahne);
        }
        catch (IOException ex) {
            icerigeMesajYaz("Oturum kapatıldı ama giriş ekranı açılamadı: " + ex.getMessage());
        }
    }

    /**
     * Pencere kapanırken ya da oturum kapanırken çağrılır: saat durur, değişiklik dinleyicisi
     * yönetim nesnesinden, klavye dinleyicisi sahneden çıkarılır (kapanan pencere haber almaya
     * devam etmesin), pencere Oturum'dan silinir. Birden çok kez çağrılabilir.
     */
    public void kapanirkenTemizle() {
        if (saatZamanlayicisi != null) {
            saatZamanlayicisi.stop();
        }
        Oturum.getYonetim().dinleyiciCikar(degisiklikGostergesi);
        if (dinlenenSahne != null) {
            dinlenenSahne.removeEventFilter(KeyEvent.KEY_PRESSED, kisayolDinleyicisi);
            dinlenenSahne = null;
        }
        if (Oturum.getAnaPencere() == this) {
            Oturum.setAnaPencere(null);
        }
    }

    /**
     * Ana pencereyi yükler ve verilen sahnede gösterir. Oturum açıldıktan sonra çağrılmalıdır;
     * menü getAktifPersonel'e göre kurulur.
     *
     * @param sahne pencerenin sahnesi
     * @return ana pencerenin denetleyicisi
     * @throws IOException ana-pencere.fxml ya da ilk ekran yüklenemezse
     */
    public static AnaPencereDenetleyici sahneyeYerlestir(Scene sahne) throws IOException {
        FXMLLoader yukleyici = new FXMLLoader(AnaPencereDenetleyici.class.getResource(FXML_DOSYASI));
        Parent kok = yukleyici.load();
        // Sahnenin kökü OlcekliKok'tur (yazı boyutu); yalnızca içindeki ekran değişir.
        OlcekliKok.icerigiDegistir(sahne, kok);
        AnaPencereDenetleyici denetleyici = yukleyici.getController();
        denetleyici.dinlenenSahne = sahne;
        sahne.addEventFilter(KeyEvent.KEY_PRESSED, denetleyici.kisayolDinleyicisi);
        return denetleyici;
    }

    // ================================================================== ekran görüntüsü kipi

    /**
     * @param durum -Dekran.durum ile verilen adlardan biri
     * @return ad ana pencerenin tanıdığı bir durumsa (alt pencereler) true
     */
    public static boolean pencereDurumuMu(String durum) {
        for (int i = 0; i < PENCERE_DURUMLARI.length; i++) {
            if (PENCERE_DURUMLARI[i].equals(durum)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Ekran görüntüsü kipinde alt pencerelerden birini örnek bir durumda açar. Ekran görüntüsü
     * kipinde alt pencereler beklemeden açılır (AltPencere.goster), bu yüzden metot hemen döner.
     *
     * @param durum "yardim", "sifre", "sifre-hatali", "nobet-raporu" ya da "nobet-raporu-yazildi"
     */
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("yardim")) {
            onYardimClick();
        }
        else if (durum.equals("sifre") || durum.equals("sifre-hatali")) {
            SifreDegistirDenetleyici pencere = SifreDegistirDenetleyici.ac(saat);
            if (pencere != null && durum.equals("sifre-hatali")) {
                pencere.ornekHataGoster();
            }
        }
        else if (durum.equals("nobet-raporu") || durum.equals("nobet-raporu-yazildi")) {
            NobetRaporuDenetleyici pencere = NobetRaporuDenetleyici.ac(saat);
            if (pencere != null && durum.equals("nobet-raporu-yazildi")) {
                pencere.ornekRaporYaz();
            }
        }
    }

    // ================================================================== yardımcı metotlar

    /**
     * Yardım penceresinde ve alt çubukta gösterilen kısayolları iki listeye doldurur.
     *
     * @param tuslar tuş adları (ör. "Ctrl + 1") eklenecek liste
     * @param isler  aynı sıradaki işler (ör. "Özet") eklenecek liste
     */
    private void kisayollariDoldur(ArrayList<String> tuslar, ArrayList<String> isler) {
        for (int i = 0; i < ekranBasliklari.size() && i < EN_COK_KISAYOL; i++) {
            tuslar.add("Ctrl + " + (i + 1));
            isler.add(ekranBasliklari.get(i) + " ekranı");
        }
        tuslar.add("F1");
        isler.add("Bu yardım penceresi");
        tuslar.add("F5");
        isler.add("Açık ekranı yenile");
        tuslar.add("Ctrl + D");
        isler.add("Nöbet devir raporu");
        tuslar.add("Ctrl + artı / eksi / 0");
        isler.add("Yazı boyutunu büyüt / küçült / %100'e döndür (şu an " + OlcekliKok.olcekMetni() + ")");
        tuslar.add("Enter");
        isler.add("Ana düğme (onay penceresinde: Vazgeç)");
        tuslar.add("Alt + harf");
        isler.add("Altı çizili harfli düğme; onayı bununla verin");
        tuslar.add("Esc");
        isler.add("Formu temizle; açık bir pencereyi kapat");
        tuslar.add("Tab / Shift + Tab");
        isler.add("Sonraki / önceki alan");
    }

    /** Alt çubuktaki kısayol ipucunu yazar (yazı boyutu değişince de çağrılır). */
    private void kisayolIpucunuYaz() {
        int ekranSayisi = Math.min(menuDugmeleri.size(), EN_COK_KISAYOL);
        kisayolIpucu.setText("F1 yardım · F5 yenile · Ctrl + 1-" + ekranSayisi + " ekranlar · Ctrl + D nöbet devir"
                + " · Ctrl + artı / eksi yazı boyutu: " + OlcekliKok.olcekMetni());
    }

    /**
     * Üst çubuktaki tarih ve saati yazar, saati her saniye günceller.
     * SLAYT DIŞI: Timeline ve KeyFrame. Slayttaki javax.swing.Timer (Slide05 s.37-38)
     * Swing'in zamanlayıcısıdır; JavaFX ekranındaki bir etiketi yalnızca JavaFX'in kendi
     * iş parçacığı değiştirebilir, Timeline da olayı o iş parçacığında çalıştırır.
     * Kullanım aynıdır: belli aralıkla bir dinleyicinin handle metodu çağrılır.
     */
    private void saatiBaslat() {
        saatiYaz();
        // Anonim iç sınıf dinleyici (Slide05 s.23-24): her saniye handle çağrılır.
        KeyFrame herSaniye = new KeyFrame(Duration.seconds(1), new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: her saniye bir kez çağrılır; saatiYaz üst çubuktaki tarihi ve saati yeniler.
             *
             * @param olay zamanlayıcının olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                saatiYaz();
            }
        });
        saatZamanlayicisi = new Timeline(herSaniye);
        saatZamanlayicisi.setCycleCount(Animation.INDEFINITE);
        saatZamanlayicisi.play();
    }

    /** O anki tarihi ve saati üst çubuğa yazar. */
    private void saatiYaz() {
        Date simdi = new Date();
        tarih.setText(Bicim.uzunTarihMetni(simdi));
        saat.setText(Bicim.saatMetni(simdi));
    }

    /**
     * Menüde verilen sıradaki düğmeyi seçili, öbürlerini seçili değil gösterir.
     *
     * @param seciliSira seçili düğmenin listedeki sırası
     */
    private void seciliDugmeyiIsaretle(int seciliSira) {
        for (int i = 0; i < menuDugmeleri.size(); i++) {
            Button dugme = menuDugmeleri.get(i);
            dugme.getStyleClass().remove("secili");
            if (i == seciliSira) {
                dugme.getStyleClass().add("secili");
            }
        }
    }

    /**
     * Ekran açılamadığında içerik alanına açıklama yazar.
     *
     * @param mesaj gösterilecek cümle
     */
    private void icerigeMesajYaz(String mesaj) {
        Label etiket = new Label(mesaj);
        etiket.setWrapText(true);
        etiket.getStyleClass().addAll("sonuc", "hata");
        VBox kutu = new VBox(etiket);
        kutu.getStyleClass().add("ekran");
        icerikAlani.setContent(kutu);
    }

    // ================================================================== iç sınıflar

    /*
     * İÇ SINIF (isimli): Çekirdekteki her kaydedilmiş değişiklikte AcilServisYonetimi bu nesnenin
     * veriDegisti metodunu çağırır. İç sınıf olduğu için dış sınıfın alanlarına (sonIslem,
     * acikEkran) doğrudan ulaşır (Slide05 s.18-22). Değişiklik, ekrandaki bir düğmenin olay
     * metodundan başladığı için bu çağrı JavaFX'in kendi iş parçacığındadır; etiket burada
     * güvenle değiştirilebilir.
     */
    private class DegisiklikGostergesi implements DegisiklikDinleyicisi {

        /**
         * AKIŞ: üst çubuğa "Son işlem: saat açıklama" yazılır; açık ekran liste gösteriyorsa
         * (Özet, Bekleme listesi, İstatistik ...) yeni veriyle yeniden doldurulur.
         *
         * @param aciklama çekirdeğin günlüğe yazdığı değişiklik cümlesi
         */
        @Override
        public void veriDegisti(String aciklama) {
            sonIslem.setText("Son işlem " + Bicim.saatMetni(new Date()) + ": " + aciklama);
            if (acikEkran != null) {
                acikEkran.yenile();
            }
        }
    }

    /*
     * İÇ SINIF (isimli): Ana pencerenin klavye kısayollarını dinler. Sahneye addEventFilter ile
     * eklenir; böylece imleç bir metin alanındayken de çalışır. Slayttaki KeyListener'ın
     * keyPressed metodunun karşılığı handle metodudur (Slide05 s.33-36).
     */
    private class KisayolDinleyicisi implements EventHandler<KeyEvent> {

        /** Ctrl ile ekran açan rakam tuşları (klavyenin üstündeki sıra); yeri + 1 = menüdeki sıra. */
        private final KeyCode[] rakamTuslari = {KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3, KeyCode.DIGIT4,
                KeyCode.DIGIT5, KeyCode.DIGIT6, KeyCode.DIGIT7, KeyCode.DIGIT8, KeyCode.DIGIT9};

        /** Aynı rakamların sağdaki sayı tuşlarındaki karşılıkları (aynı sırayla). */
        private final KeyCode[] sayiTuslari = {KeyCode.NUMPAD1, KeyCode.NUMPAD2, KeyCode.NUMPAD3, KeyCode.NUMPAD4,
                KeyCode.NUMPAD5, KeyCode.NUMPAD6, KeyCode.NUMPAD7, KeyCode.NUMPAD8, KeyCode.NUMPAD9};

        /**
         * AKIŞ: bir tuşa basılınca
         *   1) F1 -> onYardimClick (yardım penceresi), F5 -> açık ekranın yenile()'si,
         *   2) Ctrl + D -> onNobetRaporuClick, Ctrl + 1 ... 9 -> menüdeki o sıradaki ekran açılır,
         *   3) Ctrl + artı / eksi / 0 -> yazı boyutunu OlcekliKok'un dinleyicisi zaten değiştirdi;
         *      burada yalnızca alt çubuktaki yüzde yeniden yazılır,
         *   4) Esc -> açık ekranın escTusunaBasildi()'sı (form temizlenir),
         *   5) tanınan tuşta olay tüketilir (consume): metin alanına bir şey yazılmaz.
         *
         * @param olay JavaFX'in verdiği klavye olayı
         */
        @Override
        public void handle(KeyEvent olay) {
            KeyCode tus = olay.getCode();
            if (tus == KeyCode.F1) {
                olay.consume();
                onYardimClick();
            }
            else if (tus == KeyCode.F5) {
                olay.consume();
                if (acikEkran != null) {
                    acikEkran.yenile();
                }
            }
            else if (tus == KeyCode.ESCAPE && acikEkran != null) {
                acikEkran.escTusunaBasildi();
            }
            else if (olay.isShortcutDown()) {
                ctrlKisayolu(olay);
            }
        }

        /**
         * Ctrl ile basılan tuşları işler.
         *
         * @param olay klavye olayı (Ctrl basılı)
         */
        private void ctrlKisayolu(KeyEvent olay) {
            KeyCode tus = olay.getCode();
            if (tus == KeyCode.D) {
                olay.consume();
                onNobetRaporuClick();
            }
            // Rakam tuşu mu? Dizide aranır; dizideki yeri + 1, menüdeki sıradır (Ctrl + 1 ilk ekran).
            // Klavyenin üstündeki rakamlar da sağdaki sayı tuşları da aynı ekranı açar.
            for (int i = 0; i < rakamTuslari.length; i++) {
                if ((tus == rakamTuslari[i] || tus == sayiTuslari[i]) && i < ekranDosyalari.size()) {
                    olay.consume();
                    ekranAc(ekranDosyalari.get(i));
                }
            }
            if (tus == KeyCode.PLUS || tus == KeyCode.ADD || tus == KeyCode.EQUALS || tus == KeyCode.MINUS
                    || tus == KeyCode.SUBTRACT || tus == KeyCode.DIGIT0 || tus == KeyCode.NUMPAD0) {
                kisayolIpucunuYaz();
            }
        }
    }
}
