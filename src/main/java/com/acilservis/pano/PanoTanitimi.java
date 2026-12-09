package com.acilservis.pano;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.veri.AyarDeposu;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.IslemGunlugu;
import com.acilservis.veri.PersonelDeposu;
import com.acilservis.veri.TriyajGecmisiDeposu;
import com.acilservis.veri.YatakDeposu;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.OrnekVeriUretici;

import java.io.File;
import java.util.Date;
import java.util.Random;

/*
 * DOSYA  : PanoTanitimi.java
 * GÖREVİ : Tanıtım kipindeki panonun veri kaynağıdır. Kendi veri klasörüyle kendi
 *          AcilServisYonetimi nesnesini çalıştırır; ziyaretçinin düğmelerle yaptığı
 *          işleri (hasta ekle, örnek hasta ekle, sıradakini çağır, sıfırla) çekirdeğe yaptırır.
 *          Pencereyle ilgili hiçbir şey içermez; sınama bu sınıfı pencere açmadan kullanır.
 * KAVRAM : Arayüzü uygulama -> "implements VeriKaynagi"                 Slide04 s.17-22
 * KAVRAM : Random sınıfı -> rastgele şikâyet ve triyaj düzeyi           Slide01 s.38-39
 * KAVRAM : throws ile istisnayı çağırana bırakma; pano yakalayıp mesajı gösterir  Slide03 s.15
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                           Slide01 s.62-66
 * İLİŞKİ : AcilServisYonetimi (bütün işlemler onun metotlarıyla yapılır), OrnekVeriUretici,
 *          PanoVerisi, BeklemePanosu (düğmelerin dinleyicileri bu sınıfı çağırır).
 * NEDEN  : İçeride ilk açılıştaki üç varsayılan personelle oturum açılır. Her işlemi
 *          yetkisi olan rol yapar: kaydı kayıt görevlisi (gokhan), triyajı hemşire (isil),
 *          çağırmayı ve örnek veriyi yönetici doktor (elif). Böylece çekirdeğin yetki
 *          denetimi tanıtımda da atlanmaz.
 * NEDEN  : Tanıtımda triyaj düzeyini içerideki hemşire hesabı verir: elle eklenen hastaya
 *          rastgele, örnek hastaya ölçümlerden gelen ÖNERİ. Gerçek kullanımda öneri yalnızca
 *          bir öneridir; düzeyi hemşire seçer (Tebliğ madde 8).
 * NEDEN  : Klasör, çalıştırırken verilir. Tarayıcıda CheerpJ ile çalışırken yalnızca
 *          /files/ altı yazılabilir ve kalıcıdır; bu yüzden ör. /files/acil-veri verilir.
 * NEDEN  : Tarayıcıda sayfa yenilenince ya da kapatılınca Java da birden biter; pencerenin
 *          windowClosing olayı hiç gelmez, kapat() çağrılmaz ve veri.kilit klasörde kalır.
 *          Kilit taze göründüğü için sonraki açılış "başka bir programda açık" diye reddedilirdi
 *          (sitede denenip görüldü). Bu yüzden tarayıcı kipinde (setOncekiKilidiKaldir(true),
 *          BeklemePanosu "tarayici" argümanı) açılışta bulunan kilit önceki sayfadan kalmış
 *          sayılır ve silinir. Tanıtım klasörü tek ziyaretçinin tarayıcısındadır. Aynı
 *          ziyaretçinin hâlâ açık ikinci bir sekmesi varsa onun sonraki kaydını çekirdeğin
 *          VeriKilidi.denetle'si reddeder; iki sekme birbirinin kaydını silmez. Masaüstünde
 *          bu kip kullanılmaz; kilit kuralı orada değişmez.
 */
public class PanoTanitimi implements VeriKaynagi {

    /** İçeride kullanılan varsayılan personelin kullanıcı adları ve ilk şifresi. */
    public static final String KAYIT_GOREVLISI = "gokhan";
    public static final String HEMSIRE = "isil";
    public static final String DOKTOR = "elif";
    public static final String SIFRE = "1234";

