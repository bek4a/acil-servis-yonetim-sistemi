package com.acilservis.yonetim;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;

import java.util.Date;
import java.util.Random;

/*
 * DOSYA  : OrnekVeriUretici.java
 * GÖREVİ : Uygulamayı gerçek hasta bilgisi kullanmadan gösterebilmek için uydurma hasta ve
 *          başvuru üretir. Adlar, soyadlar ve şikâyetler sabit dizilerden rastgele seçilir;
 *          T.C. numaraları rastgele ama denetim haneleri doğru olarak hesaplanır.
 *          sistemiDoldur, gerçek bir acil servise benzeyen bir an kurar: başvurular son birkaç
 *          saate yayılmış zamanlarda gelmiştir (bekleme süreleri 0 dk görünmez); aşamalar
 *          karışıktır (yeni kapanışlar dahil); iki Kırmızı 2 hasta Ek-4'ün 10 dakika hedefini
 *          aşmış bekler (biri bekleme alanında yeniden triyaj edilmiştir); bir kimliği bilinmeyen
 *          hasta gözlemdedir; hastaların alerji durumları farklıdır.
 * KAVRAM : Random sınıfı; aynı tohum (seed) her seferinde aynı sayı dizisini üretir   Slide01 s.38-39
 * KAVRAM : Dizi -> sayısı belli, değişmeyen seçenekler dizide tutulur      Slide01 s.89, NYP_Hafta3.1 s.6
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                             Slide01 s.62-66
 * KAVRAM : Dizi ve iç içe for döngüsü (paralel diziler; seçmeli sıralama algoritmasının
 *          kendisi slaytlarda yok, dizi ve döngüyle yazıldı)           NYP_Hafta3.1 s.6, NYP-hafta1 s.12
 * KAVRAM : switch-case ile aşamaya göre süre seçme                        NYP-hafta1 s.15-16
 * İLİŞKİ : AcilServisYonetimi (üretilen başvurular ornekBasvuruEkle ve yatakAta ile eklenir),
 *          Kisi.tcNoGecerliMi ile aynı denetim hanesi kuralı
 * NEDEN  : Ad ve soyadlar yaygın Türkçe adlardan rastgele birleştirilir; gerçek bir kişiye ait değildir.
 *          T.C. numaraları rastgeledir; denetim haneleri doğru olduğu için gerçek bir numaraya
 *          denk gelebilir, ama hiçbir kişiyle eşleştirilmez, yalnızca gösterim içindir.
 * NEDEN  : Aynı tohum her seferinde aynı başvuruları, aşamaları ve "kaç dakika önce geldi"
 *          değerlerini üretir; zamanlar o anki saate göre geriye doğru hesaplandığı için ekranda
 *          görülen bekleme süreleri de her çalıştırmada aynıdır.
 */
public class OrnekVeriUretici {

    private static final String[] ADLAR = {
            "Ayşe", "Mehmet", "Zeynep", "Mustafa", "Elif", "Ahmet", "Fatma", "Emre", "Büşra", "Can",
            "Şule", "Oğuz", "Gülşen", "İbrahim", "Özge", "Uğur", "Ceren", "Barış", "Ilgaz", "Çiğdem"
    };

    private static final String[] SOYADLAR = {
            "Yılmaz", "Kaya", "Demir", "Şahin", "Çelik", "Yıldız", "Öztürk", "Aydın", "Arslan", "Doğan",
            "Kılıç", "Aslan", "Çetin", "Koç", "Kurt", "Özdemir", "Ünal", "Güneş", "Erdoğan", "Işık"
    };

    private static final String[] SIKAYETLER = {
            "Göğüs ağrısı", "Nefes darlığı", "Karın ağrısı", "Baş ağrısı", "Yüksek ateş", "Baş dönmesi",
            "Bilek burkulması", "Kesik yarası", "Bulantı ve kusma", "Boğaz ağrısı", "Sırt ağrısı",
            "Alerjik döküntü", "Çarpıntı", "Düşme sonrası kalça ağrısı", "İshal"
    };

