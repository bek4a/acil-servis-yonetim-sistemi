package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : VitalBulgu.java
 * GÖREVİ : Triyaj sırasında ölçülen yaşamsal değerleri tutar: ateş, nabız, tansiyon,
 *          solunum sayısı ve oksijen satürasyonu.
 * KAVRAM : Değişmez (immutable) sınıf -> bütün alanlar private, hiç setter yok, değerler
 *          yalnızca yapıcıda verilir; nesne oluştuktan sonra değişemez   Slide01 s.57-59
 * KAVRAM : final sınıf ve final alanlar                                  Slide02 s.55-56
 * KAVRAM : Sarmalayıcı sınıfların metinden sayıya çevirmesi -> Integer.parseInt,
 *          Double.parseDouble                                            NYP_4 s.7-8
 * KAVRAM : NumberFormatException yakalama                                NYP_4 s.7-8
 * İLİŞKİ : Basvuru ve TriyajKaydi (ölçümü tutar), triyaj.TriyajDegerlendirici (kurallara verir),
 *          arayuz.KayitTriyajYardimcisi (formdan okur).
 * NEDEN  : Bir ölçüm, yapıldığı andaki değeri kaydeder; sonradan değişmemelidir.
 *          Yeni ölçüm yapılırsa yeni bir VitalBulgu nesnesi oluşturulur.
 * UYARI  : Aşağıdaki alt ve üst sınırlar yalnızca yazım hatasını yakalamak içindir
 *          (ör. ateşe 385 yazılması); klinik karar eşiği değildir.
 */
public final class VitalBulgu {

    public static final double ATES_EN_AZ = 30.0;
    public static final double ATES_EN_COK = 45.0;
    public static final int NABIZ_EN_AZ = 20;
    public static final int NABIZ_EN_COK = 250;
    public static final int SISTOLIK_EN_AZ = 40;
    public static final int SISTOLIK_EN_COK = 300;
    public static final int DIYASTOLIK_EN_AZ = 20;
    public static final int DIYASTOLIK_EN_COK = 200;
    public static final int SOLUNUM_EN_AZ = 4;
    public static final int SOLUNUM_EN_COK = 70;
    public static final int SPO2_EN_AZ = 50;
    public static final int SPO2_EN_COK = 100;

    /** Dosyada bu sınıfın alanlarını birbirinden ayıran işaret (satır ayracından farklı). */
    private static final String IC_AYRAC = "|";

    // final alan: değeri yapıcıda bir kez verilir, sonra değiştirilemez.
    private final double ates;
    private final int nabiz;
    private final int sistolik;
    private final int diyastolik;
    private final int solunum;
    private final int spo2;

    /**
     * @param ates       vücut sıcaklığı, santigrat derece
     * @param nabiz      dakikadaki kalp atımı
     * @param sistolik   büyük tansiyon, mmHg
     * @param diyastolik küçük tansiyon, mmHg
     * @param solunum    dakikadaki solunum sayısı
     * @param spo2       oksijen satürasyonu, yüzde
     * @throws GecersizVeriHatasi değerlerden biri giriş sınırlarının dışındaysa
     */
    public VitalBulgu(double ates, int nabiz, int sistolik, int diyastolik, int solunum, int spo2)
            throws GecersizVeriHatasi {
        aralikDenetle("Ateş", ates, ATES_EN_AZ, ATES_EN_COK);
        aralikDenetle("Nabız", nabiz, NABIZ_EN_AZ, NABIZ_EN_COK);
        aralikDenetle("Büyük tansiyon", sistolik, SISTOLIK_EN_AZ, SISTOLIK_EN_COK);
        aralikDenetle("Küçük tansiyon", diyastolik, DIYASTOLIK_EN_AZ, DIYASTOLIK_EN_COK);
        aralikDenetle("Solunum sayısı", solunum, SOLUNUM_EN_AZ, SOLUNUM_EN_COK);
        aralikDenetle("Oksijen satürasyonu", spo2, SPO2_EN_AZ, SPO2_EN_COK);
        if (diyastolik >= sistolik) {
            throw new GecersizVeriHatasi("Tansiyon", sistolik + "/" + diyastolik,
                    "küçük tansiyon büyük tansiyondan küçük olmalı");
        }
        this.ates = ates;
        this.nabiz = nabiz;
        this.sistolik = sistolik;
        this.diyastolik = diyastolik;
        this.solunum = solunum;
        this.spo2 = spo2;
    }

