package com.acilservis.test;

import com.acilservis.arayuz.Bicim;
import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Hemsire;
import com.acilservis.model.Islem;
import com.acilservis.model.KayitGorevlisi;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Kisi;
import com.acilservis.model.Oran;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.model.Yatak;
import com.acilservis.konsol.KonsolMenu;
import com.acilservis.pano.KlasorKaynagi;
import com.acilservis.pano.PanoSatiri;
import com.acilservis.pano.PanoTanitimi;
import com.acilservis.pano.PanoVerisi;
import com.acilservis.site.SiteDuyurusu;
import com.acilservis.site.SiteTarayici;
import com.acilservis.site.TaranmisSayfa;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.PersonelDeposu;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.veri.YatakDeposu;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.OrnekVeriUretici;
import com.acilservis.yonetim.RaporYazici;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : TestCalistirici.java
 * GÖREVİ : Çekirdek sınıfları arayüz olmadan, konsolda sınar. Her sınama için "GEÇTİ" ya da
 *          "KALDI" yazar, sonunda toplamı verir. Rapordaki test senaryolarının kanıtıdır.
 * KAVRAM : main metodu olan Test... sınıfı -> ders slaytlarındaki TestCircle1,
 *          TestArrayList gibi sınıflarla aynı yöntem                    Slide01 s.12, s.86
 * KAVRAM : Çok biçimlilik, dinamik bağlama, instanceof ve casting       Slide02 s.29, s.30-33, s.34-36, s.37
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama Slide03 s.18
 * KAVRAM : finally -> bir grup beklenmedik bir hatayla dursa bile geçici klasör silinir  Slide03 s.24
 * KAVRAM : ArrayList; Comparable ile sıralama (slayttaki Arrays.sort'un ArrayList için
 *          olanı Collections.sort)                                       Slide01 s.81-88, Slide04 s.27
 * KAVRAM : File, PrintWriter ve Scanner ile dosya hazırlama ve denetleme Slide03 s.43-46, s.48, s.50
 *
 * 9-16. GRUPLAR: AcilServisYonetimi ve dosya depoları sınanır. Her çalıştırmada sistemin
 *          geçici klasöründe (java.io.tmpdir) yeni bir klasör açılır, her grup onun içinde
 *          kendi alt klasörünü kullanır; sınamalar bitince klasör silinir. Grup başlığındaki
 *          T01..T19 numaraları rapordaki test senaryolarıdır.
 * 17-20. GRUPLAR: ikincil arayüzlerin pencere açmadan sınanabilen kısımları: bekleme
 *          panosunun ad gizleme ve satır hesapları (PanoVerisi), salt okunur klasör kaynağı
 *          ve tanıtım kaynağı; betikle sürülen konsol menüsü; file: adresi ve ulaşılamayan
 *          adresle site duyurusu; birbirine bağlı geçici HTML dosyalarıyla site tarayıcı.
 *          Hepsi aynı geçici klasörde çalışır; internete çıkılmaz.
 * 21. GRUP: JavaFX ekranlarının kullandığı, JavaFX'e bağlı olmayan biçimlendirme sınıfı
 *          (arayuz.Bicim): ondalığın virgülle yazılması, iki satırlık düzey adı, hasta kartı
 *          metinleri; giris.fxml'deki tek satır içi stil. Ekranların kendisi pencere gerektirdiği
 *          için burada sınanmaz.
 *          KayitTriyajEkranSinamalari: kayıt ve triyaj ekranlarının yardımcısı (KayitTriyajYardimcisi).
 * 22-29. GRUPLAR (DayaniklilikSinamalari): triyaj kurallarının sınır değerleri, gerekçeli
 *          triyaj, kaydı yarıda kesilen işlemin geri sarılması ve yarım kaydın açılışta
 *          tamamlanması, şifre özeti ve eski personel dosyası, veri kilidi, işlem günlüğünün
 *          yeniden yazma yolu, durum geçiş tablosu ve birkaç bin kayıtla süre ölçümü.
 * 30-38. GRUPLAR (GercekHayatSinamalari): zaman damgaları ve Ek-4 süre hedefleri, yeni
 *          kapanışlar, yeniden triyaj ve triyaj geçmişi, hasta geçmişi, alerji durumu, kimliği
 *          bilinmeyen hasta, triyaj ve muayene sırası, örnek veri, eski biçimli dosyalar.
 * 39-44. GRUPLAR (TasarimSinamalari): çekirdeğin değişiklik dinleyicisi, yönetim sınıfından
 *          ayrılan sınıflar, üç biçimde rapor ve nöbet devir raporu, istatistik (medyan, Kırmızı 2
 *          hedef oranı), yedek listesi, günlük otomatik yedek ve geri yükleme, sunum verisi.
 *
 * 45. GRUP (GirdiVeKayitSinamalari): yapıştırılan metindeki satır ayırıcıların temizlenmesi, ad ve
 *          metin uzunluğu kuralı, arayüz türünden parametre ve arayüze dönüşüm, Arrays.asList ve
 *          ArrayList.set, kurulum denetimi, konsolun erken yetki uyarısı ve printf'li listesi,
 *          kayıt sürerken panonun okumayı ertelemesi.
 * İLİŞKİ : Bütün çekirdek paketleri (model, yonetim, veri, triyaj), pano, konsol, site ve
 *          arayuz.Bicim; yardımcı sınama sınıfları DayaniklilikSinamalari, GercekHayatSinamalari,
 *          TasarimSinamalari, GirdiVeKayitSinamalari, KayitTriyajEkranSinamalari,
 *          TakipEkranSinamalari bu sınıfın denetle ve yardımcı metotlarını kullanır.
 * NEDEN  : Hata ayıklamanın ilk adımı: her değişiklikten sonra bütün sınamalar bir komutla
 *          yeniden çalışır; bir davranış bozulursa adıyla birlikte "KALDI" yazar ve çıkış
 *          kodu 1 olur. Ek bir sınama kütüphanesi (JUnit) kullanılmaz; slaytlardaki
 *          Test... sınıfları gibi düz bir main metodudur.
 * ÇALIŞTIRMA: IntelliJ'de bu dosyada main'in yanındaki yeşil oka basın.
 */
public class TestCalistirici {

    /** Geçen ve kalan sınama sayıları; bütün sınamalar paylaştığı için static. */
    private static int gecen = 0;
    private static int kalan = 0;

    /** Sınamalarda kullanılan, denetim haneleri doğru üç T.C. kimlik numarası (uydurma). */
    static final String TC_1 = "10000000146";
    static final String TC_2 = "20000000046";
    static final String TC_3 = "30000000014";

    /** Varsayılan personelin ilk açılıştaki şifresi. */
    static final String SIFRE = "1234";

    /** Dosyaya yazan sınamaların kullandığı geçici klasör; main içinde oluşturulur. */
    private static File testKlasoru;

    /**
     * Öbür sınama sınıfları (DayaniklilikSinamalari, GercekHayatSinamalari ...) geçici klasöre
     * bu getter ile ulaşır; alanın kendisi private kalır (kapsülleme).
     *
     * @return dosyaya yazan sınamaların geçici klasörü
     */
    static File getTestKlasoru() {
        return testKlasoru;
    }

    /**
     * Bütün sınama gruplarını sırayla çalıştırır ve toplamı yazar.
     *
     * @param args kullanılmaz
     */
    public static void main(String[] args) {
        System.out.println("=== Acil Servis Yönetim Sistemi: çekirdek sınamaları ===");

        // Her grup kendi metodunda; beklenmeyen bir istisna bir grubu durdursa bile
        // diğer gruplar çalışmaya devam eder.
        grubuCalistir("Kimlik numarası denetimi", 1);
        grubuCalistir("Hasta ve doğrulama", 2);
        grubuCalistir("Personel, kalıtım ve çok biçimlilik", 3);
        grubuCalistir("Vital bulgular (değişmez sınıf)", 4);
        grubuCalistir("Başvuru ve durum geçişleri", 5);
        grubuCalistir("Bekleme sırası (Comparable)", 6);
        grubuCalistir("Yatak ve oran", 7);
        grubuCalistir("Kopyalama (Cloneable)", 8);

        // Dosyaya yazan sınamalar için her çalıştırmada yeni, boş bir klasör.
        // SLAYT DIŞI: System.getProperty("java.io.tmpdir") sistemin geçici klasörünü verir;
        // görev sınamaların orada çalışmasını istiyor.
        testKlasoru = new File(System.getProperty("java.io.tmpdir"),
                "acilservis-sinama-" + System.currentTimeMillis());
        System.out.println();
        System.out.println("Geçici veri klasörü: " + testKlasoru.getAbsolutePath());

        try {
            dosyaliGruplariCalistir();
        }
        finally {
            // finally: bir grup beklenmedik bir hatayla dursa bile klasör silinir (Slide03 s.24).
            klasoruSil(testKlasoru);
            System.out.println();
            System.out.println("Geçici veri klasörü silindi: " + !testKlasoru.exists());
        }

        System.out.println();
        System.out.println("TOPLAM: " + gecen + " geçti, " + kalan + " kaldı");
        // Komut satırından çalıştırıldığında kalan sınama varsa çıkış kodu 1 olur.
        if (kalan > 0) {
            System.exit(1);
        }
    }

    /**
     * Dosyaya yazan 9-45. grupları sırayla çalıştırır (testKlasoru hazırlandıktan sonra);
     * main kısa kalsın diye ayrı metottur.
     */
    private static void dosyaliGruplariCalistir() {
        grubuCalistir("Dosyaya kayıt ve yeniden yükleme [T03, T13, T18]", 9);
        grubuCalistir("Bozuk ve eksik dosyalar [T19]", 10);
        grubuCalistir("Oturum ve yetki [T01, T02, T12]", 11);
        grubuCalistir("Hasta kaydı ve arama [T04, T05, T06, T07, T16, T17]", 12);
        grubuCalistir("Triyaj ve bekleme sırası [T08, T09, T10, T11]", 13);
        grubuCalistir("Yataklar ve başvuru kapatma [T13, T14, T15]", 14);
        grubuCalistir("Geri alma", 15);
        grubuCalistir("Personel, rapor, yedek ve örnek veri", 16);
        grubuCalistir("Bekleme panosu: ad gizleme, satırlar, veri kaynakları", 17);
        grubuCalistir("Konsol menüsü (betikle girdi)", 18);
        grubuCalistir("Site duyurusu (URL ve Scanner)", 19);
        grubuCalistir("Site tarayıcı (web crawler)", 20);
        grubuCalistir("Arayüz biçimlendirme (Bicim)", 21);
        grubuCalistir("Triyaj kuralları: sınır değerleri ve kaynaklar (Ek-4)", 22);
        grubuCalistir("Triyaj önerisi ve gerekçeli triyaj", 23);
        grubuCalistir("Ya hepsi ya hiçbiri: geri sarma ve yarım kayıt", 24);
        grubuCalistir("Şifre özeti ve eski personel dosyası", 25);
        grubuCalistir("Veri kilidi (iki yazıcı)", 26);
        grubuCalistir("İşlem günlüğü: ekleme kipi ve yeniden yazma yolu", 27);
        grubuCalistir("Durum geçiş tablosu (10 durum x 8 geçiş)", 28);
        grubuCalistir("Büyük veri: süre ölçümü", 29);
        grubuCalistir("Zaman damgaları, Ek-4 süre hedefi ve uzun bekleme (yerel ayar)", 30);
        grubuCalistir("Muayene olmadan ayrılma, tedavi reddi, hatalı kayıt", 31);
        grubuCalistir("Yeniden triyaj ve kalıcı triyaj geçmişi", 32);
        grubuCalistir("Hasta geçmişi (en yeni önce)", 33);
        grubuCalistir("Alerji durumu ve yeniden gelen hastada alerji ekleme", 34);
        grubuCalistir("Kimliği bilinmeyen hasta ve kimlik bağlama", 35);
        grubuCalistir("Triyaj sırası ve muayene sırası", 36);
        grubuCalistir("Örnek veri: zamanlar, aşamalar, aynı tohum", 37);
        grubuCalistir("Eski biçimli dosyaların okunması", 38);
        grubuCalistir("Değişiklik dinleyicisi (kaynak ve dinleyici)", 39);
        grubuCalistir("Yönetim sınıfından ayrılan sınıflar", 40);
        grubuCalistir("Raporlar: metin, CSV, HTML ve nöbet devri", 41);
        grubuCalistir("İstatistik: saatlik gelişler, medyan, Kırmızı 2 hedef oranı", 42);
        grubuCalistir("Yedekler: liste, günlük otomatik yedek, saklama sayısı, geri yükleme", 43);
        grubuCalistir("Sunum verisi (her seferinde aynı tablo)", 44);
        grubuCalistir("Girdi temizliği, ad kuralı, arayüz türü, kurulum denetimi, konsol ve pano", 45);
    }

    /**
     * Verilen numaralı sınama grubunu çalıştırır ve beklenmeyen istisnaları yakalar.
     *
     * @param baslik ekrana yazılacak grup başlığı
     * @param grupNo çalıştırılacak grubun numarası (1-45)
     */
    private static void grubuCalistir(String baslik, int grupNo) {
        System.out.println();
        System.out.println("--- " + baslik + " ---");
        try {
            if (grupNo <= 8) {
                modelGrubu(grupNo);
            }
            else if (grupNo <= 16) {
                dosyaGrubu(grupNo);
            }
            else if (grupNo <= 21) {
                arayuzGrubu(grupNo);
            }
            else if (grupNo <= 29) {
                dayaniklilikGrubu(grupNo);
            }
            else if (grupNo <= 38) {
                gercekHayatGrubu(grupNo);
            }
            else {
                tasarimGrubu(grupNo);
            }
        }
        // Üst sınıf yakalanınca altı alt sınıfın hepsi yakalanmış olur (Slide02 s.29).
        catch (AcilServisHatasi ex) {
            denetle("Beklenmeyen istisna: " + ex.getMessage(), false);
        }
        // Sınama kodunun kendisi dosya hazırlarken Java'nın dosya istisnası çıkabilir.
        catch (IOException ex) {
            denetle("Beklenmeyen dosya hatası: " + ex.getMessage(), false);
        }
        // Program hatası (NullPointerException, ClassCastException ...) bu grubu durdurur ama
        // öbür gruplar çalışır; kontrolsüz istisnalar da yakalanabilir (Slide03 s.11-13).
        catch (RuntimeException ex) {
            denetle("Beklenmeyen program hatası: " + ex, false);
        }
    }

    /**
     * 1-8. grupları (model sınıfları, dosyasız) çalıştırır; grubuCalistir kısa kalsın diye ayrı metottur.
     *
     * @param grupNo çalıştırılacak grubun numarası (1-8)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası hazırlanamazsa
     */
    private static void modelGrubu(int grupNo) throws AcilServisHatasi, IOException {
        switch (grupNo) {
            case 1:
                kimlikNoSinamalari();
                break;
            case 2:
                hastaSinamalari();
                break;
            case 3:
                personelSinamalari();
                break;
            case 4:
                vitalBulguSinamalari();
                break;
            case 5:
                basvuruSinamalari();
                break;
            case 6:
                siralamaSinamalari();
                break;
            case 7:
                yatakVeOranSinamalari();
                break;
            case 8:
                kopyalamaSinamalari();
                break;
            default:
                System.out.println("Tanımsız grup: " + grupNo);
        }
    }

    /**
     * 9-16. grupları (dosyaya yazan yönetim sınamaları) çalıştırır; grubuCalistir kısa kalsın diye ayrı metottur.
     *
     * @param grupNo çalıştırılacak grubun numarası (9-16)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası hazırlanamazsa
     */
    private static void dosyaGrubu(int grupNo) throws AcilServisHatasi, IOException {
        switch (grupNo) {
            case 9:
                kayitVeYuklemeSinamalari();
                break;
            case 10:
                bozukDosyaSinamalari();
                break;
            case 11:
                oturumVeYetkiSinamalari();
                break;
            case 12:
                hastaKaydiVeAramaSinamalari();
                break;
            case 13:
                triyajVeSiraSinamalari();
                break;
            case 14:
                yatakVeKapatmaSinamalari();
                break;
            case 15:
                geriAlmaSinamalari();
                break;
            case 16:
                yoneticiSinamalari();
                break;
            default:
                System.out.println("Tanımsız grup: " + grupNo);
        }
    }

    /**
     * 17-21. grupları (pano, konsol, site ve biçimlendirme) çalıştırır; grubuCalistir kısa kalsın diye ayrı metottur.
     *
     * @param grupNo çalıştırılacak grubun numarası (17-21)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası hazırlanamazsa
     */
    private static void arayuzGrubu(int grupNo) throws AcilServisHatasi, IOException {
        switch (grupNo) {
            case 17:
                panoSinamalari();
                break;
            case 18:
                konsolSinamalari();
                konsolEkMenuSinamalari();
                konsolKilitSinamalari();
                konsolKayitHatasiSinamalari();
                break;
            case 19:
                siteDuyurusuSinamalari();
                break;
            case 20:
                siteTarayiciSinamalari();
                break;
            case 21:
                bicimSinamalari();
                kimlikBaglamaDenetimiSinamalari();
                TakipEkranSinamalari.sinamalariCalistir();
                KayitTriyajEkranSinamalari.sinamalar();
                break;
            default:
                System.out.println("Tanımsız grup: " + grupNo);
        }
    }

    /**
     * 22-29. grupları (DayaniklilikSinamalari) çalıştırır; grubuCalistir kısa kalsın diye ayrı metottur.
     *
     * @param grupNo çalıştırılacak grubun numarası (22-29)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası hazırlanamazsa
     */
    private static void dayaniklilikGrubu(int grupNo) throws AcilServisHatasi, IOException {
        switch (grupNo) {
            case 22:
                DayaniklilikSinamalari.kuralSinirSinamalari();
                break;
            case 23:
                DayaniklilikSinamalari.oneriVeGerekceSinamalari();
                break;
            case 24:
                DayaniklilikSinamalari.geriSarmaSinamalari();
                break;
            case 25:
                DayaniklilikSinamalari.sifreSinamalari();
                break;
            case 26:
                DayaniklilikSinamalari.kilitSinamalari();
                break;
            case 27:
                DayaniklilikSinamalari.gunlukSinamalari();
                break;
            case 28:
                DayaniklilikSinamalari.durumMatrisiSinamalari();
                break;
            case 29:
                DayaniklilikSinamalari.buyukVeriSinamalari();
                break;
            default:
                System.out.println("Tanımsız grup: " + grupNo);
        }
    }

    /**
     * 30-38. grupları (GercekHayatSinamalari) çalıştırır; grubuCalistir kısa kalsın diye ayrı metottur.
     *
     * @param grupNo çalıştırılacak grubun numarası (30-38)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası hazırlanamazsa
     */
    private static void gercekHayatGrubu(int grupNo) throws AcilServisHatasi, IOException {
        switch (grupNo) {
            case 30:
                GercekHayatSinamalari.zamanSinamalari();
                break;
            case 31:
                GercekHayatSinamalari.kapanisSinamalari();
                break;
            case 32:
                GercekHayatSinamalari.gecmisSinamalari();
                break;
            case 33:
                GercekHayatSinamalari.hastaGecmisiSinamalari();
                break;
            case 34:
                GercekHayatSinamalari.alerjiSinamalari();
                break;
            case 35:
                GercekHayatSinamalari.kimligiBilinmeyenSinamalari();
                break;
            case 36:
                GercekHayatSinamalari.siraSinamalari();
                break;
            case 37:
                GercekHayatSinamalari.ornekVeriSinamalari();
                break;
            case 38:
                GercekHayatSinamalari.eskiBicimSinamalari();
                break;
            default:
                System.out.println("Tanımsız grup: " + grupNo);
        }
    }

