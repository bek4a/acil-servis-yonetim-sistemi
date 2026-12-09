package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/*
 * DOSYA  : TriyajDenetleyici.java
 * GÖREVİ : "Triyaj" ekranının denetleyicisidir. İki listesi vardır: "İlk triyaj" (triyaj bekleyenler,
 *          AcilServisYonetimi.triyajSirasi, geliş sırasıyla) ve "Yeniden triyaj" (muayene bekleyenler,
 *          muayeneSirasi). Seçilen hastanın kartını yazar; formdaki (TriyajFormuDenetleyici) ölçümü
 *          ve düzeyi kaydeder: ilk triyajda gerekceGerekirMi'ye göre triyajYap'ın uygun hali, yeniden
 *          triyajda zorunlu "Değişiklik nedeni" ile yenidenTriyajYap. Kimliği bilinmeyen hastayı da
 *          kaydettirebilir (triyaj yetkili hemşire). Tebliğ madde 8/6 yalnızca bu kaydın kayıt
 *          bankosu dışında, ör. gözlem alanında yapılacağını söyler; hemşireye yetki proje yorumudur.
 * KAYNAK : Triyaj düzeyleri, "ambulansla gelen hastaya yeşil verilmez" (madde 8/5), yeniden triyaj
 *          (madde 8/4): Sağlık Bakanlığı Tebliği (Resmî Gazete 13.09.2022, sayı 31952) ve Ek-4.
 *          Öneri yalnızca yardımcıdır; düzeyi her zaman personel seçer (madde 8/2).
 * KAVRAM : Aşırı yüklenmiş metotlar -> triyajYap(no, kod, vital) ve triyajYap(no, kod, vital, gerekce);
 *          hangisinin çağrılacağına gerekceGerekirMi karar verir         Slide02 s.24-26
 * KAVRAM : Çoklu catch; alan adı taşıyan özel istisna (getAlanAdi)      Slide03 s.18-19, s.40-41
 * KAVRAM : Anonim iç sınıf dinleyici -> listede seçim, sekme değişimi   Slide05 s.23-24
 * KAVRAM : static metot çağrısı -> AcilServisYonetimi.gerekceGerekirMi(...) nesnesiz  Slide01 s.41-43
 * KAVRAM : instanceof -> kimliği bilinmeyen hastanın kartı farklı yazılır  Slide02 s.37
 * SLAYT DIŞI: ListView, ToggleButton, ToggleGroup ve fx:include (nedeni triyaj.fxml'de),
 *          ChangeListener (seçim fareyle de ok tuşlarıyla da değişebilir; FXML'deki onAction ikisini
 *          birden yakalamaz), initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : triyaj.fxml (görünüm); TriyajFormuDenetleyici ve TriyajGecmisiDenetleyici (fx:include ile
 *          gelen kartlar); KimligiBilinmeyenDenetleyici (pencere); TriyajEkranOrnekleri (ekran
 *          görüntüsü durumları); AcilServisYonetimi; KayitTriyajYardimcisi; Bicim.
 * NEDEN  : Yeniden triyaj ayrı bir pencerede değil aynı formla yapılır: ölçüm, öneri ve düzey
 *          seçimi aynı kurallarla çalışsın, iki ayrı form birbirinden farklılaşmasın. Fark yalnızca
 *          kaydederken istenen zorunlu değişiklik nedenidir (ortak gerekçe penceresi, EkranDenetleyici.
 *          gerekceIste); önceki düzey ve ölçüm formun üstündeki geçmiş kartında görünür.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=triyaj -Dekran.durum=...): bkz. TriyajEkranOrnekleri
 *   (boş)/oneri, gerekce, gerekce-hatali, duzey-secilmedi, yeniden-triyaj, gecmis, kimligi-bilinmeyen,
 *   bos-form
 */
public class TriyajDenetleyici extends EkranDenetleyici {

    @FXML
    private Button kimligiBilinmeyenDugmesi;

    @FXML
    private ToggleGroup sekmeGrubu;

    @FXML
    private ToggleButton ilkTriyajSekmesi;

