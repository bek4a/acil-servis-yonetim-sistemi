package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.model.Kaydedilebilir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Random;
import java.util.Scanner;

/*
 * DOSYA  : VeriKilidi.java
 * GÖREVİ : Aynı veri klasörüne iki programın aynı anda YAZMASINI önler. Yazmak için açan
 *          program klasöre küçük bir kilit dosyası koyar (kim, ne zaman); ikinci yazıcı taze
 *          bir kilit görürse açılmaz. Program düzgün kapanınca kilidi kaldırır.
 *          Dosya: veri.kilit   Satır: kimlik;kullanıcı;zaman(ms)
 * KAVRAM : File sınıfı -> exists, delete, getName                  Slide03 s.43-46
 * KAVRAM : File.canRead / canWrite -> kilitten önce veri klasörünün izinlerine bakılır  Slide03 s.44-45
 * KAVRAM : PrintWriter ile yazma, Scanner ile okuma, try-with-resources  Slide03 s.48-50
 * KAVRAM : Random -> her nesneye kendine özgü bir kimlik            Slide01 s.38-39
 * KAVRAM : Özel istisna -> VeriKilitliHatasi                       Slide03 s.40-41
 * İLİŞKİ : yonetim.VeriDosyalari (AcilServisYonetimi adına: veriyiYukle kilidi alır, her kayıt
 *          ve geri yükleme önce denetler sonra yeniler, kapat bırakır); VeriKilitliHatasi.
 *          Bekleme panosunun normal kipi (KlasorKaynagi) kilide hiç bakmaz: yalnızca okur.
 * KURAL  : Kilit, içindeki zaman ESKIME_SAATI saatten eskiyse ya da şüpheli biçimde ilerideyse
 *          (bkz. NEDEN) "eski" sayılır. Sahibi her
 *          başarılı kayıttan sonra zamanı yeniler; program çöktüyse zaman ilerlemez ve kilit
 *          zamanla eskir. Eski kilit kendiliğinden ALINMAZ; kullanıcı açıkça devralmayı seçer
 *          (veriyiYukle(true)). Taze kilit hiçbir zaman devralınamaz.
 * NEDEN  : ESKIME_SAATI = 8 bir vardiyanın süresi olarak seçildi (proje varsayımı): çalışan
 *          bir acil serviste program sık kaydeder; sekiz saat hiç kayıt yapmayan kilit büyük
 *          olasılıkla çökmüş bir programdan kalmıştır. Yine de karar kullanıcınındır.
 * NEDEN  : Kilidin zamanı şimdiden GELECEK_PAYI_DAKIKA dakikadan fazla ilerideyse (iki bilgisayarın
 *          saati farklı ya da saat geri alınmış) geçen süre eksi çıkar ve kilit hiçbir zaman
 *          eskimezdi; yalnızca elle silinerek açılabilirdi. Böyle bir kilit "şüpheli" sayılır ve
 *          eski kilit gibi açıkça devralınabilir. Beş dakikalık pay (proje varsayımı) küçük saat
 *          farklarının taze bir kilidi devralınabilir göstermesini önler.
 * NEDEN  : Kilit devralındıktan sonra eski sahibi hâlâ açıksa onun bir sonraki kaydı denetle()
 *          yüzünden reddedilir; iki program birbirinin kaydını silmez.
 */
public class VeriKilidi {

    /** Kilit dosyasının adı. */
    public static final String DOSYA_ADI = "veri.kilit";

    /** Bu kadar saat yenilenmeyen kilit eski sayılır (proje varsayımı, bkz. NEDEN). */
    public static final int ESKIME_SAATI = 8;

    /** Zamanı şimdiden bu kadar dakikadan fazla ileride olan kilit şüpheli (devralınabilir) sayılır (proje varsayımı). */
    public static final int GELECEK_PAYI_DAKIKA = 5;

