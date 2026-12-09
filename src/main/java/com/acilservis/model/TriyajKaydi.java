package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.util.Date;

/*
 * DOSYA  : TriyajKaydi.java
 * GÖREVİ : Bir başvuruda yapılan TEK bir triyajın kalıcı kaydıdır: ne zaman, hangi düzey,
 *          hangi ölçümle, kim yaptı, sistemin önerisi neydi, neden (gerekçe). Bekleme alanında
 *          durumu kötüleşen hasta yeniden triyaj edildiğinde eski kayıt silinmez; başvurunun
 *          triyaj geçmişine yeni bir kayıt eklenir. Başvurunun şimdiki düzeyi en son kayıttır.
 * KAYNAK : Tebliğ madde 8/4: bekleme alanındaki hastaların "aciliyet durumlarının değişmesi
 *          ihtimaline karşı" gözlemle triyaj/takip yapılabilir; bu sınıf o yeniden triyajın izidir.
 * KAVRAM : Değişmez (immutable) sınıf -> alanlar private ve final, setter yok; Date alanının
 *          kopyası saklanır ve kopyası verilir                            Slide01 s.57-59
 * KAVRAM : final sınıf -> alt sınıfla değişmezlik bozulamaz             Slide02 s.55-56
 * KAVRAM : Arayüz uygulama -> Kaydedilebilir                            Slide04 s.17-22
 * İLİŞKİ : Basvuru (geçmişi bir ArrayList'te tutar), VitalBulgu (o da değişmez),
 *          veri.TriyajGecmisiDeposu (triyaj-gecmisi.txt, protokol numarasıyla bağlanır).
 * NEDEN  : Geçmiş "değiştirilemez" olmalı: bir kayıt yazıldıktan sonra düzeyi ya da gerekçesi
 *          sonradan düzeltilemez; düzeltme ancak yeni bir kayıtla yapılır, eskisi görünür kalır.
 */
public final class TriyajKaydi implements Kaydedilebilir {

    private final int protokolNo;
    private final Date zaman;
    private final int duzey;
    /** Ölçümden gelen öneri; ölçüm yoksa ya da kural uymadıysa Triyaj.YAPILMADI. */
    private final int onerilenDuzey;
    /**
     * Ölçüm yapılmadıysa null. Tebliğ madde 8/4 bekleme alanındaki gözlem triyajında vital bulgu
     * almamaya izin verir; ilk triyajda da ölçümsüz kayda izin vermek proje yorumudur.
     */
    private final VitalBulgu vital;
    /** Triyajı yapan personelin sicil numarası; eski ya da örnek veride boş olabilir. */
    private final String yapanSicilNo;
    private final String yapanAdSoyad;
    /** Değişiklik nedeni ya da öneriden az acil seçimin gerekçesi; yoksa boş metin. */
    private final String gerekce;

    /**
     * @param protokolNo    kaydın ait olduğu başvurunun protokol numarası
     * @param zaman         triyajın yapıldığı an
     * @param duzey         seçilen düzey (beş düzeyden biri)
     * @param onerilenDuzey sistemin önerisi; öneri yoksa Triyaj.YAPILMADI
     * @param vital         ölçüm; yapılmadıysa null
     * @param yapanSicilNo  yapan personelin sicil numarası; bilinmiyorsa boş
     * @param yapanAdSoyad  yapan personelin adı soyadı; bilinmiyorsa boş
     * @param gerekce       gerekçe ya da değişiklik nedeni; yoksa boş
     * @throws GecersizVeriHatasi zaman boşsa, düzey ya da öneri geçersizse
     */
    public TriyajKaydi(int protokolNo, Date zaman, int duzey, int onerilenDuzey, VitalBulgu vital,
                       String yapanSicilNo, String yapanAdSoyad, String gerekce) throws GecersizVeriHatasi {
        if (zaman == null) {
            throw new GecersizVeriHatasi("Triyaj zamanı", null, "boş olamaz");
        }
        if (!Triyaj.gecerliMi(duzey)) {
            throw new GecersizVeriHatasi("Triyaj düzeyi", String.valueOf(duzey), "beş düzeyden biri olmalı");
        }
        if (onerilenDuzey != Triyaj.YAPILMADI && !Triyaj.gecerliMi(onerilenDuzey)) {
            throw new GecersizVeriHatasi("Önerilen düzey", String.valueOf(onerilenDuzey), "0 ile 5 arasında olmalı");
        }
        this.protokolNo = protokolNo;
        this.zaman = new Date(zaman.getTime());
        this.duzey = duzey;
        this.onerilenDuzey = onerilenDuzey;
        this.vital = vital;
        this.yapanSicilNo = Kaydedilebilir.temizle(yapanSicilNo);
        this.yapanAdSoyad = Kaydedilebilir.temizle(yapanAdSoyad);
        this.gerekce = Kaydedilebilir.temizle(gerekce);
    }

