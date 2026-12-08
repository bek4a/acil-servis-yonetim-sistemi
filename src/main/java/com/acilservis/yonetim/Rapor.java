package com.acilservis.yonetim;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : Rapor.java
 * GÖREVİ : Yazılmaya hazır bir raporun içeriğidir: başlık, açıklama, hazırlanma zamanı ve
 *          hazırlayan, bölümler ve sonda gösterilecek özet sayılar. Nasıl yazılacağını (metin,
 *          CSV, HTML) bilmez; onu RaporYazici'nin alt sınıfları bilir.
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> içerik (Rapor, RaporBolumu) ile biçim
 *          (RaporYazici) ayrı sınıflardır; Rapor, RaporBolumu nesnelerinden oluşur  Slide04 s.39-40
 * KAVRAM : Paralel listeler -> özet etiketleri ve değerleri aynı sırada iki listede
 *                                                                        Slide01 s.81-88
 * İLİŞKİ : RaporHazirlayici (doldurur), RaporYazici (yazar), RaporBolumu (bölümler).
 * NEDEN  : İçerik ile biçim ayrıdır: aynı Rapor nesnesi üç biçimde de yazılabilir ve yeni bir
 *          biçim eklemek için içeriği hazırlayan koda dokunulmaz.
 */
public class Rapor {

    private String baslik;
    private String aciklama;
    private Date zaman;
    private String hazirlayan;
    private ArrayList<RaporBolumu> bolumler = new ArrayList<RaporBolumu>();
    private ArrayList<String> ozetEtiketleri = new ArrayList<String>();
    private ArrayList<String> ozetDegerleri = new ArrayList<String>();

    /**
     * @param baslik     raporun başlığı, ör. "ACİL SERVİS GÜNLÜK RAPORU"
     * @param aciklama   başlığın altındaki açıklama (kapsam, kaynaklar); boş olabilir
     * @param zaman      raporun hazırlandığı an
     * @param hazirlayan raporu hazırlayan personelin adı ve rolü
     */
    public Rapor(String baslik, String aciklama, Date zaman, String hazirlayan) {
        this.baslik = baslik;
        this.aciklama = aciklama;
        this.zaman = new Date(zaman.getTime());
        this.hazirlayan = hazirlayan;
    }

    /** @param bolum rapora eklenecek bölüm (eklendiği sırayla yazılır) */
    public void bolumEkle(RaporBolumu bolum) {
        bolumler.add(bolum);
    }

    /**
     * Sonda gösterilecek bir özet sayı ekler.
     *
     * @param etiket ne olduğu, ör. "Yatak doluluğu"
     * @param deger  değeri, ör. "7/12 (%58)"
     */
    public void ozetEkle(String etiket, String deger) {
        ozetEtiketleri.add(etiket);
        ozetDegerleri.add(deger);
    }

    /** @return başlık */
    public String getBaslik() {
        return baslik;
    }

    /** @return açıklama */
    public String getAciklama() {
        return aciklama;
    }

    /** @return hazırlanma anının kopyası */
    public Date getZaman() {
        return new Date(zaman.getTime());
    }

    /** @return hazırlayan */
    public String getHazirlayan() {
        return hazirlayan;
    }

    /** @return bölümlerin kopyası (liste yeni, bölümler ortak) */
    public ArrayList<RaporBolumu> getBolumler() {
        ArrayList<RaporBolumu> kopya = new ArrayList<RaporBolumu>();
        for (int i = 0; i < bolumler.size(); i++) {
            kopya.add(bolumler.get(i));
        }
        return kopya;
    }

    /** @return özet sayıların adedi */
    public int getOzetSayisi() {
        return ozetEtiketleri.size();
    }

    /**
     * @param sira 0'dan başlayan sıra
     * @return o sıradaki özetin etiketi
     */
    public String getOzetEtiketi(int sira) {
        return ozetEtiketleri.get(sira);
    }

    /**
     * @param sira 0'dan başlayan sıra
     * @return o sıradaki özetin değeri
     */
    public String getOzetDegeri(int sira) {
        return ozetDegerleri.get(sira);
    }

    /** @return bütün bölümlerdeki satırların toplamı */
    public int toplamSatirSayisi() {
        int toplam = 0;
        for (int i = 0; i < bolumler.size(); i++) {
            toplam += bolumler.get(i).getSatirSayisi();
        }
        return toplam;
    }
}
