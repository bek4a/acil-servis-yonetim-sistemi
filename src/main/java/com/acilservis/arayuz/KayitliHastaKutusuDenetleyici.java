package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.util.ArrayList;

/*
 * DOSYA  : KayitliHastaKutusuDenetleyici.java
 * GÖREVİ : Hasta kayıt formundaki salt okunur "kayıtlı hasta" kutusunun denetleyicisidir. Bulunan
 *          hastanın kimliğini, geçmiş özetini (AcilServisYonetimi.hastaGecmisi ve
 *          sonCikistanBeriDakika) ve kayıtlı alerji bilgisini yazar; "Geçmişi göster" ile bütün
 *          başvurularını pencerede listeler. Hiçbir bilgiyi değiştirmez.
 * KAVRAM : Kapsülleme -> geçmiş listesi private alanda; dışarı yalnızca açık başvuru verilir
 *                                                                        Slide01 s.47-54
 * KAVRAM : ArrayList ve for döngüsü                                     Slide01 s.81-88
 * İLİŞKİ : kayitli-hasta-kutusu.fxml (görünüm), KayitDenetleyici (kutuyu fx:include ile alır,
 *          goster'i çağırır), HastaGecmisiDenetleyici (pencere), KayitTriyajYardimcisi.gecmisOzeti,
 *          Bicim, EkranDenetleyici.isaretOlustur.
 * NEDEN  : Kayıtlı alerji bilgisi formun alanlarına doldurulmaz, burada ayrı ve salt okunur
 *          gösterilir: formdaki alerji alanları bu başvuruda öğrenilen YENİ bilgi içindir ve çekirdek
 *          onu kayda ekler (Hasta.alerjiBilgisiEkle). Kutu kayıt ekranının denetleyicisini kısaltmak
 *          için kendi FXML dosyasına ve bu küçük denetleyiciye ayrıldı.
 */
public class KayitliHastaKutusuDenetleyici {

    @FXML
    private Label kimlik;

    @FXML
    private Label gecmisOzeti;

    @FXML
    private Label alerjiDurumu;

    @FXML
    private HBox alerjiSatiri;

    @FXML
    private Label alerjiNotu;

    /** Gösterilen hasta; kutu boşsa null. */
    private Hasta hasta;

    /** Hastanın başvuruları, en yeni önce (geçmiş penceresi için). */
    private ArrayList<Basvuru> gecmis = new ArrayList<Basvuru>();

    /**
     * Kutuyu hastanın bilgileriyle doldurur.
     * AKIŞ:
     *   1) kimlik, yaş ve kan grubu yazılır (Bicim.kimlikOzeti, yasKanMetni),
     *   2) AcilServisYonetimi.hastaGecmisi ve sonCikistanBeriDakika ile geçmiş özeti kurulur,
     *   3) kayıtlı alerji durumu ve notu yazılır; alerjisi varsa notun önüne "ALERJİ" işareti konur.
     *
     * @param gosterilecek kayıtlı hasta
     */
    public void goster(Hasta gosterilecek) {
        hasta = gosterilecek;
        kimlik.setText(Bicim.kimlikOzeti(hasta) + Bicim.AYRAC + Bicim.yasKanMetni(hasta));
        try {
            gecmis = Oturum.getYonetim().hastaGecmisi(hasta);
            gecmisOzeti.setText(KayitTriyajYardimcisi.gecmisOzeti(gecmis,
                    Oturum.getYonetim().sonCikistanBeriDakika(hasta)));
        }
        catch (YetkisizIslemHatasi ex) {
            gecmis = new ArrayList<Basvuru>();
            gecmisOzeti.setText("Geçmiş okunamadı: " + ex.getMessage());
        }
        alerjiDurumu.setText(Hasta.alerjiDurumuAdi(hasta.getAlerjiDurumu()));
        String not = hasta.getAlerjiNotu();
        if (not.trim().isEmpty()) {
            not = "yok";
        }
        alerjiNotu.setText(not);
        // Önceki hastadan kalan işaret varsa kaldırılır; yalnızca not etiketi kalır.
        alerjiSatiri.getChildren().retainAll(alerjiNotu);
        if (Bicim.alerjiBandiGerekirMi(hasta)) {
            alerjiSatiri.getChildren().add(0, EkranDenetleyici.isaretOlustur("ALERJİ", Bicim.alerjiOzeti(hasta)));
        }
    }

    /**
     * @return gösterilen hastanın kapanmamış başvurusu; yoksa null
     */
    public Basvuru acikBasvuru() {
        for (int i = 0; i < gecmis.size(); i++) {
            if (gecmis.get(i).acikMi()) {
                return gecmis.get(i);
            }
        }
        return null;
    }

    /**
     * AKIŞ: "Geçmişi göster" düğmesine basılınca HastaGecmisiDenetleyici.ac hastanın başvurularını
     * (goster'de AcilServisYonetimi.hastaGecmisi'nden alınmıştı) en yeni önce bir pencerede listeler.
     * FXML'deki onAction="#onGecmisiGosterClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onGecmisiGosterClick() {
        if (hasta != null) {
            HastaGecmisiDenetleyici.ac(kimlik, hasta, gecmis, gecmisOzeti.getText());
        }
    }
}
