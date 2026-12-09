package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;

/*
 * DOSYA  : GirisDenetleyici.java
 * GÖREVİ : Oturum açma ekranının denetleyicisidir (MVC'deki Controller). Kullanıcı adı ve
 *          şifreyi AcilServisYonetimi.girisYap'a verir; doğruysa ana pencereyi açar, yanlışsa
 *          çekirdeğin mesajını sonuç etiketine yazar. Açılıştan kalan durumları da gösterir:
 *          1) veri klasörü başka bir programda açıksa (VeriKilitliHatasi) formun yerine kilit
 *             kartı: kilidi kimin tuttuğu, ne zamandan beri, kilit dosyasının tam yolu; "Yalnızca
 *             çık" ve kilit eskiyse açık onayla "Kilidi devral",
 *          2) yükleme uyarıları (getYuklemeUyarilari), atlanan bozuk satırların yedeği (tam yol)
 *             ve yedekten geri yüklemeden sonraki bilgi formun üstündeki uyarı bandında; band
 *             oturum açmayı engellemez.
 * KAVRAM : Labdaki oturum açma örneği: fx:id alanları, onAction ile bağlı olay metodu,
 *          sonuç etiketi                                         NYP_JavaFx s.13-36
 * KAVRAM : Kalıtım -> EkranDenetleyici'den türer, mesaj metotlarını miras alır  Slide02 s.3
 * KAVRAM : Çoklu catch, özelden genele: VeriKilitliHatasi, VeriDosyasiHatasi'nın alt sınıfıdır,
 *          önce yazılır                                          Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : Bilgi taşıyan özel istisna -> kilit kartı istisnanın getKilitSahibi, getKilitZamani,
 *          isEski metotlarından doldurulur                       Slide03 s.40-41
 * KAVRAM : static metot -> sahneyeYerlestir nesne olmadan çağrılır   Slide01 s.41-43
 * KAVRAM : Klavye olayı -> Esc formu temizler (FXML'de onKeyPressed)   Slide05 s.33-36
 * SLAYT DIŞI: PasswordField; slayttaki TextField şifreyi açıkça gösterir (nedeni giris.fxml'de).
 *          Platform.exit (JavaFX'i düzgün kapatır; stop() çalışır). initialize() (nedeni
 *          EkranDenetleyici'de).
 * İLİŞKİ : giris.fxml (görünüm), Oturum (yönetim nesnesi, kilit istisnası, yükleme hatası, giriş
 *          mesajı), AnaPencereDenetleyici (başarılı girişten sonra açılır), OnayPenceresiDenetleyici
 *          (kilidi devralma onayı), AcilServisYonetimi (girisYap, veriyiYukle(true),
 *          getYuklemeUyarilari, getAtlananSatirSayisi, getSonYedekKlasoru, getKilitDosyasi),
 *          OlcekliKok (ekran değişince sahnenin içeriği değişir).
 * NEDEN  : Labda kullanıcı adı ve şifre denetleyicinin içinde sabit metinle karşılaştırılıyordu
 *          (s.35). Burada karşılaştırma çekirdekte yapılır; denetleyici yalnızca sonucu gösterir.
 *          Böylece şifre kuralı tek yerde kalır.
 * NEDEN  : Kilit taze ise "devral" hiç sunulmaz: öbür program hâlâ çalışıyor olabilir ve iki
 *          program aynı dosyalara yazarsa biri öbürünün kaydını siler. Eski kilit (ESKIME_SAATI
 *          saatten eski ya da zamanı ileride) yalnızca kullanıcı sahibini ve zamanını gördükten
 *          sonra onaylarsa devralınır; kararı çekirdek değil kullanıcı verir.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=giris -Dekran.durum=...):
 *   (boş)          yanlış şifreyle bir deneme; sonuç etiketinde çekirdeğin mesajı
 *   temiz          boş form
 *   devral-onayi   (kilitli veri durumuyla birlikte) "Kilidi devral" onay penceresi açık
 *   Kilit ve uyarı görüntüleri veri durumlarıyla alınır: kilitli, kilitli-taze, uyarili
 *   (bkz. EkranGoruntusu).
 */
public class GirisDenetleyici extends EkranDenetleyici {

    /** Ekranın dosya adı; çıkışta bu ekrana dönülür. */
    public static final String FXML_DOSYASI = "giris.fxml";

