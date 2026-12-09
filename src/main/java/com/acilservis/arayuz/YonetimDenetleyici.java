package com.acilservis.arayuz;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TabPane;

/*
 * DOSYA  : YonetimDenetleyici.java
 * GÖREVİ : "Yönetim" ekranının (yalnızca yönetici) denetleyicisidir. Ekran beş sekmeden oluşur;
 *          her sekmenin kendi FXML dosyası ve kendi küçük denetleyicisi vardır:
 *            Ayarlar               yonetim-ayarlar.fxml   AyarlarDenetleyici
 *            Yedekler              yonetim-yedekler.fxml  YedeklerDenetleyici
 *            Raporlar              yonetim-raporlar.fxml  RaporlarDenetleyici
 *            İşlem günlüğü         yonetim-gunluk.fxml    GunlukDenetleyici
 *            Örnek veri ve duyuru  yonetim-ornek.fxml     OrnekVeriDenetleyici
 *          Bu sınıf yalnızca sekmeleri tutar ve ana pencereden gelen çağrıları (yenile, Esc,
 *          ekran görüntüsü durumu) açık sekmenin denetleyicisine iletir.
 * KAVRAM : Kalıtım ve override -> yenile, escTusunaBasildi, yardimMetni ve
 *          ekranGoruntusuIcinHazirla EkranDenetleyici'den gelir ve burada yeniden yazılır  Slide02 s.21-23
 * KAVRAM : Çok biçimlilik -> sekme denetleyicilerinin hepsi EkranDenetleyici'dir; acikSekme()
 *          onları bu ortak türle döndürür, çağrılan gövde gerçek sınıfınkidir  Slide02 s.29, s.30-33
 * KAVRAM : Nesne dizisi -> sekme denetleyicileri sekme sırasıyla bir dizide  Slide01 s.70-73
 * KAVRAM : switch-case -> durum adından sekme sırasına                  NYP-hafta1 s.15-16
 * SLAYT DIŞI: TabPane ve fx:include (nedeni yonetim.fxml'de). FXMLLoader, fx:include ile
 *          yüklenen dosyanın denetleyicisini "fx:id + Controller" adlı alana koyar (ör.
 *          fx:id="ayarlar" -> ayarlarController); initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yonetim.fxml ve beş sekme dosyası, AnaPencereDenetleyici (ekranı açar, yenile ve Esc'i
 *          iletir), EkranGoruntusu (durum adları).
 * NEDEN  : Eski Yönetim ekranı tek kartlık bir sayfaydı. Ayarlar, yedek listesi, geri yükleme,
 *          biçimli raporlar ve sistem bilgisi eklenince tek denetleyici bir öğrencinin özetleyemeyeceği
 *          kadar büyürdü ve ekran 1280x800'e sığmazdı. Bu yüzden ekran sekmelere, kod da sekme
 *          başına bir denetleyiciye bölündü. "Sistem bilgisi" (dosyalar, otomatik yedek, triyaj
 *          kuralları) zaten menüde ayrı bir ekrandır (KurulumDenetleyici); orada kaldı.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=yonetim -Dekran.durum=...):
 *   ayarlar, ayarlar-hatali, yedekler, geri-yukle-onayi, raporlar, gunluk, ornek
 *   (boş durum: Yedekler sekmesi, bir yedek alınmış olarak)
 */
public class YonetimDenetleyici extends EkranDenetleyici {

    // Sekmelerin sırası (yonetim.fxml'deki sırayla aynı).
    private static final int SEKME_AYARLAR = 0;
    private static final int SEKME_YEDEKLER = 1;
    private static final int SEKME_RAPORLAR = 2;
    private static final int SEKME_GUNLUK = 3;
    private static final int SEKME_ORNEK = 4;

    @FXML
    private TabPane sekmeler;

    // fx:include ile yüklenen sekmelerin denetleyicileri; adları "fx:id + Controller".
    @FXML
    private AyarlarDenetleyici ayarlarController;

    @FXML
    private YedeklerDenetleyici yedeklerController;

