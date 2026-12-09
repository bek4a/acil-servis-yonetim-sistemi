#!/usr/bin/env bash
# =============================================================================
# pano-jar-uret.sh
#
# GÖREVİ : Projenin web sitesindeki canlı bekleme panosu (docs/pano.html) için
#          docs/pano/acil-pano.jar dosyasını üretir. JAR yalnızca panonun
#          ihtiyaç duyduğu paketleri içerir:
#            com.acilservis.model, istisna, veri, triyaj, yonetim, pano
#          ve panonun kullandığı yazı tiplerini (Hind, Overpass Mono) lisans
#          metinleriyle birlikte. JavaFX, konsol menüsü ve öbür paketler girmez;
#          JAR'ın ana sınıfı com.acilservis.pano.BeklemePanosu'dur.
#
# NEDEN  : Tarayıcıda Java'yı çalıştıran CheerpJ, Swing'i çalıştırır ama JavaFX'i
#          çalıştıramaz. Bu yüzden sitede yalnızca Swing ile yazılmış pano çalışır.
#          Sınıflar Java 17 için derlenir (--release 17); sayfa CheerpJ'yi
#          "version: 17" ile başlatır.
#
# GEREKEN: JDK 17 ya da daha yeni (javac ve jar komutları). Maven gerekmez.
#
# KULLANIM (deponun herhangi bir yerinden):
#            bash araclar/pano-jar-uret.sh
#          İsteğe bağlı ilk argüman: derleme için kullanılacak çalışma klasörü.
#          Bu klasör ya henüz olmamalı ya da boş olmalı; içinde dosya olan bir
#          klasör verilirse betik hiçbir şeye dokunmadan hata verip çıkar (yanlışlıkla
#          verilen bir klasörün içi silinmesin diye). Verilen klasör iş bitince
#          silinmez; derlenen sınıflar incelemek için içinde kalır.
#          Argüman verilmezse sistemin geçici klasöründe yeni bir klasör açılır ve iş
#          bitince silinir.
#            bash araclar/pano-jar-uret.sh /tmp/pano-derleme
#
# ÇIKTI  : docs/pano/acil-pano.jar
#          Denemek için (masaüstünde):
#            java -jar docs/pano/acil-pano.jar tanitim
#
# Windows'taki eşi: araclar\pano-jar-uret.bat
# =============================================================================
set -euo pipefail

BETIK_KLASORU="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPO="$(cd "$BETIK_KLASORU/.." && pwd)"
KAYNAK="$DEPO/src/main/java"
KAYNAKLAR="$DEPO/src/main/resources"
FONT_YOLU="com/acilservis/arayuz/fontlar"
CIKTI_KLASORU="$DEPO/docs/pano"
CIKTI="$CIKTI_KLASORU/acil-pano.jar"
ANA_SINIF="com.acilservis.pano.BeklemePanosu"
PAKETLER="model istisna veri triyaj yonetim pano"

for komut in javac jar; do
    if ! command -v "$komut" >/dev/null 2>&1; then
        echo "HATA: '$komut' bulunamadı. JDK 17 ya da daha yenisini kurun (yalnızca JRE yetmez)." >&2
        exit 1
    fi
done

if [ "$#" -ge 1 ]; then
    CALISMA="$1"
    if [ -e "$CALISMA" ] && [ ! -d "$CALISMA" ]; then
        echo "HATA: '$CALISMA' bir klasör değil." >&2
        exit 1
    fi
    if [ -d "$CALISMA" ] && [ -n "$(ls -A "$CALISMA")" ]; then
        echo "HATA: '$CALISMA' klasörü boş değil. Olmayan ya da boş bir klasör verin;" >&2
        echo "      betik dolu bir klasörün içini silmez." >&2
        exit 1
    fi
    mkdir -p "$CALISMA"
    SIL=0
else
    CALISMA="$(mktemp -d)"
    SIL=1
fi
temizle() {
    if [ "$SIL" -eq 1 ]; then
        rm -rf "$CALISMA"
    fi
}
trap temizle EXIT

SINIFLAR="$CALISMA/siniflar"
mkdir -p "$SINIFLAR/$FONT_YOLU"

# 1) Kaynak dosyalarının listesi
: > "$CALISMA/kaynaklar.txt"
for paket in $PAKETLER; do
    klasor="$KAYNAK/com/acilservis/$paket"
    if [ ! -d "$klasor" ]; then
        echo "HATA: paket klasörü yok: $klasor" >&2
        exit 1
    fi
    find "$klasor" -name '*.java' >> "$CALISMA/kaynaklar.txt"
done
echo "Derlenecek kaynak dosyası: $(wc -l < "$CALISMA/kaynaklar.txt")"

# 2) Derleme (Java 17 için)
javac --release 17 -encoding UTF-8 -nowarn -d "$SINIFLAR" @"$CALISMA/kaynaklar.txt"

# 3) Yazı tipleri ve lisans metinleri
for dosya in Hind-Regular.ttf Hind-Bold.ttf OverpassMono-Regular.ttf Hind-OFL.txt OverpassMono-OFL.txt; do
    cp "$KAYNAKLAR/$FONT_YOLU/$dosya" "$SINIFLAR/$FONT_YOLU/"
done

# 4) JAR (ana sınıf: bekleme panosu)
mkdir -p "$CIKTI_KLASORU"
rm -f "$CIKTI"
jar --create --file "$CIKTI" --main-class "$ANA_SINIF" -C "$SINIFLAR" .

echo "Tamam: $CIKTI ($(wc -c < "$CIKTI") bayt)"
echo "Masaüstünde denemek için: java -jar \"$CIKTI\" tanitim"
