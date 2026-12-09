package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.GelisZamaniKarsilastirici;
import com.acilservis.model.Hasta;
import com.acilservis.model.Kaydedilebilir;
import com.acilservis.model.KimligiBilinmeyenHasta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

/*
 * DOSYA  : HastaKayitlari.java
 * GÖREVİ : Hasta listesi üzerindeki arama ve kayıt kurallarını toplar: kimlik numarasıyla (ya da
 *          geçici numarayla) hasta bulmak, kayıtlı hastaya yeni başvuru açılabilir mi denetlemek,
 *          ad-soyadla aramak, hastanın geçmişini tarih sırasıyla vermek. Listeleri değiştirmez,
 *          yetki denetlemez ve kaydetmez; onları AcilServisYonetimi yapar.
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan küçük sınıf  Slide04 s.39-40
 * KAVRAM : Nesneyi metoda (yapıcıya) geçirme -> listeler kopyalanmaz; bu nesne cephenin
 *          listelerinin KENDİSİNE bakar                                      Slide01 s.55-56
 * KAVRAM : ArrayList                                                        Slide01 s.81-88
 * KAVRAM : equals -> hasta karşılaştırması kimlik anahtarına bakar (T.C. ya da geçici numara)
 *                                                                           Slide02 s.41-42
 * KAVRAM : Paket görünürlüğü -> sınıf public değildir; yalnızca yonetim paketi kullanır
 *                                                                           Slide01 s.47-54
 * İLİŞKİ : AcilServisYonetimi her işlemde güncel listelerle bir tane kurar (hastaKayitlari());
 *          KimlikBaglayici de kullanır. model.Hasta, KimligiBilinmeyenHasta, Basvuru,
 *          GelisZamaniKarsilastirici, Kaydedilebilir.kucukHarfe.
 * NEDEN  : AcilServisYonetimi yüklemede listelerine yeni liste nesneleri atar. Bu nesne alan
 *          olarak tutulsaydı eski listelere bakmaya devam ederdi; bu yüzden her işlemde yeniden
 *          kurulur (yalnızca iki referans tutar, ucuzdur).
 * NEDEN  : Geçici numarayla ("KB-0007") normal hasta kaydı açılamaz (kayitliHastayiAl). Açılsaydı
 *          aynı kişiye geçici kayıtta ikinci başvuru açılır, kimlik bağlanınca kişi iki kayda
 *          bölünürdü. Geçici numaralı hasta yalnızca kimligiBilinmeyenKaydet ile açılır.
 */
class HastaKayitlari {

    private final ArrayList<Hasta> hastalar;
    private final ArrayList<Basvuru> basvurular;

    /**
     * @param hastalar   cephenin hasta listesi (kopyalanmaz)
     * @param basvurular cephenin başvuru listesi (kopyalanmaz)
     */
    HastaKayitlari(ArrayList<Hasta> hastalar, ArrayList<Basvuru> basvurular) {
        this.hastalar = hastalar;
        this.basvurular = basvurular;
    }

    /**
     * Hasta listesinde kimlik anahtarıyla (T.C. numarası ya da geçici numara) arar.
     * getTcNo() kullanılmaz: kimliği bilinmeyen hastada null'dır.
     *
     * @param kimlik aranan T.C. kimlik numarası ya da geçici numara
     * @return bu kimlikli hasta; yoksa null
     */
    Hasta kimlikIleBul(String kimlik) {
        for (int i = 0; i < hastalar.size(); i++) {
            // kimlikAnahtari hiçbir hastada null değildir; aranan null gelirse equals false döner.
            if (hastalar.get(i).kimlikAnahtari().equals(kimlik)) {
                return hastalar.get(i);
            }
        }
        return null;
    }

    /**
     * T.C. numarasıyla ya da geçici numarayla hasta arar. Geçici kaydın kimliği bağlanıp kayıt
     * listeden çıkmışsa, o numarayla açılan başvurunun şimdiki (gerçek) hastası bulunur.
     *
     * @param numara aranan T.C. numarası ya da geçici numara
     * @return bulunan hasta; yoksa null
     */
    Hasta numarayaGoreBul(String numara) {
        Hasta hasta = kimlikIleBul(numara);
        if (hasta == null && KimligiBilinmeyenHasta.numaraSirasi(numara) > 0) {
            for (int i = 0; i < basvurular.size(); i++) {
                if (basvurular.get(i).getGeciciKimlikNo().equals(numara)) {
                    hasta = basvurular.get(i).getHasta();
                }
            }
        }
        return hasta;
    }

