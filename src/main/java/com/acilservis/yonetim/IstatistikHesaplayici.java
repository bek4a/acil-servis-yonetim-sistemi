package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : IstatistikHesaplayici.java
 * GÖREVİ : Verilen zaman aralığında GELEN başvurulardan sayılar hesaplar: saat saat gelişler,
 *          triyaj düzeyine ve sonuca göre sayılar, ambulans ve ayaktan gelişler, düzeye göre
 *          gelişten triyaja ve muayeneye geçen sürelerin medyanı ve ortalaması, Kırmızı 2
 *          hastaların Ek-4'teki 10 dakika içinde muayeneye alınma oranı, anlık yatak doluluğu.
 *          Ekrana ya da dosyaya hiçbir şey yazmaz; yalnızca sayı ve küçük değişmez nesneler
 *          (SureIstatistigi, Oran) döndürür.
 * KAVRAM : Değişmez sınıf -> final alanlar; listenin kopyası, dolu yatak sayısı ve hesap anı
 *          yapıcıda alınır, sonra hiçbir alan değişmez                     Slide01 s.57-59
 *          (listedeki başvuru nesneleri ortaktır: başvurular sonradan değişirse ekran yeni bir
 *          hesaplayıcı ister)
 * KAVRAM : Dizi -> sayaçlar int[] olarak; dizinin indisi triyaj, durum ya da saat kodudur
 *                                                                        Slide01 s.70-73, NYP_Hafta3.1 s.6
 * KAVRAM : GregorianCalendar ile saati bulma                            Slide04 s.12-16
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan sınıf     Slide04 s.39-40
 * İLİŞKİ : AcilServisYonetimi (istatistik ve sonSaatlerinIstatistigi ile oluşturur),
 *          RaporHazirlayici (nöbet devir raporunun özetinde kullanır); model.Basvuru (süreler),
 *          model.Triyaj (düzey kodları), model.Oran, SureIstatistigi.
 * NEDEN  : "Hatalı kayıt" olarak kapatılan başvuru yanlışlıkla açılmıştır, gerçek bir geliş
 *          değildir: saatlik gelişlere, düzey ve süre sayılarına, Kırmızı 2 oranına girmez;
 *          yalnızca sonuca göre sayılarda ve getHataliKayitSayisi'nde görünür.
 * NEDEN  : Süreler Basvuru.triyajaKadarDakika ve muayeneyeKadarDakika'dan alınır; bilinmeyen
 *          süre (SURE_YOK: triyaj ya da muayene olmadı, eski kayıtta zaman yok) hesaba girmez.
 *          Süre gelişten ölçülür (Ek-4 başlangıç anını yazmaz; en temkinli okuma: proje yorumu).
 */
public final class IstatistikHesaplayici {

    /** Süre metotlarında "bütün düzeyler" anlamına gelen kod (triyaj kodlarıyla karışmaz). */
    public static final int TUM_DUZEYLER = -1;

    private final Date baslangic;
    private final Date bitis;
    /** Aralıkta gelen GERÇEK başvurular (kopya liste; "Hatalı kayıt" olarak kapatılanlar hariç). */
    private final ArrayList<Basvuru> basvurular;
    /** Aralıkta açılıp "Hatalı kayıt" olarak kapatılan başvuru sayısı. */
    private final int hataliKayitSayisi;
    private final int doluYatak;
    private final int toplamYatak;
    /** Nesnenin oluşturulduğu an; "henüz muayene bekleyen hedefi aştı mı" bu ana göre hesaplanır. */
    private final Date hesapZamani = new Date();

