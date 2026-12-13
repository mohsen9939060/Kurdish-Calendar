# PROJECT_STATE — Kurdish-Calendar

## 1. خلاصه
- اپ اندروید تقویم کوردی: مناسبت‌ها، رویدادهای تاریخی، تولد/درگذشت چهره‌های کورد؛ میلادی و قمری به‌عنوان ویژگی جانبی.
- کاملاً آفلاین. زبان‌ها: سۆرانی (ckb, RTL) و کورمانجی (kmr, LTR).
- نسخه فعلی: **1.0.0** (مرحله ۱۱؛ اولین نسخه‌ی پایدار) — تاریخ: 2026-12-09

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
- زبان داخل اپ: ProvideAppLanguage یک Context با Locale انتخابی می‌سازد و LayoutDirection را اجباری می‌کند (RTL برای ckb)؛ رشته‌های ناقص kmr به values/ (ckb) برمی‌گردند.
- تنظیمات با DataStore Preferences (کلیدهای language و theme)، فقط روی دستگاه؛ خطای IO → مقدار پیش‌فرض/پیام خطا.
- ۵ تم: newroz, xor, ezman (روشن)، shaw (تیره خاکستری)، zagros (دلخواه، تیره نیلی). idها پس از انتشار تغییر نکنند. کنتراست WCAG با تست واحد کنترل می‌شود.
- فونت Vazirmatn (OFL) در res/font؛ پوشش حروف سۆرانی و لاتین کورمانجی با fontTools بررسی شد.
- موتور تاریخ در core/date (Kotlin خالص، بدون Android): تقویم کوردی با قواعد جلالی (الگوریتم 33 ساله با break years مثل jalaali-js)، سال کوردی = سال جلالی + 1321 = میلادی + 700. نام ماه‌ها از ویکی‌پدیا (Kurdish calendar) راستی‌آزمایی شد.
- قمری: تقویم جدولی مدنی (محاسباتی، dayOffset برای تنظیم دستی آماده ولی هنوز در UI نیست). فاز ماه: میانگین ماه‌قمری، دقت ≈ ±۰٫۵ روز.
- اعداد: سۆرانی با ارقام عربی-هندی (٠١٢٣)، کورمانجی لاتین.
- تصمیم کاربر (نوروز): تقویم کوردی با قاعده‌ی جلالی می‌ماند (در ۲۰۲۴ و ۲۰۲۸ سال از ۲۰ مارس شروع می‌شود)؛ «نوروز» با تاریخ ثابت میلادی ۲۱ مارس به‌عنوان مراسم تاریخی/مناسبت کوردی در داده‌ی رویدادها ثبت می‌شود (مرحله ۵، فیلد source و confidence). این دو مستقل‌اند.
- تصمیم کاربر (قمری): تنظیم اصلاح ‎−۲..+۲ روز (پیش‌فرض ۰) در Settings؛ کلید DataStore: hijri_offset؛ فقط روی تاریخ قمری اثر دارد.
- رویدادها: فایل assets/events/events.json (schemaVersion 1). هر مورد: id, type(occasion|event|birth|death), calendar(gregorian|kurdish), month, day, year(null فقط برای occasion), title/description {ckb, kmr?}, source, confidence(high|medium|low). high فقط وقتی مجاز است که source یک URL باشد و در همان نشست با منبع بررسی شده باشد؛ medium = معروف ولی دوباره راستی‌آزمایی نشده. kmr اختیاری و با fallback به ckb (تصمیم 4B).
- پارسر JSON خودمان (core/json/MiniJson.kt): Kotlin خالص تا تست‌های JVM بدون Android اجرا شوند و وابستگی اضافه نشود. EventParser موارد خراب را رد و گزارش می‌کند، بقیه می‌مانند. تست EventDataFileTest فایل واقعی را در هر CI اعتبارسنجی می‌کند.
- شروع هفته تنظیم‌پذیر (شنبه/یکشنبه/دوشنبه، پیش‌فرض شنبه)؛ کشیدن انگشت روی گرید ماه را عوض می‌کند (در RTL جهت‌ها معکوس).
- جستجو: core/events/EventSearch.kt (نرمال‌سازی حروف کوردی/عربی/لاتین و ارقام، همه‌ی کلمات باید پیدا شوند)، EventDates.nextOccurrence برای «نمایش در تقویم». علاقه‌مندی‌ها: مجموعه‌ی idها در DataStore (favorite_events)، فقط روی دستگاه؛ Backup (مرحله ۸) باید شامل آن شود.
- Backup: فایل JSON (format=kurdish-calendar-backup، schemaVersion=1) با settings{language,theme,hijriOffset,weekStart,favorites}. فقط از Storage Access Framework (CreateDocument/OpenDocument) استفاده می‌شود: بدون مجوز. Restore همه‌یا‌هیچ و در یک تراکنش DataStore (SettingsRepository.restore). منطق در core/backup/BackupCodec.kt (خالص، تست‌شده). launcherها در AppRoot و بیرون از ProvideAppLanguage ثبت می‌شوند چون به Activity واقعی نیاز دارند. BuildConfig.VERSION_NAME داخل فایل نوشته می‌شود.
- عیب‌یابی: core/diagnostics/AppLog.kt (حلقه‌ی ۲۰۰ خطی در حافظه، thread-safe، sink برای Logcat) و ReportBuilder.kt (متن گزارش انگلیسی، سقف ۳۰ هزار نویسه، قدیمی‌ترین خط‌ها حذف می‌شوند؛ علاقه‌مندی‌ها فقط شمارش می‌شوند). CrashReporter روی UncaughtExceptionHandler می‌نشیند، متن را در filesDir/last_crash.txt می‌نویسد و به handler قبلی می‌سپارد. هیچ داده‌ای ارسال نمی‌شود؛ کاربر خودش کپی می‌کند.
- انتشار: workflow جدا (release.yml) با trigger روی tag شبیه v0.11.0. قبل از build بررسی می‌کند tag = versionName و بخش CHANGELOG موجود باشد و ۴ Secret وجود داشته باشد (KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD). keystore به‌صورت PKCS12 در RUNNER_TEMP باز می‌شود؛ build.gradle.kts فقط اگر KEYSTORE_PATH تنظیم باشد signingConfig می‌سازد، پس build عادی بدون Secret کار می‌کند. R8/minify عمداً خاموش است (ریسک بدون تست). امضا با apksigner verify بررسی می‌شود. خروجی: APK هر ABI + universal + SHA256SUMS.txt.
- بررسی به‌روزرسانی: فقط با لمس دکمه، یک GET به api.github.com/repos/<owner/name>/releases/latest؛ مقدار GITHUB_REPO از -PgithubRepo (CI) می‌آید و در build محلی خالی است (دکمه مخفی). لینک نتیجه باید با https://github.com/<repo>/ شروع شود. نصب خودکار نداریم. تنها دسترسی شبکه‌ی برنامه است (مجوز INTERNET).
- وضعیت روز انتخابی و ماه نمایش‌داده‌شده در AppRoot نگهداری می‌شود (برای حرکت دادن تقویم از جستجو).
- نمای ماه: منطق خالص در core/date/MonthGrid.kt (KurdishMonth، MonthGrid)؛ هفته از شنبه شروع می‌شود (ثابت فعلاً)؛ جمعه با رنگ secondary؛ دامنه‌ی ناوبری سال‌های کوردی ۲۶۰۰..۲۸۰۰ (میلادی ۱۹۰۰..۲۱۰۰). امروز = پر، روز انتخاب‌شده = قاب (فقط به رنگ وابسته نیست).
- ناوبری ساده با state (Home/Settings) بدون کتابخانه‌ی navigation.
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
- .../KurdishCalendarApp.kt — singleton تنظیمات
- .../core/settings/AppLanguage.kt, AppTheme.kt, AppSettings.kt — مدل تنظیمات (خالص Kotlin)
- .../core/color/Contrast.kt — محاسبه کنتراست WCAG
- .../data/settings/SettingsRepository.kt — DataStore
- .../ui/theme/Tokens.kt (۵ پالت), Theme.kt, Type.kt — تم و فونت
- .../ui/i18n/ProvideAppLanguage.kt — زبان و جهت
- .../ui/settings/SettingsScreen.kt, SettingsViewModel.kt — تنظیمات
- .../core/date/JalaliAlgorithm.kt, KurdishCalendar.kt, HijriCalendar.kt, MoonPhase.kt, DayInfo.kt — موتور تاریخ
- .../core/format/Digits.kt — ارقام بر اساس زبان
- .../core/date/MonthGrid.kt — منطق گرید ماه
- .../core/json/MiniJson.kt — پارسر JSON
- .../core/events/KurdishEvent.kt, EventParser.kt, EventIndex.kt — مدل، اعتبارسنجی، جست‌وجوی روز
- .../core/settings/WeekStart.kt — شروع هفته
- .../data/events/EventRepository.kt — خواندن assets
- .../ui/events/EventsState.kt, EventsViewModel.kt, EventsSection.kt, EventCard.kt — وضعیت، فهرست روز، کارت رویداد با دکمه‌ی دلخواه
- .../ui/search/SearchScreen.kt — جستجو، فیلتر، نتایج
- .../core/backup/BackupCodec.kt — قالب و اعتبارسنجی فایل پشتیبان
- .../data/backup/BackupFileRepository.kt — خواندن/نوشتن فایل (SAF)
- .../ui/backup/BackupViewModel.kt — وضعیت پشتیبان‌گیری
- .../core/diagnostics/AppLog.kt, ReportBuilder.kt — لاگ و گزارش
- .../data/diagnostics/DiagnosticsRepository.kt, CrashReporter.kt — ذخیره‌ی crash
- .../ui/diagnostics/DiagnosticsViewModel.kt, DiagnosticsScreen.kt — صفحه‌ی گزارش
- .../core/update/SemVer.kt, UpdateCheck.kt — مقایسه‌ی نسخه و اعتبارسنجی پاسخ GitHub
- app/src/test/.../resources/StringResourcesTest.kt — کامل بودن ckb/kmr
- .../data/update/UpdateRepository.kt, ui/update/UpdateViewModel.kt — درخواست دستی
- .github/workflows/release.yml — ریلیز امضاشده
- .../core/events/EventSearch.kt, EventDates.kt — جستجو و تاریخ بعدی
- app/src/main/assets/events/events.json — داده
- .../ui/calendar/MonthView.kt — هدر، ردیف روزهای هفته، گرید، نقطه‌ی رویداد، swipe
- .../ui/home/HomeScreen.kt, TodayCard.kt, MoonIcon.kt — صفحه اصلی (ماه + کارت روز انتخابی)، کارت، نقاشی ماه
- .../ui/AppRoot.kt — ریشه
- res/font/vazirmatn_*.ttf, third_party/Vazirmatn-OFL.txt — فونت و مجوز
- docs/Manual.html — راهنما

