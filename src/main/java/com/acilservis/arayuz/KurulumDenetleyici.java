package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;

/*
 * DOSYA  : KurulumDenetleyici.java
 * GÖREVİ : "Sistem bilgisi" ekranının denetleyicisidir (MVC'deki Controller). Projenin ilk
 *          ekranı olan kurulum denetimidir; artık yalnızca yönetici menüsünde görünür.
 *          Ekrandaki etiketleri doldurur, veri dosyalarının boyutlarını listeler ve
 *          "Denetimi çalıştır" düğmesine basılınca veri klasörüne deneme dosyası yazıp geri okur.
 * KAVRAM : MVC -> görünüm kurulum.fxml, denetleyici bu sınıf            NYP_JavaFx s.8
 * KAVRAM : @FXML alanları ve olay metodu                                 NYP_JavaFx s.30-35
 * KAVRAM : File sınıfı, PrintWriter ile yazma, Scanner ile okuma         Slide03 s.43-46, s.48-50
 * KAVRAM : try-with-resources ve çoklu catch                             Slide03 s.49, s.18-19
 * KAVRAM : Kalıtım -> mesaj metotları EkranDenetleyici'den gelir         Slide02 s.3
 * SLAYT DIŞI: VBox; dosya satırları sayısı önceden bilinmediği için kodda eklenir.
 *          initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : kurulum.fxml (fx:id ve onAction adları buradaki adlarla aynı olmak zorunda),
 *          FontSecici (kullanılan yazı tipini söyler), AcilServisYonetimi (veri klasörü,
 *          dosyaBilgileri)
 * NEDEN  : Denetleyiciler normalde dosyaya dokunmaz, her şeyi AcilServisYonetimi'ne yaptırır.
 *          Bu ekran istisnadır: görevi tam olarak "bu bilgisayarda dosya yazılıp okunabiliyor
 *          mu" sorusunu sınamaktır. Yine de yalnızca kendi deneme dosyasına yazar; veri
 *          dosyalarına dokunmaz.
 */
public class KurulumDenetleyici extends EkranDenetleyici {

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
    private VBox dosyaListesi;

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

        // File nesnesi yalnızca yolu temsil eder; getAbsolutePath tam yolu verir (klasör henüz
        // oluşmamış olabilir; "Denetimi çalıştır" gerekirse oluşturur).
        veriKlasoru.setText(getYonetim().getVeriKlasoru().getAbsolutePath());
        dosyaBilgileriniYaz();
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
        File klasor = getYonetim().getVeriKlasoru();
        // Klasör yoksa oluştur; oluşturulamıyorsa devam etmenin anlamı yok.
        if (!klasor.exists() && !klasor.mkdirs()) {
            hataGoster("Veri klasörü oluşturulamadı: " + klasor.getAbsolutePath());
            return;
        }

        File dosya = new File(klasor, "kurulum-denetimi.txt");
        try {
            dosyayaYaz(dosya);
            String okunan = dosyadanOku(dosya);

            if (DENEME_SATIRI.equals(okunan)) {
                basariGoster("Her şey yolunda: deneme dosyası yazıldı ve aynen geri okundu ("
                        + dosya.length() + " bayt, " + Bicim.tarihMetni(new Date(dosya.lastModified())) + " "
                        + Bicim.saatMetni(new Date(dosya.lastModified())) + ").");
            }
            else {
                hataGoster("Dosya okundu ama içerik farklı; karakter kodlamasında sorun olabilir.");
            }
        }
        // FileNotFoundException ile UnsupportedEncodingException birbirinden bağımsız iki türdür;
        // her biri ayrı bir catch ile yakalanır (Slide03 s.18-19).
        catch (FileNotFoundException ex) {
            hataGoster("Dosya açılamadı: " + ex.getMessage());
        }
        catch (UnsupportedEncodingException ex) {
            hataGoster("UTF-8 kodlaması desteklenmiyor: " + ex.getMessage());
        }
    }

    /**
     * Rapor görüntüsü için: denetim bir kez çalıştırılır ki sonuç mesajı görünsün.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        onDenetleClick();
    }

    /**
     * Veri dosyalarının adını, boyutunu ve son değişiklik zamanını AcilServisYonetimi'nden
     * alıp listeye yazar.
     */
    private void dosyaBilgileriniYaz() {
        dosyaListesi.getChildren().clear();
        try {
            ArrayList<String> satirlar = getYonetim().dosyaBilgileri();
            for (int i = 0; i < satirlar.size(); i++) {
                Label satir = new Label(satirlar.get(i));
                satir.getStyleClass().add("sayi");
                dosyaListesi.getChildren().add(satir);
            }
        }
        catch (YetkisizIslemHatasi ex) {
            dosyaListesi.getChildren().add(new Label(ex.getMessage()));
        }
    }

    /**
     * Deneme satırını dosyaya yazar.
     * try-with-resources sayesinde yazma bitince dosya kendiliğinden kapanır.
     *
     * @param dosya yazılacak dosya
     * @throws FileNotFoundException        dosya açılamazsa
     * @throws UnsupportedEncodingException UTF-8 desteklenmiyorsa
     */
    private void dosyayaYaz(File dosya) throws FileNotFoundException, UnsupportedEncodingException {
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            yazici.println(DENEME_SATIRI);
        }
    }

    /**
     * Dosyanın ilk satırını okuyup döndürür.
     *
     * @param dosya okunacak dosya
     * @return ilk satır; dosya boşsa boş metin
     * @throws FileNotFoundException dosya bulunamazsa
     */
    private String dosyadanOku(File dosya) throws FileNotFoundException {
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            if (okuyucu.hasNextLine()) {
                return okuyucu.nextLine();
            }
            return "";
        }
    }
}
