package com.acilservis.arayuz;

import javafx.event.EventHandler;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;

/*
 * DOSYA  : OlcekliKok.java
 * GÖREVİ : Pencerenin (Scene) kök öğesidir; asıl ekranı (giriş ekranı, ana pencere, alt pencere)
 *          içinde taşır ve "yazı boyutu" ayarına göre büyütüp küçültür. Ctrl + artı, Ctrl + eksi
 *          ve Ctrl + 0 bu sınıftaki YaziBoyutuKisayolu dinleyicisine gelir. Seçilen boyut static
 *          bir alanda durur: program açık kaldıkça (oturum kapatılıp açılsa bile) hatırlanır.
 * KAVRAM : Kalıtım ve override -> Pane'den türer; yerleşimi yapan layoutChildren ve boyutu
 *          hesaplayan computePrefWidth / computePrefHeight yeniden yazılır  Slide02 s.3, s.21-23
 * KAVRAM : static alan ve static metot -> seçilen adım bütün pencereler için tektir  Slide01 s.41-43
 * KAVRAM : Dizi -> izin verilen dört ölçek sabit bir dizide durur      NYP_Hafta3.1 s.6
 * KAVRAM : Klavye olayları -> YaziBoyutuKisayolu, KeyListener'ın JavaFX karşılığı olan
 *          EventHandler<KeyEvent>'i uygulayan isimli iç sınıftır          Slide05 s.18-22, s.33-36
 * SLAYT DIŞI: Pane, Scale (dönüşüm) ve layoutChildren; slaytlarda yerleşimi kendisi yapan bir
 *          kap yazılmıyor. addEventFilter: tuş, odaktaki metin alanına ulaşmadan önce yakalanır.
 * İLİŞKİ : AcilServisUygulamasi (ana pencerenin sahnesini sahneOlustur ile kurar),
 *          GirisDenetleyici ve AnaPencereDenetleyici (ekran değişince icerigiDegistir),
 *          AltPencere (yardım, şifre, rapor ve onay pencereleri de aynı boyutla açılır),
 *          FontSecici (yazı ailesini bu kök öğeye yazar).
 * NEDEN  : Yazı boyutu neden CSS'teki -fx-font-size değiştirilerek büyütülmüyor? stil.css'teki
 *          boyutların hepsi piksel (px) cinsinden ve FXML'de genişlikler sabit (ör. menü 200);
 *          yalnızca yazı büyüseydi sabit genişlikli kutulara sığmaz, metinler kesilirdi. Bunun
 *          yerine bütün ekran (yazı, boşluk, kutu) aynı oranda büyütülür: ekran, pencereden
 *          ölçek kadar KÜÇÜK sanal bir alana yerleştirilir (ör. %125'te 1280x800 pencere için
 *          1024x640), sonra Scale dönüşümüyle pencereyi dolduracak kadar büyütülür. Böylece
 *          yerleşim, en küçük pencere boyutunda (1024 genişlik) nasılsa öyle kalır; yükseklik
 *          yetmezse içerik alanı (ScrollPane) dikey kaydırma çubuğu çıkarır.
 * NEDEN  : Ana pencerede sanal genişlik 1024'ün altına indirilmez (EN_KUCUK_SANAL_GENISLIK):
 *          ekranlar en az bu genişliğe göre tasarlandı. Pencere küçükse büyütme o kadar sınırlanır.
 * NEDEN  : Açılır listeler (ComboBox), ipuçları (Tooltip) ve kaydırma menüleri JavaFX'te ayrı
 *          küçük pencerelerdir; bu kök öğenin içinde olmadıkları için büyümezler.
 */
public class OlcekliKok extends Pane {

    /**
     * İzin verilen ölçekler: %90, %100, %110, %125. private: final yalnızca dizi referansını sabitler,
     * dizinin elemanları dışarıdan değiştirilebilirdi; dışarıya yalnızca olcekSayisi() verilir
     * (kapsülleme, Slide01 s.47-54).
     */
    private static final double[] OLCEKLER = {0.9, 1.0, 1.1, 1.25};

    /** Program açıldığındaki ve Ctrl + 0 ile dönülen adım (%100). */
    public static final int VARSAYILAN_ADIM = 1;

    /** Ana pencerede sanal genişliğin en az değeri (ekranların tasarlandığı en küçük genişlik). */
    public static final double EN_KUCUK_SANAL_GENISLIK = 1024;

    /** Seçilen adım; static olduğu için bütün pencerelerde tektir ve oturum boyunca hatırlanır. */
    private static int secilenAdim = VARSAYILAN_ADIM;

