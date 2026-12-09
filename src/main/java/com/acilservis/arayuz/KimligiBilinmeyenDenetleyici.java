package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Islem;
import com.acilservis.model.Kisi;
import com.acilservis.model.Personel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;

/*
 * DOSYA  : KimligiBilinmeyenDenetleyici.java
 * GÖREVİ : "Kimliği bilinmeyen hasta" penceresinin denetleyicisidir. T.C. numarası olmadan
 *          yaklaşık yaş, cinsiyet notu, ayırt edici not, şikâyet ve geliş şekliyle kayıt açar
 *          (AcilServisYonetimi.kimligiBilinmeyenKaydet); hastaya verilen geçici numarayı büyük
 *          yazar ve isteyen için doğrudan triyaja geçmeyi önerir.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : static metot -> ac() pencereyi kendisi kurar                 Slide01 s.41-43
 * KAVRAM : Çok biçimlilik -> kimin kaydedebileceğini rolün yapabilirMi gövdesi söyler  Slide02 s.29, s.30-33
 * KAVRAM : Çoklu catch; alan adı taşıyan özel istisna                   Slide03 s.18-19, s.40-41
 * SLAYT DIŞI: RadioButton, ToggleGroup ve VBox (nedeni kimligi-bilinmeyen.fxml'de).
 * İLİŞKİ : kimligi-bilinmeyen.fxml (görünüm), AltPencere, KayitDenetleyici ve TriyajDenetleyici
 *          ("Kimliği bilinmeyen hasta…" düğmesi), KayitTriyajYardimcisi.tamSayiOku, Bicim.
 * NEDEN  : Bu kayıt normal formun bir seçeneği değil, ayrı bir penceredir: alanları farklıdır (T.C.
 *          yok, yaklaşık yaş var) ve iki form karışınca yanlış yere yazmak kolaylaşır. Kimin
 *          yapabileceğini çekirdek söyler (kayıt görevlisi ya da triyaj yetkili hemşire; Tebliğ
 *          madde 8/6 kaydın yerini söyler, hemşireye yetki proje yorumudur); ekranlar düğmeyi
 *          kayitYetkisiVarMi'ya göre gösterir.
 */
public class KimligiBilinmeyenDenetleyici {

    @FXML
    private VBox formKutusu;

    @FXML
    private TextField yaklasikYas;

    @FXML
    private TextField cinsiyetNotu;

    @FXML
    private TextField ayirtEdiciNot;

    @FXML
    private TextField sikayet;

    @FXML
    private RadioButton ambulans;

    @FXML
    private Label sonuc;

    @FXML
    private Button kaydetDugmesi;

    @FXML
    private VBox numaraKutusu;

    @FXML
    private Label geciciNumara;

    @FXML
    private Label kayitBilgisi;

    @FXML
    private Label triyajNotu;

    @FXML
    private Button kapatDugmesi;

    @FXML
    private Button triyajaGecDugmesi;

    /** Açılan başvuru; kayıt yapılmadıysa null. */
    private Basvuru kaydedilen;

    /** Kullanıcı "Triyaja geç"e bastıysa true. */
    private boolean triyajaGecilsin;

    /** "Triyaja geç" düğmesi gösterilsin mi (açan ekran ve rol söyler). */
    private boolean triyajaGecilebilir;

    /**
     * Kimliği bilinmeyen hastayı kim kaydedebilir? Çekirdek kayıt görevlisine ve triyaj yetkili
     * hemşireye izin verir (AcilServisYonetimi.kimligiBilinmeyenKaydet); düğme buna göre gösterilir.
     *
     * @return oturumdaki personel hasta kaydı ya da triyaj yapabiliyorsa true
     */
    public static boolean kayitYetkisiVarMi() {
        Personel aktif = Oturum.getYonetim().getAktifPersonel();
        return aktif != null && (aktif.yapabilirMi(Islem.HASTA_KAYDI) || aktif.yapabilirMi(Islem.TRIYAJ));
    }

    /**
     * Pencereyi açar; normalde kullanıcı kapatana kadar bekler (ekran görüntüsü kipinde beklemez).
     *
     * @param sahipOge           pencerenin üstünde açılacağı ekrandaki bir öğe
     * @param triyajaGecilebilir kayıttan sonra "Triyaja geç" düğmesi gösterilsin mi
     * @return pencerenin denetleyicisi (getKaydedilen, isTriyajaGecilsin); açılamadıysa null
     */
    public static KimligiBilinmeyenDenetleyici ac(Node sahipOge, boolean triyajaGecilebilir) {
        try {
            AltPencere pencere = new AltPencere("kimligi-bilinmeyen.fxml", "Kimliği bilinmeyen hasta", sahipOge);
            KimligiBilinmeyenDenetleyici denetleyici = (KimligiBilinmeyenDenetleyici) pencere.getDenetleyici();
            denetleyici.triyajaGecilebilir = triyajaGecilebilir;
            denetleyici.yaklasikYas.requestFocus();
            pencere.goster();
            return denetleyici;
        }
        catch (IOException ex) {
            System.out.println("Kimliği bilinmeyen hasta penceresi açılamadı: " + ex.getMessage());
            return null;
        }
    }

    /** @return açılan başvuru; kayıt yapılmadıysa null */
    public Basvuru getKaydedilen() {
        return kaydedilen;
    }

    /** @return kullanıcı "Triyaja geç"e bastıysa true */
    public boolean isTriyajaGecilsin() {
        return triyajaGecilsin;
    }

