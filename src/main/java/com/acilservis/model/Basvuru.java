package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : Basvuru.java
 * GÖREVİ : Bir hastanın acil servise TEK bir gelişini temsil eder: ne zaman geldi, şikâyeti
 *          ne, triyaj düzeyi ne, şu an hangi aşamada. Aynı hasta başka bir gün yeniden
 *          gelirse yeni bir Basvuru oluşur, Hasta nesnesi aynı kalır.
 *          Her aşamanın ne zaman başladığı da tutulur (triyaj, muayene, gözlem); böylece
 *          "gelişten muayeneye kaç dakika geçti" ve "Tebliğ'deki süre hedefi aşıldı mı"
 *          soruları cevaplanır. Yapılan her triyaj, değişmez bir TriyajKaydi olarak başvurunun
 *          triyaj geçmişinde kalır.
 * KAVRAM : Comparable arayüzü -> compareTo, muayene sırasını belirler   Slide04 s.23-28
 * KAVRAM : Cloneable arayüzü ve derin kopya                             Slide04 s.29-33
 * KAVRAM : static alan -> protokol numarası sayacı bütün nesnelerce paylaşılır  Slide01 s.41-43
 * KAVRAM : Referans alan ve null -> doktor atanmadan, aşama başlamadan önce ilgili alan
 *          null'dır                                                    Slide01 s.28-31
 * KAVRAM : Date -> zaman damgaları, getTime() ile dakika hesabı         Slide01 s.36-37
 * KAVRAM : Aşırı yükleme -> her geçişin "şimdi" kullanan ve zamanı parametreyle alan iki
 *          hali var                                                    Slide02 s.24-26
 * KAVRAM : ArrayList -> triyaj geçmişi                                  Slide01 s.81-88
 * KAVRAM : Birden çok arayüz uygulama                                   JavaInterface s.4-6
 * KAYNAK : Triyaj kuralları ve süre hedefleri için bkz. Triyaj.java (Tebliğ madde 8 ve Ek-4).
 * İLİŞKİ : Hasta (her başvuru bir hasta tutar), Doktor, VitalBulgu, TriyajKaydi, Triyaj, Durum
 * NEDEN  : Geçiş metotlarının zamanı parametreyle alan halleri, örnek veri üreticisinin geçmiş
 *          saatlerde gelmiş başvurular kurabilmesi ve sınamaların sonucu sabit görebilmesi
 *          içindir. Verilen zaman gelişten önce olamaz.
 */
public class Basvuru implements Comparable<Basvuru>, Kaydedilebilir, Raporlanabilir, Cloneable {

    /** Hasta kendi imkânıyla geldi. */
    public static final int AYAKTAN = 0;
    /** Hasta 112 ambulansıyla getirildi. */
    public static final int AMBULANS = 1;

    /** Süre hesaplarında "o aşama henüz olmadı (ya da eski kayıtta zaman yok)" değeri. */
    public static final long SURE_YOK = -1;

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
    /** Taburcu, sevk ve yatışta tanı notu; öbür kapanışlarda açıklama ya da neden. */
    private String taniNotu = "";
    /** Başvuru kapanana kadar null'dır. */
    private Date cikisZamani;
    /** İlk triyajın yapıldığı an; triyaj yapılmadıysa (ya da eski kayıtta) null. */
    private Date triyajZamani;
    /** Muayeneye alındığı an; alınmadıysa (ya da eski kayıtta) null. */
    private Date muayeneZamani;
    /** Gözleme ilk alındığı an; alınmadıysa (ya da eski kayıtta) null. */
    private Date gozlemZamani;
    /** Yapılan bütün triyajlar, eskiden yeniye; şimdiki düzey sondakidir. */
    private ArrayList<TriyajKaydi> triyajGecmisi = new ArrayList<TriyajKaydi>();
    /** Başvuru kimliği bilinmeyen hasta olarak açıldıysa o geçici numara ("KB-0007"); yoksa boş. */
    private String geciciKimlikNo = "";

    /**
     * Yeni gelen hasta için: protokol numarasını sayaçtan alır, geliş zamanını "şimdi" yapar.
     *
     * @param hasta      başvuran hasta
     * @param sikayet    hastanın şikâyeti
     * @param gelisSekli AYAKTAN ya da AMBULANS
     * @throws GecersizVeriHatasi hasta ya da şikâyet boşsa, geliş şekli tanımsızsa
     */
    public Basvuru(Hasta hasta, String sikayet, int gelisSekli) throws GecersizVeriHatasi {
        this(hasta, sikayet, gelisSekli, new Date());
    }

    /**
     * Protokol numarasını sayaçtan alan, geliş zamanı verilen başvuru (örnek veri geçmiş
     * saatlerde gelmiş başvurular kurar).
     *
     * @param hasta       başvuran hasta
     * @param sikayet     hastanın şikâyeti
     * @param gelisSekli  AYAKTAN ya da AMBULANS
     * @param gelisZamani geliş zamanı
     * @throws GecersizVeriHatasi hasta, şikâyet ya da zaman boşsa, geliş şekli tanımsızsa
     */
    public Basvuru(Hasta hasta, String sikayet, int gelisSekli, Date gelisZamani) throws GecersizVeriHatasi {
        // this(...) ile asıl yapıcı çağrılır; sayaç ancak o başarılı olursa bir artırılır.
        this(sonrakiProtokolNo, hasta, gelisZamani, sikayet, gelisSekli);
        sonrakiProtokolNo++;
    }

