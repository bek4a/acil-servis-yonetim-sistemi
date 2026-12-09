package com.acilservis.yonetim;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Ayarlar;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Yatak;
import com.acilservis.veri.AyarDeposu;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.IkiAsamaliKayit;
import com.acilservis.veri.IslemGunlugu;
import com.acilservis.veri.PersonelDeposu;
import com.acilservis.veri.TriyajGecmisiDeposu;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.veri.YatakDeposu;
import com.acilservis.veri.YedekBilgisi;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : VeriDosyalari.java
 * GÖREVİ : Veri klasöründeki yedi dosyanın (altı veri dosyası ve işlem günlüğü) bütün disk
 *          işlerini bir arada yürütür: kilidi alır ve bırakır, yarım kalan kaydı tamamlar,
 *          dosyaları doğru sırayla okur, altısını birlikte kaydeder, yedek alır, listeler ve geri
 *          yükler. Bellekteki listeleri tutmaz; onları AcilServisYonetimi tutar.
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> disk işi yönetim sınıfından ayrıldı;
 *          depolar, kilit ve yedekleyici bu sınıfın alanlarıdır          Slide04 s.39-40
 * KAVRAM : Çok biçimlilik -> DosyaDeposu[] dizisindeki her eleman farklı bir alt sınıftır
 *                                                                        Slide02 s.29-33
 * KAVRAM : İç sınıf -> OkunanVeri, bir okumanın sonucunu tek nesnede taşır   Slide05 s.18-22
 * KAVRAM : finally -> deneme okumasından sonra sayaçlar her durumda geri alınır  Slide03 s.24
 * İLİŞKİ : AcilServisYonetimi (tek kullanıcısı); veri paketi: depolar, IslemGunlugu,
 *          IkiAsamaliKayit, VeriKilidi, VeriYedekleyici, YedekBilgisi.
 * NEDEN  : Eskiden bu işler AcilServisYonetimi'ndeydi ve o sınıf hem iş kurallarını hem disk
 *          ayrıntısını taşıyordu. Şimdi yönetim sınıfı "ne kaydedilecek"i, bu sınıf "nasıl
 *          kaydedilir"i bilir. Paket görünürlüğündedir: arayüz bu sınıfı görmez.
 * NEDEN  : Günün ilk kaydından önce otomatik yedek alınır: yanlışlıkla yapılan bir değişiklik
 *          fark edildiğinde dünkü son hale dönülebilsin. Kayıt başarısız olursa o yedek silinir
 *          (başarısız işlem diskte iz bırakmaz). Yedek sayısı yerel ayardır (Ayarlar).
 */
class VeriDosyalari {

    private File veriKlasoru;
    private HastaDeposu hastaDeposu;
    private PersonelDeposu personelDeposu;
    private BasvuruDeposu basvuruDeposu;
    private TriyajGecmisiDeposu triyajGecmisiDeposu;
    private YatakDeposu yatakDeposu;
    private AyarDeposu ayarDeposu;
    private IslemGunlugu islemGunlugu;
    private VeriYedekleyici veriYedekleyici;
    /** Yazmak için açıkken klasörde tutulan kilit. */
    private VeriKilidi veriKilidi;

    /**
     * Klasörün depolarını kurar; diske dokunmaz.
     *
     * @param veriKlasoru veri dosyalarının bulunduğu (ya da oluşturulacağı) klasör
     */
    VeriDosyalari(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
        hastaDeposu = new HastaDeposu(veriKlasoru);
        personelDeposu = new PersonelDeposu(veriKlasoru);
        basvuruDeposu = new BasvuruDeposu(veriKlasoru);
        triyajGecmisiDeposu = new TriyajGecmisiDeposu(veriKlasoru);
        yatakDeposu = new YatakDeposu(veriKlasoru);
        ayarDeposu = new AyarDeposu(veriKlasoru);
        islemGunlugu = new IslemGunlugu(veriKlasoru);
        veriYedekleyici = new VeriYedekleyici(veriKlasoru);
        veriKilidi = new VeriKilidi(veriKlasoru);
    }

