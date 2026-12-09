package com.acilservis.arayuz;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.io.IOException;

/*
 * DOSYA  : GerekcePenceresiDenetleyici.java
 * GÖREVİ : Gerekçe penceresinin denetleyicisidir. Bir işlem için yazılı bir neden ister (ör.
 *          yeniden triyajın değişiklik nedeni, hatalı kaydın nedeni, tedavi reddinin açıklaması);
 *          metin en az uzunluğa ulaşmadan pencere kapanmaz, eksikse alan kırmızı çerçeveyle
 *          işaretlenir. Ekranlar bu sınıfı doğrudan değil EkranDenetleyici.gerekceIste ile kullanır.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : static metot -> iste() nesne oluşturmadan çağrılır           Slide01 s.41-43
 * KAVRAM : Anonim iç sınıf dinleyici -> metin alanında Enter             Slide05 s.23-24, s.33-36
 * KAVRAM : Tür dönüşümü (casting) -> AltPencere denetleyiciyi Object olarak verir   Slide02 s.34-36
 * SLAYT DIŞI: TextArea (nedeni gerekce-penceresi.fxml'de), initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : gerekce-penceresi.fxml (görünüm), AltPencere, EkranDenetleyici.gerekceIste.
 * NEDEN  : En az uzunluk burada da denetlenir, çünkü kullanıcı eksik yazınca pencere açık kalmalı
 *          ve hata yerinde gösterilmelidir. Asıl kural çekirdektedir (ör. GEREKCE_EN_AZ_UZUNLUK);
 *          çekirdek reddederse ekran o mesajı ayrıca gösterir.
 */
public class GerekcePenceresiDenetleyici {

    @FXML
    private Label baslik;

    @FXML
    private Label aciklama;

    @FXML
    private Label alanAdi;

    @FXML
    private TextArea gerekce;

    @FXML
    private Label ipucu;

    @FXML
    private Label sonuc;

    @FXML
    private Button onayDugmesi;

    /** Alanın adı (hata mesajında kullanılır), ör. "Değişiklik nedeni". */
    private String alan = "Gerekçe";

    /** Yazılması gereken en az karakter sayısı; 0 ise alan isteğe bağlıdır. */
    private int enAzUzunluk;