    /**
     * Protokol numarası ve geliş zamanı belli olan başvuru için (dosyadan okurken kullanılır).
     *
     * @throws GecersizVeriHatasi hasta, şikâyet ya da zaman boşsa, geliş şekli tanımsızsa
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
     *
     * @param kullanilanEnBuyukNo dosyada görülen en büyük protokol numarası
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
     * Sayacı bir işlemden önceki değerine döndürür. Yalnızca yonetim paketi kullanır
     * (IslemOncesi.geriSar; yedek denenirken VeriDosyalari): kaydı yapılamayan bir işlem geri
     * sarılırken, o işlemde harcanan protokol numarası da
     * geri verilir; böylece başarısız denemeden sonra bellek tamamen eski halindedir.
     *
     * @param oncekiDeger işlemden önce getSonrakiProtokolNo() ile okunan değer
     */
    public static void sayaciGeriAl(int oncekiDeger) {
        sonrakiProtokolNo = oncekiDeger;
    }

    // ------------------------------------------------------------------ durum geçişleri

    /**
     * Triyaj sonucunu "şimdi" yapılmış, yapanı bilinmeyen bir kayıt olarak işler (sınamalar ve
     * eski kullanım için). AcilServisYonetimi, yapanı ve öneriyi taşıyan kaydı kendisi kurar.
     *
     * @param kod   Triyaj sınıfındaki beş düzeyden biri
     * @param vital ölçülen değerler; ölçüm yapılmadıysa null. Tebliğ madde 8/4 bekleme alanında
     *              vital bulgu almadan gözlemle triyaja izin verir; ilk triyajın da ölçümsüz
     *              kaydedilebilmesi proje yorumudur
     * @throws GecersizVeriHatasi başvuru triyaj aşamasını geçmişse, kod geçersizse ya da
     *                            ambulansla gelen hastaya yeşil verilirse
     */
    public void triyajUygula(int kod, VitalBulgu vital) throws GecersizVeriHatasi {
        // Önce durum: kapanmış başvuruda düzeyin geçerli olup olmadığının önemi yoktur.
        triyajDurumunuDenetle();
        triyajUygula(new TriyajKaydi(protokolNo, islemZamani(), kod, Triyaj.YAPILMADI, vital, "", "", ""));
    }

    /**
     * Triyaj kaydını başvuruya işler. İlk triyajda başvuru muayene sırasına girer; muayene
     * bekleyen başvuruya ikinci bir kayıt gelirse bu YENİDEN triyajdır (durumu kötüleşen
     * hasta): yeni düzey geçerli olur, eski kayıt geçmişte kalır.
     * AKIŞ:
     *   1) başvuru muayeneye alınmamış olmalı, kayıt bu başvurunun olmalı, zamanı gelişten
     *      önce olmamalı,
     *   2) ambulansla gelen hastaya yeşil verilemez (Tebliğ madde 8/5),
     *   3) ilk triyajsa zamanı triyajZamani'na yazılır,
     *   4) kayıt geçmişe eklenir; düzey, ölçüm ve durum kayıttan güncellenir.
     *
     * @param kayit yapılan triyajın kaydı
     * @throws GecersizVeriHatasi yukarıdaki kurallardan biri bozuluyorsa
     */
    public void triyajUygula(TriyajKaydi kayit) throws GecersizVeriHatasi {
        triyajDurumunuDenetle();
        if (kayit == null || kayit.getProtokolNo() != protokolNo) {
            throw new GecersizVeriHatasi("Triyaj kaydı", null, "bu başvuruya ait olmalı");
        }
        zamanDenetle("Triyaj zamanı", kayit.getZaman());
        // Tebliğ madde 8/5: 112 ambulansıyla getirilen hasta kırmızı ya da sarı alana alınır.
        if (gelisSekli == AMBULANS && kayit.getDuzey() == Triyaj.YESIL) {
            throw new GecersizVeriHatasi("Triyaj düzeyi", Triyaj.adiniVer(kayit.getDuzey()),
                    "ambulansla gelen hasta kırmızı ya da sarı alana alınır");
        }
        if (durum == Durum.TRIYAJ_BEKLIYOR) {
            triyajZamani = kayit.getZaman();
        }
        triyajGecmisi.add(kayit);
        this.triyajKodu = kayit.getDuzey();
        this.vitalBulgu = kayit.getVital();
        this.durum = Durum.MUAYENE_BEKLIYOR;
    }

