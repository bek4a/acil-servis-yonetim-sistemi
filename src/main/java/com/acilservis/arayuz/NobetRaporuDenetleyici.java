package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.RaporYazici;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

import java.io.File;
import java.io.IOException;

/*
 * DOSYA  : NobetRaporuDenetleyici.java
 * GÖREVİ : "Nöbet devir raporu" penceresinin denetleyicisidir. Her rol açabilir. Kullanıcı
 *          biçimi (düz metin, CSV, HTML) ve nöbet süresini seçer; rapor
 *          AcilServisYonetimi.nobetDevirRaporuYaz ile raporlar klasörüne yazılır. Pencere
 *          dosyanın tam yolunu gösterir ve klasörü dosya yöneticisinde açmayı önerir.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : Integer.parseInt ve NumberFormatException                    NYP_4 s.5-8
 * KAVRAM : Çoklu catch; özel istisnalar ayrı ayrı yakalanır              Slide03 s.18-19
 * KAVRAM : File -> getAbsolutePath ile tam yol, getParentFile ile klasör  Slide03 s.43-46
 * SLAYT DIŞI: RadioButton ve ToggleGroup (nedeni nobet-raporu.fxml'de); Oturum.klasoruAc
 *          (HostServices; nedeni Oturum'da).
 * İLİŞKİ : nobet-raporu.fxml (görünüm), AltPencere, AnaPencereDenetleyici (menüdeki düğme ve
 *          Ctrl + D), RaporlarDenetleyici (Yönetim ekranındaki düğme), AcilServisYonetimi
 *          (nobetDevirRaporuYaz, getRaporKlasoru, VARSAYILAN_NOBET_SAATI, EN_UZUN_NOBET_SAATI),
 *          Bicim (raporBicimiAdi).
 * NEDEN  : Nöbet süresinin varsayılanı (8 saat) bir proje varsayımıdır; pencere bunu açıkça
 *          yazar. Raporun "gelen başvuru" sayısına hatalı kayıtlar girmez (çekirdeğin kuralı).
 */
public class NobetRaporuDenetleyici {

    @FXML
    private RadioButton metinSecimi;

    @FXML
    private RadioButton csvSecimi;

    @FXML
    private RadioButton htmlSecimi;

    @FXML
    private TextField nobetSaati;

    @FXML
    private Label sonuc;

    /** Yazılan dosyanın tam yolu; rapor yazılmadan boştur. */
    @FXML
    private Label dosyaYolu;

    @FXML
    private Button klasoruAcDugmesi;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: seçeneklerin yazıları Bicim'den gelir,
     * nöbet süresi varsayılanla doldurulur, "Klasörü aç" rapor yazılana kadar gizli kalır.
     */
    @FXML
    public void initialize() {
        metinSecimi.setText(Bicim.raporBicimiAdi(RaporYazici.METIN));
        csvSecimi.setText(Bicim.raporBicimiAdi(RaporYazici.CSV));
        htmlSecimi.setText(Bicim.raporBicimiAdi(RaporYazici.HTML));
        nobetSaati.setText(String.valueOf(AcilServisYonetimi.VARSAYILAN_NOBET_SAATI));
        EkranDenetleyici.gosterGizle(klasoruAcDugmesi, false);
        EkranDenetleyici.gosterGizle(dosyaYolu, false);
    }

    /**
     * Pencereyi açar. Normalde kullanıcı kapatana kadar bekler; ekran görüntüsü kipinde hemen döner.
     *
     * @param sahipOge pencerenin üstünde açılacağı öğe
     * @return pencerenin denetleyicisi; açılamadıysa null
     */
    public static NobetRaporuDenetleyici ac(Node sahipOge) {
        try {
            AltPencere pencere = new AltPencere("nobet-raporu.fxml", "Nöbet devir raporu", sahipOge);
            NobetRaporuDenetleyici denetleyici = (NobetRaporuDenetleyici) pencere.getDenetleyici();
            pencere.goster();
            return denetleyici;
        }
        catch (IOException ex) {
            System.out.println("Nöbet devir raporu penceresi açılamadı: " + ex.getMessage());
            return null;
        }
    }

