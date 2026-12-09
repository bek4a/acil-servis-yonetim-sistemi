package com.acilservis.arayuz;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.util.Duration;

/*
 * DOSYA  : OtomatikYenileme.java
 * GÖREVİ : Bekleme süresi gösteren ekranların (Bekleme listesi, Muayene, Özet, Yataklar) kendi
 *          kendine yenilenmesini sağlar. Ekran, belli aralıkla ne yapılacağını bir dinleyici
 *          nesnesiyle verir; bu sınıf zamanlayıcıyı kurar ve ekran kapanınca durdurur.
 * KAVRAM : Zamanlayıcı -> slayttaki javax.swing.Timer gibi: belli aralıkla bir dinleyicinin
 *          metodu çağrılır                                               Slide05 s.37-38
 * KAVRAM : Anonim iç sınıf dinleyici                                     Slide05 s.23-24
 * KAVRAM : static metot -> baslat() nesne oluşturmadan çağrılır         Slide01 s.41-43
 * SLAYT DIŞI: Timeline ve KeyFrame (JavaFX'in zamanlayıcısı). javax.swing.Timer Swing içindir;
 *          JavaFX ekranındaki bir etiketi yalnızca JavaFX'in kendi iş parçacığı değiştirebilir,
 *          Timeline da olayı o iş parçacığında çalıştırır (ana penceredeki saat de böyle çalışır).
 *          Node.getScene(): ekranın hâlâ pencerede olup olmadığını anlamak için.
 * İLİŞKİ : BeklemeDenetleyici, MuayeneDenetleyici, OzetDenetleyici, YatakDenetleyici.
 * NEDEN  : Ana pencerenin değişiklik dinleyicisi ekranı yalnızca VERİ değişince yeniler. Hiçbir
 *          işlem yapılmasa da zaman geçer: bekleme süreleri uzar, bir Kırmızı 2 hastanın 10
 *          dakikalık hedefi saniyesinde aşılır. Bu yüzden süre gösteren ekranlar ayrıca her
 *          YENILEME_SANIYESI saniyede bir kendini yeniler.
 * NEDEN  : Ekranlarda "kapanırken" çağrılan bir metot yoktur: ana pencere başka ekran açınca eskisini
 *          yalnızca içerik alanından çıkarır. Zamanlayıcı bu yüzden her çalışmada ekranın hâlâ bir
 *          sahnede olup olmadığına bakar; değilse kendini durdurur ve bir daha çalışmaz.
 */
public final class OtomatikYenileme {

    /** Kendiliğinden yenileme aralığı, saniye (ekranda süreler dakika olarak yazılır). */
    public static final int YENILEME_SANIYESI = 30;

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private OtomatikYenileme() {
    }

    /**
     * Verilen öğe bir pencerede durdukça, her YENILEME_SANIYESI saniyede bir dinleyicinin handle
     * metodunu çağıran zamanlayıcıyı başlatır.
     *
     * @param ekrandakiOge ekranın herhangi bir öğesi (ör. "son yenileme" etiketi); öğe sahneden
     *                     çıkınca (başka ekran açılınca, oturum kapanınca) zamanlayıcı durur
     * @param is           her seferinde yapılacak iş (ekranın yenileme metodunu çağıran dinleyici)
     * @return başlatılan zamanlayıcı
     */
    public static Timeline baslat(final Node ekrandakiOge, final EventHandler<ActionEvent> is) {
        final Timeline zamanlayici = new Timeline();
        // Anonim iç sınıf dinleyici (Slide05 s.23-24): her aralıkta handle çağrılır.
        KeyFrame adim = new KeyFrame(Duration.seconds(YENILEME_SANIYESI), new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: her YENILEME_SANIYESI saniyede bir çağrılır;
             *   1) ekran artık bir sahnede değilse (başka ekran açıldı) zamanlayıcı durur,
             *   2) değilse ekranın verdiği iş (yenileme) çalışır.
             *
             * @param olay zamanlayıcının olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                if (ekrandakiOge.getScene() == null) {
                    zamanlayici.stop();
                    return;
                }
                is.handle(olay);
            }
        });
        zamanlayici.getKeyFrames().add(adim);
        zamanlayici.setCycleCount(Animation.INDEFINITE);
        zamanlayici.play();
        return zamanlayici;
    }
}