    @FXML
    private TextField kullaniciAdi;

    @FXML
    private PasswordField sifre;

    /** Oturum açma formunun kartı; kilit varken gizlenir. */
    @FXML
    private VBox girisKarti;

    /** Uyarı bandı (yükleme uyarıları, atlanan satırlar, geri yükleme bilgisi); uyarı yoksa gizli. */
    @FXML
    private VBox uyariBandi;

    /** Banttaki başlık: tek uyarıda "UYARI", birden çokta "UYARI (2)". */
    @FXML
    private Label uyariBasligi;

    /** Formun altındaki hesap bilgisi (kipe göre metni hesapBilgisiniYaz yazar). */
    @FXML
    private Label hesapBilgisi;

    /** Bandın satırları (her uyarı bir etiket) bu kutuya eklenir. */
    @FXML
    private VBox uyariSatirlari;

    /** Kilit kartı; veri klasörü başka bir programda açıksa formun yerine görünür. */
    @FXML
    private VBox kilitKarti;

    @FXML
    private Label kilitSahibi;

    @FXML
    private Label kilitZamani;

    @FXML
    private Label kilitDosyasi;

    @FXML
    private Label kilitNotu;

    @FXML
    private Button kilidiDevralDugmesi;

    @FXML
    private Button yalnizcaCikDugmesi;

    /** Kilit kartının kendi sonuç etiketi (devralma başarısız olursa). */
    @FXML
    private Label kilitSonucu;

    /** Sol şeritteki "SUNUM KİPİ: geçici veri" işareti. */
    @FXML
    private Label sunumIsareti;

    /**
     * FXML yüklendikten sonra JavaFX tarafından kendiliğinden çağrılır.
     * AKIŞ:
     *   1) sunum kipindeyse sol şeritteki işaret görünür,
     *   2) veri klasörü kilitliyse (Oturum.getKilitHatasi) form gizlenir, kilit kartı doldurulur,
     *   3) uyarı metinleri toplanır (uyarilariTopla) ve varsa bantta gösterilir.
     */
    @FXML
    public void initialize() {
        gosterGizle(sunumIsareti, Oturum.isSunumKipi());
        VeriKilitliHatasi kilit = Oturum.getKilitHatasi();
        gosterGizle(kilitKarti, kilit != null);
        gosterGizle(girisKarti, kilit == null);
        if (kilit != null) {
            kilitKartiniDoldur(kilit);
        }
        uyarilariGoster(uyarilariTopla());
        hesapBilgisiniYaz();
    }

    /**
     * Formun altındaki hesap bilgisini yazar. Sunum ve ekran görüntüsü kiplerinde veri her
     * seferinde yeni kurulur, deneme hesaplarının şifresi kesin olarak bilinir ve yazılır. Gerçek
     * veri klasöründe şifre değiştirilmiş olabilir: ekran kayıtlı bir şifreyi bilmez ve göstermez;
     * yalnızca ilk açılışın şifresi ve değiştirilmesi gerektiği söylenir.
     */
    private void hesapBilgisiniYaz() {
        if (Oturum.isSunumKipi() || Oturum.isEkranGoruntusuKipi()) {
            hesapBilgisi.setText("Deneme hesapları: elif (doktor, yönetici), isil (hemşire), gokhan (kayıt "
                    + "görevlisi); şifre hepsinde 1234. Bu sürümdeki bütün hasta ve personel bilgileri uydurmadır.");
        }
        else {
            hesapBilgisi.setText("İlk açılışta elif, isil ve gokhan hesapları 1234 şifresiyle oluşturulur; bu "
                    + "şifreyi oturum açtıktan sonra menüdeki \"Şifre değiştir\" ile değiştirin. Bütün hasta ve "
                    + "personel bilgileri uydurmadır.");
        }
    }

