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
| nearby_access | NearbyAccess | دسترسی‌های اطراف | Native Compose + authenticated Django geo APIs |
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

The four remaining dataset-dependent tools do not invent market results or read private data through an insecure public URL. They request the existing authenticated `POST workspace/bridge` endpoint, with a server-validated path such as `/workspace/tools/?tool=pricing`, then open the one-time URL inside the app's `WorkspaceWebScreen`. All backend dataset access, confidence, permissions and logic remain in Django.

Those four dataset tools have functional **in-app access**, but are not yet standalone native Android implementations. NearbyAccess now opens a native Compose map, reverse address and POI catalog backed by the licensed mobile endpoints `tools/geo/accessibility` and `tools/geo/reverse`. New native dataset APIs should be designed and deployed before replacing the bridge. Do not claim otherwise.

## User experience

- Responsive header, searchable 13-item catalog and 48dp-centered category controls
- Django-matched high-frequency shortcuts: nearby access, mixed rent, and pricing
- 8 native arithmetic tools with localized amounts, editable rates, validation and high-contrast calculation actions
- Inputs survive configuration recreation; computing dismisses the keyboard for a clear result view
- Copyable, Persian-digit formatted results with visible "copied" feedback
- Sale/rent toggle with separately labelled "آگهی اول" and "آگهی دوم" fields
- Shared global bottom navigation on tools, native calculators and authenticated market WebViews
- Web-backed tools explicitly distinguish their real Django dataset source; they do not produce synthetic market calculations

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

- Unit tests: `feature/tools/ToolsCalculationsTest.kt` (19 scenarios, including long-value limits and commission validation)
- Previews: 360dp and 412dp tools header/cards and calculators
- Required before shipping: `./gradlew testDirectDebugUnitTest assembleDirectDebug` and physical-phone review of keyboard/insets, WebView bridge and long price strings
- GitHub workflow is manual-only: Actions → Build Release APK → Run workflow

## Final polish checkpoint (2026-11-11)

Verified against the live repository source files:
`templates/workspace/tools/index.html` contains 12 visible tool-navigation keys,
and Android's catalog covers all 12 plus standalone `compare`. The Django
template also contains a hidden comparison panel; that is **not** a thirteenth
active Django navigation entry.

This parity is a combination of **8 native calculators + 5 authenticated
Django market tools**, not 13 standalone native screens. The separate advanced
comparison continues to use Django's secure WebView bridge.

### Manual release QA still required

1. Build via Gradle or the manual GitHub Actions release workflow. Static
   syntax checks, commits and source comparisons alone do not certify a build.
2. Check 360dp/412dp screens, large Persian font sizes and long monetary values.
3. Check sale-to-rent mode switching and restoring input after rotation.
4. Calculate and copy each result; verify focus and keyboard dismissal.
5. Open all five data-backed tools with valid and expired sessions; verify
   failure banners and bottom navigation. No fake market results are allowed.
