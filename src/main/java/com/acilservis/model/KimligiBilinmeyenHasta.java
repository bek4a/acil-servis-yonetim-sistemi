package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : KimligiBilinmeyenHasta.java
 * GÖREVİ : Kimliği o an öğrenilemeyen hastayı (ör. yanında yakını olmayan, bilinci kapalı)
 *          T.C. numarası olmadan kaydetmeyi sağlar. Hasta "KB-0007" gibi geçici bir numara
 *          alır; yaklaşık yaşı, cinsiyet notu ve ayırt edici bir notu (giysi, dövme, getirildiği
 *          yer) tutulur. Kaydı açılır açılmaz triyajı yapılabilir; sıralanır, kaydedilir ve
 *          yüklenir. Kimliği sonradan öğrenilince AcilServisYonetimi.kimlikBagla başvuruyu
 *          gerçek hastaya taşır.
 * KAYNAK : Tebliğ madde 8/6: "yanında yakını olmayan veya kimliği olmayan bilinci kapalı
 *          hastaların kayıt işlemleri kayıt bankosundan farklı olarak gözlem alanı gibi
 *          yerlerde yapılır." Geçici numara biçimi proje kararıdır.
 * KAVRAM : Kalıtım -> kimliği bilinmeyen hasta da bir Hasta'dır; Hasta bekleyen her yer
 *          (Basvuru, listeler, sıralama) onu da kabul eder                Slide02 s.3, s.29
 * KAVRAM : Override -> rolAdi, kimlikAnahtari, kimligiBiliniyorMu, turKodu, ekAlanlar,
 *          getAdSoyad, yasHesapla, equals, hashCode, toString           Slide02 s.21-23
 * KAVRAM : static sayaç -> geçici numaralar bütün nesnelerce paylaşılan tek sayaçtan
 *          verilir (Basvuru'nun protokol sayacı gibi)                     Slide01 s.41-43
 * KAVRAM : equals ve hashCode birlikte override edilir                  Slide02 s.41-42
 * İLİŞKİ : Hasta (üst sınıf); HastaDeposu tür işaretine ("KB") bakarak bu sınıftan nesne kurar.
 * NEDEN  : Kisi.equals T.C. numarasına bakar; bu hastanın T.C. numarası yoktur (null) ve
 *          Kisi.equals onu kendisine bile eşit saymazdı (listede contains, remove çalışmazdı).
 *          Bu yüzden eşitlik geçici numaraya göre yeniden tanımlandı.
 * NEDEN  : Ad ve soyad alanlarına "Kimliği" ve "Bilinmeyen" yazılır: ad bekleyen eski kodlar
 *          (arama, ekranlar) null görmesin. Ekranda görünen ad getAdSoyad'dan gelir.
 */
public class KimligiBilinmeyenHasta extends Hasta {

    /** Dosya satırının başındaki tür işareti. */
    public static final String TUR_KODU = "KB";

    /** Geçici numaranın ön eki; sonra dört haneli sıra numarası gelir: "KB-0007". */
    public static final String NUMARA_ON_EKI = "KB-";

    /** Bir sonraki kimliği bilinmeyen hastaya verilecek sıra numarası (bütün nesneler paylaşır). */
    private static int sonrakiNo = 1;

    private String geciciNo;
    private int yaklasikYas;
    private String cinsiyetNotu = "";
    private String ayirtEdiciNot = "";

    /**
     * Yeni gelen kimliği bilinmeyen hasta için: geçici numarayı sayaçtan alır. Alerji durumu
     * "öğrenilemedi" başlar (hasta bilgi veremiyor).
     *
     * @param yaklasikYas   personelin tahmin ettiği yaş
     * @param cinsiyetNotu  cinsiyet notu (ör. "Erkek", "Belirsiz"); boş olabilir
     * @param ayirtEdiciNot tanımaya yarayacak not (giysi, dövme, getirildiği yer); boş olabilir
     * @throws GecersizVeriHatasi yaş 0 ile EN_BUYUK_YAS arasında değilse
     */
    public KimligiBilinmeyenHasta(int yaklasikYas, String cinsiyetNotu, String ayirtEdiciNot)
            throws GecersizVeriHatasi {
        // Önce denetlenir, sonra numara alınır: reddedilen kayıt numara harcamaz.
        this(numaraUret(sonrakiNo), yaklasikYas, cinsiyetNotu, ayirtEdiciNot);
        sonrakiNo++;
        setAlerji(ALERJI_OGRENILEMEDI, "");
    }

    /**
     * Geçici numarası belli olan hasta için (dosyadan okurken). Sayaca dokunmaz.
     *
     * @param geciciNo      "KB-" ve rakamlardan oluşan numara
     * @param yaklasikYas   tahmin edilen yaş
     * @param cinsiyetNotu  cinsiyet notu; boş olabilir
     * @param ayirtEdiciNot ayırt edici not; boş olabilir
     * @throws GecersizVeriHatasi numara biçimi ya da yaş kurala uymuyorsa
     */
    public KimligiBilinmeyenHasta(String geciciNo, int yaklasikYas, String cinsiyetNotu, String ayirtEdiciNot)
            throws GecersizVeriHatasi {
        // super() örtük çağrılır: Hasta'nın parametresiz yapıcısı, T.C. numarası null kalır.
        if (numaraSirasi(geciciNo) < 1) {
            throw new GecersizVeriHatasi("Geçici numara", geciciNo, "\"KB-\" ve rakamlardan oluşmalı, ör. KB-0007");
        }
        if (yaklasikYas < 0 || yaklasikYas > EN_BUYUK_YAS) {
            throw new GecersizVeriHatasi("Yaklaşık yaş", String.valueOf(yaklasikYas),
                    "0 ile " + EN_BUYUK_YAS + " arasında olmalı");
        }
        setAd("Kimliği");
        setSoyad("Bilinmeyen");
        this.geciciNo = geciciNo;
        this.yaklasikYas = yaklasikYas;
        this.cinsiyetNotu = Kaydedilebilir.temizle(cinsiyetNotu);
        this.ayirtEdiciNot = Kaydedilebilir.temizle(ayirtEdiciNot);
    }

    /**
     * Sıra numarasından geçici numara metni üretir: 7 -> "KB-0007".
     *
     * @param sira sıra numarası (1 ya da büyük)
     * @return geçici numara
     */
    public static String numaraUret(int sira) {
        String rakamlar = String.valueOf(sira);
        // Dört haneden kısaysa başına sıfır eklenir.
        while (rakamlar.length() < 4) {
            rakamlar = "0" + rakamlar;
        }
        return NUMARA_ON_EKI + rakamlar;
    }

    /**
     * Geçici numaranın sıra kısmını okur: "KB-0007" -> 7.
     *
     * @param geciciNo okunacak metin; null olabilir
     * @return sıra numarası; metin bu biçimde değilse -1
     */
    public static int numaraSirasi(String geciciNo) {
        if (geciciNo == null || !geciciNo.startsWith(NUMARA_ON_EKI) || geciciNo.length() == NUMARA_ON_EKI.length()) {
            return -1;
        }
        String rakamlar = geciciNo.substring(NUMARA_ON_EKI.length());
        for (int i = 0; i < rakamlar.length(); i++) {
            if (!Character.isDigit(rakamlar.charAt(i))) {
                return -1;
            }
        }
        try {
            return Integer.parseInt(rakamlar);
        }
        catch (NumberFormatException ex) {
            // Çok uzun rakam dizisi int'e sığmaz (NYP_4 s.7-8).
            return -1;
        }
    }

    /**
     * Dosyadan okuma bittikten sonra sayacı, kullanılmış en büyük sıranın bir fazlasına
     * getirir; yeni hasta eski bir numarayı yeniden almaz. Sayaç hiç geri gitmez.
     *
     * @param kullanilanEnBuyukSira dosyalarda görülen en büyük sıra numarası
     */
    public static void sayaciAyarla(int kullanilanEnBuyukSira) {
        if (kullanilanEnBuyukSira >= sonrakiNo) {
            sonrakiNo = kullanilanEnBuyukSira + 1;
        }
    }

    /** @return bir sonraki kimliği bilinmeyen hastaya verilecek sıra numarası */
    public static int getSonrakiNo() {
        return sonrakiNo;
    }

    /**
     * Sayacı bir işlemden önceki değerine döndürür; yalnızca AcilServisYonetimi, kaydı
     * yapılamayan bir işlemi geri sararken kullanır (bkz. Basvuru.sayaciGeriAl).
     *
     * @param oncekiDeger işlemden önce getSonrakiNo() ile okunan değer
     */
    public static void sayaciGeriAl(int oncekiDeger) {
        sonrakiNo = oncekiDeger;
    }

    /** @return rol adı: "Kimliği bilinmeyen hasta" */
    @Override
    public String rolAdi() {
        return "Kimliği bilinmeyen hasta";
    }

    /** @return geçici numara; dosyalarda ve aramada T.C. numarasının yerini tutar */
    @Override
    public String kimlikAnahtari() {
        return geciciNo;
    }

    /** @return her zaman false */
    @Override
    public boolean kimligiBiliniyorMu() {
        return false;
    }

    /** @return dosya satırının tür işareti: "KB" */
    @Override
    public String turKodu() {
        return TUR_KODU;
    }

    /** @return yaklaşık yaş, cinsiyet notu ve ayırt edici not (";" ile ayrılmış) */
    @Override
    protected String ekAlanlar() {
        return yaklasikYas + AYRAC + cinsiyetNotu + AYRAC + ayirtEdiciNot;
    }

    /** @return ekranda görünen ad, ör. "Kimliği bilinmeyen (KB-0007)" */
    @Override
    public String getAdSoyad() {
        return "Kimliği bilinmeyen (" + geciciNo + ")";
    }

    /**
     * Doğum tarihi bilinmediği için Kisi'deki hesap -1 verirdi; burada tahmin edilen yaş döner.
     *
     * @return yaklaşık yaş
     */
    @Override
    public int yasHesapla() {
        return yaklasikYas;
    }

    public String getGeciciNo() {
        return geciciNo;
    }

    public int getYaklasikYas() {
        return yaklasikYas;
    }

    public String getCinsiyetNotu() {
        return cinsiyetNotu;
    }

    public String getAyirtEdiciNot() {
        return ayirtEdiciNot;
    }

    /**
     * Sonradan öğrenilen ayırt edici bilgiyi nota ekler (eskisi silinmez).
     *
     * @param ek eklenecek bilgi; boşsa bir şey değişmez
     */
    public void ayirtEdiciNotaEkle(String ek) {
        String temiz = Kaydedilebilir.temizle(ek);
        if (temiz.isEmpty()) {
            return;
        }
        if (ayirtEdiciNot.isEmpty()) {
            ayirtEdiciNot = temiz;
        }
        else {
            ayirtEdiciNot = ayirtEdiciNot + NOT_AYRACI + temiz;
        }
    }

    /**
     * İki kimliği bilinmeyen hasta, geçici numaraları aynıysa eşittir. Kimliği bilinen bir
     * hastaya hiçbir zaman eşit değildir (Kisi.equals de onu bu hastaya eşit saymaz: simetrik).
     */
    @Override
    public boolean equals(Object diger) {
        if (diger instanceof KimligiBilinmeyenHasta) {
            return geciciNo.equals(((KimligiBilinmeyenHasta) diger).geciciNo);
        }
        return false;
    }

    /** equals geçici numaraya baktığı için hashCode da ondan hesaplanır. */
    @Override
    public int hashCode() {
        return geciciNo.hashCode();
    }

    /** @return ör. "Kimliği bilinmeyen hasta: KB-0007, yaklaşık 40 yaş, Erkek, mavi mont" */
    @Override
    public String toString() {
        return rolAdi() + ": " + geciciNo + ", yaklaşık " + yaklasikYas + " yaş, " + cinsiyetNotu + ", " + ayirtEdiciNot;
    }
}
