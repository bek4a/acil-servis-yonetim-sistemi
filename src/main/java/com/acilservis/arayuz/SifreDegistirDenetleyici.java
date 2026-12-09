package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Personel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

import java.io.IOException;

/*
 * DOSYA  : SifreDegistirDenetleyici.java
 * GÖREVİ : "Şifre değiştir" penceresinin denetleyicisidir. Oturum açmış kullanıcının eski
 *          şifresini, yeni şifresini ve yeni şifrenin tekrarını alır, AcilServisYonetimi.sifreDegistir
 *          ile değiştirir. Hatayı alanın adıyla gösterir; imleç ilk yanlış alana gider.
 * KAVRAM : fx:id alanları ve onAction olay metodu                       NYP_JavaFx s.30-35
 * KAVRAM : Çoklu catch; özel istisnalar ayrı ayrı yakalanır              Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : Alan adı taşıyan özel istisna -> GecersizVeriHatasi.getAlanAdi() hangi alanın
 *          işaretleneceğini söyler ("Eski şifre", "Yeni şifre", "Şifre")  Slide03 s.40-41
 * KAVRAM : static metot -> ac() pencereyi kendisi kurar                 Slide01 s.41-43
 * SLAYT DIŞI: PasswordField (yazılanı nokta olarak gösterir).
 * İLİŞKİ : sifre-degistir.fxml (görünüm), AltPencere, AnaPencereDenetleyici ("Şifre değiştir"
 *          düğmesi), AcilServisYonetimi.sifreDegistir, EkranDenetleyici (alanIsaretle, mesajYaz).
 * NEDEN  : Şifre hiçbir yerde gösterilmez ve saklanmaz; çekirdek yalnızca tuzlu özetini tutar
 *          (Personel.setSifre). "Yeni şifre (tekrar)" yalnızca ekranda denetlenir: amaç yazım
 *          hatasıyla kimsenin bilmediği bir şifre konmasını önlemektir, çekirdeğin kuralı değildir.
 */
public class SifreDegistirDenetleyici {

    @FXML
    private Label kullaniciBilgisi;

    @FXML
    private PasswordField eskiSifre;

    @FXML
    private PasswordField yeniSifre;

    @FXML
    private PasswordField yeniSifreTekrar;

    @FXML
    private Label sonuc;

    /** Şifre bu pencerede değiştirildiyse true; ana pencere buna bakıp başarı mesajı yazar. */
    private boolean degisti = false;

    /**
     * Şifre değiştirme penceresini açar. Normalde kullanıcı kapatana kadar bekler; ekran görüntüsü
     * kipinde beklemeden döner (örnek hata göstermek için denetleyici döndürülür).
     * AKIŞ:
     *   1) AltPencere sifre-degistir.fxml'i yükler; bu sınıfın bir nesnesi oluşur,
     *   2) pencerenin üstüne oturum açmış kişinin adı yazılır,
     *   3) pencere gösterilir; şifre değişince onDegistirClick pencereyi kapatır, ac() döner;
     *      çağıran isDegisti() ile sonucu öğrenir.
     *
     * @param sahipOge pencerenin üstünde açılacağı ana penceredeki bir öğe
     * @return pencerenin denetleyicisi; pencere açılamadıysa null
     */
    public static SifreDegistirDenetleyici ac(Node sahipOge) {
        try {
            AltPencere pencere = new AltPencere("sifre-degistir.fxml", "Şifre değiştir", sahipOge);
            SifreDegistirDenetleyici denetleyici = (SifreDegistirDenetleyici) pencere.getDenetleyici();
            Personel aktif = Oturum.getYonetim().getAktifPersonel();
            if (aktif != null) {
                denetleyici.kullaniciBilgisi.setText(aktif.getAdSoyad() + " (" + aktif.getKullaniciAdi() + ")");
            }
            pencere.goster();
            return denetleyici;
        }
        catch (IOException ex) {
            System.out.println("Şifre penceresi açılamadı: " + ex.getMessage());
            return null;
        }
    }

