package com.acilservis.yonetim;

import com.acilservis.model.Raporlanabilir;

import java.util.ArrayList;

/*
 * DOSYA  : RaporBolumu.java
 * GÖREVİ : Raporun başlıklı bir bölümüdür (ör. "Muayene bekleyenler"): bölüm başlığını, sütun
 *          başlıklarını ve bölüme giren Raporlanabilir satırları tutar.
 * KAVRAM : ArrayList'in arayüz türünden öğeleri -> listede başvuru, personel ve RaporSatiri
 *          birlikte durabilir                                            Slide01 s.81-88, Slide04 s.17-22
 * KAVRAM : Kapsülleme -> liste dışarıya kopya olarak verilir            Slide01 s.47-54
 * İLİŞKİ : Rapor (bölümleri tutar), RaporHazirlayici (doldurur), RaporYazici (yazar).
 * NEDEN  : Bölüm hangi nesneyi tuttuğunu bilmez, yalnızca Raporlanabilir olduğunu bilir: aynı
 *          bölüm yapısı başvuru, personel ve hazır satırlar için kullanılır.
 */
public class RaporBolumu {

    private String baslik;
    private String[] sutunBasliklari;
    private ArrayList<Raporlanabilir> satirlar = new ArrayList<Raporlanabilir>();

    /**
     * @param baslik          bölüm başlığı
     * @param sutunBasliklari satırların raporAlanlari sırasıyla sütun başlıkları
     */
    public RaporBolumu(String baslik, String[] sutunBasliklari) {
        this.baslik = baslik;
        this.sutunBasliklari = sutunBasliklari;
    }

    /**
     * Bölüme bir satır ekler.
     *
     * @param satir Raporlanabilir'i uygulayan herhangi bir nesne
     */
    public void ekle(Raporlanabilir satir) {
        satirlar.add(satir);
    }

    /** @return bölüm başlığı */
    public String getBaslik() {
        return baslik;
    }

    /** @return sütun başlıklarının kopyası */
    public String[] getSutunBasliklari() {
        String[] kopya = new String[sutunBasliklari.length];
        for (int i = 0; i < sutunBasliklari.length; i++) {
            kopya[i] = sutunBasliklari[i];
        }
        return kopya;
    }

    /** @return satırların kopyası (liste yeni, satırlar ortak) */
    public ArrayList<Raporlanabilir> getSatirlar() {
        ArrayList<Raporlanabilir> kopya = new ArrayList<Raporlanabilir>();
        for (int i = 0; i < satirlar.size(); i++) {
            kopya.add(satirlar.get(i));
        }
        return kopya;
    }

    /** @return bölümdeki satır sayısı */
    public int getSatirSayisi() {
        return satirlar.size();
    }
}
