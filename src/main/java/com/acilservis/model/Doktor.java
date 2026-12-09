package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : Doktor.java
 * GÖREVİ : Acil servis doktorunu temsil eder; muayene eder ve çıkış kararını verir.
 * KAVRAM : Üç katlı kalıtım zinciri: Doktor -> Personel -> Kisi. "new Doktor(...)" yazınca
 *          yapıcılar en üstten başlayarak sırayla çalışır (yapıcı zinciri)  Slide02 s.8-17
 * KAVRAM : Soyut metotları override etme                                Slide04 s.4, NYP_4 s.10
 * İLİŞKİ : Personel (üst sınıf)
 * NEDEN  : Rol ayrı bir sınıftır: yapabilirMi ve gorevTanimi her rolde farklı gövdedir; yeni bir
 *          yetki eklenince yalnızca o rolün sınıfı değişir.
 */
public class Doktor extends Personel {

    private String uzmanlik = "Acil Tıp";

    /** Parametresiz yapıcı: alanlar sonradan setter ile doldurulur. */
    public Doktor() {
    }

    /**
     * Bütün alanları alan yapıcı: kişi ve personel alanlarını super(...) ile üst sınıfa verir
     * (Slide02 s.4-17), sonra rolün kendi alanını atar.
     *
     * @param tcNo         T.C. kimlik numarası
     * @param ad           ad
     * @param soyad        soyad
     * @param sicilNo      sicil numarası
     * @param kullaniciAdi oturum açma adı
     * @param sifre        şifre (saklanmaz; tuzu ve özeti saklanır)
     * @param uzmanlik     uzmanlık alanı
     * @throws GecersizVeriHatasi bir değer kurala uymuyorsa
     */
    public Doktor(String tcNo, String ad, String soyad, String sicilNo,
                  String kullaniciAdi, String sifre, String uzmanlik) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre);
        setUzmanlik(uzmanlik);
    }

    /** @return "Doktor" */
    @Override
    public String rolAdi() {
        return "Doktor";
    }

    /** @return doktorun görev tanımı (rapor ve sistem bilgisi ekranı için) */
    @Override
    public String gorevTanimi() {
        return "Hastayı muayene eder, tanı koyar; taburcu, gözlem ya da sevk kararını verir.";
    }

    /**
     * Doktor muayene eder (tedavi reddini de o kaydeder), yatak yönetir, ayrılan hastayı
     * kaydedebilir; yöneticiyse personel işlemlerini ve hatalı kayıt kapatmayı da yapar.
     *
     * @param islem Islem sınıfındaki sabitlerden biri
     * @return doktor bu işlemi yapabiliyorsa true
     */
    @Override
    public boolean yapabilirMi(int islem) {
        if (islem == Islem.MUAYENE || islem == Islem.YATAK_YONETIMI || islem == Islem.AYRILMA_KAYDI) {
            return true;
        }
        return (islem == Islem.PERSONEL_YONETIMI || islem == Islem.HATALI_KAYIT) && isYonetici();
    }

    /** @return dosyadaki tür işareti: "DOKTOR" */
    @Override
    public String turKodu() {
        return "DOKTOR";
    }

    /** @return dosyada rolün özel alanı: uzmanlık */
    @Override
    protected String ozelAlan() {
        return uzmanlik;
    }

    /** @return uzmanlık alanı */
    public String getUzmanlik() {
        return uzmanlik;
    }

    /**
     * @param uzmanlik yeni uzmanlık alanı
     * @throws GecersizVeriHatasi boşsa
     */
    public void setUzmanlik(String uzmanlik) throws GecersizVeriHatasi {
        if (uzmanlik == null || uzmanlik.trim().isEmpty()) {
            throw new GecersizVeriHatasi("Uzmanlık", uzmanlik, "boş olamaz");
        }
        this.uzmanlik = Kaydedilebilir.temizle(uzmanlik);
    }
}