    /** İçteki asıl ekran (FXML'den yüklenen kök öğe). */
    private Parent icerik;

    /** İçeriğe uygulanan büyütme; sol üst köşe (0, 0) sabit kalır. */
    private Scale buyutme = new Scale(1, 1, 0, 0);

    /** Ana pencere için true: sanal genişlik 1024'ün altına inmez. Alt pencerelerde false. */
    private boolean genislikSinirli;

    /**
     * @param icerik          gösterilecek ekranın kök öğesi
     * @param genislikSinirli ana pencere için true (bkz. dosya başındaki ikinci NEDEN)
     */
    public OlcekliKok(Parent icerik, boolean genislikSinirli) {
        this.genislikSinirli = genislikSinirli;
        icerigiDegistir(icerik);
    }

    /**
     * İçteki ekranı değiştirir (ör. oturum açılınca giriş ekranı yerine ana pencere).
     *
     * @param yeniIcerik yeni ekranın kök öğesi
     */
    public void icerigiDegistir(Parent yeniIcerik) {
        if (icerik != null) {
            icerik.getTransforms().remove(buyutme);
        }
        icerik = yeniIcerik;
        icerik.getTransforms().add(buyutme);
        getChildren().setAll(icerik);
        requestLayout();
    }

    /** @return içteki ekranın kök öğesi */
    public Parent getIcerik() {
        return icerik;
    }

    /**
     * Yerleşim: içeriği sanal boyuta yerleştirir ve büyütür. JavaFX bunu pencere boyutu
     * değişince ve requestLayout çağrılınca kendisi çağırır.
     */
    @Override
    protected void layoutChildren() {
        double olcek = gecerliOlcek();
        buyutme.setX(olcek);
        buyutme.setY(olcek);
        // Sanal alan: pencere boyutunun ölçeğe bölümü. Büyütülünce pencereyi tam doldurur.
        icerik.resizeRelocate(0, 0, getWidth() / olcek, getHeight() / olcek);
    }

    /**
     * Alt pencerenin (Stage) ilk boyutu bu değerden gelir: içeriğin istediği genişlik, ölçekle çarpılır.
     *
     * @param yukseklik JavaFX'in verdiği yükseklik (kullanılmaz)
     * @return istenen genişlik
     */
    @Override
    protected double computePrefWidth(double yukseklik) {
        return icerik.prefWidth(-1) * OLCEKLER[secilenAdim];
    }

    /**
     * Alt pencerenin ilk yüksekliği bu değerden gelir. Yükseklik, içeriğin istediği GENİŞLİK için
     * hesaplanır: satırlara kırılan uzun bir açıklama dar pencerede daha çok satır tutar; genişlik
     * verilmezse metin tek satır sanılır ve pencerenin altı (düğmeler) kesilirdi.
     *
     * @param genislik JavaFX'in verdiği genişlik (kullanılmaz)
     * @return içeriğin istediği yükseklik, ölçekle çarpılmış
     */
    @Override
    protected double computePrefHeight(double genislik) {
        return icerik.prefHeight(icerik.prefWidth(-1)) * OLCEKLER[secilenAdim];
    }

    /**
     * @return bu kök öğede şu an uygulanacak ölçek: seçilen ölçek; ana pencere dar olduğu için
     *         sanal genişlik 1024'ün altına inecekse daha küçüğü (ama hiçbir zaman 1'den küçük değil)
     */
    private double gecerliOlcek() {
        double olcek = OLCEKLER[secilenAdim];
        if (genislikSinirli && olcek > 1 && getWidth() > 0 && getWidth() / olcek < EN_KUCUK_SANAL_GENISLIK) {
            olcek = Math.max(1, getWidth() / EN_KUCUK_SANAL_GENISLIK);
        }
        return olcek;
    }

    // ================================================================== static yardımcılar

    /**
     * Verilen ekranla yeni bir sahne kurar; kök öğe bir OlcekliKok olur ve yazı tipi uygulanır.
     *
     * @param icerik          ekranın kök öğesi
     * @param genislik        sahnenin genişliği; alt pencerede -1 (içerik ne isterse)
     * @param yukseklik       sahnenin yüksekliği; alt pencerede -1
     * @param anaPencere      ana pencere için true
     * @return hazır sahne
     */
    public static Scene sahneOlustur(Parent icerik, double genislik, double yukseklik, boolean anaPencere) {
        OlcekliKok kok = new OlcekliKok(icerik, anaPencere);
        Scene sahne = new Scene(kok, genislik, yukseklik);
        FontSecici.uygula(sahne);
        return sahne;
    }

