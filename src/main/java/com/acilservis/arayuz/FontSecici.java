package com.acilservis.arayuz;

import javafx.scene.Scene;
import javafx.scene.text.Font;

import java.io.InputStream;
import java.util.List;

/*
 * DOSYA  : FontSecici.java
 * GÖREVİ : Arayüzde kullanılacak yazı tipini seçer.
 *          1) Bilgisayarda Frutiger kuruluysa onu kullanır.
 *          2) Kurulu değilse projeye gömülü, açık lisanslı Hind yazı tipine geçer.
 *          Sayılar için her durumda eş genişlikli Overpass Mono yüklenir.
 * NEDEN  : Frutiger ücretli bir yazı tipidir; dosyasını herkese açık depoya koyamayız.
 *          Bu yüzden dosyayı dağıtmıyor, yalnızca kuruluysa kullanıyoruz.
 * KAVRAM : static metot ve static alan -> nesne oluşturmadan sınıf adıyla çağrılır
 *          (FontSecici.yukle())                                         Slide01 s.41-43
 * KAVRAM : final sınıf -> bu sınıftan alt sınıf türetilemez             Slide02 s.56
 * SLAYT DIŞI: Font.loadFont (gömülü yazı tipini yükler), Font.getFamilies (bilgisayarda kurulu
 *          ailelerin adları) ve onun döndürdüğü java.util.List türü. Yazı tipi seçmenin JavaFX'teki
 *          yolu budur; List, ArrayList'in uyguladığı arayüzdür.
 * İLİŞKİ : AcilServisUygulamasi (init içinde yukle çağırır), OlcekliKok (sahne kurulunca ve
 *          içerik değişince uygula çağırır; aile, sahnenin kök öğesine yazılır), KurulumDenetleyici
 *          (hangi ailenin seçildiğini gösterir).
 */
public final class FontSecici {

    /** Gömülü yazı tipi dosyalarının bulunduğu klasör (bu sınıfın paketine göre). */
    private static final String FONT_KLASORU = "fontlar/";

    /** Frutiger bulunamazsa kullanılacak gömülü ailenin adı. */
    private static final String YEDEK_AILE = "Hind";

    /** Seçilen ailenin adı; yukle() çalışınca dolar. Bütün uygulama için tektir, o yüzden static. */
    private static String secilenAile = YEDEK_AILE;

    /** Frutiger mi bulundu, yoksa yedek mi kullanılıyor. */
    private static boolean frutigerBulundu = false;

    /**
     * Yapıcı private: bu sınıftan nesne oluşturulmasın, yalnızca static metotları kullanılsın.
     * (private yapıcı: sınıf dışından new ile nesne oluşturulamaz, Slide01 s.47-54.)
     */
    private FontSecici() {
    }

    /**
     * Gömülü yazı tiplerini yükler ve hangi ailenin kullanılacağına karar verir.
     * Uygulama açılırken bir kez çağrılır.
     */
    public static void yukle() {
        // Gömülü dosyalar her durumda yüklenir: Frutiger varsa bile sayılar için
        // Overpass Mono gerekir, Hind de yedek olarak hazır bekler.
        dosyadanYukle("Hind-Regular.ttf");
        dosyadanYukle("Hind-Bold.ttf");
        dosyadanYukle("OverpassMono-Regular.ttf");

        // Bilgisayarda kurulu bütün yazı tipi ailelerinin adları
        List<String> kuruluAileler = Font.getFamilies();

        // Önce adı tam olarak "Frutiger" olan aranır; yoksa adı "Frutiger" ile
        // başlayan ilk aile (ör. "Frutiger LT Std") kabul edilir.
        if (kuruluAileler.contains("Frutiger")) {
            secilenAile = "Frutiger";
            frutigerBulundu = true;
        }
        else {
            for (int i = 0; i < kuruluAileler.size(); i++) {
                String aile = kuruluAileler.get(i);
                if (aile.startsWith("Frutiger") || aile.startsWith("Neue Frutiger")) {
                    secilenAile = aile;
                    frutigerBulundu = true;
                    break;
                }
            }
        }
    }

    /**
     * Seçilen yazı tipini verilen sahnenin bütün öğelerine uygular.
     *
     * @param scene yazı tipi uygulanacak sahne
     */
    public static void uygula(Scene scene) {
        // Kök öğeye verilen yazı tipi, altındaki bütün etiket ve düğmelere miras kalır.
        scene.getRoot().setStyle("-fx-font-family: '" + secilenAile + "';");
    }

    /** @return arayüzde kullanılan yazı tipi ailesinin adı */
    public static String getSecilenAile() {
        return secilenAile;
    }

    /** @return bilgisayarda Frutiger bulunduysa true */
    public static boolean isFrutigerBulundu() {
        return frutigerBulundu;
    }

    /**
     * Tek bir yazı tipi dosyasını projenin içinden okuyup JavaFX'e tanıtır.
     * Dosya bulunamazsa uygulama durmaz; sistemin kendi yazı tipi kullanılır.
     *
     * @param dosyaAdi fontlar klasöründeki dosyanın adı, ör. "Hind-Regular.ttf"
     */
    private static void dosyadanYukle(String dosyaAdi) {
        InputStream akis = FontSecici.class.getResourceAsStream(FONT_KLASORU + dosyaAdi);
        // Beklenen bir durum olduğu için istisna yerine if ile denetleniyor (Slide03 s.38-39).
        if (akis == null) {
            System.out.println("Yazı tipi dosyası bulunamadı: " + dosyaAdi);
        }
        else {
            // İkinci parametre yalnızca yükleme sırasındaki boyuttur; ekrandaki boyutu CSS belirler.
            Font yuklenen = Font.loadFont(akis, 14);
            // loadFont dosyayı okuyamazsa null döndürür; nesneyi kullanmadan önce denetlenir.
            if (yuklenen == null) {
                System.out.println("Yazı tipi dosyası okunamadı: " + dosyaAdi);
            }
            else {
                System.out.println("Yazı tipi yüklendi: " + yuklenen.getFamily() + " (" + dosyaAdi + ")");
            }
        }
    }
}
