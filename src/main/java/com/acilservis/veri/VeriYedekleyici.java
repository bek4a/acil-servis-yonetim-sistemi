package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : VeriYedekleyici.java
 * GÖREVİ : Veri dosyalarının yedeklerini yönetir: bütün dosyaları veri klasörünün içindeki
 *          "yedekler" klasöründe o anın tarihiyle adlandırılmış yeni bir klasöre kopyalar,
 *          var olan yedekleri listeler, en yeni N tanesi dışındakileri siler ve seçilen bir
 *          yedeği "ya hepsi ya hiçbiri" kuralıyla geri yükler.
 *          Ör. veri/yedekler/yedek-2026-12-08_14-05-09/hastalar.txt
 * KAVRAM : Metin değiştirme problemi (ReplaceText) -> kaynak dosya Scanner ile satır satır
 *          okunur, hedef dosyaya PrintWriter ile yazılır; burada satırlar değiştirilmeden
 *          kopyalanır                                                         Slide03 s.51
 * KAVRAM : File sınıfı -> exists, mkdirs, list, listFiles, delete, getName  Slide03 s.43-46
 * KAVRAM : Aşırı yükleme -> yedekle(depolar) ve yedekle(depolar, anaKlasor)  Slide02 s.24-26
 * KAVRAM : try-with-resources içinde iki kaynak                            Slide03 s.49
 * KAVRAM : Çok biçimlilik -> DosyaDeposu[] dizisindeki her eleman farklı bir alt sınıftır;
 *          getDosya() her birinde kendi dosyasını verir                      Slide02 s.29-33
 * KAVRAM : Comparable ile sıralama -> Collections.sort, YedekBilgisi.compareTo'ya göre
 *          (en yeni önce) dizer                                             Slide04 s.23-28
 * İLİŞKİ : DosyaDeposu (dosyaları verir), YedekBilgisi (listelenen yedek), IkiAsamaliKayit
 *          (geri yükleme), AcilServisYonetimi (yedekAl, günün ilk kaydındaki otomatik yedek,
 *          yedekleriListele, yedektenGeriYukle).
 * NEDEN  : Klasör adında ":" kullanılmadı; Windows dosya adlarında ":" işaretine izin vermez.
 *          Aynı saniyede ikinci yedek alınırsa ada "-2", "-3" eklenir; yoksa ikinci yedek
 *          birincinin üzerine yazılırdı. Ek, o saniyedeki en büyük ekten bir fazladır (yalnızca
 *          "boş ad" aranmaz): eski yedekler silinince boşalan bir ad yeniden kullanılsaydı yeni
 *          yedek en eski gibi sıralanır ve hemen silinirdi.
 * NEDEN  : Okuma sırasında bozuk satır atlandığında ya da eski biçimli personel dosyası
 *          çevrilmeden önce alınan yedek, atlanan satırın (ya da eski dosyanın) TEK kopyasıdır:
 *          bir sonraki kayıt o satırı veri dosyasından siler. Bu yüzden böyle yedekler ayrı bir
 *          klasöre ("korunan-yedekler", korunanYedekle) yazılır; "en yeni N" saklama kuralı
 *          (eskiYedekleriSil) yalnızca "yedekler" klasörüne bakar, bunlara dokunmaz. Elle
 *          incelendikten sonra elle silinirler.
 * NEDEN  : Bir yedek klasörü silinince "yedekler" klasörü boş kaldıysa o da silinir: başarısız
 *          bir kayıt (günün ilk kaydı) diskte boş bir klasör bile bırakmasın.
 * NEDEN  : Geri yükleme dosyaları yedekten tek tek kopyalamaz: yarıda kalırsa bir kısmı eski
 *          bir kısmı yeni karışık bir klasör kalırdı. Bunun yerine yedekteki satırlar okunur
 *          ve olağan kayıt gibi IkiAsamaliKayit ile birlikte yerine konur.
 */
public class VeriYedekleyici {

    /** Yedek klasörlerinin toplandığı alt klasörün adı. */
    public static final String YEDEK_KLASORU_ADI = "yedekler";

