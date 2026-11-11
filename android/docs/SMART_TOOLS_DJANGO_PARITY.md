# Android Smart Tools ↔ Django parity (2026-11)

## Source of truth

- Django page: `templates/workspace/tools/index.html`
- Web logic: `static/workspace/js/tools.js`, `static/workspace/js/tools-market.js`
- Backend calculations: `workspace/services/tools.py`
- Dataset-based analytics: `workspace/services/tools_market.py`
- Android catalog: `feature/tools/ToolsModels.kt`
- Android native forms: `feature/tools/SmartToolCalculatorScreen.kt`
- Android calculations and input validation: `feature/tools/ToolsCalculations.kt`, `SmartToolsEngine.kt`

## Exact Django 12-tool mapping

| Django tool ID | Android ID | Title | Execution |
|---|---|---|---|
| nearby_access | NearbyAccess | دسترسی‌های اطراف | Authenticated in-app Django workspace |
| mixed | MixedRent | رهن ترکیبی | Native calculation |
| deposit | DepositConvert | تبدیل رهن و اجاره | Native calculation |
| area | AreaPrice | متراژ و قیمت | Native calculation |
| discount | Discount | تخفیف و مذاکره | Native calculation |
| commission | SalesCommission | کمیسیون فروش | Native calculation |
| rent_commission | RentCommission | کمیسیون اجاره | Native calculation |
| budget | Budget | بودجه مشتری | Native calculation |
| pricing | Pricing | قیمت‌گذاری هوشمند | Authenticated in-app Django workspace |
| evaluate | Evaluate | ارزیابی آنی آگهی | Authenticated in-app Django workspace |
| opportunities | Opportunities | فرصت‌های زیر بازار | Authenticated in-app Django workspace |
| neighborhood | Neighborhood | بازه قیمت محله | Authenticated in-app Django workspace |

Additionally Android retains `Compare` (native sale/rent price-per-square-meter calculation). Its **separate** Django `/workspace/compare/` dataset-comparison tool now opens through the same authenticated in-app bridge, with loading and error feedback.

## Authentication and honesty

The five dataset-/map-dependent tools do not invent market results or read private data through an insecure public URL. They request the existing authenticated `POST workspace/bridge` endpoint, with a server-validated path such as `/workspace/tools/?tool=pricing`, then open the one-time URL inside the app's `WorkspaceWebScreen`. All backend dataset access, confidence, permissions and logic remain in Django.

Those five tools have functional **in-app access**, but are not yet standalone native Android implementations. New native dataset APIs should be designed and deployed before replacing the bridge. Do not claim otherwise.

## User experience

- Responsive header, categories and searchable 13-item catalog
- 8 native arithmetic tools with editable defaults, localized numeric inputs, validation, solid actions and read-only results
- Sale/rent toggle for comparison
- Shared global navigation visible on the native tools catalog and calculator routes
- Web-backed tools explicitly marked with a real-market-data label

## Formula parity caveats

- Rent commission: `monthlyRent * eachPartyShare / 100` (configured percentages, no claim of current statutory tariff)
- Sale commission: `price * buyerPct / 100 + price * sellerPct / 100`
- Deposit/rent conversion: selected exchange ratio (default 30)
- Mixed rent: `deposit + rent * ratio`
- Discount: `price * percent / 100`, percent 0..100
- Budget: `budget / pricePerSqm` or `budget / area`, with affordability check
- Compare: Django's `round(((B-A)/A)*100, 1)` percentage; supports sale and rent with full-deposit equivalence

These outputs are **estimates**. The data-dependent tools are server-driven; no client-side faux valuations.

## Verification

- Unit tests: `feature/tools/ToolsCalculationsTest.kt` (14 scenarios)
- Previews: 360dp and 412dp tools header/cards and calculators
- Required before shipping: `./gradlew testDirectDebugUnitTest assembleDirectDebug` and physical-phone review of keyboard/insets, WebView bridge and long price strings
- GitHub workflow is manual-only: Actions → Build Release APK → Run workflow
