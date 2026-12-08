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
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : AnaPencereDenetleyici.java
 * GÖREVİ : Oturum açıldıktan sonraki ana pencerenin denetleyicisidir. Sol menüyü oturum açan
 *          personelin rolüne göre kurar, üst çubuğa adını, rolünü ve çalışan saati yazar,
 *          menüde seçilen ekranın FXML dosyasını içerik alanına yükler, "Oturumu kapat"
 *          düğmesiyle oturum açma ekranına döner.
 * KAVRAM : Çok biçimlilik ve dinamik bağlama -> menü kurulurken her ekran için
 *          kullanici.yapabilirMi(islem) çağrılır. "kullanici" değişkeninin türü Personel'dir,
 *          ama çalışan gövde nesnenin gerçek sınıfınınkidir: doktor, hemşire ya da kayıt
 *          görevlisi kendi yapabilirMi metoduyla "evet/hayır" der. Bu sınıfta hiçbir yerde
 *          "doktor ise şu menü" diye if yazılmaz                           Slide02 s.29-33
 * KAVRAM : Anonim iç sınıf dinleyici -> menü düğmeleri ve saat         Slide05 s.23-24
 * KAVRAM : İsimli iç sınıf dinleyici -> DegisiklikGostergesi, çekirdeğin DegisiklikDinleyicisi
 *          arayüzünü uygular: düğmeye ActionListener eklemekle aynı model; kaynak bu kez
 *          AcilServisYonetimi'dir, olay "kaydedilmiş bir değişiklik"tir     Slide05 s.11-13, s.18-22
 * KAVRAM : instanceof ve tür dönüşümü (casting)                         Slide02 s.34-37
 * KAVRAM : ArrayList -> menü düğmeleri ve ekran dosyaları              Slide01 s.81-88
 * KAVRAM : FXMLLoader ile ekran yükleme                                NYP_JavaFx s.3, s.16
 * İLİŞKİ : ana-pencere.fxml (görünüm), Oturum (yönetim nesnesi), EkranDenetleyici (içerik
 *          ekranlarının üst sınıfı), GirisDenetleyici (çıkışta geri dönülen ekran),
 *          yonetim.DegisiklikDinleyicisi (üst çubuktaki "Son işlem" ve açık ekranın yenilenmesi)
 * SLAYT DIŞI: ScrollPane ve VBox (içerik alanı ve menü kutusu; nedeni ana-pencere.fxml'de),
 *          Timeline (saat; nedeni saatiBaslat'ta).
 * SLAYT DIŞI: initialize(). Labdaki denetleyicide yalnızca @FXML alanları ve olay metodu
 *          var. FXMLLoader, FXML'deki öğeleri oluşturup @FXML alanlarına koyduktan SONRA
 *          "initialize" adlı metodu kendiliğinden çağırır. Yapıcı çalışırken alanlar henüz
 *          null olduğundan menü ve üst çubuk yapıcıda değil burada kurulur. (Bu sınıf
 *          EkranDenetleyici'den türemez; öbür ekranlar aynı açıklamayı oradan alır.)
 * NEDEN  : Menü düğmeleri FXML'e tek tek yazılsaydı her yeni ekran için üç yer (FXML'deki
 *          düğme, olay metodu, yetki satırı) değiştirilmek zorunda kalırdı. Burada her ekran
 *          ekranlariKaydet() içinde TEK satırla tanıtılır; düğme ve olayı kodda oluşur.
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
 *      ekranGoruntusuIcinHazirla() metodunu doldurur.
 *   3) ekranlariKaydet() içine menüdeki yerine bir satır eklenir, ör.:
 *          ekranEkle("Yataklar", "yatak.fxml", Islem.YATAK_YONETIMI);
 *      Üçüncü parametre, ekranı görebilmek için gereken işlemdir (Islem sınıfı);
 *      herkesin görebileceği ekran için HERKES yazılır.
 *   4) Rapor görüntüsü için AcilServisUygulamasi.ekranGoruntusuKullanicisi içine ekranın
 *      adıyla bir case eklenir (hangi kullanıcıyla açılacağı).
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

    /** Oturum açmış personel; menü bu nesnenin yetkilerine göre kurulur. */
    private Personel kullanici;

    /** Menüdeki düğmeler; i. düğme i. ekran dosyasını açar. */
    private ArrayList<Button> menuDugmeleri = new ArrayList<Button>();

    /** Menüdeki ekranların FXML dosya adları, düğmelerle aynı sırada. */
    private ArrayList<String> ekranDosyalari = new ArrayList<String>();

    /** Üst çubuktaki saati her saniye güncelleyen zamanlayıcı. */
    private Timeline saatZamanlayicisi;

    /** İçerik alanında açık olan ekranın denetleyicisi; veri değişince yenilenir. */
    private EkranDenetleyici acikEkran;

    /** Yönetim nesnesine eklenen değişiklik dinleyicisi; oturum kapanırken çıkarılır. */
    private DegisiklikGostergesi degisiklikGostergesi = new DegisiklikGostergesi();

    /**
     * FXML yüklendikten sonra JavaFX tarafından kendiliğinden çağrılır.
     * AKIŞ:
     *   1) oturum açmış personel Oturum -> AcilServisYonetimi.getAktifPersonel'den alınır,
     *   2) üst çubuğa adı ve rolü yazılır,
     *   3) ekranlariKaydet() menüyü rol yetkisine göre kurar,
     *   4) saat başlatılır, değişiklik dinleyicisi yönetim nesnesine eklenir,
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
        // Yönetici ekranları: PERSONEL_YONETIMI yalnızca yönetici yetkisi olan personelde "evet" der.
        ekranEkle("Personel", "personel.fxml", Islem.PERSONEL_YONETIMI);
        ekranEkle("Yönetim", "yonetim.fxml", Islem.PERSONEL_YONETIMI);
        ekranEkle("Sistem bilgisi", "kurulum.fxml", Islem.PERSONEL_YONETIMI);
    }

    /**
     * Personelin yetkisi varsa menüye bir düğme ekler.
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

    /**
     * AKIŞ: "Oturumu kapat" düğmesine basılınca
     *   1) saat zamanlayıcısı durdurulur, değişiklik dinleyicisi yönetim nesnesinden çıkarılır
     *      (kapanan pencere haber almaya devam etmesin),
     *   2) AcilServisYonetimi.cikisYap oturumu kapatır (günlüğe satır yazar),
     *   3) GirisDenetleyici.sahneyeYerlestir oturum açma ekranını aynı pencereye koyar.
     * FXML'deki onAction="#onOturumuKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOturumuKapatClick() {
        if (saatZamanlayicisi != null) {
            saatZamanlayicisi.stop();
        }
        Oturum.getYonetim().dinleyiciCikar(degisiklikGostergesi);
        Oturum.getYonetim().cikisYap();
        try {
            GirisDenetleyici.sahneyeYerlestir(saat.getScene());
        }
        catch (IOException ex) {
            icerigeMesajYaz("Oturum kapatıldı ama giriş ekranı açılamadı: " + ex.getMessage());
        }
    }

    /**
     * Ana pencereyi yükler ve verilen sahnenin kökü yapar. Oturum açıldıktan sonra
     * çağrılmalıdır; menü getAktifPersonel'e göre kurulur.
     *
     * @param sahne pencerenin sahnesi
     * @return ana pencerenin denetleyicisi
     * @throws IOException ana-pencere.fxml ya da ilk ekran yüklenemezse
     */
    public static AnaPencereDenetleyici sahneyeYerlestir(Scene sahne) throws IOException {
        FXMLLoader yukleyici = new FXMLLoader(AnaPencereDenetleyici.class.getResource(FXML_DOSYASI));
        Parent kok = yukleyici.load();
        sahne.setRoot(kok);
        // Yazı tipi kök öğeye yazıldığı için yeni köke yeniden uygulanır.
        FontSecici.uygula(sahne);
        return yukleyici.getController();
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
         * (Özet, Bekleme listesi) yeni veriyle yeniden doldurulur.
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
}
