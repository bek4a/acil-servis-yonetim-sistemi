package com.acilservis.site;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Scanner;

/*
 * DOSYA  : WebOkuyucu.java
 * GÖREVİ : Verilen adresteki metni satır satır okur. Adres bir web sayfası (https:) da
 *          olabilir, bilgisayardaki bir dosya (file:) da; Java ikisini de URL sınıfıyla açar.
 *          SiteDuyurusu ve SiteTarayici bu sınıfı kullanır.
 * KAVRAM : Web'den veri okuma -> URL nesnesi oluşturulur, okuma akışı açılır, akıştan
 *          Scanner kurulur ve dosyadan okur gibi okunur               Slide03 s.52-53
 * KAVRAM : try-with-resources -> Scanner (ve altındaki akış) iş bitince kapanır  Slide03 s.49
 * KAVRAM : throws -> okuma hatası burada yakalanmaz, çağırana bildirilir  Slide03 s.15
 * KAVRAM : static metot -> nesnesiz çağrılır                             Slide01 s.41-43
 * KAVRAM : private yapıcı (görünürlük) -> sınıf dışından nesne oluşturulamaz  Slide01 s.47-54
 * SLAYT DIŞI: URLConnection ile zaman aşımı. Slayttaki url.openStream() aslında
 *          url.openConnection().getInputStream() demektir, ama zaman aşımı koymaya izin
 *          vermez; site yanıt vermezse program uzun süre beklerdi. Arada bağlantı nesnesi
 *          alınıp bağlanma ve okuma süreleri sınırlanır.
 * SLAYT DIŞI: Scanner'a kodlama verilmesi ("UTF-8"); verilmezse Türkçe harfler bozulabilir.
 * İLİŞKİ : SiteDuyurusu (duyuru dosyasını okur), SiteTarayici (sayfaları okur).
 * NEDEN  : Web adresi ile file: adresi aynı yoldan okunur; sınama internete çıkmadan yerel
 *          dosyayla çalışabilir.
 */
public final class WebOkuyucu {

    /** Bağlanmak ve okumak için beklenecek en uzun süre, milisaniye. */
    public static final int ZAMAN_ASIMI_MS = 5000;

    /** Yalnızca static metodu olduğu için nesnesi oluşturulmaz. */
    private WebOkuyucu() {
    }

    /**
     * Adresteki metnin bütün satırlarını okur.
     * AKIŞ:
     *   1) new URL(adres): adres biçimce yanlışsa MalformedURLException atılır,
     *   2) bağlantı nesnesi alınır, bağlanma ve okuma için zaman aşımı konur,
     *   3) bağlantının okuma akışından Scanner kurulur (slayttaki
     *      "new Scanner(url.openStream())" satırının zaman aşımlı hali),
     *   4) while döngüsüyle her satır listeye eklenir; try bitince Scanner kapanır.
     *
     * @param adres okunacak adres, ör. "https://.../duyuru.txt" ya da "file:/.../a.html"
     * @return okunan satırlar
     * @throws MalformedURLException adres biçimce yanlışsa (ör. "http://" yoksa)
     * @throws IOException           adrese ulaşılamazsa, dosya yoksa ya da süre dolarsa
     */
    public static ArrayList<String> satirlariOku(String adres) throws IOException {
        URL url = new URL(adres);
        URLConnection baglanti = url.openConnection();
        baglanti.setConnectTimeout(ZAMAN_ASIMI_MS);
        baglanti.setReadTimeout(ZAMAN_ASIMI_MS);
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(baglanti.getInputStream(), "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                satirlar.add(okuyucu.nextLine());
            }
            // SLAYT DIŞI: ioException(). Okuma yarıda koparsa (ör. süre dolarsa) Scanner istisna
            // atmaz, okumayı sessizce bitirir; yarım metin tam sanılmasın diye burada sorulur.
            if (okuyucu.ioException() != null) {
                throw okuyucu.ioException();
            }
        }
        return satirlar;
    }
}
