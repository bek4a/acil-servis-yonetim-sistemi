package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : BeklemeTablosu.java
 * GÖREVİ : Bekleme listesi ekranındaki tablonun hücrelerini kurar: her sütunda ne yazacağını
 *          (sıra, protokol, hasta, şikâyet, düzey, durum, bekleme, doktor, yatak) ve triyaj ile
 *          uyarı sütunlarında hangi etiketin çizileceğini. Bunun için son yenilemede çekirdekten
 *          alınan listeleri (muayene sırası, triyaj sırası, süre hedefi aşılanlar, uzun bekleyenler)
 *          tutar; denetleyici düğme sayılarını ve bandı da bu listelerden yazar.
 * KAVRAM : İç sınıf -> HucreDegeri, HucreUretici ve üç hücre sınıfı yalnızca bu tablo için
 *          yazılır; dış nesnenin listelerine bakarlar                    Slide05 s.18-22
 * KAVRAM : Override -> hücre sınıfları üst sınıfın updateItem metodunu yeniden yazar; önce
 *          super.updateItem çağrılır                                    Slide02 s.20, s.21-23
 * KAVRAM : switch-case -> hücre metni sütun numarasına göre seçilir      NYP-hafta1 s.15-16
 * KAVRAM : ArrayList; contains ve indexOf Basvuru.equals'ı kullanır       Slide01 s.81-88, Slide02 s.41-42
 * SLAYT DIŞI: TableColumn, TableCell, Callback, SimpleStringProperty, ObservableValue. TableView her
 *          hücre için "bu satırın bu sütununda ne yazsın" diye bir Callback nesnesine sorar; cevap
 *          ObservableValue türünde olmalıdır, SimpleStringProperty bir String'i bu türe sarar.
 *          Tooltip ve Pos (hücre içi ipucu ve hizalama).
 * KİMLİK : Hasta sütununda kısa ad (Bicim.kisaKimlik; kimliği bilinmeyen hastada "KB-0001 · kimliği
 *          bilinmiyor"); yaklaşık yaş, cinsiyet ve ayırt edici not hücrenin ipucundadır (Bicim.kimlikOzeti).
 * İLİŞKİ : BeklemeDenetleyici (nesnesini oluşturur, sütunları sutunuBagla ile bağlar, listeleriAl'ı
 *          her yenilemede çağırır), AcilServisYonetimi (listeler), TakipMetinleri ve Bicim (metinler),
 *          EkranDenetleyici.isaretOlustur (uyarı işaretleri).
 * NEDEN  : Tablo kodu ekranın asıl işlerinden (görünümler, kapanışlar, geri alma) ayrı dursun ve
 *          BeklemeDenetleyici bir öğrencinin özetleyebileceği uzunlukta kalsın diye ayrı sınıftadır.
 */
final class BeklemeTablosu {

    // Sütun numaraları; HucreDegeri nesnesi hangi sütunun metnini vereceğini bununla bilir.
    static final int SUTUN_SIRA = 0;
    static final int SUTUN_PROTOKOL = 1;
    static final int SUTUN_HASTA = 2;
    static final int SUTUN_SIKAYET = 3;
    static final int SUTUN_TRIYAJ = 4;
    static final int SUTUN_DURUM = 5;
    static final int SUTUN_BEKLEME = 6;
    static final int SUTUN_DOKTOR = 7;
    static final int SUTUN_YATAK = 8;
    /** Uyarı sütunu: metni yoktur, hücre işaret çizer. */
    static final int SUTUN_UYARI = 9;

    /** Değeri bilinmeyen ya da olmayan alanlarda gösterilen işaret. */
    private static final String YOK = "—";

    // Son yenilemede çekirdekten alınan listeler; sıra ve uyarı sütunu bunlara bakar.
    private ArrayList<Basvuru> muayeneSirasi = new ArrayList<Basvuru>();
    private ArrayList<Basvuru> triyajSirasi = new ArrayList<Basvuru>();
    private ArrayList<Basvuru> hedefiAsanlar = new ArrayList<Basvuru>();
    private ArrayList<Basvuru> uzunBekleyenler = new ArrayList<Basvuru>();
    private int acikSayisi = 0;
    private int uzunBeklemeEsigi = 0;

    /**
     * Dört görünümün listesini, açık başvuru sayısını ve uzun bekleme eşiğini çekirdekten alır.
     *
     * @param yonetim yönetim nesnesi
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    void listeleriAl(AcilServisYonetimi yonetim) throws YetkisizIslemHatasi {
        muayeneSirasi = yonetim.muayeneSirasi();
        triyajSirasi = yonetim.triyajSirasi();
        hedefiAsanlar = yonetim.hedefiAsanBekleyenler();
        uzunBekleyenler = yonetim.uzunBekleyenler();
        acikSayisi = yonetim.listele().size();
        uzunBeklemeEsigi = yonetim.getUzunBeklemeEsigiDakika();
    }

    /** @return muayene sırası (önce düzey, sonra geliş) */
    ArrayList<Basvuru> getMuayeneSirasi() {
        return muayeneSirasi;
    }

    /** @return triyaj sırası (geliş sırasıyla) */
    ArrayList<Basvuru> getTriyajSirasi() {
        return triyajSirasi;
    }

    /** @return Tebliğ Ek-4 süre hedefi aşılmış bekleyenler */
    ArrayList<Basvuru> getHedefiAsanlar() {
        return hedefiAsanlar;
    }

    /** @return yerel ayardaki eşikten uzun bekleyenler */
    ArrayList<Basvuru> getUzunBekleyenler() {
        return uzunBekleyenler;
    }

    /** @return açık başvuru sayısı */
    int getAcikSayisi() {
        return acikSayisi;
    }

    /**
     * Sütuna hücre metnini veren nesneyi bağlar; triyaj ve uyarı sütunlarına etiket çizen, hasta ve
     * şikâyet sütunlarına ipuçlu hücre üreten HucreUretici de verilir.
     *
     * @param sutun   tablonun sütunu
     * @param sutunNo SUTUN_ ile başlayan sabitlerden biri
     */
    void sutunuBagla(TableColumn<Basvuru, String> sutun, int sutunNo) {
        sutun.setCellValueFactory(new HucreDegeri(sutunNo));
        if (sutunNo == SUTUN_TRIYAJ || sutunNo == SUTUN_UYARI || sutunNo == SUTUN_HASTA
                || sutunNo == SUTUN_SIKAYET) {
            // Hücreyi çizen nesneyi HucreUretici verir: tablo yeni bir hücreye ihtiyaç duydukça call çağrılır.
            sutun.setCellFactory(new HucreUretici(sutunNo));
        }
    }

    /**
     * Bir başvurunun verilen sütundaki metnini hazırlar.
     *
     * @param basvuru satırdaki başvuru
     * @param sutun   SUTUN_ ile başlayan sabitlerden biri
     * @return hücrede yazacak metin
     */
    private String hucreMetni(Basvuru basvuru, int sutun) {
        switch (sutun) {
            case SUTUN_SIRA:
                return siraMetni(basvuru);
            case SUTUN_PROTOKOL:
                return String.valueOf(basvuru.getProtokolNo());
            case SUTUN_HASTA:
                return Bicim.kisaKimlik(basvuru.getHasta());
            case SUTUN_SIKAYET:
                return basvuru.getSikayet();
            case SUTUN_TRIYAJ:
                // Düzeyin adı her ekranda aynıdır: Bicim.kisaDuzeyAdi ("Kırmızı 2").
                return Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu());
            case SUTUN_DURUM:
                return Durum.adiniVer(basvuru.getDurum());
            case SUTUN_BEKLEME:
                return Bicim.dakikaMetni(basvuru.beklemeDakikasi());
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

    /**
     * @param basvuru satırdaki başvuru
     * @return muayene bekleyende muayene sırasındaki, triyaj bekleyende triyaj sırasındaki yeri
     *         (1'den başlar); başka durumda "—"
     */
    private String siraMetni(Basvuru basvuru) {
        int yer = -1;
        if (basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR) {
            yer = muayeneSirasi.indexOf(basvuru);
        }
        else if (basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR) {
            yer = triyajSirasi.indexOf(basvuru);
        }
        if (yer < 0) {
            return YOK;
        }
        return String.valueOf(yer + 1);
    }

    // ================================================================== iç sınıflar

    /*
     * İÇ SINIF: Tablonun bir sütunu için hücre değerini verir. TableView her satır için call
     * metodunu çağırır ve o satırdaki Basvuru nesnesini verir. Hangi sütunun metninin isteneceği
     * yapıcıda verilen sütun numarasıyla belirlenir. Slayttaki iç sınıf gibi (Slide05 s.18-22)
     * static değildir: hucreMetni, dış nesnenin listelerine (sıra) bakar.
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
     * İÇ SINIF: Bir sütunun hücrelerini üretir. TableView yeni bir hücreye ihtiyaç duydukça call
     * metodunu çağırır; hangi hücre sınıfının verileceği yapıcıda verilen sütun numarasıyla
     * belirlenir. Dört sütun için dört ayrı anonim sınıf yazmak yerine tek adlı iç sınıf.
     * SLAYT DIŞI: Callback arayüzü; TableView'in hücre nesnesini isteme biçimi.
     */
    private class HucreUretici implements Callback<TableColumn<Basvuru, String>, TableCell<Basvuru, String>> {

        /** Hücresi üretilecek sütun (SUTUN_TRIYAJ, SUTUN_UYARI, SUTUN_HASTA ya da SUTUN_SIKAYET). */
        private int sutun;

        /**
         * @param sutun hücresi üretilecek sütunun numarası
         */
        HucreUretici(int sutun) {
            this.sutun = sutun;
        }

        /**
         * @param tabloSutunu hücrenin ait olduğu sütun
         * @return sütuna uygun yeni hücre
         */
        @Override
        public TableCell<Basvuru, String> call(TableColumn<Basvuru, String> tabloSutunu) {
            if (sutun == SUTUN_TRIYAJ) {
                return new TriyajHucresi();
            }
            if (sutun == SUTUN_UYARI) {
                return new UyariHucresi();
            }
            return new MetinHucresi(sutun == SUTUN_HASTA);
        }
    }

    /*
     * İÇ SINIF: Hasta ve şikâyet sütunlarının hücresi. Metni yazar; dar sütuna sığmayan metnin
     * tamamı fareyle üstüne gelince ipucunda görünür. Hasta sütununun ipucu Bicim.kimlikOzeti'dir:
     * kimliği bilinmeyen hastada geçici numara, yaklaşık yaş, cinsiyet ve ayırt edici not.
     */
    private class MetinHucresi extends TableCell<Basvuru, String> {

        /** true ise ipucu hastanın kimlik özetidir; false ise hücrenin kendi metni. */
        private boolean hastaSutunu;

        /**
         * @param hastaSutunu hücre hasta sütunundaysa true
         */
        MetinHucresi(boolean hastaSutunu) {
            this.hastaSutunu = hastaSutunu;
        }

        /**
         * @param metin hücrenin metni (HucreDegeri'nden gelir)
         * @param bos   hücre boş bir satıra aitse true
         */
        @Override
        protected void updateItem(String metin, boolean bos) {
            super.updateItem(metin, bos);
            if (bos || metin == null || getTableRow() == null || getTableRow().getItem() == null) {
                setText(null);
                setTooltip(null);
                return;
            }
            setText(metin);
            String ipucu = metin;
            if (hastaSutunu) {
                ipucu = Bicim.kimlikOzeti(getTableRow().getItem().getHasta());
            }
            setTooltip(new Tooltip(ipucu));
        }
    }

    /*
     * İÇ SINIF: Triyaj sütununun hücresi. Düzeyin adını, rengini taşıyan bir etiket içinde
     * gösterir; renk hiçbir zaman yazısız kullanılmaz.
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

    /*
     * İÇ SINIF: Uyarı sütununun hücresi. Süre hedefi aşılmış bekleyende "SÜRE HEDEFİ AŞILDI"
     * işareti ve aşım ("+31 dk"), eşikten uzun bekleyende "UZUN BEKLEME" işareti gösterir.
     * İşaretler triyaj rengi taşımaz (çerçeveli, açık sözcüklü); fareyle üstüne gelince açıklama.
     */
    private class UyariHucresi extends TableCell<Basvuru, String> {

        /**
         * @param metin kullanılmaz (sütunun metni yoktur)
         * @param bos   hücre boş bir satıra aitse true
         */
        @Override
        protected void updateItem(String metin, boolean bos) {
            super.updateItem(metin, bos);
            setText(null);
            setGraphic(null);
            if (bos || getTableRow() == null || getTableRow().getItem() == null) {
                return;
            }
            Basvuru basvuru = getTableRow().getItem();
            Date simdi = new Date();
            // contains, Basvuru.equals ile arar (aynı protokol numarası).
            if (hedefiAsanlar.contains(basvuru)) {
                Label isaret = EkranDenetleyici.isaretOlustur("SÜRE HEDEFİ AŞILDI",
                        TakipMetinleri.hedefAsimMetni(basvuru, simdi));
                Label asim = new Label(TakipMetinleri.asimArtiMetni(TakipMetinleri.hedefAsimDakikasi(basvuru, simdi)));
                asim.getStyleClass().add("uyari-asim");
                HBox kutu = new HBox(8, isaret, asim);
                kutu.setAlignment(Pos.CENTER_LEFT);
                setGraphic(kutu);
            }
            else if (uzunBekleyenler.contains(basvuru)) {
                setGraphic(EkranDenetleyici.isaretOlustur("UZUN BEKLEME",
                        TakipMetinleri.uzunBeklemeEsigiMetni(uzunBeklemeEsigi)));
            }
        }
    }
}
