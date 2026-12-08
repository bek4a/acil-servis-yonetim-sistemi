package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : BeklemeDenetleyici.java
 * GÖREVİ : "Bekleme listesi" ekranının denetleyicisidir. Açık başvuruları bekleme sırasıyla
 *          tabloya dizer; triyaj rengine ve duruma göre süzer; tabloda seçilen başvurunun
 *          bütün kaydını (hasta, başvuru, vital bulgular, alerji notu) alttaki karta yazar.
 *          Ekran yalnızca okur; hiçbir kaydı değiştirmez, bu yüzden herkese açıktır.
 * KAVRAM : Aşırı yüklenmiş metotlar -> listele() ve listele(durum) aynı adlı iki metottur;
 *          derleyici parametreye bakıp hangisini çağıracağını seçer   Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : İç sınıf -> HucreDegeri ve TriyajHucresi yalnızca bu ekranda kullanılır  Slide05 s.18-22
 * KAVRAM : Anonim iç sınıf dinleyici -> tabloda seçim değişince        Slide05 s.23-24
 * KAVRAM : Override -> TriyajHucresi, üst sınıfın updateItem metodunu yeniden yazar  Slide02 s.21-23
 * KAVRAM : switch-case -> hücre metni sütun numarasına göre seçilir    NYP-hafta1 s.15-16
 * KAVRAM : Referans alan ve null -> doktor atanmamışsa getDoktor() null döner; önce
 *          denetlenir                                                 Slide01 s.28-31
 * KAVRAM : Çoklu catch                                                Slide03 s.18-19
 * SLAYT DIŞI: TableView, TableColumn, TableCell, Callback, SimpleStringProperty, ObservableValue
 *          ve ChangeListener. TableView her hücre için "bu satırın bu sütununda ne yazsın"
 *          diye bir Callback nesnesine sorar; cevap ObservableValue türünde olmalıdır,
 *          SimpleStringProperty bir String'i bu türe sarar. ComboBox ve GridPane (nedeni bekleme.fxml'de),
 *          initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : bekleme.fxml (görünüm), AcilServisYonetimi (listele, listele(durum), renkleListele),
 *          Basvuru, Hasta, VitalBulgu, Triyaj, Durum, Bicim (renk sınıfı ve saat)
 * NEDEN  : Hücre değerleri için her sütuna ayrı bir anonim sınıf yazılsaydı dokuz neredeyse
 *          aynı sınıf olurdu. Tek bir adlı iç sınıf, sütun numarasını yapıcısında alır;
 *          metni hucreMetni() içindeki switch seçer.
 * NEDEN  : Renk ve durum birlikte seçilince renge göre süzme ekranda yapılır: çekirdekte ikisini
 *          birlikte süzen metot yok, renkleListele yalnızca açık başvurulara bakar.
 */
public class BeklemeDenetleyici extends EkranDenetleyici {

    // Sütun numaraları; HucreDegeri nesnesi hangi sütunun metnini vereceğini bununla bilir.
    private static final int SUTUN_PROTOKOL = 0;
    private static final int SUTUN_HASTA = 1;
    private static final int SUTUN_YAS = 2;
    private static final int SUTUN_SIKAYET = 3;
    private static final int SUTUN_TRIYAJ = 4;
    private static final int SUTUN_DURUM = 5;
    private static final int SUTUN_BEKLEME = 6;
    private static final int SUTUN_DOKTOR = 7;
    private static final int SUTUN_YATAK = 8;

    /** Renk süzgecinin seçenekleri; ilki süzgeç yok demektir. */
    private static final String[] RENKLER = {"Tümü", "Kırmızı", "Sarı", "Yeşil"};

    /** Durum süzgecinin ilk seçeneği; geri kalanlar Durum.adiniVer ile doldurulur. */
    private static final String TUM_ACIKLAR = "Tüm açık başvurular";

    /** Değeri bilinmeyen ya da olmayan alanlarda gösterilen işaret. */
    private static final String YOK = "—";

