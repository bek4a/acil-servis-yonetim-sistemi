package com.acilservis.model;

import java.util.Comparator;

/*
 * DOSYA  : GelisZamaniKarsilastirici.java
 * GÖREVİ : Başvuruları geliş zamanına göre karşılaştırır: ya en yeni önce (hastanın geçmiş
 *          başvuruları) ya en eski önce (triyaj sırası: önce gelen önce triyaj edilir).
 * KAVRAM : Arayüz uygulama -> Comparator<Basvuru>'nun tek metodu compare  Slide04 s.17-22
 * KAVRAM : Date de Comparable'dır; compareTo erken tarih için negatif döner  Slide04 s.23-28
 * KAVRAM : Yapıcıyla davranış seçme -> aynı sınıf iki yönde sıralar     Slide01 s.9-17
 * İLİŞKİ : yonetim.HastaKayitlari.gecmis (en yeni önce); AcilServisYonetimi.triyajSirasi,
 *          uzunBekleyenler, gelenBasvurular ve günlük raporun listesi (en eski önce).
 * NEDEN  : Basvuru'nun DOĞAL sırası (compareTo) muayene önceliğidir: önce triyaj düzeyi, sonra
 *          geliş zamanı. Bir sınıfın tek bir compareTo metodu olabilir; geçmişi tarih sırasıyla
 *          göstermek için ikinci bir sıra gerekir. Bu sıra ayrı, adı olan küçük bir sınıfa
 *          yazıldı: compareTo değişmez, okuyan da hangi sıranın kullanıldığını adından anlar.
 * SLAYT DIŞI: java.util.Comparator. Slaytlarda yalnızca Comparable var ve o sınıfa TEK bir
 *          sıra verir. Elle seçmeli sıralama da yapılabilirdi (bkz. OrnekVeriUretici), ama geliş
 *          sırası beş yerde (hasta geçmişi, triyaj sırası, uzun bekleyenler, günlük rapor,
 *          gelen başvurular) gerekiyor; sıralama döngüsünü beş kez yazmak yerine ikinci sıra
 *          bu küçük sınıfta bir kez yazıldı ve Collections.sort(liste, karsilastirici)'ya verildi.
 */
public class GelisZamaniKarsilastirici implements Comparator<Basvuru> {

    /** true: en yeni başvuru önce; false: en eski başvuru önce. Yapıcıda bir kez verilir. */
    private final boolean enYeniOnce;

    /**
     * @param enYeniOnce true ise en yeni başvuru listenin başına gelir (geçmiş), false ise en eski
     *                   (triyaj sırası)
     */
    public GelisZamaniKarsilastirici(boolean enYeniOnce) {
        this.enYeniOnce = enYeniOnce;
    }

    /**
     * İki başvuruyu geliş zamanına göre karşılaştırır; zamanlar eşitse protokol numarasına bakar
     * (aynı milisaniyede açılan iki başvuru da hep aynı sırada çıksın).
     *
     * @param a birinci başvuru
     * @param b ikinci başvuru
     * @return a önce gelecekse negatif, sonra gelecekse pozitif
     */
    @Override
    public int compare(Basvuru a, Basvuru b) {
        int fark = a.getGelisZamani().compareTo(b.getGelisZamani());
        if (fark == 0) {
            // Protokol numaraları pozitiftir; farkları int sınırını aşmaz.
            fark = a.getProtokolNo() - b.getProtokolNo();
        }
        // En yeni önce isteniyorsa sonuç ters çevrilir.
        if (enYeniOnce) {
            return -fark;
        }
        return fark;
    }

    /** @return en yeni önce sıralıyorsa true */
    public boolean isEnYeniOnce() {
        return enYeniOnce;
    }
}
