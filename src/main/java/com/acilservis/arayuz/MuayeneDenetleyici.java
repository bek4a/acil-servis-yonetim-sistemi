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
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/*
 * DOSYA  : MuayeneDenetleyici.java
 * GÖREVİ : "Muayene" ekranının denetleyicisidir. Doktor sıradaki hastayı çağırır; kendi
 *          muayenesindeki ve gözlemdeki hastalardan birini seçip tanı notunu yazar ve karar
 *          verir: gözleme al (ilk boş yatak ya da seçilen yatak), taburcu et, sevk et,
 *          servise yatır. Son değişikliği geri alabilir.
 * KAVRAM : Tek dinleyiciyle olay kaynağını saptama -> üç karar düğmesi aynı metoda bağlıdır;
 *          hangisine basıldığı olay.getSource() ile anlaşılır          Slide05 s.25
 * KAVRAM : Aşırı yüklenmiş metotlar -> yatakAta(protokolNo) ilk boş yatağı, yatakAta(protokolNo,
 *          yatakNo) seçilen yatağı kullanır                            Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Cloneable ile geri alma -> çekirdek her değişiklikten önce başvurunun clone()
 *          kopyasını saklar; geriAl o kopyayı geri yükler               Slide04 s.29-33
 * KAVRAM : Çoklu catch; özel türler genel türden (AcilServisHatasi) önce   Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : equals -> listede aynı başvuruyu bulmak için indexOf, Basvuru.equals'ı kullanır  Slide02 s.41-42
 * KAVRAM : Anonim iç sınıf dinleyici -> listede seçim değişince         Slide05 s.23-24
 * KAVRAM : toString -> VitalBulgu nesnesi kendini tek satırda yazar      Slide02 s.27-28
 * SLAYT DIŞI: ListView, ComboBox, TextArea (nedeni muayene.fxml'de), ChangeListener (nedeni
 *          TriyajDenetleyici'de).
 * İLİŞKİ : muayene.fxml (görünüm), AcilServisYonetimi (siradakiHastayiCagir, listele,
 *          yatakAta, basvuruKapat, geriAl, getYataklar), Basvuru, Durum, Triyaj, Bicim
 * NEDEN  : Taburcu edilen hasta "Hastalarım" listesinden çıkar. Kart yine de o hastayı
 *          göstermeye devam eder; böylece doktor yanlış bir kararı hemen "Son değişikliği
 *          geri al" ile düzeltebilir.
 */
public class MuayeneDenetleyici extends EkranDenetleyici {

    /** Yatak seçiminin ilk seçeneği: çekirdek ilk boş yatağı kendisi bulur. */
    private static final String ILK_BOS_YATAK = "İlk boş yatak";

    @FXML
    private Label siraBilgisi;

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

    @FXML
    private Label hastaAdi;

    @FXML
    private Label triyajEtiketi;

    @FXML
    private Label durumEtiketi;

    @FXML
    private Label protokolBilgisi;

    @FXML
    private Label tcNo;

    @FXML
    private Label yasKan;

    @FXML
    private Label sikayet;

    @FXML
    private Label alerji;

    @FXML
    private Label vitalBulgular;

    @FXML
    private TextArea taniNotu;

    @FXML
    private HBox gozlemSatiri;

    @FXML
    private ComboBox<String> yatakSecimi;

    @FXML
    private Label bosYatakBilgisi;

    @FXML
    private HBox kararSatiri;

    @FXML
    private Button taburcuDugmesi;

    @FXML
    private Button sevkDugmesi;

    @FXML
    private Button yatisDugmesi;

    @FXML
    private Button geriAlDugmesi;

    /** Listede görünen başvurular, listeyle aynı sırada. */
    private ArrayList<Basvuru> hastalarim = new ArrayList<Basvuru>();

    /** Kartta gösterilen başvuru; hiçbiri gösterilmiyorsa null. Kapanmış olabilir (geri alma için). */
    private Basvuru seciliBasvuru;

