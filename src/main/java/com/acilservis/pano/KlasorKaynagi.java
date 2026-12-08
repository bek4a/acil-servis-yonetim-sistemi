package com.acilservis.pano;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Yatak;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.PersonelDeposu;
import com.acilservis.veri.YatakDeposu;
import com.acilservis.yonetim.AcilServisYonetimi;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : KlasorKaynagi.java
 * GÖREVİ : Normal kipteki panonun veri kaynağıdır. JavaFX uygulamasının yazdığı veri
 *          klasörünü YALNIZCA OKUR; hiçbir dosyaya yazmaz. Dosyalar değişmediyse yeniden
 *          okumaz, yalnızca bekleme sürelerini yeni ana göre hesaplar.
 * KAVRAM : Arayüzü uygulama -> "implements VeriKaynagi"; arayüzdeki iki metodun
 *          gövdesi burada yazılır (@Override)                          Slide04 s.17-22
 * KAVRAM : File sınıfının exists() ve lastModified() metotları         Slide03 s.43-46
 * KAVRAM : Dinamik bağlama -> depolar dizisindeki her eleman farklı bir alt sınıftır;
 *          getDosya() içindeki dosyaAdi() her birinde kendi gövdesini çalıştırır  Slide02 s.30-33
 * İLİŞKİ : veri paketindeki depolar (HastaDeposu, PersonelDeposu, BasvuruDeposu, YatakDeposu);
 *          PanoVerisi (okunanlardan üretilir); BeklemePanosu (bu nesneyi kullanır).
 * NEDEN  : Okuma için AcilServisYonetimi değil, depo sınıfları doğrudan kullanıldı. İkisi
 *          de çekirdektir ama AcilServisYonetimi.veriyiYukle() okurken işlem günlüğüne
 *          satır yazar, personel dosyası yoksa varsayılan personeli oluşturup dosyalara
 *          yazar; listeleri görmek için de oturum açmak gerekir, oturum açmak da günlüğe
 *          yazar. Pano bu kipte dosyalara hiç dokunmamalıdır. Depoların yukle() metotları
 *          ise yalnızca okur; dört satırla aynı sırada (personel, hasta, başvuru, yatak) çağrılır.
 * NEDEN  : Dosyaların son değiştirilme zamanına bakılır: değişmediyse okuma yapılmaz.
 *          Zaman, okumadan ÖNCE alınır; JavaFX uygulaması o sırada dosya yazıyorsa yazma
 *          bitince zaman yine değişir ve bir sonraki turda dosyalar yeniden okunur.
 */
public class KlasorKaynagi implements VeriKaynagi {

    private File veriKlasoru;

    private PersonelDeposu personelDeposu;
    private HastaDeposu hastaDeposu;
    private BasvuruDeposu basvuruDeposu;
    private YatakDeposu yatakDeposu;

    /** Son okunan başvurular ve yataklar; dosyalar değişmedikçe bunlar kullanılır. */
    private ArrayList<Basvuru> basvurular = new ArrayList<Basvuru>();
    private Yatak[] yataklar = new Yatak[0];

    /** Son okumadaki en yeni dosya zamanı; -1: henüz hiç okunmadı. */
    private long sonOkunanZaman = -1;

    /** Bu nesne oluşturulduğundan beri dosyaların kaç kez okunduğu (sınama ve alt satır için). */
    private int okumaSayisi = 0;

    /**
     * @param veriKlasoru JavaFX uygulamasının veri klasörü (varsayılanı "veri")
     */
    public KlasorKaynagi(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
        personelDeposu = new PersonelDeposu(veriKlasoru);
        hastaDeposu = new HastaDeposu(veriKlasoru);
        basvuruDeposu = new BasvuruDeposu(veriKlasoru);
        yatakDeposu = new YatakDeposu(veriKlasoru);
    }

    /**
     * Dosyalar son okumadan beri değiştiyse yeniden okur, sonra panonun verisini hazırlar.
     * AKIŞ:
     *   1) dört dosyanın en yeni değiştirilme zamanı alınır,
     *   2) bu zaman son okunandan farklıysa dosyalar okunur (bkz. dosyalariOku),
     *   3) okuma başarılı olduysa zaman saklanır; başarısızsa saklanmaz, bir sonraki
     *      turda yeniden denenir ve eski veri ekranda kalır,
     *   4) eldeki başvurulardan ve yataklardan PanoVerisi üretilir.
     *
     * @param simdi bekleme sürelerinin hesaplanacağı an
     * @return panonun göstereceği veri
     * @throws VeriDosyasiHatasi dosyalardan biri var ama okunamıyorsa
     */
    @Override
    public PanoVerisi panoVerisiVer(Date simdi) throws VeriDosyasiHatasi {
        long zaman = enYeniDosyaZamani();
        if (zaman != sonOkunanZaman) {
            dosyalariOku();
            sonOkunanZaman = zaman;
        }
        return new PanoVerisi(basvurular, yataklar, simdi);
    }

    /**
     * Dört dosyayı yalnızca okur. Sıra önemlidir: başvurular hasta ve personel listesine,
     * yataklar başvurulara bağlanır. Okunanlar ancak dördü de okunursa alanlara atanır.
     *
     * @throws VeriDosyasiHatasi dosyalardan biri var ama okunamıyorsa
     */
    private void dosyalariOku() throws VeriDosyasiHatasi {
        ArrayList<Personel> personel = personelDeposu.yukle();
        ArrayList<Hasta> hastalar = hastaDeposu.yukle();
        ArrayList<Basvuru> okunanBasvurular = basvuruDeposu.yukle(hastalar, personel);
        Yatak[] okunanYataklar = yatakDeposu.yukle(AcilServisYonetimi.YATAK_SAYISI, okunanBasvurular);
        basvurular = okunanBasvurular;
        yataklar = okunanYataklar;
        okumaSayisi++;
    }

    /**
     * Dört veri dosyasının en yeni değiştirilme zamanını verir.
     *
     * @return milisaniye olarak en yeni zaman; dosyaların hiçbiri yoksa 0
     */
    public long enYeniDosyaZamani() {
        DosyaDeposu[] depolar = {personelDeposu, hastaDeposu, basvuruDeposu, yatakDeposu};
        long enYeni = 0;
        for (int i = 0; i < depolar.length; i++) {
            File dosya = depolar[i].getDosya();
            // lastModified(): 1970'ten bu yana milisaniye; dosya yoksa 0 döner.
            if (dosya.exists() && dosya.lastModified() > enYeni) {
                enYeni = dosya.lastModified();
            }
        }
        return enYeni;
    }

    /** @return dosyaların kaç kez okunduğu */
    public int getOkumaSayisi() {
        return okumaSayisi;
    }

    /** @return okunan veri klasörü */
    public File getVeriKlasoru() {
        return veriKlasoru;
    }

    /** @return panonun alt satırında gösterilecek açıklama */
    @Override
    public String aciklama() {
        return "Veri klasörü (salt okunur): " + veriKlasoru.getAbsolutePath();
    }
}
