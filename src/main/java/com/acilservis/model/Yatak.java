package com.acilservis.model;

import com.acilservis.istisna.YatakDoluHatasi;

/*
 * DOSYA  : Yatak.java
 * GÖREVİ : Tek bir gözlem yatağını temsil eder: numarası ve o an içinde yatan başvuru.
 * KAVRAM : Nesne dizisi -> yatak sayısı sabit olduğu için yataklar Yatak[] dizisinde
 *          tutulur                                                      Slide01 s.70-73, s.89
 * KAVRAM : Referans alan, null ve çöp toplama -> yatak boşaltılınca "basvuru" alanına
 *          null atanır; yatak artık o nesneyi göstermez                 Slide01 s.28-35
 * KAVRAM : Nesneyi metoda geçirme -> ata(basvuru) metodu, gönderilen nesnenin
 *          REFERANSININ kopyasını alır; iki taraf aynı nesneyi görür    Slide01 s.55-56
 * İLİŞKİ : Basvuru (yatan hasta), YatakDoluHatasi
 * NEDEN  : Yatak, içinde yatan başvurunun referansını tutar: aynı hasta iki yatağa konamaz
 *          (ata dolu yatağı reddeder), boşaltınca referans null olur.
 */
public class Yatak implements Kaydedilebilir {

    private int yatakNo;
    /** Yatak boşsa null'dır. */
    private Basvuru basvuru;

    /** Parametresiz yapıcı: 1 numaralı yatak (this(...) ile öbür yapıcıyı çağırır). */
    public Yatak() {
        this(1);
    }

    /** @param yatakNo yatağın numarası (1'den başlar) */
    public Yatak(int yatakNo) {
        this.yatakNo = yatakNo;
    }

    /**
     * Yatağa bir başvuru yerleştirir.
     *
     * @throws YatakDoluHatasi yatak zaten doluysa
     */
    public void ata(Basvuru basvuru) throws YatakDoluHatasi {
        if (isDolu()) {
            throw new YatakDoluHatasi(yatakNo);
        }
        this.basvuru = basvuru;
    }

    /** Yatağı boşaltır; yatak artık başvuruyu göstermez. */
    public void bosalt() {
        basvuru = null;
    }

    /** @return yatakta hasta varsa true */
    public boolean isDolu() {
        return basvuru != null;
    }

    /** @return yatağın numarası */
    public int getYatakNo() {
        return yatakNo;
    }

    /** @return yatan başvuru; yatak boşsa null */
    public Basvuru getBasvuru() {
        return basvuru;
    }

    /** Satır: yatakNo;protokolNo  (yatak boşsa protokol numarası yerine 0 yazılır) */
    @Override
    public String dosyaSatirinaCevir() {
        int protokolNo = 0;
        if (basvuru != null) {
            protokolNo = basvuru.getProtokolNo();
        }
        return yatakNo + AYRAC + protokolNo;
    }

    /** @return ör. "Yatak 3: Ayşe Yılmaz" ya da "Yatak 3: boş" */
    @Override
    public String toString() {
        if (isDolu()) {
            return "Yatak " + yatakNo + ": " + basvuru.getHasta().getAdSoyad();
        }
        return "Yatak " + yatakNo + ": boş";
    }
}