    // ================================================================== kilit ve kurtarma

    /**
     * @param eskiyiDevral true ise eskimiş bir kilit devralınır
     * @return devralma olduysa kullanıcıya gösterilecek açıklama; olmadıysa null
     * @throws VeriDosyasiHatasi kilit başkasındaysa (VeriKilitliHatasi) ya da yazılamazsa
     */
    String kilidiAl(boolean eskiyiDevral) throws VeriDosyasiHatasi {
        return veriKilidi.al(eskiyiDevral);
    }

    /** Kilidi bırakır (kilit bizde değilse bir şey yapmaz). */
    void kilidiBirak() {
        veriKilidi.birak();
    }

    /** @return kilit bu nesnedeyse (yazmaya açıksa) true */
    boolean isKilitBende() {
        return veriKilidi.isBende();
    }

    /** @return veri klasöründeki kilit dosyası */
    File getKilitDosyasi() {
        return veriKilidi.getDosya();
    }

    /**
     * Önceki çalıştırmadan yarım kalmış kaydı IkiAsamaliKayit'ın kuralıyla tamamlar ya da temizler.
     *
     * @return ne yapıldığını anlatan cümle; yarım kayıt yoksa null
     * @throws VeriDosyasiHatasi tamamlanamazsa
     */
    String yarimKaydiTamamla() throws VeriDosyasiHatasi {
        return IkiAsamaliKayit.yarimKalaniTamamla(veriKlasoru, depolar());
    }

    // ================================================================== okuma

    /**
     * Dosyaları okur; bozuk satır atlandıysa ya da personel dosyası eski biçimdeyse (düz şifre)
     * dosyaları, üzerlerine yazılmadan önce yedekler.
     *
     * @param yatakSayisi gözlem yatağı sayısı
     * @return okunan veri
     * @throws VeriDosyasiHatasi dosyalardan biri okunamazsa, personel okunamadıysa ya da yedek alınamazsa
     */
    OkunanVeri oku(int yatakSayisi) throws VeriDosyasiHatasi {
        OkunanVeri okunan = dosyalariOku(yatakSayisi);
        int eskiBicim = okunan.getEskiBicimSatirSayisi();
        // Atlanan satırlar bir sonraki kayıtta dosyadan silinir; elle düzeltilebilsinler diye
        // dosyalar şimdi, henüz hiçbirinin üzerine yazılmamışken yedeklenir. Eski biçimli
        // personel dosyası da yeni biçime çevrilmeden önce aynı yolla saklanır. Bu yedek o
        // satırların tek kopyası olduğu için "korunan" yedektir: saklama kuralı onu silmez.
        if (getAtlananSatirSayisi() > 0 || eskiBicim > 0) {
            int kopyalanan = veriYedekleyici.korunanYedekle(depolar());
            islemGunlugu.yaz(getAtlananSatirSayisi() + " bozuk satır, " + eskiBicim + " eski biçimli personel "
                    + "satırı; dosyaların yedeği alındı: " + veriYedekleyici.getSonYedekKlasoru().getName()
                    + " (" + kopyalanan + " dosya)");
        }
        return okunan;
    }