    /**
     * AKIŞ: "Şifreyi değiştir" düğmesine (ya da Enter'a) basılınca
     *   1) işaretler kaldırılır; boş alan varsa ilk boş alan adıyla bildirilir,
     *   2) yeni şifre ile tekrarı aynı değilse "Yeni şifre (tekrar)" işaretlenir,
     *   3) AcilServisYonetimi.sifreDegistir eski şifreyi denetler, yeni şifreyi kurala göre
     *      denetleyip tuzlu özet olarak saklar ve kaydeder,
     *   4) GecersizVeriHatasi gelirse alan adına göre alan işaretlenir; VeriDosyasiHatasi gelirse
     *      "kaydedilemedi, işlem yapılmadı" yazılır (eski şifre geçerli kalır),
     *   5) başarılıysa degisti true olur ve pencere kapanır; ana pencere açık ekranın sonuç
     *      etiketine mavi "Şifreniz değiştirildi" yazar (üst çubuktaki "Son işlem" de değişir).
     * FXML'deki onAction="#onDegistirClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onDegistirClick() {
        EkranDenetleyici.alanIsaretle(eskiSifre, false);
        EkranDenetleyici.alanIsaretle(yeniSifre, false);
        EkranDenetleyici.alanIsaretle(yeniSifreTekrar, false);
        if (bosAlanVarMi()) {
            return;
        }
        if (!yeniSifre.getText().equals(yeniSifreTekrar.getText())) {
            hata(yeniSifreTekrar, "Yeni şifre (tekrar), yeni şifreyle aynı değil.");
            return;
        }
        try {
            Oturum.getYonetim().sifreDegistir(eskiSifre.getText(), yeniSifre.getText());
            degisti = true;
            sonuc.getScene().getWindow().hide();
        }
        catch (GecersizVeriHatasi ex) {
            PasswordField alan = yeniSifre;
            if (ex.getAlanAdi().equals("Eski şifre")) {
                alan = eskiSifre;
            }
            hata(alan, ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            EkranDenetleyici.mesajYaz(sonuc, ex.getMessage() + ".", true);
        }
        catch (VeriDosyasiHatasi ex) {
            EkranDenetleyici.mesajYaz(sonuc, Bicim.kaydedilemediMetni(ex.getMessage())
                    + " Eski şifreniz geçerli.", true);
        }
        AltPencere.boyutunuUydur(sonuc);
    }

    /** @return şifre bu pencerede değiştirildiyse true */
    public boolean isDegisti() {
        return degisti;
    }

    /**
     * AKIŞ: "Vazgeç" düğmesine (ya da Esc'e) basılınca pencere kapanır; şifre değişmez.
     * FXML'deki onAction="#onVazgecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onVazgecClick() {
        sonuc.getScene().getWindow().hide();
    }

    /**
     * Ekran görüntüsü için: yeni şifre ile tekrarı farklı yazılmış gibi hata gösterir.
     */
    public void ornekHataGoster() {
        eskiSifre.setText("1234");
        yeniSifre.setText("nobet2026");
        yeniSifreTekrar.setText("nobet2062");
        onDegistirClick();
    }

    /**
     * Boş alan varsa İLK boş alanı adıyla bildirir.
     *
     * @return boş alan varsa true
     */
    private boolean bosAlanVarMi() {
        PasswordField[] alanlar = {eskiSifre, yeniSifre, yeniSifreTekrar};
        String[] adlar = {"Eski şifre", "Yeni şifre", "Yeni şifre (tekrar)"};
        for (int i = 0; i < alanlar.length; i++) {
            if (alanlar[i].getText().isEmpty()) {
                hata(alanlar[i], adlar[i] + " boş bırakılamaz.");
                return true;
            }
        }
        return false;
    }

    /**
     * Alanı işaretler, imleci oraya götürür, mesajı kırmızıyla yazar.
     *
     * @param alan  yanlış alan
     * @param mesaj alanın adını içeren cümle
     */
    private void hata(PasswordField alan, String mesaj) {
        EkranDenetleyici.alanIsaretle(alan, true);
        alan.requestFocus();
        EkranDenetleyici.mesajYaz(sonuc, mesaj, true);
        AltPencere.boyutunuUydur(sonuc);
    }
}
