package com.acilservis.test;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Hemsire;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.pano.KlasorKaynagi;
import com.acilservis.triyaj.AnormalKanBasinciKurali;
import com.acilservis.triyaj.AnormalNabizKurali;
import com.acilservis.triyaj.AnormalSaturasyonKurali;
import com.acilservis.triyaj.AnormalSicaklikKurali;
import com.acilservis.triyaj.AnormalSolunumKurali;
import com.acilservis.triyaj.KalpHiziKurali;
import com.acilservis.triyaj.KanBasinciKurali;
import com.acilservis.triyaj.PulseoksimetriKurali;
import com.acilservis.triyaj.SolunumSayisiKurali;
import com.acilservis.triyaj.TriyajDegerlendirici;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.triyaj.TriyajOnerisi;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.IkiAsamaliKayit;
import com.acilservis.veri.IslemGunlugu;
import com.acilservis.veri.VeriKilidi;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.OrnekVeriUretici;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Scanner;

/*
 * DOSYA  : DayaniklilikSinamalari.java
 * GÖREVİ : Çekirdeğin "bozmaya çalışan" sınamaları: triyaj kurallarının sınır değerleri,
 *          gerekçeli triyaj, kaydı yarıda kesilen işlemin geri sarılması, yarım kalan kaydın
 *          açılışta tamamlanması, şifre özeti ve eski personel dosyasının dönüştürülmesi, veri
 *          kilidi, işlem günlüğünün ekleme kipine güvenmeyen yolu, başvurunun bütün durum
 *          geçişleri (tablo) ve birkaç bin kayıtla süre ölçümü.
 *          TestCalistirici 22-29. gruplar olarak çağırır; sayaçlar ve yardımcılar onundur.
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama   Slide03 s.18-19
 * KAVRAM : Anonim iç sınıf -> sınamada bir kural ve yavaş yolu seçen bir günlük yerinde
 *          tanımlanır                                                     Slide05 s.23-24
 * SLAYT DIŞI: İki boyutlu dizi (dizilerin dizisi) -> durum geçiş tablosu (satır: durum, sütun:
 *          geçiş); slaytlar yalnızca tek boyutlu diziyi anlatır (NYP_Hafta3.1 s.6). Tablo satır
 *          ve sütunla en kısa böyle yazılır.
 * KAVRAM : File sınıfı -> mkdir, delete, renameTo, exists, listFiles      Slide03 s.43-46
 * İLİŞKİ : TestCalistirici (denetle, getTestKlasoru, yeniSistem, tcNo, dosyayaYaz ...),
 *          AcilServisYonetimi, triyaj paketi, veri paketi (IkiAsamaliKayit, VeriKilidi, IslemGunlugu).
 * NEDEN  : Bu makinede sınamalar yönetici (root) olarak çalışabilir; o zaman "salt okunur dosya"
 *          yazmayı durdurmaz. Yazmayı kesin durdurmak için hedef adın yerine içi dolu bir KLASÖR
 *          konur: PrintWriter klasöre yazamaz, delete içi dolu klasörü silemez, renameTo bir
 *          dosyayı içi dolu klasörün üstüne taşıyamaz. Her işletim sisteminde aynı çalışır.
 */
public class DayaniklilikSinamalari {

    /** Olağan aralıkta ölçüm değerleri; sınamalar yalnızca bir değeri değiştirir. */
    private static final double ATES = 36.8;
    private static final int NABIZ = 80;
    private static final int SISTOLIK = 120;
    private static final int DIYASTOLIK = 80;
    private static final int SOLUNUM = 16;
    private static final int SPO2 = 98;

    /** Yalnızca static metot taşır; nesnesi oluşturulmaz. */
    private DayaniklilikSinamalari() {
    }

    /**
     * TestCalistirici'nin sayacına sonuç yazar (kısa yazım için).
     *
     * @param aciklama sınamanın açıklaması
     * @param kosul    sınama geçtiyse true
     */
    private static void denetle(String aciklama, boolean kosul) {
        TestCalistirici.denetle(aciklama, kosul);
    }

    /**
     * @return verilen değerlerle ölçüm
     * @throws GecersizVeriHatasi değer giriş sınırlarının dışındaysa
     */
    private static VitalBulgu vital(double ates, int nabiz, int sistolik, int diyastolik, int solunum, int spo2)
            throws GecersizVeriHatasi {
        return new VitalBulgu(ates, nabiz, sistolik, diyastolik, solunum, spo2);
    }

    // ================================================================== 22: kural sınırları

    /**
     * 22. grup: her triyaj kuralını eşiğin iki yanındaki değerlerle sınar (ör. nabız 49, 50,
     * 150, 151) ve Ek-4 kurallarının kaynağını, proje varsayımlarının ayrıldığını denetler.
     *
     * @throws GecersizVeriHatasi ölçüm değeri reddedilirse (sınama kalır)
     */
    static void kuralSinirSinamalari() throws GecersizVeriHatasi {
        VitalBulgu olagan = vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2);
        ArrayList<TriyajKurali> kurallar = AcilServisYonetimi.triyajKurallari();
        boolean hicbiriUymaz = true;
        for (int i = 0; i < kurallar.size(); i++) {
            if (kurallar.get(i).uyarMi(olagan)) {
                hicbiriUymaz = false;
            }
        }
        denetle("Kural: dokuz kural var ve olağan ölçüme hiçbiri uymaz", kurallar.size() == 9 && hicbiriUymaz);

