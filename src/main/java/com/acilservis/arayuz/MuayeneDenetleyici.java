package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/*
 * DOSYA  : MuayeneDenetleyici.java
 * GÖREVİ : "Muayene" ekranının denetleyicisidir. Muayene sırasının (muayeneSirasi) ilk üç hastasını
 *          düzey ve beklemesiyle gösterir; doktor sıradaki hastayı çağırır, kendi muayenesindeki ve
 *          gözlemdeki hastalardan birini seçer.
 *          Hastanın başvuru kartı (alerji bandı, gelişten triyaja ve muayeneye geçen süre, Ek-4 süre
 *          hedefi, hasta geçmişi) BasvuruKartiDenetleyici'dedir. Doktor tanı notunu yazar ve karar
 *          verir: gözleme al (ilk boş yatak ya da seçilen yatak), taburcu, sevk, servise yatış
 *          (onaydan sonra) ya da "Tedaviyi reddetti" (zorunlu açıklamayla). Son değişikliği geri alabilir.
 * KAVRAM : Tek dinleyiciyle olay kaynağını saptama -> üç karar düğmesi aynı metoda bağlıdır;
 *          hangisine basıldığı olay.getSource() ile anlaşılır          Slide05 s.25
 * KAVRAM : Aşırı yüklenmiş metotlar -> yatakAta(protokolNo) ilk boş yatağı, yatakAta(protokolNo,
 *          yatakNo) seçilen yatağı kullanır                            Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Cloneable ile geri alma -> çekirdek her değişiklikten önce başvurunun clone()
 *          kopyasını saklar; geriAl o kopyayı geri yükler               Slide04 s.29-33
 * KAVRAM : Çoklu catch -> çekirdeğin attığı her istisna türü kendi bloğunda yakalanır
 *          (genel AcilServisHatasi bloğu neden yok: EkranDenetleyici'deki NEDEN)
 *                                                                      Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : equals -> listede aynı başvuruyu bulmak için indexOf, Basvuru.equals'ı kullanır  Slide02 s.41-42
 * KAVRAM : Anonim iç sınıf dinleyici -> listede seçim, Enter tuşu, zamanlayıcı  Slide05 s.23-24, s.33-36
 * KAVRAM : instanceof ve tür dönüşümü -> açılan ekranın denetleyicisi BeklemeDenetleyici mi  Slide02 s.34-36, s.37
 * SLAYT DIŞI: ListView, ComboBox, TextArea, FlowPane ve fx:include (nedeni muayene.fxml'de), ChangeListener
 *          (nedeni BeklemeDenetleyici'de), KeyEvent (Enter tuşu), Tooltip, Pos, Priority ve
 *          Control.USE_PREF_SIZE (sıra satırında ipucu ve hizalama; süre kesilmesin, ad kısalsın),
 *          initialize() (nedeni EkranDenetleyici'de).
 * KİMLİK : Liste ve sıra satırlarında kısa ad (Bicim.kisaKimlik; kimliği bilinmeyen hastada
 *          geçici numara); yaklaşık yaş, cinsiyet ve ayırt edici not kartta ve ipucunda yazar.
 * İLİŞKİ : muayene.fxml (görünüm), BasvuruKartiDenetleyici (kart), AcilServisYonetimi
 *          (muayeneSirasi, hedefiAsanBekleyenler, siradakiHastayiCagir, listele, yatakAta,
 *          basvuruKapat, tedaviReddiKaydet, geriAl, getYataklar), OtomatikYenileme, Bicim,
 *          TakipMetinleri, BeklemeDenetleyici ("Sırayı gör").
 * NEDEN  : Kapatılan hasta "Hastalarım" listesinden çıkar. Kart yine de o hastayı göstermeye devam
 *          eder; böylece doktor yanlış bir kararı hemen "Son değişikliği geri al" ile düzeltebilir.
 * NEDEN  : Zamanlayıcı yalnızca sıra bilgisini ve kartın sürelerini yeniler; listeyi yeniden kurmaz.
 *          Liste kurulurken yatak seçimi baştan doldurulur; doktorun seçtiği yatak silinmesin.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=muayene -Dekran.durum=...):
 *   (boş)        sıradaki hasta çağrılmış, tanı notuna örnek cümle yazılmış
 *   alerji       bilinen alerjisi olan bir hasta çağrılmış (alerji bandı)
 *   gecmis       geçmişi olan (dün de gelmiş) hasta seçili, geçmiş penceresi açık
 *   ret-penceresi  "Tedaviyi reddetti" penceresi açık
 *   kb           gözlemdeki kimliği bilinmeyen hasta seçili
 * Durumları kuran kod MuayeneEkranOrnekleri'ndedir (ekranın asıl işlerinden ayrı dursun diye).
 */
public class MuayeneDenetleyici extends EkranDenetleyici {

    /** Yatak seçiminin ilk seçeneği: çekirdek ilk boş yatağı kendisi bulur. */
    private static final String ILK_BOS_YATAK = "İlk boş yatak";

    /** Muayene sırası kartında gösterilen en çok hasta sayısı (sıranın tamamı Bekleme listesinde). */
    private static final int SIRADA_GOSTERILEN = 3;

    @FXML
    private Label siraSayisi;

    @FXML
    private VBox siraSatirlari;

    @FXML
    private Label siraBilgisi;