    /**
     * AKIŞ: "Giriş yap" düğmesine (ya da Enter tuşuna) basılınca
     *   1) veriler açılışta okunamadıysa (Oturum.getYuklemeHatasi) oturum açılmaz; personel
     *      listesi boş olduğu için her deneme "şifre hatalı" der, bu da yanıltıcı olurdu,
     *   2) kullanıcı adı ve şifre alanlardan okunur; boş olan alan adıyla bildirilir,
     *   3) AcilServisYonetimi.girisYap çağrılır; çekirdek personel listesinde arar,
     *   4) bulunamazsa KayitBulunamadiHatasi gelir: mesajı kırmızıyla yazılır, şifre silinir,
     *   5) bulunursa yükleme uyarıları "görüldü" sayılır (bir sonraki çıkışta yeniden gösterilmez),
     *      AnaPencereDenetleyici.sahneyeYerlestir ana pencereyi aynı sahneye koyar;
     *      menü, oturum açan personelin rolüne göre orada kurulur. Ana pencere yüklenemezse
     *      çekirdekte açılan oturum yeniden kapatılır.
     * FXML'deki onAction="#onGirisYapClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGirisYapClick() {
        if (Oturum.getYuklemeHatasi() != null) {
            hataGoster("Veriler açılamadığı için oturum açılamaz. Yukarıdaki uyarıda yazan sorunu giderip "
                    + "programı yeniden açın.");
            return;
        }
        String ad = kullaniciAdi.getText().trim();
        String girilenSifre = sifre.getText();
        alanIsaretle(kullaniciAdi, false);
        alanIsaretle(sifre, false);

        if (ad.isEmpty()) {
            alanHatasiGoster(kullaniciAdi, "Kullanıcı adı boş bırakılamaz.");
            return;
        }
        if (girilenSifre.isEmpty()) {
            alanHatasiGoster(sifre, "Şifre boş bırakılamaz.");
            return;
        }

        try {
            // Dönen Personel nesnesi burada gerekmez; ana pencere onu getAktifPersonel ile alır.
            getYonetim().girisYap(ad, girilenSifre);
            Oturum.setYuklemeUyarilariGoruldu(true);
            AnaPencereDenetleyici.sahneyeYerlestir(sifre.getScene());
        }
        catch (KayitBulunamadiHatasi ex) {
            // Çekirdeğin mesajı adın mı şifrenin mi yanlış olduğunu söylemez; bilerek öyle.
            sifre.clear();
            sifre.requestFocus();
            hataGoster(ex.getMessage() + ".");
        }
        catch (IOException ex) {
            // Ana pencere açılmadıysa oturum da açık kalmamalı; yoksa sonraki işlemler bu
            // kişinin adına yapılırdı.
            getYonetim().cikisYap();
            hataGoster("Ana pencere açılamadı: " + ex.getMessage());
        }
    }

    /**
     * AKIŞ: kilit kartındaki "Yalnızca çık" düğmesine basılınca Platform.exit JavaFX'i kapatır;
     * AcilServisUygulamasi.stop çalışır: bu program kilidi almadığı için hiçbir dosyaya yazmaz,
     * kapat() yalnızca kendi kilidini bırakabileceği için öbür programın kilidine dokunmaz.
     * FXML'deki onAction="#onYalnizcaCikClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYalnizcaCikClick() {
        Platform.exit();
    }

    /**
     * AKIŞ: kilit kartındaki "Kilidi devral" düğmesine basılınca (yalnızca kilit eskiyse görünür)
     *   1) onay penceresi kilidin sahibini ve zamanını yeniden yazarak sorar; vazgeçilirse bir
     *      şey olmaz,
     *   2) AcilServisYonetimi.veriyiYukle(true) eski kilidi devralır ve dosyaları okur,
     *   3) başarılıysa Oturum'daki kilit istisnası silinir, giriş ekranı yeniden yüklenir;
     *      yeni ekran "eski kilit devralındı" uyarısını bantta gösterir,
     *   4) kilit bu arada tazelendiyse (öbür program çalışıyor) kart yeni bilgiyle yenilenir;
     *      dosyalar okunamazsa neden kartın altına yazılır.
     * FXML'deki onAction="#onKilidiDevralClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKilidiDevralClick() {
        VeriKilitliHatasi kilit = Oturum.getKilitHatasi();
        if (kilit == null || !onayIste("Eski kilit devralınsın mı?", devralmaAciklamasi(kilit), "Kilidi devral")) {
            return;
        }
        try {
            getYonetim().veriyiYukle(true);
            Oturum.setKilitHatasi(null);
            sahneyeYerlestir(kilitKarti.getScene());
        }
        catch (VeriKilitliHatasi ex) {
            Oturum.setKilitHatasi(ex);
            kilitKartiniDoldur(ex);
            mesajYaz(kilitSonucu, "Kilit devralınamadı: " + ex.getMessage() + ".", true);
        }
        catch (VeriDosyasiHatasi ex) {
            mesajYaz(kilitSonucu, "Kilit devralındı ama veriler okunamadı: " + ex.getMessage()
                    + ". Program kayıt yapmadan açık kalır; dosyayı düzeltip yeniden açın.", true);
        }
        catch (GecersizVeriHatasi ex) {
            mesajYaz(kilitSonucu, "Veriler hazırlanamadı: " + ex.getMessage() + ".", true);
        }
        catch (IOException ex) {
            mesajYaz(kilitSonucu, "Kilit devralındı; giriş ekranı yeniden açılamadı: " + ex.getMessage(), true);
        }
    }

    /**
     * AKIŞ: oturum açma kartında bir tuşa basılınca tuş Esc ise escTusunaBasildi formu temizler.
     * Giriş ekranında ana pencere (ve onun kısayol dinleyicisi) olmadığı için Esc burada dinlenir.
     * FXML'deki onKeyPressed="#onTusaBasildi" bu metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği klavye olayı
     */
    @FXML
    protected void onTusaBasildi(KeyEvent olay) {
        if (olay.getCode() == KeyCode.ESCAPE) {
            escTusunaBasildi();
        }
    }