    @FXML
    private ToggleButton yenidenTriyajSekmesi;

    @FXML
    private Label listeAciklamasi;

    @FXML
    private ListView<String> bekleyenListesi;

    @FXML
    private Label bosListe;

    @FXML
    private Label secimYok;

    @FXML
    private VBox hastaBilgisi;

    @FXML
    private Label hastaAdi;

    @FXML
    private Label gelisEtiketi;

    @FXML
    private HBox hastaIsaretleri;

    @FXML
    private Label protokolNo;

    @FXML
    private Label hastaKimlikNo;

    @FXML
    private Label hastaYasKan;

    @FXML
    private Label hastaSikayeti;

    @FXML
    private Label hastaAlerjisi;

    @FXML
    private Button kaydetDugmesi;

    @FXML
    private Label kaydetIpucu;

    // fx:include ile gelen kartlar: kök öğe (fx:id) ve denetleyicisi ("fx:id + Controller").
    @FXML
    private Node triyajGecmisi;

    @FXML
    private TriyajGecmisiDenetleyici triyajGecmisiController;

    @FXML
    private Node triyajFormu;

    @FXML
    private TriyajFormuDenetleyici triyajFormuController;

    /** Listede görünen başvurular, listeyle aynı sırada. */
    private ArrayList<Basvuru> bekleyenler = new ArrayList<Basvuru>();

    /** Listede seçili başvuru; seçim yoksa null. */
    private Basvuru seciliBasvuru;

