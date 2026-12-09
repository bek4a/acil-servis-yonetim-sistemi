package com.acilservis.yonetim;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Hemsire;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : SunumVerisi.java
 * GÖREVİ : Boş bir veri klasörünü, her seferinde aynı görünen uydurma bir nöbetle doldurur;
 *          uygulama "sunum kipinde" geçici bir klasörle açıldığında ekranlar hep aynı tabloyu
 *          gösterir. Senaryo sabittir: son altı saate yayılmış 30 başvuru, her düzey ve her aşama,
 *          üç dolu gözlem yatağı, Ek-4 süre hedefini aşmış iki Kırmızı 2 hasta, bir kimliği
 *          bilinmeyen hasta, dün de gelmiş (geçmişi olan) bir hasta ve üç varsayılan hesap.
 * KAVRAM : Paralel diziler -> her başvurunun "kaç dakika önce", aşama, düzey, geliş şekli ve
 *          hastanın yaşı aynı sıradaki dizi gözlerindedir                  Slide01 s.70-73, NYP_Hafta3.1 s.6
 * KAVRAM : Random ve tohum -> adlar ve T.C. numaraları OrnekVeriUretici'den sabit tohumla
 *          gelir; aynı tohum her seferinde aynı hastaları üretir           Slide01 s.38-39
 * KAVRAM : static fabrika metodu, private yapıcı                          Slide01 s.41-43
 * KAVRAM : finally -> doldurma yarıda kalsa da veri kilidi bırakılır     Slide03 s.24
 * İLİŞKİ : AcilServisYonetimi (sunumVerisiOlustur buraya devreder; başvurular ornekBasvuruEkle
 *          ve yatakAta ile eklenir), OrnekVeriUretici (uydurma hasta), TriyajKaydi, VitalBulgu.
 * NEDEN  : Rastgele örnek veri (OrnekVeriUretici.sistemiDoldur) her tohumda başka bir tablo verir;
 *          ölçümler rastgele olduğu için "hedefi aşan" sayısı bile değişebilir. Sunumda ve rapor
 *          görüntülerinde aynı tablo gerekir: aşamalar, düzeyler ve süreler burada elle yazılmıştır.
 *          Zamanlar çalıştırıldığı ana göre geriye doğru hesaplanır, bu yüzden bekleme süreleri
 *          de her açılışta aynıdır. Protokol numaraları ancak yeni açılmış bir programda (sunum
 *          kipi) 1'den başlar; aynı programda daha önce başvuru açıldıysa numaralar kayar.
 * NEDEN  : Bütün kişiler uydurmadır; ölçümler her düzeyin Ek-4 ölçütüne (ya da proje
 *          varsayımı eşiğine) uyacak biçimde seçilmiştir, böylece öneri ile düzey birbirini tutar.
 */
public final class SunumVerisi {

    /** Uydurma hastaların tohumu (sunumun tarihi; anlamı yoktur, sabit olması yeter). */
    public static final long TOHUM = 20261208L;

    /** İlk açılışta oluşturulan yönetici doktorun kullanıcı adı ve şifresi (varsayılan hesap). */
    private static final String YONETICI = "elif";
    private static final String SIFRE = "1234";

