package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Ayarlar;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.GelisZamaniKarsilastirici;
import com.acilservis.model.Hasta;
import com.acilservis.model.Hemsire;
import com.acilservis.model.Islem;
import com.acilservis.model.Kaydedilebilir;
import com.acilservis.model.KayitGorevlisi;
import com.acilservis.model.Kisi;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Oran;
import com.acilservis.model.Personel;
import com.acilservis.model.Raporlanabilir;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;
import com.acilservis.model.Yatak;
import com.acilservis.triyaj.TriyajDegerlendirici;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.triyaj.TriyajOnerisi;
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

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/*
 * DOSYA  : AcilServisYonetimi.java
 * GÖREVİ : Arayüzün çağırdığı TEK giriş noktasıdır. Hasta, başvuru ve personel listelerini,
 *          gözlem yataklarını, dosya depolarını ve işlem günlüğünü tutar. Her işlemde önce
 *          oturum açmış personelin yetkisine bakar, işlemi model sınıflarına yaptırır, sonra
 *          verileri dosyaya kaydeder ve günlüğe bir satır yazar.
 * KAVRAM : Kapsülleme -> listeler private; dışarıya listenin kendisi değil kopyası verilir  Slide01 s.51-54
 *          (kopya SIĞDIR: listedeki nesneler ortaktır, bkz. getYataklar)
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                             Slide01 s.62-66
 * KAVRAM : Aşırı yükleme -> hastaKaydet, hastaAra, hastaGecmisi, yatakAta, listele, triyajYap,
 *          veriyiYukle, yetkiDenetle                                       Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Çok biçimlilik -> aktifPersonel.yapabilirMi(...) çağrısı, nesne doktor mu
 *          hemşire mi ise onun sınıfındaki gövdeyi çalıştırır              Slide02 s.29-33
 * KAVRAM : instanceof ve casting                                          Slide02 s.34-37
 * KAVRAM : Comparable ile muayene sırası; slayttaki Arrays.sort'un ArrayList için olanı
 *          Collections.sort kullanılır                                      Slide04 s.23-28
 *          (triyaj sırası ve hasta geçmişi için ikinci bir sıra: GelisZamaniKarsilastirici)
 * KAVRAM : Cloneable -> "geri al" için değişiklikten önce kopya alınır    Slide04 s.29-33
 * KAVRAM : Arayüz türünden parametre -> rapor satırı yazan metot Raporlanabilir alır  Slide04 s.17-22
 * KAVRAM : Nesne dizisi -> Yatak[]                                         Slide01 s.70-73
 * KAVRAM : İç sınıf -> DegisiklikKaydi ve IslemOncesi yalnızca bu sınıfın içinde kullanılır
 *                                                                          Slide05 s.18-22
 * KAVRAM : throws ile bildirme, throw ile atma, özel istisna sınıfları    Slide03 s.15-17, s.40-41
 * KAVRAM : Yakalayıp geri sardıktan sonra aynı istisnayı yeniden atma (throw ex)  Slide03 s.23
 * KAVRAM : finally -> yükleme yarıda kalırsa veri kilidi bırakılır         Slide03 s.24
 * KAVRAM : File sınıfının length() ve lastModified() metotları            Slide03 s.43-46
 * İLİŞKİ : model paketi (Hasta, KimligiBilinmeyenHasta, Basvuru, TriyajKaydi, Ayarlar ...), veri
 *          paketi (depolar, günlük, yedek, IkiAsamaliKayit, VeriKilidi), triyaj paketi (öneri
 *          kuralları), istisna paketi. Arayüz yalnızca bu sınıfı tanır.
 * NEDEN  : Yetki denetimi, kaydetme ve günlüğe yazma her işlemde tekrarlanır. Bu adımlar
 *          ekran denetleyicilerine dağılsaydı birinde unutulabilirdi; burada tek yerdedir.
 *          AKIŞ (veriyi değiştiren her işlemde aynı sıra):
 *            1) yetkiDenetle: oturum açan rol bu işlemi yapabilir mi,
 *            2) islemOncesiniAl: değişebilecek her şeyin o anki hali saklanır (başvurunun
 *               clone() kopyası, yatakların içeriği, liste boyları, geri alma listesi, sayaç),
 *            3) model metodu (triyajUygula, muayeneyeAl, kapat ...) değişikliği yapar;
 *               kural dışıysa istisna atar ve hiçbir şey değişmez,
 *            4) degisiklikSakla: başvurunun kopyası geri alma listesine eklenir,
 *            5) kaydetVeGunlugeYaz: altı dosya "ya hepsi ya hiçbiri" kuralıyla yazılır
 *               (IkiAsamaliKayit), günlüğe satır düşer. Kayıt başarısız olursa geriSar,
 *               2. adımda saklananı geri yükler ve istisna çağırana ulaşır: başarısız bir
 *               işlemden sonra bellek de disk de işlemden önceki halindedir.
 *          Arayüz, durum değiştiren model metotlarını (Yatak.ata, Basvuru.kapat ...) kendisi
 *          ÇAĞIRMAMALI; yalnızca bu sınıfın metotlarını kullanmalıdır. Yoksa yukarıdaki
 *          adımların hepsi atlanır.
 * NEDEN  : Dosyalar her kayıtta bellekteki listelerden baştan yazılır; yüklerken atlanan
 *          bozuk satırlar bellekte olmadığı için bir sonraki kayıtta dosyadan da silinir.
 *          Bu yüzden bozuk satır bulunan yüklemede, ilk kayıttan ÖNCE dosyaların yedeği alınır.
 *          Eski biçimli (düz şifreli) personel dosyası da yeni biçime çevrilmeden önce yedeklenir.
 * NEDEN  : Aynı veri klasörüne iki program yazarsa biri öbürünün kaydını siler. veriyiYukle
 *          klasöre bir kilit koyar (VeriKilidi), kapat() kaldırır; arayüzler kapanırken kapat()
 *          çağırmalıdır. Bekleme panosunun normal kipi bu sınıfı değil depoları kullanır ve
 *          kilide hiç dokunmaz.
 * NEDEN  : Sistem triyaj düzeyine hiçbir zaman kendisi karar vermez: öneri verir, düzeyi
 *          eğitimli personel seçer (Tebliğ madde 8/2). Süre hedefleri yalnızca Ek-4'te yazanlardır
 *          (Triyaj.hedefDakika); "uzun bekleme" eşiği gibi öbür sayılar yerel ayardır (Ayarlar).
 * NEDEN  : Hiçbir başvuru silinmez. Yanlış açılan başvuru "hatalı kayıt" olarak nedeniyle
 *          kapanır; kimliği sonradan bağlanan geçici hasta kaydı hasta listesinden çıkar ama bütün
 *          bilgileri işlem günlüğüne yazılır ve geçici numarası başvuruda kalır.
 */
public class AcilServisYonetimi {

    /** Gözlem yatağı sayısı; sabit olduğu için yataklar dizide tutulur (Slide01 s.89). */
    public static final int YATAK_SAYISI = 12;

    /** Klasör verilmezse kullanılan veri klasörü (programın çalıştığı yere göre). */
    public static final String VARSAYILAN_KLASOR = "veri";

    /** Kullanıcı adı ya da şifre yanlışsa verilen mesaj; hangisinin yanlış olduğunu söylemez. */
    public static final String GIRIS_HATASI = "Kullanıcı adı ya da şifre hatalı";

    /**
     * Öneriden daha az acil düzey seçildiğinde istenen gerekçenin en az uzunluğu (karakter).
     * Proje kararı: "x" gibi anlamsız bir girişi reddedecek kadar, kısa bir cümleye yetecek kadar.
     */
    public static final int GEREKCE_EN_AZ_UZUNLUK = 10;

    /**
     * Triyaj önerisi üreten kurallar (bkz. triyaj paketi). static ve final: bütün yönetim
     * nesneleri aynı kural listesini paylaşır; liste dışarı yalnızca kopya olarak verilir.
     */
    private static final TriyajDegerlendirici TRIYAJ_DEGERLENDIRICI = TriyajDegerlendirici.ek4Degerlendiricisi();

    private File veriKlasoru;

    private ArrayList<Hasta> hastaListesi = new ArrayList<Hasta>();
    private ArrayList<Basvuru> basvuruListesi = new ArrayList<Basvuru>();
    private ArrayList<Personel> personelListesi = new ArrayList<Personel>();
    private Yatak[] yataklar;

    private HastaDeposu hastaDeposu;
    private PersonelDeposu personelDeposu;
    private BasvuruDeposu basvuruDeposu;
    private YatakDeposu yatakDeposu;
    private TriyajGecmisiDeposu triyajGecmisiDeposu;
    private AyarDeposu ayarDeposu;
    private IslemGunlugu islemGunlugu;
    private VeriYedekleyici veriYedekleyici;
    /** Bu nesne veri yazmak için açıkken klasörde tuttuğu kilit. */
    private VeriKilidi veriKilidi;

    /** Yerel ayarlar (uzun bekleme eşiği ...); veriyiYukle ayarlar.txt'den okur. */
    private Ayarlar ayarlar = new Ayarlar();

    /** Son hasta kaydında alerji bilgisinin kayda nasıl katıldığı; değişiklik yoksa null. */
    private String sonKayitUyarisi;

    /** Son yüklemede kullanıcıya gösterilmesi gereken uyarılar (kurtarma, dönüştürme, devralma). */
    private ArrayList<String> yuklemeUyarilari = new ArrayList<String>();

    /** Oturum açmış personel; kimse oturum açmadıysa null. */
    private Personel aktifPersonel;

    /** Geri alma kayıtları; en son yapılan değişiklik listenin sonundadır. */
    private ArrayList<DegisiklikKaydi> degisiklikler = new ArrayList<DegisiklikKaydi>();

    /**
     * Varsayılan "veri" klasörüyle çalışan yönetim nesnesi.
     * İşi diğer yapıcıya devreder (Slide01 s.66).
     */
    public AcilServisYonetimi() {
        this(new File(VARSAYILAN_KLASOR));
    }

    /**
     * Verilen klasörle çalışan yönetim nesnesi. Dosyalar burada okunmaz; okumak için
     * veriyiYukle() çağrılır.
     *
     * @param veriKlasoru veri dosyalarının bulunduğu (ya da oluşturulacağı) klasör
     */
    public AcilServisYonetimi(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
        hastaDeposu = new HastaDeposu(veriKlasoru);
        personelDeposu = new PersonelDeposu(veriKlasoru);
        basvuruDeposu = new BasvuruDeposu(veriKlasoru);
        yatakDeposu = new YatakDeposu(veriKlasoru);
        triyajGecmisiDeposu = new TriyajGecmisiDeposu(veriKlasoru);
        ayarDeposu = new AyarDeposu(veriKlasoru);
        islemGunlugu = new IslemGunlugu(veriKlasoru);
        veriYedekleyici = new VeriYedekleyici(veriKlasoru);
        veriKilidi = new VeriKilidi(veriKlasoru);
        yataklar = bosYataklarOlustur();
    }

    // ================================================================== dosya işlemleri

    /**
     * Veri dosyalarını yazmak için açar ve okur. İşi bir parametreli metoda devreder; eski
     * bir kilit varsa devralmaz.
     *
     * @throws VeriDosyasiHatasi kilit başkasındaysa (VeriKilitliHatasi), dosyalardan biri var
     *                           ama okunamıyorsa, personel dosyası var ama içinde okunabilir
     *                           personel yoksa ya da yedek alınamazsa
     * @throws GecersizVeriHatasi varsayılan personel oluşturulamazsa (program hatası)
     */
    public void veriyiYukle() throws VeriDosyasiHatasi, GecersizVeriHatasi {
        veriyiYukle(false);
    }

    /**
     * Veri klasörünü yazmak için açar: kilidi alır, yarım kalmış kaydı tamamlar, dosyaları okur.
     * AKIŞ:
     *   1) veri kilidi alınır; klasör başka bir programda açıksa VeriKilitliHatasi atılır ve
     *      hiçbir dosyaya dokunulmaz (eski kilit yalnızca eskiKilidiDevral true ise alınır),
     *   2) önceki çalıştırmadan yarım kalmış bir kayıt varsa IkiAsamaliKayit'ın kuralıyla
     *      tamamlanır ya da temizlenir,
     *   3) dosyalar okunur ve alanlara atanır (bkz. dosyalariOkuVeAta),
     *   4) herhangi bir adım başarısız olursa kilit bırakılır (finally); bu nesne yazmaz.
     *
     * @param eskiKilidiDevral true ise ESKIME_SAATI'nden eski bir kilit devralınır; taze kilit
     *                         hiçbir zaman devralınmaz. Arayüz bunu ancak kullanıcı, kilidin
     *                         sahibini ve zamanını gördükten sonra açıkça onaylarsa true verir.
     * @throws VeriDosyasiHatasi kilit başkasındaysa (VeriKilitliHatasi), yarım kayıt
     *                           tamamlanamazsa ya da dosyalar okunamazsa
     * @throws GecersizVeriHatasi varsayılan personel oluşturulamazsa (program hatası)
     */
    public void veriyiYukle(boolean eskiKilidiDevral) throws VeriDosyasiHatasi, GecersizVeriHatasi {
        yuklemeUyarilari.clear();
        String devralma = veriKilidi.al(eskiKilidiDevral);
        boolean basarili = false;
        try {
            if (devralma != null) {
                uyariEkle(devralma);
            }
            String kurtarma = IkiAsamaliKayit.yarimKalaniTamamla(veriKlasoru, depolariVer());
            if (kurtarma != null) {
                uyariEkle(kurtarma);
            }
            dosyalariOkuVeAta();
            basarili = true;
        }
        finally {
            // finally: istisna atılsa da çalışır; okunamayan veriyle açılan nesne yazmasın diye
            // kilit bırakılır (Slide03 s.24).
            if (!basarili) {
                veriKilidi.birak();
            }
        }
    }