    /**
     * 39-45. grupları (TasarimSinamalari ve GirdiVeKayitSinamalari) çalıştırır; grubuCalistir kısa kalsın diye ayrı metottur.
     *
     * @param grupNo çalıştırılacak grubun numarası (39-45)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası hazırlanamazsa
     */
    private static void tasarimGrubu(int grupNo) throws AcilServisHatasi, IOException {
        switch (grupNo) {
            case 39:
                TasarimSinamalari.dinleyiciSinamalari();
                break;
            case 40:
                TasarimSinamalari.ayrilanSiniflarSinamalari();
                break;
            case 41:
                TasarimSinamalari.raporSinamalari();
                break;
            case 42:
                TasarimSinamalari.istatistikSinamalari();
                break;
            case 43:
                TasarimSinamalari.yedekSinamalari();
                break;
            case 44:
                TasarimSinamalari.sunumVerisiSinamalari();
                break;
            case 45:
                GirdiVeKayitSinamalari.sinamalariCalistir();
                break;
            default:
                System.out.println("Tanımsız grup: " + grupNo);
        }
    }

    /**
     * Tek bir sınamanın sonucunu yazar ve sayaçları günceller.
     *
     * @param aciklama sınamanın açıklaması
     * @param kosul    sınama geçtiyse true
     */
    static void denetle(String aciklama, boolean kosul) {
        if (kosul) {
            gecen++;
            System.out.println("  GEÇTİ  " + aciklama);
        }
        else {
            kalan++;
            System.out.println("  KALDI  " + aciklama);
        }
    }

    // ------------------------------------------------------------------ 1

    /** 1. grup: T.C. kimlik numarasının uzunluk, ilk hane ve denetim hanesi kurallarını sınar. */
    private static void kimlikNoSinamalari() {
        denetle("Geçerli numara kabul edilir", Kisi.tcNoGecerliMi(TC_1));
        denetle("10 haneli numara reddedilir", !Kisi.tcNoGecerliMi("1000000014"));
        denetle("Sıfırla başlayan numara reddedilir", !Kisi.tcNoGecerliMi("01234567890"));
        denetle("Denetim hanesi tutmayan numara reddedilir", !Kisi.tcNoGecerliMi("10000000147"));
        denetle("Harf içeren numara reddedilir", !Kisi.tcNoGecerliMi("1000000014a"));
        denetle("null değer reddedilir", !Kisi.tcNoGecerliMi(null));
    }

    // ------------------------------------------------------------------ 2

    /**
     * 2. grup: Hasta nesnesinin oluşturulmasını, yaş hesabını, equals ile == farkını ve setter denetimlerini sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void hastaSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        denetle("Hasta oluşturulur, ad ve soyad okunur", hasta.getAdSoyad().equals("Çağrı Öztürk"));
        denetle("Soyut rolAdi() Hasta sınıfında 'Hasta' döndürür", hasta.rolAdi().equals("Hasta"));
        denetle("Doğum tarihi bilinmiyorsa yaş -1 döner", hasta.yasHesapla() == -1);

        // GregorianCalendar'da ay 0'dan başlar: 0 = Ocak
        Date dogum = new GregorianCalendar(2000, 0, 1).getTime();
        hasta.setDogumTarihi(dogum);
        denetle("Doğum tarihinden yaş hesaplanır", hasta.yasHesapla() >= 26);

        // Aynı kimlik numarasıyla ayrı bir nesne: == farklı der, equals eşit der.
        Hasta ayniKisi = new Hasta(TC_1, "Çağrı", "Öztürk");
        denetle("== iki ayrı nesne için false verir", hasta != ayniKisi);
        denetle("equals aynı T.C. numarası için true verir", hasta.equals(ayniKisi));

        denetle("Boş ad GecersizVeriHatasi atar", hataAtarMi(1));
        denetle("Rakamlı soyad GecersizVeriHatasi atar", hataAtarMi(2));
        denetle("Hatalı T.C. numarası GecersizVeriHatasi atar", hataAtarMi(3));
        denetle("Gelecekteki doğum tarihi GecersizVeriHatasi atar", hataAtarMi(4));
        denetle("Listede olmayan kan grubu GecersizVeriHatasi atar", hataAtarMi(5));

        // İstisna nesnesi hatalı alanın adını ve girilen değeri taşır.
        try {
            new Hasta("123", "Ali", "Kaya");
            denetle("İstisna bekleniyordu", false);
        }
        catch (GecersizVeriHatasi ex) {
            denetle("İstisna alan adını taşır", ex.getAlanAdi().equals("T.C. kimlik no"));
            denetle("İstisna girilen değeri taşır", "123".equals(ex.getGirilenDeger()));
        }

        hasta.setAlerjiNotu("Penisilin; toz");
        denetle("Serbest metindeki ayraç temizlenir", !hasta.getAlerjiNotu().contains(";"));
        denetle("Dosya satırı on bir alan içerir (tür işaretiyle başlar)",
                hasta.dosyaSatirinaCevir().split(";", -1).length == 11 && hasta.dosyaSatirinaCevir().startsWith("HASTA;"));
    }

    /**
     * Verilen numaralı hatalı işlemi dener; GecersizVeriHatasi atılırsa true döner.
     * Sınama kodunda aynı try-catch'i beş kez yazmamak için tek metotta toplandı.
     *
     * @param islemNo denenecek hatalı işlemin numarası (1-5)
     * @return istisna atıldıysa true
     */
    private static boolean hataAtarMi(int islemNo) {
        try {
            switch (islemNo) {
                case 1:
                    new Hasta(TC_1, "", "Öztürk");
                    break;
                case 2:
                    new Hasta(TC_1, "Çağrı", "Öztürk2");
                    break;
                case 3:
                    new Hasta("12345678901", "Çağrı", "Öztürk");
                    break;
                case 4:
                    Hasta h = new Hasta(TC_1, "Çağrı", "Öztürk");
                    h.setDogumTarihi(new Date(System.currentTimeMillis() + 86400000L));
                    break;
                case 5:
                    Hasta k = new Hasta(TC_1, "Çağrı", "Öztürk");
                    k.setKanGrubu("C Rh+");
                    break;
                default:
                    return false;
            }
            // Buraya gelindiyse istisna atılmadı.
            return false;
        }
        catch (GecersizVeriHatasi ex) {
            return true;
        }
    }

    // ------------------------------------------------------------------ 3

    /**
     * 3. grup: personel alt sınıflarını, çok biçimliliği, yetkileri ve şifre kurallarını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void personelSinamalari() throws GecersizVeriHatasi {
        Doktor doktor = new Doktor(TC_1, "Elif", "Aydın", "D-101", "elif", "1234", "Acil Tıp");
        Hemsire hemsire = new Hemsire(TC_2, "Işıl", "Şimşek", "H-201", "isil", "1234", true);
        KayitGorevlisi gorevli = new KayitGorevlisi(TC_3, "Gökhan", "Yıldız", "K-301", "gokhan", "1234", 2);

        // Üst sınıf türünden bir liste, üç farklı alt sınıfın nesnesini tutar (çok biçimlilik).
        ArrayList<Personel> personelListesi = new ArrayList<Personel>();
        personelListesi.add(doktor);
        personelListesi.add(hemsire);
        personelListesi.add(gorevli);

        // Aynı çağrı, nesnenin gerçek türüne göre farklı gövdeyi çalıştırır (dinamik bağlama).
        String roller = "";
        for (int i = 0; i < personelListesi.size(); i++) {
            Personel p = personelListesi.get(i);
            roller = roller + p.rolAdi() + ",";
            System.out.println("         " + p.raporSatiri());
        }
        denetle("Tek döngüde üç farklı rolAdi() çalışır", roller.equals("Doktor,Hemşire,Kayıt görevlisi,"));

        // instanceof ile türü sına, sonra alt sınıfa dönüştür ve ona özgü metodu çağır.
        Personel ilk = personelListesi.get(0);
        boolean uzmanlikOkundu = false;
        if (ilk instanceof Doktor) {
            Doktor d = (Doktor) ilk;
            uzmanlikOkundu = d.getUzmanlik().equals("Acil Tıp");
        }
        denetle("instanceof ve casting ile Doktor'a özgü alan okunur", uzmanlikOkundu);

        denetle("Doktor muayene yapabilir", doktor.yapabilirMi(Islem.MUAYENE));
        denetle("Model: Doktor hasta kaydı açamaz (yapabilirMi)", !doktor.yapabilirMi(Islem.HASTA_KAYDI));
        denetle("Hemşire triyaj yapabilir", hemsire.yapabilirMi(Islem.TRIYAJ));
        denetle("Model: Kayıt görevlisi triyaj yapamaz (yapabilirMi)", !gorevli.yapabilirMi(Islem.TRIYAJ));
        denetle("Yönetici olmayan doktor personel yönetemez", !doktor.yapabilirMi(Islem.PERSONEL_YONETIMI));
        doktor.setYonetici(true);
        denetle("Yönetici doktor personel yönetebilir", doktor.yapabilirMi(Islem.PERSONEL_YONETIMI));

        denetle("Doğru şifre kabul edilir", doktor.sifreDogruMu("1234"));
        denetle("Yanlış şifre reddedilir", !doktor.sifreDogruMu("12345"));
        denetle("Personel satırı tür koduyla başlar", hemsire.dosyaSatirinaCevir().startsWith("HEMSIRE;"));
        denetle("';' içeren şifre sessizce değiştirilmez, reddedilir", sifreReddedilirMi(doktor, "ab;cd"));
        denetle("Baştaki ya da sondaki boşluklu şifre reddedilir", sifreReddedilirMi(doktor, " pass1 "));
        denetle("Reddedilen şifre eski şifreyi değiştirmez", doktor.sifreDogruMu("1234"));
        boolean adReddedildi = false;
        try {
            doktor.setKullaniciAdi("elif;2");
        }
        catch (GecersizVeriHatasi ex) {
            adReddedildi = true;
        }
        denetle("';' içeren kullanıcı adı reddedilir", adReddedildi && doktor.getKullaniciAdi().equals("elif"));

        // Kontrolsüz istisna: throws ile bildirilmemiştir ama yine de yakalanabilir.
        boolean atildi = false;
        try {
            gorevli.setBankoNo(0);
        }
        catch (IllegalArgumentException ex) {
            atildi = true;
        }
        denetle("Geçersiz banko numarası IllegalArgumentException atar", atildi);
    }

    /**
     * Şifreyi değiştirmeyi dener.
     *
     * @param personel şifresi değiştirilecek personel
     * @param sifre    denenecek şifre
     * @return GecersizVeriHatasi atıldıysa true
     */
    private static boolean sifreReddedilirMi(Personel personel, String sifre) {
        try {
            personel.setSifre(sifre);
            return false;
        }
        catch (GecersizVeriHatasi ex) {
            return true;
        }
    }

    // ------------------------------------------------------------------ 4

    /**
     * 4. grup: değişmez VitalBulgu sınıfının sınırlarını ve dosya metnine çevrilmesini sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void vitalBulguSinamalari() throws GecersizVeriHatasi {
        VitalBulgu vital = new VitalBulgu(38.5, 96, 120, 80, 18, 97);
        denetle("Geçerli değerlerle nesne oluşur", vital.getNabiz() == 96);

        VitalBulgu geriOkunan = VitalBulgu.metindenOlustur(vital.dosyaMetni());
        denetle("Dosya metninden aynı değerler geri okunur",
                geriOkunan.getAtes() == 38.5 && geriOkunan.getSpo2() == 97);
        denetle("Boş metin null döndürür", VitalBulgu.metindenOlustur("") == null);

        boolean atesHatasi = false;
        try {
            new VitalBulgu(385, 96, 120, 80, 18, 97);
        }
        catch (GecersizVeriHatasi ex) {
            atesHatasi = ex.getAlanAdi().equals("Ateş");
        }
        denetle("Sınır dışı ateş değeri reddedilir", atesHatasi);

        boolean tansiyonHatasi = false;
        try {
            new VitalBulgu(36.5, 80, 80, 120, 16, 98);
        }
        catch (GecersizVeriHatasi ex) {
            tansiyonHatasi = true;
        }
        denetle("Küçük tansiyon büyükten büyük olamaz", tansiyonHatasi);

        boolean bicimHatasi = false;
        try {
            VitalBulgu.metindenOlustur("otuzaltı|80|120|80|16|98");
        }
        catch (GecersizVeriHatasi ex) {
            bicimHatasi = true;
        }
        denetle("Sayıya çevrilemeyen metin GecersizVeriHatasi'na çevrilir", bicimHatasi);
    }

    // ------------------------------------------------------------------ 5

    /**
     * 5. grup: başvurunun durum geçişlerini ve ambulans + yeşil kuralını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void basvuruSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        Doktor doktor = new Doktor(TC_2, "Elif", "Aydın", "D-101", "elif", "1234", "Acil Tıp");

        Basvuru basvuru = new Basvuru(hasta, "Göğüs ağrısı", Basvuru.AYAKTAN);
        Basvuru sonraki = new Basvuru(hasta, "Kontrol", Basvuru.AYAKTAN);
        denetle("static sayaç protokol numarasını birer artırır",
                sonraki.getProtokolNo() == basvuru.getProtokolNo() + 1);
        denetle("Yeni başvuru triyaj bekler", basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR);
        denetle("Doktor atanmadan önce alan null'dır", basvuru.getDoktor() == null);

        boolean erkenMuayene = false;
        try {
            basvuru.muayeneyeAl(doktor);
        }
        catch (GecersizVeriHatasi ex) {
            erkenMuayene = true;
        }
        denetle("Triyaj yapılmadan muayeneye alınamaz", erkenMuayene);

        basvuru.triyajUygula(Triyaj.KIRMIZI_2, new VitalBulgu(36.8, 110, 150, 95, 22, 94));
        denetle("Triyajdan sonra muayene bekler", basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR);

        boolean erkenTaburcu = false;
        try {
            basvuru.kapat(Durum.TABURCU, "Tanı");
        }
        catch (GecersizVeriHatasi ex) {
            erkenTaburcu = true;
        }
        denetle("Muayene edilmeden taburcu edilemez", erkenTaburcu);

        basvuru.muayeneyeAl(doktor);
        denetle("Muayeneye alınınca doktor atanır", basvuru.getDoktor() == doktor);
        basvuru.gozlemeAl(3);
        denetle("Gözleme alınınca yatak numarası kaydedilir", basvuru.getYatakNo() == 3);
        basvuru.kapat(Durum.TABURCU, "Kas ağrısı; istirahat önerildi");
        denetle("Taburcu edilince başvuru kapanır", !basvuru.acikMi());
        denetle("Kapanınca yatak numarası sıfırlanır", basvuru.getYatakNo() == 0);
        denetle("Dosya satırı on altı alan içerir", basvuru.dosyaSatirinaCevir().split(";", -1).length == 16);

        // Tebliğ madde 8/5: ambulansla gelen hasta yeşil alana alınmaz.
        Basvuru ambulansla = new Basvuru(hasta, "Trafik kazası", Basvuru.AMBULANS);
        boolean yesilReddedildi = false;
        try {
            ambulansla.triyajUygula(Triyaj.YESIL, null);
        }
        catch (GecersizVeriHatasi ex) {
            yesilReddedildi = true;
        }
        denetle("Model: Ambulansla gelen hastaya yeşil verilemez", yesilReddedildi);
        ambulansla.triyajUygula(Triyaj.SARI_1, null);
        denetle("Ambulansla gelen hasta ölçüm yapılmadan sarı alana alınabilir",
                ambulansla.getTriyajKodu() == Triyaj.SARI_1 && ambulansla.getVitalBulgu() == null);
    }

    // ------------------------------------------------------------------ 6

    /**
     * 6. grup: Comparable ile kurulan bekleme sırasını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void siralamaSinamalari() throws GecersizVeriHatasi {
        Hasta h1 = new Hasta(TC_1, "Ayşe", "Yılmaz");
        Hasta h2 = new Hasta(TC_2, "Burak", "Demir");
        Hasta h3 = new Hasta(TC_3, "Cemile", "Kara");

        // Geliş zamanları elle verilir: 09:00, 09:05, 09:10 (aynı gün).
        long dokuz = new GregorianCalendar(2026, 11, 3, 9, 0).getTimeInMillis();
        Basvuru sari = new Basvuru(901, h1, new Date(dokuz), "Karın ağrısı", Basvuru.AYAKTAN);
        Basvuru kirmizi = new Basvuru(902, h2, new Date(dokuz + 5 * 60000), "Nefes darlığı", Basvuru.AYAKTAN);
        Basvuru yesil = new Basvuru(903, h3, new Date(dokuz + 10 * 60000), "Boğaz ağrısı", Basvuru.AYAKTAN);
        Basvuru sariGec = new Basvuru(904, h3, new Date(dokuz + 15 * 60000), "Baş dönmesi", Basvuru.AYAKTAN);
        sari.triyajUygula(Triyaj.SARI_1, null);
        kirmizi.triyajUygula(Triyaj.KIRMIZI_1, null);
        yesil.triyajUygula(Triyaj.YESIL, null);
        sariGec.triyajUygula(Triyaj.SARI_1, null);

        // Listeye geliş sırasıyla eklenir; sort, compareTo'ya göre yeniden dizer.
        ArrayList<Basvuru> sira = new ArrayList<Basvuru>();
        sira.add(sari);
        sira.add(kirmizi);
        sira.add(yesil);
        sira.add(sariGec);
        Collections.sort(sira);

        denetle("En önce kırmızı gelir", sira.get(0) == kirmizi);
        denetle("Aynı düzeyde önce gelen önce sıralanır", sira.get(1) == sari && sira.get(2) == sariGec);
        denetle("Yeşil en sona kalır", sira.get(3) == yesil);
        denetle("compareTo kırmızı için negatif döner", kirmizi.compareTo(yesil) < 0);
    }

    // ------------------------------------------------------------------ 7

    /**
     * 7. grup: Yatak dizisini, YatakDoluHatasi'nı ve Oran sınıfını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void yatakVeOranSinamalari() throws GecersizVeriHatasi {
        // Nesne dizisi: önce dizi oluşur (içi null), sonra her göze nesne konur (Slide01 s.71).
        Yatak[] yataklar = new Yatak[4];
        for (int i = 0; i < yataklar.length; i++) {
            yataklar[i] = new Yatak(i + 1);
        }

        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        Basvuru basvuru = new Basvuru(hasta, "Baş dönmesi", Basvuru.AYAKTAN);

        boolean doluHatasi = false;
        int hataliYatak = 0;
        try {
            yataklar[2].ata(basvuru);
            yataklar[2].ata(basvuru);
        }
        catch (YatakDoluHatasi ex) {
            doluHatasi = true;
            hataliYatak = ex.getYatakNo();
        }
        denetle("Dolu yatağa atama YatakDoluHatasi atar", doluHatasi);
        denetle("İstisna yatak numarasını taşır", hataliYatak == 3);

        int dolu = 0;
        for (int i = 0; i < yataklar.length; i++) {
            if (yataklar[i].isDolu()) {
                dolu++;
            }
        }
        Oran doluluk = new Oran(dolu, yataklar.length);
        denetle("Doluluk oranı 1/4 ve yüzde 25", doluluk.yuzde() == 25);
        denetle("Oran bir Number'dır, doubleValue 0.25 verir", doluluk.doubleValue() == 0.25);
        denetle("1/4 ile 2/8 eşittir", doluluk.equals(new Oran(2, 8)));
        denetle("1/4, 1/2'den küçüktür", doluluk.compareTo(new Oran(1, 2)) < 0);

        yataklar[2].bosalt();
        denetle("Boşaltılan yatak başvuruyu artık göstermez", yataklar[2].getBasvuru() == null);

        // Dizi sınırının dışına erişim: kontrolsüz istisna (NYP_4 s.5-6).
        boolean sinirHatasi = false;
        try {
            yataklar[4].bosalt();
        }
        catch (ArrayIndexOutOfBoundsException ex) {
            sinirHatasi = true;
        }
        denetle("Dizi sınırı dışına erişim ArrayIndexOutOfBoundsException atar", sinirHatasi);
    }

    // ------------------------------------------------------------------ 8

    /**
     * 8. grup: clone() ile derin kopyayı ve geriYukle'yi sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void kopyalamaSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        Basvuru asil = new Basvuru(hasta, "Bilek burkulması", Basvuru.AYAKTAN);
        asil.triyajUygula(Triyaj.YESIL, null);

        Basvuru yedek = asil.clone();
        denetle("Kopya ayrı bir nesnedir", yedek != asil);
        denetle("Kopya aynı içeriği taşır", yedek.equals(asil) && yedek.getTriyajKodu() == Triyaj.YESIL);
        denetle("Derin kopya: geliş zamanı ayrı bir Date nesnesidir",
                yedek.getGelisZamani() != asil.getGelisZamani()
                        && yedek.getGelisZamani().equals(asil.getGelisZamani()));
        denetle("Hasta bilerek paylaşılır", yedek.getHasta() == asil.getHasta());

        // Asıl değiştirilir, sonra yedekten geri yüklenir.
        asil.triyajUygula(Triyaj.SARI_2, null);
        denetle("Asıl değişince kopya etkilenmez", yedek.getTriyajKodu() == Triyaj.YESIL);
        asil.geriYukle(yedek);
        denetle("Geri al, eski triyaj düzeyini getirir", asil.getTriyajKodu() == Triyaj.YESIL);
    }


    // ================================================================== yardımcılar (9-16)

    /**
     * Geçici klasörün içinde verilen adla yeni bir sistem kurar ve verileri yükler.
     * Klasör boş olduğu için üç varsayılan personel oluşur.
     *
     * @param altKlasor grubun kullanacağı alt klasörün adı
     * @return yüklenmiş, oturumu açık olmayan sistem
     * @throws AcilServisHatasi yükleme başarısız olursa (sınama kalır)
     */
    static AcilServisYonetimi yeniSistem(String altKlasor) throws AcilServisHatasi {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(new File(testKlasoru, altKlasor));
        yonetim.veriyiYukle();
        return yonetim;
    }

