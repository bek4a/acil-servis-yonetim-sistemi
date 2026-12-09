package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Kisi;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.Date;

/*
 * DOSYA  : KimlikBaglaDenetleyici.java
 * GÖREVİ : "Kimlik bağla" penceresinin denetleyicisidir. Kimliği bilinmeyen hasta olarak açılmış
 *          bir başvuruya gerçek kimliği (T.C. no, ad, soyad; isteğe bağlı doğum tarihi ve kan grubu)
 *          AcilServisYonetimi.kimlikBagla ile bağlar. İşlem geri alınamadığı için önce onay ister.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : static metot -> ac() pencereyi kendisi kurar                 Slide01 s.41-43
 * KAVRAM : null'ın anlamı -> kimlikBaglamaDenetle kayıtlı hastayı ya da (yeni hasta kurulacaksa)
 *          null döndürür; onay metni buna göre kurulur                  Slide01 s.28-31
 * KAVRAM : Çoklu catch; alan adı taşıyan özel istisna (getAlanAdi) hangi alanın işaretleneceğini
 *          söyler                                                       Slide03 s.18-19, s.40-41
 * KAVRAM : Nesne dizisi -> alan adları ve alanlar aynı sıradaki iki dizide  Slide01 s.70-73
 * SLAYT DIŞI: ComboBox ve Control (nedeni kimlik-bagla.fxml'de ve EkranDenetleyici'de),
 *          initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : kimlik-bagla.fxml (görünüm), AltPencere, OnayPenceresiDenetleyici, TarihCevirici,
 *          AcilServisYonetimi (kimlikBaglamaDenetle, kimlikBagla),
 *          KayitDenetleyici (geçici numarayla arama) ve AcikBasvurularDenetleyici (liste) açar.
 * NEDEN  : Biçim denetimi (boş alan, T.C. numarasının denetim haneleri: Kisi.tcNoGecerliMi) onay
 *          penceresinden ÖNCE yapılır; kullanıcı yanlış yazılmış bir numara için "bağlansın mı?"
 *          sorusunu görmesin. Asıl kurallar (ad-soyad uyuşması, açık başvuru) çekirdektedir ve ekranda
 *          tekrar yazılmaz: onaydan önce AcilServisYonetimi.kimlikBaglamaDenetle (hiçbir şeyi
 *          değiştirmeyen denetim) çağrılır. Çekirdek reddederse geri alınamaz onay hiç sorulmaz;
 *          mesajı alanın adıyla gösterilir, pencere açık kalır.
 */
public class KimlikBaglaDenetleyici {

    @FXML
    private Label basvuruBilgisi;

    @FXML
    private TextField tcNo;

    @FXML
    private TextField ad;

    @FXML
    private TextField soyad;

    @FXML
    private DatePicker dogumTarihi;

    @FXML
    private ComboBox<String> kanGrubu;

    @FXML
    private Label sonuc;

    /** Kimlik bağlanacak başvuru; ac() verir. */
    private Basvuru basvuru;

    /** Kimlik bağlandıysa başvurunun yeni hastası; bağlanmadıysa null. */
    private Hasta baglananHasta;

    /** Doğum tarihi alanının çeviricisi. */
    private TarihCevirici tarihCevirici = new TarihCevirici();

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: kan grupları Hasta.KAN_GRUPLARI'ndan
     * doldurulur, tarih alanına çevirici verilir.
     */
    @FXML
    public void initialize() {
        for (int i = 0; i < Hasta.KAN_GRUPLARI.length; i++) {
            kanGrubu.getItems().add(Hasta.KAN_GRUPLARI[i]);
        }
        kanGrubu.setValue(Hasta.KAN_GRUPLARI[0]);
        dogumTarihi.setConverter(tarihCevirici);
    }