    private static final String[] TANILAR = {
            "Kas ağrısı; istirahat önerildi", "Üst solunum yolu enfeksiyonu", "Gastroenterit",
            "Yumuşak doku travması", "Gerilim tipi baş ağrısı", "Yara dikildi, pansuman önerildi"
    };

    /** Bilinen alerji notları (uydurma örnekler). */
    private static final String[] ALERJILER = {"Penisilin", "Aspirin", "İyotlu kontrast madde", "Lateks", "Fıstık"};

    /**
     * Örnek veride aşamaların seçilme ağırlığı: bir durum dizide ne kadar çok geçerse o kadar
     * sık seçilir (ör. muayene bekleyen dört kez, tedavi reddi bir kez).
     */
    private static final int[] ASAMA_TORBASI = {
            Durum.TRIYAJ_BEKLIYOR, Durum.TRIYAJ_BEKLIYOR,
            Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR,
            Durum.MUAYENEDE, Durum.MUAYENEDE, Durum.GOZLEMDE, Durum.GOZLEMDE,
            Durum.TABURCU, Durum.TABURCU, Durum.TABURCU, Durum.SEVK, Durum.YATIS,
            Durum.AYRILDI, Durum.TEDAVI_RET, Durum.HATALI_KAYIT
    };

    /** Özel başvuru işaretleri (planla): sıradan başvuru. */
    private static final int OZEL_YOK = 0;
    /** Kırmızı 2, süre hedefini aşmış muayene bekleyen. */
    private static final int OZEL_HEDEF_ASIMI = 1;
    /** Bekleme alanında Kırmızı 2'ye yeniden triyaj edilmiş, hedefi aşmış muayene bekleyen. */
    private static final int OZEL_YENIDEN_TRIYAJ = 2;
    /** Kimliği bilinmeyen, gözlemdeki hasta. */
    private static final int OZEL_KIMLIGI_BILINMEYEN = 3;

    private Random rastgele;

    /** Her çalıştırmada farklı veri üretir (tohum, o anki zamandan alınır). */
    public OrnekVeriUretici() {
        this(System.currentTimeMillis());
    }

    /**
     * Aynı tohumla her seferinde aynı veriyi üretir; sınamalarda sonucun tekrarlanabilmesi için.
     *
     * @param tohum Random nesnesinin başlangıç değeri
     */
    public OrnekVeriUretici(long tohum) {
        rastgele = new Random(tohum);
    }

