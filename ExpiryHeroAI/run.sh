#!/bin/sh
# Compile and run ExpiryHero AI (needs JDK 17+). Run from this folder.
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac --release 17 -encoding UTF-8 -d out -sourcepath src src/expiryhero/main/Main.java || exit 1
# copy non-Java resources (language files, donation directory)
(cd src && find . -type f ! -name '*.java' | while read -r f; do
  mkdir -p "../out/$(dirname "$f")"; cp "$f" "../out/$f"; done)
java -cp out expiryhero.main.Main
