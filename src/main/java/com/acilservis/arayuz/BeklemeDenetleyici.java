package com.acilservis.arayuz;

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
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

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
 * KAVRAM : Anonim iç sınıf dinleyici -> tabloda seçim, Enter tuşu, zamanlayıcı  Slide05 s.23-24, s.33-36
 * KAVRAM : switch-case -> liste görünüme göre seçilir                   NYP-hafta1 s.15-16
 * KAVRAM : Nesneler arası iş bölümü -> tablonun hücrelerini BeklemeTablosu nesnesi kurar; bu sınıf
 *          onu bir alanda tutar ve sütunlarını ona bağlar                Slide04 s.39-43
 * KAVRAM : Çoklu catch -> özel istisnalar önce                           Slide03 s.18-19, NYP_4 s.4
 * SLAYT DIŞI: TableView, TableColumn (hücreleri BeklemeTablosu kurar; nedenleri orada),
 *          ObservableValue ve ChangeListener (seçili satırın değişmesini bildiren dinleyici; seçim
 *          fareyle de ok tuşlarıyla da değişir). ToggleButton, ComboBox ve fx:include (nedeni
 *          bekleme.fxml'de), KeyEvent (Enter tuşu), initialize() (nedeni EkranDenetleyici'de).
 * KİMLİK : Tabloda hastanın kısa adı yazar (Bicim.kisaKimlik; kimliği bilinmeyen hastada
 *          "KB-0001 · kimliği bilinmiyor"); sütun dar olduğu için yaklaşık yaş, cinsiyet ve ayırt
 *          edici not hücrenin ipucunda (Bicim.kimlikOzeti) ve altta açılan hasta kartında yazar.
 * İLİŞKİ : bekleme.fxml (görünüm), BeklemeTablosu (tablonun hücreleri ve listeler),
 *          BeklemeEkranOrnekleri (ekran görüntüsü durumları), BasvuruKartiDenetleyici (kart),
 *          AcilServisYonetimi (listeler, muayeneOlmadanAyrildi, hataliKayitKapat, geriAl),
 *          OtomatikYenileme (zamanlayıcı),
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

    /** Renk süzgecinin seçenekleri; ilki süzgeç yok demektir. */
    private static final String[] RENKLER = {"Tümü", "Kırmızı", "Sarı", "Yeşil"};

    /** Durum süzgecinin ilk seçeneği; geri kalanlar Durum.adiniVer ile doldurulur. */
    private static final String TUM_ACIKLAR = "Tüm açık başvurular";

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

    /** Tablonun hücrelerini kuran ve son yenilemede alınan listeleri tutan nesne. */
    private BeklemeTablosu tablo = new BeklemeTablosu();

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
                "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(basvuru.getHasta())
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
                "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(basvuru.getHasta())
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
        BeklemeEkranOrnekleri.ilkSatiriSec(basvuruTablosu);
    }

    /**
     * Ekran görüntüsü kipinde istenen durumu hazırlar (adlar dosya başında; durumları kuran
     * yardımcılar BeklemeEkranOrnekleri'ndedir).
     *
     * @param durum istenen durumun adı; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("hedef")) {
            gorunumSec(GORUNUM_HEDEF);
            BeklemeEkranOrnekleri.ilkSatiriSec(basvuruTablosu);
        }
        else if (durum.equals("triyaj")) {
            gorunumSec(GORUNUM_TRIYAJ);
            BeklemeEkranOrnekleri.ilkSatiriSec(basvuruTablosu);
        }
        else if (durum.equals("uzun")) {
            BeklemeEkranOrnekleri.uzunBekleyenOlustur(getYonetim());
            gorunumSec(GORUNUM_UZUN);
            BeklemeEkranOrnekleri.ilkSatiriSec(basvuruTablosu);
        }
        else if (durum.equals("tum")) {
            gorunumSec(GORUNUM_TUM);
            BeklemeEkranOrnekleri.kimligiBilinmeyeniSec(basvuruTablosu);
        }
        else if (durum.equals("kart") || durum.equals("ayrildi-penceresi") || durum.equals("hatali-kayit-penceresi")) {
            ekranGoruntusuIcinHazirla();
            BeklemeEkranOrnekleri.enAltaKaydir(ayrinti);
            if (durum.equals("ayrildi-penceresi")) {
                onAyrildiClick();
            }
            else if (durum.equals("hatali-kayit-penceresi")) {
                onHataliKayitClick();
            }
        }
        else if (durum.equals("gecmis")) {
            gorunumSec(GORUNUM_TUM);
            BeklemeEkranOrnekleri.gecmisiOlaniSec(basvuruTablosu, getYonetim());
            basvuruKartiController.gecmisiAc();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== liste ve tablo

    /** Her sütunu BeklemeTablosu'na bağlar: hücrenin metnini ve çizen nesneyi o verir. */
    private void sutunlariHazirla() {
        tablo.sutunuBagla(siraSutunu, BeklemeTablosu.SUTUN_SIRA);
        tablo.sutunuBagla(protokolSutunu, BeklemeTablosu.SUTUN_PROTOKOL);
        tablo.sutunuBagla(hastaSutunu, BeklemeTablosu.SUTUN_HASTA);
        tablo.sutunuBagla(sikayetSutunu, BeklemeTablosu.SUTUN_SIKAYET);
        tablo.sutunuBagla(triyajSutunu, BeklemeTablosu.SUTUN_TRIYAJ);
        tablo.sutunuBagla(durumSutunu, BeklemeTablosu.SUTUN_DURUM);
        tablo.sutunuBagla(beklemeSutunu, BeklemeTablosu.SUTUN_BEKLEME);
        tablo.sutunuBagla(uyariSutunu, BeklemeTablosu.SUTUN_UYARI);
        tablo.sutunuBagla(doktorSutunu, BeklemeTablosu.SUTUN_DOKTOR);
        tablo.sutunuBagla(yatakSutunu, BeklemeTablosu.SUTUN_YATAK);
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
     *   1) BeklemeTablosu.listeleriAl dört listeyi ve açık başvuru sayısını çekirdekten alır,
     *   2) görünümün listesi tabloya konur; sütunlar, düğme sayıları, bant ve açıklama yazılır,
     *   3) önce seçili olan başvuru yeni listede varsa yeniden seçilir, kartı yenilenir.
     */
    private void tabloyuDoldur() {
        Basvuru oncekiSecim = basvuruTablosu.getSelectionModel().getSelectedItem();
        ArrayList<Basvuru> liste;
        try {
            tablo.listeleriAl(getYonetim());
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
     * @return seçili görünümün listesi
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  renk adı çekirdeğin tanımadığı bir adsa
     */
    private ArrayList<Basvuru> gorunumListesi() throws YetkisizIslemHatasi, GecersizVeriHatasi {
        switch (gorunum) {
            case GORUNUM_HEDEF:
                return tablo.getHedefiAsanlar();
            case GORUNUM_UZUN:
                return tablo.getUzunBekleyenler();
            case GORUNUM_TRIYAJ:
                return tablo.getTriyajSirasi();
            case GORUNUM_TUM:
                return suzulmusListe();
            default:
                return tablo.getMuayeneSirasi();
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
        muayeneDugmesi.setText("Muayene sırası" + Bicim.AYRAC + tablo.getMuayeneSirasi().size());
        hedefDugmesi.setText("Süre hedefi aşıldı" + Bicim.AYRAC + tablo.getHedefiAsanlar().size());
        uzunDugmesi.setText("Uzun bekleyenler" + Bicim.AYRAC + tablo.getUzunBekleyenler().size());
        triyajDugmesi.setText("Triyaj sırası" + Bicim.AYRAC + tablo.getTriyajSirasi().size());
        tumDugmesi.setText("Tüm açık" + Bicim.AYRAC + tablo.getAcikSayisi());
    }

    /**
     * Süre hedefi aşılmış bekleyen varsa üstteki bandı gösterir: kaç hasta, hangi protokoller,
     * ne kadar aşıldı. Sürenin gelişten ölçüldüğü (proje yorumu) burada bir kez yazılır.
     */
    private void hedefBandiniYaz() {
        ArrayList<Basvuru> hedefiAsanlar = tablo.getHedefiAsanlar();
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
            basariGoster("Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(basvuru.getHasta())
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
}