    /** @return kaydın ait olduğu başvurunun protokol numarası */
    public int getProtokolNo() {
        return protokolNo;
    }

    /** @return triyaj zamanının kopyası */
    public Date getZaman() {
        return new Date(zaman.getTime());
    }

    /** @return seçilen düzey */
    public int getDuzey() {
        return duzey;
    }

    /** @return sistemin önerdiği düzey; öneri yoksa Triyaj.YAPILMADI */
    public int getOnerilenDuzey() {
        return onerilenDuzey;
    }

    /** @return ölçüm; yapılmadıysa null (VitalBulgu değişmez olduğu için paylaşılabilir) */
    public VitalBulgu getVital() {
        return vital;
    }

    /** @return yapan personelin sicil numarası; bilinmiyorsa boş metin */
    public String getYapanSicilNo() {
        return yapanSicilNo;
    }

    /** @return yapan personelin adı soyadı; bilinmiyorsa boş metin */
    public String getYapanAdSoyad() {
        return yapanAdSoyad;
    }

    /** @return gerekçe ya da değişiklik nedeni; yoksa boş metin */
    public String getGerekce() {
        return gerekce;
    }

    /**
     * Seçilen düzey öneriden daha mı az acil? Kodlar küçükten büyüğe öncelik sırasında olduğu
     * için "daha az acil" = "kodu daha büyük".
     *
     * @return öneri vardı ve seçilen düzeyin kodu önerininkinden büyükse true
     */
    public boolean isOnerininAltinda() {
        return onerilenDuzey != Triyaj.YAPILMADI && duzey > onerilenDuzey;
    }

    /**
     * Satır: protokolNo;zaman;düzey;önerilenDüzey;vitalBulgular;yapanSicilNo;yapanAdSoyad;gerekçe
     */
    @Override
    public String dosyaSatirinaCevir() {
        String olcum = "";
        if (vital != null) {
            olcum = vital.dosyaMetni();
        }
        return protokolNo + AYRAC + zaman.getTime() + AYRAC + duzey + AYRAC + onerilenDuzey + AYRAC + olcum
                + AYRAC + yapanSicilNo + AYRAC + yapanAdSoyad + AYRAC + gerekce;
    }

    /** @return ör. "Kırmızı (kategori 2), yapan: Işıl Şimşek, neden: SpO2 düştü" */
    @Override
    public String toString() {
        String metin = Triyaj.adiniVer(duzey);
        if (!yapanAdSoyad.isEmpty()) {
            metin = metin + ", yapan: " + yapanAdSoyad;
        }
        if (isOnerininAltinda()) {
            metin = metin + ", öneriden (" + Triyaj.adiniVer(onerilenDuzey) + ") az acil";
        }
        if (!gerekce.isEmpty()) {
            metin = metin + ", neden: " + gerekce;
        }
        return metin;
    }
}