    /** Saklama kuralının dokunmadığı yedeklerin (bkz. NEDEN) toplandığı alt klasörün adı. */
    public static final String KORUNAN_KLASOR_ADI = "korunan-yedekler";

    /** Her yedek klasörünün adının başı. */
    public static final String YEDEK_ON_EKI = "yedek-";

    private File veriKlasoru;

    /** En son alınan yedeğin klasörü; henüz yedek alınmadıysa null. */
    private File sonYedekKlasoru;

    /**
     * @param veriKlasoru yedeklenecek dosyaların bulunduğu klasör
     */
    public VeriYedekleyici(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
    }

    /** @return yedek klasörlerinin toplandığı klasör (veri/yedekler) */
    public File getYedeklerKlasoru() {
        return new File(veriKlasoru, YEDEK_KLASORU_ADI);
    }

    /** @return saklama kuralının dokunmadığı yedeklerin klasörü (veri/korunan-yedekler) */
    public File getKorunanYedeklerKlasoru() {
        return new File(veriKlasoru, KORUNAN_KLASOR_ADI);
    }

    /**
     * Olağan yedek: "yedekler" klasörüne yazılır, listelenir, en yeni N tanesi saklanır.
     *
     * @param depolar dosyaları yedeklenecek depolar
     * @return kopyalanan dosya sayısı
     * @throws VeriDosyasiHatasi yedek klasörü oluşturulamazsa ya da bir dosya kopyalanamazsa
     */
    public int yedekle(DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        return yedekle(depolar, getYedeklerKlasoru());
    }

    /**
     * Korunan yedek: "korunan-yedekler" klasörüne yazılır; saklama kuralı onu silmez (bkz. NEDEN).
     * Okumada bozuk satır atlandığında ve eski biçimli personel dosyası çevrilmeden önce alınır.
     *
     * @param depolar dosyaları yedeklenecek depolar
     * @return kopyalanan dosya sayısı
     * @throws VeriDosyasiHatasi yedek klasörü oluşturulamazsa ya da bir dosya kopyalanamazsa
     */
    public int korunanYedekle(DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        return yedekle(depolar, getKorunanYedeklerKlasoru());
    }

    /**
     * Verilen depoların dosyalarını yeni bir yedek klasörüne kopyalar.
     * AKIŞ:
     *   1) klasör adı şimdiki zamandan üretilir; bu saniyede alınmış yedek varsa sonuna o
     *      saniyenin en büyük sıra numarasından bir fazlası eklenir, sonra klasör oluşturulur,
     *   2) her deponun dosyası varsa satır satır kopyalanır; henüz oluşmamış dosya atlanır;
     *      bir dosya kopyalanamazsa yarım yedek klasörü silinir (yarım yedek bırakılmaz),
     *   3) kopyalanan dosya sayısı döndürülür.
     *
     * @param depolar   dosyaları yedeklenecek depolar
     * @param anaKlasor yedek klasörünün açılacağı klasör ("yedekler" ya da "korunan-yedekler")
     * @return kopyalanan dosya sayısı
     * @throws VeriDosyasiHatasi yedek klasörü oluşturulamazsa ya da bir dosya kopyalanamazsa
     */
    private int yedekle(DosyaDeposu[] depolar, File anaKlasor) throws VeriDosyasiHatasi {
        String ad = YEDEK_ON_EKI + zamanEtiketi(new Date());
        int enBuyukSira = ayniSaniyeninEnBuyukSirasi(anaKlasor, ad);
        if (enBuyukSira > 0) {
            ad = ad + "-" + (enBuyukSira + 1);
        }
        File yedekKlasoru = new File(anaKlasor, ad);
        if (!yedekKlasoru.mkdirs()) {
            throw new VeriDosyasiHatasi(yedekKlasoru.getName(), "yedek klasörü oluşturulamadı", null);
        }
        int kopyalanan = 0;
        try {
            for (int i = 0; i < depolar.length; i++) {
                File kaynak = depolar[i].getDosya();
                if (kaynak.exists()) {
                    dosyaKopyala(kaynak, new File(yedekKlasoru, kaynak.getName()));
                    kopyalanan++;
                }
            }
        }
        catch (VeriDosyasiHatasi ex) {
            // Yarım kalan yedek tam yedek sanılmasın diye silinir; istisna aynen çağırana gider.
            yedekKlasorunuSil(yedekKlasoru);
            throw ex;
        }
        sonYedekKlasoru = yedekKlasoru;
        return kopyalanan;
    }

