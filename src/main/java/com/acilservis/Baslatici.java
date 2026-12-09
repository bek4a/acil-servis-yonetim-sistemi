package com.acilservis;

import com.acilservis.konsol.KonsolMenu;
import com.acilservis.pano.BeklemePanosu;

/*
 * DOSYA  : Baslatici.java
 * GÖREVİ : Tek dosyalık sürümün (acil-servis-...-tek.jar) giriş noktasıdır. İlk komut
 *          satırı argümanına bakar ve üç arayüzden birini açar:
 *            1) Argüman yok (ya da tanınmayan bir argüman): JavaFX uygulaması.
 *                 java -jar acil-servis-0.1.0-tek.jar
 *               "sunum": JavaFX uygulaması SUNUM KİPİNDE; gerçek "veri" klasörü yerine her
 *               açılışta yeni bir geçici klasör, sabit sunum verisiyle doldurulur ve kapanışta
 *               silinir (ayrıntı AcilServisUygulamasi'nın başında). -Dsunum=true da aynısını yapar.
 *                 java -jar acil-servis-0.1.0-tek.jar sunum
 *            2) "pano": Swing ile yazılmış bekleme salonu panosu.
 *                 java -jar acil-servis-0.1.0-tek.jar pano                 (normal kip, "veri" klasörü)
 *                 java -jar acil-servis-0.1.0-tek.jar pano D:\acil\veri    (normal kip, başka klasör)
 *                 java -jar acil-servis-0.1.0-tek.jar pano tanitim         (tanıtım kipi, geçici klasör)
 *                 java -jar acil-servis-0.1.0-tek.jar pano tanitim /files/acil-veri
 *            3) "konsol": metin menülü sürüm.
 *                 java -jar acil-servis-0.1.0-tek.jar konsol [veri-klasörü]
 *          "pano" ve "konsol"dan sonraki argümanlar olduğu gibi o arayüze verilir; JavaFX
 *          uygulamasına bütün argümanlar ("sunum" dahil) olduğu gibi verilir.
 *          IntelliJ'de argüman, Run -> Edit Configurations -> Program arguments alanına yazılır.
 * NEDEN  : JAR dosyasının ana sınıfı doğrudan Application'dan türeyen bir sınıf
 *          olursa Java, JavaFX'i "modül" olarak arar ve tek JAR içinde bulamayınca
 *          "JavaFX runtime components are missing" hatası verir. Araya Application'dan
 *          türemeyen bu küçük sınıf konunca o denetim yapılmaz ve uygulama açılır.
 * KAVRAM : Karar yapıları (if-else) ve dizi -> args dizisinin ilk elemanına bakılır;
 *          kalan argümanlar for döngüsüyle yeni bir diziye kopyalanır   NYP-hafta1 s.11-12, NYP_Hafta3.1 s.6
 * KAVRAM : static metot çağırma -> her arayüzün main metodu sınıf adıyla çağrılır  Slide01 s.41-43
 * İLİŞKİ : AcilServisUygulamasi (JavaFX), BeklemePanosu (Swing panosu), KonsolMenu (konsol)
 */
public class Baslatici {

    /** Bekleme panosunu açan ilk argüman. */
    public static final String PANO = "pano";
    /** Konsol menüsünü açan ilk argüman. */
    public static final String KONSOL = "konsol";
    /**
     * JavaFX uygulamasını sunum kipinde açan argüman; AcilServisUygulamasi.SUNUM ile aynıdır ve
     * argümana uygulama kendisi bakar (burada yalnızca belgelemek için durur).
     */
    public static final String SUNUM = "sunum";

    /**
     * Programın başladığı yer: ilk argümana göre işi bir arayüze devreder.
     *
     * @param args komut satırı argümanları (bkz. dosya başındaki açıklama)
     */
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals(PANO)) {
            BeklemePanosu.main(kalanArgumanlar(args));
        }
        else if (args.length > 0 && args[0].equals(KONSOL)) {
            KonsolMenu.main(kalanArgumanlar(args));
        }
        else {
            // "sunum" argümanı da buraya düşer; uygulama getParameters() ile kendisi okur.
            AcilServisUygulamasi.main(args);
        }
    }

    /**
     * İlk argümanı ("pano" ya da "konsol") atıp kalanları yeni bir diziye kopyalar.
     *
     * @param args komut satırı argümanları (en az bir eleman)
     * @return ilk eleman dışındaki argümanlar; başka argüman yoksa boş dizi
     */
    private static String[] kalanArgumanlar(String[] args) {
        String[] kalan = new String[args.length - 1];
        for (int i = 1; i < args.length; i++) {
            kalan[i - 1] = args[i];
        }
        return kalan;
    }
}
