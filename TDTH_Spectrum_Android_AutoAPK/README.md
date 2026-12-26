# TDTH Spektrum Android Uygulamasi

AFAD TDTH (`https://tdth.afad.gov.tr/api/spectrum`) servisinden enlem, boylam, yerel zemin sinifi (`ZA`-`ZE`) ve deprem yer hareketi duzeyi (`DD1`-`DD4`) ile TBDY 2018 depremsellik parametrelerini ve yatay elastik tasarim spektrumunu ceken Android uygulamasi.

## Android Studio Olmadan APK Alma (GitHub Actions)
1. GitHub'da yeni bir repo olusturun.
2. Bu klasorun icindeki tum dosyalari (`.github` klasoru dahil) repoya yukleyin.
3. Reponun ust menusunden **Actions** sekmesine girin.
4. **Build Android APK** is akisinin bitmesini bekleyin (~2 dakika).
5. Biten isleme tiklayip alt kisimdaki **Artifacts** bolumunden **TDTH-Spektrum-APK** dosyasini indirin.
6. Inen ZIP icindeki `app-debug.apk` dosyasini telefonunuza atip kurun.