    /**
     * Bütün veri dosyalarını okur; hiçbir şey yazmaz.
     * AKIŞ:
     *   1) sıra önemlidir: önce personel ve hastalar, sonra onlara bağlanan başvurular, sonra
     *      başvurulara bağlanan triyaj geçmişi ve yataklar, en son yerel ayarlar okunur,
     *   2) personel dosyası var ama içinden kimse okunamadıysa durulur.
     *
     * @param yatakSayisi gözlem yatağı sayısı
     * @return okunan veri
     * @throws VeriDosyasiHatasi dosyalardan biri okunamazsa ya da personel okunamadıysa
     */
    private OkunanVeri dosyalariOku(int yatakSayisi) throws VeriDosyasiHatasi {
        ArrayList<Personel> personel = personelDeposu.yukle();
        // Dosya var ama kimse okunamadı (ör. yanlış kodlama, elle bozulmuş satırlar): varsayılan
        // personel OLUŞTURULMAMALI. Oluşturulsaydı gerçek personel kaydının üzerine yazılır ve
        // herkesin bildiği şifreyle yönetici hesabı yeniden açılırdı.
        if (personel.isEmpty() && personelDeposu.getDosya().exists()) {
            throw new VeriDosyasiHatasi(personelDeposu.dosyaAdi(),
                    "dosya var ama içinden hiç personel okunamadı; dosya elle düzeltilmeli", null);
        }
        ArrayList<Hasta> hastalar = hastaDeposu.yukle();
        ArrayList<Basvuru> basvurular = basvuruDeposu.yukle(hastalar, personel);
        triyajGecmisiDeposu.yukle(basvurular);
        Yatak[] yataklar = yatakDeposu.yukle(yatakSayisi, basvurular);
        Ayarlar ayarlar = ayarDeposu.yukle();
        return new OkunanVeri(personel, hastalar, basvurular, yataklar, ayarlar,
                personelDeposu.getEskiBicimSatirSayisi());
    }

    /** @return son okumada altı veri dosyasında toplam atlanan bozuk satır sayısı */
    int getAtlananSatirSayisi() {
        return hastaDeposu.getAtlananSatirSayisi() + personelDeposu.getAtlananSatirSayisi()
                + basvuruDeposu.getAtlananSatirSayisi() + yatakDeposu.getAtlananSatirSayisi()
                + triyajGecmisiDeposu.getAtlananSatirSayisi() + ayarDeposu.getAtlananSatirSayisi();
    }

    // ================================================================== kayıt

    /**
     * Altı veri dosyasını "ya hepsi ya hiçbiri" kuralıyla yazar.
     * AKIŞ:
     *   1) veri kilidinin hâlâ bu nesnede olduğu denetlenir,
     *   2) bugün henüz yedek yoksa dosyaların o anki hali yedeklenir (günün ilk kaydı),
     *   3) altı deponun satırları hazırlanır, iki aşamalı kayıt yapılır; kayıt yapılamazsa
     *      2. adımın yedeği silinir ve istisna atılır,
     *   4) kilidin zamanı yenilenir; yeni yedek alındıysa ayardaki sayıdan eski yedekler silinir.
     *
     * @param hastalar   hasta listesi
     * @param personel   personel listesi
     * @param basvurular başvuru listesi (triyaj geçmişi de buradan yazılır)
     * @param yataklar   yatak dizisi
     * @param ayarlar    yerel ayarlar
     * @throws VeriDosyasiHatasi kilit bu nesnede değilse (VeriKilitliHatasi) ya da bir dosya
     *                           yazılamazsa; bu durumda diskteki veri dosyaları değişmemiştir
     */
    void kaydet(ArrayList<Hasta> hastalar, ArrayList<Personel> personel, ArrayList<Basvuru> basvurular,
                Yatak[] yataklar, Ayarlar ayarlar) throws VeriDosyasiHatasi {
        veriKilidi.denetle();
        File gunlukYedek = gunlukYedegiAl();
        IkiAsamaliKayit kayit = new IkiAsamaliKayit(veriKlasoru);
        kayit.ekle(hastaDeposu, hastaDeposu.satirlaraCevir(hastalar));
        kayit.ekle(personelDeposu, personelDeposu.satirlaraCevir(personel));
        kayit.ekle(basvuruDeposu, basvuruDeposu.satirlaraCevir(basvurular));
        kayit.ekle(triyajGecmisiDeposu, triyajGecmisiDeposu.satirlaraCevir(basvurular));
        kayit.ekle(yatakDeposu, yatakDeposu.satirlaraCevir(yataklar));
        kayit.ekle(ayarDeposu, ayarDeposu.satirlaraCevir(ayarlar));
        try {
            kayit.tamamla();
        }
        catch (VeriDosyasiHatasi ex) {
            // Kayıt yapılamadıysa diskte iz kalmasın: az önce alınan günlük yedek de silinir.
            if (gunlukYedek != null) {
                veriYedekleyici.yedekKlasorunuSil(gunlukYedek);
            }
            throw ex;
        }
        veriKilidi.yenile();
        if (gunlukYedek != null) {
            islemGunlugu.yaz("Günün ilk kaydından önce otomatik yedek alındı: " + gunlukYedek.getName());
            veriYedekleyici.eskiYedekleriSil(ayarlar.getSaklananYedekSayisi());
        }
    }