    /**
     * Aynı saniyenin yedeklerine bakar (ör. "yedek-2026-12-08_14-05-09" ve "...-09-3").
     *
     * @param anaKlasor yedeklerin bulunduğu klasör
     * @param ad        o saniyenin eksiz adı
     * @return en büyük sıra numarası (eksiz ad 1 sayılır); o saniyede yedek yoksa 0
     */
    private static int ayniSaniyeninEnBuyukSirasi(File anaKlasor, String ad) {
        int enBuyuk = 0;
        File[] klasorler = anaKlasor.listFiles();
        if (klasorler == null) {
            return 0;
        }
        for (int i = 0; i < klasorler.length; i++) {
            String digerAd = klasorler[i].getName();
            if (digerAd.startsWith(ad) && addanSiraOku(digerAd) > enBuyuk) {
                enBuyuk = addanSiraOku(digerAd);
            }
        }
        return enBuyuk;
    }

    /** @return en son alınan yedeğin klasörü; henüz yedek alınmadıysa null */
    public File getSonYedekKlasoru() {
        return sonYedekKlasoru;
    }

    /**
     * Var olan bütün yedekleri en yeniden en eskiye sıralı verir.
     *
     * @return yedekler; hiç yedek yoksa boş liste
     */
    public ArrayList<YedekBilgisi> yedekleriListele() {
        ArrayList<YedekBilgisi> liste = new ArrayList<YedekBilgisi>();
        File[] klasorler = getYedeklerKlasoru().listFiles();
        // Yedekler klasörü henüz yoksa listFiles null döndürür.
        if (klasorler == null) {
            return liste;
        }
        for (int i = 0; i < klasorler.length; i++) {
            if (klasorler[i].isDirectory() && klasorler[i].getName().startsWith(YEDEK_ON_EKI)) {
                liste.add(new YedekBilgisi(klasorler[i]));
            }
        }
        // compareTo "en yeni önce" yazıldığı için liste en yeniden en eskiye dizilir.
        Collections.sort(liste);
        return liste;
    }

    /**
     * Bugün alınmış bir yedek var mı? (Günün ilk kaydında otomatik yedek alınıp alınmayacağına
     * bu bakar.) Yalnızca klasör adlarına bakar; dosyaları saymaz, hızlıdır.
     *
     * @return adı bugünün tarihiyle başlayan bir yedek klasörü varsa true
     */
    public boolean bugunYedekVarMi() {
        // Etiketin ilk on karakteri tarihtir: "2026-12-08".
        String bugun = YEDEK_ON_EKI + zamanEtiketi(new Date()).substring(0, 10);
        File[] klasorler = getYedeklerKlasoru().listFiles();
        if (klasorler == null) {
            return false;
        }
        for (int i = 0; i < klasorler.length; i++) {
            if (klasorler[i].isDirectory() && klasorler[i].getName().startsWith(bugun)) {
                return true;
            }
        }
        return false;
    }

    /**
     * En yeni "saklanacak" kadar yedeği bırakır, daha eskilerini siler.
     *
     * @param saklanacak bırakılacak yedek sayısı (Ayarlar.getSaklananYedekSayisi)
     * @return silinen yedek sayısı (silinemeyen yedek sayılmaz, yerinde kalır)
     */
    public int eskiYedekleriSil(int saklanacak) {
        ArrayList<YedekBilgisi> yedekler = yedekleriListele();
        int silinen = 0;
        // Liste en yeni önce sıralı: "saklanacak" indisinden sonrası fazladır.
        for (int i = saklanacak; i < yedekler.size(); i++) {
            if (yedekKlasorunuSil(yedekler.get(i).getKlasor())) {
                silinen++;
            }
        }
        return silinen;
    }

