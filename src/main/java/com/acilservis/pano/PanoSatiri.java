package com.acilservis.pano;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Triyaj;
import com.acilservis.veri.IslemGunlugu;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : PanoSatiri.java
 * GÖREVİ : Bekleme panosunda görünen TEK bir satırın verisini tutar: sıra, protokol
 *          numarası, adı gizlenmiş hasta, triyaj düzeyi, bekleme süresi. Panoda yalnızca
 *          bu bilgiler gösterilir; hastanın tam adı, T.C. numarası ve şikâyeti bu nesneye
 *          hiç konmaz, bu yüzden yanlışlıkla ekrana da çıkamaz.
 * KAVRAM : Değişmez sınıf -> alanlar private, setter yok, değerler yalnızca yapıcıda
 *          verilir; Date alanının kopyası saklanır ve kopyası verilir     Slide01 s.57-59
 * KAVRAM : Kapsülleme, getter metotları                                Slide01 s.47-54
 * KAVRAM : switch-case ile kısa ad seçme                              NYP-hafta1 s.15-16
 * İLİŞKİ : PanoVerisi bu nesneleri Basvuru nesnelerinden üretir; ListePaneli ve
 *          AyrintiPaneli yalnızca bu nesneleri okuyarak çizer.
 * NEDEN  : Ekranı çizen sınıflar Basvuru nesnesini görmez; satırda olmayan bir bilgi
 *          (ör. tam ad) panoya çizilemez. Sınama da pencere açmadan bu nesneye bakar.
 */
public final class PanoSatiri {

    /** Sıra numarası: triyajı yapılmamış başvurunun henüz sırası yoktur. */
    public static final int SIRA_YOK = 0;

    private final int siraNo;
    private final int protokolNo;
    private final String maskeliAd;
    private final int triyajKodu;
    private final int durum;
    private final int gelisSekli;
    private final Date gelisZamani;
    private final long beklemeDakikasi;

    /**
     * Başvurudan, panoda gösterilecek satırı üretir. Hastanın adı burada gizlenir.
     *
     * @param siraNo  muayene sırasındaki yeri (1'den başlar); triyaj bekliyorsa SIRA_YOK
     * @param basvuru satırın üretileceği başvuru
     * @param simdi   bekleme süresinin hesaplanacağı an
     */
    public PanoSatiri(int siraNo, Basvuru basvuru, Date simdi) {
        this.siraNo = siraNo;
        this.protokolNo = basvuru.getProtokolNo();
        // Kimliği bilinmeyen hastanın gizlenecek adı yoktur; panoda geçici numarası görünür
        // ("KB-0007"). instanceof ve casting ile gerçek tür sınanır (Slide02 s.34-37).
        if (basvuru.getHasta() instanceof KimligiBilinmeyenHasta) {
            this.maskeliAd = ((KimligiBilinmeyenHasta) basvuru.getHasta()).getGeciciNo();
        }
        else {
            this.maskeliAd = PanoVerisi.adiMaskele(basvuru.getHasta().getAd(), basvuru.getHasta().getSoyad());
        }
        this.triyajKodu = basvuru.getTriyajKodu();
        this.durum = basvuru.getDurum();
        this.gelisSekli = basvuru.getGelisSekli();
        // getGelisZamani() zaten kopya verir; bu nesne de dışarıya kopya verir.
        this.gelisZamani = basvuru.getGelisZamani();
        // Basvuru.beklemeDakikasi() "şimdi"yi kendisi alır. Burada an parametreyle gelir;
        // böylece sınamada sonuç her çalıştırmada aynı çıkar.
        long fark = (simdi.getTime() - gelisZamani.getTime()) / 60000;
        if (fark < 0) {
            // Bilgisayar saatleri farklıysa (ör. dosyayı başka bilgisayar yazdıysa) eksi çıkmasın.
            fark = 0;
        }
        this.beklemeDakikasi = fark;
    }

    /** @return muayene sırasındaki yeri; triyaj bekliyorsa SIRA_YOK (0) */
    public int getSiraNo() {
        return siraNo;
    }

