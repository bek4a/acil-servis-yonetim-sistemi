package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : Kisi.java
 * GÖREVİ : Sistemdeki bütün insanların (hasta ve personel) ortak kimlik bilgisini tutar.
 * KAVRAM : Soyut sınıf -> "new Kisi()" yazılamaz; tek başına "kişi" olmaz, kişi ya
 *          hastadır ya personeldir                                      Slide04 s.4-10, NYP_4 s.10
 * KAVRAM : Soyut metot -> rolAdi() burada yalnızca bildirilir, gövdesini alt sınıflar yazar
 * KAVRAM : Kapsülleme  -> bütün alanlar private; değer yalnızca denetim yapan setter
 *          metotlarıyla değişir                                         Slide01 s.51-54, NYP_Hafta3 s.22-26
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...) ile birbirini çağırma     Slide01 s.66
 * KAVRAM : toString ve equals'ı override etme                           Slide02 s.28, s.41
 * KAVRAM : Arayüz uygulama -> Kisi "Kaydedilebilir" olduğunu bir kez söyler, bütün alt
 *          sınıflar bunu miras alır                                     Slide04 s.21
 * İLİŞKİ : Alt sınıflar: Hasta, Personel (onun da altında Doktor, Hemsire, KayitGorevlisi)
 * NEDEN  : Hasta ve personelin ortak kimlik bilgisi (T.C. no, ad, soyad, doğum tarihi) ve
 *          denetimi tek yerde yazılır; iki sınıfa ayrı ayrı yazılsaydı biri eksik denetlenebilirdi.
 */
public abstract class Kisi implements Kaydedilebilir {

    /** İnsan için kabul edilen en büyük yaş; doğum tarihi denetiminde kullanılır. */
    public static final int EN_BUYUK_YAS = 120;

    /** Ad ya da soyadın en çok uzunluğu (proje varsayımı; nüfus kayıtlarındaki uzun adlara yeter). */
    public static final int AD_EN_UZUN = 50;

    private String tcNo;
    private String ad;
    private String soyad;
    /** Bilinmiyorsa null kalır (referans alanların varsayılan değeri null'dır, Slide01 s.29-30). */
    private Date dogumTarihi;

    /**
     * Parametresiz yapıcı. Alt sınıfların parametresiz yapıcıları örtük olarak bunu çağırır;
     * üst sınıfta parametresiz yapıcı olmasaydı o alt sınıflar derlenmezdi (Slide02 s.18).
     * protected (Slide04 s.4 UML'inde "#"): soyut sınıfın nesnesi oluşturulamadığı için yapıcıyı
     * pratikte alt sınıflar super(...) ile çağırır; erişim kuralı yine de aynı paketteki sınıflara
     * da izin verir (Slide02 s.49-50).
     */
    protected Kisi() {
    }

    /**
     * Doğum tarihi bilinmeyen kişi için.
     * İşi dört parametreli yapıcıya devreder; denetim kodu tek yerde kalır.
     */
    protected Kisi(String tcNo, String ad, String soyad) throws GecersizVeriHatasi {
        this(tcNo, ad, soyad, null);
    }

    /**
     * @param tcNo        11 haneli T.C. kimlik numarası
     * @param ad          ad
     * @param soyad       soyad
     * @param dogumTarihi doğum tarihi; bilinmiyorsa null
     * @throws GecersizVeriHatasi değerlerden biri kurala uymuyorsa
     */
    protected Kisi(String tcNo, String ad, String soyad, Date dogumTarihi) throws GecersizVeriHatasi {
        // Alanlara doğrudan atamak yerine setter çağrılır; böylece yapıcıyla oluşturulan
        // nesne de aynı denetimlerden geçer.
        setTcNo(tcNo);
        setAd(ad);
        setSoyad(soyad);
        setDogumTarihi(dogumTarihi);
    }

    /**
     * Soyut metot: her alt sınıf kendi rolünün adını döndürür ("Hasta", "Doktor" ...).
     * Gövdesi yoktur; somut alt sınıflar override etmek zorundadır.
     */
    public abstract String rolAdi();

    /**
     * final: alt sınıflar bu metodu override edemez. Kimlik numarası kişinin eşitliğini
     * belirlediği için davranışının değiştirilmesi istenmez (Slide02 s.56).
     */
    public final String getTcNo() {
        return tcNo;
    }