    /** Liste yeniden doldurulurken true: o sırada gelen seçim olayları yok sayılır. */
    private boolean listeYenileniyor;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) listede seçim değişince secimDegisti'yi çağıran dinleyici eklenir,
     *   2) sekme değişince listeyi o sekmenin sırasıyla dolduran dinleyici eklenir,
     *   3) "Kimliği bilinmeyen hasta" düğmesi çekirdeğin izin verdiği rolde görünür,
     *   4) liste AcilServisYonetimi'nden doldurulur; form seçim yapılana kadar kapalıdır.
     */
    @FXML
    public void initialize() {
        // Anonim iç sınıf dinleyici (Slide05 s.23-24).
        bekleyenListesi.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: listede seçim değişince (liste yeniden doldurulmuyorsa) secimDegisti yeni seçilen
             * hastayı gösterir, formu açar.
             *
             * @param deger    değişen özellik (seçili satırın sırası)
             * @param eskiSira önceki seçili sıra
             * @param yeniSira yeni seçili sıra; seçim yoksa -1
             */
            @Override
            public void changed(ObservableValue<? extends Number> deger, Number eskiSira, Number yeniSira) {
                if (!listeYenileniyor) {
                    secimDegisti(yeniSira.intValue());
                }
            }
        });
        sekmeGrubu.selectedToggleProperty().addListener(new ChangeListener<Toggle>() {
            /**
             * AKIŞ: sekme değişince sekmeyiUygula listeyi o sekmenin sırasıyla doldurur. Seçili
             * sekmeye yeniden basılırsa seçim kalkmasın diye sekme geri seçilir.
             *
             * @param deger  değişen özellik (seçili sekme)
             * @param eskisi önceki sekme
             * @param yenisi yeni sekme; seçim kalktıysa null
             */
            @Override
            public void changed(ObservableValue<? extends Toggle> deger, Toggle eskisi, Toggle yenisi) {
                if (yenisi == null) {
                    eskisi.setSelected(true);
                    return;
                }
                sekmeyiUygula();
            }
        });
        gosterGizle(kimligiBilinmeyenDugmesi, KimligiBilinmeyenDenetleyici.kayitYetkisiVarMi());
        sekmeyiUygula();
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca liste çekirdekten yeniden alınır (seçili hasta listede
     * kalmışsa seçili kalır, yazılan form silinmez), mesaj silinir.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        listeyiYenile();
        mesajTemizle();
    }

    /**
     * AKIŞ: "Triyajı kaydet" düğmesine (ya da Enter'a) basılınca
     *   1) seçili hasta yoksa söylenir; formun kırmızı işaretleri kaldırılır,
     *   2) TriyajFormuDenetleyici ölçümleri okur (hepsi boşsa gözlemle triyaj) ve seçili düzeyi verir;
     *      düzey seçilmediyse ilk düğme işaretlenir,
     *   3) "İlk triyaj" sekmesinde ilkTriyajiKaydet, "Yeniden triyaj"da yenidenTriyajiKaydet çalışır,
     *   4) hata varsa alanın adıyla gösterilir ve imleç o alana gider; kayıt hatasında liste yenilenir.
     * FXML'deki onAction="#onKaydetClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKaydetClick() {
        if (seciliBasvuru == null) {
            hataGoster("Önce soldaki listeden bir hasta seçin.");
            return;
        }
        triyajFormuController.isaretleriKaldir();
        try {
            VitalBulgu vital = triyajFormuController.vitalleriOku();
            int kod = triyajFormuController.seciliDuzey();
            if (kod == Triyaj.YAPILMADI) {
                alanliHataGoster("Triyaj düzeyi", "Triyaj düzeyi seçilmedi: beş düzeyden birini seçin.");
                return;
            }
            if (yenidenTriyajSekmesi.isSelected()) {
                yenidenTriyajiKaydet(kod, vital);
            }
            else {
                ilkTriyajiKaydet(kod, vital);
            }
        }
        catch (GecersizVeriHatasi ex) {
            alanliHataGoster(ex.getAlanAdi(), ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            listeyiYenile();
            hataGoster(ex.getMessage() + ". Liste yenilendi.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * AKIŞ: "Kimliği bilinmeyen hasta…" düğmesine basılınca
     *   1) KimligiBilinmeyenDenetleyici.ac pencereyi açar (bu ekran zaten triyaj ekranı olduğu için
     *      "Triyaja geç" düğmesi gösterilmez),
     *   2) kayıt yapıldıysa "İlk triyaj" sekmesine geçilir ve yeni başvuru seçilir; geçici numara
     *      mavi yazılır.
     * FXML'deki onAction="#onKimligiBilinmeyenClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKimligiBilinmeyenClick() {
        KimligiBilinmeyenDenetleyici pencere = KimligiBilinmeyenDenetleyici.ac(sahipOge(), false);
        if (pencere == null || pencere.getKaydedilen() == null) {
            return;
        }
        Basvuru basvuru = pencere.getKaydedilen();
        basvuruyuSec(basvuru.getProtokolNo());
        basariGoster("Kimliği bilinmeyen hasta kaydedildi: geçici numara " + basvuru.getHasta().kimlikAnahtari()
                + ", protokol " + basvuru.getProtokolNo() + ". Hasta seçildi; ölçümleri girip triyajı yapın.");
    }

    /**
     * "İlk triyaj" sekmesine geçer ve verilen başvuruyu seçer (kayıt ekranındaki "Triyaja geç" ve
     * kimliği bilinmeyen hasta kaydı kullanır).
     *
     * @param protokol seçilecek başvurunun protokol numarası
     */
    public void basvuruyuSec(int protokol) {
        ilkTriyajSekmesi.setSelected(true);
        listeyiYenile();
        for (int i = 0; i < bekleyenler.size(); i++) {
            if (bekleyenler.get(i).getProtokolNo() == protokol) {
                bekleyenListesi.getSelectionModel().select(i);
                bekleyenListesi.scrollTo(i);
            }
        }
    }

    /** Veri değişince (ya da F5'te) liste yenilenir; seçili hasta listede kaldıysa form korunur. */
    @Override
    public void yenile() {
        listeyiYenile();
    }

    /** Esc formu temizler (ölçümler, düzey, gerekçe); seçili hasta seçili kalır. */
    @Override
    public void escTusunaBasildi() {
        triyajFormuController.temizle();
        mesajTemizle();
    }

    /**
     * @return F1 yardım penceresinde görünen metin
     */
    @Override
    public String yardimMetni() {
        return "Soldaki \"İlk triyaj\" listesi triyaj bekleyen hastaları geliş sırasıyla gösterir (önce gelen "
                + "önce). Hastayı seçin, ölçümleri yazın: \"Sistemin önerisi\" kartı her tuşta güncellenir ve "
                + "önerinin her gerekçesini kaynağıyla gösterir. \"PROJE VARSAYIMI\" işaretli kuralın eşiği Tebliğ'de "
                + "yazmaz; \"PROJE YORUMU\" işaretli kuralda sayı Tebliğ'dendir ama ölçütün yalnızca ölçülebilen "
                + "kısmına bakılır, kararı personel verir.\n\n"
                + "Sistem yalnızca öneri verir; hiçbir düzey kendiliğinden seçilmez. Düzeyi siz seçersiniz. Seçtiğiniz "
                + "düzey Tebliğ Ek-4 ölçütüne dayanan öneriden daha az acilse \"Gerekçe\" alanı açılır ve nedeni "
                + "yazılmadan kaydedilmez. Gözlemle triyajda altı ölçüm alanını da boş bırakın. 112 ambulansıyla "
                + "gelen hastaya yeşil verilmez.\n\n"
                + "\"Yeniden triyaj\" sekmesi muayene bekleyen hastaları gösterir (bekleme alanında durumu değişen "
                + "hasta, Tebliğ madde 8/4). Seçince şimdiki düzey ve önceki triyaj kayıtları formun üstünde görünür; "
                + "yeni ölçüm ve düzeyle kaydederken \"Değişiklik nedeni\" istenir (en az "
                + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakter). Eski kayıt silinmez.\n\n"
                + "Kimliği öğrenilemeyen hasta \"Kimliği bilinmeyen hasta\" düğmesiyle geçici numarayla kaydedilir "
                + "ve hemen triyaj edilebilir.";
    }

    /** Ekran görüntüsü için varsayılan durum (bkz. TriyajEkranOrnekleri). */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        ekranGoruntusuIcinHazirla("oneri");
    }

    /**
     * Ekran görüntüsü kipinde istenen durumu hazırlar; durum adları TriyajEkranOrnekleri'ndedir.
     *
     * @param durum durumun adı
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (!TriyajEkranOrnekleri.hazirla(this, triyajFormuController, durum)) {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== ekran görüntüsü için

    /**
     * Ekran görüntüsü için sekme seçer ve listede koşula uyan ilk başvuruyu seçer.
     *
     * @param yeniden       true ise "Yeniden triyaj" sekmesi
     * @param ambulanslaMi  true ise ambulansla gelen, geçmişi birden çok kayıtlı ya da ilk başvuru tercih edilir
     * @return seçilen başvuru; liste boşsa null
     */
    Basvuru ornekSec(boolean yeniden, boolean ambulanslaMi) {
        if (yeniden) {
            yenidenTriyajSekmesi.setSelected(true);
        }
        else {
            ilkTriyajSekmesi.setSelected(true);
        }
        int secilecek = -1;
        for (int i = 0; i < bekleyenler.size() && secilecek < 0; i++) {
            Basvuru basvuru = bekleyenler.get(i);
            if ((!yeniden && ambulanslaMi && basvuru.getGelisSekli() == Basvuru.AMBULANS)
                    || (yeniden && basvuru.getTriyajGecmisi().size() > 1)) {
                secilecek = i;
            }
        }
        if (secilecek < 0 && !bekleyenler.isEmpty()) {
            secilecek = 0;
        }
        if (secilecek >= 0) {
            bekleyenListesi.getSelectionModel().select(secilecek);
            bekleyenListesi.scrollTo(secilecek);
            return bekleyenler.get(secilecek);
        }
        return null;
    }

    // ================================================================== kaydetme

    /**
     * İlk triyajı kaydeder. Gerekçe gerekip gerekmediğine çekirdek karar verir
     * (AcilServisYonetimi.gerekceGerekirMi): gerekiyorsa dört parametreli triyajYap formdaki
     * gerekçeyle çağrılır (gerekçe eksikse çekirdek "Gerekçe" alanıyla reddeder), gerekmiyorsa üç
     * parametreli. Başarılıysa hasta listeden çıkar (muayene sırasına geçti).
     *
     * @param kod   seçilen düzey
     * @param vital ölçüm; gözlemle triyajda null
     * @throws YetkisizIslemHatasi   rol triyaj yapamıyorsa
     * @throws KayitBulunamadiHatasi başvuru artık yoksa
     * @throws GecersizVeriHatasi    çekirdek bir kuralı bozan değer bulursa (alan adıyla)
     * @throws VeriDosyasiHatasi     kaydedilemezse (çekirdek işlemi geri sarar)
     */
    private void ilkTriyajiKaydet(int kod, VitalBulgu vital)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        int protokol = seciliBasvuru.getProtokolNo();
        String kimlik = Bicim.kisaKimlik(seciliBasvuru.getHasta());
        String ek = "";
        if (AcilServisYonetimi.gerekceGerekirMi(kod, vital)) {
            getYonetim().triyajYap(protokol, kod, vital, triyajFormuController.getGerekce());
            ek = " Gerekçe kayda yazıldı.";
        }
        else {
            getYonetim().triyajYap(protokol, kod, vital);
        }
        if (vital == null) {
            ek = ek + " Ölçüm girilmedi (gözlemle triyaj).";
        }
        listeyiYenile();
        basariGoster("Triyaj kaydedildi: protokol " + protokol + ", " + kimlik + ", " + Bicim.kisaDuzeyAdi(kod)
                + ". Hasta muayene sırasına alındı." + ek);
    }

    /**
     * Yeniden triyajı kaydeder: önce zorunlu "Değişiklik nedeni" penceresi açılır (vazgeçilirse
     * bir şey değişmez), sonra AcilServisYonetimi.yenidenTriyajYap çağrılır. Eski kayıt geçmişte kalır.
     *
     * @param kod   yeni düzey
     * @param vital yeni ölçüm; yapılmadıysa null
     * @throws YetkisizIslemHatasi   rol triyaj yapamıyorsa
     * @throws KayitBulunamadiHatasi başvuru artık yoksa
     * @throws GecersizVeriHatasi    başvuru muayene beklemiyorsa ya da bir değer kuralı bozuyorsa
     * @throws VeriDosyasiHatasi     kaydedilemezse (çekirdek işlemi geri sarar)
     */
    private void yenidenTriyajiKaydet(int kod, VitalBulgu vital)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        int protokol = seciliBasvuru.getProtokolNo();
        int eskiKod = seciliBasvuru.getTriyajKodu();
        String neden = gerekceIste("Yeniden triyaj: protokol " + protokol, yenidenTriyajAciklamasi(kod, vital),
                "Değişiklik nedeni", AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK, "Yeniden triyajı kaydet");
        if (neden == null) {
            return;
        }
        getYonetim().yenidenTriyajYap(protokol, kod, vital, neden);
        listeyiYenile();
        basariGoster("Yeniden triyaj kaydedildi: protokol " + protokol + ", " + Bicim.kisaDuzeyAdi(eskiKod) + " → "
                + Bicim.kisaDuzeyAdi(kod) + ". Neden: " + neden + ". Önceki kayıt geçmişte duruyor.");
    }

    /**
     * Değişiklik nedeni penceresinin açıklaması: önceki düzey ve ölçüm, yeni düzey ve ölçüm.
     *
     * @param kod   yeni düzey
     * @param vital yeni ölçüm; yapılmadıysa null
     * @return açıklama cümleleri
     */
    private String yenidenTriyajAciklamasi(int kod, VitalBulgu vital) {
        TriyajKaydi son = seciliBasvuru.getSonTriyajKaydi();
        String onceki = "Şimdiki: " + Bicim.kisaDuzeyAdi(seciliBasvuru.getTriyajKodu());
        if (son != null) {
            onceki = onceki + " (" + Bicim.tarihSaatMetni(son.getZaman()) + ")";
        }
        String metin = Bicim.kisaKimlik(seciliBasvuru.getHasta()) + "\n" + onceki + Bicim.AYRAC
                + Bicim.vitalMetni(seciliBasvuru.getVitalBulgu()) + "\nYeni: " + Bicim.kisaDuzeyAdi(kod) + Bicim.AYRAC
                + Bicim.vitalMetni(vital);
        if (AcilServisYonetimi.gerekceGerekirMi(kod, vital)) {
            metin = metin + "\n\nYeni düzey Tebliğ Ek-4 ölçütüne dayanan öneriden daha az acil; yazacağınız neden "
                    + "bunun gerekçesi de sayılır.";
        }
        return metin + "\n\nEski triyaj silinmez, geçmişte kalır; işlem geri alınabilir.";
    }

    /**
     * Hatayı alan adıyla gösterir: alan formda varsa işaretlenir ve imleç oraya gider.
     *
     * @param alanAdi çekirdeğin bildirdiği alan adı
     * @param mesaj   gösterilecek cümle
     */
    private void alanliHataGoster(String alanAdi, String mesaj) {
        Control alan = triyajFormuController.alanBul(alanAdi);
        if (alan == null) {
            hataGoster(mesaj);
        }
        else {
            alanHatasiGoster(alan, mesaj);
        }
    }

    // ================================================================== liste ve kart

    /** Sekmenin açıklamasını, boş liste metnini ve kaydet düğmesini yazar, listeyi doldurur. */
    private void sekmeyiUygula() {
        boolean yeniden = yenidenTriyajSekmesi.isSelected();
        seciliBasvuru = null;
        if (yeniden) {
            listeAciklamasi.setText("Muayene bekleyenler, muayene sırasıyla. Bekleme alanında durumu değişen hasta "
                    + "yeniden triyaj edilir (Tebliğ madde 8/4).");
            bosListe.setText("Muayene bekleyen hasta yok. Triyajı yapılan hasta burada görünür.");
            kaydetDugmesi.setText("Yeniden triyajı _kaydet…");
            kaydetIpucu.setText("Kaydederken değişiklik nedeni sorulur.");
        }
        else {
            listeAciklamasi.setText("Triyaj bekleyenler, geliş sırasıyla (önce gelen önce).");
            bosListe.setText("Triyaj bekleyen hasta yok. Yeni gelen hasta Hasta kayıt ekranından kaydedilince burada "
                    + "görünür.");
            kaydetDugmesi.setText("Triyajı _kaydet");
            kaydetIpucu.setText("");
        }
        triyajFormuController.setGerekceAlaniKullanilir(!yeniden);
        listeyiYenile();
    }

    /**
     * Listeyi sekmenin sırasıyla çekirdekten alıp yazar; sekme yazılarına iki listenin sayısını
     * ekler. Önceden seçili başvuru listede kaldıysa yeniden seçilir.
     */
    private void listeyiYenile() {
        int oncekiProtokol = -1;
        if (seciliBasvuru != null) {
            oncekiProtokol = seciliBasvuru.getProtokolNo();
        }
        boolean yeniden = yenidenTriyajSekmesi.isSelected();
        int yeniSira = -1;
        listeYenileniyor = true;
        bekleyenListesi.getItems().clear();
        try {
            ArrayList<Basvuru> triyajSirasi = getYonetim().triyajSirasi();
            ArrayList<Basvuru> muayeneSirasi = getYonetim().muayeneSirasi();
            ilkTriyajSekmesi.setText("İlk _triyaj · " + triyajSirasi.size());
            yenidenTriyajSekmesi.setText("_Yeniden triyaj · " + muayeneSirasi.size());
            bekleyenler = triyajSirasi;
            if (yeniden) {
                bekleyenler = muayeneSirasi;
            }
            for (int i = 0; i < bekleyenler.size(); i++) {
                Basvuru basvuru = bekleyenler.get(i);
                if (yeniden) {
                    bekleyenListesi.getItems().add(KayitTriyajYardimcisi.yenidenTriyajSatiri(basvuru));
                }
                else {
                    bekleyenListesi.getItems().add(KayitTriyajYardimcisi.basvuruSatiri(basvuru, false));
                }
                if (basvuru.getProtokolNo() == oncekiProtokol) {
                    yeniSira = i;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            bekleyenler = new ArrayList<Basvuru>();
            hataGoster(ex.getMessage() + ".");
        }
        if (yeniSira >= 0) {
            bekleyenListesi.getSelectionModel().select(yeniSira);
        }
        listeYenileniyor = false;
        secimDegisti(yeniSira);
    }

    /**
     * Listede seçim değişince çağrılır. Başka bir hasta seçildiyse form temizlenir; aynı hasta
     * (liste yenilendi) seçili kaldıysa yazılan form korunur. Seçim yoksa form kapanır.
     *
     * @param sira seçilen satırın sırası; seçim yoksa -1
     */
    private void secimDegisti(int sira) {
        Basvuru yeni = null;
        if (sira >= 0 && sira < bekleyenler.size()) {
            yeni = bekleyenler.get(sira);
        }
        boolean ayniHasta = yeni != null && seciliBasvuru != null
                && yeni.getProtokolNo() == seciliBasvuru.getProtokolNo();
        seciliBasvuru = yeni;
        boolean yeniden = yenidenTriyajSekmesi.isSelected();
        gosterGizle(secimYok, yeni == null);
        gosterGizle(hastaBilgisi, yeni != null);
        gosterGizle(triyajGecmisi, yeni != null && yeniden);
        triyajFormu.setDisable(yeni == null);
        kaydetDugmesi.setDisable(yeni == null);
        if (!ayniHasta) {
            triyajFormuController.temizle();
        }
        if (yeni == null) {
            return;
        }
        if (!ayniHasta) {
            mesajTemizle();
        }
        hastayiGoster(yeni);
        triyajFormuController.hastayiAyarla(yeni);
        if (yeniden) {
            triyajGecmisiController.goster(yeni);
        }
    }

    /**
     * Seçilen başvurunun hasta bilgilerini sol alttaki karta yazar. Kimliği bilinmeyen hasta geçici
     * numarası ve notlarıyla (Bicim), bilinen alerjisi olan hasta "ALERJİ" işaretiyle görünür.
     *
     * @param basvuru gösterilecek başvuru
     */
    private void hastayiGoster(Basvuru basvuru) {
        Hasta hasta = basvuru.getHasta();
        hastaAdi.setText(Bicim.kisaKimlik(hasta));
        gelisEtiketi.setText(Bicim.gelisSekliAdi(basvuru.getGelisSekli()));
        protokolNo.setText("Protokol " + basvuru.getProtokolNo() + Bicim.AYRAC + "geliş "
                + Bicim.saatDakikaMetni(basvuru.getGelisZamani()) + " (" + Bicim.dakikaMetni(basvuru.beklemeDakikasi())
                + " önce)");
        String kimlik = Bicim.kimlikNoMetni(hasta);
        if (!hasta.kimligiBiliniyorMu()) {
            kimlik = kimlik + "\n" + Bicim.kimligiBilinmeyenNotu(hasta);
        }
        hastaKimlikNo.setText(kimlik);
        hastaYasKan.setText(Bicim.yasKanMetni(hasta));
        hastaSikayeti.setText(basvuru.getSikayet());
        hastaAlerjisi.setText(Bicim.alerjiOzeti(hasta));
        hastaIsaretleri.getChildren().clear();
        if (!hasta.kimligiBiliniyorMu()) {
            hastaIsaretleri.getChildren().add(isaretOlustur("KİMLİĞİ BİLİNMİYOR", "Geçici numarayla kayıtlı"));
        }
        if (Bicim.alerjiBandiGerekirMi(hasta)) {
            hastaIsaretleri.getChildren().add(isaretOlustur("ALERJİ", Bicim.alerjiOzeti(hasta)));
        }
        gosterGizle(hastaIsaretleri, !hastaIsaretleri.getChildren().isEmpty());
    }
}