    /**
     * Bir yedek klasörünü içindeki dosyalarla birlikte siler. Güvenlik için yalnızca
     * "yedekler" ya da "korunan-yedekler" klasörünün doğrudan içindeki, adı "yedek-" ile
     * başlayan klasör silinir. Üst klasör boş kaldıysa o da silinir (bkz. NEDEN).
     *
     * @param klasor silinecek yedek klasörü
     * @return klasör silindiyse true; kural dışı klasörse ya da silinemediyse false
     */
    public boolean yedekKlasorunuSil(File klasor) {
        if (klasor == null || !klasor.getName().startsWith(YEDEK_ON_EKI)) {
            return false;
        }
        File ust = klasor.getParentFile();
        if (!getYedeklerKlasoru().equals(ust) && !getKorunanYedeklerKlasoru().equals(ust)) {
            return false;
        }
        File[] dosyalar = klasor.listFiles();
        if (dosyalar != null) {
            for (int i = 0; i < dosyalar.length; i++) {
                // delete() boolean döndürür; silinemeyen dosya varsa klasör de silinemez.
                dosyalar[i].delete();
            }
        }
        boolean silindi = klasor.delete();
        if (silindi && klasor.equals(sonYedekKlasoru)) {
            sonYedekKlasoru = null;
        }
        String[] kalan = ust.list();
        if (silindi && kalan != null && kalan.length == 0 && !ust.delete()) {
            System.out.println("Boş yedek klasörü silinemedi: " + ust.getName());
        }
        return silindi;
    }

    /**
     * Seçilen yedeği verilen depoların dosyalarına "ya hepsi ya hiçbiri" kuralıyla geri yükler.
     * AKIŞ:
     *   1) yedeğin klasörü hâlâ var mı bakılır,
     *   2) her depo için yedekteki aynı adlı dosyanın kayıt satırları okunur; yedekte o dosya
     *      yoksa (eski bir yedek) depo boş yazılır: dosyanın hiç olmamasıyla aynı anlama gelir,
     *   3) bütün satırlar IkiAsamaliKayit ile birlikte yerine konur.
     * Hangi depoların geri yükleneceğini çağıran seçer (işlem günlüğü bilerek verilmez: kimin
     * ne zaman geri yükleme yaptığı dahil bütün iz günlükte kalmalıdır).
     *
     * @param yedek   geri yüklenecek yedek
     * @param depolar dosyaları yedektekilerle değiştirilecek depolar
     * @throws VeriDosyasiHatasi yedek klasörü yoksa, bir yedek dosyası okunamazsa ya da kayıt
     *                           yapılamazsa; bu durumda diskteki veri dosyaları değişmemiştir
     */
    public void geriYukle(YedekBilgisi yedek, DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        File klasor = yedek.getKlasor();
        if (!klasor.isDirectory()) {
            throw new VeriDosyasiHatasi(klasor.getName(), "yedek klasörü bulunamadı", null);
        }
        IkiAsamaliKayit kayit = new IkiAsamaliKayit(veriKlasoru);
        for (int i = 0; i < depolar.length; i++) {
            File yedekDosyasi = new File(klasor, depolar[i].dosyaAdi());
            // Dosya yedekte yoksa satirlariOku boş liste verir (bkz. DosyaDeposu.satirlariOku).
            kayit.ekle(depolar[i], depolar[i].satirlariOku(yedekDosyasi));
        }
        kayit.tamamla();
    }

