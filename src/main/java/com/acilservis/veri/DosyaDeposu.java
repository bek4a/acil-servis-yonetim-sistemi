package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Kaydedilebilir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;

/*
 * DOSYA  : DosyaDeposu.java
 * GÖREVİ : Bütün veri dosyalarının ortak işlerini tek yerde toplar: satırları dosyaya yazmak,
 *          dosyadaki satırları okumak, bozuk satırları saymak, metni sayıya ve tarihe çevirmek.
 *          Her dosya satırı bir kayıttır; alanlar Kaydedilebilir.AYRAC (";") ile ayrılır;
 *          dosyanın ilk satırı "#" ile başlayan bir başlıktır.
 * KAVRAM : Soyut sınıf -> somut metotlar (satirlariYaz, satirlariOku) ile soyut metotlar
 *          (dosyaAdi, baslikSatiri) bir arada                               Slide04 s.4-10, NYP_4 s.10
 * KAVRAM : Dinamik bağlama -> getDosya() içinde çağrılan dosyaAdi(), nesne hangi alt
 *          sınıftansa onun metodudur                                         Slide02 s.30-33
 * KAVRAM : File sınıfı, PrintWriter ile yazma, Scanner ile okuma           Slide03 s.43-46, s.48-50
 * KAVRAM : try-with-resources -> dosya, iş bitince kendiliğinden kapanır    Slide03 s.49
 * KAVRAM : Java'nın istisnasını yakalayıp yerine kendi özel istisnamızı atma -> throw
 *          Slide03 s.16-17, özel istisna sınıfı s.40-41 (asıl istisnanın "neden" olarak
 *          saklanması, yani zincirleme istisna, slaytta yok)
 * KAVRAM : protected -> ortak yazma/okuma metotlarını (satirlariYaz, yeniDosyayaYaz,
 *          satirlariOku, satirAtla, alanlaraAyir, klasoruHazirla, satirEkle) alt sınıflar ve
 *          aynı paketteki sınıflar (IkiAsamaliKayit) çağırır; başka paketteki arayüz
 *          çağıramaz                                                      Slide02 s.49-53
 * KAVRAM : Arayüz bir parametrenin türü olarak -> satirEkle(..., Kaydedilebilir kayit): hasta,
 *          başvuru, personel, yatak ya da triyaj kaydı gelebilir           Slide04 s.20, s.35
 * İLİŞKİ : Alt sınıflar: HastaDeposu, PersonelDeposu, BasvuruDeposu, TriyajGecmisiDeposu, YatakDeposu,
 *          AyarDeposu, IslemGunlugu.
 *          VeriYedekleyici, getDosya() ile her deponun dosyasını bulur. IkiAsamaliKayit,
 *          yeniDosyayaYaz() ile "<ad>.yeni" dosyasını yazdırır ve sonra yerine koyar.
 * NEDEN  : Bütün dosyaların yazma ve okuma adımları aynıdır; yalnızca dosya adı, başlık ve
 *          satırın nasıl çözüleceği değişir. Ortak kısım burada bir kez yazıldı, farklı
 *          kısımlar alt sınıflara bırakıldı.
 * NEDEN  : Bir dosya hiçbir zaman yerinde, üzerine yazılarak güncellenmez: önce "<ad>.yeni"
 *          yazılır, tamamsa eskisinin yerine konur (bkz. IkiAsamaliKayit). Yazma yarıda
 *          kalırsa asıl dosya bozulmaz.
 */
public abstract class DosyaDeposu {

    /** Başlık satırının başındaki işaret; bu işaretle başlayan satırlar veri sayılmaz. */
    public static final String BASLIK_ISARETI = "#";

    /** Bazı düzenleyicilerin UTF-8 dosyanın en başına koyduğu görünmez işaret (BOM). */
    public static final String BOM = "\uFEFF";

    /** Bütün veri dosyalarının bulunduğu klasör. */
    private File veriKlasoru;

