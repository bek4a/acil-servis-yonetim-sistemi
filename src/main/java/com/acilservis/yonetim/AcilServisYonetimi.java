package com.acilservis.yonetim;

import com.acilservis.istisna.AcilServisHatasi;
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
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;
import com.acilservis.model.Yatak;
import com.acilservis.triyaj.TriyajDegerlendirici;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.triyaj.TriyajOnerisi;
import com.acilservis.veri.IslemGunlugu;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.veri.YedekBilgisi;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/*
 * DOSYA  : AcilServisYonetimi.java
 * GÖREVİ : Arayüzlerin (JavaFX uygulaması, konsol menüsü, panonun tanıtım kipi) çağırdığı TEK
 *          giriş noktasıdır: bir cephe (facade). Hasta, başvuru ve personel listelerini, gözlem
 *          yataklarını ve yerel ayarları tutar. Her işlemde yetkiye baktırır, değişikliği model
 *          sınıflarına yaptırır, kaydeder, günlüğe yazar ve dinleyicilere haber verir. İşin
 *          ayrıntısını aşağıdaki haritadaki sınıflara devreder.
 * HARİTA : Bu sınıfın işi devrettiği sınıflar (paket yazılmayanlar yonetim paketindedir):
 *            YetkiDenetcisi            oturumdaki personel; "bu rol bu işlemi yapabilir mi"
 *            IslemOncesi               işlemden önceki hal; kayıt başarısız olursa geri sarma
 *            GeriAlmaGecmisi           "geri al" kayıtları (iç sınıf DegisiklikKaydi)
 *            DegisiklikDinleyicisi     kaydedilmiş her değişiklikten haber alan arayüz
 *            IstatistikHesaplayici     bir zaman aralığının sayıları (SureIstatistigi ile)
 *            RaporHazirlayici          günlük ve nöbet devir raporunun içeriği (Rapor,
 *                                      RaporBolumu, RaporSatiri)
 *            RaporYazici               raporu dosyaya yazan soyut sınıf: MetinRaporYazici,
 *                                      CsvRaporYazici, HtmlRaporYazici
 *            SunumVerisi               boş klasöre her seferinde aynı görünen gösterim verisi
 *            VeriDosyalari             bütün disk işleri: dosyaları doğru sırayla okuma, altı
 *                                      dosyanın "ya hepsi ya hiçbiri" kaydı (veri.IkiAsamaliKayit),
 *                                      kilit (veri.VeriKilidi), günlük otomatik yedek, yedek
 *                                      listeleme ve geri yükleme (veri.VeriYedekleyici)
 *            triyaj.TriyajDegerlendirici  triyaj ÖNERİSİ (kararı personel verir)
 *            veri.IslemGunlugu         her işlemin satırı (VeriDosyalari'ndan alınır)
 * KAVRAM : Kapsülleme -> listeler private; dışarıya listenin kendisi değil kopyası verilir  Slide01 s.51-54
 *          (kopya SIĞDIR: listedeki nesneler ortaktır, bkz. getYataklar)
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                             Slide01 s.62-66
 * KAVRAM : Aşırı yükleme -> hastaKaydet, hastaAra, hastaGecmisi, yatakAta, listele, triyajYap,
 *          veriyiYukle, gunlukRaporYaz, nobetDevirRaporuYaz               Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> çok sorumluluğu olan sınıf birkaç sınıfa
 *          ayrıldı; bu sınıf işini alan olarak tuttuğu yardımcı nesnelere yaptırır (yetki,
 *          geriAlmaGecmisi, dosyalar ...)                                Slide04 s.39-40
 * KAVRAM : instanceof ve casting                                          Slide02 s.34-37
 * KAVRAM : Comparable ile muayene sırası; slayttaki Arrays.sort'un ArrayList için olanı
 *          Collections.sort kullanılır                                      Slide04 s.23-28
 *          (triyaj sırası ve hasta geçmişi için ikinci bir sıra: GelisZamaniKarsilastirici)
 * KAVRAM : Olay, kaynak, dinleyici -> bu sınıf kaynaktır; dinleyicileri bir listede tutar,
 *          kaydedilmiş her değişiklikten sonra hepsini çağırır             Slide05 s.11-13
 * KAVRAM : Nesne dizisi -> Yatak[]                                         Slide01 s.70-73
 * KAVRAM : throws ile bildirme, throw ile atma, özel istisna sınıfları    Slide03 s.15-17, s.40-41
 * KAVRAM : Yakalayıp geri sardıktan sonra aynı istisnayı yeniden atma (throw ex)  Slide03 s.23
 * KAVRAM : finally -> yükleme yarıda kalırsa veri kilidi bırakılır         Slide03 s.24
 * KAVRAM : File sınıfının length() ve lastModified() metotları            Slide03 s.43-46
 * İLİŞKİ : haritadaki yardımcı sınıflar (VeriDosyalari, YetkiDenetcisi, IslemOncesi,
 *          GeriAlmaGecmisi, RaporHazirlayici, IstatistikHesaplayici, TriyajDegerlendirici,
 *          DegisiklikDinleyicisi), model paketi (Hasta, KimligiBilinmeyenHasta, Basvuru,
 *          TriyajKaydi, Ayarlar ...), istisna paketi. Arayüz yalnızca bu sınıfı tanır;
 *          yardımcıların çoğu paket görünürlüğündedir.
 * NEDEN  : Yetki denetimi, kaydetme ve günlüğe yazma her işlemde tekrarlanır. Bu adımlar
 *          ekran denetleyicilerine dağılsaydı birinde unutulabilirdi; burada tek yerdedir.
 *          AKIŞ (veriyi değiştiren her işlemde aynı sıra):
 *            1) yetki.yetkiDenetle: oturum açan rol bu işlemi yapabilir mi,
 *            2) islemOncesiniAl: değişebilecek her şeyin o anki hali bir IslemOncesi nesnesinde
 *               saklanır (başvurunun clone() kopyası, yatakların içeriği, liste boyları, geri
 *               alma listesi, ayarlar, sayaçlar),
 *            3) model metodu (triyajUygula, muayeneyeAl, kapat ...) değişikliği yapar;
 *               kural dışıysa istisna atar ve hiçbir şey değişmez,
 *            4) geriAlmaGecmisi.ekle: başvurunun kopyası geri alma listesine eklenir,
 *            5) kaydetVeGunlugeYaz: altı dosya "ya hepsi ya hiçbiri" kuralıyla yazılır
 *               (IkiAsamaliKayit; günün ilk kaydından önce otomatik yedek alınır), günlüğe
 *               satır düşer, dinleyiciler çağrılır. Kayıt başarısız olursa IslemOncesi.geriSar
 *               2. adımda saklananı geri yükler, dinleyici çağrılmaz ve istisna çağırana ulaşır:
 *               başarısız bir işlemden sonra bellek de disk de işlemden önceki halindedir.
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
 *          (Triyaj.hedefDakika); "uzun bekleme" eşiği, saklanan yedek sayısı ve nöbet süresi gibi
 *          öbür sayılar proje varsayımıdır / yerel ayardır (Ayarlar).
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
     * Nöbet devir raporunda varsayılan nöbet süresi, saat. PROJE VARSAYIMI: Tebliğ'de yoktur;
     * sekiz saatlik vardiya seçildi, rapor yazılırken başka bir süre verilebilir.
     */
    public static final int VARSAYILAN_NOBET_SAATI = 8;
    /** Nöbet süresinin alabileceği en büyük değer, saat (proje kararı: iki gün). */
    public static final int EN_UZUN_NOBET_SAATI = 48;
    /** sonSaatlerinIstatistigi'nin alabileceği en uzun aralık, saat (proje kararı: 30 gün). */
    public static final int EN_UZUN_ISTATISTIK_SAATI = 720;
    /** Raporların yazıldığı, veri klasörünün içindeki alt klasörün adı. */
    public static final String RAPOR_KLASORU_ADI = "raporlar";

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

    /** Veri klasöründeki dosyaların disk işleri: okuma, kayıt, kilit, yedek (bkz. VeriDosyalari). */
    private VeriDosyalari dosyalar;
    /** İşlem günlüğü; dosyalar nesnesinin günlüğüdür, her işlem buraya bir satır yazar. */
    private IslemGunlugu islemGunlugu;

    /** Yerel ayarlar (uzun bekleme eşiği ...); veriyiYukle ayarlar.txt'den okur. */
    private Ayarlar ayarlar = new Ayarlar();

    /** Son hasta kaydında alerji bilgisinin kayda nasıl katıldığı; değişiklik yoksa null. */
    private String sonKayitUyarisi;

    /** Son yüklemede kullanıcıya gösterilmesi gereken uyarılar (kurtarma, dönüştürme, devralma). */
    private ArrayList<String> yuklemeUyarilari = new ArrayList<String>();

    /** Oturumdaki personel ve yetki denetimi. */
    private YetkiDenetcisi yetki = new YetkiDenetcisi();

    /** "Geri al" kayıtları. */
    private GeriAlmaGecmisi geriAlmaGecmisi = new GeriAlmaGecmisi();

    /**
     * Kaydedilmiş her değişiklikten sonra çağrılacak dinleyiciler; düğmenin ActionListener
     * listesinin karşılığıdır (bkz. DegisiklikDinleyicisi).
     */
    private ArrayList<DegisiklikDinleyicisi> dinleyiciler = new ArrayList<DegisiklikDinleyicisi>();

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
        dosyalar = new VeriDosyalari(veriKlasoru);
        islemGunlugu = dosyalar.getIslemGunlugu();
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
        String devralma = dosyalar.kilidiAl(eskiKilidiDevral);
        boolean basarili = false;
        try {
            if (devralma != null) {
                uyariEkle(devralma);
            }
            String kurtarma = dosyalar.yarimKaydiTamamla();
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
                dosyalar.kilidiBirak();
            }
        }
    }

    /**
     * Bütün veri dosyalarını okutur (VeriDosyalari.oku: doğru sıra, bozuk satırda yedek) ve
     * alanlara atar. Personel dosyası hiç yoksa (ilk açılış) üç varsayılan personel oluşturur.
     * AKIŞ:
     *   1) dosyalar okunur; okuma yarıda kalırsa istisna atılır ve alanlar değişmez,
     *   2) okunanlar alanlara atanır; açık oturum ve geri alma kayıtları silinir,
     *   3) personel dosyası yoksa varsayılan personel oluşturulur; eski biçimliyse yeni
     *      biçimle yeniden yazılır (bkz. ilkKayitlariYap),
     *   4) günlüğe bir satır yazılır.
     *
     * @throws VeriDosyasiHatasi dosyalardan biri okunamazsa, personel okunamadıysa ya da yedek alınamazsa
     * @throws GecersizVeriHatasi varsayılan personel oluşturulamazsa (program hatası)
     */
    private void dosyalariOkuVeAta() throws VeriDosyasiHatasi, GecersizVeriHatasi {
        VeriDosyalari.OkunanVeri okunan = dosyalar.oku(YATAK_SAYISI);
        // Hepsi sorunsuz okunduktan sonra atanır; okuma yarıda kalırsa eski veriler bozulmaz.
        personelListesi = okunan.getPersonel();
        hastaListesi = okunan.getHastalar();
        basvuruListesi = okunan.getBasvurular();
        yataklar = okunan.getYataklar();
        ayarlar = okunan.getAyarlar();
        // Eski nesnelere ait oturum ve geri alma kayıtları artık geçersizdir.
        yetki.setAktifPersonel(null);
        geriAlmaGecmisi.temizle();

        ilkKayitlariYap(okunan.getEskiBicimSatirSayisi());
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
                    + dosyalar.getSonYedekKlasoru().getAbsolutePath()
                    + " klasöründedir ve düz metin şifre içerir; denetlendikten sonra silinmesi önerilir");
        }
    }

    /**
     * Altı veri dosyasını "ya hepsi ya hiçbiri" kuralıyla yazar: hastalar, personel, başvurular,
     * triyaj geçmişi, yataklar ve yerel ayarlar. Ayrıntı VeriDosyalari.kaydet'tedir: kilit
     * denetlenir, günün ilk kaydından önce otomatik yedek alınır, iki aşamalı kayıt yapılır,
     * kilidin zamanı yenilenir.
     *
     * @throws VeriDosyasiHatasi kilit bu nesnede değilse (VeriKilitliHatasi) ya da dosyalardan
     *                           biri yazılamazsa; bu durumda diskteki dosyalar değişmemiştir
     */
    public void veriyiKaydet() throws VeriDosyasiHatasi {
        dosyalar.kaydet(hastaListesi, personelListesi, basvuruListesi, yataklar, ayarlar);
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
        if (dosyalar.isKilitBende()) {
            islemGunlugu.yaz("Program kapatıldı; veri kilidi bırakıldı");
        }
        dosyalar.kilidiBirak();
    }

    /** @return bu nesne veri yazmak için açıksa (kilit bizdeyse) true */
    public boolean isYazmayaAcik() {
        return dosyalar.isKilitBende();
    }

    /** @return veri klasöründeki kilit dosyası (ekranda "kilit nerede" göstermek için) */
    public File getKilitDosyasi() {
        return dosyalar.getKilitDosyasi();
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
        return dosyalar.getAtlananSatirSayisi();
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
        yetki.setAktifPersonel(null);
        for (int i = 0; i < personelListesi.size(); i++) {
            Personel personel = personelListesi.get(i);
            if (personel.getKullaniciAdi().equals(kullaniciAdi) && personel.sifreDogruMu(sifre)) {
                yetki.setAktifPersonel(personel);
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
        if (yetki.getAktifPersonel() != null) {
            islemGunlugu.yaz("Oturum kapatıldı", yetki.getAktifPersonel());
        }
        yetki.setAktifPersonel(null);
    }

    /** @return oturum açmış personel; kimse oturum açmadıysa null */
    public Personel getAktifPersonel() {
        return yetki.getAktifPersonel();
    }

    // ================================================================== değişiklik dinleyicileri

    /**
     * Kaydedilmiş her değişiklikten sonra haber alacak bir dinleyici ekler (düğmenin
     * addActionListener metodunun karşılığı, Slide05 s.11-13). Aynı dinleyici iki kez eklenmez.
     *
     * @param dinleyici eklenecek dinleyici; null ise bir şey yapılmaz
     */
    public void dinleyiciEkle(DegisiklikDinleyicisi dinleyici) {
        if (dinleyici != null && !dinleyiciler.contains(dinleyici)) {
            dinleyiciler.add(dinleyici);
        }
    }

    /**
     * Dinleyiciyi listeden çıkarır; bundan sonra haber almaz. Ekran kapanırken çağrılmalıdır,
     * yoksa kapanmış ekran haber almaya devam eder.
     *
     * @param dinleyici çıkarılacak dinleyici; listede yoksa bir şey yapılmaz
     */
    public void dinleyiciCikar(DegisiklikDinleyicisi dinleyici) {
        dinleyiciler.remove(dinleyici);
    }

    /** @return kayıtlı dinleyici sayısı */
    public int getDinleyiciSayisi() {
        return dinleyiciler.size();
    }

    /**
     * Kaynak (bu sınıf) olay olunca listedeki her dinleyiciyi bir kez çağırır. Yalnızca kayıt
     * başarıyla yapıldıktan ve günlüğe yazıldıktan sonra çağrılır.
     * AKIŞ:
     *   1) listenin kopyası alınır: bir dinleyici çağrılırken kendini listeden çıkarırsa (ör. ekran
     *      kapanırken) döngü bozulmasın,
     *   2) her dinleyicinin veriDegisti metodu sırayla çağrılır,
     *   3) bir dinleyici istisna atarsa günlüğe yazılır ve sıradakine geçilir: değişiklik zaten
     *      kaydedilmiştir, geri alınmaz; öbür dinleyiciler de haber almalıdır.
     *
     * @param aciklama değişikliği anlatan cümle (günlüğe yazılanla aynı)
     */
    private void dinleyicileriCagir(String aciklama) {
        ArrayList<DegisiklikDinleyicisi> kopya = new ArrayList<DegisiklikDinleyicisi>();
        for (int i = 0; i < dinleyiciler.size(); i++) {
            kopya.add(dinleyiciler.get(i));
        }
        for (int i = 0; i < kopya.size(); i++) {
            try {
                kopya.get(i).veriDegisti(aciklama);
            }
            catch (RuntimeException ex) {
                // Kontrolsüz istisna da yakalanabilir (Slide03 s.11-13); dinleyicinin hatası işlemi bozmaz.
                islemGunlugu.yaz("Değişiklik dinleyicisi hata verdi (işlem kaydedildi, sıradaki dinleyiciye "
                        + "geçildi): " + ex);
            }
        }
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
        yetki.yetkiDenetle(Islem.HASTA_KAYDI);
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.yetkiDenetle(Islem.TRIYAJ);
        Basvuru basvuru = basvuruBul(protokolNo);
        if (basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR) {
            throw new GecersizVeriHatasi("Durum", Durum.adiniVer(basvuru.getDurum()),
                    "triyajı zaten yapılmış; düzey yeniden triyajla, değişiklik nedeni yazılarak değiştirilir");
        }
        TriyajOnerisi oneri = triyajOnerisiVer(vital);
        String temizGerekce = gerekceDenetle(oneri, kod, gerekce);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.triyajUygula(triyajKaydiKur(basvuru, kod, vital, oneri, temizGerekce));
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), Islem.TRIYAJ);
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
        yetki.yetkiDenetle(Islem.TRIYAJ);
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
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), Islem.TRIYAJ);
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
                vital, yetki.getAktifPersonel().getSicilNo(), yetki.getAktifPersonel().getAdSoyad(), gerekce);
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
        yetki.yetkiDenetle(Islem.MUAYENE);
        // Muayene yetkisi yalnızca doktordadır; dönüşüm güvenli olsun diye tür yine de sınanır.
        Personel aktif = yetki.getAktifPersonel();
        if (!(aktif instanceof Doktor)) {
            throw new YetkisizIslemHatasi("Hastayı muayeneye yalnızca doktor çağırabilir");
        }
        Doktor doktor = (Doktor) aktif;
        ArrayList<Basvuru> sira = muayeneSirasi();
        if (sira.isEmpty()) {
            throw new KayitBulunamadiHatasi("Muayene bekleyen hasta yok");
        }
        // muayeneSirasi sıralı döndürür; ilk eleman en öncelikli olandır.
        Basvuru siradaki = sira.get(0);
        IslemOncesi oncesi = islemOncesiniAl(siradaki);
        siradaki.muayeneyeAl(doktor);
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), Islem.MUAYENE);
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
        yetki.yetkiDenetle(Islem.MUAYENE);
        Basvuru basvuru = basvuruBul(protokolNo);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.kapat(cikisDurumu, taniNotu);
        // kapat() başarılı olduysa yatak boşaltılır; başarısız olsaydı yatak dolu kalırdı.
        int bosalanYatak = yataktanCikar(basvuru);
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), Islem.MUAYENE);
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
        yetki.yetkiDenetle(Islem.MUAYENE);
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
        yetki.yetkiDenetle(Islem.HATALI_KAYIT);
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
        yetki.yetkiDenetle(islem);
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
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), islem);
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
        yetki.yetkiDenetle(Islem.YATAK_YONETIMI);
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
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), Islem.YATAK_YONETIMI);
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
        yetki.yetkiDenetle(Islem.YATAK_YONETIMI);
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
        yetki.yetkiDenetle(Islem.YATAK_YONETIMI);
        yatakNoDenetle(yatakNo);
        Yatak yatak = yataklar[yatakNo - 1];
        if (!yatak.isDolu()) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo), "yatak zaten boş");
        }
        Basvuru basvuru = yatak.getBasvuru();
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        basvuru.gozlemdenCikar();
        yatak.bosalt();
        geriAlmaGecmisi.ekle(oncesi.getOncekiHali(), Islem.YATAK_YONETIMI);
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        int eski = ayarlar.getUzunBeklemeEsigiDakika();
        IslemOncesi oncesi = islemOncesiniAl(null);
        ayarlar.setUzunBeklemeEsigiDakika(dakika);
        kaydetVeGunlugeYaz("Yerel ayar değişti: uzun bekleme eşiği " + eski + " -> " + dakika + " dk", oncesi);
    }

    /** @return saklanan en çok yedek sayısı (yerel ayar, proje varsayımı; varsayılanı 10) */
    public int getSaklananYedekSayisi() {
        return ayarlar.getSaklananYedekSayisi();
    }

    /**
     * Saklanacak en çok yedek sayısını değiştirir ve ayarlar.txt'ye kaydeder (yalnızca yönetici).
     * Yeni sayı, bir sonraki yedekte uygulanır (fazla yedekler o zaman silinir).
     *
     * @param sayi yeni sayı (Ayarlar.YEDEK_SAYISI_EN_AZ ile YEDEK_SAYISI_EN_COK arası)
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  değer sınır dışındaysa (alan adı "Saklanan yedek sayısı")
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa (eski sayı geri gelir)
     */
    public void saklananYedekSayisiniDegistir(int sayi)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        int eski = ayarlar.getSaklananYedekSayisi();
        IslemOncesi oncesi = islemOncesiniAl(null);
        ayarlar.setSaklananYedekSayisi(sayi);
        kaydetVeGunlugeYaz("Yerel ayar değişti: saklanan yedek sayısı " + eski + " -> " + sayi, oncesi);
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
        yetki.oturumDenetle();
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
        yetki.yetkiDenetle(Islem.HASTA_KAYDI, Islem.TRIYAJ);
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
        yetki.yetkiDenetle(Islem.HASTA_KAYDI);
        Basvuru basvuru = basvuruBul(protokolNo);
        if (!(basvuru.getHasta() instanceof KimligiBilinmeyenHasta)) {
            throw new GecersizVeriHatasi("Protokol no", String.valueOf(protokolNo),
                    "bu başvurunun hastasının kimliği zaten biliniyor");
        }
        KimligiBilinmeyenHasta gecici = (KimligiBilinmeyenHasta) basvuru.getHasta();
        Hasta hedef = kimlikHedefiniBul(basvuru, gecici, tcNo, ad, soyad, dogumTarihi, kanGrubu);
        boolean yeniHasta = !hastaListesi.contains(hedef);
        IslemOncesi oncesi = islemOncesiniAl(basvuru);
        oncesi.hastaListesiniSakla();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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
        yetki.oturumDenetle();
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

    // ================================================================== istatistik

    /**
     * Verilen zaman aralığında gelen başvuruların sayılarını hesaplayan nesneyi verir (saatlik
     * gelişler, düzeye ve sonuca göre sayılar, süreler, Kırmızı 2 hedef oranı, doluluk).
     *
     * @param baslangic aralığın başı (dahil)
     * @param bitis     aralığın sonu (hariç)
     * @return hesaplayıcı; sayıları ekran ya da rapor ondan ister
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  tarihlerden biri boşsa ya da bitiş başlangıçtan önceyse
     */
    public IstatistikHesaplayici istatistik(Date baslangic, Date bitis) throws YetkisizIslemHatasi, GecersizVeriHatasi {
        yetki.oturumDenetle();
        return new IstatistikHesaplayici(basvuruListesi, yataklar, baslangic, bitis);
    }

    /**
     * Son "saat" saatin istatistiği (ör. özet ekranında "son 24 saat").
     *
     * @param saat geriye doğru kaç saat (1 ile EN_UZUN_ISTATISTIK_SAATI arası)
     * @return hesaplayıcı
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  saat sınır dışındaysa (alan adı "Saat")
     */
    public IstatistikHesaplayici sonSaatlerinIstatistigi(int saat) throws YetkisizIslemHatasi, GecersizVeriHatasi {
        yetki.oturumDenetle();
        if (saat < 1 || saat > EN_UZUN_ISTATISTIK_SAATI) {
            throw new GecersizVeriHatasi("Saat", String.valueOf(saat), "1 ile " + EN_UZUN_ISTATISTIK_SAATI + " arasında olmalı");
        }
        Date simdi = new Date();
        // Bitiş bir dakika sonrası: tam bu anda gelen başvuru da aralığa girsin.
        return istatistik(new Date(simdi.getTime() - saat * 3600000L), new Date(simdi.getTime() + 60000L));
    }

    /**
     * Verilen aralıkta gelen bütün başvurular (açık ve kapalı), en eski geliş önce.
     *
     * @param baslangic aralığın başı (dahil)
     * @param bitis     aralığın sonu (hariç)
     * @return aralıkta gelen başvurular; hiç yoksa boş liste
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  tarihlerden biri boşsa ya da bitiş başlangıçtan önceyse
     */
    public ArrayList<Basvuru> gelenBasvurular(Date baslangic, Date bitis) throws YetkisizIslemHatasi, GecersizVeriHatasi {
        yetki.oturumDenetle();
        if (baslangic == null || bitis == null || bitis.before(baslangic)) {
            throw new GecersizVeriHatasi("Zaman aralığı", null, "başlangıç ve bitiş dolu olmalı, bitiş başlangıçtan önce olamaz");
        }
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            Date gelis = basvuruListesi.get(i).getGelisZamani();
            if (!gelis.before(baslangic) && gelis.before(bitis)) {
                liste.add(basvuruListesi.get(i));
            }
        }
        Collections.sort(liste, new GelisZamaniKarsilastirici(false));
        return liste;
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
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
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
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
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
        yetki.oturumDenetle();
        Personel aktif = yetki.getAktifPersonel();
        if (!aktif.sifreDogruMu(eskiSifre)) {
            islemGunlugu.yaz("Başarısız şifre değiştirme denemesi (eski şifre yanlış)", aktif);
            throw new GecersizVeriHatasi("Eski şifre", "****", "yanlış");
        }
        if (aktif.sifreDogruMu(yeniSifre)) {
            throw new GecersizVeriHatasi("Yeni şifre", "****", "eski şifreyle aynı olamaz");
        }
        IslemOncesi oncesi = islemOncesiniAl(null);
        oncesi.sifreyiSakla(aktif);
        aktif.setSifre(yeniSifre);
        kaydetVeGunlugeYaz("Şifre değiştirildi", oncesi);
    }

    // ================================================================== geri alma

    /**
     * Başvurudaki son değişikliği geri alır. Aynı başvuru için art arda çağrılırsa bir
     * önceki değişikliğe döner. Geri alma kayıtları yalnızca bellekte tutulur; program
     * kapanınca silinir.
     * AKIŞ:
     *   1) bu başvurunun en son kaydı geri alma geçmişinde sondan başa doğru aranır,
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
        yetki.oturumDenetle();
        int yer = geriAlmaGecmisi.sonKayitYeri(protokolNo);
        if (yer == -1) {
            throw new KayitBulunamadiHatasi(protokolNo + " protokol numaralı başvuruda geri alınacak değişiklik yok");
        }
        yetki.yetkiDenetle(geriAlmaGecmisi.islem(yer));
        Basvuru basvuru = basvuruBul(protokolNo);
        Basvuru oncekiHali = geriAlmaGecmisi.oncekiHali(yer);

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
        geriAlmaGecmisi.sil(yer);
        kaydetVeGunlugeYaz("Geri alındı: protokol " + protokolNo + ", şimdiki durum "
                + Durum.adiniVer(basvuru.getDurum()), oncesi);
    }

    // ================================================================== rapor, dosya bilgisi, yedek

    /**
     * Günlük raporu verilen dosyaya düz metin olarak yazar: bütün personel, bugün gelen ve hâlâ
     * açık olan başvurular, özet sayılar. İçeriği RaporHazirlayici hazırlar, MetinRaporYazici yazar.
     *
     * @param hedef raporun yazılacağı dosya
     * @return rapora yazılan kayıt (personel ve başvuru) sayısı
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws VeriDosyasiHatasi   dosya yazılamazsa
     */
    public int gunlukRaporYaz(File hedef) throws YetkisizIslemHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        Rapor rapor = new RaporHazirlayici(this).gunlukRapor(bugunGelenVeAciklar());
        int yazilan = new MetinRaporYazici().yaz(rapor, hedef);
        islemGunlugu.yaz("Günlük rapor yazıldı: " + hedef.getName() + " (" + yazilan + " kayıt)", yetki.getAktifPersonel());
        return yazilan;
    }

    /**
     * Günlük raporu raporlar klasörüne, tarihli adla ve istenen biçimde yazar
     * (ör. veri/raporlar/gunluk-rapor-2026-12-08_14-05-09.html).
     *
     * @param bicim RaporYazici.METIN, RaporYazici.CSV ya da RaporYazici.HTML
     * @return yazılan dosya
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  biçim geçersizse
     * @throws VeriDosyasiHatasi   klasör oluşturulamaz ya da dosya yazılamazsa
     */
    public File gunlukRaporYaz(int bicim) throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        RaporYazici yazici = RaporYazici.olustur(bicim);
        Rapor rapor = new RaporHazirlayici(this).gunlukRapor(bugunGelenVeAciklar());
        return raporuKlasoreYaz(rapor, yazici, "gunluk-rapor");
    }

    /**
     * Nöbet devir raporunu varsayılan nöbet süresiyle (VARSAYILAN_NOBET_SAATI, proje varsayımı)
     * yazar. İşi iki parametreli metoda devreder.
     *
     * @param bicim RaporYazici.METIN, RaporYazici.CSV ya da RaporYazici.HTML
     * @return yazılan dosya
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  biçim geçersizse
     * @throws VeriDosyasiHatasi   klasör oluşturulamaz ya da dosya yazılamazsa
     */
    public File nobetDevirRaporuYaz(int bicim) throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        return nobetDevirRaporuYaz(bicim, VARSAYILAN_NOBET_SAATI);
    }

    /**
     * Nöbet devir raporunu raporlar klasörüne, tarihli adla yazar: açık başvurular alan alan ve
     * düzeye göre bekleme süreleriyle, Ek-4 süre hedefi aşılanlar, dolu yataklar, alerji uyarısı
     * olanlar, kimliği bilinmeyenler ve nöbetin sayıları (bkz. RaporHazirlayici). Oturum açmış her
     * personel yazabilir: nöbeti devreden doktor da hemşire de olabilir ve rapor, ekranlarda zaten
     * görülen bilgilerden oluşur.
     *
     * @param bicim      RaporYazici.METIN, RaporYazici.CSV ya da RaporYazici.HTML
     * @param nobetSaati nöbetin süresi, saat (1 ile EN_UZUN_NOBET_SAATI arası); özet sayılar bu süreyi kapsar
     * @return yazılan dosya
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     * @throws GecersizVeriHatasi  biçim ya da nöbet süresi geçersizse (alan adı "Nöbet süresi")
     * @throws VeriDosyasiHatasi   klasör oluşturulamaz ya da dosya yazılamazsa
     */
    public File nobetDevirRaporuYaz(int bicim, int nobetSaati)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetki.oturumDenetle();
        if (nobetSaati < 1 || nobetSaati > EN_UZUN_NOBET_SAATI) {
            throw new GecersizVeriHatasi("Nöbet süresi", String.valueOf(nobetSaati),
                    "1 ile " + EN_UZUN_NOBET_SAATI + " saat arasında olmalı");
        }
        RaporYazici yazici = RaporYazici.olustur(bicim);
        Rapor rapor = new RaporHazirlayici(this).nobetDevirRaporu(nobetSaati);
        return raporuKlasoreYaz(rapor, yazici, "nobet-devir");
    }

    /** @return raporların yazıldığı klasör: veri klasörünün içindeki "raporlar" */
    public File getRaporKlasoru() {
        return new File(veriKlasoru, RAPOR_KLASORU_ADI);
    }

    /**
     * Raporu raporlar klasörüne tarihli bir adla yazar ve günlüğe satır ekler.
     * AKIŞ:
     *   1) klasör yoksa oluşturulur,
     *   2) ad, önek ve raporun zamanından üretilir; o adda dosya varsa (aynı saniye) sonuna
     *      "-2", "-3" eklenir,
     *   3) yazıcı raporu yazar (dinamik bağlama: metin, CSV ya da HTML), günlüğe yazılır.
     *
     * @param rapor  yazılacak rapor
     * @param yazici raporu yazacak yazıcı
     * @param onEk   dosya adının başı, ör. "nobet-devir"
     * @return yazılan dosya
     * @throws VeriDosyasiHatasi klasör oluşturulamaz ya da dosya yazılamazsa
     */
    private File raporuKlasoreYaz(Rapor rapor, RaporYazici yazici, String onEk) throws VeriDosyasiHatasi {
        File klasor = getRaporKlasoru();
        if (!klasor.exists() && !klasor.mkdirs()) {
            throw new VeriDosyasiHatasi(RAPOR_KLASORU_ADI, "rapor klasörü oluşturulamadı", null);
        }
        String ad = onEk + "-" + VeriYedekleyici.zamanEtiketi(rapor.getZaman());
        File dosya = new File(klasor, ad + "." + yazici.dosyaUzantisi());
        int sira = 2;
        while (dosya.exists()) {
            dosya = new File(klasor, ad + "-" + sira + "." + yazici.dosyaUzantisi());
            sira++;
        }
        int yazilan = yazici.yaz(rapor, dosya);
        islemGunlugu.yaz(rapor.getBaslik() + " yazıldı: " + dosya.getName() + " (" + yazilan + " kayıt)",
                yetki.getAktifPersonel());
        return dosya;
    }

    /**
     * Günlük rapora girecek başvuruları seçer: bugün gelenler ve hâlâ açık olanlar.
     *
     * @return seçilen başvurular, en eski geliş önce
     */
    private ArrayList<Basvuru> bugunGelenVeAciklar() {
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        for (int i = 0; i < basvuruListesi.size(); i++) {
            Basvuru basvuru = basvuruListesi.get(i);
            if (bugunMu(basvuru.getGelisZamani()) || basvuru.acikMi()) {
                liste.add(basvuru);
            }
        }
        Collections.sort(liste, new GelisZamaniKarsilastirici(false));
        return liste;
    }

    /**
     * Her veri dosyasının adını, boyutunu ve son değiştirilme zamanını verir
     * (yönetici ekranı için). Bilgiler File sınıfının metotlarından alınır.
     *
     * @return dosya başına bir satır, ör. "hastalar.txt: 412 bayt, son değişiklik 08.12.2026 14:05:09"
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     */
    public ArrayList<String> dosyaBilgileri() throws YetkisizIslemHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        return dosyalar.dosyaBilgileri();
    }

    /**
     * Bütün veri dosyalarını tarihli bir yedek klasörüne kopyalar; sonra ayardaki sayıdan
     * (getSaklananYedekSayisi) eski yedekleri siler.
     *
     * @return kopyalanan dosya sayısı
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws VeriDosyasiHatasi   yedek alınamazsa
     */
    public int yedekAl() throws YetkisizIslemHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        int kopyalanan = dosyalar.yedekAl(ayarlar.getSaklananYedekSayisi());
        islemGunlugu.yaz("Yedek alındı: " + kopyalanan + " dosya, "
                + dosyalar.getSonYedekKlasoru().getName(), yetki.getAktifPersonel());
        return kopyalanan;
    }

    /** @return en son alınan yedeğin klasörü; bu oturumda yedek alınmadıysa null */
    public File getSonYedekKlasoru() {
        return dosyalar.getSonYedekKlasoru();
    }

    /**
     * Var olan yedekleri en yeniden en eskiye verir (yönetici ekranındaki yedek listesi için).
     *
     * @return yedekler; hiç yedek yoksa boş liste
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     */
    public ArrayList<YedekBilgisi> yedekleriListele() throws YetkisizIslemHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        return dosyalar.yedekleriListele();
    }

    /**
     * Seçilen yedeği geri yükler ve verileri dosyalardan yeniden okur.
     * AKIŞ:
     *   1) yetki (yönetici) denetlenir,
     *   2) VeriDosyalari.yedektenGeriYukle: kilit denetlenir, yedek bir deneme okumasından geçer
     *      (okunamıyorsa ya da personel içermiyorsa hiçbir dosyaya dokunulmaz), şimdiki dosyaların
     *      güvenlik yedeği alınır, altı veri dosyası "ya hepsi ya hiçbiri" kuralıyla değiştirilir
     *      (işlem günlüğü değiştirilmez),
     *   3) veriler yeniden okunur (geriYuklenenVeriyiOku); OTURUM KAPANIR: personel listesi
     *      değişmiş olabilir, arayüz oturum açma ekranına dönmelidir,
     *   4) günlüğe yazılır, eski yedekler silinir, dinleyiciler çağrılır.
     *
     * @param yedek yedekleriListele'nin verdiği yedeklerden biri
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  yedek seçilmemişse
     * @throws VeriDosyasiHatasi   kilit bizde değilse, yedek okunamıyorsa ya da personel içermiyorsa,
     *                             güvenlik yedeği alınamazsa ya da dosyalar yerine konamazsa
     */
    public void yedektenGeriYukle(YedekBilgisi yedek)
            throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        if (yedek == null) {
            throw new GecersizVeriHatasi("Yedek", null, "geri yüklenecek yedek seçilmeli");
        }
        Personel yapan = yetki.getAktifPersonel();
        File guvenlikYedegi = dosyalar.yedektenGeriYukle(yedek, YATAK_SAYISI);
        geriYuklenenVeriyiOku(guvenlikYedegi);
        String mesaj = "Yedek geri yüklendi: " + yedek.getAd() + "; önceki hal güvenlik yedeğinde: "
                + guvenlikYedegi.getName();
        islemGunlugu.yaz(mesaj, yapan);
        dosyalar.eskiYedekleriSil(ayarlar.getSaklananYedekSayisi());
        dinleyicileriCagir(mesaj);
    }

    /**
     * Geri yüklenen dosyaları belleğe okur. Deneme okuması geçtiği için okumanın başarısız olması
     * beklenmez; olursa disk ile bellek ayrı kalmasın diye güvenlik yedeği aynı yolla geri konur
     * ve istisna çağırana gider (bellekteki veri zaten değişmemiştir).
     *
     * @param guvenlikYedegi geri yüklemeden hemen önce alınan yedeğin klasörü
     * @throws VeriDosyasiHatasi dosyalar okunamazsa (güvenlik yedeği geri konduktan sonra)
     * @throws GecersizVeriHatasi varsayılan personel oluşturulamazsa (program hatası; deneme okuması
     *                            personel bulunduğunu gösterdiği için beklenmez)
     */
    private void geriYuklenenVeriyiOku(File guvenlikYedegi) throws VeriDosyasiHatasi, GecersizVeriHatasi {
        yuklemeUyarilari.clear();
        try {
            dosyalariOkuVeAta();
        }
        catch (VeriDosyasiHatasi ex) {
            dosyalar.guvenlikYedeginiGeriKoy(guvenlikYedegi);
            throw ex;
        }
    }

    /**
     * @return işlem günlüğündeki bütün satırlar ("zaman;kullanıcı;mesaj")
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws VeriDosyasiHatasi   günlük dosyası okunamazsa
     */
    public ArrayList<String> islemGunluguOku() throws YetkisizIslemHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        return islemGunlugu.kayitlariOku();
    }

    // ================================================================== örnek veri

    /**
     * Örnek veri üreticisinin hazırladığı başvuruyu, hastasıyla birlikte sisteme ekler.
     * Yalnızca uygulamayı gerçek veri olmadan göstermek için kullanılır. Hasta, sistemde kayıtlı
     * hasta nesnesinin KENDİSİYSE (geri dönen hasta) yeniden eklenmez, yalnızca başvuru eklenir.
     *
     * @param basvuru OrnekVeriUretici'nin oluşturduğu başvuru
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     * @throws GecersizVeriHatasi  aynı numarayla başka bir hasta nesnesi kayıtlıysa, geri dönen
     *                             hastanın açık başvurusu varken yeni açık başvuru eklenirse,
     *                             başvuru gözlemdeyse ya da doktoru personel listesinde yoksa
     * @throws VeriDosyasiHatasi   dosyaya yazılamazsa
     */
    public void ornekBasvuruEkle(Basvuru basvuru) throws YetkisizIslemHatasi, GecersizVeriHatasi, VeriDosyasiHatasi {
        yetki.yetkiDenetle(Islem.PERSONEL_YONETIMI);
        if (basvuru == null) {
            throw new GecersizVeriHatasi("Başvuru", null, "boş olamaz");
        }
        String kimlik = basvuru.getHasta().kimlikAnahtari();
        Hasta kayitli = kimlikIleHastaBul(kimlik);
        // "==": kayıtlı hastanın KENDİSİ mi (geri dönen hasta)? Aynı numaralı başka bir nesne reddedilir.
        boolean geriDonen = kayitli != null && kayitli == basvuru.getHasta();
        if (kayitli != null && !geriDonen) {
            throw new GecersizVeriHatasi("T.C. kimlik no", kimlik, "bu numarayla kayıtlı hasta var");
        }
        if (geriDonen && basvuru.acikMi() && acikBasvuruBul(kayitli) != null) {
            throw new GecersizVeriHatasi("T.C. kimlik no", kimlik, "bu hastanın kapanmamış bir başvurusu var");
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
        if (!geriDonen) {
            hastaListesi.add(basvuru.getHasta());
        }
        basvuruListesi.add(basvuru);
        kaydetVeGunlugeYaz("Örnek başvuru eklendi: protokol " + basvuru.getProtokolNo(), oncesi);
    }

    // ================================================================== sunum verisi

    /**
     * BOŞ bir veri klasörünü, her seferinde aynı görünen bir gösterim nöbetiyle doldurur (bkz.
     * SunumVerisi): uygulama "sunum kipinde" geçici bir klasörle açıldığında hep aynı tablo görünür.
     * static: bir yönetim nesnesine bağlı değildir; klasör için kendi nesnesini kurar ve kapatır.
     *
     * @param bosKlasor var olmayan ya da içi boş klasör
     * @return eklenen başvuru sayısı
     * @throws AcilServisHatasi klasör boş değilse (GecersizVeriHatasi) ya da veri yazılamazsa
     */
    public static int sunumVerisiOlustur(File bosKlasor) throws AcilServisHatasi {
        return SunumVerisi.olustur(bosKlasor);
    }

    // ================================================================== yardımcı metotlar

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
     * Her başarılı değişiklikten sonra çağrılır: dosyaları yazar, günlüğe satır ekler ve
     * kayıt başarılıysa dinleyicileri çağırır.
     * Dosyalar yazılamazsa bellekteki değişiklik IslemOncesi.geriSar ile işlem öncesine döndürülür ve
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
            oncesi.geriSar();
            islemGunlugu.yaz("Kaydedilemedi, işlem geri sarıldı (" + mesaj + "): " + ex.getMessage(), yetki.getAktifPersonel());
            // Yeniden atma: istisna, geri sarma yapıldıktan sonra aynen çağırana gider (Slide03 s.23).
            // Dinleyiciler çağrılmaz: değişiklik olmadı.
            throw ex;
        }
        islemGunlugu.yaz(mesaj, yetki.getAktifPersonel());
        dinleyicileriCagir(mesaj);
    }

    /**
     * Bir işlemin değiştirebileceği her şeyin o anki halini saklar (bkz. IslemOncesi).
     * Değişiklikten ÖNCE çağrılır.
     *
     * @param basvuru işlemin değiştireceği başvuru; başvuru değişmeyecekse null
     * @return saklanan hal
     */
    private IslemOncesi islemOncesiniAl(Basvuru basvuru) {
        return new IslemOncesi(basvuru, hastaListesi, basvuruListesi, personelListesi, yataklar, geriAlmaGecmisi,
                ayarlar);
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


}