    // ---- senaryo: i. başvuru, i. gözlerin hepsiyle anlatılır (en eski geliş önce)
    private static final int[] DAKIKA_ONCE = {
            350, 335, 320, 300, 290, 275, 260, 250, 240, 225, 210, 195, 180, 165, 150,
            135, 120, 105, 95, 85, 75, 62, 50, 41, 33, 26, 18, 12, 7, 3};
    private static final int[] ASAMA = {
            Durum.TABURCU, Durum.SEVK, Durum.TABURCU, Durum.YATIS, Durum.TABURCU,
            Durum.AYRILDI, Durum.TABURCU, Durum.TEDAVI_RET, Durum.TABURCU, Durum.HATALI_KAYIT,
            Durum.SEVK, Durum.TABURCU, Durum.GOZLEMDE, Durum.GOZLEMDE, Durum.TABURCU,
            Durum.GOZLEMDE, Durum.MUAYENEDE, Durum.AYRILDI, Durum.MUAYENEDE, Durum.MUAYENE_BEKLIYOR,
            Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR,
            Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR,
            Durum.TRIYAJ_BEKLIYOR, Durum.TRIYAJ_BEKLIYOR, Durum.TRIYAJ_BEKLIYOR};
    private static final int[] DUZEY = {
            Triyaj.SARI_2, Triyaj.KIRMIZI_2, Triyaj.YESIL, Triyaj.KIRMIZI_1, Triyaj.SARI_1,
            Triyaj.YAPILMADI, Triyaj.YESIL, Triyaj.SARI_2, Triyaj.SARI_2, Triyaj.YAPILMADI,
            Triyaj.SARI_1, Triyaj.YESIL, Triyaj.KIRMIZI_2, Triyaj.SARI_1, Triyaj.SARI_2,
            Triyaj.SARI_2, Triyaj.SARI_1, Triyaj.YESIL, Triyaj.KIRMIZI_2, Triyaj.YESIL,
            Triyaj.SARI_2, Triyaj.SARI_1, Triyaj.YESIL, Triyaj.KIRMIZI_2, Triyaj.SARI_2,
            Triyaj.KIRMIZI_2, Triyaj.SARI_2, Triyaj.YAPILMADI, Triyaj.YAPILMADI, Triyaj.YAPILMADI};
    private static final boolean[] AMBULANSLA = {
            false, true, false, true, false, false, false, false, true, false,
            true, false, true, false, false, false, false, false, true, false,
            false, true, false, true, false, false, true, false, true, false};
    /** Hastanın yaşı (şikâyetle uyumlu seçildi); kimliği bilinmeyen sırada kullanılmaz (0). */
    private static final int[] YAS = {
            34, 71, 22, 63, 41, 58, 19, 27, 82, 30, 49, 66, 0, 55, 37,
            74, 24, 31, 79, 26, 45, 68, 29, 61, 52, 77, 33, 20, 85, 38};
    private static final String[] SIKAYETLER = {
            "Karın ağrısı", "Nefes darlığı", "Boğaz ağrısı", "Göğüs ağrısı", "Baş ağrısı", "Baş dönmesi",
            "Bilek burkulması", "Yüksek ateş", "Düşme sonrası kalça ağrısı", "Kesik yarası"};
    private static final String[] TANILAR = {
            "Gastroenterit", "Üst solunum yolu enfeksiyonu", "Yumuşak doku travması", "Gerilim tipi baş ağrısı"};

    /** Kimliği bilinmeyen hastanın sırası (bilinci kapalı getirilen, gözlemdeki Kırmızı 2). */
    private static final int KIMLIGI_BILINMEYEN = 12;
    /** Dün de gelmiş, geçmişi olan hastanın sırası. */
    private static final int GERI_DONEN = 20;
    /** Bekleme alanında Sarı 2'den Kırmızı 2'ye yeniden triyaj edilen hastanın sırası. */
    private static final int YENIDEN_TRIYAJ = 25;

    private AcilServisYonetimi yonetim;
    private OrnekVeriUretici uretici = new OrnekVeriUretici(TOHUM);
    private Doktor doktor;
    private Personel triyajHemsiresi;
    private Date simdi = new Date();

    /**
     * private: nesne yalnızca olustur() içinde kurulur.
     *
     * @param yonetim oturumu yönetici doktorla açılmış sistem
     */
    private SunumVerisi(AcilServisYonetimi yonetim) {
        this.yonetim = yonetim;
    }

    /**
     * Boş klasörü sunum verisiyle doldurur.
     * AKIŞ:
     *   1) klasör var ve içi doluysa durulur (dolu bir klasörün üzerine yazılmaz),
     *   2) klasör yeni bir yönetim nesnesiyle açılır: ilk açılış üç varsayılan hesabı oluşturur,
     *   3) yönetici doktorla oturum açılır, senaryodaki başvurular sırayla eklenir,
     *   4) iş bitince (başarısız olsa da) yönetim nesnesi kapatılır, kilit bırakılır.
     *
     * @param klasor var olmayan ya da boş klasör
     * @return eklenen başvuru sayısı (geri dönen hastanın dünkü başvurusu dahil)
     * @throws GecersizVeriHatasi klasör boş değilse (alan adı "Klasör")
     * @throws AcilServisHatasi   veri yazılamazsa ya da bir ekleme reddedilirse (program hatası)
     */
    public static int olustur(File klasor) throws AcilServisHatasi {
        String[] icerik = klasor.list();
        if (icerik != null && icerik.length > 0) {
            throw new GecersizVeriHatasi("Klasör", klasor.getAbsolutePath(),
                    "boş olmalı; sunum verisi dolu bir klasörün üzerine yazılmaz");
        }
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        try {
            yonetim.girisYap(YONETICI, SIFRE);
            SunumVerisi veri = new SunumVerisi(yonetim);
            return veri.doldur();
        }
        finally {
            yonetim.kapat();
        }
    }

