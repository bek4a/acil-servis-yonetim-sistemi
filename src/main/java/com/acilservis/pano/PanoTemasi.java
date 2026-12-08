package com.acilservis.pano;

import com.acilservis.model.Triyaj;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

/*
 * DOSYA  : PanoTemasi.java
 * GÖREVİ : Bekleme panosunun renklerini ve yazı tiplerini tek yerde toplar. Panodaki
 *          bütün sınıflar rengi ve yazı tipini buradan alır; tasarım değişince yalnızca
 *          bu dosya değişir (JavaFX tarafındaki stil.css'in Swing karşılığı).
 * KAVRAM : Sabitler -> static final, adı BÜYÜK_HARF                     Slide01 s.41-43
 * KAVRAM : static metot ve static alan; yalnızca static üyesi olan sınıfın yapıcısı
 *          private yapılır                                              Slide01 s.41-43, Slide04 s.43
 * KAVRAM : try-with-resources -> yazı tipi dosyasının akışı iş bitince kapanır  Slide03 s.49
 * KAVRAM : Çoklu catch -> dosya bozuksa FontFormatException, okunamıyorsa IOException  Slide03 s.18-19
 * KAVRAM : switch-case ile triyaj rengini seçme                         NYP-hafta1 s.15-16
 * SLAYT DIŞI: java.awt.Font.createFont. Slaytlarda yazı tipi dosyasından yazı tipi yükleme
 *          yok; projenin gömülü Hind ve Overpass Mono dosyaları başka yolla kullanılamaz.
 * İLİŞKİ : BeklemePanosu, ListePaneli, SayacKutusu, YatakPaneli, AyrintiPaneli.
 *          Yazı tipi dosyaları: src/main/resources/com/acilservis/arayuz/fontlar/
 * NEDEN  : Renkler projenin paletinden alınır. Triyaj renkleri yalnızca anlam taşır ve
 *          her zaman düzeyin yazılı adıyla birlikte kullanılır. Kırmızı ve yeşil zemine
 *          beyaz, sarı zemine lacivert yazılır (sarı üstünde beyaz okunmaz).
 */
public final class PanoTemasi {

    // ------------------------------------------------------------------ palet

    /** Panonun zemini, başlıklar. */
    public static final Color LACIVERT = new Color(0x1B, 0x36, 0x5D);
    /** Ana düğmeler, seçili satır, başarı mesajı. */
    public static final Color MAVI = new Color(0x00, 0x5A, 0x9C);
    /** Yalnızca zemin ve çizgi; üzerine lacivert yazılır. */
    public static final Color ACIK_MAVI = new Color(0x60, 0xC1, 0xE5);
    /** Yalnızca zemin, çizgi ve kart kenarı; lacivert zemin üstünde ikincil yazı rengi. */
    public static final Color BUZ_MAVISI = new Color(0xA0, 0xE0, 0xEF);
    /** Açık renkli şeridin (tanıtım düğmeleri) zemini. */
    public static final Color SAYFA_ZEMINI = new Color(0xF5, 0xF9, 0xFC);
    public static final Color BEYAZ = Color.WHITE;

    /** Lacivert zemin üstünde satırları ayıran çok hafif açık bant (yarı saydam beyaz). */
    public static final Color SATIR_BANDI = new Color(255, 255, 255, 16);
    /** Lacivert zemin üstündeki ince ayırıcı çizgiler (yarı saydam buz mavisi). */
    public static final Color AYIRICI = new Color(0xA0, 0xE0, 0xEF, 60);

    // ------------------------------------------------------------------ triyaj renkleri

    public static final Color TRIYAJ_KIRMIZI = new Color(0xC6, 0x28, 0x28);
    public static final Color TRIYAJ_SARI = new Color(0xF2, 0xB7, 0x05);
    public static final Color TRIYAJ_YESIL = new Color(0x2E, 0x7D, 0x32);
    /** Hata mesajı rengi; triyaj kırmızısıyla aynıdır. */
    public static final Color HATA = TRIYAJ_KIRMIZI;

    // ------------------------------------------------------------------ yazı tipleri

    /** Gömülü yazı tipi dosyalarının sınıf yolundaki klasörü. */
    private static final String FONT_KLASORU = "/com/acilservis/arayuz/fontlar/";

    private static Font hindNormal;
    private static Font hindKalin;
    private static Font overpassMono;

