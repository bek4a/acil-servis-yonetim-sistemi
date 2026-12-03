package com.acilservis;

/*
 * DOSYA  : Baslatici.java
 * GÖREVİ : Tek dosyalık sürümün (acil-servis-...-tek.jar) giriş noktasıdır.
 *          Tek işi asıl uygulama sınıfının main metodunu çağırmaktır.
 * NEDEN  : JAR dosyasının ana sınıfı doğrudan Application'dan türeyen bir sınıf
 *          olursa Java, JavaFX'i "modül" olarak arar ve tek JAR içinde bulamayınca
 *          "JavaFX runtime components are missing" hatası verir. Araya Application'dan
 *          türemeyen bu küçük sınıf konunca o denetim yapılmaz ve uygulama açılır.
 * İLİŞKİ : AcilServisUygulamasi (asıl uygulama)
 */
public class Baslatici {

    /** Programın başladığı yer: işi asıl uygulamaya devreder. */
    public static void main(String[] args) {
        AcilServisUygulamasi.main(args);
    }
}
