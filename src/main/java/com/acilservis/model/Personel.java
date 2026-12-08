package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : Personel.java
 * GÖREVİ : Acil serviste çalışanların ortak bilgisini (sicil no, kullanıcı adı, şifre,
 *          yönetici yetkisi) tutar ve her çalışanın cevaplaması gereken iki soruyu bildirir:
 *          "Görevin ne?" ve "Bu işlemi yapabilir misin?"
 * KAVRAM : Soyut sınıftan türeyen soyut sınıf -> Personel, Kisi'nin rolAdi() metodunu
 *          yazmadığı için kendisi de soyut kalır                        Slide04 s.5, s.8
 * KAVRAM : Çok biçimlilik -> ArrayList<Personel> içinde doktor da hemşire de durur;
 *          gorevTanimi() çağrısı her birinde kendi sınıfındaki gövdeyi çalıştırır  Slide02 s.29-31
 * KAVRAM : Çoklu arayüz -> Kisi'den gelen Kaydedilebilir'e ek olarak Raporlanabilir  JavaInterface s.4-6
 * İLİŞKİ : Kisi (üst sınıf); Doktor, Hemsire, KayitGorevlisi (alt sınıflar)
 */
public abstract class Personel extends Kisi implements Raporlanabilir {

    private String sicilNo;
    private String kullaniciAdi;
    private String sifre;
    /** Yönetici yetkisi: personel ekleyebilir, rapor alabilir. boolean alanın varsayılanı false'tur. */
    private boolean yonetici;

    protected Personel() {
    }

    /**
     * @param sicilNo      kurum sicil numarası
     * @param kullaniciAdi oturum açarken yazılan ad
     * @param sifre        oturum açarken yazılan şifre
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
     * @param girilenSifre oturum açma ekranında yazılan şifre
     * @return şifre doğruysa true
     */
    public boolean sifreDogruMu(String girilenSifre) {
        // İçerik karşılaştırması equals ile yapılır; "==" burada yanlış sonuç verirdi (Slide02 s.42).
        return sifre != null && sifre.equals(girilenSifre);
    }

    public String getSicilNo() {
        return sicilNo;
    }

    public void setSicilNo(String sicilNo) throws GecersizVeriHatasi {
        this.sicilNo = bosOlamaz("Sicil no", sicilNo);
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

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
     * Şifre için getter bilerek yok: şifre dışarıya verilmez, yalnızca sifreDogruMu ile sınanır.
     *
     * @param sifre yeni şifre
     * @throws GecersizVeriHatasi şifre boşsa, dört karakterden kısaysa, ';' işareti ya da
     *                            baştaki/sondaki boşluk içeriyorsa
     */
    public void setSifre(String sifre) throws GecersizVeriHatasi {
        String temiz = bosOlamaz("Şifre", sifre);
        // sifreDogruMu girilen şifreyi olduğu gibi karşılaştırır; temizle() şifreyi
        // değiştirdiyse personel o şifreyle hiç giremezdi. Bu yüzden değişecek şifre reddedilir.
        if (!temiz.equals(sifre)) {
            throw new GecersizVeriHatasi("Şifre", "****", "';' işareti ve baştaki/sondaki boşluk içeremez");
        }
        if (temiz.length() < 4) {
            throw new GecersizVeriHatasi("Şifre", "****", "en az dört karakter olmalı");
        }
        this.sifre = temiz;
    }

    /** boolean alanın getter'ı "is" ile başlar (Slide01 s.53). */
    public boolean isYonetici() {
        return yonetici;
    }

    public void setYonetici(boolean yonetici) {
        this.yonetici = yonetici;
    }

    /**
     * Satır: tür;tcNo;ad;soyad;doğumTarihi;sicilNo;kullanıcıAdı;şifre;özelAlan;yönetici
     * Bütün personel türleri için ortak olduğundan burada, bir kez yazıldı; alt sınıflar
     * yalnızca turKodu() ve ozelAlan() ile kendi farklarını verir.
     */
    @Override
    public String dosyaSatirinaCevir() {
        return turKodu() + AYRAC + ortakAlanlar() + AYRAC + sicilNo + AYRAC + kullaniciAdi
                + AYRAC + sifre + AYRAC + Kaydedilebilir.temizle(ozelAlan()) + AYRAC + yonetici;
    }

    /** Raporlanabilir arayüzünden gelen metot. */
    @Override
    public String raporSatiri() {
        return rolAdi() + " " + getAdSoyad() + " (sicil " + sicilNo + "): " + gorevTanimi();
    }

    private static String bosOlamaz(String alanAdi, String deger) throws GecersizVeriHatasi {
        if (deger == null || deger.trim().isEmpty()) {
            throw new GecersizVeriHatasi(alanAdi, deger, "boş olamaz");
        }
        return Kaydedilebilir.temizle(deger);
    }
}
