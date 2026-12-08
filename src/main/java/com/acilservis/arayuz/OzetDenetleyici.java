package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : OzetDenetleyici.java
 * GÖREVİ : "Özet" ekranının denetleyicisidir. Sayıları AcilServisYonetimi'nden alıp kartlara
 *          yazar ve bekleme sırasının başındaki hastaları tabloya dizer. "Yenile" düğmesiyle
 *          aynı işi yeniden yapar.
 * KAVRAM : Nesne dizisi -> beş sayı etiketi bir Label dizisinde tutulur; dizinin indisi
 *          triyaj koduyla eşleşir, tek bir for döngüsü beşini birden doldurur  Slide01 s.70-73
 * KAVRAM : ArrayList üzerinde klasik for döngüsü                          Slide01 s.81-88
 * KAVRAM : Kalıtım ve soyut metodu yazma (EkranDenetleyici)              Slide02 s.3, Slide04 s.4-10
 * KAVRAM : toString -> Oran nesnesi "7/12 (%58)" biçiminde yazılır       Slide02 s.27-28
 * İLİŞKİ : ozet.fxml (görünüm), AcilServisYonetimi (bekleyenSayilari, yatakDolulugu,
 *          ortalamaBeklemeDakikasi, listele), Bicim (renk sınıfı ve saat)
 */
public class OzetDenetleyici extends EkranDenetleyici {

    /** Bekleme sırası tablosunda gösterilecek en çok hasta sayısı. */
    private static final int TABLODAKI_HASTA_SAYISI = 8;

    @FXML
    private Label sonYenileme;

    @FXML
    private Label triyajBekleyenSayisi;

    @FXML
    private Label yatakDolulugu;

    @FXML
    private ProgressBar yatakCubugu;

    @FXML
    private Label bosYatak;

    @FXML
    private Label ortalamaBekleme;

    @FXML
    private Label kirmizi1Sayisi;

    @FXML
    private Label kirmizi2Sayisi;

    @FXML
    private Label sari1Sayisi;

    @FXML
    private Label sari2Sayisi;

    @FXML
    private Label yesilSayisi;

    @FXML
    private Label siraAciklamasi;

    @FXML
    private GridPane siraTablosu;

    @FXML
    private Label bosSira;

