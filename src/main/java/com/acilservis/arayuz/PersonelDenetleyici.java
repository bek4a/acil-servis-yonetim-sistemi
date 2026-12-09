package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Doktor;
import com.acilservis.model.Hemsire;
import com.acilservis.model.KayitGorevlisi;
import com.acilservis.model.Personel;
import com.acilservis.yonetim.OrnekVeriUretici;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.Callback;

import java.util.ArrayList;

/*
 * DOSYA  : PersonelDenetleyici.java
 * GÖREVİ : "Personel" ekranının denetleyicisidir (yönetici). Bütün personeli tabloya dizer;
 *          formdaki bilgilerle yeni doktor, hemşire ya da kayıt görevlisi ekler. Şifre hiçbir
 *          yerde gösterilmez: tabloda şifre sütunu yoktur, çekirdek şifreyi saklamaz, yalnızca
 *          tuzlu SHA-256 özetini tutar (Personel.setSifre). Ekranın şifreye tek dokunuşu, yeni
 *          personelin ilk şifresini yapıcıya vermektir; kişi sonra kendi şifresini menüdeki
 *          "Şifre değiştir" ile değiştirir.
 * KAVRAM : Çok biçimlilik ve dinamik bağlama -> tablo ArrayList<Personel> tutar; her satırda
 *          rolAdi() ve gorevTanimi() çağrılır. Değişkenin türü Personel'dir, ama çalışan gövde
 *          nesnenin gerçek sınıfınınkidir (Doktor, Hemsire, KayitGorevlisi). Aynı satır kodu
 *          üç farklı cümle yazar                                       Slide02 s.29, s.30-33
 * KAVRAM : Soyut metot -> gorevTanimi() Personel'de gövdesizdir, her alt sınıf override eder
 *                                                                      Slide04 s.4-10, JavaInterface s.2-3
 * KAVRAM : instanceof ve tür dönüşümü (casting) -> role özgü sütun: uzmanlık yalnızca
 *          Doktor'da, triyaj eğitimi yalnızca Hemsire'de, banko no yalnızca KayitGorevlisi'nde
 *          vardır; nesne önce instanceof ile sınanır, sonra dönüştürülür  Slide02 s.34-36, s.37
 * KAVRAM : Yukarı dönüşüm -> formda oluşturulan Doktor/Hemsire/KayitGorevlisi nesnesi
 *          Personel türünden değişkene atanır ve personelEkle(Personel) metoduna verilir;
 *          çekirdek hangi alt sınıf geldiğini bilmeden ekler            Slide02 s.29, s.34
 * KAVRAM : Yapıcı zinciri -> new Hemsire(...) önce Personel'in, o da Kisi'nin yapıcısını
 *          çalıştırır; T.C. no ve ad Kisi'de, sicil no Personel'de denetlenir  Slide02 s.4-17
 * KAVRAM : Integer.parseInt ve NumberFormatException                   NYP_4 s.5-8
 * KAVRAM : İç sınıf -> HucreDegeri                                     Slide05 s.18-22
 * SLAYT DIŞI: TableView, TableColumn, Callback, SimpleStringProperty, ObservableValue (nedeni
 *          BeklemeDenetleyici'de); ComboBox, CheckBox, PasswordField, StackPane (nedeni
 *          personel.fxml'de); Control (alan işaretleme için ortak üst sınıf); initialize()
 *          (nedeni EkranDenetleyici'de).
 * İLİŞKİ : personel.fxml (görünüm), AcilServisYonetimi (getPersonelListesi, personelEkle),
 *          Personel, Doktor, Hemsire, KayitGorevlisi
 * NEDEN  : Ekran rol nesnesini kendisi kurar ama kuralları denetlemez: T.C. no, ad, sicil ve
 *          kullanıcı adı yapıcılarda ve çekirdekte denetlenir; ekran yalnızca hatanın alanını işaretler.
 */
public class PersonelDenetleyici extends EkranDenetleyici {

    // Rol seçiminin seçenekleri; sıraları ROL_ sabitleriyle aynıdır.
    private static final int ROL_DOKTOR = 0;
    private static final int ROL_HEMSIRE = 1;
    private static final int ROL_KAYIT = 2;
    private static final String[] ROLLER = {"Doktor", "Hemşire", "Kayıt görevlisi"};