    /** Formu temizler: iki alan boşalır, mesaj silinir, imleç kullanıcı adına gider. */
    @Override
    public void escTusunaBasildi() {
        kullaniciAdi.clear();
        sifre.clear();
        mesajTemizle();
        kullaniciAdi.requestFocus();
    }

    /**
     * Oturum açma ekranının yardım metni. (Ana pencere açılmadan önce F1 yoktur; metin, ekranın
     * ne yaptığını tek yerde anlatmak için yazılır.)
     *
     * @return yardım metni
     */
    @Override
    public String yardimMetni() {
        return "Kullanıcı adı ve şifreyle oturum açılır; menüde yalnızca rolün yapabileceği ekranlar görünür. "
                + "Veri klasörü başka bir programda açıksa bu ekran kilidin sahibini ve kilit dosyasının yerini "
                + "gösterir; program kayıt yapmadan açılmıştır.";
    }

    /**
     * Rapor görüntüsü için: yanlış şifreyle bir deneme yapılır; sonuç etiketinde çekirdeğin
     * hata mesajı görünür, imleç yeniden yazılacak şifre alanında durur.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        if (Oturum.getKilitHatasi() != null) {
            return;
        }
        kullaniciAdi.setText("isil");
        sifre.setText("12345");
        onGirisYapClick();
    }

    /**
     * Ekran görüntüsünün durumunu hazırlar (bkz. dosya başındaki liste).
     *
     * @param durum durumun adı; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("temiz")) {
            kullaniciAdi.requestFocus();
        }
        else if (durum.equals("devral-onayi")) {
            onKilidiDevralClick();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    /**
     * Oturum açma ekranını yükler ve verilen sahnede gösterir (çıkışta ve kilit devralındıktan
     * sonra kullanılır).
     *
     * @param sahne pencerenin sahnesi
     * @return yüklenen ekranın denetleyicisi
     * @throws IOException giris.fxml bulunamaz ya da okunamazsa
     */
    public static GirisDenetleyici sahneyeYerlestir(Scene sahne) throws IOException {
        // Labdaki yükleme satırının aynısı (NYP_JavaFx s.3); fark, yeni bir Scene yerine
        // var olan sahnenin içeriğinin değiştirilmesi: pencere boyutu ve konumu korunur.
        FXMLLoader yukleyici = new FXMLLoader(GirisDenetleyici.class.getResource(FXML_DOSYASI));
        Parent kok = yukleyici.load();
        OlcekliKok.icerigiDegistir(sahne, kok);
        return yukleyici.getController();
    }

    // ================================================================== yardımcı metotlar