    /** Yalnızca static üyeleri olduğu için nesnesi oluşturulmaz. */
    private PanoTemasi() {
    }

    /**
     * Üç yazı tipi dosyasını bir kez yükler. Dosya bulunamaz ya da okunamazsa Java'nın
     * her bilgisayarda bulunan mantıksal yazı tipi kullanılır; pano yine açılır.
     */
    public static void yazilariYukle() {
        // Daha önce yüklendiyse yeniden okunmaz.
        if (hindNormal != null) {
            return;
        }
        hindNormal = dosyadanYukle("Hind-Regular.ttf", new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        hindKalin = dosyadanYukle("Hind-Bold.ttf", new Font(Font.SANS_SERIF, Font.BOLD, 12));
        overpassMono = dosyadanYukle("OverpassMono-Regular.ttf", new Font(Font.MONOSPACED, Font.PLAIN, 12));
    }

    /**
     * Gömülü bir TrueType dosyasından yazı tipi oluşturur.
     *
     * @param dosyaAdi fontlar klasöründeki dosyanın adı
     * @param yedek    dosya yoksa ya da bozuksa kullanılacak yazı tipi
     * @return dosyadan yüklenen yazı tipi; olmazsa yedek
     */
    private static Font dosyadanYukle(String dosyaAdi, Font yedek) {
        try (InputStream akis = PanoTemasi.class.getResourceAsStream(FONT_KLASORU + dosyaAdi)) {
            // Kaynak bulunamazsa null döner; bu beklenen bir durum olduğu için if ile bakılır.
            if (akis == null) {
                System.out.println("Pano: yazı tipi dosyası bulunamadı, yedek kullanılıyor: " + dosyaAdi);
                return yedek;
            }
            return Font.createFont(Font.TRUETYPE_FONT, akis);
        }
        catch (FontFormatException ex) {
            System.out.println("Pano: yazı tipi dosyası bozuk, yedek kullanılıyor: " + dosyaAdi);
            return yedek;
        }
        catch (IOException ex) {
            System.out.println("Pano: yazı tipi dosyası okunamadı, yedek kullanılıyor: " + dosyaAdi);
            return yedek;
        }
    }

    /**
     * Metin yazı tipi (Hind) verir.
     *
     * @param kalin true ise kalın
     * @param boyut punto
     * @return istenen boyutta yazı tipi
     */
    public static Font yazi(boolean kalin, float boyut) {
        yazilariYukle();
        if (kalin) {
            // deriveFont(float): aynı yazı tipinin başka boyuttaki kopyasını verir.
            return hindKalin.deriveFont(boyut);
        }
        return hindNormal.deriveFont(boyut);
    }

    /**
     * Sayılar, protokol numaraları ve saat için eş genişlikli yazı tipi (Overpass Mono).
     * Her rakam aynı genişlikte olduğu için saniyeler değişirken saat yerinde durur.
     *
     * @param boyut punto
     * @return istenen boyutta yazı tipi
     */
    public static Font sayi(float boyut) {
        yazilariYukle();
        return overpassMono.deriveFont(boyut);
    }

    /**
     * @param triyajKodu Triyaj sınıfındaki kodlardan biri
     * @return düzeyin rengi; triyaj yapılmadıysa null (şerit renksiz, yalnızca çerçeveli çizilir)
     */
    public static Color triyajRengi(int triyajKodu) {
        switch (triyajKodu) {
            case Triyaj.KIRMIZI_1:
            case Triyaj.KIRMIZI_2:
                return TRIYAJ_KIRMIZI;
            case Triyaj.SARI_1:
            case Triyaj.SARI_2:
                return TRIYAJ_SARI;
            case Triyaj.YESIL:
                return TRIYAJ_YESIL;
            default:
                return null;
        }
    }

    /**
     * Triyaj renginin üstüne yazılacak yazının rengi.
     *
     * @param triyajKodu Triyaj sınıfındaki kodlardan biri
     * @return sarı için lacivert, kırmızı ve yeşil için beyaz; triyaj yoksa buz mavisi
     */
    public static Color triyajYaziRengi(int triyajKodu) {
        if (triyajKodu == Triyaj.SARI_1 || triyajKodu == Triyaj.SARI_2) {
            return LACIVERT;
        }
        else if (Triyaj.gecerliMi(triyajKodu)) {
            return BEYAZ;
        }
        else {
            return BUZ_MAVISI;
        }
    }
}