    /** Son okumada atlanan bozuk satır sayısı. */
    private int atlananSatirSayisi;

    /**
     * protected: soyut sınıfın yapıcısını alt sınıflar super(...) ile çağırır (protected üyeye
     * aynı paketteki sınıflar da erişebilir, Slide02 s.49-50).
     *
     * @param veriKlasoru veri dosyalarının bulunduğu (ya da oluşturulacağı) klasör
     */
    protected DosyaDeposu(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
    }

    /**
     * Bir kaydın dosya satırını listeye ekler. Beş deponun (hasta, başvuru, personel, yatak,
     * triyaj geçmişi) kaydetme döngüleri bunu çağırır. Parametrenin türü Kaydedilebilir
     * arayüzüdür: metot gelen nesnenin hasta mı yatak mı olduğunu bilmez, yalnızca
     * dosyaSatirinaCevir() metodu olduğunu bilir. Hangi gövdenin çalışacağına nesnenin gerçek
     * sınıfı karar verir (dinamik bağlama, Slide02 s.30-33). Arayüz olmasaydı bu tek metodun
     * yerine her tür için ayrı bir metot yazmak gerekirdi.
     *
     * @param satirlar satırın ekleneceği liste
     * @param kayit    dosyaya yazılabilen herhangi bir nesne
     */
    protected static void satirEkle(ArrayList<String> satirlar, Kaydedilebilir kayit) {
        satirlar.add(kayit.dosyaSatirinaCevir());
    }

    /**
     * Soyut metot: her depo kendi dosyasının adını verir, ör. "hastalar.txt".
     *
     * @return dosyanın adı (klasör yolu olmadan)
     */
    public abstract String dosyaAdi();

    /**
     * Soyut metot: dosyanın ilk satırına yazılacak açıklama.
     *
     * @return "#" ile başlayan, alanların sırasını anlatan satır
     */
    public abstract String baslikSatiri();

    /**
     * Deponun dosyasını verir. File nesnesi yalnızca yolu temsil eder; dosyanın gerçekten
     * var olup olmadığını exists() söyler (Slide03 s.43).
     *
     * @return veri klasörü içindeki dosya
     */
    public File getDosya() {
        // dosyaAdi() soyuttur; çalışan gövde nesnenin gerçek sınıfınınkidir (dinamik bağlama).
        return new File(veriKlasoru, dosyaAdi());
    }

    /**
     * @return kaydın ilk aşamasında yazılan geçici dosya: "<ad>.yeni" (bkz. IkiAsamaliKayit)
     */
    public File getYeniDosya() {
        return new File(veriKlasoru, dosyaAdi() + IkiAsamaliKayit.YENI_EKI);
    }

    /**
     * @return kaydın ikinci aşamasında eski dosyanın kısa süre için taşındığı ad: "<ad>.eski"
     */
    public File getEskiDosya() {
        return new File(veriKlasoru, dosyaAdi() + IkiAsamaliKayit.ESKI_EKI);
    }

    /** @return veri dosyalarının bulunduğu klasör */
    public File getVeriKlasoru() {
        return veriKlasoru;
    }

    /** @return son okumada atlanan bozuk satır sayısı */
    public int getAtlananSatirSayisi() {
        return atlananSatirSayisi;
    }

    /**
     * Veri klasörü yoksa oluşturur.
     *
     * @throws VeriDosyasiHatasi klasör oluşturulamazsa
     */
    protected void klasoruHazirla() throws VeriDosyasiHatasi {
        // mkdirs(): üst klasörler de yoksa onları da oluşturur (Slide03 s.44).
        if (!veriKlasoru.exists() && !veriKlasoru.mkdirs()) {
            throw new VeriDosyasiHatasi(dosyaAdi(), "veri klasörü oluşturulamadı: "
                    + veriKlasoru.getAbsolutePath(), null);
        }
    }