## 5. مرحله‌ها
- ✅ 1 پایه (+ رفع CI در 0.1.1)
- ✅ 2 تم (۵ تا) و زبان، فونت، تنظیمات، DataStore (کامپایل‌نشده تا اولین build)
- ✅ 3 موتور تاریخ (کوردی/قمری/فاز ماه) + کارت «امروز»
- ✅ 4 نمای ماه (گرید، ناوبری، امروز، انتخاب روز، دسترس‌پذیری)
- ✅ 5 لایه داده + ۳۴ رویداد (در 0.7.0: ۴۹ مورد، ۲۹ high، ۲۰ medium)
- ✅ 6a راستی‌آزمایی + ۳ رویداد
- ✅ 6b ۴ رویداد تأییدشده + ۸ مورد medium (کل ۴۹: ۲۹ high، ۲۰ medium)
- ✅ 7 جستجو و فیلتر + علاقه‌مندی‌ها
- ✅ 8 Backup/Restore
- ✅ 9 عیب‌یابی (گزارش قابل کپی)
- ✅ 10 انتشار (کد و workflow آماده؛ نیاز به keystore و Secrets از طرف کاربر)
- ✅ 11 پرداخت نهایی v1.0.0 (ممیزی کنتراست، تست کامل بودن زبان‌ها، Manual کامل)

