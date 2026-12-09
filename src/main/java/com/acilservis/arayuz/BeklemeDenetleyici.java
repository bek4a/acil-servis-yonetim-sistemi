package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Islem;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : BeklemeDenetleyici.java
 * GÖREVİ : "Bekleme listesi" ekranının denetleyicisidir. Beş görünümü vardır:
 *            Muayene sırası       AcilServisYonetimi.muayeneSirasi()  (önce düzey, sonra geliş)
 *            Süre hedefi aşıldı   hedefiAsanBekleyenler()             (Ek-4 hedefi aşılan bekleyenler)
 *            Uzun bekleyenler     uzunBekleyenler()                   (yerel ayardaki eşikten uzun)
 *            Triyaj sırası        triyajSirasi()                      (geliş sırasıyla)
 *            Tüm açık başvurular  listele(), listele(durum), renkleListele(renk) (süzgeçlerle)
 *          Süre hedefi aşılan satırda "SÜRE HEDEFİ AŞILDI" işareti ve aşım, eşiği geçen satırda
 *          "UZUN BEKLEME" işareti görünür. Seçilen başvurunun hasta kartı altta açılır; oradan
 *          "Muayene olmadan ayrıldı" ve "Hatalı kayıt" kapanışları onaydan sonra yapılır, son
 *          kapanış geri alınabilir. Süreler her 30 saniyede kendiliğinden yenilenir.
 * KAVRAM : Aşırı yüklenmiş metotlar -> listele() ve listele(durum)       Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Tek dinleyiciyle olay kaynağını saptama -> beş görünüm düğmesi aynı metoda bağlıdır;
 *          hangisine basıldığı olay.getSource() ile anlaşılır          Slide05 s.25
 * KAVRAM : İç sınıf -> HucreDegeri, HucreUretici ve üç hücre sınıfı yalnızca bu ekranda
 *          kullanılır                                                    Slide05 s.18-22
 * KAVRAM : Anonim iç sınıf dinleyici -> tabloda seçim, Enter tuşu, zamanlayıcı  Slide05 s.23-24, s.33-36
 * KAVRAM : Override -> hücre sınıfları üst sınıfın updateItem metodunu yeniden yazar  Slide02 s.21-23
 * KAVRAM : switch-case -> hücre metni sütun numarasına, liste görünüme göre seçilir  NYP-hafta1 s.15-16
 * KAVRAM : Çoklu catch -> özel istisnalar önce                           Slide03 s.18-19, NYP_4 s.4
 * SLAYT DIŞI: TableView, TableColumn, TableCell, Callback, SimpleStringProperty, ObservableValue,
 *          ChangeListener. TableView her hücre için "bu satırın bu sütununda ne yazsın" diye bir
 *          Callback nesnesine sorar; cevap ObservableValue türünde olmalıdır, SimpleStringProperty
 *          bir String'i bu türe sarar. ToggleButton, ComboBox ve fx:include (nedeni bekleme.fxml'de),
 *          KeyEvent (Enter tuşu), Tooltip ve Pos (hücre içi ipucu ve hizalama), initialize() (nedeni
 *          EkranDenetleyici'de).
 * KİMLİK : Tabloda hastanın kısa adı yazar (TakipMetinleri.tabloAdi; kimliği bilinmeyen hastada
 *          "KB-0001 · kimliği bilinmiyor"); sütun dar olduğu için yaklaşık yaş, cinsiyet ve ayırt
 *          edici not hücrenin ipucunda (Bicim.kimlikOzeti) ve altta açılan hasta kartında yazar.
 * İLİŞKİ : bekleme.fxml (görünüm), BasvuruKartiDenetleyici (kart), AcilServisYonetimi (listeler,
 *          muayeneOlmadanAyrildi, hataliKayitKapat, geriAl), OtomatikYenileme (zamanlayıcı),
 *          TakipMetinleri ve Bicim (metinler), OzetDenetleyici (gorunumSec ile buraya yönlendirir).
 * NEDEN  : Görünüm listeleri çekirdekten olduğu gibi alınır; ekran sırayı kendisi kurmaz. Böylece
 *          Muayene ekranındaki "Sıradaki hastayı çağır" ile buradaki 1. sıra her zaman aynı hastadır.
 * NEDEN  : Renk ve durum birlikte seçilince renge göre süzme ekranda yapılır: çekirdekte ikisini
 *          birlikte süzen metot yok, renkleListele yalnızca açık başvurulara bakar.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=bekleme -Dekran.durum=...):
 *   (boş)   muayene sırası, ilk satır seçili (süre hedefi aşılmış Kırmızı 2 hasta)
 *   kart    aynısı, sayfa aşağı kaydırılmış (hasta kartı ve kapanış düğmeleri görünür)
 *   hedef   süre hedefi aşılanlar          uzun      uzun bekleyenler (liste boşsa eşik 60 dk yapılır)
 *   triyaj  triyaj sırası                  tum       bütün açık başvurular, kimliği bilinmeyen hasta seçili
 *   ayrildi-penceresi, hatali-kayit-penceresi   kapanış pencereleri açık
 *   gecmis  geçmişi olan hastanın geçmiş penceresi açık
 */
public class BeklemeDenetleyici extends EkranDenetleyici {

