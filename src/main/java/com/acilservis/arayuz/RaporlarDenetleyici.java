package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.yonetim.RaporYazici;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;

import java.io.File;

/*
 * DOSYA  : RaporlarDenetleyici.java
 * GÖREVİ : Yönetim ekranının "Raporlar" sekmesinin denetleyicisidir. Günlük raporu seçilen
 *          biçimde (düz metin, CSV, HTML) raporlar klasörüne yazar ve dosyanın tam yolunu gösterir;
 *          nöbet devir raporu penceresini açar; raporlar klasörünü dosya yöneticisinde açmayı önerir.
 * KAVRAM : fx:id alanları ve onAction olay metotları                     NYP_JavaFx s.30-35
 * KAVRAM : Çoklu catch; özel istisnalar ayrı ayrı yakalanır              Slide03 s.18-19
 * KAVRAM : File -> getAbsolutePath ile tam yol                          Slide03 s.43-46
 * SLAYT DIŞI: RadioButton ve ToggleGroup (nedeni yonetim-raporlar.fxml'de), initialize() (nedeni
 *          EkranDenetleyici'de).
 * İLİŞKİ : yonetim-raporlar.fxml (görünüm), YonetimDenetleyici, AcilServisYonetimi (gunlukRaporYaz,
 *          getRaporKlasoru), NobetRaporuDenetleyici (nöbet devir raporu penceresi), Oturum.klasoruAc,
 *          Bicim.raporBicimiAdi.
 * NEDEN  : Rapor dosyasının yolu tam yazılır: kullanıcı dosyayı dosya yöneticisinde bulabilsin,
 *          "Klasörü aç" açılmayan bir bilgisayarda yol yine görünsün.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMU: raporlar (HTML günlük rapor yazılmış)
 */
public class RaporlarDenetleyici extends EkranDenetleyici {

    @FXML
    private RadioButton metinSecimi;

    @FXML
    private RadioButton csvSecimi;

    @FXML
    private RadioButton htmlSecimi;

    /** Son yazılan raporun tam yolu; rapor yazılmadan gizli. */
    @FXML
    private Label dosyaYolu;

    @FXML
    private Label raporKlasoru;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: seçeneklerin yazıları Bicim'den gelir,
     * raporlar klasörünün yolu yazılır.
     */
    @FXML
    public void initialize() {
        metinSecimi.setText(Bicim.raporBicimiAdi(RaporYazici.METIN));
        csvSecimi.setText(Bicim.raporBicimiAdi(RaporYazici.CSV));
        htmlSecimi.setText(Bicim.raporBicimiAdi(RaporYazici.HTML));
        raporKlasoru.setText(getYonetim().getRaporKlasoru().getAbsolutePath());
        gosterGizle(dosyaYolu, false);
    }

    /**
     * AKIŞ: "Günlük raporu yaz" düğmesine basılınca
     *   1) seçili biçim okunur,
     *   2) AcilServisYonetimi.gunlukRaporYaz(biçim) yönetici yetkisini denetler; RaporHazirlayici
     *      bugün gelen ve hâlâ açık başvuruları, personeli ve özet sayıları hazırlar, seçilen yazıcı
     *      raporlar klasörüne tarihli adla yazar,
     *   3) dosyanın adı mavi, tam yolu altında yazılır; hata varsa nedeni kırmızı yazılır.
     * FXML'deki onAction="#onGunlukRaporClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGunlukRaporClick() {
        try {
            File dosya = getYonetim().gunlukRaporYaz(seciliBicim());
            basariGoster("Günlük rapor yazıldı (" + dosya.getName() + "). Dosyanın yeri:");
            dosyaYolu.setText(dosya.getAbsolutePath());
            gosterGizle(dosyaYolu, true);
        }
        catch (GecersizVeriHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Rapor yazılamadı: " + ex.getMessage() + ".");
        }
    }

    /**
     * AKIŞ: "Nöbet devir raporu" düğmesine basılınca NobetRaporuDenetleyici.ac nöbet devir raporu
     * penceresini açar (her rolün menüsündeki düğmeyle ve Ctrl + D ile açılan pencerenin aynısı).
     * FXML'deki onAction="#onNobetRaporuClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onNobetRaporuClick() {
        NobetRaporuDenetleyici.ac(sahipOge());
    }

    /**
     * AKIŞ: "Klasörü aç" düğmesine basılınca Oturum.klasoruAc raporlar klasörünü dosya
     * yöneticisine gönderir; gönderilemezse klasör henüz yoksa ya da bu bilgisayarda açılamıyorsa
     * bu yazılır (yol ekranda yazılı kalır).
     * FXML'deki onAction="#onKlasoruAcClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKlasoruAcClick() {
        File klasor = getYonetim().getRaporKlasoru();
        if (!klasor.isDirectory()) {
            hataGoster("Raporlar klasörü henüz yok; ilk rapor yazılınca oluşur.");
        }
        else if (Oturum.klasoruAc(klasor)) {
            basariGoster("Klasör dosya yöneticisinde açılması için gönderildi. Açılmadıysa yukarıdaki yolu kullanın.");
        }
        else {
            hataGoster("Klasör bu bilgisayarda kendiliğinden açılamıyor; yukarıdaki yolu dosya yöneticisine yazın.");
        }
    }

    /**
     * @return F1 penceresinde bu sekmenin anlatımı
     */
    @Override
    public String yardimMetni() {
        return "Raporlar: günlük rapor (bugün gelen ve hâlâ açık başvurular, bütün personel, özet sayılar) "
                + "yalnızca yönetici tarafından yazılır. Biçimi seçip \"Günlük raporu yaz\"a basın; dosyanın tam yolu "
                + "aşağıda yazar. HTML tarayıcıda, CSV tablo programında açılır.\n\nNöbet devir raporunu her rol "
                + "menüdeki \"Nöbet devir raporu\" düğmesiyle ya da Ctrl + D ile yazabilir.";
    }

    /** Rapor görüntüsü için: HTML günlük rapor yazılır, yol görünür. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        htmlSecimi.setSelected(true);
        onGunlukRaporClick();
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
}
