package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Oran;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;
import com.acilservis.veri.IslemGunlugu;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : RaporHazirlayici.java
 * GÖREVİ : Günlük raporun ve nöbet devir raporunun İÇERİĞİNİ (Rapor nesnesi) hazırlar. Veriyi
 *          ekranların kullandığı aynı genel metotlarla (muayeneSirasi, hedefiAsanBekleyenler,
 *          istatistik ...) alır; dosyaya yazmaz, yazmayı RaporYazici'nin alt sınıfları yapar.
 * KAVRAM : Nesneyi metoda geçirme -> yönetim nesnesi yapıcıda alınır, metotları çağrılır
 *                                                                        Slide01 s.55-56
 * KAVRAM : instanceof ve casting -> kimliği bilinmeyen hasta              Slide02 s.34-37
 * KAVRAM : Arayüz türünden liste -> bölümlere Basvuru, Personel ve RaporSatiri birlikte girer
 *                                                                        Slide04 s.17-22
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan sınıf     Slide04 s.39-40
 * İLİŞKİ : AcilServisYonetimi (veri kaynağı ve çağıran), Rapor, RaporBolumu, RaporSatiri,
 *          IstatistikHesaplayici (nöbetin sayıları).
 * NEDEN  : Rapordaki sayılar ekrandakilerle aynı metotlardan geldiği için ikisi hiçbir zaman
 *          birbirini tutmazlık etmez; yetki denetimi de o metotlarda zaten yapılır.
 * NEDEN  : Süre hedefi olarak yalnızca Tebliğ Ek-4'teki iki hedef (Kırmızı 1, Kırmızı 2) yazılır;
 *          "uzun bekleme" eşiği ve nöbet süresi proje varsayımıdır ve raporda da böyle anılır.
 */
class RaporHazirlayici {

    private AcilServisYonetimi yonetim;

    /**
     * @param yonetim verisi rapora girecek yönetim nesnesi (oturum açık olmalı)
     */
    RaporHazirlayici(AcilServisYonetimi yonetim) {
        this.yonetim = yonetim;
    }

    // ================================================================== günlük rapor

    /**
     * Günlük raporu hazırlar: bütün personel, bugün gelen ve hâlâ açık olan başvurular, özet sayılar.
     *
     * @param bugunGelenVeAciklar bugün gelen ya da hâlâ açık başvurular (yönetim nesnesi seçer)
     * @return rapor içeriği
     * @throws YetkisizIslemHatasi oturum yoksa ya da aktif kullanıcı yönetici değilse
     */
    Rapor gunlukRapor(ArrayList<Basvuru> bugunGelenVeAciklar) throws YetkisizIslemHatasi {
        Rapor rapor = new Rapor("ACİL SERVİS GÜNLÜK RAPORU", "", new Date(), hazirlayanAdi());
        RaporBolumu personel = new RaporBolumu("PERSONEL", Personel.raporBasliklari());
        ArrayList<Personel> personelListesi = yonetim.getPersonelListesi();
        for (int i = 0; i < personelListesi.size(); i++) {
            // Personel Raporlanabilir'i uygular; bölüm onu arayüz türünden alır.
            personel.ekle(personelListesi.get(i));
        }
        rapor.bolumEkle(personel);
        RaporBolumu basvurular = new RaporBolumu("BAŞVURULAR (bugün gelenler ve hâlâ açık olanlar)",
                Basvuru.raporBasliklari());
        for (int i = 0; i < bugunGelenVeAciklar.size(); i++) {
            basvurular.ekle(bugunGelenVeAciklar.get(i));
        }
        rapor.bolumEkle(basvurular);
        gunlukOzetiEkle(rapor);
        return rapor;
    }