    /**
     * Bir metin dosyasını satır satır başka bir dosyaya kopyalar.
     * İki kaynak aynı try parantezinde açılır; iş bitince ikisi de kapanır.
     *
     * @param kaynak okunacak dosya
     * @param hedef  yazılacak dosya (varsa üzerine yazılır)
     * @throws VeriDosyasiHatasi dosyalardan biri açılamazsa, kaynak UTF-8 olarak okunamazsa
     *                           ya da hedefe yazılamazsa (yarım yedek "kopyalandı" sayılmasın)
     */
    private void dosyaKopyala(File kaynak, File hedef) throws VeriDosyasiHatasi {
        // SLAYT DIŞI: kodlama parametreli yapıcılar (bkz. DosyaDeposu.satirlariYaz).
        try (Scanner okuyucu = new Scanner(kaynak, "UTF-8");
             PrintWriter yazici = new PrintWriter(hedef, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                yazici.println(okuyucu.nextLine());
            }
            // SLAYT DIŞI: ioException(); Scanner okuma hatasını istisna olarak atmaz, yalnızca
            // bu metotla bildirir. Denetlenmezse yarım kalan kopya tam yedek sanılırdı.
            if (okuyucu.ioException() != null) {
                throw new VeriDosyasiHatasi(kaynak.getName(), "yedeklenirken UTF-8 olarak okunamadı",
                        okuyucu.ioException());
            }
            // SLAYT DIŞI: checkError(); PrintWriter yazma hatasını yalnızca böyle bildirir (disk dolu gibi).
            if (yazici.checkError()) {
                throw new VeriDosyasiHatasi(kaynak.getName(), "yedeğe yazılırken hata oluştu", null);
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(kaynak.getName(), "yedeklenirken açılamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(kaynak.getName(), "UTF-8 kodlaması desteklenmiyor", ex);
        }
    }

    /**
     * Dosya ve klasör adlarında kullanılan zaman etiketini üretir (yedek klasörleri ve raporlar).
     *
     * @param zaman etiketlenecek an
     * @return ör. "2026-12-08_14-05-09"
     */
    public static String zamanEtiketi(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return takvim.get(Calendar.YEAR)
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.MONTH) + 1)
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.DAY_OF_MONTH))
                + "_" + IslemGunlugu.ikiHane(takvim.get(Calendar.HOUR_OF_DAY))
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.MINUTE))
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.SECOND));
    }

    /**
     * Aynı saniyede alınmış yedeklerin sıra numarasını okur.
     *
     * @param ad klasör adı
     * @return "yedek-2026-12-08_14-05-09" için 1, "...-09-3" için 3; ad bu biçimde değilse 0
     */
    public static int addanSiraOku(String ad) {
        int etiketSonu = YEDEK_ON_EKI.length() + 19;
        if (addanZamanOku(ad) == null) {
            return 0;
        }
        if (ad.length() == etiketSonu) {
            return 1;
        }
        try {
            // Etiketten sonra "-" ve sayı gelir: "-3" -> 3.
            return Integer.parseInt(ad.substring(etiketSonu + 1));
        }
        catch (NumberFormatException ex) {
            // Ekin yerinde sayı yok: ad elle verilmiş (NYP_4 s.5-8).
            return 0;
        }
    }

    /**
     * Yedek klasörünün adındaki zamanı okur (zamanEtiketi'nin tersi).
     * AKIŞ: "yedek-" atılır; kalan metnin ilk 19 karakteri "yıl-ay-gün_saat-dakika-saniye"
     * olmalıdır; parçalar Integer.parseInt ile sayıya çevrilir ve takvime konur.
     *
     * @param ad klasör adı, ör. "yedek-2026-12-08_14-05-09" ya da "yedek-2026-12-08_14-05-09-2"
     * @return addaki an; ad bu biçimde değilse null
     */
    public static Date addanZamanOku(String ad) {
        if (ad == null || !ad.startsWith(YEDEK_ON_EKI) || ad.length() < YEDEK_ON_EKI.length() + 19) {
            return null;
        }
        String etiket = ad.substring(YEDEK_ON_EKI.length(), YEDEK_ON_EKI.length() + 19);
        try {
            int yil = Integer.parseInt(etiket.substring(0, 4));
            int ay = Integer.parseInt(etiket.substring(5, 7));
            int gun = Integer.parseInt(etiket.substring(8, 10));
            int saat = Integer.parseInt(etiket.substring(11, 13));
            int dakika = Integer.parseInt(etiket.substring(14, 16));
            int saniye = Integer.parseInt(etiket.substring(17, 19));
            // GregorianCalendar'da ay 0'dan başlar (Ocak = 0), bu yüzden 1 çıkarılır (Slide04 s.12-16).
            return new GregorianCalendar(yil, ay - 1, gun, saat, dakika, saniye).getTime();
        }
        catch (NumberFormatException ex) {
            // Sayı olmayan parça: ad elle verilmiş; zaman bilinmiyor (NYP_4 s.5-8).
            return null;
        }
    }
}
