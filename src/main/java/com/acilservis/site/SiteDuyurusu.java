package com.acilservis.site;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;

/*
 * DOSYA  : SiteDuyurusu.java
 * GÖREVİ : Projenin web sitesindeki kısa duyuru dosyasını (duyuru.txt) okur ve satırlarını
 *          verir. Siteye ulaşılamazsa program durmaz; "Duyuru alınamadı" diye başlayan,
 *          nedenini söyleyen tek satırlık bir sonuç verir.
 *          ÇALIŞTIRMA: java ... com.acilservis.site.SiteDuyurusu [adres]
 * KAVRAM : Web'den veri okuma (URL + Scanner)                          Slide03 s.52-53
 * KAVRAM : Çoklu catch ve catch sırası -> önce alt sınıflar (MalformedURLException,
 *          FileNotFoundException, SocketTimeoutException), en son üst sınıf (IOException);
 *          üst sınıf önce yazılsaydı alttakilere hiç sıra gelmez, kod derlenmezdi  Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : Ne zaman istisna -> siteye ulaşılamaması beklenen bir durumdur; çağıranı
 *          zorlamamak için istisna burada yakalanıp sonuca çevrilir     Slide03 s.36-39
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                           Slide01 s.62-66
 * İLİŞKİ : WebOkuyucu (okumayı yapar). Adres değiştirilebilir: sınama file: adresi verir.
 * NEDEN  : Site henüz yayında değil; bu yüzden "alınamadı" sonucu da düzgün görünmelidir.
 */
public class SiteDuyurusu {

    /** Projenin web sitesinin adresi (sonunda "/" vardır). */
    public static final String SITE_ADRESI = "https://bek4a.github.io/acil-servis-yonetim-sistemi/";
    /** Sitedeki duyuru dosyasının adı. */
    public static final String DOSYA_ADI = "duyuru.txt";
    /** Duyuru okunamadığında verilen tek satırın başı. */
    public static final String ALINAMADI = "Duyuru alınamadı";

    private String adres;
    /** Son okumada duyuru gerçekten alındı mı. */
    private boolean alindi;

    /** Projenin sitesindeki duyuru dosyasını okuyan nesne. */
    public SiteDuyurusu() {
        this(SITE_ADRESI + DOSYA_ADI);
    }

    /**
     * @param adres duyuru dosyasının tam adresi (https: ya da sınamada file:)
     */
    public SiteDuyurusu(String adres) {
        this.adres = adres;
    }

    /**
     * Duyuruyu okur.
     * AKIŞ:
     *   1) WebOkuyucu.satirlariOku adresi açar ve satırları okur,
     *   2) başarılıysa satırlar döner (dosya boşsa "Şu an duyuru yok." satırı),
     *   3) adres yanlışsa ya da siteye ulaşılamazsa istisna yakalanır, tek satırlık
     *      "Duyuru alınamadı (neden)" sonucu döner; program durmaz.
     *
     * @return duyurunun satırları; okunamadıysa "Duyuru alınamadı" ile başlayan tek satır
     */
    public ArrayList<String> oku() {
        ArrayList<String> sonuc;
        try {
            sonuc = WebOkuyucu.satirlariOku(adres);
            alindi = true;
            if (sonuc.isEmpty()) {
                sonuc.add("Şu an duyuru yok.");
            }
        }
        catch (MalformedURLException ex) {
            alindi = false;
            sonuc = new ArrayList<String>();
            sonuc.add(ALINAMADI + " (adres hatalı: " + adres + ")");
        }
        catch (FileNotFoundException ex) {
            // Siteye ulaşıldı ama dosya yok (web sunucusu "404" dedi) ya da file: dosyası yok.
            alindi = false;
            sonuc = new ArrayList<String>();
            sonuc.add(ALINAMADI + " (sitede duyuru dosyası yok)");
        }
        catch (SocketTimeoutException ex) {
            alindi = false;
            sonuc = new ArrayList<String>();
            sonuc.add(ALINAMADI + " (site " + (WebOkuyucu.ZAMAN_ASIMI_MS / 1000) + " saniyede yanıt vermedi)");
        }
        catch (IOException ex) {
            // Öbür bütün okuma hataları: internet yok, sunucu kapalı, bağlantı reddedildi ...
            alindi = false;
            sonuc = new ArrayList<String>();
            sonuc.add(ALINAMADI + " (siteye ulaşılamadı)");
        }
        return sonuc;
    }

    /** @return son oku() çağrısında duyuru alındıysa true */
    public boolean isAlindi() {
        return alindi;
    }

    /** @return okunan adres */
    public String getAdres() {
        return adres;
    }

    /**
     * Duyuruyu okuyup konsola yazar.
     *
     * @param args isteğe bağlı: ilk argüman başka bir duyuru adresi
     */
    public static void main(String[] args) {
        SiteDuyurusu duyuru;
        if (args.length > 0) {
            duyuru = new SiteDuyurusu(args[0]);
        }
        else {
            duyuru = new SiteDuyurusu();
        }
        System.out.println("Adres: " + duyuru.getAdres());
        ArrayList<String> satirlar = duyuru.oku();
        for (int i = 0; i < satirlar.size(); i++) {
            System.out.println(satirlar.get(i));
        }
    }
}
