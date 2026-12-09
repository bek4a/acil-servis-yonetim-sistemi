package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.Kisi;
import com.acilservis.model.KimligiBilinmeyenHasta;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : KimlikBaglayici.java
 * GÖREVİ : Kimliği bilinmeyen hasta olarak açılmış başvuruya gerçek kimliği bağlamanın
 *          kurallarını uygular: başvurunun taşınacağı hastayı bulur ya da kurar, sonra bağlar
 *          (alerji bilgisini birleştirir, başvurunun hastasını değiştirir, geçici kaydı listeden
 *          çıkarır) ve günlüğe yazılacak cümleyi kurar. Yetki denetimi, işlem öncesi halin
 *          saklanması ve kayıt AcilServisYonetimi.kimlikBagla'dadır.
 * KAVRAM : instanceof ve casting -> başvurunun hastası KimligiBilinmeyenHasta mı?  Slide02 s.34-37
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan küçük sınıf  Slide04 s.39-40
 * KAVRAM : ArrayList; set(yer, eleman) ile elemanı yerinde değiştirme       Slide01 s.81-88
 * İLİŞKİ : AcilServisYonetimi (kimlikBagla her çağrıda bir tane kurar), HastaKayitlari (hasta
 *          arama, açık başvuru, ad-soyad denetimi); model.Basvuru.kimlikBagla, Hasta,
 *          KimligiBilinmeyenHasta, Kisi.tcNoGecerliMi.
 * NEDEN  : Geçici kayıt sessizce silinmez: bütün bilgileri günlük cümlesinde yazar, geçici
 *          numarası başvuruda kalır (Basvuru.getGeciciKimlikNo). Kimlik bağlama geriAl ile geri
 *          alınamaz; yanlış bağlamada başvuru "hatalı kayıt" olarak kapatılır.
 */
class KimlikBaglayici {

    /** Cephenin hasta listesi (kopya değil): geçici kayıt çıkarılır, yeni hasta eklenir. */
    private final ArrayList<Hasta> hastalar;
    private final HastaKayitlari kayitlar;

    /**
     * @param hastalar cephenin hasta listesi (kopyalanmaz)
     * @param kayitlar aynı listeler üzerinde kurulmuş arama nesnesi
     */
    KimlikBaglayici(ArrayList<Hasta> hastalar, HastaKayitlari kayitlar) {
        this.hastalar = hastalar;
        this.kayitlar = kayitlar;
    }

    /**
     * @param basvuru kimlik bağlanacak başvuru
     * @return başvurunun geçici hasta kaydı
     * @throws GecersizVeriHatasi başvurunun hastasının kimliği zaten biliniyorsa
     */
    static KimligiBilinmeyenHasta geciciKaydiAl(Basvuru basvuru) throws GecersizVeriHatasi {
        if (!(basvuru.getHasta() instanceof KimligiBilinmeyenHasta)) {
            throw new GecersizVeriHatasi("Protokol no", String.valueOf(basvuru.getProtokolNo()),
                    "bu başvurunun hastasının kimliği zaten biliniyor");
        }
        return (KimligiBilinmeyenHasta) basvuru.getHasta();
    }

