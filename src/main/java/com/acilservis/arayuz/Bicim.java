package com.acilservis.arayuz;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : Bicim.java
 * GÖREVİ : Ekranlarda tekrar tekrar gereken küçük biçimlendirme işlerini tek yerde toplar:
 *          saat ve tarih metni, triyaj düzeyinin CSS sınıfı ve iki satırlık adı, geliş
 *          şeklinin adı, hastanın yaş-kan grubu ve alerji metni, vital bulguların metni.
 * KAVRAM : static yardımcı metotlar -> nesnesiz çağrılır                 Slide01 s.41-43
 * KAVRAM : private yapıcı -> sınıf dışından new ile nesne oluşturulamaz  Slide01 s.47-54
 * KAVRAM : Referans ve null -> ölçüm yapılmadıysa VitalBulgu null'dır    Slide01 s.28-31
 * KAVRAM : GregorianCalendar ile tarihin parçalarını okuma               Slide04 s.12-16
 * KAVRAM : switch-case                                                   NYP-hafta1 s.15-16
 * KAVRAM : Dizi -> ay ve gün adları sabit olduğu için dizide durur       NYP_Hafta3.1 s.6
 * İLİŞKİ : AnaPencereDenetleyici (saat), OzetDenetleyici ve TriyajDenetleyici (triyaj
 *          renkleri), KayitDenetleyici (tarih), Triyaj, Bekleme ve Muayene ekranları (hasta
 *          kartı, vital bulgular), YatakDenetleyici (iki satırlık düzey adı).
 *          Sınıf JavaFX kullanmaz; bu yüzden TestCalistirici onu pencere açmadan sınar.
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
     * Triyaj düzeyinin dar yerlerde (düzey düğmesi, yatak kartı) kullanılan iki satırlık adı.
     * "\n" satır sonudur; etiket metni iki satır halinde gösterir.
     *
     * @param kod Triyaj sınıfındaki kodlardan biri
     * @return ör. "Kırmızı\nkategori 1"; yeşil için "Yeşil"
     */
    public static String ikiSatirliDuzeyAdi(int kod) {
        switch (kod) {
            case Triyaj.KIRMIZI_1:
                return "Kırmızı\nkategori 1";
            case Triyaj.KIRMIZI_2:
                return "Kırmızı\nkategori 2";
            case Triyaj.SARI_1:
                return "Sarı\nkategori 1";
            case Triyaj.SARI_2:
                return "Sarı\nkategori 2";
            case Triyaj.YESIL:
                return "Yeşil";
            default:
                return "Triyaj\nbekliyor";
        }
    }

    /**
     * @param hasta bilgisi yazılacak hasta
     * @return ör. "34 yaş, A Rh+"; doğum tarihi bilinmiyorsa "yaşı bilinmiyor, Bilinmiyor"
     */
    public static String yasKanMetni(Hasta hasta) {
        // yasHesapla, doğum tarihi bilinmiyorsa -1 döndürür.
        String yas = "yaşı bilinmiyor";
        if (hasta.yasHesapla() >= 0) {
            yas = hasta.yasHesapla() + " yaş";
        }
        return yas + ", " + hasta.getKanGrubu();
    }

    /**
     * Boş not "alerji yok" demek DEĞİLDİR: metin hastanın alerji durumundan gelir.
     *
     * @param hasta bilgisi yazılacak hasta
     * @return alerjisi varsa notu; yoksa durumun adı ("Bilinen alerji yok", "Sorulmadı", "Öğrenilemedi")
     */
    public static String alerjiMetni(Hasta hasta) {
        if (hasta.getAlerjiDurumu() == Hasta.ALERJI_VAR) {
            return hasta.getAlerjiNotu();
        }
        return Hasta.alerjiDurumuAdi(hasta.getAlerjiDurumu());
    }

    /**
     * Ondalıklı sayıyı Türkçedeki gibi virgülle yazar.
     *
     * @param sayi yazılacak sayı, ör. 37.4
     * @return ör. "37,4"
     */
    public static String ondalikMetni(double sayi) {
        // String.valueOf noktalı yazar; Türkçede ondalık ayırıcı virgüldür.
        return String.valueOf(sayi).replace('.', ',');
    }

    /**
     * Altı vital bulguyu tek satırda yazar. VitalBulgu.toString() de tek satır verir, ama
     * çekirdekte ondalık ayırıcı noktadır; ekranda her yerde virgül görünsün diye metin
     * burada kurulur.
     *
     * @param vital yazılacak ölçümler; ölçüm yapılmadıysa null
     * @return ör. "Ateş 37,4 °C · nabız 108/dk · tansiyon 120/80 mmHg · solunum 18/dk · SpO2 %97";
     *         vital null ise "Ölçüm yok (gözlemle triyaj)"
     */
    public static String vitalMetni(VitalBulgu vital) {
        if (vital == null) {
            return "Ölçüm yok (gözlemle triyaj)";
        }
        return "Ateş " + ondalikMetni(vital.getAtes()) + " °C · nabız " + vital.getNabiz() + "/dk · tansiyon "
                + vital.getSistolik() + "/" + vital.getDiyastolik() + " mmHg · solunum " + vital.getSolunum()
                + "/dk · SpO2 %" + vital.getSpo2();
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