    /**
     * Bugün henüz yedek alınmadıysa, kayıttan önce dosyaların o anki halini yedekler. İlk
     * açılışta (personel dosyası henüz yoksa) yedeklenecek bir şey yoktur. Yedek alınamazsa
     * kayıt yine yapılır: asıl iş kayıttır; durum günlüğe yazılır.
     *
     * @return alınan yedeğin klasörü; yedek alınmadıysa null
     */
    private File gunlukYedegiAl() {
        if (veriYedekleyici.bugunYedekVarMi() || !personelDeposu.getDosya().exists()) {
            return null;
        }
        try {
            veriYedekleyici.yedekle(depolar());
            return veriYedekleyici.getSonYedekKlasoru();
        }
        catch (VeriDosyasiHatasi ex) {
            islemGunlugu.yaz("Günlük otomatik yedek alınamadı (kayıt yine yapılıyor): " + ex.getMessage());
            return null;
        }
    }

    // ================================================================== yedekler

    /**
     * Yedi dosyayı yeni bir yedek klasörüne kopyalar, sonra fazla yedekleri siler.
     *
     * @param saklanacak bırakılacak en çok yedek sayısı
     * @return kopyalanan dosya sayısı
     * @throws VeriDosyasiHatasi yedek alınamazsa
     */
    int yedekAl(int saklanacak) throws VeriDosyasiHatasi {
        int kopyalanan = veriYedekleyici.yedekle(depolar());
        veriYedekleyici.eskiYedekleriSil(saklanacak);
        return kopyalanan;
    }

    /** @return en son alınan yedeğin klasörü; bu oturumda yedek alınmadıysa null */
    File getSonYedekKlasoru() {
        return veriYedekleyici.getSonYedekKlasoru();
    }

    /** @return yedekler, en yeni önce */
    ArrayList<YedekBilgisi> yedekleriListele() {
        return veriYedekleyici.yedekleriListele();
    }

    /** @param saklanacak bırakılacak en çok yedek sayısı; daha eskiler silinir */
    void eskiYedekleriSil(int saklanacak) {
        veriYedekleyici.eskiYedekleriSil(saklanacak);
    }

