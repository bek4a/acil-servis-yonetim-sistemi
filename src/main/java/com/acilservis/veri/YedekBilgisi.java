package com.acilservis.veri;

import java.io.File;
import java.util.Date;

/*
 * DOSYA  : YedekBilgisi.java
 * GÖREVİ : Diskteki tek bir yedek klasörünü anlatır: klasörün kendisi, alındığı an, içindeki
 *          dosya sayısı ve toplam boyutu. Yönetici ekranı yedek listesini bu nesnelerle gösterir;
 *          geri yüklenecek yedek de bu nesneyle seçilir.
 * KAVRAM : Değişmez sınıf -> final alanlar, setter yok                     Slide01 s.57-59
 * KAVRAM : Comparable -> yedekler alındıkları ana göre sıralanır; compareTo "en yeni önce"
 *          diye yazıldığı için Collections.sort listeyi en yeniden en eskiye dizer  Slide04 s.23-28
 * KAVRAM : File sınıfı -> listFiles, length, lastModified                  Slide03 s.43-46
 * KAVRAM : Date                                                             Slide01 s.36-37
 * İLİŞKİ : VeriYedekleyici oluşturur (yedekleriListele); AcilServisYonetimi dışarı verir,
 *          yedektenGeriYukle parametre olarak alır.
 * NEDEN  : Zaman, klasör adından ("yedek-2026-12-08_14-05-09") okunur; dosyanın değiştirilme
 *          zamanı klasör kopyalanınca değişebilir, ad değişmez. Ad bu biçimde değilse (elle
 *          açılmış klasör) lastModified kullanılır.
 */
public final class YedekBilgisi implements Comparable<YedekBilgisi> {

    private final File klasor;
    private final Date zaman;
    /** Aynı saniyedeki sırası: eksiz ad 1, "-2" eki 2 ... (biçim dışı adda 0). */
    private final int sira;
    private final int dosyaSayisi;
    private final long boyut;

    /**
     * Klasörün içine bakarak bilgileri bir kez hesaplar.
     *
     * @param klasor yedek klasörü (ör. veri/yedekler/yedek-2026-12-08_14-05-09)
     */
    public YedekBilgisi(File klasor) {
        this.klasor = klasor;
        this.zaman = zamaniBul(klasor);
        this.sira = VeriYedekleyici.addanSiraOku(klasor.getName());
        int sayi = 0;
        long toplam = 0;
        File[] dosyalar = klasor.listFiles();
        // listFiles klasör yoksa ya da okunamazsa null döndürür; o zaman yedek boş sayılır.
        if (dosyalar != null) {
            for (int i = 0; i < dosyalar.length; i++) {
                if (dosyalar[i].isFile()) {
                    sayi++;
                    toplam += dosyalar[i].length();
                }
            }
        }
        this.dosyaSayisi = sayi;
        this.boyut = toplam;
    }

    /**
     * Yedeğin alındığı anı klasör adından okur.
     *
     * @param klasor yedek klasörü
     * @return addaki an; ad beklenen biçimde değilse klasörün son değiştirilme zamanı
     */
    private static Date zamaniBul(File klasor) {
        Date addaki = VeriYedekleyici.addanZamanOku(klasor.getName());
        if (addaki != null) {
            return addaki;
        }
        return new Date(klasor.lastModified());
    }

    /** @return yedek klasörü */
    public File getKlasor() {
        return klasor;
    }

    /** @return yedeğin alındığı an (kopya: dışarıdaki kod bu nesnenin zamanını değiştiremez) */
    public Date getZaman() {
        return new Date(zaman.getTime());
    }

    /** @return klasördeki dosya sayısı */
    public int getDosyaSayisi() {
        return dosyaSayisi;
    }

    /** @return klasördeki dosyaların toplam boyutu, bayt */
    public long getBoyut() {
        return boyut;
    }

    /** @return klasörün adı, ör. "yedek-2026-12-08_14-05-09" */
    public String getAd() {
        return klasor.getName();
    }

    /**
     * En yeni yedek önce gelecek biçimde karşılaştırır. Aynı saniyede alınan yedeklerde sıra
     * numarası karşılaştırılır ("-3" eki olan "-2"den sonra alınmıştır, önce gelir). Sayı olarak
     * karşılaştırılır: metin olarak "-10", "-9"dan önce gelirdi.
     *
     * @param diger karşılaştırılan yedek
     * @return bu yedek daha yeniyse negatif, daha eskiyse pozitif
     */
    @Override
    public int compareTo(YedekBilgisi diger) {
        // Ters sıra: diğerinin zamanı bununkiyle karşılaştırılır (büyük zaman önce gelsin).
        int sonuc = diger.zaman.compareTo(this.zaman);
        if (sonuc != 0) {
            return sonuc;
        }
        return diger.sira - this.sira;
    }

    /** İki yedek bilgisi aynı klasörü anlatıyorsa eşittir. */
    @Override
    public boolean equals(Object diger) {
        if (diger instanceof YedekBilgisi) {
            return klasor.equals(((YedekBilgisi) diger).klasor);
        }
        return false;
    }

    /**
     * equals klasöre baktığı için hashCode da klasörden hesaplanır.
     * SLAYT DIŞI: equals ile uyumlu hashCode kuralı (eşit nesnelerin hashCode'u da eşit olmalı); Slide04 s.24 yalnızca sarmalayıcıların hashCode'u override ettiğini söyler.
     */
    @Override
    public int hashCode() {
        return klasor.hashCode();
    }

    /** @return ör. "yedek-2026-12-08_14-05-09: 7 dosya, 5120 bayt" */
    @Override
    public String toString() {
        return getAd() + ": " + dosyaSayisi + " dosya, " + boyut + " bayt";
    }
}