    /**
     * Başvurunun taşınacağı hastayı bulur ya da (listeye eklemeden) kurar.
     *
     * @param basvuru     geçici kayıtla açılmış başvuru
     * @param gecici      geçici hasta kaydı
     * @param tcNo        gerçek T.C. numarası
     * @param ad          gerçek ad
     * @param soyad       gerçek soyad
     * @param dogumTarihi doğum tarihi; null olabilir (yalnızca yeni hastada kullanılır)
     * @param kanGrubu    kan grubu; null ise "Bilinmiyor" (yalnızca yeni hastada kullanılır)
     * @return kayıtlı hasta ya da yeni kurulmuş (henüz listede olmayan) hasta
     * @throws GecersizVeriHatasi T.C. numarası geçersizse, ad-soyad uyuşmuyorsa ya da kayıtlı
     *                            hastanın başka açık başvurusu varsa
     */
    Hasta hedefiBul(Basvuru basvuru, KimligiBilinmeyenHasta gecici, String tcNo, String ad, String soyad,
                    Date dogumTarihi, String kanGrubu) throws GecersizVeriHatasi {
        // Önce biçim: geçici numara biçimindeki bir metin başka bir geçici kaydı bulmasın.
        if (!Kisi.tcNoGecerliMi(tcNo)) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo,
                    "11 haneli olmalı, sıfırla başlamamalı ve denetim haneleri tutmalı");
        }
        Hasta kayitli = kayitlar.kimlikIleBul(tcNo);
        if (kayitli == null) {
            String grup = kanGrubu;
            if (grup == null) {
                grup = Hasta.KAN_GRUPLARI[0];
            }
            Hasta yeni = new Hasta(tcNo, ad, soyad, dogumTarihi, grup, "");
            yeni.setAlerji(gecici.getAlerjiDurumu(), gecici.getAlerjiNotu());
            return yeni;
        }
        HastaKayitlari.adSoyadDenetle(kayitli, ad, soyad);
        if (basvuru.acikMi() && kayitlar.acikBasvuruBul(kayitli) != null) {
            throw new GecersizVeriHatasi("T.C. kimlik no", tcNo, "bu hastanın kapanmamış başka bir başvurusu var");
        }
        return kayitli;
    }

    /**
     * Bağlamayı yapar. Çağıran, bundan ÖNCE hasta listesini ve (kayıtlı hastada) hedefin
     * alerji bilgisini IslemOncesi'nde saklamış olmalıdır.
     * AKIŞ:
     *   1) kayıtlı hastada geçici kaydın alerji bilgisi hedefin kaydına eklenir,
     *   2) başvuru gerçek hastaya bağlanır (geçici numara başvuruda kalır),
     *   3) hasta listesi güncellenir: geçici kaydın başka başvurusu kalmadıysa ve hedef yeni bir
     *      hastaysa yeni hasta geçici kaydın yerine konur (ArrayList.set); geçici kayıt çıkacak ama
     *      hedef zaten kayıtlıysa geçici kayıt silinir; geçici kayıt kalacaksa yeni hasta sona eklenir,
     *   4) geçici kaydın bütün bilgilerini taşıyan günlük cümlesi kurulur.
     *
     * @param basvuru   geçici kayıtla açılmış başvuru
     * @param gecici    geçici hasta kaydı
     * @param hedef     hedefiBul'un verdiği hasta
     * @param yeniHasta hedef listede yoksa (yeni kurulduysa) true
     * @return günlüğe yazılacak cümle
     * @throws GecersizVeriHatasi bağlama model kuralına uymazsa (hedefiBul'dan sonra beklenmez)
     */
    String bagla(Basvuru basvuru, KimligiBilinmeyenHasta gecici, Hasta hedef, boolean yeniHasta)
            throws GecersizVeriHatasi {
        String alerji = null;
        if (!yeniHasta) {
            alerji = hedef.alerjiBilgisiEkle(gecici.getAlerjiDurumu(), gecici.getAlerjiNotu());
        }
        basvuru.kimlikBagla(hedef);
        boolean geciciCikacak = kayitlar.gecmis(gecici).isEmpty();
        if (yeniHasta && geciciCikacak) {
            // Yeni hasta, geçici kaydın listedeki yerini alır. set(yer, eleman) listedeki elemanı
            // yerinde değiştirir; dizideki "a[yer] = eleman"ın karşılığıdır (Slide01 s.85).
            // indexOf, KimligiBilinmeyenHasta.equals ile geçici numarayı karşılaştırır.
            hastalar.set(hastalar.indexOf(gecici), hedef);
        }
        else if (geciciCikacak) {
            hastalar.remove(gecici);
        }
        else if (yeniHasta) {
            hastalar.add(hedef);
        }
        String tur = " (kayıtlı hasta)";
        if (yeniHasta) {
            tur = " (yeni hasta)";
        }
        String mesaj = "Kimlik bağlandı: protokol " + basvuru.getProtokolNo() + ", geçici kayıt [" + gecici
                + "] -> T.C. " + hedef.getTcNo() + tur;
        if (alerji != null) {
            mesaj = mesaj + "; " + alerji;
        }
        return mesaj;
    }
}
