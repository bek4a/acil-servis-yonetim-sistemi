package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Yatak;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : YatakDeposu.java
 * GÖREVİ : Hangi gözlem yatağında hangi başvurunun yattığını yataklar.txt dosyasına yazar
 *          ve dosyadan geri okuyup Yatak[] dizisine yerleştirir.
 *          Satır: yatakNo;protokolNo   (yatak boşsa protokol numarası 0)
 * KAVRAM : Nesne dizisi -> önce dizi oluşturulur (gözleri null), sonra her göze bir Yatak
 *          nesnesi konur                                                    Slide01 s.70-73
 * KAVRAM : Dizi mi ArrayList mi -> yatak sayısı sabit olduğu için dizi     Slide01 s.85, s.89
 * İLİŞKİ : DosyaDeposu (üst sınıf); Yatak, Basvuru
 */
public class YatakDeposu extends DosyaDeposu {

    /** Bir yatak satırındaki alan sayısı. */
    private static final int ALAN_SAYISI = 2;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public YatakDeposu(File veriKlasoru) {
        super(veriKlasoru);
    }

    @Override
    public String dosyaAdi() {
        return "yataklar.txt";
    }

    @Override
    public String baslikSatiri() {
        return "# yatakNo;protokolNo (yatak boşsa 0)";
    }

    /**
     * Bütün yatakları (boş olanlar da) dosyaya yazar.
     *
     * @param yataklar yatak dizisi
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    public void kaydet(Yatak[] yataklar) throws VeriDosyasiHatasi {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < yataklar.length; i++) {
            satirlar.add(yataklar[i].dosyaSatirinaCevir());
        }
        satirlariYaz(satirlar);
    }

    /**
     * Verilen sayıda boş yatak oluşturur, sonra dosyada dolu görünen yataklara ilgili
     * başvuruyu yerleştirir. Okunamayan ya da tutarsız satır atlanır ve sayılır.
     *
     * @param yatakSayisi oluşturulacak yatak sayısı
     * @param basvurular  önceden okunmuş başvurular (protokol numarasıyla aranır)
     * @return yatak dizisi; dosya yoksa bütün yataklar boş
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public Yatak[] yukle(int yatakSayisi, ArrayList<Basvuru> basvurular) throws VeriDosyasiHatasi {
        Yatak[] yataklar = new Yatak[yatakSayisi];
        for (int i = 0; i < yataklar.length; i++) {
            // Yatak numaraları 1'den, dizi indisi 0'dan başlar.
            yataklar[i] = new Yatak(i + 1);
        }

        ArrayList<String> satirlar = satirlariOku();
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                satiriYerlestir(satir, yataklar, basvurular);
            }
            catch (GecersizVeriHatasi ex) {
                satirAtla(satir, ex.getMessage());
            }
        }
        return yataklar;
    }

    /**
     * Tek satırı okur; yatak doluysa başvuruyu o yatağa koyar.
     * AKIŞ:
     *   1) yatak numarası dizinin sınırları içinde mi bakılır (dizi dışına çıkılmasın),
     *   2) protokol numarası 0 ise yatak boştur, iş biter,
     *   3) başvuru bulunur; gözlemde olmalı ve kendi kaydında da bu yatak yazmalı,
     *   4) başvuru yatağa yerleştirilir; yatak başka bir satırla doldurulmuşsa satır bozuktur.
     *
     * @throws GecersizVeriHatasi satır bozuksa ya da başvuru dosyasıyla çelişiyorsa
     */
    private void satiriYerlestir(String satir, Yatak[] yataklar, ArrayList<Basvuru> basvurular)
            throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ALAN_SAYISI);
        int yatakNo = tamSayiOku("Yatak no", alan[0]);
        int protokolNo = tamSayiOku("Protokol no", alan[1]);

        if (yatakNo < 1 || yatakNo > yataklar.length) {
            throw new GecersizVeriHatasi("Yatak no", alan[0], "1 ile " + yataklar.length + " arasında olmalı");
        }
        if (protokolNo == 0) {
            return;
        }
        Basvuru basvuru = null;
        for (int i = 0; i < basvurular.size(); i++) {
            if (basvurular.get(i).getProtokolNo() == protokolNo) {
                basvuru = basvurular.get(i);
            }
        }
        if (basvuru == null) {
            throw new GecersizVeriHatasi("Protokol no", alan[1], "başvuru dosyasında yok");
        }
        if (basvuru.getDurum() != Durum.GOZLEMDE || basvuru.getYatakNo() != yatakNo) {
            throw new GecersizVeriHatasi("Protokol no", alan[1], "bu başvuru " + yatakNo + " numaralı yatakta görünmüyor");
        }
        try {
            yataklar[yatakNo - 1].ata(basvuru);
        }
        catch (YatakDoluHatasi ex) {
            // Aynı yatak dosyada iki kez dolu yazılmış: ikinci satır bozuk sayılır.
            throw new GecersizVeriHatasi("Yatak no", alan[0], "aynı yatak iki kez dolu yazılmış");
        }
    }
}