    /** Tanıtım ilk açıldığında (ya da sıfırlanınca) eklenen örnek başvuru sayıları. */
    public static final int ILK_ASAMALI_ORNEK = 10;
    public static final int ILK_BEKLEYEN_ORNEK = 9;

    /** Ziyaretçinin eklediği hastaya rastgele verilen şikâyetler (uydurma). */
    private static final String[] SIKAYETLER = {
            "Baş ağrısı", "Karın ağrısı", "Yüksek ateş", "Boğaz ağrısı", "Bilek burkulması",
            "Öksürük", "Baş dönmesi", "Kesik yarası", "Sırt ağrısı", "Bulantı"
    };

    private File veriKlasoru;
    private AcilServisYonetimi yonetim;
    private OrnekVeriUretici uretici;
    private Random rastgele;
    /** true ise (tarayıcı kipi) açılışta klasörde bulunan veri kilidi önceki sayfanın sayılır ve silinir. */
    private boolean oncekiKilidiKaldir;

    /**
     * Her çalıştırmada farklı rastgele veriyle çalışan tanıtım.
     *
     * @param veriKlasoru tanıtımın kendi veri klasörü (ör. geçici klasör ya da /files/acil-veri)
     */
    public PanoTanitimi(File veriKlasoru) {
        this(veriKlasoru, System.currentTimeMillis());
    }

    /**
     * Aynı tohumla her seferinde aynı rastgele değerleri üreten tanıtım (sınama için).
     *
     * @param veriKlasoru tanıtımın kendi veri klasörü
     * @param tohum       Random ve OrnekVeriUretici nesnelerinin başlangıç değeri
     */
    public PanoTanitimi(File veriKlasoru, long tohum) {
        this.veriKlasoru = veriKlasoru;
        this.yonetim = new AcilServisYonetimi(veriKlasoru);
        this.uretici = new OrnekVeriUretici(tohum);
        this.rastgele = new Random(tohum);
    }

    /**
     * Tanıtımı hazırlar.
     * AKIŞ:
     *   1) klasör, JavaFX uygulamasının asıl "veri" klasörüyse durulur (Sıfırla onu silerdi),
     *   2) AcilServisYonetimi.veriyiYukle() dosyaları okur; ilk açılışta varsayılan personeli yazar,
     *   3) hiç hasta yoksa örnek başvurular eklenir; pano boş açılmaz.
     *
     * @throws GecersizVeriHatasi klasör uygulamanın asıl veri klasörüyse
     * @throws AcilServisHatasi   dosyalar okunamaz ya da yazılamazsa
     */
    public void baslat() throws AcilServisHatasi {
        File asilKlasor = new File(AcilServisYonetimi.VARSAYILAN_KLASOR).getAbsoluteFile();
        if (veriKlasoru.getAbsoluteFile().equals(asilKlasor)) {
            throw new GecersizVeriHatasi("Tanıtım klasörü", veriKlasoru.getPath(),
                    "uygulamanın asıl veri klasörü tanıtımda kullanılamaz");
        }
        if (oncekiKilidiKaldir) {
            oncekiSayfaninKilidiniKaldir();
        }
        yonetim.veriyiYukle();
        oturumAc(DOKTOR);
        if (yonetim.getHastaListesi().isEmpty()) {
            baslangicVerisiEkle();
        }
    }

