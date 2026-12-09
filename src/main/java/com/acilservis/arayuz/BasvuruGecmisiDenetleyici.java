package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.ArrayList;

/*
 * DOSYA  : BasvuruGecmisiDenetleyici.java
 * GÖREVİ : Hasta kartından açılan "Hasta geçmişi" penceresinin denetleyicisidir. Kartın
 *          "Hasta geçmişi" düğmesiyle (ya da Bekleme listesinde Enter ile) açılır ve yalnızca okur:
 *          1) açık başvurunun triyaj geçmişi (Basvuru.getTriyajGecmisi): saat, seçilen düzey, sistemin
 *             önerisi, yapan, neden; öneriden az acil seçim "öneriden az acil" işaretiyle,
 *          2) hastanın bütün başvuruları (AcilServisYonetimi.hastaGecmisi, en yeni önce) ve son
 *             çıkıştan bu yana geçen süre (sonCikistanBeriDakika).
 * KAVRAM : static metot -> ac() nesne oluşturmadan çağrılır             Slide01 s.41-43
 * KAVRAM : Tür dönüşümü -> AltPencere denetleyiciyi Object olarak verir  Slide02 s.34-36
 * KAVRAM : ArrayList ve klasik for döngüsü (geçmiş sondan başa yürünür)  Slide01 s.81-88
 * KAVRAM : fx:id alanları ve onAction olay metodu                       NYP_JavaFx s.30-35
 * SLAYT DIŞI: GridPane ve ScrollPane (nedeni basvuru-gecmisi.fxml'de); satırlar kodda eklenir çünkü
 *          sayıları hastadan hastaya değişir.
 * İLİŞKİ : basvuru-gecmisi.fxml (görünüm), AltPencere (pencereyi açar, Esc kapatır),
 *          BasvuruKartiDenetleyici (açan), AcilServisYonetimi, Basvuru, TriyajKaydi, Bicim,
 *          TakipMetinleri, EkranDenetleyici.isaretOlustur.
 * NEDEN  : Geçmiş ayrı bir pencerede: Muayene ekranı zaten tanı notu ve kararlarla dolu; geçmiş
 *          oraya eklenseydi ekran 1280x800'e sığmaz, denetleyici de özetlenemeyecek kadar uzardı.
 *          Kayıt ekranının kendi geçmiş penceresi (HastaGecmisiDenetleyici) yalnızca başvuruları
 *          listeler; bu pencere açık başvurunun triyaj geçmişini de gösterir.
 */
public class BasvuruGecmisiDenetleyici {

    /** Sütun başlıkları; tablolar bu dizilerin uzunluğu kadar sütun kullanır. */
    private static final String[] TRIYAJ_BASLIKLARI = {"Saat", "Düzey", "Öneri", "Yapan", "Neden"};
    private static final String[] BASVURU_BASLIKLARI = {"Geliş", "Protokol", "Şikâyet", "Düzey", "Sonuç", "Not"};

    @FXML
    private Label kimlik;

    @FXML
    private Label alerji;

    @FXML
    private Label triyajAciklamasi;

    @FXML
    private GridPane triyajTablosu;

    @FXML
    private Label triyajBos;

    @FXML
    private Label basvuruAciklamasi;

    @FXML
    private GridPane basvuruTablosu;

    @FXML
    private Button kapatDugmesi;

