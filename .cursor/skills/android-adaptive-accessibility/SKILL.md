---
name: android-adaptive-accessibility
description: Audit and improve native Android Compose responsive layouts, text scaling, talkback semantics, 48dp touch targets, contrast, keyboard/insets, edge-to-edge and reduced motion.
---


# Adaptive Layout & Accessibility

## فعال‌سازی
هر screen/layout shared، list, form، FAB، navigation، sheet یا تغییر در انیمیشن/gesture که روی دسترس‌پذیری و اندازه صفحه اثر می‌گذارد.

## وضعیت شناخته‌شده پروژه
- `MainActivity.kt` از `enableEdgeToEdge()` استفاده می‌کند.
- ریشه در Theme RTL است.
- `AppSpacing.screenHorizontal = 16.dp`، `bottomNavHeight = 64.dp` در snapshot نسخه 2.7.12؛ هر بار source را تأیید کن.
- `WindowSizeClass` در snapshot مخزن شناسایی نشد؛ پیش از افزودن dependency از `BoxWithConstraints` و patternهای فعلی در صورت کفایت استفاده کن.
- از `Dp`, `sp` و semantic color موجود استفاده کن.

## استانداردهای ضروری
- حداقل **48×48dp** برای hit target عملیاتی؛ حتی اگر icon بصری 20–24dp است.
- contrast هدف متن معمولی 4.5:1 و اجزای غیرمتنی معنی‌دار 3:1؛ با محاسبه/ابزار بررسی کن، ادعا بدون اندازه‌گیری نکن.
- contentDescription/role/stateDescription/selected برای عملیات و state مهم؛ decorationها `contentDescription=null`.
- `Modifier.clickable` روی Box بدون semantics کافی نیست: role/label/state و حداقل hit size را بسنج.
- font scaling حداقل 1.3× و ترجیحاً 1.5×، landscape در موارد مناسب، TalkBack focus order.
- IME: scroll field into view، primary CTA پشت keyboard/nav قرار نگیرد؛ `imePadding`/insets را بدون double-padding.
- feedback غیررنگی برای خطا، انتخاب، انجام‌شده، loading؛ خطا نزدیک همان فیلد.
- motion: بدون flash، animation بلند یا انیمیشن مداوم و پرهزینه؛ کاربرانی با motion sensitivity را در نظر بگیر.

## طرح تست سبک
1. 360dp portrait؛ 393dp؛ 600dp+ یا foldable اگر runtime موجود است.
2. Dark + Light، font scale 1 و 1.3، فارسی طولانی، keyboard visible.
3. ورود/خروج از BottomSheet، لیست با keyboard، scroll و navigation bar.
4. TalkBack: دکمه‌های تماس، back، tab selection، checkbox/filter، حذف، ثبت.
5. بررسی `LazyColumn` keys و list nested scrolling برای حافظه/پایداری.

## خطرات مشخص برای شروع
- `core/design/components/DfComponents.kt`: `DfFab` ورودی `contentDescription` دارد اما Box کلیک‌پذیر از آن برای semantics استفاده نکرده؛ در Scope مرتبط اصلاح و تست کن.
- `DfActionButton` حداقل ارتفاع 42dp دارد؛ حداقل tap area عملیاتی 48dp تأمین شود.
- `core/design/components/DfBottomSheet.kt`: ارتفاع درصدی از `screenHeightDp`؛ با IME و font scale و footer بررسی شود.
- `feature/crm/components/PropertyFormSheet.kt`: فرم بلند؛ full-height sheet و focus navigation تست شود.

## تعریف Done
یا تست/preview واقعی یا «بررسی کد بدون تست runtime» را صادقانه گزارش بده؛ درخواست کاربر برای UI/UX به‌خودی‌خود اجازه تغییر لایسنس/پرداخت یا API نیست.

## v3 compact بدون افت دسترس‌پذیری
- baseline/default های جدید از `docs/android-v3/DESIGN_STANDARD.md`؛ 360/393/600dp، font scale 1/1.3/1.5 و 2.0 در مسیرهای مهم، keyboard، screen reader. 48×48dp واقعی، بدون هم‌پوشانی هدف لمس؛ اندازه ظاهری آیکون می‌تواند 20–24dp باشد.
- density با حذف padding/decoration و چیدمان اولویت‌دار، نه height ثابت، truncation بی‌جبران یا فشرده کردن خوانایی. برای متن بلند و Persian/BiDi تست واقعی بگیر. contrast اندازه‌گیری و focus order به تفکیک action؛ preview جای TalkBack و runtime نیست.

## Compact-but-accessible acceptance
Minimize wasted vertical space by removing redundant text, hero art and nested padding, NEVER by reducing the 48×48dp tap target, truncating critical data or hard-coding fixed text heights. In portrait 360dp, primary actions should be visible early; at font scale 1.5/2.0 prefer expansion/scroll over illegible labels. Check status/nav/IME insets exactly once; fixed bottom CTA must not obscure fields. Preserve TalkBack role/selection/error descriptions, contrast and dark theme. Report actual screenshots vs untested assumptions.