    @FXML
    private Label sonYenileme;

    @FXML
    private Label kayitSayisi;

    @FXML
    private ComboBox<String> renkSecimi;

    @FXML
    private ComboBox<String> durumSecimi;

    @FXML
    private TableView<Basvuru> basvuruTablosu;

    @FXML
    private TableColumn<Basvuru, String> protokolSutunu;

    @FXML
    private TableColumn<Basvuru, String> hastaSutunu;

    @FXML
    private TableColumn<Basvuru, String> yasSutunu;

    @FXML
    private TableColumn<Basvuru, String> sikayetSutunu;

    @FXML
    private TableColumn<Basvuru, String> triyajSutunu;

    @FXML
    private TableColumn<Basvuru, String> durumSutunu;

    @FXML
    private TableColumn<Basvuru, String> beklemeSutunu;

    @FXML
    private TableColumn<Basvuru, String> doktorSutunu;

    @FXML
    private TableColumn<Basvuru, String> yatakSutunu;

    @FXML
    private Label bosTablo;

    @FXML
    private Label secimYok;

    @FXML
    private VBox ayrinti;

    @FXML
    private Label hastaAdi;

    @FXML
    private Label triyajEtiketi;

    @FXML
    private Label gelisEtiketi;

    @FXML
    private Label protokolBilgisi;

    @FXML
    private Label tcNo;

    @FXML
    private Label yasKan;

    @FXML
    private Label alerji;

    @FXML
    private Label sikayet;

    @FXML
    private Label durum;

    @FXML
    private Label doktor;

    @FXML
    private Label yatak;

    @FXML
    private Label taniNotu;

    @FXML
    private Label atesNabiz;

    @FXML
    private Label tansiyon;

    @FXML
    private Label solunumSpo2;

