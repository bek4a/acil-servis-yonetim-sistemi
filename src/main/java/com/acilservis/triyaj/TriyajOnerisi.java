package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;

import java.util.ArrayList;
import java.util.Collections;

/*
 * DOSYA  : TriyajOnerisi.java
 * GÖREVİ : Bir ölçümün değerlendirilmesinin SONUCUNU tutar: önerilen düzey (eşleşen kuralların
 *          en acili) ve eşleşen kuralların listesi (en acilden başlayarak). Hiç kural
 *          eşleşmediyse "öneri yok" der; sistem kendiliğinden düzey seçmez.
 * KAVRAM : Değişmez (immutable) sınıf -> final sınıf, private final alanlar, setter yok;
 *          liste içeri alınırken de dışarı verilirken de KOPYALANIR, yoksa dışarıdaki kod
 *          listeyi değiştirerek nesneyi değiştirebilirdi             Slide01 s.57-59
 * KAVRAM : Comparable ile sıralama -> Collections.sort, slayttaki Arrays.sort'un ArrayList
 *          için olanıdır; TriyajKurali.compareTo'ya göre dizer       Slide04 s.27
 * KAVRAM : ArrayList                                               Slide01 s.81-88
 * İLİŞKİ : TriyajDegerlendirici üretir; AcilServisYonetimi.triyajOnerisiVer dışarı verir;
 *          triyaj ekranı önerilen düzeyi ve gerekçe satırlarını gösterir. Gerekçe zorunluluğu
 *          (gerekceGerekirMi) yalnızca eşiği tebliğde yazan kuralların önerisine bakar.
 * NEDEN  : Sıralama yapıcıda yapılır: nesnenin "en acil önce" kuralı, onu kim oluşturursa
 *          oluştursun sağlanır. Collections.sort eşit düzeyleri yer değiştirmez; aynı düzeydeki
 *          kurallar değerlendiriciye eklendikleri sırada kalır.
 */
public final class TriyajOnerisi {

    /** Ölçüm var ama hiçbir kural eşleşmedi. */
    public static final String ONERI_YOK =
            "Öneri yok: ölçümler Ek-4'teki sayısal ölçütlere ve proje varsayımlarına uymuyor";
    /**
     * Ölçüm girilmedi. Tebliğ madde 8/4 bekleme alanındaki gözlem triyajının vital bulgu almadan
     * yapılabileceğini söyler; ilk triyajda ölçümsüz kayda izin vermek proje yorumudur.
     */
    public static final String OLCUM_YOK = "Öneri yok: ölçüm girilmedi (gözlemle triyaj)";

    /** Önerilen düzey; öneri yoksa Triyaj.YAPILMADI. */
    private final int onerilenDuzey;
    /** Yalnızca eşiği tebliğde yazan (proje varsayımı olmayan) kuralların en acili; yoksa YAPILMADI. */
    private final int ek4OnerilenDuzey;
    /** Ölçüm verildiyse true. */
    private final boolean olcumVar;
    /** Eşleşen kurallar, en acil önce. Referans final; içerik yalnızca yapıcıda doldurulur. */
    private final ArrayList<TriyajKurali> eslesenKurallar;

    /**
     * AKIŞ:
     *   1) gelen liste kopyalanır (dışarıdaki liste sonradan değişse de bu nesne değişmez),
     *   2) kopya en acilden başlayarak sıralanır,
     *   3) önerilen düzey ilk kuralın düzeyidir; liste boşsa öneri yoktur,
     *   4) Ek-4 önerisi, proje varsayımı OLMAYAN ilk kuralın düzeyidir (liste sıralı olduğu
     *      için ilk bulunan en acilidir).
     *
     * @param eslesenler ölçüte uyan kurallar (sırası önemli değil); boş olabilir
     * @param olcumVar   ölçüm verildiyse true
     */
    public TriyajOnerisi(ArrayList<TriyajKurali> eslesenler, boolean olcumVar) {
        ArrayList<TriyajKurali> kopya = new ArrayList<TriyajKurali>();
        for (int i = 0; i < eslesenler.size(); i++) {
            kopya.add(eslesenler.get(i));
        }
        Collections.sort(kopya);
        this.eslesenKurallar = kopya;
        this.olcumVar = olcumVar;
        if (kopya.isEmpty()) {
            this.onerilenDuzey = Triyaj.YAPILMADI;
        }
        else {
            this.onerilenDuzey = kopya.get(0).getDuzey();
        }
        int ek4 = Triyaj.YAPILMADI;
        for (int i = 0; i < kopya.size() && ek4 == Triyaj.YAPILMADI; i++) {
            if (!kopya.get(i).isProjeVarsayimi()) {
                ek4 = kopya.get(i).getDuzey();
            }
        }
        this.ek4OnerilenDuzey = ek4;
    }