    /**
     * Kilit kartını istisnanın bilgileriyle doldurur; "Kilidi devral" yalnızca kilit eskiyse görünür.
     *
     * @param kilit yüklemede yakalanan kilit istisnası
     */
    private void kilitKartiniDoldur(VeriKilitliHatasi kilit) {
        kilitSahibi.setText(kilit.getKilitSahibi());
        kilitZamani.setText(Bicim.tarihSaatMetni(kilit.getKilitZamani()));
        kilitDosyasi.setText(getYonetim().getKilitDosyasi().getAbsolutePath());
        gosterGizle(kilidiDevralDugmesi, kilit.isEski());
        if (kilit.isEski()) {
            kilitNotu.setText("Kilit " + VeriKilidi.ESKIME_SAATI + " saatten eski (ya da zamanı ileride): öbür program "
                    + "büyük olasılıkla kapanmadan sonlandı. Öbür programın kapalı olduğundan eminseniz kilidi "
                    + "devralabilirsiniz (eskime süresi proje varsayımıdır).");
        }
        else {
            kilitNotu.setText("Öbür program hâlâ çalışıyor olabilir. İki program aynı dosyalara yazarsa biri öbürünün "
                    + "kaydını siler. Öbür programı kapatıp bu programı yeniden açın. Başka program açık "
                    + "değilse (ör. program Görev Yöneticisi'nden sonlandırıldıysa) yukarıdaki kilit dosyasını "
                    + "silip programı yeniden açın.");
            yalnizcaCikDugmesi.setDefaultButton(true);
        }
    }

    /**
     * @param kilit kilit istisnası
     * @return onay penceresinde yazacak açıklama
     */
    private String devralmaAciklamasi(VeriKilitliHatasi kilit) {
        return "Kilidi tutan: " + kilit.getKilitSahibi() + ", son yenileme: "
                + Bicim.tarihSaatMetni(kilit.getKilitZamani()) + ".\n\nDevam ederseniz bu program veri "
                + "klasörünü yazmak için açar. Öbür program hâlâ açıksa kapatın; iki program aynı anda yazarsa "
                + "kayıtlar kaybolabilir. Devralma işlem günlüğüne yazılır.";
    }

    /**
     * Giriş ekranında gösterilecek bütün uyarıları sırayla toplar.
     *
     * @return uyarı cümleleri; yoksa boş liste
     */
    private ArrayList<String> uyarilariTopla() {
        ArrayList<String> uyarilar = new ArrayList<String>();
        if (Oturum.getYuklemeHatasi() != null) {
            uyarilar.add(Oturum.getYuklemeHatasi());
        }
        String mesaj = Oturum.girisMesajiniAl();
        if (mesaj != null) {
            uyarilar.add(mesaj);
        }
        AcilServisYonetimi yonetim = getYonetim();
        // Uyarılar bir oturum açılarak görüldüyse her çıkışta yeniden gösterilmez.
        if (yonetim == null || !yonetim.isYazmayaAcik() || Oturum.isYuklemeUyarilariGoruldu()) {
            return uyarilar;
        }
        ArrayList<String> yukleme = yonetim.getYuklemeUyarilari();
        for (int i = 0; i < yukleme.size(); i++) {
            uyarilar.add(Bicim.cumleBitir(yukleme.get(i)));
        }
        if (yonetim.getAtlananSatirSayisi() > 0) {
            uyarilar.add(Bicim.atlananSatirMetni(yonetim.getAtlananSatirSayisi(), yonetim.getSonYedekKlasoru()));
        }
        return uyarilar;
    }

    /**
     * Uyarıları banda yazar; uyarı yoksa bandı gizler.
     *
     * @param uyarilar gösterilecek cümleler
     */
    private void uyarilariGoster(ArrayList<String> uyarilar) {
        gosterGizle(uyariBandi, !uyarilar.isEmpty());
        uyariSatirlari.getChildren().clear();
        if (uyarilar.size() == 1) {
            uyariBasligi.setText("UYARI");
        }
        else {
            uyariBasligi.setText("UYARI (" + uyarilar.size() + ")");
        }
        for (int i = 0; i < uyarilar.size(); i++) {
            Label satir = new Label(uyarilar.get(i));
            satir.setWrapText(true);
            satir.setMaxWidth(Double.MAX_VALUE);
            // En az yükseklik = istenen yükseklik: kırılan satırların hepsi görünür, kesilmez.
            satir.setMinHeight(Label.USE_PREF_SIZE);
            satir.getStyleClass().add("uyari-satiri");
            uyariSatirlari.getChildren().add(satir);
        }
    }
}