## 6. باگ‌ها و بدهی‌های شناخته‌شده
- کد در محیط من کامپایل نشده؛ اولین build در Actions تست واقعی است.
- ‎«2 صفر» در پیام کاربر را به‌صورت «اصلاح ±۲ روز با پیش‌فرض ۰» تفسیر کردم؛ اگر منظور چیز دیگری بود بگویید.
- تاریخ قمری محاسباتی است و ممکن است ۱ تا ۲ روز با رؤیت محلی فرق کند.
- UpdateSection/UpdateRepository/release.yml (اجرا نشده)/DiagnosticsScreen/CrashReporter/BackupSection/launcherها/SearchScreen/EventCard/AppRoot/MonthView/DayCell/EventsSection/SettingsScreen/HomeScreen فقط ذهنی بازبینی شده‌اند؛ منطق خالص (۸۷ تست) با Kotlin واقعی اجرا شد.
- «۲ ۰» پیام قبلی کاربر را «اصلاح قمری ±۲ با پیش‌فرض ۰» تفسیر کرده‌ام (تأیید ضمنی).
- Moon icon و TodayCard فقط ذهنی بازبینی شده‌اند (Compose در محیط من کامپایل نمی‌شود)؛ منطق تاریخ با Kotlin واقعی اجرا و با کتابخانه‌های مستقل Python مقایسه شده است.
- متن‌های سۆرانی/کورمانجی رابط را من نوشته‌ام؛ نیاز به بازبینی گویشور بومی دارد.
- تعویض زبان kmr با Locale سفارشی روی دستگاه واقعی تست نشده (در Android ممکن است برخی دستگاه‌ها رفتار متفاوت داشته باشند).
- پس‌زمینه‌ی window قبل از لود Compose همیشه روشن است (ممکن است در تم تیره یک فلش کوتاه سفید دیده شود).
- تصمیم زبان پیش‌فرض: همیشه ckb (زبان سیستم تشخیص داده نمی‌شود).
- Manual.html نمونه کاربر دریافت نشد؛ طبق مشخصات ساخته شده. فونت دستگاهی (بدون فونت تعبیه‌شده).
- مقادیر نسخه‌های وابستگی (AGP 8.7.3، Kotlin 2.0.21، Compose BOM 2024.10.01) از حافظه‌اند.

