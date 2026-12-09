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
 * SLAYT DIŞI: Stage'i bir öğenin sahnesinden bulmak (getScene().getWindow()). Düğme yazısındaki
 *          "_" harf kısayolu (mnemonic): "_Geri yükle" yazılınca Alt + G düğmeye basar.
 * NEDEN  : Enter onaylamaz, vazgeçer (bkz. onay-penceresi.fxml'deki KLAVYE notu): pencere geri
 *          alınamayan ya da başvuruyu kapatan işlemden önce açılır; kazara bir Enter işlemi yapmamalı.
 * İLİŞKİ : onay-penceresi.fxml (görünüm), AltPencere (pencereyi açar), EkranDenetleyici.onayIste,
 *          AnaPencereDenetleyici ve GirisDenetleyici (kilidi devralma onayı).
 */
public class OnayPenceresiDenetleyici {

    @FXML
    private Label baslik;

    @FXML
    private Label aciklama;

    @FXML
    private Label ipucu;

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
     *   2) başlık, açıklama ve onay düğmesinin yazısı (başına "_" konarak Alt + ilk harf kısayolu)
     *      doldurulur, klavye ipucu yazılır, odak "Vazgeç"e konur,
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
            // "_" harf kısayolunu işaretler: "_Geri yükle" -> Alt + G (düğmede altı çizili G).
            denetleyici.onayDugmesi.setText("_" + onayMetni);
            denetleyici.ipucu.setText("Enter ve Esc vazgeçer. Onaylamak için \"" + onayMetni
                    + "\" düğmesine tıklayın ya da Alt + " + onayMetni.substring(0, 1) + " tuşlarına basın.");
            denetleyici.vazgecDugmesi.requestFocus();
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
     * AKIŞ: onay düğmesine (tıklama, Tab + boşluk ya da Alt + ilk harf) basılınca cevap "evet"
     * olarak işaretlenir ve pencere kapanır; sor() metodu beklediği yerden devam eder.
     * FXML'deki onAction="#onOnaylaClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOnaylaClick() {
        onaylandi = true;
        onayDugmesi.getScene().getWindow().hide();
    }

    /**
     * AKIŞ: "Vazgeç" düğmesine (ya da Enter'a veya Esc'e) basılınca cevap "hayır" kalır ve pencere kapanır.
     * FXML'deki onAction="#onVazgecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onVazgecClick() {
        onaylandi = false;
        vazgecDugmesi.getScene().getWindow().hide();
    }
}