    /**
     * @param hasta başvurusu aranan hasta
     * @return hastanın kapanmamış başvurusu; yoksa null
     */
    Basvuru acikBasvuruBul(Hasta hasta) {
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            if (basvuru.getHasta().equals(hasta) && basvuru.acikMi()) {
                return basvuru;
            }
        }
        return null;
    }

    /**
     * Normal hasta kaydında bu numarayla kayıtlı hastayı verir ve ona yeni başvuru açılabilir
     * mi denetler.
     *
     * @param tcNo  kayıt ekranında yazılan T.C. numarası
     * @param ad    kayıt ekranında yazılan ad
     * @param soyad kayıt ekranında yazılan soyad
     * @return kayıtlı hasta; bu numarayla kayıtlı hasta yoksa null (yeni hasta kurulacak)
     * @throws GecersizVeriHatasi numara bir geçici numaraysa, ad-soyad kayıttakiyle uyuşmuyorsa
     *                            ya da hastanın açık başvurusu varsa
     */
    Hasta kayitliHastayiAl(String tcNo, String ad, String soyad) throws GecersizVeriHatasi {
        Hasta kayitli = kimlikIleBul(tcNo);
        if (kayitli == null) {
            return null;
        }
        if (!kayitli.kimligiBiliniyorMu()) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo, "geçici numarayla (kimliği bilinmeyen hasta) "
                    + "normal kayıt açılamaz; kimlik öğrenildiyse \"Kimlik bağla\" kullanılmalı");
        }
        adSoyadDenetle(kayitli, ad, soyad);
        if (acikBasvuruBul(kayitli) != null) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo, "bu hastanın kapanmamış bir başvurusu var");
        }
        return kayitli;
    }

    /**
     * Yazılan ad-soyad kayıttakiyle (Türkçe küçük harfle) aynı mı? Yanlış yazılmış ama denetim
     * hanesi tutan bir T.C. numarası, başvuruyu başka bir kişinin dosyasına yazmasın.
     *
     * @param kayitli kayıtlı hasta
     * @param ad      yazılan ad
     * @param soyad   yazılan soyad
     * @throws GecersizVeriHatasi ad ya da soyad kayıttakiyle uyuşmuyorsa
     */
    static void adSoyadDenetle(Hasta kayitli, String ad, String soyad) throws GecersizVeriHatasi {
        if (!Kaydedilebilir.kucukHarfe(ad).equals(Kaydedilebilir.kucukHarfe(kayitli.getAd()))
                || !Kaydedilebilir.kucukHarfe(soyad).equals(Kaydedilebilir.kucukHarfe(kayitli.getSoyad()))) {
            throw new GecersizVeriHatasi("Ad soyad", ad + " " + soyad,
                    "bu T.C. kimlik numarası başka bir ad-soyadla kayıtlı");
        }
    }

    /**
     * Ad ve soyadın parçasıyla arar; büyük-küçük harf fark etmez. Boş bırakılan alan aramayı
     * daraltmaz (contains("") her metin için true verir).
     *
     * @param ad    aranan ad ya da parçası; boş olabilir
     * @param soyad aranan soyad ya da parçası; boş olabilir
     * @return eşleşen hastalar; hiç yoksa boş liste
     * @throws GecersizVeriHatasi ad da soyad da boşsa
     */
    ArrayList<Hasta> adSoyadIleAra(String ad, String soyad) throws GecersizVeriHatasi {
        String arananAd = Kaydedilebilir.kucukHarfe(ad);
        String arananSoyad = Kaydedilebilir.kucukHarfe(soyad);
        if (arananAd.isEmpty() && arananSoyad.isEmpty()) {
            throw new GecersizVeriHatasi("Arama", "", "ad ya da soyaddan en az biri yazılmalı");
        }
        ArrayList<Hasta> bulunanlar = new ArrayList<Hasta>();
        for (int i = 0; i < hastalar.size(); i++) {
            Hasta hasta = hastalar.get(i);
            if (Kaydedilebilir.kucukHarfe(hasta.getAd()).contains(arananAd)
                    && Kaydedilebilir.kucukHarfe(hasta.getSoyad()).contains(arananSoyad)) {
                bulunanlar.add(hasta);
            }
        }
        return bulunanlar;
    }

    /**
     * Hastanın bütün başvuruları (açık ve kapalı, hatalı kayıtlar dahil), en yeni önce.
     * NEDEN: Basvuru'nun doğal sırası (compareTo) muayene önceliğidir; geçmiş için tarih sırası
     * gerekir. Bu yüzden Collections.sort'a GelisZamaniKarsilastirici verilir.
     *
     * @param hasta geçmişi istenen hasta
     * @return hastanın başvuruları, en yeni önce; hiç yoksa boş liste
     */
    ArrayList<Basvuru> gecmis(Hasta hasta) {
        ArrayList<Basvuru> gecmis = new ArrayList<Basvuru>();
        for (int i = 0; i < basvurular.size(); i++) {
            // equals: kimliği bilinen hastada T.C. numarasına, bilinmeyende geçici numaraya bakar.
            if (basvurular.get(i).getHasta().equals(hasta)) {
                gecmis.add(basvurular.get(i));
            }
        }
        Collections.sort(gecmis, new GelisZamaniKarsilastirici(true));
        return gecmis;
    }

    /**
     * Hastanın kapanmış başvurularından en son biteninin üzerinden geçen süre.
     *
     * @param hasta bakılacak hasta
     * @return son çıkıştan bu yana geçen dakika; hiç kapanmış başvurusu yoksa Basvuru.SURE_YOK
     */
    long sonCikistanBeriDakika(Hasta hasta) {
        ArrayList<Basvuru> gecmis = gecmis(hasta);
        Date enSonCikis = null;
        for (int i = 0; i < gecmis.size(); i++) {
            Date cikis = gecmis.get(i).getCikisZamani();
            if (cikis != null && (enSonCikis == null || cikis.after(enSonCikis))) {
                enSonCikis = cikis;
            }
        }
        if (enSonCikis == null) {
            return Basvuru.SURE_YOK;
        }
        long fark = (new Date().getTime() - enSonCikis.getTime()) / 60000;
        // Saat farkı yüzünden eksi çıkmasın.
        if (fark < 0) {
            return 0;
        }
        return fark;
    }
}