    /**
     * Verilen satırları, başlık satırından sonra deponun dosyasına yazar; dosyada önceden ne
     * varsa yerini yeni içerik alır. Yazma iki aşamalıdır (bkz. IkiAsamaliKayit): yarıda
     * kalırsa asıl dosya eski haliyle kalır. Birden çok dosyanın birlikte kaydedilmesi
     * gerekiyorsa (yonetim.VeriDosyalari.kaydet) IkiAsamaliKayit doğrudan kullanılır.
     *
     * @param satirlar dosyaya yazılacak kayıt satırları
     * @throws VeriDosyasiHatasi dosya yazılamaz ya da yerine konamazsa
     */
    protected void satirlariYaz(ArrayList<String> satirlar) throws VeriDosyasiHatasi {
        // Tek dosya: onaysız (bkz. IkiAsamaliKayit, TEK DOSYA); "kayit.onay"a dokunmaz.
        IkiAsamaliKayit kayit = new IkiAsamaliKayit(veriKlasoru, false);
        kayit.ekle(this, satirlar);
        kayit.tamamla();
    }

    /**
     * Verilen satırları, başlık satırından sonra "<ad>.yeni" dosyasına yazar. Asıl dosyaya
     * dokunmaz; yeni dosyayı yerine IkiAsamaliKayit koyar.
     * AKIŞ:
     *   1) klasör yoksa oluşturulur,
     *   2) yeni dosya UTF-8 olarak yazmak için açılır,
     *   3) önce başlık, sonra her kayıt bir satır olarak yazılır,
     *   4) try bloğundan çıkınca dosya kendiliğinden kapanır.
     *
     * @param satirlar dosyaya yazılacak kayıt satırları
     * @throws VeriDosyasiHatasi dosya açılamaz ya da yazılamazsa
     */
    protected void yeniDosyayaYaz(ArrayList<String> satirlar) throws VeriDosyasiHatasi {
        klasoruHazirla();
        File dosya = getYeniDosya();
        // SLAYT DIŞI: kodlama parametreli yapıcı. Slayttaki PrintWriter(dosya) bilgisayarın
        // varsayılan kodlamasını kullanır; Windows'ta Türkçe harfler bozulabilir.
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            yazici.println(baslikSatiri());
            for (int i = 0; i < satirlar.size(); i++) {
                yazici.println(satirlar.get(i));
            }
            // SLAYT DIŞI: checkError(). PrintWriter yazma hatasında istisna atmaz, hatayı
            // yalnızca bu metotla bildirir; disk doluysa bunu öğrenmenin tek yolu budur.
            if (yazici.checkError()) {
                throw new VeriDosyasiHatasi(dosya.getName(), "dosyaya yazılırken hata oluştu", null);
            }
        }
        catch (FileNotFoundException ex) {
            // Java'nın istisnası yakalanır; yerine Türkçe mesajlı VeriDosyasiHatasi atılır.
            throw new VeriDosyasiHatasi(dosya.getName(), "dosya yazmak için açılamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(dosya.getName(), "UTF-8 kodlaması desteklenmiyor", ex);
        }
    }

    /**
     * Deponun dosyasındaki kayıt satırlarını okur: bozuk satır sayacını sıfırlar ve işi dosya
     * parametreli metoda devreder. Boş satırlar ve "#" ile başlayan satırlar atlanır.
     * AKIŞ (dosya parametreli metotta):
     *   1) dosya yoksa boş liste döner,
     *   2) dosya UTF-8 olarak satır satır okunur; ilk satırın başındaki BOM işareti silinir,
     *   3) okuma bitince Scanner'ın gizlediği bir okuma hatası olup olmadığına bakılır;
     *      varsa dosya YARIM okunmuştur ve istisna atılır.
     *
     * @return kayıt satırları; dosya yoksa boş liste (ilk açılışta dosya olmaması hata değildir)
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa ya da UTF-8 olarak okunamıyorsa
     *                           (ör. Not Defteri'nde ANSI olarak kaydedilmişse)
     */
    protected ArrayList<String> satirlariOku() throws VeriDosyasiHatasi {
        atlananSatirSayisi = 0;
        return satirlariOku(getDosya());
    }