    /**
     * Sahnedeki ekranı değiştirir (pencere boyutu ve konumu aynı kalır). Sahnenin kökü bir
     * OlcekliKok değilse (beklenmez) yeni ekran doğrudan kök yapılır.
     *
     * @param sahne  pencerenin sahnesi
     * @param icerik yeni ekranın kök öğesi
     */
    public static void icerigiDegistir(Scene sahne, Parent icerik) {
        // instanceof: kök gerçekten OlcekliKok mu? Öyleyse dönüşüm güvenlidir (Slide02 s.37).
        if (sahne.getRoot() instanceof OlcekliKok) {
            ((OlcekliKok) sahne.getRoot()).icerigiDegistir(icerik);
        }
        else {
            sahne.setRoot(icerik);
        }
        FontSecici.uygula(sahne);
    }

    /**
     * Seçilen adımı değiştirir ve sahneyi yeniden yerleştirir. Sınırdaysa bir şey yapmaz.
     *
     * @param sahne  yeniden yerleştirilecek sahne
     * @param degisim +1 büyüt, -1 küçült, 0 varsayılana dön
     * @return adım değiştiyse true
     */
    public static boolean adimDegistir(Scene sahne, int degisim) {
        int yeni = secilenAdim + degisim;
        if (degisim == 0) {
            yeni = VARSAYILAN_ADIM;
        }
        if (yeni < 0 || yeni >= OLCEKLER.length || yeni == secilenAdim) {
            return false;
        }
        secilenAdim = yeni;
        sahne.getRoot().requestLayout();
        return true;
    }

    /**
     * Adımı doğrudan seçer (ekran görüntüsü kipinde "en büyük yazı" durumu için).
     *
     * @param adim OLCEKLER dizisindeki sıra; sınır dışıysa bir şey yapılmaz
     */
    public static void setSecilenAdim(int adim) {
        if (adim >= 0 && adim < OLCEKLER.length) {
            secilenAdim = adim;
        }
    }

    /** @return izin verilen ölçek sayısı; en büyük adım olcekSayisi() - 1'dir */
    public static int olcekSayisi() {
        return OLCEKLER.length;
    }

    /** @return seçilen adım (OLCEKLER dizisindeki sıra) */
    public static int getSecilenAdim() {
        return secilenAdim;
    }

    /** @return seçilen ölçeğin yüzdesi, ör. "%110" */
    public static String olcekMetni() {
        return "%" + Math.round(OLCEKLER[secilenAdim] * 100);
    }

    /*
     * İÇ SINIF (isimli, static): Ctrl + artı / eksi / 0 tuşlarını dinler. Sahneye addEventFilter
     * ile eklenir; böylece imleç bir metin alanındayken de çalışır. static iç sınıftır: dış
     * sınıfın nesne alanlarını kullanmaz, yalnızca static adimDegistir'i çağırır.
     */
    public static class YaziBoyutuKisayolu implements EventHandler<KeyEvent> {

        /** Dinlenen sahne; yeniden yerleştirilecek olan. */
        private Scene sahne;

        /**
         * @param sahne dinlenecek sahne
         */
        public YaziBoyutuKisayolu(Scene sahne) {
            this.sahne = sahne;
        }

        /**
         * AKIŞ: bir tuşa basılınca
         *   1) Ctrl basılı değilse hiçbir şey yapılmaz (olay öbür dinleyicilere gider),
         *   2) artı (ana klavye ya da sayı tuşları), eksi ya da 0 ise adimDegistir çağrılır,
         *   3) olay tüketilir (consume): metin alanına "+" yazılmaz. Aynı sahnedeki öbür
         *      dinleyiciler (ana penceredeki KisayolDinleyicisi) olayı yine alır; alt çubuktaki
         *      "Yazı %110" yazısını o günceller.
         *
         * @param olay JavaFX'in verdiği klavye olayı
         */
        @Override
        public void handle(KeyEvent olay) {
            if (!olay.isShortcutDown()) {
                return;
            }
            KeyCode tus = olay.getCode();
            int degisim;
            if (tus == KeyCode.PLUS || tus == KeyCode.ADD || tus == KeyCode.EQUALS) {
                degisim = 1;
            }
            else if (tus == KeyCode.MINUS || tus == KeyCode.SUBTRACT) {
                degisim = -1;
            }
            else if (tus == KeyCode.DIGIT0 || tus == KeyCode.NUMPAD0) {
                degisim = 0;
            }
            else {
                return;
            }
            adimDegistir(sahne, degisim);
            olay.consume();
        }
    }
}