    /**
     * Kimlik bağlama penceresini açar; normalde kullanıcı kapatana kadar bekler (ekran görüntüsü
     * kipinde beklemez).
     * AKIŞ:
     *   1) AltPencere kimlik-bagla.fxml'i yükler; bu sınıfın bir nesnesi oluşur,
     *   2) başvurunun protokol numarası, durumu ve geçici kimliği (Bicim.kimlikOzeti) yazılır,
     *   3) pencere gösterilir; kimlik bağlanınca onBaglaClick pencereyi kapatır.
     *
     * @param sahipOge pencerenin üstünde açılacağı ekrandaki bir öğe
     * @param basvuru  kimliği bilinmeyen hasta olarak açılmış başvuru
     * @return pencerenin denetleyicisi (getBaglananHasta sonucu verir); pencere açılamadıysa null
     */
    public static KimlikBaglaDenetleyici ac(Node sahipOge, Basvuru basvuru) {
        try {
            AltPencere pencere = new AltPencere("kimlik-bagla.fxml", "Kimlik bağla", sahipOge);
            KimlikBaglaDenetleyici denetleyici = (KimlikBaglaDenetleyici) pencere.getDenetleyici();
            denetleyici.basvuru = basvuru;
            denetleyici.basvuruBilgisi.setText("Protokol " + basvuru.getProtokolNo() + " ("
                    + Durum.adiniVer(basvuru.getDurum()) + ")" + Bicim.AYRAC + Bicim.kimlikOzeti(basvuru.getHasta()));
            denetleyici.tcNo.requestFocus();
            pencere.goster();
            return denetleyici;
        }
        catch (IOException ex) {
            System.out.println("Kimlik bağlama penceresi açılamadı: " + ex.getMessage());
            return null;
        }
    }

    /**
     * @param protokolNo kimlik bağlanan başvurunun protokol numarası
     * @param hasta      başvurunun bağlandığı hasta
     * @return ekranların gösterdiği başarı cümlesi
     */
    public static String basariMetni(int protokolNo, Hasta hasta) {
        return "Kimlik bağlandı: protokol " + protokolNo + " artık " + Bicim.kimlikOzeti(hasta)
                + " hastasının başvurusu. Geçici numara başvuruda kayıtlı kalır.";
    }

    /** @return kimlik bağlandıysa başvurunun yeni hastası; vazgeçildiyse null */
    public Hasta getBaglananHasta() {
        return baglananHasta;
    }

    /**
     * AKIŞ: "Kimliği bağla…" düğmesine (ya da Enter'a) basılınca
     *   1) işaretler kaldırılır; doğum tarihi okunur; boş zorunlu alan ya da denetim haneleri
     *      tutmayan T.C. numarası alan adıyla bildirilir (imleç o alana gider),
     *   2) AcilServisYonetimi.kimlikBaglamaDenetle hiçbir şeyi değiştirmeden kimlikBagla'nın bütün
     *      denetimlerini yapar; reddederse (ad-soyad kayıttakinden farklı, hastanın açık başvurusu
     *      var) alan işaretlenir ve onay SORULMAZ,
     *   3) onayMetni bu numaranın kayıtlı bir hastanın olup olmadığını söyler; onay penceresi
     *      (OnayPenceresiDenetleyici) açılır, vazgeçilirse bir şey yapılmaz,
     *   4) AcilServisYonetimi.kimlikBagla başvuruyu gerçek hastaya bağlar ve kaydeder,
     *   5) başarılıysa pencere kapanır; hata varsa alan işaretlenir, pencere açık kalır.
     * FXML'deki onAction="#onBaglaClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onBaglaClick() {
        isaretleriKaldir();
        try {
            Date dogum = tarihCevirici.alaniOku(dogumTarihi);
            if (bosAlanVarMi()) {
                return;
            }
            String numara = tcNo.getText().trim();
            if (!Kisi.tcNoGecerliMi(numara)) {
                hata(tcNo, "T.C. kimlik no geçersiz: 11 haneli olmalı, sıfırla başlamamalı ve denetim haneleri "
                        + "tutmalı.");
                return;
            }
            // Önce çekirdek denetler (hiçbir şey değiştirmeden): reddedeceği durumda (başka ad-soyad,
            // hastanın açık başvurusu) geri alınamaz onay hiç sorulmaz, hata alanın yanında görünür.
            Hasta kayitli = Oturum.getYonetim().kimlikBaglamaDenetle(basvuru.getProtokolNo(), numara,
                    ad.getText(), soyad.getText());
            if (!OnayPenceresiDenetleyici.sor(sonuc, "Kimlik bağlansın mı?", onayMetni(numara, kayitli),
                    "Kimliği bağla")) {
                return;
            }
            baglananHasta = Oturum.getYonetim().kimlikBagla(basvuru.getProtokolNo(), numara, ad.getText(),
                    soyad.getText(), dogum, kanGrubu.getValue());
            sonuc.getScene().getWindow().hide();
        }
        catch (GecersizVeriHatasi ex) {
            hata(alanBul(ex.getAlanAdi()), ex.getMessage() + ".");
        }
        catch (KayitBulunamadiHatasi ex) {
            mesaj(ex.getMessage() + ". Pencereyi kapatıp listeyi yenileyin.");
        }
        catch (YetkisizIslemHatasi ex) {
            mesaj(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            mesaj(Bicim.kaydedilemediMetni(ex.getMessage()));
        }
    }

    /**
     * AKIŞ: "Vazgeç" düğmesine (ya da Esc'e) basılınca pencere kapanır; kimlik bağlanmaz.
     * FXML'deki onAction="#onVazgecClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onVazgecClick() {
        sonuc.getScene().getWindow().hide();
    }

    /**
     * Ekran görüntüsü için alanlara uydurma bir kimlik yazar.
     *
     * @param ornekTcNo denetim haneleri tutan uydurma T.C. numarası
     */
    public void ornekDoldur(String ornekTcNo) {
        tcNo.setText(ornekTcNo);
        ad.setText("Murat");
        soyad.setText("Kaplan");
        kanGrubu.setValue("A Rh+");
    }

