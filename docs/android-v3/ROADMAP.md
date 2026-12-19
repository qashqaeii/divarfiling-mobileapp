# DivarFiling 3.0 — نقشه اجرایی

شاخه فعال: main (مراحل صفر و یک ابتدا در feature/android-v3-rebuild ثبت و سپس به main منتقل شدند). base: `ced1beaf05e089080c777fcff821ba3aee649d2d`. مرحله صفر اسناد و اسکیل‌هاست؛ منطق و UI اجرایی دست‌نخورده. تمام مقصدهای فعلی و قابلیت‌های موجود حفظ می‌شوند. نسخه جاری 2.7.12/62؛ این تغییرات به تنهایی انتشار 3.0 نیستند.

| فاز | محدوده | معیار پایان |
|---|---|---|
| 0 | ممیزی NavHost، هشت skill، توکن‌ها، صفحات نمونه، استاندارد و inventory | ۷۲ route پوشش، بدون فایل اجرایی |
| 1 | Foundation و اجزای reusable | بررسی usage، theme/density/a11y/insets |
| 2 | هدر و منوی پایین | حفظ پنج تب واقعی، deep link/back/IME |
| 3 | میزکار | اولویت کار امروز، کاهش ارتفاع |
| 4 | مخاطبین / CRM / جزئیات / مودال | ۳–۵ ردیف هدف، عملیات اصلی و پیشنهادها |
| 5 | املاک شخصی / جزئیات / فرم | فرم کامل، دسته‌بندی و عکس/نقشه |
| 6 | فایلینگ / دیتاست / آگهی / نقشه / تحلیل | فیلتر/جستجو و ارتباط CRM |
| 7 | استخراج سبک/ابری/زمان‌بندی | پیشرفت واقعی و محدودیت/خطا |
| 8 | امروز / تقویم / یادآور | پیگیری، جلالی و یادآورها |
| 9 | معامله / مالی / قرارداد | حفظ جریان قرارداد، PDF و دسترسی |
| 10 | آژانس و تیم | نقش/فضای اشتراکی/پیام‌ها |
| 11 | AI / ابزارها | همه ۱۳ نوع ابزار و quota |
| 12 | بازار / سایت‌ساز / bridge | حفظ boundary وب و privacy |
| 13 | حساب / اشتراک / ورود / پشتیبانی / انجمن / اعلان | حفظ نشست/آپدیت/مجوز |
| 14 | QA کامل / benchmark / migration / beta | تمام چک‌لیست و شواهد قبولی؛ انتشار فقط با تأیید |

## یافته‌های مرحله صفر
- در screenshots گزارش کاربر: کارت‌های بلند، chrome بزرگ، پس‌زمینه شلوغ و اسکرول بیش از نیاز؛ baseline device هنوز اندازه‌گیری نشده.
- توکن فعلی Spacing.kt: screenHorizontal=16، sectionGap=20، cardPadding=14، cardGap=10، bottomNavHeight=64، fabClearance=88؛ پیشنهاد جدید باید با اندازه‌گیری نه فشرده‌سازی کورکورانه بررسی شود.
- HomeScreen: فاصله‌گذاری md در چند LazyColumn/Column؛ ContactListCard: چند گروه فاصله عمودی؛ PropertiesScreen و CrmScreens: bottom clearance و filter controls؛ باید hierarchy واقعی را پیش از هر تغییر بررسی کرد.
- NavHost اکنون ۷۲ مقصد دارد؛ تب‌های واقعی به ترتیب تعریف FILING, CRM_CONTACTS, HOME, CRM_PROPERTIES, MORE. CRM_TODAY مقصد مستقل است نه تب اصلی. مسیر MAIN ثبت نشده؛ ابزار مشترک ۱۳ variant.
- هشت اسکیل موجود همه حوزه‌های لازم را پوشش می‌دهند؛ ارتقا به جای skill موازی: master → standard/roadmap، design → compact، navigation → snapshot واقعی، RTL، CRM، adaptive/accessibility، motion/performance، visual QA/regression. مستندات قبلی اعداد قدیمی دارند؛ source اولویت دارد.
- workflow فعلی فقط main و PR به main را هدف می‌گیرد؛ در شاخه مستقل سبز شدن build مفروض نیست. اجرای local یا PR CI با تایید لازم؛ مرحله صفر docs-only است.

مراجع: [استاندارد](DESIGN_STANDARD.md)، [چک‌لیست](SCREEN_CHECKLIST.md). مراحل بعد را جدا کامیت کن، کاربر و تیم بتوانند هر تغییر را مستقل مرور کنند.
