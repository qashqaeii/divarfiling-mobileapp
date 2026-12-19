---
name: android-visual-qa
description: Perform lightweight but rigorous visual regression, Compose preview and Android lint/unit/UI testing on Divar Filing, including RTL/dark mode/device widths and workflow-based acceptance.
---


# Android Visual QA & Regression Gate

## اصل
QA هدفمند، نه audit بی‌پایان. بررسی کیفیت خروجی همان slice تغییر کرده با شواهد واقعی.

## راه‌اندازی فعلی
- Android root `android/`، Kotlin/Compose/Gradle، JDK17، SDK API35.
- تعداد تست‌ها و وجود androidTest را از source و taskهای فعلی تعیین کن؛ آمار snapshot قدیمی معیار نیست.
- `.github/workflows/build-apk.yml`: برای PR به main `lintDirectDebug testDirectDebugUnitTest assembleDirectDebug` و push main `lintDirectRelease testDirectReleaseUnitTest` + signed APK.
- موفقیت build ⇏ تأیید UX. اگر دستگاه/emulator نیست فقط static/preview/test evidence گزارش کن.

## Quality Gate ثابت
| محور | معیار پذیرش |
| --- | --- |
| Product | رفتار اصلی و ارزش صفحه حفظ شده |
| UX | اقدام اصلی پیدا و اجرا می‌شود؛ stateهای ضروری |
| Visual | hierarchy واضح، spacing و typography یکدست |
| RTL & Persian | تاریخ، قیمت، phone، mixed LTR صحیح |
| A11y | touch targets، screen reader، contrast، font scaling |
| Performance | scroll بدون jank شدید، lazy composition و state handling |
| Stability | navigation، CRUD، deep links، back/IME بدون رگرسیون |

## Gate سریع (به‌ترتیب)
1. `git diff --check`; فقط scope فعلی را review کن.
2. `cd android` و در محیط دارای SDK/JDK `./gradlew :app:compileDirectDebugKotlin` یا `gradlew.bat :app:compileDirectDebugKotlin`؛ متناسب با پلتفرم.
3. `./gradlew :app:testDirectDebugUnitTest` برای unitهای مرتبط؛ در صورت تغییر shared اساسی `lintDirectDebug` نیز.
4. Compose Previews با فارسی واقعی، تم روشن/تاریک؛ در IDE نمایش/اسکرین‌شات اگر ابزار واقعی موجود باشد.
5. UI smoke/Manual scenarios مربوط به همان صفحه؛ اگر test runner آماده نبود اضافه کردن تست instrumentation برای مسیرهای اولویت بالا را پیشنهاد یا به تدریج راه‌اندازی کن.
6. نتایج را صریح گزارش کن: PASS / FAIL / NOT RUN؛ با دلیل در NOT RUN.

## Snapshot scenarios
- 360dp/393dp/بزرگ، Dark/Light، فونت عادی/بزرگ؛ Keyboard باز، landscape در صورت اهمیت.
- ثبت/ویرایش/بازگشت، loading/error/empty, filter reset, visual selected nav, talkback labels.
- فیلد پرشده، عنوان فارسی ۸۰ کاراکتری، رقم‌ها و شماره‌های mixed-direction.
- اتصال اینترنت کند/قطع‌شده فقط در صورتی که امکان شبیه‌سازی موجود است.

## تست‌های مخصوص اپ
- تماس، باز کردن دیوار، پیوند مخاطب به ملک، ساخت یادآور، انتخاب دیتاست، ذخیره ملک، Contract PDF، push deep links، license gate، start extraction.
- به هیچ وجه واقعی بودن API، داشتن شماره مالک یا جواب AI را جعل نکن؛ از mocks فقط در test/preview استفاده کن.

## گزارش نهایی کم‌حجم
```text
Scope: ...
Changed: ...
UX fix: ...
Check: compile PASS/FAIL/NOT RUN; unit PASS/FAIL/NOT RUN; visual ...
Risks: ...
Next slice: ...
```

در صورت نیاز: `references/TEST_MATRIX.md`.

## v3 Regression gate
- `docs/android-v3/DESIGN_STANDARD.md` مبنای پذیرش؛ هر ردیف `SCREEN_CHECKLIST.md` بعد از بررسی source، زیرصفحات، stateها و gate تکمیل شود. شمار screen/route باید با NavHost سازگار بماند.
- baseline/after همان دستگاه، داده ساختگی فقط test/preview، viewport و font scale یکسان؛ ثبت تعداد row کامل، ارتفاع header/card، swipe تا CTA و هر استثنا. چک 360/393/600dp، dark/light، 1/1.3/1.5 و 2.0 در مسیرهای مهم، IME، TalkBack و performance با evidence؛ اگر محیط نیست NOT RUN.
- CI واقعی direct flavor: `./gradlew :app:compileDirectDebugKotlin :app:testDirectDebugUnitTest :app:lintDirectDebug :app:assembleDirectDebug --no-daemon`. main یا PR به main workflow را اجرا می‌کند؛ branch مستقل به معنی build سبز نیست. هر slice diff و regression scenarios مرتبط؛ build/lint/unit/preview/device/CI را جدا PASS/FAIL/NOT RUN اعلام کن. بدون تغییر نسخه/امضا یا اجرای release.

## Visual reference QA
The user's eight Madar screenshots define desired density, hierarchy and clarity only—not a new feature set, brand or navigation. Compare DivarFiling before/after on identical data, viewport and theme. Score header height, number of full visible rows, first useful action, number of wrapped filter rows, card nesting, whitespace and scroll distance. Reject ornamental hero, redundant labels, multirow tabs at 360dp, clipped Persian, under-48dp touch targets, dark-mode regressions. Require compile/tests and real emulator/device screenshots when available; mark unavailable checks NOT RUN rather than claiming visual acceptance.
