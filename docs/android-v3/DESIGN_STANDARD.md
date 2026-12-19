# استاندارد بازطراحی DivarFiling Android 3.0

مبنای مرحله صفر: `ced1beaf05e089080c777fcff821ba3aee649d2d`، 2.7.12 / 62. این سند سیاست پیشنهادی و معیار پذیرش است؛ هیچ اندازه یا UI اجرایی در مرحله صفر تغییر نمی‌کند. هویت موجود (بنفش #5B4FCF، Vazirmatn، RTL، Light/Dark) ثابت است. هدف Compact Premium: فضای مفید بیشتر، نه کوچک‌کردن فونت یا hit target.

## معیار اندازه و تراکم
| عنصر | هدف پیشنهادی (dp مگر sp) | قید |
|---|---|---|
| هدر | 56 ارتفاع پایه | متن بلند/فونت بزرگ اجازه رشد دارد؛ بدون هدر تکراری |
| نوار پایین | 56–64 محتوای پایه + inset واقعی | ۵ تب؛ بدون CTA مرکزی حجیم یا آیکون تزئینی |
| حاشیه افقی | 12–16 | tablet adaptive، start/end |
| فاصله item / padding کارت | 8 / 12 | row حداقلی 64؛ ارتفاع منعطف |
| فاصله بخش‌ها | 12–16 | حذف separator و padding تودرتو |
| دکمه عملیاتی | حداقل hit target 48×48 | 20–24 آیکون، بدون overlap |
| typography | عنوان 18–20sp، بدنه 14–16sp، meta 12–13sp | قیمت، وضعیت، شماره و متن ضروری کوچک نشود |
| شکل | radius 10–12 | ساده، کم‌سایه و semantic surface |
| کارت مخاطب/ملک | دو تا سه ردیف اطلاعات اولویت‌دار + اکشن ضروری | حذف داده ممنوع؛ جزئیات در پرونده/overflow قابل کشف |

### معیار قابل اندازه‌گیری
- baseline قبل و بعد با داده نمونه یکسان، portrait 360×800 و 393×852dp، font scale 1.0، هر دو تم؛ ارتفاع هدر و item، تعداد row کامل قبل از اسکرول و تعداد swipe تا CTA/داده کلیدی را ثبت کن.
- هدف فهرست مخاطبین/املاک: حدود ۳–۵ ردیف کامل قابل مشاهده در 393×852 (وابسته به داده/کنترل‌ها)، افزایش تعداد ردیف نسبت به baseline؛ هدف کاهش حداقل ۲۰٪ ارتفاع chrome/row در همان شرایط فقط اگر خوانایی و لمس حفظ شود. اگر مناسب نیست دلیل مستند، نه clipping.
- میزکار: اقدام اصلی و برنامه امروز در viewport اول؛ KPIها فقط واقعی و مرتبط؛ واحد پول کامل. حذف پس‌زمینه تصویری تزئینی، گرادیان و Glass عمومی؛ حفظ عکس واقعی ملک.
- یک CTA اصلی، اکشن‌های پرتکرار تماس/پیگیری در دسترس، سایر اکشن‌ها overflow/جزئیات؛ فیلتر فعال و پاک‌سازی مشخص؛ تب/section برای تفکیک داده طولانی، نه مخفی کردن اطلاعات اصلی.

## Compose/معماری و عملکرد
- Native Kotlin/Compose/Material3، `core/design` موجود؛ توکن‌ها و component API را بازاستفاده کن؛ تغییر shared با بررسی usage. از hardcoded color، fixed height محتوای متنی، nesting تکراری Scaffold/inset و shadow/blur پرهزینه اجتناب کن.
- حفظ ViewModel/Repository، Flow lifecycle، مسیرها، state/draft، DTO و API، cache، sync و access/refresh؛ سرور منبع حقیقت. هیچ fake action/data/API، یا بازنویسی شبکه/DB به بهانه UI.
- LazyColumn/Grid با key پایدار و contentType مناسب، pagination فعلی، جلوگیری از eager composition و nested scroll نامحدود؛ حفظ scroll/filter state؛ تصویر متناسب با اندازه و caching موجود؛ debounce و cancel جستجو فقط با حفظ رفتار فعلی. بهینه‌سازی با trace/benchmark یا مقایسه reproducible؛ اعداد بدون اندازه‌گیری ننویس.
- به روز رسانی APK، applicationId و امضا حفظ؛ بدون تغییر Gradle/وابستگی، version یا backend مگر درخواست مستقل.

## RTL، دسترسی و تطبیق
- start/end، back mirror، اعداد/تومان/ریال و تاریخ جلالی با formatter موجود؛ شماره/URL/کد LTR isolated و payload canonical. متن صرفاً رنگی نباشد، semantics و role/selected/status، TalkBack، contrast 4.5:1 متن معمولی / 3:1 اجزای ضروری؛ حداقل 48dp لمس بدون overlap.
- 360/393/600dp، فونت 1.0/1.3/1.5 و 2.0 در مسیرهای مهم، IME و edge-to-edge، landscape در صورت کاربرد. اجازه wrap/height adaptive؛ اسکرول برای فرم طولانی لازم است و فرم dirty محفوظ بماند. keyboard CTA را نپوشاند؛ safe insets دقیقاً یک بار.
- برای state واقعی: first loading / refresh با داده قبلی / empty / filtered empty / error retry / offline / saving / locked / success و permission. فقط state موجود یا لازم با قرارداد واقعی. Reduced motion، انیمیشن بدون jank و feedback واقعی.

## Gate هر slice
1. مسیر و source screen، زیرصفحات، مدل، نقش‌ها و رفتار فعلی را از کد ثبت کن؛ baseline screenshot در صورت ابزار، حداکثر ۸ ایراد مهم.
2. Design brief + scope و چک‌لیست مقصد؛ از اجزا/skills موجود استفاده کن. تغییر غیرمرتبط ممنوع.
3. Diff: حفظ تمام actions، gates، routes، فرم و schema؛ RTL/light-dark/adaptive/refresh/loading، خطا/آفلاین، Back و deep link.
4. `git diff --check`؛ از android با JDK17/API35: `./gradlew :app:compileDirectDebugKotlin :app:testDirectDebugUnitTest :app:lintDirectDebug :app:assembleDirectDebug --no-daemon` (Windows: gradlew.bat). task واقعی CI: lintDirectDebug, testDirectDebugUnitTest, assembleDirectDebug. بررسی اجرای CI یا device به عنوان شواهد جدا.
5. تصویر قبل/بعد با داده تست و متریک‌های تراکم، بررسی فونت/IME/TalkBack، list scroll و مسیر اصلی واقعی روی device/emulator یا preview؛ preview جای runtime نیست. نتیجه PASS/FAIL/NOT RUN با دلیل، نه ادعای موفقیت بدون اجرا.
6. کامیت محدود به slice در main؛ release/deploy بدون درخواست صریح دست‌نخورده. checklist فقط پس از پذیرش gate؛ ریسک‌ها و گام بعدی ثبت شود.

مرجع اجرا: [چک‌لیست صفحات](SCREEN_CHECKLIST.md) و [نقشه راه](ROADMAP.md).

## زبان بصری مصوب: مینیمال کاربردی (دسامبر ۲۰۲۶)
- تصاویر اپ «مدار» فقط مرجع بصری هستند؛ هیچ قابلیت، برچسب، مسیر، رنگ یا مدل داده‌ای از آن کپی نشود.
- هویت فایلینگ دیوار ثابت: بنفش فعلی، Vazirmatn، RTL، دو تم؛ طراحی با سطح تخت، جداکننده ظریف، بدون Glass/Gradient/Hero پیش‌فرض.
- ترتیب دیداری: هدر فشرده → عمل اصلی/جست‌وجو → محتوای واقعی؛ حذف توضیحات تکراری و چیپ‌های تبلیغاتی از صفحات کاری.
- تب‌های سطح اول دقیقاً پنج مقصد موجود؛ تب‌های محلی در عرض معمول یک ردیف، در صورت کمبود عرض اسکرول افقی یا سازگاری با font scale، نه wrap ناخواسته.
- کارت‌ها اطلاعات تصمیم‌ساز را نشان دهند؛ عملیات فرعی قابل کشف باقی بمانند. فرم‌ها CTA و فیلدهای ضروری را زودتر نشان دهند؛ هیچ داده/رفتار/API حذف یا تغییر نکند.
- مقایسه before/after با 360×800 و 393×852، تم روشن/تاریک، scale 1/1.3/1.5؛ تعداد اسکرول تا اقدام اصلی، ارتفاع هدر، ردیف‌های قابل مشاهده، keyboard و TalkBack ثبت شود. عدم اجرای تست صریح اعلام شود.