    /** @return önerilen düzey; öneri yoksa Triyaj.YAPILMADI */
    public int getOnerilenDuzey() {
        return onerilenDuzey;
    }

    /**
     * @return eşiği tebliğde yazan kurallardan gelen en acil düzey; bu kurallardan hiçbiri
     *         eşleşmediyse (yalnızca proje varsayımları eşleştiyse ya da hiçbiri) Triyaj.YAPILMADI
     */
    public int getEk4OnerilenDuzey() {
        return ek4OnerilenDuzey;
    }

    /** @return en az bir kural eşleştiyse true */
    public boolean oneriVarMi() {
        return onerilenDuzey != Triyaj.YAPILMADI;
    }

    /** @return ölçüm verildiyse true */
    public boolean isOlcumVar() {
        return olcumVar;
    }

    /** @return eşleşen kuralların kopyası, en acil önce (kopya: değiştirmek bu nesneyi etkilemez) */
    public ArrayList<TriyajKurali> getEslesenKurallar() {
        ArrayList<TriyajKurali> kopya = new ArrayList<TriyajKurali>();
        for (int i = 0; i < eslesenKurallar.size(); i++) {
            kopya.add(eslesenKurallar.get(i));
        }
        return kopya;
    }

    /**
     * @return her eşleşen kural için bir satır, en acil önce, ör.
     *         "Kırmızı (kategori 1): Solunum sayısı < 10/dakika [Tebliğ Ek-4, Kırmızı kategori 1]"
     */
    public ArrayList<String> gerekceler() {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < eslesenKurallar.size(); i++) {
            satirlar.add(eslesenKurallar.get(i).toString());
        }
        return satirlar;
    }

    /**
     * Seçilen düzey, eşiği TEBLİĞDE yazan kuralların önerisinden daha az acilse personelin kısa
     * bir gerekçe yazması gerekir. Yalnızca proje varsayımı kurallarından gelen öneri (ör.
     * nabız 101 -> Sarı 2) gerekçe istemez: tebliğde olmayan bir eşiğe karşı yazılı savunma
     * istenmez; öneri yine ekranda gösterilir ve TriyajKaydi'na "öneriden az acil" diye yazılır.
     * Düzey kodu büyüdükçe aciliyet azalır (1 = Kırmızı kategori 1, 5 = Yeşil).
     *
     * @param secilenDuzey personelin seçtiği düzey
     * @return Ek-4 önerisi varsa ve seçilen düzey ondan daha az acilse true
     */
    public boolean gerekceGerekirMi(int secilenDuzey) {
        return ek4OnerilenDuzey != Triyaj.YAPILMADI && Triyaj.gecerliMi(secilenDuzey)
                && secilenDuzey > ek4OnerilenDuzey;
    }

    /** @return ör. "Öneri: Kırmızı (kategori 2)"; öneri yoksa nedenini söyleyen cümle */
    public String ozet() {
        if (oneriVarMi()) {
            return "Öneri: " + Triyaj.adiniVer(onerilenDuzey);
        }
        if (!olcumVar) {
            return OLCUM_YOK;
        }
        return ONERI_YOK;
    }

    /** @return ozet() ile aynı */
    @Override
    public String toString() {
        return ozet();
    }
}
