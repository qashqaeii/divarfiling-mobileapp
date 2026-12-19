---
name: android-navigation-ux
description: Improve Divar Filing Android navigation hierarchy, 5-tab bottom navigation, back-stack, deep links, screen discovery, contextual actions and native/web transitions without breaking routes.
---


# Navigation & Information Architecture

## فعال‌سازی
تغییر Tab Bar، صفحه Hub، منوی «بیشتر»، navigation از کارت، Back/DeepLink، ناوبری بین مخاطب/ملک/معامله/آگهی، مسیر انتقال به Web.

## واقعیت کد
- `navigation/DivarFilingNavHost.kt` دارای `Routes` و `composable` برای ۷۲ مقصد (snapshot نسخه 2.7.12؛ هر بار از کد تأیید شود) است.
- Tab های فعلی: `HOME` میزکار، `FILING` فایلینگ، `CRM_CONTACTS` مخاطبین، `CRM_PROPERTIES` شخصی، `MORE` بیشتر.
- `core/design/components/PremiumComponents.kt`: `DfBottomNavigation` / `DfSideNavItem`.
- `navigation/DeepLinkParser.kt`, `DeepLinkNavigator.kt`: مسیر اعلان، لینک و ورود مستقیم.
- `feature/more/MoreHubScreen.kt`: گروه‌بندی مقصدهای کمتر استفاده‌شده.
- `feature/crm/WorkspaceWebScreen.kt`: WebView bridge؛ حفظ boundary امنیت/URL.

## قوانین IA
1. پنج تب اصلی را بدون درخواست تغییر نده. نام/آیکون/ترتیب فقط بعد از استدلال UX و بررسی سازگاری به‌روزرسانی شود.
2. **اصلی:** کار امروز مشاور؛ **فرعی:** ابزارهای تخصصی. کاربری نباید برای کار پرتکرار چندین منوی مبهم را بگردد.
3. `More` هاب شاخه‌ها باشد، نه Dump بی‌اولویت از ده‌ها دکمه. گروه‌بندی براساس وظیفه، عنوان معنی‌دار و تعداد کلیک کم.
4. Search، Extract، Add Contact/Property باید با context صفحه کشف‌پذیر باشند؛ Floating + Header duplicate ممنوع.
5. مسیر جزئیات back navigation منطقی، route argument محفوظ و state restored؛ رفتار deep link مهم‌تر از ظاهر انیمیشن است.
6. onClickهای test preview را وارد production نکن؛ هیچ گزینه مرده/کلیک نمایشی در منو نگذار.

## الگوهای حرفه‌ای
- Root tab: bottom nav ثابت با indicator قابل خواندن؛ 48dp+ hit target؛ selected route semantically stateful.
- Hub: عنوان و هدف کوتاه، گروه‌های واضح، نهایتاً یک CTA اصلی، secondary actions در overflow.
- Detail: بازگشت، عنوان شفاف، وضعیت موجودیت، عملیات متناسب؛ tab/section محلی فقط اگر اطلاعات واقعاً زیاد است.
- Cross-entity: پس از save، کاربر وارد detail همان entity واقعی شود (در پروژه «save as personal property» نمونه‌ای از این الگو است).
- Form modal vs full screen: کوتاه و reversible → Sheet؛ فرم طولانی/حساس → صفحه یا wizard معنادار فقط اگر منطق موجود اجازه می‌دهد.
- External/web: وقتی واقعاً native نیست با عنوان «ادامه در وب» و امکان بازگشت روشن؛ بدون redirect ناگهانی.

## QA ناوبری
- Root tab → detail → Back → همان tab/اسکرول در صورت امکان.
- Switch tabs repeatedly: no duplicate stacks, duplicate destinations, or disappearing bottom nav.
- Notification deep link + cold/warm start؛ session/license gating ثابت.
- Start create/edit in sheet → keyboard → Back/dismiss: unsaved changes safe.
- Screen readers: selected tab role/label/state؛ دکمه «بیشتر» متمایز.
- Invalid route ID/result/loading: fail gracefully, no blank surface.

## خروجی
قبل/بعد مسیر user journey در حداکثر ۵ مرحله و فهرست routeهای تغییرکرده؛ بدون بازنویسی ناوبری مگر ضرورت مستند.

## v3
- مرجع ۷۲ مقصد واقعی و گروه‌بندی: `docs/android-v3/SCREEN_CHECKLIST.md`. تعداد را در هر تغییر با NavHost به‌روز کن؛ route aliases/parameters را با screen مستقل اشتباه نگیر. نوار پایین فشرده 56–64dp محتوا + inset واقعی؛ پنج تب و state/back stack حفظ. آیکون هم‌خانواده، center tab بدون برجستگی حجیم، CTA تکراری ممنوع.
- variantهای Web bridge، popup، alert sheet و deep link را جداگانه smoke کن. keyboard نوار پایین را به روش موجود مخفی نگه دارد؛ sticky action bar و safe area دوباره padding نخورند.

## Five-tab minimal navigation
Keep exact existing routes/order/behavior; reference screenshots are not permission to replace the nav structure. Flat bottom surface, one subtle divider, five equally sized destinations, small selected indicator and accessible role/selected state. No floating center hero, oversized selected pill, double nav inset or decorative gradient. Ensure 48dp hit target and readable label at 360dp, IME hide behavior, deep links, back stack and saved tab state. Secondary segmented tabs should stay in one row at normal scale; overflow can scroll horizontally instead of wrapping. Test 1.5× text scaling without clipped text.