    /**
     * Günlük raporun özet sayıları: yatak doluluğu, ortalama bekleme, düzeye göre bekleyenler,
     * Ek-4 süre hedefi aşılmış bekleyenler, yerel ayara göre uzun bekleyenler.
     *
     * @param rapor özet eklenecek rapor
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private void gunlukOzetiEkle(Rapor rapor) throws YetkisizIslemHatasi {
        rapor.ozetEkle("Yatak doluluğu", yonetim.yatakDolulugu().toString());
        rapor.ozetEkle("Açık başvuruların ortalama bekleme süresi", yonetim.ortalamaBeklemeDakikasi() + " dk");
        int[] bekleyen = yonetim.bekleyenSayilari();
        for (int kod = 0; kod < bekleyen.length; kod++) {
            rapor.ozetEkle("Sırada bekleyen, " + Triyaj.adiniVer(kod), String.valueOf(bekleyen[kod]));
        }
        rapor.ozetEkle("Ek-4 süre hedefi aşılmış bekleyen", String.valueOf(yonetim.hedefiAsanBekleyenler().size()));
        rapor.ozetEkle("Uzun bekleyen (yerel ayar / proje varsayımı, " + yonetim.getUzunBeklemeEsigiDakika()
                + " dk üstü)", String.valueOf(yonetim.uzunBekleyenler().size()));
    }

    // ================================================================== nöbet devir raporu

    /**
     * Nöbet devir raporunu hazırlar: açık başvurular alan alan (triyaj bekleyen, muayene bekleyen
     * düzeye göre, muayenede, gözlemde), süre hedefi aşılanlar, alerji uyarısı olanlar, kimliği
     * bilinmeyenler ve nöbetin sayıları.
     *
     * @param nobetSaati nöbetin kaç saat sürdüğü (özetteki sayılar bu süreyi kapsar)
     * @return rapor içeriği
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    Rapor nobetDevirRaporu(int nobetSaati) throws YetkisizIslemHatasi {
        Date simdi = new Date();
        String aciklama = "Açık başvurular devir anındaki halleriyle. Süre hedefleri yalnızca Tebliğ Ek-4'tekilerdir "
                + "(Kırmızı 1: hiç bekletilmeden, Kırmızı 2: 10 dakika içinde); süre gelişten ölçülür (proje yorumu). "
                + "Nöbet süresi " + nobetSaati + " saat (proje varsayımı). Triyaj düzeyini sistem değil, eğitimli "
                + "personel belirler (Tebliğ madde 8).";
        Rapor rapor = new Rapor("NÖBET DEVİR RAPORU", aciklama, simdi, hazirlayanAdi());
        rapor.bolumEkle(triyajBekleyenler());
        rapor.bolumEkle(muayeneBekleyenler());
        rapor.bolumEkle(muayenedekiler());
        rapor.bolumEkle(gozlemdekiler(simdi));
        rapor.bolumEkle(hedefiAsanlar());
        ArrayList<Basvuru> aciklar = yonetim.listele();
        rapor.bolumEkle(alerjiUyarilari(aciklar));
        rapor.bolumEkle(kimligiBilinmeyenler(aciklar));
        nobetOzetiniEkle(rapor, nobetSaati, simdi);
        return rapor;
    }

    /**
     * @return triyaj bekleyenler, geliş sırasıyla
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private RaporBolumu triyajBekleyenler() throws YetkisizIslemHatasi {
        String[] basliklar = {"Protokol", "Hasta", "Geliş", "Bekleme (dk)", "Geliş şekli", "Şikâyet"};
        RaporBolumu bolum = new RaporBolumu("Triyaj bekleyenler", basliklar);
        ArrayList<Basvuru> liste = yonetim.triyajSirasi();
        for (int i = 0; i < liste.size(); i++) {
            Basvuru b = liste.get(i);
            String[] alanlar = {no(b), b.getHasta().getAdSoyad(), saatMetni(b.getGelisZamani()),
                    String.valueOf(b.beklemeDakikasi()), gelisSekliAdi(b), b.getSikayet()};
            bolum.ekle(new RaporSatiri(alanlar));
        }
        return bolum;
    }

    /**
     * @return muayene bekleyenler, muayene sırasıyla (önce düzey, sonra geliş)
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private RaporBolumu muayeneBekleyenler() throws YetkisizIslemHatasi {
        String[] basliklar = {"Protokol", "Hasta", "Triyaj", "Bekleme (dk)", "Ek-4 süre hedefi", "Hedef aşıldı mı"};
        RaporBolumu bolum = new RaporBolumu("Muayene bekleyenler (triyaj düzeyine göre)", basliklar);
        ArrayList<Basvuru> liste = yonetim.muayeneSirasi();
        for (int i = 0; i < liste.size(); i++) {
            Basvuru b = liste.get(i);
            String asildi = "";
            if (b.hedefAsildiMi()) {
                asildi = "AŞILDI";
            }
            String[] alanlar = {no(b), b.getHasta().getAdSoyad(), Triyaj.adiniVer(b.getTriyajKodu()),
                    String.valueOf(b.beklemeDakikasi()), Triyaj.hedefMetni(b.getTriyajKodu()), asildi};
            bolum.ekle(new RaporSatiri(alanlar));
        }
        return bolum;
    }

    /**
     * @return muayenedeki hastalar ve doktorları
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private RaporBolumu muayenedekiler() throws YetkisizIslemHatasi {
        String[] basliklar = {"Protokol", "Hasta", "Triyaj", "Doktor", "Gelişten beri (dk)"};
        RaporBolumu bolum = new RaporBolumu("Muayenedekiler", basliklar);
        ArrayList<Basvuru> liste = yonetim.listele(Durum.MUAYENEDE);
        for (int i = 0; i < liste.size(); i++) {
            Basvuru b = liste.get(i);
            String doktor = "";
            if (b.getDoktor() != null) {
                doktor = b.getDoktor().getAdSoyad();
            }
            String[] alanlar = {no(b), b.getHasta().getAdSoyad(), Triyaj.adiniVer(b.getTriyajKodu()), doktor,
                    String.valueOf(b.beklemeDakikasi())};
            bolum.ekle(new RaporSatiri(alanlar));
        }
        return bolum;
    }

    /**
     * @param simdi raporun anı (gözlemde geçen süre için)
     * @return dolu gözlem yatakları, yatak numarası sırasıyla
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private RaporBolumu gozlemdekiler(Date simdi) throws YetkisizIslemHatasi {
        String[] basliklar = {"Yatak", "Protokol", "Hasta", "Triyaj", "Gözlemde (dk)"};
        RaporBolumu bolum = new RaporBolumu("Gözlemdekiler (dolu yataklar)", basliklar);
        Yatak[] yataklar = yonetim.getYataklar();
        for (int i = 0; i < yataklar.length; i++) {
            if (!yataklar[i].isDolu()) {
                continue;
            }
            Basvuru b = yataklar[i].getBasvuru();
            String gozlemde = "bilinmiyor";
            if (b.getGozlemZamani() != null) {
                gozlemde = String.valueOf((simdi.getTime() - b.getGozlemZamani().getTime()) / 60000);
            }
            String[] alanlar = {String.valueOf(yataklar[i].getYatakNo()), no(b), b.getHasta().getAdSoyad(),
                    Triyaj.adiniVer(b.getTriyajKodu()), gozlemde};
            bolum.ekle(new RaporSatiri(alanlar));
        }
        return bolum;
    }

    /**
     * @return muayene bekleyen ve Ek-4 süre hedefi aşılmış başvurular
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private RaporBolumu hedefiAsanlar() throws YetkisizIslemHatasi {
        String[] basliklar = {"Protokol", "Hasta", "Triyaj", "Ek-4 süre hedefi", "Bekleme (dk)"};
        RaporBolumu bolum = new RaporBolumu("Ek-4 süre hedefi aşılan bekleyenler", basliklar);
        ArrayList<Basvuru> liste = yonetim.hedefiAsanBekleyenler();
        for (int i = 0; i < liste.size(); i++) {
            Basvuru b = liste.get(i);
            String[] alanlar = {no(b), b.getHasta().getAdSoyad(), Triyaj.adiniVer(b.getTriyajKodu()),
                    Triyaj.hedefMetni(b.getTriyajKodu()), String.valueOf(b.beklemeDakikasi())};
            bolum.ekle(new RaporSatiri(alanlar));
        }
        return bolum;
    }

    /**
     * Alerjisi olan, alerji durumu sorulmamış ya da öğrenilememiş açık başvurular ("bilinen
     * alerji yok" olanlar uyarı gerektirmez, listeye girmez).
     *
     * @param aciklar açık başvurular
     * @return alerji uyarısı bölümü
     */
    private RaporBolumu alerjiUyarilari(ArrayList<Basvuru> aciklar) {
        String[] basliklar = {"Protokol", "Hasta", "Durum", "Alerji uyarısı"};
        RaporBolumu bolum = new RaporBolumu("Alerji uyarısı olan hastalar", basliklar);
        for (int i = 0; i < aciklar.size(); i++) {
            Basvuru b = aciklar.get(i);
            Hasta hasta = b.getHasta();
            if (hasta.getAlerjiDurumu() != Hasta.ALERJI_YOK) {
                String[] alanlar = {no(b), hasta.getAdSoyad(), Durum.adiniVer(b.getDurum()), hasta.alerjiUyarisi()};
                bolum.ekle(new RaporSatiri(alanlar));
            }
        }
        return bolum;
    }

