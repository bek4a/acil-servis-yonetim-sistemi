package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Doktor;
import com.acilservis.model.Hemsire;
import com.acilservis.model.KayitGorevlisi;
import com.acilservis.model.Personel;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : PersonelDeposu.java
 * GÖREVİ : Personeli personel.txt dosyasına yazar ve dosyadan geri okur. Satırın başındaki
 *          tür koduna (DOKTOR, HEMSIRE, KAYIT) bakarak doğru alt sınıftan nesne üretir.
 *          Satır (11 alan): tür;tcNo;ad;soyad;doğumTarihi;sicilNo;kullanıcıAdı;şifreTuzu;
 *                           şifreÖzeti;özelAlan;yönetici
 *          ESKİ BİÇİM (10 alan, önceki sürüm): ...;kullanıcıAdı;şifre;özelAlan;yönetici
 *          Alan sayısından tanınır; düz şifre okunur, hemen tuz+özete çevrilir. Kaç eski
 *          satır okunduğunu getEskiBicimSatirSayisi() söyler; o zaman yonetim.VeriDosyalari
 *          dosyanın yedeğini alır, AcilServisYonetimi yeni biçimle yeniden yazar.
 * KAVRAM : Çok biçimlilik -> ArrayList<Personel> içinde üç farklı alt sınıfın nesnesi
 *          durur; dosyaSatirinaCevir() her birinde aynı gövdeyi, turKodu() ise kendi
 *          sınıfınınkini çalıştırır                                         Slide02 s.29-33
 * KAVRAM : Üst sınıf türünden değişkene alt sınıf nesnesi atama           Slide02 s.29
 * İLİŞKİ : DosyaDeposu (üst sınıf); Doktor, Hemsire, KayitGorevlisi (üretilen nesneler)
 * NEDEN  : Dosyada yalnızca metin vardır; okunan satırın doktor mu hemşire mi olduğunu
 *          Java kendiliğinden bilemez. Bu yüzden her satırın başına tür kodu yazılır.
 * NEDEN  : Nesneler parametresiz yapıcıyla oluşturulup setter'larla doldurulur: yeni biçimli
 *          satırda şifrenin kendisi yoktur, şifre isteyen yapıcı kullanılamaz.
 */
public class PersonelDeposu extends DosyaDeposu {

    /** Yeni biçimde bir personel satırındaki alan sayısı (tuz ve özetle). */
    private static final int ALAN_SAYISI = 11;
    /** Eski biçimde (düz şifreli) bir personel satırındaki alan sayısı. */
    private static final int ESKI_ALAN_SAYISI = 10;

    /** Son okumada eski biçimde (düz şifreyle) okunan satır sayısı. */
    private int eskiBicimSatirSayisi;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public PersonelDeposu(File veriKlasoru) {
        super(veriKlasoru);
    }

    /** @return bu deponun dosya adı: "personel.txt" */
    @Override
    public String dosyaAdi() {
        return "personel.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# tur;tcNo;ad;soyad;dogumTarihi;sicilNo;kullaniciAdi;sifreTuzu;sifreOzeti;ozelAlan;yonetici";
    }

    /** @return son okumada eski biçimde (düz şifreli) okunan satır sayısı */
    public int getEskiBicimSatirSayisi() {
        return eskiBicimSatirSayisi;
    }

