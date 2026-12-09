package com.acilservis.arayuz;

import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;

/*
 * DOSYA  : AltPencere.java
 * GÖREVİ : Ana pencerenin üstünde açılan küçük pencereleri (yardım, şifre değiştirme, nöbet
 *          devir raporu, onay ve gerekçe soruları) tek biçimde açar: FXML dosyasını yükler,
 *          kendi Stage'ini kurar, ana pencereye bağlar, Esc tuşuyla kapatır. Pencere açıkken ana
 *          pencereye tıklanamaz (kalıcı/modal pencere).
 * KAVRAM : Labdaki yükleme satırları: FXMLLoader, Scene, Stage, setTitle, setScene, show
 *                                                                        NYP_JavaFx s.3, s.16
 * KAVRAM : Kapsülleme -> Stage ve denetleyici private alanlarda; dışarıya yalnızca gereken
 *          işler (goster, kapat, getDenetleyici) açılır                   Slide01 s.47-54
 * KAVRAM : Anonim iç sınıf dinleyici -> Esc tuşu                         Slide05 s.23-24, s.33-36
 * SLAYT DIŞI: Modality ve initOwner (pencere açıkken ana pencerenin beklemesi), showAndWait
 *          (kullanıcı pencereyi kapatana kadar çağıran metodun beklemesi; böylece "Vazgeç" mi
 *          "Onayla" mı seçildiği, metot devam ettiğinde bilinir), sizeToScene (içerik büyüyünce
 *          pencereyi yeniden boyutlandırmak).
 * İLİŞKİ : OlcekliKok (pencere de seçilen yazı boyutuyla açılır), Oturum (ekran görüntüsü
 *          kipinde beklemeden açılır), EkranDenetleyici.onayIste / gerekceIste,
 *          AnaPencereDenetleyici (yardım, şifre, nöbet devir raporu pencereleri).
 * NEDEN  : Ekran görüntüsü kipinde showAndWait yerine show kullanılır: showAndWait pencere
 *          kapanana kadar beklerdi ve görüntü hiç alınamazdı. Pencere açık kalır, görüntü
 *          alınırken ana pencerenin üstüne çizilir (bkz. EkranGoruntusu).
 */
public class AltPencere {

    /** Pencerenin kendisi. */
    private Stage pencere;

    /** FXML'in denetleyicisi (fx:controller ile oluşan nesne). */
    private Object denetleyici;

    /**
     * Pencereyi kurar ama göstermez; göstermek için goster() çağrılır.
     *
     * @param fxmlDosyasi bu paketteki FXML dosyasının adı, ör. "yardim.fxml"
     * @param baslik      pencerenin başlık çubuğundaki yazı
     * @param sahipOge    pencerenin bağlanacağı ana penceredeki herhangi bir öğe; null olabilir
     * @throws IOException FXML dosyası bulunamaz ya da okunamazsa
     */
    public AltPencere(String fxmlDosyasi, String baslik, Node sahipOge) throws IOException {
        URL adres = AltPencere.class.getResource(fxmlDosyasi);
        // getResource dosyayı bulamazsa null döndürür; FXMLLoader'a null verilmeden denetlenir.
        if (adres == null) {
            throw new IOException("pencere dosyası bulunamadı: " + fxmlDosyasi);
        }
        FXMLLoader yukleyici = new FXMLLoader(adres);
        Parent kok = yukleyici.load();
        denetleyici = yukleyici.getController();

        pencere = new Stage();
        pencere.setTitle(baslik);
        pencere.setResizable(false);
        Window sahip = sahibiBul(sahipOge);
        if (sahip != null) {
            pencere.initOwner(sahip);
            pencere.initModality(Modality.WINDOW_MODAL);
        }
        // -1: sahne, içeriğin istediği boyutta açılır.
        Scene sahne = OlcekliKok.sahneOlustur(kok, -1, -1, false);
        escIleKapat(sahne);
        pencere.setScene(sahne);
    }

    /** @return FXML'in denetleyicisi; çağıran kendi türüne dönüştürür */
    public Object getDenetleyici() {
        return denetleyici;
    }

    /** @return pencerenin Stage nesnesi */
    public Stage getPencere() {
        return pencere;
    }

    /**
     * Pencereyi gösterir ve kullanıcı kapatana kadar bekler. Ekran görüntüsü kipinde beklemez
     * (bkz. dosya başındaki NEDEN).
     */
    public void goster() {
        if (Oturum.isEkranGoruntusuKipi()) {
            pencere.show();
        }
        else {
            pencere.showAndWait();
        }
    }

    /** Pencereyi kapatır. */
    public void kapat() {
        pencere.close();
    }

    /**
     * Açık alt pencerenin boyutunu içeriğine yeniden uydurur. Pencere açıldıktan sonra içeriği
     * büyüyen (ör. hata mesajı ya da dosya yolu görünen) pencere bunu çağırır; yoksa pencerenin
     * altı (düğmeler) kesilirdi.
     *
     * @param oge penceredeki herhangi bir öğe
     */
    public static void boyutunuUydur(Node oge) {
        Window pencere = sahibiBul(oge);
        if (pencere != null) {
            // sizeToScene: pencereyi sahnenin istediği (yeniden hesaplanan) boyuta getirir.
            pencere.sizeToScene();
        }
    }

    /**
     * Verilen öğenin bulunduğu pencereyi verir.
     *
     * @param oge ana penceredeki bir öğe; null olabilir
     * @return öğenin penceresi; öğe yoksa ya da henüz bir sahnede değilse null
     */
    private static Window sahibiBul(Node oge) {
        if (oge == null || oge.getScene() == null) {
            return null;
        }
        return oge.getScene().getWindow();
    }

    /**
     * Sahneye Esc tuşunu dinleyen bir süzgeç ekler: Esc pencereyi kapatır ("Vazgeç" gibi).
     *
     * @param sahne pencerenin sahnesi
     */
    private void escIleKapat(Scene sahne) {
        // Anonim iç sınıf dinleyici (Slide05 s.23-24); KeyListener'ın keyPressed'inin karşılığı.
        sahne.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            /**
             * AKIŞ: bir tuşa basılınca tuş Esc ise pencere kapanır, olay tüketilir.
             *
             * @param olay klavye olayı
             */
            @Override
            public void handle(KeyEvent olay) {
                if (olay.getCode() == KeyCode.ESCAPE) {
                    olay.consume();
                    pencere.close();
                }
            }
        });
    }
}