    /**
     * Seçilen yedeği geri yükler; belleğe okumaz (onu çağıran yapar).
     * AKIŞ:
     *   1) kilit denetlenir; yedek bir deneme okumasından geçer (yedegiDene),
     *   2) şimdiki dosyaların güvenlik yedeği alınır,
     *   3) altı veri dosyası yedektekilerle "ya hepsi ya hiçbiri" kuralıyla değiştirilir; işlem
     *      günlüğü değiştirilmez (kimin ne zaman geri yükleme yaptığı dahil bütün iz kalmalı);
     *      değiştirilemezse 2. adımdaki güvenlik yedeği silinir ve istisna yeniden atılır,
     *   4) kilidin zamanı yenilenir.
     *
     * @param yedek       geri yüklenecek yedek
     * @param yatakSayisi gözlem yatağı sayısı (deneme okuması için)
     * @return güvenlik yedeğinin klasörü
     * @throws VeriDosyasiHatasi kilit bizde değilse, yedek okunamıyorsa ya da personel içermiyorsa,
     *                           güvenlik yedeği alınamazsa ya da dosyalar yerine konamazsa (o zaman
     *                           diskteki veri dosyaları değişmemiştir)
     */
    File yedektenGeriYukle(YedekBilgisi yedek, int yatakSayisi) throws VeriDosyasiHatasi {
        veriKilidi.denetle();
        yedegiDene(yedek, yatakSayisi);
        veriYedekleyici.yedekle(depolar());
        File guvenlikYedegi = veriYedekleyici.getSonYedekKlasoru();
        try {
            veriYedekleyici.geriYukle(yedek, veriDepolari());
        }
        catch (VeriDosyasiHatasi ex) {
            // Geri yükleme olmadıysa diskte iz kalmasın: güvenlik yedeği de silinir (kaydet gibi).
            veriYedekleyici.yedekKlasorunuSil(guvenlikYedegi);
            throw ex;
        }
        veriKilidi.yenile();
        return guvenlikYedegi;
    }

    /**
     * Güvenlik yedeğini aynı yolla geri koyar (geri yüklenen veri belleğe okunamazsa).
     *
     * @param guvenlikYedegi yedektenGeriYukle'nin verdiği klasör
     * @throws VeriDosyasiHatasi geri konamazsa
     */
    void guvenlikYedeginiGeriKoy(File guvenlikYedegi) throws VeriDosyasiHatasi {
        veriYedekleyici.geriYukle(new YedekBilgisi(guvenlikYedegi), veriDepolari());
    }

    /**
     * Yedeği, hiçbir şeye dokunmadan, gerçek yüklemeyle aynı sırada okumayı dener: yedek klasörü
     * için ayrı bir VeriDosyalari kurulur ve onun dosyalariOku metodu çağrılır (yedek klasörü veri
     * klasörüyle aynı düzendedir). Okuma protokol ve geçici numara sayaçlarını ilerletebildiği için
     * sayaçlar sonunda eski değerlerine döner.
     *
     * @param yedek       denenecek yedek
     * @param yatakSayisi gözlem yatağı sayısı
     * @throws VeriDosyasiHatasi klasör yoksa, bir dosya okunamıyorsa ya da hiç personel yoksa
     */
    private void yedegiDene(YedekBilgisi yedek, int yatakSayisi) throws VeriDosyasiHatasi {
        if (!yedek.getKlasor().isDirectory()) {
            throw new VeriDosyasiHatasi(yedek.getAd(), "yedek klasörü bulunamadı", null);
        }
        int protokolSayaci = Basvuru.getSonrakiProtokolNo();
        int geciciNoSayaci = KimligiBilinmeyenHasta.getSonrakiNo();
        try {
            OkunanVeri okunan = new VeriDosyalari(yedek.getKlasor()).dosyalariOku(yatakSayisi);
            if (okunan.getPersonel().isEmpty()) {
                throw new VeriDosyasiHatasi(yedek.getAd(), "yedekte personel dosyası yok; bu yedek geri yüklenemez", null);
            }
        }
        finally {
            Basvuru.sayaciGeriAl(protokolSayaci);
            KimligiBilinmeyenHasta.sayaciGeriAl(geciciNoSayaci);
        }
    }

    // ================================================================== bilgiler

