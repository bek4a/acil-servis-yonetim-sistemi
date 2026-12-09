package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;

/*
 * DOSYA  : IkiAsamaliKayit.java
 * GÖREVİ : Birden çok veri dosyasını "ya hepsi ya hiçbiri" kuralıyla kaydeder. Kayıt yarıda
 *          kalırsa (disk dolu, dosya kilitli, program çöktü) diskte ya hepsinin eski hali ya
 *          da hepsinin yeni hali bulunur; biri eski biri yeni karışık bir durum kalmaz.
 * KAVRAM : File sınıfı -> exists, delete, renameTo; her adımın true/false sonucuna bakılır
 *                                                                  Slide03 s.43-46
 * KAVRAM : PrintWriter, try-with-resources ve Scanner (onay dosyası)  Slide03 s.48-50
 * KAVRAM : Yakala ya da bildir; yakalayıp temizledikten sonra aynı istisnayı yeniden atma
 *          (throw ex)                                              Slide03 s.20-21, s.23
 * KAVRAM : ArrayList ve nesne dizisi                               Slide01 s.81-88, s.70-73
 * İLİŞKİ : DosyaDeposu (yeniDosyayaYaz, getDosya, getYeniDosya, getEskiDosya);
 *          yonetim.VeriDosyalari.kaydet altı depoyu birlikte, DosyaDeposu.satirlariYaz
 *          tek depoyu bununla kaydeder; veriyiYukle açılışta yarimKalaniTamamla'yı çağırır.
 *
 * AKIŞ (tamamla):
 *   1) 1. aşama: her depo "<ad>.yeni" dosyasını yazar. Biri bile yazılamazsa bütün .yeni
 *      dosyaları silinir; asıl dosyalara hiç dokunulmamıştır.
 *   2) Onay: hepsi eksiksiz yazılınca "kayit.onay" dosyası yazılır. Bu dosya "bütün .yeni
 *      dosyalar tamdır" demektir; kaydın geri dönüşsüz noktası budur.
 *   3) 2. aşama: her dosya için önce eski dosya "<ad>.eski" adına taşınır, sonra "<ad>.yeni"
 *      asıl adı alır. NEDEN: File.renameTo Windows'ta hedef dosya varken başarısız olur;
 *      bu yüzden eski dosya önce kenara alınır. Bir adım başarısız olursa yerine konmuş
 *      dosyalar geri alınır (yeni dosya .yeni adına, eski dosya asıl adına döner).
 *   4) Temizlik: .eski dosyalar, en son da onay dosyası silinir. Bu aşamada bir silme
 *      başarısız olursa kayıt YİNE DE başarılıdır (yeni dosyalar yerindedir): yalnızca
 *      konsola yazılır, istisna atılmaz. Kalan dosyayı bir sonraki açılış zararsızca temizler.
 * TEK DOSYA: DosyaDeposu.satirlariYaz tek bir dosyayı onaysız kaydeder (yapıcıda onayli =
 *   false). Tek dosyada geri dönüşsüz nokta ".yeni"nin asıl adı almasıdır; onaya gerek
 *   yoktur. Böylece tek dosyalık kayıt (ör. tarayıcıda işlem günlüğü) "kayit.onay"a hiç
 *   dokunmaz ve çok dosyalı bir kayıttan kalmış onayı silemez.
 *
 * KURAL (açılışta yarım kalan kayıt, yarimKalaniTamamla):
 *   - Onay dosyası VARSA: onayda adı yazan dosyaların .yeni'si tamdır, kayıt ileri doğru
 *     bitirilir: bu depolarda asıl dosya .eski adına taşınır, .yeni asıl adı alır. Onayda
 *     adı olmayan bir deponun .yeni'si o kayda ait değildir, silinir. Sonra onay dosyası
 *     silinir.
 *   - Onay dosyası YOKSA: .yeni dosyalar yarım olabilir, silinir.
 *   - İki durumda da .eski için aynı kural: asıl dosyası olmayan depoda .eski asıl adına
 *     geri adlandırılır (verinin tek kopyası odur, silinmez); asıl dosyası varsa .eski
 *     silinir (asıl dosya geçerli kayıttır).
 * SINIR  : 2. aşamada hem bir adım hem de geri alma başarısız olursa (disk tümüyle bozulduysa)
 *          onay dosyası yerinde bırakılır; bir sonraki açılışta kayıt ileri doğru bitirilir.
 */