## 7. سؤال‌های باز / منتظر کاربر
- ✅ شروع هفته و swipe اضافه شد.
- ❓ ۲۰ مورد medium (بیشترشان در انتظار راستی‌آزمایی؛ ۸ مورد جدید: jalal_talabani_birth/death, ahmed_kaya_birth/death, sherko_bekas_birth/death, mehmed_uzun_death, idris_barzani_death). ۱۲ مورد قبلی: march_manifesto_1970, sardasht_chemical_attack, uprising_1991, yilmaz_guney_birth/death, celadet_bedirxan_death (ویکی‌پدیا ۱۵ ژوئیه ۱۹۵۱؛ منبع دوم لازم), cigerxwin_death, abdulla_goran_death, sheikh_said_execution, seyid_riza_execution, leyla_qasim_execution, jina_amini_death.
- ❓ متن کورمانجی رویدادها هنوز نیست (fallback به سۆرانی). کی ترجمه شود؟ (پیشنهاد: بعد از مرحله ۶)
- ✅ کاربر: build تا نسخه 0.10.0 سبز است.
- ⏸ کاربر باید keystore بسازد و ۴ Secret را در GitHub بگذارد (Manual بخش «انتشار»)، سپس tag v0.11.0 را push کند.
- ❓ نتیجه build نسخه 1.0.0 و اجرای release.yml (هنوز هیچ ریلیز واقعی گزارش نشده؛ release.yml هرگز اجرا نشده است).
- ❓ مجوز پروژه (LICENSE): ریپو بدون مجوز یعنی «همه‌ی حقوق محفوظ». کدام؟ (مثلاً MIT یا GPL-3.0 برای کد؛ CC BY-SA برای داده‌ی رویدادها). تا تصمیم کاربر چیزی اضافه نشد. (و مراحل قبل؛ هنوز هیچ build واقعی را گزارش نکرده‌اید) و تست دستی روی گوشی (گرید ماه، swipe، نقطه‌ی رویداد، فهرست رویدادهای روز، شروع هفته، TalkBack).
- ✅ پاسخ داده شد: نوروز ۲۱ مارس به‌عنوان رویداد ثابت (مرحله ۵)، تنظیم اصلاح قمری اضافه شد.
- ⏸ نمونه Manual.html (اختیاری).
- ⏸ در مرحله ۱۰: keystore و GitHub Secrets.
- ⚠️ هنوز هیچ نتیجه‌ی build واقعی از مرحله ۱ تا ۸ گزارش نشده؛ بزرگ‌ترین ریسک پروژه همین است.