    // Tablo sütunlarının numaraları; HucreDegeri hangi metni vereceğini bununla bilir.
    private static final int SUTUN_ROL = 0;
    private static final int SUTUN_AD_SOYAD = 1;
    private static final int SUTUN_SICIL = 2;
    private static final int SUTUN_KULLANICI = 3;
    private static final int SUTUN_OZEL = 4;
    private static final int SUTUN_GOREV = 5;

    @FXML
    private Label personelSayisi;

    @FXML
    private TableView<Personel> personelTablosu;

    @FXML
    private TableColumn<Personel, String> rolSutunu;

    @FXML
    private TableColumn<Personel, String> adSoyadSutunu;

    @FXML
    private TableColumn<Personel, String> sicilSutunu;

    @FXML
    private TableColumn<Personel, String> kullaniciSutunu;

    @FXML
    private TableColumn<Personel, String> ozelSutunu;

    @FXML
    private TableColumn<Personel, String> gorevSutunu;

    @FXML
    private ComboBox<String> rolSecimi;

    @FXML
    private TextField ad;

    @FXML
    private TextField soyad;

    @FXML
    private TextField tcNo;

    @FXML
    private TextField sicilNo;

    @FXML
    private Label ozelAlanAdi;

    @FXML
    private TextField uzmanlik;

    @FXML
    private CheckBox triyajEgitimi;

    @FXML
    private TextField bankoNo;

    @FXML
    private TextField kullaniciAdi;

    @FXML
    private PasswordField sifre;

    @FXML
    private CheckBox yonetici;

    /**
     * FXML yüklendikten sonra JavaFX tarafından çağrılır.
     * AKIŞ:
     *   1) rol seçenekleri doldurulur, "Doktor" seçilir ve role özgü alan ona göre gösterilir,
     *   2) her sütuna hücre metnini veren bir HucreDegeri nesnesi verilir,
     *   3) tablo AcilServisYonetimi.getPersonelListesi()'nden doldurulur.
     */
    @FXML
    public void initialize() {
        for (int i = 0; i < ROLLER.length; i++) {
            rolSecimi.getItems().add(ROLLER[i]);
        }
        rolSecimi.getSelectionModel().select(ROL_DOKTOR);
        ozelAlaniGoster();

        rolSutunu.setCellValueFactory(new HucreDegeri(SUTUN_ROL));
        adSoyadSutunu.setCellValueFactory(new HucreDegeri(SUTUN_AD_SOYAD));
        sicilSutunu.setCellValueFactory(new HucreDegeri(SUTUN_SICIL));
        kullaniciSutunu.setCellValueFactory(new HucreDegeri(SUTUN_KULLANICI));
        ozelSutunu.setCellValueFactory(new HucreDegeri(SUTUN_OZEL));
        gorevSutunu.setCellValueFactory(new HucreDegeri(SUTUN_GOREV));

        tabloyuDoldur();
    }

    /**
     * AKIŞ: rol seçimi değişince
     *   1) ozelAlaniGoster() seçilen role ait alanı gösterir, öbür ikisini gizler
     *      (doktor: uzmanlık, hemşire: triyaj eğitimi, kayıt görevlisi: banko no),
     *   2) alanın başlığı da role göre değişir.
     * FXML'de ComboBox'ın onAction="#onRolSecimiClick" özelliği bu metoda bağlıdır.
     */
    @FXML
    protected void onRolSecimiClick() {
        ozelAlaniGoster();
    }

