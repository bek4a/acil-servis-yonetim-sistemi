package com.acilservis.pano;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Yatak;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.IkiAsamaliKayit;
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
 * NEDEN  : Yazıcı programın veri kilidine (veri.kilit) bakılmaz ve yarım kalmış kayıt dosyaları
 *          (.yeni, .eski, kayit.onay) hiç değiştirilmez; onları yalnızca yazmak için açan program
 *          çözer. Ama bu dosyalardan biri klasörde görünüyorsa JavaFX uygulaması tam o anda
 *          kaydediyordur: dosyalar yarı yarıya yerine konmuş olabilir. O turda okuma ertelenir,
 *          ekranda önceki veri kalır (kaydetmenin ortasında okumak eksik liste ve "satır atlandı"
 *          uyarısı veriyordu). Yazıcı program kayıt sırasında kapanırsa bu dosyalar kalabilir; o
 *          zaman pano sonsuza kadar beklemesin diye en çok EN_FAZLA_ERTELEME tur ertelenir.
 * NEDEN  : Veri sorunları gizlenmez. Klasör yoksa (yanlış yol, yanlış çalışma klasörü) ya da
 *          personel dosyası var ama içinden kimse okunamıyorsa (o zaman doktora bağlı bütün
 *          başvurular da atlanır) VeriDosyasiHatasi atılır; AcilServisYonetimi.veriyiYukle de
 *          ikinci durumda aynı hatayı atar. Atlanan bozuk satırların sayısı PanoVerisi'ne
 *          yazılır; pano bunu durum satırında kırmızıyla gösterir.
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

    /** Kayıt sürerken okumanın en çok kaç tur (5 saniyelik) erteleneceği (proje varsayımı). */
    public static final int EN_FAZLA_ERTELEME = 3;

    /** Üst üste kaç turdur okumanın ertelendiği. */
    private int ertelenenTur = 0;

    /** Son okumada dört dosyada atlanan bozuk satırların toplamı. */
    private int atlananSatirSayisi = 0;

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
     *   2) bu zaman son okunandan farklıysa dosyalar okunur (bkz. dosyalariOku); JavaFX uygulaması
     *      tam o anda kaydediyorsa (kayitSuruyorMu) ve elde önceki veri varsa okuma bu tur ertelenir,
     *   3) okuma başarılı olduysa zaman saklanır; başarısızsa saklanmaz, bir sonraki
     *      turda yeniden denenir ve eski veri ekranda kalır,
     *   4) eldeki başvurulardan ve yataklardan PanoVerisi üretilir; atlanan satır sayısı
     *      da ona yazılır.
     *
     * @param simdi bekleme sürelerinin hesaplanacağı an
     * @return panonun göstereceği veri
     * @throws VeriDosyasiHatasi veri klasörü yoksa, dosyalardan biri var ama okunamıyorsa ya da
     *                           personel dosyasından hiç personel okunamadıysa
     */
    @Override
    public PanoVerisi panoVerisiVer(Date simdi) throws VeriDosyasiHatasi {
        long zaman = enYeniDosyaZamani();
        if (zaman != sonOkunanZaman) {
            if (sonOkunanZaman != -1 && kayitSuruyorMu() && ertelenenTur < EN_FAZLA_ERTELEME) {
                ertelenenTur++;
            }
            else {
                dosyalariOku();
                sonOkunanZaman = zaman;
                ertelenenTur = 0;
            }
        }
        PanoVerisi veri = new PanoVerisi(basvurular, yataklar, simdi);
        veri.setAtlananSatirSayisi(atlananSatirSayisi);
        return veri;
    }

    /**
     * Dört dosyayı yalnızca okur. Sıra önemlidir: başvurular hasta ve personel listesine,
     * yataklar başvurulara bağlanır. Okunanlar ancak dördü de okunursa alanlara atanır.
     *
     * @throws VeriDosyasiHatasi veri klasörü yoksa, dosyalardan biri var ama okunamıyorsa ya da
     *                           personel dosyasından hiç personel okunamadıysa
     */
    private void dosyalariOku() throws VeriDosyasiHatasi {
        // isDirectory(): yol var ve bir klasörse true (Slide03 s.43-46'daki File metotları).
        if (!veriKlasoru.isDirectory()) {
            throw new VeriDosyasiHatasi(veriKlasoru.getAbsolutePath(), "veri klasörü bulunamadı", null);
        }
        ArrayList<Personel> personel = personelDeposu.yukle();
        if (personel.isEmpty() && personelDeposu.getDosya().exists()) {
            throw new VeriDosyasiHatasi(personelDeposu.dosyaAdi(),
                    "dosya var ama içinden hiç personel okunamadı; dosya elle düzeltilmeli", null);
        }
        ArrayList<Hasta> hastalar = hastaDeposu.yukle();
        ArrayList<Basvuru> okunanBasvurular = basvuruDeposu.yukle(hastalar, personel);
        Yatak[] okunanYataklar = yatakDeposu.yukle(AcilServisYonetimi.YATAK_SAYISI, okunanBasvurular);
        basvurular = okunanBasvurular;
        yataklar = okunanYataklar;
        atlananSatirSayisi = personelDeposu.getAtlananSatirSayisi() + hastaDeposu.getAtlananSatirSayisi()
                + basvuruDeposu.getAtlananSatirSayisi() + yatakDeposu.getAtlananSatirSayisi();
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

    /**
     * Klasörde kaydın ara dosyalarından biri var mı diye bakar: "kayit.onay" ya da dört veri
     * dosyasından birinin ".yeni" / ".eski" kopyası. Varsa yazıcı program tam o anda kaydediyordur
     * (bkz. IkiAsamaliKayit). Pano bu dosyalara yalnızca exists() ile bakar, dokunmaz.
     *
     * @return kayıt sürüyor görünüyorsa true
     */
    public boolean kayitSuruyorMu() {
        if (new File(veriKlasoru, IkiAsamaliKayit.ONAY_DOSYASI_ADI).exists()) {
            return true;
        }
        DosyaDeposu[] depolar = {personelDeposu, hastaDeposu, basvuruDeposu, yatakDeposu};
        for (int i = 0; i < depolar.length; i++) {
            String yol = depolar[i].getDosya().getPath();
            if (new File(yol + IkiAsamaliKayit.YENI_EKI).exists() || new File(yol + IkiAsamaliKayit.ESKI_EKI).exists()) {
                return true;
            }
        }
        return false;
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
