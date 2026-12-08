package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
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
 *          Doluluğu Oran nesnesiyle gösterir.
 * KAVRAM : Nesne dizisi -> yataklar Yatak[] dizisinde gelir; for döngüsü her eleman için bir
 *          kart üretir; dizinin indisi 0'dan, yatak numarası 1'den başlar  Slide01 s.70-73
 * KAVRAM : Referans alan ve null -> boş yatağın getBasvuru() değeri null'dır  Slide01 s.28-31
 * KAVRAM : Anonim iç sınıf dinleyici -> her yatak kartının olayı        Slide05 s.23-24
 * KAVRAM : Soyut sınıftan türeyen sınıf -> Oran, Number'dan türer; doubleValue() çubuğa,
 *          toString() etikete verilir                                   Slide04 s.4-10, Slide02 s.27-28
 * KAVRAM : Aşırı yüklenmiş metot -> yatakAta(protokolNo, yatakNo)       Slide02 s.24-26
 * KAVRAM : Çoklu catch -> çekirdeğin attığı her istisna türü kendi bloğunda yakalanır
 *          (genel AcilServisHatasi bloğu neden yok: EkranDenetleyici'deki NEDEN)
 *                                                                      Slide03 s.18-19, NYP_4 s.4
 * SLAYT DIŞI: TilePane, ComboBox, ProgressBar (nedeni yatak.fxml'de); Region ve Priority
 *          (kart içinde yazıları iki yana yaslamak için); initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yatak.fxml (görünüm), AcilServisYonetimi (getYataklar, yatakDolulugu, listele,
 *          yatakAta, yatakBosalt), Yatak, Basvuru, Oran, Bicim
 * NEDEN  : Kartlar FXML'e tek tek yazılmadı: yatak sayısı çekirdekteki YATAK_SAYISI
 *          sabitinden gelir. Sayı değişirse ekran kendiliğinden uyar.
 *          Ekran Yatak nesnelerini yalnızca OKUR; yerleştirme ve boşaltma her zaman
 *          AcilServisYonetimi üzerinden yapılır (yetki, geri alma ve kayıt orada).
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
    private Label yatanBilgisi;

    /** Son okunan yatak dizisi (sığ kopya; yalnızca okunur). */
    private Yatak[] yataklar = new Yatak[0];

    /** Izgaradaki kartlar; i. kart yataklar[i]'yi gösterir. */
    private ArrayList<Button> yatakKartlari = new ArrayList<Button>();

    /** Seçili yatağın numarası; seçim yoksa 0. */
    private int seciliYatakNo = 0;

    /** Yerleştirme seçeneğindeki başvurular, seçeneklerle aynı sırada. */
    private ArrayList<Basvuru> adaylar = new ArrayList<Basvuru>();

    /** FXML yüklendikten sonra JavaFX tarafından çağrılır; ızgara ilk kez kurulur. */
    @FXML
    public void initialize() {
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
            basariGoster(basvuru.getHasta().getAdSoyad() + " " + seciliYatakNo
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
            hataGoster("Yatak bilgisi dosyaya yazılamadı: " + ex.getMessage());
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
            basariGoster(bosalan + " numaralı yatak boşaltıldı. " + cikan.getHasta().getAdSoyad()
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
            hataGoster("Yatak bilgisi dosyaya yazılamadı: " + ex.getMessage());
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
     * Dolu yatağın kartına hastanın adını, triyaj düzeyini ve protokol bilgisini ekler.
     *
     * @param icerik  kartın yazılarını taşıyan kutu
     * @param durum   üst satırdaki durum etiketi
     * @param basvuru yataktaki başvuru
     */
    private void doluIcerikEkle(VBox icerik, Label durum, Basvuru basvuru) {
        durum.setText("Dolu");
        durum.getStyleClass().add("yatak-dolu-etiketi");
        Label hasta = new Label(basvuru.getHasta().getAdSoyad());
        hasta.getStyleClass().add("yatak-hasta");
        // Kart dar olduğu için düzey adı iki satırdır: "Kırmızı" ve "kategori 2" (Triyaj
        // ekranındaki düzey düğmeleri de böyle yazılır).
        Label triyaj = new Label(Bicim.ikiSatirliDuzeyAdi(basvuru.getTriyajKodu()));
        triyaj.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        Label bilgi = new Label("Protokol " + basvuru.getProtokolNo() + " · " + basvuru.beklemeDakikasi() + " dk");
        bilgi.getStyleClass().add("ipucu");
        icerik.getChildren().addAll(hasta, triyaj, bilgi);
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
            Basvuru basvuru = yatak.getBasvuru();
            doluYatakBasligi.setText("Yatak " + yatakNo + " · dolu");
            yatanHasta.setText(basvuru.getHasta().getAdSoyad() + ", " + basvuru.getSikayet());
            yatanTriyaj.setText(Triyaj.adiniVer(basvuru.getTriyajKodu()));
            yatanTriyaj.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
            yatanTriyaj.getStyleClass().add(Bicim.triyajSinifi(basvuru.getTriyajKodu()));
            String doktor = "doktor atanmadı";
            if (basvuru.getDoktor() != null) {
                doktor = basvuru.getDoktor().getAdSoyad();
            }
            yatanBilgisi.setText("Protokol " + basvuru.getProtokolNo() + " · " + doktor);
        }
    }

    /**
     * Yerleştirme listesini muayenedeki hastalarla doldurur. Gözleme yalnızca muayenedeki
     * hasta alınabilir (Basvuru.gozlemeAl kuralı).
     */
    private void adaylariDoldur() {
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
            hastaSecimi.getItems().add(basvuru.getProtokolNo() + " · " + basvuru.getHasta().getAdSoyad());
        }
        if (adaylar.isEmpty()) {
            adayBilgisi.setText("Muayenede hasta yok. Doktor hastayı Muayene ekranında çağırınca burada görünür.");
        }
        else {
            adayBilgisi.setText(adaylar.size() + " hasta muayenede; liste bekleme sırasıyla dizilidir.");
        }
    }
}