    /**
     * @param aciklar açık başvurular
     * @return hastası kimliği bilinmeyen (geçici numaralı) açık başvurular
     */
    private RaporBolumu kimligiBilinmeyenler(ArrayList<Basvuru> aciklar) {
        String[] basliklar = {"Protokol", "Geçici no", "Yaklaşık yaş", "Cinsiyet notu", "Ayırt edici not", "Durum"};
        RaporBolumu bolum = new RaporBolumu("Kimliği bilinmeyen hastalar", basliklar);
        for (int i = 0; i < aciklar.size(); i++) {
            Basvuru b = aciklar.get(i);
            // instanceof: hasta gerçekten geçici kayıt mı? Öyleyse dönüşüm güvenlidir (Slide02 s.37).
            if (b.getHasta() instanceof KimligiBilinmeyenHasta) {
                KimligiBilinmeyenHasta kb = (KimligiBilinmeyenHasta) b.getHasta();
                String[] alanlar = {no(b), kb.getGeciciNo(), String.valueOf(kb.getYaklasikYas()), kb.getCinsiyetNotu(),
                        kb.getAyirtEdiciNot(), Durum.adiniVer(b.getDurum())};
                bolum.ekle(new RaporSatiri(alanlar));
            }
        }
        return bolum;
    }

