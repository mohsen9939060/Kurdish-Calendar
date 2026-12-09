# PROJECT_STATE — Kurdish-Calendar

## 1. خلاصه
- اپ اندروید تقویم کوردی: مناسبت‌ها، رویدادهای تاریخی، تولد/درگذشت چهره‌های کورد؛ میلادی و قمری به‌عنوان ویژگی جانبی.
- کاملاً آفلاین. زبان‌ها: سۆرانی (ckb, RTL) و کورمانجی (kmr, LTR).
- نسخه فعلی: **0.1.1** (مرحله ۱ + رفع CI) — تاریخ: 2026-12-09

## 2. پلتفرم، زبان، فناوری، ترجیحات
- Android فقط. Kotlin + Jetpack Compose + Material3. minSdk 26، target/compile 35.
- ساخت فقط با GitHub Actions (بدون Android Studio / SDK محلی). ریپوی عمومی GitHub.
- کاربر: Ubuntu، دستورات bash، مهارت HTML/CSS/JS/Django/Python/Git/Kotlin.
- کامنت و docstring کد: انگلیسی. UI: فقط کوردی. هیچ رشته hard-code نشود.
- هر پیام = یک مرحله. پاسخ به کاربر فارسی.
- پاسخ‌های مرحله ۰: 1A (تقویم جلالی)، 2C (قمری + فاز ماه)، 3 (من خودم داده را از منابع معتبر پر می‌کنم و سؤال نمی‌پرسم)، 4B (UI کامل kmr؛ متن رویدادها fallback به ckb)، 5A (فقط تنظیمات و علاقه‌مندی‌ها).

## 3. تصمیم‌های معماری
- بدون gradle-wrapper.jar (باینری): CI با gradle/actions/setup-gradle و Gradle 8.10.2.
- minSdk 26: java.time بدون desugaring، آیکون adaptive، پوشش >۹۵٪ دستگاه‌ها.
- ABI split + universal (اپ native ندارد؛ فقط طبق قانون پروژه).
- رنگ‌ها فقط در ui/theme/Tokens.kt با HSL؛ تبدیل در core/color/HslColor.kt (قابل تست JVM).
- زبان داخل اپ را خودمان کنترل می‌کنیم (نه زبان سیستم)؛ پیاده‌سازی در مرحله ۲.
- منابع زبان: values/ = ckb پیش‌فرض، values-b+kmr/ = kmr.
- داده رویدادها JSON جدا از کد با فیلدهای source و confidence (مرحله ۵).

## 4. نقشه فایل‌ها
- settings.gradle.kts / build.gradle.kts / gradle.properties — تنظیمات Gradle
- app/build.gradle.kts — ماژول اپ، ABI split
- .github/workflows/build.yml — تست + APK (SDK آماده‌ی ران‌ر + sdkmanager)
- app/src/main/java/app/kurdishcalendar/MainActivity.kt — صفحه موقت
- .../core/color/HslColor.kt — تبدیل HSL→ARGB
- .../ui/theme/Tokens.kt, Theme.kt — توکن رنگ و تم
- app/src/main/res/values*/strings.xml — i18n
- app/src/test/.../HslColorTest.kt — تست واحد
- docs/Manual.html — راهنما

## 5. مرحله‌ها
- ✅ 1 پایه
- ⏳ 2 تم (۵ تا) و زبان، فونت، تنظیمات، DataStore
- ⏳ 3 موتور تاریخ (کوردی/قمری/فاز ماه)
- ⏳ 4 نمای ماه
- ⏳ 5 لایه داده + ~۴۰ رویداد
- ⏳ 6a/6b گسترش داده
- ⏳ 7 جستجو و فیلتر
- ⏳ 8 Backup/Restore
- ⏳ 9 عیب‌یابی
- ⏳ 10 انتشار (امضا، Release)
- ⏳ 11 پرداخت نهایی v1.0.0

## 6. باگ‌ها و بدهی‌های شناخته‌شده
- کد در محیط من کامپایل نشده؛ اولین build در Actions تست واقعی است.
- فقط یک پالت رنگی موجود است (۵ تم در مرحله ۲).
- Manual.html نمونه کاربر دریافت نشد؛ طبق مشخصات ساخته شده. فونت دستگاهی (بدون فونت تعبیه‌شده).
- مقادیر نسخه‌های وابستگی (AGP 8.7.3، Kotlin 2.0.21، Compose BOM 2024.10.01) از حافظه‌اند.

## 7. سؤال‌های باز / منتظر کاربر
- ❓ نتیجه build نسخه 0.1.1 در Actions (موفق/خطا + لاگ).
- ⏸ نمونه Manual.html (اختیاری).
- ⏸ در مرحله ۱۰: keystore و GitHub Secrets.

## 8. قدم بعدی
> «ok مرحله ۲» — تم‌ها، تعویض زبان با RTL/LTR، فونت، صفحه تنظیمات.

## 9. CHANGELOG کوتاه
- 0.1.1: رفع خطای CI (حذف setup-android؛ استفاده از SDK آماده‌ی ران‌ر).
- 0.1.0: پایه پروژه، CI، توکن HSL، i18n اولیه، مستندات.
