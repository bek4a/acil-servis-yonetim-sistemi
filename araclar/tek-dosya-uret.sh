#!/usr/bin/env bash
# =============================================================================
# tek-dosya-uret.sh
#
# GÖREVİ : Projenin tek dosyalık, çift tıklamayla açılan sürümünü üretir ve web
#          sitesinin indirme bağlantısının gösterdiği yere kopyalar:
#            1) Maven'ı "tekdosya" profiliyle çalıştırır (pom.xml):
#                 target/acil-servis-0.1.0-tek.jar
#            2) bu dosyayı docs/indir/acil-servis.jar adıyla kopyalar.
#          JAR, JavaFX'in Windows, Linux ve macOS (Apple Silicon) kitaplıklarını içinde
#          taşır; ana sınıfı com.acilservis.Baslatici'dir. Aynı dosya JavaFX uygulamasını,
#          "sunum", "konsol" ve "pano" argümanlarıyla da öbür kipleri açar.
#
# NEDEN  : Sitedeki indirme düğmesi her zaman docs/indir/acil-servis.jar dosyasını
#          gösterir; sürüm numarası dosya adında olmasın diye kopya kısa adla yazılır.
#
# GEREKEN: JDK 17 ya da daha yeni. Maven kurulu olması gerekmez; deponun kendi
#          Maven sarmalayıcısı (mvnw) kullanılır. İlk çalıştırmada internet gerekir
#          (Maven ve JavaFX kitaplıkları indirilir).
#
# KULLANIM (deponun herhangi bir yerinden):
#            bash araclar/tek-dosya-uret.sh
#
# ÇIKTI  : target/acil-servis-0.1.0-tek.jar ve docs/indir/acil-servis.jar
#          Denemek için:
#            java -jar docs/indir/acil-servis.jar sunum
#
# Windows'taki eşi: araclar\tek-dosya-uret.bat
# =============================================================================
set -euo pipefail

BETIK_KLASORU="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DEPO="$(cd "$BETIK_KLASORU/.." && pwd)"
KAYNAK_JAR="$DEPO/target/acil-servis-0.1.0-tek.jar"
CIKTI_KLASORU="$DEPO/docs/indir"
CIKTI="$CIKTI_KLASORU/acil-servis.jar"

if ! command -v java >/dev/null 2>&1; then
    echo "HATA: 'java' bulunamadı. JDK 17 ya da daha yenisini kurun." >&2
    exit 1
fi

cd "$DEPO"
# Eski tek dosya kalmasın: üretim başarısız olursa eski dosya yanlışlıkla kopyalanmaz.
rm -f "$KAYNAK_JAR"
sh ./mvnw -q -B -Ptekdosya package

if [ ! -f "$KAYNAK_JAR" ]; then
    echo "HATA: $KAYNAK_JAR üretilmedi." >&2
    exit 1
fi

mkdir -p "$CIKTI_KLASORU"
cp "$KAYNAK_JAR" "$CIKTI"
echo "Tamam: $CIKTI ($(wc -c < "$CIKTI") bayt)"
echo "Denemek için: java -jar \"$CIKTI\" sunum"