    /**
     * Aralıkta gelen başvuruları seçip saklar.
     *
     * @param tumBasvurular bütün başvurular (liste değiştirilmez)
     * @param yataklar      gözlem yatakları (anlık doluluk için)
     * @param baslangic     aralığın başı (dahil)
     * @param bitis         aralığın sonu (hariç)
     * @throws GecersizVeriHatasi tarihlerden biri boşsa ya da bitiş başlangıçtan önceyse
     */
    public IstatistikHesaplayici(ArrayList<Basvuru> tumBasvurular, Yatak[] yataklar, Date baslangic, Date bitis)
            throws GecersizVeriHatasi {
        if (baslangic == null || bitis == null || bitis.before(baslangic)) {
            throw new GecersizVeriHatasi("Zaman aralığı", null, "başlangıç ve bitiş dolu olmalı, bitiş başlangıçtan önce olamaz");
        }
        this.baslangic = new Date(baslangic.getTime());
        this.bitis = new Date(bitis.getTime());
        this.basvurular = new ArrayList<Basvuru>();
        int hatali = 0;
        for (int i = 0; i < tumBasvurular.size(); i++) {
            Date gelis = tumBasvurular.get(i).getGelisZamani();
            if (gelis.before(baslangic) || !gelis.before(bitis)) {
                continue;
            }
            // Yanlışlıkla açılmış başvuru gerçek bir geliş değildir: yalnızca sayılır.
            if (tumBasvurular.get(i).getDurum() == Durum.HATALI_KAYIT) {
                hatali++;
            }
            else {
                basvurular.add(tumBasvurular.get(i));
            }
        }
        this.hataliKayitSayisi = hatali;
        int dolu = 0;
        for (int i = 0; i < yataklar.length; i++) {
            if (yataklar[i].isDolu()) {
                dolu++;
            }
        }
        this.doluYatak = dolu;
        this.toplamYatak = yataklar.length;
    }

    /** @return aralığın başı (kopya) */
    public Date getBaslangic() {
        return new Date(baslangic.getTime());
    }

    /** @return aralığın sonu (kopya) */
    public Date getBitis() {
        return new Date(bitis.getTime());
    }

    /** @return aralıkta gelen gerçek başvuru sayısı ("Hatalı kayıt" olarak kapatılanlar hariç) */
    public int getGelisSayisi() {
        return basvurular.size();
    }

    /** @return aralıkta açılıp "Hatalı kayıt" olarak kapatılan başvuru sayısı */
    public int getHataliKayitSayisi() {
        return hataliKayitSayisi;
    }

    /**
     * @return 24 elemanlı dizi: [s] = saat s:00 ile s:59 arasında gelen başvuru sayısı (günler
     *         birleşir; aralık bir günden uzunsa aynı saatin bütün günleri toplanır)
     */
    public int[] saatlikGelisler() {
        int[] sayilar = new int[24];
        GregorianCalendar takvim = new GregorianCalendar();
        for (int i = 0; i < basvurular.size(); i++) {
            takvim.setTime(basvurular.get(i).getGelisZamani());
            sayilar[takvim.get(Calendar.HOUR_OF_DAY)]++;
        }
        return sayilar;
    }

    /**
     * @return Triyaj.YESIL + 1 elemanlı dizi: [kod] = şimdiki triyaj düzeyi o kod olan başvuru
     *         sayısı ([0] triyajı yapılmamışlar)
     */
    public int[] duzeyeGoreSayilar() {
        int[] sayilar = new int[Triyaj.YESIL + 1];
        for (int i = 0; i < basvurular.size(); i++) {
            sayilar[basvurular.get(i).getTriyajKodu()]++;
        }
        return sayilar;
    }

    /**
     * @return Durum.DURUM_SAYISI elemanlı dizi: [durum] = şu an o durumda olan başvuru sayısı
     *         (açıklar dahil; kapalı durumların her biri bir sonuçtur: taburcu, sevk ...;
     *         [Durum.HATALI_KAYIT] = getHataliKayitSayisi())
     */
    public int[] sonucaGoreSayilar() {
        int[] sayilar = new int[Durum.DURUM_SAYISI];
        for (int i = 0; i < basvurular.size(); i++) {
            sayilar[basvurular.get(i).getDurum()]++;
        }
        // Hatalı kayıtlar gelişlere girmez ama bir kapanış türü olarak burada görünür.
        sayilar[Durum.HATALI_KAYIT] = hataliKayitSayisi;
        return sayilar;
    }

    /** @return ambulansla gelen başvuru sayısı */
    public int ambulansSayisi() {
        int sayi = 0;
        for (int i = 0; i < basvurular.size(); i++) {
            if (basvurular.get(i).getGelisSekli() == Basvuru.AMBULANS) {
                sayi++;
            }
        }
        return sayi;
    }

    /** @return ayaktan gelen başvuru sayısı */
    public int ayaktanSayisi() {
        return basvurular.size() - ambulansSayisi();
    }

