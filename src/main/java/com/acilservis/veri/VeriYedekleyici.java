package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : VeriYedekleyici.java
 * GÖREVİ : Bütün veri dosyalarını, veri klasörünün içindeki "yedekler" klasöründe o anın
 *          tarihiyle adlandırılmış yeni bir klasöre kopyalar.
 *          Ör. veri/yedekler/yedek-2026-12-08_14-05-09/hastalar.txt
 * KAVRAM : Metin değiştirme problemi (ReplaceText) -> kaynak dosya Scanner ile satır satır
 *          okunur, hedef dosyaya PrintWriter ile yazılır; burada satırlar değiştirilmeden
 *          kopyalanır                                                         Slide03 s.51
 * KAVRAM : File sınıfı -> exists, mkdirs, getName                          Slide03 s.43-46
 * KAVRAM : try-with-resources içinde iki kaynak                            Slide03 s.49
 * KAVRAM : Çok biçimlilik -> DosyaDeposu[] dizisindeki her eleman farklı bir alt sınıftır;
 *          getDosya() her birinde kendi dosyasını verir                      Slide02 s.29-33
 * İLİŞKİ : DosyaDeposu (dosyaları verir), AcilServisYonetimi.yedekAl() çağırır.
 * NEDEN  : Klasör adında ":" kullanılmadı; Windows dosya adlarında ":" işaretine izin vermez.
 *          Aynı saniyede ikinci yedek alınırsa ada "-2", "-3" eklenir; yoksa ikinci yedek
 *          birincinin üzerine yazılırdı.
 */
public class VeriYedekleyici {

    /** Yedek klasörlerinin toplandığı alt klasörün adı. */
    public static final String YEDEK_KLASORU_ADI = "yedekler";

    private File veriKlasoru;

    /** En son alınan yedeğin klasörü; henüz yedek alınmadıysa null. */
    private File sonYedekKlasoru;

    /**
     * @param veriKlasoru yedeklenecek dosyaların bulunduğu klasör
     */
    public VeriYedekleyici(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
    }

    /**
     * Verilen depoların dosyalarını yeni bir yedek klasörüne kopyalar.
     * AKIŞ:
     *   1) klasör adı şimdiki zamandan üretilir; o adda klasör varsa sonuna sıra numarası
     *      eklenir, sonra klasör oluşturulur,
     *   2) her deponun dosyası varsa satır satır kopyalanır; henüz oluşmamış dosya atlanır,
     *   3) kopyalanan dosya sayısı döndürülür.
     *
     * @param depolar dosyaları yedeklenecek depolar
     * @return kopyalanan dosya sayısı
     * @throws VeriDosyasiHatasi yedek klasörü oluşturulamazsa ya da bir dosya kopyalanamazsa
     */
    public int yedekle(DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        File yedeklerKlasoru = new File(veriKlasoru, YEDEK_KLASORU_ADI);
        String ad = klasorAdiUret(new Date());
        File yedekKlasoru = new File(yedeklerKlasoru, ad);
        // Aynı adda klasör varsa (aynı saniyede ikinci yedek) boş bir ad bulunana kadar denenir.
        int sira = 2;
        while (yedekKlasoru.exists()) {
            yedekKlasoru = new File(yedeklerKlasoru, ad + "-" + sira);
            sira++;
        }
        if (!yedekKlasoru.mkdirs()) {
            throw new VeriDosyasiHatasi(yedekKlasoru.getName(), "yedek klasörü oluşturulamadı", null);
        }
        int kopyalanan = 0;
        for (int i = 0; i < depolar.length; i++) {
            File kaynak = depolar[i].getDosya();
            if (kaynak.exists()) {
                dosyaKopyala(kaynak, new File(yedekKlasoru, kaynak.getName()));
                kopyalanan++;
            }
        }
        sonYedekKlasoru = yedekKlasoru;
        return kopyalanan;
    }

    /** @return en son alınan yedeğin klasörü; henüz yedek alınmadıysa null */
    public File getSonYedekKlasoru() {
        return sonYedekKlasoru;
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
     * Yedek klasörünün adını üretir.
     *
     * @param zaman yedeğin alındığı an
     * @return ör. "yedek-2026-12-08_14-05-09"
     */
    private static String klasorAdiUret(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return "yedek-" + takvim.get(Calendar.YEAR)
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.MONTH) + 1)
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.DAY_OF_MONTH))
                + "_" + IslemGunlugu.ikiHane(takvim.get(Calendar.HOUR_OF_DAY))
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.MINUTE))
                + "-" + IslemGunlugu.ikiHane(takvim.get(Calendar.SECOND));
    }
}