    /**
     * Ziyaretçinin yazdığı adla yeni hasta kaydeder ve triyajını yapar.
     * AKIŞ:
     *   1) yazı son boşluktan ad ve soyada ayrılır ("Ayşe Nur Yılmaz" -> "Ayşe Nur" + "Yılmaz"),
     *   2) denetim haneleri doğru, rastgele bir T.C. numarası üretilir (OrnekVeriUretici),
     *   3) kayıt görevlisi oturumuyla hastaKaydet çağrılır (ad ve soyadı Kisi sınıfı denetler),
     *   4) hemşire oturumuyla rastgele bir düzeyle triyajYap çağrılır.
     *
     * @param adSoyad metin alanına yazılan ad ve soyad
     * @return açılan başvuru
     * @throws GecersizVeriHatasi ad soyad boşsa, tek sözcükse ya da kurala uymuyorsa
     * @throws AcilServisHatasi   kayıt dosyaya yazılamazsa
     */
    public Basvuru hastaEkle(String adSoyad) throws AcilServisHatasi {
        String temiz = "";
        if (adSoyad != null) {
            temiz = adSoyad.trim();
        }
        if (temiz.isEmpty()) {
            throw new GecersizVeriHatasi("Ad soyad", temiz, "boş olamaz; ör. Ayşe Yılmaz");
        }
        int sonBosluk = temiz.lastIndexOf(' ');
        if (sonBosluk < 0) {
            throw new GecersizVeriHatasi("Ad soyad", temiz, "ad ile soyadın arasında boşluk olmalı");
        }
        String ad = temiz.substring(0, sonBosluk).trim();
        String soyad = temiz.substring(sonBosluk + 1);
        String sikayet = SIKAYETLER[rastgele.nextInt(SIKAYETLER.length)];

        oturumAc(KAYIT_GOREVLISI);
        Basvuru basvuru = yonetim.hastaKaydet(uretici.tcNoUret(), ad, soyad, sikayet, Basvuru.AYAKTAN);
        // Ayaktan gelen hastaya beş düzeyin hepsi verilebilir; nextInt(5) 0-4 verir, 1 eklenir.
        int kod = rastgele.nextInt(Triyaj.YESIL) + 1;
        oturumAc(HEMSIRE);
        yonetim.triyajYap(basvuru.getProtokolNo(), kod, null);
        return basvuru;
    }

    /**
     * Uydurma bir hasta ekler; triyajı, ölçülen değerlerden gelen öneriyle yapılır.
     *
     * @return eklenen başvuru
     * @throws AcilServisHatasi üretilen T.C. numarası kayıtlıysa ya da dosyaya yazılamazsa
     */
    public Basvuru ornekHastaEkle() throws AcilServisHatasi {
        return ornekBasvuruEkle(0, true);
    }

    /**
     * Muayene sırasındaki ilk hastayı doktor oturumuyla muayeneye çağırır.
     *
     * @return muayeneye alınan başvuru
     * @throws AcilServisHatasi sırada bekleyen yoksa (KayitBulunamadiHatasi) ya da dosyaya yazılamazsa
     */
    public Basvuru siradakiniCagir() throws AcilServisHatasi {
        oturumAc(DOKTOR);
        return yonetim.siradakiHastayiCagir();
    }

    /**
     * Tanıtımı ilk haline döndürür.
     * AKIŞ:
     *   1) eski AcilServisYonetimi kapatılır (veri kilidi bırakılır),
     *   2) tanıtım klasöründeki altı veri dosyası ve işlem günlüğü silinir (yedek klasörlerine
     *      dokunulmaz); triyaj geçmişi de silinir, yoksa eski protokol numaralı kayıtlar kalırdı,
     *   3) yeni bir AcilServisYonetimi oluşturulur; eski nesnedeki oturum ve geri alma kayıtları gider,
     *   4) baslat() kilidi yeniden alır, varsayılan personeli ve örnek başvuruları yeniden oluşturur.
     *
     * @throws VeriDosyasiHatasi bir dosya silinemezse
     * @throws AcilServisHatasi  yeniden başlatma başarısız olursa
     */
    public void sifirla() throws AcilServisHatasi {
        yonetim.kapat();
        DosyaDeposu[] depolar = {new HastaDeposu(veriKlasoru), new PersonelDeposu(veriKlasoru),
                new BasvuruDeposu(veriKlasoru), new TriyajGecmisiDeposu(veriKlasoru), new YatakDeposu(veriKlasoru),
                new AyarDeposu(veriKlasoru), new IslemGunlugu(veriKlasoru)};
        for (int i = 0; i < depolar.length; i++) {
            File dosya = depolar[i].getDosya();
            // delete(): silinirse true döner (Slide03 s.44); dosya yoksa silinecek bir şey de yoktur.
            if (dosya.exists() && !dosya.delete()) {
                throw new VeriDosyasiHatasi(dosya.getName(), "tanıtım sıfırlanırken silinemedi", null);
            }
        }
        yonetim = new AcilServisYonetimi(veriKlasoru);
        baslat();
    }