    /**
     * AKIŞ: "Ekle" düğmesine basılınca
     *   1) önceki hata işaretleri kaldırılır,
     *   2) personelOlustur() seçilen role göre Doktor, Hemsire ya da KayitGorevlisi nesnesi
     *      oluşturur; yapıcılar T.C. no, ad, soyad, sicil no, kullanıcı adı ve şifreyi
     *      denetler (hatalı alanın adı GecersizVeriHatasi.getAlanAdi() ile gelir),
     *   3) nesne Personel türünden bir değişkende AcilServisYonetimi.personelEkle'ye verilir;
     *      çekirdek yönetici yetkisini ve kullanıcı adı, sicil no, T.C. no çakışmasını
     *      denetler, listeye ekler, dosyaya yazar,
     *   4) başarılıysa tablo yenilenir, form boşaltılır, mesaj mavi yazılır; hata varsa
     *      ilgili alan kırmızı çerçeveyle işaretlenir, imleç oraya gider, mesaj kırmızı yazılır;
     *      kayıt başarısızsa (VeriDosyasiHatasi) "kaydedilemedi, işlem yapılmadı" yazılır.
     * FXML'deki onAction="#onEkleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onEkleClick() {
        isaretleriKaldir();
        try {
            // Yukarı dönüşüm: alt sınıf nesnesi Personel türünden değişkende tutulur.
            Personel yeni = personelOlustur();
            yeni.setYonetici(yonetici.isSelected());
            getYonetim().personelEkle(yeni);
            tabloyuDoldur();
            formuTemizle();
            // rolAdi() soyut metottur; çağrılan gövde nesnenin gerçek sınıfınınkidir.
            basariGoster(yeni.rolAdi() + " eklendi: " + yeni.getAdSoyad() + ", kullanıcı adı "
                    + yeni.getKullaniciAdi() + ".");
        }
        catch (GecersizVeriHatasi ex) {
            hataliAlaniIsaretle(ex.getAlanAdi());
            hataGoster(ex.getMessage() + ".");
        }
        catch (YetkisizIslemHatasi ex) {
            hataGoster(ex.getMessage() + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            // Çekirdek eklemeyi geri sardı; tablo yeniden okunur, form olduğu gibi kalır.
            tabloyuDoldur();
            kayitHatasiGoster(ex);
        }
    }

    /**
     * AKIŞ: "Temizle" düğmesine basılınca
     *   1) bütün alanlar boşaltılır, rol "Doktor"a döner,
     *   2) sonuç mesajı silinir.
     * FXML'deki onAction="#onTemizleClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onTemizleClick() {
        formuTemizle();
        mesajTemizle();
    }

    /** Esc formu temizler ("Temizle" düğmesiyle aynı iş). */
    @Override
    public void escTusunaBasildi() {
        onTemizleClick();
    }

    /**
     * @return F1 penceresinde gösterilecek metin
     */
    @Override
    public String yardimMetni() {
        return "Personel ekranı yalnızca yönetici yetkisi olan personele açıktır. Tabloda bütün çalışanlar, rolleri "
                + "ve görevleri görünür; şifreler hiçbir yerde görünmez (yalnızca tuzlu özetleri saklanır).\n\n"
                + "Yeni personel için rolü seçin, alanları doldurun ve Enter'a ya da \"Ekle\"ye basın. Kullanıcı adı, "
                + "sicil no ve T.C. kimlik no başka bir personelde olmamalıdır. Verilen ilk şifreyi kişi menüdeki "
                + "\"Şifre değiştir\" ile kendisi değiştirir. Esc formu temizler.";
    }

    /**
     * Rapor görüntüsü için: uydurma bilgilerle bir hemşire eklenir; tabloda üç rolün yanında
     * dördüncü satır ve formun altında başarı mesajı görünür.
     */
    @Override
    public void ekranGoruntusuIcinHazirla() {
        rolSecimi.getSelectionModel().select(ROL_HEMSIRE);
        ozelAlaniGoster();
        ad.setText("Deniz");
        soyad.setText("Kara");
        // Uydurma numara: ilk dokuz hane elle seçildi, denetim haneleri hesaplatıldı. Yalnızca ekran
        // görüntüsü kipinde çalışır; OrnekVeriUretici iş kuralı değil, örnek veri aracıdır (bkz.
        // OrnekVeriDenetleyici'deki NEDEN).
        tcNo.setText(OrnekVeriUretici.tcNoTamamla("440000003"));
        sicilNo.setText("H-002");
        kullaniciAdi.setText("deniz");
        sifre.setText("1234");
        triyajEgitimi.setSelected(true);
        onEkleClick();
    }

    // ================================================================== yardımcı metotlar

    /**
     * Personel listesini çekirdekten alıp tabloya koyar.
     */
    private void tabloyuDoldur() {
        try {
            ArrayList<Personel> liste = getYonetim().getPersonelListesi();
            personelTablosu.getItems().setAll(liste);
            personelSayisi.setText(liste.size() + " çalışan");
        }
        catch (YetkisizIslemHatasi ex) {
            personelTablosu.getItems().clear();
            personelSayisi.setText("");
            hataGoster(ex.getMessage() + ".");
        }
    }