    /**
     * Bütün veri dosyalarını okur ve alanlara atar. Personel dosyası hiç yoksa (ilk açılış)
     * üç varsayılan personel oluşturur ve kaydeder.
     * AKIŞ:
     *   1) sıra önemlidir: önce personel ve hastalar, sonra onlara bağlanan başvurular,
     *      sonra başvurulara bağlanan triyaj geçmişi ve yataklar, en son yerel ayarlar okunur,
     *   2) personel dosyası var ama içinden kimse okunamadıysa durulur (dosyaya dokunulmaz),
     *   3) bozuk satır atlandıysa ya da personel dosyası eski biçimdeyse (düz şifre) dosyalar,
     *      üzerlerine yazılmadan önce yedeklenir,
     *   4) okunanlar alanlara atanır; açık oturum ve geri alma kayıtları silinir,
     *   5) personel dosyası yoksa varsayılan personel oluşturulur; eski biçimliyse yeni
     *      biçimle yeniden yazılır (bkz. ilkKayitlariYap),
     *   6) günlüğe bir satır yazılır.
     *
     * @throws VeriDosyasiHatasi dosyalardan biri okunamazsa, personel okunamadıysa ya da yedek alınamazsa
     * @throws GecersizVeriHatasi varsayılan personel oluşturulamazsa (program hatası)
     */
    private void dosyalariOkuVeAta() throws VeriDosyasiHatasi, GecersizVeriHatasi {
        ArrayList<Personel> okunanPersonel = personelDeposu.yukle();
        // Dosya var ama kimse okunamadı (ör. yanlış kodlama, elle bozulmuş satırlar): varsayılan
        // personel OLUŞTURULMAZ. Oluşturulsaydı gerçek personel kaydının üzerine yazılır ve
        // herkesin bildiği şifreyle yönetici hesabı yeniden açılırdı.
        if (okunanPersonel.isEmpty() && personelDeposu.getDosya().exists()) {
            throw new VeriDosyasiHatasi(personelDeposu.dosyaAdi(),
                    "dosya var ama içinden hiç personel okunamadı; dosya elle düzeltilmeli", null);
        }
        ArrayList<Hasta> okunanHastalar = hastaDeposu.yukle();
        ArrayList<Basvuru> okunanBasvurular = basvuruDeposu.yukle(okunanHastalar, okunanPersonel);
        triyajGecmisiDeposu.yukle(okunanBasvurular);
        Yatak[] okunanYataklar = yatakDeposu.yukle(YATAK_SAYISI, okunanBasvurular);
        Ayarlar okunanAyarlar = ayarDeposu.yukle();
        int eskiBicim = personelDeposu.getEskiBicimSatirSayisi();

        // Atlanan satırlar bir sonraki kayıtta dosyadan silinir; elle düzeltilebilsinler diye
        // dosyalar şimdi, henüz hiçbirinin üzerine yazılmamışken yedeklenir. Eski biçimli
        // personel dosyası da yeni biçime çevrilmeden önce aynı yolla saklanır.
        if (getAtlananSatirSayisi() > 0 || eskiBicim > 0) {
            int kopyalanan = veriYedekleyici.yedekle(depolariVer());
            islemGunlugu.yaz(getAtlananSatirSayisi() + " bozuk satır, " + eskiBicim + " eski biçimli personel "
                    + "satırı; dosyaların yedeği alındı: " + veriYedekleyici.getSonYedekKlasoru().getName()
                    + " (" + kopyalanan + " dosya)");
        }

        // Hepsi sorunsuz okunduktan sonra atanır; okuma yarıda kalırsa eski veriler bozulmaz.
        personelListesi = okunanPersonel;
        hastaListesi = okunanHastalar;
        basvuruListesi = okunanBasvurular;
        yataklar = okunanYataklar;
        ayarlar = okunanAyarlar;
        // Eski nesnelere ait oturum ve geri alma kayıtları artık geçersizdir.
        aktifPersonel = null;
        degisiklikler.clear();

        ilkKayitlariYap(eskiBicim);
        islemGunlugu.yaz("Veriler yüklendi: " + hastaListesi.size() + " hasta, " + basvuruListesi.size()
                + " başvuru, " + personelListesi.size() + " personel, "
                + getAtlananSatirSayisi() + " bozuk satır atlandı");
    }

    /**
     * Yüklemeden hemen sonra gereken kayıtları yapar: ilk açılışta varsayılan personeli
     * oluşturur; personel dosyası eski biçimdeyse (düz şifre) yeni biçimle yeniden yazar.
     *
     * @param eskiBicim eski biçimde okunan personel satırı sayısı
     * @throws VeriDosyasiHatasi dosyalar yazılamazsa
     * @throws GecersizVeriHatasi varsayılan personel oluşturulamazsa (program hatası)
     */
    private void ilkKayitlariYap(int eskiBicim) throws VeriDosyasiHatasi, GecersizVeriHatasi {
        if (personelListesi.isEmpty()) {
            varsayilanPersoneliOlustur();
            veriyiKaydet();
            islemGunlugu.yaz("İlk açılış: varsayılan personel oluşturuldu");
        }
        else if (eskiBicim > 0) {
            veriyiKaydet();
            uyariEkle("personel.txt eski biçimdeydi: " + eskiBicim + " satırdaki düz metin şifre, tuzlu "
                    + "SHA-256 özetine çevrildi. Eski dosyanın kopyası "
                    + veriYedekleyici.getSonYedekKlasoru().getAbsolutePath()
                    + " klasöründedir ve düz metin şifre içerir; denetlendikten sonra silinmesi önerilir");
        }
    }

    /**
     * Altı veri dosyasını "ya hepsi ya hiçbiri" kuralıyla yazar (IkiAsamaliKayit): hastalar,
     * personel, başvurular, triyaj geçmişi, yataklar ve yerel ayarlar.
     * AKIŞ:
     *   1) veri kilidinin hâlâ bu nesnede olduğu denetlenir (başka bir program devraldıysa
     *      ya da nesne kapatıldıysa kayıt yapılmaz),
     *   2) altı deponun satırları hazırlanır, iki aşamalı kayıt yapılır,
     *   3) kilidin zamanı yenilenir (kilit, sahibi kayıt yaptıkça eskimez).
     *
     * @throws VeriDosyasiHatasi kilit bu nesnede değilse (VeriKilitliHatasi) ya da dosyalardan
     *                           biri yazılamazsa; bu durumda diskteki dosyalar değişmemiştir
     */
    public void veriyiKaydet() throws VeriDosyasiHatasi {
        veriKilidi.denetle();
        IkiAsamaliKayit kayit = new IkiAsamaliKayit(veriKlasoru);
        kayit.ekle(hastaDeposu, hastaDeposu.satirlaraCevir(hastaListesi));
        kayit.ekle(personelDeposu, personelDeposu.satirlaraCevir(personelListesi));
        kayit.ekle(basvuruDeposu, basvuruDeposu.satirlaraCevir(basvuruListesi));
        kayit.ekle(triyajGecmisiDeposu, triyajGecmisiDeposu.satirlaraCevir(basvuruListesi));
        kayit.ekle(yatakDeposu, yatakDeposu.satirlaraCevir(yataklar));
        kayit.ekle(ayarDeposu, ayarDeposu.satirlaraCevir(ayarlar));
        kayit.tamamla();
        veriKilidi.yenile();
    }

    /**
     * Programın düzgün kapanışı: oturumu kapatır ve veri kilidini bırakır. JavaFX uygulaması,
     * konsol menüsü ve panonun tanıtım kipi kapanırken bunu çağırmalıdır; çağrılmazsa kilit
     * klasörde kalır ve bir sonraki açılış onu ancak eskidiğinde devralabilir. Birden çok kez
     * çağrılabilir. Kapatıldıktan sonra kayıt yapan işlemler VeriKilitliHatasi atar;
     * yeniden kullanmak için veriyiYukle çağrılır.
     */
    public void kapat() {
        cikisYap();
        if (veriKilidi.isBende()) {
            islemGunlugu.yaz("Program kapatıldı; veri kilidi bırakıldı");
        }
        veriKilidi.birak();
    }

    /** @return bu nesne veri yazmak için açıksa (kilit bizdeyse) true */
    public boolean isYazmayaAcik() {
        return veriKilidi.isBende();
    }

    /** @return veri klasöründeki kilit dosyası (ekranda "kilit nerede" göstermek için) */
    public File getKilitDosyasi() {
        return veriKilidi.getDosya();
    }

    /**
     * Son yüklemede kullanıcının bilmesi gereken olaylar: yarım kalan kaydın tamamlanması,
     * eski kilidin devralınması, düz şifreli personel dosyasının dönüştürülmesi.
     *
     * @return uyarıların kopyası; uyarı yoksa boş liste
     */
    public ArrayList<String> getYuklemeUyarilari() {
        ArrayList<String> kopya = new ArrayList<String>();
        for (int i = 0; i < yuklemeUyarilari.size(); i++) {
            kopya.add(yuklemeUyarilari.get(i));
        }
        return kopya;
    }

    /**
     * Yükleme uyarısını listeye ekler, günlüğe ve konsola yazar.
     *
     * @param uyari eklenecek uyarı
     */
    private void uyariEkle(String uyari) {
        yuklemeUyarilari.add(uyari);
        islemGunlugu.yaz(uyari);
        System.out.println(uyari);
    }

    /** @return son yüklemede altı veri dosyasında toplam atlanan bozuk satır sayısı */
    public int getAtlananSatirSayisi() {
        return hastaDeposu.getAtlananSatirSayisi() + personelDeposu.getAtlananSatirSayisi()
                + basvuruDeposu.getAtlananSatirSayisi() + yatakDeposu.getAtlananSatirSayisi()
                + triyajGecmisiDeposu.getAtlananSatirSayisi() + ayarDeposu.getAtlananSatirSayisi();
    }

    /** @return veri dosyalarının bulunduğu klasör */
    public File getVeriKlasoru() {
        return veriKlasoru;
    }

    // ================================================================== oturum

    /**
     * Kullanıcı adı ve şifreyi denetler; doğruysa personeli aktif kullanıcı yapar.
     *
     * @param kullaniciAdi oturum açma ekranında yazılan ad
     * @param sifre        oturum açma ekranında yazılan şifre
     * @return oturum açan personel
     * @throws KayitBulunamadiHatasi kullanıcı adı ya da şifre yanlışsa (hangisi olduğu söylenmez)
     */
    public Personel girisYap(String kullaniciAdi, String sifre) throws KayitBulunamadiHatasi {
        // Yeni bir deneme, açık kalmış önceki oturumu kapatır; başarısız denemeden sonra
        // önceki kullanıcının yetkisiyle işlem yapılamasın.
        aktifPersonel = null;
        for (int i = 0; i < personelListesi.size(); i++) {
            Personel personel = personelListesi.get(i);
            if (personel.getKullaniciAdi().equals(kullaniciAdi) && personel.sifreDogruMu(sifre)) {
                aktifPersonel = personel;
                islemGunlugu.yaz("Oturum açıldı (" + personel.rolAdi() + ")", personel);
                return personel;
            }
        }
        // Mesaj, adın mı şifrenin mi yanlış olduğunu söylemez; yoksa kullanıcı adları tahmin edilebilirdi.
        islemGunlugu.yaz("Başarısız oturum açma denemesi, kullanıcı adı: " + kullaniciAdi);
        throw new KayitBulunamadiHatasi(GIRIS_HATASI);
    }

    /** Oturumu kapatır; bundan sonra işlem yapmak için yeniden oturum açmak gerekir. */
    public void cikisYap() {
        if (aktifPersonel != null) {
            islemGunlugu.yaz("Oturum kapatıldı", aktifPersonel);
        }
        aktifPersonel = null;
    }

    /** @return oturum açmış personel; kimse oturum açmadıysa null */
    public Personel getAktifPersonel() {
        return aktifPersonel;
    }

    // ================================================================== hasta kaydı ve arama

