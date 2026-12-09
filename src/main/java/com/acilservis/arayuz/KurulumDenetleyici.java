package com.acilservis.arayuz;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : KurulumDenetleyici.java
 * GÖREVİ : "Sistem bilgisi" ekranının denetleyicisidir (MVC'deki Controller). Menüdeki adı
 *          "Sistem bilgisi"dir; dosya adları (kurulum.fxml, KurulumDenetleyici) projenin ilk
 *          ekranından kalmıştır. Projenin ilk
 *          ekranı olan kurulum denetimidir; artık yalnızca yönetici menüsünde görünür.
 *          Ekrandaki etiketleri doldurur, veri dosyalarının boyutlarını listeler, yedeklerin
 *          nerede durduğunu (otomatik günlük yedek, korunan yedekler) yazar, triyaj öneri
 *          kurallarını (TriyajKurali) düzey, gerekçe, kaynak ve "proje varsayımı / proje yorumu"
 *          işaretiyle tabloya döker. "Denetimi çalıştır" düğmesine basılınca çekirdeğe
 *          (AcilServisYonetimi.kurulumDenetimiYap) veri klasörüne deneme dosyası yazdırıp geri
 *          okutur ve sonucu gösterir.
 * KAVRAM : MVC -> görünüm kurulum.fxml, denetleyici bu sınıf            NYP_JavaFx s.8
 * KAVRAM : @FXML alanları ve olay metodu                                 NYP_JavaFx s.30-35
 * KAVRAM : Çoklu catch -> yetki hatası ve dosya hatası ayrı yakalanır   Slide03 s.18-19
 * KAVRAM : Kalıtım -> mesaj metotları EkranDenetleyici'den gelir         Slide02 s.3
 * KAVRAM : Dinamik bağlama -> her kural için isProjeVarsayimi() ve isProjeYorumu() çağrılır;
 *          çalışan gövde kuralın gerçek alt sınıfınınkidir                 Slide02 s.30-33
 * KAVRAM : ArrayList ve for döngüsü -> kurallar ve dosya satırları      Slide01 s.81-88
 * SLAYT DIŞI: VBox ve GridPane; dosya satırları ve kurallar sayısı önceden bilinmediği için kodda
 *          eklenir. initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : kurulum.fxml (fx:id ve onAction adları buradaki adlarla aynı olmak zorunda),
 *          FontSecici (kullanılan yazı tipini söyler), AcilServisYonetimi (veri klasörü,
 *          dosyaBilgileri, kurulumDenetimiYap, triyajKurallari, getSaklananYedekSayisi), triyaj.TriyajKurali,
 *          Bicim (yedek klasörlerinin yolu, düzey adları).
 * NEDEN  : Kural tablosundaki gerekçe ve kaynak metni çekirdekten (TriyajKurali.getGerekce,
 *          getKaynak) olduğu gibi gelir; ekran Tebliğ'den kendi cümlesini yazmaz.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI: (boş) kurulum denetimi çalışmış; kurallar (kural tablosuna kaydırılmış)
 * NEDEN  : Denetleyici dosyaya dokunmaz: deneme dosyasını yazma, okuma ve silme işi
 *          veri.KurulumDenetimi'ndedir; bu sınıf yalnızca sonucu gösterir.
 */
public class KurulumDenetleyici extends EkranDenetleyici {

    // fx:id ile kurulum.fxml'deki etiketlere bağlanan alanlar.
    // Adlar FXML'deki fx:id değerleriyle birebir aynıdır; FXMLLoader eşleştirmeyi ada göre yapar.
    @FXML
    private Label javaSurumu;

    @FXML
    private Label javafxSurumu;

    @FXML
    private Label isletimSistemi;

    @FXML
    private Label yaziTipi;

    @FXML
    private Label veriKlasoru;

    @FXML
    private VBox dosyaListesi;

    @FXML
    private Label yedekKlasoru;

    @FXML
    private Label korunanKlasor;

    @FXML
    private Label otomatikYedekNotu;

    @FXML
    private GridPane kuralTablosu;

    /**
     * FXML yüklendikten ve yukarıdaki alanlar doldurulduktan hemen sonra JavaFX tarafından
     * kendiliğinden çağrılır. Bilgisayara ait bilgileri etiketlere yazar.
     */
    @FXML
    public void initialize() {
        javaSurumu.setText(System.getProperty("java.version"));
        javafxSurumu.setText(System.getProperty("javafx.runtime.version"));
        isletimSistemi.setText(System.getProperty("os.name") + " " + System.getProperty("os.version"));

        if (FontSecici.isFrutigerBulundu()) {
            yaziTipi.setText(FontSecici.getSecilenAile() + " (bilgisayarda kurulu)");
        }
        else {
            yaziTipi.setText(FontSecici.getSecilenAile() + " (projeye gömülü; Frutiger kurulu değil)");
        }

        // File nesnesi yalnızca yolu temsil eder; getAbsolutePath tam yolu verir (klasör henüz
        // oluşmamış olabilir; "Denetimi çalıştır" gerekirse oluşturur).
        veriKlasoru.setText(getYonetim().getVeriKlasoru().getAbsolutePath());
        dosyaBilgileriniYaz();
        yedekBilgisiniYaz();
        kurallariYaz();
    }

    /**
     * AKIŞ: "Denetimi çalıştır" düğmesine basılınca
     *   1) AcilServisYonetimi.kurulumDenetimiYap çağrılır: veri klasörü yoksa oluşturulur, içine
     *      bir deneme dosyası yazılır, geri okunur, karşılaştırılır ve silinir (veri.KurulumDenetimi),
     *   2) denetim geçtiyse başarı, geçmediyse çekirdeğin hata mesajı (nedeni ve tam yolu) gösterilir.
     * FXML'deki onAction="#onDenetleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onDenetleClick() {
        try {
            long boyut = getYonetim().kurulumDenetimiYap();
            basariGoster("Her şey yolunda: deneme dosyası veri klasörüne yazıldı, aynen geri okundu ve silindi ("
                    + boyut + " bayt).");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage());
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Denetim geçmedi: " + Bicim.cumleBitir(ex.getMessage()));
        }
    }

    /**
     * Rapor görüntüsü için: denetim bir kez çalıştırılır ki sonuç mesajı görünsün.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        onDenetleClick();
    }

    /**
     * @param durum "kurallar" ise içerik en alta (triyaj kuralları tablosuna) kaydırılır; değilse
     *              varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("kurallar")) {
            icerigiEnAltaKaydir(kuralTablosu);
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    /**
     * @return F1 penceresinde gösterilecek metin
     */
    @Override
    public String yardimMetni() {
        return "Sistem bilgisi, programın bu bilgisayarda doğru çalıştığını ve verilerin nerede durduğunu gösterir: "
                + "Java ve JavaFX sürümü, yazı tipi, veri klasörü ve dosyaları, yedek klasörleri.\n\nTriyaj öneri "
                + "kuralları tablosu, sistemin öneri verirken baktığı dokuz ölçütü kaynaklarıyla listeler. \"proje "
                + "varsayımı\" Tebliğ'de yazmayan bir eşik; \"proje yorumu\" Tebliğ'in yazdığı bir ölçütün nasıl "
                + "uygulanacağını projenin seçmesidir (bu tablodaki kurallarda: ölçütün ölçülebilen kısmı). "
                + "Sistem yalnızca öneri verir; düzeyi eğitimli personel seçer.\n\n\"Denetimi çalıştır\" veri "
                + "klasörüne bir deneme dosyası yazar, geri okur ve siler; veri dosyalarına dokunmaz.";
    }

    /**
     * Yedek klasörlerinin tam yolunu ve otomatik yedeğin kuralını yazar.
     */
    private void yedekBilgisiniYaz() {
        File veri = getYonetim().getVeriKlasoru();
        yedekKlasoru.setText(Bicim.yedekKlasoru(veri).getAbsolutePath());
        korunanKlasor.setText(Bicim.korunanKlasor(veri).getAbsolutePath());
        otomatikYedekNotu.setText("Her günün ilk kaydından önce veri dosyaları kendiliğinden yedeklenir; en yeni "
                + getYonetim().getSaklananYedekSayisi() + " yedek saklanır (Yönetim > Ayarlar, yerel ayar). Korunan "
                + "yedekler (atlanan bozuk satırlar, eski biçimli personel dosyası) bu sayıya girmez ve hiç silinmez; "
                + "elle silinmelidir.");
    }

    /**
     * Triyaj öneri kurallarını tabloya yazar: düzey (renkli etiket ve adı), gerekçe, kaynak ve
     * "proje varsayımı" / "proje yorumu" işareti. Metinler çekirdekten olduğu gibi gelir.
     */
    private void kurallariYaz() {
        kuralTablosu.getChildren().clear();
        String[] basliklar = {"Düzey", "Ölçüt (gerekçe)", "Kaynak", "Niteliği"};
        for (int i = 0; i < basliklar.length; i++) {
            Label baslik = new Label(basliklar[i]);
            baslik.getStyleClass().add("tablo-baslik");
            kuralTablosu.add(baslik, i, 0);
        }
        ArrayList<TriyajKurali> kurallar = AcilServisYonetimi.triyajKurallari();
        for (int i = 0; i < kurallar.size(); i++) {
            TriyajKurali kural = kurallar.get(i);
            Label duzey = new Label(Bicim.kisaDuzeyAdi(kural.getDuzey()));
            duzey.getStyleClass().addAll("triyaj-etiket", Bicim.triyajSinifi(kural.getDuzey()));
            String nitelik = "Tebliğ Ek-4";
            if (kural.isProjeVarsayimi()) {
                nitelik = "proje varsayımı";
            }
            else if (kural.isProjeYorumu()) {
                // Yorumun ne olduğu kaynak sütununda çekirdeğin cümlesiyle yazar.
                nitelik = "proje yorumu";
            }
            kuralTablosu.add(duzey, 0, i + 1);
            kuralTablosu.add(sarmaliEtiket(kural.getGerekce()), 1, i + 1);
            kuralTablosu.add(sarmaliEtiket(kural.getKaynak()), 2, i + 1);
            kuralTablosu.add(sarmaliEtiket(nitelik), 3, i + 1);
        }
    }

    /**
     * @param metin etiketin metni
     * @return satırlara kırılan, kesilmeyen küçük yazılı etiket
     */
    private static Label sarmaliEtiket(String metin) {
        Label etiket = new Label(metin);
        etiket.setWrapText(true);
        etiket.setMinHeight(Label.USE_PREF_SIZE);
        etiket.getStyleClass().add("kucuk-yazi");
        return etiket;
    }

    /**
     * Veri dosyalarının adını, boyutunu ve son değişiklik zamanını AcilServisYonetimi'nden
     * alıp listeye yazar.
     */
    private void dosyaBilgileriniYaz() {
        dosyaListesi.getChildren().clear();
        try {
            ArrayList<String> satirlar = getYonetim().dosyaBilgileri();
            for (int i = 0; i < satirlar.size(); i++) {
                Label satir = new Label(satirlar.get(i));
                satir.getStyleClass().addAll("sayi", "kucuk-sayi");
                dosyaListesi.getChildren().add(satir);
            }
        }
        catch (YetkisizIslemHatasi ex) {
            dosyaListesi.getChildren().add(new Label(ex.getMessage()));
        }
    }
}