    /**
     * Verilen dosyadaki kayıt satırlarını okur (aşırı yükleme). Kuralları bir önceki metotla
     * aynıdır; bozuk satır sayacına dokunmaz. VeriYedekleyici, bir yedek klasöründeki dosyayı
     * geri yüklerken bunu kullanır: yedek dosyası da aynı biçimdedir.
     *
     * @param dosya okunacak dosya (bu deponun ya da bir yedeğin dosyası)
     * @return kayıt satırları; dosya yoksa boş liste
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa ya da UTF-8 olarak okunamıyorsa
     */
    protected ArrayList<String> satirlariOku(File dosya) throws VeriDosyasiHatasi {
        ArrayList<String> satirlar = new ArrayList<String>();
        // Beklenen bir durum olduğu için istisna yerine if ile denetlenir (Slide03 s.38-39).
        if (!dosya.exists()) {
            return satirlar;
        }
        // SLAYT DIŞI: kodlama parametreli yapıcı; slayttaki Scanner(dosya) varsayılan kodlamayı kullanır.
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            boolean ilkSatir = true;
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                // Bazı düzenleyiciler UTF-8 dosyanın başına görünmez bir BOM işareti (U+FEFF)
                // koyar; silinmezse başlık "#" ile başlamıyor görünür.
                if (ilkSatir && satir.startsWith(BOM)) {
                    satir = satir.substring(1);
                }
                ilkSatir = false;
                if (!satir.trim().isEmpty() && !satir.startsWith(BASLIK_ISARETI)) {
                    satirlar.add(satir);
                }
            }
            // SLAYT DIŞI: ioException(). Scanner, UTF-8 olmayan bir baytta istisna atmaz;
            // okumayı sessizce bitirir ve hatayı yalnızca bu metotla bildirir. Denetlenmezse
            // dosya yarım okunur, sonraki kayıt da eksik listeyi yazıp kayıtları silerdi.
            if (okuyucu.ioException() != null) {
                throw new VeriDosyasiHatasi(dosyaAdi(), "dosya UTF-8 olarak okunamadı (kodlaması bozuk ya da "
                        + "başka bir kodlamayla kaydedilmiş olabilir)", okuyucu.ioException());
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(dosyaAdi(), "dosya okumak için açılamadı", ex);
        }
        return satirlar;
    }

    /**
     * Okunamayan ya da öbür dosyalarla çelişen bir kaydı sayar ve konsola yazar.
     * Satır atlanır, okuma devam eder.
     *
     * @param satir atlanan satır
     * @param neden satırın neden okunamadığı
     */
    protected void satirAtla(String satir, String neden) {
        atlananSatirSayisi++;
        System.out.println(dosyaAdi() + ": bozuk satır atlandı (" + neden + "): " + satir);
    }

    /**
     * Satırı alanlarına ayırır ve alan sayısını denetler.
     *
     * @param satir       dosyadan okunan satır
     * @param alanSayisi  bu dosyada bir satırda olması gereken alan sayısı
     * @return alanlar
     * @throws GecersizVeriHatasi alan sayısı beklenenden farklıysa
     */
    protected String[] alanlaraAyir(String satir, int alanSayisi) throws GecersizVeriHatasi {
        // SLAYT DIŞI: String.split. Slayttaki Scanner.useDelimiter (Slide03 s.50) sondaki
        // boş alanları vermez; ikinci parametre -1 onları da diziye alır ("...;;" gibi).
        String[] alanlar = satir.split(Kaydedilebilir.AYRAC, -1);
        if (alanlar.length != alanSayisi) {
            throw new GecersizVeriHatasi("Satır", satir,
                    alanSayisi + " alan bekleniyordu, " + alanlar.length + " alan var");
        }
        return alanlar;
    }

    /**
     * Satırı alanlarına ayırır; iki farklı alan sayısından birini kabul eder. Dosya biçimi
     * değiştiğinde eski programın yazdığı satırlar da okunabilsin diye kullanılır
     * (ör. personel.txt: eski biçim 10, yeni biçim 11 alan).
     * KAVRAM: Aşırı yükleme -> yukarıdaki alanlaraAyir ile aynı adda, farklı parametreli
     *         (Slide02 s.24-26).
     *
     * @param satir           dosyadan okunan satır
     * @param eskiAlanSayisi  eski biçimdeki alan sayısı
     * @param yeniAlanSayisi  yeni biçimdeki alan sayısı
     * @return alanlar; hangi biçim olduğu dizinin uzunluğundan anlaşılır
     * @throws GecersizVeriHatasi alan sayısı ikisinden biri değilse
     */
    protected String[] alanlaraAyir(String satir, int eskiAlanSayisi, int yeniAlanSayisi)
            throws GecersizVeriHatasi {
        String[] alanlar = satir.split(Kaydedilebilir.AYRAC, -1);
        if (alanlar.length != eskiAlanSayisi && alanlar.length != yeniAlanSayisi) {
            throw new GecersizVeriHatasi("Satır", satir, yeniAlanSayisi + " (ya da eski biçimde "
                    + eskiAlanSayisi + ") alan bekleniyordu, " + alanlar.length + " alan var");
        }
        return alanlar;
    }

    /**
     * Metni tam sayıya çevirir.
     *
     * @param alanAdi hata mesajında görünecek alan adı
     * @param metin   dosyadan okunan metin
     * @return sayı
     * @throws GecersizVeriHatasi metin sayı değilse
     */
    protected static int tamSayiOku(String alanAdi, String metin) throws GecersizVeriHatasi {
        try {
            // Metni sayıya çeviren Integer.parseInt; çevrilemezse NumberFormatException atar (NYP_4 s.7-8).
            return Integer.parseInt(metin);
        }
        catch (NumberFormatException ex) {
            // Sayı biçimi hatası satırın bozuk olduğunu gösterir.
            throw new GecersizVeriHatasi(alanAdi, metin, "sayı olmalı");
        }
    }

    /**
     * Milisaniye olarak yazılmış tarihi Date nesnesine çevirir.
     *
     * @param alanAdi hata mesajında görünecek alan adı
     * @param metin   dosyadan okunan metin; boş olabilir
     * @return tarih; metin boşsa null (tarih bilinmiyor demektir)
     * @throws GecersizVeriHatasi metin sayı değilse
     */
    protected static Date tarihOku(String alanAdi, String metin) throws GecersizVeriHatasi {
        if (metin.isEmpty()) {
            return null;
        }
        try {
            // Date(long): 1 Ocak 1970'ten bu yana geçen milisaniyeden tarih üretir (Slide01 s.36).
            return new Date(Long.parseLong(metin));
        }
        catch (NumberFormatException ex) {
            throw new GecersizVeriHatasi(alanAdi, metin, "tarih milisaniye olarak yazılmalı");
        }
    }

    /**
     * "true" ya da "false" metnini boolean değere çevirir.
     * Boolean.parseBoolean kullanılmadı: o metot tanımadığı her metne sessizce false der,
     * bozuk satırı fark etmezdik.
     *
     * @param alanAdi hata mesajında görünecek alan adı
     * @param metin   dosyadan okunan metin
     * @return metnin karşılığı
     * @throws GecersizVeriHatasi metin "true" ya da "false" değilse
     */
    protected static boolean mantiksalOku(String alanAdi, String metin) throws GecersizVeriHatasi {
        if (metin.equals("true")) {
            return true;
        }
        else if (metin.equals("false")) {
            return false;
        }
        else {
            throw new GecersizVeriHatasi(alanAdi, metin, "true ya da false olmalı");
        }
    }
}