    /**
     * AKIŞ: "Geçici numarayla kaydet" düğmesine (ya da Enter'a) basılınca
     *   1) işaretler kaldırılır; yaklaşık yaş boşsa ya da tam sayı değilse alan adıyla bildirilir,
     *   2) AcilServisYonetimi.kimligiBilinmeyenKaydet yetkiyi denetler, KimligiBilinmeyenHasta'yı
     *      geçici numarayla ve başvuruyu kurar, kaydeder,
     *   3) başarılıysa form gizlenir, geçici numara büyük yazılır (numarayiGoster),
     *   4) hata varsa alan işaretlenir, mesaj kırmızı yazılır; pencere açık kalır.
     * FXML'deki onAction="#onKaydetClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKaydetClick() {
        EkranDenetleyici.alanIsaretle(yaklasikYas, false);
        EkranDenetleyici.alanIsaretle(sikayet, false);
        try {
            if (yaklasikYas.getText().trim().isEmpty()) {
                hata(yaklasikYas, "Yaklaşık yaş boş: tahmin edilen yaşı yazın (0-" + Kisi.EN_BUYUK_YAS + ").");
                return;
            }
            int yas = KayitTriyajYardimcisi.tamSayiOku("Yaklaşık yaş", yaklasikYas.getText());
            int gelisSekli = Basvuru.AYAKTAN;
            if (ambulans.isSelected()) {
                gelisSekli = Basvuru.AMBULANS;
            }
            kaydedilen = Oturum.getYonetim().kimligiBilinmeyenKaydet(yas, cinsiyetNotu.getText(),
                    ayirtEdiciNot.getText(), sikayet.getText(), gelisSekli);
            numarayiGoster();
        }
        catch (GecersizVeriHatasi ex) {
            Control alan = yaklasikYas;
            if ("Şikâyet".equals(ex.getAlanAdi())) {
                alan = sikayet;
            }
            hata(alan, ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hata(null, ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hata(null, Bicim.kaydedilemediMetni(ex.getMessage()));
        }
    }

    /**
     * AKIŞ: "Triyaja geç" düğmesine basılınca triyajaGecilsin true olur ve pencere kapanır;
     * pencereyi açan ekran (ac'ın dönüşünde) triyaj ekranını açar ve bu başvuruyu seçer.
     * FXML'deki onAction="#onTriyajaGecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTriyajaGecClick() {
        triyajaGecilsin = true;
        sonuc.getScene().getWindow().hide();
    }

    /**
     * AKIŞ: "Vazgeç" ya da "Kapat" düğmesine (ya da Esc'e) basılınca pencere kapanır.
     * Kayıt yapıldıysa başvuru triyaj sırasında kalır.
     * FXML'deki onAction="#onKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKapatClick() {
        sonuc.getScene().getWindow().hide();
    }

    /**
     * Ekran görüntüsü için alanlara uydurma bilgiler yazar; istenirse kaydeder.
     *
     * @param kaydet true ise "Geçici numarayla kaydet"e basılmış gibi kaydeder
     */
    public void ornekDoldur(boolean kaydet) {
        yaklasikYas.setText("70");
        cinsiyetNotu.setText("Kadın");
        ayirtEdiciNot.setText("Gri hırka, sol bileğinde saat; parkta bulundu");
        sikayet.setText("Bilinç bulanıklığı");
        ambulans.setSelected(true);
        if (kaydet) {
            onKaydetClick();
        }
    }

    /**
     * Kayıttan sonra formu gizler; geçici numarayı, protokol numarasını ve sonraki adımı yazar.
     * Enter artık "Triyaja geç"i (gösteriliyorsa) ya da "Kapat"ı çalıştırır.
     */
    private void numarayiGoster() {
        EkranDenetleyici.gosterGizle(formKutusu, false);
        EkranDenetleyici.gosterGizle(numaraKutusu, true);
        geciciNumara.setText(kaydedilen.getHasta().kimlikAnahtari());
        kayitBilgisi.setText("Protokol " + kaydedilen.getProtokolNo() + Bicim.AYRAC
                + Bicim.kimligiBilinmeyenNotu(kaydedilen.getHasta()) + Bicim.AYRAC + kaydedilen.getSikayet());
        kaydetDugmesi.setDefaultButton(false);
        EkranDenetleyici.gosterGizle(triyajaGecDugmesi, triyajaGecilebilir);
        if (triyajaGecilebilir) {
            triyajNotu.setText("Hasta triyaj sırasına alındı. Triyajı hemen yapmak için \"Triyaja geç\"e basın.");
            triyajaGecDugmesi.setDefaultButton(true);
            triyajaGecDugmesi.requestFocus();
        }
        else {
            triyajNotu.setText("Hasta triyaj sırasına alındı; triyaj hemşiresi Triyaj ekranında görür.");
            kapatDugmesi.setDefaultButton(true);
            kapatDugmesi.requestFocus();
        }
        AltPencere.boyutunuUydur(sonuc);
    }

    /**
     * Alanı işaretler, imleci oraya götürür, mesajı kırmızıyla yazar.
     *
     * @param alan  yanlış alan; null ise yalnızca mesaj yazılır
     * @param metin alanın adını içeren cümle
     */
    private void hata(Control alan, String metin) {
        if (alan != null) {
            EkranDenetleyici.alanIsaretle(alan, true);
            alan.requestFocus();
        }
        EkranDenetleyici.mesajYaz(sonuc, metin, true);
        AltPencere.boyutunuUydur(sonuc);
    }
}
