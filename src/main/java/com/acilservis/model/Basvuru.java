package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.util.Date;

/*
 * DOSYA  : Basvuru.java
 * GÖREVİ : Bir hastanın acil servise TEK bir gelişini temsil eder: ne zaman geldi, şikâyeti
 *          ne, triyaj düzeyi ne, şu an hangi aşamada. Aynı hasta başka bir gün yeniden
 *          gelirse yeni bir Basvuru oluşur, Hasta nesnesi aynı kalır.
 * KAVRAM : Comparable arayüzü -> compareTo, bekleme sırasını belirler   Slide04 s.23-28
 * KAVRAM : Cloneable arayüzü ve derin kopya                             Slide04 s.29-33
 * KAVRAM : static alan -> protokol numarası sayacı bütün nesnelerce paylaşılır  Slide01 s.41-43
 * KAVRAM : Referans alan ve null -> doktor atanmadan önce "doktor" alanı null'dır  Slide01 s.28-31
 * KAVRAM : Birden çok arayüz uygulama                                   JavaInterface s.4-6
 * KAYNAK : Triyaj kuralları için bkz. Triyaj.java (Tebliğ madde 8 ve Ek-4).
 * İLİŞKİ : Hasta (her başvuru bir hasta tutar), Doktor, VitalBulgu, Triyaj, Durum
 */
public class Basvuru implements Comparable<Basvuru>, Kaydedilebilir, Raporlanabilir, Cloneable {

    /** Hasta kendi imkânıyla geldi. */
    public static final int AYAKTAN = 0;
    /** Hasta 112 ambulansıyla getirildi. */
    public static final int AMBULANS = 1;

    /**
     * Bir sonraki başvuruya verilecek protokol numarası.
     * static olduğu için tek bir kopyası vardır ve bütün Basvuru nesneleri onu paylaşır.
     */
    private static int sonrakiProtokolNo = 1;

    private int protokolNo;
    private Hasta hasta;
    private Date gelisZamani;
    private String sikayet;
    private int gelisSekli;
    private int triyajKodu = Triyaj.YAPILMADI;
    private int durum = Durum.TRIYAJ_BEKLIYOR;
    /** Triyajda ölçüm yapılmadıysa null kalır. */
    private VitalBulgu vitalBulgu;
    /** Muayeneye alınana kadar null'dır. */
    private Doktor doktor;
    /** Gözlem yatağı verilmediyse 0. */
    private int yatakNo;
    private String taniNotu = "";
    /** Başvuru kapanana kadar null'dır. */
    private Date cikisZamani;

    /**
     * Yeni gelen hasta için: protokol numarasını sayaçtan alır, geliş zamanını "şimdi" yapar.
     *
     * @param hasta      başvuran hasta
     * @param sikayet    hastanın şikâyeti
     * @param gelisSekli AYAKTAN ya da AMBULANS
     * @throws GecersizVeriHatasi hasta ya da şikâyet boşsa, geliş şekli tanımsızsa
     */
    public Basvuru(Hasta hasta, String sikayet, int gelisSekli) throws GecersizVeriHatasi {
        // this(...) ile ikinci yapıcı çağrılır; sayaç burada bir artırılır.
        this(sonrakiProtokolNo, hasta, new Date(), sikayet, gelisSekli);
        sonrakiProtokolNo++;
    }

    /**
     * Protokol numarası ve geliş zamanı belli olan başvuru için (dosyadan okurken kullanılır).
     */
    public Basvuru(int protokolNo, Hasta hasta, Date gelisZamani, String sikayet, int gelisSekli)
            throws GecersizVeriHatasi {
        if (hasta == null) {
            throw new GecersizVeriHatasi("Hasta", null, "boş olamaz");
        }
        if (gelisZamani == null) {
            throw new GecersizVeriHatasi("Geliş zamanı", null, "boş olamaz");
        }
        if (gelisSekli != AYAKTAN && gelisSekli != AMBULANS) {
            throw new GecersizVeriHatasi("Geliş şekli", String.valueOf(gelisSekli), "ayaktan ya da ambulans olmalı");
        }
        this.protokolNo = protokolNo;
        this.hasta = hasta;
        this.gelisZamani = new Date(gelisZamani.getTime());
        this.gelisSekli = gelisSekli;
        setSikayet(sikayet);
    }

    /**
     * Dosyadan okuma bittikten sonra sayacı, kullanılmış en büyük numaranın bir fazlasına getirir.
     * static metot: bir başvuruya değil sınıfın ortak sayacına aittir.
     */
    public static void sayaciAyarla(int kullanilanEnBuyukNo) {
        if (kullanilanEnBuyukNo >= sonrakiProtokolNo) {
            sonrakiProtokolNo = kullanilanEnBuyukNo + 1;
        }
    }