    // Yalnızca getter metotları var; setter olmadığı için nesne değişmezdir.

    /** @return vücut sıcaklığı, °C */
    public double getAtes() {
        return ates;
    }

    /** @return nabız, dakikada */
    public int getNabiz() {
        return nabiz;
    }

    /** @return büyük tansiyon, mmHg */
    public int getSistolik() {
        return sistolik;
    }

    /** @return küçük tansiyon, mmHg */
    public int getDiyastolik() {
        return diyastolik;
    }

    /** @return solunum sayısı, dakikada */
    public int getSolunum() {
        return solunum;
    }

    /** @return oksijen satürasyonu, yüzde */
    public int getSpo2() {
        return spo2;
    }

    /** @return dosyaya yazılacak biçim: ateş|nabız|sistolik|diyastolik|solunum|spo2 */
    public String dosyaMetni() {
        return ates + IC_AYRAC + nabiz + IC_AYRAC + sistolik + IC_AYRAC + diyastolik
                + IC_AYRAC + solunum + IC_AYRAC + spo2;
    }

    /**
     * dosyaMetni() ile yazılmış metinden yeniden nesne üretir.
     * static: henüz ortada bir nesne yokken çağrılır.
     *
     * @param metin dosyadan okunan metin; boşsa vital bulgu alınmamış demektir
     * @return yeni nesne; metin boşsa null
     * @throws GecersizVeriHatasi metin beklenen biçimde değilse
     */
    public static VitalBulgu metindenOlustur(String metin) throws GecersizVeriHatasi {
        if (metin == null || metin.isEmpty()) {
            return null;
        }
        // "|" düzenli ifadede özel anlam taşıdığı için önüne ters bölü konur.
        String[] parca = metin.split("\\|");
        if (parca.length != 6) {
            throw new GecersizVeriHatasi("Vital bulgular", metin, "altı değer bekleniyordu");
        }
        try {
            return new VitalBulgu(Double.parseDouble(parca[0]), Integer.parseInt(parca[1]),
                    Integer.parseInt(parca[2]), Integer.parseInt(parca[3]),
                    Integer.parseInt(parca[4]), Integer.parseInt(parca[5]));
        }
        catch (NumberFormatException ex) {
            // Java'nın istisnası kendi istisnamıza çevrilir; çağıran yer tek tür istisna görür.
            throw new GecersizVeriHatasi("Vital bulgular", metin, "sayıya çevrilemeyen değer var");
        }
    }

    /**
     * Ondalıklı değer için aralık denetimi.
     * KAVRAM: Aşırı yükleme -> aşağıda aynı adda, int parametreli ikinci bir metot var;
     *         derleyici hangisinin çağrılacağına parametre türüne bakarak karar verir
     *         (Slide02 s.24, NYP_Hafta3.1 s.2-5).
     */
    private static void aralikDenetle(String alanAdi, double deger, double enAz, double enCok)
            throws GecersizVeriHatasi {
        if (deger < enAz || deger > enCok) {
            throw new GecersizVeriHatasi(alanAdi, String.valueOf(deger),
                    enAz + " ile " + enCok + " arasında olmalı");
        }
    }

    /** Tam sayı değer için aralık denetimi (yukarıdaki metodun aşırı yüklenmiş hali). */
    private static void aralikDenetle(String alanAdi, int deger, int enAz, int enCok)
            throws GecersizVeriHatasi {
        if (deger < enAz || deger > enCok) {
            throw new GecersizVeriHatasi(alanAdi, String.valueOf(deger),
                    enAz + " ile " + enCok + " arasında olmalı");
        }
    }

    /** @return ör. "Ateş 36.8 °C, nabız 80, tansiyon 120/80, solunum 16, SpO2 %98" */
    @Override
    public String toString() {
        return "Ateş " + ates + " °C, nabız " + nabiz + ", tansiyon " + sistolik + "/" + diyastolik
                + ", solunum " + solunum + ", SpO2 %" + spo2;
    }
}