    // Görünümler; düğmelerin FXML'deki sırasıyla aynı. OzetDenetleyici de kullanır.
    public static final int GORUNUM_MUAYENE = 0;
    public static final int GORUNUM_HEDEF = 1;
    public static final int GORUNUM_UZUN = 2;
    public static final int GORUNUM_TRIYAJ = 3;
    public static final int GORUNUM_TUM = 4;

    // Sütun numaraları; HucreDegeri nesnesi hangi sütunun metnini vereceğini bununla bilir.
    private static final int SUTUN_SIRA = 0;
    private static final int SUTUN_PROTOKOL = 1;
    private static final int SUTUN_HASTA = 2;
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

    /** Ekran görüntüsünün "uzun" durumunda kullanılan uzun bekleme eşiği, dakika. */
    private static final int ORNEK_ESIK_DAKIKA = 60;

    @FXML
    private Label sonYenileme;

    @FXML
    private HBox hedefBandi;

    @FXML
    private Label hedefBantMetni;

    @FXML
    private Label hedefBantNotu;

    @FXML
    private ToggleButton muayeneDugmesi;

    @FXML
    private ToggleButton hedefDugmesi;

    @FXML
    private ToggleButton uzunDugmesi;

    @FXML
    private ToggleButton triyajDugmesi;

    @FXML
    private ToggleButton tumDugmesi;

    @FXML
    private Label gorunumAciklamasi;

    @FXML
    private HBox suzgecler;

    @FXML
    private ComboBox<String> renkSecimi;

    @FXML
    private ComboBox<String> durumSecimi;

    @FXML
    private TableView<Basvuru> basvuruTablosu;

    @FXML
    private TableColumn<Basvuru, String> siraSutunu;

    @FXML
    private TableColumn<Basvuru, String> protokolSutunu;

    @FXML
    private TableColumn<Basvuru, String> hastaSutunu;

    @FXML
    private TableColumn<Basvuru, String> sikayetSutunu;

    @FXML
    private TableColumn<Basvuru, String> triyajSutunu;

    @FXML
    private TableColumn<Basvuru, String> durumSutunu;

    @FXML
    private TableColumn<Basvuru, String> beklemeSutunu;

    @FXML
    private TableColumn<Basvuru, String> uyariSutunu;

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

    // fx:include ile yüklenen hasta kartının denetleyicisi; adı "fx:id + Controller".
    @FXML
    private BasvuruKartiDenetleyici basvuruKartiController;

    @FXML
    private Button ayrildiDugmesi;

    @FXML
    private Button hataliKayitDugmesi;

    @FXML
    private Label kapanisIpucu;

    @FXML
    private Button geriAlDugmesi;

    /** Seçili görünüm (GORUNUM_ sabitlerinden biri). */
    private int gorunum = GORUNUM_MUAYENE;

    // Son yenilemede çekirdekten alınan listeler; düğme sayıları, sıra ve uyarı sütunu bunlara bakar.
    private ArrayList<Basvuru> muayeneSirasi = new ArrayList<Basvuru>();
    private ArrayList<Basvuru> triyajSirasi = new ArrayList<Basvuru>();
    private ArrayList<Basvuru> hedefiAsanlar = new ArrayList<Basvuru>();
    private ArrayList<Basvuru> uzunBekleyenler = new ArrayList<Basvuru>();
    private int acikSayisi = 0;