    /**
     * Formdaki bilgilerle seçilen rolün nesnesini oluşturur.
     *
     * @return yeni Doktor, Hemsire ya da KayitGorevlisi (Personel türünden)
     * @throws GecersizVeriHatasi bir alan kurala uymuyorsa ya da banko no sayı değilse
     */
    private Personel personelOlustur() throws GecersizVeriHatasi {
        int rol = rolSecimi.getSelectionModel().getSelectedIndex();
        String tc = tcNo.getText().trim();
        String sicil = sicilNo.getText().trim();
        String kullanici = kullaniciAdi.getText().trim();
        if (rol == ROL_HEMSIRE) {
            return new Hemsire(tc, ad.getText(), soyad.getText(), sicil, kullanici, sifre.getText(),
                    triyajEgitimi.isSelected());
        }
        if (rol == ROL_KAYIT) {
            // Java, yapıcıyı çalıştırmadan ÖNCE argümanları soldan sağa hesaplar; bankoNoOku()
            // da bu sırada çağrılır. Bu yüzden banko no sayı değilse bu hata, öbür alanların
            // hatalarından önce bildirilir.
            return new KayitGorevlisi(tc, ad.getText(), soyad.getText(), sicil, kullanici, sifre.getText(),
                    bankoNoOku());
        }
        return new Doktor(tc, ad.getText(), soyad.getText(), sicil, kullanici, sifre.getText(), uzmanlik.getText());
    }

    /**
     * Banko numarası alanını sayıya çevirir.
     *
     * @return 1 ya da daha büyük banko numarası
     * @throws GecersizVeriHatasi alan boşsa, tam sayı değilse ya da 1'den küçükse
     */
    private int bankoNoOku() throws GecersizVeriHatasi {
        String metin = bankoNo.getText().trim();
        int numara;
        try {
            numara = Integer.parseInt(metin);
        }
        catch (NumberFormatException ex) {
            // Java'nın istisnası, alan adını taşıyan kendi istisnamıza çevrilir (NYP_4 s.5-8).
            throw new GecersizVeriHatasi("Banko no", metin, "tam sayı olmalı (ör. 2)");
        }
        // KayitGorevlisi.setBankoNo 1'den küçük değeri kontrolsüz istisnayla reddeder; kullanıcı
        // girdisi olduğu için burada önceden denetlenip alan adıyla bildirilir.
        if (numara < 1) {
            throw new GecersizVeriHatasi("Banko no", metin, "1 ya da daha büyük olmalı");
        }
        return numara;
    }

    /**
     * Seçilen role ait özel alanı gösterir, öbür ikisini gizler.
     */
    private void ozelAlaniGoster() {
        int rol = rolSecimi.getSelectionModel().getSelectedIndex();
        boolean doktor = rol == ROL_DOKTOR;
        boolean hemsire = rol == ROL_HEMSIRE;
        boolean kayit = rol == ROL_KAYIT;
        uzmanlik.setVisible(doktor);
        uzmanlik.setManaged(doktor);
        triyajEgitimi.setVisible(hemsire);
        triyajEgitimi.setManaged(hemsire);
        bankoNo.setVisible(kayit);
        bankoNo.setManaged(kayit);
        if (doktor) {
            ozelAlanAdi.setText("Uzmanlık");
        }
        else if (hemsire) {
            ozelAlanAdi.setText("Triyaj");
        }
        else {
            ozelAlanAdi.setText("Banko no");
        }
    }

    /** Bütün form alanlarını boşaltır; rol "Doktor"a, uzmanlık "Acil Tıp"a döner. */
    private void formuTemizle() {
        isaretleriKaldir();
        ad.clear();
        soyad.clear();
        tcNo.clear();
        sicilNo.clear();
        kullaniciAdi.clear();
        sifre.clear();
        uzmanlik.setText("Acil Tıp");
        triyajEgitimi.setSelected(true);
        bankoNo.clear();
        yonetici.setSelected(false);
        rolSecimi.getSelectionModel().select(ROL_DOKTOR);
        ozelAlaniGoster();
    }

    /**
     * Çekirdeğin bildirdiği alan adına göre formdaki alanı kırmızı çerçeveyle işaretler.
     * Adlar model sınıflarındaki GecersizVeriHatasi çağrılarında yazılanlardır.
     *
     * @param alanAdi GecersizVeriHatasi.getAlanAdi() değeri
     */
    private void hataliAlaniIsaretle(String alanAdi) {
        String[] adlar = {"T.C. kimlik no", "Ad", "Soyad", "Sicil no", "Kullanıcı adı", "Şifre", "Uzmanlık", "Banko no"};
        Control[] alanlar = {tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre, uzmanlik, bankoNo};
        for (int i = 0; i < adlar.length; i++) {
            if (adlar[i].equals(alanAdi)) {
                alanIsaretle(alanlar[i], true);
                // İmleç yanlış alana gider (geri bildirim kuralı, EkranDenetleyici).
                alanlar[i].requestFocus();
            }
        }
    }

