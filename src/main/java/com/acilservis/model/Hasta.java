package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;

/*
 * DOSYA  : Hasta.java
 * GÖREVİ : Acil servise başvuran kişiyi temsil eder. Kimlik bilgisi Kisi'den gelir;
 *          bu sınıf kan grubu ile alerji DURUMUNU ve alerji notunu ekler.
 * KAVRAM : Kalıtım (extends) -> Hasta bir Kisi'dir                      Slide02 s.3, NYP_Hafta3.1 s.9-11
 * KAVRAM : super(...) ile üst sınıf yapıcısını çağırma                  Slide02 s.4-17
 * KAVRAM : Soyut metodu override etme (rolAdi)                          Slide04 s.4-10
 * KAVRAM : super.toString() ile üst sınıf metodunu çağırma              Slide02 s.20
 * KAVRAM : Dinamik bağlama -> dosyaSatirinaCevir içinde çağrılan turKodu(), kimlikAnahtari()
 *          ve ekAlanlar(), nesne KimligiBilinmeyenHasta ise onun gövdeleridir  Slide02 s.30-33
 * KAVRAM : Sabitler (static final) -> alerji durumları                  Slide01 s.41-43
 * KAVRAM : Diziden ArrayList -> new ArrayList<String>(Arrays.asList(KAN_GRUPLARI)); kan grubu
 *          denetimi listenin contains metoduyla yapılır                 Slide01 s.85, Slide02 s.45
 * İLİŞKİ : Kisi (üst sınıf); KimligiBilinmeyenHasta (alt sınıf); her Basvuru bir Hasta tutar.
 * NEDEN  : Boş alerji notu iki ayrı şey demek olabilir: "sorduk, alerjisi yok" ya da "hiç
 *          sormadık". İlaç verirken bu fark hayati olduğu için alerji DURUMU ayrı tutulur
 *          (sorulmadı, bilinen alerji yok, alerjisi var, öğrenilemedi); "alerjisi var" diyen
 *          kayıtta not boş olamaz.
 * NEDEN  : Kayıtlı hasta yeniden geldiğinde kayıtta söylediği yeni alerji bilgisi atılmaz ve
 *          eskisinin üzerine de izsiz yazılmaz: alerjiBilgisiEkle eskisine EKLER, ne değiştiğini
 *          cümle olarak döndürür; AcilServisYonetimi bu cümleyi işlem günlüğüne yazar.
 */
public class Hasta extends Kisi {

    /** Kabul edilen kan grupları; bir diziyle tutulur çünkü sayısı sabittir (Slide01 s.89). */
    public static final String[] KAN_GRUPLARI = {
            "Bilinmiyor", "A Rh+", "A Rh-", "B Rh+", "B Rh-", "AB Rh+", "AB Rh-", "0 Rh+", "0 Rh-"
    };

    /**
     * Kan gruplarının ArrayList hali; setKanGrubu "listede var mı?" sorusunu contains ile sorar.
     * Diziden liste, slayttaki gibi Arrays.asList ile kurulur (Slide01 s.85).
     */
    private static final ArrayList<String> KAN_GRUBU_LISTESI = new ArrayList<String>(Arrays.asList(KAN_GRUPLARI));

    /** Alerji durumu: hastaya henüz sorulmadı (yeni kaydın varsayılanı). */
    public static final int ALERJI_SORULMADI = 0;
    /** Alerji durumu: soruldu, bilinen alerjisi yok. */
    public static final int ALERJI_YOK = 1;
    /** Alerji durumu: alerjisi var; ne olduğu notta yazar (not boş olamaz). */
    public static final int ALERJI_VAR = 2;
    /** Alerji durumu: soruldu ama öğrenilemedi (ör. bilinci kapalı, yakını yok). */
    public static final int ALERJI_OGRENILEMEDI = 3;

    /** Dosya satırının başındaki tür işareti: kimliği bilinen hasta. */
    public static final String TUR_KODU = "HASTA";

    /** Birleştirilen alerji notlarının arasına konan ayraç (dosya ayracı ";" olamaz). */
    public static final String NOT_AYRACI = " / ";

    private String kanGrubu = KAN_GRUPLARI[0];
    private int alerjiDurumu = ALERJI_SORULMADI;
    private String alerjiNotu = "";

    /** Parametresiz yapıcı; önce üst sınıfın parametresiz yapıcısı örtük olarak çağrılır. */
    public Hasta() {
    }