    /**
     * Kimliği bilinen hasta için başvuru açar (doğum tarihi, kan grubu, alerji bilinmiyor).
     * İşi sekiz parametreli metoda devreder.
     *
     * @param tcNo       hastanın T.C. kimlik numarası
     * @param ad         hastanın adı
     * @param soyad      hastanın soyadı
     * @param sikayet    hastanın şikâyeti
     * @param gelisSekli Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return açılan başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol hasta kaydı açamıyorsa
     * @throws GecersizVeriHatasi  bir değer kurala uymuyorsa ya da hastanın açık başvurusu varsa
     * @throws VeriDosyasiHatasi   kayıt dosyaya yazılamazsa
     */
    public Basvuru hastaKaydet(String tcNo, String ad, String soyad, String sikayet, int gelisSekli)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        return hastaKaydet(tcNo, ad, soyad, null, Hasta.KAN_GRUPLARI[0], "", sikayet, gelisSekli);
    }

    /**
     * Hasta kaydı ve başvuru açar (eski kullanım): alerji notu doluysa alerji durumu "alerjisi
     * var", boşsa "sorulmadı" sayılır. İşi dokuz parametreli metoda devreder.
     *
     * @param tcNo        hastanın T.C. kimlik numarası
     * @param ad          hastanın adı
     * @param soyad       hastanın soyadı
     * @param dogumTarihi doğum tarihi; bilinmiyorsa null
     * @param kanGrubu    Hasta.KAN_GRUPLARI dizisinden bir değer
     * @param alerjiNotu  bilinen alerjiler; bilinmiyorsa boş metin
     * @param sikayet     hastanın şikâyeti
     * @param gelisSekli  Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return açılan başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol hasta kaydı açamıyorsa
     * @throws GecersizVeriHatasi  bir değer kurala uymuyorsa, T.C. numarası başka bir ad-soyadla
     *                             kayıtlıysa ya da hastanın açık başvurusu varsa
     * @throws VeriDosyasiHatasi   kayıt dosyaya yazılamazsa
     */
    public Basvuru hastaKaydet(String tcNo, String ad, String soyad, Date dogumTarihi, String kanGrubu,
                               String alerjiNotu, String sikayet, int gelisSekli)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        int alerjiDurumu = Hasta.ALERJI_SORULMADI;
        if (!Kaydedilebilir.temizle(alerjiNotu).isEmpty()) {
            alerjiDurumu = Hasta.ALERJI_VAR;
        }
        return hastaKaydet(tcNo, ad, soyad, dogumTarihi, kanGrubu, alerjiDurumu, alerjiNotu, sikayet, gelisSekli);
    }

    /**
     * Hasta kaydı ve başvuru açar; alerji durumunu notundan ayrı alır.
     * AKIŞ:
     *   1) yetki ve alerji bilgisi denetlenir (bir şey değişmeden önce),
     *   2) bu T.C. numarasıyla kayıtlı hasta aranır; varsa O hasta kullanılır, ama girilen
     *      ad-soyad kayıtlı olanla uyuşmuyorsa ya da kapanmamış başvurusu varsa başvuru açılmaz,
     *   3) yoksa yeni Hasta nesnesi oluşturulur (yapıcı bütün alanları denetler),
     *   4) işlem öncesi hal saklanır; başvuru oluşturulur (hata atarsa hiçbir şey değişmez),
     *   5) kayıtlı hastada yeni alerji bilgisi kayda EKLENİR (Hasta.alerjiBilgisiEkle); öbür
     *      kayıtlı bilgileri değişmez; ne değiştiği günlüğe yazılır, getSonKayitUyarisi verir,
     *   6) dosyalar yazılır, günlüğe satır düşer; yazılamazsa her şey geri sarılır.
     *
     * @param tcNo         hastanın T.C. kimlik numarası
     * @param ad           hastanın adı
     * @param soyad        hastanın soyadı
     * @param dogumTarihi  doğum tarihi; bilinmiyorsa null
     * @param kanGrubu     Hasta.KAN_GRUPLARI dizisinden bir değer
     * @param alerjiDurumu Hasta.ALERJI_ ile başlayan sabitlerden biri
     * @param alerjiNotu   alerji notu; "alerjisi var" için dolu olmalı
     * @param sikayet      hastanın şikâyeti
     * @param gelisSekli   Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return açılan başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol hasta kaydı açamıyorsa
     * @throws GecersizVeriHatasi  bir değer kurala uymuyorsa (alerji dahil), T.C. numarası başka
     *                             bir ad-soyadla kayıtlıysa ya da hastanın açık başvurusu varsa
     * @throws VeriDosyasiHatasi   kayıt dosyaya yazılamazsa
     */
    public Basvuru hastaKaydet(String tcNo, String ad, String soyad, Date dogumTarihi, String kanGrubu,
                               int alerjiDurumu, String alerjiNotu, String sikayet, int gelisSekli)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.HASTA_KAYDI);
        Hasta.alerjiDenetle(alerjiDurumu, alerjiNotu);
        sonKayitUyarisi = null;
        Hasta hasta = kimlikIleHastaBul(tcNo);
        boolean yeniHasta = hasta == null;
        if (yeniHasta) {
            hasta = new Hasta(tcNo, ad, soyad, dogumTarihi, kanGrubu, "");
            hasta.setAlerji(alerjiDurumu, alerjiNotu);
        }
        else {
            kayitliHastayiDenetle(hasta, ad, soyad);
        }
        // Başvuru yapıcısı protokol sayacını artırır; sayaç değerinin de saklanması için önce alınır.
        IslemOncesi oncesi = islemOncesiniAl(null);
        // Başvuru yapıcısı şikâyeti ve geliş şeklini denetler; hata atarsa hiçbir şey değişmez.
        Basvuru basvuru = new Basvuru(hasta, sikayet, gelisSekli);
        String alerjiDegisikligi = null;
        String mesaj = "Başvuru açıldı: protokol " + basvuru.getProtokolNo();
        if (yeniHasta) {
            hastaListesi.add(hasta);
            mesaj = mesaj + " (yeni hasta)";
        }
        else {
            oncesi.alerjiyiSakla(hasta);
            alerjiDegisikligi = hasta.alerjiBilgisiEkle(alerjiDurumu, alerjiNotu);
            mesaj = mesaj + " (kayıtlı hasta)";
            if (alerjiDegisikligi != null) {
                mesaj = mesaj + "; " + alerjiDegisikligi;
            }
        }
        basvuruListesi.add(basvuru);
        kaydetVeGunlugeYaz(mesaj, oncesi);
        sonKayitUyarisi = alerjiDegisikligi;
        return basvuru;
    }

    /**
     * Kayıtlı hastaya yeni başvuru açılabilir mi bakar.
     *
     * @param hasta T.C. numarasıyla bulunan kayıtlı hasta
     * @param ad    kayıt ekranında yazılan ad
     * @param soyad kayıt ekranında yazılan soyad
     * @throws GecersizVeriHatasi ad-soyad kayıttakiyle uyuşmuyorsa ya da hastanın açık başvurusu varsa
     */
    private void kayitliHastayiDenetle(Hasta hasta, String ad, String soyad) throws GecersizVeriHatasi {
        // Yanlış yazılmış ama denetim hanesi tutan bir T.C. numarası, başvuruyu başka bir
        // kişinin dosyasına yazmasın.
        if (!kucukHarfe(ad).equals(kucukHarfe(hasta.getAd()))
                || !kucukHarfe(soyad).equals(kucukHarfe(hasta.getSoyad()))) {
            throw new GecersizVeriHatasi("Ad soyad", ad + " " + soyad,
                    "bu T.C. kimlik numarası başka bir ad-soyadla kayıtlı");
        }
        if (acikBasvuruBul(hasta) != null) {
            throw new GecersizVeriHatasi("T.C. kimlik no", hasta.getTcNo(), "bu hastanın kapanmamış bir başvurusu var");
        }
    }

    /**
     * Son hastaKaydet çağrısında kayıtlı hastanın alerji bilgisinin nasıl değiştiği. Kayıt
     * ekranı bunu kullanıcıya göstermelidir (ör. "Alerji notuna eklendi: Aspirin" ya da
     * çelişki uyarısı).
     *
     * @return değişikliği anlatan cümle; değişiklik yoksa (ya da yeni hastaysa) null
     */
    public String getSonKayitUyarisi() {
        return sonKayitUyarisi;
    }

    /**
     * T.C. kimlik numarasıyla ya da kimliği bilinmeyen hastanın geçici numarasıyla ("KB-0007")
     * hasta arar. Geçici numaranın kaydı kimlik bağlandıktan sonra listeden çıkmışsa, o
     * numarayla açılan başvurunun şimdiki (gerçek) hastası bulunur: bilekliğinde yalnızca
     * geçici numara yazan hasta da aranabilir.
     *
     * @param tcNo aranan T.C. numarası ya da geçici numara
     * @return bulunan hasta
     * @throws YetkisizIslemHatasi   oturum açılmamışsa
     * @throws KayitBulunamadiHatasi bu numarayla kayıtlı hasta yoksa
     */
    public Hasta hastaAra(String tcNo) throws YetkisizIslemHatasi, KayitBulunamadiHatasi {
        oturumDenetle();
        Hasta hasta = kimlikIleHastaBul(tcNo);
        if (hasta == null && KimligiBilinmeyenHasta.numaraSirasi(tcNo) > 0) {
            for (int i = 0; i < basvuruListesi.size(); i++) {
                if (basvuruListesi.get(i).getGeciciKimlikNo().equals(tcNo)) {
                    hasta = basvuruListesi.get(i).getHasta();
                }
            }
        }
        if (hasta == null) {
            throw new KayitBulunamadiHatasi(tcNo + " numarasıyla kayıtlı hasta bulunamadı");
        }
        return hasta;
    }

    /**
     * Ad ve soyadla hasta arar. Büyük-küçük harf fark etmez, adın bir parçası yeterlidir
     * ("ayş" yazınca "Ayşe" bulunur). Boş bırakılan alan aramayı daraltmaz.
     *
     * @param ad    aranan ad ya da parçası; boş olabilir
     * @param soyad aranan soyad ya da parçası; boş olabilir
     * @return eşleşen hastalar; hiç yoksa boş liste
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  ad da soyad da boşsa
     */
    public ArrayList<Hasta> hastaAra(String ad, String soyad) throws YetkisizIslemHatasi, GecersizVeriHatasi {
        oturumDenetle();
        String arananAd = kucukHarfe(ad);
        String arananSoyad = kucukHarfe(soyad);
        if (arananAd.isEmpty() && arananSoyad.isEmpty()) {
            throw new GecersizVeriHatasi("Arama", "", "ad ya da soyaddan en az biri yazılmalı");
        }
        ArrayList<Hasta> bulunanlar = new ArrayList<Hasta>();
        for (int i = 0; i < hastaListesi.size(); i++) {
            Hasta hasta = hastaListesi.get(i);
            // contains(""), her metin için true verir; bu yüzden boş alan aramayı etkilemez.
            if (kucukHarfe(hasta.getAd()).contains(arananAd) && kucukHarfe(hasta.getSoyad()).contains(arananSoyad)) {
                bulunanlar.add(hasta);
            }
        }
        return bulunanlar;
    }

    /**
     * @return bütün hastaların listesinin kopyası
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Hasta> getHastaListesi() throws YetkisizIslemHatasi {
        oturumDenetle();
        // Yeni liste: dışarıdaki kod listeye ekleme ya da silme yaparsa asıl liste etkilenmez.
        ArrayList<Hasta> kopya = new ArrayList<Hasta>();
        for (int i = 0; i < hastaListesi.size(); i++) {
            kopya.add(hastaListesi.get(i));
        }
        return kopya;
    }

    // ================================================================== triyaj ve muayene

    /**
     * Başvurunun İLK triyajını yapar ve hastayı muayene sırasına sokar. Gerekçe yazılmadan
     * yapılan triyajdır; işi dört parametreli metoda devreder. Triyajı yapılmış hastanın düzeyi
     * yenidenTriyajYap ile değişir.
     *
     * @param protokolNo başvurunun protokol numarası
     * @param kod        Triyaj sınıfındaki beş düzeyden biri
     * @param vital      ölçülen değerler; ölçüm yapılmadıysa null
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol triyaj yapamıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    kod geçersizse, ambulansla gelen hastaya yeşil verilirse,
     *                               triyajı zaten yapılmışsa ya da başvuru triyaj aşamasını
     *                               geçmişse (alan adı "Durum"), seçilen düzey öneriden daha az
     *                               acil olduğu halde gerekçe yoksa (alan adı "Gerekçe")
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (triyaj geri sarılır)
     */
    public void triyajYap(int protokolNo, int kod, VitalBulgu vital)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        triyajYap(protokolNo, kod, vital, null);
    }

    /**
     * Başvurunun İLK triyajını yapar; seçilen düzey öneriden daha az acilse kısa bir gerekçe ister.
     * AKIŞ:
     *   1) yetki denetlenir, başvuru bulunur; triyajı zaten yapılmışsa durulur (düzey ancak
     *      yenidenTriyajYap ile, değişiklik nedeni yazılarak değişir),
     *   2) ölçümden öneri hesaplanır; seçilen düzey öneriden daha az acilse gerekçe en az
     *      GEREKCE_EN_AZ_UZUNLUK karakter olmalıdır (aynı ya da daha acil düzeyde gerekmez),
     *   3) işlem öncesi hal saklanır; zamanı, yapanı, öneriyi ve gerekçeyi taşıyan bir
     *      TriyajKaydi kurulur ve Basvuru.triyajUygula ile başvurunun geçmişine eklenir,
     *   4) kayıt yapılır; günlük satırında öneri ve (varsa) gerekçe de yazar.
     * Düzeyi her zaman personel seçer; öneri yalnızca yardımcıdır (Tebliğ madde 8/2: triyajı
     * hizmet içi eğitim almış personel yapar).
     *
     * @param protokolNo başvurunun protokol numarası
     * @param kod        personelin seçtiği düzey (Triyaj sınıfındaki beş düzeyden biri)
     * @param vital      ölçülen değerler; ölçüm yapılmadıysa null (o zaman öneri de yoktur)
     * @param gerekce    öneriden daha az acil düzey seçildiyse nedeni; gerekmiyorsa null olabilir
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol triyaj yapamıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    gerekçe gerekiyor ama yoksa ya da kısaysa (alan adı "Gerekçe"),
     *                               kod geçersizse, ambulansla gelene yeşil verilirse, triyajı
     *                               zaten yapılmışsa ya da başvuru triyaj aşamasını geçmişse
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (triyaj geri sarılır)
     */
    public void triyajYap(int protokolNo, int kod, VitalBulgu vital, String gerekce)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.TRIYAJ);
        Basvuru basvuru = basvuruBul(protokolNo);
        if (basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(basvuru.getDurum()),
                    "triyajı zaten yapılmış; düzey yeniden triyajla, değişiklik nedeni yazılarak değiştirilir");
        }
        TriyajOnerisi oneri = triyajOnerisiVer(vital);
        String temizGerekce = gerekceDenetle(oneri, kod, gerekce);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.triyajUygula(triyajKaydiKur(basvuru, kod, vital, oneri, temizGerekce));
        degisiklikSakla(oncesi.getOncekiHali(), Islem.TRIYAJ);
        String mesaj = "Triyaj yapıldı: protokol " + protokolNo + ", " + Triyaj.adiniVer(kod);
        if (oneri.oneriVarMi()) {
            mesaj = mesaj + " (öneri: " + Triyaj.adiniVer(oneri.getOnerilenDuzey()) + ")";
        }
        if (!temizGerekce.isEmpty()) {
            mesaj = mesaj + ", gerekçe: " + temizGerekce;
        }
        kaydetVeGunlugeYaz(mesaj, oncesi);
    }

    /**
     * Muayene bekleyen hastayı YENİDEN triyaj eder (bekleme alanında durumu değişen hasta,
     * Tebliğ madde 8/4). Eski triyaj silinmez; başvurunun geçmişine yeni bir kayıt eklenir ve
     * şimdiki düzey bu kayıt olur. Geri alınabilir (geriAl önceki düzeye ve geçmişe döner).
     * AKIŞ:
     *   1) yetki denetlenir; başvuru muayene bekliyor olmalı (triyajı yapılmış, muayeneye alınmamış),
     *   2) değişiklik nedeni en az GEREKCE_EN_AZ_UZUNLUK karakter olmalı; seçilen düzey
     *      öneriden az acilse aynı neden onun gerekçesi de sayılır,
     *   3) işlem öncesi hal saklanır, yeni kayıt işlenir, kayıt yapılır; günlükte eski ve yeni
     *      düzey, öneri ve neden yazar.
     *
     * @param protokolNo        başvurunun protokol numarası
     * @param kod               yeni düzey
     * @param vital             yeni ölçüm; yapılmadıysa null
     * @param degisiklikNedeni  neden yeniden triyaj edildiği (zorunlu)
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol triyaj yapamıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    başvuru muayene beklemiyorsa, neden yoksa ya da kısaysa
     *                               (alan adı "Değişiklik nedeni"), kod geçersizse ya da
     *                               ambulansla gelene yeşil verilirse
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (yeniden triyaj geri sarılır)
     */
    public void yenidenTriyajYap(int protokolNo, int kod, VitalBulgu vital, String degisiklikNedeni)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.TRIYAJ);
        Basvuru basvuru = basvuruBul(protokolNo);
        if (basvuru.getDurum() != Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(basvuru.getDurum()),
                    "yeniden triyaj yalnızca triyajı yapılmış, muayene bekleyen hastada yapılır");
        }
        String neden = zorunluMetinDenetle("Değişiklik nedeni", degisiklikNedeni);
        TriyajOnerisi oneri = triyajOnerisiVer(vital);
        int eskiKod = basvuru.getTriyajKodu();
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        TriyajKaydi kayit = triyajKaydiKur(basvuru, kod, vital, oneri, neden);
        basvuru.triyajUygula(kayit);
        degisiklikSakla(oncesi.getOncekiHali(), Islem.TRIYAJ);
        String mesaj = "Yeniden triyaj: protokol " + protokolNo + ", " + Triyaj.adiniVer(eskiKod) + " -> "
                + Triyaj.adiniVer(kod);
        if (oneri.oneriVarMi()) {
            mesaj = mesaj + " (öneri: " + Triyaj.adiniVer(oneri.getOnerilenDuzey()) + ")";
        }
        if (kayit.isOnerininAltinda()) {
            mesaj = mesaj + ", öneriden az acil";
        }
        kaydetVeGunlugeYaz(mesaj + ", neden: " + neden, oncesi);
    }

    /**
     * Oturumdaki personelin yaptığı triyajın kalıcı kaydını kurar.
     *
     * @param basvuru triyaj edilen başvuru
     * @param kod     seçilen düzey
     * @param vital   ölçüm; yoksa null
     * @param oneri   ölçümden gelen öneri
     * @param gerekce gerekçe ya da değişiklik nedeni; yoksa boş
     * @return değişmez triyaj kaydı
     * @throws GecersizVeriHatasi düzey geçersizse
     */
    private TriyajKaydi triyajKaydiKur(Basvuru basvuru, int kod, VitalBulgu vital, TriyajOnerisi oneri,
                                       String gerekce) throws GecersizVeriHatasi {
        return new TriyajKaydi(basvuru.getProtokolNo(), basvuru.islemZamani(), kod, oneri.getOnerilenDuzey(),
                vital, aktifPersonel.getSicilNo(), aktifPersonel.getAdSoyad(), gerekce);
    }

    /**
     * Zorunlu açıklama metninin (değişiklik nedeni, hatalı kayıt nedeni, tedavi reddi
     * açıklaması) yazıldığını ve anlamlı uzunlukta olduğunu denetler.
     *
     * @param alanAdi hata mesajındaki alan adı
     * @param metin   yazılan metin; null olabilir
     * @return temizlenmiş metin
     * @throws GecersizVeriHatasi metin GEREKCE_EN_AZ_UZUNLUK karakterden kısaysa
     */
    private static String zorunluMetinDenetle(String alanAdi, String metin) throws GecersizVeriHatasi {
        String temiz = Kaydedilebilir.temizle(metin);
        if (temiz.length() < GEREKCE_EN_AZ_UZUNLUK) {
            throw new GecersizVeriHatasi(alanAdi, temiz, "en az " + GEREKCE_EN_AZ_UZUNLUK + " karakterle yazılmalı");
        }
        return temiz;
    }

    /**
     * Seçilen düzey öneriden daha az acilse gerekçenin yazıldığını denetler.
     *
     * @param oneri   ölçümden hesaplanan öneri
     * @param kod     seçilen düzey
     * @param gerekce yazılan gerekçe; null olabilir
     * @return temizlenmiş gerekçe; yazılmadıysa boş metin
     * @throws GecersizVeriHatasi gerekçe gerekiyor ama yoksa ya da GEREKCE_EN_AZ_UZUNLUK'tan kısaysa
     */
    private static String gerekceDenetle(TriyajOnerisi oneri, int kod, String gerekce) throws GecersizVeriHatasi {
        String temiz = Kaydedilebilir.temizle(gerekce);
        if (oneri.gerekceGerekirMi(kod) && temiz.length() < GEREKCE_EN_AZ_UZUNLUK) {
            throw new GecersizVeriHatasi("Gerekçe", temiz, "önerilen düzeyden ("
                    + Triyaj.adiniVer(oneri.getOnerilenDuzey()) + ") daha az acil bir düzey seçildi; neden "
                    + "seçildiğini en az " + GEREKCE_EN_AZ_UZUNLUK + " karakterle yazın");
        }
        return temiz;
    }

    /**
     * Ölçülen değerlere bakarak bir triyaj düzeyi ÖNERİR; gerekçeleri istenirse
     * triyajOnerisiVer kullanılır.
     * UYARI: Bu yalnızca ekranda personele gösterilen bir öneridir, klinik karar değildir;
     *        düzeyi her zaman personel kendisi seçer ve onaylar (Tebliğ madde 8/2).
     * static: bir nesnenin alanlarını kullanmaz, yalnızca parametresine bakar; nesne
     * oluşturmadan AcilServisYonetimi.triyajOner(...) diye çağrılır (Slide01 s.41-43).
     *
     * @param vital ölçülen değerler; null olabilir
     * @return önerilen triyaj kodu; ölçüm yoksa ya da hiçbir kural uymuyorsa Triyaj.YAPILMADI
     *         (öneri yok: sistem kendiliğinden "Yeşil" demez)
     */
    public static int triyajOner(VitalBulgu vital) {
        return triyajOnerisiVer(vital).getOnerilenDuzey();
    }

    /**
     * Ölçümü triyaj kurallarından geçirir ve sonucu gerekçeleriyle verir.
     *
     * @param vital ölçülen değerler; ölçüm yoksa null
     * @return değişmez öneri: önerilen düzey ve eşleşen kurallar (en acil önce)
     */
    public static TriyajOnerisi triyajOnerisiVer(VitalBulgu vital) {
        return TRIYAJ_DEGERLENDIRICI.degerlendir(vital);
    }

    /** @return öneride kullanılan bütün kuralların kopyası (ekranda kural tablosu için) */
    public static ArrayList<TriyajKurali> triyajKurallari() {
        return TRIYAJ_DEGERLENDIRICI.getKurallar();
    }

    /**
     * Arayüz, triyajı kaydetmeden önce gerekçe alanını açıp açmayacağını buna sorar.
     *
     * @param kod   personelin seçtiği düzey
     * @param vital ölçülen değerler; null olabilir
     * @return seçilen düzey ölçümden gelen öneriden daha az acilse true
     */
    public static boolean gerekceGerekirMi(int kod, VitalBulgu vital) {
        return triyajOnerisiVer(vital).gerekceGerekirMi(kod);
    }

    /**
     * Oturum açmış doktor, muayene bekleyenlerin en öncelikli olanını muayeneye alır.
     * Sıra muayeneSirasi'dır (Basvuru.compareTo): önce triyaj düzeyi, eşitse önce gelen.
     *
     * @return muayeneye alınan başvuru
     * @throws YetkisizIslemHatasi   oturum yoksa ya da aktif kullanıcı doktor değilse
     * @throws KayitBulunamadiHatasi muayene bekleyen hasta yoksa
     * @throws GecersizVeriHatasi    başvuru muayeneye alınamazsa (beklenmez)
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa
     */
    public Basvuru siradakiHastayiCagir()
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.MUAYENE);
        // Muayene yetkisi yalnızca doktordadır; dönüşüm güvenli olsun diye tür yine de sınanır.
        if (!(aktifPersonel instanceof Doktor)) {
            throw new YetkisizIslemHatasi("Hastayı muayeneye yalnızca doktor çağırabilir");
        }
        Doktor doktor = (Doktor) aktifPersonel;
        ArrayList<Basvuru> sira = muayeneSirasi();
        if (sira.isEmpty()) {
            throw new KayitBulunamadiHatasi("Muayene bekleyen hasta yok");
        }
        // muayeneSirasi sıralı döndürür; ilk eleman en öncelikli olandır.
        Basvuru siradaki = sira.get(0);
        IslemOncesi oncesi = islemOncesiniAl(siradaki);
        siradaki.muayeneyeAl(doktor);
        degisiklikSakla(oncesi.getOncekiHali(), Islem.MUAYENE);
        kaydetVeGunlugeYaz("Muayeneye alındı: protokol " + siradaki.getProtokolNo(), oncesi);
        return siradaki;
    }

    /**
     * Başvuruyu kapatır (taburcu, sevk ya da yatış) ve hasta yataktaysa yatağı boşaltır.
     *
     * @param protokolNo  başvurunun protokol numarası
     * @param cikisDurumu Durum.TABURCU, Durum.SEVK ya da Durum.YATIS
     * @param taniNotu    doktorun yazdığı tanı ve sonuç notu
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol muayene sonucu giremiyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    hasta muayene edilmemişse, çıkış durumu ya da tanı notu geçersizse
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa
     */
    public void basvuruKapat(int protokolNo, int cikisDurumu, String taniNotu)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.MUAYENE);
        Basvuru basvuru = basvuruBul(protokolNo);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.kapat(cikisDurumu, taniNotu);
        // kapat() başarılı olduysa yatak boşaltılır; başarısız olsaydı yatak dolu kalırdı.
        int bosalanYatak = yataktanCikar(basvuru);
        degisiklikSakla(oncesi.getOncekiHali(), Islem.MUAYENE);
        String yatakBilgisi = "";
        if (bosalanYatak != 0) {
            yatakBilgisi = ", " + bosalanYatak + " numaralı yatak boşaldı";
        }
        kaydetVeGunlugeYaz("Başvuru kapatıldı: protokol " + protokolNo + ", "
                + Durum.adiniVer(cikisDurumu) + yatakBilgisi, oncesi);
    }

    /**
     * Kayıtlı hastanın muayene olmadan bekleme alanından ayrıldığını kaydeder; başvuru
     * "Muayene olmadan ayrıldı" olarak kapanır. Geri alınabilir (hasta geri dönerse).
     *
     * @param protokolNo başvurunun protokol numarası
     * @param not        isteğe bağlı açıklama (ör. "üç kez çağrıldı, yoktu"); boş olabilir
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol bu kaydı giremiyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    başvuru triyaj ya da muayene beklemiyorsa
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (işlem geri sarılır)
     */
    public void muayeneOlmadanAyrildi(int protokolNo, String not)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        ozelKapanis(protokolNo, Islem.AYRILMA_KAYDI, Durum.AYRILDI, Kaydedilebilir.temizle(not));
    }

    /**
     * Hekim bilgilendirdikten sonra tedaviyi reddeden hastanın başvurusunu kapatır; hasta
     * yataktaysa yatak boşalır. Açıklama zorunludur (ne anlatıldı, ret belgesi alındı mı).
     *
     * @param protokolNo başvurunun protokol numarası
     * @param aciklama   en az GEREKCE_EN_AZ_UZUNLUK karakterlik açıklama
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol muayene yetkisi taşımıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    açıklama kısaysa (alan adı "Açıklama") ya da hasta muayenede
     *                               veya gözlemde değilse
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (işlem geri sarılır)
     */
    public void tedaviReddiKaydet(int protokolNo, String aciklama)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.MUAYENE);
        ozelKapanis(protokolNo, Islem.MUAYENE, Durum.TEDAVI_RET, zorunluMetinDenetle("Açıklama", aciklama));
    }

    /**
     * Yanlışlıkla açılmış başvuruyu SİLMEDEN "Hatalı kayıt" olarak kapatır; neden zorunludur.
     * Her açık aşamada yapılabilir; hasta yataktaysa yatak boşalır. Hasta kaydı ve başvuru
     * dosyada kalır, yalnızca bekleyen ve açık listelerden çıkar.
     *
     * @param protokolNo başvurunun protokol numarası
     * @param neden      en az GEREKCE_EN_AZ_UZUNLUK karakterlik neden
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol hatalı kayıt kapatamıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    neden kısaysa (alan adı "Neden") ya da başvuru zaten kapanmışsa
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (işlem geri sarılır)
     */
    public void hataliKayitKapat(int protokolNo, String neden)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.HATALI_KAYIT);
        ozelKapanis(protokolNo, Islem.HATALI_KAYIT, Durum.HATALI_KAYIT, zorunluMetinDenetle("Neden", neden));
    }

    /**
     * Çıkış kararı dışındaki üç kapanışın ortak adımları.
     * AKIŞ:
     *   1) yetki denetlenir, başvuru bulunur, işlem öncesi hal saklanır,
     *   2) modeldeki ilgili metot kapanışı yapar (kural dışıysa hata atar, bir şey değişmez),
     *   3) hasta yataktaysa yatak boşaltılır, değişiklik geri alma listesine eklenir,
     *   4) kayıt yapılır, günlüğe yazılır.
     *
     * @param protokolNo    başvurunun protokol numarası
     * @param islem         gereken yetki (geri alırken de aynısı aranır)
     * @param kapanisDurumu Durum.AYRILDI, Durum.TEDAVI_RET ya da Durum.HATALI_KAYIT
     * @param not           temizlenmiş açıklama
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol bu işlemi yapamıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    başvuru bu kapanışa uygun aşamada değilse
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa
     */
    private void ozelKapanis(int protokolNo, int islem, int kapanisDurumu, String not)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(islem);
        Basvuru basvuru = basvuruBul(protokolNo);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        if (kapanisDurumu == Durum.AYRILDI) {
            basvuru.muayeneOlmadanAyrildi(not);
        }
        else if (kapanisDurumu == Durum.TEDAVI_RET) {
            basvuru.tedaviyiReddetti(not);
        }
        else {
            basvuru.hataliKayitOlarakKapat(not);
        }
        int bosalanYatak = yataktanCikar(basvuru);
        degisiklikSakla(oncesi.getOncekiHali(), islem);
        String mesaj = Durum.adiniVer(kapanisDurumu) + ": protokol " + protokolNo;
        if (!not.isEmpty()) {
            mesaj = mesaj + ", açıklama: " + not;
        }
        if (bosalanYatak != 0) {
            mesaj = mesaj + ", " + bosalanYatak + " numaralı yatak boşaldı";
        }
        kaydetVeGunlugeYaz(mesaj, oncesi);
    }

    // ================================================================== yataklar

    /**
     * Muayenedeki hastayı verilen numaralı gözlem yatağına alır.
     * AKIŞ:
     *   1) yetki ve yatak numarası denetlenir (dizi sınırı dışına çıkılmasın diye),
     *   2) yatak doluysa YatakDoluHatasi atılır,
     *   3) başvuru gözleme alınır (muayenede değilse model hata atar, yatak değişmez),
     *   4) başvuru yatağa yerleştirilir, dosyalar yazılır.
     *
     * @param protokolNo başvurunun protokol numarası
     * @param yatakNo    1 ile YATAK_SAYISI arasında yatak numarası
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol yatak yönetemiyorsa
     * @throws GecersizVeriHatasi    yatak numarası sınır dışındaysa ya da hasta muayenede değilse
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws YatakDoluHatasi       yatak doluysa
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa
     */
    public void yatakAta(int protokolNo, int yatakNo) throws YetkisizIslemHatasi, GecersizVeriHatasi,
            KayitBulunamadiHatasi, YatakDoluHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.YATAK_YONETIMI);
        yatakNoDenetle(yatakNo);
        Basvuru basvuru = basvuruBul(protokolNo);
        Yatak yatak = yataklar[yatakNo - 1];
        if (yatak.isDolu()) {
            throw new YatakDoluHatasi(yatakNo);
        }
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.gozlemeAl(yatakNo);
        // Yatağın boş olduğu yukarıda denetlendi; ata() burada hata atmaz.
        yatak.ata(basvuru);
        degisiklikSakla(oncesi.getOncekiHali(), Islem.YATAK_YONETIMI);
        kaydetVeGunlugeYaz("Gözleme alındı: protokol " + protokolNo + ", yatak " + yatakNo, oncesi);
    }

    /**
     * Muayenedeki hastayı ilk boş gözlem yatağına alır.
     *
     * @param protokolNo başvurunun protokol numarası
     * @return hastanın yattığı yatağın numarası
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol yatak yönetemiyorsa
     * @throws GecersizVeriHatasi    hasta muayenede değilse
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws YatakDoluHatasi       hiç boş yatak yoksa (yatak numarası taşımaz)
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa
     */
    public int yatakAta(int protokolNo) throws YetkisizIslemHatasi, GecersizVeriHatasi,
            KayitBulunamadiHatasi, YatakDoluHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.YATAK_YONETIMI);
        for (int i = 0; i < yataklar.length; i++) {
            if (!yataklar[i].isDolu()) {
                // Dizi indisi 0'dan, yatak numarası 1'den başlar.
                yatakAta(protokolNo, i + 1);
                return i + 1;
            }
        }
        throw new YatakDoluHatasi();
    }

    /**
     * Yatağı boşaltır; içindeki hasta kapanmadan doktorun muayenesine geri döner.
     * (Taburcu, sevk ya da yatışta yatak basvuruKapat içinde kendiliğinden boşalır.)
     *
     * @param yatakNo boşaltılacak yatağın numarası
     * @return yataktan çıkan başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol yatak yönetemiyorsa
     * @throws GecersizVeriHatasi  yatak numarası sınır dışındaysa ya da yatak zaten boşsa
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa
     */
    public Basvuru yatakBosalt(int yatakNo) throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.YATAK_YONETIMI);
        yatakNoDenetle(yatakNo);
        Yatak yatak = yataklar[yatakNo - 1];
        if (!yatak.isDolu()) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo), "yatak zaten boş");
        }
        Basvuru basvuru = yatak.getBasvuru();
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.gozlemdenCikar();
        yatak.bosalt();
        degisiklikSakla(oncesi.getOncekiHali(), Islem.YATAK_YONETIMI);
        kaydetVeGunlugeYaz("Yatak boşaltıldı: yatak " + yatakNo + ", protokol " + basvuru.getProtokolNo(), oncesi);
        return basvuru;
    }

    /**
     * Yatak dizisinin kopyasını verir (ekranda göstermek için). Kopya SIĞDIR: dizi yenidir
     * ama içindeki Yatak nesneleri asıl dizidekilerle aynıdır. Arayüz yatakları yalnızca
     * okumalı; değiştirmek için yatakAta ve yatakBosalt kullanılmalıdır, yoksa yetki
     * denetimi, geri alma, kaydetme ve günlük atlanır.
     *
     * @return yatak dizisinin sığ kopyası
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public Yatak[] getYataklar() throws YetkisizIslemHatasi {
        oturumDenetle();
        // Dizi kopyalanır ama Yatak nesneleri ortaktır (sığ kopya, Slide04 s.29-33): dışarıdaki
        // kod bir göze başka nesne koyamaz, ama gözdeki yatağın kendisini değiştirebilir.
        Yatak[] kopya = new Yatak[yataklar.length];
        for (int i = 0; i < yataklar.length; i++) {
            kopya[i] = yataklar[i];
        }
        return kopya;
    }

    // ================================================================== listeler

    /**
     * Kapanmamış bütün başvuruları (muayenedekiler ve gözlemdekiler dahil) Basvuru.compareTo
     * sırasıyla verir: önce triyajı yapılmışlar düzeye ve geliş zamanına göre, en sonda
     * triyaj bekleyenler geliş sırasıyla. Bekleyenlerin iki ayrı sırası için muayeneSirasi ve
     * triyajSirasi kullanılır.
     *
     * @return açık başvurular, sıralı
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> listele() throws YetkisizIslemHatasi {
        oturumDenetle();
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            if (basvuruListesi.get(i).acikMi()) {
                liste.add(basvuruListesi.get(i));
            }
        }
        // Collections.sort, slayttaki Arrays.sort'un ArrayList için olanıdır; o da öğelerin
        // Comparable olmasını ister ve compareTo'ya göre dizer (Slide04 s.27).
        Collections.sort(liste);
        return liste;
    }

    /**
     * Verilen durumdaki başvuruları bekleme sırasıyla verir.
     *
     * @param durum Durum sınıfındaki kodlardan biri
     * @return o durumdaki başvurular, sıralı; hiç yoksa boş liste
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> listele(int durum) throws YetkisizIslemHatasi {
        oturumDenetle();
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            if (basvuruListesi.get(i).getDurum() == durum) {
                liste.add(basvuruListesi.get(i));
            }
        }
        Collections.sort(liste);
        return liste;
    }

    /**
     * Kapanmamış başvurulardan triyaj rengi verilen renk olanları sırayla verir.
     *
     * @param renk "Kırmızı", "Sarı" ya da "Yeşil"
     * @return o renkteki açık başvurular, sıralı
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  renk bu üçünden biri değilse
     */
    public ArrayList<Basvuru> renkleListele(String renk) throws YetkisizIslemHatasi, GecersizVeriHatasi {
        // Öbür metotlardaki gibi önce oturum, sonra girilen değer denetlenir.
        oturumDenetle();
        if (!"Kırmızı".equals(renk) && !"Sarı".equals(renk) && !"Yeşil".equals(renk)) {
            throw new GecersizVeriHatasi("Renk", renk, "Kırmızı, Sarı ya da Yeşil olmalı");
        }
        ArrayList<Basvuru> acikBasvurular = listele();
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < acikBasvurular.size(); i++) {
            Basvuru basvuru = acikBasvurular.get(i);
            if (Triyaj.renkAdi(basvuru.getTriyajKodu()).equals(renk)) {
                liste.add(basvuru);
            }
        }
        return liste;
    }

    /**
     * Protokol numarasıyla başvuru bulur. Dönen nesne listedeki başvurunun KENDİSİDİR;
     * arayüz onu yalnızca okumalı, durumunu bu sınıfın metotlarıyla değiştirmelidir
     * (triyajYap, basvuruKapat ...), yoksa yetki denetimi, kaydetme ve günlük atlanır.
     *
     * @param protokolNo aranan protokol numarası
     * @return bulunan başvuru
     * @throws YetkisizIslemHatasi   oturum açılmamışsa
     * @throws KayitBulunamadiHatasi bu numarayla başvuru yoksa
     */
    public Basvuru basvuruBul(int protokolNo) throws YetkisizIslemHatasi, KayitBulunamadiHatasi {
        oturumDenetle();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            if (basvuruListesi.get(i).getProtokolNo() == protokolNo) {
                return basvuruListesi.get(i);
            }
        }
        throw new KayitBulunamadiHatasi(protokolNo + " protokol numaralı başvuru bulunamadı");
    }

    /**
     * MUAYENE sırası: triyajı yapılmış, muayeneye alınmayı bekleyen başvurular; önce triyaj
     * düzeyi (daha acil önce), düzeyler eşitse önce gelen. Doktorun "sıradaki hasta"sı bu
     * listenin ilk elemanıdır. Triyajı yapılmamış hasta bu sırada YOKTUR (düzeyi yoktur).
     *
     * @return muayene bekleyenler, öncelik sırasıyla
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> muayeneSirasi() throws YetkisizIslemHatasi {
        // listele(durum) da compareTo ile sıralar; ad, sıranın anlamını söylesin diye ayrı metot.
        return listele(Durum.MUAYENE_BEKLIYOR);
    }

    /**
     * TRİYAJ sırası: kaydı açılmış, triyajı henüz yapılmamış başvurular; geliş sırasıyla (önce
     * gelen önce triyaj edilir). Düzeyleri olmadığı için muayene sırasına girmezler.
     *
     * @return triyaj bekleyenler, en eski geliş önce
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> triyajSirasi() throws YetkisizIslemHatasi {
        ArrayList<Basvuru> liste = listele(Durum.TRIYAJ_BEKLIYOR);
        // Sıra açıkça geliş zamanına göre kurulur (Basvuru.compareTo'nun bu gruptaki sonucu da aynıdır).
        Collections.sort(liste, new GelisZamaniKarsilastirici(false));
        return liste;
    }

    /**
     * Muayene bekleyen ve düzeyinin Ek-4 süre hedefi ŞU AN aşılmış başvurular (Kırmızı 1:
     * hiç bekletilmeden; Kırmızı 2: 10 dakika içinde). Sarı ve Yeşil için Ek-4 süre vermediği
     * için onlar bu listede hiç görünmez; onlar için uzunBekleyenler vardır.
     *
     * @return hedefi aşılmış bekleyenler, muayene sırasıyla
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> hedefiAsanBekleyenler() throws YetkisizIslemHatasi {
        ArrayList<Basvuru> bekleyenler = muayeneSirasi();
        Date simdi = new Date();
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < bekleyenler.size(); i++) {
            if (bekleyenler.get(i).hedefAsildiMi(simdi)) {
                liste.add(bekleyenler.get(i));
            }
        }
        return liste;
    }

    /**
     * Gelişinden bu yana yerel ayardaki eşikten (getUzunBeklemeEsigiDakika) uzun süredir
     * bekleyen, henüz muayeneye alınmamış başvurular (triyaj ya da muayene bekleyen). Eşik bir
     * PROJE VARSAYIMI / YEREL AYARDIR; Tebliğ'de böyle bir süre yoktur.
     *
     * @return uzun bekleyenler, en uzun bekleyen önce
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> uzunBekleyenler() throws YetkisizIslemHatasi {
        oturumDenetle();
        int esik = ayarlar.getUzunBeklemeEsigiDakika();
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            Basvuru basvuru = basvuruListesi.get(i);
            boolean bekliyor = basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR || basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR;
            if (bekliyor && basvuru.beklemeDakikasi() > esik) {
                liste.add(basvuru);
            }
        }
        // En eski geliş önce: en uzun bekleyen listenin başındadır.
        Collections.sort(liste, new GelisZamaniKarsilastirici(false));
        return liste;
    }

    /** @return uzun bekleme eşiği, dakika (yerel ayar, proje varsayımı; varsayılanı 120) */
    public int getUzunBeklemeEsigiDakika() {
        return ayarlar.getUzunBeklemeEsigiDakika();
    }

    /**
     * Uzun bekleme eşiğini değiştirir ve ayarlar.txt'ye kaydeder (yalnızca yönetici).
     *
     * @param dakika yeni eşik (Ayarlar.UZUN_BEKLEME_EN_AZ ile UZUN_BEKLEME_EN_COK arası)
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  değer sınır dışındaysa (alan adı "Uzun bekleme eşiği")
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa (eski eşik geri gelir)
     */
    public void uzunBeklemeEsiginiDegistir(int dakika)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        int eski = ayarlar.getUzunBeklemeEsigiDakika();
        IslemOncesi oncesi = islemOncesiniAl(null);
        ayarlar.setUzunBeklemeEsigiDakika(dakika);
        kaydetVeGunlugeYaz("Yerel ayar değişti: uzun bekleme eşiği " + eski + " -> " + dakika + " dk", oncesi);
    }

    // ================================================================== hasta geçmişi ve alerji

    /**
     * Kimlik numarasıyla bulunan hastanın bütün başvuruları, en yeni önce. İşi Hasta alan
     * metoda devreder (aşırı yükleme).
     *
     * @param tcNo T.C. kimlik numarası ya da geçici numara ("KB-0007")
     * @return hastanın başvuruları, en yeni önce
     * @throws YetkisizIslemHatasi   oturum açılmamışsa
     * @throws KayitBulunamadiHatasi bu numarayla hasta yoksa
     */
    public ArrayList<Basvuru> hastaGecmisi(String tcNo) throws YetkisizIslemHatasi, KayitBulunamadiHatasi {
        return hastaGecmisi(hastaAra(tcNo));
    }

    /**
     * Hastanın bütün başvuruları (açık ve kapalı, hatalı kayıtlar dahil), en yeni önce.
     * NEDEN: Basvuru'nun doğal sırası (compareTo) muayene önceliğidir; geçmiş için tarih sırası
     * gerekir. Bu yüzden Collections.sort'a GelisZamaniKarsilastirici verilir.
     *
     * @param hasta geçmişi istenen hasta
     * @return hastanın başvuruları, en yeni önce; hiç yoksa boş liste
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public ArrayList<Basvuru> hastaGecmisi(Hasta hasta) throws YetkisizIslemHatasi {
        oturumDenetle();
        ArrayList<Basvuru> gecmis = new ArrayList<Basvuru>();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            // equals: kimliği bilinen hastada T.C. numarasına, bilinmeyende geçici numaraya bakar.
            if (basvuruListesi.get(i).getHasta().equals(hasta)) {
                gecmis.add(basvuruListesi.get(i));
            }
        }
        Collections.sort(gecmis, new GelisZamaniKarsilastirici(true));
        return gecmis;
    }

    /**
     * Hastanın kapanmış başvurularından en son biteninin üzerinden ne kadar zaman geçtiği
     * (ör. "dün taburcu edilen hasta yeniden geldi" bilgisi için).
     *
     * @param hasta bakılacak hasta
     * @return son çıkıştan bu yana geçen dakika; hiç kapanmış başvurusu yoksa Basvuru.SURE_YOK
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public long sonCikistanBeriDakika(Hasta hasta) throws YetkisizIslemHatasi {
        ArrayList<Basvuru> gecmis = hastaGecmisi(hasta);
        Date enSonCikis = null;
        for (int i = 0; i < gecmis.size(); i++) {
            Date cikis = gecmis.get(i).getCikisZamani();
            if (cikis != null && (enSonCikis == null || cikis.after(enSonCikis))) {
                enSonCikis = cikis;
            }
        }
        if (enSonCikis == null) {
            return Basvuru.SURE_YOK;
        }
        long fark = (new Date().getTime() - enSonCikis.getTime()) / 60000;
        // Saat farkı yüzünden eksi çıkmasın.
        if (fark < 0) {
            return 0;
        }
        return fark;
    }

    /**
     * Başvurunun hastası için ekranların göstereceği alerji uyarısı (ilaç order'ı ve muayene
     * ekranı için): "ALERJİ: ..." ya da durum bilinmiyorsa sorulması gerektiğini söyleyen cümle.
     *
     * @param protokolNo başvurunun protokol numarası
     * @return uyarı metni
     * @throws YetkisizIslemHatasi   oturum açılmamışsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     */
    public String alerjiUyarisiVer(int protokolNo) throws YetkisizIslemHatasi, KayitBulunamadiHatasi {
        return basvuruBul(protokolNo).getHasta().alerjiUyarisi();
    }

    // ================================================================== kimliği bilinmeyen hasta

    /**
     * Kimliği öğrenilemeyen hastayı T.C. numarası olmadan kaydeder ve başvurusunu açar; triyajı
     * hemen yapılabilir. Hasta "KB-0007" gibi geçici bir numara alır; alerji durumu "öğrenilemedi"
     * başlar. Tebliğ madde 8/6 böyle hastaların kaydının kayıt bankosu dışında (gözlem alanı
     * gibi yerlerde) yapılacağını söyler; bu yüzden kayıt görevlisinin yanında triyaj yetkili
     * hemşire de bu kaydı açabilir.
     *
     * @param yaklasikYas   tahmin edilen yaş (0-120)
     * @param cinsiyetNotu  cinsiyet notu; boş olabilir
     * @param ayirtEdiciNot tanımaya yarayacak not (giysi, dövme, getirildiği yer); boş olabilir
     * @param sikayet       şikâyet ya da getiriliş nedeni
     * @param gelisSekli    Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return açılan başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol ne hasta kaydı ne triyaj yapabiliyorsa
     * @throws GecersizVeriHatasi  yaş, şikâyet ya da geliş şekli kurala uymuyorsa
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa (geçici numara da geri verilir)
     */
    public Basvuru kimligiBilinmeyenKaydet(int yaklasikYas, String cinsiyetNotu, String ayirtEdiciNot,
                                           String sikayet, int gelisSekli)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.HASTA_KAYDI, Islem.TRIYAJ);
        IslemOncesi oncesi = islemOncesiniAl(null);
        KimligiBilinmeyenHasta hasta = new KimligiBilinmeyenHasta(yaklasikYas, cinsiyetNotu, ayirtEdiciNot);
        Basvuru basvuru;
        try {
            basvuru = new Basvuru(hasta, sikayet, gelisSekli);
        }
        catch (GecersizVeriHatasi ex) {
            // Başvuru açılamadıysa geçici numara harcanmasın; istisna aynen çağırana gider (Slide03 s.23).
            KimligiBilinmeyenHasta.sayaciGeriAl(oncesi.getSonrakiGeciciNo());
            throw ex;
        }
        hastaListesi.add(hasta);
        basvuruListesi.add(basvuru);
        kaydetVeGunlugeYaz("Kimliği bilinmeyen hasta kaydedildi: protokol " + basvuru.getProtokolNo() + ", " + hasta,
                oncesi);
        return basvuru;
    }

    /**
     * Kimliği bilinmeyen hasta olarak açılmış başvuruya gerçek kimliği bağlar.
     * AKIŞ:
     *   1) yetki denetlenir; başvurunun hastası geçici kayıt olmalı, T.C. numarası geçerli olmalı,
     *   2) bu T.C. numarası kayıtlı bir hastanınsa başvuru O hastaya taşınır (ad-soyad tutmalı;
     *      başvuru açıksa hastanın başka açık başvurusu olmamalı); değilse yeni Hasta kurulur
     *      (kayıtlı hastanın doğum tarihi ve kan grubu bu metotla değişmez),
     *   3) geçici kaydın alerji bilgisi gerçek hastanın kaydına eklenir,
     *   4) başvuru gerçek hastaya bağlanır, geçici numara başvuruda kalır; geçici kayıt hasta
     *      listesinden çıkar ama bütün bilgileri günlüğe yazılır (sessizce silinmez),
     *   5) kayıt yapılır; yazılamazsa her şey (hasta listesi, alerji, başvurunun hastası) geri sarılır.
     * Kimlik bağlama geriAl ile geri alınamaz; yanlış bağlamada başvuru "hatalı kayıt" olarak
     * kapatılıp doğru hastaya yeni başvuru açılır.
     *
     * @param protokolNo  geçici kayıtla açılmış başvurunun protokol numarası
     * @param tcNo        gerçek T.C. kimlik numarası
     * @param ad          gerçek ad
     * @param soyad       gerçek soyad
     * @param dogumTarihi doğum tarihi; bilinmiyorsa null (yalnızca yeni hasta kurulurken kullanılır)
     * @param kanGrubu    Hasta.KAN_GRUPLARI'ndan bir değer; null ise "Bilinmiyor" (yalnızca yeni hastada)
     * @return başvurunun bağlandığı hasta
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol hasta kaydı açamıyorsa
     * @throws KayitBulunamadiHatasi böyle bir başvuru yoksa
     * @throws GecersizVeriHatasi    başvurunun hastası geçici kayıt değilse, T.C. numarası geçersizse,
     *                               ad-soyad kayıttakiyle uyuşmuyorsa ya da hastanın başka açık başvurusu varsa
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa (bağlama geri sarılır)
     */
    public Hasta kimlikBagla(int protokolNo, String tcNo, String ad, String soyad, Date dogumTarihi,
                             String kanGrubu)
            throws YetkisizIslemHatasi, KayitBulunamadiHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.HASTA_KAYDI);
        Basvuru basvuru = basvuruBul(protokolNo);
        if (!(basvuru.getHasta() instanceof KimligiBilinmeyenHasta)) {
            throw new GecersizVeriHatasi("Protokol no", String.valueOf(protokolNo),
                    "bu başvurunun hastasının kimliği zaten biliniyor");
        }
        KimligiBilinmeyenHasta gecici = (KimligiBilinmeyenHasta) basvuru.getHasta();
        Hasta hedef = kimlikHedefiniBul(basvuru, gecici, tcNo, ad, soyad, dogumTarihi, kanGrubu);
        boolean yeniHasta = !hastaListesi.contains(hedef);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        oncesi.hastaListesiniSakla(hastaListesi);
        String alerji = null;
        if (!yeniHasta) {
            oncesi.alerjiyiSakla(hedef);
            alerji = hedef.alerjiBilgisiEkle(gecici.getAlerjiDurumu(), gecici.getAlerjiNotu());
        }
        basvuru.kimlikBagla(hedef);
        // Geçici kaydın başka başvurusu kalmadıysa listeden çıkar; bilgileri aşağıda günlüğe yazılır.
        if (hastaGecmisi(gecici).isEmpty()) {
            hastaListesi.remove(gecici);
        }
        if (yeniHasta) {
            hastaListesi.add(hedef);
        }
        String mesaj = "Kimlik bağlandı: protokol " + protokolNo + ", geçici kayıt [" + gecici + "] -> T.C. "
                + hedef.getTcNo() + (yeniHasta ? " (yeni hasta)" : " (kayıtlı hasta)");
        if (alerji != null) {
            mesaj = mesaj + "; " + alerji;
        }
        kaydetVeGunlugeYaz(mesaj, oncesi);
        return hedef;
    }

    /**
     * Kimlik bağlamada başvurunun taşınacağı hastayı bulur ya da (listeye eklemeden) kurar.
     *
     * @param basvuru     geçici kayıtla açılmış başvuru
     * @param gecici      geçici hasta kaydı
     * @param tcNo        gerçek T.C. numarası
     * @param ad          gerçek ad
     * @param soyad       gerçek soyad
     * @param dogumTarihi doğum tarihi; null olabilir
     * @param kanGrubu    kan grubu; null olabilir
     * @return kayıtlı hasta ya da yeni kurulmuş (henüz listede olmayan) hasta
     * @throws GecersizVeriHatasi T.C. numarası geçersizse, ad-soyad uyuşmuyorsa ya da kayıtlı
     *                            hastanın başka açık başvurusu varsa
     */
    private Hasta kimlikHedefiniBul(Basvuru basvuru, KimligiBilinmeyenHasta gecici, String tcNo, String ad,
                                    String soyad, Date dogumTarihi, String kanGrubu) throws GecersizVeriHatasi {
        // Önce biçim: geçici numara biçimindeki bir metin başka bir geçici kaydı bulmasın.
        if (!Kisi.tcNoGecerliMi(tcNo)) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo, "11 haneli olmalı, sıfırla başlamamalı ve denetim haneleri tutmalı");
        }
        Hasta kayitli = kimlikIleHastaBul(tcNo);
        if (kayitli == null) {
            String grup = kanGrubu;
            if (grup == null) {
                grup = Hasta.KAN_GRUPLARI[0];
            }
            Hasta yeni = new Hasta(tcNo, ad, soyad, dogumTarihi, grup, "");
            yeni.setAlerji(gecici.getAlerjiDurumu(), gecici.getAlerjiNotu());
            return yeni;
        }
        if (!kucukHarfe(ad).equals(kucukHarfe(kayitli.getAd()))
                || !kucukHarfe(soyad).equals(kucukHarfe(kayitli.getSoyad()))) {
            throw new GecersizVeriHatasi("Ad soyad", ad + " " + soyad, "bu T.C. kimlik numarası başka bir ad-soyadla kayıtlı");
        }
        if (basvuru.acikMi() && acikBasvuruBul(kayitli) != null) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo, "bu hastanın kapanmamış başka bir başvurusu var");
        }
        return kayitli;
    }

    // ================================================================== özet ekranı

    /**
     * Sırada bekleyenleri triyaj düzeyine göre sayar. Dizinin indisi triyaj kodudur:
     * [0] triyaj bekleyenler, [1] Kırmızı 1, [2] Kırmızı 2, [3] Sarı 1, [4] Sarı 2, [5] Yeşil.
     *
     * @return altı elemanlı sayı dizisi
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public int[] bekleyenSayilari() throws YetkisizIslemHatasi {
        oturumDenetle();
        int[] sayilar = new int[Triyaj.YESIL + 1];
        for (int i = 0; i < basvuruListesi.size(); i++) {
            Basvuru basvuru = basvuruListesi.get(i);
            if (basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR || basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR) {
                sayilar[basvuru.getTriyajKodu()]++;
            }
        }
        return sayilar;
    }

    /**
     * @return dolu yatak sayısının toplam yatak sayısına oranı
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public Oran yatakDolulugu() throws YetkisizIslemHatasi {
        oturumDenetle();
        int dolu = 0;
        for (int i = 0; i < yataklar.length; i++) {
            if (yataklar[i].isDolu()) {
                dolu++;
            }
        }
        return new Oran(dolu, yataklar.length);
    }

    /**
     * @return açık başvuruların gelişten bu yana ortalama bekleme süresi, dakika;
     *         açık başvuru yoksa 0
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    public long ortalamaBeklemeDakikasi() throws YetkisizIslemHatasi {
        oturumDenetle();
        long toplam = 0;
        int adet = 0;
        for (int i = 0; i < basvuruListesi.size(); i++) {
            if (basvuruListesi.get(i).acikMi()) {
                toplam += basvuruListesi.get(i).beklemeDakikasi();
                adet++;
            }
        }
        // Sıfıra bölme olmasın diye önce denetlenir.
        if (adet == 0) {
            return 0;
        }
        return toplam / adet;
    }

    // ================================================================== personel

    /**
     * Yeni personel ekler. Kullanıcı adı, sicil numarası ve T.C. numarası başka bir
     * personelde olmamalıdır (oturum kullanıcı adıyla, doktor eşleştirmesi sicil numarasıyla yapılır).
     *
     * @param yeni eklenecek doktor, hemşire ya da kayıt görevlisi
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  bilgiler (şifre dahil) eksikse ya da kullanıcı adı, sicil no veya
     *                             T.C. no çakışıyorsa
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa (personel listeden geri çıkarılır)
     */
    public void personelEkle(Personel yeni) throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        // Parametresiz yapıcıyla oluşturulmuş, alanları doldurulmamış nesne kabul edilmez.
        if (yeni == null || yeni.getTcNo() == null || yeni.getSicilNo() == null || yeni.getKullaniciAdi() == null
                || yeni.getSifreOzeti() == null) {
            throw new GecersizVeriHatasi("Personel", null, "T.C. no, sicil no, kullanıcı adı ve şifre dolu olmalı");
        }
        for (int i = 0; i < personelListesi.size(); i++) {
            Personel eski = personelListesi.get(i);
            if (eski.getKullaniciAdi().equalsIgnoreCase(yeni.getKullaniciAdi())) {
                throw new GecersizVeriHatasi("Kullanıcı adı", yeni.getKullaniciAdi(), "başka bir personel kullanıyor");
            }
            if (eski.getSicilNo().equals(yeni.getSicilNo())) {
                throw new GecersizVeriHatasi("Sicil no", yeni.getSicilNo(), "başka bir personelde kayıtlı");
            }
            if (eski.equals(yeni)) {
                throw new GecersizVeriHatasi("T.C. kimlik no", yeni.getTcNo(), "bu kişi zaten personel olarak kayıtlı");
            }
        }
        IslemOncesi oncesi = islemOncesiniAl(null);
        personelListesi.add(yeni);
        kaydetVeGunlugeYaz("Personel eklendi: " + yeni.rolAdi() + ", kullanıcı adı " + yeni.getKullaniciAdi(),
                oncesi);
    }

    /**
     * @return personel listesinin kopyası
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     */
    public ArrayList<Personel> getPersonelListesi() throws YetkisizIslemHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        // Yeni liste: dışarıdaki kod listeye ekleme ya da silme yaparsa asıl liste etkilenmez.
        ArrayList<Personel> kopya = new ArrayList<Personel>();
        for (int i = 0; i < personelListesi.size(); i++) {
            kopya.add(personelListesi.get(i));
        }
        return kopya;
    }

    /**
     * Oturum açmış personelin kendi şifresini değiştirir.
     * AKIŞ:
     *   1) oturum denetlenir; eski şifre doğru olmalı, yeni şifre eskisinden farklı olmalı,
     *   2) işlem öncesi hal (eski tuz ve özet) saklanır, Personel.setSifre yeni şifreyi
     *      denetleyip tuz+özet olarak işler,
     *   3) kayıt yapılır; yazılamazsa eski tuz ve özet geri yüklenir (eski şifre geçerli kalır).
     *
     * @param eskiSifre şu anki şifre
     * @param yeniSifre yeni şifre (en az dört karakter, ';' ve baştaki/sondaki boşluk olmadan)
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  eski şifre yanlışsa ("Eski şifre"), yeni şifre eskisiyle aynıysa
     *                             ya da kurala uymuyorsa ("Yeni şifre" / "Şifre")
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa (şifre değişmez)
     */
    public void sifreDegistir(String eskiSifre, String yeniSifre)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        oturumDenetle();
        if (!aktifPersonel.sifreDogruMu(eskiSifre)) {
            islemGunlugu.yaz("Başarısız şifre değiştirme denemesi (eski şifre yanlış)", aktifPersonel);
            throw new GecersizVeriHatasi("Eski şifre", "****", "yanlış");
        }
        if (aktifPersonel.sifreDogruMu(yeniSifre)) {
            throw new GecersizVeriHatasi("Yeni şifre", "****", "eski şifreyle aynı olamaz");
        }
        IslemOncesi oncesi = islemOncesiniAl(null);
        oncesi.sifreyiSakla(aktifPersonel);
        aktifPersonel.setSifre(yeniSifre);
        kaydetVeGunlugeYaz("Şifre değiştirildi", oncesi);
    }

    // ================================================================== geri alma

    /**
     * Başvurudaki son değişikliği geri alır. Aynı başvuru için art arda çağrılırsa bir
     * önceki değişikliğe döner. Geri alma kayıtları yalnızca bellekte tutulur; program
     * kapanınca silinir.
     * AKIŞ:
     *   1) bu başvurunun en son kaydı listenin sonundan başa doğru aranır,
     *   2) değişikliği yapan işlemin yetkisi denetlenir,
     *   3) kapanmış başvuru yeniden açılacaksa hastanın başka açık başvurusu olmamalı,
     *   4) eski halde hasta bir yataktaysa ve o yatağa bu arada başka hasta yattıysa durulur,
     *   5) hasta şimdiki yatağından çıkarılır, eski hali yüklenir, eski yatağına yeniden konur.
     *
     * @param protokolNo başvurunun protokol numarası
     * @throws YetkisizIslemHatasi   oturum yoksa ya da rol o değişikliği yapamıyorsa
     * @throws KayitBulunamadiHatasi başvuru yoksa ya da geri alınacak değişiklik yoksa
     * @throws GecersizVeriHatasi    kapanmış başvuru yeniden açılacakken hastanın başka açık
     *                               başvurusu varsa ya da eski haldeki yatak numarası geçersizse
     * @throws YatakDoluHatasi       eski yatağa bu arada başka hasta yatırıldıysa
     * @throws VeriDosyasiHatasi     dosyaya yazılamazsa
     */
    public void geriAl(int protokolNo) throws YetkisizIslemHatasi, KayitBulunamadiHatasi,
            GecersizVeriHatasi, YatakDoluHatasi, VeriDosyasiHatasi {
        oturumDenetle();
        int indis = -1;
        // Sondan başa: en son yapılan değişiklik önce bulunur.
        for (int i = degisiklikler.size() - 1; i >= 0 && indis == -1; i--) {
            if (degisiklikler.get(i).getOncekiHali().getProtokolNo() == protokolNo) {
                indis = i;
            }
        }
        if (indis == -1) {
            throw new KayitBulunamadiHatasi(protokolNo + " protokol numaralı başvuruda geri alınacak değişiklik yok");
        }
        DegisiklikKaydi kayit = degisiklikler.get(indis);
        yetkiDenetle(kayit.getIslem());
        Basvuru basvuru = basvuruBul(protokolNo);
        Basvuru oncekiHali = kayit.getOncekiHali();

        // Kapanmış başvuruyu yeniden açmak, bu arada açılmış yeni başvuruyla birlikte aynı
        // hastanın iki açık başvurusu demektir; hastaKaydet'teki "tek açık başvuru" kuralı
        // geri almada da korunur.
        if (!basvuru.acikMi() && oncekiHali.acikMi() && acikBasvuruBul(basvuru.getHasta()) != null) {
            throw new GecersizVeriHatasi("Geri alma", String.valueOf(protokolNo),
                    "hastanın şu an açık başka bir başvurusu var");
        }

        int eskiYatakNo = oncekiHali.getYatakNo();
        if (eskiYatakNo != 0) {
            yatakNoDenetle(eskiYatakNo);
            Yatak eskiYatak = yataklar[eskiYatakNo - 1];
            if (eskiYatak.isDolu() && eskiYatak.getBasvuru() != basvuru) {
                throw new YatakDoluHatasi(eskiYatakNo);
            }
        }
        // Geri almanın da kaydı yapılamazsa bu geri alma geri sarılır (kayıt listeye döner).
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        yataktanCikar(basvuru);
        basvuru.geriYukle(oncekiHali);
        if (eskiYatakNo != 0) {
            yataklar[eskiYatakNo - 1].ata(basvuru);
        }
        degisiklikler.remove(indis);
        kaydetVeGunlugeYaz("Geri alındı: protokol " + protokolNo + ", şimdiki durum "
                + Durum.adiniVer(basvuru.getDurum()), oncesi);
    }

    // ================================================================== rapor, dosya bilgisi, yedek

    /**
     * Günlük raporu verilen dosyaya yazar: özet sayılar, bütün personel, bugün gelen ve hâlâ
     * açık olan başvurular. Her kayıt tek bir yardımcı metotla yazılır.
     *
     * @param hedef raporun yazılacağı dosya
     * @return rapora yazılan kayıt (personel ve başvuru) sayısı
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws VeriDosyasiHatasi   dosya yazılamazsa
     */
    public int gunlukRaporYaz(File hedef) throws YetkisizIslemHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        int yazilan = 0;
        // SLAYT DIŞI: kodlama parametreli yapıcı (bkz. DosyaDeposu.satirlariYaz).
        try (PrintWriter yazici = new PrintWriter(hedef, "UTF-8")) {
            raporOzetiYaz(yazici);

            yazici.println();
            yazici.println("PERSONEL");
            for (int i = 0; i < personelListesi.size(); i++) {
                // Personel, Raporlanabilir'i uygular; metot onu arayüz türünden alır.
                raporSatiriYaz(yazici, personelListesi.get(i));
                yazilan++;
            }

            yazici.println();
            yazici.println("BAŞVURULAR (bugün gelenler ve hâlâ açık olanlar)");
            for (int i = 0; i < basvuruListesi.size(); i++) {
                Basvuru basvuru = basvuruListesi.get(i);
                if (bugunMu(basvuru.getGelisZamani()) || basvuru.acikMi()) {
                    raporSatiriYaz(yazici, basvuru);
                    yazilan++;
                }
            }
            // SLAYT DIŞI: checkError(); PrintWriter yazma hatasını yalnızca böyle bildirir.
            if (yazici.checkError()) {
                throw new VeriDosyasiHatasi(hedef.getName(), "rapor yazılırken hata oluştu", null);
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(hedef.getName(), "rapor dosyası açılamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(hedef.getName(), "UTF-8 kodlaması desteklenmiyor", ex);
        }
        islemGunlugu.yaz("Günlük rapor yazıldı: " + hedef.getName() + " (" + yazilan + " kayıt)", aktifPersonel);
        return yazilan;
    }

    /**
     * Raporun başlığını ve özet sayılarını yazar: yatak doluluğu, ortalama bekleme, düzeye göre
     * bekleyenler, Ek-4 süre hedefi aşılmış bekleyenler ve yerel ayara göre uzun bekleyenler.
     *
     * @param yazici açık rapor dosyası
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private void raporOzetiYaz(PrintWriter yazici) throws YetkisizIslemHatasi {
        yazici.println("ACİL SERVİS GÜNLÜK RAPORU - " + IslemGunlugu.zamanMetni(new Date()));
        yazici.println("Yatak doluluğu: " + yatakDolulugu());
        yazici.println("Açık başvuruların ortalama bekleme süresi: " + ortalamaBeklemeDakikasi() + " dk");
        int[] bekleyen = bekleyenSayilari();
        for (int kod = 0; kod < bekleyen.length; kod++) {
            yazici.println("Sırada bekleyen, " + Triyaj.adiniVer(kod) + ": " + bekleyen[kod]);
        }
        yazici.println("Ek-4 süre hedefi aşılmış bekleyen: " + hedefiAsanBekleyenler().size());
        yazici.println("Uzun bekleyen (yerel ayar / proje varsayımı, " + getUzunBeklemeEsigiDakika() + " dk üstü): "
                + uzunBekleyenler().size());
    }

    /**
     * Her veri dosyasının adını, boyutunu ve son değiştirilme zamanını verir
     * (yönetici ekranı için). Bilgiler File sınıfının metotlarından alınır.
     *
     * @return dosya başına bir satır, ör. "hastalar.txt: 412 bayt, son değişiklik 08.12.2026 14:05:09"
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     */
    public ArrayList<String> dosyaBilgileri() throws YetkisizIslemHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        ArrayList<String> bilgiler = new ArrayList<String>();
        DosyaDeposu[] depolar = depolariVer();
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

    /**
     * Bütün veri dosyalarını tarihli bir yedek klasörüne kopyalar.
     *
     * @return kopyalanan dosya sayısı
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws VeriDosyasiHatasi   yedek alınamazsa
     */
    public int yedekAl() throws YetkisizIslemHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        int kopyalanan = veriYedekleyici.yedekle(depolariVer());
        islemGunlugu.yaz("Yedek alındı: " + kopyalanan + " dosya, "
                + veriYedekleyici.getSonYedekKlasoru().getName(), aktifPersonel);
        return kopyalanan;
    }

    /** @return en son alınan yedeğin klasörü; bu oturumda yedek alınmadıysa null */
    public File getSonYedekKlasoru() {
        return veriYedekleyici.getSonYedekKlasoru();
    }

    /**
     * @return işlem günlüğündeki bütün satırlar ("zaman;kullanıcı;mesaj")
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws VeriDosyasiHatasi   günlük dosyası okunamazsa
     */
    public ArrayList<String> islemGunluguOku() throws YetkisizIslemHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        return islemGunlugu.kayitlariOku();
    }

    // ================================================================== örnek veri

    /**
     * Örnek veri üreticisinin hazırladığı başvuruyu, hastasıyla birlikte sisteme ekler.
     * Yalnızca uygulamayı gerçek veri olmadan göstermek için kullanılır.
     *
     * @param basvuru OrnekVeriUretici'nin oluşturduğu başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  hasta zaten kayıtlıysa, başvuru gözlemdeyse ya da doktoru
     *                             personel listesinde yoksa
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa
     */
    public void ornekBasvuruEkle(Basvuru basvuru) throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetkiDenetle(Islem.PERSONEL_YONETIMI);
        if (basvuru == null) {
            throw new GecersizVeriHatasi("Başvuru", null, "boş olamaz");
        }
        String kimlik = basvuru.getHasta().kimlikAnahtari();
        if (kimlikIleHastaBul(kimlik) != null) {
            throw new GecersizVeriHatasi("T.C. kimlik no", kimlik, "bu numarayla kayıtlı hasta var");
        }
        if (basvuruListesi.contains(basvuru)) {
            throw new GecersizVeriHatasi("Protokol no", String.valueOf(basvuru.getProtokolNo()), "zaten kullanılıyor");
        }
        // Yatak dizisiyle tutarlı kalsın diye gözleme alma yatakAta ile yapılır.
        if (basvuru.getDurum() == Durum.GOZLEMDE) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(basvuru.getDurum()), "gözleme yatakAta ile alınmalı");
        }
        if (basvuru.getDoktor() != null && !personelListesi.contains(basvuru.getDoktor())) {
            throw new GecersizVeriHatasi("Doktor", basvuru.getDoktor().getAdSoyad(), "personel listesinde yok");
        }
        IslemOncesi oncesi = islemOncesiniAl(null);
        hastaListesi.add(basvuru.getHasta());
        basvuruListesi.add(basvuru);
        kaydetVeGunlugeYaz("Örnek başvuru eklendi: protokol " + basvuru.getProtokolNo(), oncesi);
    }

    // ================================================================== yardımcı metotlar

    /**
     * Oturum açılmış mı bakar. Yalnızca okuma yapan işlemler (arama, listeleme) bunu kullanır.
     *
     * @throws YetkisizIslemHatasi kimse oturum açmamışsa
     */
    private void oturumDenetle() throws YetkisizIslemHatasi {
        if (aktifPersonel == null) {
            throw new YetkisizIslemHatasi("Bu işlem için önce oturum açılmalı");
        }
    }

    /**
     * Oturum açmış personelin verilen işlemi yapıp yapamayacağına bakar.
     * yapabilirMi soyut bir metottur; hangi gövdenin çalışacağını nesnenin gerçek sınıfı
     * belirler (dinamik bağlama).
     *
     * @param islem Islem sınıfındaki kodlardan biri
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol bu işlemi yapamıyorsa
     */
    private void yetkiDenetle(int islem) throws YetkisizIslemHatasi {
        if (aktifPersonel == null) {
            throw new YetkisizIslemHatasi(Islem.adiniVer(islem) + " için önce oturum açılmalı");
        }
        if (!aktifPersonel.yapabilirMi(islem)) {
            throw new YetkisizIslemHatasi(aktifPersonel.rolAdi() + " rolü " + Islem.adiniVer(islem)
                    + " işlemini yapamaz");
        }
    }

    /**
     * Oturum açmış personelin verilen iki işlemden en az birini yapıp yapamayacağına bakar
     * (aşırı yükleme). Kimliği bilinmeyen hastanın kaydı gibi, iki farklı rolün yapabildiği
     * işlemler için.
     *
     * @param islem      Islem sınıfındaki kodlardan biri
     * @param digerIslem yeterli sayılan ikinci işlem kodu
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol iki işlemden hiçbirini yapamıyorsa
     */
    private void yetkiDenetle(int islem, int digerIslem) throws YetkisizIslemHatasi {
        if (aktifPersonel != null && aktifPersonel.yapabilirMi(digerIslem)) {
            return;
        }
        yetkiDenetle(islem);
    }

    /**
     * Yatak numarasının dizinin sınırları içinde olduğunu denetler.
     *
     * @param yatakNo denetlenecek yatak numarası (1'den başlar)
     * @throws GecersizVeriHatasi yatak numarası 1 ile YATAK_SAYISI arasında değilse
     */
    private void yatakNoDenetle(int yatakNo) throws GecersizVeriHatasi {
        // Denetlenmezse yataklar[yatakNo - 1] ArrayIndexOutOfBoundsException atardı (NYP_4 s.5-6).
        if (yatakNo < 1 || yatakNo > yataklar.length) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo),
                    "1 ile " + yataklar.length + " arasında olmalı");
        }
    }

    /**
     * Değişiklik başarıyla yapıldıktan sonra önceki hali geri alma listesine ekler.
     *
     * @param oncekiHali değişiklikten önce clone() ile alınan kopya
     * @param islem      değişikliği yapan işlemin kodu (geri alırken aynı yetki aranır)
     */
    private void degisiklikSakla(Basvuru oncekiHali, int islem) {
        degisiklikler.add(new DegisiklikKaydi(oncekiHali, islem));
    }

    /**
     * Her başarılı değişiklikten sonra çağrılır: dosyaları yazar, günlüğe satır ekler.
     * Dosyalar yazılamazsa bellekteki değişiklik geriSar ile işlem öncesine döndürülür ve
     * istisna çağırana yeniden atılır. Diskteki dosyalar zaten değişmemiştir (IkiAsamaliKayit).
     * Günlüğe başarısız deneme de yazılır: veri dosyaları eski halindedir, günlük ise denemenin
     * izini bilerek tutar.
     *
     * @param mesaj   günlüğe yazılacak açıklama
     * @param oncesi  işlem başlamadan islemOncesiniAl ile saklanan hal
     * @throws VeriDosyasiHatasi dosyalar yazılamazsa (bellek geri sarılmış olarak)
     */
    private void kaydetVeGunlugeYaz(String mesaj, IslemOncesi oncesi) throws VeriDosyasiHatasi {
        try {
            veriyiKaydet();
        }
        catch (VeriDosyasiHatasi ex) {
            geriSar(oncesi);
            islemGunlugu.yaz("Kaydedilemedi, işlem geri sarıldı (" + mesaj + "): " + ex.getMessage(), aktifPersonel);
            // Yeniden atma: istisna, geri sarma yapıldıktan sonra aynen çağırana gider (Slide03 s.23).
            throw ex;
        }
        islemGunlugu.yaz(mesaj, aktifPersonel);
    }

    /**
     * Bir işlemin değiştirebileceği her şeyin o anki halini saklar. Değişiklikten ÖNCE çağrılır.
     *
     * @param basvuru işlemin değiştireceği başvuru; başvuru değişmeyecekse null
     * @return saklanan hal
     */
    private IslemOncesi islemOncesiniAl(Basvuru basvuru) {
        Basvuru oncekiHali = null;
        if (basvuru != null) {
            oncekiHali = basvuru.clone();
        }
        Basvuru[] yatakIcerikleri = new Basvuru[yataklar.length];
        for (int i = 0; i < yataklar.length; i++) {
            yatakIcerikleri[i] = yataklar[i].getBasvuru();
        }
        ArrayList<DegisiklikKaydi> degisiklikKopyasi = new ArrayList<DegisiklikKaydi>();
        for (int i = 0; i < degisiklikler.size(); i++) {
            degisiklikKopyasi.add(degisiklikler.get(i));
        }
        IslemOncesi oncesi = new IslemOncesi(basvuru, oncekiHali, yatakIcerikleri, hastaListesi.size(),
                basvuruListesi.size(), personelListesi.size(), degisiklikKopyasi, Basvuru.getSonrakiProtokolNo());
        // Ayarların kopyası ve geçici numara sayacı da her işlemde saklanır (ikisi de ucuzdur).
        oncesi.sayacVeAyarlariSakla(KimligiBilinmeyenHasta.getSonrakiNo(), ayarlar.clone());
        return oncesi;
    }

    /**
     * Kaydı yapılamayan işlemin bellekteki bütün izlerini siler: TEK geri sarma yeri budur.
     * AKIŞ:
     *   1) listelere işlem sırasında eklenenler çıkarılır (eklemeler hep listenin sonuna yapılır);
     *      hasta listesinin tam kopyası saklandıysa (kimlik bağlama) liste o kopyaya döner,
     *   2) başvuru, işlemden önce alınan kopyadan geri yüklenir (hastası ve geçici numarası dahil),
     *   3) yatakların içeriği işlem öncesindeki haline getirilir,
     *   4) geri alma listesi işlem öncesindeki haline döner (eklenen kayıt silinir, geriAl'ın
     *      sildiği kayıt geri gelir),
     *   5) şifresi değişen personelin eski tuzu ve özeti, alerjisi değişen hastanın eski
     *      alerji bilgisi geri yüklenir,
     *   6) yerel ayarlar, protokol sayacı ve geçici numara sayacı işlem öncesine döner.
     *
     * @param oncesi islemOncesiniAl ile saklanan hal
     */
    private void geriSar(IslemOncesi oncesi) {
        listeleriGeriSar(oncesi);
        if (oncesi.getBasvuru() != null) {
            oncesi.getBasvuru().geriYukle(oncesi.getOncekiHali());
            oncesi.getBasvuru().kimligiGeriYukle(oncesi.getOncekiHali());
        }
        Basvuru[] icerik = oncesi.getYatakIcerikleri();
        for (int i = 0; i < yataklar.length; i++) {
            yataklar[i].bosalt();
            if (icerik[i] != null) {
                try {
                    yataklar[i].ata(icerik[i]);
                }
                catch (YatakDoluHatasi ex) {
                    // Yatak bir satır önce boşaltıldı; buraya gelinmez.
                }
            }
        }
        degisiklikler = oncesi.getDegisiklikler();
        kisiBilgileriniGeriSar(oncesi);
        ayarlar = oncesi.getAyarlar();
        Basvuru.sayaciGeriAl(oncesi.getSonrakiProtokolNo());
        KimligiBilinmeyenHasta.sayaciGeriAl(oncesi.getSonrakiGeciciNo());
    }

    /**
     * geriSar'ın 1. adımı: hasta, başvuru ve personel listelerini işlem öncesine döndürür.
     *
     * @param oncesi islemOncesiniAl ile saklanan hal
     */
    private void listeleriGeriSar(IslemOncesi oncesi) {
        if (oncesi.getHastaListesi() != null) {
            hastaListesi = oncesi.getHastaListesi();
        }
        while (hastaListesi.size() > oncesi.getHastaSayisi()) {
            hastaListesi.remove(hastaListesi.size() - 1);
        }
        while (basvuruListesi.size() > oncesi.getBasvuruSayisi()) {
            basvuruListesi.remove(basvuruListesi.size() - 1);
        }
        while (personelListesi.size() > oncesi.getPersonelSayisi()) {
            personelListesi.remove(personelListesi.size() - 1);
        }
    }

    /**
     * geriSar'ın 5. adımı: personelin şifresini ve hastanın alerji bilgisini geri yükler.
     *
     * @param oncesi islemOncesiniAl ile saklanan hal
     */
    private void kisiBilgileriniGeriSar(IslemOncesi oncesi) {
        try {
            if (oncesi.getSifresiDegisen() != null) {
                oncesi.getSifresiDegisen().kayitliSifreyiYukle(oncesi.getEskiTuz(), oncesi.getEskiOzet());
            }
            if (oncesi.getAlerjisiDegisen() != null) {
                oncesi.getAlerjisiDegisen().setAlerji(oncesi.getEskiAlerjiDurumu(), oncesi.getEskiAlerjiNotu());
            }
        }
        catch (GecersizVeriHatasi ex) {
            // Değerler aynı nesnelerden okundu, kurala uyarlar; buraya gelinmez.
        }
    }

    /**
     * Başvuruyu bulunduğu yataktan çıkarır.
     *
     * @param basvuru yataktan çıkarılacak başvuru
     * @return boşalan yatağın numarası; başvuru hiçbir yatakta değilse 0
     */
    private int yataktanCikar(Basvuru basvuru) {
        for (int i = 0; i < yataklar.length; i++) {
            // "==": aynı NESNE mi diye bakılır; yatak bu başvurunun kendisini mi tutuyor?
            if (yataklar[i].getBasvuru() == basvuru) {
                yataklar[i].bosalt();
                return i + 1;
            }
        }
        return 0;
    }

    /**
     * Hastanın kapanmamış başvurusunu arar.
     *
     * @param hasta başvurusu aranan hasta
     * @return hastanın kapanmamış başvurusu; yoksa null
     */
    private Basvuru acikBasvuruBul(Hasta hasta) {
        for (int i = 0; i < basvuruListesi.size(); i++) {
            Basvuru basvuru = basvuruListesi.get(i);
            if (basvuru.getHasta().equals(hasta) && basvuru.acikMi()) {
                return basvuru;
            }
        }
        return null;
    }

    /**
     * Hasta listesinde kimlik anahtarıyla (T.C. numarası ya da geçici numara) arar; yetki
     * denetlemez, içeride kullanılır. getTcNo() kullanılmaz: kimliği bilinmeyen hastada null'dır.
     *
     * @param kimlik aranan T.C. kimlik numarası ya da geçici numara
     * @return bu kimlikli hasta; yoksa null
     */
    private Hasta kimlikIleHastaBul(String kimlik) {
        for (int i = 0; i < hastaListesi.size(); i++) {
            // kimlikAnahtari hiçbir hastada null değildir; aranan null gelirse equals false döner.
            if (hastaListesi.get(i).kimlikAnahtari().equals(kimlik)) {
                return hastaListesi.get(i);
            }
        }
        return null;
    }

    /**
     * Metni Türkçe kurallarıyla küçük harfe çevirir ve baştaki, sondaki boşlukları atar.
     * SLAYT DIŞI: Locale. Türkçe olmayan kurallarla "I" harfi "ı" değil "i" olur,
     * "İ" ise iki karaktere dönüşür; "IŞIK" araması "ışık" adını bulamazdı.
     *
     * @param metin çevrilecek metin; null olabilir
     * @return küçük harfli metin; null gelirse boş metin
     */
    private static String kucukHarfe(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
    }

    /**
     * Tarihin bugüne ait olup olmadığına bakar.
     *
     * @param tarih bakılacak tarih
     * @return tarih bugünün tarihiyse true
     */
    private static boolean bugunMu(Date tarih) {
        GregorianCalendar verilen = new GregorianCalendar();
        verilen.setTime(tarih);
        GregorianCalendar bugun = new GregorianCalendar();
        return verilen.get(Calendar.YEAR) == bugun.get(Calendar.YEAR)
                && verilen.get(Calendar.DAY_OF_YEAR) == bugun.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * Rapora tek bir kaydın satırını yazar. Parametre arayüz türündendir: başvuru da
     * personel de gelebilir; çağrılan raporSatiri() gelen nesnenin kendi sınıfınınkidir.
     *
     * @param yazici açık rapor dosyası
     * @param kayit  Raporlanabilir'i uygulayan herhangi bir nesne
     */
    private static void raporSatiriYaz(PrintWriter yazici, Raporlanabilir kayit) {
        yazici.println("- " + kayit.raporSatiri());
    }

    /**
     * @return yedi depo (altı veri dosyası ve işlem günlüğü); dosya bilgisi, yedek ve yarım kayıt
     *         kurtarma için (dizideki her eleman farklı bir alt sınıftır)
     */
    private DosyaDeposu[] depolariVer() {
        DosyaDeposu[] depolar = {hastaDeposu, personelDeposu, basvuruDeposu, triyajGecmisiDeposu, yatakDeposu,
                ayarDeposu, islemGunlugu};
        return depolar;
    }

    /** @return YATAK_SAYISI kadar boş yatak */
    private static Yatak[] bosYataklarOlustur() {
        Yatak[] yeniYataklar = new Yatak[YATAK_SAYISI];
        for (int i = 0; i < yeniYataklar.length; i++) {
            yeniYataklar[i] = new Yatak(i + 1);
        }
        return yeniYataklar;
    }

    /**
     * İlk açılışta oturum açılabilsin diye üç uydurma personel oluşturur. T.C. numaraları
     * uydurmadır ama denetim haneleri doğrudur.
     *
     * @throws GecersizVeriHatasi değerlerden biri kurala uymazsa (program hatası, beklenmez)
     */
    private void varsayilanPersoneliOlustur() throws GecersizVeriHatasi {
        Doktor doktor = new Doktor("41000000140", "Elif", "Aydın", "D-001", "elif", "1234", "Acil Tıp");
        doktor.setYonetici(true);
        Hemsire hemsire = new Hemsire("42000000208", "Işıl", "Şimşek", "H-001", "isil", "1234", true);
        KayitGorevlisi gorevli = new KayitGorevlisi("43000000366", "Gökhan", "Yıldız", "K-001", "gokhan", "1234", 1);
        personelListesi.add(doktor);
        personelListesi.add(hemsire);
        personelListesi.add(gorevli);
    }

    // ================================================================== iç sınıf

    /*
     * İÇ SINIF: Geri alma listesindeki tek bir kayıt. Başvurunun değişiklikten önceki
     * kopyasını ve değişikliği yapan işlemin kodunu birlikte tutar; işlem kodu, geri almayı
     * isteyenin o işlemi yapmaya yetkisi olup olmadığına bakmak için gerekir (ör. kayıt
     * görevlisi doktorun taburcu kararını geri alamasın).
     * static: dış sınıfın alanlarını kullanmaz. private: yalnızca bu sınıf kullanır.
     */
    private static class DegisiklikKaydi {

        private Basvuru oncekiHali;
        private int islem;

        /**
         * @param oncekiHali değişiklikten önce alınan kopya
         * @param islem      değişikliği yapan işlemin kodu (Islem sınıfından)
         */
        DegisiklikKaydi(Basvuru oncekiHali, int islem) {
            this.oncekiHali = oncekiHali;
            this.islem = islem;
        }

        /** @return değişiklikten önce alınan kopya */
        public Basvuru getOncekiHali() {
            return oncekiHali;
        }

        /** @return değişikliği yapan işlemin kodu */
        public int getIslem() {
            return islem;
        }
    }

    /*
     * İÇ SINIF: Bir işlem başlamadan önce, o işlemin değiştirebileceği her şeyin saklanan hali.
     * Kayıt başarısız olursa geriSar bu nesneden okuyarak belleği eski haline döndürür.
     * Listelerin kendisi değil BOYLARI saklanır: işlemler listeye yalnızca sona ekleme yapar,
     * fazlası silinince liste eski haline döner. Yataklar için yalnızca hangi başvurunun
     * hangi yatakta olduğu saklanır (12 referans). static: dış sınıfın alanlarını kullanmaz.
     */
    private static class IslemOncesi {

        private Basvuru basvuru;
        private Basvuru oncekiHali;
        private Basvuru[] yatakIcerikleri;
        private int hastaSayisi;
        private int basvuruSayisi;
        private int personelSayisi;
        private ArrayList<DegisiklikKaydi> degisiklikler;
        private int sonrakiProtokolNo;
        /** Şifresi değişecek personel; şifre değişmeyecekse null. */
        private Personel sifresiDegisen;
        private String eskiTuz;
        private String eskiOzet;
        /** Alerji bilgisi değişecek hasta; değişmeyecekse null. */
        private Hasta alerjisiDegisen;
        private int eskiAlerjiDurumu;
        private String eskiAlerjiNotu;
        /** Hasta listesinin tam kopyası; yalnızca listeden çıkarma yapan işlem (kimlik bağlama) saklar. */
        private ArrayList<Hasta> hastaListesi;
        private int sonrakiGeciciNo;
        private Ayarlar ayarlar;

        /**
         * @param basvuru           değişecek başvuru; yoksa null
         * @param oncekiHali        başvurunun clone() kopyası; başvuru yoksa null
         * @param yatakIcerikleri   her yatakta yatan başvuru (boşsa null)
         * @param hastaSayisi       hasta listesinin boyu
         * @param basvuruSayisi     başvuru listesinin boyu
         * @param personelSayisi    personel listesinin boyu
         * @param degisiklikler     geri alma listesinin kopyası
         * @param sonrakiProtokolNo protokol sayacının değeri
         */
        IslemOncesi(Basvuru basvuru, Basvuru oncekiHali, Basvuru[] yatakIcerikleri, int hastaSayisi,
                    int basvuruSayisi, int personelSayisi, ArrayList<DegisiklikKaydi> degisiklikler,
                    int sonrakiProtokolNo) {
            this.basvuru = basvuru;
            this.oncekiHali = oncekiHali;
            this.yatakIcerikleri = yatakIcerikleri;
            this.hastaSayisi = hastaSayisi;
            this.basvuruSayisi = basvuruSayisi;
            this.personelSayisi = personelSayisi;
            this.degisiklikler = degisiklikler;
            this.sonrakiProtokolNo = sonrakiProtokolNo;
        }

        /**
         * Geçici numara sayacını ve ayarların kopyasını saklar.
         *
         * @param sonrakiGeciciNo KimligiBilinmeyenHasta sayacının değeri
         * @param ayarlarKopyasi  ayarların clone() kopyası
         */
        void sayacVeAyarlariSakla(int sonrakiGeciciNo, Ayarlar ayarlarKopyasi) {
            this.sonrakiGeciciNo = sonrakiGeciciNo;
            this.ayarlar = ayarlarKopyasi;
        }

        /**
         * Alerji bilgisi değişecek hastanın şu anki alerji durumunu ve notunu saklar.
         *
         * @param hasta alerji bilgisi değişecek hasta
         */
        void alerjiyiSakla(Hasta hasta) {
            this.alerjisiDegisen = hasta;
            this.eskiAlerjiDurumu = hasta.getAlerjiDurumu();
            this.eskiAlerjiNotu = hasta.getAlerjiNotu();
        }

        /**
         * Hasta listesinin tam kopyasını saklar (liste değil, içindeki referanslar kopyalanır).
         *
         * @param liste şu anki hasta listesi
         */
        void hastaListesiniSakla(ArrayList<Hasta> liste) {
            this.hastaListesi = new ArrayList<Hasta>();
            for (int i = 0; i < liste.size(); i++) {
                this.hastaListesi.add(liste.get(i));
            }
        }

        /**
         * Şifresi değişecek personelin şu anki tuzunu ve özetini saklar.
         *
         * @param personel şifresi değişecek personel
         */
        void sifreyiSakla(Personel personel) {
            this.sifresiDegisen = personel;
            this.eskiTuz = personel.getSifreTuzu();
            this.eskiOzet = personel.getSifreOzeti();
        }

        /** @return değişecek başvuru; yoksa null */
        public Basvuru getBasvuru() {
            return basvuru;
        }

        /** @return başvurunun işlemden önceki kopyası; başvuru yoksa null */
        public Basvuru getOncekiHali() {
            return oncekiHali;
        }

        /** @return işlemden önce her yatakta yatan başvuru */
        public Basvuru[] getYatakIcerikleri() {
            return yatakIcerikleri;
        }

        /** @return işlemden önceki hasta sayısı */
        public int getHastaSayisi() {
            return hastaSayisi;
        }

        /** @return işlemden önceki başvuru sayısı */
        public int getBasvuruSayisi() {
            return basvuruSayisi;
        }

        /** @return işlemden önceki personel sayısı */
        public int getPersonelSayisi() {
            return personelSayisi;
        }

        /** @return işlemden önceki geri alma listesinin kopyası */
        public ArrayList<DegisiklikKaydi> getDegisiklikler() {
            return degisiklikler;
        }

        /** @return işlemden önceki protokol sayacı */
        public int getSonrakiProtokolNo() {
            return sonrakiProtokolNo;
        }

        /** @return şifresi değişen personel; yoksa null */
        public Personel getSifresiDegisen() {
            return sifresiDegisen;
        }

        /** @return işlemden önceki şifre tuzu */
        public String getEskiTuz() {
            return eskiTuz;
        }

        /** @return işlemden önceki şifre özeti */
        public String getEskiOzet() {
            return eskiOzet;
        }

        /** @return alerji bilgisi değişen hasta; yoksa null */
        public Hasta getAlerjisiDegisen() {
            return alerjisiDegisen;
        }

        /** @return işlemden önceki alerji durumu */
        public int getEskiAlerjiDurumu() {
            return eskiAlerjiDurumu;
        }

        /** @return işlemden önceki alerji notu */
        public String getEskiAlerjiNotu() {
            return eskiAlerjiNotu;
        }

        /** @return hasta listesinin işlem öncesi kopyası; saklanmadıysa null */
        public ArrayList<Hasta> getHastaListesi() {
            return hastaListesi;
        }

        /** @return işlemden önceki geçici numara sayacı */
        public int getSonrakiGeciciNo() {
            return sonrakiGeciciNo;
        }

        /** @return işlemden önceki ayarların kopyası */
        public Ayarlar getAyarlar() {
            return ayarlar;
        }
    }
}
