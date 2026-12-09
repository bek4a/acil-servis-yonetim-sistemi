package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.model.Ayarlar;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Yatak;

import java.util.ArrayList;

/*
 * DOSYA  : IslemOncesi.java
 * GÖREVİ : Veriyi değiştiren bir işlem başlamadan önce, o işlemin değiştirebileceği her şeyin
 *          o anki halini saklar. İşlemin kaydı başarısız olursa geriSar() belleği bu hale
 *          döndürür; böylece başarısız bir işlemden sonra bellek de disk de işlemden öncekidir.
 * KAVRAM : Cloneable -> başvurunun ve ayarların değişiklikten önceki kopyası  Slide04 s.29-33
 * KAVRAM : Referans alanlar -> nesne, listelerin KENDİSİNE referans tutar; geri sarma aynı
 *          liste nesnelerinin içini düzeltir                             Slide01 s.28-31
 * KAVRAM : Nesne dizisi -> yatakların içeriği Basvuru[] olarak saklanır   Slide01 s.70-73
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan sınıf     Slide04 s.39-40
 * İLİŞKİ : AcilServisYonetimi (islemOncesiniAl ile oluşturur, kayıt başarısız olursa geriSar
 *          çağırır); GeriAlmaGecmisi (kopyası saklanır); Basvuru.geriYukle, Personel ve Hasta
 *          (şifre ve alerji geri yüklenir), Basvuru ve KimligiBilinmeyenHasta sayaçları.
 * NEDEN  : Listelerin kendisi değil BOYLARI saklanır: işlemler listeye yalnızca sona ekleme
 *          yapar, fazlası silinince liste eski haline döner. Listeden çıkarma yapan tek işlem
 *          (kimlik bağlama) hasta listesinin tam kopyasını ayrıca saklatır. Yataklar için
 *          yalnızca hangi başvurunun hangi yatakta olduğu saklanır (12 referans).
 * SINIR  : Yapıcı listelerin boylarını, başvuruyu, yatakları, geri alma listesini, ayarları ve
 *          sayaçları kendiliğinden saklar. Hasta listesinden ÇIKARMA yapan, bir personelin
 *          şifresini ya da bir hastanın alerji bilgisini değiştiren yeni bir işlem yazan,
 *          değişiklikten ÖNCE ilgili hastaListesiniSakla / sifreyiSakla / alerjiyiSakla
 *          metodunu çağırmalıdır; derleyici bunu unutmayı yakalamaz.
 * NEDEN  : İki "olmaz" durumda (yatak dolu, geçersiz değer) istisna yutulmaz, kontrolsüz
 *          IllegalStateException atılır: geri sarma sessizce yarım kalırsa "bellek işlemden
 *          öncekiyle aynı" sözü bozulurdu; program hatası görünür olmalıdır.
 * NEDEN  : Eskiden AcilServisYonetimi'nin iç sınıfıydı; geri sarma kodu da oradaydı. Ayrı bir
 *          sınıf olunca "işlem öncesi hal" ile "geri sarma" aynı dosyada, yan yanadır.
 */
class IslemOncesi {

    // ---- işlemin dokunduğu canlı nesneler (geri sarma bunların İÇİNİ düzeltir)
    private ArrayList<Hasta> hastaListesi;
    private ArrayList<Basvuru> basvuruListesi;
    private ArrayList<Personel> personelListesi;
    private Yatak[] yataklar;
    private GeriAlmaGecmisi gecmis;
    private Ayarlar ayarlar;