    /** Kullanıcının onayladığı metin; vazgeçtiyse null. */
    private String sonucMetni = null;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: metin alanında Enter'ı dinleyen
     * süzgeç eklenir.
     */
    @FXML
    public void initialize() {
        // TextArea Enter'ı yeni satır için kullanır; varsayılan düğme (defaultButton) bu yüzden
        // çalışmaz. Süzgeç Enter'ı önce yakalar; Shift + Enter yine yeni satır açar.
        // Anonim iç sınıf dinleyici (Slide05 s.23-24).
        gerekce.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            /**
             * AKIŞ: metin alanında tuşa basılınca tuş Shift'siz Enter ise olay tüketilir ve
             * onOnaylaClick çalışır (onay düğmesine basılmış gibi).
             *
             * @param olay klavye olayı
             */
            @Override
            public void handle(KeyEvent olay) {
                if (olay.getCode() == KeyCode.ENTER && !olay.isShiftDown()) {
                    olay.consume();
                    onOnaylaClick();
                }
            }
        });
    }

    /**
     * Gerekçe penceresini açar ve kullanıcının yazdığını döndürür.
     * AKIŞ:
     *   1) AltPencere gerekce-penceresi.fxml'i yükler; bu sınıfın bir nesnesi oluşur,
     *   2) başlık, açıklama, alanın adı ve en az uzunluk yazılır, imleç metin alanına konur,
     *   3) pencere kapanana kadar beklenir (ekran görüntüsü kipinde beklenmez, null döner),
     *   4) onaylanan metin (baştaki ve sondaki boşluklar atılmış) döndürülür.
     *
     * @param sahipOge      pencerenin üstünde açılacağı ekrandaki bir öğe
     * @param baslikMetni   pencerenin başlığı, ör. "Hatalı kayıt olarak kapat"
     * @param aciklamaMetni ne olacağını anlatan cümleler
     * @param alanAdiMetni  alanın adı, ör. "Neden" (çekirdeğin hata mesajındaki alan adıyla aynı)
     * @param enAz          en az karakter sayısı; 0 ise alan boş bırakılabilir
     * @param onayMetni     onay düğmesinin yazısı, ör. "Hatalı kayıt olarak kapat"
     * @return yazılan metin; boş bırakılabilen alanda boş metin; vazgeçildiyse ya da pencere
     *         açılamadıysa null
     */
    public static String iste(Node sahipOge, String baslikMetni, String aciklamaMetni, String alanAdiMetni,
                              int enAz, String onayMetni) {
        try {
            AltPencere pencere = new AltPencere("gerekce-penceresi.fxml", baslikMetni, sahipOge);
            GerekcePenceresiDenetleyici denetleyici = (GerekcePenceresiDenetleyici) pencere.getDenetleyici();
            denetleyici.doldur(baslikMetni, aciklamaMetni, alanAdiMetni, enAz, onayMetni);
            pencere.goster();
            return denetleyici.sonucMetni;
        }
        catch (IOException ex) {
            System.out.println("Gerekçe penceresi açılamadı: " + ex.getMessage());
            return null;
        }
    }

    /**
     * Pencerenin yazılarını doldurur.
     *
     * @param baslikMetni   başlık
     * @param aciklamaMetni açıklama
     * @param alanAdiMetni  alanın adı
     * @param enAz          en az karakter sayısı
     * @param onayMetni     onay düğmesinin yazısı
     */
    private void doldur(String baslikMetni, String aciklamaMetni, String alanAdiMetni, int enAz, String onayMetni) {
        alan = alanAdiMetni;
        enAzUzunluk = enAz;
        baslik.setText(baslikMetni);
        aciklama.setText(aciklamaMetni);
        onayDugmesi.setText(onayMetni);
        if (enAz > 0) {
            alanAdi.setText(alanAdiMetni + " (zorunlu, en az " + enAz + " karakter)");
            ipucu.setText("Enter kaydeder, Shift + Enter yeni satır açar, Esc vazgeçer.");
        }
        else {
            alanAdi.setText(alanAdiMetni + " (isteğe bağlı)");
            ipucu.setText("Boş bırakılabilir. Enter kaydeder, Esc vazgeçer.");
        }
        gerekce.requestFocus();
    }

    /**
     * AKIŞ: onay düğmesine (ya da metin alanında Enter'a) basılınca
     *   1) metin baştaki ve sondaki boşluklardan arındırılır,
     *   2) en az uzunluktan kısaysa alan işaretlenir, eksik karakter sayısı kırmızıyla yazılır,
     *      imleç alanda kalır ve pencere açık kalır,
     *   3) yeterliyse metin saklanır ve pencere kapanır; iste() beklediği yerden devam eder.
     * FXML'deki onAction="#onOnaylaClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOnaylaClick() {
        String metin = gerekce.getText().trim();
        if (metin.length() < enAzUzunluk) {
            EkranDenetleyici.alanIsaretle(gerekce, true);
            EkranDenetleyici.mesajYaz(sonuc, alan + " en az " + enAzUzunluk + " karakter olmalı (şu an "
                    + metin.length() + ").", true);
            gerekce.requestFocus();
            AltPencere.boyutunuUydur(sonuc);
            return;
        }
        sonucMetni = metin;
        gerekce.getScene().getWindow().hide();
    }

    /**
     * AKIŞ: "Vazgeç" düğmesine basılınca sonuç null kalır ve pencere kapanır.
     * FXML'deki onAction="#onVazgecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onVazgecClick() {
        sonucMetni = null;
        gerekce.getScene().getWindow().hide();
    }
}