    /**
     * Onay penceresinin açıklaması: numara kayıtlı bir hastanınsa başvuru ona taşınır, değilse
     * yeni hasta kaydı açılır. Bu metin yalnızca çekirdeğin denetimi (kimlikBaglamaDenetle)
     * geçildikten sonra kurulur; bu yüzden anlattığı şey gerçekten olacak olandır.
     *
     * @param numara  yazılan T.C. numarası (biçimi doğru)
     * @param kayitli kimlikBaglamaDenetle'nin verdiği kayıtlı hasta; yeni hasta kurulacaksa null
     * @return açıklama cümleleri
     */
    private String onayMetni(String numara, Hasta kayitli) {
        String metin = "Protokol " + basvuru.getProtokolNo() + " (" + basvuru.getHasta().kimlikAnahtari()
                + ") bu kimliğe bağlanacak: T.C. " + numara + ", " + ad.getText().trim() + " " + soyad.getText().trim()
                + ".\n\n";
        if (kayitli != null) {
            metin = metin + "Bu T.C. numarası kayıtlı hasta " + kayitli.getAdSoyad() + " adına kayıtlı; başvuru onun "
                    + "kaydına taşınır, doğum tarihi ve kan grubu kayıttaki gibi kalır.";
        }
        else {
            metin = metin + "Bu T.C. numarasıyla kayıtlı hasta yok; yeni hasta kaydı açılır.";
        }
        return metin + "\n\nKimlik bağlama geri alınamaz.";
    }

    /**
     * Zorunlu alanlardan (T.C. no, ad, soyad) boş olan varsa İLKİNİ adıyla bildirir.
     *
     * @return boş alan varsa true
     */
    private boolean bosAlanVarMi() {
        TextField[] alanlar = {tcNo, ad, soyad};
        String[] adlar = {"T.C. kimlik no", "Ad", "Soyad"};
        for (int i = 0; i < alanlar.length; i++) {
            if (alanlar[i].getText().trim().isEmpty()) {
                hata(alanlar[i], adlar[i] + " boş bırakılamaz.");
                return true;
            }
        }
        return false;
    }

    /**
     * Çekirdeğin bildirdiği alan adına karşılık gelen alanı verir.
     *
     * @param alanAdi GecersizVeriHatasi.getAlanAdi() değeri
     * @return alan; adı bir alana karşılık gelmiyorsa ("Protokol no" gibi) null
     */
    private Control alanBul(String alanAdi) {
        if ("T.C. kimlik no".equals(alanAdi)) {
            return tcNo;
        }
        if ("Ad".equals(alanAdi) || "Ad soyad".equals(alanAdi)) {
            // "Ad soyad": ad ve soyad kayıttakiyle uyuşmuyor; ikisi de işaretlenir, imleç ada gider.
            if ("Ad soyad".equals(alanAdi)) {
                EkranDenetleyici.alanIsaretle(soyad, true);
            }
            return ad;
        }
        if ("Soyad".equals(alanAdi)) {
            return soyad;
        }
        if ("Doğum tarihi".equals(alanAdi)) {
            return dogumTarihi;
        }
        if ("Kan grubu".equals(alanAdi)) {
            return kanGrubu;
        }
        return null;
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
        mesaj(metin);
    }

    /**
     * Sonuç etiketine kırmızı mesaj yazar ve pencereyi yeni boyuta uydurur.
     *
     * @param metin yazılacak cümle
     */
    private void mesaj(String metin) {
        EkranDenetleyici.mesajYaz(sonuc, metin, true);
        AltPencere.boyutunuUydur(sonuc);
    }

    /** Bütün alanların kırmızı işaretini kaldırır. */
    private void isaretleriKaldir() {
        Control[] alanlar = {tcNo, ad, soyad, dogumTarihi, kanGrubu};
        for (int i = 0; i < alanlar.length; i++) {
            EkranDenetleyici.alanIsaretle(alanlar[i], false);
        }
    }
}