    /** Kilit dosyasının başlık satırı. */
    private static final String BASLIK = "# kimlik;kullanici;zaman";

    private File dosya;
    /** Bu nesneye özgü rastgele kimlik; dosyadaki kimlik bununla aynıysa kilit bizimdir. */
    private String kimlik;
    /** Kilit bu nesnedeyse true. */
    private boolean bende;

    /**
     * @param veriKlasoru kilidin konacağı veri klasörü
     */
    public VeriKilidi(File veriKlasoru) {
        this.dosya = new File(veriKlasoru, DOSYA_ADI);
        // Rastgele bir sayı metne çevrilir (Slide01 s.38-39); iki programın aynı sayıyı tutması
        // milyarda bir olasılıktır.
        this.kimlik = String.valueOf(new Random().nextInt(1000000000));
    }

    /**
     * Kilidi alır.
     * AKIŞ:
     *   1) kilit dosyası varsa okunur; kimlik bizimse zamanı yenilenir ve iş biter,
     *   2) başkasınınsa: taze ise VeriKilitliHatasi; eski ve devral istenmemişse yine
     *      VeriKilitliHatasi (eski=true); eski ve devral istenmişse dosya silinir,
     *   3) yeni kilit dosyası oluşturulur ve içine kimlik, kullanıcı, zaman yazılır.
     *
     * @param eskiyiDevral true ise eski bir kilit devralınır (taze kilit asla)
     * @return eski kilit devralındıysa bunu anlatan cümle; devralma olmadıysa null
     * @throws VeriKilitliHatasi kilit başkasındaysa (taze ya da devralınmamış eski)
     * @throws VeriDosyasiHatasi kilit dosyası oluşturulamaz, silinemez ya da yazılamazsa
     */
    public String al(boolean eskiyiDevral) throws VeriDosyasiHatasi {
        String devralmaMesaji = null;
        if (dosya.exists()) {
            String[] alan = oku();
            if (alan[0].equals(kimlik)) {
                yaz();
                bende = true;
                return null;
            }
            Date zaman = new Date(Long.parseLong(alan[2]));
            boolean eski = eskiMi(zaman);
            if (!eski || !eskiyiDevral) {
                throw kilitliHatasi(alan[1], zaman, eski);
            }
            if (!dosya.delete()) {
                throw new VeriDosyasiHatasi(DOSYA_ADI, "eski kilit dosyası silinemedi", null);
            }
            devralmaMesaji = "Eski veri kilidi devralındı (sahibi: " + alan[1] + ", son işlem: "
                    + IslemGunlugu.zamanMetni(zaman) + ")";
        }
        yeniKilitOlustur();
        return devralmaMesaji;
    }

    /**
     * Kilit dosyasını yoktan oluşturur ve içeriğini yazar.
     *
     * @throws VeriKilitliHatasi tam o anda başka bir program da kilit oluşturduysa
     * @throws VeriDosyasiHatasi klasör ya da dosya oluşturulamazsa
     */
    private void yeniKilitOlustur() throws VeriDosyasiHatasi {
        File klasor = dosya.getParentFile();
        if (klasor != null && !klasor.exists() && !klasor.mkdirs()) {
            throw new VeriDosyasiHatasi(DOSYA_ADI, "veri klasörü oluşturulamadı ("
                    + klasor.getAbsolutePath() + "); bu klasöre yazma izni olmayabilir", null);
        }
        if (klasor != null && izinEksigi(klasor) != null) {
            throw new VeriDosyasiHatasi(DOSYA_ADI, izinEksigi(klasor), null);
        }
        try {
            // SLAYT DIŞI: File.createNewFile. "exists() ile bak, sonra oluştur" iki ayrı adımdır;
            // arada başka bir program da oluşturabilir. createNewFile ikisini tek adımda yapar:
            // dosya yoksa oluşturup true, varsa false döndürür.
            if (!dosya.createNewFile()) {
                throw kilitliHatasi("bilinmiyor", new Date(), false);
            }
        }
        catch (IOException ex) {
            throw new VeriDosyasiHatasi(DOSYA_ADI, "kilit dosyası oluşturulamadı ("
                    + dosya.getAbsolutePath() + "); veri klasörüne yazma izni olmayabilir", ex);
        }
        yaz();
        bende = true;
    }