    /** Bu ekranda en son kapatılan başvuru ("Son kapanışı geri al" için); yoksa null. */
    private Basvuru sonKapanan;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) süzgeç seçenekleri doldurulur, sutunlariHazirla her sütuna hücre nesnesini verir,
     *   2) tabloda seçim değişince ve Enter'a basılınca çalışacak dinleyiciler eklenir,
     *   3) rolün yapamadığı kapanış düğmesi gizlenir, zamanlayıcı başlar,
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
        tabloDinleyicileriniEkle();

        Personel aktif = getYonetim().getAktifPersonel();
        gosterGizle(ayrildiDugmesi, aktif != null && aktif.yapabilirMi(Islem.AYRILMA_KAYDI));
        gosterGizle(hataliKayitDugmesi, aktif != null && aktif.yapabilirMi(Islem.HATALI_KAYIT));

        // Zamanlayıcı (OtomatikYenileme): her 30 saniyede tablo, süreler ve kart yeniden hesaplanır.
        OtomatikYenileme.baslat(sonYenileme, new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: zamanlayıcı her çalıştığında tabloyuDoldur listeleri çekirdekten yeniden
             * alır; seçili başvuru seçili kalır, kartındaki süreler güncellenir.
             *
             * @param olay zamanlayıcının olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                tabloyuDoldur();
            }
        });
        tabloyuDoldur();
    }

    /**
     * Görünümü değiştirir (Özet ekranının kartlarından da çağrılır).
     *
     * @param yeniGorunum GORUNUM_ sabitlerinden biri
     */
    public void gorunumSec(int yeniGorunum) {
        gorunum = yeniGorunum;
        ToggleButton[] dugmeler = {muayeneDugmesi, hedefDugmesi, uzunDugmesi, triyajDugmesi, tumDugmesi};
        dugmeler[yeniGorunum].setSelected(true);
        basvuruTablosu.getSelectionModel().clearSelection();
        tabloyuDoldur();
    }

    /**
     * AKIŞ: görünüm düğmelerinden birine basılınca
     *   1) olay.getSource() hangi düğmeye basıldığını verir (Slide05 s.25); seçili düğmeye
     *      yeniden basılıp seçim kalktıysa düğme yeniden seçilir (bir görünüm hep seçilidir),
     *   2) gorunumSec o görünümün listesini çekirdekten alıp tabloya koyar.
     * FXML'de beş düğmenin onAction="#onGorunumClick" özelliği bu metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği düğme olayı
     */
    @FXML
    protected void onGorunumClick(ActionEvent olay) {
        ToggleButton[] dugmeler = {muayeneDugmesi, hedefDugmesi, uzunDugmesi, triyajDugmesi, tumDugmesi};
        for (int i = 0; i < dugmeler.length; i++) {
            // "==": aynı düğme NESNESİ mi (Slide02 s.41-42).
            if (olay.getSource() == dugmeler[i]) {
                mesajTemizle();
                gorunumSec(i);
            }
        }
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca tabloyuDoldur listeleri yeniden ister; süreler yeniden
     * hesaplanır, seçili başvuru listede kaldıysa seçili kalır.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        mesajTemizle();
        tabloyuDoldur();
    }

    /**
     * AKIŞ: renk ya da durum süzgecinde seçim değişince tabloyuDoldur uygun liste metodunu seçer
     * (listele, listele(durum) ya da renkleListele). Süzgeçler yalnızca "Tüm açık" görünümündedir.
     * FXML'de iki ComboBox'ın onAction="#onSuzgecClick" özelliği bu metoda bağlıdır.
     */
    @FXML
    protected void onSuzgecClick() {
        tabloyuDoldur();
    }

    /**
     * AKIŞ: "Muayene olmadan ayrıldı" düğmesine basılınca
     *   1) gerekceIste onay penceresini açar: ne olacağı yazar, not isteğe bağlıdır; "Vazgeç" ya
     *      da Esc hiçbir şey yapmaz (bu pencere işlemin onayıdır),
     *   2) kapanisiUygula AcilServisYonetimi.muayeneOlmadanAyrildi'yi çağırır; çekirdek rolü
     *      (kayıt görevlisi, hemşire, doktor) ve başvurunun beklemede olduğunu denetler, kapatır,
     *      dosyalara yazar,
     *   3) başvuru listeden çıkar, sonuç mavi yazılır, "Son kapanışı geri al" görünür.
     * FXML'deki onAction="#onAyrildiClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onAyrildiClick() {
        Basvuru basvuru = basvuruKartiController.getBasvuru();
        if (basvuru == null) {
            hataGoster("Önce tablodan bir başvuru seçin.");
            return;
        }
        String not = gerekceIste("Muayene olmadan ayrıldı olarak kapatılsın mı?",
                "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + TakipMetinleri.tabloAdi(basvuru.getHasta())
                        + ". Başvuru \"Muayene olmadan ayrıldı\" olarak kapanır ve bekleme listesinden çıkar. "
                        + "Hasta geri dönerse bu ekrandaki \"Son kapanışı geri al\" ile yeniden açılır.",
                "Not", 0, "Ayrıldı olarak kapat");
        if (not != null) {
            kapanisiUygula(basvuru, true, not);
        }
    }

    /**
     * AKIŞ: "Hatalı kayıt olarak kapat" düğmesine basılınca
     *   1) gerekceIste onay penceresini açar: neden zorunludur (en az GEREKCE_EN_AZ_UZUNLUK
     *      karakter); "Vazgeç" ya da Esc hiçbir şey yapmaz,
     *   2) kapanisiUygula AcilServisYonetimi.hataliKayitKapat'ı çağırır; çekirdek rolü (kayıt
     *      görevlisi ya da yönetici) denetler, başvuruyu SİLMEDEN kapatır, yataktaysa yatağı boşaltır,
     *   3) başvuru listeden çıkar, sonuç mavi yazılır, "Son kapanışı geri al" görünür.
     * FXML'deki onAction="#onHataliKayitClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onHataliKayitClick() {
        Basvuru basvuru = basvuruKartiController.getBasvuru();
        if (basvuru == null) {
            hataGoster("Önce tablodan bir başvuru seçin.");
            return;
        }
        String neden = gerekceIste("Hatalı kayıt olarak kapatılsın mı?",
                "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + TakipMetinleri.tabloAdi(basvuru.getHasta())
                        + ". Başvuru silinmez; nedeniyle birlikte \"Hatalı kayıt\" olarak kapanır ve gelen hasta "
                        + "sayılarına girmez. Hasta yataktaysa yatak boşalır.",
                "Neden", AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK, "Hatalı kayıt olarak kapat");
        if (neden != null) {
            kapanisiUygula(basvuru, false, neden);
        }
    }

    /**
     * AKIŞ: "Son kapanışı geri al" düğmesine basılınca
     *   1) AcilServisYonetimi.geriAl(protokolNo) çağrılır; çekirdek kapanıştan önce aldığı
     *      kopyayı (Basvuru.clone) geri yükler, kapanışı yapan rolün yetkisini arar, hasta
     *      yataktaysa eski yatağına koyar,
     *   2) başvuru yeniden listede görünür ve seçilir; düğme gizlenir.
     * FXML'deki onAction="#onGeriAlClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGeriAlClick() {
        if (sonKapanan == null) {
            return;
        }
        Basvuru basvuru = sonKapanan;
        try {
            getYonetim().geriAl(basvuru.getProtokolNo());
            sonKapanan = null;
            gosterGizle(geriAlDugmesi, false);
            gorunumSec(GORUNUM_TUM);
            basvuruTablosu.getSelectionModel().select(basvuru);
            basariGoster("Kapanış geri alındı: protokol " + basvuru.getProtokolNo() + " yeniden \""
                    + Durum.adiniVer(basvuru.getDurum()) + "\".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Geri alma kayıtları program kapanınca silinir.");
        }
        catch (YatakDoluHatasi ex) {
            hataGoster(ex.getMessage() + ". Hastanın eski yatağına bu arada başka hasta yatırılmış.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ". Bu başvurudaki son değişikliği yalnızca onu yapan rol geri alabilir.");
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /** Veri değişince (ana pencerenin dinleyicisi) ya da F5'te liste yeniden doldurulur. */
    @Override
    public void yenile() {
        tabloyuDoldur();
    }

    /** Esc: görünüm "Muayene sırası"na, süzgeçler başa döner, mesaj silinir. */
    @Override
    public void escTusunaBasildi() {
        renkSecimi.setValue(RENKLER[0]);
        durumSecimi.setValue(TUM_ACIKLAR);
        mesajTemizle();
        gorunumSec(GORUNUM_MUAYENE);
    }

    /**
     * @return F1 yardım penceresinde görünen metin
     */
    @Override
    public String yardimMetni() {
        return "Bekleme listesi kimin ne kadar zamandır beklediğini gösterir. \"Muayene sırası\" doktorun "
                + "çağıracağı sıradır: önce triyaj düzeyi, sonra geliş zamanı; 1. sıradaki hasta Muayene "
                + "ekranındaki \"Sıradaki hastayı çağır\" ile çağrılan hastadır. \"Triyaj sırası\" triyaj bekleyenleri "
                + "geliş sırasıyla verir.\n\n"
                + "SÜRE HEDEFİ AŞILDI işareti Tebliğ Ek-4'teki hedefi (Kırmızı 1 hiç bekletilmeden, Kırmızı 2 "
                + "10 dakika içinde) aşan bekleyenlerdedir; süre gelişten ölçülür (proje yorumu). Sarı ve Yeşil "
                + "için Ek-4 süre vermez. UZUN BEKLEME işareti yerel ayardaki eşiği (yönetici Yönetim > Ayarlar'da "
                + "değiştirir; proje varsayımı) geçen bekleyenlerdedir.\n\n"
                + "Bir satırı seçince hasta kartı altta açılır; Enter hastanın geçmişini açar. Hasta muayene "
                + "olmadan gittiyse \"Muayene olmadan ayrıldı\", yanlışlıkla açılmış başvuru için \"Hatalı kayıt "
                + "olarak kapat\" kullanılır; ikisi de onay ister ve \"Son kapanışı geri al\" ile geri alınır.\n\n"
                + "Liste her 30 saniyede kendiliğinden yenilenir. Esc görünümü Muayene sırasına döndürür.";
    }

    /** Rapor görüntüsü için: muayene sırasının ilk satırı seçilir. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        gorunumSec(GORUNUM_MUAYENE);
        ilkSatiriSec();
    }

    /**
     * Ekran görüntüsü kipinde istenen durumu hazırlar (adlar dosya başında).
     *
     * @param durum istenen durumun adı; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("uzun")) {
            uzunOrnegiHazirla();
        }
        if (durum.equals("hedef") || durum.equals("uzun") || durum.equals("triyaj")) {
            int[] karsilik = {GORUNUM_HEDEF, GORUNUM_UZUN, GORUNUM_TRIYAJ};
            String[] adlar = {"hedef", "uzun", "triyaj"};
            for (int i = 0; i < adlar.length; i++) {
                if (adlar[i].equals(durum)) {
                    gorunumSec(karsilik[i]);
                }
            }
            ilkSatiriSec();
        }
        else if (durum.equals("tum")) {
            gorunumSec(GORUNUM_TUM);
            kimligiBilinmeyeniSec();
        }
        else if (durum.equals("kart")) {
            ekranGoruntusuIcinHazirla();
            enAltaKaydir();
        }
        else if (durum.equals("ayrildi-penceresi") || durum.equals("hatali-kayit-penceresi")) {
            ekranGoruntusuIcinHazirla();
            enAltaKaydir();
            if (durum.equals("ayrildi-penceresi")) {
                onAyrildiClick();
            }
            else {
                onHataliKayitClick();
            }
        }
        else if (durum.equals("gecmis")) {
            gorunumSec(GORUNUM_TUM);
            gecmisiOlaniSec();
            basvuruKartiController.gecmisiAc();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== liste ve tablo

    /**
     * Her sütuna hücre metnini veren bir HucreDegeri nesnesi verir; triyaj ve uyarı sütunlarına
     * etiket çizen, hasta ve şikâyet sütunlarına ipuçlu hücre üreten HucreUretici verilir.
     */
    private void sutunlariHazirla() {
        siraSutunu.setCellValueFactory(new HucreDegeri(SUTUN_SIRA));
        protokolSutunu.setCellValueFactory(new HucreDegeri(SUTUN_PROTOKOL));
        hastaSutunu.setCellValueFactory(new HucreDegeri(SUTUN_HASTA));
        sikayetSutunu.setCellValueFactory(new HucreDegeri(SUTUN_SIKAYET));
        triyajSutunu.setCellValueFactory(new HucreDegeri(SUTUN_TRIYAJ));
        durumSutunu.setCellValueFactory(new HucreDegeri(SUTUN_DURUM));
        beklemeSutunu.setCellValueFactory(new HucreDegeri(SUTUN_BEKLEME));
        doktorSutunu.setCellValueFactory(new HucreDegeri(SUTUN_DOKTOR));
        yatakSutunu.setCellValueFactory(new HucreDegeri(SUTUN_YATAK));
        // Uyarı sütununun metni yoktur; hücre kendi satırındaki başvuruya bakıp işaret çizer.
        uyariSutunu.setCellValueFactory(new HucreDegeri(-1));

        // Hücreyi çizen nesneyi HucreUretici verir: tablo yeni bir hücreye ihtiyaç duydukça call çağrılır.
        triyajSutunu.setCellFactory(new HucreUretici(SUTUN_TRIYAJ));
        uyariSutunu.setCellFactory(new HucreUretici(-1));
        hastaSutunu.setCellFactory(new HucreUretici(SUTUN_HASTA));
        sikayetSutunu.setCellFactory(new HucreUretici(SUTUN_SIKAYET));
    }

    /**
     * Tabloya iki dinleyici ekler: seçim değişince kart açılır; Enter'a basılınca seçili hastanın
     * geçmişi açılır (yalnızca okuyan, güvenli bir işlem).
     */
    private void tabloDinleyicileriniEkle() {
        // Anonim iç sınıf dinleyici. Seçim fareyle de ok tuşlarıyla da değişebilir; ikisini birden
        // yakalamak için seçili sıranın değişmesi dinlenir.
        basvuruTablosu.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: tabloda seçim değişince ayrintiyiGoster seçilen başvuruyu hasta kartına yazar
             * (seçim kalktıysa kart gizlenir).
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
        // Anonim iç sınıf dinleyici; KeyListener'ın keyPressed'inin karşılığı (Slide05 s.33-36).
        basvuruTablosu.setOnKeyPressed(new EventHandler<KeyEvent>() {
            /**
             * AKIŞ: tablodayken Enter'a basılınca seçili başvurunun hasta geçmişi penceresi açılır
             * (BasvuruKartiDenetleyici.gecmisiAc); öbür tuşlar tabloya kalır.
             *
             * @param olay klavye olayı
             */
            @Override
            public void handle(KeyEvent olay) {
                if (olay.getCode() == KeyCode.ENTER && basvuruKartiController.getBasvuru() != null) {
                    olay.consume();
                    basvuruKartiController.gecmisiAc();
                }
            }
        });
    }

    /**
     * Listeleri çekirdekten alıp seçili görünümü tabloya koyar.
     * AKIŞ:
     *   1) listeleriAl dört listeyi ve açık başvuru sayısını çekirdekten alır,
     *   2) görünümün listesi tabloya konur; sütunlar, düğme sayıları, bant ve açıklama yazılır,
     *   3) önce seçili olan başvuru yeni listede varsa yeniden seçilir, kartı yenilenir.
     */
    private void tabloyuDoldur() {
        Basvuru oncekiSecim = basvuruTablosu.getSelectionModel().getSelectedItem();
        ArrayList<Basvuru> liste;
        try {
            listeleriAl();
            liste = gorunumListesi();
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
        sutunlariGoster();
        dugmeMetinleriniYaz();
        hedefBandiniYaz();
        gorunumAciklamasiniYaz();
        sonYenileme.setText(Bicim.saatMetni(new Date()));

        // Basvuru.equals protokol numarasını karşılaştırır; indexOf bu yüzden aynı başvuruyu bulur.
        int yeniSira = -1;
        if (oncekiSecim != null) {
            yeniSira = liste.indexOf(oncekiSecim);
        }
        if (yeniSira >= 0) {
            basvuruTablosu.getSelectionModel().select(yeniSira);
        }
        else {
            basvuruTablosu.getSelectionModel().clearSelection();
        }
        // Seçim aynı sırada kaldıysa dinleyici çalışmaz; kartın süreleri yine de yenilensin.
        ayrintiyiGoster(yeniSira);
    }

    /**
     * Dört görünümün listesini ve açık başvuru sayısını çekirdekten alır (düğmelerdeki sayılar,
     * sıra ve uyarı sütunu bunlara bakar).
     *
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    private void listeleriAl() throws YetkisizIslemHatasi {
        AcilServisYonetimi yonetim = getYonetim();
        muayeneSirasi = yonetim.muayeneSirasi();
        triyajSirasi = yonetim.triyajSirasi();
        hedefiAsanlar = yonetim.hedefiAsanBekleyenler();
        uzunBekleyenler = yonetim.uzunBekleyenler();
        acikSayisi = yonetim.listele().size();
    }

    /**
     * @return seçili görünümün listesi
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  renk adı çekirdeğin tanımadığı bir adsa
     */
    private ArrayList<Basvuru> gorunumListesi() throws YetkisizIslemHatasi, GecersizVeriHatasi {
        switch (gorunum) {
            case GORUNUM_HEDEF:
                return hedefiAsanlar;
            case GORUNUM_UZUN:
                return uzunBekleyenler;
            case GORUNUM_TRIYAJ:
                return triyajSirasi;
            case GORUNUM_TUM:
                return suzulmusListe();
            default:
                return muayeneSirasi;
        }
    }

    /**
     * "Tüm açık başvurular" görünümünde süzgeçlere uyan başvuruları çekirdekten alır.
     * AKIŞ:
     *   1) süzgeç yoksa listele(): bütün açık başvurular,
     *   2) yalnızca renk seçiliyse renkleListele(renk),
     *   3) durum seçiliyse listele(durum); renk de seçiliyse o renkte olmayanlar atlanır.
     *
     * @return süzgeçlere uyan başvurular, bekleme sırasıyla
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  renk adı çekirdeğin tanımadığı bir adsa
     */
    private ArrayList<Basvuru> suzulmusListe() throws YetkisizIslemHatasi, GecersizVeriHatasi {
        String renk = renkSecimi.getValue();
        // Durum seçeneklerinin 0. elemanı "Tüm açık başvurular"dır; 1. eleman durum kodu 0'dır.
        int durumKodu = durumSecimi.getSelectionModel().getSelectedIndex() - 1;
        boolean renkVar = renk != null && !renk.equals(RENKLER[0]);
        if (durumKodu < Durum.TRIYAJ_BEKLIYOR) {
            if (renkVar) {
                return getYonetim().renkleListele(renk);
            }
            return getYonetim().listele();
        }
        ArrayList<Basvuru> durumdakiler = getYonetim().listele(durumKodu);
        if (!renkVar) {
            return durumdakiler;
        }
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < durumdakiler.size(); i++) {
            if (Triyaj.renkAdi(durumdakiler.get(i).getTriyajKodu()).equals(renk)) {
                liste.add(durumdakiler.get(i));
            }
        }
        return liste;
    }

    /**
     * Görünüme göre sütunları gösterir: bekleyenlerin görünümlerinde doktor, yatak ve durum her
     * zaman boş olacağı için gizlenir; sıra yalnızca sıralı görünümlerde anlamlıdır; triyaj
     * sırasında herkesin düzeyi "Triyaj bekliyor" olduğu için düzey sütunu gizlenir.
     */
    private void sutunlariGoster() {
        boolean tum = gorunum == GORUNUM_TUM;
        siraSutunu.setVisible(gorunum == GORUNUM_MUAYENE || gorunum == GORUNUM_HEDEF || gorunum == GORUNUM_TRIYAJ);
        triyajSutunu.setVisible(gorunum != GORUNUM_TRIYAJ);
        durumSutunu.setVisible(tum);
        doktorSutunu.setVisible(tum);
        yatakSutunu.setVisible(tum);
        // Süre hedefi ve uzun bekleme yalnızca bekleyenler içindir; "Tüm açık" görünümünde sütunlar
        // 1280 piksele sığsın diye uyarı sütunu gizlenir (bant ve öbür görünümler uyarıyı gösterir).
        uyariSutunu.setVisible(!tum);
        gosterGizle(suzgecler, tum);
    }

    /** Görünüm düğmelerine listelerin eleman sayısını yazar, ör. "Muayene sırası · 8". */
    private void dugmeMetinleriniYaz() {
        muayeneDugmesi.setText("Muayene sırası" + Bicim.AYRAC + muayeneSirasi.size());
        hedefDugmesi.setText("Süre hedefi aşıldı" + Bicim.AYRAC + hedefiAsanlar.size());
        uzunDugmesi.setText("Uzun bekleyenler" + Bicim.AYRAC + uzunBekleyenler.size());
        triyajDugmesi.setText("Triyaj sırası" + Bicim.AYRAC + triyajSirasi.size());
        tumDugmesi.setText("Tüm açık" + Bicim.AYRAC + acikSayisi);
    }

    /**
     * Süre hedefi aşılmış bekleyen varsa üstteki bandı gösterir: kaç hasta, hangi protokoller,
     * ne kadar aşıldı. Sürenin gelişten ölçüldüğü (proje yorumu) burada bir kez yazılır.
     */
    private void hedefBandiniYaz() {
        gosterGizle(hedefBandi, !hedefiAsanlar.isEmpty());
        if (hedefiAsanlar.isEmpty()) {
            return;
        }
        Date simdi = new Date();
        String metin = hedefiAsanlar.size() + " hastanın Tebliğ Ek-4 süre hedefi aşıldı: ";
        for (int i = 0; i < hedefiAsanlar.size(); i++) {
            Basvuru b = hedefiAsanlar.get(i);
            if (i > 0) {
                metin = metin + "; ";
            }
            metin = metin + "protokol " + b.getProtokolNo() + " (" + Bicim.kisaDuzeyAdi(b.getTriyajKodu()) + ", "
                    + TakipMetinleri.asimArtiMetni(TakipMetinleri.hedefAsimDakikasi(b, simdi)) + ")";
        }
        hedefBantMetni.setText(metin + ".");
        hedefBantNotu.setText("Kırmızı 1: " + Triyaj.hedefMetni(Triyaj.KIRMIZI_1) + "; Kırmızı 2: "
                + Triyaj.hedefMetni(Triyaj.KIRMIZI_2) + ". " + TakipMetinleri.GELISTEN_OLCULUR);
    }

    /** Görünümün ne gösterdiğini ve boş tabloda ne yapılacağını yazar. */
    private void gorunumAciklamasiniYaz() {
        String esik = TakipMetinleri.uzunBeklemeEsigiMetni(getYonetim().getUzunBeklemeEsigiDakika());
        switch (gorunum) {
            case GORUNUM_HEDEF:
                gorunumAciklamasi.setText("Muayene bekleyen ve Ek-4 süre hedefi aşılmış hastalar, muayene sırasıyla. "
                        + "Sarı ve Yeşil için Tebliğ süre vermez.");
                bosTablo.setText("Süre hedefi aşılmış bekleyen yok. Kırmızı 1 ve Kırmızı 2 hastalar hedef içinde "
                        + "çağrıldıkça bu liste boş kalır.");
                break;
            case GORUNUM_UZUN:
                gorunumAciklamasi.setText("Henüz muayeneye alınmamış ve gelişinden bu yana eşikten uzun bekleyenler, "
                        + "en uzun bekleyen üstte. " + esik + ".");
                bosTablo.setText("Eşikten uzun bekleyen yok. Eşiği yönetici Yönetim > Ayarlar'da değiştirebilir.");
                break;
            case GORUNUM_TRIYAJ:
                gorunumAciklamasi.setText("Kaydı açılmış, triyajı yapılmamış hastalar, geliş sırasıyla. Düzey almadan "
                        + "muayene sırasına girmezler.");
                bosTablo.setText("Triyaj bekleyen hasta yok. Yeni gelen hasta Hasta kayıt ekranından kaydedilince "
                        + "burada görünür.");
                break;
            case GORUNUM_TUM:
                gorunumAciklamasi.setText("Bütün açık başvurular: triyaj bekleyenler, muayene bekleyenler, muayenedekiler "
                        + "ve gözlemdekiler.");
                bosTablo.setText("Seçilen süzgeçlere uyan başvuru yok. Rengi \"" + RENKLER[0] + "\", durumu \""
                        + TUM_ACIKLAR + "\" yaparak bütün açık başvuruları görebilirsiniz.");
                break;
            default:
                gorunumAciklamasi.setText("Triyajı yapılmış, muayene bekleyen hastalar: önce triyaj düzeyi, sonra "
                        + "geliş zamanı. 1. sıradaki hasta, doktorun çağıracağı hastadır.");
                bosTablo.setText("Muayene bekleyen hasta yok. Triyajı yapılan hastalar burada sıraya girer.");
        }
    }

    // ================================================================== kart ve kapanışlar

    /**
     * Tabloda seçilen başvuruyu hasta kartında gösterir; kapanış düğmelerini ayarlar.
     *
     * @param sira seçilen satırın sırası; seçim yoksa -1
     */
    private void ayrintiyiGoster(int sira) {
        boolean secimVar = sira >= 0 && sira < basvuruTablosu.getItems().size();
        gosterGizle(secimYok, !secimVar);
        gosterGizle(ayrinti, secimVar);
        if (!secimVar) {
            return;
        }
        Basvuru basvuru = basvuruTablosu.getItems().get(sira);
        basvuruKartiController.goster(basvuru);
        // "Ayrıldı" yalnızca muayeneye alınmamış hasta içindir (Basvuru.muayeneOlmadanAyrildi kuralı).
        boolean bekliyor = basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR || basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR;
        ayrildiDugmesi.setDisable(!bekliyor);
        if (bekliyor) {
            kapanisIpucu.setText("");
        }
        else {
            kapanisIpucu.setText("Muayeneye alınmış hastanın çıkış kararı ve tedavi reddi Muayene ekranından verilir.");
        }
    }

    /**
     * Seçilen kapanışı çekirdeğe yaptırır ve sonucu gösterir (iki kapanış düğmesinin ortak adımı).
     *
     * @param basvuru kapatılacak başvuru
     * @param ayrildi true ise "Muayene olmadan ayrıldı", false ise "Hatalı kayıt"
     * @param not     pencerede yazılan not ya da neden
     */
    private void kapanisiUygula(Basvuru basvuru, boolean ayrildi, String not) {
        try {
            if (ayrildi) {
                getYonetim().muayeneOlmadanAyrildi(basvuru.getProtokolNo(), not);
            }
            else {
                getYonetim().hataliKayitKapat(basvuru.getProtokolNo(), not);
            }
            sonKapanan = basvuru;
            gosterGizle(geriAlDugmesi, true);
            tabloyuDoldur();
            basariGoster("Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + TakipMetinleri.tabloAdi(basvuru.getHasta())
                    + ": \"" + Durum.adiniVer(basvuru.getDurum()) + "\" olarak kapatıldı. Yanlışsa \"Son kapanışı geri al\".");
        }
        catch (GecersizVeriHatasi ex) {
            // Ör. başvuru bu arada muayeneye alındıysa "ayrıldı" kaydedilemez.
            tabloyuDoldur();
            hataGoster(ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Listeyi yenileyin.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * Sayfayı en alta kaydırır (ekran görüntüsünde hasta kartı ve kapanış düğmeleri görünsün).
     * SLAYT DIŞI: applyCss ve layout; kart az önce göründüğü için sayfanın yeni yüksekliği bir
     * sonraki çizimde hesaplanırdı, kaydırmadan önce hemen hesaplatılır (EkranGoruntusu'ndaki gibi).
     */
    private void enAltaKaydir() {
        ayrinti.getScene().getRoot().applyCss();
        ayrinti.getScene().getRoot().layout();
        icerigiEnAltaKaydir(ayrinti);
    }

    /**
     * Ekran görüntüsü için: sunum verisinde eşikten uzun bekleyen yoksa eşik ORNEK_ESIK_DAKIKA'ya
     * indirilir (yönetici oturumunda, AcilServisYonetimi.uzunBeklemeEsiginiDegistir ile). Ekran
     * görüntüsü her seferinde geçici bir sunum klasöründe alınır; gerçek veri değişmez.
     */
    private void uzunOrnegiHazirla() {
        try {
            if (getYonetim().uzunBekleyenler().isEmpty()) {
                getYonetim().uzunBeklemeEsiginiDegistir(ORNEK_ESIK_DAKIKA);
            }
        }
        catch (AcilServisHatasi ex) {
            // Yalnızca ekran görüntüsü kipinde çalışır; hangi türden olursa olsun mesaj yazılır.
            hataGoster(ex.getMessage() + ".");
        }
    }

    /** Tablonun ilk satırını seçer (ekran görüntüsü için). */
    private void ilkSatiriSec() {
        if (!basvuruTablosu.getItems().isEmpty()) {
            basvuruTablosu.getSelectionModel().select(0);
        }
    }

    /** Tabloda kimliği bilinmeyen hastanın başvurusunu seçer; yoksa ilk satırı (ekran görüntüsü için). */
    private void kimligiBilinmeyeniSec() {
        ilkSatiriSec();
        for (int i = 0; i < basvuruTablosu.getItems().size(); i++) {
            if (!basvuruTablosu.getItems().get(i).getHasta().kimligiBiliniyorMu()) {
                basvuruTablosu.getSelectionModel().select(i);
                basvuruTablosu.scrollTo(i);
                return;
            }
        }
    }

    /** Tabloda daha önce de gelmiş bir hastanın başvurusunu seçer; yoksa ilk satırı (ekran görüntüsü için). */
    private void gecmisiOlaniSec() {
        ilkSatiriSec();
        try {
            for (int i = 0; i < basvuruTablosu.getItems().size(); i++) {
                Basvuru b = basvuruTablosu.getItems().get(i);
                if (getYonetim().hastaGecmisi(b.getHasta()).size() > 1) {
                    basvuruTablosu.getSelectionModel().select(i);
                    return;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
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
                return TakipMetinleri.tabloAdi(basvuru.getHasta());
            case SUTUN_SIKAYET:
                return basvuru.getSikayet();
            case SUTUN_TRIYAJ:
                // Tabloda kısa ad ("Kırmızı 2"); tam ad ("Kırmızı (kategori 2)") hasta kartındadır.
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

        /** Bu nesnenin metnini verdiği sütun (SUTUN_ sabitlerinden biri; -1 metinsiz sütun). */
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

        /** Hücresi üretilecek sütun (SUTUN_TRIYAJ, SUTUN_HASTA, SUTUN_SIKAYET; -1 uyarı sütunu). */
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
            if (sutun == -1) {
                return new UyariHucresi();
            }
            return new MetinHucresi(sutun == SUTUN_HASTA);
        }
    }

    /*
     * İÇ SINIF: Hasta ve şikâyet sütunlarının hücresi. Metni yazar; dar sütuna sığmayan metnin
     * tamamı fareyle üstüne gelince ipucunda görünür. Hasta sütununun ipucu Bicim.kimlikOzeti'dir:
     * kimliği bilinmeyen hastada geçici numara, yaklaşık yaş, cinsiyet ve ayırt edici not.
     * SLAYT DIŞI: Tooltip (nedeni EkranDenetleyici'de).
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
     * KAVRAM: Kalıtım ve override -> TableCell'den türer, updateItem'ı yeniden yazar; önce
     *         super.updateItem çağrılır (Slide02 s.20-23).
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
                Label isaret = isaretOlustur("SÜRE HEDEFİ AŞILDI", TakipMetinleri.hedefAsimMetni(basvuru, simdi));
                Label asim = new Label(TakipMetinleri.asimArtiMetni(TakipMetinleri.hedefAsimDakikasi(basvuru, simdi)));
                asim.getStyleClass().addAll("sayi", "uyari-asim");
                HBox kutu = new HBox(8, isaret, asim);
                kutu.setAlignment(Pos.CENTER_LEFT);
                setGraphic(kutu);
            }
            else if (uzunBekleyenler.contains(basvuru)) {
                setGraphic(isaretOlustur("UZUN BEKLEME",
                        TakipMetinleri.uzunBeklemeEsigiMetni(getYonetim().getUzunBeklemeEsigiDakika())));
            }
        }
    }
}