    /** FXML yüklendikten sonra JavaFX tarafından çağrılır; ekran ilk kez doldurulur. */
    @FXML
    public void initialize() {
        ozetiDoldur();
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca
     *   1) ozetiDoldur() bütün sayıları AcilServisYonetimi'nden yeniden ister,
     *   2) kartlar ve tablo yeni değerlerle yazılır, son yenileme saati güncellenir.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        ozetiDoldur();
    }

    /** Rapor görüntüsü için ek bir şey gerekmez: ekran açılışta zaten dolu gelir. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        ozetiDoldur();
    }

    /**
     * Kartları ve tabloyu doldurur. Sayılar her seferinde çekirdekten yeniden alınır;
     * ekran kendi sayacını tutmaz.
     */
    private void ozetiDoldur() {
        AcilServisYonetimi yonetim = getYonetim();
        try {
            // bekleyenSayilari: indis triyaj kodudur; [0] triyaj bekleyenler, [1]..[5] düzeyler.
            int[] sayilar = yonetim.bekleyenSayilari();
            triyajBekleyenSayisi.setText(String.valueOf(sayilar[Triyaj.YAPILMADI]));
            // Dizinin 0. elemanı boş bırakılır ki indis triyaj koduyla aynı olsun.
            Label[] duzeyEtiketleri = {null, kirmizi1Sayisi, kirmizi2Sayisi, sari1Sayisi, sari2Sayisi, yesilSayisi};
            for (int kod = Triyaj.KIRMIZI_1; kod <= Triyaj.YESIL; kod++) {
                duzeyEtiketleri[kod].setText(String.valueOf(sayilar[kod]));
            }

            Oran doluluk = yonetim.yatakDolulugu();
            // Oran sınıfı toString metodunu override eder: "7/12 (%58)".
            yatakDolulugu.setText(doluluk.toString());
            yatakCubugu.setProgress(doluluk.doubleValue());
            int bos = doluluk.getPayda() - doluluk.getPay();
            if (bos == 0) {
                bosYatak.setText("Boş yatak kalmadı");
            }
            else {
                bosYatak.setText(bos + " yatak boş");
            }

            ortalamaBekleme.setText(yonetim.ortalamaBeklemeDakikasi() + " dk");

            tabloyuDoldur(yonetim.listele());
            sonYenileme.setText("Son yenileme " + Bicim.saatMetni(new Date()));
            mesajTemizle();
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage());
        }
    }

    /**
     * Açık başvurulardan yalnızca bekleyenleri (triyaj ya da muayene bekleyen) sırayla
     * tabloya yazar. Liste zaten bekleme sırasıyla gelir (Basvuru.compareTo).
     *
     * @param acikBasvurular AcilServisYonetimi.listele() sonucu
     */
    private void tabloyuDoldur(ArrayList<Basvuru> acikBasvurular) {
        siraTablosu.getChildren().clear();
        String[] basliklar = {"Triyaj düzeyi", "Protokol", "Hasta", "Şikâyet", "Geliş", "Bekleme"};
        for (int sutun = 0; sutun < basliklar.length; sutun++) {
            Label baslik = new Label(basliklar[sutun]);
            baslik.getStyleClass().add("tablo-baslik");
            baslik.setMaxWidth(Double.MAX_VALUE);
            siraTablosu.add(baslik, sutun, 0);
        }

        int bekleyenSayisi = 0;
        for (int i = 0; i < acikBasvurular.size(); i++) {
            Basvuru basvuru = acikBasvurular.get(i);
            int durum = basvuru.getDurum();
            // Muayenedeki ve gözlemdeki hastalar sırada beklemiyor; tabloya alınmaz.
            if (durum != Durum.TRIYAJ_BEKLIYOR && durum != Durum.MUAYENE_BEKLIYOR) {
                continue;
            }
            bekleyenSayisi++;
            if (bekleyenSayisi > TABLODAKI_HASTA_SAYISI) {
                continue;
            }
            satirEkle(basvuru, bekleyenSayisi);
        }

        boolean bos = bekleyenSayisi == 0;
        // Liste boşsa tablo gizlenir, yerine ne yapılacağını söyleyen cümle görünür.
        siraTablosu.setVisible(!bos);
        siraTablosu.setManaged(!bos);
        bosSira.setVisible(bos);
        bosSira.setManaged(bos);

        if (bekleyenSayisi > TABLODAKI_HASTA_SAYISI) {
            siraAciklamasi.setText("Sıradaki ilk " + TABLODAKI_HASTA_SAYISI + " hasta (toplam " + bekleyenSayisi
                    + " bekleyen). Sıra önce triyaj düzeyine, düzeyler eşitse geliş zamanına göredir; "
                    + "triyajı yapılmamış hastalar en üstte durur.");
        }
        else {
            siraAciklamasi.setText("Sıra önce triyaj düzeyine, düzeyler eşitse geliş zamanına göredir; "
                    + "triyajı yapılmamış hastalar en üstte durur.");
        }
    }

    /**
     * Tabloya bir başvurunun satırını ekler.
     *
     * @param basvuru gösterilecek başvuru
     * @param satir   tablodaki satır numarası (0. satır başlıktır)
     */
    private void satirEkle(Basvuru basvuru, int satir) {
        Label duzey = new Label(Triyaj.adiniVer(basvuru.getTriyajKodu()));
        duzey.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(basvuru.getTriyajKodu()));

        Label protokol = new Label(String.valueOf(basvuru.getProtokolNo()));
        protokol.getStyleClass().add("sayi");

        Label hasta = new Label(basvuru.getHasta().getAdSoyad());
        Label sikayet = new Label(basvuru.getSikayet());

        Label gelis = new Label(Bicim.saatDakikaMetni(basvuru.getGelisZamani()));
        gelis.getStyleClass().add("sayi");

        Label bekleme = new Label(basvuru.beklemeDakikasi() + " dk");
        bekleme.getStyleClass().add("sayi");

        hucreEkle(duzey, 0, satir);
        hucreEkle(protokol, 1, satir);
        hucreEkle(hasta, 2, satir);
        hucreEkle(sikayet, 3, satir);
        hucreEkle(gelis, 4, satir);
        hucreEkle(bekleme, 5, satir);
    }

    /**
     * Hücre içeriğini bir kutuya koyup tabloya ekler. Kutu, satırın alt çizgisini ve
     * iç boşluğunu taşır; böylece bütün hücreler aynı yükseklikte hizalanır.
     *
     * @param icerik hücrede gösterilecek öğe
     * @param sutun  sütun numarası
     * @param satir  satır numarası
     */
    private void hucreEkle(Node icerik, int sutun, int satir) {
        HBox hucre = new HBox(icerik);
        hucre.getStyleClass().add("tablo-hucre");
        hucre.setMaxWidth(Double.MAX_VALUE);
        siraTablosu.add(hucre, sutun, satir);
    }
}
