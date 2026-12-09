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
 * SLAYT DIŞI: TextArea (nedeni gerekce-penceresi.fxml'de), initialize() (nedeni EkranDenetleyici'de),
 *          insertText ve getCaretPosition (Shift + Enter'da imlecin yerine yeni satır eklemek için),
 *          düğme yazısındaki "_" harf kısayolu (Alt + ilk harf).
 * İLİŞKİ : gerekce-penceresi.fxml (görünüm), AltPencere, EkranDenetleyici.gerekceIste.
 * NEDEN  : Onay düğmesi varsayılan düğme (defaultButton) DEĞİLDİR: imleç metin alanının dışındayken
 *          (ör. "Vazgeç" düğmesinde) Enter vazgeçer. Bu pencere başvuruyu kapatan ya da triyajı
 *          değiştiren bir işlemin onayıdır; kazara bir Enter işlemi yapmamalı.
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

    /** Onay düğmesinin yazısı (harf kısayolu işareti "_" olmadan), ör. "Ayrıldı olarak kapat". */
    private String onayAdi = "Kaydet";

    /** Kullanıcının onayladığı metin; vazgeçtiyse null. */
    private String sonucMetni = null;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: metin alanında Enter'ı dinleyen
     * süzgeç eklenir.
     */
    @FXML
    public void initialize() {
        // TextArea Enter'ı kendisi yeni satır için kullanır; süzgeç Enter'ı ondan önce yakalar.
        // Anonim iç sınıf dinleyici (Slide05 s.23-24).
        gerekce.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            /**
             * AKIŞ: metin alanında Enter'a basılınca olay tüketilir (TextArea kendisi işlemez) ve
             *   1) Shift basılıysa imlecin yerine yeni satır eklenir,
             *   2) değilse enterIleOnayla çalışır (yazılan metni onaylar).
             *
             * @param olay klavye olayı
             */
            @Override
            public void handle(KeyEvent olay) {
                if (olay.getCode() != KeyCode.ENTER) {
                    return;
                }
                olay.consume();
                if (olay.isShiftDown()) {
                    gerekce.insertText(gerekce.getCaretPosition(), "\n");
                }
                else {
                    enterIleOnayla();
                }
            }
        });
    }

    /**
     * Metin alanında Enter'a basılınca çalışır. İsteğe bağlı alan BOŞKEN Enter onaylamaz:
     * bu pencere bir başvuruyu kapatmanın onayıdır ve boş alanda tek bir Enter başvuruyu
     * kapatmamalıdır. O zaman nasıl onaylanacağı yazılır. Metin yazıldıysa onOnaylaClick çalışır.
     */
    private void enterIleOnayla() {
        if (enAzUzunluk == 0 && gerekce.getText().trim().isEmpty()) {
            EkranDenetleyici.mesajYaz(sonuc, alan + " yazılmadı. Notsuz kaydetmek için \"" + onayAdi
                    + "\" düğmesine tıklayın ya da Alt + " + onayAdi.substring(0, 1) + " tuşlarına basın.", false);
            AltPencere.boyutunuUydur(sonuc);
            return;
        }
        onOnaylaClick();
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
        onayAdi = onayMetni;
        baslik.setText(baslikMetni);
        aciklama.setText(aciklamaMetni);
        // "_" harf kısayolunu işaretler: "_Kaydet" -> Alt + K.
        onayDugmesi.setText("_" + onayMetni);
        if (enAz > 0) {
            alanAdi.setText(alanAdiMetni + " (zorunlu, en az " + enAz + " karakter)");
            ipucu.setText("Enter kaydeder, Shift + Enter yeni satır açar, Esc vazgeçer.");
        }
        else {
            alanAdi.setText(alanAdiMetni + " (isteğe bağlı)");
            ipucu.setText("Boş bırakılabilir. Yazdıysanız Enter kaydeder; boşken düğmeye basın (Alt + "
                    + onayMetni.substring(0, 1) + "). Shift + Enter yeni satır açar, Esc vazgeçer.");
        }
        gerekce.requestFocus();
    }

    /**
     * AKIŞ: onay düğmesine (tıklama ya da Alt + ilk harf; metin alanında Enter, bkz. enterIleOnayla)
     * basılınca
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
     * AKIŞ: "Vazgeç" düğmesine (ya da Esc'e; imleç metin alanında değilse Enter'a) basılınca sonuç
     * null kalır ve pencere kapanır.
     * FXML'deki onAction="#onVazgecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onVazgecClick() {
        sonucMetni = null;
        gerekce.getScene().getWindow().hide();
    }
}
