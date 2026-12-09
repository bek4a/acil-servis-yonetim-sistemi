package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : TriyajKurali.java
 * GÖREVİ : Triyaj önerisindeki TEK bir ölçütü temsil eder: hangi düzeyi önerdiği, kısa
 *          gerekçesi (kaynaktaki ifade) ve kaynağı. Ölçümün bu ölçüte uyup uymadığına alt
 *          sınıf karar verir.
 * KAVRAM : Soyut sınıf ve soyut metot -> uyarMi() burada gövdesizdir; her ölçüt kendi
 *          alt sınıfında yazar                                     Slide04 s.4-10, JavaInterface s.2-3
 * KAVRAM : Comparable -> eşleşen kurallar en acilden başlayarak sıralanır (compareTo)  Slide04 s.23-28
 * KAVRAM : Değişmez nesne -> alanlar private final, setter yok; kural oluştuktan sonra
 *          değişmez                                                Slide01 s.57-59
 * KAVRAM : protected yapıcı -> soyut sınıfın yapıcısını alt sınıflar super(...) ile çağırır;
 *          protected üyeye aynı paketteki sınıflar da erişebilir    Slide02 s.49-53
 * İLİŞKİ : Alt sınıflar: SolunumSayisiKurali, KalpHiziKurali, PulseoksimetriKurali,
 *          KanBasinciKurali (Ek-4'te sayıyla yazılı ölçütler) ve Anormal... ile başlayan beş
 *          proje varsayımı kuralı. TriyajDegerlendirici hepsini tek bir ArrayList<TriyajKurali>
 *          içinde tutar ve uyarMi'yi çağırır (çok biçimlilik, Slide02 s.29-33).
 * KAYNAK : Sağlık Bakanlığı tebliği, Resmî Gazete 13.09.2022 sayı 31952, Ek-4 "Renk
 *          Kodlaması ve Triyaj Uygulaması". Tebliğ madde 8/2'ye göre triyajı hizmet içi
 *          eğitim almış personel yapar: kurallar yalnızca ÖNERİ üretir, düzeyi personel seçer.
 * NEDEN  : uyarMi yalnızca VitalBulgu alır. Ek-4'te sayıyla verilen ölçütlerin hepsi ölçülen
 *          değerlerle ilgilidir; başvurunun başka bir bilgisine gerek yoktur. Parametre az
 *          olunca her kural tek satırla sınanabilir. İleride yaşa ya da şikâyete bakan bir
 *          kural gerekirse imza o zaman genişletilir.
 * NEDEN  : Projede iki ayrı ad kullanılır ve ikisi karıştırılmaz:
 *          - "proje varsayımı": tebliğde YAZMAYAN bir sayı (ör. Sarı 2'deki "anormal nabız"
 *            için 60 ve 100). Böyle kurallar isProjeVarsayimi() metodunu true döndürecek
 *            biçimde override eder.
 *          - "proje yorumu": sayı tebliğdendir ama metnin OKUNUŞU projenindir (ör. iki eşiği
 *            ayıran virgülün "veya" sayılması, bir ölçütün yalnızca ölçülebilen kısmına
 *            bakılması). Böyle kurallar isProjeYorumu() metodunu override eder.
 *          Üst sınıfta ikisi de false döner; alt sınıf kendi durumunu söyler (dinamik bağlama,
 *          Slide02 s.30-33). Bilgi metne gömülmez: kaynak metni değişse de sonuç değişmez.
 *          Ekran ve rapor bu iki metotla gerekçenin tebliğden mi, projenin seçiminden mi
 *          geldiğini gösterir; gerekçe zorunluluğu da yalnızca proje varsayımı OLMAYAN
 *          kurallara bakar (bkz. TriyajOnerisi.gerekceGerekirMi).
 */
public abstract class TriyajKurali implements Comparable<TriyajKurali> {

    /** Ek-4'te bulunmayan eşikleri kullanan kuralların gerekçe ve kaynak metninde geçen ifade. */
    public static final String PROJE_VARSAYIMI = "proje varsayımı";

    /** Kuralın önerdiği düzey (Triyaj sınıfındaki sabitlerden biri). */
    private final int duzey;
    /** Kısa gerekçe: kaynaktaki ifade, mümkünse aynen. */
    private final String gerekce;
    /** Gerekçenin kaynağı, ör. "Tebliğ Ek-4, Kırmızı kategori 2". */
    private final String kaynak;

    /**
     * @param duzey   önerilen düzey (Triyaj.KIRMIZI_1 ... Triyaj.YESIL)
     * @param gerekce kaynaktaki ifade
     * @param kaynak  gerekçenin kaynağı
     * @throws IllegalArgumentException düzey geçersizse ya da metinler boşsa (program hatası;
     *                                  kurallar kodda yazılır, kullanıcı girdisinden gelmez)
     */
    protected TriyajKurali(int duzey, String gerekce, String kaynak) {
        // Kontrolsüz istisna: hatalı kural ancak programcı hatasıyla yazılabilir (Slide03 s.11-13).
        if (!Triyaj.gecerliMi(duzey)) {
            throw new IllegalArgumentException("Kuralın düzeyi geçersiz: " + duzey);
        }
        if (gerekce == null || gerekce.isEmpty() || kaynak == null || kaynak.isEmpty()) {
            throw new IllegalArgumentException("Kuralın gerekçesi ve kaynağı boş olamaz");
        }
        this.duzey = duzey;
        this.gerekce = gerekce;
        this.kaynak = kaynak;
    }

    /**
     * Soyut metot: ölçüm bu kuralın ölçütüne uyuyor mu?
     *
     * @param vital ölçülen değerler; null gelmez (değerlendirici ölçüm yoksa kural çağırmaz)
     * @return ölçüt sağlanıyorsa true
     */
    public abstract boolean uyarMi(VitalBulgu vital);

    /** @return kuralın önerdiği düzey */
    public int getDuzey() {
        return duzey;
    }

    /** @return kaynaktaki ifade */
    public String getGerekce() {
        return gerekce;
    }

    /** @return gerekçenin kaynağı */
    public String getKaynak() {
        return kaynak;
    }

    /**
     * Kuralın eşiği tebliğde yazıyor mu? Üst sınıf "yazıyor" der; eşiği tebliğde olmayan
     * kurallar bu metodu override edip true döndürür.
     *
     * @return eşik Ek-4'te yoksa (proje varsayımıysa) true; burada false
     */
    public boolean isProjeVarsayimi() {
        return false;
    }

    /**
     * Eşik tebliğden olduğu hâlde metnin okunuşu projenin mi? Üst sınıf "hayır" der; okunuşu
     * projenin olan kurallar bu metodu override edip true döndürür.
     *
     * @return tebliğ metninin okunuşu proje yorumuysa true; burada false
     */
    public boolean isProjeYorumu() {
        return false;
    }

    /**
     * Daha acil kural önce gelir: düzey kodu küçük olan (1 = Kırmızı kategori 1) öndedir.
     *
     * @param diger karşılaştırılan kural
     * @return bu kural daha acilse negatif, daha az acilse pozitif, düzeyler eşitse 0
     */
    @Override
    public int compareTo(TriyajKurali diger) {
        // Düzey kodları 1-5 arasındadır; çıkarma taşmaz (slayttaki compareTo örnekleri gibi).
        return this.duzey - diger.duzey;
    }

    /** @return ör. "Kırmızı (kategori 1): Solunum sayısı < 10/dakika [Tebliğ Ek-4, Kırmızı kategori 1]" */
    @Override
    public String toString() {
        return Triyaj.adiniVer(duzey) + ": " + gerekce + " [" + kaynak + "]";
    }
}