    /**
     * Sınamalarda kullanılacak, denetim haneleri doğru, uydurma bir T.C. numarası üretir.
     *
     * @param sira 1 ile 99999999 arasında sıra numarası
     * @return "5" ile başlayan 11 haneli numara
     */
    static String tcNo(int sira) {
        // 500000000 + sira her zaman dokuz hanelidir ve 5 ile başlar.
        return OrnekVeriUretici.tcNoTamamla(String.valueOf(500000000 + sira));
    }

    /**
     * Kayıt görevlisiyle hasta kaydı açar, hemşireyle triyaj yapar, doktorla muayeneye çağırır.
     * Sonunda doktorun oturumu açık kalır. Sırada başka hasta beklemediği varsayılır.
     *
     * @param yonetim    kullanılan sistem
     * @param tcNo       yeni hastanın T.C. numarası
     * @param triyajKodu verilecek triyaj düzeyi
     * @return muayenedeki başvuru
     * @throws AcilServisHatasi adımlardan biri reddedilirse (sınama kalır)
     */
    private static Basvuru muayeneyeHazirla(AcilServisYonetimi yonetim, String tcNo, int triyajKodu)
            throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru basvuru = yonetim.hastaKaydet(tcNo, "Deniz", "Kaplan", "Karın ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(basvuru.getProtokolNo(), triyajKodu, null);
        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        return basvuru;
    }