    /**
     * Gelişten ilk triyaja geçen sürelerin istatistiği.
     *
     * @param duzey triyaj kodu (şimdiki düzey) ya da TUM_DUZEYLER
     * @return süre istatistiği; süresi bilinen başvuru yoksa "veri yok"
     */
    public SureIstatistigi triyajaKadarSure(int duzey) {
        return sureIstatistigi(duzey, false);
    }

    /**
     * Gelişten muayeneye geçen sürelerin istatistiği.
     *
     * @param duzey triyaj kodu (şimdiki düzey) ya da TUM_DUZEYLER
     * @return süre istatistiği; muayeneye alınmış başvuru yoksa "veri yok"
     */
    public SureIstatistigi muayeneyeKadarSure(int duzey) {
        return sureIstatistigi(duzey, true);
    }

    /**
     * İki süre metodunun ortak işi: düzeye uyan, süresi bilinen başvuruların sürelerini bir
     * diziye toplar ve SureIstatistigi.hesapla'ya verir.
     *
     * @param duzey   triyaj kodu ya da TUM_DUZEYLER
     * @param muayene true ise muayeneye kadar, false ise triyaja kadar
     * @return süre istatistiği
     */
    private SureIstatistigi sureIstatistigi(int duzey, boolean muayene) {
        // Dizi en kötü durumda başvuru sayısı kadar dolar; "adet" kaçının dolu olduğunu sayar.
        long[] sureler = new long[basvurular.size()];
        int adet = 0;
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            if (duzey != TUM_DUZEYLER && basvuru.getTriyajKodu() != duzey) {
                continue;
            }
            long sure = basvuru.triyajaKadarDakika();
            if (muayene) {
                sure = basvuru.muayeneyeKadarDakika();
            }
            if (sure != Basvuru.SURE_YOK) {
                sureler[adet] = sure;
                adet++;
            }
        }
        return SureIstatistigi.hesapla(sureler, adet);
    }

    /**
     * Kırmızı kategori 2 hastalarda Ek-4'ün "10 dakika içerisinde" hedefine uyanların sayısı:
     * gelişinden en geç 10 dakika (600 000 ms) sonra muayeneye alınanlar.
     *
     * @return hedef içinde muayeneye alınan Kırmızı 2 başvuru sayısı
     */
    public int kirmizi2HedefIcindeSayisi() {
        int sayi = 0;
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            // Milisaniyeyle karşılaştırılır: 10 dk 59 sn "10 dakika içinde" sayılmaz.
            if (basvuru.getTriyajKodu() == Triyaj.KIRMIZI_2 && basvuru.hedefIcindeMuayeneEdildiMi()) {
                sayi++;
            }
        }
        return sayi;
    }

    /**
     * Hedefe uyup uymadığı BELLİ olan Kırmızı 2 başvuruların sayısı: muayeneye alınmış olanlar
     * (süresi biliniyor) ve henüz alınmamış ama nesnenin oluşturulduğu anda 10 dakikayı aşmış
     * olanlar. Hâlâ 10
     * dakikanın içinde bekleyen hasta sayılmaz: onun sonucu henüz belli değildir.
     *
     * @return oranın paydası
     */
    public int kirmizi2DegerlendirilenSayisi() {
        int sayi = 0;
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            if (basvuru.getTriyajKodu() != Triyaj.KIRMIZI_2) {
                continue;
            }
            if (basvuru.muayeneyeKadarDakika() != Basvuru.SURE_YOK || basvuru.hedefAsildiMi(hesapZamani)) {
                sayi++;
            }
        }
        return sayi;
    }

    /**
     * @return Kırmızı 2 hastaların 10 dakika içinde muayeneye alınma oranı; değerlendirilecek
     *         Kırmızı 2 başvuru yoksa null (Oran'ın paydası sıfır olamaz)
     */
    public Oran kirmizi2HedefOrani() {
        int payda = kirmizi2DegerlendirilenSayisi();
        if (payda == 0) {
            return null;
        }
        return new Oran(kirmizi2HedefIcindeSayisi(), payda);
    }

    /** @return hesaplayıcı oluşturulduğu andaki yatak doluluğu */
    public Oran yatakDolulugu() {
        return new Oran(doluYatak, toplamYatak);
    }
}
