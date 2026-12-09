package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.Islem;
import com.acilservis.model.Personel;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.ArrayList;

/*
 * DOSYA  : AcikBasvurularDenetleyici.java
 * GÖREVİ : Hasta kayıt ekranının altındaki "Açık başvurular" kartının denetleyicisidir. Kapanmamış
 *          başvuruları listeler; kimliği bilinmeyen hastanın başvurusunda "Kimlik bağla" penceresini
 *          açar; yetkisi olan rolde yanlışlıkla açılmış başvuruyu zorunlu bir nedenle "Hatalı kayıt"
 *          olarak kapatır.
 * KAVRAM : Kalıtım -> EkranDenetleyici'den türer; sonuç etiketi, gerekçe penceresi ve kayıt hatası
 *          mesajı oradan gelir                                            Slide02 s.3
 * KAVRAM : Çok biçimlilik -> aktif.yapabilirMi(Islem.HATALI_KAYIT) hangi rolün gövdesiyle
 *          çalışırsa düğme ona göre görünür; bu sınıfta rol adına bakan if yoktur  Slide02 s.29, s.30-33
 * KAVRAM : Anonim iç sınıf dinleyici -> listede seçim değişince         Slide05 s.23-24
 * KAVRAM : Çoklu catch, özel istisnalar ayrı ayrı                       Slide03 s.18-19
 * SLAYT DIŞI: ListView (nedeni acik-basvurular.fxml'de), ChangeListener (seçim fareyle de ok
 *          tuşlarıyla da değişebilir; FXML'deki onAction ikisini birden yakalamaz).
 * İLİŞKİ : acik-basvurular.fxml (görünüm), KayitDenetleyici (kart onun içine fx:include ile alınır
 *          ve yenile çağrısını buraya iletir), KimlikBaglaDenetleyici, AcilServisYonetimi (listele,
 *          hataliKayitKapat), KayitTriyajYardimcisi.basvuruSatiri (kimlik Bicim.kimlikOzeti ile).
 * NEDEN  : "Hatalı kayıt" bir başvuruyu kapatır; ayrıca onay penceresi açılmaz, çünkü zorunlu neden
 *          penceresinin kendisi onaydır: ne olacağını anlatır, onay düğmesi işin adını taşır,
 *          "Vazgeç" hiçbir şey yapmaz. Kapanış geri alınabilir (geriAl), başvuru silinmez.
 */
public class AcikBasvurularDenetleyici extends EkranDenetleyici {

    @FXML
    private Label basvuruSayisi;

    @FXML
    private Label aciklama;

    @FXML
    private ListView<String> liste;

    @FXML
    private Button kimlikBaglaDugmesi;

    @FXML
    private Button hataliKayitDugmesi;

    /** Listedeki başvurular, listeyle aynı sırada. */
    private ArrayList<Basvuru> basvurular = new ArrayList<Basvuru>();

