package com.acilservis.model;

import java.util.Locale;

/*
 * DOSYA  : Kaydedilebilir.java
 * GÖREVİ : Dosyaya tek satır olarak yazılabilen her sınıfın uyması gereken sözleşmedir.
 *          Dosya deposunun ortak satirEkle metodu parametresini Kaydedilebilir türünden alır:
 *          elindeki nesnenin hasta mı yatak mı olduğunu bilmez, yalnızca dosyaSatirinaCevir()
 *          çağırır (veri.DosyaDeposu.satirEkle).
 * KAVRAM : Arayüz (interface) tanımlama                                 Slide04 s.17-19, JavaInterface s.4
 * KAVRAM : Arayüzde sabit -> yazmasak da public static final sayılır    Slide04 s.22
 * KAVRAM : Arayüzde static metot (Java 8 ve sonrası)                    JavaInterface s.4
 * İLİŞKİ : Kisi (ve bütün alt sınıfları), Basvuru, Yatak ve TriyajKaydi bu arayüzü uygular;
 *          veri.DosyaDeposu.satirEkle onu parametre türü olarak kullanır. temizle ve
 *          kucukHarfe yardımcılarını Hasta, yonetim paketindeki sınıflar ve depolar kullanır.
 * SLAYT DIŞI: String sınıfının temel metotları (trim, substring, charAt, startsWith, endsWith,
 *          indexOf, replace, toUpperCase, equalsIgnoreCase, String.valueOf) ve Math.round / max /
 *          min / abs bütün projede kullanılır. Slaytlar String'i ve Math.pow'u tanıtır ama bu
 *          metotları tek tek anlatmaz; her metin ve sayı işinde gereken Java API'sidir. Bu not
 *          projede bir kez, burada yazılır.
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
     * Şikâyet ve tanı notu gibi serbest metinlerin en çok uzunluğu (proje varsayımı). Dosyadaki
     * bir satır okunabilir kalsın, ekrandaki kart taşmasın diye; daha uzun metin reddedilir.
     */
    int METIN_EN_UZUN = 500;

    /**
     * Nesnenin dosyadaki tek satırlık karşılığını üretir.
     * "public abstract" yazılmadı; arayüzdeki her metot zaten öyledir.
     *
     * @return alanları AYRAC ile ayrılmış tek satır
     */
    String dosyaSatirinaCevir();

    /**
     * Serbest metni dosyaya yazılabilir hale getirir: ayraç işaretini virgüle, satır sonlarını ve
     * görünmeyen denetim karakterlerini (sekme gibi) boşluğa çevirir. Böylece ayraç hiçbir zaman
     * verinin içinde görünmez ve satır bölünmez.
     * NEDEN: Dosyalar Scanner.nextLine ile okunur; Scanner yalnızca \r ve \n'yi değil, web
     * sayfasından ya da PDF'ten yapıştırılan metinde bulunabilen U+0085, U+2028 ve U+2029
     * işaretlerini de satır sonu sayar. Bunlar kalsaydı kayıt başarılı görünür, ama program yeniden
     * açılınca satır ikiye bölünür ve başvuru "bozuk satır" diye atlanırdı.
     * SLAYT DIŞI: Character.isISOControl (denetim karakteri mi?); \r, \n, sekme ve U+0085 bu
     * gruptandır.
     *
     * @param metin kullanıcının yazdığı metin; null olabilir
     * @return temizlenmiş metin; null gelirse boş metin
     */
    static String temizle(String metin) {
        if (metin == null) {
            return "";
        }
        // Metnin karakter dizisi (char[]) üzerinde klasik for döngüsüyle dolaşılır (Slide01 s.71).
        char[] harfler = metin.toCharArray();
        for (int i = 0; i < harfler.length; i++) {
            char c = harfler[i];
            if (Character.isISOControl(c) || c == '\u2028' || c == '\u2029') {
                harfler[i] = ' ';
            }
        }
        return new String(harfler).replace(AYRAC, ",").trim();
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