    /**
     * Her dosyanın adını, boyutunu ve son değiştirilme zamanını verir (File.length, lastModified).
     *
     * @return dosya başına bir satır, ör. "hastalar.txt: 412 bayt, son değişiklik 08.12.2026 14:05:09"
     */
    ArrayList<String> dosyaBilgileri() {
        ArrayList<String> bilgiler = new ArrayList<String>();
        DosyaDeposu[] depolar = depolar();
        for (int i = 0; i < depolar.length; i++) {
            File dosya = depolar[i].getDosya();
            if (dosya.exists()) {
                // length(): bayt cinsinden boyut; lastModified(): 1970'ten bu yana milisaniye.
                bilgiler.add(dosya.getName() + ": " + dosya.length() + " bayt, son değişiklik "
                        + IslemGunlugu.zamanMetni(new Date(dosya.lastModified())));
            }
            else {
                bilgiler.add(dosya.getName() + ": dosya henüz oluşmadı");
            }
        }
        return bilgiler;
    }

    /** @return işlem günlüğü (yönetim sınıfı her işlemi buna yazar) */
    IslemGunlugu getIslemGunlugu() {
        return islemGunlugu;
    }

    /**
     * @return yedi depo (altı veri dosyası ve işlem günlüğü); dosya bilgisi, yedek ve yarım kayıt
     *         kurtarma için (dizideki her eleman farklı bir alt sınıftır)
     */
    private DosyaDeposu[] depolar() {
        DosyaDeposu[] depolar = {hastaDeposu, personelDeposu, basvuruDeposu, triyajGecmisiDeposu, yatakDeposu,
                ayarDeposu, islemGunlugu};
        return depolar;
    }

    /** @return altı veri deposu (işlem günlüğü hariç); yedekten geri yükleme yalnızca bunları değiştirir */
    private DosyaDeposu[] veriDepolari() {
        DosyaDeposu[] depolar = {hastaDeposu, personelDeposu, basvuruDeposu, triyajGecmisiDeposu, yatakDeposu,
                ayarDeposu};
        return depolar;
    }

    /*
     * İÇ SINIF: Bir okumanın sonucu. Dosyalardan okunanların hepsi sorunsuz okununca bu nesnede
     * toplanır; yönetim sınıfı alanlarına ancak o zaman atar (okuma yarıda kalırsa eski veriler
     * bozulmaz). static: dış sınıfın alanlarını kullanmaz.
     */
    static class OkunanVeri {

        private ArrayList<Personel> personel;
        private ArrayList<Hasta> hastalar;
        private ArrayList<Basvuru> basvurular;
        private Yatak[] yataklar;
        private Ayarlar ayarlar;
        private int eskiBicimSatirSayisi;

        /**
         * @param personel             okunan personel
         * @param hastalar             okunan hastalar
         * @param basvurular           okunan başvurular (triyaj geçmişleriyle)
         * @param yataklar             okunan yataklar
         * @param ayarlar              okunan yerel ayarlar
         * @param eskiBicimSatirSayisi eski biçimde (düz şifreli) okunan personel satırı sayısı
         */
        OkunanVeri(ArrayList<Personel> personel, ArrayList<Hasta> hastalar, ArrayList<Basvuru> basvurular,
                   Yatak[] yataklar, Ayarlar ayarlar, int eskiBicimSatirSayisi) {
            this.personel = personel;
            this.hastalar = hastalar;
            this.basvurular = basvurular;
            this.yataklar = yataklar;
            this.ayarlar = ayarlar;
            this.eskiBicimSatirSayisi = eskiBicimSatirSayisi;
        }

        /** @return okunan personel */
        ArrayList<Personel> getPersonel() {
            return personel;
        }

        /** @return okunan hastalar */
        ArrayList<Hasta> getHastalar() {
            return hastalar;
        }

        /** @return okunan başvurular */
        ArrayList<Basvuru> getBasvurular() {
            return basvurular;
        }

        /** @return okunan yataklar */
        Yatak[] getYataklar() {
            return yataklar;
        }

        /** @return okunan yerel ayarlar */
        Ayarlar getAyarlar() {
            return ayarlar;
        }

        /** @return eski biçimde okunan personel satırı sayısı */
        int getEskiBicimSatirSayisi() {
            return eskiBicimSatirSayisi;
        }
    }
}