    /**
     * Nöbetin sayılarını özet olarak ekler (gelişler, düzeyler, sonuçlar, süreler, Kırmızı 2
     * hedef oranı, doluluk, uzun bekleyenler).
     *
     * @param rapor      özet eklenecek rapor
     * @param nobetSaati nöbetin süresi, saat
     * @param simdi      raporun anı (nöbetin sonu)
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private void nobetOzetiniEkle(Rapor rapor, int nobetSaati, Date simdi) throws YetkisizIslemHatasi {
        IstatistikHesaplayici ist = nobetIstatistigi(nobetSaati, simdi);
        rapor.ozetEkle("Nöbet aralığı", IslemGunlugu.zamanMetni(ist.getBaslangic()) + " - "
                + IslemGunlugu.zamanMetni(simdi));
        rapor.ozetEkle("Gelen başvuru", ist.getGelisSayisi() + " (ambulansla " + ist.ambulansSayisi()
                + ", ayaktan " + ist.ayaktanSayisi() + "; hatalı kayıtlar hariç)");
        int[] duzeyler = ist.duzeyeGoreSayilar();
        for (int kod = Triyaj.KIRMIZI_1; kod <= Triyaj.YESIL; kod++) {
            rapor.ozetEkle("Gelenlerden " + Triyaj.adiniVer(kod), String.valueOf(duzeyler[kod]));
        }
        int[] sonuclar = ist.sonucaGoreSayilar();
        for (int durum = Durum.TABURCU; durum < Durum.DURUM_SAYISI; durum++) {
            rapor.ozetEkle("Sonuç: " + Durum.adiniVer(durum), String.valueOf(sonuclar[durum]));
        }
        rapor.ozetEkle("Gelişten triyaja (bütün düzeyler)", ist.triyajaKadarSure(IstatistikHesaplayici.TUM_DUZEYLER).toString());
        rapor.ozetEkle("Gelişten triyaja, standart sapma", ist.triyajaKadarSure(IstatistikHesaplayici.TUM_DUZEYLER).standartSapmaMetni());
        rapor.ozetEkle("Gelişten muayeneye, Kırmızı 1", ist.muayeneyeKadarSure(Triyaj.KIRMIZI_1).toString());
        rapor.ozetEkle("Gelişten muayeneye, Kırmızı 2", ist.muayeneyeKadarSure(Triyaj.KIRMIZI_2).toString());
        Oran oran = ist.kirmizi2HedefOrani();
        String oranMetni = "değerlendirilecek Kırmızı 2 hasta yok";
        if (oran != null) {
            oranMetni = oran.toString();
        }
        rapor.ozetEkle("Kırmızı 2'de gelişten 10 dakika içinde muayene (hedef Tebliğ Ek-4; gelişten ölçmek proje yorumu)",
                oranMetni);
        rapor.ozetEkle("Yatak doluluğu", ist.yatakDolulugu().toString());
        rapor.ozetEkle("Uzun bekleyen (yerel ayar / proje varsayımı, " + yonetim.getUzunBeklemeEsigiDakika()
                + " dk üstü)", String.valueOf(yonetim.uzunBekleyenler().size()));
    }

    /**
     * @param nobetSaati nöbetin süresi, saat
     * @param simdi      nöbetin sonu
     * @return nöbet aralığının istatistiği
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private IstatistikHesaplayici nobetIstatistigi(int nobetSaati, Date simdi) throws YetkisizIslemHatasi {
        Date baslangic = new Date(simdi.getTime() - nobetSaati * 3600000L);
        try {
            // Bitiş "şimdi"den bir dakika sonra: tam bu anda gelen başvuru da aralığa girsin.
            return yonetim.istatistik(baslangic, new Date(simdi.getTime() + 60000L));
        }
        catch (GecersizVeriHatasi ex) {
            // Başlangıç her zaman bitişten öncedir; buraya gelinmez.
            throw new IllegalStateException("Nöbet aralığı hesaplanamadı", ex);
        }
    }

    // ================================================================== yardımcılar

    /** @return raporu hazırlayan: oturumdaki personelin adı ve rolü */
    private String hazirlayanAdi() {
        Personel aktif = yonetim.getAktifPersonel();
        if (aktif == null) {
            return "bilinmiyor";
        }
        return aktif.getAdSoyad() + " (" + aktif.rolAdi() + ")";
    }

    /**
     * @param b başvuru
     * @return protokol numarası metin olarak
     */
    private static String no(Basvuru b) {
        return String.valueOf(b.getProtokolNo());
    }

    /**
     * @param b başvuru
     * @return "Ambulans" ya da "Ayaktan"
     */
    private static String gelisSekliAdi(Basvuru b) {
        if (b.getGelisSekli() == Basvuru.AMBULANS) {
            return "Ambulans";
        }
        return "Ayaktan";
    }

    /**
     * @param zaman an
     * @return "14:05" biçiminde saat ve dakika
     */
    private static String saatMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return IslemGunlugu.ikiHane(takvim.get(Calendar.HOUR_OF_DAY)) + ":"
                + IslemGunlugu.ikiHane(takvim.get(Calendar.MINUTE));
    }
}
