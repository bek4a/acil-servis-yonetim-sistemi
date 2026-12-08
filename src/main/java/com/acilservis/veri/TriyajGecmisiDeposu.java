package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : TriyajGecmisiDeposu.java
 * GÖREVİ : Başvuruların triyaj geçmişini triyaj-gecmisi.txt dosyasına yazar ve geri okur.
 *          Satır: protokolNo;zaman;düzey;önerilenDüzey;vitalBulgular;yapanSicilNo;yapanAdSoyad;gerekçe
 *          Her satır bir TriyajKaydi'dır; protokol numarasıyla başvurusuna bağlanır. Bir
 *          başvurunun kayıtları dosyada eskiden yeniye sıralıdır.
 * KAVRAM : Kalıtım, soyut metotları override etme                        Slide02 s.21-23, Slide04 s.4-10
 * KAVRAM : İç içe döngü -> her başvurunun her kaydı                       NYP-hafta1 s.12
 * KAVRAM : ArrayList                                                       Slide01 s.81-88
 * İLİŞKİ : DosyaDeposu (üst sınıf); Basvuru (geçmişi tutar), TriyajKaydi (satırın nesnesi).
 * NEDEN  : Geçmiş, başvuru satırına sığdırılmadı: bir başvurunun kaç triyajı olacağı belli
 *          değildir ve basvurular.txt'nin alan sayısı sabit kalmalıdır. Ayrı dosya, eski
 *          sürümün başvuru dosyasını da bozmaz (eski dosyalarda bu dosya hiç yoktur; o zaman
 *          geçmiş boş okunur).
 * NEDEN  : Başvurunun şimdiki düzeyi geçmişin son kaydıdır. Dosya elle değiştirilip bu kural
 *          bozulduysa o başvurunun geçmişi atlanır ve sayılır; atlanan satır varken
 *          AcilServisYonetimi, dosyalar üzerine yazılmadan önce yedek alır.
 */
public class TriyajGecmisiDeposu extends DosyaDeposu {

    /** Bir satırdaki alan sayısı. */
    private static final int ALAN_SAYISI = 8;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public TriyajGecmisiDeposu(File veriKlasoru) {
        super(veriKlasoru);
    }

    /** @return bu deponun dosya adı: "triyaj-gecmisi.txt" */
    @Override
    public String dosyaAdi() {
        return "triyaj-gecmisi.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# protokolNo;zaman;duzey;onerilenDuzey;vitalBulgular;yapanSicilNo;yapanAdSoyad;gerekce";
    }

    /**
     * Bütün başvuruların triyaj kayıtlarını satırlara çevirir; dosyaya yazmaz (bkz. IkiAsamaliKayit).
     *
     * @param basvurular geçmişi yazılacak başvurular
     * @return her triyaj kaydı için bir satır
     */
    public ArrayList<String> satirlaraCevir(ArrayList<Basvuru> basvurular) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < basvurular.size(); i++) {
            ArrayList<TriyajKaydi> gecmis = basvurular.get(i).getTriyajGecmisi();
            for (int j = 0; j < gecmis.size(); j++) {
                satirlar.add(gecmis.get(j).dosyaSatirinaCevir());
            }
        }
        return satirlar;
    }

    /**
     * Dosyadaki kayıtları okur ve her birini başvurusunun geçmişine ekler.
     * AKIŞ:
     *   1) her satır bir TriyajKaydi'na çevrilir, protokol numarasıyla başvurusu bulunur ve
     *      geçmişine eklenir; bozuk satır ya da başvurusu olmayan kayıt atlanıp sayılır,
     *   2) sonra her başvurunun son kaydı başvurunun kendi düzeyiyle karşılaştırılır; tutmuyorsa
     *      o başvurunun geçmişi boşaltılır ve çelişki sayılır.
     *
     * @param basvurular önceden okunmuş başvurular
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public void yukle(ArrayList<Basvuru> basvurular) throws VeriDosyasiHatasi {
        ArrayList<String> satirlar = satirlariOku();
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                TriyajKaydi kayit = satirdanKayit(satir);
                basvuruBul(kayit.getProtokolNo(), basvurular).kayitliGecmiseEkle(kayit);
            }
            catch (GecersizVeriHatasi ex) {
                satirAtla(satir, ex.getMessage());
            }
        }
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            TriyajKaydi son = basvuru.getSonTriyajKaydi();
            if (son != null && son.getDuzey() != basvuru.getTriyajKodu()) {
                satirAtla(son.dosyaSatirinaCevir(), "son kayıt, başvurunun şimdiki düzeyiyle çelişiyor; "
                        + "protokol " + basvuru.getProtokolNo() + " geçmişi okunmadı");
                basvuru.kayitliGecmisiTemizle();
            }
        }
    }

    /**
     * Tek satırdan triyaj kaydı üretir; kaydın yapıcısı düzeyi ve öneriyi denetler.
     *
     * @param satir dosyadan okunan satır
     * @return satırdaki kayıt
     * @throws GecersizVeriHatasi alan sayısı ya da bir değer yanlışsa
     */
    private TriyajKaydi satirdanKayit(String satir) throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ALAN_SAYISI);
        int protokolNo = tamSayiOku("Protokol no", alan[0]);
        VitalBulgu vital = VitalBulgu.metindenOlustur(alan[4]);
        return new TriyajKaydi(protokolNo, tarihOku("Zaman", alan[1]), tamSayiOku("Düzey", alan[2]),
                tamSayiOku("Önerilen düzey", alan[3]), vital, alan[5], alan[6], alan[7]);
    }

    /**
     * @param protokolNo aranan protokol numarası
     * @param basvurular önceden okunmuş başvurular
     * @return bulunan başvuru
     * @throws GecersizVeriHatasi başvuru dosyasında bu numara yoksa
     */
    private static Basvuru basvuruBul(int protokolNo, ArrayList<Basvuru> basvurular) throws GecersizVeriHatasi {
        for (int i = 0; i < basvurular.size(); i++) {
            if (basvurular.get(i).getProtokolNo() == protokolNo) {
                return basvurular.get(i);
            }
        }
        throw new GecersizVeriHatasi("Protokol no", String.valueOf(protokolNo), "başvuru dosyasında yok");
    }
}