    @FXML
    private Label hedefIsareti;

    @FXML
    private Label cagriSonucu;

    @FXML
    private Label hastaSayisi;

    @FXML
    private ListView<String> hastaListesi;

    @FXML
    private Label secimYok;

    @FXML
    private VBox hastaKarti;

    // fx:include ile yüklenen başvuru kartının denetleyicisi; adı "fx:id + Controller".
    @FXML
    private BasvuruKartiDenetleyici basvuruKartiController;

    @FXML
    private TextArea taniNotu;

    @FXML
    private HBox gozlemSatiri;

    @FXML
    private ComboBox<String> yatakSecimi;

    @FXML
    private Button gozlemeAlDugmesi;

    @FXML
    private Label bosYatakBilgisi;

    @FXML
    private FlowPane kararSatiri;

    @FXML
    private Button taburcuDugmesi;

    @FXML
    private Button sevkDugmesi;

    @FXML
    private Button yatisDugmesi;

    @FXML
    private Button retDugmesi;

    @FXML
    private Button geriAlDugmesi;

    /** Listede görünen başvurular, listeyle aynı sırada. */
    private ArrayList<Basvuru> hastalarim = new ArrayList<Basvuru>();

    /** Kartta gösterilen başvuru; hiçbiri gösterilmiyorsa null. Kapanmış olabilir (geri alma için). */
    private Basvuru seciliBasvuru;

    /**
     * Liste yeniden kurulurken true. Bu sırada listedeki seçim önce kalkar (clear), sonra yeniden
     * kurulur; seçim dinleyicisi bu ara adımlarda kartı değiştirmez, yoksa kart bir an boşalır ve
     * doktorun yazdığı tanı notu silinirdi. Kart, liste kurulduktan sonra bir kez gösterilir.
     */
    private boolean listeYenileniyor = false;

