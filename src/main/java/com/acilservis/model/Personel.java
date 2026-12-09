package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Random;

/*
 * DOSYA  : Personel.java
 * GÖREVİ : Acil serviste çalışanların ortak bilgisini (sicil no, kullanıcı adı, şifre özeti,
 *          yönetici yetkisi) tutar ve her çalışanın cevaplaması gereken iki soruyu bildirir:
 *          "Görevin ne?" ve "Bu işlemi yapabilir misin?"
 * KAVRAM : Soyut sınıftan türeyen soyut sınıf -> Personel, Kisi'nin rolAdi() metodunu
 *          yazmadığı için kendisi de soyut kalır                        Slide04 s.5, s.8
 * KAVRAM : Çok biçimlilik -> ArrayList<Personel> içinde doktor da hemşire de durur;
 *          gorevTanimi() çağrısı her birinde kendi sınıfındaki gövdeyi çalıştırır  Slide02 s.29-31
 * KAVRAM : Çoklu arayüz -> Kisi'den gelen Kaydedilebilir'e ek olarak Raporlanabilir  JavaInterface s.4-6
 * KAVRAM : Random -> tuz rastgele üretilir; SecureRandom, Random'ın alt sınıfıdır ve
 *          Random türünden değişkende tutulur (çok biçimlilik)      Slide01 s.38-39, Slide02 s.29
 * İLİŞKİ : Kisi (üst sınıf); Doktor, Hemsire, KayitGorevlisi (alt sınıflar)
 * NEDEN  : Şifrenin kendisi hiçbir yerde saklanmaz. Her şifre değişikliğinde rastgele bir
 *          "tuz" üretilir ve tuz+şifre metninin SHA-256 özeti tutulur; dosyaya da tuz ile özet
 *          yazılır. Oturum açarken girilen şifrenin özeti aynı tuzla yeniden hesaplanıp
 *          karşılaştırılır. Özetten şifre geri hesaplanamaz; dosyayı okuyan şifreyi öğrenemez.
 *          Tuz sayesinde aynı şifreyi kullanan iki personelin özeti de farklıdır.
 * SLAYT DIŞI: java.security.MessageDigest (SHA-256), SecureRandom ve StandardCharsets.
 *          Slaytlarda özet (hash) hesaplayan bir sınıf yok; şifreyi düz metin saklamamanın
 *          tek yolu hazır bir özet algoritması kullanmaktır. Kendi "şifreleme"mizi yazmak
 *          güvensiz olurdu. SecureRandom: Random'ın tahmin edilemeyen sayılar üreten alt sınıfı.
 */
public abstract class Personel extends Kisi implements Raporlanabilir {

    /** Tuzun bayt sayısı; on altılık metinde iki katı (32) karakter olur. */
    public static final int TUZ_BAYT_SAYISI = 16;
    /** SHA-256 özetinin on altılık metindeki uzunluğu (32 bayt = 64 karakter). */
    public static final int OZET_UZUNLUGU = 64;
    /** Şifrenin en az uzunluğu. */
    public static final int SIFRE_EN_AZ = 4;

    /** On altılık yazımın rakamları; bayt -> metin çevirisinde kullanılır. */
    private static final String ONALTILIK_RAKAMLAR = "0123456789abcdef";

    /** Tuz üreten rastgele sayı üreteci; bütün personel nesneleri paylaşır (static). */
    private static final Random TUZ_URETECI = new SecureRandom();

    private String sicilNo;
    private String kullaniciAdi;
    /** Şifre özetinin tuzu (on altılık metin); şifre belirlenmediyse null. */
    private String sifreTuzu;
    /** tuz + şifre metninin SHA-256 özeti (on altılık metin); şifre belirlenmediyse null. */
    private String sifreOzeti;
    /** Yönetici yetkisi: personel ekleyebilir, rapor alabilir. boolean alanın varsayılanı false'tur. */
    private boolean yonetici;

    /** Parametresiz yapıcı: alt sınıfların parametresiz yapıcıları super() ile çağırır. */
    protected Personel() {
    }

