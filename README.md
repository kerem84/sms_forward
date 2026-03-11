# SMS Forward

Android SMS yönlendirme uygulaması. Gelen SMS'leri kurallara göre filtreleyip Gmail üzerinden e-posta olarak iletir.
<img width="374" height="791" alt="image" src="https://github.com/user-attachments/assets/10f341d6-f3eb-4c50-bcf5-333f59d26ab9" />


## Özellikler

- **SMS Yakalama** — Gelen SMS'leri arka planda dinler
- **Kural Tabanlı Filtreleme** — Gönderen adı/numara ve içerik bazlı regex filtreleme
- **Gmail API (OAuth2)** — Şifresiz, Google hesabı ile güvenli e-posta gönderimi
- **SMTP Desteği** — Alternatif olarak herhangi bir SMTP sunucu ile gönderim
- **Otomatik Yeniden Deneme** — Başarısız gönderimler WorkManager ile 5 kez yeniden denenir
- **Mesaj Logları** — Tüm yakalanan ve yönlendirilen mesajların detaylı kaydı
- **Foreground Servis** — Arka planda kesintisiz çalışma

## Teknik Mimari

- **Kotlin** + **Jetpack Compose** (Material Design 3)
- **MVVM** + Clean Architecture
- **Hilt** — Dependency Injection
- **Room** — Yerel veritabanı
- **WorkManager** — Arka plan görev yönetimi
- **EncryptedSharedPreferences** — Güvenli veri saklama
- **Google Play Services Auth** — Gmail OAuth2

## Kurulum

### Gereksinimler
- Android Studio (Arctic Fox+)
- JDK 17
- Android SDK 35
- Min SDK 26 (Android 8.0)

### Build
```bash
./gradlew assembleDebug
```

### Gmail API Kurulumu
1. [Google Cloud Console](https://console.cloud.google.com) üzerinde proje oluşturun
2. Gmail API'yi etkinleştirin
3. OAuth Consent Screen ayarlayın (External, test mode)
4. Android OAuth Client ID oluşturun:
   - Package: `com.smsforward`
   - SHA-1: Debug keystore fingerprint (`keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android`)
5. Uygulamada SMTP ayarları > Gmail API > Google ile Giriş Yap

## Kullanım

1. Uygulamayı açın ve SMS/bildirim izinlerini verin
2. Gmail API veya SMTP ayarlarını yapılandırın
3. Yönlendirme kuralı oluşturun (gönderen filtresi, alıcı e-posta)
4. Dashboard'dan servisi aktif edin
5. Gelen SMS'ler otomatik olarak e-posta ile iletilecektir

## Proje Yapısı

```
app/src/main/java/com/smsforward/
├── data/
│   ├── local/          # Room DB, Entity, DAO
│   └── repository/     # Repository + GmailAuthManager
├── di/                 # Hilt modülleri
├── domain/usecase/     # İş mantığı
├── service/            # SmsReceiver, EmailWorker, ForegroundService
└── ui/
    ├── dashboard/      # Ana ekran
    ├── rules/          # Kural yönetimi
    ├── smtp/           # E-posta ayarları
    ├── logs/           # Mesaj logları
    ├── settings/       # İzinler ve ayarlar
    ├── components/     # Ortak UI bileşenleri
    ├── navigation/     # Compose Navigation
    └── theme/          # Material3 tema
```

## Lisans

MIT