    /** Formdaki bütün kırmızı çerçeveleri kaldırır. */
    private void isaretleriKaldir() {
        Control[] alanlar = {tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre, uzmanlik, bankoNo};
        for (int i = 0; i < alanlar.length; i++) {
            alanIsaretle(alanlar[i], false);
        }
    }

    /**
     * Bir personelin verilen sütundaki metnini hazırlar.
     * static: nesne alanı kullanmaz; yalnızca parametrelerine bakar.
     *
     * @param personel satırdaki personel (gerçek sınıfı Doktor, Hemsire ya da KayitGorevlisi)
     * @param sutun    SUTUN_ ile başlayan sabitlerden biri
     * @return hücrede yazacak metin
     */
    private static String hucreMetni(Personel personel, int sutun) {
        switch (sutun) {
            case SUTUN_ROL:
                // Dinamik bağlama: rolAdi() her alt sınıfta ayrı yazılmıştır.
                if (personel.isYonetici()) {
                    return personel.rolAdi() + " · yönetici";
                }
                return personel.rolAdi();
            case SUTUN_AD_SOYAD:
                return personel.getAdSoyad();
            case SUTUN_SICIL:
                return personel.getSicilNo();
            case SUTUN_KULLANICI:
                return personel.getKullaniciAdi();
            case SUTUN_OZEL:
                return ozelBilgi(personel);
            case SUTUN_GOREV:
                // Çok biçimlilik: aynı çağrı doktorda, hemşirede ve kayıt görevlisinde farklı cümle verir.
                return personel.gorevTanimi();
            default:
                return "";
        }
    }

    /**
     * Role özgü bilgiyi verir. Bu bilgiler Personel'de değil alt sınıflarda tanımlıdır;
     * bu yüzden nesnenin gerçek sınıfı instanceof ile sınanır, sonra o sınıfa dönüştürülür.
     * Sınamadan dönüştürmek, sınıf tutmazsa ClassCastException atardı (Slide02 s.34-36, s.37).
     *
     * @param personel bilgisi istenen personel
     * @return ör. "Uzmanlık: Acil Tıp", "Triyaj eğitimi var", "Banko 1"
     */
    private static String ozelBilgi(Personel personel) {
        if (personel instanceof Doktor) {
            Doktor doktor = (Doktor) personel;
            return "Uzmanlık: " + doktor.getUzmanlik();
        }
        else if (personel instanceof Hemsire) {
            Hemsire hemsire = (Hemsire) personel;
            if (hemsire.isTriyajYetkisi()) {
                return "Triyaj eğitimi var";
            }
            return "Triyaj eğitimi yok";
        }
        else if (personel instanceof KayitGorevlisi) {
            KayitGorevlisi gorevli = (KayitGorevlisi) personel;
            return "Banko " + gorevli.getBankoNo();
        }
        return "";
    }

    // ================================================================== iç sınıf

    /*
     * İÇ SINIF: Tablonun bir sütunu için hücre değerini verir (BeklemeDenetleyici'deki
     * HucreDegeri'nin personel tablosu için olanı). TableView her satır için call metodunu
     * çağırır ve o satırdaki Personel nesnesini parametre olarak verir.
     * Slayttaki iç sınıf gibi (Slide05 s.18-22) static değildir: nesnesi, onu oluşturan
     * PersonelDenetleyici nesnesine bağlıdır.
     * SLAYT DIŞI: Callback arayüzü ve CellDataFeatures; TableView'in hücre değerini sorma biçimi.
     */
    private class HucreDegeri
            implements Callback<TableColumn.CellDataFeatures<Personel, String>, ObservableValue<String>> {

        /** Bu nesnenin metnini verdiği sütun (SUTUN_ sabitlerinden biri). */
        private int sutun;

        /**
         * @param sutun metni verilecek sütunun numarası
         */
        HucreDegeri(int sutun) {
            this.sutun = sutun;
        }

        /**
         * Arayüzün tek metodu: satırdaki personelin bu sütundaki metnini verir.
         *
         * @param hucre tablonun verdiği bilgi; getValue() satırdaki Personel nesnesidir
         * @return hücrede gösterilecek metin, TableView'in beklediği türde sarılmış
         */
        @Override
        public ObservableValue<String> call(TableColumn.CellDataFeatures<Personel, String> hucre) {
            return new SimpleStringProperty(hucreMetni(hucre.getValue(), sutun));
        }
    }
}