    // ---- saklanan hal
    private Basvuru basvuru;
    private Basvuru oncekiHali;
    private Basvuru[] yatakIcerikleri;
    private int hastaSayisi;
    private int basvuruSayisi;
    private int personelSayisi;
    private GeriAlmaGecmisi gecmisKopyasi;
    private Ayarlar ayarlarKopyasi;
    private int sonrakiProtokolNo;
    private int sonrakiGeciciNo;
    /** Hasta listesinin tam kopyası; yalnızca listeden çıkarma yapan işlem (kimlik bağlama) saklar. */
    private ArrayList<Hasta> hastaListesiKopyasi;
    /** Şifresi değişecek personel; şifre değişmeyecekse null. */
    private Personel sifresiDegisen;
    private String eskiTuz;
    private String eskiOzet;
    /** Alerji bilgisi değişecek hasta; değişmeyecekse null. */
    private Hasta alerjisiDegisen;
    private int eskiAlerjiDurumu;
    private String eskiAlerjiNotu;

    /**
     * İşlemden önceki hali saklar.
     *
     * @param basvuru        işlemin değiştireceği başvuru; başvuru değişmeyecekse null
     * @param hastaListesi   yönetim nesnesinin hasta listesi
     * @param basvuruListesi yönetim nesnesinin başvuru listesi
     * @param personelListesi yönetim nesnesinin personel listesi
     * @param yataklar       yönetim nesnesinin yatak dizisi
     * @param gecmis         geri alma geçmişi
     * @param ayarlar        yerel ayarlar
     */
    IslemOncesi(Basvuru basvuru, ArrayList<Hasta> hastaListesi, ArrayList<Basvuru> basvuruListesi,
                ArrayList<Personel> personelListesi, Yatak[] yataklar, GeriAlmaGecmisi gecmis, Ayarlar ayarlar) {
        this.hastaListesi = hastaListesi;
        this.basvuruListesi = basvuruListesi;
        this.personelListesi = personelListesi;
        this.yataklar = yataklar;
        this.gecmis = gecmis;
        this.ayarlar = ayarlar;
        this.basvuru = basvuru;
        if (basvuru != null) {
            this.oncekiHali = basvuru.clone();
        }
        this.yatakIcerikleri = new Basvuru[yataklar.length];
        for (int i = 0; i < yataklar.length; i++) {
            yatakIcerikleri[i] = yataklar[i].getBasvuru();
        }
        this.hastaSayisi = hastaListesi.size();
        this.basvuruSayisi = basvuruListesi.size();
        this.personelSayisi = personelListesi.size();
        this.gecmisKopyasi = gecmis.kopya();
        // Ayarların kopyası ve iki sayaç her işlemde saklanır (hepsi ucuzdur).
        this.ayarlarKopyasi = ayarlar.clone();
        this.sonrakiProtokolNo = Basvuru.getSonrakiProtokolNo();
        this.sonrakiGeciciNo = KimligiBilinmeyenHasta.getSonrakiNo();
    }

    /**
     * Alerji bilgisi değişecek hastanın şu anki alerji durumunu ve notunu saklar.
     *
     * @param hasta alerji bilgisi değişecek hasta
     */
    void alerjiyiSakla(Hasta hasta) {
        this.alerjisiDegisen = hasta;
        this.eskiAlerjiDurumu = hasta.getAlerjiDurumu();
        this.eskiAlerjiNotu = hasta.getAlerjiNotu();
    }

    /** Hasta listesinin tam kopyasını saklar (liste değil, içindeki referanslar kopyalanır). */
    void hastaListesiniSakla() {
        hastaListesiKopyasi = new ArrayList<Hasta>();
        for (int i = 0; i < hastaListesi.size(); i++) {
            hastaListesiKopyasi.add(hastaListesi.get(i));
        }
    }

    /**
     * Şifresi değişecek personelin şu anki tuzunu ve özetini saklar.
     *
     * @param personel şifresi değişecek personel
     */
    void sifreyiSakla(Personel personel) {
        this.sifresiDegisen = personel;
        this.eskiTuz = personel.getSifreTuzu();
        this.eskiOzet = personel.getSifreOzeti();
    }

    /** @return başvurunun işlemden önceki kopyası; başvuru yoksa null (geri alma listesine eklenir) */
    Basvuru getOncekiHali() {
        return oncekiHali;
    }

    /** @return işlemden önceki geçici numara sayacı */
    int getSonrakiGeciciNo() {
        return sonrakiGeciciNo;
    }