    /** @return başvurunun protokol numarası */
    public int getProtokolNo() {
        return protokolNo;
    }

    /** @return baş harfleri dışında gizlenmiş ad, ör. "Ç*** Ö***" */
    public String getMaskeliAd() {
        return maskeliAd;
    }

    /** @return triyaj kodu (Triyaj sınıfındaki sabitlerden biri; yapılmadıysa 0) */
    public int getTriyajKodu() {
        return triyajKodu;
    }

    /** @return başvurunun durum kodu (Durum sınıfındaki sabitlerden biri) */
    public int getDurum() {
        return durum;
    }

    /** @return Basvuru.AYAKTAN ya da Basvuru.AMBULANS */
    public int getGelisSekli() {
        return gelisSekli;
    }

    /** @return geliş zamanının kopyası (değişmez sınıf: alanın kendisi verilmez) */
    public Date getGelisZamani() {
        return new Date(gelisZamani.getTime());
    }

    /** @return gelişten bu yana geçen süre, dakika */
    public long getBeklemeDakikasi() {
        return beklemeDakikasi;
    }

    /**
     * Panodaki renkli şeridin üstüne yazılan kısa düzey adı. Renk tek başına anlam
     * taşımasın diye şeritte her zaman bu yazı da bulunur.
     *
     * @return ör. "Kırmızı 1", "Sarı 2", "Yeşil"; triyaj yapılmadıysa "Triyaj bekliyor"
     */
    public String kisaTriyajAdi() {
        switch (triyajKodu) {
            case Triyaj.KIRMIZI_1:
                return "Kırmızı 1";
            case Triyaj.KIRMIZI_2:
                return "Kırmızı 2";
            case Triyaj.SARI_1:
                return "Sarı 1";
            case Triyaj.SARI_2:
                return "Sarı 2";
            case Triyaj.YESIL:
                return "Yeşil";
            default:
                return "Triyaj bekliyor";
        }
    }

    /**
     * Bekleme süresini uzaktan kolay okunacak biçimde verir.
     *
     * @return 60 dakikadan azsa "25 dk", fazlaysa "1 sa 05 dk"
     */
    public String beklemeMetni() {
        if (beklemeDakikasi < 60) {
            return beklemeDakikasi + " dk";
        }
        long saat = beklemeDakikasi / 60;
        // % kalanı verir; 0-59 arası olduğu için int'e dönüştürmek güvenlidir.
        int dakika = (int) (beklemeDakikasi % 60);
        // Dakika tek haneliyse başına 0 konur: "1 sa 5 dk" yerine "1 sa 05 dk".
        return saat + " sa " + IslemGunlugu.ikiHane(dakika) + " dk";
    }

    /**
     * Geliş zamanını saat ve dakika olarak verir. Saat ve dakika GregorianCalendar'dan
     * alınır (Slide04 s.12-16); tek haneli değerlerin başına 0 konur.
     *
     * @return ör. "09:05"
     */
    public String gelisSaatiMetni() {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(gelisZamani);
        return IslemGunlugu.ikiHane(takvim.get(Calendar.HOUR_OF_DAY)) + ":"
                + IslemGunlugu.ikiHane(takvim.get(Calendar.MINUTE));
    }

    /** @return "Ambulans (112)" ya da "Ayaktan" */
    public String gelisSekliMetni() {
        if (gelisSekli == Basvuru.AMBULANS) {
            return "Ambulans (112)";
        }
        return "Ayaktan";
    }

    /** @return durumun ekranda görünen adı, ör. "Muayene bekliyor" */
    public String durumMetni() {
        return Durum.adiniVer(durum);
    }

    /** @return satırın tek satırlık özeti (konsola yazdırırken ve sınamada kullanılır) */
    @Override
    public String toString() {
        return siraNo + " | " + protokolNo + " | " + maskeliAd + " | " + kisaTriyajAdi() + " | " + beklemeMetni();
    }
}
