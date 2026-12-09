package com.acilservis.arayuz;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.yonetim.RaporYazici;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : Bicim.java
 * GÖREVİ : Ekranlarda tekrar tekrar gereken küçük biçimlendirme işlerini tek yerde toplar:
 *          saat ve tarih metni, triyaj düzeyinin CSS sınıfı ve kısa adı ("Kırmızı 2"; her ekranda
 *          aynı ad), geliş şeklinin adı, hastanın yaş-kan grubu ve alerji özeti, vital bulguların
 *          metni, hastanın kısa adı ve kimlik metni (kimliği bilinmeyen hasta için geçici numara,
 *          yaklaşık yaş, cinsiyet ve ayırt edici not), süre metni ("2 sa 15 dk", "bilinmiyor"),
 *          dosya boyutu, rapor biçiminin adı, bütün ekranlarda aynı olan "kaydedilemedi" cümlesi,
 *          giriş ekranındaki "atlanan satır" uyarısı, cümle sonu noktası ve yedek klasörlerinin yolu.
 * KAVRAM : static yardımcı metotlar -> nesnesiz çağrılır                 Slide01 s.41-43
 * KAVRAM : private yapıcı -> sınıf dışından new ile nesne oluşturulamaz  Slide01 s.47-54
 * KAVRAM : Referans ve null -> ölçüm yapılmadıysa VitalBulgu null'dır    Slide01 s.28-31
 * KAVRAM : GregorianCalendar ile tarihin parçalarını okuma               Slide04 s.12-16
 * KAVRAM : switch-case                                                   NYP-hafta1 s.15-16
 * KAVRAM : Dizi -> ay ve gün adları sabit olduğu için dizide durur       NYP_Hafta3.1 s.6
 * KAVRAM : instanceof ve tür dönüşümü -> kimliği bilinmeyen hastanın kendine özgü alanları
 *          (geçici numara, cinsiyet notu) yalnızca alt sınıfta vardır    Slide02 s.34-36, s.37
 * İLİŞKİ : AnaPencereDenetleyici (saat), OzetDenetleyici ve TriyajDenetleyici (triyaj
 *          renkleri), KayitDenetleyici (tarih), Triyaj, Bekleme ve Muayene ekranları (hasta
 *          kartı, vital bulgular), düzeyi yazan bütün ekranlar (kisaDuzeyAdi), hastayı ya da
 *          süreyi yazan bütün ekranlar (kisaKimlik, kimlikOzeti, dakikaMetni), EkranDenetleyici
 *          (kayitHatasiGoster -> kaydedilemediMetni), GirisDenetleyici ve AcilServisUygulamasi
 *          (cumleBitir), YedeklerDenetleyici ve KurulumDenetleyici (yedek klasörleri), KonsolMenu
 *          (tarihSaatMetni).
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

    /** Süre bilinmediğinde (Basvuru.SURE_YOK) ekranda yazan söz. */
    public static final String SURE_BILINMIYOR = "bilinmiyor";

    /** Kimlik metinlerinin parçaları arasına konan ayraç. */
    public static final String AYRAC = " · ";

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
     * Triyaj düzeyinin tablolarda ve küçük etiketlerde kullanılan kısa adı.
     *
     * @param kod Triyaj sınıfındaki kodlardan biri
     * @return ör. "Kırmızı 1", "Sarı 2", "Yeşil"; triyaj yapılmadıysa "Triyaj bekliyor"
     */
    public static String kisaDuzeyAdi(int kod) {
        switch (kod) {
            case Triyaj.KIRMIZI_1:
                return "Kırmızı 1";
            case Triyaj.KIRMIZI_2:
                return "Kırmızı 2";
            case Triyaj.SARI_1:
                return "Sarı 1";
            case Triyaj.SARI_2:
                return "Sarı 2";
            case Triyaj.YESIL:
                return "Yeşil";
            default:
                return "Triyaj bekliyor";
        }
    }

    /**
     * @param hasta bilgisi yazılacak hasta
     * @return ör. "34 yaş, A Rh+"; doğum tarihi bilinmiyorsa "yaşı bilinmiyor, Bilinmiyor";
     *         kimliği bilinmeyen hastada "yaklaşık 40 yaş, Bilinmiyor"
     */
    public static String yasKanMetni(Hasta hasta) {
        // yasHesapla, doğum tarihi bilinmiyorsa -1 döndürür; kimliği bilinmeyen hastada
        // (override edilmiş gövde) personelin tahmin ettiği yaşı verir.
        String yas = "yaşı bilinmiyor";
        if (hasta instanceof KimligiBilinmeyenHasta) {
            yas = "yaklaşık " + hasta.yasHesapla() + " yaş";
        }
        else if (hasta.yasHesapla() >= 0) {
            yas = hasta.yasHesapla() + " yaş";
        }
        return yas + ", " + hasta.getKanGrubu();
    }

    /**
     * Ondalıklı sayıyı Türkçedeki gibi virgülle yazar (vitalMetni ve boyutMetni kullanır).
     *
     * @param sayi yazılacak sayı, ör. 37.4
     * @return ör. "37,4"
     */
    private static String ondalikMetni(double sayi) {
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

    // ================================================================== hasta kimliği

    /**
     * Hastanın kimlik numarasını ekranda yazılacak biçimde verir. Kimliği bilinmeyen hastanın
     * T.C. numarası yoktur (getTcNo() null olurdu); onun yerine geçici numara yazılır.
     *
     * @param hasta numarası yazılacak hasta
     * @return ör. "T.C. 41000000140" ya da "Geçici no KB-0007"
     */
    public static String kimlikNoMetni(Hasta hasta) {
        if (hasta instanceof KimligiBilinmeyenHasta) {
            return "Geçici no " + hasta.kimlikAnahtari();
        }
        return "T.C. " + hasta.getTcNo();
    }

    /**
     * Kimliği bilinmeyen hastayı tanımaya yarayan bilgiler: yaklaşık yaş, cinsiyet notu ve ayırt
     * edici not. Boş notlar yazılmaz.
     *
     * @param hasta bilgisi yazılacak hasta
     * @return ör. "yaklaşık 40 yaş · erkek · mavi mont"; kimliği bilinen hastada boş metin
     */
    public static String kimligiBilinmeyenNotu(Hasta hasta) {
        if (!(hasta instanceof KimligiBilinmeyenHasta)) {
            return "";
        }
        // Tür dönüşümü güvenli: yukarıda instanceof ile sınandı (Slide02 s.37).
        KimligiBilinmeyenHasta kb = (KimligiBilinmeyenHasta) hasta;
        String metin = "yaklaşık " + kb.getYaklasikYas() + " yaş";
        if (!kb.getCinsiyetNotu().trim().isEmpty()) {
            metin = metin + AYRAC + kb.getCinsiyetNotu().trim();
        }
        if (!kb.getAyirtEdiciNot().trim().isEmpty()) {
            metin = metin + AYRAC + kb.getAyirtEdiciNot().trim();
        }
        return metin;
    }

    /**
     * Hastanın listelerde ve kısa mesajlarda kullanılan kısa adı. Bütün ekranlar aynı hastayı aynı
     * adla göstersin diye tek yerde yazılır.
     *
     * @param hasta adı yazılacak hasta
     * @return kimliği bilinen hastada ad soyad, ör. "Ayşe Kaya"; kimliği bilinmeyen hastada geçici
     *         numara ve açıklama, ör. "KB-0007 · kimliği bilinmiyor"
     */
    public static String kisaKimlik(Hasta hasta) {
        if (hasta instanceof KimligiBilinmeyenHasta) {
            return hasta.kimlikAnahtari() + AYRAC + "kimliği bilinmiyor";
        }
        return hasta.getAdSoyad();
    }

    /**
     * Hastanın kimliğini tek satırda yazar. Bütün ekranlar hastayı bununla yazarsa kimliği
     * bilinmeyen hasta hiçbir yerde "T.C. null" ya da boş ad olarak görünmez.
     *
     * @param hasta yazılacak hasta
     * @return ör. "Ayşe Kaya · T.C. 41000000140" ya da
     *         "Kimliği bilinmiyor · KB-0007 · yaklaşık 40 yaş · erkek · mavi mont"
     */
    public static String kimlikOzeti(Hasta hasta) {
        if (hasta instanceof KimligiBilinmeyenHasta) {
            return "Kimliği bilinmiyor" + AYRAC + hasta.kimlikAnahtari() + AYRAC + kimligiBilinmeyenNotu(hasta);
        }
        return hasta.getAdSoyad() + AYRAC + kimlikNoMetni(hasta);
    }

    // ================================================================== alerji

    /**
     * Alerji durumunu ve notunu tek metinde verir. Metni çekirdek kurar (Hasta.alerjiUyarisi);
     * böylece her ekran aynı cümleyi gösterir.
     *
     * @param hasta bilgisi yazılacak hasta
     * @return ör. "ALERJİ: Penisilin", "Bilinen alerji yok",
     *         "Alerji durumu sorulmadı; ilaç vermeden önce sorulmalı"
     */
    public static String alerjiOzeti(Hasta hasta) {
        return hasta.alerjiUyarisi();
    }

    /**
     * Alerji bilgisinin ekranda çerçeveli uyarı bandıyla ("ALERJİ" yazılı) gösterilmesi
     * gerekip gerekmediğini söyler. Yalnızca bilinen bir alerji varsa band gösterilir;
     * "sorulmadı" ve "öğrenilemedi" düz metinle yazılır, yoksa band her hastada görünür ve
     * gözden kaçmaya başlar.
     *
     * @param hasta bakılacak hasta
     * @return alerji durumu "var" ise true
     */
    public static boolean alerjiBandiGerekirMi(Hasta hasta) {
        return hasta.getAlerjiDurumu() == Hasta.ALERJI_VAR;
    }

    // ================================================================== süre, boyut, rapor

    /**
     * Dakikayı okunur süreye çevirir. Bir saatten uzun süreler saat ve dakika olarak yazılır.
     *
     * @param dakika süre, dakika; bilinmiyorsa Basvuru.SURE_YOK (ya da eksi bir değer)
     * @return ör. "0 dk", "45 dk", "2 sa", "2 sa 15 dk"; süre bilinmiyorsa "bilinmiyor"
     */
    public static String dakikaMetni(long dakika) {
        if (dakika < 0) {
            return SURE_BILINMIYOR;
        }
        if (dakika < 60) {
            return dakika + " dk";
        }
        long saat = dakika / 60;
        long kalan = dakika % 60;
        if (kalan == 0) {
            return saat + " sa";
        }
        return saat + " sa " + kalan + " dk";
    }

    /**
     * @param zaman biçimlendirilecek an; null olabilir
     * @return "08.12.2026 14:05" biçiminde tarih ve saat; zaman null ise "bilinmiyor"
     */
    public static String tarihSaatMetni(Date zaman) {
        if (zaman == null) {
            return SURE_BILINMIYOR;
        }
        return tarihMetni(zaman) + " " + saatDakikaMetni(zaman);
    }

    /**
     * Dosya boyutunu okunur biçimde yazar (yedek listesi için). 1 KB = 1024 bayt.
     *
     * @param bayt boyut, bayt
     * @return ör. "512 bayt", "4,2 KB", "1,3 MB"
     */
    public static String boyutMetni(long bayt) {
        if (bayt < 1024) {
            return bayt + " bayt";
        }
        // Bir ondalık hane: 10 ile çarpıp tam sayıya yuvarlamak, sonra 10'a bölmek.
        double kb = Math.round(bayt * 10.0 / 1024) / 10.0;
        if (kb < 1024) {
            return ondalikMetni(kb) + " KB";
        }
        double mb = Math.round(bayt * 10.0 / (1024 * 1024)) / 10.0;
        return ondalikMetni(mb) + " MB";
    }

    /**
     * @param bicim RaporYazici.METIN, CSV ya da HTML
     * @return seçim düğmesinde yazan ad, ör. "HTML (.html, tarayıcıda açılır)"
     */
    public static String raporBicimiAdi(int bicim) {
        switch (bicim) {
            case RaporYazici.METIN:
                return "Düz metin (.txt)";
            case RaporYazici.CSV:
                return "CSV (.csv, tablo programında açılır)";
            case RaporYazici.HTML:
                return "HTML (.html, tarayıcıda açılır)";
            default:
                return "Bilinmeyen biçim";
        }
    }

    /**
     * Kayıt başarısız olduğunda (VeriDosyasiHatasi) bütün ekranların gösterdiği cümle. Çekirdek
     * böyle bir hatada işlemi bellekte ve diskte geri sarmıştır; kullanıcıya işlemin YAPILMADIĞI
     * açıkça söylenir.
     *
     * @param ayrinti istisnanın mesajı (hangi dosya, neden); null olabilir
     * @return ör. "Kaydedilemedi, işlem yapılmadı (basvurular.txt: disk dolu). Liste yenilendi."
     */
    public static String kaydedilemediMetni(String ayrinti) {
        String metin = "Kaydedilemedi, işlem yapılmadı";
        if (ayrinti != null && !ayrinti.trim().isEmpty()) {
            metin = metin + " (" + ayrinti.trim() + ")";
        }
        return metin + ". Liste yenilendi.";
    }

    /**
     * Yüklemede atlanan bozuk satırlar için giriş ekranında gösterilen cümle. Yedek klasörün TAM
     * yolu yazılır: bu yedek korunan-yedekler klasöründedir ve kendiliğinden hiç silinmez.
     *
     * @param sayi  atlanan satır sayısı
     * @param yedek atlanmadan önceki dosyaların yedeği (getSonYedekKlasoru); alınamadıysa null
     * @return gösterilecek cümle
     */
    public static String atlananSatirMetni(int sayi, File yedek) {
        String metin = "Veri dosyalarında okunamayan " + sayi + " satır atlandı; bu satırlar bir sonraki kayıtta "
                + "dosyadan çıkar.";
        if (yedek != null) {
            metin = metin + " Dosyaların önceki hali: " + yedek.getAbsolutePath() + ". Satırları oradan "
                    + "düzeltin; işiniz bitince klasörü elle silin (program silmez).";
        }
        return metin;
    }

    /**
     * Çekirdekten gelen mesajın sonuna nokta koyar; mesaj zaten nokta, soru ya da ünlem işaretiyle
     * bitiyorsa olduğu gibi bırakır. Mesajlar bir cümlenin içine yerleştirilirken kullanılır.
     *
     * @param mesaj cümle; null olabilir
     * @return noktayla biten cümle; mesaj null ya da boşsa boş metin
     */
    public static String cumleBitir(String mesaj) {
        if (mesaj == null || mesaj.trim().isEmpty()) {
            return "";
        }
        String metin = mesaj.trim();
        if (metin.endsWith(".") || metin.endsWith("?") || metin.endsWith("!")) {
            return metin;
        }
        return metin + ".";
    }

    /**
     * Yedeklerin toplandığı klasör: veri klasörünün içindeki "yedekler" (adı çekirdekteki
     * VeriYedekleyici.YEDEK_KLASORU_ADI sabitinden). Yedekler ve Sistem bilgisi ekranları tam
     * yolunu gösterir.
     *
     * @param veri veri klasörü (AcilServisYonetimi.getVeriKlasoru)
     * @return yedek klasörü (var olmayabilir)
     */
    public static File yedekKlasoru(File veri) {
        return new File(veri, VeriYedekleyici.YEDEK_KLASORU_ADI);
    }

    /**
     * Kendiliğinden hiç silinmeyen yedeklerin klasörü: veri klasörünün içindeki "korunan-yedekler"
     * (VeriYedekleyici.KORUNAN_KLASOR_ADI).
     *
     * @param veri veri klasörü (AcilServisYonetimi.getVeriKlasoru)
     * @return korunan yedeklerin klasörü (var olmayabilir)
     */
    public static File korunanKlasor(File veri) {
        return new File(veri, VeriYedekleyici.KORUNAN_KLASOR_ADI);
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
