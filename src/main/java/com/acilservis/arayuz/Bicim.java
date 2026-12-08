package com.acilservis.arayuz;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Triyaj;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : Bicim.java
 * GÖREVİ : Ekranlarda tekrar tekrar gereken küçük biçimlendirme işlerini tek yerde toplar:
 *          saat ve tarih metni, triyaj düzeyinin CSS sınıfı, geliş şeklinin adı.
 * KAVRAM : static yardımcı metotlar ve private yapıcı                    Slide01 s.41-43
 * KAVRAM : GregorianCalendar ile tarihin parçalarını okuma               Slide04 s.12-16
 * KAVRAM : switch-case                                                   NYP-hafta1 s.15-16
 * KAVRAM : Dizi -> ay ve gün adları sabit olduğu için dizide durur       NYP_Hafta3.1 s.6
 * İLİŞKİ : AnaPencereDenetleyici (saat), OzetDenetleyici ve TriyajDenetleyici (triyaj
 *          renkleri), KayitDenetleyici (tarih).
 * NEDEN  : Aynı biçimlendirme birden çok ekranda yazılsaydı biri değişince öbürü unutulurdu.
 */
public final class Bicim {

    /** Ay adları; Calendar.MONTH 0'dan başladığı için dizinin 0. elemanı Ocak'tır. */
    private static final String[] AY_ADLARI = {
            "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
            "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    };

    /** Gün adları; Calendar.DAY_OF_WEEK Pazar için 1 verir, bu yüzden 0. eleman Pazar'dır. */
    private static final String[] GUN_ADLARI = {
            "Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"
    };

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private Bicim() {
    }

    /**
     * @param zaman biçimlendirilecek an
     * @return "14:05:09" biçiminde saat
     */
    public static String saatMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return ikiHane(takvim.get(Calendar.HOUR_OF_DAY)) + ":" + ikiHane(takvim.get(Calendar.MINUTE))
                + ":" + ikiHane(takvim.get(Calendar.SECOND));
    }

    /**
     * @param zaman biçimlendirilecek an
     * @return "14:05" biçiminde saat ve dakika
     */
    public static String saatDakikaMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return ikiHane(takvim.get(Calendar.HOUR_OF_DAY)) + ":" + ikiHane(takvim.get(Calendar.MINUTE));
    }

    /**
     * @param zaman biçimlendirilecek an
     * @return "08.12.2026" biçiminde tarih
     */
    public static String tarihMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        // Calendar.MONTH 0'dan başlar (0 = Ocak); bu yüzden 1 eklenir.
        return ikiHane(takvim.get(Calendar.DAY_OF_MONTH)) + "." + ikiHane(takvim.get(Calendar.MONTH) + 1)
                + "." + takvim.get(Calendar.YEAR);
    }

    /**
     * @param zaman biçimlendirilecek an
     * @return "8 Aralık 2026, Salı" biçiminde uzun tarih
     */
    public static String uzunTarihMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return takvim.get(Calendar.DAY_OF_MONTH) + " " + AY_ADLARI[takvim.get(Calendar.MONTH)] + " "
                + takvim.get(Calendar.YEAR) + ", " + GUN_ADLARI[takvim.get(Calendar.DAY_OF_WEEK) - 1];
    }

    /**
     * Triyaj düzeyinin stil.css'teki renk sınıfını verir. Renk yalnızca anlam taşır; ekranda
     * her zaman düzeyin yazılı adıyla birlikte kullanılır.
     *
     * @param kod Triyaj sınıfındaki kodlardan biri
     * @return "triyaj-kirmizi", "triyaj-sari", "triyaj-yesil" ya da triyaj yapılmadıysa "triyaj-yok"
     */
    public static String triyajSinifi(int kod) {
        switch (kod) {
            case Triyaj.KIRMIZI_1:
            case Triyaj.KIRMIZI_2:
                return "triyaj-kirmizi";
            case Triyaj.SARI_1:
            case Triyaj.SARI_2:
                return "triyaj-sari";
            case Triyaj.YESIL:
                return "triyaj-yesil";
            default:
                return "triyaj-yok";
        }
    }

    /**
     * @param gelisSekli Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return ekranda gösterilecek ad
     */
    public static String gelisSekliAdi(int gelisSekli) {
        if (gelisSekli == Basvuru.AMBULANS) {
            return "112 ambulans";
        }
        return "Ayaktan";
    }

    /**
     * @param sayi 0 ile 99 arasında bir sayı
     * @return tek haneliyse başına 0 eklenmiş metin ("7" yerine "07")
     */
    public static String ikiHane(int sayi) {
        if (sayi < 10) {
            return "0" + sayi;
        }
        return String.valueOf(sayi);
    }
}
