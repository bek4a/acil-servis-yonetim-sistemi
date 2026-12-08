package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : KayitDenetleyici.java
 * GÖREVİ : "Hasta kayıt" ekranının denetleyicisidir. Formdaki bilgilerle başvuru açar,
 *          T.C. numarasıyla ya da adla kayıtlı hastayı bulup forma doldurur, formu temizler.
 * KAVRAM : Aşırı yüklenmiş metotları kullanma -> hastaAra(tcNo) ve hastaAra(ad, soyad)
 *          aynı adlı iki metottur; derleyici parametrelere bakıp hangisini çağıracağını
 *          seçer                                                         Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Çoklu catch -> çekirdeğin attığı her istisna türü kendi catch bloğunda yakalanır
 *          (genel AcilServisHatasi bloğu neden yok: EkranDenetleyici'deki NEDEN)
 *                                                                        Slide03 s.18-19, NYP_4 s.4
 * KAVRAM : GregorianCalendar ile tarih dönüşümü                         Slide04 s.12-16
 * KAVRAM : İç sınıf -> TarihCevirici yalnızca bu ekranda kullanılır      Slide05 s.18-22
 * KAVRAM : Fare olayı -> listede çift tıklama                            Slide05 s.29-32
 * KAVRAM : Nesne dizisi -> alanlar bir Control dizisinde tutulup tek döngüyle işlenir
 *                                                                        Slide01 s.70-73
 * SLAYT DIŞI: ComboBox, RadioButton, ListView ve Control (nedeni kayit.fxml'de), LocalDate ve
 *          StringConverter (nedeni TarihCevirici'de), initialize() (nedeni EkranDenetleyici'de).
 *          DatePicker labda gösterildi (NYP_JavaFx s.11).
 * İLİŞKİ : kayit.fxml (görünüm), AcilServisYonetimi (hastaKaydet, hastaAra), Hasta, Basvuru
 * NEDEN  : Kayıtlı hasta bulununca kimlik alanları kilitlenir: çekirdek kayıtlı hastanın
 *          bilgilerini değiştirmez (hastaKaydet AKIŞ 2); alan açık kalsaydı kullanıcı
 *          değiştirdiğini sanırdı. Aynı nedenle "Kaydet", "Hastayı bul"a basılmamış olsa bile
 *          önce T.C. numarasıyla arar: kayıtlı hastaya yazılan alerji notu sessizce kaybolmasın.
 */
public class KayitDenetleyici extends EkranDenetleyici {

    @FXML
    private TextField tcNo;

    @FXML
    private Button hastayiBulDugmesi;

    @FXML
    private TextField ad;

    @FXML
    private TextField soyad;

    @FXML
    private DatePicker dogumTarihi;

    @FXML
    private ComboBox<String> kanGrubu;

    @FXML
    private TextField alerjiNotu;

    @FXML
    private TextField sikayet;

    @FXML
    private RadioButton ayaktan;

    @FXML
    private RadioButton ambulans;

    @FXML
    private Label kayitliHastaNotu;

    @FXML
    private TextField aramaAd;

    @FXML
    private TextField aramaSoyad;

    @FXML
    private ListView<String> aramaSonuclari;

    @FXML
    private Label aramaSonucu;

    /** Arama listesindeki satırların hastaları, listeyle aynı sırada. */
    private ArrayList<Hasta> bulunanHastalar = new ArrayList<Hasta>();

    /** Forma aktarılmış kayıtlı hasta; yeni hasta yazılıyorsa null. */
    private Hasta kayitliHasta;

    /** Doğum tarihi alanının metin-tarih çeviricisi. */
    private TarihCevirici tarihCevirici = new TarihCevirici();

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır: kan grubu seçenekleri
     * Hasta.KAN_GRUPLARI dizisinden doldurulur, doğum tarihi alanına çevirici verilir.
     */
    @FXML
    public void initialize() {
        for (int i = 0; i < Hasta.KAN_GRUPLARI.length; i++) {
            kanGrubu.getItems().add(Hasta.KAN_GRUPLARI[i]);
        }
        kanGrubu.setValue(Hasta.KAN_GRUPLARI[0]);
        dogumTarihi.setConverter(tarihCevirici);
    }

    /**
     * AKIŞ: "Kaydet" düğmesine basılınca
     *   1) önceki hata işaretleri kaldırılır,
     *   2) form kayıtlı bir hastadan doldurulmadıysa AcilServisYonetimi.hastaAra(tcNo) ile
     *      bu T.C. numarasıyla kayıtlı hasta aranır; bulunursa kayıtlı bilgileri forma
     *      getirilir, kullanıcı kırmızı mesajla uyarılır ve kayıt YAPILMAZ (kullanıcı
     *      bilgileri görüp yeniden "Kaydet"e basar),
     *   3) doğum tarihi metinden tarihe çevrilir (çevrilemezse alan adıyla hata),
     *   4) geliş şekli seçili düğmeden okunur,
     *   5) AcilServisYonetimi.hastaKaydet (sekiz parametreli) çağrılır; çekirdek yetkiyi,
     *      T.C. numarasını, adı ve açık başvuruyu denetler, Hasta ve Basvuru nesnelerini
     *      oluşturur, dosyalara yazar,
     *   6) başarılıysa protokol numarası mavi mesajla gösterilir ve form boşaltılır;
     *      hata varsa hatalı alan kırmızı çerçeveyle işaretlenir, mesaj kırmızı yazılır.
     * FXML'deki onAction="#onKaydetClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKaydetClick() {
        isaretleriKaldir();
        try {
            // Çekirdek, T.C. numarası kayıtlıysa eski Hasta nesnesini kullanır, formdaki doğum
            // tarihini yok sayar, verilen alerji bilgisini ise kayda EKLER (hastaKaydet AKIŞ 5).
            // Bu ekran kayıtlı hastada alerji alanını kayıttaki notla doldurup kilitlediği için
            // yeni alerji bilgisi şimdilik buradan çekirdeğe ulaşmaz; kullanıcı bunu bilsin
            // diye önce aranır ve uyarı gösterilir.
            if (kayitliHasta == null && kayitliHastayiFormaGetir()) {
                return;
            }
            Date dogum = null;
            LocalDate secilenTarih = dogumTarihiniOku();
            if (secilenTarih != null) {
                dogum = tariheCevir(secilenTarih);
            }
            int gelisSekli = Basvuru.AYAKTAN;
            if (ambulans.isSelected()) {
                gelisSekli = Basvuru.AMBULANS;
            }
            String secilenKanGrubu = kanGrubu.getValue();
            if (secilenKanGrubu == null) {
                secilenKanGrubu = Hasta.KAN_GRUPLARI[0];
            }

            Basvuru basvuru = getYonetim().hastaKaydet(tcNo.getText().trim(), ad.getText(), soyad.getText(),
                    dogum, secilenKanGrubu, alerjiNotu.getText(), sikayet.getText(), gelisSekli);

            // kayitliHasta, ya forma aktarılan ya da AKIŞ 2'deki aramada bulunan hastadır;
            // ikisi de değilse arama "kayıt yok" dedi, yani hasta yenidir.
            String hastaTuru = "yeni hasta";
            if (kayitliHasta != null) {
                hastaTuru = "kayıtlı hasta";
            }
            formuTemizle();
            basariGoster("Başvuru açıldı. Protokol no " + basvuru.getProtokolNo() + ": "
                    + basvuru.getHasta().getAdSoyad() + " (" + hastaTuru + ") triyaj sırasına alındı.");
        }
        catch (GecersizVeriHatasi ex) {
            // Hatanın hangi alanda olduğunu çekirdek söyler (getAlanAdi); o alan işaretlenir.
            hataliAlaniIsaretle(ex.getAlanAdi());
            hataGoster(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            hataGoster("Kayıt dosyaya yazılamadı: " + ex.getMessage());
        }
    }

    /**
     * AKIŞ: "Hastayı bul" düğmesine basılınca
     *   1) T.C. numarası boşsa alan adıyla hata verilir,
     *   2) AcilServisYonetimi.hastaAra(tcNo) çağrılır (tek parametreli hali),
     *   3) bulunursa formuDoldur() bilinen alanları doldurup kilitler; imleç şikâyete geçer,
     *   4) bulunamazsa (KayitBulunamadiHatasi) yeni hasta olarak devam edilmesi söylenir.
     * FXML'deki onAction="#onHastayiBulClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onHastayiBulClick() {
        isaretleriKaldir();
        String aranan = tcNo.getText().trim();
        if (aranan.isEmpty()) {
            alanIsaretle(tcNo, true);
            hataGoster("T.C. kimlik no boş: aramak için 11 haneli numarayı yazın.");
            return;
        }
        try {
            Hasta hasta = getYonetim().hastaAra(aranan);
            formuDoldur(hasta);
            basariGoster("Kayıtlı hasta bulundu: " + hasta.getAdSoyad() + ". Şikâyeti ve geliş şeklini yazıp kaydedin; "
                    + "başka bir hasta için Temizle'ye basın.");
        }
        catch (KayitBulunamadiHatasi ex) {
            // Bulunamaması hata değil: hasta ilk kez geliyor olabilir.
            basariGoster(ex.getMessage() + ". Yeni hasta ise öbür bilgileri doldurup Kaydet'e basın.");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * AKIŞ: "Temizle" düğmesine basılınca
     *   1) bütün alanlar boşaltılır, kilitler açılır, geliş şekli "Ayaktan"a döner,
     *   2) sonuç mesajı silinir. Arama kutusuna dokunulmaz.
     * FXML'deki onAction="#onTemizleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTemizleClick() {
        formuTemizle();
        mesajTemizle();
    }

    /**
     * AKIŞ: "Ara" düğmesine (ya da arama alanlarında Enter'a) basılınca
     *   1) AcilServisYonetimi.hastaAra(ad, soyad) çağrılır (iki parametreli hali),
     *   2) eşleşen her hasta için listeye bir satır yazılır, hasta nesnesi de aynı sırayla
     *      bulunanHastalar listesine konur,
     *   3) hiç eşleşme yoksa ne yapılacağı söylenir; ikisi de boşsa (GecersizVeriHatasi)
     *      çekirdeğin mesajı gösterilir.
     * FXML'deki onAction="#onAraClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onAraClick() {
        aramaSonuclari.getItems().clear();
        bulunanHastalar.clear();
        try {
            ArrayList<Hasta> sonuclar = getYonetim().hastaAra(aramaAd.getText(), aramaSoyad.getText());
            for (int i = 0; i < sonuclar.size(); i++) {
                Hasta hasta = sonuclar.get(i);
                bulunanHastalar.add(hasta);
                aramaSonuclari.getItems().add(aramaSatiri(hasta));
            }
            if (sonuclar.isEmpty()) {
                mesajYaz(aramaSonucu, "Eşleşen hasta yok. Yazımı denetleyin ya da hastayı yeni kayıt olarak açın.", true);
            }
            else {
                mesajYaz(aramaSonucu, sonuclar.size() + " hasta bulundu; seçip forma aktarın.", false);
            }
        }
        catch (GecersizVeriHatasi ex) {
            mesajYaz(aramaSonucu, ex.getMessage() + ".", true);
        }
        catch (YetkisizIslemHatasi ex) {
            mesajYaz(aramaSonucu, ex.getMessage() + ".", true);
        }
    }

    /**
     * AKIŞ: "Forma aktar" düğmesine basılınca
     *   1) listede seçili satırın sırası alınır; seçim yoksa uyarılır,
     *   2) aynı sıradaki Hasta nesnesi bulunanHastalar listesinden alınır,
     *   3) formuDoldur() bilgileri forma yazar ve kilitler.
     * FXML'deki onAction="#onFormaAktarClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onFormaAktarClick() {
        int sira = aramaSonuclari.getSelectionModel().getSelectedIndex();
        // Seçim yoksa getSelectedIndex -1 döndürür; listeye bu indisle erişilmez.
        if (sira < 0 || sira >= bulunanHastalar.size()) {
            mesajYaz(aramaSonucu, "Önce listeden bir hasta seçin.", true);
            return;
        }
        Hasta hasta = bulunanHastalar.get(sira);
        isaretleriKaldir();
        formuDoldur(hasta);
        mesajYaz(aramaSonucu, "", false);
        basariGoster(hasta.getAdSoyad() + " forma aktarıldı. Şikâyeti ve geliş şeklini yazıp kaydedin.");
    }

    /**
     * AKIŞ: Arama listesine tıklanınca (fare olayı, Slide05 s.29-32)
     *   1) çift tıklama mı diye getClickCount'a bakılır,
     *   2) öyleyse "Forma aktar" düğmesinin işi yapılır.
     * FXML'deki onMouseClicked="#onAramaListesiTiklandi" bu metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği fare olayı
     */
    @FXML
    protected void onAramaListesiTiklandi(MouseEvent olay) {
        if (olay.getClickCount() == 2) {
            onFormaAktarClick();
        }
    }

    /**
     * Rapor görüntüsü için: açık başvurusu olmayan (önceden gelip gitmiş) bir hasta T.C.
     * numarasıyla bulunur, şikâyeti yazılır; arama kutusunda da adının ilk harfleriyle
     * yapılmış bir arama görünür.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        try {
            ArrayList<Hasta> hastalar = getYonetim().getHastaListesi();
            ArrayList<Basvuru> acikBasvurular = getYonetim().listele();
            for (int i = 0; i < hastalar.size(); i++) {
                Hasta hasta = hastalar.get(i);
                boolean acikBasvurusuVar = false;
                for (int j = 0; j < acikBasvurular.size(); j++) {
                    if (acikBasvurular.get(j).getHasta().equals(hasta)) {
                        acikBasvurusuVar = true;
                    }
                }
                if (!acikBasvurusuVar) {
                    tcNo.setText(hasta.getTcNo());
                    onHastayiBulClick();
                    sikayet.setText("Baş dönmesi");
                    aramaAd.setText(hasta.getAd().substring(0, 2));
                    onAraClick();
                    return;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage());
        }
    }

    // ================================================================== yardımcı metotlar

    /**
     * Kayıtlı hastanın bilgilerini forma yazar ve kimlik alanlarını kilitler.
     *
     * @param hasta forma yazılacak hasta
     */
    private void formuDoldur(Hasta hasta) {
        kayitliHasta = hasta;
        tcNo.setText(hasta.getTcNo());
        ad.setText(hasta.getAd());
        soyad.setText(hasta.getSoyad());
        dogumTarihi.setValue(yerelTariheCevir(hasta.getDogumTarihi()));
        // Değer değişmediyse (ör. ikisi de boş) DatePicker metni kendisi yenilemez; kullanıcının
        // yazdığı tarih kilitli alanda kalmasın diye metin de açıkça yazılır.
        dogumTarihi.getEditor().setText(tarihCevirici.toString(dogumTarihi.getValue()));
        tarihCevirici.hataliMetniUnut();
        kanGrubu.setValue(hasta.getKanGrubu());
        alerjiNotu.setText(hasta.getAlerjiNotu());
        kimlikAlanlariniKilitle(true);
        sikayet.requestFocus();
    }

    /**
     * Formdaki T.C. numarasıyla kayıtlı hasta var mı diye bakar. Varsa kayıtlı bilgileri
     * forma getirir ve neyin değişmeyeceğini kırmızı mesajla söyler; yazılan alerji notu,
     * doğum tarihi ya da ad soyad kayıttakinden farklıysa bunu ayrıca belirtir.
     * Şikâyet ve geliş şekline dokunulmaz; kullanıcı yeniden "Kaydet"e basınca başvuru açılır.
     *
     * @return kayıtlı hasta bulunup forma getirildiyse true; bu numarayla kayıt yoksa false
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    private boolean kayitliHastayiFormaGetir() throws YetkisizIslemHatasi {
        Hasta hasta;
        try {
            hasta = getYonetim().hastaAra(tcNo.getText().trim());
        }
        catch (KayitBulunamadiHatasi ex) {
            // Bulunamaması hata değildir: hasta ilk kez geliyor, yeni kayıt açılacak.
            return false;
        }
        // formuDoldur alanların üzerine yazacağı için kullanıcının yazdıkları önce saklanır.
        String yazilanAdSoyad = (ad.getText().trim() + " " + soyad.getText().trim()).trim();
        String yazilanTarih = dogumTarihi.getEditor().getText().trim();
        String yazilanAlerji = alerjiNotu.getText().trim();
        formuDoldur(hasta);

        String mesaj = "Bu T.C. kimlik numarasıyla kayıtlı hasta var: " + hasta.getAdSoyad()
                + ". Kayıtlı bilgiler forma getirildi; kayıtlı hastanın bilgileri bu ekrandan değiştirilemez.";
        // equalsIgnoreCase büyük-küçük harf farkını önemsemez ("ali kaya" ile "Ali Kaya" aynıdır).
        if (!yazilanAdSoyad.isEmpty() && !yazilanAdSoyad.equalsIgnoreCase(hasta.getAdSoyad())) {
            mesaj = mesaj + " Yazdığınız ad soyad (" + yazilanAdSoyad + ") kayıttakinden farklı: T.C. numarasını denetleyin.";
        }
        if (!yazilanTarih.isEmpty() && !yazilanTarih.equals(dogumTarihi.getEditor().getText())) {
            mesaj = mesaj + " Yazdığınız doğum tarihi (" + yazilanTarih + ") kayıttakinden farklı.";
        }
        if (!yazilanAlerji.isEmpty() && !yazilanAlerji.equalsIgnoreCase(hasta.getAlerjiNotu().trim())) {
            mesaj = mesaj + " DİKKAT: yazdığınız alerji notu (" + yazilanAlerji
                    + ") kayıtta yok; hekime ve triyaj hemşiresine ayrıca bildirin.";
        }
        hataGoster(mesaj + " Bilgileri denetleyip yeniden Kaydet'e basın.");
        return true;
    }

    /** Bütün form alanlarını boşaltır ve kilitleri açar. */
    private void formuTemizle() {
        kayitliHasta = null;
        kimlikAlanlariniKilitle(false);
        isaretleriKaldir();
        tcNo.clear();
        ad.clear();
        soyad.clear();
        dogumTarihi.setValue(null);
        dogumTarihi.getEditor().clear();
        tarihCevirici.hataliMetniUnut();
        kanGrubu.setValue(Hasta.KAN_GRUPLARI[0]);
        alerjiNotu.clear();
        sikayet.clear();
        ayaktan.setSelected(true);
        tcNo.requestFocus();
    }

    /**
     * Kayıtlı hastanın kimlik alanlarını kilitler ya da açar. Metin alanları yalnızca
     * okunur yapılır (yazı okunaklı kalsın diye); tarih ve kan grubu kapatılır.
     *
     * @param kilitli true ise kilitlenir
     */
    private void kimlikAlanlariniKilitle(boolean kilitli) {
        TextField[] metinAlanlari = {tcNo, ad, soyad, alerjiNotu};
        for (int i = 0; i < metinAlanlari.length; i++) {
            metinAlanlari[i].setEditable(!kilitli);
            metinAlanlari[i].getStyleClass().remove("kilitli");
            if (kilitli) {
                metinAlanlari[i].getStyleClass().add("kilitli");
            }
        }
        dogumTarihi.setDisable(kilitli);
        kanGrubu.setDisable(kilitli);
        hastayiBulDugmesi.setDisable(kilitli);
        kayitliHastaNotu.setVisible(kilitli);
        kayitliHastaNotu.setManaged(kilitli);
    }

    /**
     * Çekirdeğin bildirdiği alan adına göre formdaki alanı kırmızı çerçeveyle işaretler.
     * Adlar model sınıflarındaki GecersizVeriHatasi çağrılarında yazılanlardır.
     *
     * @param alanAdi GecersizVeriHatasi.getAlanAdi() değeri
     */
    private void hataliAlaniIsaretle(String alanAdi) {
        if ("T.C. kimlik no".equals(alanAdi)) {
            alanIsaretle(tcNo, true);
        }
        else if ("Ad".equals(alanAdi)) {
            alanIsaretle(ad, true);
        }
        else if ("Soyad".equals(alanAdi)) {
            alanIsaretle(soyad, true);
        }
        else if ("Ad soyad".equals(alanAdi)) {
            alanIsaretle(ad, true);
            alanIsaretle(soyad, true);
        }
        else if ("Doğum tarihi".equals(alanAdi)) {
            alanIsaretle(dogumTarihi, true);
        }
        else if ("Kan grubu".equals(alanAdi)) {
            alanIsaretle(kanGrubu, true);
        }
        else if ("Şikâyet".equals(alanAdi)) {
            alanIsaretle(sikayet, true);
        }
    }

    /** Formdaki bütün kırmızı çerçeveleri kaldırır. */
    private void isaretleriKaldir() {
        Control[] alanlar = {tcNo, ad, soyad, dogumTarihi, kanGrubu, alerjiNotu, sikayet};
        for (int i = 0; i < alanlar.length; i++) {
            alanIsaretle(alanlar[i], false);
        }
    }

    /**
     * Doğum tarihi alanındaki metni tarihe çevirir.
     *
     * @return yazılan tarih; alan boşsa null (doğum tarihi bilinmiyor)
     * @throws GecersizVeriHatasi metin gg.aa.yyyy biçiminde gerçek bir tarih değilse
     */
    private LocalDate dogumTarihiniOku() throws GecersizVeriHatasi {
        String metin = dogumTarihi.getEditor().getText().trim();
        // DatePicker, çevrilemeyen metni alandan çıkılınca siler; çevirici onu saklamıştır.
        // Metin geri yazılır ki kullanıcı neyi yanlış yazdığını görsün.
        if (metin.isEmpty() && tarihCevirici.getHataliMetin() != null) {
            metin = tarihCevirici.getHataliMetin();
            dogumTarihi.getEditor().setText(metin);
        }
        LocalDate tarih = tarihCevirici.fromString(metin);
        if (tarih == null && !metin.isEmpty()) {
            throw new GecersizVeriHatasi("Doğum tarihi", metin,
                    "gg.aa.yyyy biçiminde gerçek bir tarih olmalı (ör. 14.03.1985)");
        }
        return tarih;
    }

    /**
     * Arama listesinde bir hastanın satırını hazırlar.
     *
     * @param hasta listelenecek hasta
     * @return iki satırlık metin: üstte ad soyad, altta "T.C. 12345678901 · 34 yaş"
     */
    private static String aramaSatiri(Hasta hasta) {
        // "\n" satır sonudur; liste hücresi metni iki satır halinde gösterir.
        String satir = hasta.getAdSoyad() + "\nT.C. " + hasta.getTcNo();
        int yas = hasta.yasHesapla();
        // yasHesapla, doğum tarihi bilinmiyorsa -1 döndürür; o zaman yaş yazılmaz.
        if (yas >= 0) {
            satir = satir + " · " + yas + " yaş";
        }
        return satir;
    }

    /**
     * DatePicker'ın tarihini (LocalDate) modelin kullandığı Date'e çevirir.
     *
     * @param tarih çevrilecek tarih
     * @return aynı günün başlangıcını gösteren Date
     */
    private static Date tariheCevir(LocalDate tarih) {
        // GregorianCalendar'da ay 0'dan başlar (0 = Ocak), LocalDate'te 1'den; 1 çıkarılır.
        GregorianCalendar takvim = new GregorianCalendar(tarih.getYear(), tarih.getMonthValue() - 1,
                tarih.getDayOfMonth());
        return takvim.getTime();
    }

    /**
     * Modelin Date'ini DatePicker'ın kullandığı LocalDate'e çevirir.
     *
     * @param tarih çevrilecek tarih; null olabilir
     * @return aynı gün; tarih null ise null
     */
    private static LocalDate yerelTariheCevir(Date tarih) {
        if (tarih == null) {
            return null;
        }
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(tarih);
        return LocalDate.of(takvim.get(Calendar.YEAR), takvim.get(Calendar.MONTH) + 1,
                takvim.get(Calendar.DAY_OF_MONTH));
    }

    // ================================================================== iç sınıf

    /*
     * İÇ SINIF: Doğum tarihi alanında metinle tarih arasında çeviri yapar; ekranda her
     * bilgisayarda gg.aa.yyyy biçimi kullanılır.
     * SLAYT DIŞI: StringConverter ve LocalDate. DatePicker tarihi LocalDate olarak tutar ve
     * metne çevirmek için bir StringConverter nesnesi ister. Hazır çevirici bilgisayarın dil
     * ayarına göre biçim seçer (İngilizce sistemde 12/8/2026); kullanıcıya hep aynı biçim
     * gösterilsin diye kendi çeviricimiz yazıldı.
     * NEDEN: DatePicker, çevrilemeyen metni alandan çıkılınca sessizce siler. Bu sınıf o
     * metni hataliMetin alanında saklar; "Kaydet" onu bulup hatayı alan adıyla bildirir.
     * Slayttaki iç sınıf gibi (Slide05 s.18-22) static değildir: nesnesi, onu oluşturan
     * KayitDenetleyici nesnesine bağlıdır.
     */
    private class TarihCevirici extends StringConverter<LocalDate> {

        /** Son çevrilemeyen metin; son çeviri başarılıysa null. */
        private String hataliMetin;

        /**
         * Tarihi ekranda gösterilecek metne çevirir.
         *
         * @param tarih gösterilecek tarih; null olabilir
         * @return "14.03.1985" biçiminde metin; tarih yoksa boş metin
         */
        @Override
        public String toString(LocalDate tarih) {
            if (tarih == null) {
                return "";
            }
            // Takvimden yeni bir tarih seçildiyse önceki hatalı metin artık geçersizdir.
            hataliMetin = null;
            return Bicim.ikiHane(tarih.getDayOfMonth()) + "." + Bicim.ikiHane(tarih.getMonthValue()) + "."
                    + tarih.getYear();
        }

        /**
         * Yazılan metni tarihe çevirir. Hata atmaz: çevrilemeyen metin için null döndürür
         * ve metni saklar (DatePicker atılan istisnayı yakalamaz, konsola yazar).
         *
         * @param metin kullanıcının yazdığı metin, ör. "14.03.1985"
         * @return tarih; metin boşsa ya da çevrilemiyorsa null
         */
        @Override
        public LocalDate fromString(String metin) {
            hataliMetin = null;
            if (metin == null || metin.trim().isEmpty()) {
                return null;
            }
            String temiz = metin.trim();
            // split düzenli ifade alır; nokta özel anlamlı olduğu için "\\." yazılır.
            String[] parcalar = temiz.split("\\.");
            if (parcalar.length != 3 || parcalar[2].length() != 4) {
                hataliMetin = temiz;
                return null;
            }
            try {
                int gun = Integer.parseInt(parcalar[0]);
                int ay = Integer.parseInt(parcalar[1]);
                int yil = Integer.parseInt(parcalar[2]);
                return LocalDate.of(yil, ay, gun);
            }
            catch (NumberFormatException ex) {
                // Rakam yerine harf yazılmış (NYP_4 s.7-8)
                hataliMetin = temiz;
                return null;
            }
            catch (DateTimeException ex) {
                // SLAYT DIŞI: DateTimeException; 31.02.1985 gibi takvimde olmayan gün.
                hataliMetin = temiz;
                return null;
            }
        }

        /** @return son çevrilemeyen metin; yoksa null */
        public String getHataliMetin() {
            return hataliMetin;
        }

        /** Form temizlenince saklanan hatalı metni siler. */
        public void hataliMetniUnut() {
            hataliMetin = null;
        }
    }
}
