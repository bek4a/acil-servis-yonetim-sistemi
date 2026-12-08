package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : IkiAsamaliKayit.java
 * GÖREVİ : Birden çok veri dosyasını "ya hepsi ya hiçbiri" kuralıyla kaydeder. Kayıt yarıda
 *          kalırsa (disk dolu, dosya kilitli, program çöktü) diskte ya hepsinin eski hali ya
 *          da hepsinin yeni hali bulunur; biri eski biri yeni karışık bir durum kalmaz.
 * KAVRAM : File sınıfı -> exists, delete, renameTo; her adımın true/false sonucuna bakılır
 *                                                                  Slide03 s.43-46
 * KAVRAM : PrintWriter ve try-with-resources                       Slide03 s.48-49
 * KAVRAM : Yakala ya da bildir; yakalayıp temizledikten sonra aynı istisnayı yeniden atma
 *          (throw ex)                                              Slide03 s.20-21, s.23
 * KAVRAM : ArrayList ve nesne dizisi                               Slide01 s.81-88, s.70-73
 * İLİŞKİ : DosyaDeposu (yeniDosyayaYaz, getDosya, getYeniDosya, getEskiDosya);
 *          AcilServisYonetimi.veriyiKaydet altı depoyu birlikte, DosyaDeposu.satirlariYaz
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
 *   4) Temizlik: .eski dosyalar, en son da onay dosyası silinir.
 *
 * KURAL (açılışta yarım kalan kayıt, yarimKalaniTamamla):
 *   - Onay dosyası VARSA: bütün .yeni dosyalar tamdır, kayıt ileri doğru bitirilir: .yeni
 *     dosyası olan her depoda asıl dosya .eski adına taşınır, .yeni asıl adı alır; sonra
 *     .eski dosyalar ve onay dosyası silinir.
 *   - Onay dosyası YOKSA: .yeni dosyalar yarım olabilir, silinir. Asıl dosyası olmayan bir
 *     depoda .eski varsa geri adlandırılır; asıl dosyası varsa .eski silinir (asıl dosya
 *     geçerli kayıttır).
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

    private File veriKlasoru;
    private ArrayList<DosyaDeposu> depolar = new ArrayList<DosyaDeposu>();
    /** depolar listesindeki aynı sıradaki deponun yazılacak satırları. */
    private ArrayList<ArrayList<String>> icerikler = new ArrayList<ArrayList<String>>();

    /**
     * @param veriKlasoru veri dosyalarının (ve onay dosyasının) klasörü
     */
    public IkiAsamaliKayit(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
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
        File onay = new File(veriKlasoru, ONAY_DOSYASI_ADI);
        // Önceki bir kayıttan kalmış onay dosyası, yarım .yeni dosyalarını "tam" gösterirdi.
        if (onay.exists() && !onay.delete()) {
            throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "eski onay dosyası silinemedi", null);
        }
        try {
            for (int i = 0; i < depolar.size(); i++) {
                depolar.get(i).yeniDosyayaYaz(icerikler.get(i));
            }
            onayDosyasiniYaz(onay);
        }
        catch (VeriDosyasiHatasi ex) {
            yeniDosyalariSil();
            onay.delete();
            throw ex;
        }
        ikinciAsama(onay);
        for (int i = 0; i < depolar.size(); i++) {
            File eski = depolar.get(i).getEskiDosya();
            if (eski.exists() && !eski.delete()) {
                // Kayıt tamamlandı; kalan .eski dosyayı bir sonraki açılış siler (bkz. KURAL).
                System.out.println("Eski kopya silinemedi: " + eski.getName());
            }
        }
        if (!onay.delete()) {
            throw new VeriDosyasiHatasi(ONAY_DOSYASI_ADI, "kayıt yapıldı ama onay dosyası silinemedi", null);
        }
    }

    /**
     * 2. aşama: yeni dosyaları sırayla yerine koyar; bir adım başarısız olursa o ana kadar
     * yerine konanları geri alır.
     *
     * @param onay onay dosyası (geri alma başarılı olursa silinir)
     * @throws VeriDosyasiHatasi bir dosya yerine konamazsa
     */
    private void ikinciAsama(File onay) throws VeriDosyasiHatasi {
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
                onay.delete();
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
            if (eskiVardi) {
                eski.renameTo(asil);
            }
            throw new VeriDosyasiHatasi(yeni.getName(), "asıl dosyanın yerine konamadı", null);
        }
    }

    /**
     * Yerine konmuş ilk "adet" dosyayı eski haline döndürür (sondan başa).
     *
     * @param adet      yerine konmuş dosya sayısı
     * @param eskiVardi her depo için asıl dosyanın kayıttan önce var olup olmadığı
     * @return bütün adımlar başarılı olduysa true
     */
    private boolean geriAl(int adet, boolean[] eskiVardi) {
        boolean hepsiTamam = true;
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
     * Onay dosyasını yazar: içinde yalnızca zaman ve kaydın kapsadığı dosyaların adları vardır.
     *
     * @param onay yazılacak dosya
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    private void onayDosyasiniYaz(File onay) throws VeriDosyasiHatasi {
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
            int tamamlanan = ileriTamamla(depolar);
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
     * Onay dosyası varken: .yeni dosyası olan her depoda yeni dosyayı yerine koyar, sonra
     * .eski dosyaları siler.
     *
     * @param depolar klasördeki depolar
     * @return yerine konan dosya sayısı
     * @throws VeriDosyasiHatasi bir dosya yerine konamazsa
     */
    private static int ileriTamamla(DosyaDeposu[] depolar) throws VeriDosyasiHatasi {
        int tamamlanan = 0;
        for (int i = 0; i < depolar.length; i++) {
            if (depolar[i].getYeniDosya().exists()) {
                yerineKoy(depolar[i], depolar[i].getDosya().exists());
                tamamlanan++;
            }
        }
        for (int i = 0; i < depolar.length; i++) {
            File eski = depolar[i].getEskiDosya();
            if (eski.exists() && !eski.delete()) {
                System.out.println("Eski kopya silinemedi: " + eski.getName());
            }
        }
        return tamamlanan;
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
            File eski = depolar[i].getEskiDosya();
            File asil = depolar[i].getDosya();
            if (eski.exists() && !asil.exists()) {
                if (!eski.renameTo(asil)) {
                    throw new VeriDosyasiHatasi(eski.getName(), "asıl adına geri adlandırılamadı", null);
                }
                geriKonan++;
            }
            else if (eski.exists() && !eski.delete()) {
                System.out.println("Eski kopya silinemedi: " + eski.getName());
            }
        }
        return "yarım yeni dosyalar silindi (" + silinenYeni + "), eski kopyalar geri kondu (" + geriKonan + ")";
    }
}
