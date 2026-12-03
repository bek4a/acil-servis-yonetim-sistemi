package com.acilservis.arayuz;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Scanner;

/*
 * DOSYA  : KurulumDenetleyici.java
 * GÖREVİ : "Kurulum denetimi" ekranının denetleyicisidir (MVC'deki Controller).
 *          Ekrandaki etiketleri doldurur ve "Denetimi çalıştır" düğmesine basılınca
 *          veri klasörüne deneme dosyası yazıp geri okur.
 * KAVRAM : MVC -> görünüm kurulum.fxml, denetleyici bu sınıf            NYP_JavaFx s.8
 * KAVRAM : @FXML alanları ve olay metodu                                 NYP_JavaFx s.31-35
 * KAVRAM : File sınıfı, PrintWriter ile yazma, Scanner ile okuma         Slide03 s.43-50
 * KAVRAM : try-with-resources ve çoklu catch                             Slide03 s.49, s.18
 * İLİŞKİ : kurulum.fxml (fx:id ve onAction adları buradaki adlarla aynı olmak zorunda),
 *          FontSecici (kullanılan yazı tipini söyler)
 */
public class KurulumDenetleyici {

    /** Deneme dosyasına yazılan satır; Türkçe harflerin bozulmadan saklandığını sınar. */
    private static final String DENEME_SATIRI = "Türkçe harf denemesi: ğ ü ş ı ö ç Ğ Ü Ş İ Ö Ç";

    // fx:id ile kurulum.fxml'deki etiketlere bağlanan alanlar.
    // Adlar FXML'deki fx:id değerleriyle birebir aynıdır; FXMLLoader eşleştirmeyi ada göre yapar.
    @FXML
    private Label javaSurumu;

    @FXML
    private Label javafxSurumu;

    @FXML
    private Label isletimSistemi;

    @FXML
    private Label yaziTipi;

    @FXML
    private Label veriKlasoru;

    @FXML
    private Label sonuc;

    /**
     * FXML yüklendikten ve yukarıdaki alanlar doldurulduktan hemen sonra JavaFX tarafından
     * kendiliğinden çağrılır. Bilgisayara ait bilgileri etiketlere yazar.
     */
    @FXML
    public void initialize() {
        javaSurumu.setText(System.getProperty("java.version"));
        javafxSurumu.setText(System.getProperty("javafx.runtime.version"));
        isletimSistemi.setText(System.getProperty("os.name") + " " + System.getProperty("os.version"));

        if (FontSecici.isFrutigerBulundu()) {
            yaziTipi.setText(FontSecici.getSecilenAile() + " (bilgisayarda kurulu)");
        }
        else {
            yaziTipi.setText(FontSecici.getSecilenAile() + " (projeye gömülü; Frutiger kurulu değil)");
        }

        // File nesnesi yalnızca yolu temsil eder; klasörün var olup olmadığını exists() söyler.
        File klasor = new File("veri");
        veriKlasoru.setText(klasor.getAbsolutePath());
    }

    /**
     * AKIŞ: "Denetimi çalıştır" düğmesine basılınca
     *   1) veri klasörü yoksa oluşturulur,
     *   2) içine bir deneme dosyası yazılır,
     *   3) aynı dosya geri okunur,
     *   4) yazılanla okunan aynıysa başarı, değilse hata mesajı gösterilir.
     * FXML'deki onAction="#onDenetleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onDenetleClick() {
        File klasor = new File("veri");
        // Klasör yoksa oluştur; oluşturulamıyorsa devam etmenin anlamı yok.
        if (!klasor.exists() && !klasor.mkdir()) {
            hataGoster("Veri klasörü oluşturulamadı: " + klasor.getAbsolutePath());
            return;
        }

        File dosya = new File(klasor, "kurulum-denetimi.txt");
        try {
            dosyayaYaz(dosya);
            String okunan = dosyadanOku(dosya);

            if (DENEME_SATIRI.equals(okunan)) {
                sonuc.getStyleClass().remove("hata");
                sonuc.setText("Her şey yolunda: dosya yazıldı ve aynen geri okundu ("
                        + dosya.length() + " bayt, " + new Date(dosya.lastModified()) + ").");
            }
            else {
                hataGoster("Dosya okundu ama içerik farklı; karakter kodlamasında sorun olabilir.");
            }
        }
        // Önce özel, sonra genel istisna yakalanır; sıra ters olsaydı derleyici hata verirdi
        // (FileNotFoundException ile UnsupportedEncodingException birbirinden bağımsız iki türdür).
        catch (FileNotFoundException ex) {
            hataGoster("Dosya açılamadı: " + ex.getMessage());
        }
        catch (UnsupportedEncodingException ex) {
            hataGoster("UTF-8 kodlaması desteklenmiyor: " + ex.getMessage());
        }
    }

    /**
     * Deneme satırını dosyaya yazar.
     * try-with-resources sayesinde yazma bitince dosya kendiliğinden kapanır.
     */
    private void dosyayaYaz(File dosya) throws FileNotFoundException, UnsupportedEncodingException {
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            yazici.println(DENEME_SATIRI);
        }
    }

    /** Dosyanın ilk satırını okuyup döndürür; dosya boşsa boş metin döner. */
    private String dosyadanOku(File dosya) throws FileNotFoundException {
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            if (okuyucu.hasNextLine()) {
                return okuyucu.nextLine();
            }
            return "";
        }
    }

    /** Sonuç etiketini hata görünümüne çevirir ve mesajı yazar. */
    private void hataGoster(String mesaj) {
        if (!sonuc.getStyleClass().contains("hata")) {
            sonuc.getStyleClass().add("hata");
        }
        sonuc.setText(mesaj);
    }
}
