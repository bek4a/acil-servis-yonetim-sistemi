package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.veri.YedekBilgisi;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : YedeklerDenetleyici.java
 * GÖREVİ : Yönetim ekranının "Yedekler" sekmesinin denetleyicisidir. Var olan yedekleri (ad,
 *          zaman, dosya sayısı, boyut) en yeniden en eskiye listeler, "Yedek al" ile yeni yedek
 *          alır, "Seçili yedeği geri yükle" ile onaydan sonra yedeği geri yükler. Geri yükleme
 *          başarılıysa oturum kapanır, giriş ekranı açılır. Korunan yedeklerin bu listede
 *          olmadığını ve kendiliğinden silinmediğini tam yoluyla yazar.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : Çoklu catch; özel istisnalar genelden önce                    Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : İç sınıf -> HucreDegeri (PersonelDenetleyici'dekinin yedek tablosu için olanı)  Slide05 s.18-22
 * KAVRAM : switch-case -> sütun numarasından hücre metni                 NYP-hafta1 s.15-16
 * KAVRAM : File -> klasörlerin tam yolu getAbsolutePath ile             Slide03 s.43-46
 * SLAYT DIŞI: TableView, TableColumn, Callback, SimpleStringProperty, ObservableValue (nedeni
 *          BeklemeDenetleyici'de); initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yonetim-yedekler.fxml (görünüm), YonetimDenetleyici, AcilServisYonetimi (yedekleriListele,
 *          yedekAl, getSonYedekKlasoru, yedektenGeriYukle, getVeriKlasoru), veri.YedekBilgisi
 *          (listedeki satır), veri.VeriYedekleyici (yalnızca klasör adı sabitleri, yolu göstermek
 *          için), AnaPencereDenetleyici.oturumuKapat (geri yüklemeden sonra), Bicim (boyut, zaman).
 * NEDEN  : Geri yükleme şimdiki bütün kayıtların yerine eski hali koyar; bu yüzden onay penceresi
 *          ne olacağını tam yazar: önce şimdiki dosyalar güvenlik yedeği olarak saklanır, işlem
 *          günlüğü değiştirilmez, oturum kapanır. Çekirdek de oturumu kapatır (personel listesi
 *          değişmiş olabilir); ekran bu yüzden giriş ekranına döner.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI: yedekler (bir yedek alınmış), geri-yukle-onayi (onay penceresi açık)
 */
public class YedeklerDenetleyici extends EkranDenetleyici {

    // Tablo sütunlarının numaraları; HucreDegeri hangi metni vereceğini bununla bilir.
    private static final int SUTUN_AD = 0;
    private static final int SUTUN_ZAMAN = 1;
    private static final int SUTUN_DOSYA = 2;
    private static final int SUTUN_BOYUT = 3;

    @FXML
    private Label yedekSayisiEtiketi;

    @FXML
    private TableView<YedekBilgisi> yedekTablosu;

    @FXML
    private TableColumn<YedekBilgisi, String> adSutunu;

    @FXML
    private TableColumn<YedekBilgisi, String> zamanSutunu;

    @FXML
    private TableColumn<YedekBilgisi, String> dosyaSutunu;

    @FXML
    private TableColumn<YedekBilgisi, String> boyutSutunu;

    @FXML
    private Label yedekKlasoru;

    @FXML
    private Label korunanKlasor;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: sütunlara hücre değeri verenler
     * bağlanır, klasör yolları yazılır, liste çekirdekten doldurulur.
     */
    @FXML
    public void initialize() {
        adSutunu.setCellValueFactory(new HucreDegeri(SUTUN_AD));
        zamanSutunu.setCellValueFactory(new HucreDegeri(SUTUN_ZAMAN));
        dosyaSutunu.setCellValueFactory(new HucreDegeri(SUTUN_DOSYA));
        boyutSutunu.setCellValueFactory(new HucreDegeri(SUTUN_BOYUT));
        File veri = getYonetim().getVeriKlasoru();
        yedekKlasoru.setText(new File(veri, VeriYedekleyici.YEDEK_KLASORU_ADI).getAbsolutePath());
        korunanKlasor.setText(new File(veri, VeriYedekleyici.KORUNAN_KLASOR_ADI).getAbsolutePath());
        listeyiDoldur();
    }

    /**
     * AKIŞ: "Yedek al" düğmesine basılınca
     *   1) AcilServisYonetimi.yedekAl() yönetici yetkisini denetler; VeriYedekleyici veri
     *      dosyalarını tarihli bir klasöre kopyalar, ayardaki sayıdan eski yedekleri siler,
     *      günlüğe yazar,
     *   2) kopyalanan dosya sayısı ve yedeğin adı mavi yazılır, liste yenilenir ve yeni yedek seçilir.
     * FXML'deki onAction="#onYedekAlClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYedekAlClick() {
        try {
            int kopyalanan = getYonetim().yedekAl();
            File klasor = getYonetim().getSonYedekKlasoru();
            listeyiDoldur();
            yedekTablosu.getSelectionModel().select(0);
            basariGoster(kopyalanan + " dosya yedeklendi: " + klasor.getName() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            listeyiDoldur();
            hataGoster("Yedek alınamadı: " + ex.getMessage() + ".");
        }
    }

    /**
     * AKIŞ: "Seçili yedeği geri yükle" düğmesine basılınca
     *   1) listeden yedek seçilmemişse söylenir, imleç tabloya gider,
     *   2) onay penceresi ne olacağını yazar; vazgeçilirse hiçbir şey olmaz,
     *   3) AcilServisYonetimi.yedektenGeriYukle: yedek deneme okumasından geçer, şimdiki dosyalar
     *      güvenlik yedeğine alınır, altı veri dosyası "ya hepsi ya hiçbiri" kuralıyla değişir,
     *      veriler yeniden okunur ve oturum kapanır,
     *   4) başarılıysa AnaPencereDenetleyici.oturumuKapat giriş ekranını açar; giriş ekranı geri
     *      yükleme bilgisini ve yükleme uyarılarını (getYuklemeUyarilari) bantta gösterir,
     *   5) VeriDosyasiHatasi gelirse hiçbir şey değişmemiştir (yedek listesi de); nedeni yazılır.
     * FXML'deki onAction="#onGeriYukleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGeriYukleClick() {
        YedekBilgisi secili = yedekTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            yedekTablosu.requestFocus();
            hataGoster("Önce listeden geri yüklenecek yedeği seçin.");
            return;
        }
        if (!onayIste("Yedek geri yüklensin mi?", geriYuklemeAciklamasi(secili), "Geri yükle")) {
            return;
        }
        try {
            getYonetim().yedektenGeriYukle(secili);
            // Veriler yeniden okundu: yeni yüklemenin uyarıları giriş ekranında gösterilsin.
            Oturum.setYuklemeUyarilariGoruldu(false);
            Oturum.getAnaPencere().oturumuKapat("Yedek geri yüklendi: " + secili.getAd() + " ("
                    + Bicim.tarihSaatMetni(secili.getZaman()) + "). Önceki hal güvenlik yedeği olarak saklandı. "
                    + "Personel listesi değişmiş olabileceği için oturum kapandı; yeniden oturum açın.");
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            listeyiDoldur();
            hataGoster("Geri yüklenemedi, hiçbir dosya değişmedi: " + ex.getMessage() + ".");
        }
    }

    /** Veri değişince (başka sekmede yedek alınınca) liste yenilenir. */
    @Override
    public void yenile() {
        listeyiDoldur();
    }

    /**
     * @return F1 penceresinde bu sekmenin anlatımı
     */
    @Override
    public String yardimMetni() {
        return "Yedekler: veri klasöründeki yedekler en yenisi üstte listelenir. Program her günün ilk "
                + "kaydından önce kendiliğinden yedek alır; \"Yedek al\" o anda yedek alır. Ayarlardaki sayıdan "
                + "eski yedekler silinir.\n\nGeri yüklemek için listeden bir yedek seçip \"Seçili yedeği geri "
                + "yükle\"ye basın. Önce şimdiki dosyalar saklanır, işlem günlüğü değişmez; sonra oturum kapanır.\n\n"
                + "Korunan yedekler (atlanan bozuk satırlar, eski biçimli personel dosyası) bu listede yoktur ve "
                + "hiç silinmez; klasörü denetleyip elle silin.";
    }

    /** Rapor görüntüsü için: bir yedek alınır; sonuç mesajı ve listedeki yeni satır görünür. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        onYedekAlClick();
    }

    /**
     * @param durum "geri-yukle-onayi" ise yedek alınır, seçilir ve geri yükleme onayı açılır
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("geri-yukle-onayi")) {
            ekranGoruntusuIcinHazirla();
            onGeriYukleClick();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== yardımcı metotlar

    /** Yedek listesini çekirdekten alıp tabloya koyar; üstteki sayıyı yazar. */
    private void listeyiDoldur() {
        try {
            ArrayList<YedekBilgisi> liste = getYonetim().yedekleriListele();
            yedekTablosu.getItems().setAll(liste);
            yedekSayisiEtiketi.setText(liste.size() + " yedek, en yenisi üstte; en çok "
                    + getYonetim().getSaklananYedekSayisi() + " tanesi saklanır (Ayarlar)");
        }
        catch (YetkisizIslemHatasi ex) {
            yedekTablosu.getItems().clear();
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * @param yedek geri yüklenecek yedek
     * @return onay penceresinde yazacak açıklama
     */
    private static String geriYuklemeAciklamasi(YedekBilgisi yedek) {
        return yedek.getAd() + " (" + Bicim.tarihSaatMetni(yedek.getZaman()) + ", " + yedek.getDosyaSayisi()
                + " dosya) geri yüklenecek.\n\n"
                + "1) Şimdiki veri dosyaları önce güvenlik yedeği olarak saklanır.\n"
                + "2) Hasta, başvuru, personel, triyaj geçmişi, yatak ve ayar dosyaları yedekteki haline döner.\n"
                + "3) İşlem günlüğü değiştirilmez; geri yükleme ona da yazılır.\n"
                + "4) Oturum kapanır; yeniden oturum açmanız gerekir.";
    }

    /**
     * Bir yedeğin verilen sütundaki metnini hazırlar.
     *
     * @param yedek satırdaki yedek
     * @param sutun SUTUN_ ile başlayan sabitlerden biri
     * @return hücrede yazacak metin
     */
    private static String hucreMetni(YedekBilgisi yedek, int sutun) {
        switch (sutun) {
            case SUTUN_AD:
                return yedek.getAd();
            case SUTUN_ZAMAN:
                return Bicim.tarihMetni(yedek.getZaman()) + " " + Bicim.saatMetni(yedek.getZaman());
            case SUTUN_DOSYA:
                return String.valueOf(yedek.getDosyaSayisi());
            case SUTUN_BOYUT:
                return Bicim.boyutMetni(yedek.getBoyut());
            default:
                return "";
        }
    }

    // ================================================================== iç sınıf

    /*
     * İÇ SINIF: Tablonun bir sütunu için hücre değerini verir. TableView her satır için call
     * metodunu çağırır ve o satırdaki YedekBilgisi nesnesini parametre olarak verir.
     * SLAYT DIŞI: Callback arayüzü ve CellDataFeatures; TableView'in hücre değerini sorma biçimi.
     */
    private class HucreDegeri
            implements Callback<TableColumn.CellDataFeatures<YedekBilgisi, String>, ObservableValue<String>> {

        /** Bu nesnenin metnini verdiği sütun (SUTUN_ sabitlerinden biri). */
        private int sutun;

        /**
         * @param sutun metni verilecek sütunun numarası
         */
        HucreDegeri(int sutun) {
            this.sutun = sutun;
        }

        /**
         * Arayüzün tek metodu: satırdaki yedeğin bu sütundaki metnini verir.
         *
         * @param hucre tablonun verdiği bilgi; getValue() satırdaki YedekBilgisi nesnesidir
         * @return hücrede gösterilecek metin, TableView'in beklediği türde sarılmış
         */
        @Override
        public ObservableValue<String> call(TableColumn.CellDataFeatures<YedekBilgisi, String> hucre) {
            return new SimpleStringProperty(hucreMetni(hucre.getValue(), sutun));
        }
    }
}
