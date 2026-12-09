package com.acilservis.yonetim;

import com.acilservis.model.Basvuru;

import java.util.ArrayList;

/*
 * DOSYA  : GeriAlmaGecmisi.java
 * GÖREVİ : "Geri al" için başvuruların değişiklikten önceki kopyalarını, değişikliği yapan
 *          işlemin koduyla birlikte sırayla tutar. En son değişiklik listenin sonundadır;
 *          kayıtlar yalnızca bellekte durur, program kapanınca silinir.
 * KAVRAM : İç sınıf -> DegisiklikKaydi yalnızca bu sınıfın içinde kullanılır   Slide05 s.18-22
 * KAVRAM : ArrayList                                                    Slide01 s.81-88
 * KAVRAM : ArrayList.lastIndexOf -> başvurunun EN SON kaydının yeri     Slide01 s.81
 * KAVRAM : Kapsülleme -> liste private; dışarı yalnızca tek tek bilgi verilir  Slide01 s.47-54
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan sınıf     Slide04 s.39-40
 * İLİŞKİ : AcilServisYonetimi (ekler, geriAl'da arar ve siler); IslemOncesi (kaydı başarısız
 *          olan işlemde listenin işlem öncesi kopyasına döner).
 * NEDEN  : Eskiden bu liste ve iç sınıfı AcilServisYonetimi'nin içindeydi. Ayrı bir sınıf
 *          olunca "geri alma kaydı nasıl tutulur" sorusunun cevabı tek dosyadadır.
 *          Paket görünürlüğündedir (public değil): yalnızca yonetim paketi kullanır.
 */
class GeriAlmaGecmisi {

    /** Geri alma kayıtları; en son yapılan değişiklik listenin sonundadır. */
    private ArrayList<DegisiklikKaydi> kayitlar = new ArrayList<DegisiklikKaydi>();

    /**
     * Değişiklik başarıyla yapıldıktan sonra önceki hali listenin sonuna ekler.
     *
     * @param oncekiHali değişiklikten önce clone() ile alınan kopya
     * @param islem      değişikliği yapan işlemin kodu (geri alırken aynı yetki aranır)
     */
    void ekle(Basvuru oncekiHali, int islem) {
        kayitlar.add(new DegisiklikKaydi(oncekiHali, islem));
    }

    /**
     * Başvurunun en son kaydını bulur. Kayıtların protokol numaraları aynı sırayla bir listeye
     * alınır; lastIndexOf listede eşit olan SON elemanın yerini verir (Slide01 s.81). Liste
     * eskiden yeniye dizili olduğu için bu, başvurunun en son değişikliğidir.
     *
     * @param protokolNo başvurunun protokol numarası
     * @return kaydın listedeki yeri; bu başvurunun kaydı yoksa -1
     */
    int sonKayitYeri(int protokolNo) {
        ArrayList<Integer> protokoller = new ArrayList<Integer>();
        for (int i = 0; i < kayitlar.size(); i++) {
            protokoller.add(kayitlar.get(i).getOncekiHali().getProtokolNo());
        }
        // lastIndexOf(Object) ister: int, Integer nesnesine çevrilip equals ile karşılaştırılır.
        return protokoller.lastIndexOf(Integer.valueOf(protokolNo));
    }

    /**
     * @param yer sonKayitYeri'nin verdiği yer
     * @return o kayıttaki, değişiklikten önceki kopya
     */
    Basvuru oncekiHali(int yer) {
        return kayitlar.get(yer).getOncekiHali();
    }

    /**
     * @param yer sonKayitYeri'nin verdiği yer
     * @return o değişikliği yapan işlemin kodu (Islem sınıfından)
     */
    int islem(int yer) {
        return kayitlar.get(yer).getIslem();
    }

    /**
     * Geri alınan kaydı listeden çıkarır.
     *
     * @param yer silinecek kaydın yeri
     */
    void sil(int yer) {
        kayitlar.remove(yer);
    }

    /** Bütün kayıtları siler (yeniden yüklemede eski nesnelere ait kayıtlar geçersizdir). */
    void temizle() {
        kayitlar.clear();
    }

    /** @return kayıt sayısı */
    int boyut() {
        return kayitlar.size();
    }

    /**
     * Listenin sığ kopyasını verir: liste yenidir, içindeki kayıtlar ortaktır. Kayıtlar hiç
     * değişmediği için (alanları yalnızca yapıcıda atanır) bu kopya güvenlidir.
     *
     * @return işlem öncesi hal olarak saklanacak kopya
     */
    GeriAlmaGecmisi kopya() {
        GeriAlmaGecmisi kopya = new GeriAlmaGecmisi();
        for (int i = 0; i < kayitlar.size(); i++) {
            kopya.kayitlar.add(kayitlar.get(i));
        }
        return kopya;
    }

    /**
     * Listeyi verilen kopyadaki haline döndürür (eklenen kayıt silinir, silinen geri gelir).
     *
     * @param kopya işlemden önce kopya() ile alınan hal
     */
    void kopyadanYukle(GeriAlmaGecmisi kopya) {
        kayitlar.clear();
        for (int i = 0; i < kopya.kayitlar.size(); i++) {
            kayitlar.add(kopya.kayitlar.get(i));
        }
    }

    /*
     * İÇ SINIF: Geri alma listesindeki tek bir kayıt. Başvurunun değişiklikten önceki
     * kopyasını ve değişikliği yapan işlemin kodunu birlikte tutar; işlem kodu, geri almayı
     * isteyenin o işlemi yapmaya yetkisi olup olmadığına bakmak için gerekir (ör. kayıt
     * görevlisi doktorun taburcu kararını geri alamasın).
     * static: dış sınıfın alanlarını kullanmaz. private: yalnızca bu sınıf kullanır.
     */
    private static class DegisiklikKaydi {

        private Basvuru oncekiHali;
        private int islem;

        /**
         * @param oncekiHali değişiklikten önce alınan kopya
         * @param islem      değişikliği yapan işlemin kodu (Islem sınıfından)
         */
        DegisiklikKaydi(Basvuru oncekiHali, int islem) {
            this.oncekiHali = oncekiHali;
            this.islem = islem;
        }

        /** @return değişiklikten önce alınan kopya */
        public Basvuru getOncekiHali() {
            return oncekiHali;
        }

        /** @return değişikliği yapan işlemin kodu */
        public int getIslem() {
            return islem;
        }
    }
}