public class IkiAsamaliKayit {

    /** Kaydın ilk aşamasında yazılan dosyaların eki. */
    public static final String YENI_EKI = ".yeni";
    /** Kaydın ikinci aşamasında eski dosyaların kısa süre taşındığı ek. */
    public static final String ESKI_EKI = ".eski";
    /** Bütün .yeni dosyalar tam yazılınca oluşturulan onay dosyasının adı. */
    public static final String ONAY_DOSYASI_ADI = "kayit.onay";

    /** Onay dosyası; tek dosyalık (onaysız) kayıtta null. */
    private File onay;
    private ArrayList<DosyaDeposu> depolar = new ArrayList<DosyaDeposu>();
    /** depolar listesindeki aynı sıradaki deponun yazılacak satırları. */
    private ArrayList<ArrayList<String>> icerikler = new ArrayList<ArrayList<String>>();

    /**
     * Birden çok dosyayı onay dosyasıyla kaydeden nesne kurar.
     *
     * @param veriKlasoru veri dosyalarının (ve onay dosyasının) klasörü
     */
    public IkiAsamaliKayit(File veriKlasoru) {
        this(veriKlasoru, true);
    }

    /**
     * Aşırı yüklü yapıcı (Slide01 s.62-66).
     *
     * @param veriKlasoru veri dosyalarının klasörü
     * @param onayli      true ise "kayit.onay" yazılır (birden çok dosya); false ise yazılmaz
     *                    (tek dosya; bkz. dosya başı TEK DOSYA)
     */
    public IkiAsamaliKayit(File veriKlasoru, boolean onayli) {
        if (onayli) {
            this.onay = new File(veriKlasoru, ONAY_DOSYASI_ADI);
        }
    }

    /**
     * Kayda bir depo ve onun dosyasına yazılacak satırları ekler; henüz hiçbir şey yazılmaz.
     *
     * @param depo     dosyası yazılacak depo
     * @param satirlar dosyaya yazılacak kayıt satırları (başlık hariç)
     */
    public void ekle(DosyaDeposu depo, ArrayList<String> satirlar) {
        depolar.add(depo);
        icerikler.add(satirlar);
    }

