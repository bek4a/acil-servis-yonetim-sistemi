package com.acilservis.arayuz;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Triyaj;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : TakipMetinleri.java
 * GÖREVİ : Hastayı takip eden dört ekranın (Bekleme listesi, Muayene, Özet, Yataklar) ve hasta
 *          kartının ortak metinlerini kurar: süre hedefinin ne kadar aşıldığı, süre hedefi
 *          durumu ("hedef içinde muayeneye alındı" ...), uzun bekleme eşiğinin açıklaması, bir
 *          günden uzun süreler ("1 gün 3 sa"), tablodaki hasta adı ve yaşı (kimliği bilinmeyen
 *          hasta için geçici numara ve yaklaşık yaş), hasta geçmişinin tek satırlık özeti.
 * KAVRAM : static yardımcı metotlar, private yapıcı                     Slide01 s.41-43, s.47-54
 * KAVRAM : Date ve getTime() -> iki an arasındaki milisaniye             Slide01 s.36-37
 * KAVRAM : Referans ve null -> muayene zamanı yoksa getMuayeneZamani() null döner  Slide01 s.28-31
 * KAVRAM : instanceof -> kimliği bilinmeyen hastanın kendine özgü bilgisi  Slide02 s.37
 * KAVRAM : ArrayList üzerinde klasik for döngüsü                         Slide01 s.81-88
 * İLİŞKİ : Basvuru (hedefAsildiMi, hedefIcindeMuayeneEdildiMi, zamanlar), Triyaj (hedefDakika,
 *          hedefMetni), Bicim (dakikaMetni, kisaDuzeyAdi), BeklemeDenetleyici, OzetDenetleyici,
 *          BasvuruKartiDenetleyici, BasvuruGecmisiDenetleyici, YatakDenetleyici.
 *          Sınıf JavaFX kullanmaz; TakipEkranSinamalari onu pencere açmadan sınar.
 * NEDEN  : "Süre hedefi" metinleri birden çok ekranda görünür ve Tebliğ'e dayanır; cümle tek yerde
 *          kurulursa hiçbir ekran Tebliğ'in söylemediği bir şeyi yazamaz. Hedefin kendisi
 *          (dakika ve "Tebliğ Ek-4" kaynağı) her zaman çekirdekten gelir: Triyaj.hedefMetni.
 *          Sürenin gelişten ölçülmesi çekirdeğin proje yorumudur ve ekranda öyle yazılır.
 */
public final class TakipMetinleri {

    /** Bir dakikanın milisaniyesi. */
    public static final long DAKIKA_MS = 60000L;

    /** Bir günün dakikası. */
    public static final long GUN_DAKIKA = 1440L;

    /**
     * Sürenin nereden ölçüldüğünü söyleyen cümle; ekranda bir kez görünür. Ek-4 sürenin başlangıç
     * anını yazmaz; gelişten ölçmek çekirdeğin proje yorumudur (bkz. Triyaj dosya başı NEDEN).
     */
    public static final String GELISTEN_OLCULUR = "Süre gelişten ölçülür (proje yorumu).";

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private TakipMetinleri() {
    }

    /**
     * Süre hedefinin kaç dakika aşıldığını hesaplar. Hasta muayeneye alındıysa süre muayene
     * anında, kapandıysa çıkışta, hâlâ bekliyorsa verilen anda durur (Basvuru.hedefAsildiMi ile
     * aynı kural).
     *
     * @param basvuru bakılacak başvuru
     * @param simdi   açık başvuruda sürenin hesaplanacağı an
     * @return hedefin aşıldığı tam dakika (0 = bir dakikadan az); hedef aşılmadıysa ya da
     *         düzeyin hedefi yoksa -1
     */
    public static long hedefAsimDakikasi(Basvuru basvuru, Date simdi) {
        if (!basvuru.hedefAsildiMi(simdi)) {
            return -1;
        }
        // Bitiş anı: önce muayene, yoksa çıkış, o da yoksa "şimdi" (getter null verebilir).
        Date bitis = basvuru.getMuayeneZamani();
        if (bitis == null) {
            bitis = basvuru.getCikisZamani();
        }
        if (bitis == null) {
            bitis = simdi;
        }
        long gecen = bitis.getTime() - basvuru.getGelisZamani().getTime();
        return (gecen - basvuru.hedefDakikasi() * DAKIKA_MS) / DAKIKA_MS;
    }

