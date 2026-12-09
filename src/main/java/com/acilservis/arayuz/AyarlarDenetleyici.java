package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Ayarlar;
import com.acilservis.model.Triyaj;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/*
 * DOSYA  : AyarlarDenetleyici.java
 * GÖREVİ : Yönetim ekranının "Ayarlar" sekmesinin denetleyicisidir. İki yerel ayarı gösterir ve
 *          değiştirir: uzun bekleme eşiği (dakika) ve saklanan yedek sayısı. İkisi de Tebliğ'de
 *          olmayan, projenin seçtiği sayılardır: ekranda "yerel ayar / proje varsayımı" yazar.
 *          Altta, değiştirilemeyen sayıları nereden geldikleriyle listeler: Tebliğ Ek-4'ün süre
 *          hedefleri (Triyaj.hedefMetni) ve projenin varsayımları (gerekçe uzunluğu, nöbet süresi,
 *          kilit eskime süresi).
 * KAVRAM : fx:id alanları ve onAction olay metodu                       NYP_JavaFx s.30-35
 * KAVRAM : Integer.parseInt ve NumberFormatException                    NYP_4 s.5-8
 * KAVRAM : Çoklu catch; özel istisnalar genelden önce                    Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : Kalıtım -> mesaj ve alan işaretleme metotları EkranDenetleyici'den  Slide02 s.3
 * SLAYT DIŞI: İki boyutlu dizi (dizilerin dizisi) -> sabit sayıların satırları (ad, değer,
 *          kaynak); slaytlar yalnızca tek boyutlu diziyi anlatır (NYP_Hafta3.1 s.6). Her satırın üç
 *          bilgisi bir arada durur, üç ayrı dizinin sırası karışamaz.
 * SLAYT DIŞI: GridPane (nedeni yonetim-ayarlar.fxml'de; sabit sayıların satırları kodda eklenir),
 *          initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yonetim-ayarlar.fxml (görünüm), YonetimDenetleyici (sekmeyi tutar), AcilServisYonetimi
 *          (getUzunBeklemeEsigiDakika, uzunBeklemeEsiginiDegistir, getSaklananYedekSayisi,
 *          saklananYedekSayisiniDegistir, GEREKCE_EN_AZ_UZUNLUK, VARSAYILAN_NOBET_SAATI),
 *          model.Ayarlar (sınır sabitleri), model.Triyaj (hedefMetni), veri.VeriKilidi (ESKIME_SAATI).
 * NEDEN  : Sınır (ör. 10-1440 dakika) bir iş kuralıdır ve yalnızca çekirdekte (model.Ayarlar)
 *          denetlenir; ekran yalnızca yazılanın tam sayı olup olmadığına bakar. İki değer çekirdekte
 *          iki ayrı işlemle kaydedildiği için eşik kaydedilip yedek sayısı reddedilebilir; o zaman
 *          ekran "işlem yapılmadı" demez, eşiğin kaydedildiğini ve yedek sayısının değişmediğini
 *          açıkça yazar. İpuçlarındaki sınırlar da çekirdeğin sabitlerinden (Ayarlar.UZUN_BEKLEME_EN_AZ
 *          ...) okunur; ekran kendi sayısını yazmaz.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI: ayarlar (eşik 90 dk olarak kaydedilmiş), ayarlar-hatali (eşik "5")
 */
public class AyarlarDenetleyici extends EkranDenetleyici {

    @FXML
    private TextField uzunBeklemeEsigi;

    @FXML
    private TextField yedekSayisi;

    @FXML
    private Label esikIpucu;

    @FXML
    private Label yedekIpucu;

    @FXML
    private GridPane sabitTablosu;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: alanlar çekirdekteki değerlerle,
     * ipuçları sınırlar ve varsayılanlarla doldurulur.
     */
    @FXML
    public void initialize() {
        esikIpucu.setText(Ayarlar.UZUN_BEKLEME_EN_AZ + " ile " + Ayarlar.UZUN_BEKLEME_EN_COK + " dakika arası, "
                + "varsayılan " + Ayarlar.VARSAYILAN_UZUN_BEKLEME_DAKIKASI + ". Bekleme listesi ve Özet'teki "
                + "\"Uzun bekleyenler\" bu eşikten uzun bekleyenlerdir. Tebliğ'deki süre hedefleriyle "
                + "(Kırmızı 1 ve 2) ilgisi yoktur.");
        yedekIpucu.setText(Ayarlar.YEDEK_SAYISI_EN_AZ + " ile " + Ayarlar.YEDEK_SAYISI_EN_COK + " arası, varsayılan "
                + Ayarlar.VARSAYILAN_YEDEK_SAYISI + ". Fazla yedekler bir sonraki yedekte silinir; korunan "
                + "yedekler bu sayıya girmez ve hiç silinmez.");
        degerleriYaz();
        sabitleriYaz();
    }

