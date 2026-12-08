package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Hasta;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : HastaDeposu.java
 * GÖREVİ : Hastaları hastalar.txt dosyasına yazar ve dosyadan geri okur.
 *          Satır: tcNo;ad;soyad;doğumTarihi;kanGrubu;alerjiNotu
 * KAVRAM : Kalıtım ve soyut metotları override etme                      Slide02 s.21, Slide04 s.4
 * KAVRAM : super(...) ile üst sınıf yapıcısını çağırma                     Slide02 s.6-8
 * KAVRAM : ArrayList                                                       Slide01 s.81-88
 * İLİŞKİ : DosyaDeposu (üst sınıf), Hasta (yazılan ve okunan nesne)
 */
public class HastaDeposu extends DosyaDeposu {

    /** Bir hasta satırındaki alan sayısı. */
    private static final int ALAN_SAYISI = 6;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public HastaDeposu(File veriKlasoru) {
        super(veriKlasoru);
    }

    /** @return bu deponun dosya adı: "hastalar.txt" */
    @Override
    public String dosyaAdi() {
        return "hastalar.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# tcNo;ad;soyad;dogumTarihi;kanGrubu;alerjiNotu";
    }

    /**
     * Bütün hastaları dosyaya yazar; dosyadaki eski içerik yerini yenisine bırakır
     * (iki aşamalı yazma, bkz. DosyaDeposu.satirlariYaz).
     *
     * @param hastalar yazılacak hastalar
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    public void kaydet(ArrayList<Hasta> hastalar) throws VeriDosyasiHatasi {
        satirlariYaz(satirlaraCevir(hastalar));
    }

    /**
     * Hastaları dosya satırlarına çevirir; dosyaya yazmaz. AcilServisYonetimi dört dosyayı
     * birlikte kaydederken (IkiAsamaliKayit) satırları buradan alır.
     *
     * @param hastalar çevrilecek hastalar
     * @return her hasta için bir satır
     */
    public ArrayList<String> satirlaraCevir(ArrayList<Hasta> hastalar) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < hastalar.size(); i++) {
            // Her hasta kendi satırını Kaydedilebilir arayüzünden gelen metotla üretir.
            satirlar.add(hastalar.get(i).dosyaSatirinaCevir());
        }
        return satirlar;
    }

    /**
     * Dosyadaki hastaları okur. Okunamayan satır atlanır ve sayılır; okuma durmaz.
     *
     * @return okunan hastalar; dosya yoksa boş liste
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public ArrayList<Hasta> yukle() throws VeriDosyasiHatasi {
        ArrayList<String> satirlar = satirlariOku();
        ArrayList<Hasta> hastalar = new ArrayList<Hasta>();
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                Hasta hasta = satirdanHasta(satir);
                if (hastalar.contains(hasta)) {
                    // contains, Kisi'deki equals'ı kullanır: aynı T.C. numarası ikinci kez gelmiş.
                    satirAtla(satir, "aynı T.C. kimlik numarası ikinci kez yazılmış");
                }
                else {
                    hastalar.add(hasta);
                }
            }
            catch (GecersizVeriHatasi ex) {
                satirAtla(satir, ex.getMessage());
            }
        }
        return hastalar;
    }

    /**
     * Tek satırdan hasta nesnesi üretir. Değerler yapıcıdan geçtiği için kimlik numarası
     * ve ad denetimleri dosyadan okurken de uygulanır.
     *
     * @param satir dosyadan okunan satır
     * @return satırdaki hasta
     * @throws GecersizVeriHatasi alan sayısı yanlışsa ya da bir değer kurala uymuyorsa
     */
    private Hasta satirdanHasta(String satir) throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ALAN_SAYISI);
        return new Hasta(alan[0], alan[1], alan[2], tarihOku("Doğum tarihi", alan[3]), alan[4], alan[5]);
    }
}