    /**
     * @param asimDakikasi hedefAsimDakikasi'nın sonucu
     * @return ör. "31 dk aşıldı", "1 dk'dan az aşıldı"; aşım yoksa (eksi değer) boş metin
     */
    public static String asimKisaMetni(long asimDakikasi) {
        if (asimDakikasi < 0) {
            return "";
        }
        if (asimDakikasi == 0) {
            return "1 dk'dan az aşıldı";
        }
        return Bicim.dakikaMetni(asimDakikasi) + " aşıldı";
    }

    /**
     * Dar yerler (tablo hücresi, özet kartı) için aşımın en kısa yazımı.
     *
     * @param asimDakikasi hedefAsimDakikasi'nın sonucu
     * @return ör. "+31 dk", "+2 sa 5 dk", "+1 dk'dan az"; aşım yoksa (eksi değer) boş metin
     */
    public static String asimArtiMetni(long asimDakikasi) {
        if (asimDakikasi < 0) {
            return "";
        }
        if (asimDakikasi == 0) {
            return "+1 dk'dan az";
        }
        return "+" + Bicim.dakikaMetni(asimDakikasi);
    }

    /**
     * Süre hedefi aşılmış bekleyenin bant ya da ipucu metni.
     *
     * @param basvuru hedefi aşılmış başvuru
     * @param simdi   sürenin hesaplanacağı an
     * @return ör. "Kırmızı 2 · hedef: 10 dakika içinde (Tebliğ Ek-4) · gelişten 41 dk geçti,
     *         31 dk aşıldı"
     */
    public static String hedefAsimMetni(Basvuru basvuru, Date simdi) {
        long gecen = (simdi.getTime() - basvuru.getGelisZamani().getTime()) / DAKIKA_MS;
        return Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu()) + Bicim.AYRAC + "hedef: "
                + Triyaj.hedefMetni(basvuru.getTriyajKodu()) + Bicim.AYRAC + "gelişten "
                + Bicim.dakikaMetni(gecen) + " geçti, " + asimKisaMetni(hedefAsimDakikasi(basvuru, simdi));
    }

    /**
     * Başvurunun süre hedefine göre durumunu tek satırda yazar (hasta kartı için).
     * AKIŞ:
     *   1) düzeyin hedefi yoksa çekirdeğin cümlesi ("Tebliğde süre hedefi yok") yazılır,
     *   2) muayeneye alındıysa hedef içinde mi, dışında mı alındığı yazılır,
     *   3) hâlâ bekliyorsa ne kadar zaman geçtiği ve hedefin aşılıp aşılmadığı yazılır.
     *
     * @param basvuru bakılacak başvuru
     * @param simdi   açık başvuruda sürenin hesaplanacağı an
     * @return ör. "10 dakika içinde (Tebliğ Ek-4) · hedef aşıldı: gelişten 26 dk sonra muayeneye alındı"
     */
    public static String sureHedefiDurumu(Basvuru basvuru, Date simdi) {
        int kod = basvuru.getTriyajKodu();
        if (kod == Triyaj.YAPILMADI) {
            return "Triyaj yapılınca belli olur";
        }
        String hedef = Triyaj.hedefMetni(kod);
        if (basvuru.hedefDakikasi() == Triyaj.HEDEF_YOK) {
            return hedef;
        }
        if (basvuru.getMuayeneZamani() != null) {
            String sure = "gelişten " + Bicim.dakikaMetni(basvuru.muayeneyeKadarDakika()) + " sonra muayeneye alındı";
            if (basvuru.hedefIcindeMuayeneEdildiMi()) {
                return hedef + Bicim.AYRAC + "hedef içinde: " + sure;
            }
            return hedef + Bicim.AYRAC + "hedef aşıldı: " + sure;
        }
        if (basvuru.getDoktor() != null) {
            // Eski kayıt: muayene edilmiş ama muayene zamanı yazılmamış; süre bilinemez.
            return hedef + Bicim.AYRAC + "muayene zamanı kayıtlı değil (eski kayıt)";
        }
        long gecen = (simdi.getTime() - basvuru.getGelisZamani().getTime()) / DAKIKA_MS;
        if (basvuru.hedefAsildiMi(simdi)) {
            return hedef + Bicim.AYRAC + "gelişten " + Bicim.dakikaMetni(gecen) + " geçti, "
                    + asimKisaMetni(hedefAsimDakikasi(basvuru, simdi));
        }
        return hedef + Bicim.AYRAC + "henüz aşılmadı (gelişten " + Bicim.dakikaMetni(gecen) + ")";
    }

    /**
     * @param esikDakika AcilServisYonetimi.getUzunBeklemeEsigiDakika()
     * @return ör. "Eşik 2 sa (120 dk): yerel ayar / proje varsayımı, Tebliğde böyle bir süre yok"
     */
    public static String uzunBeklemeEsigiMetni(int esikDakika) {
        String esik = esikDakika + " dk";
        if (esikDakika >= 60) {
            esik = Bicim.dakikaMetni(esikDakika) + " (" + esikDakika + " dk)";
        }
        return "Eşik " + esik + ": yerel ayar / proje varsayımı, Tebliğde böyle bir süre yok";
    }

    /**
     * Bir günden uzun süreleri gün ve saatle yazar ("son çıkıştan bu yana" gibi uzun aralıklar).
     *
     * @param dakika süre, dakika; bilinmiyorsa eksi (Basvuru.SURE_YOK)
     * @return ör. "45 dk", "3 sa 10 dk", "1 gün 3 sa", "2 gün"; bilinmiyorsa "bilinmiyor"
     */
    public static String gunSaatMetni(long dakika) {
        if (dakika < GUN_DAKIKA) {
            return Bicim.dakikaMetni(dakika);
        }
        long gun = dakika / GUN_DAKIKA;
        long saat = (dakika % GUN_DAKIKA) / 60;
        if (saat == 0) {
            return gun + " gün";
        }
        return gun + " gün " + saat + " sa";
    }

    /**
     * Tablo ve liste satırlarında hastanın kısa adı. Kimliği bilinmeyen hastada geçici numara
     * öne alınır; adın yerinde boşluk ya da "null" görünmez.
     *
     * @param hasta yazılacak hasta
     * @return ör. "Ayşe Kaya" ya da "KB-0001 · kimliği bilinmiyor"
     */
    public static String tabloAdi(Hasta hasta) {
        if (hasta instanceof KimligiBilinmeyenHasta) {
            return hasta.kimlikAnahtari() + Bicim.AYRAC + "kimliği bilinmiyor";
        }
        return hasta.getAdSoyad();
    }

    /**
     * @param hasta yaşı yazılacak hasta
     * @return ör. "34"; kimliği bilinmeyen hastada tahmin "~45"; doğum tarihi bilinmiyorsa "—"
     */
    public static String yasMetni(Hasta hasta) {
        int yas = hasta.yasHesapla();
        if (hasta instanceof KimligiBilinmeyenHasta) {
            return "~" + yas;
        }
        if (yas < 0) {
            return "—";
        }
        return String.valueOf(yas);
    }

    /**
     * Hasta geçmişinde, gösterilen başvurunun dışında kaç başvuru olduğunu sayar.
     *
     * @param gecmis AcilServisYonetimi.hastaGecmisi sonucu
     * @param acik   ekranda gösterilen başvuru; null olabilir
     * @return öbür başvuruların sayısı
     */
    public static int oncekiBasvuruSayisi(ArrayList<Basvuru> gecmis, Basvuru acik) {
        int sayi = 0;
        for (int i = 0; i < gecmis.size(); i++) {
            // Basvuru.equals protokol numarasını karşılaştırır (Slide02 s.41-42).
            if (!gecmis.get(i).equals(acik)) {
                sayi++;
            }
        }
        return sayi;
    }

    /**
     * Hasta kartındaki "Geçmiş" satırı.
     *
     * @param oncekiSayisi       gösterilen başvuru dışındaki başvuru sayısı
     * @param sonCikistanBeriDak sonCikistanBeriDakika sonucu; kapanmış başvuru yoksa eksi
     * @return ör. "İlk başvurusu", "2 başka başvuru · son çıkış 1 gün 3 sa önce"
     */
    public static String gecmisOzeti(int oncekiSayisi, long sonCikistanBeriDak) {
        if (oncekiSayisi == 0) {
            return "İlk başvurusu";
        }
        String metin = oncekiSayisi + " başka başvuru";
        if (sonCikistanBeriDak >= 0) {
            metin = metin + Bicim.AYRAC + "son çıkış " + gunSaatMetni(sonCikistanBeriDak) + " önce";
        }
        return metin;
    }
}