    /**
     * AKIŞ: "Ayarları kaydet" düğmesine (ya da bir alanda Enter'a) basılınca
     *   1) işaretler kaldırılır; iki alanın tam sayı olup olmadığına sırayla bakılır (tamSayiMi);
     *      tam sayı olmayan İLK alan işaretlenir, imleç oraya gider (sınırları ekran değil çekirdek
     *      denetler); sonra iki alan Integer.parseInt ile okunur,
     *   2) yalnızca değişen değer çekirdeğe verilir: AcilServisYonetimi.uzunBeklemeEsiginiDegistir /
     *      saklananYedekSayisiniDegistir yetkiyi ve sınırı denetler, ayarlar.txt'ye kaydeder, işlem
     *      günlüğüne yazar; eşiğin kaydedilip kaydedilmediği esikKaydedildi'de tutulur,
     *   3) başarı mavi yazılır; GecersizVeriHatasi'nda çekirdeğin bildirdiği alan işaretlenir,
     *      VeriDosyasiHatasi'nda kaydetHatasiniYaz ne kaydedildiğini, ne kaydedilmediğini söyler.
     * FXML'de düğmenin ve iki alanın onAction="#onKaydetClick" özelliği bu metoda bağlıdır.
     */
    @FXML
    protected void onKaydetClick() {
        alanIsaretle(uzunBeklemeEsigi, false);
        alanIsaretle(yedekSayisi, false);
        // || kısa devre yapar: ilk alan yanlışsa ikincisine bakılmaz, imleç ilk yanlış alanda kalır.
        if (!tamSayiMi(uzunBeklemeEsigi, "Uzun bekleme eşiği") || !tamSayiMi(yedekSayisi, "Saklanan yedek sayısı")) {
            return;
        }
        int esik = Integer.parseInt(uzunBeklemeEsigi.getText().trim());
        int sayi = Integer.parseInt(yedekSayisi.getText().trim());
        boolean esikKaydedildi = false;
        try {
            if (esik != getYonetim().getUzunBeklemeEsigiDakika()) {
                getYonetim().uzunBeklemeEsiginiDegistir(esik);
                esikKaydedildi = true;
            }
            if (sayi != getYonetim().getSaklananYedekSayisi()) {
                getYonetim().saklananYedekSayisiniDegistir(sayi);
            }
            basariGoster("Kaydedildi: uzun bekleme eşiği " + esik + " dk, saklanan yedek sayısı " + sayi + ".");
        }
        catch (GecersizVeriHatasi ex) {
            TextField alan = uzunBeklemeEsigi;
            if (ex.getAlanAdi().equals("Saklanan yedek sayısı")) {
                alan = yedekSayisi;
            }
            alanHatasiGoster(alan, kismiKayitOneki(esikKaydedildi, esik) + ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kaydetHatasiniYaz(esikKaydedildi, esik, ex);
        }
    }

    /**
     * Yedek sayısı kaydedilirken çıkan kayıt hatasını doğru cümleyle yazar. Eşik ondan önce
     * kaydedildiyse "işlem yapılmadı" demek yanlış olurdu: eşik dosyada yeni değerindedir.
     *
     * @param esikKaydedildi uzun bekleme eşiği bu tıklamada kaydedildiyse true
     * @param esik           kaydedilen eşik, dakika
     * @param ex             çekirdeğin attığı kayıt hatası
     */
    private void kaydetHatasiniYaz(boolean esikKaydedildi, int esik, VeriDosyasiHatasi ex) {
        degerleriYaz();
        if (esikKaydedildi) {
            hataGoster(kismiKayitOneki(true, esik) + "Saklanan yedek sayısı kaydedilemedi, değişmedi ("
                    + ex.getMessage() + ").");
        }
        else {
            hataGoster(Bicim.kaydedilemediMetni(ex.getMessage()));
        }
    }

    /**
     * @param esikKaydedildi uzun bekleme eşiği bu tıklamada kaydedildiyse true
     * @param esik           kaydedilen eşik, dakika
     * @return eşik kaydedildiyse "Uzun bekleme eşiği kaydedildi (90 dk). "; değilse boş metin
     */
    private static String kismiKayitOneki(boolean esikKaydedildi, int esik) {
        if (esikKaydedildi) {
            return "Uzun bekleme eşiği kaydedildi (" + esik + " dk). ";
        }
        return "";
    }

    /** Veri değişince alanlar çekirdekteki değerlere döner (yazılmakta olan değer silinir). */
    @Override
    public void yenile() {
        degerleriYaz();
    }

    /** Esc alanları kaydedilmiş değerlere döndürür, işaretleri ve mesajı siler. */
    @Override
    public void escTusunaBasildi() {
        degerleriYaz();
        mesajTemizle();
    }

    /**
     * @return F1 penceresinde bu sekmenin anlatımı
     */
    @Override
    public String yardimMetni() {
        return "Ayarlar: iki yerel ayar burada değişir. Bu sayılar Tebliğ'de yoktur; projenin seçtiği "
                + "değerlerdir (yerel ayar / proje varsayımı). Değeri yazıp Enter'a ya da \"Ayarları kaydet\"e "
                + "basın; Esc kaydedilmiş değerlere döndürür. Değişiklik ayarlar.txt dosyasına kaydedilir ve "
                + "işlem günlüğüne yazılır.";
    }

    /** Rapor görüntüsü için: eşik 90 dakika olarak kaydedilir. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        uzunBeklemeEsigi.setText("90");
        onKaydetClick();
    }

    /**
     * @param durum "ayarlar-hatali" ise sınır dışı bir eşik yazılır; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("ayarlar-hatali")) {
            uzunBeklemeEsigi.setText("5");
            onKaydetClick();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== yardımcı metotlar

    /** Alanları çekirdekteki değerlerle doldurur ve işaretleri kaldırır. */
    private void degerleriYaz() {
        uzunBeklemeEsigi.setText(String.valueOf(getYonetim().getUzunBeklemeEsigiDakika()));
        yedekSayisi.setText(String.valueOf(getYonetim().getSaklananYedekSayisi()));
        alanIsaretle(uzunBeklemeEsigi, false);
        alanIsaretle(yedekSayisi, false);
    }

    /**
     * Değiştirilemeyen sayıları tabloya yazar: adı, değeri ve kaynağı. Süre hedeflerinin metni
     * çekirdekten (Triyaj.hedefMetni) gelir; ekran kendi cümlesini yazmaz.
     */
    private void sabitleriYaz() {
        String[][] satirlar = {
                {"Kırmızı 1 süre hedefi", Triyaj.hedefMetni(Triyaj.KIRMIZI_1), "Tebliğ Ek-4; gelişten ölçmek proje yorumu"},
                {"Kırmızı 2 süre hedefi", Triyaj.hedefMetni(Triyaj.KIRMIZI_2), "Tebliğ Ek-4; gelişten ölçmek proje yorumu"},
                {"Sarı ve yeşil süre hedefi", Triyaj.hedefMetni(Triyaj.SARI_1), ""},
                {"Gerekçe en az uzunluğu", AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakter", "proje varsayımı"},
                {"Nöbet süresi (varsayılan)", AcilServisYonetimi.VARSAYILAN_NOBET_SAATI + " saat (1-"
                        + AcilServisYonetimi.EN_UZUN_NOBET_SAATI + ")", "proje varsayımı"},
                {"Kilit eskime süresi", VeriKilidi.ESKIME_SAATI + " saat", "proje varsayımı"}
        };
        sabitTablosu.getChildren().clear();
        for (int i = 0; i < satirlar.length; i++) {
            Label ad = new Label(satirlar[i][0]);
            ad.getStyleClass().add("alan-adi");
            Label deger = new Label(satirlar[i][1]);
            Label kaynak = new Label(satirlar[i][2]);
            kaynak.getStyleClass().add("ipucu");
            sabitTablosu.add(ad, 0, i);
            sabitTablosu.add(deger, 1, i);
            sabitTablosu.add(kaynak, 2, i);
        }
    }

    /**
     * Alandaki metnin tam sayı olup olmadığına bakar; değilse alanı işaretleyip söyler. Sınırı (ör.
     * 10-1440) burada denetlenmez: o kural çekirdekte (Ayarlar) bir kez yazılıdır ve onKaydetClick
     * çekirdeğin GecersizVeriHatasi'nı alan adıyla gösterir.
     *
     * @param alan bakılacak alan
     * @param ad   alanın adı (mesajda)
     * @return metin bir tam sayıysa true
     */
    private boolean tamSayiMi(TextField alan, String ad) {
        try {
            Integer.parseInt(alan.getText().trim());
            return true;
        }
        catch (NumberFormatException ex) {
            alanHatasiGoster(alan, ad + " geçersiz: tam sayı olmalı.");
            return false;
        }
    }
}