    /**
     * Bütün personeli dosyaya yazar; dosyadaki eski içerik yerini yenisine bırakır
     * (iki aşamalı yazma, bkz. DosyaDeposu.satirlariYaz).
     *
     * @param personelListesi yazılacak personel (doktor, hemşire, kayıt görevlisi karışık)
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    public void kaydet(ArrayList<Personel> personelListesi) throws VeriDosyasiHatasi {
        satirlariYaz(satirlaraCevir(personelListesi));
    }

    /**
     * Personeli dosya satırlarına çevirir; dosyaya yazmaz (bkz. IkiAsamaliKayit).
     *
     * @param personelListesi çevrilecek personel
     * @return her personel için bir satır (yeni biçim)
     */
    public ArrayList<String> satirlaraCevir(ArrayList<Personel> personelListesi) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < personelListesi.size(); i++) {
            satirlar.add(personelListesi.get(i).dosyaSatirinaCevir());
        }
        return satirlar;
    }

    /**
     * Dosyadaki personeli okur. Okunamayan satır atlanır ve sayılır; okuma durmaz.
     *
     * @return okunan personel; dosya yoksa boş liste
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public ArrayList<Personel> yukle() throws VeriDosyasiHatasi {
        eskiBicimSatirSayisi = 0;
        ArrayList<String> satirlar = satirlariOku();
        ArrayList<Personel> personelListesi = new ArrayList<Personel>();
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                Personel personel = satirdanPersonel(satir);
                if (cakisiyorMu(personel, personelListesi)) {
                    satirAtla(satir, "T.C. no, sicil no ya da kullanıcı adı başka bir satırda da var");
                }
                else {
                    personelListesi.add(personel);
                }
            }
            catch (GecersizVeriHatasi ex) {
                satirAtla(satir, ex.getMessage());
            }
        }
        return personelListesi;
    }

    /**
     * Oturum açma kullanıcı adına, başvuru dosyası doktoru sicil numarasına göre bulur;
     * bu yüzden ikisinin de tek olması gerekir.
     *
     * @param yeni  dosyadan yeni okunan personel
     * @param liste şimdiye kadar okunanlar
     * @return listede aynı T.C. no, sicil no ya da kullanıcı adına sahip biri varsa true
     */
    private static boolean cakisiyorMu(Personel yeni, ArrayList<Personel> liste) {
        for (int i = 0; i < liste.size(); i++) {
            Personel eski = liste.get(i);
            if (eski.equals(yeni)
                    || eski.getSicilNo().equals(yeni.getSicilNo())
                    || eski.getKullaniciAdi().equalsIgnoreCase(yeni.getKullaniciAdi())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tek satırdan doğru alt sınıfın nesnesini üretir.
     * AKIŞ:
     *   1) satır 11 (yeni) ya da 10 (eski) alana ayrılır,
     *   2) ilk alandaki tür koduna göre Doktor, Hemsire ya da KayitGorevlisi oluşturulur ve
     *      türe özgü alan verilir (bkz. turuOlustur),
     *   3) ortak alanlar setter'larla verilir; setter'lar her değeri denetler,
     *   4) şifre: yeni biçimde tuz ve özet olduğu gibi yüklenir; eski biçimde düz şifre
     *      setSifre'ye verilir (tuz üretilir, özet hesaplanır) ve eski satır sayılır.
     *
     * @param satir dosyadan okunan satır
     * @return Personel türünden değişkende tutulan alt sınıf nesnesi
     * @throws GecersizVeriHatasi tür kodu tanınmıyorsa ya da bir değer kurala uymuyorsa
     */
    private Personel satirdanPersonel(String satir) throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ESKI_ALAN_SAYISI, ALAN_SAYISI);
        boolean eskiBicim = alan.length == ESKI_ALAN_SAYISI;
        // Eski biçimde özel alan ve yönetici bir sola kaymıştır (tek şifre alanı vardı).
        int kayma = 0;
        if (eskiBicim) {
            kayma = 1;
        }
        Personel personel = turuOlustur(alan[0], alan[9 - kayma]);
        personel.setTcNo(alan[1]);
        personel.setAd(alan[2]);
        personel.setSoyad(alan[3]);
        personel.setDogumTarihi(tarihOku("Doğum tarihi", alan[4]));
        personel.setSicilNo(alan[5]);
        personel.setKullaniciAdi(alan[6]);
        if (eskiBicim) {
            personel.setSifre(alan[7]);
            eskiBicimSatirSayisi++;
        }
        else {
            personel.kayitliSifreyiYukle(alan[7], alan[8]);
        }
        personel.setYonetici(mantiksalOku("Yönetici", alan[10 - kayma]));
        return personel;
    }

    /**
     * Tür koduna göre boş bir alt sınıf nesnesi oluşturur ve türe özgü alanı verir.
     *
     * @param tur      "DOKTOR", "HEMSIRE" ya da "KAYIT"
     * @param ozelAlan uzmanlık, triyaj yetkisi ya da banko no (metin olarak)
     * @return Personel türünden değişkende tutulan alt sınıf nesnesi
     * @throws GecersizVeriHatasi tür kodu tanınmıyorsa ya da özel alan kurala uymuyorsa
     */
    private static Personel turuOlustur(String tur, String ozelAlan) throws GecersizVeriHatasi {
        // Personel soyut olduğu için "new Personel()" yazılamaz; değişken üst sınıf türünden,
        // nesne alt sınıftandır.
        if (tur.equals("DOKTOR")) {
            Doktor doktor = new Doktor();
            doktor.setUzmanlik(ozelAlan);
            return doktor;
        }
        else if (tur.equals("HEMSIRE")) {
            Hemsire hemsire = new Hemsire();
            hemsire.setTriyajYetkisi(mantiksalOku("Triyaj yetkisi", ozelAlan));
            return hemsire;
        }
        else if (tur.equals("KAYIT")) {
            int bankoNo = tamSayiOku("Banko no", ozelAlan);
            // KayitGorevlisi.setBankoNo kontrolsüz istisna atar; dosyadaki bozuk değer burada
            // önceden yakalanır ki satır öbür bozuk satırlar gibi atlansın.
            if (bankoNo < 1) {
                throw new GecersizVeriHatasi("Banko no", ozelAlan, "1'den küçük olamaz");
            }
            KayitGorevlisi gorevli = new KayitGorevlisi();
            gorevli.setBankoNo(bankoNo);
            return gorevli;
        }
        throw new GecersizVeriHatasi("Personel türü", tur, "DOKTOR, HEMSIRE ya da KAYIT olmalı");
    }
}
