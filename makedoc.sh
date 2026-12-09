#!/bin/sh
# Erzeugt die Javadoc von jltk im Ordner doc/ und das Archiv doc.zip.
# Aufruf: ./makedoc.sh [Pfad zum lib-Ordner eines JavaFX-SDK]
# Ohne Angabe wird ~/javafx-sdk/lib verwendet. JavaFX-SDK: https://openjfx.io
FX="${1:-$HOME/javafx-sdk/lib}"
cd "$(dirname "$0")" || exit 1
rm -rf doc doc.zip
javadoc -public -author -version -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 \
  --module-path "$FX" --add-modules javafx.controls,javafx.media,javafx.swing \
  -windowtitle "jltk (java learning toolkit)" -doctitle "jltk &ndash; java learning toolkit" \
  -overview overview.html -sourcepath . \
  -link https://openjfx.io/javadoc/21/ \
  -link https://docs.oracle.com/en/java/javase/21/docs/api/ \
  -d doc $(find jltk -name "*.java" -not -path "jltk/testing/*") || exit 1
zip -qr doc.zip doc
echo "Javadoc erzeugt: doc/index.html und doc.zip"
