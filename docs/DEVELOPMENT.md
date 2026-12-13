# Derleme ve doğrulama

## Yeni bir Windows bilgisayarında

1. [JDK 17](https://aws.amazon.com/corretto/) kur ve JAVA_HOME değişkenini JDK klasörüne ayarla.
2. [Android SDK](https://developer.android.com/studio) içinde platformlar arasından Android 35, Build Tools 35.0.0 ve Platform Tools paketlerini kur. ANDROID_HOME değişkenini SDK köküne ayarla.
3. Aşağıdaki komutları PowerShell'de çalıştır. Android Studio ve Gradle derleme için zorunlu değildir.

```powershell
git clone https://github.com/yigitacarli/edge-lab.git
Set-Location edge-lab
.\scripts\test.ps1
.\scripts\build.ps1
```

Yalnızca karar testleri için JDK yeterlidir. Betik çalıştırma engelliyse imzasız yerel betikler için süreç düzeyinde `powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File scripts/test.ps1` kullanılabilir.

Taşınabilir araçlarla çalışan ilk bilgisayarda `.local/tools.path` tek satırda JDK, Android platformu, Build Tools ve ADB'nin bulunduğu klasörü gösterir. Bu klasörde beklenen adlar sırasıyla jdk17*, android-35, android-15 ve platform-tools. Bunun yerine standart JAVA_HOME ve ANDROID_HOME düzeni kullanılabilir.

## İmza ve güncelleme

Yerel anahtar `.local/lab-debug.jks` konumundadır. İlk derlemede yoksa yeni test anahtarı üretilir. Aynı cihazda mevcut uygulamaya güncelleme yapmak için önceki anahtar gerekir. Anahtarı ayrı, güvenli bir yerde yedekle. Test imzası mağaza dağıtımı için uygun değildir. Depo, APK ve kaynak arşivi özel anahtar içermez.

## Telefon testi

Yalnızca hedef cihaz bağlı, ekran açık ve ADB yetkili olmalı. Cihaz testi SM-S937B için 1440×3120 dikey ekranda sabit koordinatlarla dokunur. Farklı çözünürlüklerde önce dokunma hedeflerini kontrol et. ADB PATH içindeyse aşağıdaki komutları kullan.

```powershell
adb devices
adb install -r build/EdgeLab.apk
.\scripts\device-test.ps1
```

İlk açılışta kamera izni gerekir. Test kamerayı açar, odak ve EV kontrollerini değiştirip sıfırlar. Galeriye kare kaydetmez. Az dokulu yüzeylerde odak kilidi başarısız olabilir. Sayısal testleri gerçek çekimden ayrı değerlendir. Geçici ölçüm derlemeleri dağıtılabilir APK içine dahil değildir.

## GitHub güncellemesi

Başlamadan önce uzak main dalını al ve yerel değişiklikleri incele. İlgili dosyaları seçerek hazırla. Test sonuçlarıyla birlikte docs/STATUS.md ve CHANGELOG.md güncelle. Yayımlama yetkisi varsa commit ve push yap, ardından yerel ve uzak commit kimliklerini karşılaştır. Dal ayrışırsa üzerine yazma. Depo herkese açıktır. Anahtarları, örnek fotoğrafları, kişisel dosyaları ve ham günlükleri hariç tut.