## 8. قدم بعدی
> پروژه‌ی برنامه‌ریزی‌شده تمام است. پیشنهادهای بعدی (فقط با تأیید کاربر): ۱) ریلیز v1.0.0 و رفع خطای احتمالی release.yml ۲) ۶c: راستی‌آزمایی ۲۰ مورد medium و گسترش داده با فهرست کاربر ۳) ترجمه‌ی کورمانجی متن رویدادها ۴) بازبینی بومی متن‌ها ۵) ویجت/اعلان روزانه ۶) خاموش بودن R8 را با تست روی دستگاه بازنگری کنیم ۷) انتخاب LICENSE.

## 9. CHANGELOG کوتاه
- 1.0.0: نسخه‌ی پایدار، کنتراست خطا، تست زبان‌ها، Manual کامل.
- 0.11.0: ریلیز امضاشده، بررسی به‌روزرسانی.
- 0.10.0: گزارش خطا و ذخیره‌ی crash.
- 0.9.0: Backup/Restore.
- 0.8.0: جستجو، فیلتر، علاقه‌مندی.
- 0.7.0: ۴ مورد تأییدشده + ۸ مورد medium.
- 0.6.0: راستی‌آزمایی ۹ مورد، ۳ رویداد جدید.
- 0.5.0: لایه‌ی داده + ۳۴ رویداد، شروع هفته، swipe.
- 0.4.0: نمای ماه.
- 0.3.1: تنظیم اصلاح تاریخ قمری (−۲..+۲)؛ ثبت تصمیم نوروز.
- 0.3.0: موتور تاریخ (کوردی/قمری/ماه)، کارت امروز، تست‌ها.
- 0.2.0: ۵ تم، تعویض زبان RTL/LTR، فونت، تنظیمات، DataStore، تست کنتراست.
- 0.1.1: رفع خطای CI (حذف setup-android؛ استفاده از SDK آماده‌ی ران‌ر).
- 0.1.0: پایه پروژه، CI، توکن HSL، i18n اولیه، مستندات.

- تصمیم داده (6a/6b): کیفیت به کمیت ترجیح داده شد؛ فقط مواردی که با منبع بررسی شدند وارد شدند. هدف اولیه‌ی ~۶۰ مورد در یک پیام برآورده نشد (۳ مورد جدید + ۹ ارتقا). احزاب سیاسی مناقشه‌برانگیز (مثل PKK) فعلاً وارد نشده‌اند؛ تصمیم با کاربر.
