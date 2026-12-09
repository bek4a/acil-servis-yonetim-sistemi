package com.acilservis.arayuz;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.util.ArrayList;

/*
 * DOSYA  : HastaGecmisiDenetleyici.java
 * GÖREVİ : "Hasta geçmişi" penceresinin denetleyicisidir. Kayıt ekranında bulunan hastanın bütün
 *          başvurularını (açık ve kapalı, hatalı kayıtlar dahil) en yeni önce listeler.
 * KAVRAM : static metot -> ac() pencereyi kendisi kurar                 Slide01 s.41-43
 * KAVRAM : Referans ve null -> kapanmamış başvurunun çıkış zamanı null'dır; önce denetlenir
 *                                                                        Slide01 s.28-31
 * KAVRAM : ArrayList ve for döngüsü                                     Slide01 s.81-88
 * SLAYT DIŞI: ListView (nedeni hasta-gecmisi.fxml'de).
 * İLİŞKİ : hasta-gecmisi.fxml (görünüm), AltPencere, KayitDenetleyici ("Geçmişi göster"),
 *          listeyi KayitDenetleyici AcilServisYonetimi.hastaGecmisi'nden alıp verir.
 * NEDEN  : Pencere listeyi kendisi çekmez, açan ekran verir: kayıt ekranı geçmişi özet satırı için
 *          zaten almıştır; aynı liste iki kez istenmez ve pencere çekirdeğe hiç dokunmaz.
 */
public class HastaGecmisiDenetleyici {

    /** Liste kaydırmadan en çok bu kadar satır gösterir; daha uzun geçmiş kaydırılır. */
    private static final int GORUNEN_EN_COK_SATIR = 5;

    @FXML
    private Label hastaBilgisi;

    @FXML
    private Label ozet;

    @FXML
    private ListView<String> basvurular;

    /**
     * Geçmiş penceresini açar ve kullanıcı kapatana kadar bekler (ekran görüntüsü kipinde beklemez).
     *
     * @param sahipOge   pencerenin üstünde açılacağı ekrandaki bir öğe
     * @param hasta      geçmişi gösterilen hasta
     * @param gecmis     hastanın başvuruları, en yeni önce (AcilServisYonetimi.hastaGecmisi)
     * @param ozetMetni  KayitTriyajYardimcisi.gecmisOzeti'nin cümlesi
     */
    public static void ac(Node sahipOge, Hasta hasta, ArrayList<Basvuru> gecmis, String ozetMetni) {
        try {
            AltPencere pencere = new AltPencere("hasta-gecmisi.fxml", "Hasta geçmişi", sahipOge);
            HastaGecmisiDenetleyici denetleyici = (HastaGecmisiDenetleyici) pencere.getDenetleyici();
            denetleyici.hastaBilgisi.setText(Bicim.kimlikOzeti(hasta));
            denetleyici.ozet.setText(ozetMetni);
            for (int i = 0; i < gecmis.size(); i++) {
                denetleyici.basvurular.getItems().add(satir(gecmis.get(i)));
            }
            // Liste en çok beş satır yüksekliğinde açılır; az başvuruda pencere boş kalmasın.
            int gorunenSatir = Math.max(1, Math.min(GORUNEN_EN_COK_SATIR, gecmis.size()));
            denetleyici.basvurular.setPrefHeight(gorunenSatir * denetleyici.basvurular.getFixedCellSize() + 6);
            pencere.goster();
        }
        catch (IOException ex) {
            System.out.println("Hasta geçmişi penceresi açılamadı: " + ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Kapat" düğmesine (ya da Enter'a, Esc'e) basılınca pencere kapanır.
     * FXML'deki onAction="#onKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKapatClick() {
        ozet.getScene().getWindow().hide();
    }

    /**
     * Bir başvurunun iki satırlık metni. "\n" satır sonudur; liste hücresi iki satır gösterir.
     *
     * @param basvuru yazılacak başvuru
     * @return ör. "08.12.2026 12:05 · Protokol 3 · Taburcu\nKarın ağrısı · Sarı 2 · çıkış 08.12.2026 13:55
     *         · Gastroenterit"
     */
    private static String satir(Basvuru basvuru) {
        String ust = Bicim.tarihSaatMetni(basvuru.getGelisZamani()) + Bicim.AYRAC + "Protokol "
                + basvuru.getProtokolNo() + Bicim.AYRAC + Durum.adiniVer(basvuru.getDurum());
        String alt = basvuru.getSikayet() + Bicim.AYRAC + Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu());
        if (basvuru.getCikisZamani() != null) {
            alt = alt + Bicim.AYRAC + "çıkış " + Bicim.tarihSaatMetni(basvuru.getCikisZamani());
        }
        String not = basvuru.getTaniNotu();
        if (not != null && !not.trim().isEmpty()) {
            alt = alt + Bicim.AYRAC + not.trim();
        }
        return ust + "\n" + alt;
    }
}
