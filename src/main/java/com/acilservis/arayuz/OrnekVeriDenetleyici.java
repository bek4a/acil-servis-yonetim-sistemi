package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.site.SiteDuyurusu;
import com.acilservis.yonetim.OrnekVeriUretici;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.ArrayList;

/*
 * DOSYA  : OrnekVeriDenetleyici.java
 * GÖREVİ : Yönetim ekranının "Örnek veri ve duyuru" sekmesinin denetleyicisidir. Gösterim için
 *          uydurma başvuru üretir (OrnekVeriUretici) ve projenin sitesindeki duyuruyu okur
 *          (SiteDuyurusu).
 * KAVRAM : Integer.parseInt ve NumberFormatException                    NYP_4 s.5-8
 * KAVRAM : Web'den okuma -> SiteDuyurusu, URL ve Scanner ile duyuru dosyasını okur (Scanner
 *          Slide03 s.50)
 * KAVRAM : Çoklu catch; özel türler genel türden (AcilServisHatasi) önce   Slide03 s.18-19, NYP_4 s.4
 * SLAYT DIŞI: initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yonetim-ornek.fxml (görünüm), YonetimDenetleyici, OrnekVeriUretici (sistemiDoldur),
 *          SiteDuyurusu ve WebOkuyucu (site paketi).
 * NEDEN  : Arayüz çekirdeğe yalnızca AcilServisYonetimi üzerinden ulaşır; bu sekme iki istisnadır:
 *          OrnekVeriUretici (örnek hasta üretimi) ve SiteDuyurusu (web'den duyuru okuma) çekirdeğin
 *          iş kuralı değil gösterim ve sınama araçlarıdır, hasta kaydına ya da kurala dokunmazlar;
 *          bu yüzden doğrudan çağrılırlar. Örnek hastalar yine AcilServisYonetimi'nin metotlarıyla
 *          (yetki ve kayıt kurallarıyla) eklenir.
 * NEDEN  : Duyuru ayrı bir iş parçacığında okunmaz; ders iş parçacıklarını kapsamıyor.
 *          Bunun yerine WebOkuyucu bağlanma ve okuma için kısa bir zaman aşımı koyar; site
 *          yanıt vermezse pencere en çok bu süre kadar bekler, sonra sonuç etiketine
 *          duyurunun alınamadığı yazılır.
 * NEDEN  : Bu sekmenin iki kartı iki ayrı sonuç etiketi kullanır (ornekSonucu, duyuruSonucu);
 *          üst sınıfın "sonuc" etiketi örnek veri kartındadır.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMU: ornek (10 örnek başvuru eklenmiş; görüntü kipinde ağa çıkılmaz)
 */
public class OrnekVeriDenetleyici extends EkranDenetleyici {

    /** Örnek veri üretiminde bir seferde izin verilen en çok başvuru sayısı. */
    private static final int EN_COK_ORNEK = 50;

    /** Alanın varsayılan değeri (Esc bu değere döndürür). */
    private static final String VARSAYILAN_SAYI = "10";

    @FXML
    private TextField ornekSayisi;

    @FXML
    private Label duyuruMetni;

    @FXML
    private Label duyuruSonucu;

    /** FXML yüklendikten sonra çağrılır; duyuru, ağa çıkmak gerektiği için yalnızca düğmeyle okunur. */
    @FXML
    public void initialize() {
        duyuruMetni.setText("Duyurular henüz denetlenmedi.");
    }

