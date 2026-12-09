package com.acilservis.model;

/*
 * DOSYA  : Raporlanabilir.java
 * GÖREVİ : Rapora bir satır olarak girebilen sınıfların sözleşmesidir. Bir nesne kendini hem
 *          tek satırlık metin olarak (metin raporu) hem de ayrı sütunlar olarak (CSV ve HTML
 *          tablosu) anlatabilir.
 * KAVRAM : Arayüz -> birbirinden bağımsız sınıflara ortak davranış kazandırır   Slide04 s.18
 * KAVRAM : Bir sınıf birden çok arayüzü uygulayabilir (Basvuru hem Kaydedilebilir
 *          hem Raporlanabilir hem Comparable)                           JavaInterface s.4-6
 * KAVRAM : Arayüzde default (gövdeli) metot (Java 8 ve sonrası) -> raporSatiri  JavaInterface s.4, s.6
 * İLİŞKİ : Basvuru, Personel ve yonetim.RaporSatiri uygular; yonetim.RaporYazici her satırı
 *          Raporlanabilir türünden alır, gelen nesnenin gerçek türünü bilmesi gerekmez.
 * NEDEN  : raporAlanlari sonradan eklendi. Arayüze metot eklenince onu uygulayan HER sınıf o
 *          metodu yazmak zorundadır (derleyici yazılmayanı hata sayar); bu yüzden Basvuru ve
 *          Personel'e de eklendi. default metot ise böyle değildir: raporSatiri'nın gövdesi
 *          arayüzdedir, onu yazmayan sınıf (RaporSatiri) bu gövdeyi hazır alır; Basvuru ve
 *          Personel kendi biçimleriyle geçersiz kılar (override).
 */
public interface Raporlanabilir {

    /**
     * default metot: gövdesi arayüzdedir ve her uygulayan sınıfa hazır gelir. Sütunlar (raporAlanlari)
     * " | " ile birleştirilir; ayrı bir satır biçimi isteyen sınıf metodu geçersiz kılar.
     *
     * @return raporda bu nesneyi anlatan tek satır
     */
    default String raporSatiri() {
        String[] alanlar = raporAlanlari();
        String satir = "";
        for (int i = 0; i < alanlar.length; i++) {
            if (i > 0) {
                satir = satir + " | ";
            }
            satir = satir + alanlar[i];
        }
        return satir;
    }

    /**
     * @return aynı bilgiler, her sütun ayrı bir eleman olarak (CSV ve HTML tablosu için); sütun
     *         başlıkları raporun bölümünde yazılıdır
     */
    String[] raporAlanlari();
}
