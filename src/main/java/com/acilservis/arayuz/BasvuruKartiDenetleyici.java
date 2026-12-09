package com.acilservis.arayuz;

import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : BasvuruKartiDenetleyici.java
 * GÖREVİ : "Hasta kartı"nın denetleyicisidir. Bekleme listesinde seçilen ve Muayene ekranında
 *          açılan başvuruyu aynı biçimde gösterir: kimlik (kimliği bilinmeyen hastada geçici
 *          numara, yaklaşık yaş, cinsiyet ve ayırt edici not), alerji uyarısı (bilinen alerjide
 *          gözden kaçmayan bant), triyaja ve muayeneye kadar geçen süre ("bilinmiyor" dahil), Ek-4
 *          süre hedefinin durumu (bekleyende aşıldıysa "SÜRE HEDEFİ AŞILDI" işareti), hasta geçmişinin özeti. "Hasta geçmişi" düğmesi geçmiş
 *          penceresini açar (BasvuruGecmisiDenetleyici).
 * KAVRAM : fx:id alanları ve onAction olay metodu                       NYP_JavaFx s.30-35
 * KAVRAM : Kapsülleme -> kartta gösterilen başvuru private alanda; dışarıya goster(),
 *          getBasvuru() ve gecmisiAc() açılır                             Slide01 s.47-54
 * KAVRAM : Referans ve null -> doktor atanmamışsa getDoktor() null döner  Slide01 s.28-31
 * KAVRAM : instanceof -> kimliği bilinmeyen hastanın ek bilgisi           Slide02 s.37
 * KAVRAM : Çoklu catch                                                   Slide03 s.18-19
 * SLAYT DIŞI: GridPane (nedeni basvuru-karti.fxml'de); Tooltip (işaretin üstüne gelince tam cümle). Bu denetleyici EkranDenetleyici'den
 *          türemez: bir ekran değil, ekranın bir parçasıdır (ana pencere onu açmaz, yenilemez).
 *          İşaret ve gizleme için EkranDenetleyici'nin static yardımcıları kullanılır.
 * İLİŞKİ : basvuru-karti.fxml (görünüm), BeklemeDenetleyici ve MuayeneDenetleyici (fx:include ile
 *          kartı içlerine alır, goster(basvuru) çağırır), AcilServisYonetimi (alerjiUyarisiVer,
 *          hastaGecmisi, sonCikistanBeriDakika), Bicim ve TakipMetinleri (metinler),
 *          BasvuruGecmisiDenetleyici (geçmiş penceresi).
 * NEDEN  : Kart iki ekranda aynıdır; ayrı bir FXML ve denetleyici olunca iki ekranın kodu da
 *          kısalır, kimliği bilinmeyen hasta ya da alerji iki yerde ayrı ayrı unutulmaz.
 * NEDEN  : Alerji bandı yalnızca bilinen bir alerji varsa görünür (Bicim.alerjiBandiGerekirMi).
 *          "Sorulmadı" ya da "öğrenilemedi" de çekirdeğin cümlesiyle "Alerji" satırında yazar;
 *          band her hastada görünseydi gözden kaçmaya başlardı.
 */
public class BasvuruKartiDenetleyici {

    @FXML
    private Label hastaAdi;

    @FXML
    private Label triyajEtiketi;

    @FXML
    private Label durumEtiketi;

    @FXML
    private Label gelisEtiketi;

    @FXML
    private Label protokolBilgisi;

    @FXML
    private HBox alerjiBandi;

    @FXML
    private Label alerjiBantMetni;

    @FXML
    private Label hedefIsareti;

    @FXML
    private Label kimlik;

    @FXML
    private HBox tanimaSatiri;

    @FXML
    private Label tanimaNotu;

    @FXML
    private Label yasKan;

    @FXML
    private Label sikayet;

    @FXML
    private Label alerji;

    @FXML
    private Label vital;

    @FXML
    private Label triyajaKadar;

    @FXML
    private Label muayeneyeKadar;

    @FXML
    private Label sureHedefi;

    @FXML
    private Label doktorAdi;

    @FXML
    private Label doktor;

    @FXML
    private Label yatakAdi;

    @FXML
    private Label yatak;

    @FXML
    private Label gecmisOzeti;

    @FXML
    private Button gecmisDugmesi;

    /** Kartta gösterilen başvuru; hiçbiri gösterilmiyorsa null. */
    private Basvuru basvuru;

    /**
     * Kartın "Doktor" ve "Yatak" satırını gizler; Muayene ekranı initialize'da bir kez çağırır.
     * Orada doktor her zaman oturumdaki doktordur, yatak da soldaki "Hastalarım" listesinde yazar.
     * Satır gizlenince karar düğmeleri 1280x800 pencerede kaydırmadan görünür (alerji bandı olsa da).
     * Bekleme listesi bu metodu çağırmaz; orada kart tam görünür.
     */
    public void kisaGorunumYap() {
        Label[] satir = {doktorAdi, doktor, yatakAdi, yatak};
        for (int i = 0; i < satir.length; i++) {
            EkranDenetleyici.gosterGizle(satir[i], false);
        }
    }

    /** @return kartta gösterilen başvuru; yoksa null */
    public Basvuru getBasvuru() {
        return basvuru;
    }

    /**
     * Başvuruyu kartta gösterir. Süreler "şimdi"ye göre yeniden hesaplanır; bu yüzden ekranın
     * zamanlayıcısı kartı aynı başvuruyla yeniden çağırabilir.
     * AKIŞ:
     *   1) başlık (ad, triyaj, durum, geliş şekli, protokol) yazılır,
     *   2) alerji satırı ve bandı (çekirdeğin alerjiUyarisiVer metniyle), aşılan süre hedefinin işareti,
     *   3) bilgi satırları ve süreler yazılır,
     *   4) hasta geçmişinin özeti çekirdekten alınır.
     *
     * @param gosterilecek gösterilecek başvuru (null olamaz)
     */
    public void goster(Basvuru gosterilecek) {
        basvuru = gosterilecek;
        Date simdi = new Date();
        basligiYaz(gosterilecek);
        alerjiyiYaz(gosterilecek);
        hedefIsaretiniYaz(gosterilecek, simdi);
        bilgileriYaz(gosterilecek, simdi);
        gecmisiYaz(gosterilecek);
    }

    /**
     * AKIŞ: "Hasta geçmişi" düğmesine basılınca gecmisiAc() çağrılır:
     *   1) BasvuruGecmisiDenetleyici.ac basvuru-gecmisi.fxml'i alt pencerede açar,
     *   2) pencere AcilServisYonetimi.hastaGecmisi ile hastanın bütün başvurularını (en yeni önce)
     *      ve bu başvurunun triyaj geçmişini gösterir; Esc ya da "Kapat" pencereyi kapatır.
     * FXML'deki onAction="#onGecmisClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGecmisClick() {
        gecmisiAc();
    }

    /**
     * Kartta gösterilen başvurunun hasta geçmişi penceresini açar (Bekleme listesinde tabloda
     * Enter de bunu çağırır). Kart boşsa bir şey yapmaz.
     */
    public void gecmisiAc() {
        if (basvuru != null) {
            BasvuruGecmisiDenetleyici.ac(gecmisDugmesi, basvuru);
        }
    }

    // ================================================================== yardımcı metotlar

    /**
     * Başlık satırını yazar: ad, triyaj düzeyi (renk ve yazılı ad birlikte), durum, geliş şekli.
     *
     * @param b gösterilecek başvuru
     */
    private void basligiYaz(Basvuru b) {
        Hasta hasta = b.getHasta();
        if (hasta instanceof KimligiBilinmeyenHasta) {
            hastaAdi.setText("Kimliği bilinmiyor");
        }
        else {
            hastaAdi.setText(hasta.getAdSoyad());
        }
        triyajEtiketi.setText(Bicim.kisaDuzeyAdi(b.getTriyajKodu()));
        triyajEtiketi.getStyleClass().removeAll("triyaj-kirmizi", "triyaj-sari", "triyaj-yesil", "triyaj-yok");
        triyajEtiketi.getStyleClass().add(Bicim.triyajSinifi(b.getTriyajKodu()));
        durumEtiketi.setText(Durum.adiniVer(b.getDurum()));
        EkranDenetleyici.gosterGizle(gelisEtiketi, b.getGelisSekli() == Basvuru.AMBULANS);
        protokolBilgisi.setText("Protokol " + b.getProtokolNo() + Bicim.AYRAC + "geliş "
                + Bicim.saatDakikaMetni(b.getGelisZamani()));
    }

    /**
     * Alerji satırını ve (bilinen alerji varsa) alerji bandını yazar. Metin çekirdeğin
     * alerjiUyarisiVer metodundan gelir: her ekran aynı cümleyi gösterir.
     *
     * @param b gösterilecek başvuru
     */
    private void alerjiyiYaz(Basvuru b) {
        String uyari;
        try {
            uyari = Oturum.getYonetim().alerjiUyarisiVer(b.getProtokolNo());
        }
        catch (KayitBulunamadiHatasi ex) {
            // Başvuru bu arada bulunamazsa (beklenmez) hastanın kendi metni kullanılır.
            uyari = Bicim.alerjiOzeti(b.getHasta());
        }
        catch (YetkisizIslemHatasi ex) {
            uyari = Bicim.alerjiOzeti(b.getHasta());
        }
        alerji.setText(uyari);
        boolean bant = Bicim.alerjiBandiGerekirMi(b.getHasta());
        EkranDenetleyici.gosterGizle(alerjiBandi, bant);
        alerjiBantMetni.setText(uyari + ". İlaç ve tedavi kararından önce dikkate alın.");
    }

    /**
     * Süre hedefi aşılmış BEKLEYEN başvuruda "Süre hedefi" satırının başına işaret koyar. Muayeneye
     * alınmış hastada hedefin durumu satırın metninde yazar ("hedef aşıldı: ... muayeneye alındı").
     *
     * @param b     gösterilecek başvuru
     * @param simdi sürenin hesaplanacağı an
     */
    private void hedefIsaretiniYaz(Basvuru b, Date simdi) {
        boolean bekliyor = b.getDurum() == Durum.MUAYENE_BEKLIYOR;
        boolean goster = bekliyor && b.hedefAsildiMi(simdi);
        EkranDenetleyici.gosterGizle(hedefIsareti, goster);
        if (goster) {
            hedefIsareti.setTooltip(new Tooltip(TakipMetinleri.hedefAsimMetni(b, simdi) + ". "
                    + TakipMetinleri.GELISTEN_OLCULUR));
        }
    }

    /**
     * Bilgi satırlarını yazar: kimlik, yaş ve kan, şikâyet, vital, süreler, doktor ve yatak.
     *
     * @param b     gösterilecek başvuru
     * @param simdi sürenin hesaplanacağı an
     */
    private void bilgileriYaz(Basvuru b, Date simdi) {
        Hasta hasta = b.getHasta();
        // Kimliği bilinmeyen hastada T.C. numarası yoktur: geçici numara yazılır; yaklaşık yaş,
        // cinsiyet ve ayırt edici not "Tanıma notu" satırında görünür (öbür hastada satır gizli).
        kimlik.setText(Bicim.kimlikNoMetni(hasta));
        String not = Bicim.kimligiBilinmeyenNotu(hasta);
        tanimaNotu.setText(not);
        EkranDenetleyici.gosterGizle(tanimaSatiri, !not.isEmpty());
        yasKan.setText(Bicim.yasKanMetni(hasta));
        sikayet.setText(b.getSikayet());
        vital.setText(Bicim.vitalMetni(b.getVitalBulgu()));
        // SURE_YOK (henüz triyaj ya da muayene yok) Bicim.dakikaMetni'nde "bilinmiyor" olur.
        triyajaKadar.setText(Bicim.dakikaMetni(b.triyajaKadarDakika()));
        muayeneyeKadar.setText(Bicim.dakikaMetni(b.muayeneyeKadarDakika()));
        sureHedefi.setText(TakipMetinleri.sureHedefiDurumu(b, simdi));
        if (b.getDoktor() == null) {
            doktor.setText("Henüz muayeneye alınmadı");
        }
        else {
            doktor.setText(b.getDoktor().getAdSoyad());
        }
        if (b.getYatakNo() == 0) {
            yatak.setText("yok");
        }
        else {
            yatak.setText("Yatak " + b.getYatakNo());
        }
    }

    /**
     * Hasta geçmişinin özetini yazar: bu başvuru dışında kaç başvurusu var, son çıkıştan bu
     * yana ne kadar zaman geçti.
     *
     * @param b gösterilecek başvuru
     */
    private void gecmisiYaz(Basvuru b) {
        AcilServisYonetimi yonetim = Oturum.getYonetim();
        try {
            ArrayList<Basvuru> gecmis = yonetim.hastaGecmisi(b.getHasta());
            long sonCikis = yonetim.sonCikistanBeriDakika(b.getHasta());
            gecmisOzeti.setText(TakipMetinleri.gecmisOzeti(TakipMetinleri.oncekiBasvuruSayisi(gecmis, b), sonCikis));
        }
        catch (YetkisizIslemHatasi ex) {
            gecmisOzeti.setText(ex.getMessage());
        }
    }
}