    /**
     * Hasta geçmişi penceresini açar.
     * AKIŞ:
     *   1) AltPencere basvuru-gecmisi.fxml'i yükler; bu sınıfın bir nesnesi oluşur,
     *   2) doldur() kimliği, triyaj geçmişini ve başvuruları yazar,
     *   3) pencere kullanıcı kapatana kadar açık kalır (ekran görüntüsü kipinde beklenmez).
     *
     * @param sahipOge pencerenin üstünde açılacağı ekrandaki bir öğe
     * @param acik     geçmişi istenen hastanın ekranda gösterilen başvurusu
     */
    public static void ac(Node sahipOge, Basvuru acik) {
        try {
            AltPencere pencere = new AltPencere("basvuru-gecmisi.fxml", "Hasta geçmişi", sahipOge);
            BasvuruGecmisiDenetleyici denetleyici = (BasvuruGecmisiDenetleyici) pencere.getDenetleyici();
            denetleyici.doldur(acik);
            pencere.goster();
        }
        catch (IOException ex) {
            System.out.println("Hasta geçmişi penceresi açılamadı: " + ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Kapat" düğmesine (ya da Enter'a, Esc'e) basılınca pencere kapanır; bir şey değişmez.
     * FXML'deki onAction="#onKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKapatClick() {
        kapatDugmesi.getScene().getWindow().hide();
    }

    // ================================================================== yardımcı metotlar

    /**
     * Pencerenin bütün yazılarını doldurur.
     *
     * @param acik ekranda gösterilen başvuru
     */
    private void doldur(Basvuru acik) {
        Hasta hasta = acik.getHasta();
        kimlik.setText(Bicim.kimlikOzeti(hasta));
        alerji.setText(Bicim.alerjiOzeti(hasta));
        if (Bicim.alerjiBandiGerekirMi(hasta)) {
            alerji.getStyleClass().add("uyari-basligi");
        }
        triyajGecmisiniYaz(acik);
        AcilServisYonetimi yonetim = Oturum.getYonetim();
        try {
            basvurulariYaz(yonetim.hastaGecmisi(hasta), acik, yonetim.sonCikistanBeriDakika(hasta));
        }
        catch (YetkisizIslemHatasi ex) {
            basvuruAciklamasi.setText(ex.getMessage());
        }
    }

    /**
     * Açık başvurunun triyaj geçmişini tabloya yazar, en yeni üstte. Geçmişi olmayan başvuruda
     * nedenini söyleyen cümle görünür.
     *
     * @param acik ekranda gösterilen başvuru
     */
    private void triyajGecmisiniYaz(Basvuru acik) {
        ArrayList<TriyajKaydi> kayitlar = acik.getTriyajGecmisi();
        triyajAciklamasi.setText("protokol " + acik.getProtokolNo() + ", en yeni üstte; şimdiki düzey ilk satırdır");
        basliklariEkle(triyajTablosu, TRIYAJ_BASLIKLARI);
        // Liste eskiden yeniye gelir; sondan başa yürünerek en yeni üste yazılır.
        int satir = 1;
        for (int i = kayitlar.size() - 1; i >= 0; i--) {
            triyajSatiriEkle(kayitlar.get(i), satir);
            satir++;
        }
        boolean bos = kayitlar.isEmpty();
        EkranDenetleyici.gosterGizle(triyajTablosu, !bos);
        EkranDenetleyici.gosterGizle(triyajBos, bos);
        if (acik.getTriyajKodu() == Triyaj.YAPILMADI) {
            triyajBos.setText("Triyaj henüz yapılmadı. Hemşire triyajı kaydedince burada görünür.");
        }
        else {
            triyajBos.setText("Geçmiş kaydı yok: bu başvuru, triyaj geçmişi tutulmaya başlanmadan önce açılmış.");
        }
    }

    /**
     * Triyaj geçmişi tablosuna bir kaydın satırını ekler.
     *
     * @param kayit eklenecek triyaj kaydı
     * @param satir tablodaki satır numarası (0. satır başlıktır)
     */
    private void triyajSatiriEkle(TriyajKaydi kayit, int satir) {
        Label saat = new Label(Bicim.saatDakikaMetni(kayit.getZaman()));
        saat.getStyleClass().add("sayi");
        String oneri = "öneri yok";
        if (kayit.getOnerilenDuzey() != Triyaj.YAPILMADI) {
            oneri = Bicim.kisaDuzeyAdi(kayit.getOnerilenDuzey());
        }
        String yapan = kayit.getYapanAdSoyad();
        if (yapan.isEmpty()) {
            yapan = "kayıtlı değil";
        }
        String neden = kayit.getGerekce();
        if (neden.isEmpty()) {
            neden = "—";
        }
        Label nedenEtiketi = new Label(neden);
        nedenEtiketi.setWrapText(true);
        HBox nedenKutusu = new HBox(8, nedenEtiketi);
        if (kayit.isOnerininAltinda()) {
            nedenKutusu.getChildren().add(0, EkranDenetleyici.isaretOlustur("öneriden az acil",
                    "Seçilen düzey sistemin önerisinden daha az acil; gerekçe yanında yazılı."));
        }
        hucreEkle(triyajTablosu, saat, 0, satir);
        hucreEkle(triyajTablosu, duzeyEtiketi(kayit.getDuzey()), 1, satir);
        hucreEkle(triyajTablosu, new Label(oneri), 2, satir);
        hucreEkle(triyajTablosu, new Label(yapan), 3, satir);
        hucreEkle(triyajTablosu, nedenKutusu, 4, satir);
    }

    /**
     * Hastanın bütün başvurularını tabloya yazar (liste en yeni önce gelir).
     *
     * @param gecmis   AcilServisYonetimi.hastaGecmisi sonucu
     * @param acik     ekranda gösterilen başvuru (satırında "bu başvuru" yazar)
     * @param sonCikis son çıkıştan bu yana geçen dakika; hiç kapanmış başvurusu yoksa eksi
     */
    private void basvurulariYaz(ArrayList<Basvuru> gecmis, Basvuru acik, long sonCikis) {
        String aciklama = gecmis.size() + " başvuru, en yeni üstte";
        if (sonCikis >= 0) {
            aciklama = aciklama + Bicim.AYRAC + "son çıkıştan bu yana " + TakipMetinleri.gunSaatMetni(sonCikis);
        }
        else {
            aciklama = aciklama + Bicim.AYRAC + "kapanmış başvurusu yok";
        }
        basvuruAciklamasi.setText(aciklama);
        basliklariEkle(basvuruTablosu, BASVURU_BASLIKLARI);
        for (int i = 0; i < gecmis.size(); i++) {
            Basvuru b = gecmis.get(i);
            Label gelis = new Label(Bicim.tarihSaatMetni(b.getGelisZamani()));
            gelis.getStyleClass().add("sayi");
            Label protokol = new Label(String.valueOf(b.getProtokolNo()));
            protokol.getStyleClass().add("sayi");
            String sonuc = Durum.adiniVer(b.getDurum());
            // equals protokol numarasını karşılaştırır: açık başvurunun satırı işaretlenir.
            if (b.equals(acik)) {
                sonuc = sonuc + " (bu başvuru)";
            }
            String not = b.getTaniNotu();
            if (not.isEmpty()) {
                not = "—";
            }
            Label notEtiketi = new Label(not);
            notEtiketi.setWrapText(true);
            hucreEkle(basvuruTablosu, gelis, 0, i + 1);
            hucreEkle(basvuruTablosu, protokol, 1, i + 1);
            hucreEkle(basvuruTablosu, new Label(b.getSikayet()), 2, i + 1);
            hucreEkle(basvuruTablosu, duzeyEtiketi(b.getTriyajKodu()), 3, i + 1);
            Label sonucEtiketi = new Label(sonuc);
            sonucEtiketi.setWrapText(true);
            hucreEkle(basvuruTablosu, sonucEtiketi, 4, i + 1);
            hucreEkle(basvuruTablosu, notEtiketi, 5, i + 1);
        }
    }

    /**
     * @param kod triyaj kodu
     * @return düzeyin kısa adını rengiyle birlikte gösteren etiket
     */
    private static Label duzeyEtiketi(int kod) {
        Label etiket = new Label(Bicim.kisaDuzeyAdi(kod));
        etiket.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(kod));
        return etiket;
    }

    /**
     * Tablonun 0. satırına sütun başlıklarını yazar.
     *
     * @param tablo     başlık eklenecek tablo
     * @param basliklar sütun başlıkları, soldan sağa
     */
    private static void basliklariEkle(GridPane tablo, String[] basliklar) {
        for (int sutun = 0; sutun < basliklar.length; sutun++) {
            Label baslik = new Label(basliklar[sutun]);
            baslik.getStyleClass().add("tablo-baslik");
            baslik.setMaxWidth(Double.MAX_VALUE);
            tablo.add(baslik, sutun, 0);
        }
    }

    /**
     * Hücre içeriğini, satır çizgisini taşıyan bir kutuya koyup tabloya ekler (Özet ekranındaki
     * tabloyla aynı görünüm).
     *
     * @param tablo  hücrenin ekleneceği tablo
     * @param icerik hücrede gösterilecek öğe
     * @param sutun  sütun numarası
     * @param satir  satır numarası
     */
    private static void hucreEkle(GridPane tablo, Node icerik, int sutun, int satir) {
        HBox hucre = new HBox(icerik);
        hucre.getStyleClass().add("tablo-hucre");
        hucre.setMaxWidth(Double.MAX_VALUE);
        tablo.add(hucre, sutun, satir);
    }
}