    /**
     * Senaryodaki başvuruları sırayla ekler; geri dönen hastanın dünkü başvurusu da eklenir.
     *
     * @return eklenen başvuru sayısı
     * @throws AcilServisHatasi bir ekleme reddedilirse
     */
    private int doldur() throws AcilServisHatasi {
        doktor = (Doktor) yonetim.getAktifPersonel();
        triyajHemsiresi = hemsireBul();
        int eklenen = 0;
        for (int i = 0; i < DAKIKA_ONCE.length; i++) {
            Hasta hasta = hastaKur(i);
            if (i == GERI_DONEN) {
                dunkuBasvuruyuEkle(hasta);
                eklenen++;
            }
            Date gelis = dakikaOnce(DAKIKA_ONCE[i]);
            Basvuru basvuru = new Basvuru(hasta, SIKAYETLER[i % SIKAYETLER.length], gelisSekli(i), gelis);
            asamayaGetir(basvuru, i, gelis);
            yonetim.ornekBasvuruEkle(basvuru);
            if (ASAMA[i] == Durum.GOZLEMDE) {
                // Gözleme alma yatakla birlikte yapılmalı (bkz. ornekBasvuruEkle); ilk boş yatak.
                yonetim.yatakAta(basvuru.getProtokolNo());
            }
            eklenen++;
        }
        return eklenen;
    }