    /**
     * Veri klasörünün okuma ve yazma iznine bakar (File.canRead, File.canWrite; Slide03 s.44-45).
     * Böylece "veri klasörüne yazılamıyor" mesajı "izin olmayabilir" diye tahmin etmek yerine
     * hangi iznin eksik olduğunu söyler.
     * NEDEN: canWrite izni her sistemde göremez (Windows'ta klasörde çoğu zaman yalnızca "salt
     * okunur" işaretine bakar, Linux'ta yönetici her yere yazabilir); o durumda createNewFile'ın
     * hatası yine yakalanır. Bu denetim onun yerine geçmez, ondan önce gelir.
     *
     * @param klasor veri klasörü
     * @return eksik izni anlatan metin; iki izin de varsa null
     */
    public static String izinEksigi(File klasor) {
        boolean okunur = klasor.canRead();
        boolean yazilir = klasor.canWrite();
        if (okunur && yazilir) {
            return null;
        }
        String eksik = "yazma";
        if (!okunur && !yazilir) {
            eksik = "okuma ve yazma";
        }
        else if (!okunur) {
            eksik = "okuma";
        }
        return "veri klasöründe " + eksik + " izni yok (" + klasor.getAbsolutePath() + ")";
    }

    /**
     * Kilidin hâlâ bu nesnede olduğunu denetler; her kayıttan ÖNCE çağrılır.
     *
     * @throws VeriKilitliHatasi kilit hiç alınmadıysa, bırakıldıysa, silindiyse ya da başka bir
     *                           program devraldıysa
     */
    public void denetle() throws VeriKilitliHatasi {
        if (!bende) {
            throw new VeriKilitliHatasi(DOSYA_ADI, "veri yazmak için açılmadı ya da kapatıldı; kayıt yapılmadı",
                    "bu program", null, false);
        }
        if (!dosya.exists() || !oku()[0].equals(kimlik)) {
            bende = false;
            throw new VeriKilitliHatasi(DOSYA_ADI, "veri kilidi artık bu programda değil (başka bir program "
                    + "devraldı ya da kilit dosyası silindi); kayıt yapılmadı", "bilinmiyor", null, false);
        }
    }

    /**
     * Kilidin zamanını şimdiye çeker; her başarılı kayıttan SONRA çağrılır. Veriler zaten
     * kaydedildiği için istisna atmaz: yenilenemezse yalnızca konsola yazar.
     *
     * @return yenilendiyse true
     */
    public boolean yenile() {
        try {
            yaz();
            return true;
        }
        catch (VeriDosyasiHatasi ex) {
            System.out.println("Veri kilidi yenilenemedi: " + ex.getMessage());
            return false;
        }
    }

    /** Kilit bu nesnedeyse dosyayı siler. Kilit bizde değilse (başkası devraldıysa) dokunmaz. */
    public void birak() {
        if (bende && dosya.exists() && oku()[0].equals(kimlik)) {
            if (!dosya.delete()) {
                System.out.println("Veri kilidi silinemedi: " + dosya.getAbsolutePath());
            }
        }
        bende = false;
    }

    /** @return kilit bu nesnedeyse true */
    public boolean isBende() {
        return bende;
    }

    /** @return kilit dosyası */
    public File getDosya() {
        return dosya;
    }

