package com.acilservis.arayuz;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

/*
 * DOSYA  : OnayPenceresiDenetleyici.java
 * GÖREVİ : Onay penceresinin denetleyicisidir. Geri alınamayan ya da bir başvuruyu kapatan bir
 *          işlemden önce "emin misiniz?" diye sorar; kullanıcının onaylayıp onaylamadığını bildirir.
 *          Ekranlar bu sınıfı doğrudan değil EkranDenetleyici.onayIste ile kullanır.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : static metot -> sor() nesne oluşturmadan çağrılır; pencereyi kendisi kurar  Slide01 s.41-43
 * KAVRAM : Tür dönüşümü (casting) -> AltPencere denetleyiciyi Object olarak verir   Slide02 s.34-36
 * SLAYT DIŞI: Stage'i bir öğenin sahnesinden bulmak (getScene().getWindow()).
 * İLİŞKİ : onay-penceresi.fxml (görünüm), AltPencere (pencereyi açar), EkranDenetleyici.onayIste,
 *          AnaPencereDenetleyici ve GirisDenetleyici (kilidi devralma onayı).
 */
public class OnayPenceresiDenetleyici {

    @FXML
    private Label baslik;

    @FXML
    private Label aciklama;

    @FXML
    private Button onayDugmesi;

    @FXML
    private Button vazgecDugmesi;

    /** Kullanıcı onay düğmesine bastıysa true; Vazgeç, Esc ya da pencereyi kapatma false bırakır. */
    private boolean onaylandi = false;

    /**
     * Onay penceresini açar ve kullanıcının cevabını bekler.
     * AKIŞ:
     *   1) AltPencere onay-penceresi.fxml'i yükler; bu sınıfın bir nesnesi oluşur,
     *   2) başlık, açıklama ve onay düğmesinin yazısı doldurulur,
     *   3) pencere kapanana kadar beklenir (ekran görüntüsü kipinde beklenmez, false döner),
     *   4) kullanıcının cevabı döndürülür.
     *
     * @param sahipOge   pencerenin üstünde açılacağı ekrandaki bir öğe
     * @param baslikMetni pencerenin başlığı, ör. "Yedek geri yüklensin mi?"
     * @param aciklamaMetni ne olacağını anlatan cümleler
     * @param onayMetni  onay düğmesinin yazısı, ör. "Geri yükle"
     * @return kullanıcı onayladıysa true; vazgeçtiyse ya da pencere açılamadıysa false
     */
    public static boolean sor(Node sahipOge, String baslikMetni, String aciklamaMetni, String onayMetni) {
        try {
            AltPencere pencere = new AltPencere("onay-penceresi.fxml", baslikMetni, sahipOge);
            OnayPenceresiDenetleyici denetleyici = (OnayPenceresiDenetleyici) pencere.getDenetleyici();
            denetleyici.baslik.setText(baslikMetni);
            denetleyici.aciklama.setText(aciklamaMetni);
            denetleyici.onayDugmesi.setText(onayMetni);
            pencere.goster();
            return denetleyici.onaylandi;
        }
        catch (IOException ex) {
            // Pencere açılamadıysa işlem yapılmaz: onay alınmamış sayılır.
            System.out.println("Onay penceresi açılamadı: " + ex.getMessage());
            return false;
        }
    }

    /**
     * AKIŞ: onay düğmesine (ya da Enter'a) basılınca cevap "evet" olarak işaretlenir ve pencere
     * kapanır; sor() metodu beklediği yerden devam eder.
     * FXML'deki onAction="#onOnaylaClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOnaylaClick() {
        onaylandi = true;
        onayDugmesi.getScene().getWindow().hide();
    }

    /**
     * AKIŞ: "Vazgeç" düğmesine (ya da Esc'e) basılınca cevap "hayır" kalır ve pencere kapanır.
     * FXML'deki onAction="#onVazgecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onVazgecClick() {
        onaylandi = false;
        vazgecDugmesi.getScene().getWindow().hide();
    }
}
