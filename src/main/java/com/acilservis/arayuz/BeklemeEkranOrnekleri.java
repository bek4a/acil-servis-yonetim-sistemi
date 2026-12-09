package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.scene.Node;
import javafx.scene.control.TableView;

/*
 * DOSYA  : BeklemeEkranOrnekleri.java
 * GÖREVİ : Bekleme listesi ekranının ekran görüntüsü durumlarını (rapordaki görüntüler) hazırlar:
 *          tablonun ilk satırını, kimliği bilinmeyen ya da daha önce de gelmiş hastanın satırını
 *          seçmek, sayfayı en alta kaydırmak, "Uzun bekleyenler" görünümü boş kalmasın diye örnek
 *          bir eşik kurmak.
 * KAVRAM : static yardımcı metotlar, private yapıcı                      Slide01 s.41-43, s.47-54
 * KAVRAM : Nesneyi metoda geçirme -> ekranın tablosu parametre olarak gelir  Slide01 s.55-56
 * SLAYT DIŞI: TableView (nedeni bekleme.fxml'de); applyCss ve layout (enAltaKaydir'da).
 * İLİŞKİ : BeklemeDenetleyici.ekranGoruntusuIcinHazirla(durum) çağırır; EkranGoruntusu (kip),
 *          AcilServisYonetimi (hastaGecmisi, uzunBekleyenler, uzunBeklemeEsiginiDegistir).
 * NEDEN  : Bu kod yalnızca ekran görüntüsü kipinde, her seferinde yeniden kurulan geçici sunum
 *          klasöründe çalışır; ekranın asıl işlerinden ayrı dursun ve denetleyici kısa kalsın diye
 *          ayrı sınıftadır (KayitEkranOrnekleri ile aynı yöntem).
 */
final class BeklemeEkranOrnekleri {

    /** "uzun" durumunda sunum verisinde uzun bekleyen yoksa kullanılan eşik, dakika. */
    private static final int ORNEK_ESIK_DAKIKA = 60;

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private BeklemeEkranOrnekleri() {
    }

    /**
     * Tablonun ilk satırını seçer; tablo boşsa bir şey yapmaz.
     *
     * @param tablo ekranın başvuru tablosu
     */
    static void ilkSatiriSec(TableView<Basvuru> tablo) {
        if (!tablo.getItems().isEmpty()) {
            tablo.getSelectionModel().select(0);
        }
    }

    /**
     * Kimliği bilinmeyen hastanın başvurusunu seçer; yoksa ilk satırı.
     *
     * @param tablo ekranın başvuru tablosu
     */
    static void kimligiBilinmeyeniSec(TableView<Basvuru> tablo) {
        ilkSatiriSec(tablo);
        for (int i = 0; i < tablo.getItems().size(); i++) {
            if (!tablo.getItems().get(i).getHasta().kimligiBiliniyorMu()) {
                tablo.getSelectionModel().select(i);
                tablo.scrollTo(i);
                return;
            }
        }
    }

    /**
     * Daha önce de gelmiş bir hastanın başvurusunu seçer; yoksa ilk satırı.
     *
     * @param tablo   ekranın başvuru tablosu
     * @param yonetim yönetim nesnesi (hastaGecmisi için)
     */
    static void gecmisiOlaniSec(TableView<Basvuru> tablo, AcilServisYonetimi yonetim) {
        ilkSatiriSec(tablo);
        try {
            for (int i = 0; i < tablo.getItems().size(); i++) {
                if (yonetim.hastaGecmisi(tablo.getItems().get(i).getHasta()).size() > 1) {
                    tablo.getSelectionModel().select(i);
                    return;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            System.out.println("Ekran görüntüsü: " + ex.getMessage());
        }
    }

    /**
     * "uzun" durumu: sunum verisinde eşikten uzun bekleyen yoksa eşik ORNEK_ESIK_DAKIKA'ya indirilir
     * (yönetici oturumunda, AcilServisYonetimi.uzunBeklemeEsiginiDegistir ile). Ekran görüntüsü her
     * seferinde geçici bir sunum klasöründe alınır; gerçek veri değişmez.
     *
     * @param yonetim yönetim nesnesi
     */
    static void uzunBekleyenOlustur(AcilServisYonetimi yonetim) {
        try {
            if (yonetim.uzunBekleyenler().isEmpty()) {
                yonetim.uzunBeklemeEsiginiDegistir(ORNEK_ESIK_DAKIKA);
            }
        }
        catch (AcilServisHatasi ex) {
            // Yalnızca ekran görüntüsü kipinde çalışır; hangi türden olursa olsun mesaj yazılır.
            System.out.println("Ekran görüntüsü: " + ex.getMessage());
        }
    }

    /**
     * Sayfayı en alta kaydırır (ekran görüntüsünde hasta kartı ve kapanış düğmeleri görünsün).
     * SLAYT DIŞI: applyCss ve layout; kart az önce göründüğü için sayfanın yeni yüksekliği bir
     * sonraki çizimde hesaplanırdı, kaydırmadan önce hemen hesaplatılır (EkranGoruntusu'ndaki gibi).
     *
     * @param oge sayfanın altındaki bir öğe (hasta kartı)
     */
    static void enAltaKaydir(Node oge) {
        oge.getScene().getRoot().applyCss();
        oge.getScene().getRoot().layout();
        EkranDenetleyici.icerigiEnAltaKaydir(oge);
    }
}
