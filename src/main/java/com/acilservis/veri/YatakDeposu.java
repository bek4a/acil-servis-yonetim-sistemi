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
 * NEDEN  : Hangi hastanın hangi yatakta olduğu iki dosyada yazar: başvurunun kendi satırında
 *          (durum "gözlemde", yatak no) ve yataklar.txt'de. veriyiKaydet altı dosyayı iki
 *          aşamalı ve birlikte yazar (IkiAsamaliKayit), ama dosya elle düzenlenmiş ya da eski
 *          bir sürümün yarım kaydından kalmış olabilir; yataklar.txt eksik kalabilir. Bu yüzden
 *          asıl kaynak başvurunun kendi kaydıdır: yataklar.txt'de görünmeyen gözlemdeki
 *          başvuru da kendi yatağına yerleştirilir.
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

    /** @return bu deponun dosya adı: "yataklar.txt" */
    @Override
    public String dosyaAdi() {
        return "yataklar.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# yatakNo;protokolNo (yatak boşsa 0)";
    }

    /**
     * Bütün yatakları (boş olanlar da) dosyaya yazar (iki aşamalı yazma).
     *
     * @param yataklar yatak dizisi
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    public void kaydet(Yatak[] yataklar) throws VeriDosyasiHatasi {
        satirlariYaz(satirlaraCevir(yataklar));
    }

    /**
     * Yatakları dosya satırlarına çevirir; dosyaya yazmaz (bkz. IkiAsamaliKayit).
     *
     * @param yataklar yatak dizisi
     * @return her yatak için bir satır
     */
    public ArrayList<String> satirlaraCevir(Yatak[] yataklar) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < yataklar.length; i++) {
            satirEkle(satirlar, yataklar[i]);
        }
        return satirlar;
    }

    /**
     * Verilen sayıda boş yatak oluşturur, sonra dosyada dolu görünen yataklara ilgili
     * başvuruyu yerleştirir. Okunamayan ya da tutarsız satır atlanır ve sayılır.
     * AKIŞ:
     *   1) boş yatak dizisi kurulur,
     *   2) yataklar.txt'deki her satır yerleştirilir; bozuk satır atlanıp sayılır,
     *   3) gözlemde olup hiçbir yatağa yerleşmemiş başvurular kendi kayıtlarındaki yatağa
     *      konur (bkz. gozlemdekileriTamamla).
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
        gozlemdekileriTamamla(yataklar, basvurular);
        return yataklar;
    }

    /**
     * Gözlemde görünen ama yataklar.txt'den hiçbir yatağa yerleşmemiş başvuruları bulur.
     * Kendi kaydındaki yatak boşsa başvuru oraya konur (veri kaybı yoktur, yalnızca konsola
     * yazılır). Yatak numarası sınır dışındaysa ya da yatak başka bir başvuruyla doluysa
     * kayıt tutarsızdır: sayılır ve hasta muayeneye döndürülür; böylece "gözlemde" görünüp
     * hiçbir yatakta olmayan, yataktan da çıkarılamayan bir başvuru kalmaz.
     *
     * @param yataklar   yataklar.txt'den doldurulmuş yatak dizisi
     * @param basvurular önceden okunmuş başvurular
     */
    private void gozlemdekileriTamamla(Yatak[] yataklar, ArrayList<Basvuru> basvurular) {
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            // Gözlemde olmayan ya da zaten bir yatakta duran başvuru atlanır (continue).
            if (basvuru.getDurum() != Durum.GOZLEMDE || yataktaMi(basvuru, yataklar)) {
                continue;
            }
            int yatakNo = basvuru.getYatakNo();
            if (yatakNo >= 1 && yatakNo <= yataklar.length && !yataklar[yatakNo - 1].isDolu()) {
                kendiYataginaKoy(basvuru, yataklar[yatakNo - 1]);
            }
            else {
                muayeneyeDondur(basvuru);
            }
        }
    }

    /**
     * gozlemdekileriTamamla'nın yardımcısı: başvuruyu kendi kaydındaki boş yatağa koyar.
     *
     * @param basvuru gözlemdeki başvuru
     * @param yatak   başvurunun kaydındaki, boş olduğu denetlenmiş yatak
     */
    private void kendiYataginaKoy(Basvuru basvuru, Yatak yatak) {
        try {
            yatak.ata(basvuru);
        }
        catch (YatakDoluHatasi ex) {
            // Yatağın boş olduğu çağıran yerde denetlendi; buraya gelinirse bir program hatası
            // vardır. Yutulmaz, görünür olsun diye kontrolsüz istisna atılır (Slide03 s.11-13).
            throw new IllegalStateException("Boş denetlenen yatak dolu çıktı: " + yatak.getYatakNo(), ex);
        }
        System.out.println(dosyaAdi() + ": " + yatak.getYatakNo() + " numaralı yatak, başvuru dosyasındaki "
                + "kayda göre dolduruldu (protokol " + basvuru.getProtokolNo() + ")");
    }

    /**
     * gozlemdekileriTamamla'nın yardımcısı: yatağı geçersiz ya da dolu olan gözlemdeki hastayı
     * muayeneye döndürür ve tutarsız kaydı atlanan satır olarak sayar.
     *
     * @param basvuru gözlemdeki başvuru
     */
    private void muayeneyeDondur(Basvuru basvuru) {
        int yatakNo = basvuru.getYatakNo();
        try {
            basvuru.gozlemdenCikar();
        }
        catch (GecersizVeriHatasi ex) {
            // Durumun GOZLEMDE olduğu çağıran yerde denetlendi; buraya gelinirse bir program hatası
            // vardır (Slide03 s.11-13).
            throw new IllegalStateException("Gözlemdeki başvuru muayeneye döndürülemedi: protokol "
                    + basvuru.getProtokolNo(), ex);
        }
        satirAtla(basvuru.dosyaSatirinaCevir(), yatakNo + " numaralı yatak geçersiz ya da başka "
                + "başvuruyla dolu; hasta muayeneye döndürüldü");
    }

    /**
     * Başvuru dizideki yataklardan birinde mi bakar.
     *
     * @param basvuru  aranan başvuru
     * @param yataklar yatak dizisi
     * @return bir yatak bu başvurunun kendisini tutuyorsa true
     */
    private static boolean yataktaMi(Basvuru basvuru, Yatak[] yataklar) {
        for (int i = 0; i < yataklar.length; i++) {
            // "==": aynı NESNE mi diye bakılır.
            if (yataklar[i].getBasvuru() == basvuru) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tek satırı okur; yatak doluysa başvuruyu o yatağa koyar.
     * AKIŞ:
     *   1) yatak numarası dizinin sınırları içinde mi bakılır (dizi dışına çıkılmasın),
     *   2) protokol numarası 0 ise yatak boştur, iş biter,
     *   3) başvuru bulunur; gözlemde olmalı ve kendi kaydında da bu yatak yazmalı,
     *   4) başvuru yatağa yerleştirilir; yatak başka bir satırla doldurulmuşsa satır bozuktur.
     *
     * @param satir      dosyadan okunan satır
     * @param yataklar   doldurulan yatak dizisi
     * @param basvurular önceden okunmuş başvurular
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
