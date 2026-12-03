package com.acilservis;

import com.acilservis.arayuz.FontSecici;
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
 * GÖREVİ : JavaFX uygulamasının kendisidir. Pencereyi (Stage) açar, içine FXML ile
 *          tanımlanmış ekranı (Scene) yerleştirir.
 * KAVRAM : Kalıtım  -> bu sınıf Application sınıfından türer (extends)   Slide02 s.3
 * KAVRAM : Override -> init, start ve stop üst sınıftan yeniden yazılır  Slide02 s.21
 * KAVRAM : JavaFX yaşam döngüsü: init -> start -> stop                   NYP_JavaFx s.7
 * İLİŞKİ : kurulum.fxml (ekranın görünümü), KurulumDenetleyici (ekranın olayları),
 *          FontSecici (yazı tipini seçer)
 *
 * Şu an açılan ekran bir "kurulum denetimi" ekranıdır: projenin üç bilgisayarda da
 * sorunsuz açıldığını görmek için yazıldı. İlerleyen adımda ilk ekran oturum açma
 * ekranı olacak; bu ekran yönetici menüsüne taşınacak.
 */
public class AcilServisUygulamasi extends Application {

    /** Pencerenin genişliği ve yüksekliği; FXML'deki boyutla aynı tutulur (NYP_JavaFx s.16 notu). */
    private static final int GENISLIK = 1280;
    private static final int YUKSEKLIK = 800;

    /**
     * Pencere gösterilmeden ÖNCE bir kez çalışır.
     * Labdaki açıklama: "Kullanıcıya pencere göstermeden önce veritabanında veri getirildiği yer".
     * Veri dosyalarını okuma işi ilerleyen adımda buraya gelecek.
     */
    @Override
    public void init() throws Exception {
        super.init();
        System.out.println("init: uygulama hazırlanıyor");
        // Yazı tipleri pencere açılmadan önce yüklenir; denetleyiciler hangi ailenin
        // seçildiğini FontSecici'den öğrenir.
        FontSecici.yukle();
    }

    /**
     * Pencereyi kurar ve gösterir. JavaFX bu metodu init'ten sonra kendisi çağırır.
     *
     * @param stage JavaFX'in hazırlayıp verdiği ana pencere
     * @throws IOException FXML dosyası bulunamaz ya da okunamazsa
     */
    @Override
    public void start(Stage stage) throws IOException {
        // AKIŞ 1: FXML dosyası bulunur ve yüklenir; yükleme sırasında denetleyici sınıf
        //         (KurulumDenetleyici) da oluşturulur ve @FXML alanları doldurulur.
        FXMLLoader fxmlLoader = new FXMLLoader(
                AcilServisUygulamasi.class.getResource("arayuz/kurulum.fxml"));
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

        // Rapor için ekran görüntüsü alma kolaylığı: uygulama
        //   java -Dekran.goruntusu=dosya.png -jar ...
        // biçiminde başlatılırsa pencereyi dosyaya kaydedip kapanır.
        String hedefDosya = System.getProperty("ekran.goruntusu");
        if (hedefDosya != null) {
            ekranGoruntusuAlVeKapat(scene, hedefDosya);
        }
    }

    /**
     * Pencere kapanırken bir kez çalışır.
     * Labdaki açıklama: "uygulama kapanmadan önce yapılacak işler, veritabanına veri eklemek".
     * Verileri dosyaya kaydetme işi ilerleyen adımda buraya gelecek.
     */
    @Override
    public void stop() throws Exception {
        System.out.println("stop: uygulama kapanıyor");
        super.stop();
    }

    /**
     * Pencerenin o anki görüntüsünü PNG dosyasına yazar ve uygulamayı kapatır.
     * Yalnızca rapordaki ekran görüntülerini aynı boyutta üretmek için kullanılır.
     */
    private void ekranGoruntusuAlVeKapat(Scene scene, String hedefDosya) {
        // Pencerenin çizilmesi için kısa bir süre beklenir, sonra görüntü alınır.
        PauseTransition bekleme = new PauseTransition(Duration.millis(900));
        // KAVRAM: Anonim iç sınıf dinleyici (Slide05 s.23-24). Bekleme bitince JavaFX,
        //         aşağıda yerinde tanımlanan adsız sınıfın handle metodunu çağırır.
        bekleme.setOnFinished(new EventHandler<ActionEvent>() {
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

    /** JavaFX uygulamasını başlatır; launch() sırasıyla init, start ve (kapanışta) stop'u çağırır. */
    public static void main(String[] args) {
        launch(args);
    }
}