    /**
     * Yatak seçimindeki seçeneklerin yatak numaraları, seçeneklerle aynı sırada.
     * 0, "İlk boş yatak" seçeneğidir.
     */
    private ArrayList<Integer> yatakNumaralari = new ArrayList<Integer>();

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) listede seçim değişince ve Enter'a basılınca çalışacak dinleyiciler eklenir,
     *   2) zamanlayıcı başlar (sıra bilgisi ve kartın süreleri),
     *   3) muayene sırasının bilgisi ve doktorun hastaları çekirdekten alınıp yazılır.
     * Hasta kartının doktor ve yatak satırı burada gizlenir (kisaGorunumYap; nedeni orada).
     */
    @FXML
    public void initialize() {
        basvuruKartiController.kisaGorunumYap();
        listeDinleyicileriniEkle();
        OtomatikYenileme.baslat(siraBilgisi, new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: zamanlayıcı her çalıştığında sıra bilgisi yeniden alınır ve açık kart aynı
             * başvuruyla yeniden çizilir (süreler, süre hedefi); tanı notu ve yatak seçimi korunur.
             *
             * @param olay zamanlayıcının olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                siraBilgisiniYaz();
                if (seciliBasvuru != null) {
                    basvuruKartiController.goster(seciliBasvuru);
                }
            }
        });
        siraBilgisiniYaz();
        listeyiYenile(null);
    }

    /**
     * AKIŞ: "Sıradaki hastayı çağır" düğmesine (Alt + S) basılınca
     *   1) AcilServisYonetimi.siradakiHastayiCagir() çağrılır; çekirdek oturumdakinin doktor
     *      olduğunu denetler, muayeneSirasi()'nın ilk hastasını (önce triyaj düzeyi, sonra geliş)
     *      Basvuru.muayeneyeAl ile bu doktora verir, geri alma için kopyasını saklar, dosyalara yazar,
     *   2) sıra bilgisi ve "Hastalarım" listesi yenilenir; çağrılan hasta seçilir, kartı açılır,
     *   3) sıra boşsa (KayitBulunamadiHatasi) bunun bir hata olmadığı söylenir.
     * FXML'deki onAction="#onSiradakiHastayiCagirClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onSiradakiHastayiCagirClick() {
        mesajTemizle();
        try {
            Basvuru cagrilan = getYonetim().siradakiHastayiCagir();
            siraBilgisiniYaz();
            listeyiYenile(cagrilan);
            cagriMesajiYaz("Muayeneye alındı: protokol " + cagrilan.getProtokolNo() + Bicim.AYRAC
                    + Bicim.kisaKimlik(cagrilan.getHasta()) + " (" + Bicim.kisaDuzeyAdi(cagrilan.getTriyajKodu())
                    + ").", false);
            taniNotu.requestFocus();
        }
        catch (KayitBulunamadiHatasi ex) {
            // Sıranın boş olması hata değildir; yalnızca bilgi verilir.
            cagriMesajiYaz(ex.getMessage() + ". Triyajı yapılan hastalar sıraya girince çağrılabilir.", false);
        }
        catch (YetkisizIslemHatasi ex) {
            cagriMesajiYaz(ex.getMessage() + ".", true);
        }
        catch (GecersizVeriHatasi ex) {
            cagriMesajiYaz(ex.getMessage() + ".", true);
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * AKIŞ: "Sırayı gör" düğmesine basılınca ana pencere Bekleme listesini açar
     * (AnaPencereDenetleyici.ekranAc); açılan ekran BeklemeDenetleyici ise "Muayene sırası"
     * görünümü seçilir.
     * FXML'deki onAction="#onSirayiGorClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onSirayiGorClick() {
        EkranDenetleyici acilan = Oturum.getAnaPencere().ekranAc("bekleme.fxml");
        // instanceof: dönüşüm ancak gerçek tür buysa güvenlidir (Slide02 s.37).
        if (acilan instanceof BeklemeDenetleyici) {
            ((BeklemeDenetleyici) acilan).gorunumSec(BeklemeDenetleyici.GORUNUM_MUAYENE);
        }
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca yenile() sıra bilgisini ve "Hastalarım" listesini yeniden
     * kurar; kartta gösterilen hasta listede kaldıysa seçili kalır.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        mesajTemizle();
        yenile();
    }

    /**
     * AKIŞ: "Gözleme al" düğmesine (Alt + G) basılınca
     *   1) kartta hasta yoksa söylenir,
     *   2) yatak seçimi "İlk boş yatak" ise AcilServisYonetimi.yatakAta(protokolNo),
     *      bir yatak seçildiyse yatakAta(protokolNo, yatakNo) çağrılır (aşırı yükleme);
     *      çekirdek yatağın doluluğunu denetler, Basvuru.gozlemeAl ile durumu değiştirir,
     *      Yatak.ata ile hastayı yatağa koyar, dosyalara yazar,
     *   3) başarılıysa liste ve kart yenilenir; yatak doluysa (YatakDoluHatasi) ya da hasta
     *      muayenede değilse mesaj kırmızı yazılır.
     * FXML'deki onAction="#onGozlemeAlClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGozlemeAlClick() {
        alanIsaretle(taniNotu, false);
        if (seciliBasvuru == null) {
            hataGoster("Önce soldaki listeden bir hasta seçin.");
            return;
        }
        int secilenYatak = secilenYatakNo();
        Basvuru basvuru = seciliBasvuru;
        try {
            int yatakNo = secilenYatak;
            if (secilenYatak == 0) {
                yatakNo = getYonetim().yatakAta(basvuru.getProtokolNo());
            }
            else {
                getYonetim().yatakAta(basvuru.getProtokolNo(), secilenYatak);
            }
            listeyiYenile(basvuru);
            basariGoster(Bicim.kisaKimlik(basvuru.getHasta()) + " gözleme alındı: " + yatakNo
                    + " numaralı yatak. Gözlem bitince çıkış kararını buradan verin.");
        }
        catch (YatakDoluHatasi ex) {
            // Seçilen yatak doluysa başka yatak seçilebilir; "İlk boş yatak" bile dolu diyorsa
            // hiç boş yatak kalmamıştır ve yataklariDoldur seçimi kapatır.
            if (secilenYatak != 0) {
                hataGoster(ex.getMessage() + ". Listeden başka bir yatak seçin.");
            }
            else {
                hataGoster(ex.getMessage() + ". Bir yatak boşalınca (çıkış kararı ya da Yataklar ekranı) yeniden deneyin.");
            }
            yataklariDoldur();
        }
        catch (GecersizVeriHatasi ex) {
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
     * AKIŞ: "Taburcu et", "Sevk et" ya da "Servise yatır" düğmesine basılınca
     *   1) olay.getSource() hangi düğmeye basıldığını verir; ona göre çıkış durumu
     *      Durum.TABURCU, Durum.SEVK ya da Durum.YATIS seçilir (Slide05 s.25),
     *   2) tanı notu boşsa alan işaretlenir ve pencere açılmaz (çekirdek de aynı kuralı denetler),
     *   3) onay penceresi açılır (başvuruyu kapatan işlem); "Vazgeç" ya da Esc hiçbir şey yapmaz,
     *   4) kararUygula AcilServisYonetimi.basvuruKapat'ı çağırır ve sonucu gösterir.
     * FXML'de üç düğmenin onAction="#onKararClick" özelliği bu metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği düğme olayı; getSource() basılan düğmedir
     */
    @FXML
    protected void onKararClick(ActionEvent olay) {
        alanIsaretle(taniNotu, false);
        if (seciliBasvuru == null) {
            hataGoster("Önce soldaki listeden bir hasta seçin.");
            return;
        }
        int cikisDurumu = cikisDurumuSec(olay.getSource());
        if (taniNotu.getText().trim().isEmpty()) {
            alanHatasiGoster(taniNotu, "Tanı notu boş olamaz: \"" + Durum.adiniVer(cikisDurumu)
                    + "\" kararından önce tanıyı ve sonucu yazın.");
            return;
        }
        Basvuru basvuru = seciliBasvuru;
        String yatakNotu = "";
        if (basvuru.getYatakNo() != 0) {
            yatakNotu = " " + basvuru.getYatakNo() + " numaralı yatak boşalır.";
        }
        boolean onay = onayIste("\"" + Durum.adiniVer(cikisDurumu) + "\" olarak kapatılsın mı?",
                "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(basvuru.getHasta())
                        + ". Başvuru kapanır ve listenizden çıkar." + yatakNotu
                        + " Yanlışsa \"Son değişikliği geri al\" ile düzeltilebilir.",
                Durum.adiniVer(cikisDurumu) + " olarak kapat");
        if (onay) {
            kararUygula(basvuru, cikisDurumu);
        }
    }

    /**
     * AKIŞ: "Tedaviyi reddetti" düğmesine (Alt + R) basılınca
     *   1) kartta hasta yoksa söylenir,
     *   2) gerekceIste onay penceresini açar: başvurunun kapanacağını söyler; açıklama zorunludur
     *      (en az GEREKCE_EN_AZ_UZUNLUK karakter, ne anlatıldı, ret belgesi alındı mı); "Vazgeç" ya
     *      da Esc hiçbir şey yapmaz,
     *   3) AcilServisYonetimi.tedaviReddiKaydet çağrılır; çekirdek doktor yetkisini, hastanın
     *      muayenede ya da gözlemde olduğunu ve açıklamanın uzunluğunu denetler, başvuruyu
     *      "Tedaviyi reddetti" olarak kapatır, yataktaysa yatağı boşaltır, dosyalara yazar,
     *   4) hasta listeden çıkar, kartı açık kalır (geri alınabilsin diye), sonuç mavi yazılır.
     * FXML'deki onAction="#onTedaviReddiClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTedaviReddiClick() {
        if (seciliBasvuru == null) {
            hataGoster("Önce soldaki listeden bir hasta seçin.");
            return;
        }
        Basvuru basvuru = seciliBasvuru;
        String aciklama = gerekceIste("Tedavi reddi kaydedilsin mi?",
                "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(basvuru.getHasta())
                        + ". Hasta, bilgilendirildikten sonra tedaviyi kabul etmedi. Başvuru \"Tedaviyi reddetti\" "
                        + "olarak kapanır; hasta yataktaysa yatak boşalır.",
                "Açıklama", AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK, "Tedavi reddini kaydet");
        if (aciklama == null) {
            return;
        }
        try {
            getYonetim().tedaviReddiKaydet(basvuru.getProtokolNo(), aciklama);
            listeyiYenile(basvuru);
            basariGoster("Protokol " + basvuru.getProtokolNo() + ": tedavi reddi kaydedildi, başvuru kapandı. "
                    + "Yanlışsa \"Son değişikliği geri al\" ile düzeltebilirsiniz.");
        }
        catch (GecersizVeriHatasi ex) {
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
     * AKIŞ: "Son değişikliği geri al" düğmesine (Alt + A) basılınca
     *   1) kartta hasta yoksa söylenir,
     *   2) AcilServisYonetimi.geriAl(protokolNo) çağrılır. Çekirdek her değişiklikten ÖNCE
     *      başvurunun clone() ile bir kopyasını almıştı (Basvuru, Cloneable arayüzünü uygular;
     *      clone Date alanlarını ayrıca kopyalar, bu alanlar için derin kopyadır, Slide04 s.32-33;
     *      Hasta ve Doktor nesneleri ise bilerek paylaşılır, yani kopya tamamen derin değildir).
     *      geriAl bu başvurunun en son kopyasını bulur, değişikliği yapan işlemin yetkisini
     *      denetler, hasta yataktaysa çıkarır, kopyadaki değerleri Basvuru.geriYukle ile geri
     *      yükler ve gerekirse hastayı eski yatağına koyar,
     *   3) başarılıysa liste ve kart yeni durumla yenilenir; geri alınacak değişiklik yoksa
     *      (KayitBulunamadiHatasi), eski yatak doluysa (YatakDoluHatasi) ya da son değişikliği
     *      doktor değil başka bir rol yaptıysa (YetkisizIslemHatasi) mesaj yazılır.
     * Düğme yalnızca doktorun yaptığı bir değişiklik geri alınabilecekken açıktır
     * (kararDugmeleriniAyarla).
     * FXML'deki onAction="#onGeriAlClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGeriAlClick() {
        alanIsaretle(taniNotu, false);
        if (seciliBasvuru == null) {
            hataGoster("Önce soldaki listeden bir hasta seçin.");
            return;
        }
        Basvuru basvuru = seciliBasvuru;
        try {
            getYonetim().geriAl(basvuru.getProtokolNo());
            siraBilgisiniYaz();
            listeyiYenile(basvuru);
            basariGoster("Son değişiklik geri alındı: protokol " + basvuru.getProtokolNo() + " şimdi \""
                    + Durum.adiniVer(basvuru.getDurum()) + "\".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Geri alma kayıtları program kapanınca silinir.");
        }
        catch (YatakDoluHatasi ex) {
            hataGoster(ex.getMessage() + ". Hastanın eski yatağına bu arada başka hasta yatırılmış.");
        }
        catch (YetkisizIslemHatasi ex) {
            // Örneğin hastanın son değişikliği hemşirenin triyajıysa onu yalnızca hemşire geri alabilir.
            hataGoster(ex.getMessage() + ". Bu hastadaki son değişikliği yalnızca onu yapan rol geri alabilir.");
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * Veri değişince (ana pencerenin dinleyicisi), F5'te ve kayıt hatasından sonra sıra bilgisi
     * ve "Hastalarım" listesi yeniden kurulur; kartta gösterilen hasta ve yazılan tanı notu korunur.
     */
    @Override
    public void yenile() {
        siraBilgisiniYaz();
        listeyiYenile(seciliBasvuru);
    }

    /** Esc: mesajlar silinir, tanı notunun kırmızı işareti kalkar (yazılan not silinmez). */
    @Override
    public void escTusunaBasildi() {
        mesajTemizle();
        cagriMesajiYaz("", false);
        alanIsaretle(taniNotu, false);
    }

    /**
     * @return F1 yardım penceresinde görünen metin
     */
    @Override
    public String yardimMetni() {
        return "\"Sıradaki hastayı çağır\" (Alt + S) muayene sırasının ilk hastasını size verir: önce triyaj "
                + "düzeyi, sonra geliş zamanı. Kartta sıranın ilk üç hastası düzeyi ve gelişten bu yana beklemesiyle "
                + "görünür; tamamı Bekleme listesindedir (\"Sırayı gör\"). Süre hedefi aşılan bekleyen varsa kartta "
                + "SÜRE HEDEFİ AŞILDI işareti görünür.\n\n"
                + "Soldaki listede muayenenizdeki ve gözlemdeki hastalar vardır; ok tuşlarıyla seçin, Enter imleci "
                + "tanı notuna götürür. Kartta bilinen alerji varsa en üstte UYARI bandı çıkar. Gelişten triyaja ve "
                + "muayeneye geçen süre, süre hedefi (Tebliğ Ek-4; gelişten ölçülür, proje yorumu) ve hastanın "
                + "geçmişi (\"Hasta geçmişi\", Alt + H) karttadır.\n\n"
                + "Taburcu, sevk ve yatış tanı notu ister ve onaydan sonra yapılır. Hasta tedaviyi kabul etmezse "
                + "\"Tedaviyi reddetti\" (en az " + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakterlik açıklama) "
                + "kullanılır. Yanlış bir kararı ekranın sağ üstündeki \"Son değişikliği geri al\" (Alt + A) düzeltir.";
    }

    /**
     * Rapor görüntüsü için: sıradaki hasta çağrılır, kartı açılır ve tanı notuna örnek bir
     * cümle yazılır (karar verilmez).
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        onSiradakiHastayiCagirClick();
        if (seciliBasvuru != null) {
            taniNotu.setText("Muayene edildi; tetkik sonuçları bekleniyor.");
        }
    }

    /**
     * Ekran görüntüsü kipinde istenen durumu hazırlar (adlar dosya başında).
     *
     * @param durum istenen durumun adı; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("alerji")) {
            MuayeneEkranOrnekleri.alerjisiOlaniCagir(this);
        }
        else if (durum.equals("gecmis")) {
            MuayeneEkranOrnekleri.gecmisiOlaniCagir(this);
            basvuruKartiController.gecmisiAc();
        }
        else if (durum.equals("ret-penceresi")) {
            ekranGoruntusuIcinHazirla();
            onTedaviReddiClick();
        }
        else if (durum.equals("kb")) {
            MuayeneEkranOrnekleri.kimligiBilinmeyeniSec(this);
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== ekran görüntüsü için (MuayeneEkranOrnekleri)

    /** @return "Hastalarım" listesindeki başvurular, listeyle aynı sırada */
    ArrayList<Basvuru> getHastalarim() {
        return hastalarim;
    }

    /** @return kartta gösterilen başvuru; yoksa null */
    Basvuru getSeciliBasvuru() {
        return seciliBasvuru;
    }

    /**
     * Listede verilen sıradaki hastayı seçer (seçim dinleyicisi kartı açar).
     *
     * @param sira listedeki sıra (0'dan başlar)
     */
    void hastayiSec(int sira) {
        hastaListesi.getSelectionModel().select(sira);
    }

    // ================================================================== yardımcı metotlar

    /**
     * Listeye iki dinleyici ekler: seçim değişince kart açılır; Enter'a basılınca imleç tanı
     * notuna gider (karar düğmeleri onun altındadır).
     */
    private void listeDinleyicileriniEkle() {
        // Anonim iç sınıf dinleyici (Slide05 s.23-24). Seçim fareyle de klavyeyle de değişebilir.
        hastaListesi.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: listede seçim değişince (fare ya da ok tuşları) seçilen başvuru kartiGoster ile
             * sağdaki karta yazılır; seçim kalkarsa (-1) kart boşaltılır. Liste yeniden kurulurken
             * (listeYenileniyor) hiçbir şey yapılmaz.
             *
             * @param deger    değişen özellik (seçili satırın sırası)
             * @param eskiSira önceki seçili sıra
             * @param yeniSira yeni seçili sıra; seçim yoksa -1
             */
            @Override
            public void changed(ObservableValue<? extends Number> deger, Number eskiSira, Number yeniSira) {
                if (listeYenileniyor) {
                    // listeyiYenile kartı sonunda kendisi gösterir (bkz. listeYenileniyor alanı).
                    return;
                }
                int sira = yeniSira.intValue();
                if (sira >= 0 && sira < hastalarim.size()) {
                    kartiGoster(hastalarim.get(sira));
                }
                else {
                    kartiGoster(null);
                }
            }
        });
        // Anonim iç sınıf dinleyici; KeyListener'ın keyPressed'inin karşılığı (Slide05 s.33-36).
        hastaListesi.setOnKeyPressed(new EventHandler<KeyEvent>() {
            /**
             * AKIŞ: listedeyken Enter'a basılınca, seçili hasta varsa imleç tanı notuna gider.
             *
             * @param olay klavye olayı
             */
            @Override
            public void handle(KeyEvent olay) {
                if (olay.getCode() == KeyCode.ENTER && seciliBasvuru != null) {
                    olay.consume();
                    taniNotu.requestFocus();
                }
            }
        });
    }

    /**
     * Seçilen çıkış kararını çekirdeğe yaptırır ve sonucu gösterir.
     * AKIŞ:
     *   1) AcilServisYonetimi.basvuruKapat(protokolNo, durum, tanıNotu) çağrılır; çekirdek
     *      Basvuru.kapat ile tanı notunu ve hastanın muayene edildiğini denetler, hasta yataktaysa
     *      yatağı boşaltır, dosyalara yazar,
     *   2) başarılıysa hasta listeden çıkar ama kartı açık kalır (geri alınabilsin diye);
     *      çekirdek tanı notunu reddederse alan işaretlenir.
     *
     * @param basvuru     kapatılacak başvuru
     * @param cikisDurumu Durum.TABURCU, Durum.SEVK ya da Durum.YATIS
     */
    private void kararUygula(Basvuru basvuru, int cikisDurumu) {
        int yatakNo = basvuru.getYatakNo();
        try {
            getYonetim().basvuruKapat(basvuru.getProtokolNo(), cikisDurumu, taniNotu.getText());
            listeyiYenile(basvuru);
            String yatakBilgisi = "";
            if (yatakNo != 0) {
                yatakBilgisi = " " + yatakNo + " numaralı yatak boşaldı.";
            }
            basariGoster("Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + Bicim.kisaKimlik(basvuru.getHasta())
                    + ": " + Durum.adiniVer(cikisDurumu) + "." + yatakBilgisi
                    + " Yanlışsa \"Son değişikliği geri al\" ile düzeltebilirsiniz.");
        }
        catch (GecersizVeriHatasi ex) {
            if ("Tanı notu".equals(ex.getAlanAdi())) {
                alanHatasiGoster(taniNotu, ex.getMessage() + ".");
            }
            else {
                hataGoster(ex.getMessage() + ".");
            }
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
     * Muayene sırasının kartını yazar: kaç hasta bekliyor, ilk SIRADA_GOSTERILEN hasta (sıra, düzey,
     * ad, bekleme), süre hedefi aşılan bekleyen sayısı.
     * AKIŞ:
     *   1) eski çağrı mesajı silinir (yeni sırayla çelişmesin; çağırma metodu kendi mesajını sonra yazar),
     *   2) muayeneSirasi ve hedefiAsanBekleyenler çekirdekten alınır,
     *   3) ilk hastaların satırları siraSatiriOlustur ile eklenir; kalanlar ve boş sıra bir cümleyle söylenir.
     */
    private void siraBilgisiniYaz() {
        cagriMesajiYaz("", false);
        siraSatirlari.getChildren().clear();
        try {
            // muayeneSirasi sıralı döndürür; ilk eleman "Sıradaki hastayı çağır"ın vereceği hastadır.
            ArrayList<Basvuru> sira = getYonetim().muayeneSirasi();
            ArrayList<Basvuru> asanlar = getYonetim().hedefiAsanBekleyenler();
            siraSayisi.setText(sira.size() + " hasta");
            for (int i = 0; i < sira.size() && i < SIRADA_GOSTERILEN; i++) {
                siraSatirlari.getChildren().add(siraSatiriOlustur(i + 1, sira.get(i)));
            }
            String bilgi = "";
            if (sira.isEmpty()) {
                bilgi = "Muayene bekleyen hasta yok. Triyajı yapılan hastalar sıraya girince çağrılabilir.";
            }
            else if (sira.size() > SIRADA_GOSTERILEN) {
                bilgi = "ve " + (sira.size() - SIRADA_GOSTERILEN) + " hasta daha (tamamı \"Sırayı gör\" ile)";
            }
            siraBilgisi.setText(bilgi);
            gosterGizle(siraBilgisi, !bilgi.isEmpty());
            gosterGizle(hedefIsareti, !asanlar.isEmpty());
            hedefIsareti.setText("SÜRE HEDEFİ AŞILDI" + Bicim.AYRAC + asanlar.size() + " hasta");
            hedefIsareti.setTooltip(new Tooltip("Kırmızı 1: " + Triyaj.hedefMetni(Triyaj.KIRMIZI_1) + "; Kırmızı 2: "
                    + Triyaj.hedefMetni(Triyaj.KIRMIZI_2) + ". " + TakipMetinleri.GELISTEN_OLCULUR));
        }
        catch (YetkisizIslemHatasi ex) {
            siraBilgisi.setText(ex.getMessage());
        }
    }

    /**
     * Muayene sırası kartının bir satırını kurar: "1  [Kırmızı 2]  Ilgaz Kurt   41 dk" (süre gelişten
     * bu yana bekleme). Düzey her zaman yazılı adıyla birlikte renklidir. Adın ipucunda kimlik özeti
     * (kimliği bilinmeyen hastada geçici numara, yaklaşık yaş, cinsiyet, not) ve şikâyet yazar.
     *
     * @param yer     sıradaki yeri (1'den başlar)
     * @param basvuru satırdaki başvuru
     * @return satır kutusu
     */
    private HBox siraSatiriOlustur(int yer, Basvuru basvuru) {
        Label sira = new Label(String.valueOf(yer));
        sira.getStyleClass().addAll("sayi", "sira-no");
        Label duzey = new Label(Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu()));
        duzey.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        duzey.setMinWidth(Control.USE_PREF_SIZE);
        Label ad = new Label(Bicim.kisaKimlik(basvuru.getHasta()));
        ad.setMaxWidth(Double.MAX_VALUE);
        ad.setTooltip(new Tooltip(Bicim.kimlikOzeti(basvuru.getHasta()) + Bicim.AYRAC + basvuru.getSikayet()));
        HBox.setHgrow(ad, Priority.ALWAYS);
        // Süre ("1 sa 9 dk") düz yazıyla; eşit aralıklı yazı tipi sözcükleri dağıtırdı.
        Label sure = new Label(Bicim.dakikaMetni(basvuru.beklemeDakikasi()));
        sure.setMinWidth(Control.USE_PREF_SIZE);
        HBox satir = new HBox(6, sira, duzey, ad, sure);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.getStyleClass().add("sira-satiri");
        return satir;
    }

    /**
     * Çağrı satırına mesaj yazar; boş mesajda satır yer kaplamaz.
     *
     * @param mesaj yazılacak cümle; boş olabilir
     * @param hata  true ise kırmızı
     */
    private void cagriMesajiYaz(String mesaj, boolean hata) {
        mesajYaz(cagriSonucu, mesaj, hata);
        gosterGizle(cagriSonucu, !mesaj.isEmpty());
    }

    /**
     * Oturumdaki doktorun muayenedeki ve gözlemdeki hastalarını listeye yazar.
     * AKIŞ:
     *   1) listele(MUAYENEDE) ve listele(GOZLEMDE) sonuçlarından doktoru oturumdaki personel
     *      olanlar alınır,
     *   2) her başvuru için iki satırlık metin listeye eklenir (bilinen alerjide "ALERJİ" sözcüğü),
     *   3) gösterilecek başvuru listede varsa seçilir; listede olsun olmasın (ör. az önce taburcu
     *      edildi) kart kartiGoster ile bir kez gösterilir; null ise kart boşalır. Kurulum boyunca
     *      listeYenileniyor true'dur: seçim dinleyicisi kartı ara adımlarda boşaltmaz, böylece
     *      aynı hasta yeniden gösterilince doktorun yazdığı tanı notu korunur (F5, gözleme alma,
     *      kayıt hatasından sonraki yenileme).
     *
     * @param gosterilecek yenilemeden sonra kartta gösterilecek başvuru; yoksa null
     */
    private void listeyiYenile(Basvuru gosterilecek) {
        listeYenileniyor = true;
        hastaListesi.getItems().clear();
        hastalarim = new ArrayList<Basvuru>();
        Personel doktor = getYonetim().getAktifPersonel();
        try {
            doktorunkileriEkle(getYonetim().listele(Durum.MUAYENEDE), doktor);
            doktorunkileriEkle(getYonetim().listele(Durum.GOZLEMDE), doktor);
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        for (int i = 0; i < hastalarim.size(); i++) {
            Basvuru basvuru = hastalarim.get(i);
            String alt = "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + durumMetni(basvuru);
            if (Bicim.alerjiBandiGerekirMi(basvuru.getHasta())) {
                alt = alt + Bicim.AYRAC + "ALERJİ";
            }
            // "\n" satır sonudur; liste hücresi metni iki satır halinde gösterir.
            hastaListesi.getItems().add(Bicim.kisaKimlik(basvuru.getHasta()) + "\n" + alt);
        }
        hastaSayisi.setText(hastalarim.size() + " hasta");

        int sira = -1;
        if (gosterilecek != null) {
            // indexOf, Basvuru.equals ile arar: aynı protokol numaralı başvuru bulunur.
            sira = hastalarim.indexOf(gosterilecek);
        }
        if (sira >= 0) {
            hastaListesi.getSelectionModel().select(sira);
            hastaListesi.scrollTo(sira);
        }
        listeYenileniyor = false;
        kartiGoster(gosterilecek);
    }

    /**
     * Listedeki başvurulardan doktoru verilen personel olanları "hastalarim" listesine ekler.
     *
     * @param basvurular çekirdekten gelen liste
     * @param doktor     oturumdaki personel
     */
    private void doktorunkileriEkle(ArrayList<Basvuru> basvurular, Personel doktor) {
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            // Kisi.equals T.C. numarasını karşılaştırır; doktor null olabileceği için önce o denetlenir.
            if (basvuru.getDoktor() != null && basvuru.getDoktor().equals(doktor)) {
                hastalarim.add(basvuru);
            }
        }
    }

    /**
     * Seçilen başvuruyu sağdaki kartta gösterir; başvuru yoksa kartı kapatır.
     * AKIŞ:
     *   1) aynı başvuru mu yeniden gösteriliyor diye bakılır (doktorun notu korunsun diye),
     *   2) kart görünür ya da gizli yapılır; BasvuruKartiDenetleyici.goster kartı doldurur,
     *   3) kararDugmeleriniAyarla başvurunun durumuna göre düğmeleri açar ya da kapatır.
     *
     * @param basvuru gösterilecek başvuru; null ise kart kapanır
     */
    private void kartiGoster(Basvuru basvuru) {
        // Aynı başvuru yeniden gösteriliyorsa (ör. geri almadan sonra) doktorun yazdığı not
        // silinmesin diye önceki seçim hatırlanır.
        boolean ayniBasvuru = basvuru != null && basvuru.equals(seciliBasvuru);
        seciliBasvuru = basvuru;
        alanIsaretle(taniNotu, false);
        boolean secimVar = basvuru != null;
        gosterGizle(secimYok, !secimVar);
        gosterGizle(hastaKarti, secimVar);
        if (!secimVar) {
            geriAlDugmesi.setDisable(true);
            return;
        }
        basvuruKartiController.goster(basvuru);
        // Kayıtta not varsa o gösterilir. Not yoksa ve aynı hasta yeniden gösteriliyorsa alandaki
        // yazı korunur: geri alma tanı notunu da eski haline (boş) döndürür, ama doktorun yazdığı
        // not bir sonraki karar için yeniden gerekir.
        if (!basvuru.getTaniNotu().isEmpty() || !ayniBasvuru) {
            taniNotu.setText(basvuru.getTaniNotu());
        }
        kararDugmeleriniAyarla(basvuru.getDurum());
    }

    /**
     * Başvurunun durumuna göre hangi kararların verilebileceğini ayarlar.
     *
     * @param durum başvurunun durumu (Durum sınıfındaki kodlardan biri)
     */
    private void kararDugmeleriniAyarla(int durum) {
        boolean muayenede = durum == Durum.MUAYENEDE;
        boolean kararVerilebilir = muayenede || durum == Durum.GOZLEMDE;
        // Gözleme yalnızca muayenedeki hasta alınır; çıkış kararı ve tedavi reddi muayenedeki ya da
        // gözlemdeki hastaya verilir (Basvuru.gozlemeAl, kapat ve tedaviyiReddetti'deki kurallar).
        gozlemSatiri.setDisable(!muayenede);
        kararSatiri.setDisable(!kararVerilebilir);
        taniNotu.setEditable(kararVerilebilir);
        // Doktorun geri alabileceği son değişiklik çağırma, gözlem ya da kapanıştır; bu yüzden
        // düğme yalnızca bu durumlarda açıktır. Çağırma geri alınınca hasta "Muayene bekliyor"a
        // döner; ondan önceki değişiklik hemşirenin triyajıdır, doktor onu geri alamaz.
        geriAlDugmesi.setDisable(!kararVerilebilir && !Durum.kapaliMi(durum));
        yataklariDoldur();
    }

    /**
     * Yatak seçimini boş yataklarla doldurur. İlk seçenek "İlk boş yatak"tır.
     */
    private void yataklariDoldur() {
        yatakSecimi.getItems().clear();
        yatakNumaralari.clear();
        yatakSecimi.getItems().add(ILK_BOS_YATAK);
        yatakNumaralari.add(0);
        int bosSayisi = 0;
        try {
            Yatak[] yataklar = getYonetim().getYataklar();
            for (int i = 0; i < yataklar.length; i++) {
                if (!yataklar[i].isDolu()) {
                    yatakSecimi.getItems().add("Yatak " + yataklar[i].getYatakNo());
                    yatakNumaralari.add(yataklar[i].getYatakNo());
                    bosSayisi++;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        yatakSecimi.getSelectionModel().select(0);
        // Boş yatak yoksa seçilecek bir şey de yoktur; seçim ve düğme kapatılır, nedeni yazılır.
        boolean bosYatakVar = bosSayisi > 0;
        yatakSecimi.setDisable(!bosYatakVar);
        gozlemeAlDugmesi.setDisable(!bosYatakVar);
        if (bosYatakVar) {
            bosYatakBilgisi.setText(bosSayisi + " boş yatak");
        }
        else {
            bosYatakBilgisi.setText("Boş yatak yok");
        }
    }

    /**
     * @return yatak seçiminde seçilen yatağın numarası; "İlk boş yatak" seçiliyse 0
     */
    private int secilenYatakNo() {
        int sira = yatakSecimi.getSelectionModel().getSelectedIndex();
        // 0. seçenek "İlk boş yatak"tır; seçim yoksa getSelectedIndex -1 verir.
        if (sira > 0 && sira < yatakNumaralari.size()) {
            return yatakNumaralari.get(sira);
        }
        return 0;
    }

    /**
     * Basılan karar düğmesine göre çıkış durumunu seçer (tek dinleyiciyle olay kaynağını
     * saptama, Slide05 s.25).
     *
     * @param kaynak olayın kaynağı (olay.getSource()): basılan düğme
     * @return Durum.TABURCU, Durum.SEVK ya da Durum.YATIS
     */
    private int cikisDurumuSec(Object kaynak) {
        // "==": aynı düğme NESNESİ mi diye bakılır (Slide02 s.41-42).
        if (kaynak == taburcuDugmesi) {
            return Durum.TABURCU;
        }
        else if (kaynak == sevkDugmesi) {
            return Durum.SEVK;
        }
        return Durum.YATIS;
    }

    /**
     * @param basvuru durumu yazılacak başvuru
     * @return "Muayenede" ya da "Gözlemde, yatak 3" gibi kısa metin
     */
    private static String durumMetni(Basvuru basvuru) {
        if (basvuru.getDurum() == Durum.GOZLEMDE) {
            return "Gözlemde, yatak " + basvuru.getYatakNo();
        }
        return Durum.adiniVer(basvuru.getDurum());
    }
}