    @FXML
    private Label olcumNotu;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) süzgeç seçenekleri doldurulur (durum adları Durum.adiniVer'den),
     *   2) sutunlariHazirla her sütuna hücre metnini veren nesneyi verir,
     *   3) tabloda seçim değişince haber veren dinleyici eklenir,
     *   4) tablo AcilServisYonetimi'nden doldurulur.
     */
    @FXML
    public void initialize() {
        for (int i = 0; i < RENKLER.length; i++) {
            renkSecimi.getItems().add(RENKLER[i]);
        }
        renkSecimi.setValue(RENKLER[0]);
        durumSecimi.getItems().add(TUM_ACIKLAR);
        // Durum kodları 0'dan (triyaj bekliyor) boşluksuz artar; listedeki sıra koddur.
        for (int kod = Durum.TRIYAJ_BEKLIYOR; kod < Durum.DURUM_SAYISI; kod++) {
            durumSecimi.getItems().add(Durum.adiniVer(kod));
        }
        durumSecimi.setValue(TUM_ACIKLAR);
        sutunlariHazirla();

        // Anonim iç sınıf dinleyici. Seçim fareyle de klavyenin ok tuşlarıyla da değişebilir;
        // ikisini birden yakalamak için seçili sıranın değişmesi dinlenir (TriyajDenetleyici'deki gibi).
        basvuruTablosu.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: tabloda seçim değişince çağrılır; ayrintiyiGoster seçilen başvurunun
             * bütün kaydını alttaki karta yazar (seçim kalktıysa kartı boş gösterir).
             *
             * @param deger    değişen özellik (seçili satırın sırası)
             * @param eskiSira önceki seçili sıra
             * @param yeniSira yeni seçili sıra; seçim yoksa -1
             */
            @Override
            public void changed(ObservableValue<? extends Number> deger, Number eskiSira, Number yeniSira) {
                ayrintiyiGoster(yeniSira.intValue());
            }
        });

        tabloyuDoldur();
    }

    /**
     * Her sütuna hücre metnini veren bir HucreDegeri nesnesi verir; triyaj sütununa ayrıca
     * düzeyi renkli etiketle çizen hücre üreticisi verilir.
     */
    private void sutunlariHazirla() {
        protokolSutunu.setCellValueFactory(new HucreDegeri(SUTUN_PROTOKOL));
        hastaSutunu.setCellValueFactory(new HucreDegeri(SUTUN_HASTA));
        yasSutunu.setCellValueFactory(new HucreDegeri(SUTUN_YAS));
        sikayetSutunu.setCellValueFactory(new HucreDegeri(SUTUN_SIKAYET));
        triyajSutunu.setCellValueFactory(new HucreDegeri(SUTUN_TRIYAJ));
        durumSutunu.setCellValueFactory(new HucreDegeri(SUTUN_DURUM));
        beklemeSutunu.setCellValueFactory(new HucreDegeri(SUTUN_BEKLEME));
        doktorSutunu.setCellValueFactory(new HucreDegeri(SUTUN_DOKTOR));
        yatakSutunu.setCellValueFactory(new HucreDegeri(SUTUN_YATAK));

        // Anonim iç sınıf (Slide05 s.23-24): tablo triyaj sütununda yeni bir hücreye
        // ihtiyaç duydukça call metodunu çağırır; her seferinde bir TriyajHucresi verilir.
        triyajSutunu.setCellFactory(new Callback<TableColumn<Basvuru, String>, TableCell<Basvuru, String>>() {
            /**
             * @param sutun hücrenin ait olduğu sütun (triyaj sütunu)
             * @return triyaj düzeyini renkli etiketle gösteren yeni hücre
             */
            @Override
            public TableCell<Basvuru, String> call(TableColumn<Basvuru, String> sutun) {
                return new TriyajHucresi();
            }
        });
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca
     *   1) tabloyuDoldur() seçili süzgeçlerle listeyi AcilServisYonetimi'nden yeniden ister,
     *   2) bekleme süreleri yeniden hesaplanır; seçili başvuru listede kaldıysa seçili kalır.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        tabloyuDoldur();
    }

    /** Veri değişince (ana pencerenin dinleyicisi çağırır) liste seçili süzgeçlerle yeniden doldurulur. */
    @Override
    public void yenile() {
        tabloyuDoldur();
    }

    /**
     * AKIŞ: renk ya da durum süzgecinde seçim değişince
     *   1) tabloyuDoldur() iki süzgece bakıp uygun liste metodunu seçer
     *      (listele, listele(durum) ya da renkleListele),
     *   2) tablo ve kayıt sayısı yeniden yazılır.
     * FXML'de iki ComboBox'ın onAction="#onSuzgecClick" özelliği bu metoda bağlıdır.
     */
    @FXML
    protected void onSuzgecClick() {
        tabloyuDoldur();
    }

    /**
     * Rapor görüntüsü için: vital bulguları ölçülmüş ilk başvuru seçilir ki ayrıntı kartının
     * bütün alanları dolu görünsün.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        for (int i = 0; i < basvuruTablosu.getItems().size(); i++) {
            if (basvuruTablosu.getItems().get(i).getVitalBulgu() != null) {
                basvuruTablosu.getSelectionModel().select(i);
                basvuruTablosu.scrollTo(i);
                return;
            }
        }
    }

    // ================================================================== yardımcı metotlar

    /**
     * Süzgeçlere göre başvuruları çekirdekten alıp tabloya koyar.
     * AKIŞ:
     *   1) süzgeç yoksa listele(): bütün açık başvurular,
     *   2) yalnızca renk seçiliyse renkleListele(renk): o renkteki açık başvurular,
     *   3) durum seçiliyse listele(durum); renk de seçiliyse o renkte olmayanlar atlanır,
     *   4) önce seçili olan başvuru yeni listede varsa yeniden seçilir.
     */
    private void tabloyuDoldur() {
        Basvuru oncekiSecim = basvuruTablosu.getSelectionModel().getSelectedItem();
        String renk = renkSecimi.getValue();
        // Durum seçeneklerinin 0. elemanı "Tüm açık başvurular"dır; 1. eleman durum kodu 0'dır.
        int durumKodu = durumSecimi.getSelectionModel().getSelectedIndex() - 1;
        boolean renkVar = renk != null && !renk.equals(RENKLER[0]);
        boolean durumVar = durumKodu >= Durum.TRIYAJ_BEKLIYOR;

        ArrayList<Basvuru> liste;
        try {
            liste = listeyiGetir(renk, durumKodu, renkVar, durumVar);
            mesajTemizle();
        }
        catch (GecersizVeriHatasi ex) {
            liste = new ArrayList<Basvuru>();
            hataGoster(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            liste = new ArrayList<Basvuru>();
            hataGoster(ex.getMessage() + ".");
        }

        basvuruTablosu.getItems().setAll(liste);
        kayitSayisi.setText(liste.size() + " başvuru");
        bosTabloMesajiniYaz(renkVar, durumVar);
        sonYenileme.setText(Bicim.saatMetni(new Date()));

        // Başvuru.equals protokol numarasını karşılaştırır; indexOf bu yüzden aynı başvuruyu bulur.
        int yeniSira = -1;
        if (oncekiSecim != null) {
            yeniSira = liste.indexOf(oncekiSecim);
        }
        if (yeniSira >= 0) {
            basvuruTablosu.getSelectionModel().select(yeniSira);
        }
        else {
            basvuruTablosu.getSelectionModel().clearSelection();
            ayrintiyiGoster(-1);
        }
    }

    /**
     * Süzgeçlere uyan başvuruları çekirdekten alır.
     *
     * @param renk      renk süzgecinde seçili renk adı
     * @param durumKodu durum süzgecinde seçili durum kodu
     * @param renkVar   renk süzgeci seçili mi
     * @param durumVar  durum süzgeci seçili mi
     * @return tabloya konacak başvurular, bekleme sırasıyla
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  renk adı çekirdeğin tanımadığı bir adsa
     */
    private ArrayList<Basvuru> listeyiGetir(String renk, int durumKodu, boolean renkVar, boolean durumVar)
            throws YetkisizIslemHatasi, GecersizVeriHatasi {
        if (!renkVar && !durumVar) {
            return getYonetim().listele();
        }
        if (!durumVar) {
            return getYonetim().renkleListele(renk);
        }
        ArrayList<Basvuru> durumdakiler = getYonetim().listele(durumKodu);
        if (!renkVar) {
            return durumdakiler;
        }
        // NEDEN: çekirdekte renk ve durumu birlikte süzen metot yok; renkleListele yalnızca açık
        // başvurulara bakar. Bu yüzden durumdakiler burada renge göre süzülür.
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < durumdakiler.size(); i++) {
            Basvuru basvuru = durumdakiler.get(i);
            if (Triyaj.renkAdi(basvuru.getTriyajKodu()).equals(renk)) {
                liste.add(basvuru);
            }
        }
        return liste;
    }

    /**
     * Tablo boşken görünen cümleyi süzgeçlere göre seçer; boş listede ne yapılacağını söyler.
     *
     * @param renkVar  renk süzgeci seçili mi
     * @param durumVar durum süzgeci seçili mi
     */
    private void bosTabloMesajiniYaz(boolean renkVar, boolean durumVar) {
        if (renkVar || durumVar) {
            bosTablo.setText("Seçilen süzgeçlere uyan başvuru yok. Rengi \"" + RENKLER[0] + "\", durumu \""
                    + TUM_ACIKLAR + "\" yaparak bütün açık başvuruları görebilirsiniz.");
        }
        else {
            bosTablo.setText("Şu an açık başvuru yok. Yeni gelen hasta Hasta kayıt ekranından kaydedilince "
                    + "burada görünür.");
        }
    }

    /**
     * Tabloda seçilen başvurunun bütün kaydını ayrıntı kartına yazar.
     *
     * @param sira seçilen satırın sırası; seçim yoksa -1
     */
    private void ayrintiyiGoster(int sira) {
        boolean secimVar = sira >= 0 && sira < basvuruTablosu.getItems().size();
        secimYok.setVisible(!secimVar);
        secimYok.setManaged(!secimVar);
        ayrinti.setVisible(secimVar);
        ayrinti.setManaged(secimVar);
        if (!secimVar) {
            return;
        }
        Basvuru basvuru = basvuruTablosu.getItems().get(sira);
        Hasta hasta = basvuru.getHasta();

        hastaAdi.setText(hasta.getAdSoyad());
        triyajEtiketi.setText(Triyaj.adiniVer(basvuru.getTriyajKodu()));
        triyajEtiketi.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
        triyajEtiketi.getStyleClass().add(Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        gelisEtiketi.setText(Bicim.gelisSekliAdi(basvuru.getGelisSekli()));
        protokolBilgisi.setText("Protokol " + basvuru.getProtokolNo() + " · geliş "
                + Bicim.saatDakikaMetni(basvuru.getGelisZamani()) + " (" + basvuru.beklemeDakikasi() + " dk önce)");

        tcNo.setText(hasta.getTcNo());
        yasKan.setText(Bicim.yasKanMetni(hasta));
        alerji.setText(Bicim.alerjiMetni(hasta));
        sikayet.setText(basvuru.getSikayet());

        durum.setText(Durum.adiniVer(basvuru.getDurum()));
        doktor.setText(hucreMetni(basvuru, SUTUN_DOKTOR));
        if (basvuru.getYatakNo() == 0) {
            yatak.setText("Gözlem yatağında değil");
        }
        else {
            yatak.setText(basvuru.getYatakNo() + " numaralı gözlem yatağı");
        }
        if (basvuru.getTaniNotu().isEmpty()) {
            taniNotu.setText(YOK);
        }
        else {
            taniNotu.setText(basvuru.getTaniNotu());
        }
        vitalleriYaz(basvuru);
    }

    /**
     * Ayrıntı kartının vital bulgu sütununu doldurur.
     *
     * @param basvuru vital bulguları yazılacak başvuru
     */
    private void vitalleriYaz(Basvuru basvuru) {
        VitalBulgu vital = basvuru.getVitalBulgu();
        // Ölçüm yapılmadıysa getVitalBulgu() null döner; null üzerinde metot çağrılmaz.
        if (vital == null) {
            atesNabiz.setText(YOK);
            tansiyon.setText(YOK);
            solunumSpo2.setText(YOK);
            if (basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR) {
                olcumNotu.setText("Triyaj bekliyor");
            }
            else {
                olcumNotu.setText("Ölçüm girilmedi (gözlemle triyaj)");
            }
            return;
        }
        // Ekranda ondalık ayırıcı Türkçedeki gibi virgül olsun (Muayene ekranıyla aynı metot).
        atesNabiz.setText(Bicim.ondalikMetni(vital.getAtes()) + " °C · " + vital.getNabiz() + "/dk");
        tansiyon.setText(vital.getSistolik() + "/" + vital.getDiyastolik() + " mmHg");
        solunumSpo2.setText(vital.getSolunum() + "/dk · %" + vital.getSpo2());
        olcumNotu.setText("Triyajda ölçüldü");
    }

    /**
     * Bir başvurunun verilen sütundaki metnini hazırlar. Tablo ve ayrıntı kartı aynı metni
     * kullanır.
     * static: bir nesnenin alanını kullanmaz; yalnızca parametrelerine bakar.
     *
     * @param basvuru satırdaki başvuru
     * @param sutun   SUTUN_ ile başlayan sabitlerden biri
     * @return hücrede yazacak metin
     */
    private static String hucreMetni(Basvuru basvuru, int sutun) {
        switch (sutun) {
            case SUTUN_PROTOKOL:
                return String.valueOf(basvuru.getProtokolNo());
            case SUTUN_HASTA:
                return basvuru.getHasta().getAdSoyad();
            case SUTUN_YAS:
                // yasHesapla, doğum tarihi bilinmiyorsa -1 döndürür.
                int yas = basvuru.getHasta().yasHesapla();
                if (yas < 0) {
                    return YOK;
                }
                return String.valueOf(yas);
            case SUTUN_SIKAYET:
                return basvuru.getSikayet();
            case SUTUN_TRIYAJ:
                return Triyaj.adiniVer(basvuru.getTriyajKodu());
            case SUTUN_DURUM:
                return Durum.adiniVer(basvuru.getDurum());
            case SUTUN_BEKLEME:
                return basvuru.beklemeDakikasi() + " dk";
            case SUTUN_DOKTOR:
                // Muayeneye alınmamış başvurunun doktoru null'dır.
                if (basvuru.getDoktor() == null) {
                    return YOK;
                }
                return basvuru.getDoktor().getAdSoyad();
            case SUTUN_YATAK:
                if (basvuru.getYatakNo() == 0) {
                    return YOK;
                }
                return String.valueOf(basvuru.getYatakNo());
            default:
                return "";
        }
    }

    // ================================================================== iç sınıflar

    /*
     * İÇ SINIF: Tablonun bir sütunu için hücre değerini verir. TableView her satır için
     * call metodunu çağırır ve o satırdaki Basvuru nesnesini parametre olarak verir.
     * Hangi sütunun metninin isteneceği yapıcıda verilen sütun numarasıyla belirlenir.
     * Slayttaki iç sınıf gibi (Slide05 s.18-22) static değildir: nesnesi, onu oluşturan
     * BeklemeDenetleyici nesnesine bağlıdır.
     * SLAYT DIŞI: Callback arayüzü ve CellDataFeatures; TableView'in hücre değerini sorma biçimi.
     */
    private class HucreDegeri
            implements Callback<TableColumn.CellDataFeatures<Basvuru, String>, ObservableValue<String>> {

        /** Bu nesnenin metnini verdiği sütun (SUTUN_ sabitlerinden biri). */
        private int sutun;

        /**
         * @param sutun metni verilecek sütunun numarası
         */
        HucreDegeri(int sutun) {
            this.sutun = sutun;
        }

        /**
         * Arayüzün tek metodu: satırdaki başvurunun bu sütundaki metnini verir.
         *
         * @param hucre tablonun verdiği bilgi; getValue() satırdaki Basvuru nesnesidir
         * @return hücrede gösterilecek metin, TableView'in beklediği türde sarılmış
         */
        @Override
        public ObservableValue<String> call(TableColumn.CellDataFeatures<Basvuru, String> hucre) {
            return new SimpleStringProperty(hucreMetni(hucre.getValue(), sutun));
        }
    }

    /*
     * İÇ SINIF: Triyaj sütununun hücresi. Düzeyin adını, rengini taşıyan bir etiket içinde
     * gösterir; renk hiçbir zaman yazısız kullanılmaz.
     * KAVRAM: Kalıtım ve override -> TableCell'den türer, updateItem'ı yeniden yazar;
     *         önce super.updateItem çağrılır (Slide02 s.20-23).
     * Slayttaki iç sınıf gibi static değildir (Slide05 s.18-22).
     */
    private class TriyajHucresi extends TableCell<Basvuru, String> {

        /**
         * Tablo, hücreye yeni bir satırın değerini koyduğunda (ya da hücre boşaldığında) çağırır.
         *
         * @param metin triyaj düzeyinin adı (HucreDegeri'nden gelir)
         * @param bos   hücre boş bir satıra aitse true
         */
        @Override
        protected void updateItem(String metin, boolean bos) {
            super.updateItem(metin, bos);
            setText(null);
            // Hücreler kaydırırken yeniden kullanılır; boş satıra geçen hücre etiketi bırakmalı.
            if (bos || metin == null || getTableRow() == null || getTableRow().getItem() == null) {
                setGraphic(null);
                return;
            }
            Basvuru basvuru = getTableRow().getItem();
            Label etiket = new Label(metin);
            etiket.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(basvuru.getTriyajKodu()));
            setGraphic(etiket);
        }
    }
}
