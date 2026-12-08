package com.acilservis.arayuz;

import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.File;
import java.io.IOException;

/*
 * DOSYA  : GirisDenetleyici.java
 * GÖREVİ : Oturum açma ekranının denetleyicisidir (MVC'deki Controller). Kullanıcı adı ve
 *          şifreyi AcilServisYonetimi.girisYap'a verir; doğruysa ana pencereyi açar, yanlışsa
 *          çekirdeğin mesajını sonuç etiketine yazar. Açılışta veri dosyalarında sorun
 *          çıktıysa bunu da formun üstünde gösterir.
 * KAVRAM : Labdaki oturum açma örneği: fx:id alanları, onAction ile bağlı olay metodu,
 *          sonuç etiketi                                         NYP_JavaFx s.13-36
 * KAVRAM : Kalıtım -> EkranDenetleyici'den türer, mesaj metotlarını miras alır  Slide02 s.3
 * KAVRAM : try-catch ile çekirdeğin özel istisnasını yakalama    Slide03 s.18-19, s.40-41
 * KAVRAM : static metot -> sahneyeYerlestir nesne olmadan çağrılır   Slide01 s.41-43
 * SLAYT DIŞI: PasswordField; slayttaki TextField şifreyi açıkça gösterir (nedeni giris.fxml'de).
 *          initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : giris.fxml (görünüm), Oturum (yönetim nesnesi), AnaPencereDenetleyici
 *          (başarılı girişten sonra açılır), AcilServisYonetimi.girisYap
 * NEDEN  : Labda kullanıcı adı ve şifre denetleyicinin içinde sabit metinle karşılaştırılıyordu
 *          (s.35). Burada karşılaştırma çekirdekte yapılır; denetleyici yalnızca sonucu gösterir.
 *          Böylece şifre kuralı tek yerde kalır.
 */
public class GirisDenetleyici extends EkranDenetleyici {

    /** Ekranın dosya adı; çıkışta bu ekrana dönülür. */
    public static final String FXML_DOSYASI = "giris.fxml";

    @FXML
    private TextField kullaniciAdi;

    @FXML
    private PasswordField sifre;

    /** Açılıştaki veri sorunlarının yazıldığı kutu; sorun yoksa gizlidir. */
    @FXML
    private Label uyari;

    /**
     * FXML yüklendikten sonra JavaFX tarafından kendiliğinden çağrılır. Veriler açılışta
     * okunamadıysa ya da bozuk satırlar atlandıysa bunu formun üstünde gösterir.
     */
    @FXML
    public void initialize() {
        AcilServisYonetimi yonetim = getYonetim();
        String mesaj = null;
        if (Oturum.getYuklemeHatasi() != null) {
            mesaj = Oturum.getYuklemeHatasi();
        }
        else if (yonetim != null && yonetim.getAtlananSatirSayisi() > 0) {
            mesaj = "Veri dosyalarında okunamayan " + yonetim.getAtlananSatirSayisi()
                    + " satır atlandı. Dosyaların önceki hali yedeklendi";
            File yedek = yonetim.getSonYedekKlasoru();
            if (yedek != null) {
                mesaj = mesaj + ": " + yedek.getName();
            }
            mesaj = mesaj + ". Satırlar elle düzeltilmezse bir sonraki kayıtta dosyadan silinir.";
        }
        if (mesaj != null) {
            uyari.setText(mesaj);
            // managed: false iken etiket yer kaplamaz; true yapılınca formda yerini alır.
            uyari.setManaged(true);
            uyari.setVisible(true);
        }
    }

    /**
     * AKIŞ: "Giriş yap" düğmesine (ya da Enter tuşuna) basılınca
     *   1) veriler açılışta okunamadıysa (Oturum.getYuklemeHatasi) oturum açılmaz; personel
     *      listesi boş olduğu için her deneme "şifre hatalı" der, bu da yanıltıcı olurdu,
     *   2) kullanıcı adı ve şifre alanlardan okunur; boş olan alan adıyla bildirilir,
     *   3) AcilServisYonetimi.girisYap çağrılır; çekirdek personel listesinde arar,
     *   4) bulunamazsa KayitBulunamadiHatasi gelir: mesajı kırmızıyla yazılır, şifre silinir,
     *   5) bulunursa AnaPencereDenetleyici.sahneyeYerlestir ana pencereyi aynı sahneye koyar;
     *      menü, oturum açan personelin rolüne göre orada kurulur. Ana pencere yüklenemezse
     *      çekirdekte açılan oturum yeniden kapatılır.
     * FXML'deki onAction="#onGirisYapClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGirisYapClick() {
        if (Oturum.getYuklemeHatasi() != null) {
            hataGoster("Veriler okunamadığı için oturum açılamaz. Yukarıda adı geçen dosyayı düzeltip "
                    + "programı yeniden açın.");
            return;
        }
        String ad = kullaniciAdi.getText().trim();
        String girilenSifre = sifre.getText();
        alanIsaretle(kullaniciAdi, false);
        alanIsaretle(sifre, false);

        if (ad.isEmpty()) {
            alanIsaretle(kullaniciAdi, true);
            hataGoster("Kullanıcı adı boş bırakılamaz.");
            return;
        }
        if (girilenSifre.isEmpty()) {
            alanIsaretle(sifre, true);
            hataGoster("Şifre boş bırakılamaz.");
            return;
        }

        try {
            // Dönen Personel nesnesi burada gerekmez; ana pencere onu getAktifPersonel ile alır.
            getYonetim().girisYap(ad, girilenSifre);
            AnaPencereDenetleyici.sahneyeYerlestir(sifre.getScene());
        }
        catch (KayitBulunamadiHatasi ex) {
            // Çekirdeğin mesajı adın mı şifrenin mi yanlış olduğunu söylemez; bilerek öyle.
            sifre.clear();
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
     * Rapor görüntüsü için: yanlış şifreyle bir deneme yapılır; sonuç etiketinde çekirdeğin
     * hata mesajı görünür, imleç yeniden yazılacak şifre alanında durur.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        kullaniciAdi.setText("isil");
        sifre.setText("12345");
        onGirisYapClick();
        sifre.requestFocus();
    }

    /**
     * Oturum açma ekranını yükler ve verilen sahnenin kökü yapar (çıkışta kullanılır).
     *
     * @param sahne pencerenin sahnesi
     * @return yüklenen ekranın denetleyicisi
     * @throws IOException giris.fxml bulunamaz ya da okunamazsa
     */
    public static GirisDenetleyici sahneyeYerlestir(Scene sahne) throws IOException {
        // Labdaki yükleme satırının aynısı (NYP_JavaFx s.3); fark, yeni bir Scene yerine
        // var olan sahnenin kökünün değiştirilmesi: pencere boyutu ve konumu korunur.
        FXMLLoader yukleyici = new FXMLLoader(GirisDenetleyici.class.getResource(FXML_DOSYASI));
        Parent kok = yukleyici.load();
        sahne.setRoot(kok);
        // Yazı tipi kök öğeye yazıldığı için yeni köke yeniden uygulanır.
        FontSecici.uygula(sahne);
        return yukleyici.getController();
    }
}
