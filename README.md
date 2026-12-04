# عکسش بده | AxeshBede

پایهٔ اپلیکیشن اندرویدی فارسی برای انتخاب و مدیریت محلی تصاویر. پردازش تصویر و مدل‌های هوش مصنوعی هنوز پیاده‌سازی نشده‌اند.

## وضعیت فعلی

- برنامهٔ Native اندروید با Kotlin و Jetpack Compose
- رابط راست‌چین با صفحه‌های خانه، انتخاب تصویر، تصاویر انتخاب‌شده، تنظیمات و درباره
- انتخاب چند تصویر با Android Photo Picker؛ بدون مجوز دسترسی گسترده به حافظه
- افزودن تصاویر بیشتر از خود گالری داخلی و نگهداری URIهای انتخاب‌شده برای استفادهٔ بعدی
- پیش‌نمایش با `ContentResolver.loadThumbnail` روی Android 10+ و نمایش خطای دسترسی جداگانه
- دکمهٔ بازگشت روشن به خانه و حفظ مسیر بازگشت سیستمی
- انتخاب تم روشن، تیره یا پیروی از تنظیم سیستم
- هیچ ارتباط شبکه‌ای، ارسال تصویر یا موتور/مدل هوش مصنوعی در این پایه وجود ندارد
- پشتیبان‌گیری خودکار Android برای داده‌های خصوصی برنامه غیرفعال است

## ابزارها و نسخه‌ها

نسخه‌ها در `gradle/libs.versions.toml` و Gradle Wrapper تثبیت شده‌اند:

- Android Gradle Plugin: `9.5.3`
- Gradle: `9.6.0`
- Kotlin: `2.2.10` (Kotlin داخلی AGP 9.5؛ کامپایلر Compose نیز هم‌نسخه است)
- Compose BOM: `2025.12.00`
- Navigation Compose: `2.9.6`
- Activity Compose: `1.13.0`
- Android SDK: `compileSdk 36`، `targetSdk 35`، `minSdk 26`
- JDK لازم برای ساخت: `17` یا بالاتر

این تنظیمات روی Android 14 (API 34) سازگار است. دستگاه TECNO Spark 30 Pro برای آزمون واقعی رابط و انتخاب‌گر لازم است.

## ساخت و آزمون

از ریشهٔ مخزن:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Android SDK Platform 36 و Android SDK Build-Tools 36.0.0 باید نصب باشند. خروجی ساخت موفق در مسیر زیر قرار می‌گیرد:

```text
app/build/outputs/apk/debug/app-debug.apk
```

برای نصب روی دستگاه متصل:

```bash
./gradlew installDebug
```

## ساختار

```text
app/
  src/main/java/com/axeshbede/app/
    core/navigation/       مسیریابی Compose
    core/storage/          ذخیرهٔ تنظیم و URI تصاویر انتخاب‌شده
    core/ui/theme/         تم روشن و تیره
    feature/about/         صفحهٔ درباره
    feature/gallery/       فهرست تصاویر انتخاب‌شده
    feature/home/          صفحهٔ خانه
    feature/selection/     صفحه و جریان Photo Picker
    feature/settings/      تنظیمات ضروری
  src/main/res/            منابع اندروید و رشته‌های فارسی
  src/test/                آزمون‌های واحد
docs/architecture.md       مرزبندی فعلی و مسیر معماری
```

فعلاً عمداً یک ماژول Gradle نگه داشته شده است؛ مرزهای آینده مستند شده‌اند و ماژول‌بندی جداگانه هنگام وجود نیاز فنی واقعی انجام می‌شود.

## حریم خصوصی

اپلیکیشن در این مرحله مجوزهای Android برای دسترسی گسترده به تصاویر یا شبکه درخواست نمی‌کند. تصویر فقط از طریق Photo Picker انتخاب می‌شود؛ برنامه URI و مجوز خواندنِ پایدار آن را در فضای خصوصی خود نگه می‌دارد. انتخاب موردی از گالری به‌معنای آپلود یا پردازش نیست.

## مستندات

- [تصمیمات معماری و مرزهای آینده](docs/architecture.md)