    /**
     * AKIŞ: "Raporu yaz" düğmesine (ya da Enter'a) basılınca
     *   1) nöbet süresi Integer.parseInt ile okunur; sayı değilse alan işaretlenir,
     *   2) AcilServisYonetimi.nobetDevirRaporuYaz(biçim, saat) raporu hazırlar (RaporHazirlayici)
     *      ve seçilen yazıcıyla (MetinRaporYazici, CsvRaporYazici, HtmlRaporYazici) raporlar
     *      klasörüne tarihli adla yazar; süre 1-48 dışındaysa "Nöbet süresi" hatası gelir,
     *   3) başarılıysa dosyanın tam yolu yazılır, "Klasörü aç" görünür; hata varsa nedeni yazılır.
     * FXML'deki onAction="#onYazClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYazClick() {
        EkranDenetleyici.alanIsaretle(nobetSaati, false);
        int saat;
        try {
            saat = Integer.parseInt(nobetSaati.getText().trim());
        }
        catch (NumberFormatException ex) {
            alanHatasi("Nöbet süresi geçersiz: tam sayı olmalı (ör. " + AcilServisYonetimi.VARSAYILAN_NOBET_SAATI + ").");
            return;
        }
        try {
            File dosya = Oturum.getYonetim().nobetDevirRaporuYaz(seciliBicim(), saat);
            EkranDenetleyici.mesajYaz(sonuc, "Rapor yazıldı (" + dosya.getName() + "). Dosyanın yeri:", false);
            dosyaYolu.setText(dosya.getAbsolutePath());
            EkranDenetleyici.gosterGizle(dosyaYolu, true);
            EkranDenetleyici.gosterGizle(klasoruAcDugmesi, true);
            AltPencere.boyutunuUydur(sonuc);
        }
        catch (GecersizVeriHatasi ex) {
            alanHatasi(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            EkranDenetleyici.mesajYaz(sonuc, ex.getMessage() + ".", true);
        }
        catch (VeriDosyasiHatasi ex) {
            EkranDenetleyici.mesajYaz(sonuc, "Rapor yazılamadı: " + ex.getMessage() + ".", true);
        }
        AltPencere.boyutunuUydur(sonuc);
    }

    /**
     * AKIŞ: "Klasörü aç" düğmesine basılınca Oturum.klasoruAc raporlar klasörünü işletim
     * sisteminin dosya yöneticisine gönderir; gönderilemezse bu bilgisayarda açılamadığı yazılır.
     * Yol her durumda pencerede yazılı kalır.
     * FXML'deki onAction="#onKlasoruAcClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKlasoruAcClick() {
        File klasor = Oturum.getYonetim().getRaporKlasoru();
        if (Oturum.klasoruAc(klasor)) {
            EkranDenetleyici.mesajYaz(sonuc, "Klasör dosya yöneticisinde açılması için gönderildi. "
                    + "Açılmadıysa aşağıdaki yolu kullanın:", false);
        }
        else {
            EkranDenetleyici.mesajYaz(sonuc, "Klasör bu bilgisayarda kendiliğinden açılamıyor; aşağıdaki yolu "
                    + "dosya yöneticisine yazın:", true);
        }
        dosyaYolu.setText(klasor.getAbsolutePath());
        AltPencere.boyutunuUydur(sonuc);
    }

    /**
     * AKIŞ: "Kapat" düğmesine (ya da Esc'e) basılınca pencere kapanır.
     * FXML'deki onAction="#onKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKapatClick() {
        sonuc.getScene().getWindow().hide();
    }

    /** Ekran görüntüsü için: HTML biçiminde örnek rapor yazılır, yol görünür. */
    public void ornekRaporYaz() {
        htmlSecimi.setSelected(true);
        onYazClick();
    }

    /** @return seçili biçim: RaporYazici.METIN, CSV ya da HTML */
    private int seciliBicim() {
        if (csvSecimi.isSelected()) {
            return RaporYazici.CSV;
        }
        if (htmlSecimi.isSelected()) {
            return RaporYazici.HTML;
        }
        return RaporYazici.METIN;
    }

    /**
     * Nöbet süresi alanını işaretler, imleci oraya götürür, mesajı yazar.
     *
     * @param mesaj alanın adını içeren cümle
     */
    private void alanHatasi(String mesaj) {
        EkranDenetleyici.alanIsaretle(nobetSaati, true);
        nobetSaati.requestFocus();
        EkranDenetleyici.mesajYaz(sonuc, mesaj, true);
        AltPencere.boyutunuUydur(sonuc);
    }
}
