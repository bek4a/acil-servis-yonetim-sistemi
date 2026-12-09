package com.acilservis.triyaj;

import com.acilservis.model.VitalBulgu;

import java.util.ArrayList;

/*
 * DOSYA  : TriyajDegerlendirici.java
 * GÖREVİ : Triyaj kurallarını bir listede tutar; bir ölçümü bütün kurallardan geçirip
 *          sonucu değişmez bir TriyajOnerisi olarak verir.
 * KAVRAM : Çok biçimlilik ve dinamik bağlama -> liste TriyajKurali türündendir; içindeki
 *          her nesne farklı bir alt sınıftandır ve uyarMi() çağrısı her birinde kendi
 *          sınıfının gövdesini çalıştırır                           Slide02 s.29-33
 * KAVRAM : Soyut türden dizide/listede gezinip ortak metodu çağırma  JavaInterface s.9
 * KAVRAM : ArrayList                                               Slide01 s.81-88
 * KAVRAM : static metot -> ek4Degerlendiricisi() nesne oluşturmadan çağrılır  Slide01 s.41-43
 * İLİŞKİ : TriyajKurali ve alt sınıfları, TriyajOnerisi; AcilServisYonetimi bir tane
 *          ek4Degerlendiricisi() tutar ve triyajOner/triyajOnerisiVer ile kullanır.
 * NEDEN  : Eski triyajOner tek bir if zinciriydi; eşikler tebliğle çelişiyordu ve hiçbir
 *          gerekçe vermiyordu. Şimdi her ölçüt kendi sınıfındadır ve kaynağını taşır. Yeni bir
 *          kural eklemek için bir sınıf yazılır ve ek4Degerlendiricisi() içine bir kuralEkle
 *          satırı eklenir; başka hiçbir yer değişmez.
 * NEDEN  : Ek-4 Sarı kategori 2 tanımında sayıyla verilmiş bir ölçüt daha vardır: "subjektif
 *          ağrı skoru maksimum skorun % 80'i olan hastalar". Sistem ağrı skorunu ölçmez
 *          (VitalBulgu'da böyle bir alan yoktur, ekran da sormaz); bu yüzden bu ölçüt kural
 *          olarak yazılmadı, personel değerlendirir. Ağrı skoru bir gün ölçülürse VitalBulgu'ya
 *          alan, buraya da bir AgriSkoruKurali ve bir kuralEkle satırı eklenir.
 */
public class TriyajDegerlendirici {

    private ArrayList<TriyajKurali> kurallar = new ArrayList<TriyajKurali>();

    /** Kuralı olmayan değerlendirici; kurallar kuralEkle ile eklenir. */
    public TriyajDegerlendirici() {
    }

    /**
     * Projenin kullandığı değerlendiriciyi kurar: önce Ek-4'te sayıyla yazılmış dört ölçüt,
     * sonra Ek-4 Sarı kategori 2'deki "anormal" değerler için eşiği proje varsayımı olan beş kural.
     *
     * @return dokuz kurallı değerlendirici
     */
    public static TriyajDegerlendirici ek4Degerlendiricisi() {
        TriyajDegerlendirici degerlendirici = new TriyajDegerlendirici();
        // Tebliğ Ek-4'te eşiği yazılı ölçütler
        degerlendirici.kuralEkle(new SolunumSayisiKurali());
        degerlendirici.kuralEkle(new KalpHiziKurali());
        degerlendirici.kuralEkle(new PulseoksimetriKurali());
        degerlendirici.kuralEkle(new KanBasinciKurali());
        // Tebliğ Ek-4 Sarı kategori 2: "anormal" değerler; eşikler proje varsayımı
        degerlendirici.kuralEkle(new AnormalSolunumKurali());
        degerlendirici.kuralEkle(new AnormalNabizKurali());
        degerlendirici.kuralEkle(new AnormalKanBasinciKurali());
        degerlendirici.kuralEkle(new AnormalSaturasyonKurali());
        degerlendirici.kuralEkle(new AnormalSicaklikKurali());
        return degerlendirici;
    }

    /**
     * @param kural eklenecek kural
     * @throws IllegalArgumentException kural null ise (program hatası)
     */
    public void kuralEkle(TriyajKurali kural) {
        if (kural == null) {
            throw new IllegalArgumentException("Kural boş olamaz");
        }
        kurallar.add(kural);
    }

    /** @return kuralların kopyası (ekranda kural tablosu göstermek için) */
    public ArrayList<TriyajKurali> getKurallar() {
        ArrayList<TriyajKurali> kopya = new ArrayList<TriyajKurali>();
        for (int i = 0; i < kurallar.size(); i++) {
            kopya.add(kurallar.get(i));
        }
        return kopya;
    }

    /**
     * Ölçümü bütün kurallardan geçirir.
     * AKIŞ:
     *   1) ölçüm yoksa (gözlemle triyaj) kural çağrılmaz, "ölçüm yok" önerisi döner,
     *   2) her kural için uyarMi çağrılır; uyanlar listeye eklenir,
     *   3) liste TriyajOnerisi'ne verilir; o sıralar ve en acil düzeyi seçer.
     *
     * @param vital ölçülen değerler; ölçüm yoksa null
     * @return değerlendirmenin sonucu (hiçbir kural uymadıysa "öneri yok")
     */
    public TriyajOnerisi degerlendir(VitalBulgu vital) {
        ArrayList<TriyajKurali> eslesenler = new ArrayList<TriyajKurali>();
        if (vital == null) {
            return new TriyajOnerisi(eslesenler, false);
        }
        for (int i = 0; i < kurallar.size(); i++) {
            // Dinamik bağlama: çalışan uyarMi, nesnenin gerçek sınıfınınkidir.
            if (kurallar.get(i).uyarMi(vital)) {
                eslesenler.add(kurallar.get(i));
            }
        }
        return new TriyajOnerisi(eslesenler, true);
    }
}