    /**
     * @throws GecersizVeriHatasi numara 11 hane değilse ya da denetim haneleri tutmuyorsa
     */
    public void setTcNo(String tcNo) throws GecersizVeriHatasi {
        if (!tcNoGecerliMi(tcNo)) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo,
                    "11 haneli olmalı, sıfırla başlamamalı ve denetim haneleri tutmalı");
        }
        this.tcNo = tcNo;
    }

    /** @return ad */
    public String getAd() {
        return ad;
    }

    /**
     * @param ad yeni ad
     * @throws GecersizVeriHatasi ad boşsa, iki karakterden kısaysa ya da rakam içeriyorsa
     */
    public void setAd(String ad) throws GecersizVeriHatasi {
        this.ad = adDenetle("Ad", ad);
    }

    /** @return soyad */
    public String getSoyad() {
        return soyad;
    }

    /**
     * @param soyad yeni soyad
     * @throws GecersizVeriHatasi soyad boşsa, iki karakterden kısaysa ya da rakam içeriyorsa
     */
    public void setSoyad(String soyad) throws GecersizVeriHatasi {
        this.soyad = adDenetle("Soyad", soyad);
    }

    /**
     * Date nesnesi değiştirilebilir olduğu için alanın kendisi değil kopyası döndürülür;
     * yoksa dışarıdaki kod setter'ı atlayıp tarihi değiştirebilirdi (Slide01 s.59).
     *
     * @return doğum tarihinin kopyası; bilinmiyorsa null
     */
    public Date getDogumTarihi() {
        if (dogumTarihi == null) {
            return null;
        }
        return new Date(dogumTarihi.getTime());
    }

    /**
     * @param dogumTarihi doğum tarihi; bilinmiyorsa null verilebilir
     * @throws GecersizVeriHatasi tarih gelecekteyse ya da yaş EN_BUYUK_YAS değerini aşıyorsa
     */
    public void setDogumTarihi(Date dogumTarihi) throws GecersizVeriHatasi {
        if (dogumTarihi == null) {
            this.dogumTarihi = null;
            return;
        }
        Date simdi = new Date();
        if (dogumTarihi.after(simdi)) {
            throw new GecersizVeriHatasi("Doğum tarihi", dogumTarihi.toString(), "gelecekte olamaz");
        }
        int yas = yasHesapla(dogumTarihi, simdi);
        if (yas > EN_BUYUK_YAS) {
            throw new GecersizVeriHatasi("Doğum tarihi", dogumTarihi.toString(),
                    "yaş " + EN_BUYUK_YAS + " değerinden büyük olamaz");
        }
        this.dogumTarihi = new Date(dogumTarihi.getTime());
    }

    /** @return "Ad Soyad" */
    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    /**
     * Somut metot: soyut sınıf, soyut metotların yanında gövdesi olan metotlar da taşıyabilir.
     *
     * @return kişinin bugünkü yaşı; doğum tarihi bilinmiyorsa -1
     */
    public int yasHesapla() {
        if (dogumTarihi == null) {
            return -1;
        }
        return yasHesapla(dogumTarihi, new Date());
    }

    /**
     * İki tarih arasındaki tam yıl farkını hesaplar.
     * KAVRAM: Aşırı yükleme -> yukarıdaki parametresiz yasHesapla() ile aynı adda,
     *         farklı parametreli (Slide02 s.24).
     * KAVRAM: GregorianCalendar ve Calendar.get(alan)                    Slide04 s.12-16
     */
    private static int yasHesapla(Date dogum, Date bugun) {
        GregorianCalendar dogumTakvimi = new GregorianCalendar();
        dogumTakvimi.setTime(dogum);
        GregorianCalendar bugunTakvimi = new GregorianCalendar();
        bugunTakvimi.setTime(bugun);

        int yas = bugunTakvimi.get(Calendar.YEAR) - dogumTakvimi.get(Calendar.YEAR);
        // Bu yılki doğum günü henüz gelmediyse bir yıl eksilt.
        int buAy = bugunTakvimi.get(Calendar.MONTH);
        int dogumAyi = dogumTakvimi.get(Calendar.MONTH);
        if (buAy < dogumAyi
                || (buAy == dogumAyi
                && bugunTakvimi.get(Calendar.DAY_OF_MONTH) < dogumTakvimi.get(Calendar.DAY_OF_MONTH))) {
            yas--;
        }
        return yas;
    }

    /**
     * T.C. kimlik numarasının biçimini ve iki denetim hanesini sınar.
     * Kural: 11 hane, ilk hane 0 olamaz;
     *        10. hane = ((1,3,5,7,9. hanelerin toplamı x 7) - (2,4,6,8. hanelerin toplamı)) mod 10
     *        11. hane = ilk 10 hanenin toplamı mod 10
     * static: bir kişiye değil sınıfa ait bir hesaptır; nesne oluşturmadan
     *         Kisi.tcNoGecerliMi("...") diye çağrılır (Slide01 s.41-43).
     *
     * @param tcNo sınanacak numara; null olabilir
     * @return kurala uyuyorsa true
     */
    public static boolean tcNoGecerliMi(String tcNo) {
        if (tcNo == null || tcNo.length() != 11) {
            return false;
        }
        int[] hane = new int[11];
        for (int i = 0; i < 11; i++) {
            char c = tcNo.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
            hane[i] = c - '0';
        }
        if (hane[0] == 0) {
            return false;
        }
        int tekler = hane[0] + hane[2] + hane[4] + hane[6] + hane[8];
        int ciftler = hane[1] + hane[3] + hane[5] + hane[7];
        // Java'da % işleci negatif sonuç verebildiği için 10 eklenip yeniden mod alınır.
        int onuncu = ((tekler * 7 - ciftler) % 10 + 10) % 10;
        if (hane[9] != onuncu) {
            return false;
        }
        int ilkOnToplami = 0;
        for (int i = 0; i < 10; i++) {
            ilkOnToplami += hane[i];
        }
        return hane[10] == ilkOnToplami % 10;
    }

    /**
     * Ad ve soyad için ortak denetim: boş olamaz, 2 ile AD_EN_UZUN karakter arası olur, rakam
     * içeremez; harf dışında yalnızca boşluk, tire, kesme işareti ve nokta olabilir ("Ayşe Nur",
     * "Kaya-Demir", "D'Souza", "M. Ali"). Noktalı virgül, emoji ya da "!!" gibi değerler reddedilir.
     * SLAYT DIŞI: Character.isDigit ve isLetter (karakter rakam mı, harf mi?); Türkçe harfleri de
     * harf sayar.
     *
     * @param alanAdi hata mesajında görünecek alan adı ("Ad" ya da "Soyad")
     * @param deger   denetlenecek değer
     * @return baştaki ve sondaki boşlukları atılmış değer
     * @throws GecersizVeriHatasi değer kurala uymuyorsa
     */
    private static String adDenetle(String alanAdi, String deger) throws GecersizVeriHatasi {
        if (deger == null || deger.trim().isEmpty()) {
            throw new GecersizVeriHatasi(alanAdi, deger, "boş olamaz");
        }
        String temiz = Kaydedilebilir.temizle(deger);
        if (temiz.length() < 2) {
            throw new GecersizVeriHatasi(alanAdi, deger, "en az iki harf olmalı");
        }
        if (temiz.length() > AD_EN_UZUN) {
            throw new GecersizVeriHatasi(alanAdi, temiz.substring(0, 20) + "...",
                    "en çok " + AD_EN_UZUN + " karakter olabilir");
        }
        for (int i = 0; i < temiz.length(); i++) {
            char c = temiz.charAt(i);
            if (Character.isDigit(c)) {
                throw new GecersizVeriHatasi(alanAdi, deger, "rakam içeremez");
            }
            if (!Character.isLetter(c) && c != ' ' && c != '-' && c != '\'' && c != '.') {
                throw new GecersizVeriHatasi(alanAdi, deger,
                        "yalnızca harf, boşluk, tire, kesme işareti ve nokta içerebilir");
            }
        }
        return temiz;
    }

    /**
     * Personel'in dosya satırının başı: "tcNo;ad;soyad;doğumTarihi". Doğum tarihi milisaniye olarak
     * yazılır, bilinmiyorsa boş kalır. Hasta bunu kullanmaz: T.C. no yerine kimlikAnahtari()
     * yazdığı için (kimliği bilinmeyen hastada geçici numara) kendi satırını kendisi kurar.
     * protected: alt sınıflar ve aynı paketteki sınıflar kullanabilir; başka paketteki sınıflar kullanamaz (Slide02 s.49-50).
     *
     * @return ";" ile ayrılmış dört alan
     */
    protected String ortakAlanlar() {
        String dogum = "";
        if (dogumTarihi != null) {
            dogum = String.valueOf(dogumTarihi.getTime());
        }
        return tcNo + AYRAC + ad + AYRAC + soyad + AYRAC + dogum;
    }

    /**
     * Object sınıfından gelen toString'in yeniden yazılmış hali.
     * İçeride rolAdi() çağrılır: hangi alt sınıfın nesnesiyse onun rolAdi() metodu çalışır
     * (dinamik bağlama, Slide02 s.31).
     */
    @Override
    public String toString() {
        return rolAdi() + ": " + getAdSoyad() + " (T.C. " + tcNo + ")";
    }

    /**
     * İki kişi, T.C. kimlik numaraları aynıysa eşittir.
     * "==" iki değişkenin AYNI nesneyi gösterip göstermediğine bakar; equals ise içeriğe bakar
     * (Slide02 s.41-42).
     */
    @Override
    public boolean equals(Object diger) {
        // instanceof: gelen nesne gerçekten bir Kisi mi? Değilse (ya da null ise) eşit olamaz.
        if (diger instanceof Kisi) {
            // Object türünden Kisi türüne açık dönüşüm (casting), Slide02 s.34-36
            Kisi digerKisi = (Kisi) diger;
            return tcNo != null && tcNo.equals(digerKisi.tcNo);
        }
        return false;
    }

    /**
     * equals T.C. numarasına baktığı için hashCode da ondan hesaplanır.
     * SLAYT DIŞI: equals ile uyumlu hashCode kuralı (eşit nesnelerin hashCode'u da eşit olmalı); Slide04 s.24 yalnızca sarmalayıcıların hashCode'u override ettiğini söyler.
     */
    @Override
    public int hashCode() {
        if (tcNo == null) {
            return 0;
        }
        return tcNo.hashCode();
    }
}
