package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Islem;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Kisi;
import com.acilservis.model.Personel;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : KayitDenetleyici.java
 * GÖREVİ : "Hasta kayıt" ekranının denetleyicisidir. Formdaki bilgilerle başvuru açar (zorunlu
 *          alerji durumuyla); T.C. numarasıyla kayıtlı hastayı bulup kimlik bilgilerini forma yazar,
 *          kayıtlı alerji bilgisini ve geçmiş özetini salt okunur kutuya yazdırır; kayıttan sonra
 *          çekirdeğin alerji cümlesini (UYARI ise koyu işaretli bantla) gösterir. Geçici numara
 *          ("KB-0001") aranınca ya da ad aramasında kimliği bilinmeyen hasta seçilince normal forma
 *          değil "Kimlik bağla" penceresine gider. Kimliği bilinmeyen hasta kaydını, hasta geçmişini
 *          ve kimlik bağlamayı kendi pencereleri yapar.
 * KAVRAM : Aşırı yüklenmiş metotlar -> hastaAra(tcNo) ve hastaAra(ad, soyad), üç hastaKaydet;
 *          derleyici parametrelere bakıp hangisini çağıracağını seçer   Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Çoklu catch -> çekirdeğin attığı her istisna türü kendi catch bloğunda yakalanır
 *          (genel AcilServisHatasi bloğu neden yok: EkranDenetleyici'deki NEDEN)
 *                                                                        Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : instanceof -> bulunan hasta kimliği bilinmeyen hasta mı?      Slide02 s.37
 * KAVRAM : Anonim iç sınıf dinleyici -> alerji durumu değişince not alanı açılır  Slide05 s.23-24
 * KAVRAM : Nesneyi metoda geçirme -> bu nesne kendini arama kartına verir  Slide01 s.55-56
 * KAVRAM : Nesne dizisi -> alanlar ve alerji seçenekleri dizide; tek döngüyle işlenir  Slide01 s.70-73
 * SLAYT DIŞI: ComboBox, RadioButton, ToggleGroup, GridPane ve fx:include (nedeni kayit.fxml'de),
 *          ChangeListener (seçili düğmenin değişmesini bildiren dinleyici; slayttaki ActionListener
 *          gibi tek metodu vardır), initialize() (nedeni EkranDenetleyici'de). DatePicker labda
 *          gösterildi (NYP_JavaFx s.11). ScrollPane.setVvalue (uyarı bandı görünsün diye sayfayı en
 *          üste kaydırmak için).
 * İLİŞKİ : kayit.fxml (görünüm); KayitliHastaKutusuDenetleyici, HastaAraDenetleyici ve
 *          AcikBasvurularDenetleyici (fx:include ile gelen parçalar); KimligiBilinmeyenDenetleyici ve
 *          KimlikBaglaDenetleyici (pencereler); KayitEkranOrnekleri (ekran görüntüsü durumları);
 *          TarihCevirici, KayitTriyajYardimcisi, Bicim; AcilServisYonetimi (hastaKaydet,
 *          getSonKayitUyarisi, hastaAra, hastaGecmisi); TriyajDenetleyici ("Triyaja geç").
 * NEDEN  : Kayıtlı hasta bulununca kimlik alanları kilitlenir: çekirdek kayıtlı hastanın kimlik
 *          bilgilerini değiştirmez. Kayıtlı alerji bilgisi alanlara DOLDURULMAZ, ayrı bir kutuda
 *          salt okunur gösterilir; alerji alanları bu başvuruda öğrenilen YENİ bilgi içindir ve
 *          çekirdek onu kayda ekler (Hasta.alerjiBilgisiEkle). "Kaydet", "Hastayı bul"a basılmamış
 *          olsa bile önce T.C. numarasıyla arar: kayıtlı hasta yeni hasta sanılıp kaydedilmesin.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMLARI (-Dekran.adi=kayit -Dekran.durum=...):
 *   (boş)                 boş form, açık başvurular listesi
 *   kayitli-hasta         kayıtlı alerjisi olan, açık başvurusu olmayan hasta bulunmuş
 *   kayit-uyarisi         o hasta "Bilinen alerji yok" ile kaydedilmiş: çekirdeğin UYARI bandı
 *   hatali                yeni hasta alerji durumu seçilmeden kaydedilmeye çalışılmış: seçenekler işaretli
 *   kimligi-bilinmeyen    "Kimliği bilinmeyen hasta" penceresi doldurulmuş
 *   kimligi-bilinmeyen-kaydedildi  aynı pencere kayıttan sonra (geçici numara)
 *   kimlik-bagla          KB numarası aranmış, "Kimlik bağla" penceresi açık
 *   gecmis                kayıtlı hastanın "Hasta geçmişi" penceresi
 *   acik-basvurular       sayfa en alta kaydırılmış, açık başvurularda KB hastası seçili
 */
public class KayitDenetleyici extends EkranDenetleyici {

    @FXML
    private Button kimligiBilinmeyenDugmesi;

    @FXML
    private Label kayitliHastaNotu;

    @FXML
    private TextField tcNo;

    @FXML
    private Button hastayiBulDugmesi;

    // Salt okunur kayıtlı hasta kutusu (fx:include): kök öğe ve denetleyicisi.
    @FXML
    private Node kayitliHastaKutusu;

    @FXML
    private KayitliHastaKutusuDenetleyici kayitliHastaKutusuController;

    @FXML
    private TextField ad;

    @FXML
    private TextField soyad;

    @FXML
    private DatePicker dogumTarihi;

    @FXML
    private ComboBox<String> kanGrubu;

    @FXML
    private Label alerjiDurumuEtiketi;

    @FXML
    private ToggleGroup alerjiGrubu;

    @FXML
    private RadioButton alerjiSorulmadi;

    @FXML
    private RadioButton alerjiYok;

    @FXML
    private RadioButton alerjiVar;

    @FXML
    private RadioButton alerjiOgrenilemedi;

    @FXML
    private TextField alerjiNotu;

    @FXML
    private TextField sikayet;

    @FXML
    private RadioButton ayaktan;

    @FXML
    private RadioButton ambulans;

    @FXML
    private VBox kayitUyarisi;

    @FXML
    private Label kayitUyarisiIsareti;

    @FXML
    private Label kayitUyarisiMetni;

    @FXML
    private Label kayitUyarisiIpucu;

    // fx:include ile gelen kartların denetleyicileri; adları "fx:id + Controller".
    @FXML
    private HastaAraDenetleyici hastaAraController;

    @FXML
    private AcikBasvurularDenetleyici acikBasvurularController;

    /** Alerji seçenekleri; i. düğmenin alerji kodu i'dir (Hasta.ALERJI_SORULMADI = 0 ... 3). */
    private RadioButton[] alerjiDugmeleri;

    /** Forma aktarılmış kayıtlı hasta; yeni hasta yazılıyorsa null. */
    private Hasta kayitliHasta;

    /** Doğum tarihi alanının metin-tarih çeviricisi. */
    private TarihCevirici tarihCevirici = new TarihCevirici();

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) kan grubu seçenekleri Hasta.KAN_GRUPLARI'ndan, alerji seçeneklerinin yazısı
     *      Hasta.alerjiDurumuAdi'ndan doldurulur; hiçbir alerji seçeneği önceden seçilmez,
     *   2) alerji durumu değişince not alanını yalnızca "Alerjisi var"da açan dinleyici eklenir,
     *   3) arama kartına bu ekran verilir; "Kimliği bilinmeyen hasta" düğmesi çekirdeğin izin
     *      verdiği rolde görünür.
     */
    @FXML
    public void initialize() {
        for (int i = 0; i < Hasta.KAN_GRUPLARI.length; i++) {
            kanGrubu.getItems().add(Hasta.KAN_GRUPLARI[i]);
        }
        kanGrubu.setValue(Hasta.KAN_GRUPLARI[0]);
        dogumTarihi.setConverter(tarihCevirici);
        RadioButton[] dugmeler = {alerjiSorulmadi, alerjiYok, alerjiVar, alerjiOgrenilemedi};
        alerjiDugmeleri = dugmeler;
        for (int i = 0; i < alerjiDugmeleri.length; i++) {
            alerjiDugmeleri[i].setText(Hasta.alerjiDurumuAdi(Hasta.ALERJI_SORULMADI + i));
        }
        // Anonim iç sınıf dinleyici (Slide05 s.23-24): seçim fareyle de klavyeyle de değişebilir.
        alerjiGrubu.selectedToggleProperty().addListener(new ChangeListener<Toggle>() {
            /**
             * AKIŞ: alerji seçeneği değişince alerjiNotuAlaniniGuncelle not alanını açar ya da kapatır.
             *
             * @param deger  değişen özellik (seçili düğme)
             * @param eskisi önceki seçili düğme
             * @param yenisi yeni seçili düğme; seçim yoksa null
             */
            @Override
            public void changed(ObservableValue<? extends Toggle> deger, Toggle eskisi, Toggle yenisi) {
                alerjiNotuAlaniniGuncelle();
            }
        });
        hastaAraController.setKayitEkrani(this);
        gosterGizle(kimligiBilinmeyenDugmesi, KimligiBilinmeyenDenetleyici.kayitYetkisiVarMi());
    }

    /**
     * AKIŞ: "Kaydet" düğmesine (ya da Enter'a) basılınca
     *   1) önceki hata işaretleri ve uyarı bandı kaldırılır,
     *   2) T.C. alanında geçici numara ("KB-0001") varsa geciciNumarayiAc "Kimlik bağla"yı açar,
     *   3) form kayıtlı bir hastadan doldurulmadıysa AcilServisYonetimi.hastaAra(tcNo) ile aranır;
     *      bulunursa bilgileri forma ve kutuya gelir, kayıt YAPILMAZ (kullanıcı görüp yeniden basar),
     *   4) doğum tarihi okunur; formun üst kısmı yukarıdan aşağı denetlenir (ustAlanlardaHataVarMi:
     *      T.C. numarası, ad, soyad, sonra alerji durumu); İLK yanlış alan işaretlenir, imleç oraya gider,
     *   5) AcilServisYonetimi.hastaKaydet (dokuz parametreli) yetkiyi, T.C. numarasını, adı,
     *      alerji bilgisini ve açık başvuruyu denetler, Hasta ve Basvuru nesnelerini kurar, kaydeder,
     *   6) başarılıysa kayittanSonraGoster protokol numarasını ve getSonKayitUyarisi'ni gösterir;
     *      hata varsa hatalı alan işaretlenir; kayıt hatasında "kaydedilemedi" yazar, liste yenilenir.
     * FXML'deki onAction="#onKaydetClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKaydetClick() {
        isaretleriKaldir();
        gosterGizle(kayitUyarisi, false);
        try {
            if (geciciNumaraMi(tcNo.getText())) {
                geciciNumarayiAc(tcNo.getText());
                return;
            }
            if (kayitliHasta == null && kayitliHastayiFormaGetir()) {
                return;
            }
            Date dogum = tarihCevirici.alaniOku(dogumTarihi);
            int alerjiDurumu = seciliAlerjiDurumu();
            if (ustAlanlardaHataVarMi()) {
                return;
            }
            String not = "";
            if (alerjiDurumu == Hasta.ALERJI_VAR) {
                not = alerjiNotu.getText();
            }
            Basvuru basvuru = getYonetim().hastaKaydet(tcNo.getText().trim(), ad.getText(), soyad.getText(), dogum,
                    kanGrubu.getValue(), alerjiDurumu, not, sikayet.getText(), gelisSekli());
            kayittanSonraGoster(basvuru);
        }
        catch (GecersizVeriHatasi ex) {
            alanHatasiGoster(alanBul(ex.getAlanAdi()), ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            hataGoster(ex.getMessage() + ". Numarayı denetleyin.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
    }

    /**
     * AKIŞ: "Hastayı bul" düğmesine (ya da T.C. alanında Enter'a) basılınca
     *   1) numara boşsa alan adıyla hata verilir,
     *   2) geçici numaraysa ("KB-0001") geciciNumarayiAc "Kimlik bağla" penceresini açar,
     *   3) değilse AcilServisYonetimi.hastaAra(tcNo) çağrılır; bulunursa hastayiFormaAktar
     *      kimlik alanlarını doldurup kilitler, kayıtlı alerjiyi ve geçmiş özetini kutuya yazar,
     *   4) bulunamazsa (KayitBulunamadiHatasi) yeni hasta olarak devam edilmesi söylenir.
     * FXML'deki onAction="#onHastayiBulClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onHastayiBulClick() {
        isaretleriKaldir();
        gosterGizle(kayitUyarisi, false);
        String aranan = tcNo.getText().trim();
        if (aranan.isEmpty()) {
            alanHatasiGoster(tcNo, "T.C. kimlik no boş: aramak için 11 haneli numarayı ya da geçici numarayı yazın.");
            return;
        }
        try {
            if (geciciNumaraMi(aranan)) {
                geciciNumarayiAc(aranan);
                return;
            }
            hastayiFormaAktar(getYonetim().hastaAra(aranan));
        }
        catch (KayitBulunamadiHatasi ex) {
            // Bulunamaması hata değil: hasta ilk kez geliyor olabilir.
            basariGoster(ex.getMessage() + ". Yeni hasta ise öbür bilgileri doldurup Kaydet'e basın.");
            ad.requestFocus();
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * AKIŞ: "Temizle" düğmesine (ya da Esc'e) basılınca bütün alanlar boşaltılır, kilitler
     * açılır, kayıtlı hasta kutusu ve uyarı bandı gizlenir, sonuç mesajı silinir.
     * FXML'deki onAction="#onTemizleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTemizleClick() {
        formuTemizle();
        gosterGizle(kayitUyarisi, false);
        mesajTemizle();
    }

    /**
     * AKIŞ: "Kimliği bilinmeyen hasta…" düğmesine basılınca
     *   1) KimligiBilinmeyenDenetleyici.ac pencereyi açar; "Triyaja geç" yalnızca triyaj yetkisi
     *      olan rolde gösterilir,
     *   2) pencere kapanınca açık başvurular yenilenir; kayıt yapıldıysa geçici numara mavi yazılır,
     *   3) kullanıcı "Triyaja geç"e bastıysa ana pencere triyaj ekranını açar, TriyajDenetleyici
     *      yeni başvuruyu seçer.
     * FXML'deki onAction="#onKimligiBilinmeyenClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKimligiBilinmeyenClick() {
        KimligiBilinmeyenDenetleyici pencere = KimligiBilinmeyenDenetleyici.ac(sahipOge(), triyajYetkisiVarMi());
        if (pencere == null || pencere.getKaydedilen() == null) {
            return;
        }
        Basvuru basvuru = pencere.getKaydedilen();
        acikBasvurularController.yenile();
        basariGoster("Kimliği bilinmeyen hasta kaydedildi: geçici numara " + basvuru.getHasta().kimlikAnahtari()
                + ", protokol " + basvuru.getProtokolNo() + ". Hasta triyaj sırasına alındı.");
        if (pencere.isTriyajaGecilsin() && Oturum.getAnaPencere() != null) {
            EkranDenetleyici ekran = Oturum.getAnaPencere().ekranAc("triyaj.fxml");
            // instanceof: triyaj ekranı açılabildiyse dönüşüm güvenlidir (Slide02 s.37).
            if (ekran instanceof TriyajDenetleyici) {
                ((TriyajDenetleyici) ekran).basvuruyuSec(basvuru.getProtokolNo());
            }
        }
    }

    /**
     * Kayıtlı hastanın kimlik bilgilerini forma yazıp kilitler; kayıtlı alerji bilgisini ve geçmiş
     * özetini salt okunur kutuya yazar. Alerji alanları boş kalır (yeni bilgi içindir). Hastanın
     * kapanmamış başvurusu varsa yeni başvurunun açılamayacağı kırmızıyla yazılır. Arama kartı da
     * bunu çağırır. Kimliği bilinmeyen hasta (ad aramasında "Kimliği Bilinmeyen" kaydı da çıkar)
     * forma yazılmaz: onun başvurusunda "Kimlik bağla" açılır.
     *
     * @param hasta forma aktarılacak hasta
     */
    public void hastayiFormaAktar(Hasta hasta) {
        isaretleriKaldir();
        gosterGizle(kayitUyarisi, false);
        if (!hasta.kimligiBiliniyorMu()) {
            // Geçici numarayla normal kayıt açılmaz (çekirdek reddeder); doğru yol kimlik bağlamaktır.
            try {
                kimlikBaglamayiAc(hasta);
            }
            catch (KayitBulunamadiHatasi ex) {
                hataGoster(ex.getMessage() + ".");
            }
            catch (YetkisizIslemHatasi ex) {
                hataGoster(ex.getMessage() + ".");
            }
            return;
        }
        kayitliHasta = hasta;
        tcNo.setText(hasta.getTcNo());
        ad.setText(hasta.getAd());
        soyad.setText(hasta.getSoyad());
        tarihCevirici.alanaYaz(dogumTarihi, hasta.getDogumTarihi());
        kanGrubu.setValue(hasta.getKanGrubu());
        alerjiGrubu.selectToggle(null);
        alerjiNotu.clear();
        kimlikAlanlariniKilitle(true);
        kayitliHastaKutusuController.goster(hasta);
        Basvuru acik = kayitliHastaKutusuController.acikBasvuru();
        if (acik != null) {
            // Çekirdek bu hastaya ikinci başvuru açmaz; kullanıcı kaydetmeden önce öğrensin.
            hataGoster("Kayıtlı hasta bulundu: " + hasta.getAdSoyad() + ". Kapanmamış başvurusu var (protokol "
                    + acik.getProtokolNo() + ", " + Durum.adiniVer(acik.getDurum()) + "); yeni başvuru açılamaz. "
                    + "Başvuru alttaki \"Açık başvurular\" listesinde.");
        }
        else {
            basariGoster("Kayıtlı hasta bulundu: " + hasta.getAdSoyad() + ". Alerji durumunu sorup şikâyeti ve geliş "
                    + "şeklini yazın; başka bir hasta için Temizle'ye basın.");
        }
        alerjiSorulmadi.requestFocus();
    }

    /**
     * Başka bir ekrandan (triyaj ekranındaki kimliği bilinmeyen hasta kaydı gibi) ya da çekirdekten
     * değişiklik gelince açık başvurular listesi yenilenir; yazılmakta olan form silinmez.
     */
    @Override
    public void yenile() {
        acikBasvurularController.yenile();
    }

    /** Esc formu temizler ("Temizle" düğmesiyle aynı). */
    @Override
    public void escTusunaBasildi() {
        onTemizleClick();
    }

    /**
     * @return F1 yardım penceresinde görünen metin
     */
    @Override
    public String yardimMetni() {
        return "Yeni gelen hastanın başvurusu bu ekranda açılır. T.C. kimlik numarasını yazıp Enter'a (ya da "
                + "\"Hastayı bul\"a) basın: hasta daha önce geldiyse kimlik bilgileri forma, kayıtlı alerji bilgisi "
                + "ve önceki başvurularının özeti gri kutuya gelir. Kayıtlı bilgiler değiştirilmez; bu başvuruda "
                + "öğrenilen yeni alerji kayda EKLENİR.\n\n"
                + "Alerji durumu zorunludur: hastaya sorun ve dört seçenekten birini işaretleyin (sorulamadıysa "
                + "\"Sorulmadı\"). Not yalnızca \"Alerjisi var\" seçilince yazılır. Kayıttan sonra alerji bilgisinde "
                + "bir çelişki varsa formun üstünde koyu \"UYARI\" bandı çıkar; hekime ve triyaj hemşiresine "
                + "bildirin.\n\n"
                + "Kimliği öğrenilemeyen hasta için üstteki \"Kimliği bilinmeyen hasta\" düğmesini kullanın; hasta "
                + "\"KB-0001\" gibi geçici bir numara alır. Kimliği öğrenilince bu numarayı T.C. alanına yazıp arayın "
                + "ya da alttaki listeden seçin: \"Kimlik bağla\" açılır. Kimlik bağlama geri alınamaz.\n\n"
                + "Alttaki \"Açık başvurular\" listesinde yanlışlıkla açılmış bir başvuru, yetkiniz varsa nedeni "
                + "yazılarak \"Hatalı kayıt\" olarak kapatılır; başvuru silinmez ve geri alınabilir.";
    }

    /** Ekran görüntüsü için varsayılan durum: boş form (bkz. dosya başındaki durum listesi). */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        tcNo.requestFocus();
    }

    /**
     * Ekran görüntüsü kipinde istenen durumu hazırlar (adlar dosya başında). Durumlar sunum
     * verisiyle çalışır; kayıt yapan durum geçici klasöre yazar.
     *
     * @param durum durumun adı
     */
    @Override
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (durum.equals("kayitli-hasta") || durum.equals("kayit-uyarisi") || durum.equals("gecmis")) {
            KayitEkranOrnekleri.kayitliHastaDurumu(this, durum);
        }
        else if (durum.equals("hatali")) {
            // Yeni hasta; alerji durumu seçilmeden kaydedilmeye çalışılır (uydurma T.C. numarası).
            tcNo.setText("10000000146");
            ad.setText("Deniz");
            soyad.setText("Arslan");
            sikayet.setText("Baş dönmesi");
            onKaydetClick();
        }
        else if (durum.startsWith("kimligi-bilinmeyen")) {
            // "Triyaja geç" gerçek kullanımdaki gibi yalnızca triyaj yetkisi olan rolde görünür.
            KimligiBilinmeyenDenetleyici pencere = KimligiBilinmeyenDenetleyici.ac(sahipOge(), triyajYetkisiVarMi());
            if (pencere != null) {
                pencere.ornekDoldur(durum.endsWith("kaydedildi"));
            }
        }
        else if (durum.equals("kimlik-bagla") || durum.equals("acik-basvurular")) {
            KayitEkranOrnekleri.kimligiBilinmeyenDurumu(this, acikBasvurularController, durum);
        }
        else {
            super.ekranGoruntusuIcinHazirla(durum);
        }
    }

    // ================================================================== ekran görüntüsü için

    /**
     * Ekran görüntüsü için T.C. alanına numara yazıp "Hastayı bul"a basar.
     *
     * @param numara T.C. numarası ya da geçici numara
     */
    void ornekAra(String numara) {
        tcNo.setText(numara);
        onHastayiBulClick();
    }

    /** Ekran görüntüsü için kayıtlı hasta kutusundaki "Geçmişi göster"e basar. */
    void ornekGecmisiGoster() {
        kayitliHastaKutusuController.onGecmisiGosterClick();
    }

    /**
     * Ekran görüntüsü için T.C. alanına aramadan numara yazar.
     *
     * @param numara yazılacak numara
     */
    void ornekNumaraYaz(String numara) {
        tcNo.setText(numara);
    }

    /**
     * Ekran görüntüsü için alerji durumunu, notu, şikâyeti yazar ve (istenirse) kaydeder.
     *
     * @param alerjiKodu Hasta.ALERJI_ ile başlayan kod
     * @param not        yeni alerji notu ("Alerjisi var" için); yoksa boş metin
     * @param kaydet     true ise "Kaydet"e basılmış gibi kaydeder
     */
    void ornekDoldur(int alerjiKodu, String not, boolean kaydet) {
        alerjiDugmeleri[alerjiKodu].setSelected(true);
        alerjiNotu.setText(not);
        sikayet.setText("Baş dönmesi");
        if (kaydet) {
            onKaydetClick();
        }
    }

    // ================================================================== yardımcı metotlar

    /**
     * Formdaki T.C. numarasıyla kayıtlı hasta var mı diye bakar. Varsa bilgilerini forma ve kutuya
     * getirir, kaydın yapılmadığını kırmızıyla söyler; yazılan ad soyad ya da tarih kayıttakinden
     * farklıysa bunu ayrıca belirtir.
     *
     * @return kayıtlı hasta bulunup forma getirildiyse true; bu numarayla kayıt yoksa false
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    private boolean kayitliHastayiFormaGetir() throws YetkisizIslemHatasi {
        Hasta hasta;
        try {
            hasta = getYonetim().hastaAra(tcNo.getText().trim());
        }
        catch (KayitBulunamadiHatasi ex) {
            // Bulunamaması hata değildir: hasta ilk kez geliyor, yeni kayıt açılacak.
            return false;
        }
        // hastayiFormaAktar alanların üzerine yazacağı için kullanıcının yazdıkları önce saklanır.
        String yazilanAdSoyad = (ad.getText().trim() + " " + soyad.getText().trim()).trim();
        String yazilanSikayet = sikayet.getText();
        hastayiFormaAktar(hasta);
        sikayet.setText(yazilanSikayet);
        String mesaj = "Bu T.C. kimlik numarasıyla kayıtlı hasta var: " + hasta.getAdSoyad()
                + ". Kayıt yapılmadı; kayıtlı bilgiler forma ve gri kutuya getirildi.";
        // equalsIgnoreCase büyük-küçük harf farkını önemsemez ("ali kaya" ile "Ali Kaya" aynıdır).
        if (!yazilanAdSoyad.isEmpty() && !yazilanAdSoyad.equalsIgnoreCase(hasta.getAdSoyad())) {
            mesaj = mesaj + " Yazdığınız ad soyad (" + yazilanAdSoyad + ") kayıttakinden farklı: numarayı denetleyin.";
        }
        hataGoster(mesaj + " Alerji durumunu seçip yeniden Kaydet'e basın.");
        return true;
    }

    /**
     * Geçici numarayla bulunan hastanın başvurusunda "Kimlik bağla" penceresini açar. Numara bir
     * gerçek hastaya zaten bağlanmışsa o hasta normal forma aktarılır.
     *
     * @param numara T.C. alanına yazılan geçici numara
     * @throws YetkisizIslemHatasi   oturum açılmamışsa
     * @throws KayitBulunamadiHatasi bu numarayla kayıt yoksa
     */
    private void geciciNumarayiAc(String numara) throws YetkisizIslemHatasi, KayitBulunamadiHatasi {
        int sira = KimligiBilinmeyenHasta.numaraSirasi(numara.trim().toUpperCase());
        String duzgun = KimligiBilinmeyenHasta.numaraUret(sira);
        Hasta hasta = getYonetim().hastaAra(duzgun);
        if (hasta.kimligiBiliniyorMu()) {
            hastayiFormaAktar(hasta);
            basariGoster(duzgun + " geçici numarası " + Bicim.kimlikOzeti(hasta) + " hastasına bağlanmış; kayıtlı "
                    + "bilgileri forma getirildi.");
            return;
        }
        kimlikBaglamayiAc(hasta);
    }

    /**
     * Kimliği bilinmeyen hastanın başvurusunda "Kimlik bağla" penceresini açar; pencere kapanınca
     * açık başvurular yenilenir ve sonuç yazılır.
     *
     * @param hasta kimliği bilinmeyen hasta (geçici numarayla ya da ad aramasıyla bulunmuş)
     * @throws YetkisizIslemHatasi   oturum açılmamışsa
     * @throws KayitBulunamadiHatasi hastanın başvurusu yoksa
     */
    private void kimlikBaglamayiAc(Hasta hasta) throws YetkisizIslemHatasi, KayitBulunamadiHatasi {
        String numara = hasta.kimlikAnahtari();
        ArrayList<Basvuru> gecmis = getYonetim().hastaGecmisi(hasta);
        if (gecmis.isEmpty()) {
            throw new KayitBulunamadiHatasi(numara + " numarasıyla açılmış başvuru bulunamadı");
        }
        // Geçmiş en yeni önce gelir; kimliği bilinmeyen hastanın tek başvurusu vardır.
        Basvuru basvuru = gecmis.get(0);
        KimlikBaglaDenetleyici pencere = KimlikBaglaDenetleyici.ac(sahipOge(), basvuru);
        acikBasvurularController.yenile();
        if (pencere != null && pencere.getBaglananHasta() != null) {
            formuTemizle();
            basariGoster(KimlikBaglaDenetleyici.basariMetni(basvuru.getProtokolNo(), pencere.getBaglananHasta()));
        }
        else {
            basariGoster(numara + " kimliği bilinmeyen hastanın geçici numarası; bu numarayla normal kayıt "
                    + "açılmaz. Kimlik bağlanmadı.");
        }
    }

    /**
     * Kayıttan sonra protokol numarasını mavi yazar, formu boşaltır, listeyi yeniler ve çekirdeğin
     * alerji cümlesini (getSonKayitUyarisi) uyarı bandında gösterir.
     *
     * @param basvuru açılan başvuru
     */
    private void kayittanSonraGoster(Basvuru basvuru) {
        String uyari = getYonetim().getSonKayitUyarisi();
        String hastaTuru = "yeni hasta";
        if (kayitliHasta != null) {
            hastaTuru = "kayıtlı hasta";
        }
        formuTemizle();
        acikBasvurularController.yenile();
        basariGoster("Başvuru açıldı. Protokol no " + basvuru.getProtokolNo() + ": " + basvuru.getHasta().getAdSoyad()
                + " (" + hastaTuru + ") triyaj sırasına alındı.");
        if (uyari == null) {
            return;
        }
        boolean kritik = KayitTriyajYardimcisi.uyariMi(uyari);
        kayitUyarisiMetni.setText(uyari);
        kayitUyarisiIsareti.getStyleClass().remove("isaret-dolu");
        kayitUyarisi.getStyleClass().remove("kritik-uyari");
        if (kritik) {
            kayitUyarisiIsareti.setText("UYARI");
            // Koyu (lacivert dolu) işaret ve kalın kenarlı bant: triyaj rengi değildir, gözden kaçmaz.
            kayitUyarisiIsareti.getStyleClass().add("isaret-dolu");
            kayitUyarisi.getStyleClass().add("kritik-uyari");
            kayitUyarisiIpucu.setText("Kayıttaki alerji bilgisi değiştirilmedi. Hekime ve triyaj hemşiresine "
                    + "hemen bildirin; ilaç vermeden önce hastaya yeniden sorulmalı.");
        }
        else {
            kayitUyarisiIsareti.setText("ALERJİ BİLGİSİ");
            kayitUyarisiIpucu.setText("Kayıtlı alerji bilgisinin son hali hastanın kartında görünür.");
        }
        gosterGizle(kayitUyarisi, true);
        // Bant ekranın en üstündedir; kullanıcı sayfayı aşağı kaydırmış olsa da görsün.
        icerigiEnUsteKaydir();
    }

    /**
     * İçerik alanını (ana penceredeki kaydırma kutusu) en üste kaydırır. Ortak yardımcılarda
     * yalnızca en alta kaydıran metot (EkranDenetleyici.icerigiEnAltaKaydir) var; bu onun eşidir.
     */
    private void icerigiEnUsteKaydir() {
        // Üst öğelere doğru yürünür; ilk ScrollPane içerik alanıdır (instanceof, Slide02 s.37).
        Parent ust = kayitUyarisi.getParent();
        while (ust != null && !(ust instanceof ScrollPane)) {
            ust = ust.getParent();
        }
        if (ust != null) {
            ((ScrollPane) ust).setVvalue(0.0);
        }
    }

    /**
     * Formun alerji durumuna kadar olan kısmını yukarıdan aşağı denetler ve İLK yanlış alanı
     * gösterir. Çekirdek alerji durumunu T.C. numarasından önce denetlediği için bu sıra burada
     * kurulur: imleç ekranda en üstteki yanlış alana gitsin. T.C. numarasının kuralı çekirdekten
     * gelir (Kisi.tcNoGecerliMi); ad ve soyadın öbür kuralları kayıtta çekirdekte denetlenir.
     *
     * @return yanlış alan bulunduysa true (mesaj yazıldı)
     */
    private boolean ustAlanlardaHataVarMi() {
        if (!Kisi.tcNoGecerliMi(tcNo.getText().trim())) {
            alanHatasiGoster(tcNo, "T.C. kimlik no geçersiz: 11 haneli olmalı, sıfırla başlamamalı ve denetim haneleri "
                    + "tutmalı.");
            return true;
        }
        if (ad.getText().trim().isEmpty() || soyad.getText().trim().isEmpty()) {
            Control bos = ad;
            if (!ad.getText().trim().isEmpty()) {
                bos = soyad;
            }
            alanHatasiGoster(bos, "Ad ve soyad boş bırakılamaz.");
            return true;
        }
        if (seciliAlerjiDurumu() < 0) {
            for (int i = 0; i < alerjiDugmeleri.length; i++) {
                alanIsaretle(alerjiDugmeleri[i], true);
            }
            alanHatasiGoster(alerjiSorulmadi, "Alerji durumu seçilmedi: hastaya sorup dört seçenekten birini "
                    + "işaretleyin (sorulamadıysa \"Sorulmadı\").");
            return true;
        }
        return false;
    }

    /** Not alanını yalnızca "Alerjisi var" seçiliyken açar; kapanınca yazılan not silinir. */
    private void alerjiNotuAlaniniGuncelle() {
        boolean alerjisiVar = alerjiVar.isSelected();
        alerjiNotu.setDisable(!alerjisiVar);
        if (!alerjisiVar) {
            alerjiNotu.clear();
            alanIsaretle(alerjiNotu, false);
        }
        String ipucu = "Önce \"Alerjisi var\"ı seçin";
        if (alerjisiVar && kayitliHasta != null) {
            ipucu = "Yeni öğrenilen alerji; kayıtlı nota eklenir (ör. Aspirin)";
        }
        else if (alerjisiVar) {
            ipucu = "Neye alerjisi var? (ör. Penisilin)";
        }
        alerjiNotu.setPromptText(ipucu);
        for (int i = 0; i < alerjiDugmeleri.length; i++) {
            alanIsaretle(alerjiDugmeleri[i], false);
        }
    }

    /** Bütün form alanlarını boşaltır, kilitleri açar, kayıtlı hasta kutusunu gizler. */
    private void formuTemizle() {
        kayitliHasta = null;
        kimlikAlanlariniKilitle(false);
        isaretleriKaldir();
        tcNo.clear();
        ad.clear();
        soyad.clear();
        tarihCevirici.alaniTemizle(dogumTarihi);
        kanGrubu.setValue(Hasta.KAN_GRUPLARI[0]);
        alerjiGrubu.selectToggle(null);
        alerjiNotu.clear();
        sikayet.clear();
        ayaktan.setSelected(true);
        tcNo.requestFocus();
    }

    /**
     * Kayıtlı hastanın kimlik alanlarını kilitler ya da açar; kayıtlı hasta kutusunu gösterir ya da
     * gizler. Metin alanları yalnızca okunur yapılır (yazı okunaklı kalsın diye); tarih ve kan
     * grubu kapatılır. Alerji alanları kilitlenmez: yeni bilgi içindir.
     *
     * @param kilitli true ise kilitlenir
     */
    private void kimlikAlanlariniKilitle(boolean kilitli) {
        TextField[] metinAlanlari = {tcNo, ad, soyad};
        for (int i = 0; i < metinAlanlari.length; i++) {
            metinAlanlari[i].setEditable(!kilitli);
            metinAlanlari[i].getStyleClass().remove("kilitli");
            if (kilitli) {
                metinAlanlari[i].getStyleClass().add("kilitli");
            }
        }
        dogumTarihi.setDisable(kilitli);
        kanGrubu.setDisable(kilitli);
        hastayiBulDugmesi.setDisable(kilitli);
        gosterGizle(kayitliHastaNotu, kilitli);
        gosterGizle(kayitliHastaKutusu, kilitli);
        if (kilitli) {
            alerjiDurumuEtiketi.setText("Bu başvuruda alerji");
        }
        else {
            alerjiDurumuEtiketi.setText("Alerji durumu");
        }
        alerjiNotuAlaniniGuncelle();
    }

    /**
     * Çekirdeğin bildirdiği alan adına göre formdaki alanı verir. Adlar model sınıflarındaki
     * GecersizVeriHatasi çağrılarında yazılanlardır.
     *
     * @param alanAdi GecersizVeriHatasi.getAlanAdi() değeri
     * @return alan; bilinmeyen adda T.C. alanı (imleç bir yere gitsin)
     */
    private Control alanBul(String alanAdi) {
        if ("Ad".equals(alanAdi) || "Ad soyad".equals(alanAdi)) {
            if ("Ad soyad".equals(alanAdi)) {
                alanIsaretle(soyad, true);
            }
            return ad;
        }
        Control[] alanlar = {soyad, dogumTarihi, kanGrubu, alerjiNotu, alerjiSorulmadi, sikayet};
        String[] adlar = {"Soyad", "Doğum tarihi", "Kan grubu", "Alerji notu", "Alerji durumu", "Şikâyet"};
        for (int i = 0; i < adlar.length; i++) {
            if (adlar[i].equals(alanAdi)) {
                return alanlar[i];
            }
        }
        return tcNo;
    }

    /** Formdaki bütün kırmızı çerçeveleri kaldırır. */
    private void isaretleriKaldir() {
        Control[] alanlar = {tcNo, ad, soyad, dogumTarihi, kanGrubu, alerjiNotu, sikayet};
        for (int i = 0; i < alanlar.length; i++) {
            alanIsaretle(alanlar[i], false);
        }
        for (int i = 0; i < alerjiDugmeleri.length; i++) {
            alanIsaretle(alerjiDugmeleri[i], false);
        }
    }

    /**
     * @return seçili alerji seçeneğinin kodu (Hasta.ALERJI_ ile başlayan); seçim yoksa -1
     */
    private int seciliAlerjiDurumu() {
        for (int i = 0; i < alerjiDugmeleri.length; i++) {
            if (alerjiDugmeleri[i].isSelected()) {
                return Hasta.ALERJI_SORULMADI + i;
            }
        }
        return -1;
    }

    /**
     * Kimliği bilinmeyen hasta kaydından sonra "Triyaja geç" önerilsin mi? Triyaj ekranını yalnızca
     * triyaj yapabilen rol açar; kararı rolün yapabilirMi gövdesi verir (çok biçimlilik).
     *
     * @return oturumdaki personel triyaj yapabiliyorsa true
     */
    private boolean triyajYetkisiVarMi() {
        Personel aktif = getYonetim().getAktifPersonel();
        return aktif != null && aktif.yapabilirMi(Islem.TRIYAJ);
    }

    /** @return seçili geliş şekli: Basvuru.AMBULANS ya da Basvuru.AYAKTAN */
    private int gelisSekli() {
        if (ambulans.isSelected()) {
            return Basvuru.AMBULANS;
        }
        return Basvuru.AYAKTAN;
    }

    /**
     * @param metin T.C. alanındaki metin
     * @return metin kimliği bilinmeyen hastanın geçici numarası biçimindeyse ("KB-0001") true
     */
    private static boolean geciciNumaraMi(String metin) {
        // "kb-1" de kabul edilir: büyük harfe çevrilir ("KB-" içinde Türkçeye özgü harf yoktur).
        return KimligiBilinmeyenHasta.numaraSirasi(metin.trim().toUpperCase()) >= 1;
    }
}
