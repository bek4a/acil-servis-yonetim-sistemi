package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : YatakDenetleyici.java
 * GÖREVİ : "Yataklar" ekranının denetleyicisidir. On iki gözlem yatağını AcilServisYonetimi
 *          .getYataklar()'ın verdiği Yatak[] dizisinden, kodda birer kart olarak kurar; seçilen
 *          boş yatağa muayenedeki bir hastayı yerleştirir, seçilen dolu yatağı boşaltır.
 *          Doluluğu Oran nesnesiyle gösterir. Dolu kartta kimliği bilinmeyen hasta "Kimliği
 *          bilinmiyor" ve geçici numarasıyla, bilinen alerjisi olan hasta "ALERJİ" işaretiyle
 *          görünür. Başka ekrandaki bir kapanış (taburcu, tedavi reddi, hatalı kayıt ...) yatağı
 *          boşaltınca ekran yenile() ile hemen, süreler de her 30 saniyede kendiliğinden güncellenir.
 * KAVRAM : Nesne dizisi -> yataklar Yatak[] dizisinde gelir; for döngüsü her eleman için bir
 *          kart üretir; dizinin indisi 0'dan, yatak numarası 1'den başlar  Slide01 s.70-73
 * KAVRAM : Referans alan ve null -> boş yatağın getBasvuru() değeri null'dır  Slide01 s.28-31
 * KAVRAM : Anonim iç sınıf dinleyici -> her yatak kartının olayı, zamanlayıcı  Slide05 s.23-24
 * KAVRAM : Soyut sınıftan türeyen sınıf -> Oran, Number'dan türer; doubleValue() çubuğa,
 *          toString() etikete verilir                                   Slide04 s.4-10, Slide02 s.27-28
 * KAVRAM : Aşırı yüklenmiş metot -> yatakAta(protokolNo, yatakNo)       Slide02 s.24-26
 * KAVRAM : Çoklu catch -> çekirdeğin attığı her istisna türü kendi bloğunda yakalanır
 *          (genel AcilServisHatasi bloğu neden yok: EkranDenetleyici'deki NEDEN)
 *                                                                      Slide03 s.18-19, NYP_4 s.4
 * SLAYT DIŞI: TilePane, ComboBox, ProgressBar (nedeni yatak.fxml'de); Region, Priority ve Pos
 *          (kart içinde yazıları hizalamak için); initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yatak.fxml (görünüm), AcilServisYonetimi (getYataklar, yatakDolulugu, listele,
 *          yatakAta, yatakBosalt), Yatak, Basvuru, Oran, Bicim ve TakipMetinleri (metinler),
 *          OtomatikYenileme (zamanlayıcı)
 * NEDEN  : Kartlar FXML'e tek tek yazılmadı: yatak sayısı çekirdekteki YATAK_SAYISI
 *          sabitinden gelir. Sayı değişirse ekran kendiliğinden uyar.
 *          Ekran Yatak nesnelerini yalnızca OKUR; yerleştirme ve boşaltma her zaman
 *          AcilServisYonetimi üzerinden yapılır (yetki, geri alma ve kayıt orada).
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=yatak -Dekran.durum=...):
 *   (boş)  ilk boş yatak seçili, yerleştirme listesinden ilk hasta seçili
 *   dolu   kimliği bilinmeyen hastanın yatağı seçili (yoksa ilk dolu yatak)
 *   alerji bilinen alerjisi olan hasta yatırılmış, yatağı seçili (doktor oturumu: -Dekran.kullanici=elif)
 */
public class YatakDenetleyici extends EkranDenetleyici {

    @FXML
    private Label sonYenileme;

    @FXML
    private TilePane yatakIzgarasi;

    @FXML
    private Label doluluk;

    @FXML
    private ProgressBar dolulukCubugu;

    @FXML
    private Label bosYatakSayisi;

    @FXML
    private Label secimYok;

    @FXML
    private VBox bosYatakFormu;

    @FXML
    private Label bosYatakBasligi;

    @FXML
    private ComboBox<String> hastaSecimi;

    @FXML
    private Label adayBilgisi;

    @FXML
    private VBox doluYatakFormu;

    @FXML
    private Label doluYatakBasligi;

    @FXML
    private Label yatanHasta;

    @FXML
    private Label yatanTriyaj;

    @FXML
    private HBox yatanAlerjiBandi;

    @FXML
    private Label yatanAlerji;

    @FXML
    private Label yatanBilgisi;

    /** Son okunan yatak dizisi (sığ kopya; yalnızca okunur). */
    private Yatak[] yataklar = new Yatak[0];

    /** Izgaradaki kartlar; i. kart yataklar[i]'yi gösterir. */
    private ArrayList<Button> yatakKartlari = new ArrayList<Button>();

    /** Seçili yatağın numarası; seçim yoksa 0. */
    private int seciliYatakNo = 0;

    /** Yerleştirme seçeneğindeki başvurular, seçeneklerle aynı sırada. */
    private ArrayList<Basvuru> adaylar = new ArrayList<Basvuru>();

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: ızgara ilk kez kurulur ve kartlardaki
     * süreleri her 30 saniyede yenileyen zamanlayıcı başlar.
     */
    @FXML
    public void initialize() {
        OtomatikYenileme.baslat(sonYenileme, new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: zamanlayıcı her çalıştığında ekraniYenile yatakları yeniden okur; seçili
             * yatak ve yerleştirme listesinde seçili hasta korunur.
             *
             * @param olay zamanlayıcının olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                ekraniYenile();
            }
        });
        ekraniYenile();
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca
     *   1) ekraniYenile() yatakları ve doluluğu AcilServisYonetimi'nden yeniden alır,
     *   2) kartlar yeniden kurulur; seçili yatak seçili kalır.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        ekraniYenile();
        mesajTemizle();
    }

    /**
     * AKIŞ: "Yatağa yerleştir" düğmesine basılınca
     *   1) yatak ya da hasta seçilmemişse söylenir,
     *   2) AcilServisYonetimi.yatakAta(protokolNo, yatakNo) çağrılır; çekirdek yetkiyi ve
     *      yatak numarasını denetler, yatak doluysa YatakDoluHatasi atar, Basvuru.gozlemeAl
     *      ile hastayı gözleme alır, Yatak.ata ile yatağa koyar, dosyalara yazar,
     *   3) başarılıysa ızgara ve doluluk yenilenir, mesaj mavi yazılır.
     * FXML'deki onAction="#onYerlestirClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYerlestirClick() {
        alanIsaretle(hastaSecimi, false);
        if (seciliYatakNo == 0) {
            hataGoster("Önce soldan boş bir yatak seçin.");
            return;
        }
        int sira = hastaSecimi.getSelectionModel().getSelectedIndex();
        if (sira < 0 || sira >= adaylar.size()) {
            alanIsaretle(hastaSecimi, true);
            hataGoster("Yerleştirilecek hasta seçilmedi: listeden muayenedeki bir hastayı seçin.");
            return;
        }
        Basvuru basvuru = adaylar.get(sira);
        try {
            getYonetim().yatakAta(basvuru.getProtokolNo(), seciliYatakNo);
            ekraniYenile();
            basariGoster(TakipMetinleri.tabloAdi(basvuru.getHasta()) + " " + seciliYatakNo
                    + " numaralı yatağa yerleştirildi; hasta artık gözlemde.");
        }
        catch (YatakDoluHatasi ex) {
            ekraniYenile();
            hataGoster(ex.getMessage() + ". Ekran yenilendi; boş bir yatak seçin.");
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Ekranı yenileyin.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * AKIŞ: "Yatağı boşalt" düğmesine basılınca
     *   1) yatak seçilmemişse söylenir,
     *   2) AcilServisYonetimi.yatakBosalt(yatakNo) çağrılır; çekirdek Basvuru.gozlemdenCikar
     *      ile hastayı muayeneye geri döndürür, Yatak.bosalt ile yatağı boşaltır, dosyalara
     *      yazar ve yataktan çıkan başvuruyu döndürür,
     *   3) başarılıysa ızgara ve doluluk yenilenir, mesaj mavi yazılır.
     * FXML'deki onAction="#onBosaltClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onBosaltClick() {
        if (seciliYatakNo == 0) {
            hataGoster("Önce soldan dolu bir yatak seçin.");
            return;
        }
        try {
            int bosalan = seciliYatakNo;
            Basvuru cikan = getYonetim().yatakBosalt(bosalan);
            ekraniYenile();
            basariGoster(bosalan + " numaralı yatak boşaltıldı. " + TakipMetinleri.tabloAdi(cikan.getHasta())
                    + " muayeneye geri döndü (" + Durum.adiniVer(cikan.getDurum()) + ").");
        }
        catch (GecersizVeriHatasi ex) {
            ekraniYenile();
            hataGoster(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * Veri değişince (ana pencerenin dinleyicisi), F5'te ve kayıt hatasından sonra yataklar
     * yeniden okunur. Başka ekrandaki bir kapanış (taburcu, tedavi reddi, hatalı kayıt) yatağı
     * boşalttıysa kart hemen "Boş" görünür; seçili yatak seçili kalır.
     */
    @Override
    public void yenile() {
        ekraniYenile();
    }

    /** Esc: yatak seçimi kalkar, mesaj silinir. */
    @Override
    public void escTusunaBasildi() {
        mesajTemizle();
        yatakSec(0);
    }

    /**
     * @return F1 yardım penceresinde görünen metin
     */
    @Override
    public String yardimMetni() {
        return "On iki gözlem yatağı kart olarak görünür. Dolu kartta hastanın adı (kimliği bilinmeyen hastada "
                + "\"Kimliği bilinmiyor\" ve geçici numarası), triyaj düzeyi, bilinen alerjisi varsa ALERJİ işareti, "
                + "protokol numarası ve gelişten bu yana geçen süre yazar.\n\n"
                + "Boş bir yatak seçip muayenedeki bir hastayı \"Yatağa yerleştir\" (Alt + Y) ile gözleme alırsınız. "
                + "Dolu bir yatağı \"Yatağı boşalt\" (Alt + B) hastayı muayeneye geri döndürür; taburcu, sevk, "
                + "yatış ve tedavi reddi Muayene ekranından verilir ve yatağı kendiliğinden boşaltır.\n\n"
                + "Kartlar Tab ile gezilir, boşluk tuşu kartı seçer; Esc seçimi kaldırır. Ekran her 30 saniyede "
                + "kendiliğinden yenilenir.";
    }

    /**
     * Ekran görüntüsü kipinde istenen durumu hazırlar (adlar dosya başında).
     *
     * @param durum istenen durumun adı; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("dolu")) {
            int secilecek = 0;
            for (int i = 0; i < yataklar.length; i++) {
                boolean dolu = yataklar[i].isDolu();
                if (dolu && (secilecek == 0 || !yataklar[i].getBasvuru().getHasta().kimligiBiliniyorMu())) {
                    secilecek = yataklar[i].getYatakNo();
                }
            }
            yatakSec(secilecek);
        }
        else if (durum.equals("alerji")) {
            alerjiliHastayiYatir();
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    /**
     * Ekran görüntüsü için: bilinen alerjisi olan bir hastayı ilk boş yatağa yatırır ve o yatağı
     * seçer (dolu kartta "ALERJİ" işareti, sağda alerji bandı görünsün). Muayenede böyle hasta yoksa
     * sıradaki hastalar çağrılır; bu yüzden durum doktor oturumuyla çekilir (-Dekran.kullanici=elif).
     * Ekran görüntüsü geçici bir sunum klasöründe alınır; gerçek veri değişmez.
     */
    private void alerjiliHastayiYatir() {
        try {
            Basvuru alerjili = null;
            for (int deneme = 0; deneme < 10 && alerjili == null; deneme++) {
                ArrayList<Basvuru> muayenedekiler = getYonetim().listele(Durum.MUAYENEDE);
                for (int i = 0; i < muayenedekiler.size(); i++) {
                    if (Bicim.alerjiBandiGerekirMi(muayenedekiler.get(i).getHasta())) {
                        alerjili = muayenedekiler.get(i);
                    }
                }
                if (alerjili == null) {
                    getYonetim().siradakiHastayiCagir();
                }
            }
            if (alerjili != null) {
                int yatakNo = getYonetim().yatakAta(alerjili.getProtokolNo());
                ekraniYenile();
                yatakSec(yatakNo);
            }
        }
        catch (AcilServisHatasi ex) {
            // Yalnızca ekran görüntüsü kipinde çalışır; hangi türden olursa olsun mesaj yazılır.
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * Rapor görüntüsü için: ilk boş yatak seçilir ve yerleştirme listesinden ilk hasta
     * seçili gösterilir (yerleştirme yapılmaz).
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        for (int i = 0; i < yataklar.length; i++) {
            if (!yataklar[i].isDolu()) {
                yatakSec(yataklar[i].getYatakNo());
                if (!adaylar.isEmpty()) {
                    hastaSecimi.getSelectionModel().select(0);
                }
                return;
            }
        }
    }

    // ================================================================== yardımcı metotlar

    /**
     * Yatakları ve doluluğu çekirdekten yeniden alır, ızgarayı ve sağdaki kartı yeniden kurar.
     */
    private void ekraniYenile() {
        try {
            yataklar = getYonetim().getYataklar();
            // Oran, Number'dan türer: doubleValue() 0 ile 1 arası değer verir, çubuk bunu ister.
            Oran oran = getYonetim().yatakDolulugu();
            doluluk.setText(oran.toString());
            dolulukCubugu.setProgress(oran.doubleValue());
            int bos = oran.getPayda() - oran.getPay();
            if (bos == 0) {
                bosYatakSayisi.setText("Boş yatak kalmadı");
            }
            else {
                bosYatakSayisi.setText(bos + " yatak boş, " + oran.getPay() + " yatak dolu");
            }
        }
        catch (YetkisizIslemHatasi ex) {
            yataklar = new Yatak[0];
            hataGoster(ex.getMessage() + ".");
        }
        izgarayiKur();
        sonYenileme.setText(Bicim.saatMetni(new Date()));
        yatakSec(seciliYatakNo);
    }

    /**
     * Yatak dizisindeki her yatak için bir kart (düğme) oluşturup ızgaraya ekler. TilePane
     * kartları eklenme sırasıyla soldan sağa, satır satır dizer; yani i. kart yataklar[i]'dir.
     */
    private void izgarayiKur() {
        yatakIzgarasi.getChildren().clear();
        yatakKartlari.clear();
        for (int i = 0; i < yataklar.length; i++) {
            Button kart = yatakKartiOlustur(yataklar[i]);
            yatakKartlari.add(kart);
            yatakIzgarasi.getChildren().add(kart);
        }
    }

    /**
     * Bir yatağın kartını oluşturur. Kart bir düğmedir: fareyle de klavyeyle (Tab, boşluk)
     * de seçilebilir. Düğmenin içine yazılar bir VBox ile konur.
     * AKIŞ:
     *   1) üst satır kurulur: solda yatak numarası, sağda Dolu/Boş etiketi,
     *   2) yatak doluysa doluIcerikEkle, boşsa bosIcerikEkle alt satırları ekler,
     *   3) kart düğmesi oluşturulur, stil sınıfları verilir,
     *   4) kartDinleyicisiEkle tıklanınca bu yatağı seçecek dinleyiciyi bağlar.
     *
     * @param yatak kartı oluşturulacak yatak
     * @return yatak kartı
     */
    private Button yatakKartiOlustur(Yatak yatak) {
        Label numara = new Label("Yatak " + yatak.getYatakNo());
        numara.getStyleClass().add("yatak-no");
        Label durum = new Label();
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox ustSatir = new HBox(numara, bosluk, durum);

        VBox icerik = new VBox(ustSatir);
        icerik.setSpacing(4);
        icerik.setMaxWidth(Double.MAX_VALUE);

        // Boş yatağın getBasvuru() değeri null'dır; önce isDolu() sorulur.
        if (yatak.isDolu()) {
            doluIcerikEkle(icerik, durum, yatak.getBasvuru());
        }
        else {
            bosIcerikEkle(icerik, durum);
        }

        Button kart = new Button();
        kart.setGraphic(icerik);
        kart.setMnemonicParsing(false);
        kart.setMaxWidth(Double.MAX_VALUE);
        kart.getStyleClass().add("yatak-kart");
        if (yatak.isDolu()) {
            kart.getStyleClass().add("dolu");
        }
        else {
            kart.getStyleClass().add("bos");
        }
        kartDinleyicisiEkle(kart, yatak.getYatakNo());
        return kart;
    }

    /**
     * Dolu yatağın kartına hastanın adını, triyaj düzeyini (ve bilinen alerjide "ALERJİ" işaretini),
     * protokol numarasını ve gelişten bu yana geçen süreyi ekler. Kimliği bilinmeyen hastada ad
     * yerine geçici numara, protokol yerine "Kimliği bilinmiyor" yazılır.
     *
     * @param icerik  kartın yazılarını taşıyan kutu
     * @param durum   üst satırdaki durum etiketi
     * @param basvuru yataktaki başvuru
     */
    private void doluIcerikEkle(VBox icerik, Label durum, Basvuru basvuru) {
        durum.setText("Dolu");
        durum.getStyleClass().add("yatak-dolu-etiketi");
        Hasta hasta = basvuru.getHasta();
        // Kart dar: kimliği bilinmeyen hastada ad yerine geçici numara, protokol yerine
        // "Kimliği bilinmiyor" yazılır (protokol sağdaki işlem kartındadır).
        String ad = hasta.getAdSoyad();
        String ustBilgi = "Protokol " + basvuru.getProtokolNo();
        if (!hasta.kimligiBiliniyorMu()) {
            ad = hasta.kimlikAnahtari();
            ustBilgi = "Kimliği bilinmiyor";
        }
        Label hastaEtiketi = new Label(ad);
        hastaEtiketi.getStyleClass().add("yatak-hasta");
        // Kart dar olduğu için düzeyin kısa adı ("Kırmızı 2") yazılır; renk her zaman adla birlikte.
        Label triyaj = new Label(Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu()));
        triyaj.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        HBox isaretler = new HBox(6, triyaj);
        isaretler.setAlignment(Pos.CENTER_LEFT);
        if (Bicim.alerjiBandiGerekirMi(hasta)) {
            isaretler.getChildren().add(isaretOlustur("ALERJİ", Bicim.alerjiOzeti(hasta)));
        }
        Label ustEtiket = new Label(ustBilgi);
        ustEtiket.getStyleClass().add("ipucu");
        Label sureEtiketi = new Label("gelişten " + Bicim.dakikaMetni(basvuru.beklemeDakikasi()));
        sureEtiketi.getStyleClass().add("ipucu");
        icerik.getChildren().addAll(hastaEtiketi, isaretler, ustEtiket, sureEtiketi);
    }

    /**
     * Boş yatağın kartına "Hasta alınabilir" satırını ekler.
     *
     * @param icerik kartın yazılarını taşıyan kutu
     * @param durum  üst satırdaki durum etiketi
     */
    private void bosIcerikEkle(VBox icerik, Label durum) {
        durum.setText("Boş");
        durum.getStyleClass().add("yatak-bos-etiketi");
        Label bilgi = new Label("Hasta alınabilir");
        bilgi.getStyleClass().add("ipucu");
        icerik.getChildren().add(bilgi);
    }

    /**
     * Karta, basılınca bu yatağı seçecek dinleyiciyi bağlar.
     *
     * @param kart    yatak kartı
     * @param yatakNo kartın gösterdiği yatağın numarası
     */
    private void kartDinleyicisiEkle(Button kart, final int yatakNo) {
        // Anonim iç sınıfın içinden kullanılan parametre sonradan değişmemelidir; final
        // yazılarak bu açıkça gösterilir.
        // Anonim iç sınıf dinleyici (Slide05 s.23-24): kartlar kodda oluştuğu için FXML'deki
        // onAction kullanılamaz; her kartın dinleyicisi kendi yatak numarasını bilir.
        kart.setOnAction(new EventHandler<ActionEvent>() {
            /**
             * AKIŞ: yatak kartına basılınca yatakSec bu yatağı seçili yapar; sağdaki kart
             * yatak boşsa yerleştirme, doluysa boşaltma formunu gösterir.
             *
             * @param olay JavaFX'in verdiği düğme olayı
             */
            @Override
            public void handle(ActionEvent olay) {
                mesajTemizle();
                yatakSec(yatakNo);
            }
        });
    }

    /**
     * Verilen yatağı seçili yapar ve sağdaki kartta uygun formu gösterir.
     *
     * @param yatakNo seçilecek yatağın numarası; 0 ya da geçersizse seçim kalkar
     */
    private void yatakSec(int yatakNo) {
        Yatak yatak = null;
        for (int i = 0; i < yataklar.length; i++) {
            Button kart = yatakKartlari.get(i);
            kart.getStyleClass().remove("secili");
            if (yataklar[i].getYatakNo() == yatakNo) {
                yatak = yataklar[i];
                kart.getStyleClass().add("secili");
            }
        }
        if (yatak == null) {
            seciliYatakNo = 0;
        }
        else {
            seciliYatakNo = yatakNo;
        }
        boolean bosMu = yatak != null && !yatak.isDolu();
        boolean doluMu = yatak != null && yatak.isDolu();
        secimYok.setVisible(yatak == null);
        secimYok.setManaged(yatak == null);
        bosYatakFormu.setVisible(bosMu);
        bosYatakFormu.setManaged(bosMu);
        doluYatakFormu.setVisible(doluMu);
        doluYatakFormu.setManaged(doluMu);

        if (bosMu) {
            bosYatakBasligi.setText("Yatak " + yatakNo + " · boş");
            adaylariDoldur();
        }
        else if (doluMu) {
            doluYatagiYaz(yatakNo, yatak.getBasvuru());
        }
    }

    /**
     * Dolu yatağın işlem kartını yazar: hastanın kimliği (kimliği bilinmeyende geçici numara ve
     * tanıma notu), şikâyet, triyaj düzeyi, bilinen alerjide uyarı bandı, protokol, doktor ve
     * yatağa alınma zamanı.
     *
     * @param yatakNo seçili yatağın numarası
     * @param basvuru yataktaki başvuru
     */
    private void doluYatagiYaz(int yatakNo, Basvuru basvuru) {
        Hasta hasta = basvuru.getHasta();
        doluYatakBasligi.setText("Yatak " + yatakNo + " · dolu");
        yatanHasta.setText(Bicim.kimlikOzeti(hasta) + Bicim.AYRAC + basvuru.getSikayet());
        yatanTriyaj.setText(Triyaj.adiniVer(basvuru.getTriyajKodu()));
        yatanTriyaj.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
        yatanTriyaj.getStyleClass().add(Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        gosterGizle(yatanAlerjiBandi, Bicim.alerjiBandiGerekirMi(hasta));
        yatanAlerji.setText(Bicim.alerjiOzeti(hasta));
        String doktor = "doktor atanmadı";
        if (basvuru.getDoktor() != null) {
            doktor = basvuru.getDoktor().getAdSoyad();
        }
        String bilgi = "Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + doktor;
        // Gözlem zamanı eski kayıtlarda boş olabilir (getGozlemZamani null döner).
        Date gozlem = basvuru.getGozlemZamani();
        if (gozlem != null) {
            long dakika = (new Date().getTime() - gozlem.getTime()) / TakipMetinleri.DAKIKA_MS;
            String once = Bicim.dakikaMetni(dakika) + " önce";
            if (dakika < 1) {
                once = "az önce";
            }
            bilgi = bilgi + Bicim.AYRAC + "yatağa alındı " + Bicim.saatDakikaMetni(gozlem) + " (" + once + ")";
        }
        if (!Bicim.alerjiBandiGerekirMi(hasta)) {
            bilgi = bilgi + ". " + Bicim.alerjiOzeti(hasta);
        }
        yatanBilgisi.setText(bilgi);
    }

    /**
     * Yerleştirme listesini muayenedeki hastalarla doldurur. Gözleme yalnızca muayenedeki
     * hasta alınabilir (Basvuru.gozlemeAl kuralı).
     */
    private void adaylariDoldur() {
        // Zamanlayıcı ve yenile() listeyi yeniden kurar; seçili hasta seçili kalsın.
        Basvuru oncekiAday = null;
        int oncekiSira = hastaSecimi.getSelectionModel().getSelectedIndex();
        if (oncekiSira >= 0 && oncekiSira < adaylar.size()) {
            oncekiAday = adaylar.get(oncekiSira);
        }
        hastaSecimi.getItems().clear();
        adaylar = new ArrayList<Basvuru>();
        try {
            adaylar = getYonetim().listele(Durum.MUAYENEDE);
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        for (int i = 0; i < adaylar.size(); i++) {
            Basvuru basvuru = adaylar.get(i);
            hastaSecimi.getItems().add(basvuru.getProtokolNo() + Bicim.AYRAC + TakipMetinleri.tabloAdi(basvuru.getHasta()));
        }
        if (oncekiAday != null && adaylar.indexOf(oncekiAday) >= 0) {
            hastaSecimi.getSelectionModel().select(adaylar.indexOf(oncekiAday));
        }
        if (adaylar.isEmpty()) {
            adayBilgisi.setText("Muayenede hasta yok. Doktor hastayı Muayene ekranında çağırınca burada görünür.");
        }
        else {
            adayBilgisi.setText(adaylar.size() + " hasta muayenede; liste bekleme sırasıyla dizilidir.");
        }
    }
}
