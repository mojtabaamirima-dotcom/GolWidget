# Gold Widget - قیمت طلا

<div dir="rtl">

## 📱 ویجت قیمت لحظه‌ای طلای 18 عیار

یک ویجت اندروید ساده و شفاف برای نمایش قیمت لحظه‌ای طلای 18 عیار از سایت ماتیسا.

### ✨ ویژگی‌ها

- 💰 نمایش قیمت به صورت ساده: **24/339** (به جای 24,339,000)
- 🟢 سبز = قیمت بالا رفته
- 🔴 قرمز = قیمت پایین اومده
- ⚪ سفید = بدون تغییر
- 🔄 بروزرسانی خودکار هر 30 ثانیه
- 👆 کلیک = بروزرسانی فوری
- 🎨 بک‌گراند شفاف
- 📊 منبع: matisagoldgallery.com

### 📥 نصب

#### روش 1: دانلود APK آماده
1. برو به [Releases](../../releases)
2. آخرین نسخه رو دانلود کن
3. نصب کن و ویجت رو به صفحه اصلی اضافه کن

#### روش 2: Build با GitHub Actions
فایل `.github/workflows/build.yml` وجود داره که خودکار APK رو می‌سازه.

هر بار که کد رو push کنی، GitHub Actions خودکار:
- پروژه رو build می‌کنه
- APK رو در Artifacts ذخیره می‌کنه
- یک Release جدید می‌سازه

#### روش 3: Build با Android Studio
```bash
git clone https://github.com/YOUR_USERNAME/GoldWidget.git
cd GoldWidget
./gradlew assembleDebug
```

فایل APK در: `app/build/outputs/apk/debug/app-debug.apk`

### 🛠️ تنظیمات

- **زمان بروزرسانی**: `app/src/main/java/com/matisa/goldwidget/UpdateWorker.kt` (خط 32)
- **رنگ‌ها**: `app/src/main/java/com/matisa/goldwidget/GoldWidgetProvider.kt` (خط 68-70)
- **سایز فونت**: `app/src/main/res/layout/widget_layout.xml` (خط 11)
- **منبع داده**: `app/src/main/java/com/matisa/goldwidget/PriceFetcher.kt` (خط 12)

### 📋 نیازمندی‌ها

- Android 8.0 (API 26) یا بالاتر
- دسترسی اینترنت

### 🔧 ساخته شده با

- Kotlin
- WorkManager (بروزرسانی پس‌زمینه)
- OkHttp (درخواست HTTP)
- Jsoup (پارس HTML)
- Coroutines (عملیات async)

### 📄 مجوز

MIT License

### 🤝 مشارکت

Pull Request‌ها و Issue‌ها خوش‌آمدید!

---

## English

A simple, transparent Android widget that displays real-time 18-karat gold price in Iranian Tomans.

### Features

- Simple price display: **24/339** (instead of 24,339,000)
- Color-coded: 🟢 Green (up) | 🔴 Red (down) | ⚪ White (neutral)
- Auto-refresh every 30 seconds
- Tap to refresh manually
- Transparent background
- Source: matisagoldgallery.com

### Quick Start

1. Download the latest APK from [Releases](../../releases)
2. Install on your device
3. Add widget to home screen
4. Done!

### Tech Stack

Kotlin • WorkManager • OkHttp • Jsoup • Coroutines

</div>