    /** Bu kartı içine alan ekran (kayıt ekranı); setUstEkran ile verilir, verilmediyse null. */
    private EkranDenetleyici ustEkran;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) "Hatalı kayıt" düğmesi yalnızca çekirdeğin izin verdiği rolde görünür,
     *   2) listede seçim değişince düğmelerin açık/kapalı durumunu güncelleyen dinleyici eklenir,
     *   3) liste doldurulur.
     */
    @FXML
    public void initialize() {
        Personel aktif = getYonetim().getAktifPersonel();
        boolean hataliKayitYetkisi = aktif != null && aktif.yapabilirMi(Islem.HATALI_KAYIT);
        gosterGizle(hataliKayitDugmesi, hataliKayitYetkisi);
        String metin = "Sıra: önce triyajı yapılanlar düzey sırasıyla, sonra triyaj bekleyenler. Kimliği bilinmeyen "
                + "hastanın kimliği öğrenilince başvurusunu seçip \"Kimlik bağla\"ya basın.";
        if (hataliKayitYetkisi) {
            metin = metin + " Yanlışlıkla açılmış başvuru silinmez; nedeni yazılarak \"Hatalı kayıt\" olarak "
                    + "kapatılır (geri alınabilir).";
        }
        aciklama.setText(metin);
        // Anonim iç sınıf dinleyici (Slide05 s.23-24).
        liste.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
            /**
             * AKIŞ: listede seçim değişince dugmeleriGuncelle seçilen başvuruya göre düğmeleri açar.
             *
             * @param deger    değişen özellik (seçili satırın sırası)
             * @param eskiSira önceki sıra
             * @param yeniSira yeni sıra; seçim yoksa -1
             */
            @Override
            public void changed(ObservableValue<? extends Number> deger, Number eskiSira, Number yeniSira) {
                dugmeleriGuncelle();
            }
        });
        yenile();
    }

    /**
     * Bu kartı içine alan ekranı (kayıt ekranı) tanıtır. Kartta bir işlem yapılınca o ekranın
     * sonuç etiketindeki eski mesaj silinir: ekranda iki sonuç etiketi var, ikisi çelişmesin.
     *
     * @param ekran kartı içine alan ekranın denetleyicisi
     */
    public void setUstEkran(EkranDenetleyici ekran) {
        ustEkran = ekran;
    }

    /**
     * Açık başvuruları çekirdekten alıp listeye yazar (AcilServisYonetimi.listele). Kayıt
     * ekranından ve kayıt hatasından sonra da çağrılır; mesaj etiketine dokunmaz.
     */
    @Override
    public void yenile() {
        liste.getItems().clear();
        try {
            basvurular = getYonetim().listele();
            for (int i = 0; i < basvurular.size(); i++) {
                liste.getItems().add(KayitTriyajYardimcisi.basvuruSatiri(basvurular.get(i), true));
            }
            basvuruSayisi.setText(basvurular.size() + " başvuru");
        }
        catch (YetkisizIslemHatasi ex) {
            basvurular = new ArrayList<Basvuru>();
            hataGoster(ex.getMessage() + ".");
        }
        dugmeleriGuncelle();
    }

    /**
     * AKIŞ: "Kimlik bağla…" düğmesine basılınca
     *   1) kayıt formunun eski mesajı silinir; seçili başvuru alınır (düğme yalnızca kimliği
     *      bilinmeyen hastada açıktır),
     *   2) KimlikBaglaDenetleyici.ac kimlik-bagla.fxml'i alt pencerede açar; kullanıcı T.C. no,
     *      ad, soyad yazar, onaylar; pencere AcilServisYonetimi.kimlikBagla'yı çağırır,
     *   3) pencere kapanınca liste yenilenir; kimlik bağlandıysa sonuç mavi yazılır.
     * FXML'deki onAction="#onKimlikBaglaClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKimlikBaglaClick() {
        ustMesajiTemizle();
        Basvuru secili = seciliBasvuru();
        if (secili == null) {
            hataGoster("Önce listeden kimliği bilinmeyen hastanın başvurusunu seçin.");
            return;
        }
        KimlikBaglaDenetleyici pencere = KimlikBaglaDenetleyici.ac(sahipOge(), secili);
        yenile();
        if (pencere != null && pencere.getBaglananHasta() != null) {
            basariGoster(KimlikBaglaDenetleyici.basariMetni(secili.getProtokolNo(), pencere.getBaglananHasta()));
        }
    }

    /**
     * AKIŞ: "Hatalı kayıt olarak kapat…" düğmesine basılınca
     *   1) kayıt formunun eski mesajı silinir; seçili başvuru alınır; seçim yoksa söylenir,
     *   2) gerekceIste zorunlu "Neden" penceresini açar (en az GEREKCE_EN_AZ_UZUNLUK karakter);
     *      vazgeçilirse hiçbir şey yapılmaz,
     *   3) AcilServisYonetimi.hataliKayitKapat yetkiyi denetler, başvuruyu silmeden kapatır,
     *      hasta yataktaysa yatağı boşaltır, kaydeder,
     *   4) liste yenilenir, sonuç mavi yazılır; hata varsa kırmızı (kayıt hatasında liste yenilenir).
     * FXML'deki onAction="#onHataliKayitClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onHataliKayitClick() {
        ustMesajiTemizle();
        Basvuru secili = seciliBasvuru();
        if (secili == null) {
            hataGoster("Önce listeden kapatılacak başvuruyu seçin.");
            return;
        }
        String neden = gerekceIste("Hatalı kayıt olarak kapat: protokol " + secili.getProtokolNo(),
                Bicim.kimlikOzeti(secili.getHasta()) + "\n\nBaşvuru silinmez; \"Hatalı kayıt\" olarak kapanır, "
                        + "bekleyen listelerden çıkar, hasta yataktaysa yatak boşalır. Gerekirse geri alınabilir.",
                "Neden", AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK, "Hatalı kayıt olarak kapat");
        if (neden == null) {
            return;
        }
        try {
            getYonetim().hataliKayitKapat(secili.getProtokolNo(), neden);
            yenile();
            basariGoster("Protokol " + secili.getProtokolNo() + " \"Hatalı kayıt\" olarak kapatıldı. Neden: " + neden);
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            yenile();
            hataGoster(ex.getMessage() + ". Liste yenilendi.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /** Kartı içine alan ekranın sonuç etiketini boşaltır (bkz. setUstEkran). */
    private void ustMesajiTemizle() {
        if (ustEkran != null) {
            ustEkran.mesajTemizle();
        }
    }

    /**
     * Ekran görüntüsü için: listede kimliği bilinmeyen hastanın başvurusunu seçer.
     *
     * @return seçilen başvuru; listede yoksa null
     */
    public Basvuru kimligiBilinmeyeniSec() {
        for (int i = 0; i < basvurular.size(); i++) {
            if (!basvurular.get(i).getHasta().kimligiBiliniyorMu()) {
                liste.getSelectionModel().select(i);
                liste.scrollTo(i);
                return basvurular.get(i);
            }
        }
        return null;
    }

    /**
     * Bu parça Hasta kaydı ekranının içindedir; F1'de ana pencere Hasta kaydı ekranının metnini
     * gösterir. Bu metin, parçanın kendi başına ne yaptığını anlatır.
     *
     * @return yardım metni
     */
    @Override
    public String yardimMetni() {
        return "Açık başvurular listesi, kapanmamış bütün başvuruları geliş sırasıyla gösterir. Bir satır "
                + "seçilince altındaki düğmeler o başvuru için çalışır: kimliği bilinmeyen hastaya kimlik bağlama, "
                + "\"muayene olmadan ayrıldı\" ve \"hatalı kayıt\" kapanışları. Kapanışlar gerekçe ister.";
    }

    /** Ekran görüntüsü için: kimliği bilinmeyen hastanın başvurusu seçili görünür. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        kimligiBilinmeyeniSec();
    }

    /**
     * @return listede seçili başvuru; seçim yoksa null
     */
    private Basvuru seciliBasvuru() {
        int sira = liste.getSelectionModel().getSelectedIndex();
        if (sira < 0 || sira >= basvurular.size()) {
            return null;
        }
        return basvurular.get(sira);
    }

    /** Seçime göre düğmeleri açar ya da kapatır: "Kimlik bağla" yalnızca kimliği bilinmeyen hastada. */
    private void dugmeleriGuncelle() {
        Basvuru secili = seciliBasvuru();
        Hasta hasta = null;
        if (secili != null) {
            hasta = secili.getHasta();
        }
        kimlikBaglaDugmesi.setDisable(hasta == null || hasta.kimligiBiliniyorMu());
        hataliKayitDugmesi.setDisable(secili == null);
    }
}