    /**
     * Verileri dosyaya yazar (pencere kapanırken çağrılır).
     *
     * @throws VeriDosyasiHatasi dosyalar yazılamazsa
     */
    public void kaydet() throws VeriDosyasiHatasi {
        yonetim.veriyiKaydet();
    }

    /**
     * Tanıtımı kapatır: oturum kapanır, veri kilidi bırakılır (pencere kapanırken, kaydet'ten
     * sonra çağrılır). Kapattıktan sonra yeniden kullanmak için baslat() çağrılır.
     */
    public void kapat() {
        yonetim.kapat();
    }

    /**
     * Masaüstünde Java kapanırken (konsolda Ctrl+C, IntelliJ'in Stop düğmesi) veri kilidini
     * bırakacak kancayı kaydeder; pencere kapatılınca kilidi zaten windowClosing bırakır.
     * Tarayıcıda çağrılmaz: orada açılıştaki kilit kuralı (setOncekiKilidiKaldir) iş görür.
     */
    public void kapanisKancasiKaydet() {
        Runtime.getRuntime().addShutdownHook(new KapanisKancasi());
    }

    /**
     * Java kapanırken çalışan iş parçacığı: kilit hâlâ bu tanıtımdaysa bırakır.
     * SLAYT DIŞI: Thread ve Runtime.addShutdownHook; nedeni AcilServisUygulamasi.KapanisKancasi'nda.
     * İç sınıf olduğu için dış sınıfın yonetim alanını doğrudan kullanır (Slide05 s.18-22).
     */
    private class KapanisKancasi extends Thread {

        /** Kilit bu tanıtımdaysa (pencere kapatılmadan durdurulduysa) bırakır. */
        @Override
        public void run() {
            if (yonetim.isYazmayaAcik()) {
                yonetim.kapat();
            }
        }
    }

    /**
     * Açık başvurulardan ve yataklardan panonun verisini hazırlar.
     *
     * @param simdi bekleme sürelerinin hesaplanacağı an
     * @return panonun göstereceği veri
     * @throws AcilServisHatasi oturum açılamazsa (klasördeki personel değiştirilmişse)
     */
    @Override
    public PanoVerisi panoVerisiVer(Date simdi) throws AcilServisHatasi {
        // Listeyi görmek için oturum gerekir; bir işlem yarıda kaldıysa yeniden açılır.
        if (yonetim.getAktifPersonel() == null) {
            oturumAc(DOKTOR);
        }
        return new PanoVerisi(yonetim.listele(), yonetim.getYataklar(), simdi);
    }

    /** @return panonun alt satırında gösterilecek açıklama */
    @Override
    public String aciklama() {
        return "Tanıtım kipi, veri klasörü: " + veriKlasoru.getAbsolutePath();
    }

    /** @return tanıtımın veri klasörü */
    public File getVeriKlasoru() {
        return veriKlasoru;
    }

    /**
     * Tarayıcı kipini açar ya da kapatır (bkz. dosya başındaki NEDEN). baslat()'tan önce çağrılır.
     *
     * @param kaldir true ise açılışta bulunan veri kilidi önceki sayfadan kalmış sayılır ve silinir
     */
    public void setOncekiKilidiKaldir(boolean kaldir) {
        this.oncekiKilidiKaldir = kaldir;
    }

    /**
     * Tarayıcı kipinde, önceki sayfadan kalan veri kilidini siler.
     *
     * @throws VeriDosyasiHatasi kilit dosyası silinemezse
     */
    private void oncekiSayfaninKilidiniKaldir() throws VeriDosyasiHatasi {
        File kilit = yonetim.getKilitDosyasi();
        if (kilit.exists()) {
            if (!kilit.delete()) {
                throw new VeriDosyasiHatasi(kilit.getName(), "önceki sayfadan kalan veri kilidi silinemedi", null);
            }
            System.out.println("Tanıtım: önceki sayfadan kalan veri kilidi kaldırıldı.");
        }
    }