    /**
     * @param i senaryodaki sıra
     * @return o sıradaki hasta: kimliği bilinmeyen sırada geçici kayıt, öbürlerinde uydurma hasta
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    private Hasta hastaKur(int i) throws GecersizVeriHatasi {
        // Üretici her sırada çağrılır: bir hastanın değişmesi sonraki hastaları kaydırmasın.
        Hasta uydurma = uretici.hastaUret();
        if (i == KIMLIGI_BILINMEYEN) {
            return new KimligiBilinmeyenHasta(45, "Erkek",
                    "Lacivert mont, sağ elinde gümüş yüzük; otobüs durağında bulundu (sunum verisi)");
        }
        // Doğum tarihi rastgele sayı çekmeden, sabit yaştan hesaplanır: tohumdan gelen öbür
        // değerler (ad, T.C., ölçüm) kaymaz. Ekranlarda "yaşı bilinmiyor" yerine yaş görünür.
        uydurma.setDogumTarihi(dogumTarihi(YAS[i], i));
        return uydurma;
    }

    /**
     * @param yas istenen yaş (tam yıl)
     * @param i   senaryodaki sıra; doğum günleri birbirinden farklı olsun diye kullanılır
     * @return bugünden yas yıl ve (30 + 7i) gün önceki tarih; yaş tam olarak yas çıkar
     */
    private Date dogumTarihi(int yas, int i) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(simdi);
        takvim.add(Calendar.YEAR, -yas);
        takvim.add(Calendar.DAY_OF_YEAR, -(30 + 7 * i));
        return takvim.getTime();
    }

    /**
     * Geri dönen hastanın dün gelip taburcu edildiği başvuruyu ekler (hasta geçmişinde görünsün).
     *
     * @param hasta geri dönen hasta (bugünkü başvurusuyla aynı nesne)
     * @throws AcilServisHatasi ekleme reddedilirse
     */
    private void dunkuBasvuruyuEkle(Hasta hasta) throws AcilServisHatasi {
        // Dün bu saatten iki saat önce (26 saat önce) gelmiş.
        Date gelis = dakikaOnce(26 * 60);
        Basvuru dunku = new Basvuru(hasta, "Karın ağrısı", Basvuru.AYAKTAN, gelis);
        dunku.triyajUygula(triyajKaydi(dunku, Triyaj.SARI_2, vitalSec(Triyaj.SARI_2), dakikaSonra(gelis, 4), ""));
        dunku.muayeneyeAl(doktor, dakikaSonra(gelis, 35));
        dunku.kapat(Durum.TABURCU, "Gastroenterit; diyet önerildi, şikâyet artarsa yeniden gelmesi söylendi",
                dakikaSonra(gelis, 110));
        yonetim.ornekBasvuruEkle(dunku);
    }

    /**
     * Başvuruyu senaryodaki aşamasına kadar geçmiş zamanlarla ilerletir.
     * AKIŞ:
     *   1) hatalı kayıt ve triyajdan önce ayrılan hemen kapanır,
     *   2) triyaj kaydı işlenir (yeniden triyaj sırasında bir de ikinci kayıt),
     *   3) muayene bekleyen burada kalır; triyajdan sonra ayrılan kapanır,
     *   4) muayeneye alınır; muayenede ve gözlemde (yatak sonra) olan burada kalır,
     *   5) kalanlar tedavi reddiyle ya da çıkış kararıyla kapanır.
     *
     * @param basvuru triyaj bekleyen başvuru
     * @param i       senaryodaki sıra
     * @param gelis   geliş zamanı
     * @throws GecersizVeriHatasi bir geçiş reddedilirse (senaryo hatası, beklenmez)
     */
    private void asamayaGetir(Basvuru basvuru, int i, Date gelis) throws GecersizVeriHatasi {
        int asama = ASAMA[i];
        int dk = DAKIKA_ONCE[i];
        if (asama == Durum.HATALI_KAYIT) {
            basvuru.hataliKayitOlarakKapat("Aynı hasta için ikinci kez açılmış (sunum verisi)", dakikaSonra(gelis, 5));
            return;
        }
        if (DUZEY[i] == Triyaj.YAPILMADI) {
            if (asama == Durum.AYRILDI) {
                basvuru.muayeneOlmadanAyrildi("Triyaja çağrıldığında yoktu (sunum verisi)", dakikaSonra(gelis, 30));
            }
            return;
        }
        triyajlariIsle(basvuru, i, gelis);
        if (asama == Durum.MUAYENE_BEKLIYOR) {
            return;
        }
        if (asama == Durum.AYRILDI) {
            basvuru.muayeneOlmadanAyrildi("Muayeneye üç kez çağrıldı, yoktu (sunum verisi)", dakikaSonra(gelis, 60));
            return;
        }
        Date muayene = muayeneZamani(DUZEY[i], gelis, dk);
        basvuru.muayeneyeAl(doktor, muayene);
        if (asama == Durum.MUAYENEDE || asama == Durum.GOZLEMDE) {
            return;
        }
        Date kapanis = dakikaSonra(gelis, dk * 2 / 3);
        if (asama == Durum.TEDAVI_RET) {
            basvuru.tedaviyiReddetti("Hekim bilgilendirdi, hasta tedaviyi kabul etmedi; ret belgesi imzalandı "
                    + "(sunum verisi)", kapanis);
        }
        else {
            basvuru.kapat(asama, TANILAR[i % TANILAR.length], kapanis);
        }
    }

    /**
     * Başvurunun triyaj kayıtlarını işler: ilk triyaj; yeniden triyaj sırasındaki hastada önce
     * Sarı 2, on dakika sonra satürasyon düşünce Kırmızı 2.
     *
     * @param basvuru triyaj bekleyen başvuru
     * @param i       senaryodaki sıra
     * @param gelis   geliş zamanı
     * @throws GecersizVeriHatasi kayıt reddedilirse (beklenmez)
     */
    private void triyajlariIsle(Basvuru basvuru, int i, Date gelis) throws GecersizVeriHatasi {
        if (i == YENIDEN_TRIYAJ) {
            basvuru.triyajUygula(triyajKaydi(basvuru, Triyaj.SARI_2, vitalSec(Triyaj.SARI_2), dakikaSonra(gelis, 2), ""));
            basvuru.triyajUygula(triyajKaydi(basvuru, Triyaj.KIRMIZI_2, vitalSec(Triyaj.KIRMIZI_2),
                    dakikaSonra(gelis, 12), "Bekleme alanında satürasyon %87'ye düştü (sunum verisi)"));
            return;
        }
        // Kırmızı 1 "hiç bekletilmeden": triyaj gelişten 10 saniye sonra.
        Date zaman = new Date(gelis.getTime() + 10000L);
        if (DUZEY[i] != Triyaj.KIRMIZI_1) {
            zaman = dakikaSonra(gelis, 1 + i % 3);
        }
        basvuru.triyajUygula(triyajKaydi(basvuru, DUZEY[i], vitalSec(DUZEY[i]), zaman, ""));
    }

    /**
     * Muayeneye alınma zamanı: Kırmızı 1 aynı dakikada (hiç bekletilmeden), Kırmızı 2 altı-sekiz
     * dakika sonra (10 dakika hedefinin içinde), öbürleri gelişten sonra geçen sürenin üçte birinde.
     *
     * @param duzey triyaj düzeyi
     * @param gelis geliş zamanı
     * @param dk    kaç dakika önce geldiği
     * @return muayene zamanı
     */
    private static Date muayeneZamani(int duzey, Date gelis, int dk) {
        if (duzey == Triyaj.KIRMIZI_1) {
            return new Date(gelis.getTime() + 30000L);
        }
        if (duzey == Triyaj.KIRMIZI_2) {
            return dakikaSonra(gelis, 6 + dk % 3);
        }
        return dakikaSonra(gelis, dk / 3);
    }

    /**
     * Triyaj kaydı: yapan triyaj hemşiresidir, öneri ölçümden hesaplanır.
     *
     * @param basvuru triyaj edilen başvuru
     * @param duzey   seçilen düzey
     * @param vital   ölçüm
     * @param zaman   triyaj zamanı
     * @param gerekce değişiklik nedeni; ilk triyajda boş
     * @return triyaj kaydı
     * @throws GecersizVeriHatasi düzey geçersizse (beklenmez)
     */
    private TriyajKaydi triyajKaydi(Basvuru basvuru, int duzey, VitalBulgu vital, Date zaman, String gerekce)
            throws GecersizVeriHatasi {
        return new TriyajKaydi(basvuru.getProtokolNo(), zaman, duzey, AcilServisYonetimi.triyajOner(vital), vital,
                triyajHemsiresi.getSicilNo(), triyajHemsiresi.getAdSoyad(), gerekce);
    }

    /**
     * Düzeyin ölçütüne uyan sabit bir ölçüm: Kırmızı 1 solunum 8/dk (Ek-4), Kırmızı 2 SpO2 %87
     * (Ek-4), Sarı 1 büyük tansiyon 190 (Ek-4), Sarı 2 ateş 38,4 (proje varsayımı eşiği), Yeşil
     * olağan değerler (hiçbir kural uymaz, öneri yoktur).
     *
     * @param duzey triyaj düzeyi
     * @return ölçüm
     * @throws GecersizVeriHatasi değer sınır dışındaysa (beklenmez)
     */
    private static VitalBulgu vitalSec(int duzey) throws GecersizVeriHatasi {
        switch (duzey) {
            case Triyaj.KIRMIZI_1:
                return new VitalBulgu(36.4, 48, 82, 50, 8, 84);
            case Triyaj.KIRMIZI_2:
                return new VitalBulgu(37.2, 104, 128, 82, 24, 87);
            case Triyaj.SARI_1:
                return new VitalBulgu(37.0, 88, 190, 100, 18, 97);
            case Triyaj.SARI_2:
                return new VitalBulgu(38.4, 92, 126, 80, 18, 97);
            default:
                return new VitalBulgu(36.8, 78, 120, 78, 16, 98);
        }
    }

    /**
     * @return personel listesindeki ilk hemşire (varsayılan hesaplarda "isil")
     * @throws AcilServisHatasi hemşire yoksa ya da liste okunamazsa (beklenmez)
     */
    private Personel hemsireBul() throws AcilServisHatasi {
        ArrayList<Personel> personel = yonetim.getPersonelListesi();
        for (int i = 0; i < personel.size(); i++) {
            if (personel.get(i) instanceof Hemsire) {
                return personel.get(i);
            }
        }
        throw new GecersizVeriHatasi("Personel", null, "sunum verisi için hemşire bulunamadı");
    }

    /**
     * @param i senaryodaki sıra
     * @return Basvuru.AMBULANS ya da Basvuru.AYAKTAN
     */
    private static int gelisSekli(int i) {
        if (AMBULANSLA[i]) {
            return Basvuru.AMBULANS;
        }
        return Basvuru.AYAKTAN;
    }

    /**
     * @param dakika kaç dakika önce
     * @return şimdiden dakika kadar önceki an
     */
    private Date dakikaOnce(int dakika) {
        return new Date(simdi.getTime() - dakika * 60000L);
    }

    /**
     * @param zaman  başlangıç anı
     * @param dakika eklenecek dakika
     * @return zamandan dakika kadar sonraki an
     */
    private static Date dakikaSonra(Date zaman, int dakika) {
        return new Date(zaman.getTime() + dakika * 60000L);
    }
}