        TriyajKurali solunum = new SolunumSayisiKurali();
        sinir(solunum, "Ek-4 K1 solunum 9 uyar", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, 9, SPO2), true);
        sinir(solunum, "Ek-4 K1 solunum 10 uymaz", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, 10, SPO2), false);
        TriyajKurali kalp = new KalpHiziKurali();
        sinir(kalp, "Ek-4 K2 nabız 49 uyar", vital(ATES, 49, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), true);
        sinir(kalp, "Ek-4 K2 nabız 50 uymaz", vital(ATES, 50, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), false);
        sinir(kalp, "Ek-4 K2 nabız 150 uymaz", vital(ATES, 150, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), false);
        sinir(kalp, "Ek-4 K2 nabız 151 uyar", vital(ATES, 151, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), true);
        TriyajKurali spo2 = new PulseoksimetriKurali();
        sinir(spo2, "Ek-4 K2 SpO2 89 uyar", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, 89), true);
        sinir(spo2, "Ek-4 K2 SpO2 90 uymaz", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, 90), false);
        TriyajKurali tansiyon = new KanBasinciKurali();
        sinir(tansiyon, "Ek-4 S1 küçük tansiyon 111 uyar", vital(ATES, NABIZ, 150, 111, SOLUNUM, SPO2), true);
        sinir(tansiyon, "Ek-4 S1 küçük tansiyon 110 uymaz", vital(ATES, NABIZ, 150, 110, SOLUNUM, SPO2), false);
        sinir(tansiyon, "Ek-4 S1 büyük tansiyon 181 uyar", vital(ATES, NABIZ, 181, 100, SOLUNUM, SPO2), true);
        sinir(tansiyon, "Ek-4 S1 büyük tansiyon 180 uymaz", vital(ATES, NABIZ, 180, 100, SOLUNUM, SPO2), false);
        varsayimSinirlari();
        kaynakSinamalari();
    }

    /**
     * Eşiği proje varsayımı olan beş Sarı kategori 2 kuralının sınırlarını sınar.
     *
     * @throws GecersizVeriHatasi ölçüm değeri reddedilirse (sınama kalır)
     */
    private static void varsayimSinirlari() throws GecersizVeriHatasi {
        TriyajKurali ates = new AnormalSicaklikKurali();
        sinir(ates, "Varsayım S2 ateş 38,0 uyar", vital(38.0, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), true);
        sinir(ates, "Varsayım S2 ateş 37,9 uymaz", vital(37.9, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), false);
        sinir(ates, "Varsayım S2 ateş 35,0 uymaz", vital(35.0, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), false);
        sinir(ates, "Varsayım S2 ateş 34,9 uyar", vital(34.9, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), true);
        TriyajKurali nabiz = new AnormalNabizKurali();
        sinir(nabiz, "Varsayım S2 nabız 59 uyar", vital(ATES, 59, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), true);
        sinir(nabiz, "Varsayım S2 nabız 60 uymaz", vital(ATES, 60, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), false);
        sinir(nabiz, "Varsayım S2 nabız 100 uymaz", vital(ATES, 100, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), false);
        sinir(nabiz, "Varsayım S2 nabız 101 uyar", vital(ATES, 101, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2), true);
        TriyajKurali solunum = new AnormalSolunumKurali();
        sinir(solunum, "Varsayım S2 solunum 11 uyar", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, 11, SPO2), true);
        sinir(solunum, "Varsayım S2 solunum 12 uymaz", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, 12, SPO2), false);
        sinir(solunum, "Varsayım S2 solunum 20 uymaz", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, 20, SPO2), false);
        sinir(solunum, "Varsayım S2 solunum 21 uyar", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, 21, SPO2), true);
        TriyajKurali spo2 = new AnormalSaturasyonKurali();
        sinir(spo2, "Varsayım S2 SpO2 94 uyar", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, 94), true);
        sinir(spo2, "Varsayım S2 SpO2 95 uymaz", vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, 95), false);
        TriyajKurali kb = new AnormalKanBasinciKurali();
        sinir(kb, "Varsayım S2 büyük tansiyon 89 uyar", vital(ATES, NABIZ, 89, 60, SOLUNUM, SPO2), true);
        sinir(kb, "Varsayım S2 büyük tansiyon 90 uymaz", vital(ATES, NABIZ, 90, 60, SOLUNUM, SPO2), false);
        sinir(kb, "Varsayım S2 büyük tansiyon 140 uymaz", vital(ATES, NABIZ, 140, 80, SOLUNUM, SPO2), false);
        sinir(kb, "Varsayım S2 büyük tansiyon 141 uyar", vital(ATES, NABIZ, 141, 80, SOLUNUM, SPO2), true);
        sinir(kb, "Varsayım S2 küçük tansiyon 91 uyar", vital(ATES, NABIZ, 130, 91, SOLUNUM, SPO2), true);
        sinir(kb, "Varsayım S2 küçük tansiyon 90 uymaz", vital(ATES, NABIZ, 130, 90, SOLUNUM, SPO2), false);
    }

    /**
     * Kuralların düzeyini, kaynağını, Ek-4'teki ifadeyi ve yeni kural eklemenin tek satır
     * olduğunu sınar.
     *
     * @throws GecersizVeriHatasi ölçüm değeri reddedilirse (sınama kalır)
     */
    private static void kaynakSinamalari() throws GecersizVeriHatasi {
        ArrayList<TriyajKurali> kurallar = AcilServisYonetimi.triyajKurallari();
        int[] beklenenDuzey = {Triyaj.KIRMIZI_1, Triyaj.KIRMIZI_2, Triyaj.KIRMIZI_2, Triyaj.SARI_1,
                Triyaj.SARI_2, Triyaj.SARI_2, Triyaj.SARI_2, Triyaj.SARI_2, Triyaj.SARI_2};
        boolean duzeylerDogru = true;
        boolean kaynaklarDogru = true;
        for (int i = 0; i < kurallar.size(); i++) {
            TriyajKurali kural = kurallar.get(i);
            duzeylerDogru = duzeylerDogru && kural.getDuzey() == beklenenDuzey[i];
            // İlk dört kural Ek-4'te sayıyla yazılıdır; kalan beşinin eşiği proje varsayımıdır.
            boolean varsayim = i >= 4;
            kaynaklarDogru = kaynaklarDogru && kural.getKaynak().startsWith("Tebliğ Ek-4")
                    && kural.isProjeVarsayimi() == varsayim
                    && (!varsayim || kural.getGerekce().contains(TriyajKurali.PROJE_VARSAYIMI));
        }
        denetle("Kural: düzeyler K1, K2, K2, S1 ve beş S2", duzeylerDogru);
        denetle("Kural: dördü Ek-4 kaynaklı, beşinin kaynağında ve gerekçesinde \"proje varsayımı\" yazar",
                kaynaklarDogru);
        denetle("Kural: gerekçeler Ek-4'teki ifadeyle aynı",
                new SolunumSayisiKurali().getGerekce().equals("Solunum sayısı < 10/dakika")
                        && new KalpHiziKurali().getGerekce().contains("\"Kalp hızı<50 veya >150 olması\"")
                        && new KanBasinciKurali().getGerekce().startsWith("Diastolik>110 mmHg, Sistolik>180 mmHg")
                        && new PulseoksimetriKurali().getGerekce()
                        .contains("pulseoksimetri değerinin<%90'nın altında"));

        // Yeni bir kural: tek bir (burada anonim) sınıf ve tek bir kuralEkle satırı yeter.
        TriyajDegerlendirici degerlendirici = new TriyajDegerlendirici();
        degerlendirici.kuralEkle(new TriyajKurali(Triyaj.SARI_1, "Sınama kuralı: ateş 40,0 ve üstü",
                "Sınama (proje varsayımı)") {
            /** Sınama kuralının koşulunu denetler (ölçüm koşulu sağlıyorsa true). */
            @Override
            public boolean uyarMi(VitalBulgu olcum) {
                return olcum.getAtes() >= 40.0;
            }
        });
        denetle("Kural: yeni kural bir sınıf ve bir satırla eklenir, değerlendirici onu kullanır",
                degerlendirici.degerlendir(vital(40.2, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2))
                        .getOnerilenDuzey() == Triyaj.SARI_1
                        && !degerlendirici.degerlendir(vital(39.9, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2))
                        .oneriVarMi());
    }

    /**
     * @param kural    sınanan kural
     * @param aciklama sınamanın açıklaması
     * @param olcum    ölçüm
     * @param beklenen kuralın uyması bekleniyorsa true
     */
    private static void sinir(TriyajKurali kural, String aciklama, VitalBulgu olcum, boolean beklenen) {
        denetle("Sınır: " + aciklama, kural.uyarMi(olcum) == beklenen);
    }

    // ================================================================== 23: öneri ve gerekçe

    /**
     * 23. grup: TriyajOnerisi'nin "öneri yok" durumunu, en acil önce sıralamayı, değişmezliğini
     * ve öneriden daha az acil düzeyde gerekçe istenmesini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    static void oneriVeGerekceSinamalari() throws AcilServisHatasi {
        VitalBulgu olagan = vital(ATES, NABIZ, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2);
        TriyajOnerisi yok = AcilServisYonetimi.triyajOnerisiVer(olagan);
        denetle("Öneri: olağan ölçümde öneri yok, nedeni yazar",
                !yok.oneriVarMi() && yok.getOnerilenDuzey() == Triyaj.YAPILMADI
                        && yok.ozet().equals(TriyajOnerisi.ONERI_YOK) && yok.gerekceler().isEmpty());
        TriyajOnerisi olcumsuz = AcilServisYonetimi.triyajOnerisiVer(null);
        denetle("Öneri: ölçüm yoksa \"ölçüm girilmedi\" der",
                !olcumsuz.oneriVarMi() && olcumsuz.ozet().equals(TriyajOnerisi.OLCUM_YOK));

        // Solunum 8 (K1), nabız 45 ve SpO2 85 (K2), üçünün "anormal" kuralı (S2): altı eşleşme.
        TriyajOnerisi coklu = AcilServisYonetimi.triyajOnerisiVer(vital(ATES, 45, SISTOLIK, DIYASTOLIK, 8, 85));
        ArrayList<TriyajKurali> eslesen = coklu.getEslesenKurallar();
        boolean sirali = true;
        for (int i = 1; i < eslesen.size(); i++) {
            sirali = sirali && eslesen.get(i - 1).getDuzey() <= eslesen.get(i).getDuzey();
        }
        denetle("Öneri: en acil kural kazanır (Kırmızı 1), altı gerekçe en acilden sıralı",
                coklu.getOnerilenDuzey() == Triyaj.KIRMIZI_1 && eslesen.size() == 6 && sirali
                        && coklu.gerekceler().get(0).startsWith("Kırmızı (kategori 1): Solunum sayısı < 10/dakika"));
        denetle("Öneri: aynı düzeydeki kurallar ekleniş sırasında kalır (kalp hızı, sonra pulseoksimetri)",
                eslesen.get(1) instanceof KalpHiziKurali && eslesen.get(2) instanceof PulseoksimetriKurali);
        eslesen.clear();
        denetle("Öneri: değişmez; verilen listeyi silmek öneriyi değiştirmez",
                coklu.getEslesenKurallar().size() == 6 && coklu.gerekceler().size() == 6);
        TriyajOnerisi yuksekTansiyon = AcilServisYonetimi.triyajOnerisiVer(vital(ATES, NABIZ, 190, 100, SOLUNUM, SPO2));
        denetle("Öneri: büyük tansiyon 190 -> Sarı 1 (Ek-4), ayrıca S2 varsayımı da listelenir",
                yuksekTansiyon.getOnerilenDuzey() == Triyaj.SARI_1 && yuksekTansiyon.getEslesenKurallar().size() == 2
                        && !yuksekTansiyon.getEslesenKurallar().get(0).isProjeVarsayimi());
        gerekceSinamalari();
        varsayimVeYorumSinamalari();
    }

    /**
     * Proje varsayımı ve proje yorumu bilgisinin metinden değil override edilen metottan
     * geldiğini; yalnızca proje varsayımı kurallarından gelen önerinin gerekçe istemediğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void varsayimVeYorumSinamalari() throws AcilServisHatasi {
        TriyajKurali metinliKural = new TriyajKurali(Triyaj.SARI_2, "Sınama", "Sınama (proje varsayımı)") {
            /** Sınama kuralının koşulunu denetler (ölçüm koşulu sağlıyorsa true). */
            @Override
            public boolean uyarMi(VitalBulgu olcum) {
                return false;
            }
        };
        denetle("Kural: kaynak metninde \"proje varsayımı\" geçmesi sonucu değiştirmez (bilgi override'dan gelir)",
                !metinliKural.isProjeVarsayimi() && !metinliKural.isProjeYorumu());
        denetle("Kural: kalp hızı, pulseoksimetri ve kan basıncı proje yorumu; solunum sayısı değil; "
                + "anormal nabız proje varsayımı",
                new KalpHiziKurali().isProjeYorumu() && new PulseoksimetriKurali().isProjeYorumu()
                        && new KanBasinciKurali().isProjeYorumu() && !new SolunumSayisiKurali().isProjeYorumu()
                        && new AnormalNabizKurali().isProjeVarsayimi() && !new KalpHiziKurali().isProjeVarsayimi()
                        && new PulseoksimetriKurali().getGerekce().startsWith("Pulseoksimetri %90'ın altında"));
        VitalBulgu nabiz101 = vital(36.8, 101, 125, 80, 16, 98);
        TriyajOnerisi oneri = AcilServisYonetimi.triyajOnerisiVer(nabiz101);
        denetle("Gerekçe: yalnızca proje varsayımından gelen öneride (nabız 101 -> Sarı 2) Yeşil gerekçe istemez",
                oneri.getOnerilenDuzey() == Triyaj.SARI_2 && oneri.getEk4OnerilenDuzey() == Triyaj.YAPILMADI
                        && !AcilServisYonetimi.gerekceGerekirMi(Triyaj.YESIL, nabiz101));
        VitalBulgu nabiz155 = vital(ATES, 155, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2);
        denetle("Gerekçe: Ek-4 kuralı da eşleşince (nabız 155) Ek-4 önerisi Kırmızı 2'dir",
                AcilServisYonetimi.triyajOnerisiVer(nabiz155).getEk4OnerilenDuzey() == Triyaj.KIRMIZI_2);
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("triyaj-varsayim");
        yonetim.girisYap("gokhan", TestCalistirici.SIFRE);
        Basvuru d = yonetim.hastaKaydet(TestCalistirici.tcNo(303), "Nehir", "Ak", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", TestCalistirici.SIFRE);
        yonetim.triyajYap(d.getProtokolNo(), Triyaj.YESIL, nabiz101);
        denetle("Gerekçe: üç parametreli triyajYap ile Yeşil kaydedilir, kayıt \"öneriden az acil\" der",
                d.getTriyajKodu() == Triyaj.YESIL && d.getSonTriyajKaydi().isOnerininAltinda());
        yonetim.kapat();
    }

    /**
     * Öneriden daha az acil düzey seçilince gerekçenin zorunlu olduğunu, aynı ya da daha acil
     * düzeyde gerekmediğini ve gerekçenin günlüğe yazıldığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void gerekceSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("triyaj-gerekce");
        yonetim.girisYap("gokhan", TestCalistirici.SIFRE);
        Basvuru a = yonetim.hastaKaydet(TestCalistirici.tcNo(300), "Kerem", "Aksoy", "Çarpıntı", Basvuru.AYAKTAN);
        Basvuru b = yonetim.hastaKaydet(TestCalistirici.tcNo(301), "Lale", "Er", "Çarpıntı", Basvuru.AYAKTAN);
        Basvuru c = yonetim.hastaKaydet(TestCalistirici.tcNo(302), "Murat", "Su", "Çarpıntı", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", TestCalistirici.SIFRE);
        VitalBulgu hizliNabiz = vital(ATES, 155, SISTOLIK, DIYASTOLIK, SOLUNUM, SPO2);

        denetle("Gerekçe: nabız 155 (öneri Kırmızı 2) için Sarı 2 seçmek gerekçe ister, Kırmızı 1 istemez",
                AcilServisYonetimi.gerekceGerekirMi(Triyaj.SARI_2, hizliNabiz)
                        && !AcilServisYonetimi.gerekceGerekirMi(Triyaj.KIRMIZI_1, hizliNabiz)
                        && !AcilServisYonetimi.gerekceGerekirMi(Triyaj.YESIL, null));
        denetle("Gerekçe: gerekçesiz daha az acil düzey reddedilir, başvuru değişmez",
                gerekceAlaniHatasi(yonetim, a.getProtokolNo(), hizliNabiz, null)
                        && a.getDurum() == Durum.TRIYAJ_BEKLIYOR);
        denetle("Gerekçe: " + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakterden kısa gerekçe reddedilir",
                gerekceAlaniHatasi(yonetim, a.getProtokolNo(), hizliNabiz, "  az  "));
        yonetim.triyajYap(a.getProtokolNo(), Triyaj.SARI_2, hizliNabiz, "Sporcu; ölçüm 5 dk sonra tekrarlanacak");
        yonetim.triyajYap(b.getProtokolNo(), Triyaj.KIRMIZI_1, hizliNabiz);
        yonetim.triyajYap(c.getProtokolNo(), Triyaj.KIRMIZI_2, hizliNabiz);
        denetle("Gerekçe: gerekçeyle daha az acil, gerekçesiz daha acil ve aynı düzey kabul edilir",
                a.getTriyajKodu() == Triyaj.SARI_2 && b.getTriyajKodu() == Triyaj.KIRMIZI_1
                        && c.getTriyajKodu() == Triyaj.KIRMIZI_2);
        yonetim.girisYap("elif", TestCalistirici.SIFRE);
        ArrayList<String> gunluk = yonetim.islemGunluguOku();
        boolean gunlukte = false;
        for (int i = 0; i < gunluk.size(); i++) {
            String satir = gunluk.get(i);
            if (satir.contains(";isil;Triyaj yapıldı: protokol " + a.getProtokolNo())
                    && satir.contains("öneri: Kırmızı (kategori 2)") && satir.contains("gerekçe: Sporcu")) {
                gunlukte = true;
            }
        }
        denetle("Gerekçe: günlüğe öneri ve gerekçeyle birlikte yazılır", gunlukte);
        yonetim.kapat();
    }

    /**
     * Sarı 2 seçerek gerekçeli triyajı dener.
     *
     * @return GecersizVeriHatasi "Gerekçe" alanıyla atıldıysa true
     * @throws AcilServisHatasi başka bir istisna atılırsa
     */
    private static boolean gerekceAlaniHatasi(AcilServisYonetimi yonetim, int no, VitalBulgu olcum, String gerekce)
            throws AcilServisHatasi {
        try {
            yonetim.triyajYap(no, Triyaj.SARI_2, olcum, gerekce);
            return false;
        }
        catch (GecersizVeriHatasi ex) {
            return ex.getAlanAdi().equals("Gerekçe");
        }
    }

    // ================================================================== 24: ya hepsi ya hiçbiri

    /**
     * 24. grup: kayıt yarıda kesildiğinde (yazmayı durduran engel klasörü) bellekteki ve
     * diskteki her şeyin işlemden önceki halinde kaldığını; açılışta yarım kaydın kurala göre
     * tamamlandığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    static void geriSarmaSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("geri-sarma");
        File klasor = yonetim.getVeriKlasoru();
        yonetim.girisYap("gokhan", TestCalistirici.SIFRE);
        Basvuru b1 = yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", TestCalistirici.SIFRE);
        yonetim.triyajYap(b1.getProtokolNo(), Triyaj.SARI_2, null);
        birinciAsamaSinamalari(yonetim, klasor, b1);
        ikinciAsamaSinamalari(yonetim, klasor);
        yonetim.kapat();
        AcilServisYonetimi yeniden = new AcilServisYonetimi(klasor);
        yeniden.veriyiYukle();
        denetle("Geri sarma: engeller kalkınca klasör hatasız açılır, yarım kayıt uyarısı yok",
                yeniden.getAtlananSatirSayisi() == 0 && yeniden.getYuklemeUyarilari().isEmpty());
        yeniden.kapat();
        kurtarmaSinamalari();
    }

    /**
     * 1. aşamada (".yeni" yazılırken) kesilen kaydı sınar: hasta kaydı ve triyaj geri sarılır.
     *
     * @param yonetim hemşire oturumu açık sistem
     * @param klasor  veri klasörü
     * @param b1      muayene bekleyen (Sarı 2) başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel dosyası yazılamazsa
     */
    private static void birinciAsamaSinamalari(AcilServisYonetimi yonetim, File klasor, Basvuru b1)
            throws AcilServisHatasi, IOException {
        File engel = engelKoy(new File(klasor, "basvurular.txt" + IkiAsamaliKayit.YENI_EKI));
        String oncekiDisk = diskOzeti(klasor);
        int sonrakiNo = Basvuru.getSonrakiProtokolNo();
        yonetim.girisYap("gokhan", TestCalistirici.SIFRE);
        boolean kayitHatasi = false;
        try {
            yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasi = true;
        }
        denetle("Geri sarma (1. aşama): hasta kaydı kaydedilemezse hata çağırana ulaşır, hasta ve başvuru "
                        + "listeden çıkar, protokol sayacı geri döner",
                kayitHatasi && yonetim.getHastaListesi().size() == 1 && yonetim.listele().size() == 1
                        && Basvuru.getSonrakiProtokolNo() == sonrakiNo);
        yonetim.girisYap("isil", TestCalistirici.SIFRE);
        boolean triyajHatasi = false;
        try {
            yonetim.yenidenTriyajYap(b1.getProtokolNo(), Triyaj.KIRMIZI_2, null, "Bekleme alanında kötüleşti");
        }
        catch (VeriDosyasiHatasi ex) {
            triyajHatasi = true;
        }
        denetle("Geri sarma (1. aşama): yeniden triyaj kaydedilemezse eski düzey ve tek kayıtlık geçmiş kalır",
                triyajHatasi && b1.getTriyajKodu() == Triyaj.SARI_2 && b1.getTriyajGecmisi().size() == 1);
        denetle("Geri sarma (1. aşama): diskteki dosyalar aynen eski halinde, yarım dosya kalmaz",
                diskOzeti(klasor).equals(oncekiDisk));
        engelKaldir(engel);
        yonetim.geriAl(b1.getProtokolNo());
        denetle("Geri sarma (1. aşama): başarısız triyajın geri alma kaydı silinmiş (geri al, Sarı 2'yi değil "
                + "triyaj öncesini getirir)", b1.getDurum() == Durum.TRIYAJ_BEKLIYOR);
        yonetim.triyajYap(b1.getProtokolNo(), Triyaj.SARI_2, null);
        yonetim.girisYap("gokhan", TestCalistirici.SIFRE);
        Basvuru b2 = yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        denetle("Geri sarma (1. aşama): engel kalkınca aynı kayıt yapılır, başarısız denemenin numarasını alır",
                b2.getProtokolNo() == sonrakiNo);
    }

    /**
     * 2. aşamada (dosyalar yerine konurken) kesilen kaydı sınar: önceki dosyalar yerine
     * konmuşken son dosya konamaz, konanlar geri alınır; muayene, yatak, kapatma, geri alma,
     * personel ekleme ve şifre değişikliği bellekte geri sarılır.
     *
     * @param yonetim sistem (iki muayene bekleyen başvuru)
     * @param klasor  veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel dosyası yazılamazsa
     */
    private static void ikinciAsamaSinamalari(AcilServisYonetimi yonetim, File klasor)
            throws AcilServisHatasi, IOException {
        yonetim.girisYap("isil", TestCalistirici.SIFRE);
        yonetim.triyajYap(yonetim.listele(Durum.TRIYAJ_BEKLIYOR).get(0).getProtokolNo(), Triyaj.YESIL, null);
        yonetim.girisYap("elif", TestCalistirici.SIFRE);
        Basvuru c = yonetim.siradakiHastayiCagir();
        // yataklar.txt altı dosyanın beşincisidir: öncekiler (dört dosya) yerine konduktan sonra kayıt durur.
        File engel = engelKoy(new File(klasor, "yataklar.txt" + IkiAsamaliKayit.ESKI_EKI));
        String oncekiDisk = diskOzeti(klasor);
        Basvuru bekleyen = yonetim.listele(Durum.MUAYENE_BEKLIYOR).get(0);
        int basarisiz = 0;
        for (int islem = 1; islem <= 6; islem++) {
            if (kayitBasarisizMi(yonetim, islem, c.getProtokolNo())) {
                basarisiz++;
            }
        }
        denetle("Geri sarma (2. aşama): altı işlemin altısı da kaydedilemedi hatası verir", basarisiz == 6);
        denetle("Geri sarma (2. aşama): sıradaki çağrılmamış, muayenedeki hasta yatağa alınmamış, kapanmamış",
                bekleyen.getDurum() == Durum.MUAYENE_BEKLIYOR && bekleyen.getDoktor() == null
                        && c.getDurum() == Durum.MUAYENEDE && c.getYatakNo() == 0 && c.acikMi()
                        && !yonetim.getYataklar()[3].isDolu());
        denetle("Geri sarma (2. aşama): personel eklenmemiş, eski şifre geçerli",
                yonetim.getPersonelListesi().size() == 3
                        && yonetim.getAktifPersonel().sifreDogruMu(TestCalistirici.SIFRE));
        denetle("Geri sarma (2. aşama): yerine konmuş dört dosya geri alınmış, disk aynen eski halinde",
                diskOzeti(klasor).equals(oncekiDisk));
        engelKaldir(engel);
        yonetim.geriAl(c.getProtokolNo());
        denetle("Geri sarma (2. aşama): başarısız geri almanın sildiği kayıt geri gelir (muayene geri alınır)",
                c.getDurum() == Durum.MUAYENE_BEKLIYOR && c.getDoktor() == null);
    }

    /**
     * Engel varken kaydı başarısız olması gereken işlemlerden birini dener.
     *
     * @param yonetim yönetici doktor oturumu açık sistem
     * @param islem   1: çağır, 2: yatak ata, 3: kapat, 4: geri al, 5: personel ekle, 6: şifre değiştir
     * @param no      muayenedeki başvuru
     * @return VeriDosyasiHatasi atıldıysa true
     * @throws AcilServisHatasi başka bir istisna atılırsa
     */
    private static boolean kayitBasarisizMi(AcilServisYonetimi yonetim, int islem, int no) throws AcilServisHatasi {
        try {
            switch (islem) {
                case 1:
                    yonetim.siradakiHastayiCagir();
                    break;
                case 2:
                    yonetim.yatakAta(no, 4);
                    break;
                case 3:
                    yonetim.basvuruKapat(no, Durum.TABURCU, "Kaydedilemeyecek taburcu");
                    break;
                case 4:
                    yonetim.geriAl(no);
                    break;
                case 5:
                    yonetim.personelEkle(new Hemsire(TestCalistirici.tcNo(310), "Nur", "Tan", "H-310", "nur", "abcd",
                            true));
                    break;
                default:
                    yonetim.sifreDegistir(TestCalistirici.SIFRE, "Yeni-5678");
            }
            return false;
        }
        catch (VeriDosyasiHatasi ex) {
            return true;
        }
    }

    /**
     * Açılışta yarım kalan kaydın kuralını sınar: onay dosyası varsa yeni hal, yoksa eski hal.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    private static void kurtarmaSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "kurtarma");
        AcilServisYonetimi ilk = TestCalistirici.yeniSistem("kurtarma");
        ilk.girisYap("gokhan", TestCalistirici.SIFRE);
        ilk.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        ilk.kapat();
        String[] hastaEski = dosyaIcerigi(new File(klasor, "hastalar.txt"));
        String[] basvuruEski = dosyaIcerigi(new File(klasor, "basvurular.txt"));
        ilk.veriyiYukle();
        ilk.girisYap("gokhan", TestCalistirici.SIFRE);
        ilk.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        ilk.kapat();
        String[] hastaYeni = dosyaIcerigi(new File(klasor, "hastalar.txt"));
        String[] basvuruYeni = dosyaIcerigi(new File(klasor, "basvurular.txt"));

        yarimKayitHazirla(klasor, hastaEski, basvuruEski, hastaYeni, basvuruYeni, true);
        int hastaSayisi = yukleVeSay(klasor, "onay dosyası vardı");
        denetle("Kurtarma: onay dosyası varsa kayıt ileri bitirilir (yeni hal: 2 hasta), artık dosya kalmaz",
                hastaSayisi == 2 && artikYok(klasor));
        yarimKayitHazirla(klasor, hastaEski, basvuruEski, hastaYeni, basvuruYeni, false);
        hastaSayisi = yukleVeSay(klasor, "onay dosyası yoktu");
        denetle("Kurtarma: onay dosyası yoksa yarım dosyalar silinir, eski hal geri konur (1 hasta)",
                hastaSayisi == 1 && artikYok(klasor) && new File(klasor, "hastalar.txt").exists());
        kurtarmaKenarSinamalari(klasor, hastaYeni, basvuruYeni);
    }

    /**
     * Kurtarma kuralının kenar durumları: onay varken .yeni'si olmayan deponun tek kopyası
     * (.eski) silinmez, geri konur; onayda adı olmayan .yeni ileri bitirilmez; tek dosyalık
     * kayıt başka bir kayıttan kalmış onay dosyasını silmez.
     *
     * @param klasor      eski hali (1 hasta) yüklü veri klasörü
     * @param hastaYeni   hastalar.txt'nin yeni içeriği (2 hasta)
     * @param basvuruYeni basvurular.txt'nin yeni içeriği
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    private static void kurtarmaKenarSinamalari(File klasor, String[] hastaYeni, String[] basvuruYeni)
            throws AcilServisHatasi, IOException {
        File hastalar = new File(klasor, "hastalar.txt");
        File basvurular = new File(klasor, "basvurular.txt");
        File onay = new File(klasor, IkiAsamaliKayit.ONAY_DOSYASI_ADI);
        String[] basvuruOnce = dosyaIcerigi(basvurular);
        hastalar.renameTo(new File(klasor, "hastalar.txt" + IkiAsamaliKayit.ESKI_EKI));
        String[] onayMetni = {"# sınama", "hastalar.txt", "basvurular.txt"};
        TestCalistirici.dosyayaYaz(onay, onayMetni);
        int sayi = yukleVeSay(klasor, "onay dosyası vardı");
        denetle("Kurtarma: onay var, .yeni yok, .eski var, asıl yok -> .eski geri konur, hasta kaybolmaz (1 hasta)",
                sayi == 1 && hastalar.exists() && artikYok(klasor));

        String[] yalnizHasta = {"# sınama", "hastalar.txt"};
        TestCalistirici.dosyayaYaz(onay, yalnizHasta);
        TestCalistirici.dosyayaYaz(new File(klasor, "hastalar.txt" + IkiAsamaliKayit.YENI_EKI), hastaYeni);
        TestCalistirici.dosyayaYaz(new File(klasor, "basvurular.txt" + IkiAsamaliKayit.YENI_EKI), basvuruYeni);
        sayi = yukleVeSay(klasor, "onay dosyası vardı");
        denetle("Kurtarma: yalnızca onayda adı yazan dosya ileri bitirilir; adı olmayanın .yeni'si silinir",
                sayi == 2 && Arrays.equals(dosyaIcerigi(basvurular), basvuruOnce) && artikYok(klasor));

        TestCalistirici.dosyayaYaz(onay, onayMetni);
        new HastaDeposu(klasor).kaydet(new ArrayList<Hasta>());
        boolean onayKaldi = onay.exists();
        onay.delete();
        denetle("Tek dosyalık kayıt (onaysız) başka kayıttan kalmış kayit.onay'ı silmez", onayKaldi);
    }

    /**
     * Klasörde 2. aşamanın ortasında kesilmiş bir kaydı taklit eder: hastalar.txt kenara
     * alınmış (".eski"), basvurular.txt henüz yerinde; ikisinin de ".yeni"si yazılmış.
     *
     * @param klasor      veri klasörü
     * @param hastaEski   hastalar.txt'nin eski içeriği
     * @param basvuruEski basvurular.txt'nin eski içeriği
     * @param hastaYeni   hastalar.txt'nin yeni içeriği
     * @param basvuruYeni basvurular.txt'nin yeni içeriği
     * @param onayli      true ise onay dosyası da yazılır
     * @throws IOException dosya yazılamazsa
     */
    private static void yarimKayitHazirla(File klasor, String[] hastaEski, String[] basvuruEski, String[] hastaYeni,
                                          String[] basvuruYeni, boolean onayli) throws IOException {
        File hastalar = new File(klasor, "hastalar.txt");
        File basvurular = new File(klasor, "basvurular.txt");
        TestCalistirici.dosyayaYaz(new File(klasor, "hastalar.txt" + IkiAsamaliKayit.ESKI_EKI), hastaEski);
        hastalar.delete();
        TestCalistirici.dosyayaYaz(basvurular, basvuruEski);
        TestCalistirici.dosyayaYaz(new File(klasor, "hastalar.txt" + IkiAsamaliKayit.YENI_EKI), hastaYeni);
        TestCalistirici.dosyayaYaz(new File(klasor, "basvurular.txt" + IkiAsamaliKayit.YENI_EKI), basvuruYeni);
        if (onayli) {
            String[] onay = {"# sınama", "hastalar.txt", "basvurular.txt"};
            TestCalistirici.dosyayaYaz(new File(klasor, IkiAsamaliKayit.ONAY_DOSYASI_ADI), onay);
        }
    }

    /**
     * Klasörü açar, kurtarma uyarısını denetler, hasta sayısını verir ve kapatır.
     *
     * @param klasor          veri klasörü
     * @param beklenenUyari   yükleme uyarısında geçmesi gereken metin
     * @return yüklenen hasta sayısı; uyarı yoksa ya da bozuk satır varsa -1
     * @throws AcilServisHatasi yükleme başarısız olursa
     */
    private static int yukleVeSay(File klasor, String beklenenUyari) throws AcilServisHatasi {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        ArrayList<String> uyarilar = yonetim.getYuklemeUyarilari();
        yonetim.girisYap("elif", TestCalistirici.SIFRE);
        int sayi = yonetim.getHastaListesi().size();
        yonetim.kapat();
        if (uyarilar.size() != 1 || !uyarilar.get(0).contains(beklenenUyari) || yonetim.getAtlananSatirSayisi() != 0) {
            return -1;
        }
        return sayi;
    }

    /**
     * @param klasor veri klasörü
     * @return klasörde ".yeni", ".eski" ya da onay dosyası yoksa true
     */
    private static boolean artikYok(File klasor) {
        File[] dosyalar = klasor.listFiles();
        for (int i = 0; i < dosyalar.length; i++) {
            String ad = dosyalar[i].getName();
            if (ad.endsWith(IkiAsamaliKayit.YENI_EKI) || ad.endsWith(IkiAsamaliKayit.ESKI_EKI)
                    || ad.equals(IkiAsamaliKayit.ONAY_DOSYASI_ADI)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verilen adın yerine içi dolu bir klasör koyar: o ada yazmak, onu silmek ya da onun
     * üstüne taşımak başarısız olur (bkz. dosya başındaki NEDEN).
     *
     * @param ad engellenecek dosya adı
     * @return konan klasör
     * @throws IOException klasörün içine dosya yazılamazsa
     */
    static File engelKoy(File ad) throws IOException {
        ad.mkdir();
        String[] icerik = {"engel"};
        TestCalistirici.dosyayaYaz(new File(ad, "engel.txt"), icerik);
        return ad;
    }

    /** @param engel engelKoy ile konan klasör; içindekiyle birlikte silinir */
    static void engelKaldir(File engel) {
        TestCalistirici.klasoruSil(engel);
    }

    /**
     * Klasördeki dosyaların adlarını (sıralı) ve veri dosyalarının içeriğini tek metinde
     * toplar. İşlem günlüğü dahil edilmez: başarısız deneme de günlüğe bilerek yazılır.
     *
     * @param klasor veri klasörü
     * @return karşılaştırılabilir özet
     * @throws IOException dosya okunamazsa
     */
    private static String diskOzeti(File klasor) throws IOException {
        File[] dosyalar = klasor.listFiles();
        ArrayList<String> adlar = new ArrayList<String>();
        for (int i = 0; i < dosyalar.length; i++) {
            adlar.add(dosyalar[i].getName());
        }
        Collections.sort(adlar);
        String ozet = "";
        for (int i = 0; i < adlar.size(); i++) {
            String ad = adlar.get(i);
            ozet = ozet + "[" + ad + "]\n";
            File dosya = new File(klasor, ad);
            if (dosya.isFile() && !ad.equals("islem-gunlugu.txt")) {
                String[] satirlar = dosyaIcerigi(dosya);
                for (int j = 0; j < satirlar.length; j++) {
                    ozet = ozet + satirlar[j] + "\n";
                }
            }
        }
        return ozet;
    }

    /**
     * @param dosya okunacak UTF-8 dosya
     * @return dosyanın bütün satırları
     * @throws IOException dosya açılamazsa
     */
    private static String[] dosyaIcerigi(File dosya) throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                satirlar.add(okuyucu.nextLine());
            }
        }
        String[] dizi = new String[satirlar.size()];
        for (int i = 0; i < dizi.length; i++) {
            dizi[i] = satirlar.get(i);
        }
        return dizi;
    }

    // ================================================================== 25: şifre özeti

    /**
     * 25. grup: şifrenin tuzlu SHA-256 özetiyle saklandığını, şifre değiştirmeyi ve eski
     * (düz şifreli) personel dosyasının yedeklenip dönüştürüldüğünü sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    static void sifreSinamalari() throws AcilServisHatasi, IOException {
        Personel p1 = new Doktor(TestCalistirici.TC_1, "Elif", "Aydın", "D-101", "elif", "1234", "Acil Tıp");
        Personel p2 = new Hemsire(TestCalistirici.TC_2, "Işıl", "Şimşek", "H-201", "isil", "1234", true);
        String satir = p1.dosyaSatirinaCevir();
        denetle("Şifre: dosya satırında şifre yok; 11 alan, 32 karakter tuz, 64 karakter özet",
                !satir.contains(";1234;") && satir.split(";", -1).length == 11
                        && p1.getSifreTuzu().length() == 32 && p1.getSifreOzeti().length() == 64);
        denetle("Şifre: aynı şifrenin iki personelde özeti farklı (tuz), ikisi de doğrulanır",
                !p1.getSifreOzeti().equals(p2.getSifreOzeti()) && p1.sifreDogruMu("1234") && p2.sifreDogruMu("1234")
                        && !p1.sifreDogruMu("1234 ") && !p1.sifreDogruMu(null));
        boolean bozukReddedildi = false;
        try {
            p1.kayitliSifreyiYukle("kisa", p1.getSifreOzeti());
        }
        catch (GecersizVeriHatasi ex) {
            bozukReddedildi = ex.getAlanAdi().equals("Şifre tuzu") && p1.sifreDogruMu("1234");
        }
        denetle("Şifre: bozuk tuz reddedilir, eski özet değişmez", bozukReddedildi);
        sifreDegistirmeSinamalari();
        eskiPersonelDosyasiSinamalari();
    }

    /**
     * Varsayılan hesapların özetle yazıldığını ve şifre değiştirmenin kurallarını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      personel dosyası okunamazsa
     */
    private static void sifreDegistirmeSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("sifre");
        File personelDosyasi = new File(yonetim.getVeriKlasoru(), "personel.txt");
        denetle("Şifre: varsayılan üç hesabın şifresi dosyada düz metin olarak yok",
                !TestCalistirici.satirVarMi(personelDosyasi, "DOKTOR;41000000140;Elif;Aydın;;D-001;elif;1234;")
                        && dosyadaGecmiyor(personelDosyasi, ";1234;"));
        yonetim.girisYap("elif", TestCalistirici.SIFRE);
        denetle("Şifre değiştir: eski şifre yanlışsa reddedilir",
                sifreAlaniHatasi(yonetim, "4321", "Yeni-5678").equals("Eski şifre"));
        denetle("Şifre değiştir: yeni şifre eskisiyle aynıysa reddedilir",
                sifreAlaniHatasi(yonetim, "1234", "1234").equals("Yeni şifre"));
        denetle("Şifre değiştir: kurala uymayan yeni şifre (3 karakter) reddedilir",
                sifreAlaniHatasi(yonetim, "1234", "abc").equals("Şifre"));
        yonetim.sifreDegistir("1234", "Yeni-5678");
        boolean eskiReddedildi = false;
        try {
            yonetim.girisYap("elif", "1234");
        }
        catch (KayitBulunamadiHatasi ex) {
            eskiReddedildi = true;
        }
        yonetim.kapat();
        AcilServisYonetimi yeniden = new AcilServisYonetimi(yonetim.getVeriKlasoru());
        yeniden.veriyiYukle();
        denetle("Şifre değiştir: eski şifre artık geçmez, yeni şifre kapatıp açınca da geçer",
                eskiReddedildi && yeniden.girisYap("elif", "Yeni-5678") != null);
        yeniden.kapat();
    }

    /**
     * @return GecersizVeriHatasi atıldıysa hatalı alanın adı; işlem yapıldıysa boş metin
     * @throws AcilServisHatasi başka bir istisna atılırsa
     */
    private static String sifreAlaniHatasi(AcilServisYonetimi yonetim, String eski, String yeni)
            throws AcilServisHatasi {
        try {
            yonetim.sifreDegistir(eski, yeni);
            return "";
        }
        catch (GecersizVeriHatasi ex) {
            return ex.getAlanAdi();
        }
    }

    /**
     * Önceki sürümün yazdığı (düz şifreli, 10 alanlı) personel dosyasının okunduğunu, önce
     * yedeklendiğini, sonra yeni biçimle yazıldığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    private static void eskiPersonelDosyasiSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "eski-personel");
        klasor.mkdirs();
        File personelDosyasi = new File(klasor, "personel.txt");
        String[] eskiDosya = {"# tur;tcNo;ad;soyad;dogumTarihi;sicilNo;kullaniciAdi;sifre;ozelAlan;yonetici",
                "DOKTOR;41000000140;Elif;Aydın;;D-001;elif;1234;Acil Tıp;true",
                "HEMSIRE;42000000208;Işıl;Şimşek;;H-001;isil;1234;true;false",
                "KAYIT;43000000366;Gökhan;Yıldız;;K-001;gokhan;1234;1;false"};
        TestCalistirici.dosyayaYaz(personelDosyasi, eskiDosya);

        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        ArrayList<String> uyarilar = yonetim.getYuklemeUyarilari();
        File yedek = yonetim.getSonYedekKlasoru();
        boolean girdi = yonetim.girisYap("elif", "1234") != null && yonetim.girisYap("gokhan", "1234") != null;
        denetle("Eski personel: düz şifreli 10 alanlı satırlar okunur, üç hesap 1234 ile girer, uyarı verilir",
                yonetim.getAtlananSatirSayisi() == 0 && girdi && uyarilar.size() == 1
                        && uyarilar.get(0).contains("eski biçimdeydi"));
        denetle("Eski personel: dosya yeni biçimle yazılır (11 alan, düz şifre yok)",
                dosyadaGecmiyor(personelDosyasi, ";1234;")
                        && TestCalistirici.satirVarMi(personelDosyasi,
                        "# tur;tcNo;ad;soyad;dogumTarihi;sicilNo;kullaniciAdi;sifreTuzu"));
        denetle("Eski personel: dönüştürmeden önce eski dosyanın yedeği alınır",
                yedek != null && TestCalistirici.satirVarMi(new File(yedek, "personel.txt"),
                        "DOKTOR;41000000140;Elif;Aydın;;D-001;elif;1234;"));
        yonetim.kapat();
        AcilServisYonetimi yeniden = new AcilServisYonetimi(klasor);
        yeniden.veriyiYukle();
        denetle("Eski personel: ikinci açılışta dönüştürme ve yedek yinelenmez",
                yeniden.getYuklemeUyarilari().isEmpty() && yeniden.getSonYedekKlasoru() == null);
        yeniden.kapat();
    }

    /**
     * @param dosya   okunacak dosya
     * @param aranan  aranan metin
     * @return dosyanın hiçbir satırında aranan metin geçmiyorsa true
     * @throws IOException dosya okunamazsa
     */
    private static boolean dosyadaGecmiyor(File dosya, String aranan) throws IOException {
        String[] satirlar = dosyaIcerigi(dosya);
        for (int i = 0; i < satirlar.length; i++) {
            if (satirlar[i].contains(aranan)) {
                return false;
            }
        }
        return true;
    }

    // ================================================================== 26: veri kilidi

    /**
     * 26. grup: ikinci yazıcının reddedildiğini, panonun kilide dokunmadığını, kapatınca
     * kilidin kalktığını, eski kilidin yalnızca açıkça devralındığını, taze kilidin
     * devralınamadığını ve kilidi elinden alınan programın kayıt yapamadığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      kilit dosyası yazılamazsa
     */
    static void kilitSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi ilk = TestCalistirici.yeniSistem("kilit");
        File klasor = ilk.getVeriKlasoru();
        File kilit = new File(klasor, VeriKilidi.DOSYA_ADI);
        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        VeriKilitliHatasi hata = yuklemeHatasi(ikinci, false);
        denetle("Kilit: klasör açıkken ikinci yazıcı VeriKilitliHatasi alır (taze kilit, sahibi yazılı)",
                hata != null && !hata.isEski() && hata.getKilitSahibi() != null
                        && hata.getMessage().contains("başka bir programda") && !ikinci.isYazmayaAcik());
        String kilitIcerigi = dosyaIcerigi(kilit)[1];
        int panoSatiri = new KlasorKaynagi(klasor).panoVerisiVer(new Date()).satirSayisi();
        denetle("Kilit: pano (salt okunur) kilit varken okur ve kilide dokunmaz",
                panoSatiri == 0 && dosyaIcerigi(kilit)[1].equals(kilitIcerigi));
        ilk.veriyiYukle();
        denetle("Kilit: kilidi tutan nesne yeniden yükleyebilir, kimliği aynı kalır",
                ilk.isYazmayaAcik() && dosyaIcerigi(kilit)[1].split(";")[0].equals(kilitIcerigi.split(";")[0]));
        ilk.kapat();
        ikinci.veriyiYukle();
        denetle("Kilit: kapat() kilidi kaldırır, ikinci yazıcı artık açar", ikinci.isYazmayaAcik());
        ikinci.kapat();
        ikinci.kapat();
        denetle("Kilit: kapat() birden çok kez çağrılabilir; kilit dosyası kalmaz", !kilit.exists());

        ilk.girisYap("gokhan", TestCalistirici.SIFRE);
        boolean kapaliyken = false;
        try {
            ilk.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        }
        catch (VeriKilitliHatasi ex) {
            kapaliyken = true;
        }
        denetle("Kilit: kapatılmış nesne kayıt yapamaz; işlem geri sarılır",
                kapaliyken && ilk.getHastaListesi().isEmpty());
        denetle("Kilit: canRead/canWrite; izinli klasörde eksik yok, olmayan klasörde okuma ve yazma eksik",
                VeriKilidi.izinEksigi(klasor) == null && VeriKilidi.izinEksigi(new File(klasor, "olmayan"))
                        .startsWith("veri klasöründe okuma ve yazma izni yok"));
        eskiKilitSinamalari(klasor, kilit);
    }

    /**
     * Eski kilidin devralınmasını, taze kilidin devralınamamasını ve kilidi alınan programın
     * kaydının reddedilmesini sınar.
     *
     * @param klasor veri klasörü
     * @param kilit  kilit dosyası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      kilit dosyası yazılamazsa
     */
    private static void eskiKilitSinamalari(File klasor, File kilit) throws AcilServisHatasi, IOException {
        long onSaatOnce = System.currentTimeMillis() - 10 * 3600000L;
        yabanciKilitYaz(kilit, onSaatOnce);
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        VeriKilitliHatasi hata = yuklemeHatasi(yonetim, false);
        denetle("Kilit: " + VeriKilidi.ESKIME_SAATI + " saatten eski kilit kendiliğinden alınmaz (eski=true)",
                hata != null && hata.isEski() && hata.getKilitSahibi().equals("baskasi"));
        yonetim.veriyiYukle(true);
        denetle("Kilit: eski kilit açıkça devralınır, uyarı verilir, kilit dosyası yeni sahibin olur",
                yonetim.isYazmayaAcik() && yonetim.getYuklemeUyarilari().get(0).contains("devralındı")
                        && !dosyaIcerigi(kilit)[1].startsWith("yabanci;"));
        yonetim.kapat();

        yabanciKilitYaz(kilit, System.currentTimeMillis());
        hata = yuklemeHatasi(yonetim, true);
        denetle("Kilit: taze kilit devral istense bile alınmaz", hata != null && !hata.isEski());
        kilit.delete();

        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", TestCalistirici.SIFRE);
        yabanciKilitYaz(kilit, onSaatOnce);
        String oncekiHastalar = dosyaIcerigi(new File(klasor, "hastalar.txt")).length + " satır";
        boolean reddedildi = false;
        try {
            yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        }
        catch (VeriKilitliHatasi ex) {
            reddedildi = true;
        }
        boolean bellekAyni = yonetim.getHastaListesi().isEmpty();
        yonetim.kapat();
        boolean dosyaAyni = oncekiHastalar.equals(dosyaIcerigi(new File(klasor, "hastalar.txt")).length + " satır");
        denetle("Kilit: kilidi başka program devraldıysa kayıt reddedilir, bellek ve dosya değişmez, kapat() "
                        + "başkasının kilidini silmez",
                reddedildi && bellekAyni && dosyaAyni && kilit.exists()
                        && dosyaIcerigi(kilit)[1].startsWith("yabanci;"));
        kilit.delete();
        gelecekKilitSinamalari(klasor, kilit);
    }

    /**
     * Zamanı gelecekte olan kilidin (saat farkı) şüpheli sayılıp açıkça devralınabildiğini,
     * küçük saat farkının taze sayıldığını ve kilidi alamayan nesnenin günlüğe yazmadığını sınar.
     *
     * @param klasor veri klasörü
     * @param kilit  kilit dosyası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      kilit dosyası yazılamazsa
     */
    private static void gelecekKilitSinamalari(File klasor, File kilit) throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yabanciKilitYaz(kilit, System.currentTimeMillis() + 2 * 60000L);
        VeriKilitliHatasi azIleride = yuklemeHatasi(yonetim, true);
        File gunluk = new File(klasor, "islem-gunlugu.txt");
        long gunlukBoyu = gunluk.length();
        try {
            // Yüklenemeyen nesnede personel yoktur: giriş reddedilir; eskiden bu ret günlüğe yazılırdı.
            yonetim.girisYap("elif", "yanlis-sifre-1");
        }
        catch (KayitBulunamadiHatasi ex) {
            // Beklenen.
        }
        denetle("Kilit: 2 dakika ilerideki kilit taze sayılır; kilidi alamayan nesne günlüğe satır eklemez",
                azIleride != null && !azIleride.isEski() && gunluk.length() == gunlukBoyu);
        yabanciKilitYaz(kilit, System.currentTimeMillis() + 365L * 24 * 3600000L);
        VeriKilitliHatasi cokIleride = yuklemeHatasi(yonetim, false);
        yonetim.veriyiYukle(true);
        denetle("Kilit: zamanı bir yıl ilerideki kilit şüpheli (eski) sayılır, açıkça devralınır",
                cokIleride != null && cokIleride.isEski() && yonetim.isYazmayaAcik());
        yonetim.kapat();
    }

    /**
     * @param yonetim       yüklenecek sistem
     * @param eskiyiDevral  veriyiYukle'ye verilecek değer
     * @return atılan VeriKilitliHatasi; yükleme başarılı olduysa null
     * @throws AcilServisHatasi başka bir istisna atılırsa
     */
    private static VeriKilitliHatasi yuklemeHatasi(AcilServisYonetimi yonetim, boolean eskiyiDevral)
            throws AcilServisHatasi {
        try {
            yonetim.veriyiYukle(eskiyiDevral);
            return null;
        }
        catch (VeriKilitliHatasi ex) {
            return ex;
        }
    }

    /**
     * Başka bir programın kilidini taklit eden kilit dosyası yazar.
     *
     * @param kilit kilit dosyası
     * @param zaman kilidin son yenilendiği an, ms
     * @throws IOException dosya yazılamazsa
     */
    private static void yabanciKilitYaz(File kilit, long zaman) throws IOException {
        String[] satirlar = {"# kimlik;kullanici;zaman", "yabanci;baskasi;" + zaman};
        TestCalistirici.dosyayaYaz(kilit, satirlar);
    }

    // ================================================================== 27: işlem günlüğü

    /*
     * İÇ SINIF: korumalı (protected) eklemeGuvenilirMi metodunu sınamanın görebilmesi için
     * IslemGunlugu'ndan türeyen küçük sınıf. static: dış sınıfın alanlarını kullanmaz.
     */
    private static class GunlukGozlemcisi extends IslemGunlugu {

        /** @param klasor günlüğün klasörü */
        GunlukGozlemcisi(File klasor) {
            super(klasor);
        }

        /** @return üst sınıfın ekleme kipi denemesinin sonucu */
        boolean eklemeKipiGuvenilir() {
            return eklemeGuvenilirMi();
        }
    }

    /**
     * 27. grup: işlem günlüğünün masaüstünde ekleme kipini kullandığını, ekleme kipine
     * güvenilmeyen ortam (tarayıcı) için yazılan yeniden yazma yolunun satırları sırasıyla ve
     * tek başlıkla tuttuğunu, iki yolun aynı dosyada birbirini bozmadığını sınar.
     *
     * @throws AcilServisHatasi günlük okunamazsa
     * @throws IOException      günlük dosyası okunamazsa
     */
    static void gunlukSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "gunluk");
        GunlukGozlemcisi hizli = new GunlukGozlemcisi(klasor);
        hizli.yaz("ilk satır");
        hizli.yaz("ikinci satır");
        denetle("Günlük: masaüstünde ekleme kipi denenir ve güvenilir bulunur, deneme dosyası kalmaz",
                hizli.eklemeKipiGuvenilir() && !new File(klasor, IslemGunlugu.DENEME_DOSYASI_ADI).exists());

        // Anonim iç sınıf: ekleme kipine güvenmeyen (tarayıcıdaki gibi) günlük.
        IslemGunlugu yavas = new IslemGunlugu(klasor) {
            /** Her zaman false döner: günlük, tarayıcıdaki gibi yeniden yazma yolunu kullansın. */
            @Override
            protected boolean eklemeGuvenilirMi() {
                return false;
            }
        };
        long baslangic = System.currentTimeMillis();
        for (int i = 1; i <= 300; i++) {
            yavas.yaz("yavaş yol satırı " + i);
        }
        long sure = System.currentTimeMillis() - baslangic;
        ArrayList<String> kayitlar = yavas.kayitlariOku();
        boolean sirali = kayitlar.size() == 302 && kayitlar.get(0).endsWith(";ilk satır")
                && kayitlar.get(1).endsWith(";ikinci satır");
        for (int i = 1; i <= 300 && sirali; i++) {
            sirali = kayitlar.get(i + 1).endsWith(";yavaş yol satırı " + i);
        }
        System.out.println("         yeniden yazma yolu: 300 satır " + sure + " ms");
        denetle("Günlük: yeniden yazma yolu 300 satırı sırasıyla ekler, hızlı yolun satırlarını korur",
                sirali);
        hizli.yaz("son satır");
        String[] dosya = dosyaIcerigi(hizli.getDosya());
        int baslik = 0;
        for (int i = 0; i < dosya.length; i++) {
            if (dosya[i].startsWith("#")) {
                baslik++;
            }
        }
        denetle("Günlük: dosyada tek başlık var, hızlı yol yavaş yolun sonuna ekler (303 satır + başlık)",
                baslik == 1 && dosya.length == 304 && dosya[303].endsWith(";son satır") && dosya[0].startsWith("#"));
        denetle("Günlük: yeniden yazma yolu makul hızda (300 satır < 15 sn)", sure < 15000);
    }

    // ================================================================== 28: durum geçişleri

    /** Tablodaki satırların sırası: başvurunun on durumu. */
    private static final int[] DURUMLAR = {Durum.TRIYAJ_BEKLIYOR, Durum.MUAYENE_BEKLIYOR, Durum.MUAYENEDE,
            Durum.GOZLEMDE, Durum.TABURCU, Durum.SEVK, Durum.YATIS, Durum.AYRILDI, Durum.TEDAVI_RET, Durum.HATALI_KAYIT};

    /** Tablodaki sütunların sırası: Basvuru'nun sekiz geçiş metodu. */
    private static final String[] GECISLER = {"triyajUygula", "muayeneyeAl", "gozlemeAl", "gozlemdenCikar", "kapat",
            "muayeneOlmadanAyrildi", "tedaviyiReddetti", "hataliKayitOlarakKapat"};

    /**
     * Durum geçiş tablosu: her durumda her geçişin beklenen sonucu. "izin" geçişin yapılması,
     * "hata" GecersizVeriHatasi atılıp durumun değişmemesi demektir.
     * Sütunlar: triyaj, muayene, gözlem, gözlemden çıkar, kapat, ayrıldı, tedavi reddi, hatalı kayıt.
     */
    private static final String[][] BEKLENEN = {
            /* Triyaj bekl. */ {"izin", "hata", "hata", "hata", "hata", "izin", "hata", "izin"},
            /* Muayene bekl.*/ {"izin", "izin", "hata", "hata", "hata", "izin", "hata", "izin"},
            /* Muayenede    */ {"hata", "hata", "izin", "hata", "izin", "hata", "izin", "izin"},
            /* Gözlemde     */ {"hata", "hata", "hata", "izin", "izin", "hata", "izin", "izin"},
            /* Taburcu      */ {"hata", "hata", "hata", "hata", "hata", "hata", "hata", "hata"},
            /* Sevk         */ {"hata", "hata", "hata", "hata", "hata", "hata", "hata", "hata"},
            /* Yatış        */ {"hata", "hata", "hata", "hata", "hata", "hata", "hata", "hata"},
            /* Ayrıldı      */ {"hata", "hata", "hata", "hata", "hata", "hata", "hata", "hata"},
            /* Tedavi reddi */ {"hata", "hata", "hata", "hata", "hata", "hata", "hata", "hata"},
            /* Hatalı kayıt */ {"hata", "hata", "hata", "hata", "hata", "hata", "hata", "hata"}
    };

    /**
     * 28. grup: tablonun her hücresini ayrı ayrı sınar: o durumdaki yeni bir başvuruya o geçiş
     * uygulanır; sonuç beklenene uymalı, reddedilen geçiş durumu değiştirmemelidir.
     *
     * @throws GecersizVeriHatasi sınama başvurusu oluşturulamazsa (sınama kalır)
     */
    static void durumMatrisiSinamalari() throws GecersizVeriHatasi {
        Doktor doktor = new Doktor(TestCalistirici.TC_2, "Elif", "Aydın", "D-801", "drmatris", "1234", "Acil Tıp");
        Hasta hasta = new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz");
        for (int d = 0; d < DURUMLAR.length; d++) {
            for (int g = 0; g < GECISLER.length; g++) {
                Basvuru basvuru = durumdaBasvuru(hasta, doktor, DURUMLAR[d]);
                String sonuc = "izin";
                try {
                    gecisUygula(basvuru, g, doktor);
                }
                catch (GecersizVeriHatasi ex) {
                    sonuc = "hata";
                }
                boolean durumKorundu = sonuc.equals("izin") || basvuru.getDurum() == DURUMLAR[d];
                denetle("Geçiş: " + Durum.adiniVer(DURUMLAR[d]) + " + " + GECISLER[g] + " -> " + BEKLENEN[d][g],
                        sonuc.equals(BEKLENEN[d][g]) && durumKorundu);
            }
        }
    }

    /**
     * Verilen durumda, alanları o duruma uygun bir başvuru kurar (dosyadan okunmuş gibi).
     *
     * @param hasta  başvuran hasta
     * @param doktor muayene edilmiş durumlarda atanan doktor
     * @param durum  istenen durum
     * @return o durumdaki başvuru
     * @throws GecersizVeriHatasi başvuru oluşturulamazsa
     */
    private static Basvuru durumdaBasvuru(Hasta hasta, Doktor doktor, int durum) throws GecersizVeriHatasi {
        Basvuru basvuru = new Basvuru(800000 + durum, hasta, new Date(), "Sınama şikâyeti", Basvuru.AYAKTAN);
        int triyaj = Triyaj.SARI_2;
        if (durum == Durum.TRIYAJ_BEKLIYOR) {
            triyaj = Triyaj.YAPILMADI;
        }
        Doktor atanan = null;
        if (durum >= Durum.MUAYENEDE) {
            atanan = doktor;
        }
        int yatak = 0;
        if (durum == Durum.GOZLEMDE) {
            yatak = 3;
        }
        Date cikis = null;
        String tani = "";
        if (Durum.kapaliMi(durum)) {
            cikis = new Date();
            tani = "Sınama tanısı";
        }
        basvuru.kayitliDurumuYukle(triyaj, durum, null, atanan, yatak, tani, cikis);
        return basvuru;
    }

    /**
     * Tablodaki sütun numarasına göre geçişi geçerli değerlerle uygular.
     *
     * @param basvuru başvuru
     * @param gecis   GECISLER dizisindeki sıra
     * @param doktor  muayeneye alacak doktor
     * @throws GecersizVeriHatasi geçiş o durumda yapılamıyorsa
     */
    private static void gecisUygula(Basvuru basvuru, int gecis, Doktor doktor) throws GecersizVeriHatasi {
        switch (gecis) {
            case 0:
                basvuru.triyajUygula(Triyaj.SARI_2, null);
                break;
            case 1:
                basvuru.muayeneyeAl(doktor);
                break;
            case 2:
                basvuru.gozlemeAl(4);
                break;
            case 3:
                basvuru.gozlemdenCikar();
                break;
            case 4:
                basvuru.kapat(Durum.TABURCU, "Sınama tanısı");
                break;
            case 5:
                basvuru.muayeneOlmadanAyrildi("Sınama notu");
                break;
            case 6:
                basvuru.tedaviyiReddetti("Sınama açıklaması");
                break;
            default:
                basvuru.hataliKayitOlarakKapat("Sınama nedeni");
        }
    }

    // ================================================================== 29: büyük veri

    /** Büyük veri sınamasındaki hasta (ve başvuru) sayısı. */
    private static final int BUYUK_VERI_ADEDI = 3000;

    /**
     * 29. grup: sabit tohumla birkaç bin hasta ve başvuru üretir, dosyalara yazar; yükleme,
     * kaydetme, listeleme ve arama sürelerini ölçüp yazar. Sınırlar bilerek geniştir: sınama
     * yavaş bir bilgisayarda da geçmeli, yalnızca belirgin bir yavaşlamayı yakalamalıdır.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    static void buyukVeriSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi hazirlik = TestCalistirici.yeniSistem("buyuk-veri");
        File klasor = hazirlik.getVeriKlasoru();
        hazirlik.kapat();
        long t0 = System.currentTimeMillis();
        ArrayList<Hasta> hastalar = new ArrayList<Hasta>();
        ArrayList<Basvuru> basvurular = new ArrayList<Basvuru>();
        buyukVeriUret(hastalar, basvurular);
        new HastaDeposu(klasor).kaydet(hastalar);
        new BasvuruDeposu(klasor).kaydet(basvurular);
        long uretim = System.currentTimeMillis() - t0;

        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        t0 = System.currentTimeMillis();
        yonetim.veriyiYukle();
        long yukleme = System.currentTimeMillis() - t0;
        yonetim.girisYap("elif", TestCalistirici.SIFRE);
        t0 = System.currentTimeMillis();
        yonetim.veriyiKaydet();
        long kayit = System.currentTimeMillis() - t0;
        t0 = System.currentTimeMillis();
        int acik = yonetim.listele().size();
        long listeleme = System.currentTimeMillis() - t0;
        t0 = System.currentTimeMillis();
        int bulunan = 0;
        for (int i = 0; i < 100; i++) {
            if (yonetim.hastaAra(hastalar.get(i * 29).getTcNo()) != null) {
                bulunan++;
            }
        }
        int adla = yonetim.hastaAra("ay", "").size();
        long arama = System.currentTimeMillis() - t0;
        System.out.println("         büyük veri (" + BUYUK_VERI_ADEDI + " hasta, " + BUYUK_VERI_ADEDI
                + " başvuru): üretim " + uretim + " ms, yükleme " + yukleme + " ms, kayıt " + kayit
                + " ms, listeleme " + listeleme + " ms, 101 arama " + arama + " ms");
        denetle("Büyük veri: bütün kayıtlar bozuk satırsız yüklenir, açık başvurular listelenir, aramalar bulur",
                yonetim.getAtlananSatirSayisi() == 0 && yonetim.getHastaListesi().size() == BUYUK_VERI_ADEDI
                        && acik == BUYUK_VERI_ADEDI * 2 / 3 && bulunan == 100 && adla > 0);
        denetle("Büyük veri: yükleme < 15 sn, kayıt < 15 sn, listeleme < 3 sn, 101 arama < 5 sn",
                yukleme < 15000 && kayit < 15000 && listeleme < 3000 && arama < 5000);
        yonetim.kapat();
    }

    /**
     * Sabit tohumla BUYUK_VERI_ADEDI hasta ve her birine bir başvuru üretir: üçte biri triyaj
     * bekler, üçte biri muayene bekler, üçte biri taburcu edilmiştir.
     *
     * @param hastalar   doldurulacak hasta listesi
     * @param basvurular doldurulacak başvuru listesi
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    private static void buyukVeriUret(ArrayList<Hasta> hastalar, ArrayList<Basvuru> basvurular)
            throws GecersizVeriHatasi {
        OrnekVeriUretici uretici = new OrnekVeriUretici(4242);
        // Varsayılan yönetici doktorla aynı sicil numarası: başvuru dosyası doktoru sicille bağlar.
        Doktor doktor = new Doktor("41000000140", "Elif", "Aydın", "D-001", "elif", "1234", "Acil Tıp");
        while (hastalar.size() < BUYUK_VERI_ADEDI) {
            Basvuru basvuru = uretici.basvuruUret();
            // Aynı T.C. numarası ikinci kez üretildiyse atlanır (Kisi.equals T.C. numarasına bakar).
            if (!hastalar.contains(basvuru.getHasta())) {
                int sira = hastalar.size() % 3;
                if (sira >= 1) {
                    basvuru.triyajUygula(Triyaj.SARI_2, null);
                }
                if (sira == 2) {
                    basvuru.muayeneyeAl(doktor);
                    basvuru.kapat(Durum.TABURCU, "Sınama tanısı");
                }
                hastalar.add(basvuru.getHasta());
                basvurular.add(basvuru);
            }
        }
    }
}