    /**
     * İlk dokuz hanesi verilen numaranın iki denetim hanesini hesaplar ve 11 haneli
     * T.C. kimlik numarasını döndürür. Kural Kisi.tcNoGecerliMi ile aynıdır:
     *   10. hane = ((1,3,5,7,9. hanelerin toplamı x 7) - (2,4,6,8. hanelerin toplamı)) mod 10
     *   11. hane = ilk 10 hanenin toplamı mod 10
     *
     * @param ilkDokuzHane ilk hanesi 0 olmayan, dokuz rakamdan oluşan metin
     * @return 11 haneli, denetim haneleri doğru numara
     * @throws IllegalArgumentException metin dokuz rakam değilse ya da ilk hane 0 ise (program hatası)
     */
    public static String tcNoTamamla(String ilkDokuzHane) {
        if (ilkDokuzHane == null || ilkDokuzHane.length() != 9) {
            throw new IllegalArgumentException("Dokuz hane bekleniyordu: " + ilkDokuzHane);
        }
        int[] hane = new int[9];
        for (int i = 0; i < 9; i++) {
            char c = ilkDokuzHane.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("Yalnızca rakam olmalı: " + ilkDokuzHane);
            }
            hane[i] = c - '0';
        }
        // Kisi.tcNoGecerliMi 0 ile başlayan numarayı reddeder; böyle numara üretilmesin.
        if (hane[0] == 0) {
            throw new IllegalArgumentException("İlk hane 0 olamaz: " + ilkDokuzHane);
        }
        int tekler = hane[0] + hane[2] + hane[4] + hane[6] + hane[8];
        int ciftler = hane[1] + hane[3] + hane[5] + hane[7];
        // % işleci negatif sonuç verebildiği için 10 eklenip yeniden mod alınır.
        int onuncu = ((tekler * 7 - ciftler) % 10 + 10) % 10;
        int ilkOnToplami = onuncu;
        for (int i = 0; i < 9; i++) {
            ilkOnToplami += hane[i];
        }
        int onBirinci = ilkOnToplami % 10;
        return ilkDokuzHane + onuncu + onBirinci;
    }

    /**
     * @return rastgele, denetim haneleri doğru bir T.C. kimlik numarası
     */
    public String tcNoUret() {
        // İlk hane 1-9 arası olmalı; nextInt(9) 0-8 verir, 1 eklenir.
        String ilkDokuz = String.valueOf(rastgele.nextInt(9) + 1);
        for (int i = 1; i < 9; i++) {
            ilkDokuz = ilkDokuz + rastgele.nextInt(10);
        }
        return tcNoTamamla(ilkDokuz);
    }

    /**
     * Rastgele ad, soyad, T.C. numarası, kan grubu ve alerji durumuyla uydurma hasta üretir.
     * Alerji durumu yaklaşık olarak: yüzde 45 "bilinen alerji yok", yüzde 30 "sorulmadı",
     * yüzde 20 "alerjisi var" (notuyla), yüzde 5 "öğrenilemedi".
     *
     * @return uydurma hasta
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    public Hasta hastaUret() throws GecersizVeriHatasi {
        String ad = ADLAR[rastgele.nextInt(ADLAR.length)];
        String soyad = SOYADLAR[rastgele.nextInt(SOYADLAR.length)];
        Hasta hasta = new Hasta(tcNoUret(), ad, soyad);
        hasta.setKanGrubu(Hasta.KAN_GRUPLARI[rastgele.nextInt(Hasta.KAN_GRUPLARI.length)]);
        int zar = rastgele.nextInt(20);
        if (zar < 9) {
            hasta.setAlerji(Hasta.ALERJI_YOK, "");
        }
        else if (zar < 15) {
            hasta.setAlerji(Hasta.ALERJI_SORULMADI, "");
        }
        else if (zar < 19) {
            hasta.setAlerji(Hasta.ALERJI_VAR, ALERJILER[rastgele.nextInt(ALERJILER.length)]);
        }
        else {
            hasta.setAlerji(Hasta.ALERJI_OGRENILEMEDI, "");
        }
        return hasta;
    }

    /**
     * Giriş sınırlarının içinde, olağan ile hafif bozuk arasında değişen ölçümler üretir.
     *
     * @return rastgele vital bulgu
     * @throws GecersizVeriHatasi üretilen değer sınır dışına çıkarsa (beklenmez)
     */
    public VitalBulgu vitalBulguUret() throws GecersizVeriHatasi {
        // Ateş 36.0 ile 40.5 arası, ondalık bir hane: önce 360-405 arası tam sayı, sonra 10'a bölünür.
        double ates = (360 + rastgele.nextInt(46)) / 10.0;
        int nabiz = 55 + rastgele.nextInt(85);
        int sistolik = 85 + rastgele.nextInt(105);
        // Küçük tansiyon büyükten 40-60 eksik: her zaman ondan küçük ve en az 25 kalır.
        int diyastolik = sistolik - 40 - rastgele.nextInt(21);
        int solunum = 12 + rastgele.nextInt(18);
        int spo2 = 88 + rastgele.nextInt(13);
        return new VitalBulgu(ates, nabiz, sistolik, diyastolik, solunum, spo2);
    }

    /**
     * Yeni bir hasta ve onun triyaj bekleyen başvurusunu üretir. Başvuru sisteme eklenmez.
     *
     * @return triyaj bekleyen uydurma başvuru
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    public Basvuru basvuruUret() throws GecersizVeriHatasi {
        Hasta hasta = hastaUret();
        String sikayet = SIKAYETLER[rastgele.nextInt(SIKAYETLER.length)];
        // Dört başvurudan biri ambulansla gelsin.
        int gelisSekli = Basvuru.AYAKTAN;
        if (rastgele.nextInt(4) == 0) {
            gelisSekli = Basvuru.AMBULANS;
        }
        return new Basvuru(hasta, sikayet, gelisSekli);
    }

    /**
     * Örnek veride kullanılacak triyaj düzeyini seçer: ölçümden gelen öneri; öneri yoksa
     * (ölçümler hiçbir kurala uymuyorsa) Yeşil. Ambulansla gelen hasta kırmızı ya da sarı
     * alana alınır, yeşil verilmez (Tebliğ madde 8/5); örnek veride bu durumda Sarı kategori 2
     * seçilir (proje varsayımı: madde 8/5 kategori söylemez). Gerçek kullanımda düzeyi personel seçer;
     * bu metot yalnızca uydurma veri içindir.
     * static: nesnenin alanlarını kullanmaz; PanoTanitimi de nesne oluşturmadan çağırır.
     *
     * @param vital      ölçülen değerler
     * @param gelisSekli Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return beş düzeyden biri
     */
    public static int ornekTriyajKodu(VitalBulgu vital, int gelisSekli) {
        int kod = AcilServisYonetimi.triyajOner(vital);
        if (kod == Triyaj.YAPILMADI) {
            kod = Triyaj.YESIL;
        }
        if (kod == Triyaj.YESIL && gelisSekli == Basvuru.AMBULANS) {
            kod = Triyaj.SARI_2;
        }
        return kod;
    }

    /**
     * Sisteme farklı aşamalarda adet kadar uydurma başvuru ekler (bkz. dosya başındaki GÖREVİ).
     * Oturumu yönetici bir doktor açmış olmalıdır (ilk açılıştaki "elif" kullanıcısı gibi):
     * ekleme yönetici yetkisi, muayene ve gözlem doktor yetkisi ister.
     * AKIŞ:
     *   1) her başvurunun aşaması ve "kaç dakika önce geldiği" planlanır; planlar geliş
     *      sırasına dizilir (protokol numaraları geliş sırasıyla artsın),
     *   2) her plan için başvuru geçmişteki geliş zamanıyla kurulur ve aşamasına kadar
     *      geçmiş zamanlarla ilerletilir (triyaj kaydı, muayene, kapanış),
     *   3) başvuru sisteme eklenir; gözlemdekiler ilk boş yatağa yatırılır (yatak yoksa
     *      muayenede kalır).
     *
     * @param yonetim doldurulacak sistem
     * @param adet    eklenecek başvuru sayısı
     * @return gerçekten eklenen başvuru sayısı (aynı T.C. numarası denk gelirse eksik olabilir)
     * @throws YetkisizIslemHatasi aktif kullanıcı yönetici bir doktor değilse
     * @throws AcilServisHatasi    ekleme sırasında başka bir hata olursa
     */
    public int sistemiDoldur(AcilServisYonetimi yonetim, int adet) throws AcilServisHatasi {
        Personel aktif = yonetim.getAktifPersonel();
        if (!(aktif instanceof Doktor) || !aktif.isYonetici()) {
            throw new YetkisizIslemHatasi("Örnek veriyi yalnızca yönetici doktor ekleyebilir");
        }
        Doktor doktor = (Doktor) aktif;
        int[] asamalar = new int[adet];
        int[] dakikaOnce = new int[adet];
        int[] ozellikler = new int[adet];
        planla(asamalar, dakikaOnce, ozellikler);
        Date simdi = new Date();
        int eklenen = 0;
        for (int i = 0; i < adet; i++) {
            Date gelis = new Date(simdi.getTime() - dakikaOnce[i] * 60000L);
            Basvuru basvuru = ornekBasvuruKur(ozellikler[i], gelis);
            asamayaGetir(basvuru, asamalar[i], ozellikler[i], doktor, gelis);
            try {
                yonetim.ornekBasvuruEkle(basvuru);
                eklenen++;
            }
            catch (GecersizVeriHatasi ex) {
                // Rastgele T.C. numarası kayıtlı bir hastaya denk geldiyse bu başvuru atlanır.
                System.out.println("Örnek başvuru eklenmedi: " + ex.getMessage());
                continue;
            }
            if (asamalar[i] == Durum.GOZLEMDE) {
                try {
                    yonetim.yatakAta(basvuru.getProtokolNo());
                }
                catch (YatakDoluHatasi ex) {
                    // Boş yatak kalmadıysa hasta muayenede kalır.
                }
            }
        }
        return eklenen;
    }

    /**
     * Başvuruların aşamalarını, özel işaretlerini ve geliş dakikalarını seçer, sonra planları
     * en eski gelişten en yeniye dizer.
     * AKIŞ:
     *   1) her başvurunun aşaması ASAMA_TORBASI'ndan rastgele çekilir,
     *   2) ilk üç plan özeldir: hedefi aşmış Kırmızı 2, yeniden triyajlı Kırmızı 2, kimliği
     *      bilinmeyen gözlemdeki hasta (adet üçten azsa olabildiği kadarı),
     *   3) her plana aşamasına uygun bir geliş dakikası verilir,
     *   4) üç dizi birlikte, geliş dakikası büyükten küçüğe (en eski önce) dizilir.
     *
     * @param asamalar   doldurulacak aşama dizisi (Durum kodları)
     * @param dakikaOnce doldurulacak "kaç dakika önce geldi" dizisi
     * @param ozellikler doldurulacak özel işaret dizisi
     */
    private void planla(int[] asamalar, int[] dakikaOnce, int[] ozellikler) {
        int[] ozelAsamalar = {Durum.MUAYENE_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.GOZLEMDE};
        int[] ozelIsaretler = {OZEL_HEDEF_ASIMI, OZEL_YENIDEN_TRIYAJ, OZEL_KIMLIGI_BILINMEYEN};
        for (int i = 0; i < asamalar.length; i++) {
            asamalar[i] = ASAMA_TORBASI[rastgele.nextInt(ASAMA_TORBASI.length)];
            ozellikler[i] = OZEL_YOK;
            if (i < ozelAsamalar.length) {
                asamalar[i] = ozelAsamalar[i];
                ozellikler[i] = ozelIsaretler[i];
            }
            dakikaOnce[i] = gelisDakikasiSec(asamalar[i], ozellikler[i]);
        }
        // Seçmeli sıralama: her turda kalanların en eskisi (en büyük dakika) öne alınır.
        for (int i = 0; i < dakikaOnce.length - 1; i++) {
            int enEski = i;
            for (int j = i + 1; j < dakikaOnce.length; j++) {
                if (dakikaOnce[j] > dakikaOnce[enEski]) {
                    enEski = j;
                }
            }
            takasEt(dakikaOnce, i, enEski);
            takasEt(asamalar, i, enEski);
            takasEt(ozellikler, i, enEski);
        }
    }

    /**
     * Dizinin iki gözünü yer değiştirir.
     *
     * @param dizi değiştirilecek dizi
     * @param i    birinci göz
     * @param j    ikinci göz
     */
    private static void takasEt(int[] dizi, int i, int j) {
        int gecici = dizi[i];
        dizi[i] = dizi[j];
        dizi[j] = gecici;
    }

    /**
     * Aşamaya uygun "kaç dakika önce geldi" değerini seçer. Aralıklar, aşamanın bütün adımları
     * (triyaj, muayene, kapanış) geçmişte kalacak kadar geniştir; ör. taburcu edilen hasta en
     * az üç saat önce gelmiştir.
     *
     * @param asama Durum kodu
     * @param ozel  özel işaret
     * @return dakika (en az 1)
     */
    private int gelisDakikasiSec(int asama, int ozel) {
        if (ozel == OZEL_HEDEF_ASIMI) {
            return 15 + rastgele.nextInt(15);
        }
        if (ozel == OZEL_YENIDEN_TRIYAJ) {
            return 30 + rastgele.nextInt(15);
        }
        switch (asama) {
            case Durum.TRIYAJ_BEKLIYOR:
                return 1 + rastgele.nextInt(20);
            case Durum.MUAYENE_BEKLIYOR:
                return 6 + rastgele.nextInt(100);
            case Durum.MUAYENEDE:
                return 45 + rastgele.nextInt(120);
            case Durum.GOZLEMDE:
                return 60 + rastgele.nextInt(180);
            case Durum.AYRILDI:
            case Durum.TEDAVI_RET:
                return 120 + rastgele.nextInt(240);
            case Durum.HATALI_KAYIT:
                return 30 + rastgele.nextInt(300);
            default:
                return 180 + rastgele.nextInt(300);
        }
    }

    /**
     * Planın hastasını ve triyaj bekleyen başvurusunu verilen geliş zamanıyla kurar.
     *
     * @param ozel  özel işaret (kimliği bilinmeyen hasta için)
     * @param gelis geliş zamanı
     * @return triyaj bekleyen başvuru
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    private Basvuru ornekBasvuruKur(int ozel, Date gelis) throws GecersizVeriHatasi {
        if (ozel == OZEL_KIMLIGI_BILINMEYEN) {
            KimligiBilinmeyenHasta kb = new KimligiBilinmeyenHasta(30 + rastgele.nextInt(50), "Erkek",
                    "Gri mont, sol el bileğinde dövme; parkta bulundu (örnek veri)");
            return new Basvuru(kb, "Bilinci kapalı halde getirildi", Basvuru.AMBULANS, gelis);
        }
        Hasta hasta = hastaUret();
        String sikayet = SIKAYETLER[rastgele.nextInt(SIKAYETLER.length)];
        int gelisSekli = Basvuru.AYAKTAN;
        if (rastgele.nextInt(4) == 0) {
            gelisSekli = Basvuru.AMBULANS;
        }
        return new Basvuru(hasta, sikayet, gelisSekli, gelis);
    }

    /**
     * Başvuruyu planlanan aşamaya kadar geçmiş zamanlarla ilerletir. Her adımın zamanı bir
     * öncekinden birkaç dakika sonradır; gelisDakikasiSec aralıkları sayesinde hepsi geçmiştedir.
     *
     * @param basvuru ilerletilecek başvuru (triyaj bekliyor)
     * @param asama   varılacak aşama
     * @param ozel    özel işaret
     * @param doktor  muayene eden doktor
     * @param gelis   geliş zamanı
     * @throws GecersizVeriHatasi bir geçiş reddedilirse (beklenmez)
     */
    private void asamayaGetir(Basvuru basvuru, int asama, int ozel, Doktor doktor, Date gelis)
            throws GecersizVeriHatasi {
        if (asama == Durum.HATALI_KAYIT) {
            basvuru.hataliKayitOlarakKapat("Aynı hasta için ikinci kez açılmış (örnek veri)", dakikaSonra(gelis, 5));
            return;
        }
        // Ayrılanların yarısı triyajdan önce gitmiştir.
        if (asama == Durum.TRIYAJ_BEKLIYOR || (asama == Durum.AYRILDI && rastgele.nextBoolean())) {
            if (asama == Durum.AYRILDI) {
                basvuru.muayeneOlmadanAyrildi("Triyaja çağrıldığında yoktu (örnek veri)", dakikaSonra(gelis, 40));
            }
            return;
        }
        Date zaman = dakikaSonra(gelis, 1 + rastgele.nextInt(5));
        VitalBulgu vital = vitalBulguUret();
        if (ozel == OZEL_HEDEF_ASIMI) {
            vital = dusukSaturasyonluVital();
        }
        basvuru.triyajUygula(ornekTriyajKaydi(basvuru, vital, zaman, ""));
        if (ozel == OZEL_YENIDEN_TRIYAJ) {
            zaman = dakikaSonra(zaman, 10);
            basvuru.triyajUygula(ornekTriyajKaydi(basvuru, dusukSaturasyonluVital(), zaman,
                    "Bekleme alanında satürasyon düştü (örnek veri)"));
        }
        if (asama == Durum.MUAYENE_BEKLIYOR) {
            return;
        }
        if (asama == Durum.AYRILDI) {
            basvuru.muayeneOlmadanAyrildi("Muayeneye çağrıldığında yoktu (örnek veri)", dakikaSonra(zaman, 60));
            return;
        }
        zaman = dakikaSonra(zaman, 5 + rastgele.nextInt(25));
        basvuru.muayeneyeAl(doktor, zaman);
        zaman = dakikaSonra(zaman, 15 + rastgele.nextInt(60));
        if (asama == Durum.TEDAVI_RET) {
            basvuru.tedaviyiReddetti("Hekim bilgilendirdi, hasta tedaviyi kabul etmedi; ret belgesi imzalandı "
                    + "(örnek veri)", zaman);
        }
        else if (Durum.cikisKarariMi(asama)) {
            basvuru.kapat(asama, TANILAR[rastgele.nextInt(TANILAR.length)], zaman);
        }
    }

    /**
     * Örnek triyaj kaydı: düzey ornekTriyajKodu'ndan, öneri triyaj kurallarından gelir; yapan
     * olarak "Örnek veri" yazılır (sicil numarası boş).
     *
     * @param basvuru triyaj edilen başvuru
     * @param vital   ölçüm
     * @param zaman   triyaj zamanı
     * @param gerekce yeniden triyajda değişiklik nedeni; ilk triyajda boş
     * @return triyaj kaydı
     * @throws GecersizVeriHatasi düzey geçersizse (beklenmez)
     */
    private static TriyajKaydi ornekTriyajKaydi(Basvuru basvuru, VitalBulgu vital, Date zaman, String gerekce)
            throws GecersizVeriHatasi {
        int kod = ornekTriyajKodu(vital, basvuru.getGelisSekli());
        return new TriyajKaydi(basvuru.getProtokolNo(), zaman, kod, AcilServisYonetimi.triyajOner(vital), vital,
                "", "Örnek veri", gerekce);
    }

    /**
     * Oksijen satürasyonu yüzde 86-89 olan ölçüm: Ek-4'ün "pulseoksimetri değerinin %90'ın
     * altında" ölçütüne uyar, öneri Kırmızı kategori 2 olur.
     *
     * @return düşük satürasyonlu ölçüm
     * @throws GecersizVeriHatasi değer sınır dışına çıkarsa (beklenmez)
     */
    private VitalBulgu dusukSaturasyonluVital() throws GecersizVeriHatasi {
        return new VitalBulgu(37.2, 104, 128, 82, 24, 86 + rastgele.nextInt(4));
    }

    /**
     * @param zaman  başlangıç anı
     * @param dakika eklenecek dakika
     * @return zamandan dakika kadar sonraki an
     */
    private static Date dakikaSonra(Date zaman, int dakika) {
        // Date(long) milisaniyeden tarih üretir (Slide01 s.36-37); 60000L: long çarpım taşmasın.
        return new Date(zaman.getTime() + dakika * 60000L);
    }
}
