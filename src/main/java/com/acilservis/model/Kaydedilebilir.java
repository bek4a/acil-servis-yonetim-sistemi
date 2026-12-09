package com.acilservis.model;

import java.util.Locale;

/*
 * DOSYA  : Kaydedilebilir.java
 * GÖREVİ : Dosyaya tek satır olarak yazılabilen her sınıfın uyması gereken sözleşmedir.
 *          Dosya deposu, elindeki nesnenin hasta mı yatak mı olduğunu bilmek zorunda
 *          kalmaz; yalnızca "Kaydedilebilir mi?" diye bakar ve dosyaSatirinaCevir() çağırır.
 * KAVRAM : Arayüz (interface) tanımlama                                 Slide04 s.17-19, JavaInterface s.4
 * KAVRAM : Arayüzde sabit -> yazmasak da public static final sayılır    Slide04 s.22
 * KAVRAM : Arayüzde static metot (Java 8 ve sonrası)                    JavaInterface s.4
 * İLİŞKİ : Kisi (ve bütün alt sınıfları), Basvuru ve Yatak bu arayüzü uygular. temizle ve
 *          kucukHarfe yardımcılarını Hasta, yonetim paketindeki sınıflar ve depolar kullanır.
 * NEDEN  : Türkçe küçük harfe çevirme (kucukHarfe) tek yerde yazılır: alerji notu karşılaştırması
 *          ile ad-soyad araması aynı kuralı kullanmalıdır; iki ayrı yazılınca biri Locale'i
 *          unutuyordu ve "PENİSİLİN" ile "penisilin" farklı sayılıyordu.
 */
public interface Kaydedilebilir {

    /**
     * Dosyada alanları ayıran işaret. "public static final" yazılmadı;
     * arayüzdeki her alan zaten öyle kabul edilir (Slide04 s.22'deki kısa yazım).
     */
    String AYRAC = ";";

    /**
     * Nesnenin dosyadaki tek satırlık karşılığını üretir.
     * "public abstract" yazılmadı; arayüzdeki her metot zaten öyledir.
     *
     * @return alanları AYRAC ile ayrılmış tek satır
     */
    String dosyaSatirinaCevir();

    /**
     * Serbest metni dosyaya yazılabilir hale getirir: ayraç işaretini ve satır sonlarını
     * temizler. Böylece ayraç hiçbir zaman verinin içinde görünmez ve satır bölünmez.
     *
     * @param metin kullanıcının yazdığı metin; null olabilir
     * @return temizlenmiş metin; null gelirse boş metin
     */
    static String temizle(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.replace(AYRAC, ",").replace("\r", " ").replace("\n", " ").trim();
    }

    /**
     * Metni Türkçe kurallarıyla küçük harfe çevirir ve baştaki, sondaki boşlukları atar.
     * SLAYT DIŞI: Locale. Türkçe olmayan kurallarla "I" harfi "ı" değil "i" olur, "İ" ise iki
     * karaktere dönüşür; "IŞIK" araması "ışık" adını, "PENİSİLİN" notu "penisilin"i bulamazdı.
     *
     * @param metin çevrilecek metin; null olabilir
     * @return küçük harfli metin; null gelirse boş metin
     */
    static String kucukHarfe(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
    }
}
