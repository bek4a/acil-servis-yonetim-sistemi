package com.acilservis.arayuz;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.ArrayList;

/*
 * DOSYA  : GunlukDenetleyici.java
 * GÖREVİ : Yönetim ekranının "İşlem günlüğü" sekmesinin denetleyicisidir. İşlem günlüğünü en
 *          yeni kayıt üstte olacak biçimde listeler.
 * KAVRAM : ArrayList'i sondan başa dolaşan for döngüsü (en yeni kayıt üstte)  Slide01 s.81-88
 * KAVRAM : String.split -> günlük satırı ";" işaretinden parçalanır (veri paketindeki
 *          depoların dosya satırını okuma biçimiyle aynı)
 * KAVRAM : Çoklu catch                                                  Slide03 s.18-19
 * SLAYT DIŞI: ListView (nedeni yonetim-gunluk.fxml'de), initialize() (nedeni EkranDenetleyici'de).
 * İLİŞKİ : yonetim-gunluk.fxml (görünüm), YonetimDenetleyici, AcilServisYonetimi.islemGunluguOku.
 * NEDEN  : "Denetleyici dosya biçimini bilmez" kuralının bilerek bırakılmış istisnası:
 *          islemGunluguOku dosyadaki satırları olduğu gibi verir, çekirdekte gösterime hazır bir
 *          karşılığı yoktur. gunluguYaz ve gunlukSatiri, IslemGunlugu'nun satır biçimini ("# " ile
 *          başlık, "zaman;kullanıcı;mesaj") burada da bilir. Biçim IslemGunlugu'nda değişirse bu iki
 *          metot da değişmelidir.
 *
 * EKRAN GÖRÜNTÜSÜ DURUMU: gunluk (liste en üstte)
 */
public class GunlukDenetleyici extends EkranDenetleyici {

    @FXML
    private Label gunlukSayisi;

    @FXML
    private ListView<String> gunlukListesi;

    /** FXML yüklendikten sonra JavaFX tarafından çağrılır: günlük çekirdekten okunup yazılır. */
    @FXML
    public void initialize() {
        gunluguYaz();
    }

    /**
     * AKIŞ: "Yenile" düğmesine basılınca gunluguYaz AcilServisYonetimi.islemGunluguOku()'yu yeniden
     * çağırır, liste en yeni kayıt üstte olacak biçimde yeniden yazılır.
     * FXML'deki onAction="#onYenileClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onYenileClick() {
        gunluguYaz();
    }

    /** Veri değişince (her kaydedilmiş işlem günlüğe bir satır yazar) liste yenilenir. */
    @Override
    public void yenile() {
        gunluguYaz();
    }

    /**
     * @return F1 penceresinde bu sekmenin anlatımı
     */
    @Override
    public String yardimMetni() {
        return "İşlem günlüğü: her kaydedilmiş işlem (oturum açma, kayıt, triyaj, kapanış, ayar değişikliği, "
                + "yedek ...) zamanı ve yapan kullanıcıyla bir satır olarak yazılır. En yeni kayıt en üsttedir. "
                + "Günlük hiçbir zaman silinmez; yedekten geri yükleme de onu değiştirmez.";
    }

    /** Rapor görüntüsü için: liste en üstten gösterilir (yeni bir şey yapılmaz). */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        gunlukListesi.scrollTo(0);
    }

    /**
     * İşlem günlüğünü çekirdekten alıp listeye yazar. Dosyada en eski satır en üsttedir;
     * liste sondan başa dolaşılarak en yeni kayıt en üste konur.
     */
    private void gunluguYaz() {
        gunlukListesi.getItems().clear();
        try {
            ArrayList<String> satirlar = getYonetim().islemGunluguOku();
            int kayitSayisi = 0;
            for (int i = satirlar.size() - 1; i >= 0; i--) {
                String satir = satirlar.get(i);
                // "#" ile başlayan satır, alanların sırasını anlatan başlıktır; kayıt değildir.
                if (satir.startsWith("#") || satir.trim().isEmpty()) {
                    continue;
                }
                gunlukListesi.getItems().add(gunlukSatiri(satir));
                kayitSayisi++;
            }
            gunlukSayisi.setText(kayitSayisi + " kayıt, en yenisi üstte");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("İşlem günlüğü okunamadı: " + ex.getMessage() + ".");
        }
    }

    /**
     * Günlükteki "zaman;kullanıcı;mesaj" satırını iki satırlık liste metnine çevirir.
     *
     * @param satir dosyadaki satır
     * @return üstte "08.12.2026 14:05:09 · elif", altta mesaj; parça sayısı tutmazsa satırın kendisi
     */
    private static String gunlukSatiri(String satir) {
        // split'in ikinci parametresi en çok kaç parça olacağını söyler; mesajın içinde ";"
        // olsa bile (çekirdek bunu engeller) üçüncü parça bölünmez.
        String[] parcalar = satir.split(";", 3);
        if (parcalar.length < 3) {
            return satir;
        }
        return parcalar[0] + " · " + parcalar[1] + "\n" + parcalar[2];
    }
}