    @FXML
    private RaporlarDenetleyici raporlarController;

    @FXML
    private GunlukDenetleyici gunlukController;

    @FXML
    private OrnekVeriDenetleyici ornekController;

    /**
     * @return açık sekmenin denetleyicisi (seçili sekmenin sırasına göre)
     */
    private EkranDenetleyici acikSekme() {
        EkranDenetleyici[] sirali = {ayarlarController, yedeklerController, raporlarController,
                gunlukController, ornekController};
        return sirali[sekmeler.getSelectionModel().getSelectedIndex()];
    }

    /**
     * Veri değişince (ya da F5'te) bütün sekmeler yenilenir: başka bir sekmede yapılan işlem
     * (ör. yedek alma) günlüğe de düşer.
     */
    @Override
    public void yenile() {
        ayarlarController.yenile();
        yedeklerController.yenile();
        gunlukController.yenile();
    }

    /**
     * Sekmeli ekranın kendi sonuç etiketi yoktur (her sekmenin vardır): ana pencerenin verdiği başarı
     * mesajı (ör. "Şifreniz değiştirildi") açık sekmenin etiketine yazılır.
     *
     * @param mesaj kullanıcıya gösterilecek cümle
     */
    @Override
    protected void basariGoster(String mesaj) {
        acikSekme().basariGoster(mesaj);
    }

    /**
     * @param mesaj kullanıcıya gösterilecek hata cümlesi; açık sekmenin etiketine yazılır
     */
    @Override
    protected void hataGoster(String mesaj) {
        acikSekme().hataGoster(mesaj);
    }

    /**
     * @return alt pencerelerin sahibi: açık sekmenin sonuç etiketi (bu ekranın kendi etiketi yoktur)
     */
    @Override
    protected Node sahipOge() {
        return acikSekme().sahipOge();
    }

    /** Esc açık sekmenin formunu temizler. */
    @Override
    public void escTusunaBasildi() {
        acikSekme().escTusunaBasildi();
    }

    /**
     * @return F1 penceresinde gösterilecek metin: ekranın genel anlatımı ve açık sekmenin metni
     */
    @Override
    public String yardimMetni() {
        return "Yönetim ekranı yalnızca yönetici yetkisi olan personele açıktır. Sekmeler arasında "
                + "Ctrl + Tab ile geçilir.\n\n" + acikSekme().yardimMetni();
    }

    /** Rapor görüntüsü için varsayılan durum: Yedekler sekmesinde bir yedek alınmış. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        ekranGoruntusuIcinHazirla("yedekler");
    }

    /**
     * Ekran görüntüsü durumunu hazırlar: ilgili sekmeyi seçer ve durumu o sekmenin denetleyicisine
     * verir (bkz. dosya başındaki liste).
     *
     * @param durum durum adı; boşsa varsayılan durum
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        int sekme;
        switch (durum) {
            case "ayarlar":
            case "ayarlar-hatali":
                sekme = SEKME_AYARLAR;
                break;
            case "yedekler":
            case "geri-yukle-onayi":
                sekme = SEKME_YEDEKLER;
                break;
            case "raporlar":
                sekme = SEKME_RAPORLAR;
                break;
            case "gunluk":
                sekme = SEKME_GUNLUK;
                break;
            case "ornek":
                sekme = SEKME_ORNEK;
                break;
            default:
                super.ekranGoruntusuIcinHazirla(durum);
                return;
        }
        sekmeler.getSelectionModel().select(sekme);
        // Sekmenin adı yalnızca sekmeyi seçer; sekme varsayılan durumunu hazırlar. Sekmeye özgü
        // durumlar (ayarlar-hatali, geri-yukle-onayi) olduğu gibi iletilir.
        String sekmeDurumu = "";
        if (durum.equals("ayarlar-hatali") || durum.equals("geri-yukle-onayi")) {
            sekmeDurumu = durum;
        }
        acikSekme().ekranGoruntusuIcinHazirla(sekmeDurumu);
    }
}
