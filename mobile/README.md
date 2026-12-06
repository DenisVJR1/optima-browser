# Optima Browser — Mobile (Android)

Мобільний порт Optima Browser: нативний Android-застосунок на базі системного WebView.
Жодних зовнішніх залежностей і Gradle — збірка виконується напряму інструментами Android SDK.

## Можливості (порт з десктопної версії)

- **Блокування реклами й трекерів** — понад 130 доменів на рівні engine (`shouldInterceptRequest`), з лічильником заблокованих запитів і перемикачем.
- **Примусовий HTTPS** — HTTP-запити автоматично підвищуються до HTTPS (окрім localhost/локальних адрес); cleartext-трафік заборонено в маніфесті.
- **12 пошукових систем** — Bing, Google, DuckDuckGo, Ecosia, Brave, Qwant, Startpage, Yahoo, Mojeek, Wikipedia (UA), YouTube, GitHub; підтримка префіксів: `g`, `b`, `ddg`, `e`, `br`, `qw`, `sp`, `yh`, `mj`, `w`, `y`, `gh`.
- **Liquid glass стартова сторінка** — анімований фон, плитки пошукових систем, нещодавні сайти, лічильник блокувань.
- **Вкладки** — перемикач вкладок, відновлення попередньої сесії.
- **Закладки, історія, завантаження** через DownloadManager.
- **Темний режим** — force dark для сторінок (algorithmic darkening на API 33+).
- **Приватність** — відключені геолокація, доступ до файлів/контенту; очищення cookies, кешу, WebStorage.

## Складання APK

Потрібні JDK 17+, Android SDK (`build-tools;34.0.0`, `platforms;android-34`):

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./build_apk.sh
```

Готовий APK: `releases/OptimaBrowser-mobile-v1.0.apk` (32 KB, підписаний схемами v2+v3, minSdk 24 → Android 7.0+).

## Встановлення

Скопіюйте APK на телефон і відкрийте його (дозвольте встановлення з невідомих джерел).

## Структура

```
mobile/
├── AndroidManifest.xml
├── assets/start.html          # стартова сторінка (liquid glass)
├── java/com/optima/browser/mobile/
│   ├── MainActivity.java      # UI, вкладки, WebView, налаштування
│   ├── AdBlocker.java         # блоклист доменів
│   ├── Engines.java           # пошукові системи і префікси
│   └── Store.java             # SharedPreferences-сховище (історія, закладки, налаштування)
├── res/                       # тема, кольори, іконка
├── build_apk.sh               # збірка без Gradle (aapt2 → javac → d8 → apksigner)
└── releases/                  # готовий APK
```