    /**
     * Eklenen bütün dosyaları "ya hepsi ya hiçbiri" kuralıyla kaydeder (bkz. dosya başındaki AKIŞ).
     *
     * @throws VeriDosyasiHatasi bir dosya yazılamaz ya da yerine konamazsa; bu durumda diskteki
     *                           asıl dosyalar kayıttan önceki halindedir
     */
    public void tamamla() throws VeriDosyasiHatasi {
        // Önceki bir kayıttan kalmış onay dosyası, yarım .yeni dosyalarını "tam" gösterirdi.
        if (onay != null && onay.exists() && !onay.delete()) {
            throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "eski onay dosyası silinemedi", null);
        }
        try {
            for (int i = 0; i < depolar.size(); i++) {
                depolar.get(i).yeniDosyayaYaz(icerikler.get(i));
            }
            if (onay != null) {
                onayDosyasiniYaz();
            }
        }
        catch (VeriDosyasiHatasi ex) {
            yeniDosyalariSil();
            onayiSil();
            throw ex;
        }
        ikinciAsama();
        // Buradan sonra kayıt başarılıdır: temizlikteki bir hata istisna sayılmaz (bkz. AKIŞ 4).
        for (int i = 0; i < depolar.size(); i++) {
            File eski = depolar.get(i).getEskiDosya();
            if (eski.exists() && !eski.delete()) {
                System.out.println("Eski kopya silinemedi: " + eski.getName());
            }
        }
        onayiSil();
    }

    /** Onay dosyası varsa siler; silinemezse yalnızca konsola yazar (bkz. AKIŞ 4). */
    private void onayiSil() {
        if (onay != null && onay.exists() && !onay.delete()) {
            System.out.println("Onay dosyası silinemedi (bir sonraki açılış temizler): " + onay.getName());
        }
    }

    /**
     * 2. aşama: yeni dosyaları sırayla yerine koyar; bir adım başarısız olursa o ana kadar
     * yerine konanları geri alır. Geri alma tam başarılı olursa .yeni dosyalar ve onay silinir;
     * değilse onay yerinde kalır, bir sonraki açılış kaydı ileri bitirir (bkz. SINIR).
     *
     * @throws VeriDosyasiHatasi bir dosya yerine konamazsa
     */
    private void ikinciAsama() throws VeriDosyasiHatasi {
        boolean[] eskiVardi = new boolean[depolar.size()];
        int yerlesen = 0;
        try {
            for (int i = 0; i < depolar.size(); i++) {
                eskiVardi[i] = depolar.get(i).getDosya().exists();
                yerineKoy(depolar.get(i), eskiVardi[i]);
                yerlesen++;
            }
        }
        catch (VeriDosyasiHatasi ex) {
            if (geriAl(yerlesen, eskiVardi)) {
                yeniDosyalariSil();
                onayiSil();
            }
            throw ex;
        }
    }

    /**
     * Tek dosyanın yeni halini yerine koyar: eski dosya .eski adına, .yeni asıl ada.
     *
     * @param depo      dosyası yerine konacak depo
     * @param eskiVardi asıl dosya şu an varsa true (ilk kayıtta yoktur)
     * @throws VeriDosyasiHatasi adımlardan biri başarısız olursa (bu dosya eski haline döner)
     */
    private static void yerineKoy(DosyaDeposu depo, boolean eskiVardi) throws VeriDosyasiHatasi {
        File asil = depo.getDosya();
        File yeni = depo.getYeniDosya();
        File eski = depo.getEskiDosya();
        if (eski.exists() && !eski.delete()) {
            throw new VeriDosyasiHatasi(eski.getName(), "önceden kalmış eski kopya silinemedi", null);
        }
        // renameTo başarılıysa true döner; sonucuna bakılmazsa başarısızlık fark edilmezdi.
        if (eskiVardi && !asil.renameTo(eski)) {
            throw new VeriDosyasiHatasi(asil.getName(), "kenara alınamadı (.eski)", null);
        }
        if (!yeni.renameTo(asil)) {
            // Geri koymanın sonucu da denetlenir; başarısızsa asıl dosya yoktur, .eski'dedir.
            if (eskiVardi && !eski.renameTo(asil)) {
                throw new VeriDosyasiHatasi(yeni.getName(), "asıl dosyanın yerine konamadı ve eski dosya geri "
                        + "konamadı (.eski adında duruyor)", null);
            }
            throw new VeriDosyasiHatasi(yeni.getName(), "asıl dosyanın yerine konamadı", null);
        }
    }

    /**
     * Yerine konmuş ilk "adet" dosyayı eski haline döndürür (sondan başa).
     *
     * @param adet      yerine konmuş dosya sayısı (başarısız olan dosyanın sırası da budur)
     * @param eskiVardi her depo için asıl dosyanın kayıttan önce var olup olmadığı
     * @return bütün adımlar başarılı olduysa ve başarısız olan dosya da eski haline döndüyse true
     */
    private boolean geriAl(int adet, boolean[] eskiVardi) {
        boolean hepsiTamam = true;
        // Başarısız olan dosyanın asıl dosyası kayıttan önce vardıysa şimdi de olmalı; yoksa
        // yerineKoy onu geri koyamamıştır (eski kopya .eski adında kaldı).
        if (adet < depolar.size() && eskiVardi[adet] && !depolar.get(adet).getDosya().exists()) {
            hepsiTamam = false;
        }
        for (int i = adet - 1; i >= 0; i--) {
            DosyaDeposu depo = depolar.get(i);
            // Yeni dosya .yeni adına döner; geri alma yarıda kalırsa ileri doğru bitirilebilsin.
            if (!depo.getDosya().renameTo(depo.getYeniDosya())) {
                hepsiTamam = false;
            }
            else if (eskiVardi[i] && !depo.getEskiDosya().renameTo(depo.getDosya())) {
                hepsiTamam = false;
            }
        }
        return hepsiTamam;
    }

    /** Bu kayda eklenmiş depoların .yeni dosyalarını siler (silinemeyen konsola yazılır). */
    private void yeniDosyalariSil() {
        for (int i = 0; i < depolar.size(); i++) {
            File yeni = depolar.get(i).getYeniDosya();
            if (yeni.exists() && !yeni.delete()) {
                System.out.println("Yarım kalan yeni dosya silinemedi: " + yeni.getName());
            }
        }
    }

    /**
     * Onay dosyasını yazar: içinde yalnızca zaman ve kaydın kapsadığı dosyaların adları vardır
     * (açılıştaki KURAL yalnızca bu adları ileri bitirir).
     *
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    private void onayDosyasiniYaz() throws VeriDosyasiHatasi {
        // SLAYT DIŞI: kodlama parametreli yapıcı ve checkError (bkz. DosyaDeposu.yeniDosyayaYaz):
        // Windows'un varsayılan kodlaması UTF-8 değildir; PrintWriter yazma hatasında istisna atmaz,
        // hatayı yalnızca checkError() bildirir.
        try (PrintWriter yazici = new PrintWriter(onay, "UTF-8")) {
            yazici.println("# Bütün .yeni dosyalar tam yazıldı: " + IslemGunlugu.zamanMetni(new Date()));
            for (int i = 0; i < depolar.size(); i++) {
                yazici.println(depolar.get(i).dosyaAdi());
            }
            if (yazici.checkError()) {
                throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "onay dosyasına yazılamadı", null);
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "onay dosyası açılamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "UTF-8 kodlaması desteklenmiyor", ex);
        }
    }

    // ================================================================== açılışta kurtarma

    /**
     * Önceki çalıştırmadan yarım kalmış bir kayıt varsa onu dosya başındaki KURAL'a göre
     * tamamlar ya da temizler. Yalnızca yazmak için açılan program çağırır (pano çağırmaz).
     *
     * @param veriKlasoru veri klasörü
     * @param depolar     klasördeki bütün depolar
     * @return ne yapıldığını anlatan cümle; yarım kalan kayıt yoksa null
     * @throws VeriDosyasiHatasi bir dosya yerine konamaz, geri adlandırılamaz ya da onay
     *                           dosyası silinemezse (yükleme durur, dosyalar elle incelenmeli)
     */
    public static String yarimKalaniTamamla(File veriKlasoru, DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        File onay = new File(veriKlasoru, ONAY_DOSYASI_ADI);
        boolean yarimVar = onay.exists();
        for (int i = 0; i < depolar.length; i++) {
            if (depolar[i].getYeniDosya().exists() || depolar[i].getEskiDosya().exists()) {
                yarimVar = true;
            }
        }
        if (!yarimVar) {
            return null;
        }
        if (onay.exists()) {
            int tamamlanan = ileriTamamla(depolar, onaydakiAdlar(onay));
            if (!onay.delete()) {
                throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "yarım kayıt tamamlandı ama onay dosyası silinemedi",
                        null);
            }
            return "Yarım kalan kayıt bulundu (onay dosyası vardı): yeni dosyalar yerine kondu ("
                    + tamamlanan + " dosya)";
        }
        return "Yarım kalan kayıt bulundu (onay dosyası yoktu): " + geriTemizle(depolar);
    }

    /**
     * Onay dosyasındaki dosya adlarını okur ("#" ile başlayan başlık satırı atlanır).
     *
     * @param onay onay dosyası
     * @return onayda yazan dosya adları
     * @throws VeriDosyasiHatasi onay dosyası okunamazsa
     */
    private static ArrayList<String> onaydakiAdlar(File onay) throws VeriDosyasiHatasi {
        ArrayList<String> adlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(onay, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (!satir.isEmpty() && !satir.startsWith(DosyaDeposu.BASLIK_ISARETI)) {
                    adlar.add(satir);
                }
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "onay dosyası okunamadı", ex);
        }
        return adlar;
    }

    /**
     * Onay dosyası varken: adı onayda yazan ve .yeni dosyası olan depoda yeni dosyayı yerine
     * koyar; adı onayda olmayan deponun .yeni'sini siler; sonra .eski kuralını uygular.
     *
     * @param depolar klasördeki depolar
     * @param adlar   onay dosyasında yazan dosya adları
     * @return yerine konan dosya sayısı
     * @throws VeriDosyasiHatasi bir dosya yerine konamazsa
     */
    private static int ileriTamamla(DosyaDeposu[] depolar, ArrayList<String> adlar) throws VeriDosyasiHatasi {
        int tamamlanan = 0;
        for (int i = 0; i < depolar.length; i++) {
            File yeni = depolar[i].getYeniDosya();
            if (yeni.exists() && adlar.contains(depolar[i].dosyaAdi())) {
                yerineKoy(depolar[i], depolar[i].getDosya().exists());
                tamamlanan++;
            }
            else if (yeni.exists() && !yeni.delete()) {
                System.out.println("Bu kayda ait olmayan yeni dosya silinemedi: " + yeni.getName());
            }
        }
        for (int i = 0; i < depolar.length; i++) {
            eskiKopyayiCoz(depolar[i]);
        }
        return tamamlanan;
    }

    /**
     * Bir deponun kalmış .eski dosyasını çözer: asıl dosya yoksa .eski asıl adına geri
     * adlandırılır (verinin tek kopyası odur); asıl dosya varsa .eski silinir.
     *
     * @param depo incelenen depo
     * @return .eski asıl adına geri konduysa true
     * @throws VeriDosyasiHatasi asıl dosyası olmayan deponun .eski dosyası geri adlandırılamazsa
     */
    private static boolean eskiKopyayiCoz(DosyaDeposu depo) throws VeriDosyasiHatasi {
        File eski = depo.getEskiDosya();
        File asil = depo.getDosya();
        if (eski.exists() && !asil.exists()) {
            if (!eski.renameTo(asil)) {
                throw new VeriDosyasiHatasi(eski.getName(), "asıl adına geri adlandırılamadı", null);
            }
            return true;
        }
        if (eski.exists() && !eski.delete()) {
            System.out.println("Eski kopya silinemedi: " + eski.getName());
        }
        return false;
    }

    /**
     * Onay dosyası yokken: yarım .yeni dosyaları siler; asıl dosyası olmayan depoda .eski
     * dosyayı geri adlandırır, asıl dosyası olanda siler.
     *
     * @param depolar klasördeki depolar
     * @return ne yapıldığını anlatan metin
     * @throws VeriDosyasiHatasi asıl dosyası olmayan bir deponun .eski dosyası geri adlandırılamazsa
     */
    private static String geriTemizle(DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        int silinenYeni = 0;
        int geriKonan = 0;
        for (int i = 0; i < depolar.length; i++) {
            File yeni = depolar[i].getYeniDosya();
            if (yeni.exists()) {
                if (yeni.delete()) {
                    silinenYeni++;
                }
                else {
                    System.out.println("Yarım kalan yeni dosya silinemedi: " + yeni.getName());
                }
            }
            if (eskiKopyayiCoz(depolar[i])) {
                geriKonan++;
            }
        }
        return "yarım yeni dosyalar silindi (" + silinenYeni + "), eski kopyalar geri kondu (" + geriKonan + ")";
    }
}