    /**
     * Yatak seçimindeki seçeneklerin yatak numaraları, seçeneklerle aynı sırada.
     * 0, "İlk boş yatak" seçeneğidir.
     */
    private ArrayList<Integer> yatakNumaralari = new ArrayList<Integer>();

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) listede seçim değişince haber veren dinleyici eklenir,
     *   2) muayene sırasının bilgisi ve doktorun hastaları çekirdekten alınıp yazılır.
     */
    @FXML
    public void initialize() {
        // Anonim iç sınıf dinleyici (Slide05 s.23-24). Seçim fareyle de klavyeyle de değişebilir.
        hastaListesi.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: listede seçim değişince çağrılır; seçilen başvuru kartiGoster ile sağdaki
             * karta yazılır. Liste yenilenirken seçim kalkarsa (-1) kart boşaltılır.
             *
             * @param deger    değişen özellik (seçili satırın sırası)
             * @param eskiSira önceki seçili sıra
             * @param yeniSira yeni seçili sıra; seçim yoksa -1
             */
            @Override
            public void changed(ObservableValue<? extends Number> deger, Number eskiSira, Number yeniSira) {
                int sira = yeniSira.intValue();
                if (sira >= 0 && sira < hastalarim.size()) {
                    kartiGoster(hastalarim.get(sira));
                }
                else {
                    kartiGoster(null);
                }
            }
        });
        siraBilgisiniYaz();
        listeyiYenile(null);
    }

    /**
     * AKIŞ: "Sıradaki hastayı çağır" düğmesine basılınca
     *   1) AcilServisYonetimi.siradakiHastayiCagir() çağrılır; çekirdek oturumdakinin doktor
     *      olduğunu denetler, muayene bekleyenleri Basvuru.compareTo ile sıralar (önce triyaj
     *      düzeyi, sonra geliş zamanı), ilkini Basvuru.muayeneyeAl ile bu doktora verir,
     *      geri alma için önceki halin kopyasını saklar ve dosyalara yazar,
     *   2) sıra bilgisi ve "Hastalarım" listesi yenilenir; çağrılan hasta listede seçilir,
     *      kartı sağda açılır,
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
            mesajYaz(cagriSonucu, "Muayeneye alındı: protokol " + cagrilan.getProtokolNo() + ", "
                    + cagrilan.getHasta().getAdSoyad() + " (" + Triyaj.adiniVer(cagrilan.getTriyajKodu()) + ").", false);
        }
        catch (KayitBulunamadiHatasi ex) {
            // Sıranın boş olması hata değildir; yalnızca bilgi verilir.
            mesajYaz(cagriSonucu, ex.getMessage() + ". Triyajı yapılan hastalar sıraya girince çağrılabilir.", false);
        }
        catch (YetkisizIslemHatasi ex) {
            mesajYaz(cagriSonucu, ex.getMessage() + ".", true);
        }
        catch (VeriDosyasiHatasi ex) {
            mesajYaz(cagriSonucu, "Çağrı dosyaya yazılamadı: " + ex.getMessage(), true);
        }
        catch (AcilServisHatasi ex) {
            mesajYaz(cagriSonucu, ex.getMessage(), true);
        }
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca
     *   1) sıra bilgisi yeniden alınır,
     *   2) "Hastalarım" listesi yeniden kurulur; kartta gösterilen hasta listede kaldıysa
     *      seçili kalır.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        siraBilgisiniYaz();
        listeyiYenile(seciliBasvuru);
        mesajTemizle();
        mesajYaz(cagriSonucu, "", false);
    }

    /**
     * AKIŞ: "Gözleme al" düğmesine basılınca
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
        int sira = yatakSecimi.getSelectionModel().getSelectedIndex();
        int secilenYatak = 0;
        if (sira > 0 && sira < yatakNumaralari.size()) {
            secilenYatak = yatakNumaralari.get(sira);
        }
        try {
            int protokol = seciliBasvuru.getProtokolNo();
            int yatakNo;
            if (secilenYatak == 0) {
                yatakNo = getYonetim().yatakAta(protokol);
            }
            else {
                getYonetim().yatakAta(protokol, secilenYatak);
                yatakNo = secilenYatak;
            }
            Basvuru basvuru = seciliBasvuru;
            listeyiYenile(basvuru);
            basariGoster(basvuru.getHasta().getAdSoyad() + " gözleme alındı: " + yatakNo
                    + " numaralı yatak. Gözlem bitince çıkış kararını buradan verin.");
        }
        catch (YatakDoluHatasi ex) {
            hataGoster(ex.getMessage() + ". Başka bir yatak seçin ya da Yataklar ekranına bakın.");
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
            hataGoster("Gözlem dosyaya yazılamadı: " + ex.getMessage());
        }
        catch (AcilServisHatasi ex) {
            hataGoster(ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Taburcu et", "Sevk et" ya da "Servise yatır" düğmesine basılınca
     *   1) olay.getSource() hangi düğmeye basıldığını verir; ona göre çıkış durumu
     *      Durum.TABURCU, Durum.SEVK ya da Durum.YATIS seçilir (Slide05 s.25),
     *   2) AcilServisYonetimi.basvuruKapat(protokolNo, durum, tanıNotu) çağrılır; çekirdek
     *      Basvuru.kapat ile tanı notunun boş olmadığını ve hastanın muayene edildiğini
     *      denetler, hasta yataktaysa yatağı boşaltır, dosyalara yazar,
     *   3) başarılıysa hasta listeden çıkar ama kartı açık kalır (geri alınabilsin diye);
     *      tanı notu boşsa alan kırmızı çerçeveyle işaretlenir.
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
        int cikisDurumu;
        // "==": aynı düğme NESNESİ mi diye bakılır (Slide02 s.41-42).
        if (olay.getSource() == taburcuDugmesi) {
            cikisDurumu = Durum.TABURCU;
        }
        else if (olay.getSource() == sevkDugmesi) {
            cikisDurumu = Durum.SEVK;
        }
        else {
            cikisDurumu = Durum.YATIS;
        }
        Basvuru basvuru = seciliBasvuru;
        int yatakNo = basvuru.getYatakNo();
        try {
            getYonetim().basvuruKapat(basvuru.getProtokolNo(), cikisDurumu, taniNotu.getText());
            listeyiYenile(basvuru);
            String yatakBilgisi = "";
            if (yatakNo != 0) {
                yatakBilgisi = " " + yatakNo + " numaralı yatak boşaldı.";
            }
            basariGoster("Protokol " + basvuru.getProtokolNo() + ", " + basvuru.getHasta().getAdSoyad() + ": "
                    + Durum.adiniVer(cikisDurumu) + "." + yatakBilgisi
                    + " Yanlışsa \"Son değişikliği geri al\" ile düzeltebilirsiniz.");
        }
        catch (GecersizVeriHatasi ex) {
            if ("Tanı notu".equals(ex.getAlanAdi())) {
                alanIsaretle(taniNotu, true);
                taniNotu.requestFocus();
            }
            hataGoster(ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Listeyi yenileyin.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Karar dosyaya yazılamadı: " + ex.getMessage());
        }
        catch (AcilServisHatasi ex) {
            hataGoster(ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Son değişikliği geri al" düğmesine basılınca
     *   1) kartta hasta yoksa söylenir,
     *   2) AcilServisYonetimi.geriAl(protokolNo) çağrılır. Çekirdek her değişiklikten ÖNCE
     *      başvurunun clone() ile bir kopyasını almıştı (Basvuru, Cloneable arayüzünü uygular;
     *      clone tarih alanlarını da ayrıca kopyalar, yani derin kopyadır). geriAl bu
     *      başvurunun en son kopyasını bulur, değişikliği yapan işlemin yetkisini denetler,
     *      hasta yataktaysa çıkarır, kopyadaki değerleri Basvuru.geriYukle ile geri yükler
     *      ve gerekirse hastayı eski yatağına koyar,
     *   3) başarılıysa liste ve kart yeni durumla yenilenir; geri alınacak değişiklik yoksa
     *      (KayitBulunamadiHatasi) ya da eski yatak doluysa (YatakDoluHatasi) mesaj yazılır.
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
            hataGoster(ex.getMessage() + ".");
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Geri alma dosyaya yazılamadı: " + ex.getMessage());
        }
        catch (AcilServisHatasi ex) {
            hataGoster(ex.getMessage());
        }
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

    // ================================================================== yardımcı metotlar

    /**
     * Muayene sırasında kaç hastanın beklediğini ve en öncelikli olanın düzeyini yazar.
     */
    private void siraBilgisiniYaz() {
        try {
            // listele(durum) sıralı döndürür; ilk eleman sıradaki hastadır.
            ArrayList<Basvuru> sira = getYonetim().listele(Durum.MUAYENE_BEKLIYOR);
            if (sira.isEmpty()) {
                siraBilgisi.setText("Muayene bekleyen hasta yok");
            }
            else {
                Basvuru ilk = sira.get(0);
                siraBilgisi.setText(sira.size() + " hasta bekliyor · sıradaki: "
                        + Triyaj.adiniVer(ilk.getTriyajKodu()) + ", " + ilk.beklemeDakikasi() + " dk'dır bekliyor");
            }
        }
        catch (YetkisizIslemHatasi ex) {
            siraBilgisi.setText(ex.getMessage());
        }
    }

    /**
     * Oturumdaki doktorun muayenedeki ve gözlemdeki hastalarını listeye yazar.
     * AKIŞ:
     *   1) listele(MUAYENEDE) ve listele(GOZLEMDE) sonuçlarından doktoru oturumdaki
     *      personel olanlar alınır,
     *   2) her başvuru için iki satırlık metin listeye eklenir,
     *   3) gösterilecek başvuru listede varsa seçilir (dinleyici kartı açar); listede yoksa
     *      (ör. az önce taburcu edildi) kart yine onu gösterir; null ise kart boşalır.
     *
     * @param gosterilecek yenilemeden sonra kartta gösterilecek başvuru; yoksa null
     */
    private void listeyiYenile(Basvuru gosterilecek) {
        hastaListesi.getItems().clear();
        hastalarim = new ArrayList<Basvuru>();
        Personel doktor = getYonetim().getAktifPersonel();
        try {
            ArrayList<Basvuru> muayenedekiler = getYonetim().listele(Durum.MUAYENEDE);
            ArrayList<Basvuru> gozlemdekiler = getYonetim().listele(Durum.GOZLEMDE);
            doktorunkileriEkle(muayenedekiler, doktor);
            doktorunkileriEkle(gozlemdekiler, doktor);
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        for (int i = 0; i < hastalarim.size(); i++) {
            Basvuru basvuru = hastalarim.get(i);
            // "\n" satır sonudur; liste hücresi metni iki satır halinde gösterir.
            hastaListesi.getItems().add(basvuru.getHasta().getAdSoyad() + "\n"
                    + "Protokol " + basvuru.getProtokolNo() + " · " + durumMetni(basvuru));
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
        else {
            kartiGoster(gosterilecek);
        }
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
     * Seçilen başvurunun bilgilerini karta yazar ve hangi kararların verilebileceğine göre
     * düğmeleri açar ya da kapatır.
     *
     * @param basvuru gösterilecek başvuru; null ise kart kapanır
     */
    private void kartiGoster(Basvuru basvuru) {
        // Aynı başvuru yeniden gösteriliyorsa (ör. geri almadan sonra) doktorun yazdığı not
        // silinmesin diye önceki seçim hatırlanır.
        boolean ayniBasvuru = basvuru != null && basvuru.equals(seciliBasvuru);
        seciliBasvuru = basvuru;
        alanIsaretle(taniNotu, false);
        boolean var = basvuru != null;
        secimYok.setVisible(!var);
        secimYok.setManaged(!var);
        hastaKarti.setVisible(var);
        hastaKarti.setManaged(var);
        geriAlDugmesi.setDisable(!var);
        if (!var) {
            return;
        }
        Hasta hasta = basvuru.getHasta();
        hastaAdi.setText(hasta.getAdSoyad());
        triyajEtiketi.setText(Triyaj.adiniVer(basvuru.getTriyajKodu()));
        triyajEtiketi.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
        triyajEtiketi.getStyleClass().add(Bicim.triyajSinifi(basvuru.getTriyajKodu()));
        durumEtiketi.setText(durumMetni(basvuru));
        protokolBilgisi.setText("Protokol " + basvuru.getProtokolNo() + " · "
                + Bicim.gelisSekliAdi(basvuru.getGelisSekli()) + " · geliş "
                + Bicim.saatDakikaMetni(basvuru.getGelisZamani()));

        tcNo.setText(hasta.getTcNo());
        String yas = "yaşı bilinmiyor";
        if (hasta.yasHesapla() >= 0) {
            yas = hasta.yasHesapla() + " yaş";
        }
        yasKan.setText(yas + ", " + hasta.getKanGrubu());
        sikayet.setText(basvuru.getSikayet());
        if (hasta.getAlerjiNotu().isEmpty()) {
            alerji.setText("Bilinen alerji yok");
        }
        else {
            alerji.setText(hasta.getAlerjiNotu());
        }
        // VitalBulgu.toString() override edilmiştir: "Ateş 38.6 °C, nabız 112, ..." (Slide02 s.27-28)
        if (basvuru.getVitalBulgu() == null) {
            vitalBulgular.setText("Ölçüm yok (gözlemle triyaj)");
        }
        else {
            vitalBulgular.setText(basvuru.getVitalBulgu().toString());
        }
        // Kayıtta not varsa o gösterilir. Not yoksa ve aynı hasta yeniden gösteriliyorsa alandaki
        // yazı korunur: geri alma tanı notunu da eski haline (boş) döndürür, ama doktorun yazdığı
        // not bir sonraki karar için yeniden gerekir.
        if (!basvuru.getTaniNotu().isEmpty() || !ayniBasvuru) {
            taniNotu.setText(basvuru.getTaniNotu());
        }

        int durum = basvuru.getDurum();
        boolean muayenede = durum == Durum.MUAYENEDE;
        boolean kararVerilebilir = muayenede || durum == Durum.GOZLEMDE;
        // Gözleme yalnızca muayenedeki hasta alınır; çıkış kararı muayenedeki ya da gözlemdeki
        // hastaya verilir (Basvuru.gozlemeAl ve Basvuru.kapat'taki kurallar).
        gozlemSatiri.setDisable(!muayenede);
        kararSatiri.setDisable(!kararVerilebilir);
        taniNotu.setEditable(kararVerilebilir);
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
        if (bosSayisi == 0) {
            bosYatakBilgisi.setText("Boş yatak yok");
        }
        else {
            bosYatakBilgisi.setText(bosSayisi + " boş yatak");
        }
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