    /**
     * Dosyada verilen metinle başlayan bir satır var mı bakar.
     *
     * @param dosya     okunacak dosya (UTF-8)
     * @param baslangic aranan satır başı
     * @return varsa true
     * @throws IOException dosya açılamazsa
     */
    static boolean satirVarMi(File dosya, String baslangic) throws IOException {
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                if (okuyucu.nextLine().startsWith(baslangic)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Dosyayı verilen satırlarla baştan yazar (elle düzenlenmiş dosya hazırlamak için).
     *
     * @param dosya    yazılacak dosya
     * @param satirlar dosyaya yazılacak satırlar
     * @throws IOException dosya açılamazsa
     */
    static void dosyayaYaz(File dosya, String[] satirlar) throws IOException {
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            for (int i = 0; i < satirlar.length; i++) {
                yazici.println(satirlar[i]);
            }
        }
    }

    /**
     * Dosyanın sonuna elle satır ekler (bozuk satır sınaması için). Dosya önce okunur,
     * sonra eski satırlar ve yeniler birlikte yeniden yazılır.
     *
     * @param dosya        değiştirilecek dosya
     * @param yeniSatirlar sona eklenecek satırlar
     * @throws IOException dosya açılamazsa
     */
    private static void satirlarEkle(File dosya, String[] yeniSatirlar) throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                satirlar.add(okuyucu.nextLine());
            }
        }
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            for (int i = 0; i < satirlar.size(); i++) {
                yazici.println(satirlar.get(i));
            }
            for (int i = 0; i < yeniSatirlar.length; i++) {
                yazici.println(yeniSatirlar[i]);
            }
        }
    }

    /**
     * UTF-8 dosyayı okur ve başka bir kodlamayla ya da başına bir işaret koyarak yeniden yazar.
     * Not Defteri'nde "ANSI" olarak ya da BOM ile kaydedilmiş dosyayı taklit etmek için.
     *
     * @param dosya    değiştirilecek dosya
     * @param kodlama  yeni kodlama, ör. "ISO-8859-9" (Türkçe ANSI) ya da "UTF-8"
     * @param onEk     dosyanın en başına yazılacak metin (ör. BOM); yoksa boş metin
     * @param baslikla false ise "#" ile başlayan başlık satırı yazılmaz
     * @throws IOException dosya açılamazsa
     */
    private static void dosyayiYenidenYaz(File dosya, String kodlama, String onEk, boolean baslikla)
            throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                if (baslikla || !satir.startsWith("#")) {
                    satirlar.add(satir);
                }
            }
        }
        try (PrintWriter yazici = new PrintWriter(dosya, kodlama)) {
            yazici.print(onEk);
            for (int i = 0; i < satirlar.size(); i++) {
                yazici.println(satirlar.get(i));
            }
        }
    }

    /**
     * Alan dizisini ";" ile birleştirip dosya satırı yapar (elle satır hazırlamak için).
     *
     * @param alan satırın alanları
     * @return alanları ";" ile ayrılmış satır
     */
    private static String satirKur(String[] alan) {
        String satir = alan[0];
        for (int i = 1; i < alan.length; i++) {
            satir = satir + ";" + alan[i];
        }
        return satir;
    }

    /**
     * Tarihin bugüne ait olup olmadığına bakar (rapor sınamasında beklenen sayıyı bulmak için).
     *
     * @param tarih bakılacak tarih
     * @return tarih bugünün tarihiyse true
     */
    static boolean bugunMu(Date tarih) {
        GregorianCalendar verilen = new GregorianCalendar();
        verilen.setTime(tarih);
        GregorianCalendar bugun = new GregorianCalendar();
        return verilen.get(GregorianCalendar.YEAR) == bugun.get(GregorianCalendar.YEAR)
                && verilen.get(GregorianCalendar.DAY_OF_YEAR) == bugun.get(GregorianCalendar.DAY_OF_YEAR);
    }

    /**
     * Klasörü içindekilerle birlikte siler. Klasör boş değilse delete() çalışmaz; bu yüzden
     * önce içindekiler silinir (alt klasörler için metot kendini yeniden çağırır).
     *
     * @param klasor silinecek klasör
     */
    static void klasoruSil(File klasor) {
        File[] icindekiler = klasor.listFiles();
        if (icindekiler != null) {
            for (int i = 0; i < icindekiler.length; i++) {
                if (icindekiler[i].isDirectory()) {
                    klasoruSil(icindekiler[i]);
                }
                else {
                    icindekiler[i].delete();
                }
            }
        }
        klasor.delete();
    }

    /**
     * Verilen numaralı işlemi dener; YetkisizIslemHatasi atılırsa true döner.
     * Başka bir istisna atılırsa ya da işlem yapılırsa false döner.
     *
     * @param yonetim    kullanılan sistem (oturumu açık olan kişiyle)
     * @param islemNo    denenecek işlemin numarası (1-8)
     * @param protokolNo işlemin uygulanacağı başvuru
     * @return işlem yetki yüzünden reddedildiyse true
     */
    private static boolean yetkisizMi(AcilServisYonetimi yonetim, int islemNo, int protokolNo) {
        try {
            switch (islemNo) {
                case 1:
                    yonetim.hastaKaydet(TC_3, "Selin", "Tuna", "Öksürük", Basvuru.AYAKTAN);
                    break;
                case 2:
                    yonetim.triyajYap(protokolNo, Triyaj.SARI_2, null);
                    break;
                case 3:
                    yonetim.siradakiHastayiCagir();
                    break;
                case 4:
                    yonetim.basvuruKapat(protokolNo, Durum.TABURCU, "Tanı");
                    break;
                case 5:
                    yonetim.yatakAta(protokolNo, 1);
                    break;
                case 6:
                    yonetim.personelEkle(new KayitGorevlisi(tcNo(90), "Deniz", "Kara", "K-090",
                            "deniz", SIFRE, 3));
                    break;
                case 7:
                    yonetim.gunlukRaporYaz(new File(testKlasoru, "yetkisiz-rapor.txt"));
                    break;
                case 8:
                    yonetim.geriAl(protokolNo);
                    break;
                default:
                    return false;
            }
            return false;
        }
        catch (YetkisizIslemHatasi ex) {
            return true;
        }
        catch (AcilServisHatasi ex) {
            // Yetki dışında bir nedenle reddedildi: sınamanın beklediği bu değil.
            System.out.println("         beklenmeyen hata: " + ex.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------ 9

    /**
     * 9. grup (T03, T13, T18): verileri kaydedip aynı klasörle YENİ bir sistem nesnesi
     * kurar ("programı kapatıp açmak") ve her şeyin aynen geri geldiğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static void kayitVeYuklemeSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "kayit");
        Basvuru[] kaydedilen = kayitSinamalari(klasor);

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        hastaYuklemeSinamalari(ikinci, kaydedilen[0]);
        basvuruYuklemeSinamalari(ikinci, kaydedilen);
        yatakVePersonelYuklemeSinamalari(ikinci, kaydedilen[0]);
        ikinci.kapat();

        protokolSayaciSinamasi(klasor);
        eksikYatakSatiriSinamasi(klasor, kaydedilen[0].getProtokolNo());
    }

    /**
     * T03, T13: üç başvuru açar, farklı aşamalara getirir ve kayıtların dosyaya yazıldığını sınar.
     *
     * @param klasor kullanılacak veri klasörü
     * @return {gözlemde, sevk edilmiş, muayene bekleyen} başvurular
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static Basvuru[] kayitSinamalari(File klasor) throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        denetle("Boş klasörde üç varsayılan personel oluşur", yonetim.getPersonelListesi().size() == 3);

        yonetim.girisYap("gokhan", SIFRE);
        Date dogum = new GregorianCalendar(1990, 4, 19).getTime();
        Basvuru b1 = yonetim.hastaKaydet(TC_1, "Çağrı", "Öztürk", dogum, "A Rh+", "Penisilin, İyot",
                "Göğüs ağrısı; sol kolda uyuşma", Basvuru.AYAKTAN);
        ArrayList<Hasta> dosyadakiHastalar = new HastaDeposu(klasor).yukle();
        denetle("T03 Geçerli hasta kaydı dosyaya yazılır",
                dosyadakiHastalar.size() == 1 && dosyadakiHastalar.get(0).getTcNo().equals(TC_1));
        Basvuru b2 = yonetim.hastaKaydet(TC_2, "Işıl", "Ünlü", "Baş dönmesi", Basvuru.AMBULANS);
        Basvuru b3 = yonetim.hastaKaydet(TC_3, "Gülşen", "İnce", "Bilek burkulması", Basvuru.AYAKTAN);

        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(b1.getProtokolNo(), Triyaj.KIRMIZI_2, new VitalBulgu(38.4, 118, 165, 95, 24, 92));
        yonetim.triyajYap(b2.getProtokolNo(), Triyaj.SARI_1, null);
        yonetim.triyajYap(b3.getProtokolNo(), Triyaj.YESIL, new VitalBulgu(36.6, 78, 120, 80, 16, 99));

        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        yonetim.yatakAta(b1.getProtokolNo(), 5);
        denetle("T13 Boş yatağa atama dosyaya yazılır",
                satirVarMi(new File(klasor, "yataklar.txt"), "5;" + b1.getProtokolNo()));
        yonetim.siradakiHastayiCagir();
        yonetim.basvuruKapat(b2.getProtokolNo(), Durum.SEVK, "İleri tetkik için sevk; göğüs cerrahisi");
        yonetim.personelEkle(new Hemsire(tcNo(1), "Ömer", "Çakır", "H-002", "omer", "abcd", false));
        // Program kapanır: veri kilidi bırakılır, aynı klasörü bir sonraki nesne açabilir.
        yonetim.kapat();

        Basvuru[] kaydedilen = {b1, b2, b3};
        return kaydedilen;
    }

    /**
     * T18: yeniden yüklenen hastaların Türkçe harfleri ve bütün alanlarıyla geri geldiğini sınar.
     *
     * @param ikinci yeniden yüklenmiş, oturumu açık sistem
     * @param b1     ilk sistemde açılmış, bütün hasta bilgileri dolu başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void hastaYuklemeSinamalari(AcilServisYonetimi ikinci, Basvuru b1) throws AcilServisHatasi {
        denetle("T18 Yeniden açınca bozuk satır yok", ikinci.getAtlananSatirSayisi() == 0);
        denetle("T18 Hasta sayısı aynı", ikinci.getHastaListesi().size() == 3);
        Hasta h1 = ikinci.hastaAra(TC_1);
        Hasta eski = b1.getHasta();
        denetle("T18 Türkçe harfli ad ve soyad korunur", h1.getAdSoyad().equals("Çağrı Öztürk"));
        denetle("T18 Doğum tarihi, kan grubu ve alerji notu korunur",
                eski.getDogumTarihi().equals(h1.getDogumTarihi()) && h1.getKanGrubu().equals("A Rh+")
                        && h1.getAlerjiNotu().equals("Penisilin, İyot"));
        denetle("T18 'Işıl Ünlü' bozulmadan okunur", ikinci.hastaAra(TC_2).getAdSoyad().equals("Işıl Ünlü"));
    }

    /**
     * T18: yeniden yüklenen başvuruların durum, triyaj, vital bulgu, doktor ve çıkış
     * bilgileriyle geri geldiğini sınar.
     *
     * @param ikinci     yeniden yüklenmiş, oturumu açık sistem
     * @param kaydedilen kayitSinamalari'nın döndürdüğü üç başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void basvuruYuklemeSinamalari(AcilServisYonetimi ikinci, Basvuru[] kaydedilen)
            throws AcilServisHatasi {
        Basvuru b1 = kaydedilen[0];
        Basvuru c1 = ikinci.basvuruBul(b1.getProtokolNo());
        denetle("T18 Şikâyet korunur (ayraç virgüle çevrilmiş)",
                c1.getSikayet().equals("Göğüs ağrısı, sol kolda uyuşma"));
        denetle("T18 Durum, triyaj ve geliş zamanı korunur",
                c1.getDurum() == Durum.GOZLEMDE && c1.getTriyajKodu() == Triyaj.KIRMIZI_2
                        && c1.getGelisZamani().equals(b1.getGelisZamani()));
        denetle("T18 Vital bulgular korunur", c1.getVitalBulgu() != null
                && c1.getVitalBulgu().dosyaMetni().equals(b1.getVitalBulgu().dosyaMetni()));
        denetle("T18 Doktor sicil numarasıyla bağlanır",
                c1.getDoktor() != null && c1.getDoktor().getSicilNo().equals("D-001"));
        denetle("T18 Başvuru aynı Hasta nesnesine bağlanır", c1.getHasta() == ikinci.hastaAra(TC_1));

        Basvuru b2 = kaydedilen[1];
        Basvuru c2 = ikinci.basvuruBul(b2.getProtokolNo());
        denetle("T18 Kapalı başvurunun sonucu, notu ve çıkış zamanı korunur",
                c2.getDurum() == Durum.SEVK && c2.getTaniNotu().equals("İleri tetkik için sevk, göğüs cerrahisi")
                        && c2.getCikisZamani() != null && c2.getCikisZamani().equals(b2.getCikisZamani())
                        && c2.getGelisSekli() == Basvuru.AMBULANS);
        Basvuru c3 = ikinci.basvuruBul(kaydedilen[2].getProtokolNo());
        denetle("T18 Muayene bekleyen başvuru korunur",
                c3.getDurum() == Durum.MUAYENE_BEKLIYOR && c3.getTriyajKodu() == Triyaj.YESIL);
    }

    /**
     * T18: yatak doluluğunun ve personelin doğru alt sınıflardan geri geldiğini sınar.
     *
     * @param ikinci yeniden yüklenmiş, "elif" oturumu açık sistem
     * @param b1     5 numaralı yatağa yatırılmış başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakVePersonelYuklemeSinamalari(AcilServisYonetimi ikinci, Basvuru b1)
            throws AcilServisHatasi {
        Yatak[] yataklar = ikinci.getYataklar();
        denetle("T18 Yatak doluluğu korunur: 5 numaralı yatakta aynı başvuru",
                yataklar[4].getBasvuru() == ikinci.basvuruBul(b1.getProtokolNo())
                        && ikinci.yatakDolulugu().getPay() == 1);

        ArrayList<Personel> personel = ikinci.getPersonelListesi();
        int doktor = 0;
        int hemsire = 0;
        int gorevli = 0;
        boolean omerTriyajYapamaz = false;
        for (int i = 0; i < personel.size(); i++) {
            Personel p = personel.get(i);
            if (p instanceof Doktor) {
                doktor++;
            }
            else if (p instanceof Hemsire) {
                hemsire++;
                // Dönüşümden önce tür instanceof ile sınandı; ClassCastException olamaz.
                if (p.getKullaniciAdi().equals("omer")) {
                    omerTriyajYapamaz = !((Hemsire) p).isTriyajYetkisi();
                }
            }
            else if (p instanceof KayitGorevlisi) {
                gorevli++;
            }
        }
        denetle("T18 Personel türleri doğru alt sınıftan oluşur (1 doktor, 2 hemşire, 1 görevli)",
                doktor == 1 && hemsire == 2 && gorevli == 1);
        denetle("T18 Yönetici yetkisi ve hemşirenin triyaj yetkisi korunur",
                ikinci.getAktifPersonel().isYonetici() && omerTriyajYapamaz);
    }

    /**
     * Dosyadan okunan en büyük protokol numarasının sayacı ilerlettiğini sınar. Sayaç
     * static olduğu için, bu JVM'de sayacın ulaşamayacağı büyük bir numara elle yazılır;
     * yeni başvuru tam onun bir fazlasını almalıdır.
     *
     * @param klasor veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void protokolSayaciSinamasi(File klasor) throws AcilServisHatasi, IOException {
        // Hasta TC_2'nin kapanmış (taburcu) ikinci başvurusu; doktoru D-001, çıkış zamanı dolu.
        String[] elleYazilan = {"900000;" + TC_2 + ";1700000000000;Kontrol;0;3;4;D-001;0;Kontrol muayenesi;;1700000600000"};
        satirlarEkle(new File(klasor, "basvurular.txt"), elleYazilan);

        AcilServisYonetimi ucuncu = new AcilServisYonetimi(klasor);
        ucuncu.veriyiYukle();
        ucuncu.girisYap("gokhan", SIFRE);
        denetle("Elle yazılan tutarlı satır bozuk sayılmaz",
                ucuncu.getAtlananSatirSayisi() == 0 && !ucuncu.basvuruBul(900000).acikMi());
        Basvuru yeni = ucuncu.hastaKaydet(tcNo(2), "Ali", "Kaya", "Öksürük", Basvuru.AYAKTAN);
        denetle("Yüklemeden sonra yeni protokol numarası dosyadaki en büyük numaranın bir fazlası (900001)",
                yeni.getProtokolNo() == 900001);
        ucuncu.kapat();
    }

    /**
     * yataklar.txt eksik kalsa da (ör. program dosyalar yazılırken kapandı) gözlemdeki
     * başvurunun kendi kaydından yatağına konduğunu ve o yatağa ikinci hasta atanamadığını sınar.
     *
     * @param klasor           veri klasörü
     * @param gozlemdekiNo     5 numaralı yatakta yatan başvurunun protokol numarası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void eksikYatakSatiriSinamasi(File klasor, int gozlemdekiNo)
            throws AcilServisHatasi, IOException {
        String[] yalnizcaBaslik = {new YatakDeposu(klasor).baslikSatiri()};
        dosyayaYaz(new File(klasor, "yataklar.txt"), yalnizcaBaslik);

        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        Basvuru gozlemdeki = yonetim.basvuruBul(gozlemdekiNo);
        denetle("yataklar.txt eksikken gözlemdeki hasta kendi kaydındaki yatağa konur",
                yonetim.getAtlananSatirSayisi() == 0 && gozlemdeki.getDurum() == Durum.GOZLEMDE
                        && yonetim.getYataklar()[4].getBasvuru() == gozlemdeki);

        Basvuru cagrilan = yonetim.siradakiHastayiCagir();
        int doluYatak = 0;
        try {
            yonetim.yatakAta(cagrilan.getProtokolNo(), 5);
        }
        catch (YatakDoluHatasi ex) {
            doluYatak = ex.getYatakNo();
        }
        denetle("Aynı yatağa ikinci hasta atanamaz", doluYatak == 5);
        yonetim.kapat();
    }

    // ------------------------------------------------------------------ 10

    /**
     * 10. grup (T19): eksik, bozuk, yanlış kodlanmış ve BOM'lu dosyaları sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bozukDosyaSinamalari() throws AcilServisHatasi, IOException {
        eksikDosyaSinamalari();
        bozukSatirSinamalari();
        kodlamaHatasiSinamalari();
        bozukPersonelDosyasiSinamasi();
        bomSinamasi();
    }

    /**
     * Hiç oluşturulmamış bir klasörden okumanın hata değil boş liste verdiğini sınar.
     *
     * @throws AcilServisHatasi okuma istisna atarsa (sınama kalır)
     */
    private static void eksikDosyaSinamalari() throws AcilServisHatasi {
        File olmayan = new File(testKlasoru, "olmayan-klasor");
        ArrayList<Hasta> hastalar = new HastaDeposu(olmayan).yukle();
        ArrayList<Basvuru> basvurular = new BasvuruDeposu(olmayan).yukle(hastalar, new ArrayList<Personel>());
        Yatak[] yataklar = new YatakDeposu(olmayan).yukle(AcilServisYonetimi.YATAK_SAYISI, basvurular);
        denetle("Olmayan dosyalar boş liste olarak okunur", hastalar.isEmpty() && basvurular.isEmpty());
        denetle("Yatak dosyası yoksa bütün yataklar boş oluşur",
                yataklar.length == 12 && !yataklar[0].isDolu() && yataklar[11].getYatakNo() == 12);
        denetle("Okuma klasör oluşturmaz", !olmayan.exists());
    }

    /**
     * T19: elle bozulmuş ve birbiriyle çelişen satırların atlandığını, sayıldığını, geri
     * kalanın yüklendiğini ve dosyaların üzerine yazılmadan önce yedeklendiğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bozukSatirSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "bozuk");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru saglam = yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_2, "Burak", "Demir", "Kesik yarası", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_3, "Cemile", "Kara", "Ateş", Basvuru.AYAKTAN);

        // Sağlam satırın alanları kopyalanıp bozulur.
        String satir = saglam.dosyaSatirinaCevir();
        String[] alan = satir.split(";", -1);
        String sayiDegil = "x9" + satir.substring(alan[0].length());
        String hastaYok = "777;" + tcNo(3) + satir.substring(alan[0].length() + 12);
        alan[0] = "778";
        alan[6] = String.valueOf(Durum.MUAYENE_BEKLIYOR);
        String triyajsizBekliyor = satirKur(alan);
        alan[0] = "779";
        alan[4] = String.valueOf(Basvuru.AMBULANS);
        alan[5] = String.valueOf(Triyaj.YESIL);
        String ambulansYesil = satirKur(alan);
        String[] bozukBasvurular = {"bu satır bozuk", sayiDegil, hastaYok, triyajsizBekliyor, ambulansYesil};
        satirlarEkle(new File(klasor, "basvurular.txt"), bozukBasvurular);
        String[] bozukHastalar = {"12345678901;Ali;Veli;;0 Rh+;"};
        satirlarEkle(new File(klasor, "hastalar.txt"), bozukHastalar);
        String[] bozukYataklar = {"99;1"};
        satirlarEkle(new File(klasor, "yataklar.txt"), bozukYataklar);
        yonetim.kapat();

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        denetle("T19 Bozuk ve çelişen satırlar atlanır ve sayılır (5 başvuru + 1 hasta + 1 yatak)",
                ikinci.getAtlananSatirSayisi() == 7);
        denetle("T19 Bozuk satırlara rağmen sağlam kayıtlar yüklenir",
                ikinci.listele().size() == 3 && ikinci.getHastaListesi().size() == 3);
        denetle("T19 Yatak dizisi yine 12 boş yatakla kurulur",
                ikinci.getYataklar().length == 12 && ikinci.yatakDolulugu().getPay() == 0);
        File yedek = ikinci.getSonYedekKlasoru();
        denetle("T19 Bozuk satırlar silinmeden önce dosyaların yedeği alınır",
                yedek != null && satirVarMi(new File(yedek, "basvurular.txt"), "bu satır bozuk"));
        ikinci.kapat();
    }

    /**
     * UTF-8 olmayan (Not Defteri'nde ANSI olarak kaydedilmiş) dosyanın sessizce yarım
     * okunmadığını, yüklemenin durduğunu ve dosyanın üzerine yazılmadığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void kodlamaHatasiSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "kodlama");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_2, "Burak", "Demir", "Göğüs ağrısı", Basvuru.AYAKTAN);
        yonetim.kapat();

        // ISO-8859-9 (Türkçe ANSI) ile "ş", "ğ" gibi harfler UTF-8'de geçersiz baytlara dönüşür.
        File basvuruDosyasi = new File(klasor, "basvurular.txt");
        dosyayiYenidenYaz(basvuruDosyasi, "ISO-8859-9", "", true);
        long uzunluk = basvuruDosyasi.length();

        boolean durdu = false;
        try {
            new AcilServisYonetimi(klasor).veriyiYukle();
        }
        catch (VeriDosyasiHatasi ex) {
            durdu = ex.getDosyaAdi().equals("basvurular.txt");
        }
        denetle("UTF-8 olmayan dosya yarım okunmaz, yükleme VeriDosyasiHatasi ile durur", durdu);
        denetle("Okunamayan dosyanın üzerine yazılmaz", basvuruDosyasi.length() == uzunluk);

        boolean yedekDurdu = false;
        try {
            DosyaDeposu[] depolar = {new BasvuruDeposu(klasor)};
            new VeriYedekleyici(klasor).yedekle(depolar);
        }
        catch (VeriDosyasiHatasi ex) {
            yedekDurdu = true;
        }
        denetle("Okunamayan dosyanın yarım yedeği 'kopyalandı' sayılmaz", yedekDurdu);
    }

    /**
     * personel.txt var ama hiçbir satırı okunamıyorsa varsayılan personelin (herkesin
     * bildiği şifreyle) yeniden OLUŞTURULMADIĞINI ve hiçbir dosyanın silinmediğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bozukPersonelDosyasiSinamasi() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "bozuk-personel");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        muayeneyeHazirla(yonetim, TC_1, Triyaj.SARI_2);
        yonetim.kapat();

        File personelDosyasi = new File(klasor, "personel.txt");
        String[] bozukPersonel = {new PersonelDeposu(klasor).baslikSatiri(), "DOKTOR;bozuk satır"};
        dosyayaYaz(personelDosyasi, bozukPersonel);
        File basvuruDosyasi = new File(klasor, "basvurular.txt");
        long uzunluk = basvuruDosyasi.length();

        boolean durdu = false;
        try {
            new AcilServisYonetimi(klasor).veriyiYukle();
        }
        catch (VeriDosyasiHatasi ex) {
            durdu = true;
        }
        denetle("Personel dosyası okunamazsa yükleme durur", durdu);
        denetle("Varsayılan personel bozuk dosyanın üzerine yazılmaz",
                satirVarMi(personelDosyasi, "DOKTOR;bozuk") && !satirVarMi(personelDosyasi, "DOKTOR;41000000140"));
        denetle("Doktoru okunamayan başvuru dosyadan silinmez", basvuruDosyasi.length() == uzunluk);
    }

    /**
     * Başında BOM işareti olan, başlıksız personel dosyasında ilk kaydın (yönetici)
     * atlanmadığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bomSinamasi() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "bom");
        AcilServisYonetimi ilk = new AcilServisYonetimi(klasor);
        ilk.veriyiYukle();
        ilk.kapat();
        dosyayiYenidenYaz(new File(klasor, "personel.txt"), "UTF-8", DosyaDeposu.BOM, false);

        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        boolean girdi = false;
        try {
            girdi = yonetim.girisYap("elif", SIFRE) != null;
        }
        catch (KayitBulunamadiHatasi ex) {
            girdi = false;
        }
        denetle("BOM'lu, başlıksız dosyada ilk kayıt okunur (yönetici oturum açar)",
                yonetim.getAtlananSatirSayisi() == 0 && girdi);
        yonetim.kapat();
    }

    // ------------------------------------------------------------------ 11

    /**
     * 11. grup (T01, T02, T12): oturum açma ve her rolün yapamayacağı işlemlerin reddini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void oturumVeYetkiSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = yeniSistem("yetki");
        girisSinamalari(yonetim);
        int no = rolYetkiSinamalari(yonetim);
        muayeneSonucuYetkiSinamalari(yonetim, no);
        oturumKapatmaSinamalari(yonetim);
    }

    /**
     * T01, T02: doğru girişin kabul edildiğini, yanlış ad ya da şifrede aynı mesajın verildiğini sınar.
     *
     * @param yonetim boş sistem
     * @throws AcilServisHatasi doğru giriş reddedilirse
     */
    private static void girisSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        Personel giren = yonetim.girisYap("elif", SIFRE);
        denetle("T01 Doğru kullanıcı adı ve şifreyle oturum açılır",
                giren instanceof Doktor && yonetim.getAktifPersonel() == giren);

        String yanlisSifreMesaji = "";
        try {
            yonetim.girisYap("elif", "4321");
        }
        catch (KayitBulunamadiHatasi ex) {
            yanlisSifreMesaji = ex.getMessage();
        }
        denetle("T02 Yanlış şifre reddedilir", yanlisSifreMesaji.equals("Kullanıcı adı ya da şifre hatalı"));
        denetle("T02 Başarısız denemeden sonra açık oturum kalmaz", yonetim.getAktifPersonel() == null);

        String yanlisAdMesaji = "";
        try {
            yonetim.girisYap("olmayan", SIFRE);
        }
        catch (KayitBulunamadiHatasi ex) {
            yanlisAdMesaji = ex.getMessage();
        }
        denetle("Yanlış kullanıcı adında da aynı mesaj verilir (hangisi olduğu söylenmez)",
                yanlisAdMesaji.equals(yanlisSifreMesaji));
        denetle("Oturum yokken hasta kaydı reddedilir", yetkisizMi(yonetim, 1, 0));
    }

    /**
     * Kayıt görevlisi, hemşire ve doktorun kendi rollerine ait olmayan işlemlerinin reddedildiğini sınar.
     *
     * @param yonetim oturumu kapalı sistem
     * @return sınamalar sonunda muayenede olan başvurunun protokol numarası
     * @throws AcilServisHatasi rolün yapabileceği bir işlem reddedilirse
     */
    private static int rolYetkiSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        int no = yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN).getProtokolNo();
        denetle("Çekirdek: Kayıt görevlisi triyaj yapamaz", yetkisizMi(yonetim, 2, no));
        denetle("Kayıt görevlisi hasta çağıramaz", yetkisizMi(yonetim, 3, no));
        denetle("Kayıt görevlisi yatak atayamaz", yetkisizMi(yonetim, 5, no));
        denetle("Kayıt görevlisi personel ekleyemez", yetkisizMi(yonetim, 6, no));

        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(no, Triyaj.SARI_1, null);
        denetle("Hemşire hasta kaydı açamaz", yetkisizMi(yonetim, 1, no));
        denetle("Hemşire hastayı muayeneye çağıramaz", yetkisizMi(yonetim, 3, no));
        denetle("Hemşire başvuru kapatamaz", yetkisizMi(yonetim, 4, no));
        denetle("Yönetici olmayan hemşire rapor alamaz", yetkisizMi(yonetim, 7, no));

        yonetim.girisYap("elif", SIFRE);
        denetle("Çekirdek: Doktor hasta kaydı açamaz", yetkisizMi(yonetim, 1, no));
        denetle("Doktor triyaj yapamaz", yetkisizMi(yonetim, 2, no));
        yonetim.siradakiHastayiCagir();
        return no;
    }

    /**
     * T12: kayıt görevlisinin muayene sonucu giremediğini ve doktorun değişikliğini geri alamadığını sınar.
     *
     * @param yonetim sistem
     * @param no      muayenedeki başvurunun protokol numarası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void muayeneSonucuYetkiSinamalari(AcilServisYonetimi yonetim, int no) throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        String mesaj = "";
        try {
            yonetim.basvuruKapat(no, Durum.TABURCU, "Tanı");
        }
        catch (YetkisizIslemHatasi ex) {
            mesaj = ex.getMessage();
        }
        denetle("T12 Kayıt görevlisi muayene sonucu giremez", mesaj.equals("Kayıt görevlisi rolü muayene işlemini yapamaz"));
        denetle("Kayıt görevlisi doktorun değişikliğini geri alamaz", yetkisizMi(yonetim, 8, no));
        denetle("Reddedilen işlem başvuruyu değiştirmez", yonetim.basvuruBul(no).getDurum() == Durum.MUAYENEDE);
    }

    /**
     * Oturum kapatıldıktan sonra okuma işlemlerinin de, geçersiz değer verilse bile önce
     * oturum yüzünden reddedildiğini sınar.
     *
     * @param yonetim oturumu açık sistem
     */
    private static void oturumKapatmaSinamalari(AcilServisYonetimi yonetim) {
        yonetim.cikisYap();
        denetle("Çıkıştan sonra aktif personel yok", yonetim.getAktifPersonel() == null);
        boolean listeReddedildi = false;
        try {
            yonetim.listele();
        }
        catch (YetkisizIslemHatasi ex) {
            listeReddedildi = true;
        }
        denetle("Oturum yokken liste bile görülemez", listeReddedildi);
        boolean renkReddedildi = false;
        try {
            yonetim.renkleListele("Mor");
        }
        catch (YetkisizIslemHatasi ex) {
            renkReddedildi = true;
        }
        catch (GecersizVeriHatasi ex) {
            renkReddedildi = false;
        }
        denetle("Oturum yokken renk listesi, renk geçersiz olsa da önce yetki yüzünden reddedilir", renkReddedildi);
    }

    // ------------------------------------------------------------------ 12

    /**
     * 12. grup (T04, T05, T06, T07, T16, T17): hasta kaydı kurallarını ve iki aramayı sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void hastaKaydiVeAramaSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = yeniSistem("hasta");
        yonetim.girisYap("gokhan", SIFRE);
        kayitDogrulamaSinamalari(yonetim);
        Hasta hasta = ayniHastaSinamalari(yonetim);
        yonetim.hastaKaydet(TC_2, "Işıl", "Işık", "Baş dönmesi", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_3, "İsmail", "Çelik", "Sırt ağrısı", Basvuru.AYAKTAN);
        aramaSinamalari(yonetim, hasta);
    }

    /**
     * Hasta kaydını verilen değerlerle dener.
     *
     * @param yonetim kayıt görevlisi oturumu açık sistem
     * @param tcNo    denenecek T.C. numarası
     * @param ad      denenecek ad
     * @param sikayet denenecek şikâyet
     * @return GecersizVeriHatasi atıldıysa hatalı alanın adı; atılmadıysa boş metin
     * @throws AcilServisHatasi başka bir istisna atılırsa
     */
    private static String hataliAlan(AcilServisYonetimi yonetim, String tcNo, String ad, String sikayet)
            throws AcilServisHatasi {
        try {
            yonetim.hastaKaydet(tcNo, ad, "Öztürk", sikayet, Basvuru.AYAKTAN);
            return "";
        }
        catch (GecersizVeriHatasi ex) {
            return ex.getAlanAdi();
        }
    }

    /**
     * T04, T05, T06: hatalı T.C. numarasının, boş adın ve boş şikâyetin reddedildiğini sınar.
     *
     * @param yonetim kayıt görevlisi oturumu açık, boş sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void kayitDogrulamaSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        denetle("T04 10 haneli T.C. numarası reddedilir",
                hataliAlan(yonetim, "1000000014", "Çağrı", "Karın ağrısı").equals("T.C. kimlik no"));
        denetle("T05 Denetim hanesi tutmayan T.C. numarası reddedilir",
                hataliAlan(yonetim, "10000000147", "Çağrı", "Karın ağrısı").equals("T.C. kimlik no"));
        denetle("T06 Boş ad reddedilir", hataliAlan(yonetim, TC_1, "", "Karın ağrısı").equals("Ad"));
        denetle("Boş şikâyet reddedilir", hataliAlan(yonetim, TC_2, "Işıl", " ").equals("Şikâyet"));
        denetle("Reddedilen kayıtlar yarım hasta bırakmaz", yonetim.getHastaListesi().isEmpty());
    }

    /**
     * T07: aynı T.C. ile ikinci başvurunun aynı hastayı kullandığını; açık başvuru varken ya
     * da ad-soyad uyuşmazken başvurunun reddedildiğini sınar.
     *
     * @param yonetim kayıt görevlisi oturumu açık sistem
     * @return TC_1 numaralı hasta
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static Hasta ayniHastaSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        Basvuru ilk = yonetim.hastaKaydet(TC_1, "Çağrı", "Öztürk", "Karın ağrısı", Basvuru.AYAKTAN);
        denetle("Açık başvurusu olan hastaya ikinci başvuru açılmaz",
                hataliAlan(yonetim, TC_1, "Çağrı", "Baş ağrısı").equals("T.C. kimlik no"));

        // İlk başvuru kapatılır, sonra aynı T.C. ile yeniden gelinir.
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(ilk.getProtokolNo(), Triyaj.YESIL, null);
        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        yonetim.basvuruKapat(ilk.getProtokolNo(), Durum.TABURCU, "Gastrit");
        yonetim.girisYap("gokhan", SIFRE);
        denetle("Kayıtlı T.C. başka bir adla gelirse reddedilir (başka birinin dosyasına yazılmaz)",
                hataliAlan(yonetim, TC_1, "Ayşe", "Kontrol").equals("Ad soyad")
                        && hataliAlan(yonetim, TC_1, "", "Kontrol").equals("Ad soyad"));
        // Ad küçük harfle yazılsa da aynı kişidir.
        Basvuru ikinci = yonetim.hastaKaydet(TC_1, "çağrı", "ÖZTÜRK", "Kontrol", Basvuru.AYAKTAN);
        denetle("T07 Aynı T.C. ile ikinci başvuru aynı hastayı kullanır",
                ikinci.getHasta() == ilk.getHasta() && yonetim.getHastaListesi().size() == 1
                        && ikinci.getProtokolNo() != ilk.getProtokolNo());
        return ilk.getHasta();
    }

    /**
     * T16, T17: T.C. ile aramayı ve ad-soyad parçasıyla, Türkçe harf kurallarına uyan aramayı sınar.
     *
     * @param yonetim Çağrı Öztürk, Işıl Işık ve İsmail Çelik kayıtlı sistem
     * @param hasta   TC_1 numaralı hasta
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void aramaSinamalari(AcilServisYonetimi yonetim, Hasta hasta) throws AcilServisHatasi {
        boolean bulunamadi = false;
        try {
            yonetim.hastaAra(tcNo(77));
        }
        catch (KayitBulunamadiHatasi ex) {
            bulunamadi = true;
        }
        denetle("T16 Kayıtlı olmayan T.C. ile arama KayitBulunamadiHatasi atar", bulunamadi);
        denetle("T.C. ile arama doğru hastayı bulur", yonetim.hastaAra(TC_1) == hasta);

        denetle("T17 Ad parçasıyla arama: 'ışıl' -> Işıl Işık", yonetim.hastaAra("ışıl", "").size() == 1);
        denetle("T17 Büyük harfle arama Türkçe kurala uyar: 'IŞIL', 'IŞI'",
                yonetim.hastaAra("IŞIL", "IŞI").size() == 1);
        ArrayList<Hasta> bulunan = yonetim.hastaAra("", "çel");
        denetle("T17 Soyad parçasıyla arama: 'çel' -> İsmail Çelik",
                bulunan.size() == 1 && bulunan.get(0).getTcNo().equals(TC_3));
        bulunan = yonetim.hastaAra("i", "");
        denetle("T17 'i' araması 'İsmail'i bulur, 'Işıl'ı bulmaz",
                bulunan.size() == 1 && bulunan.get(0).getAd().equals("İsmail"));
        denetle("Hiç eşleşme yoksa boş liste döner", yonetim.hastaAra("Zeynep", "").isEmpty());
        boolean bosArama = false;
        try {
            yonetim.hastaAra("", " ");
        }
        catch (GecersizVeriHatasi ex) {
            bosArama = true;
        }
        denetle("Ad ve soyad boşken arama reddedilir", bosArama);
    }

    // ------------------------------------------------------------------ 13

    /**
     * 13. grup (T08, T09, T10, T11): triyaj kurallarını, bekleme sırasını ve çağırmayı sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void triyajVeSiraSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = yeniSistem("sira");
        Basvuru[] b = siraHazirla(yonetim);
        bekleyenSirasiSinamalari(yonetim, b);
        triyajKuralSinamalari(yonetim, b[1].getProtokolNo());
        triyajOneriSinamalari();
        cagirmaSinamalari(yonetim, b);
    }

    /**
     * Altı başvuru açar ve karışık düzeylerle triyaj yapar. Geliş sırası: b[0] önce, b[5] en son.
     *
     * @param yonetim boş sistem
     * @return triyajı yapılmış altı başvuru; hemşirenin oturumu açık kalır
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static Basvuru[] siraHazirla(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru[] b = new Basvuru[6];
        for (int i = 0; i < b.length; i++) {
            b[i] = yonetim.hastaKaydet(tcNo(10 + i), "Hasta", "Sıra", "Şikâyet " + (i + 1), Basvuru.AYAKTAN);
        }
        int[] kodlar = {Triyaj.SARI_1, Triyaj.YESIL, Triyaj.KIRMIZI_1, Triyaj.SARI_2, Triyaj.KIRMIZI_2, Triyaj.SARI_1};
        yonetim.girisYap("isil", SIFRE);
        for (int i = 0; i < b.length; i++) {
            yonetim.triyajYap(b[i].getProtokolNo(), kodlar[i], null);
        }
        return b;
    }

    /**
     * T09, T10: beş düzeyin sırasını, aynı düzeyde geliş sırasını, renk listesini ve sayıları sınar.
     *
     * @param yonetim sistem
     * @param b       siraHazirla'nın başvuruları
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void bekleyenSirasiSinamalari(AcilServisYonetimi yonetim, Basvuru[] b) throws AcilServisHatasi {
        ArrayList<Basvuru> sira = yonetim.listele(Durum.MUAYENE_BEKLIYOR);
        boolean beklenenSira = sira.size() == 6 && sira.get(0) == b[2] && sira.get(1) == b[4]
                && sira.get(4) == b[3] && sira.get(5) == b[1];
        denetle("T09 Kırmızı, sarı ve yeşil beş düzey sırasıyla dizilir", beklenenSira);
        denetle("T10 Aynı düzeyde önce gelen önce sıralanır (Sarı 1)", sira.get(2) == b[0] && sira.get(3) == b[5]);
        denetle("Renge göre liste: 3 sarı", yonetim.renkleListele("Sarı").size() == 3);
        boolean renkHatasi = false;
        try {
            yonetim.renkleListele("Mor");
        }
        catch (GecersizVeriHatasi ex) {
            renkHatasi = true;
        }
        denetle("Tanımsız renk reddedilir", renkHatasi);
        int[] sayilar = yonetim.bekleyenSayilari();
        denetle("Düzeylere göre bekleyen sayıları: 0,1,1,2,1,1",
                sayilar[0] == 0 && sayilar[1] == 1 && sayilar[2] == 1 && sayilar[3] == 2
                        && sayilar[4] == 1 && sayilar[5] == 1);
    }

    /**
     * T08: sınır dışı ateşin ve ambulansla gelen hastaya yeşil verilmesinin reddedildiğini sınar.
     *
     * @param yonetim    hemşire oturumu açık sistem
     * @param protokolNo muayene bekleyen bir başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void triyajKuralSinamalari(AcilServisYonetimi yonetim, int protokolNo) throws AcilServisHatasi {
        boolean atesReddedildi = false;
        try {
            yonetim.triyajYap(protokolNo, Triyaj.YESIL, new VitalBulgu(45.5, 80, 120, 80, 16, 98));
        }
        catch (GecersizVeriHatasi ex) {
            atesReddedildi = ex.getAlanAdi().equals("Ateş");
        }
        denetle("T08 Sınır dışı ateş (45.5) reddedilir", atesReddedildi);

        yonetim.girisYap("gokhan", SIFRE);
        Basvuru ambulans = yonetim.hastaKaydet(tcNo(20), "Kemal", "Tunç", "Trafik kazası", Basvuru.AMBULANS);
        yonetim.girisYap("isil", SIFRE);
        boolean yesilReddedildi = false;
        try {
            yonetim.triyajYap(ambulans.getProtokolNo(), Triyaj.YESIL, null);
        }
        catch (GecersizVeriHatasi ex) {
            yesilReddedildi = true;
        }
        denetle("Çekirdek: Ambulansla gelen hastaya yeşil verilemez",
                yesilReddedildi && ambulans.getDurum() == Durum.TRIYAJ_BEKLIYOR);
    }

    /**
     * triyajOner'in Ek-4'e uyan kurallarını sınar (öneri; kararı hemşire verir). Kuralların
     * sınır değerleri 22. grupta, gerekçeli triyaj 23. grupta ayrıntılı sınanır.
     *
     * @throws GecersizVeriHatasi ölçüm değerleri reddedilirse (sınama kalır)
     */
    private static void triyajOneriSinamalari() throws GecersizVeriHatasi {
        denetle("Öneri: olağan değerler -> öneri yok (sistem kendiliğinden Yeşil demez)",
                AcilServisYonetimi.triyajOner(new VitalBulgu(36.8, 80, 120, 80, 16, 98)) == Triyaj.YAPILMADI);
        denetle("Öneri: oksijen %80 -> Kırmızı 2 (Ek-4 Kırmızı kategori 2, pulseoksimetri <%90)",
                AcilServisYonetimi.triyajOner(new VitalBulgu(36.8, 80, 120, 80, 16, 80)) == Triyaj.KIRMIZI_2);
        denetle("Öneri: ateş 39.8, öbürleri olağan -> Sarı 2 (Ek-4 Sarı kategori 2; eşik proje varsayımı)",
                AcilServisYonetimi.triyajOner(new VitalBulgu(39.8, 95, 130, 85, 18, 97)) == Triyaj.SARI_2);
        denetle("Öneri: ölçüm yoksa öneri yok", AcilServisYonetimi.triyajOner(null) == Triyaj.YAPILMADI);
    }

    /**
     * T11: doktorun en öncelikli hastayı çağırdığını, bekleyen yoksa istisna atıldığını sınar.
     *
     * @param yonetim sistem
     * @param b       siraHazirla'nın başvuruları
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void cagirmaSinamalari(AcilServisYonetimi yonetim, Basvuru[] b) throws AcilServisHatasi {
        yonetim.girisYap("elif", SIFRE);
        Basvuru cagrilan = yonetim.siradakiHastayiCagir();
        denetle("T11 Doktor sıradakini çağırır: en önce Kırmızı 1",
                cagrilan == b[2] && cagrilan.getDurum() == Durum.MUAYENEDE
                        && cagrilan.getDoktor() == yonetim.getAktifPersonel());
        denetle("T11 Sonraki çağrı Kırmızı 2'yi getirir", yonetim.siradakiHastayiCagir() == b[4]);

        AcilServisYonetimi bos = yeniSistem("sira-bos");
        bos.girisYap("elif", SIFRE);
        boolean kimseYok = false;
        try {
            bos.siradakiHastayiCagir();
        }
        catch (KayitBulunamadiHatasi ex) {
            kimseYok = true;
        }
        denetle("Bekleyen yoksa KayitBulunamadiHatasi atılır", kimseYok);
    }

    // ------------------------------------------------------------------ 14

    /**
     * 14. grup (T13, T14, T15): yatak numarası sınırlarını, atamayı, dolu yatağı ve taburcuyu sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static void yatakVeKapatmaSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "yatak");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        Basvuru b = muayeneyeHazirla(yonetim, tcNo(30), Triyaj.SARI_1);
        yatakNumarasiSinamalari(yonetim, b.getProtokolNo());
        Basvuru c = yatakAtamaSinamalari(yonetim, klasor, b);
        yatakDolulukSinamalari(yonetim, c);
        kapatmaSinamalari(yonetim, b);
    }

    /**
     * Sınır dışı yatak numaralarının dizi hatası yerine GecersizVeriHatasi ile reddedildiğini sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param no      muayenedeki başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakNumarasiSinamalari(AcilServisYonetimi yonetim, int no) throws AcilServisHatasi {
        int reddedilen = 0;
        int[] hataliNumaralar = {0, 13, -1};
        for (int i = 0; i < hataliNumaralar.length; i++) {
            try {
                yonetim.yatakAta(no, hataliNumaralar[i]);
            }
            catch (GecersizVeriHatasi ex) {
                reddedilen++;
            }
            catch (ArrayIndexOutOfBoundsException ex) {
                System.out.println("         dizi sınırı hatası dışarı sızdı");
            }
        }
        denetle("Geçersiz yatak numaraları (0, 13, -1) GecersizVeriHatasi ile reddedilir", reddedilen == 3);
        boolean bosaltmaReddedildi = false;
        try {
            yonetim.yatakBosalt(13);
        }
        catch (GecersizVeriHatasi ex) {
            bosaltmaReddedildi = true;
        }
        denetle("Sınır dışı yatak boşaltma da reddedilir", bosaltmaReddedildi);
    }

    /**
     * T13, T14: boş yatağa atamayı, dosyaya yazılmasını ve dolu yatağa atamanın reddini sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param klasor  veri klasörü
     * @param b       muayenedeki başvuru (3 numaralı yatağa yatırılır)
     * @return 1 numaralı yatağa yatırılan ikinci başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static Basvuru yatakAtamaSinamalari(AcilServisYonetimi yonetim, File klasor, Basvuru b)
            throws AcilServisHatasi, IOException {
        yonetim.yatakAta(b.getProtokolNo(), 3);
        denetle("T13 Muayenedeki hasta boş yatağa atanır, gözleme geçer",
                b.getDurum() == Durum.GOZLEMDE && b.getYatakNo() == 3
                        && yonetim.getYataklar()[2].getBasvuru() == b);
        denetle("T13 Atama dosyaya yazılır", satirVarMi(new File(klasor, "yataklar.txt"), "3;" + b.getProtokolNo()));

        Basvuru c = muayeneyeHazirla(yonetim, tcNo(31), Triyaj.SARI_2);
        int doluYatak = 0;
        try {
            yonetim.yatakAta(c.getProtokolNo(), 3);
        }
        catch (YatakDoluHatasi ex) {
            doluYatak = ex.getYatakNo();
        }
        denetle("T14 Dolu yatağa atama YatakDoluHatasi atar ve yatak numarasını taşır", doluYatak == 3);
        denetle("T14 Reddedilen hasta muayenede kalır", c.getDurum() == Durum.MUAYENEDE);
        denetle("İlk boş yatak seçilir (1)", yonetim.yatakAta(c.getProtokolNo()) == 1);
        return c;
    }

    /**
     * Bütün yataklar dolunca numarasız YatakDoluHatasi atıldığını ve yatak boşaltmayı sınar.
     *
     * @param yonetim doktor oturumu açık, iki yatağı dolu sistem
     * @param c       1 numaralı yatakta yatan başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakDolulukSinamalari(AcilServisYonetimi yonetim, Basvuru c) throws AcilServisHatasi {
        // Kalan on yatak doldurulur.
        for (int i = 0; i < 10; i++) {
            Basvuru d = muayeneyeHazirla(yonetim, tcNo(40 + i), Triyaj.SARI_2);
            yonetim.yatakAta(d.getProtokolNo());
        }
        denetle("On iki yatak doludur (%100)", yonetim.yatakDolulugu().yuzde() == 100);
        Basvuru fazla = muayeneyeHazirla(yonetim, tcNo(50), Triyaj.YESIL);
        boolean hepsiDolu = false;
        try {
            yonetim.yatakAta(fazla.getProtokolNo());
        }
        catch (YatakDoluHatasi ex) {
            hepsiDolu = ex.getYatakNo() == 0;
        }
        denetle("Boş yatak kalmayınca YatakDoluHatasi (yatak numarasız) atılır", hepsiDolu);

        Basvuru cikan = yonetim.yatakBosalt(1);
        denetle("Yatak boşaltılınca hasta muayeneye döner",
                cikan == c && c.getDurum() == Durum.MUAYENEDE && !yonetim.getYataklar()[0].isDolu());
    }

    /**
     * T15: taburcunun yatağı boşalttığını ve günlüğe kullanıcı ve yatak bilgisiyle satır düştüğünü sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param b       3 numaralı yatakta yatan başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void kapatmaSinamalari(AcilServisYonetimi yonetim, Basvuru b) throws AcilServisHatasi {
        int no = b.getProtokolNo();
        boolean taniGerekli = false;
        try {
            yonetim.basvuruKapat(no, Durum.TABURCU, "");
        }
        catch (GecersizVeriHatasi ex) {
            taniGerekli = true;
        }
        denetle("Tanı notu olmadan kapatılamaz", taniGerekli && b.acikMi());

        yonetim.basvuruKapat(no, Durum.TABURCU, "Gözlem sonrası taburcu");
        denetle("T15 Taburcu edilen hastanın yatağı boşalır",
                !b.acikMi() && b.getYatakNo() == 0 && !yonetim.getYataklar()[2].isDolu());
        ArrayList<String> gunluk = yonetim.islemGunluguOku();
        String sonSatir = "";
        // Günlük boşsa get(-1) program hatası verirdi; önce boyuta bakılır.
        if (!gunluk.isEmpty()) {
            sonSatir = gunluk.get(gunluk.size() - 1);
        }
        denetle("T15 Günlüğe taburcu satırı düşer (kullanıcı ve yatak bilgisiyle)",
                sonSatir.contains(";elif;Başvuru kapatıldı: protokol " + no)
                        && sonSatir.contains("3 numaralı yatak boşaldı"));
    }

    // ------------------------------------------------------------------ 15

    /**
     * 15. grup: geri almanın triyajı, yatağı ve taburcuyu geri getirdiğini; hastanın iki açık
     * başvurusu olacaksa reddedildiğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void geriAlmaSinamalari() throws AcilServisHatasi {
        File klasor = new File(testKlasoru, "geri");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru b = yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Karın ağrısı", Basvuru.AYAKTAN);
        triyajGeriAlmaSinamalari(yonetim, b);
        yatakGeriAlmaSinamalari(yonetim, klasor, b);
        ikinciAcikBasvuruGeriAlmaSinamasi(yonetim, b);
    }

    /**
     * Triyajın arka arkaya iki kez geri alınabildiğini ve değişiklik kalmayınca istisna atıldığını sınar.
     *
     * @param yonetim sistem
     * @param b       triyaj bekleyen başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void triyajGeriAlmaSinamalari(AcilServisYonetimi yonetim, Basvuru b) throws AcilServisHatasi {
        int no = b.getProtokolNo();
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(no, Triyaj.SARI_2, null);
        // Triyajı yapılmış hastanın düzeyi yalnızca yeniden triyajla, nedeni yazılarak değişir.
        yonetim.yenidenTriyajYap(no, Triyaj.KIRMIZI_2, new VitalBulgu(37.0, 125, 95, 60, 26, 91),
                "Bekleme alanında nefes darlığı arttı");
        yonetim.geriAl(no);
        denetle("Geri al, önceki triyaj düzeyini ve tek kayıtlık geçmişi getirir",
                b.getTriyajKodu() == Triyaj.SARI_2 && b.getVitalBulgu() == null && b.getTriyajGecmisi().size() == 1);
        yonetim.geriAl(no);
        denetle("İkinci geri al, triyaj öncesine döner",
                b.getTriyajKodu() == Triyaj.YAPILMADI && b.getDurum() == Durum.TRIYAJ_BEKLIYOR);
        boolean kalmadi = false;
        try {
            yonetim.geriAl(no);
        }
        catch (KayitBulunamadiHatasi ex) {
            kalmadi = true;
        }
        denetle("Geri alınacak değişiklik kalmayınca KayitBulunamadiHatasi atılır", kalmadi);
    }

    /**
     * Yatak atamasını ve taburcuyu geri almanın yatakları tutarlı bıraktığını, geri alınmış
     * halin dosyaya da yazıldığını sınar.
     *
     * @param yonetim hemşire oturumu açık sistem
     * @param klasor  veri klasörü
     * @param b       triyaj bekleyen başvuru (sonunda 7 numaralı yatakta gözlemde kalır)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakGeriAlmaSinamalari(AcilServisYonetimi yonetim, File klasor, Basvuru b)
            throws AcilServisHatasi {
        int no = b.getProtokolNo();
        yonetim.triyajYap(no, Triyaj.SARI_1, null);
        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        yonetim.yatakAta(no, 7);
        yonetim.geriAl(no);
        denetle("Yatak atamasını geri almak yatağı da boşaltır",
                b.getDurum() == Durum.MUAYENEDE && b.getYatakNo() == 0 && !yonetim.getYataklar()[6].isDolu());

        yonetim.yatakAta(no, 7);
        yonetim.basvuruKapat(no, Durum.TABURCU, "Yanlışlıkla taburcu");
        yonetim.geriAl(no);
        denetle("Taburcuyu geri almak hastayı aynı yatağa geri koyar",
                b.getDurum() == Durum.GOZLEMDE && b.getCikisZamani() == null
                        && yonetim.getYataklar()[6].getBasvuru() == b);

        // Dosyalar, kilide dokunmayan depolarla (panonun yaptığı gibi) salt okunur okunur;
        // yazmak için açık olan "yonetim" nesnesi açık kalır.
        ArrayList<Basvuru> dosyadakiler = new BasvuruDeposu(klasor).yukle(new HastaDeposu(klasor).yukle(),
                new PersonelDeposu(klasor).yukle());
        Yatak[] dosyadakiYataklar = new YatakDeposu(klasor).yukle(AcilServisYonetimi.YATAK_SAYISI, dosyadakiler);
        boolean gozlemde = false;
        for (int i = 0; i < dosyadakiler.size(); i++) {
            if (dosyadakiler.get(i).getProtokolNo() == no) {
                gozlemde = dosyadakiler.get(i).getDurum() == Durum.GOZLEMDE;
            }
        }
        denetle("Geri alınmış hal dosyaya da yazılmıştır", gozlemde && dosyadakiYataklar[6].isDolu());
    }

    /**
     * Taburcudan sonra aynı hasta yeniden kayıt olduysa taburcunun geri alınamadığını
     * (hastanın iki açık başvurusu olmadığını) sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param b       7 numaralı yatakta gözlemdeki başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void ikinciAcikBasvuruGeriAlmaSinamasi(AcilServisYonetimi yonetim, Basvuru b)
            throws AcilServisHatasi {
        int no = b.getProtokolNo();
        yonetim.basvuruKapat(no, Durum.TABURCU, "Gözlem sonrası taburcu");
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Yeniden karın ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("elif", SIFRE);
        boolean reddedildi = false;
        try {
            yonetim.geriAl(no);
        }
        catch (GecersizVeriHatasi ex) {
            reddedildi = true;
        }
        int acikSayisi = 0;
        ArrayList<Basvuru> acik = yonetim.listele();
        for (int i = 0; i < acik.size(); i++) {
            if (acik.get(i).getHasta() == b.getHasta()) {
                acikSayisi++;
            }
        }
        denetle("Hasta yeniden kayıt olduysa taburcu geri alınamaz (tek açık başvuru kuralı)",
                reddedildi && acikSayisi == 1 && !b.acikMi() && !yonetim.getYataklar()[6].isDolu());
    }

    // ------------------------------------------------------------------ 16

    /**
     * 16. grup: personel eklemeyi, örnek veri üreticisini, günlük raporu, dosya bilgisini ve yedeği sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static void yoneticiSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "yonetici");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        personelEklemeSinamalari(yonetim);
        tcNoUreticiSinamalari();
        ornekVeriSinamalari(yonetim);
        Oran ilkDoluluk = yonetim.yatakDolulugu();
        yonetim.kapat();

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        denetle("Örnek veri kapatıp açınca hatasız geri gelir",
                ikinci.getAtlananSatirSayisi() == 0 && ikinci.getHastaListesi().size() == 20
                        && ikinci.yatakDolulugu().equals(ilkDoluluk));
        raporSinamalari(ikinci, klasor);
        yedekSinamalari(ikinci, klasor);
        ikinci.kapat();
    }

    /**
     * Yöneticinin personel eklediğini; kullanıcı adı ve sicil numarasının tek olduğunu sınar.
     *
     * @param yonetim yönetici oturumu açık sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void personelEklemeSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.personelEkle(new Hemsire(tcNo(60), "Ömer", "Çakır", "H-002", "omer", "abcd", true));
        denetle("Yönetici personel ekler", yonetim.getPersonelListesi().size() == 4);
        String alan = "";
        try {
            yonetim.personelEkle(new KayitGorevlisi(tcNo(61), "Deniz", "Kara", "K-002", "ISIL", "abcd", 2));
        }
        catch (GecersizVeriHatasi ex) {
            alan = ex.getAlanAdi();
        }
        denetle("Aynı kullanıcı adı (büyük harfle bile) ikinci kez eklenemez", alan.equals("Kullanıcı adı"));
        alan = "";
        try {
            yonetim.personelEkle(new KayitGorevlisi(tcNo(62), "Deniz", "Kara", "D-001", "deniz", "abcd", 2));
        }
        catch (GecersizVeriHatasi ex) {
            alan = ex.getAlanAdi();
        }
        denetle("Aynı sicil numarası ikinci kez eklenemez", alan.equals("Sicil no"));
        ArrayList<Personel> kopya = yonetim.getPersonelListesi();
        kopya.clear();
        denetle("Personel listesinin kopyası verilir; kopyayı silmek asıl listeyi etkilemez",
                yonetim.getPersonelListesi().size() == 4);
    }

    /** Örnek veri üreticisinin T.C. numaralarının Kisi.tcNoGecerliMi'den geçtiğini sınar. */
    private static void tcNoUreticiSinamalari() {
        OrnekVeriUretici uretici = new OrnekVeriUretici(2026);
        boolean hepsiGecerli = true;
        for (int i = 0; i < 1000; i++) {
            if (!Kisi.tcNoGecerliMi(uretici.tcNoUret())) {
                hepsiGecerli = false;
            }
        }
        denetle("Örnek veri üreticisinin 1000 T.C. numarası Kisi.tcNoGecerliMi'den geçer", hepsiGecerli);
        denetle("tcNoTamamla bilinen numarayı üretir", OrnekVeriUretici.tcNoTamamla("100000001").equals(TC_1));
        boolean sifirReddedildi = false;
        try {
            OrnekVeriUretici.tcNoTamamla("012345678");
        }
        catch (IllegalArgumentException ex) {
            sifirReddedildi = true;
        }
        denetle("tcNoTamamla 0 ile başlayan (geçersiz) numara üretmez", sifirReddedildi);
    }

    /**
     * Sisteme 20 örnek başvuru eklendiğini, farklı aşamalarda olduklarını ve yönetici
     * olmayanın ekleyemediğini sınar.
     *
     * @param yonetim yönetici doktor oturumu açık sistem (sonunda hemşire oturumu açık kalır)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void ornekVeriSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        OrnekVeriUretici uretici = new OrnekVeriUretici(2026);
        int eklenen = uretici.sistemiDoldur(yonetim, 20);
        // Her hastanın tek başvurusu var; durum başına bir kez saymak yeterli.
        int toplam = 0;
        int farkliDurum = 0;
        for (int d = Durum.TRIYAJ_BEKLIYOR; d < Durum.DURUM_SAYISI; d++) {
            int adet = yonetim.listele(d).size();
            toplam = toplam + adet;
            if (adet > 0) {
                farkliDurum++;
            }
        }
        denetle("Örnek veri: 20 başvuru eklenir", eklenen == 20 && toplam == 20
                && yonetim.getHastaListesi().size() == 20);
        denetle("Örnek veri: başvurular en az dört farklı aşamada", farkliDurum >= 4);

        yonetim.girisYap("isil", SIFRE);
        boolean yetkisiz = false;
        try {
            uretici.sistemiDoldur(yonetim, 1);
        }
        catch (YetkisizIslemHatasi ex) {
            yetkisiz = true;
        }
        denetle("Örnek veriyi yönetici olmayan ekleyemez", yetkisiz);
    }

    /**
     * Günlük rapor dosyasının yazıldığını ve dosya bilgilerinin okunduğunu sınar.
     *
     * @param ikinci yönetici oturumu açık, 4 personel ve 20 başvurusu olan sistem
     * @param klasor veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      rapor okunurken açılamazsa
     */
    private static void raporSinamalari(AcilServisYonetimi ikinci, File klasor) throws AcilServisHatasi, IOException {
        File rapor = new File(klasor, "gunluk-rapor.txt");
        // Örnek başvurular son saatlere yayıldığı için gece yarısından sonra bazıları "dün" gelmiş
        // olabilir; rapora girmesi gereken sayı (bugün gelen ya da açık) burada sayılır.
        int beklenen = ikinci.getPersonelListesi().size();
        ArrayList<Hasta> hastalar = ikinci.getHastaListesi();
        for (int i = 0; i < hastalar.size(); i++) {
            ArrayList<Basvuru> gecmis = ikinci.hastaGecmisi(hastalar.get(i));
            for (int j = 0; j < gecmis.size(); j++) {
                if (gecmis.get(j).acikMi() || bugunMu(gecmis.get(j).getGelisZamani())) {
                    beklenen++;
                }
            }
        }
        int kayitSayisi = ikinci.gunlukRaporYaz(rapor);
        int tireliSatir = 0;
        String ilkSatir;
        try (Scanner okuyucu = new Scanner(rapor, "UTF-8")) {
            ilkSatir = okuyucu.nextLine();
            while (okuyucu.hasNextLine()) {
                if (okuyucu.nextLine().startsWith("- ")) {
                    tireliSatir++;
                }
            }
        }
        denetle("Günlük rapor dosyası yazılır (4 personel + bugün gelen ya da açık başvurular)",
                ilkSatir.startsWith("ACİL SERVİS GÜNLÜK RAPORU") && kayitSayisi == beklenen && tireliSatir == beklenen
                        && beklenen >= 4 + ikinci.listele().size());

        ArrayList<String> bilgiler = ikinci.dosyaBilgileri();
        boolean bilgiTamam = bilgiler.size() == 7;
        for (int i = 0; i < bilgiler.size(); i++) {
            if (!bilgiler.get(i).contains(" bayt, son değişiklik ")) {
                bilgiTamam = false;
            }
        }
        denetle("Yedi dosyanın (altı veri dosyası ve günlük) boyutu ve değişiklik zamanı okunur", bilgiTamam);
    }

    /**
     * Yedeğin yedi dosyayı tarihli klasöre aynen kopyaladığını ve aynı saniyede alınan iki
     * yedeğin birbirinin üzerine yazmadığını sınar.
     *
     * @param ikinci yönetici oturumu açık sistem
     * @param klasor veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yedekSinamalari(AcilServisYonetimi ikinci, File klasor) throws AcilServisHatasi {
        int kopyalanan = ikinci.yedekAl();
        File yedek = ikinci.getSonYedekKlasoru();
        File asilBasvurular = new File(klasor, "basvurular.txt");
        File yedekBasvurular = new File(yedek, "basvurular.txt");
        denetle("Yedek yedi dosyayı (altı veri dosyası ve günlük) tarihli klasöre kopyalar",
                kopyalanan == 7 && yedek.isDirectory() && yedek.getName().startsWith("yedek-"));
        denetle("Yedekteki dosya aslıyla aynı boyuttadır",
                yedekBasvurular.length() == asilBasvurular.length()
                        && new File(yedek, "hastalar.txt").length() == new File(klasor, "hastalar.txt").length());

        ikinci.yedekAl();
        File ikinciYedek = ikinci.getSonYedekKlasoru();
        denetle("Art arda alınan iki yedek ayrı klasörlere yazılır",
                !ikinciYedek.equals(yedek) && ikinciYedek.isDirectory() && yedek.isDirectory());
    }

    // ------------------------------------------------------------------ 17

    /**
     * 17. grup: bekleme panosunun pencereden bağımsız kısımlarını sınar: ad gizleme, satırların
     * sırası ve içeriği, sayaçlar, yatak doluluğu; salt okunur klasör kaynağı; tanıtım kaynağı.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası (bozuk satır) yazılamazsa
     */
    private static void panoSinamalari() throws AcilServisHatasi, IOException {
        denetle("Pano: ad ve soyadın yalnızca baş harfleri görünür (Ç*** Ö***)",
                PanoVerisi.adiMaskele("Çağrı", "Öztürk").equals("Ç*** Ö***"));
        denetle("Pano: iki sözcüklü ad ve küçük harfler Türkçe kuralıyla büyütülür (İ*** A*** I***)",
                PanoVerisi.adiMaskele("ilknur ayşe", "ışık").equals("İ*** A*** I***"));
        denetle("Pano: fazla boşluk ve boş soyad sorun çıkarmaz",
                PanoVerisi.adiMaskele("  Can  ", null).equals("C***") && PanoVerisi.adiMaskele(null, null).isEmpty());

        // "Şimdi" sabit verilir; bekleme dakikaları her çalıştırmada aynı çıkar.
        Date simdi = new GregorianCalendar(2026, 11, 8, 14, 0).getTime();
        Basvuru sari = new Basvuru(9001, new Hasta(tcNo(901), "Ali", "Yıldız"), dakikaOnce(simdi, 50), "Baş ağrısı",
                Basvuru.AYAKTAN);
        sari.triyajUygula(Triyaj.SARI_1, null);
        Basvuru kirmizi = new Basvuru(9002, new Hasta(tcNo(902), "Ece", "Kara"), dakikaOnce(simdi, 5), "Göğüs ağrısı",
                Basvuru.AMBULANS);
        kirmizi.triyajUygula(Triyaj.KIRMIZI_2, null);
        Basvuru eskiSari = new Basvuru(9003, new Hasta(tcNo(903), "Şule", "Işık"), dakikaOnce(simdi, 75), "Ateş",
                Basvuru.AYAKTAN);
        eskiSari.triyajUygula(Triyaj.SARI_1, null);
        Basvuru triyajsiz = new Basvuru(9004, new Hasta(tcNo(904), "Can", "Ak"), dakikaOnce(simdi, 2), "Öksürük",
                Basvuru.AYAKTAN);
        Basvuru gozlemde = new Basvuru(9005, new Hasta(tcNo(905), "Oya", "Su"), dakikaOnce(simdi, 90), "Bulantı",
                Basvuru.AYAKTAN);
        gozlemde.triyajUygula(Triyaj.YESIL, null);
        gozlemde.muayeneyeAl(new Doktor(tcNo(906), "Elif", "Aydın", "D-906", "drsinama", SIFRE, "Acil Tıp"));
        gozlemde.gozlemeAl(2);
        Yatak[] yataklar = {new Yatak(1), new Yatak(2), new Yatak(3)};
        yataklar[1].ata(gozlemde);

        // Liste bilerek karışık sırada verilir; sıralamayı PanoVerisi yapmalı.
        ArrayList<Basvuru> basvurular = new ArrayList<Basvuru>();
        basvurular.add(triyajsiz);
        basvurular.add(sari);
        basvurular.add(gozlemde);
        basvurular.add(eskiSari);
        basvurular.add(kirmizi);
        PanoVerisi veri = new PanoVerisi(basvurular, yataklar, simdi);
        ArrayList<PanoSatiri> s = veri.getSatirlar();

        denetle("Pano: yalnızca bekleyenler listelenir (gözlemdeki hasta panoda yok)", s.size() == 4);
        denetle("Pano: sıra önce düzey, sonra geliş; triyaj bekleyen en sonda (9002, 9003, 9001, 9004)",
                s.size() == 4 && s.get(0).getProtokolNo() == 9002 && s.get(1).getProtokolNo() == 9003
                        && s.get(2).getProtokolNo() == 9001 && s.get(3).getProtokolNo() == 9004);
        denetle("Pano: sıra numarası 1'den başlar; triyaj bekleyenin sırası yoktur",
                s.get(0).getSiraNo() == 1 && s.get(2).getSiraNo() == 3 && s.get(3).getSiraNo() == PanoSatiri.SIRA_YOK);
        denetle("Pano: satırda gizli ad ve bekleme süresi doğru (Ş*** I***, 75 dk = \"1 sa 15 dk\", \"5 dk\")",
                s.get(1).getMaskeliAd().equals("Ş*** I***") && s.get(1).getBeklemeDakikasi() == 75
                        && s.get(1).beklemeMetni().equals("1 sa 15 dk") && s.get(0).beklemeMetni().equals("5 dk"));
        denetle("Pano: şeritteki kısa düzey adları (Kırmızı 2, Sarı 1, Triyaj bekliyor)",
                s.get(0).kisaTriyajAdi().equals("Kırmızı 2") && s.get(2).kisaTriyajAdi().equals("Sarı 1")
                        && s.get(3).kisaTriyajAdi().equals("Triyaj bekliyor"));
        denetle("Pano: satırın metninde tam ad ve T.C. numarası bulunmaz",
                !s.get(1).toString().contains("Işık") && !s.get(1).toString().contains(tcNo(903)));
        denetle("Pano: renk sayaçları (1 kırmızı, 2 sarı, 0 yeşil, 1 triyaj bekliyor)",
                veri.getKirmiziSayisi() == 1 && veri.getSariSayisi() == 2 && veri.getYesilSayisi() == 0
                        && veri.getTriyajBekleyenSayisi() == 1);
        denetle("Pano: yatak doluluğu 1/3, yalnızca 2 numaralı yatak dolu",
                veri.getYatakDolulugu().getPay() == 1 && veri.getYatakDolulugu().getPayda() == 3
                        && veri.yatakDoluMu(1) && !veri.yatakDoluMu(0) && veri.yatakSayisi() == 3);
        denetle("Pano: sınır dışı satır indisi ve listede olmayan protokol null verir",
                veri.satirVer(-1) == null && veri.satirVer(4) == null && veri.protokolIleBul(9005) == null
                        && veri.protokolIleBul(9001) == s.get(2));

        klasorKaynagiSinamalari();
        panoTanitimiSinamalari();
        panoTarayiciKilidiSinamalari();
    }

    /**
     * @param simdi  başlangıç anı
     * @param dakika kaç dakika öncesi
     * @return simdi'den dakika kadar önceki an
     */
    private static Date dakikaOnce(Date simdi, int dakika) {
        return new Date(simdi.getTime() - dakika * 60000L);
    }

    /**
     * Normal kipteki panonun veri kaynağının dosyalara hiç yazmadığını, dosyalar değişmedikçe
     * yeniden okumadığını ve JavaFX tarafında kaydedilen hastayı gördüğünü sınar. Veri
     * sorunlarını (klasör yok, bozuk satır, okunamayan personel dosyası) gizlemediğini de sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası (bozuk satır) yazılamazsa
     */
    private static void klasorKaynagiSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = yeniSistem("pano-klasor");
        File klasor = yonetim.getVeriKlasoru();
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(tcNo(911), "Deniz", "Kaplan", "Karın ağrısı", Basvuru.AYAKTAN);
        // Dosyalar sanki 10 saniye önce yazılmış gibi geri alınır; böylece bir sonraki kaydın
        // zamanı, saat çözünürlüğü kaba olan dosya sistemlerinde de kesin olarak farklı olur.
        // SLAYT DIŞI: File.setLastModified; dosyanın değiştirilme zamanını elle ayarlar.
        File[] dosyalar = klasor.listFiles();
        long eskiZaman = System.currentTimeMillis() - 10000;
        for (int i = 0; i < dosyalar.length; i++) {
            dosyalar[i].setLastModified(eskiZaman);
        }
        String onceki = klasorOzeti(klasor);

        KlasorKaynagi kaynak = new KlasorKaynagi(klasor);
        PanoVerisi ilk = kaynak.panoVerisiVer(new Date());
        PanoVerisi ikinci = kaynak.panoVerisiVer(new Date());
        denetle("Pano (normal kip): JavaFX tarafının kaydettiği hasta panoda görünür",
                ilk.satirSayisi() == 1 && ilk.getSatirlar().get(0).getMaskeliAd().equals("D*** K***"));
        denetle("Pano (normal kip): okurken hiçbir dosya oluşmaz ya da değişmez (ad, boyut, zaman aynı)",
                klasorOzeti(klasor).equals(onceki));
        denetle("Pano (normal kip): dosyalar değişmediyse yeniden okunmaz", kaynak.getOkumaSayisi() == 1
                && ikinci.satirSayisi() == 1);

        yonetim.hastaKaydet(tcNo(912), "Mert", "Uçar", "Baş dönmesi", Basvuru.AYAKTAN);
        PanoVerisi ucuncu = kaynak.panoVerisiVer(new Date());
        denetle("Pano (normal kip): dosya değişince yeniden okunur, yeni hasta görünür",
                kaynak.getOkumaSayisi() == 2 && ucuncu.satirSayisi() == 2);

        KlasorKaynagi bosKaynak = new KlasorKaynagi(new File(testKlasoru, "pano-olmayan-klasor"));
        boolean klasorYokHatasi = false;
        try {
            bosKaynak.panoVerisiVer(new Date());
        }
        catch (VeriDosyasiHatasi ex) {
            klasorYokHatasi = ex.getMessage().contains("veri klasörü bulunamadı");
        }
        denetle("Pano (normal kip): klasör yoksa \"boş liste\" demez, VeriDosyasiHatasi atar; klasörü oluşturmaz",
                klasorYokHatasi && !new File(testKlasoru, "pano-olmayan-klasor").exists());

        // Bozuk satır: başvuru dosyasına okunamayan bir satır eklenir; pano sayısını bildirmeli.
        String[] bozukSatir = {"bu satır bozuk"};
        satirlarEkle(new File(klasor, "basvurular.txt"), bozukSatir);
        PanoVerisi bozuklu = new KlasorKaynagi(klasor).panoVerisiVer(new Date());
        denetle("Pano (normal kip): atlanan bozuk satır sayısı PanoVerisi'nde bildirilir (1)",
                bozuklu.getAtlananSatirSayisi() == 1 && bozuklu.satirSayisi() == 2);

        // Personel dosyası okunamazsa doktora bağlı başvurular da atlanırdı; pano bunu gizlememeli.
        String[] copSatir = {"tamamen bozuk"};
        dosyayaYaz(new File(klasor, "personel.txt"), copSatir);
        boolean personelHatasi = false;
        try {
            new KlasorKaynagi(klasor).panoVerisiVer(new Date());
        }
        catch (VeriDosyasiHatasi ex) {
            personelHatasi = ex.getMessage().contains("personel");
        }
        denetle("Pano (normal kip): personel dosyasından kimse okunamazsa VeriDosyasiHatasi atar", personelHatasi);
    }

    /**
     * Klasördeki her dosyanın adını, boyutunu ve son değiştirilme zamanını tek metinde toplar.
     *
     * @param klasor özetlenecek klasör
     * @return "ad:boyut:zaman;" parçalarından oluşan metin
     */
    private static String klasorOzeti(File klasor) {
        File[] dosyalar = klasor.listFiles();
        String ozet = "";
        for (int i = 0; i < dosyalar.length; i++) {
            ozet = ozet + dosyalar[i].getName() + ":" + dosyalar[i].length() + ":" + dosyalar[i].lastModified() + ";";
        }
        return ozet;
    }

    /**
     * Tanıtım kaynağını sınar: boş açılmaz, ziyaretçinin yazdığı adla hasta ekler, hatalı adı
     * alan adıyla reddeder, sıradakini çağırır, sıfırlanır, asıl veri klasörünü kullanmaz.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void panoTanitimiSinamalari() throws AcilServisHatasi {
        PanoTanitimi tanitim = new PanoTanitimi(new File(testKlasoru, "pano-tanitim"), 2026);
        tanitim.baslat();
        denetle("Tanıtım: ilk açılışta örnek hastalarla dolu açılır",
                tanitim.panoVerisiVer(new Date()).satirSayisi() > 0);

        Basvuru eklenen = tanitim.hastaEkle("  Ayşe Nur Yılmaz ");
        PanoSatiri satir = tanitim.panoVerisiVer(new Date()).protokolIleBul(eklenen.getProtokolNo());
        denetle("Tanıtım: yazılan ad son boşluktan ad ve soyada ayrılır, geçerli T.C. no üretilir",
                eklenen.getHasta().getAd().equals("Ayşe Nur") && eklenen.getHasta().getSoyad().equals("Yılmaz")
                        && Kisi.tcNoGecerliMi(eklenen.getHasta().getTcNo()));
        denetle("Tanıtım: eklenen hastanın triyajı yapılır, panoda gizli adıyla görünür",
                eklenen.getDurum() == Durum.MUAYENE_BEKLIYOR && satir != null
                        && satir.getMaskeliAd().equals("A*** N*** Y***"));

        String alan = "";
        try {
            tanitim.hastaEkle("Ayşe");
        }
        catch (GecersizVeriHatasi ex) {
            alan = ex.getAlanAdi();
        }
        denetle("Tanıtım: tek sözcüklü ad reddedilir, hata alanın adını söyler (Ad soyad)", alan.equals("Ad soyad"));

        Basvuru cagrilan = tanitim.siradakiniCagir();
        denetle("Tanıtım: sıradaki çağrılır, muayeneye alınır ve panodan düşer",
                cagrilan.getDurum() == Durum.MUAYENEDE
                        && tanitim.panoVerisiVer(new Date()).protokolIleBul(cagrilan.getProtokolNo()) == null);

        tanitim.sifirla();
        PanoVerisi sifirlanmis = tanitim.panoVerisiVer(new Date());
        denetle("Tanıtım: sıfırlanınca eklenen hasta silinir, örnek hastalar yeniden gelir",
                sifirlanmis.protokolIleBul(eklenen.getProtokolNo()) == null && sifirlanmis.satirSayisi() > 0);
        tanitim.kapat();
        denetle("Tanıtım: kapatılınca veri kilidi kalkar",
                !new File(tanitim.getVeriKlasoru(), VeriKilidi.DOSYA_ADI).exists());

        boolean reddedildi = false;
        try {
            new PanoTanitimi(new File(AcilServisYonetimi.VARSAYILAN_KLASOR)).baslat();
        }
        catch (GecersizVeriHatasi ex) {
            reddedildi = true;
        }
        denetle("Tanıtım: uygulamanın asıl \"veri\" klasörü tanıtımda kullanılamaz", reddedildi);
    }

    /**
     * Tarayıcıdaki tanıtımın sayfa yenilenince kalan veri kilidi. Sayfa kapanınca Java birden
     * biter ve kapat() çağrılmaz; bu, birinci nesne kapatılmadan bırakılarak taklit edilir.
     * Masaüstü kipinde kural aynı kalmalı (açılış reddedilir), tarayıcı kipinde kilit önceki
     * sayfanınki sayılıp kaldırılmalı, veriler korunmalı ve eski "sayfa" artık kaydedememeli.
     *
     * @throws AcilServisHatasi tarayıcı kipindeki açılış ya da sonraki işlemler reddedilirse
     */
    private static void panoTarayiciKilidiSinamalari() throws AcilServisHatasi {
        File klasor = new File(testKlasoru, "pano-tarayici");
        PanoTanitimi ilkSayfa = new PanoTanitimi(klasor, 7);
        ilkSayfa.setOncekiKilidiKaldir(true);
        ilkSayfa.baslat();
        Basvuru eklenen = ilkSayfa.hastaEkle("Deniz Kaya");
        int satirSayisi = ilkSayfa.panoVerisiVer(new Date()).satirSayisi();
        // ilkSayfa.kapat() bilerek çağrılmaz: tarayıcıda sayfa yenilenince windowClosing gelmez.

        boolean masaustuReddetti = false;
        try {
            new PanoTanitimi(klasor, 8).baslat();
        }
        catch (VeriKilitliHatasi ex) {
            masaustuReddetti = !ex.isEski();
        }
        denetle("Tarayıcı kilidi: tarayıcı kipi olmadan kalan taze kilit açılışı yine reddeder (masaüstü kuralı)",
                masaustuReddetti);

        PanoTanitimi yeniSayfa = new PanoTanitimi(klasor, 9);
        yeniSayfa.setOncekiKilidiKaldir(true);
        yeniSayfa.baslat();
        PanoVerisi veri = yeniSayfa.panoVerisiVer(new Date());
        denetle("Tarayıcı kilidi: yenilenen sayfa açılır, eklenen hasta ve liste korunur",
                veri.satirSayisi() == satirSayisi && veri.protokolIleBul(eklenen.getProtokolNo()) != null);

        boolean eskiSayfaReddedildi = false;
        try {
            ilkSayfa.ornekHastaEkle();
        }
        catch (VeriKilitliHatasi ex) {
            eskiSayfaReddedildi = true;
        }
        denetle("Tarayıcı kilidi: hâlâ açık eski sayfa kaydedemez, yeni sayfanın verisi bozulmaz",
                eskiSayfaReddedildi && yeniSayfa.panoVerisiVer(new Date()).satirSayisi() == satirSayisi);

        yeniSayfa.kapat();
        denetle("Tarayıcı kilidi: yeni sayfa kapatılınca kilit kalkar",
                !new File(klasor, VeriKilidi.DOSYA_ADI).exists());
    }

    // ------------------------------------------------------------------ 18

    /**
     * 18. grup: konsol menüsünü betikle verilen girdiyle sürer: kayıttan taburcuya tam bir
     * başvuru, sayı yerine harf yazılan iki soru, üç hatalı giriş ve biten girdi.
     *
     * @throws AcilServisHatasi sonuç denetlenirken bir işlem reddedilirse
     * @throws IOException      çıktı dosyası yazılamaz ya da okunamazsa
     */
    private static void konsolSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "konsol");
        String tc = tcNo(950);
        // 1. çalıştırma: kayıt görevlisi hastayı kaydeder. Geliş şekline "iki", menüye "abc"
        // yazılır; ikisinde de soru yeniden sorulmalı.
        String betik1 = "gokhan\n1234\n2\n" + tc + "\nDeniz\nKaplan\nKarın ağrısı\niki\n1\nabc\n4\n0\n";
        String cikti1 = konsoluCalistir(klasor, betik1, "konsol-1.txt");

        AcilServisYonetimi kontrol = new AcilServisYonetimi(klasor);
        kontrol.veriyiYukle();
        kontrol.girisYap("elif", SIFRE);
        ArrayList<Basvuru> acik = kontrol.listele();
        denetle("Konsol: betikle hasta kaydı yapılır, başvuru dosyaya \"triyaj bekliyor\" olarak yazılır",
                acik.size() == 1 && acik.get(0).getHasta().getTcNo().equals(tc)
                        && acik.get(0).getDurum() == Durum.TRIYAJ_BEKLIYOR);
        denetle("Konsol: sayı yerine harf yazılınca InputMismatchException yakalanır, soru yeniden sorulur (2 kez)",
                kacKez(cikti1, "geçerli bir tam sayı değil") == 2 && cikti1.contains("\"iki\" geçerli bir tam sayı değil"));
        if (acik.size() != 1) {
            kontrol.kapat();
            return;
        }
        int no = acik.get(0).getProtokolNo();
        denetle("Konsol: bekleme listesi yeni hastayı gösterir", cikti1.contains("1. Protokol " + no + " | Deniz Kaplan"));
        // Denetim nesnesi kapanır; konsol klasörü yeniden yazmak için açabilsin.
        kontrol.kapat();

        // 2. çalıştırma: hemşire triyaj yapar (Sarı 1), doktor çağırır ve taburcu eder.
        String betik2 = "isil\n1234\n3\n" + no + "\n3\n1\nelif\n1234\n5\n6\n" + no
                + "\n1\nKas ağrısı; istirahat önerildi\n0\n";
        String cikti2 = konsoluCalistir(klasor, betik2, "konsol-2.txt");
        AcilServisYonetimi kontrol2 = new AcilServisYonetimi(klasor);
        kontrol2.veriyiYukle();
        kontrol2.girisYap("elif", SIFRE);
        Basvuru kapanan = kontrol2.basvuruBul(no);
        denetle("Konsol: triyaj, çağırma ve taburcudan sonra başvuru kapanır (Sarı 1, Taburcu)",
                kapanan.getDurum() == Durum.TABURCU && kapanan.getTriyajKodu() == Triyaj.SARI_1
                        && kapanan.getTaniNotu().contains("istirahat"));
        kontrol2.kapat();
        denetle("Konsol: her adım sonucunu ekrana yazar",
                cikti2.contains("Triyaj kaydedildi") && cikti2.contains("Muayeneye alındı")
                        && cikti2.contains("Başvuru kapatıldı"));

        String cikti3 = konsoluCalistir(klasor, "a\nb\nc\nd\ne\nf\n", "konsol-3.txt");
        denetle("Konsol: üç hatalı girişten sonra program kapanır",
                cikti3.contains(KonsolMenu.EN_FAZLA_DENEME + " kez hatalı giriş") && !cikti3.contains("Seçiminiz"));

        String cikti4 = konsoluCalistir(klasor, "elif\n1234\n4\n", "konsol-4.txt");
        denetle("Konsol: girdi bitince program sonsuz döngüye girmeden kapanır", cikti4.contains("Girdi sona erdi"));

        // Menüde "2 <T.C.>" yazılırsa T.C. numarası sorulmadan alınmamalı; int sınırını aşan
        // sayı da "sayı değil" yerine "geçerli bir tam sayı değil" diye bildirilmeli.
        String cikti5 = konsoluCalistir(klasor, "gokhan\n1234\n2 " + tcNo(951) + "\n99999999999\n0\n", "konsol-5.txt");
        denetle("Konsol: sayıdan sonra fazladan yazı olan satır reddedilir, soru yeniden sorulur",
                cikti5.contains("fazladan yazı var") && !cikti5.contains("T.C. kimlik no:"));
        denetle("Konsol: int sınırını aşan sayı \"geçerli bir tam sayı değil\" diye bildirilir",
                cikti5.contains("\"99999999999\" geçerli bir tam sayı değil"));
        denetle("Konsol: menü kapanırken (0, girdi sonu ya da hatalı giriş) veri kilidini bırakır",
                !new File(klasor, VeriKilidi.DOSYA_ADI).exists());
    }

    /**
     * 18. grubun devamı: menünün 7-12. seçenekleri betikle sürülür. Hemşire yeniden triyaj yapar
     * ve bir hastanın muayene olmadan ayrıldığını girer, süre hedefi listesini ve nöbet devir
     * raporunu ister; kayıt görevlisi bir başvuruyu hatalı kayıt olarak kapatır ve şifresini değiştirir.
     *
     * @throws AcilServisHatasi hazırlık ya da denetim işlemi reddedilirse
     * @throws IOException      çıktı dosyası yazılamaz ya da okunamazsa
     */
    private static void konsolEkMenuSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "konsol-ek");
        AcilServisYonetimi hazirlik = new AcilServisYonetimi(klasor);
        hazirlik.veriyiYukle();
        hazirlik.girisYap("gokhan", SIFRE);
        int noA = hazirlik.hastaKaydet(tcNo(960), "Deniz", "Aksoy", "Bel ağrısı", Basvuru.AYAKTAN).getProtokolNo();
        int noB = hazirlik.hastaKaydet(tcNo(961), "Mert", "Ünal", "Öksürük", Basvuru.AYAKTAN).getProtokolNo();
        hazirlik.girisYap("isil", SIFRE);
        hazirlik.triyajYap(noA, Triyaj.SARI_2, null);
        hazirlik.kapat();

        String betik = "isil\n1234\n7\n" + noA + "\n3\nAğrısı arttı, yeniden bakıldı\n8\n" + noB + "\n-\n10\n11\n13\n"
                + "1\ngokhan\n1234\n9\n" + noA + "\nYanlış hastaya açıldı, düzeltildi\n12\n1234\nyeni5678\nyeni5678\n0\n";
        String cikti = konsoluCalistir(klasor, betik, "konsol-ek.txt");
        denetle("Konsol: yeniden triyaj, ayrıldı, hatalı kayıt ve şifre değiştirme adımları sonucunu yazar",
                cikti.contains("Yeniden triyaj kaydedildi: protokol " + noA) && cikti.contains("muayene olmadan ayrıldı")
                        && cikti.contains("hatalı kayıt olarak kapatıldı") && cikti.contains("Şifre değiştirildi"));
        denetle("Konsol: süre hedefi listesi boşken bunu söyler; menüde olmayan 13 için 0-12 aralığı yazılır",
                cikti.contains("Süre hedefi aşılmış bekleyen yok") && cikti.contains("0 ile " + KonsolMenu.SON_SECENEK + " arasında"));
        int yol = cikti.indexOf("Rapor yazıldı: ");
        boolean raporVar = yol >= 0 && new File(cikti.substring(yol + 15, cikti.indexOf("\n", yol)).trim()).isFile();
        denetle("Konsol: nöbet devir raporu düz metin olarak yazılır ve dosyanın tam yolu gösterilir", raporVar);

        AcilServisYonetimi kontrol = new AcilServisYonetimi(klasor);
        kontrol.veriyiYukle();
        kontrol.girisYap("gokhan", "yeni5678");
        Basvuru a = kontrol.basvuruBul(noA);
        Basvuru b = kontrol.basvuruBul(noB);
        denetle("Konsol: dosyada A hatalı kayıt (önce Sarı 1'e yeniden triyaj), B muayene olmadan ayrıldı; yeni şifre geçerli",
                a.getDurum() == Durum.HATALI_KAYIT && a.getTriyajKodu() == Triyaj.SARI_1 && b.getDurum() == Durum.AYRILDI);
        kontrol.kapat();
    }

    /**
     * 18. grubun devamı: kayıt hatasında (VeriDosyasiHatasi) konsol, arayüzdeki ekranlar gibi
     * "Kaydedilemedi, işlem yapılmadı" yazar ve başvuru açık kalır. Yazma, ".yeni" dosyalarının
     * yerine aynı adlı, içi dolu bir klasör konarak bozulur (dosya yazmak için açılamaz; yüklemedeki
     * kurtarma da dolu klasörü silemez).
     *
     * @throws AcilServisHatasi hazırlık ya da denetim işlemi reddedilirse
     * @throws IOException      çıktı dosyası yazılamaz ya da okunamazsa
     */
    private static void konsolKayitHatasiSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "konsol-yazma");
        AcilServisYonetimi hazirlik = new AcilServisYonetimi(klasor);
        hazirlik.veriyiYukle();
        hazirlik.girisYap("gokhan", SIFRE);
        int no = hazirlik.hastaKaydet(tcNo(962), "Selin", "Uçar", "Baş dönmesi", Basvuru.AYAKTAN).getProtokolNo();
        hazirlik.kapat();
        String[] dosyalar = klasor.list();
        for (int i = 0; i < dosyalar.length; i++) {
            if (dosyalar[i].endsWith(".txt")) {
                File engel = new File(klasor, dosyalar[i] + ".yeni");
                engel.mkdir();
                new File(engel, "engel").createNewFile();
            }
        }
        String cikti = konsoluCalistir(klasor, "gokhan\n1234\n9\n" + no + "\nYanlış hastaya açıldı, düzeltildi\n0\n",
                "konsol-yazma.txt");
        for (int i = 0; i < dosyalar.length; i++) {
            File engel = new File(klasor, dosyalar[i] + ".yeni");
            new File(engel, "engel").delete();
            engel.delete();
        }
        AcilServisYonetimi kontrol = new AcilServisYonetimi(klasor);
        kontrol.veriyiYukle();
        kontrol.girisYap("gokhan", SIFRE);
        denetle("Konsol: kayıt hatasında \"Kaydedilemedi, işlem yapılmadı\" yazar; başvuru açık kalır",
                cikti.contains("Kaydedilemedi, işlem yapılmadı (") && !cikti.contains("hatalı kayıt olarak kapatıldı")
                        && kontrol.basvuruBul(no).acikMi());
        kontrol.kapat();
    }

    /**
     * 18. grubun devamı: veri klasörü başka bir programda açıkken konsol, kilidin sahibini, zamanını
     * ve dosyasını yazar; taze kilitte kapanır, eski kilidi ancak "e" yazılınca devralır.
     *
     * @throws AcilServisHatasi hazırlık işlemi reddedilirse
     * @throws IOException      kilit ya da çıktı dosyası yazılamazsa
     */
    private static void konsolKilitSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "konsol-kilit");
        AcilServisYonetimi tutan = new AcilServisYonetimi(klasor);
        tutan.veriyiYukle();
        String cikti1 = konsoluCalistir(klasor, "elif\n1234\n0\n", "konsol-kilit-1.txt");
        tutan.kapat();
        File kilit = new File(klasor, VeriKilidi.DOSYA_ADI);
        denetle("Konsol: taze kilitte sahibi ve kilit dosyasının yolu yazılır, menü açılmaz",
                cikti1.contains("başka bir programda açık") && cikti1.contains("Kilit dosyası: " + kilit.getAbsolutePath())
                        && cikti1.contains("Öbür programı kapatıp") && !cikti1.contains("Seçiminiz"));

        long dokuzSaatOnce = new Date().getTime() - 9 * 3600000L;
        try (PrintWriter yazici = new PrintWriter(kilit, "UTF-8")) {
            yazici.println("424242;ayse.nobet;" + dokuzSaatOnce);
        }
        String cikti2 = konsoluCalistir(klasor, "h\n", "konsol-kilit-2.txt");
        denetle("Konsol: eski kilitte devralma sorulur; \"h\" ile kilide dokunulmadan kapanır",
                cikti2.contains("Kilidi tutan : ayse.nobet") && cikti2.contains("Kilit devralınmadı") && kilit.exists());
        String cikti3 = konsoluCalistir(klasor, "e\nelif\n1234\n0\n", "konsol-kilit-3.txt");
        denetle("Konsol: \"e\" ile eski kilit devralınır, menü açılır, çıkışta kilit bırakılır",
                cikti3.contains("Eski kilit devralındı") && cikti3.contains("Hoş geldiniz") && !kilit.exists());
    }

    /**
     * Konsol menüsünü, girdisi betikten gelecek ve çıktısı dosyaya gidecek biçimde çalıştırır.
     *
     * @param klasor   menünün veri klasörü
     * @param betik    kullanıcının yazacağı satırlar ("\n" ile ayrılmış)
     * @param dosyaAdi çıktının yazılacağı dosyanın adı (geçici klasörde)
     * @return menünün ekrana yazdığı her şey
     * @throws IOException çıktı dosyası açılamaz ya da okunamazsa
     */
    static String konsoluCalistir(File klasor, String betik, String dosyaAdi) throws IOException {
        File ciktiDosyasi = new File(testKlasoru, dosyaAdi);
        // Scanner(String): metni, klavyeden yazılmış gibi okur.
        // SLAYT DIŞI: PrintStream(File, kodlama); System.out ile aynı türdür, çıktıyı dosyaya yazar.
        try (PrintStream yazici = new PrintStream(ciktiDosyasi, "UTF-8")) {
            new KonsolMenu(new Scanner(betik), yazici, klasor).calistir();
        }
        String icerik = "";
        try (Scanner okuyucu = new Scanner(ciktiDosyasi, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                icerik = icerik + okuyucu.nextLine() + "\n";
            }
        }
        return icerik;
    }

    /**
     * @param metin  içinde aranacak metin
     * @param aranan aranan parça
     * @return parçanın metinde kaç kez geçtiği
     */
    static int kacKez(String metin, String aranan) {
        int adet = 0;
        int yer = metin.indexOf(aranan);
        while (yer >= 0) {
            adet++;
            yer = metin.indexOf(aranan, yer + aranan.length());
        }
        return adet;
    }

    // ------------------------------------------------------------------ 19

    /**
     * 19. grup: site duyurusunu internete çıkmadan sınar: geçici dosyanın file: adresi,
     * olmayan dosya, ulaşılamayan adres (kapalı yerel bağlantı noktası) ve protokolsüz adres.
     *
     * @throws IOException sınama dosyası yazılamazsa
     */
    private static void siteDuyurusuSinamalari() throws IOException {
        File dosya = new File(testKlasoru, "duyuru.txt");
        dosyayaYaz(dosya, new String[] {"Tanıtım sayfası yayında.", "Sunum: 22 Aralık 2026"});
        // SLAYT DIŞI: File.toURI().toURL(); dosyanın yolunu "file:/..." biçiminde adrese çevirir.
        SiteDuyurusu duyuru = new SiteDuyurusu(dosya.toURI().toURL().toString());
        ArrayList<String> satirlar = duyuru.oku();
        denetle("Duyuru: file: adresindeki dosya URL ve Scanner ile satır satır okunur (Türkçe harfler bozulmaz)",
                duyuru.isAlindi() && satirlar.size() == 2 && satirlar.get(0).equals("Tanıtım sayfası yayında."));

        SiteDuyurusu dosyaYok = new SiteDuyurusu(new File(testKlasoru, "olmayan.txt").toURI().toURL().toString());
        ArrayList<String> sonuc = dosyaYok.oku();
        denetle("Duyuru: dosya yoksa \"Duyuru alınamadı (sitede duyuru dosyası yok)\" döner",
                !dosyaYok.isAlindi() && sonuc.size() == 1 && sonuc.get(0).contains("dosyası yok"));

        // 1 numaralı bağlantı noktasında dinleyen bir sunucu olmaz; bağlantı hemen reddedilir.
        SiteDuyurusu ulasilamaz = new SiteDuyurusu("http://127.0.0.1:1/duyuru.txt");
        sonuc = ulasilamaz.oku();
        denetle("Duyuru: siteye ulaşılamazsa program durmaz, \"Duyuru alınamadı\" ile başlayan tek satır döner",
                !ulasilamaz.isAlindi() && sonuc.size() == 1 && sonuc.get(0).startsWith(SiteDuyurusu.ALINAMADI));

        // Slayttaki örnek adres gibi protokolsüz yazılmış adres.
        SiteDuyurusu protokolsuz = new SiteDuyurusu("bek4a.github.io/duyuru.txt");
        sonuc = protokolsuz.oku();
        denetle("Duyuru: \"https://\" olmayan adres \"adres hatalı\" sonucunu verir",
                !protokolsuz.isAlindi() && sonuc.get(0).contains("adres hatalı"));
        denetle("Duyuru: varsayılan adres projenin sitesindeki duyuru.txt",
                new SiteDuyurusu().getAdres().equals("https://bek4a.github.io/acil-servis-yonetim-sistemi/duyuru.txt"));
    }

    // ------------------------------------------------------------------ 20

    /**
     * 20. grup: site tarayıcıyı birbirine bağlı geçici HTML dosyalarıyla sınar: döngü
     * (index -> a -> index), kırık bağlantı (eksik.html), site dışı bağlantılar, sayfa sınırı.
     *
     * @throws IOException sınama dosyaları yazılamazsa
     */
    private static void siteTarayiciSinamalari() throws IOException {
        File site = new File(testKlasoru, "site");
        site.mkdirs();
        dosyayaYaz(new File(testKlasoru, "disarida.html"), new String[] {"<a href=\"site/index.html\">geri</a>"});
        dosyayaYaz(new File(site, "index.html"), new String[] {
                "<html><body>",
                "<a href=\"a.html\">A</a> <a href=\"b.html#ust\">B</a>",
                "<a href=\"https://www.saglik.gov.tr/\">Bakanlık</a> <a href=\"../disarida.html\">Dışarı</a>",
                "<a href=\"#ust\">Başa dön</a> <a href=\"mailto:acil@example.com\">E-posta</a>",
                "</body></html>"});
        dosyayaYaz(new File(site, "a.html"), new String[] {
                "<a href=\"b.html\">B</a>", "<a href=\"eksik.html\">kırık</a>", "<a href=\"index.html\">ana sayfa</a>"});
        dosyayaYaz(new File(site, "b.html"), new String[] {"<a href=\"index.html\">ana</a><a href=\"a.html\">A</a>"});

        String baslangic = new File(site, "index.html").toURI().toURL().toString();
        String kapsam = baslangic.substring(0, baslangic.lastIndexOf('/') + 1);
        SiteTarayici tarayici = new SiteTarayici(baslangic, 10);
        tarayici.tara();
        ArrayList<TaranmisSayfa> sayfalar = tarayici.getSayfalar();

        int indexSayisi = 0;
        boolean disariCikildi = false;
        for (int i = 0; i < sayfalar.size(); i++) {
            if (sayfalar.get(i).getAdres().equals(baslangic)) {
                indexSayisi++;
            }
            if (!tarayici.kapsamdaMi(sayfalar.get(i).getAdres())) {
                disariCikildi = true;
            }
        }
        denetle("Tarayıcı: döngüye rağmen her sayfa bir kez gezilir (index, a, b, eksik = 4)",
                sayfalar.size() == 4 && indexSayisi == 1);
        denetle("Tarayıcı: kırık bağlantı \"açılamadı\" olarak raporlanır (yalnızca eksik.html)",
                tarayici.acilamayanAdresler().size() == 1 && tarayici.acilamayanAdresler().get(0).equals(kapsam + "eksik.html"));
        ArrayList<String> anaSayfaBaglantilari = sayfalar.get(0).getBaglantilar();
        denetle("Tarayıcı: göreli bağlantı tam adrese çevrilir, #işaret atılır, mailto ve sayfa içi bağlantı atlanır",
                anaSayfaBaglantilari.size() == 4 && anaSayfaBaglantilari.get(0).equals(kapsam + "a.html")
                        && anaSayfaBaglantilari.get(1).equals(kapsam + "b.html"));
        denetle("Tarayıcı: site dışı bağlantılar rapora yazılır ama gezilmez", !disariCikildi
                && anaSayfaBaglantilari.contains("https://www.saglik.gov.tr/"));

        SiteTarayici sinirli = new SiteTarayici(baslangic, 2);
        sinirli.tara();
        denetle("Tarayıcı: en fazla sayfa sınırına uyulur (2)", sinirli.getSayfalar().size() == 2);

        ArrayList<String> rapor = tarayici.rapor();
        denetle("Tarayıcı: raporun son satırı özettir", rapor.get(rapor.size() - 1).startsWith("Gezilen sayfa: 4, açılamayan: 1"));

        // Tarayıcıda görünen biçim "file:///..." (üç eğik çizgi); toURI().toURL() "file:/..." verir.
        String ucCizgili = "file://" + baslangic.substring("file:".length());
        SiteTarayici ucCizgiliTarayici = new SiteTarayici(ucCizgili, 10);
        ucCizgiliTarayici.tara();
        denetle("Tarayıcı: \"file:///\" ile başlayan adres de aynı siteyi gezer (4 sayfa)",
                ucCizgili.startsWith("file:///") && ucCizgiliTarayici.getSayfalar().size() == 4);
    }

    // ------------------------------------------------------------------ 21

    /**
     * 21. grup: arayüzün biçimlendirme sınıfı Bicim'i sınar. Ekranlar ondalığı virgülle
     * yazmalı, hasta kartı metinleri (alerji, yaş, kimlik) tek yerden gelmeli.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void bicimSinamalari() throws GecersizVeriHatasi {
        VitalBulgu vital = new VitalBulgu(37.4, 108, 120, 80, 18, 97);
        denetle("Bicim: vital metninde ateş virgülle yazılır (37,4)",
                Bicim.vitalMetni(vital).startsWith("Ateş 37,4 °C") && !Bicim.vitalMetni(vital).contains("37.4"));
        denetle("Bicim: ölçüm yoksa (null) vital metni bunu söyler",
                Bicim.vitalMetni(null).equals("Ölçüm yok (gözlemle triyaj)"));
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        denetle("Bicim: doğum tarihi bilinmeyen hastanın yaş-kan metni; alerjisi sorulmamış hasta \"yok\" görünmez",
                Bicim.yasKanMetni(hasta).startsWith("yaşı bilinmiyor, ")
                        && Bicim.alerjiOzeti(hasta).startsWith("Alerji durumu sorulmadı") && !Bicim.alerjiBandiGerekirMi(hasta));
        hasta.setAlerji(Hasta.ALERJI_YOK, "");
        denetle("Bicim: soruldu ve alerjisi yoksa \"Bilinen alerji yok\" yazılır",
                Bicim.alerjiOzeti(hasta).equals("Bilinen alerji yok"));
        hasta.setAlerjiNotu("Penisilin");
        denetle("Bicim: alerjisi olan hastada tek metin \"ALERJİ: ...\" ve uyarı bandı gerekir",
                Bicim.alerjiOzeti(hasta).equals("ALERJİ: Penisilin") && Bicim.alerjiBandiGerekirMi(hasta));
        hasta.setAlerji(Hasta.ALERJI_YOK, "");
        denetle("Bicim: bilinen alerjisi yoksa uyarı bandı gerekmez", !Bicim.alerjiBandiGerekirMi(hasta));
        // Satır içi stil labdaki yolu göstermek için yalnızca bir kez kullanılır; öbürleri stil.css'tedir.
        String giris = kaynakIcerigi("giris.fxml");
        denetle("FXML: giris.fxml'de tek satır içi stil (açıklamanın satır aralığı); kayit.fxml'de hiç yok",
                giris.split("style=\"", -1).length == 2 && giris.contains("style=\"-fx-line-spacing: 4;\"")
                        && !kaynakIcerigi("kayit.fxml").contains("style=\""));
        kimlikVeSureBicimiSinamalari(hasta);
    }

    /**
     * Arayüz paketindeki bir kaynak dosyayı (FXML) metin olarak okur.
     * SLAYT DIŞI: Class.getResourceAsStream; kaynak dosya JAR'ın içinde de olabilir, File ile açılamaz.
     *
     * @param ad dosya adı, ör. "giris.fxml"
     * @return dosyanın içeriği; bulunamazsa boş metin
     */
    private static String kaynakIcerigi(String ad) {
        InputStream akis = Bicim.class.getResourceAsStream(ad);
        if (akis == null) {
            return "";
        }
        String icerik = "";
        // try-with-resources: Scanner (ve altındaki akış) iş bitince kapanır (Slide03 s.48-50).
        try (Scanner okuyucu = new Scanner(akis, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                icerik = icerik + okuyucu.nextLine() + "\n";
            }
        }
        return icerik;
    }

    /**
     * 21. grubun devamı: AcilServisYonetimi.kimlikBaglamaDenetle (arayüz için eklendi). Kimlik
     * bağlama penceresi geri alınamaz onayı yalnızca çekirdeğin kabul edeceği durumda sorar; denetim
     * kimlikBagla'nın reddettiği her durumu aynı alan adıyla reddetmeli ve hiçbir şeyi değiştirmemeli.
     *
     * @throws AcilServisHatasi hazırlık işlemi reddedilirse
     */
    private static void kimlikBaglamaDenetimiSinamalari() throws AcilServisHatasi {
        File klasor = new File(testKlasoru, "kimlik-denetimi");
        AcilServisYonetimi y = new AcilServisYonetimi(klasor);
        y.veriyiYukle();
        y.girisYap("gokhan", SIFRE);
        Basvuru acik = y.hastaKaydet(tcNo(970), "Can", "Demir", "Baş ağrısı", Basvuru.AYAKTAN);
        Basvuru kb = y.kimligiBilinmeyenKaydet(45, "Erkek", "Gri mont", "Bilinç bulanıklığı", Basvuru.AMBULANS);
        int hastaSayisi = y.getHastaListesi().size();
        String adAlani = "";
        try {
            y.kimlikBaglamaDenetle(kb.getProtokolNo(), tcNo(970), "Ayşe", "Başka");
        }
        catch (GecersizVeriHatasi ex) {
            adAlani = ex.getAlanAdi();
        }
        String acikAlani = "";
        try {
            y.kimlikBaglamaDenetle(kb.getProtokolNo(), tcNo(970), "can", "DEMİR");
        }
        catch (GecersizVeriHatasi ex) {
            acikAlani = ex.getAlanAdi() + ": " + ex.getMessage();
        }
        denetle("Kimlik denetimi: başka ad-soyad \"Ad soyad\", açık başvurusu olan hasta \"T.C. kimlik no\" ile reddedilir",
                adAlani.equals("Ad soyad") && acikAlani.startsWith("T.C. kimlik no: ") && acikAlani.contains("kapanmamış"));
        Hasta bulunan = y.kimlikBaglamaDenetle(kb.getProtokolNo(), tcNo(971), "Yeni", "Kişi");
        y.hataliKayitKapat(acik.getProtokolNo(), "Yanlış hastaya açıldı, düzeltildi");
        Hasta kayitli = y.kimlikBaglamaDenetle(kb.getProtokolNo(), tcNo(970), "Can", "Demir");
        denetle("Kimlik denetimi: yeni numarada null, kayıtlı hastada o hasta; hiçbir şey değişmez",
                bulunan == null && kayitli != null && kayitli.getTcNo().equals(tcNo(970))
                        && !kb.getHasta().kimligiBiliniyorMu() && y.getHastaListesi().size() == hastaSayisi);
        y.kapat();
    }

    /**
     * 21. grubun devamı: ekranların ortak kullandığı kimlik, süre, boyut ve hata metinleri.
     * Kimliği bilinmeyen hasta hiçbir ekranda "T.C. null" olarak görünmemeli; bilinmeyen süre
     * "bilinmiyor" yazmalı.
     *
     * @param hasta kimliği bilinen bir hasta (T.C. no TC_1, adı Çağrı Öztürk)
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void kimlikVeSureBicimiSinamalari(Hasta hasta) throws GecersizVeriHatasi {
        KimligiBilinmeyenHasta kb = new KimligiBilinmeyenHasta("KB-0007", 40, "Erkek", "Mavi mont");
        denetle("Bicim: kimlik özeti, bilinen hastada ad ve T.C. no",
                Bicim.kimlikOzeti(hasta).equals("Çağrı Öztürk · T.C. " + TC_1));
        denetle("Bicim: kimliği bilinmeyen hastada geçici no, yaklaşık yaş, cinsiyet ve ayırt edici not (\"null\" yok)",
                Bicim.kimlikOzeti(kb).equals("Kimliği bilinmiyor · KB-0007 · yaklaşık 40 yaş · Erkek · Mavi mont")
                        && !Bicim.kimlikOzeti(kb).contains("null"));
        denetle("Bicim: kimlik numarası metni (T.C. / geçici no) ve kimliği bilinen hastada boş not",
                Bicim.kimlikNoMetni(kb).equals("Geçici no KB-0007") && Bicim.kimligiBilinmeyenNotu(hasta).isEmpty());
        KimligiBilinmeyenHasta notsuz = new KimligiBilinmeyenHasta("KB-0008", 25, "", "");
        denetle("Bicim: boş notlar yazılmaz; yaş-kan metninde \"yaklaşık\" yazar",
                Bicim.kimligiBilinmeyenNotu(notsuz).equals("yaklaşık 25 yaş")
                        && Bicim.yasKanMetni(notsuz).startsWith("yaklaşık 25 yaş, "));
        denetle("Bicim: süre metni (SURE_YOK -> bilinmiyor, 45 dk, 2 sa, 2 sa 15 dk)",
                Bicim.dakikaMetni(Basvuru.SURE_YOK).equals("bilinmiyor") && Bicim.dakikaMetni(45).equals("45 dk")
                        && Bicim.dakikaMetni(120).equals("2 sa") && Bicim.dakikaMetni(135).equals("2 sa 15 dk")
                        && Bicim.dakikaMetni(0).equals("0 dk"));
        denetle("Bicim: boyut metni (bayt, KB, MB; ondalık virgülle)",
                Bicim.boyutMetni(512).equals("512 bayt") && Bicim.boyutMetni(4300).equals("4,2 KB")
                        && Bicim.boyutMetni(1363149).equals("1,3 MB"));
        denetle("Bicim: kaydedilemedi cümlesi işlemin yapılmadığını söyler",
                Bicim.kaydedilemediMetni("hastalar.txt: disk dolu")
                        .equals("Kaydedilemedi, işlem yapılmadı (hastalar.txt: disk dolu). Liste yenilendi.")
                        && Bicim.kaydedilemediMetni(null).equals("Kaydedilemedi, işlem yapılmadı. Liste yenilendi."));
        denetle("Bicim: rapor biçimi adları ve bilinmeyen zaman",
                Bicim.raporBicimiAdi(RaporYazici.HTML).startsWith("HTML") && Bicim.raporBicimiAdi(RaporYazici.CSV).startsWith("CSV")
                        && Bicim.tarihSaatMetni(null).equals("bilinmiyor"));
        denetle("Bicim: kısa düzey adları (Kırmızı 1 ... Yeşil, triyaj bekliyor)",
                Bicim.kisaDuzeyAdi(Triyaj.KIRMIZI_2).equals("Kırmızı 2") && Bicim.kisaDuzeyAdi(Triyaj.YESIL).equals("Yeşil")
                        && Bicim.kisaDuzeyAdi(Triyaj.YAPILMADI).equals("Triyaj bekliyor"));
        denetle("Bicim: kısa kimlik bütün ekranlarda aynı (ad soyad / \"KB-0007 · kimliği bilinmiyor\")",
                Bicim.kisaKimlik(hasta).equals("Çağrı Öztürk")
                        && Bicim.kisaKimlik(kb).equals("KB-0007 · kimliği bilinmiyor"));
        denetle("Bicim: cumleBitir nokta ekler, var olanı yinelemez, null'a dayanır",
                Bicim.cumleBitir("Disk dolu").equals("Disk dolu.") && Bicim.cumleBitir("Tamam.").equals("Tamam.")
                        && Bicim.cumleBitir(null).isEmpty() && Bicim.cumleBitir("  ").isEmpty());
        File veri = new File("/veri");
        denetle("Bicim: yedek klasörlerinin yolu çekirdeğin klasör adlarıyla kurulur",
                Bicim.yedekKlasoru(veri).equals(new File(veri, VeriYedekleyici.YEDEK_KLASORU_ADI))
                        && Bicim.korunanKlasor(veri).getName().equals("korunan-yedekler"));
        File yedek = new File("/veri/korunan-yedekler/yedek-2026-12-08_14-05-09");
        denetle("Bicim: atlanan satır uyarısı yedeğin TAM yolunu ve elle silme gerektiğini söyler",
                Bicim.atlananSatirMetni(2, yedek).contains(yedek.getAbsolutePath())
                        && Bicim.atlananSatirMetni(2, yedek).contains("elle silin")
                        && Bicim.atlananSatirMetni(2, null).startsWith("Veri dosyalarında okunamayan 2 satır"));
    }
}
