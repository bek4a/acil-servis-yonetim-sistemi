package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : HastaDeposu.java
 * GÖREVİ : Hastaları hastalar.txt dosyasına yazar ve dosyadan geri okur.
 *          Satır (11 alan): tür;kimlik;ad;soyad;doğumTarihi;kanGrubu;alerjiDurumu;alerjiNotu;
 *                           yaklaşıkYaş;cinsiyetNotu;ayırtEdiciNot
 *          tür "HASTA" ise kimlik T.C. numarasıdır ve son üç alan boştur; tür "KB" ise kimlik
 *          geçici numaradır ("KB-0007") ve satırdan KimligiBilinmeyenHasta kurulur.
 *          Eski biçim (6 alan): tcNo;ad;soyad;doğumTarihi;kanGrubu;alerjiNotu
 *          Eski satır alan sayısından tanınır; tür işareti yoktur, hep kimliği bilinen hastadır;
 *          alerji durumu nottan çıkarılır (not doluysa "var", boşsa "sorulmadı").
 * KAVRAM : Kalıtım ve soyut metotları override etme                      Slide02 s.21-23, Slide04 s.4-10
 * KAVRAM : super(...) ile üst sınıf yapıcısını çağırma                     Slide02 s.4-17
 * KAVRAM : ArrayList                                                       Slide01 s.81-88
 * KAVRAM : Çok biçimlilik -> ArrayList<Hasta> içinde KimligiBilinmeyenHasta da durur  Slide02 s.29
 * İLİŞKİ : DosyaDeposu (üst sınıf), Hasta ve KimligiBilinmeyenHasta (yazılan ve okunan nesneler)
 * NEDEN  : Eski programın okuyucusu 11 alanlı satırı "bozuk" sayıp atlar ve yedek alır; yeni
 *          satırı yanlış alanlarla sessizce okuyamaz (biçim farkı alan sayısından anlaşılır).
 */
public class HastaDeposu extends DosyaDeposu {

    /** Bir hasta satırındaki alan sayısı (şimdiki biçim). */
    private static final int ALAN_SAYISI = 11;
    /** Eski biçimdeki (tür işareti ve alerji durumu olmayan) alan sayısı. */
    private static final int ESKI_ALAN_SAYISI = 6;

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
        return "# tur;kimlik;ad;soyad;dogumTarihi;kanGrubu;alerjiDurumu;alerjiNotu;yaklasikYas;cinsiyetNotu;ayirtEdiciNot";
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
     * Hastaları dosya satırlarına çevirir; dosyaya yazmaz. AcilServisYonetimi altı dosyayı
     * birlikte kaydederken (IkiAsamaliKayit) satırları buradan alır.
     *
     * @param hastalar çevrilecek hastalar
     * @return her hasta için bir satır
     */
    public ArrayList<String> satirlaraCevir(ArrayList<Hasta> hastalar) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < hastalar.size(); i++) {
            // Her hasta kendi satırını Kaydedilebilir arayüzünden gelen metotla üretir (DosyaDeposu.satirEkle).
            satirEkle(satirlar, hastalar.get(i));
        }
        return satirlar;
    }

    /**
     * Dosyadaki hastaları okur. Okunamayan satır atlanır ve sayılır; okuma durmaz. Sonunda
     * kimliği bilinmeyen hastaların geçici numara sayacı, okunan en büyük numaranın ötesine
     * getirilir.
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
        for (int i = 0; i < hastalar.size(); i++) {
            // Yalnızca geçici numaralı hastalarda sıra -1'den büyüktür.
            KimligiBilinmeyenHasta.sayaciAyarla(KimligiBilinmeyenHasta.numaraSirasi(hastalar.get(i).kimlikAnahtari()));
        }
        return hastalar;
    }

    /**
     * Tek satırdan hasta nesnesi üretir. Değerler yapıcıdan geçtiği için kimlik numarası
     * ve ad denetimleri dosyadan okurken de uygulanır.
     * AKIŞ:
     *   1) satır alanlara ayrılır; 6 alan eski biçimdir, eski yapıcıyla okunur,
     *   2) yeni biçimde tür işaretine bakılır: "KB" ise KimligiBilinmeyenHasta, "HASTA" ise
     *      Hasta kurulur; başka bir işaret satırı bozuk yapar,
     *   3) kan grubu ve alerji durumu (notuyla birlikte) yüklenir.
     *
     * @param satir dosyadan okunan satır
     * @return satırdaki hasta
     * @throws GecersizVeriHatasi alan sayısı ya da tür işareti yanlışsa ya da bir değer kurala uymuyorsa
     */
    private Hasta satirdanHasta(String satir) throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ESKI_ALAN_SAYISI, ALAN_SAYISI);
        if (alan.length == ESKI_ALAN_SAYISI) {
            return new Hasta(alan[0], alan[1], alan[2], tarihOku("Doğum tarihi", alan[3]), alan[4], alan[5]);
        }
        Hasta hasta;
        if (alan[0].equals(KimligiBilinmeyenHasta.TUR_KODU)) {
            hasta = new KimligiBilinmeyenHasta(alan[1], tamSayiOku("Yaklaşık yaş", alan[8]), alan[9], alan[10]);
        }
        else if (alan[0].equals(Hasta.TUR_KODU)) {
            hasta = new Hasta(alan[1], alan[2], alan[3]);
            hasta.setDogumTarihi(tarihOku("Doğum tarihi", alan[4]));
        }
        else {
            throw new GecersizVeriHatasi("Tür", alan[0], "HASTA ya da KB olmalı");
        }
        hasta.setKanGrubu(alan[5]);
        hasta.setAlerji(tamSayiOku("Alerji durumu", alan[6]), alan[7]);
        return hasta;
    }
}