    /** @return bir sonraki yeni başvuruya verilecek protokol numarası */
    public static int getSonrakiProtokolNo() {
        return sonrakiProtokolNo;
    }

    /**
     * Sayacı bir işlemden önceki değerine döndürür. Yalnızca AcilServisYonetimi kullanır:
     * kaydı yapılamayan bir işlem geri sarılırken, o işlemde harcanan protokol numarası da
     * geri verilir; böylece başarısız denemeden sonra bellek tamamen eski halindedir.
     *
     * @param oncekiDeger işlemden önce getSonrakiProtokolNo() ile okunan değer
     */
    public static void sayaciGeriAl(int oncekiDeger) {
        sonrakiProtokolNo = oncekiDeger;
    }

    // ------------------------------------------------------------------ durum geçişleri

    /**
     * Triyaj sonucunu işler ve başvuruyu muayene sırasına sokar.
     *
     * @param kod   Triyaj sınıfındaki beş düzeyden biri
     * @param vital ölçülen değerler; ölçüm yapılmadıysa null (Tebliğ madde 8/4 gözlemle
     *              triyaja izin verir)
     * @throws GecersizVeriHatasi kod geçersizse, ambulansla gelen hastaya yeşil verilirse
     *                            ya da başvuru triyaj aşamasını geçmişse
     */
    public void triyajUygula(int kod, VitalBulgu vital) throws GecersizVeriHatasi {
        if (durum != Durum.TRIYAJ_BEKLIYOR && durum != Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "triyaj yalnızca muayene başlamadan önce yapılabilir");
        }
        if (!Triyaj.gecerliMi(kod)) {
            throw new GecersizVeriHatasi("Triyaj düzeyi", String.valueOf(kod), "beş düzeyden biri seçilmeli");
        }
        // Tebliğ madde 8/5: 112 ambulansıyla getirilen hasta kırmızı ya da sarı alana alınır.
        if (gelisSekli == AMBULANS && kod == Triyaj.YESIL) {
            throw new GecersizVeriHatasi("Triyaj düzeyi", Triyaj.adiniVer(kod),
                    "ambulansla gelen hasta kırmızı ya da sarı alana alınır");
        }
        this.triyajKodu = kod;
        this.vitalBulgu = vital;
        this.durum = Durum.MUAYENE_BEKLIYOR;
    }

    /**
     * Başvuruyu verilen doktorun muayenesine alır.
     *
     * @throws GecersizVeriHatasi triyaj yapılmamışsa ya da hasta zaten muayenedeyse
     */
    public void muayeneyeAl(Doktor doktor) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "muayeneye yalnızca triyajı yapılmış, sırada bekleyen hasta alınır");
        }
        if (doktor == null) {
            throw new GecersizVeriHatasi("Doktor", null, "boş olamaz");
        }
        this.doktor = doktor;
        this.durum = Durum.MUAYENEDE;
    }

    /**
     * Muayenedeki hastayı gözleme alır ve yatak numarasını kaydeder.
     *
     * @throws GecersizVeriHatasi hasta muayenede değilse ya da yatak numarası 1'den küçükse
     */
    public void gozlemeAl(int yatakNo) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENEDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum), "gözleme yalnızca muayenedeki hasta alınır");
        }
        // 0 "yatak yok" anlamına geldiği için gözlemdeki hastanın yatak numarası 0 olamaz.
        if (yatakNo < 1) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo), "1'den küçük olamaz");
        }
        this.yatakNo = yatakNo;
        this.durum = Durum.GOZLEMDE;
    }

    /**
     * Gözlemdeki hastayı yataktan çıkarır; hasta kapanmadan doktorun muayenesine geri döner
     * (ör. yatak yanlışlıkla verildiyse ya da gözlem bittiyse ama karar henüz verilmediyse).
     *
     * @throws GecersizVeriHatasi hasta gözlemde değilse
     */
    public void gozlemdenCikar() throws GecersizVeriHatasi {
        if (durum != Durum.GOZLEMDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum), "yalnızca gözlemdeki hasta yataktan çıkarılır");
        }
        this.yatakNo = 0;
        this.durum = Durum.MUAYENEDE;
    }

    /**
     * Başvuruyu kapatır: taburcu, sevk ya da yatış.
     *
     * @param cikisDurumu Durum.TABURCU, Durum.SEVK ya da Durum.YATIS
     * @param taniNotu    doktorun yazdığı tanı ve sonuç notu
     * @throws GecersizVeriHatasi muayene yapılmadan kapatılmak istenirse, çıkış durumu
     *                            geçersizse ya da tanı notu boşsa
     */
    public void kapat(int cikisDurumu, String taniNotu) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENEDE && durum != Durum.GOZLEMDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "muayene edilmemiş hasta taburcu edilemez");
        }
        if (!Durum.kapaliMi(cikisDurumu)) {
            throw new GecersizVeriHatasi("Çıkış kararı", String.valueOf(cikisDurumu),
                    "taburcu, sevk ya da yatış olmalı");
        }
        if (taniNotu == null || taniNotu.trim().isEmpty()) {
            throw new GecersizVeriHatasi("Tanı notu", taniNotu, "boş olamaz");
        }
        this.taniNotu = Kaydedilebilir.temizle(taniNotu);
        this.durum = cikisDurumu;
        this.cikisZamani = new Date();
        this.yatakNo = 0;
    }

    // ------------------------------------------------------------------ hesaplar

    /**
     * @return hastanın gelişinden bu yana (kapandıysa çıkışına kadar) geçen süre, dakika
     */
    public long beklemeDakikasi() {
        Date bitis = cikisZamani;
        // Başvuru hâlâ açıksa bitiş olarak "şimdi" alınır.
        if (bitis == null) {
            bitis = new Date();
        }
        // getTime() 1 Ocak 1970'ten bu yana geçen milisaniyeyi verir (Slide01 s.36).
        return (bitis.getTime() - gelisZamani.getTime()) / 60000;
    }

    /** @return başvuru kapanmadıysa true */
    public boolean acikMi() {
        return !Durum.kapaliMi(durum);
    }

    /**
     * Bekleme sırasını belirler. Comparable arayüzünün tek metodudur.
     * Kural: önce triyaj düzeyi küçük olan (daha acil), düzeyler eşitse önce gelen.
     * Triyajı yapılmamış başvurunun kodu 0'dır; muayene sırasına yalnızca triyajı yapılmış
     * başvurular girdiği için bu değer sıralamayı etkilemez.
     *
     * @return bu başvuru önce gelecekse negatif, sonra gelecekse pozitif, eşitse 0
     */
    @Override
    public int compareTo(Basvuru diger) {
        // Integer sarmalayıcı sınıfının compare metodu: ilki küçükse negatif döner (Slide04 s.23-26).
        int fark = Integer.compare(this.triyajKodu, diger.triyajKodu);
        if (fark != 0) {
            return fark;
        }
        // Düzeyler eşit: Date sınıfı da Comparable'dır, erken tarih önce gelir.
        fark = this.gelisZamani.compareTo(diger.gelisZamani);
        if (fark != 0) {
            return fark;
        }
        // Aynı milisaniyede gelen iki başvuruda protokol numarası sırayı belirler.
        return Integer.compare(this.protokolNo, diger.protokolNo);
    }

    /**
     * Başvurunun bağımsız bir kopyasını üretir; düzenleme öncesi yedek almak için kullanılır.
     * Object.clone() SIĞ kopya yapar: Date gibi nesne alanlarının yalnızca referansı kopyalanır,
     * yani kopya ile asıl aynı Date nesnesini gösterir. Bunu önlemek için değiştirilebilir
     * nesneler ayrıca kopyalanır (DERİN kopya), Slide04 s.32-33.
     * Hasta ve Doktor bilerek paylaşılır: kopya da aynı hastaya ve doktora aittir.
     * VitalBulgu değişmez olduğu için paylaşılması sakıncasızdır.
     */
    @Override
    public Basvuru clone() {
        try {
            Basvuru kopya = (Basvuru) super.clone();
            kopya.gelisZamani = new Date(gelisZamani.getTime());
            if (cikisZamani != null) {
                kopya.cikisZamani = new Date(cikisZamani.getTime());
            }
            return kopya;
        }
        catch (CloneNotSupportedException ex) {
            // Sınıf Cloneable uyguladığı için buraya hiç gelinmez; gelinirse program hatasıdır.
            throw new IllegalStateException("Basvuru kopyalanamadı", ex);
        }
    }

    /**
     * Bir kopyadaki değerleri bu nesneye geri yükler ("geri al" işlemi).
     *
     * @param yedek daha önce clone() ile alınmış kopya
     */
    public void geriYukle(Basvuru yedek) {
        this.sikayet = yedek.sikayet;
        this.triyajKodu = yedek.triyajKodu;
        this.durum = yedek.durum;
        this.vitalBulgu = yedek.vitalBulgu;
        this.doktor = yedek.doktor;
        this.yatakNo = yedek.yatakNo;
        this.taniNotu = yedek.taniNotu;
        this.cikisZamani = yedek.cikisZamani == null ? null : new Date(yedek.cikisZamani.getTime());
    }

    // ------------------------------------------------------------------ arayüz metotları

    /**
     * Satır: protokolNo;hastaTcNo;gelişZamanı;şikâyet;gelişŞekli;triyajKodu;durum;
     *        doktorSicilNo;yatakNo;tanıNotu;vitalBulgular;çıkışZamanı
     * Hasta ve doktorun kendisi değil kimlik bilgisi yazılır; ayrıntıları kendi dosyalarındadır.
     */
    @Override
    public String dosyaSatirinaCevir() {
        // Doktor atanmamışsa null olabilir; null üzerinde metot çağırmak NullPointerException
        // atar, bu yüzden önce denetlenir (Slide03 s.38-39).
        String doktorSicil = "";
        if (doktor != null) {
            doktorSicil = doktor.getSicilNo();
        }
        String vital = "";
        if (vitalBulgu != null) {
            vital = vitalBulgu.dosyaMetni();
        }
        String cikis = "";
        if (cikisZamani != null) {
            cikis = String.valueOf(cikisZamani.getTime());
        }
        return protokolNo + AYRAC + hasta.getTcNo() + AYRAC + gelisZamani.getTime() + AYRAC + sikayet
                + AYRAC + gelisSekli + AYRAC + triyajKodu + AYRAC + durum + AYRAC + doktorSicil
                + AYRAC + yatakNo + AYRAC + taniNotu + AYRAC + vital + AYRAC + cikis;
    }

    @Override
    public String raporSatiri() {
        return "Protokol " + protokolNo + " | " + hasta.getAdSoyad() + " | " + Triyaj.adiniVer(triyajKodu)
                + " | " + Durum.adiniVer(durum) + " | " + beklemeDakikasi() + " dk";
    }

    @Override
    public String toString() {
        return "Başvuru " + protokolNo + ": " + hasta.getAdSoyad() + ", " + sikayet
                + " [" + Triyaj.adiniVer(triyajKodu) + ", " + Durum.adiniVer(durum) + "]";
    }

    /** İki başvuru, protokol numaraları aynıysa eşittir. */
    @Override
    public boolean equals(Object diger) {
        if (diger instanceof Basvuru) {
            return protokolNo == ((Basvuru) diger).protokolNo;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return protokolNo;
    }

    // ------------------------------------------------------------------ getter ve setter

    public int getProtokolNo() {
        return protokolNo;
    }

    public Hasta getHasta() {
        return hasta;
    }

    /** @return geliş zamanının kopyası (alanın kendisi dışarı verilmez) */
    public Date getGelisZamani() {
        return new Date(gelisZamani.getTime());
    }

    public String getSikayet() {
        return sikayet;
    }

    public void setSikayet(String sikayet) throws GecersizVeriHatasi {
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new GecersizVeriHatasi("Şikâyet", sikayet, "boş olamaz");
        }
        this.sikayet = Kaydedilebilir.temizle(sikayet);
    }

    public int getGelisSekli() {
        return gelisSekli;
    }

    public int getTriyajKodu() {
        return triyajKodu;
    }

    public int getDurum() {
        return durum;
    }

    public VitalBulgu getVitalBulgu() {
        return vitalBulgu;
    }

    public Doktor getDoktor() {
        return doktor;
    }

    public int getYatakNo() {
        return yatakNo;
    }

    public String getTaniNotu() {
        return taniNotu;
    }

    /** @return çıkış zamanının kopyası; başvuru açıksa null */
    public Date getCikisZamani() {
        if (cikisZamani == null) {
            return null;
        }
        return new Date(cikisZamani.getTime());
    }

    /**
     * Dosyadan okunan başvurunun kayıtlı durumunu olduğu gibi yükler; geçiş kuralları
     * burada uygulanmaz, çünkü değerler daha önce o kurallardan geçerek yazılmıştır.
     * Yalnızca dosya deposu kullanır.
     */
    public void kayitliDurumuYukle(int triyajKodu, int durum, VitalBulgu vitalBulgu, Doktor doktor,
                                   int yatakNo, String taniNotu, Date cikisZamani) {
        this.triyajKodu = triyajKodu;
        this.durum = durum;
        this.vitalBulgu = vitalBulgu;
        this.doktor = doktor;
        this.yatakNo = yatakNo;
        this.taniNotu = Kaydedilebilir.temizle(taniNotu);
        this.cikisZamani = cikisZamani == null ? null : new Date(cikisZamani.getTime());
    }
}
