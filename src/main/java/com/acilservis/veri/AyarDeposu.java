package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Ayarlar;
import com.acilservis.model.Kaydedilebilir;

import java.io.File;
import java.util.ArrayList;

/*
 * DOSYA  : AyarDeposu.java
 * GÖREVİ : Yerel ayarları ayarlar.txt dosyasına "anahtar;değer" satırları olarak yazar ve
 *          geri okur. Dosya yoksa (ilk açılış, eski veri klasörü) varsayılan ayarlar kullanılır.
 *          Satır: anahtar;değer   ör. uzunBeklemeEsigiDakika;120  ya da  saklananYedekSayisi;10
 * KAVRAM : Kalıtım, soyut metotları override etme                        Slide02 s.21-23, Slide04 s.4-10
 * KAVRAM : switch yerine if-else ile metin karşılaştırma (equals)         Slide02 s.41-42
 * İLİŞKİ : DosyaDeposu (üst sınıf); Ayarlar (okunan ve yazılan nesne).
 * NEDEN  : Her ayar kendi satırındadır: ileride ayar eklendiğinde eski dosya yine okunur
 *          (eksik anahtar varsayılanını korur); bilinmeyen anahtar atlanıp sayılır.
 */
public class AyarDeposu extends DosyaDeposu {

    /** Bir satırdaki alan sayısı. */
    private static final int ALAN_SAYISI = 2;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public AyarDeposu(File veriKlasoru) {
        super(veriKlasoru);
    }

    /** @return bu deponun dosya adı: "ayarlar.txt" */
    @Override
    public String dosyaAdi() {
        return "ayarlar.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# anahtar;deger (yerel ayarlar; Tebliğ'den gelmez, proje varsayımı)";
    }

    /**
     * Ayarları dosya satırlarına çevirir; dosyaya yazmaz (bkz. IkiAsamaliKayit).
     *
     * @param ayarlar yazılacak ayarlar
     * @return her ayar için bir satır
     */
    public ArrayList<String> satirlaraCevir(Ayarlar ayarlar) {
        ArrayList<String> satirlar = new ArrayList<String>();
        satirlar.add(Ayarlar.UZUN_BEKLEME_ANAHTARI + Kaydedilebilir.AYRAC + ayarlar.getUzunBeklemeEsigiDakika());
        satirlar.add(Ayarlar.YEDEK_SAYISI_ANAHTARI + Kaydedilebilir.AYRAC + ayarlar.getSaklananYedekSayisi());
        return satirlar;
    }

    /**
     * Dosyadaki ayarları okur. Okunamayan ya da bilinmeyen satır atlanır ve sayılır; o ayar
     * varsayılan değerinde kalır.
     *
     * @return okunan ayarlar; dosya yoksa varsayılanlar
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public Ayarlar yukle() throws VeriDosyasiHatasi {
        Ayarlar ayarlar = new Ayarlar();
        ArrayList<String> satirlar = satirlariOku();
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                String[] alan = alanlaraAyir(satir, ALAN_SAYISI);
                if (alan[0].equals(Ayarlar.UZUN_BEKLEME_ANAHTARI)) {
                    ayarlar.setUzunBeklemeEsigiDakika(tamSayiOku("Uzun bekleme eşiği", alan[1]));
                }
                else if (alan[0].equals(Ayarlar.YEDEK_SAYISI_ANAHTARI)) {
                    ayarlar.setSaklananYedekSayisi(tamSayiOku("Saklanan yedek sayısı", alan[1]));
                }
                else {
                    throw new GecersizVeriHatasi("Anahtar", alan[0], "tanınmayan ayar");
                }
            }
            catch (GecersizVeriHatasi ex) {
                satirAtla(satir, ex.getMessage());
            }
        }
        return ayarlar;
    }
}
