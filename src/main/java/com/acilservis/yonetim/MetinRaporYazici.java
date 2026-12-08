package com.acilservis.yonetim;

import com.acilservis.model.Raporlanabilir;
import com.acilservis.veri.IslemGunlugu;

import java.io.PrintWriter;

/*
 * DOSYA  : MetinRaporYazici.java
 * GÖREVİ : Raporu düz metin dosyasına (.txt) yazar: her bölüm büyük harfli bir başlık, her
 *          kayıt "- " ile başlayan tek satır, sonda "Etiket: değer" biçiminde özet.
 * KAVRAM : Kalıtım ve soyut metotları override etme -> RaporYazici'nin adımlarını doldurur
 *                                                                        Slide02 s.21-23, Slide04 s.4-10
 * İLİŞKİ : RaporYazici (üst sınıf); satırın metni Raporlanabilir.raporSatiri'ndan gelir.
 * NEDEN  : Günlük raporun eski biçimi korunur: ilk satır başlık, kayıtlar "- " ile başlar ve
 *          "- " ile başlayan başka satır yoktur (sayılabilsin diye).
 */
public class MetinRaporYazici extends RaporYazici {

    /** @return "txt" */
    @Override
    public String dosyaUzantisi() {
        return "txt";
    }

    /**
     * İlk satır "BAŞLIK - zaman"; altında açıklama ve hazırlayan.
     *
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    @Override
    protected void baslikYaz(PrintWriter yazici, Rapor rapor) {
        yazici.println(rapor.getBaslik() + " - " + IslemGunlugu.zamanMetni(rapor.getZaman()));
        if (!rapor.getAciklama().isEmpty()) {
            yazici.println(rapor.getAciklama());
        }
        yazici.println("Hazırlayan: " + rapor.getHazirlayan());
    }

    /**
     * Boş satır ve bölüm başlığı.
     *
     * @param yazici açık dosya
     * @param bolum  yazılan bölüm
     */
    @Override
    protected void bolumBasiYaz(PrintWriter yazici, RaporBolumu bolum) {
        yazici.println();
        yazici.println(bolum.getBaslik() + " (" + bolum.getSatirSayisi() + ")");
    }

    /**
     * "- " ve kaydın kendi tek satırlık metni.
     *
     * @param yazici açık dosya
     * @param bolum  satırın bölümü
     * @param kayit  yazılacak satır
     */
    @Override
    protected void satirYaz(PrintWriter yazici, RaporBolumu bolum, Raporlanabilir kayit) {
        yazici.println("- " + kayit.raporSatiri());
    }

    /**
     * @param yazici açık dosya
     * @param bolum  boş bölüm
     */
    @Override
    protected void bosBolumYaz(PrintWriter yazici, RaporBolumu bolum) {
        yazici.println("  (kayıt yok)");
    }

    /** @param yazici açık dosya */
    @Override
    protected void ozetBasiYaz(PrintWriter yazici) {
        yazici.println();
        yazici.println("ÖZET");
    }

    /**
     * "Etiket: değer" satırı.
     *
     * @param yazici açık dosya
     * @param etiket ne olduğu
     * @param deger  değeri
     */
    @Override
    protected void ozetSatiriYaz(PrintWriter yazici, String etiket, String deger) {
        yazici.println(etiket + ": " + deger);
    }

    /**
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    @Override
    protected void sonYaz(PrintWriter yazici, Rapor rapor) {
        yazici.println();
        yazici.println("Rapor sonu (" + rapor.toplamSatirSayisi() + " kayıt).");
    }
}