    /**
     * Yalnızca kimliği bilinen hasta için.
     *
     * @throws GecersizVeriHatasi T.C. numarası, ad ya da soyad kurala uymuyorsa
     */
    public Hasta(String tcNo, String ad, String soyad) throws GecersizVeriHatasi {
        // super(...) ilk satırda olmak zorundadır (Slide02 s.7)
        super(tcNo, ad, soyad);
    }

    /**
     * Eski kullanım: alerji notu doluysa durum "alerjisi var", boşsa "sorulmadı" olur.
     *
     * @param kanGrubu   KAN_GRUPLARI dizisindeki değerlerden biri
     * @param alerjiNotu bilinen alerjiler; bilinmiyorsa boş metin
     * @throws GecersizVeriHatasi değerlerden biri kurala uymuyorsa
     */
    public Hasta(String tcNo, String ad, String soyad, Date dogumTarihi,
                 String kanGrubu, String alerjiNotu) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad, dogumTarihi);
        setKanGrubu(kanGrubu);
        setAlerjiNotu(alerjiNotu);
    }

    /** Soyut rolAdi() metodunun bu sınıftaki gövdesi. */
    @Override
    public String rolAdi() {
        return "Hasta";
    }

    /**
     * Hastayı dosyalarda ve aramada tanıtan anahtar. Kimliği bilinen hastada T.C. numarasıdır;
     * KimligiBilinmeyenHasta bunu override eder ve geçici numarasını ("KB-0007") verir.
     *
     * @return T.C. kimlik numarası
     */
    public String kimlikAnahtari() {
        return getTcNo();
    }

    /** @return kimliği biliniyorsa true; KimligiBilinmeyenHasta false döndürür */
    public boolean kimligiBiliniyorMu() {
        return true;
    }

    /** @return dosya satırının başındaki tür işareti ("HASTA"); alt sınıf kendi işaretini verir */
    public String turKodu() {
        return TUR_KODU;
    }

    /** @return kan grubu (Hasta.KAN_GRUPLARI dizisinden bir değer) */
    public String getKanGrubu() {
        return kanGrubu;
    }

    /**
     * @throws GecersizVeriHatasi değer KAN_GRUPLARI dizisinde yoksa
     */
    public void setKanGrubu(String kanGrubu) throws GecersizVeriHatasi {
        // contains, listenin elemanlarını equals ile tek tek karşılaştırır (doğrusal arama).
        if (!KAN_GRUBU_LISTESI.contains(kanGrubu)) {
            throw new GecersizVeriHatasi("Kan grubu", kanGrubu, "listedeki değerlerden biri olmalı");
        }
        this.kanGrubu = kanGrubu;
    }

    /** @return alerji notu; yoksa boş metin (boş not tek başına "alerji yok" demek değildir) */
    public String getAlerjiNotu() {
        return alerjiNotu;
    }

    /** @return alerji durumu (ALERJI_ ile başlayan sabitlerden biri) */
    public int getAlerjiDurumu() {
        return alerjiDurumu;
    }

    /**
     * Eski kullanım için kalan setter: not doluysa durum "alerjisi var" olur. Not boşaltılırsa
     * ve durum "alerjisi var" ise durum "sorulmadı"ya döner (notsuz "var" kuralı bozulmasın);
     * öbür durumlar korunur. Yeni kod setAlerji(durum, not) kullanmalıdır.
     *
     * @param alerjiNotu bilinen alerjiler; null ya da boş olabilir
     */
    public void setAlerjiNotu(String alerjiNotu) {
        String temiz = Kaydedilebilir.temizle(alerjiNotu);
        if (!temiz.isEmpty()) {
            alerjiDurumu = ALERJI_VAR;
        }
        else if (alerjiDurumu == ALERJI_VAR) {
            alerjiDurumu = ALERJI_SORULMADI;
        }
        this.alerjiNotu = temiz;
    }

    /**
     * Alerji durumunu ve notunu birlikte değiştirir; ikisi birbirine bağlı olduğu için tek
     * metotta denetlenir.
     *
     * @param durum ALERJI_ ile başlayan sabitlerden biri
     * @param not   alerji notu; "alerjisi var" için dolu olmalı, öbürlerinde boş olabilir
     * @throws GecersizVeriHatasi durum tanımsızsa ya da "alerjisi var" seçilip not boşsa
     */
    public void setAlerji(int durum, String not) throws GecersizVeriHatasi {
        alerjiDenetle(durum, not);
        this.alerjiDurumu = durum;
        this.alerjiNotu = Kaydedilebilir.temizle(not);
    }

    /**
     * Alerji durumu ile notun birlikte kurala uyup uymadığına bakar; hiçbir şeyi değiştirmez.
     * static: bir hastaya bağlı değildir; AcilServisYonetimi de kayıttan önce çağırır.
     *
     * @param durum ALERJI_ ile başlayan sabitlerden biri
     * @param not   alerji notu; null olabilir
     * @throws GecersizVeriHatasi durum tanımsızsa ya da "alerjisi var" seçilip not boşsa
     */
    public static void alerjiDenetle(int durum, String not) throws GecersizVeriHatasi {
        String temiz = Kaydedilebilir.temizle(not);
        if (durum < ALERJI_SORULMADI || durum > ALERJI_OGRENILEMEDI) {
            throw new GecersizVeriHatasi("Alerji durumu", String.valueOf(durum), "tanımlı dört durumdan biri olmalı");
        }
        if (durum == ALERJI_VAR && temiz.isEmpty()) {
            throw new GecersizVeriHatasi("Alerji notu", temiz, "\"alerjisi var\" seçildiyse neye alerjisi olduğu yazılmalı");
        }
    }

    /**
     * @param durum alerji durumu kodu
     * @return ekranda gösterilecek ad, ör. "Bilinen alerji yok"
     */
    public static String alerjiDurumuAdi(int durum) {
        switch (durum) {
            case ALERJI_SORULMADI:
                return "Sorulmadı";
            case ALERJI_YOK:
                return "Bilinen alerji yok";
            case ALERJI_VAR:
                return "Alerjisi var";
            case ALERJI_OGRENILEMEDI:
                return "Öğrenilemedi";
            default:
                return "Bilinmiyor";
        }
    }

    /**
     * Kayıtlı hastanın yeni başvurusunda verilen alerji bilgisini kayda katar. Hiçbir bilgi
     * sessizce atılmaz ve izsiz silinmez.
     * AKIŞ:
     *   1) yeni bilgi "sorulmadı" ise ya da durum kayıttakiyle aynıysa ("var" dışında)
     *      değişiklik yoktur (null döner),
     *   2) yeni bilgi "alerjisi var" ise: kayıtta da varsa yeni not eskisinin sonuna eklenir;
     *      not, kayıttaki parçalardan biriyle (Türkçe küçük harfle) AYNIYSA eklenmez ama yine
     *      cümle döner ("zaten kayıtlı"), böylece bildirilen bilgi günlükte iz bırakır; kayıtta
     *      alerji yoksa durum "var" olur (önceki durum dönen cümlede yazar),
     *   3) yeni bilgi "yok" ama kayıtta alerji varsa kayıt DEĞİŞTİRİLMEZ, çelişki bildirilir,
     *   4) yeni bilgi "yok" ya da "öğrenilemedi" ise yalnızca daha az bilgi taşıyan kaydın
     *      ("sorulmadı", "öğrenilemedi") yerine geçer.
     *
     * @param yeniDurum kayıtta verilen alerji durumu
     * @param yeniNot   kayıtta verilen alerji notu
     * @return ne olduğunu anlatan cümle (günlüğe yazılır); "sorulmadı" ya da aynı durum
     *         bildirildiyse null
     * @throws GecersizVeriHatasi durum tanımsızsa ya da "var" seçilip not boşsa
     */
    public String alerjiBilgisiEkle(int yeniDurum, String yeniNot) throws GecersizVeriHatasi {
        String temiz = Kaydedilebilir.temizle(yeniNot);
        // Yeni değer önce denetlenir; kuralı bozuyorsa kayda hiç dokunulmaz.
        alerjiDenetle(yeniDurum, temiz);
        String onceki = alerjiDurumuAdi(alerjiDurumu);
        if (yeniDurum == ALERJI_SORULMADI || (yeniDurum == alerjiDurumu && yeniDurum != ALERJI_VAR)) {
            return null;
        }
        if (yeniDurum == ALERJI_VAR) {
            if (alerjiDurumu != ALERJI_VAR) {
                setAlerji(ALERJI_VAR, temiz);
                return "Alerji bilgisi eklendi: " + temiz + " (önceki kayıt: " + onceki + ")";
            }
            // Yalnızca kayıtta olmayan parçalar eklenir; hepsi yazılıysa bildirildiği yine söylenir.
            String eksik = kayittaOlmayanParcalar(temiz);
            if (eksik.isEmpty()) {
                return "Alerji notu zaten kayıtlı: " + temiz + " (değişiklik yok)";
            }
            setAlerji(ALERJI_VAR, alerjiNotu + NOT_AYRACI + eksik);
            return "Alerji notuna eklendi: " + eksik + " (önceki not korundu)";
        }
        if (alerjiDurumu == ALERJI_VAR) {
            return "UYARI: kayıtta alerji var (" + alerjiNotu + ") ama bu başvuruda \""
                    + alerjiDurumuAdi(yeniDurum) + "\" bildirildi; kayıt değiştirilmedi, hekime sorulmalı";
        }
        if (yeniDurum == ALERJI_YOK || alerjiDurumu == ALERJI_SORULMADI) {
            setAlerji(yeniDurum, alerjiNotu);
            return "Alerji durumu güncellendi: " + onceki + " -> " + alerjiDurumuAdi(yeniDurum);
        }
        return null;
    }

    /**
     * Yeni notun NOT_AYRACI (" / ") ile ayrılmış parçalarından kayıtta OLMAYANLARI verir.
     * Parçalar bütün olarak karşılaştırılır (equals): "Kedi", "Kediotu" parçasının içinde geçse
     * de aynı alerji sayılmaz. Karşılaştırma Türkçe küçük harfle yapılır (Kaydedilebilir.kucukHarfe).
     * Ekran kayıttaki notun tamamını ("Penisilin / Aspirin") yeniden gönderse de bir şey eklenmez.
     *
     * @param yeniNot temizlenmiş yeni alerji notu
     * @return kayıtta olmayan parçalar " / " ile birleşik; hepsi kayıtlıysa boş metin
     */
    private String kayittaOlmayanParcalar(String yeniNot) {
        // split'e verilen " / " düzenli ifadede özel karakter içermez; metin olduğu gibi aranır.
        String[] kayitli = alerjiNotu.split(NOT_AYRACI);
        String[] yeniler = yeniNot.split(NOT_AYRACI);
        String eksik = "";
        for (int i = 0; i < yeniler.length; i++) {
            String parca = yeniler[i].trim();
            boolean var = parca.isEmpty();
            for (int j = 0; j < kayitli.length && !var; j++) {
                var = Kaydedilebilir.kucukHarfe(kayitli[j]).equals(Kaydedilebilir.kucukHarfe(parca));
            }
            if (!var && eksik.isEmpty()) {
                eksik = parca;
            }
            else if (!var) {
                eksik = eksik + NOT_AYRACI + parca;
            }
        }
        return eksik;
    }

    /**
     * Ekranların ilaç order'ı ve muayene sırasında göstereceği alerji uyarısı.
     *
     * @return ör. "ALERJİ: Penisilin"; durum bilinmiyorsa sorulması gerektiğini söyleyen cümle
     */
    public String alerjiUyarisi() {
        switch (alerjiDurumu) {
            case ALERJI_VAR:
                return "ALERJİ: " + alerjiNotu;
            case ALERJI_YOK:
                return "Bilinen alerji yok";
            case ALERJI_OGRENILEMEDI:
                return "Alerji durumu öğrenilemedi; ilaç vermeden önce dikkat";
            default:
                return "Alerji durumu sorulmadı; ilaç vermeden önce sorulmalı";
        }
    }

    /**
     * Kaydedilebilir arayüzünden gelen metot.
     * Satır: tür;kimlik;ad;soyad;doğumTarihi;kanGrubu;alerjiDurumu;alerjiNotu;yaklaşıkYaş;
     *        cinsiyetNotu;ayırtEdiciNot  (son üç alan yalnızca kimliği bilinmeyen hastada dolu)
     * Tür, kimlik ve son üç alan dinamik bağlamayla alt sınıftan gelir.
     */
    @Override
    public String dosyaSatirinaCevir() {
        String dogum = "";
        Date tarih = getDogumTarihi();
        if (tarih != null) {
            dogum = String.valueOf(tarih.getTime());
        }
        return turKodu() + AYRAC + kimlikAnahtari() + AYRAC + getAd() + AYRAC + getSoyad() + AYRAC + dogum
                + AYRAC + kanGrubu + AYRAC + alerjiDurumu + AYRAC + alerjiNotu + AYRAC + ekAlanlar();
    }

    /**
     * Dosya satırının son üç alanı. Kimliği bilinen hastada boştur; alt sınıf override eder.
     * protected: alt sınıflar ve aynı paketteki sınıflar kullanabilir; başka paketteki sınıflar kullanamaz (Slide02 s.49-50).
     *
     * @return ";" ile ayrılmış üç alan
     */
    protected String ekAlanlar() {
        return AYRAC + AYRAC;
    }

    /** Kisi'deki toString'in üzerine kan grubunu ekler. */
    @Override
    public String toString() {
        return super.toString() + ", kan grubu " + kanGrubu;
    }
}