    /**
     * Varsayılan personelden biriyle oturum açar.
     *
     * @param kullaniciAdi gokhan, isil ya da elif
     * @throws AcilServisHatasi kullanıcı adı ya da şifre tutmazsa (klasördeki personel değiştirilmişse)
     */
    private void oturumAc(String kullaniciAdi) throws AcilServisHatasi {
        yonetim.girisYap(kullaniciAdi, SIFRE);
    }

    /**
     * Tanıtım boş açılmasın diye örnek başvurular ekler: birkaçı farklı aşamalarda
     * (muayenede, gözlemde, taburcu), çoğu ise son bir buçuk saat içinde gelmiş ve bekliyor.
     *
     * @throws AcilServisHatasi dosyaya yazılamazsa
     */
    private void baslangicVerisiEkle() throws AcilServisHatasi {
        oturumAc(DOKTOR);
        uretici.sistemiDoldur(yonetim, ILK_ASAMALI_ORNEK);
        for (int i = 0; i < ILK_BEKLEYEN_ORNEK; i++) {
            // İlk eklenen en önce gelmiş olsun: 95, 86, 77 ... dakika önce (birkaç dakika oynayarak).
            int dakikaOnce = 95 - i * 9 + rastgele.nextInt(5);
            // Her dördüncü hasta triyaj bekliyor olarak kalır.
            boolean triyajYapilsin = i % 4 != 3;
            try {
                ornekBasvuruEkle(dakikaOnce, triyajYapilsin);
            }
            catch (GecersizVeriHatasi ex) {
                // Rastgele T.C. numarası kayıtlı bir hastaya denk geldiyse bu hasta atlanır.
                System.out.println("Tanıtım: örnek hasta eklenmedi: " + ex.getMessage());
            }
        }
    }

    /**
     * Uydurma bir başvuruyu sisteme ekler ve istenirse triyajını yapar.
     * AKIŞ:
     *   1) OrnekVeriUretici hasta ve başvuru üretir (protokol numarası sayaçtan gelir),
     *   2) dakikaOnce 0'dan büyükse aynı protokol numarasıyla, geliş zamanı geçmişte olan
     *      bir kopya kurulur (dosyadan okurken kullanılan yapıcıyla),
     *   3) yönetici doktor oturumuyla ornekBasvuruEkle çağrılır,
     *   4) istenirse hemşire oturumuyla ölçüm alınır, triyajOner'in önerisi uygulanır; öneri
     *      yoksa (ölçümler hiçbir kurala uymuyorsa) örnek veri için Yeşil seçilir; ambulansla
     *      gelen hasta kırmızı ya da sarı alana alınır, yeşil verilmez (Tebliğ madde 8/5), örnek
     *      veride bu durumda Sarı kategori 2 seçilir (proje varsayımı: madde kategori söylemez).
     *
     * @param dakikaOnce     hastanın kaç dakika önce geldiği (0: şimdi)
     * @param triyajYapilsin false ise başvuru triyaj bekliyor olarak kalır
     * @return eklenen başvuru
     * @throws AcilServisHatasi T.C. numarası kayıtlıysa ya da dosyaya yazılamazsa
     */
    private Basvuru ornekBasvuruEkle(int dakikaOnce, boolean triyajYapilsin) throws AcilServisHatasi {
        Basvuru basvuru = uretici.basvuruUret();
        if (dakikaOnce > 0) {
            Date gelis = new Date(System.currentTimeMillis() - dakikaOnce * 60000L);
            basvuru = new Basvuru(basvuru.getProtokolNo(), basvuru.getHasta(), gelis,
                    basvuru.getSikayet(), basvuru.getGelisSekli());
        }
        oturumAc(DOKTOR);
        yonetim.ornekBasvuruEkle(basvuru);
        if (triyajYapilsin) {
            VitalBulgu vital = uretici.vitalBulguUret();
            // Öneri yoksa düzeyi örnek veri seçer (gerçek kullanımda personel seçer).
            int kod = OrnekVeriUretici.ornekTriyajKodu(vital, basvuru.getGelisSekli());
            oturumAc(HEMSIRE);
            yonetim.triyajYap(basvuru.getProtokolNo(), kod, vital);
        }
        return basvuru;
    }
}
