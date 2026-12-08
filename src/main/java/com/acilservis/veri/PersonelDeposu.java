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
 *          Satır: tür;tcNo;ad;soyad;doğumTarihi;sicilNo;kullanıcıAdı;şifre;özelAlan;yönetici
 * KAVRAM : Çok biçimlilik -> ArrayList<Personel> içinde üç farklı alt sınıfın nesnesi
 *          durur; dosyaSatirinaCevir() her birinde aynı gövdeyi, turKodu() ise kendi
 *          sınıfınınkini çalıştırır                                         Slide02 s.29-33
 * KAVRAM : Üst sınıf türünden değişkene alt sınıf nesnesi atama           Slide02 s.29
 * İLİŞKİ : DosyaDeposu (üst sınıf); Doktor, Hemsire, KayitGorevlisi (üretilen nesneler)
 * NEDEN  : Dosyada yalnızca metin vardır; okunan satırın doktor mu hemşire mi olduğunu
 *          Java kendiliğinden bilemez. Bu yüzden her satırın başına tür kodu yazılır.
 */
public class PersonelDeposu extends DosyaDeposu {

    /** Bir personel satırındaki alan sayısı. */
    private static final int ALAN_SAYISI = 10;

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
        return "# tur;tcNo;ad;soyad;dogumTarihi;sicilNo;kullaniciAdi;sifre;ozelAlan;yonetici";
    }

    /**
     * Bütün personeli dosyaya yazar; dosyadaki eski içerik silinir.
     *
     * @param personelListesi yazılacak personel (doktor, hemşire, kayıt görevlisi karışık)
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    public void kaydet(ArrayList<Personel> personelListesi) throws VeriDosyasiHatasi {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < personelListesi.size(); i++) {
            satirlar.add(personelListesi.get(i).dosyaSatirinaCevir());
        }
        satirlariYaz(satirlar);
    }

    /**
     * Dosyadaki personeli okur. Okunamayan satır atlanır ve sayılır; okuma durmaz.
     *
     * @return okunan personel; dosya yoksa boş liste
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public ArrayList<Personel> yukle() throws VeriDosyasiHatasi {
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
     *   1) satır on alana ayrılır,
     *   2) ilk alandaki tür koduna göre Doktor, Hemsire ya da KayitGorevlisi oluşturulur,
     *   3) her türde ortak olan doğum tarihi ve yönetici bilgisi sonradan verilir.
     *
     * @param satir dosyadan okunan satır
     * @return Personel türünden değişkende tutulan alt sınıf nesnesi
     * @throws GecersizVeriHatasi tür kodu tanınmıyorsa ya da bir değer kurala uymuyorsa
     */
    private Personel satirdanPersonel(String satir) throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ALAN_SAYISI);
        String tur = alan[0];
        String tcNo = alan[1];
        String ad = alan[2];
        String soyad = alan[3];
        String sicilNo = alan[5];
        String kullaniciAdi = alan[6];
        String sifre = alan[7];
        String ozelAlan = alan[8];

        // Personel soyut olduğu için "new Personel()" yazılamaz; değişken üst sınıf türünden,
        // nesne alt sınıftandır.
        Personel personel;
        if (tur.equals("DOKTOR")) {
            personel = new Doktor(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre, ozelAlan);
        }
        else if (tur.equals("HEMSIRE")) {
            boolean triyajYetkisi = mantiksalOku("Triyaj yetkisi", ozelAlan);
            personel = new Hemsire(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre, triyajYetkisi);
        }
        else if (tur.equals("KAYIT")) {
            int bankoNo = tamSayiOku("Banko no", ozelAlan);
            // KayitGorevlisi.setBankoNo kontrolsüz istisna atar; dosyadaki bozuk değer burada
            // önceden yakalanır ki satır öbür bozuk satırlar gibi atlansın.
            if (bankoNo < 1) {
                throw new GecersizVeriHatasi("Banko no", ozelAlan, "1'den küçük olamaz");
            }
            personel = new KayitGorevlisi(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre, bankoNo);
        }
        else {
            throw new GecersizVeriHatasi("Personel türü", tur, "DOKTOR, HEMSIRE ya da KAYIT olmalı");
        }
        personel.setDogumTarihi(tarihOku("Doğum tarihi", alan[4]));
        personel.setYonetici(mantiksalOku("Yönetici", alan[9]));
        return personel;
    }
}
