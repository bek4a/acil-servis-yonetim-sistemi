package com.acilservis.arayuz;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import javafx.fxml.FXML;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/*
 * DOSYA  : TriyajGecmisiDenetleyici.java
 * GÖREVİ : Triyaj ekranındaki "Şimdiki triyaj ve geçmiş" kartının denetleyicisidir. Yeniden triyaj
 *          için seçilen başvurunun bütün triyaj kayıtlarını (Basvuru.getTriyajGecmisi) en yeni önce
 *          yazar: zaman, düzey, ölçüm, yapan, neden ve öneriden az acil seçimin işareti. Geçmişi
 *          tutulmadan önce triyaj edilmiş eski başvurularda "geçmiş kaydı yok" der.
 * KAVRAM : Değişmez nesne -> TriyajKaydi'nın setter'ı yoktur; ekran yalnızca okur  Slide01 s.57-59
 * KAVRAM : Referans ve null -> ölçüm yapılmadıysa getVital() null'dır (Bicim.vitalMetni bunu yazar)
 *                                                                        Slide01 s.28-31
 * KAVRAM : ArrayList'i sondan başa dolaşan for döngüsü (en yeni önce)    Slide01 s.81-88
 * SLAYT DIŞI: HBox ve VBox'ı kodda kurmak (satır sayısı başvuruya göre değişir).
 * İLİŞKİ : triyaj-gecmisi.fxml (görünüm), TriyajDenetleyici (kartı fx:include ile alır, goster'i
 *          çağırır), model.TriyajKaydi, Triyaj.hedefMetni, Bicim, EkranDenetleyici.isaretOlustur.
 * NEDEN  : Eski triyaj kayıtları silinmez, yalnızca gösterilir: hemşire düzeyin neden ve kimin
 *          tarafından değiştirildiğini görebilsin (bkz. model.TriyajKaydi).
 */
public class TriyajGecmisiDenetleyici {

    @FXML
    private Label hedefMetni;

    @FXML
    private VBox kayitlar;

    @FXML
    private Label gecmisYok;

    /**
     * Başvurunun triyaj geçmişini karta yazar.
     * AKIŞ:
     *   1) şimdiki düzeyin süre hedefi çekirdekten yazılır (Triyaj.hedefMetni),
     *   2) geçmiş boşsa (eski başvuru) "geçmiş kaydı yok" ve şimdiki düzey yazılır,
     *   3) değilse her kayıt için bir satır eklenir; liste sondan başa dolaşılır (en yeni önce),
     *      ilk satır "ŞİMDİKİ" diye işaretlenir.
     *
     * @param basvuru muayene bekleyen başvuru
     */
    public void goster(Basvuru basvuru) {
        hedefMetni.setText("Süre hedefi: " + Triyaj.hedefMetni(basvuru.getTriyajKodu()));
        kayitlar.getChildren().clear();
        ArrayList<TriyajKaydi> gecmis = basvuru.getTriyajGecmisi();
        boolean bos = gecmis.isEmpty();
        EkranDenetleyici.gosterGizle(gecmisYok, bos);
        if (bos) {
            gecmisYok.setText("Geçmiş kaydı yok: bu başvuru triyaj geçmişi tutulmadan önce triyaj edilmiş. Şimdiki "
                    + "düzey " + Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu()) + Bicim.AYRAC
                    + Bicim.vitalMetni(basvuru.getVitalBulgu()) + ".");
            return;
        }
        for (int i = gecmis.size() - 1; i >= 0; i--) {
            VBox satir = kayitSatiri(gecmis.get(i), i == gecmis.size() - 1);
            if (i < gecmis.size() - 1) {
                // İkinci satırdan başlayarak üstte ince çizgi (stil.css: ayirici-ust).
                satir.getStyleClass().add("ayirici-ust");
            }
            kayitlar.getChildren().add(satir);
        }
    }

    /**
     * Bir triyaj kaydının satırını kurar: üstte düzey etiketi, zaman, yapan ve işaretler; altta
     * öneri ve ölçüm; varsa neden.
     *
     * @param kayit    triyaj kaydı
     * @param simdiki  başvurunun şimdiki düzeyi bu kayıtsa true
     * @return satır
     */
    private VBox kayitSatiri(TriyajKaydi kayit, boolean simdiki) {
        Label duzey = new Label(Bicim.kisaDuzeyAdi(kayit.getDuzey()));
        duzey.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(kayit.getDuzey()));
        duzey.setMinWidth(Control.USE_PREF_SIZE);
        Label zaman = new Label(Bicim.tarihSaatMetni(kayit.getZaman()));
        zaman.getStyleClass().addAll("sayi", "kucuk-sayi");
        String yapanMetni = kayit.getYapanAdSoyad();
        if (yapanMetni.isEmpty()) {
            yapanMetni = "yapan bilinmiyor";
        }
        Label yapan = new Label(yapanMetni);
        yapan.getStyleClass().add("kucuk-yazi");
        HBox ust = new HBox(duzey, zaman, yapan);
        ust.setSpacing(10);
        ust.getStyleClass().add("gecmis-ust-satir");
        if (simdiki) {
            ust.getChildren().add(EkranDenetleyici.isaretOlustur("ŞİMDİKİ", "Başvurunun şu anki düzeyi"));
        }
        if (kayit.isOnerininAltinda()) {
            ust.getChildren().add(EkranDenetleyici.isaretOlustur("öneriden az acil",
                    "Öneri: " + Bicim.kisaDuzeyAdi(kayit.getOnerilenDuzey())));
        }
        String oneri = "öneri yok";
        if (kayit.getOnerilenDuzey() != Triyaj.YAPILMADI) {
            oneri = "öneri " + Bicim.kisaDuzeyAdi(kayit.getOnerilenDuzey());
        }
        Label olcum = new Label(Bicim.vitalMetni(kayit.getVital()) + Bicim.AYRAC + oneri);
        olcum.setWrapText(true);
        olcum.getStyleClass().add("ipucu");
        VBox satir = new VBox(ust, olcum);
        satir.setSpacing(4);
        satir.getStyleClass().add("gecmis-satiri");
        if (!kayit.getGerekce().isEmpty()) {
            Label neden = new Label("Neden: " + kayit.getGerekce());
            neden.setWrapText(true);
            neden.getStyleClass().add("kucuk-yazi");
            satir.getChildren().add(neden);
        }
        return satir;
    }
}