    /**
     * @throws GecersizVeriHatasi başvuru triyaj ya da muayene bekleme aşamasında değilse
     */
    private void triyajDurumunuDenetle() throws GecersizVeriHatasi {
        if (durum != Durum.TRIYAJ_BEKLIYOR && durum != Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "triyaj yalnızca muayene başlamadan önce yapılabilir");
        }
    }

    /**
     * Başvuruyu verilen doktorun muayenesine "şimdi" alır.
     *
     * @param doktor muayene eden doktor
     * @throws GecersizVeriHatasi triyaj yapılmamışsa ya da hasta zaten muayenedeyse
     */
    public void muayeneyeAl(Doktor doktor) throws GecersizVeriHatasi {
        muayeneyeAl(doktor, islemZamani());
    }

    /**
     * Başvuruyu verilen doktorun muayenesine alır ve muayene zamanını kaydeder.
     *
     * @param doktor muayene eden doktor
     * @param zaman  muayenenin başladığı an
     * @throws GecersizVeriHatasi triyaj yapılmamışsa, hasta zaten muayenedeyse, doktor boşsa
     *                            ya da zaman gelişten önceyse
     */
    public void muayeneyeAl(Doktor doktor, Date zaman) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "muayeneye yalnızca triyajı yapılmış, sırada bekleyen hasta alınır");
        }
        if (doktor == null) {
            throw new GecersizVeriHatasi("Doktor", null, "boş olamaz");
        }
        zamanDenetle("Muayene zamanı", zaman);
        this.doktor = doktor;
        this.muayeneZamani = new Date(zaman.getTime());
        this.durum = Durum.MUAYENEDE;
    }

    /**
     * Muayenedeki hastayı "şimdi" gözleme alır.
     *
     * @param yatakNo yatak numarası
     * @throws GecersizVeriHatasi hasta muayenede değilse ya da yatak numarası 1'den küçükse
     */
    public void gozlemeAl(int yatakNo) throws GecersizVeriHatasi {
        gozlemeAl(yatakNo, islemZamani());
    }

    /**
     * Muayenedeki hastayı gözleme alır ve yatak numarasını kaydeder. Gözlem zamanı yalnızca
     * ilk gözlemde yazılır (yataktan çıkıp yeniden yatan hastada ilk an korunur).
     *
     * @param yatakNo yatak numarası
     * @param zaman   gözlemin başladığı an
     * @throws GecersizVeriHatasi hasta muayenede değilse, yatak numarası 1'den küçükse ya da
     *                            zaman gelişten önceyse
     */
    public void gozlemeAl(int yatakNo, Date zaman) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENEDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum), "gözleme yalnızca muayenedeki hasta alınır");
        }
        // 0 "yatak yok" anlamına geldiği için gözlemdeki hastanın yatak numarası 0 olamaz.
        if (yatakNo < 1) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo), "1'den küçük olamaz");
        }
        zamanDenetle("Gözlem zamanı", zaman);
        if (gozlemZamani == null) {
            gozlemZamani = new Date(zaman.getTime());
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
     * Başvuruyu "şimdi" kapatır: taburcu, sevk ya da yatış.
     *
     * @param cikisDurumu Durum.TABURCU, Durum.SEVK ya da Durum.YATIS
     * @param taniNotu    doktorun yazdığı tanı ve sonuç notu
     * @throws GecersizVeriHatasi muayene yapılmadan kapatılmak istenirse, çıkış durumu
     *                            geçersizse ya da tanı notu boşsa
     */
    public void kapat(int cikisDurumu, String taniNotu) throws GecersizVeriHatasi {
        kapat(cikisDurumu, taniNotu, islemZamani());
    }

    /**
     * Başvuruyu hekimin çıkış kararıyla kapatır: taburcu, sevk ya da yatış.
     *
     * @param cikisDurumu Durum.TABURCU, Durum.SEVK ya da Durum.YATIS
     * @param taniNotu    doktorun yazdığı tanı ve sonuç notu
     * @param zaman       çıkış zamanı
     * @throws GecersizVeriHatasi muayene yapılmadan kapatılmak istenirse, çıkış durumu
     *                            geçersizse, tanı notu boşsa ya da zaman gelişten önceyse
     */
    public void kapat(int cikisDurumu, String taniNotu, Date zaman) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENEDE && durum != Durum.GOZLEMDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "muayene edilmemiş hasta taburcu edilemez");
        }
        if (!Durum.cikisKarariMi(cikisDurumu)) {
            throw new GecersizVeriHatasi("Çıkış kararı", String.valueOf(cikisDurumu),
                    "taburcu, sevk ya da yatış olmalı");
        }
        kapanisYap(cikisDurumu, "Tanı notu", taniNotu, true, zaman);
    }

    /**
     * Hastanın muayene olmadan ayrıldığını "şimdi" kaydeder.
     *
     * @param not isteğe bağlı açıklama; boş olabilir
     * @throws GecersizVeriHatasi başvuru triyaj ya da muayene bekleme aşamasında değilse
     */
    public void muayeneOlmadanAyrildi(String not) throws GecersizVeriHatasi {
        muayeneOlmadanAyrildi(not, islemZamani());
    }

    /**
     * Kayıtlı ama muayeneye alınmamış hastanın bekleme alanından ayrıldığını kaydeder.
     *
     * @param not   isteğe bağlı açıklama (ör. "üç kez çağrıldı, yoktu"); boş olabilir
     * @param zaman ayrıldığının fark edildiği an
     * @throws GecersizVeriHatasi başvuru triyaj ya da muayene bekleme aşamasında değilse ya da
     *                            zaman gelişten önceyse
     */
    public void muayeneOlmadanAyrildi(String not, Date zaman) throws GecersizVeriHatasi {
        if (durum != Durum.TRIYAJ_BEKLIYOR && durum != Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "yalnızca muayeneye alınmamış (bekleyen) hasta için kaydedilir");
        }
        kapanisYap(Durum.AYRILDI, "Açıklama", not, false, zaman);
    }

    /**
     * Tedavi reddini "şimdi" kaydeder.
     *
     * @param aciklama zorunlu açıklama
     * @throws GecersizVeriHatasi hasta muayenede ya da gözlemde değilse ya da açıklama boşsa
     */
    public void tedaviyiReddetti(String aciklama) throws GecersizVeriHatasi {
        tedaviyiReddetti(aciklama, islemZamani());
    }

    /**
     * Hekim bilgilendirdikten sonra tedaviyi reddeden hastanın başvurusunu kapatır.
     *
     * @param aciklama zorunlu açıklama (ne anlatıldı, ret belgesi alındı mı)
     * @param zaman    reddin kaydedildiği an
     * @throws GecersizVeriHatasi hasta muayenede ya da gözlemde değilse, açıklama boşsa ya da
     *                            zaman gelişten önceyse
     */
    public void tedaviyiReddetti(String aciklama, Date zaman) throws GecersizVeriHatasi {
        if (durum != Durum.MUAYENEDE && durum != Durum.GOZLEMDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum),
                    "tedavi reddi hekimin bilgilendirdiği (muayenedeki ya da gözlemdeki) hasta için kaydedilir");
        }
        kapanisYap(Durum.TEDAVI_RET, "Açıklama", aciklama, true, zaman);
    }

    /**
     * Başvuruyu "şimdi" hatalı kayıt olarak kapatır.
     *
     * @param neden zorunlu neden
     * @throws GecersizVeriHatasi başvuru zaten kapanmışsa ya da neden boşsa
     */
    public void hataliKayitOlarakKapat(String neden) throws GecersizVeriHatasi {
        hataliKayitOlarakKapat(neden, islemZamani());
    }

    /**
     * Yanlışlıkla açılmış başvuruyu silmeden, nedeniyle birlikte kapatır. Her açık aşamada yapılabilir.
     *
     * @param neden zorunlu neden (ör. "aynı hasta için ikinci kez açılmış")
     * @param zaman kapatma anı
     * @throws GecersizVeriHatasi başvuru zaten kapanmışsa, neden boşsa ya da zaman gelişten önceyse
     */
    public void hataliKayitOlarakKapat(String neden, Date zaman) throws GecersizVeriHatasi {
        if (!acikMi()) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(durum), "kapanmış başvuru yeniden kapatılamaz");
        }
        kapanisYap(Durum.HATALI_KAYIT, "Neden", neden, true, zaman);
    }

    /**
     * Bütün kapanışların ortak son adımı: notu, durumu ve çıkış zamanını yazar, yatağı bırakır.
     *
     * @param yeniDurum kapanış durumu
     * @param alanAdi   hata mesajında notun adı ("Tanı notu", "Neden" ...)
     * @param not       not metni
     * @param zorunlu   not boş olamazsa true
     * @param zaman     çıkış zamanı
     * @throws GecersizVeriHatasi not zorunlu ama boşsa ya da zaman gelişten önceyse
     */
    private void kapanisYap(int yeniDurum, String alanAdi, String not, boolean zorunlu, Date zaman)
            throws GecersizVeriHatasi {
        String temiz = Kaydedilebilir.temizle(not);
        if (zorunlu && temiz.isEmpty()) {
            throw new GecersizVeriHatasi(alanAdi, not, "boş olamaz");
        }
        if (temiz.length() > METIN_EN_UZUN) {
            throw new GecersizVeriHatasi(alanAdi, temiz.substring(0, 40) + "...",
                    "en çok " + METIN_EN_UZUN + " karakter olabilir");
        }
        zamanDenetle("Çıkış zamanı", zaman);
        this.taniNotu = temiz;
        this.durum = yeniDurum;
        this.cikisZamani = new Date(zaman.getTime());
        this.yatakNo = 0;
    }

    /**
     * Kimliği bilinmeyen hasta olarak açılan başvuruyu gerçek hastaya bağlar. Geçici numara
     * başvuruda saklanır; geçmişte "bu başvuru KB-0007 olarak açıldı" bilgisi kaybolmaz.
     *
     * @param gercekHasta kimliği bilinen hasta
     * @throws GecersizVeriHatasi başvurunun hastası zaten kimliği bilinen biriyse ya da verilen
     *                            hasta boşsa ya da kimliği bilinmiyorsa
     */
    public void kimlikBagla(Hasta gercekHasta) throws GecersizVeriHatasi {
        // instanceof ve casting: geçici numarayı okumak için gerçek tür gerekir (Slide02 s.34-37).
        if (!(hasta instanceof KimligiBilinmeyenHasta)) {
            throw new GecersizVeriHatasi("Hasta", hasta.getAdSoyad(), "kimliği zaten bilinen hastaya kimlik bağlanamaz");
        }
        if (gercekHasta == null || !gercekHasta.kimligiBiliniyorMu()) {
            throw new GecersizVeriHatasi("Gerçek hasta", null, "kimliği bilinen bir hasta olmalı");
        }
        this.geciciKimlikNo = ((KimligiBilinmeyenHasta) hasta).getGeciciNo();
        this.hasta = gercekHasta;
    }

    /**
     * Geçişlerin "şimdi"si: bilgisayarın saati gelişten gerideyse (dosyayı saati ileri bir
     * bilgisayar yazdıysa) geliş zamanı alınır; böylece "zaman gelişten önce" hatası çıkmaz.
     * public: AcilServisYonetimi triyaj kaydının zamanını da buradan alır.
     *
     * @return şimdiki an ya da (saat gerideyse) geliş zamanı
     */
    public Date islemZamani() {
        Date simdi = new Date();
        if (simdi.before(gelisZamani)) {
            return new Date(gelisZamani.getTime());
        }
        return simdi;
    }

    /**
     * @param alanAdi hata mesajındaki alan adı
     * @param zaman   denetlenecek zaman
     * @throws GecersizVeriHatasi zaman boşsa ya da gelişten önceyse
     */
    private void zamanDenetle(String alanAdi, Date zaman) throws GecersizVeriHatasi {
        if (zaman == null) {
            throw new GecersizVeriHatasi(alanAdi, null, "boş olamaz");
        }
        if (zaman.before(gelisZamani)) {
            throw new GecersizVeriHatasi(alanAdi, String.valueOf(zaman.getTime()), "gelişten önce olamaz");
        }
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

    /** @return gelişten ilk triyaja geçen dakika; triyaj yapılmadıysa ya da zamanı yoksa SURE_YOK */
    public long triyajaKadarDakika() {
        if (triyajZamani == null) {
            return SURE_YOK;
        }
        return dakikaFarki(gelisZamani, triyajZamani);
    }

    /** @return gelişten muayeneye geçen dakika; muayeneye alınmadıysa ya da zamanı yoksa SURE_YOK */
    public long muayeneyeKadarDakika() {
        if (muayeneZamani == null) {
            return SURE_YOK;
        }
        return dakikaFarki(gelisZamani, muayeneZamani);
    }

    /** @return bu başvurunun düzeyi için Ek-4'teki süre hedefi; yoksa Triyaj.HEDEF_YOK */
    public int hedefDakikasi() {
        return Triyaj.hedefDakika(triyajKodu);
    }

    /**
     * @return Tebliğ'in süre hedefi şu an itibarıyla aşıldıysa true (bkz. hedefAsildiMi(Date))
     */
    public boolean hedefAsildiMi() {
        return hedefAsildiMi(new Date());
    }

    /**
     * Düzeyin Ek-4 süre hedefi aşıldı mı? Süre gelişten muayeneye kadar ölçülür; hasta henüz
     * muayeneye alınmadıysa verilen ana (açıksa) ya da çıkışa (kapandıysa) kadar.
     * Hedefi olmayan düzeyde (Sarı, Yeşil, triyaj yapılmamış) hiçbir zaman aşılmaz. Eski
     * kayıtta hasta muayene edilmiş ama muayene zamanı yazılmamışsa süre bilinmez: false.
     * Karşılaştırma milisaniyeyle yapılır: tam dakikaya kesilseydi 10 dk 59 sn bekleyen
     * Kırmızı 2 hasta "aşılmadı" sayılır, fiilî sınır 11 dakika olurdu.
     *
     * @param simdi açık başvuruda sürenin hesaplanacağı an
     * @return geçen süre hedeften (hedef dakika x 60 000 ms) uzunsa true
     */
    public boolean hedefAsildiMi(Date simdi) {
        int hedef = hedefDakikasi();
        if (hedef == Triyaj.HEDEF_YOK) {
            return false;
        }
        Date bitis = muayeneZamani;
        if (bitis == null && doktor != null) {
            return false;
        }
        if (bitis == null) {
            bitis = cikisZamani;
        }
        if (bitis == null) {
            bitis = simdi;
        }
        return bitis.getTime() - gelisZamani.getTime() > hedef * 60000L;
    }

    /**
     * Hasta, düzeyinin Ek-4 süre hedefi içinde muayeneye alındı mı? (İstatistikteki Kırmızı 2
     * oranının payı.) hedefAsildiMi gibi milisaniyeyle karşılaştırır: 10 dk 0 sn içeride,
     * 10 dk 1 sn dışarıdadır.
     *
     * @return hedefi olan bir düzeyde muayene zamanı biliniyor ve gelişten en geç hedef
     *         dakika sonra ise true; hedef yoksa ya da muayene zamanı bilinmiyorsa false
     */
    public boolean hedefIcindeMuayeneEdildiMi() {
        int hedef = hedefDakikasi();
        if (hedef == Triyaj.HEDEF_YOK || muayeneZamani == null) {
            return false;
        }
        return muayeneZamani.getTime() - gelisZamani.getTime() <= hedef * 60000L;
    }

    /**
     * İki an arasındaki tam dakika; saatler farklıysa eksi çıkmasın diye en az 0.
     *
     * @param bas baştaki an
     * @param son sondaki an
     * @return geçen tam dakika
     */
    private static long dakikaFarki(Date bas, Date son) {
        long fark = (son.getTime() - bas.getTime()) / 60000;
        if (fark < 0) {
            return 0;
        }
        return fark;
    }

    /** @return başvuru kapanmadıysa true */
    public boolean acikMi() {
        return !Durum.kapaliMi(durum);
    }

    /**
     * Muayene sırasını belirler. Comparable arayüzünün tek metodudur.
     * Kural: önce triyaj düzeyi küçük olan (daha acil), düzeyler eşitse önce gelen.
     * Triyajı yapılmamış başvurunun (kod 0) muayene önceliği yoktur: triyajlı bütün
     * başvurulardan SONRA gelir, kendi aralarında geliş sırasıyla dizilir. Böylece "önce
     * triyaj düzeyi" diyen bir listede düzeysiz hasta en üste çıkmaz; triyaj bekleyenlerin
     * ayrı sırası AcilServisYonetimi.triyajSirasi'dır.
     *
     * @param diger karşılaştırılan başvuru
     * @return bu başvuru önce gelecekse negatif, sonra gelecekse pozitif, eşitse 0
     */
    @Override
    public int compareTo(Basvuru diger) {
        boolean buTriyajli = this.triyajKodu != Triyaj.YAPILMADI;
        boolean digerTriyajli = diger.triyajKodu != Triyaj.YAPILMADI;
        if (buTriyajli != digerTriyajli) {
            // Triyajlı olan önce gelir.
            if (buTriyajli) {
                return -1;
            }
            return 1;
        }
        // Slayttaki compareTo örnekleri gibi çıkarma: ilki küçükse sonuç negatiftir. Kodlar 0-5
        // arasında olduğu için çıkarma taşmaz.
        int fark = this.triyajKodu - diger.triyajKodu;
        if (fark != 0) {
            return fark;
        }
        // Düzeyler eşit: Date sınıfı da Comparable'dır, erken tarih önce gelir.
        fark = this.gelisZamani.compareTo(diger.gelisZamani);
        if (fark != 0) {
            return fark;
        }
        // Aynı milisaniyede gelen iki başvuruda protokol numarası sırayı belirler.
        // Protokol numaraları pozitiftir; iki pozitif sayının farkı int sınırını aşmaz.
        return this.protokolNo - diger.protokolNo;
    }

    /**
     * Başvurunun bağımsız bir kopyasını üretir; düzenleme öncesi yedek almak için kullanılır.
     * Object.clone() SIĞ kopya yapar: Date gibi nesne alanlarının yalnızca referansı kopyalanır,
     * yani kopya ile asıl aynı Date nesnesini gösterir. Bunu önlemek için değiştirilebilir
     * nesneler (Date'ler, triyaj geçmişi listesi) ayrıca kopyalanır (DERİN kopya), Slide04 s.32-33.
     * Hasta ve Doktor bilerek paylaşılır: kopya da aynı hastaya ve doktora aittir.
     * VitalBulgu ve TriyajKaydi değişmez olduğu için paylaşılması sakıncasızdır; yalnızca
     * onları tutan LİSTE yenidir.
     */
    @Override
    public Basvuru clone() {
        try {
            Basvuru kopya = (Basvuru) super.clone();
            kopya.gelisZamani = new Date(gelisZamani.getTime());
            kopya.cikisZamani = tarihKopyasi(cikisZamani);
            kopya.triyajZamani = tarihKopyasi(triyajZamani);
            kopya.muayeneZamani = tarihKopyasi(muayeneZamani);
            kopya.gozlemZamani = tarihKopyasi(gozlemZamani);
            kopya.triyajGecmisi = gecmisKopyasi(triyajGecmisi);
            return kopya;
        }
        catch (CloneNotSupportedException ex) {
            // Sınıf Cloneable uyguladığı için buraya hiç gelinmez; gelinirse program hatasıdır.
            throw new IllegalStateException("Başvuru kopyalanamadı", ex);
        }
    }

    /**
     * Bir kopyadaki değerleri bu nesneye geri yükler ("geri al" işlemi). Hasta ve geçici kimlik
     * numarası GERİ YÜKLENMEZ: kimlik bağlama geri alınamaz; daha önce alınmış bir kopya,
     * başvuruyu silinmiş geçici kayda yeniden bağlamamalıdır (bkz. kimligiGeriYukle).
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
        this.cikisZamani = tarihKopyasi(yedek.cikisZamani);
        this.triyajZamani = tarihKopyasi(yedek.triyajZamani);
        this.muayeneZamani = tarihKopyasi(yedek.muayeneZamani);
        this.gozlemZamani = tarihKopyasi(yedek.gozlemZamani);
        this.triyajGecmisi = gecmisKopyasi(yedek.triyajGecmisi);
    }

    /**
     * Hastayı ve geçici kimlik numarasını bir kopyadan geri yükler. Yalnızca yonetim.IslemOncesi,
     * kaydı yapılamayan bir kimlik bağlama işlemini geri sararken çağırır.
     *
     * @param yedek işlemden hemen önce clone() ile alınmış kopya
     */
    public void kimligiGeriYukle(Basvuru yedek) {
        this.hasta = yedek.hasta;
        this.geciciKimlikNo = yedek.geciciKimlikNo;
    }

    /**
     * @param tarih kopyalanacak tarih; null olabilir
     * @return tarihin kopyası; null gelirse null
     */
    private static Date tarihKopyasi(Date tarih) {
        if (tarih == null) {
            return null;
        }
        return new Date(tarih.getTime());
    }

    /**
     * @param liste kopyalanacak geçmiş
     * @return aynı (değişmez) kayıtları tutan YENİ liste
     */
    private static ArrayList<TriyajKaydi> gecmisKopyasi(ArrayList<TriyajKaydi> liste) {
        ArrayList<TriyajKaydi> kopya = new ArrayList<TriyajKaydi>();
        for (int i = 0; i < liste.size(); i++) {
            kopya.add(liste.get(i));
        }
        return kopya;
    }

    // ------------------------------------------------------------------ arayüz metotları

    /**
     * Satır: protokolNo;hastaKimlik;gelişZamanı;şikâyet;gelişŞekli;triyajKodu;durum;
     *        doktorSicilNo;yatakNo;tanıNotu;vitalBulgular;çıkışZamanı;triyajZamanı;
     *        muayeneZamanı;gözlemZamanı;geçiciKimlikNo
     * Hasta ve doktorun kendisi değil kimlik bilgisi yazılır; ayrıntıları kendi dosyalarındadır.
     * Hasta kimliği, kimliği bilinmeyen hastada geçici numaradır (Hasta.kimlikAnahtari).
     * Triyaj geçmişi bu satırda değil, triyaj-gecmisi.txt dosyasındadır.
     */
    @Override
    public String dosyaSatirinaCevir() {
        // Doktor atanmamışsa null olabilir; null üzerinde metot çağırmak NullPointerException
        // atar, bu yüzden önce denetlenir (Slide03 s.36-39).
        String doktorSicil = "";
        if (doktor != null) {
            doktorSicil = doktor.getSicilNo();
        }
        String vital = "";
        if (vitalBulgu != null) {
            vital = vitalBulgu.dosyaMetni();
        }
        return protokolNo + AYRAC + hasta.kimlikAnahtari() + AYRAC + gelisZamani.getTime() + AYRAC + sikayet
                + AYRAC + gelisSekli + AYRAC + triyajKodu + AYRAC + durum + AYRAC + doktorSicil
                + AYRAC + yatakNo + AYRAC + taniNotu + AYRAC + vital + AYRAC + zamanAlani(cikisZamani)
                + AYRAC + zamanAlani(triyajZamani) + AYRAC + zamanAlani(muayeneZamani)
                + AYRAC + zamanAlani(gozlemZamani) + AYRAC + geciciKimlikNo;
    }

    /**
     * @param zaman yazılacak zaman; null olabilir
     * @return milisaniye metni; zaman yoksa boş metin
     */
    private static String zamanAlani(Date zaman) {
        if (zaman == null) {
            return "";
        }
        return String.valueOf(zaman.getTime());
    }

    /** Raporlanabilir arayüzünden gelen metot. */
    @Override
    public String raporSatiri() {
        return "Protokol " + protokolNo + " | " + hasta.getAdSoyad() + " | " + Triyaj.adiniVer(triyajKodu)
                + " | " + Durum.adiniVer(durum) + " | " + beklemeDakikasi() + " dk";
    }

    /**
     * Raporlanabilir arayüzünden gelen metot: raporSatiri'ndaki bilgiler ayrı sütunlar olarak.
     *
     * @return protokol, hasta, triyaj düzeyi, durum, bekleme (dk)
     */
    @Override
    public String[] raporAlanlari() {
        String[] alanlar = {String.valueOf(protokolNo), hasta.getAdSoyad(), Triyaj.adiniVer(triyajKodu),
                Durum.adiniVer(durum), String.valueOf(beklemeDakikasi())};
        return alanlar;
    }

    /** @return raporAlanlari'nın sütun başlıkları, aynı sırayla */
    public static String[] raporBasliklari() {
        String[] basliklar = {"Protokol", "Hasta", "Triyaj", "Durum", "Bekleme (dk)"};
        return basliklar;
    }

    /** @return ör. "Başvuru 12: Ayşe Yılmaz, Baş ağrısı [Sarı (kategori 2), Muayene bekliyor]" */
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

    /**
     * equals protokol numarasına baktığı için hashCode da protokol numarasıdır.
     * SLAYT DIŞI: equals ile uyumlu hashCode kuralı (eşit nesnelerin hashCode'u da eşit olmalı); Slide04 s.24 yalnızca sarmalayıcıların hashCode'u override ettiğini söyler.
     */
    @Override
    public int hashCode() {
        return protokolNo;
    }

    // ------------------------------------------------------------------ getter ve setter

    /** @return protokol numarası */
    public int getProtokolNo() {
        return protokolNo;
    }

    /** @return başvurunun hastası */
    public Hasta getHasta() {
        return hasta;
    }

    /** @return geliş zamanının kopyası (alanın kendisi dışarı verilmez) */
    public Date getGelisZamani() {
        return new Date(gelisZamani.getTime());
    }

    /** @return hastanın şikâyeti */
    public String getSikayet() {
        return sikayet;
    }

    /**
     * @param sikayet hastanın şikâyeti
     * @throws GecersizVeriHatasi şikâyet boşsa
     */
    public void setSikayet(String sikayet) throws GecersizVeriHatasi {
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new GecersizVeriHatasi("Şikâyet", sikayet, "boş olamaz");
        }
        String temiz = Kaydedilebilir.temizle(sikayet);
        if (temiz.length() > METIN_EN_UZUN) {
            throw new GecersizVeriHatasi("Şikâyet", sikayet.substring(0, 40) + "...",
                    "en çok " + METIN_EN_UZUN + " karakter olabilir");
        }
        this.sikayet = temiz;
    }

    /** @return Basvuru.AYAKTAN ya da Basvuru.AMBULANS */
    public int getGelisSekli() {
        return gelisSekli;
    }

    /** @return şimdiki triyaj düzeyi; triyaj yapılmadıysa Triyaj.YAPILMADI */
    public int getTriyajKodu() {
        return triyajKodu;
    }

    /** @return Durum sınıfındaki sabitlerden biri */
    public int getDurum() {
        return durum;
    }

    /** @return son triyajdaki ölçüm; ölçüm alınmadıysa null */
    public VitalBulgu getVitalBulgu() {
        return vitalBulgu;
    }

    /** @return muayene eden doktor; henüz muayeneye alınmadıysa null */
    public Doktor getDoktor() {
        return doktor;
    }

    /** @return gözlem yatağının numarası; yatakta değilse 0 */
    public int getYatakNo() {
        return yatakNo;
    }

    /** @return tanı notu; ayrılma, tedavi reddi ve hatalı kayıtta açıklama ya da neden */
    public String getTaniNotu() {
        return taniNotu;
    }

    /** @return çıkış zamanının kopyası; başvuru açıksa null */
    public Date getCikisZamani() {
        return tarihKopyasi(cikisZamani);
    }

    /** @return ilk triyaj zamanının kopyası; yoksa null */
    public Date getTriyajZamani() {
        return tarihKopyasi(triyajZamani);
    }

    /** @return muayene zamanının kopyası; yoksa null */
    public Date getMuayeneZamani() {
        return tarihKopyasi(muayeneZamani);
    }

    /** @return ilk gözlem zamanının kopyası; yoksa null */
    public Date getGozlemZamani() {
        return tarihKopyasi(gozlemZamani);
    }

    /** @return triyaj geçmişinin kopyası, eskiden yeniye (kayıtlar değişmezdir) */
    public ArrayList<TriyajKaydi> getTriyajGecmisi() {
        return gecmisKopyasi(triyajGecmisi);
    }

    /** @return en son triyaj kaydı; geçmiş boşsa (triyajsız ya da eski kayıt) null */
    public TriyajKaydi getSonTriyajKaydi() {
        if (triyajGecmisi.isEmpty()) {
            return null;
        }
        return triyajGecmisi.get(triyajGecmisi.size() - 1);
    }

    /** @return başvuru kimliği bilinmeyen hasta olarak açılıp sonra bağlandıysa o geçici numara; yoksa boş */
    public String getGeciciKimlikNo() {
        return geciciKimlikNo;
    }

    // ------------------------------------------------------------------ dosyadan yükleme

    /**
     * Dosyadan okunan başvurunun kayıtlı durumunu olduğu gibi yükler; geçiş kuralları
     * burada uygulanmaz, çünkü değerler daha önce o kurallardan geçerek yazılmıştır.
     * Yalnızca dosya deposu (ve durum tablosu sınaması) kullanır.
     */
    public void kayitliDurumuYukle(int triyajKodu, int durum, VitalBulgu vitalBulgu, Doktor doktor,
                                   int yatakNo, String taniNotu, Date cikisZamani) {
        this.triyajKodu = triyajKodu;
        this.durum = durum;
        this.vitalBulgu = vitalBulgu;
        this.doktor = doktor;
        this.yatakNo = yatakNo;
        this.taniNotu = Kaydedilebilir.temizle(taniNotu);
        this.cikisZamani = tarihKopyasi(cikisZamani);
    }

    /**
     * Dosyadan okunan zaman damgalarını yükler (eski dosyada üçü de null'dır).
     *
     * @param triyaj  ilk triyaj zamanı; yoksa null
     * @param muayene muayene zamanı; yoksa null
     * @param gozlem  ilk gözlem zamanı; yoksa null
     */
    public void kayitliZamanlariYukle(Date triyaj, Date muayene, Date gozlem) {
        this.triyajZamani = tarihKopyasi(triyaj);
        this.muayeneZamani = tarihKopyasi(muayene);
        this.gozlemZamani = tarihKopyasi(gozlem);
    }

    /**
     * Dosyadan okunan geçici kimlik numarasını yükler.
     *
     * @param geciciNo "KB-0007" gibi numara; yoksa boş
     */
    public void kayitliGeciciNoYukle(String geciciNo) {
        this.geciciKimlikNo = Kaydedilebilir.temizle(geciciNo);
    }

    /**
     * Dosyadan okunan bir triyaj kaydını geçmişin sonuna ekler (dosyadaki sırayla).
     *
     * @param kayit eklenecek kayıt
     * @throws GecersizVeriHatasi kayıt bu başvuruya ait değilse
     */
    public void kayitliGecmiseEkle(TriyajKaydi kayit) throws GecersizVeriHatasi {
        if (kayit.getProtokolNo() != protokolNo) {
            throw new GecersizVeriHatasi("Protokol no", String.valueOf(kayit.getProtokolNo()), "bu başvuruya ait değil");
        }
        triyajGecmisi.add(kayit);
    }

    /** Dosyadan okunan geçmiş başvurunun düzeyiyle çelişiyorsa depo geçmişi boşaltır. */
    public void kayitliGecmisiTemizle() {
        triyajGecmisi.clear();
    }
}