    /**
     * @param sicilNo      kurum sicil numarası
     * @param kullaniciAdi oturum açarken yazılan ad
     * @param sifre        oturum açarken yazılan şifre (saklanmaz, özeti saklanır)
     * @throws GecersizVeriHatasi değerlerden biri kurala uymuyorsa
     */
    protected Personel(String tcNo, String ad, String soyad, String sicilNo,
                       String kullaniciAdi, String sifre) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad);
        setSicilNo(sicilNo);
        setKullaniciAdi(kullaniciAdi);
        setSifre(sifre);
    }

    /** Soyut metot: her rol kendi görevini bir cümleyle anlatır. */
    public abstract String gorevTanimi();

    /**
     * Soyut metot: bu rol verilen işlemi yapabilir mi?
     *
     * @param islem Islem sınıfındaki sabitlerden biri
     */
    public abstract boolean yapabilirMi(int islem);

    /**
     * Dosyada satırın başına yazılan tür kodu ("DOKTOR", "HEMSIRE", "KAYIT").
     * Dosya okunurken bu koda bakılarak doğru alt sınıftan nesne üretilir.
     */
    public abstract String turKodu();

    /**
     * Alt sınıfa özgü tek alanın (uzmanlık, banko no ...) dosyadaki karşılığı.
     */
    protected abstract String ozelAlan();

    /**
     * Girilen şifrenin özetini kayıtlı tuzla hesaplar ve kayıtlı özetle karşılaştırır.
     * Girilen metin hiçbir şekilde temizlenmez; setSifre de temizlemez, yalnızca kurala
     * uymayanı reddeder. Böylece kaydedilen ile karşılaştırılan hep aynı metindir.
     *
     * @param girilenSifre oturum açma ekranında yazılan şifre
     * @return şifre doğruysa true
     */
    public boolean sifreDogruMu(String girilenSifre) {
        if (sifreOzeti == null || girilenSifre == null) {
            return false;
        }
        // İçerik karşılaştırması equals ile yapılır; "==" burada yanlış sonuç verirdi (Slide02 s.42).
        return sifreOzeti.equals(ozetHesapla(sifreTuzu, girilenSifre));
    }

    /** @return sicil numarası */
    public String getSicilNo() {
        return sicilNo;
    }

    /**
     * @param sicilNo yeni sicil numarası
     * @throws GecersizVeriHatasi boşsa
     */
    public void setSicilNo(String sicilNo) throws GecersizVeriHatasi {
        this.sicilNo = bosOlamaz("Sicil no", sicilNo);
    }

    /** @return oturum açarken yazılan kullanıcı adı */
    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    /**
     * @param kullaniciAdi yeni kullanıcı adı
     * @throws GecersizVeriHatasi boşsa ya da dosya ayracı (";") içeriyorsa
     */
    public void setKullaniciAdi(String kullaniciAdi) throws GecersizVeriHatasi {
        String temiz = bosOlamaz("Kullanıcı adı", kullaniciAdi);
        // temizle() ";" işaretini değiştirir, baştaki ve sondaki boşlukları atar. Değer
        // değiştiyse sessizce kaydedilmez, reddedilir: kişi yazdığı adla oturum açabilmeli.
        if (temiz.contains(" ") || !temiz.equals(kullaniciAdi)) {
            throw new GecersizVeriHatasi("Kullanıcı adı", kullaniciAdi, "boşluk ve ';' işareti içeremez");
        }
        this.kullaniciAdi = temiz;
    }

    /**
     * Şifreyi değiştirir: yeni bir tuz üretilir ve tuz+şifre özeti saklanır. Şifrenin kendisi
     * saklanmaz; bu yüzden şifre için getter yoktur, şifre yalnızca sifreDogruMu ile sınanır.
     *
     * @param sifre yeni şifre
     * @throws GecersizVeriHatasi şifre boşsa, dört karakterden kısaysa, ';' işareti ya da
     *                            baştaki/sondaki boşluk içeriyorsa (eski şifre değişmez)
     */
    public void setSifre(String sifre) throws GecersizVeriHatasi {
        sifreKuraliniDenetle(sifre);
        String yeniTuz = tuzUret();
        // İki alan birlikte atanır; denetim yukarıda geçtiği için yarım değişiklik olmaz.
        this.sifreTuzu = yeniTuz;
        this.sifreOzeti = ozetHesapla(yeniTuz, sifre);
    }

    /**
     * Dosyadan okunan (ya da geri sarılan) tuz ve özeti olduğu gibi yükler; şifreyi değiştirmez.
     * Yalnızca personel deposu ve AcilServisYonetimi'nin geri sarma adımı kullanır.
     *
     * @param tuz   on altılık tuz (32 karakter)
     * @param ozet  on altılık SHA-256 özeti (64 karakter)
     * @throws GecersizVeriHatasi tuz ya da özet beklenen uzunlukta on altılık metin değilse
     */
    public void kayitliSifreyiYukle(String tuz, String ozet) throws GecersizVeriHatasi {
        if (!onaltilikMi(tuz, TUZ_BAYT_SAYISI * 2)) {
            throw new GecersizVeriHatasi("Şifre tuzu", tuz,
                    (TUZ_BAYT_SAYISI * 2) + " karakterlik on altılık metin olmalı");
        }
        if (!onaltilikMi(ozet, OZET_UZUNLUGU)) {
            throw new GecersizVeriHatasi("Şifre özeti", ozet, OZET_UZUNLUGU + " karakterlik on altılık metin olmalı");
        }
        this.sifreTuzu = tuz;
        this.sifreOzeti = ozet;
    }

    /** @return şifre özetinin tuzu; şifre belirlenmediyse null (şifrenin kendisi değildir) */
    public String getSifreTuzu() {
        return sifreTuzu;
    }

    /** @return tuz+şifre metninin SHA-256 özeti; şifre belirlenmediyse null (şifreye geri çevrilemez) */
    public String getSifreOzeti() {
        return sifreOzeti;
    }

    /**
     * Şifre kuralları. Metin değiştirilmeden sınanır: kurala uymayan şifre reddedilir, sessizce
     * "düzeltilmez" (düzeltilseydi kişi yazdığı şifreyle giremezdi).
     * NEDEN: ';' yasağı, şifre eskiden dosyaya düz yazıldığı dönemden kalmadır; artık dosyaya
     *        yalnızca özet yazıldığı için zararsızdır ama kullanıcıların bildiği kural değişmesin
     *        diye korundu.
     *
     * @param sifre denetlenecek şifre
     * @throws GecersizVeriHatasi şifre kurala uymuyorsa
     */
    private static void sifreKuraliniDenetle(String sifre) throws GecersizVeriHatasi {
        if (sifre == null || sifre.trim().isEmpty()) {
            throw new GecersizVeriHatasi("Şifre", "****", "boş olamaz");
        }
        if (sifre.contains(AYRAC) || !sifre.equals(sifre.trim())) {
            throw new GecersizVeriHatasi("Şifre", "****", "';' işareti ve baştaki/sondaki boşluk içeremez");
        }
        if (sifre.length() < SIFRE_EN_AZ) {
            throw new GecersizVeriHatasi("Şifre", "****", "en az dört karakter olmalı");
        }
    }

    /**
     * tuz + şifre metninin SHA-256 özetini hesaplar.
     *
     * @param tuz   on altılık tuz
     * @param sifre şifre
     * @return 64 karakterlik on altılık özet
     */
    private static String ozetHesapla(String tuz, String sifre) {
        try {
            MessageDigest ozetleyici = MessageDigest.getInstance("SHA-256");
            byte[] ozet = ozetleyici.digest((tuz + sifre).getBytes(StandardCharsets.UTF_8));
            return onaltiliga(ozet);
        }
        catch (NoSuchAlgorithmException ex) {
            // Her Java sürümü SHA-256'yı içermek zorundadır; buraya gelinmez, gelinirse program hatasıdır.
            throw new IllegalStateException("SHA-256 bulunamadı", ex);
        }
    }

    /** @return yeni, rastgele bir tuz (32 karakterlik on altılık metin) */
    private static String tuzUret() {
        byte[] tuz = new byte[TUZ_BAYT_SAYISI];
        TUZ_URETECI.nextBytes(tuz);
        return onaltiliga(tuz);
    }

    /**
     * Bayt dizisini on altılık metne çevirir: her bayt iki karakter olur (ör. 255 -> "ff").
     *
     * @param baytlar çevrilecek baytlar
     * @return on altılık metin
     */
    private static String onaltiliga(byte[] baytlar) {
        String metin = "";
        for (int i = 0; i < baytlar.length; i++) {
            // Java'da byte -128 ile 127 arasıdır; negatif değer 256 eklenerek 0-255 yapılır.
            int deger = baytlar[i];
            if (deger < 0) {
                deger = deger + 256;
            }
            metin = metin + ONALTILIK_RAKAMLAR.charAt(deger / 16) + ONALTILIK_RAKAMLAR.charAt(deger % 16);
        }
        return metin;
    }

    /**
     * @param metin    denetlenecek metin; null olabilir
     * @param uzunluk  beklenen uzunluk
     * @return metin tam o uzunlukta ve yalnızca 0-9, a-f karakterlerinden oluşuyorsa true
     */
    private static boolean onaltilikMi(String metin, int uzunluk) {
        if (metin == null || metin.length() != uzunluk) {
            return false;
        }
        for (int i = 0; i < metin.length(); i++) {
            if (ONALTILIK_RAKAMLAR.indexOf(metin.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    /** boolean alanın getter'ı "is" ile başlar (Slide01 s.53). */
    public boolean isYonetici() {
        return yonetici;
    }

    /** @param yonetici yönetici yetkisi verilecekse true */
    public void setYonetici(boolean yonetici) {
        this.yonetici = yonetici;
    }

    /**
     * Satır (11 alan): tür;tcNo;ad;soyad;doğumTarihi;sicilNo;kullanıcıAdı;şifreTuzu;şifreÖzeti;
     *                  özelAlan;yönetici
     * Şifrenin kendisi yazılmaz. Eski sürümün satırı 10 alanlıydı (tuz ve özet yerine düz
     * şifre); yeni satırı eski program okuyamaz, satırı bozuk sayıp atlar, şifre diye yanlış
     * okumaz. Bütün personel türleri için ortak olduğundan burada, bir kez yazıldı; alt
     * sınıflar yalnızca turKodu() ve ozelAlan() ile kendi farklarını verir.
     */
    @Override
    public String dosyaSatirinaCevir() {
        return turKodu() + AYRAC + ortakAlanlar() + AYRAC + sicilNo + AYRAC + kullaniciAdi
                + AYRAC + sifreTuzu + AYRAC + sifreOzeti + AYRAC + Kaydedilebilir.temizle(ozelAlan())
                + AYRAC + yonetici;
    }

    /** Raporlanabilir arayüzünden gelen metot. */
    @Override
    public String raporSatiri() {
        return rolAdi() + " " + getAdSoyad() + " (sicil " + sicilNo + "): " + gorevTanimi();
    }

    /**
     * Raporlanabilir arayüzünden gelen metot. rolAdi() ve gorevTanimi() soyuttur; çalışan gövde
     * nesnenin gerçek sınıfınınkidir (dinamik bağlama), bu yüzden metot burada bir kez yazıldı.
     *
     * @return rol, ad soyad, sicil no, görev tanımı
     */
    @Override
    public String[] raporAlanlari() {
        String[] alanlar = {rolAdi(), getAdSoyad(), sicilNo, gorevTanimi()};
        return alanlar;
    }

    /** @return raporAlanlari'nın sütun başlıkları, aynı sırayla */
    public static String[] raporBasliklari() {
        String[] basliklar = {"Rol", "Ad soyad", "Sicil no", "Görev"};
        return basliklar;
    }

    /**
     * @param alanAdi hata mesajındaki alan adı
     * @param deger   denetlenen değer
     * @return temizlenmiş değer
     * @throws GecersizVeriHatasi değer boşsa
     */
    private static String bosOlamaz(String alanAdi, String deger) throws GecersizVeriHatasi {
        if (deger == null || deger.trim().isEmpty()) {
            throw new GecersizVeriHatasi(alanAdi, deger, "boş olamaz");
        }
        return Kaydedilebilir.temizle(deger);
    }
}