    /**
     * Kaydı yapılamayan işlemin bellekteki bütün izlerini siler: TEK geri sarma yeri budur.
     * AKIŞ:
     *   1) listelere işlem sırasında eklenenler çıkarılır (eklemeler hep listenin sonuna yapılır);
     *      hasta listesinin tam kopyası saklandıysa (kimlik bağlama) liste o kopyaya döner,
     *   2) başvuru, işlemden önce alınan kopyadan geri yüklenir (hastası ve geçici numarası dahil),
     *   3) yatakların içeriği işlem öncesindeki haline getirilir,
     *   4) geri alma listesi işlem öncesindeki haline döner (eklenen kayıt silinir, geriAl'ın
     *      sildiği kayıt geri gelir),
     *   5) şifresi değişen personelin eski tuzu ve özeti, alerjisi değişen hastanın eski
     *      alerji bilgisi geri yüklenir,
     *   6) yerel ayarlar, protokol sayacı ve geçici numara sayacı işlem öncesine döner.
     */
    void geriSar() {
        listeleriGeriSar();
        if (basvuru != null) {
            basvuru.geriYukle(oncekiHali);
            basvuru.kimligiGeriYukle(oncekiHali);
        }
        for (int i = 0; i < yataklar.length; i++) {
            yataklar[i].bosalt();
            if (yatakIcerikleri[i] != null) {
                try {
                    yataklar[i].ata(yatakIcerikleri[i]);
                }
                catch (YatakDoluHatasi ex) {
                    // Yatak bir satır önce boşaltıldı; buraya gelinirse bir program hatası vardır.
                    // Yutulmaz: geri sarma yarım kalırsa bu görünür olmalı (kontrolsüz istisna,
                    // Slide03 s.11-13).
                    throw new IllegalStateException("Geri sarma tamamlanamadı: yatak " + (i + 1), ex);
                }
            }
        }
        gecmis.kopyadanYukle(gecmisKopyasi);
        kisiBilgileriniGeriSar();
        ayarlar.degerleriKopyala(ayarlarKopyasi);
        Basvuru.sayaciGeriAl(sonrakiProtokolNo);
        KimligiBilinmeyenHasta.sayaciGeriAl(sonrakiGeciciNo);
    }

    /** geriSar'ın 1. adımı: hasta, başvuru ve personel listelerini işlem öncesine döndürür. */
    private void listeleriGeriSar() {
        if (hastaListesiKopyasi != null) {
            hastaListesi.clear();
            for (int i = 0; i < hastaListesiKopyasi.size(); i++) {
                hastaListesi.add(hastaListesiKopyasi.get(i));
            }
        }
        while (hastaListesi.size() > hastaSayisi) {
            hastaListesi.remove(hastaListesi.size() - 1);
        }
        while (basvuruListesi.size() > basvuruSayisi) {
            basvuruListesi.remove(basvuruListesi.size() - 1);
        }
        while (personelListesi.size() > personelSayisi) {
            personelListesi.remove(personelListesi.size() - 1);
        }
    }

    /** geriSar'ın 5. adımı: personelin şifresini ve hastanın alerji bilgisini geri yükler. */
    private void kisiBilgileriniGeriSar() {
        try {
            if (sifresiDegisen != null) {
                sifresiDegisen.kayitliSifreyiYukle(eskiTuz, eskiOzet);
            }
            if (alerjisiDegisen != null) {
                alerjisiDegisen.setAlerji(eskiAlerjiDurumu, eskiAlerjiNotu);
            }
        }
        catch (GecersizVeriHatasi ex) {
            // Değerler aynı nesnelerden okundu, kurala uyarlar; buraya gelinirse bir program hatası
            // vardır. Yutulmaz: geri sarma yarım kalırsa görünür olmalı (Slide03 s.11-13).
            throw new IllegalStateException("Geri sarma tamamlanamadı: şifre ya da alerji", ex);
        }
    }
}