    /**
     * AKIŞ: "Örnek veri üret" düğmesine (ya da alanda Enter'a) basılınca
     *   1) başvuru sayısı Integer.parseInt ile okunur; sayı değilse ya da 1-50 dışındaysa
     *      alan işaretlenir ve söylenir,
     *   2) new OrnekVeriUretici() (her seferinde farklı veri) sistemiDoldur(yonetim, adet)
     *      ile uydurma hastaları farklı aşamalarda sisteme ekler; çekirdek yönetici doktor
     *      değilse YetkisizIslemHatasi atar,
     *   3) eklenen sayı mavi mesajla gösterilir; kayıt başarısızsa "kaydedilemedi" yazılır.
     * FXML'deki onAction="#onOrnekVeriClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onOrnekVeriClick() {
        alanIsaretle(ornekSayisi, false);
        int adet;
        try {
            adet = Integer.parseInt(ornekSayisi.getText().trim());
        }
        catch (NumberFormatException ex) {
            alanHatasiGoster(ornekSayisi, "Başvuru sayısı geçersiz: tam sayı olmalı (ör. 10).");
            return;
        }
        if (adet < 1 || adet > EN_COK_ORNEK) {
            alanHatasiGoster(ornekSayisi, "Başvuru sayısı geçersiz: 1 ile " + EN_COK_ORNEK + " arasında olmalı.");
            return;
        }
        try {
            int eklenen = new OrnekVeriUretici().sistemiDoldur(getYonetim(), adet);
            String not = "";
            if (eklenen < adet) {
                not = " " + (adet - eklenen) + " tanesi, T.C. numarası kayıtlı bir hastaya denk geldiği için atlandı.";
            }
            basariGoster(eklenen + " örnek başvuru eklendi." + not);
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiGoster(ex);
        }
        catch (AcilServisHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * AKIŞ: "Duyuruları denetle" düğmesine basılınca
     *   1) SiteDuyurusu nesnesi oluşturulur ve oku() çağrılır. WebOkuyucu adresi URL ile
     *      açar, bağlanma ve okuma için kısa bir zaman aşımı koyar, satırları Scanner ile
     *      okur. Bu sırada pencere bekler (ayrı iş parçacığı yoktur),
     *   2) okunan satırlar kartta gösterilir,
     *   3) isAlindi() false ise (adres yanlış, site kapalı, internet yok, süre doldu) sonuç
     *      etiketine siteye ulaşılamadığı kırmızıyla yazılır; program çalışmaya devam eder.
     * FXML'deki onAction="#onDuyuruDenetleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onDuyuruDenetleClick() {
        SiteDuyurusu duyuru = new SiteDuyurusu();
        ArrayList<String> satirlar = duyuru.oku();
        String metin = "";
        for (int i = 0; i < satirlar.size(); i++) {
            if (i > 0) {
                metin = metin + "\n";
            }
            metin = metin + satirlar.get(i);
        }
        if (duyuru.isAlindi()) {
            duyuruMetni.setText(metin);
            mesajYaz(duyuruSonucu, "Duyuru okundu: " + duyuru.getAdres(), false);
        }
        else {
            duyuruMetni.setText("Gösterilecek duyuru yok.");
            // SiteDuyurusu, okunamayan duyuruyu "Duyuru alınamadı (neden)" satırıyla bildirir.
            mesajYaz(duyuruSonucu, metin + ". Program çalışmaya devam ediyor; daha sonra yeniden deneyebilirsiniz.", true);
        }
    }

    /** Esc başvuru sayısını varsayılana döndürür, işareti ve mesajı siler. */
    @Override
    public void escTusunaBasildi() {
        ornekSayisi.setText(VARSAYILAN_SAYI);
        alanIsaretle(ornekSayisi, false);
        mesajTemizle();
    }

    /**
     * @return F1 penceresinde bu sekmenin anlatımı
     */
    @Override
    public String yardimMetni() {
        return "Örnek veri: gösterim için uydurma hasta ve başvuru ekler (yalnızca yönetici doktor). Sayıyı yazıp "
                + "Enter'a basın. Her seferinde farklı veri üretilir; sunumda hep aynı tabloyu görmek için programı "
                + "\"sunum\" argümanıyla açın.\n\nSite duyurusu: projenin web sitesindeki duyuru dosyasını okur; site "
                + "yanıt vermezse birkaç saniye sonra vazgeçilir.";
    }

    /** Rapor görüntüsü için: 10 örnek başvuru eklenir. Görüntü kipinde ağa çıkılmaz. */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        ornekSayisi.setText(VARSAYILAN_SAYI);
        onOrnekVeriClick();
    }
}