    /**
     * @param zaman kilidin son yenilendiği an
     * @return zaman ESKIME_SAATI saatten eskiyse ya da şimdiden GELECEK_PAYI_DAKIKA dakikadan
     *         fazla ilerideyse (şüpheli kilit, bkz. NEDEN) true
     */
    private static boolean eskiMi(Date zaman) {
        long gecenMilisaniye = new Date().getTime() - zaman.getTime();
        if (gecenMilisaniye < -GELECEK_PAYI_DAKIKA * 60000L) {
            return true;
        }
        return gecenMilisaniye > ESKIME_SAATI * 3600000L;
    }

    /**
     * Kilit dosyasındaki tek satırı okur. Dosya okunamıyor ya da satır bozuksa (ör. program
     * dosyayı yazarken çöktü) kimlik boş, kullanıcı "bilinmiyor" ve zaman dosyanın son
     * değiştirilme zamanı sayılır; böyle bir kilit de zamanla eskir.
     *
     * @return {kimlik, kullanıcı, zaman(ms)}
     */
    private String[] oku() {
        // lastModified(): dosyanın son değiştirilme zamanı, ms (Slide03 s.44-46).
        String[] alan = {"", "bilinmiyor", String.valueOf(dosya.lastModified())};
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                String[] parca = satir.split(Kaydedilebilir.AYRAC, -1);
                if (!satir.startsWith(DosyaDeposu.BASLIK_ISARETI) && parca.length == 3) {
                    // Zamanın sayı olduğu şimdi denetlenir; sonra Long.parseLong hata vermesin.
                    Long.parseLong(parca[2]);
                    alan = parca;
                }
            }
        }
        catch (FileNotFoundException ex) {
            // Dosya bu arada silindiyse varsayılan değerler kalır.
        }
        catch (NumberFormatException ex) {
            alan[0] = "";
        }
        return alan;
    }

    /**
     * Kilit dosyasını bu nesnenin kimliği, kullanıcı adı ve şimdiki zamanla baştan yazar.
     *
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    private void yaz() throws VeriDosyasiHatasi {
        // SLAYT DIŞI: System.getProperty("user.name") işletim sistemindeki kullanıcı adını verir;
        // kilidi görenin "kim açık tutuyor" sorusunun cevabıdır.
        String kullanici = Kaydedilebilir.temizle(System.getProperty("user.name", "bilinmiyor"));
        // SLAYT DIŞI: kodlama parametreli yapıcı (bkz. DosyaDeposu.yeniDosyayaYaz).
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            yazici.println(BASLIK);
            yazici.println(kimlik + Kaydedilebilir.AYRAC + kullanici + Kaydedilebilir.AYRAC + new Date().getTime());
            // SLAYT DIŞI: checkError(); PrintWriter yazma hatasını yalnızca böyle bildirir.
            if (yazici.checkError()) {
                throw new VeriDosyasiHatasi(DOSYA_ADI, "kilit dosyasına yazılamadı", null);
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(DOSYA_ADI, "kilit dosyası açılamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(DOSYA_ADI, "UTF-8 kodlaması desteklenmiyor", ex);
        }
    }

    /**
     * Kilidin kimde olduğunu anlatan istisnayı hazırlar.
     *
     * @param sahip kilidi tutan kullanıcı
     * @param zaman kilidin son yenilendiği an
     * @param eski  kilit eskiyse true
     * @return atılmaya hazır istisna
     */
    private static VeriKilitliHatasi kilitliHatasi(String sahip, Date zaman, boolean eski) {
        String aciklama = "veri klasörü başka bir programda yazmak için açık (kullanıcı: " + sahip
                + ", son işlem: " + IslemGunlugu.zamanMetni(zaman) + "). Önce o programı kapatın";
        if (eski) {
            aciklama = aciklama + "; kilit " + ESKIME_SAATI + " saatten uzun süredir yenilenmemiş, program "
                    + "çökmüş olabilir. Başka kimsenin kullanmadığından eminseniz kilidi devralabilirsiniz";
        }
        return new VeriKilitliHatasi(DOSYA_ADI, aciklama, sahip, zaman, eski);
    }
}
