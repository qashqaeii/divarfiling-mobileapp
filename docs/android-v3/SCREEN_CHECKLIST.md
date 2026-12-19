# چک‌لیست جامع بازطراحی Android 3.0

مبنای ممیزی: main در `ced1beaf05e089080c777fcff821ba3aee649d2d`، نسخه 2.7.12 (62). منبع قطعی مقصدها: `android/app/src/main/java/ir/divarfiling/mobile/navigation/DivarFilingNavHost.kt`. ۷۲ مقصد composable واقعی (نه ۵۲ در مستند قدیم). MAIN فقط ثابت مسیر است و مقصد ثبت‌شده نیست. مسیر پارامتری یک مقصد است، نه تعداد نامحدود صفحات. تیک فقط بعد از DoD استاندارد زده شود؛ این مرحله هیچ صفحه‌ای را بازطراحی نکرده است.

## زیرساخت (قبل از صفحات)
- [ ] Foundation: semantic colors، Vazirmatn، spacing/density، shape، elevation، light/dark، سطح ساده
- [ ] Scaffold/header/bottom navigation/insets/IME/آیکون‌ها
- [ ] فیلد و فرم، کارت و row، chip و badge، picker، toolbar، sheet/dialog، loading/empty/error/locked/offline، snackbar و CTA
- [ ] پوشش 360/393/600dp، font scale، TalkBack و معیار baseline

## میزکار و ناوبری

- [ ] 01 — میزکار اصلی — `HOME` — `home`
- [ ] 02 — بیشتر — `MORE` — `more`
- [ ] 03 — جستجوی سراسری — `GLOBAL_SEARCH` — `search/global`
- [ ] 04 — مرکز CRM — `CRM` — `crm`
- [ ] 05 — امروز و پیگیری‌ها — `CRM_TODAY` — `crm/today`
- [ ] 06 — تقویم — `CALENDAR` — `calendar`
- [ ] 07 — اعلان‌ها — `NOTIFICATIONS` — `notifications`

## مخاطبین و CRM

- [ ] 08 — لیست مخاطبین — `CRM_CONTACTS` — `crm/contacts?customerType={customerType}`
- [ ] 09 — پرونده مخاطب و پیشنهادها — `CRM_CONTACT_DETAIL` — `crm/contacts/{contactId}?openMatches={openMatches}`
- [ ] 10 — مخاطبین تکراری — `CRM_DUPLICATES` — `crm/duplicates`
- [ ] 11 — ورود اطلاعات مخاطب یا ملک — `CRM_IMPORT` — `crm/import?kind={kind}`
- [ ] 12 — اتوماسیون — `CRM_AUTOMATION` — `crm/automation`
- [ ] 13 — تعارض همگام‌سازی — `SYNC_CONFLICTS` — `sync/conflicts`
- [ ] 14 — قالب پیام — `TEMPLATES` — `templates`

## املاک شخصی

- [ ] 15 — فهرست املاک شخصی — `CRM_PROPERTIES` — `crm/properties`
- [ ] 16 — پرونده ملک — `CRM_PROPERTY_DETAIL` — `crm/properties/{propertyId}?openEdit={openEdit}`
- [ ] 17 — نقشه املاک شخصی — `CRM_PROPERTY_MAP` — `crm/properties/map`
- [ ] 18 — استودیو محتوای ملک — `CRM_PROPERTY_CONTENT_STUDIO` — `crm/properties/{propertyId}/content-studio`

## فایلینگ

- [ ] 19 — مجموعه فایل‌ها — `FILING` — `filing`
- [ ] 20 — آگهی‌های مجموعه — `FILING_LISTINGS` — `filing/{datasetId}`
- [ ] 21 — جزئیات آگهی — `FILING_LISTING_DETAIL` — `filing/listing/{token}`
- [ ] 22 — جستجوی فایلینگ — `FILING_SEARCH` — `filing/search?query={query}`
- [ ] 23 — هشدار ماندگاری فایل — `FILING_RETENTION_WARNINGS` — `filing/retention-warnings`
- [ ] 24 — تحلیل مجموعه — `FILING_INSIGHTS` — `filing/{datasetId}/insights?mapHandoff={mapHandoff}`
- [ ] 25 — نقشه مجموعه — `FILING_MAP` — `filing/{datasetId}/map`

## استخراج

- [ ] 26 — استخراج موبایل — `EXTRACT` — `extract`
- [ ] 27 — استخراج ابری — `CLOUD_EXTRACT` — `cloud-extract`
- [ ] 28 — استخراج زمان‌بندی‌شده — `EXTRACT_SCHEDULES` — `extract/schedules`

## معاملات و قراردادها

- [ ] 29 — لیست معاملات — `CRM_DEALS` — `crm/deals?customerId={customerId}&propertyId={propertyId}&openCreate={openCreate}`
- [ ] 30 — پرونده معامله — `CRM_DEAL_DETAIL` — `crm/deals/{dealId}`
- [ ] 31 — داشبورد مالی — `CRM_DEALS_FINANCE` — `crm/deals/finance`
- [ ] 32 — مرکز قراردادها — `CRM_CONTRACTS` — `crm/contracts`
- [ ] 33 — ایجاد قرارداد — `CRM_CONTRACT_CREATE` — `crm/contracts/create?dealId={dealId}`
- [ ] 34 — پرونده قرارداد — `CRM_CONTRACT_DETAIL` — `crm/contracts/{contractId}`
- [ ] 35 — تکمیل قرارداد — `CRM_CONTRACT_WIZARD` — `crm/contracts/{contractId}/wizard`
- [ ] 36 — تحویل ملک — `CRM_CONTRACT_HANDOVER` — `crm/contracts/{contractId}/handover/{handoverId}`
- [ ] 37 — PDF قرارداد یا تحویل — `CRM_CONTRACT_PDF` — `crm/contracts/{contractId}/pdf?title={title}&handoverId={handoverId}`

## آژانس و تیم

- [ ] 38 — میزکار آژانس — `TEAM` — `team`
- [ ] 39 — اعضا — `TEAM_MEMBERS` — `team/members`
- [ ] 40 — پرونده مشاور — `TEAM_ADVISOR` — `team/advisors/{memberId}`
- [ ] 41 — عملکرد — `TEAM_PERFORMANCE` — `team/performance`
- [ ] 42 — ظرفیت اعضا — `TEAM_SEATS` — `team/seats`
- [ ] 43 — تنظیمات پیشرفته — `TEAM_ADVANCED` — `team/advanced`
- [ ] 44 — فعالیت‌ها — `TEAM_ACTIVITY` — `team/activity`
- [ ] 45 — قراردادهای آژانس — `TEAM_CONTRACTS` — `team/contracts`
- [ ] 46 — پروفایل آژانس — `TEAM_PROFILE` — `team/profile`
- [ ] 47 — حسابرسی فعالیت — `TEAM_AUDIT` — `team/audit`
- [ ] 48 — پذیرش دعوت — `TEAM_INVITE` — `team/invite/{token}`
- [ ] 49 — اطلاعیه‌ها — `TEAM_ANNOUNCEMENTS` — `team/announcements`
- [ ] 50 — صندوق ورودی — `TEAM_INBOX` — `team/inbox`
- [ ] 51 — پیام‌های تیمی — `TEAM_MESSAGES` — `team/messages`
- [ ] 52 — گفتگو — `TEAM_THREAD` — `team/messages/{threadId}`
- [ ] 53 — هشدارهای هوشمند (sheet مقصددار) — `TEAM_SMART_ALERTS` — `team/smart-alerts`
- [ ] 54 — فضای اشتراکی — `TEAM_SPACE` — `team/space`
- [ ] 55 — لیست فضای اشتراکی — `TEAM_SPACE_BROWSE` — `team/space/browse/{tab}`
- [ ] 56 — جزئیات مورد اشتراکی — `TEAM_SPACE_DETAIL` — `team/space/{itemId}`

## ابزارها و AI

- [ ] 57 — مرکز ابزارها — `TOOLS` — `tools`
- [ ] 58 — مسیر مشترک ابزار تخصصی (۱۳ نوع) — `TOOL_CALCULATOR` — `tools/{toolId}`
- [ ] 59 — دستیار هوش مصنوعی — `AI` — `ai?contactId={contactId}&listingToken={listingToken}&mode={mode}`

## بازار و سایت‌ساز

- [ ] 60 — انتشار ملک — `MARKETPLACE_PUBLISHER` — `marketplace/publisher`
- [ ] 61 — سرنخ‌ها و تطبیق بازار — `MARKETPLACE_LEADS` — `marketplace/leads/{propertyId}?matches={matches}`
- [ ] 62 — ویترین مشاور یا آژانس — `MARKETPLACE_STOREFRONT` — `marketplace/storefront/{kind}`
- [ ] 63 — سایت‌ساز — `WEBSITE_BUILDER` — `workspace/website-builder`
- [ ] 64 — پل نمایش صفحات وب (همه عناوین و حالت‌های واقعی) — `WORKSPACE_WEB` — `workspace/web?bridgeUrl={bridgeUrl}&webTitle={webTitle}`

## حساب و پشتیبانی

- [ ] 65 — ورود حساب — `LOGIN` — `login`
- [ ] 66 — تنظیمات — `SETTINGS` — `settings`
- [ ] 67 — تنظیم عملیات پس از تماس — `POST_CALL_SETUP` — `settings/post-call-setup`
- [ ] 68 — اشتراک و پلن‌ها — `PLANS` — `plans`
- [ ] 69 — راهنمای نصب — `SETTINGS_INSTALL_HELP` — `settings/install-help`
- [ ] 70 — انجمن — `FORUM` — `forum`
- [ ] 71 — تیکت‌ها — `SUPPORT` — `support`
- [ ] 72 — جزئیات تیکت — `SUPPORT_DETAIL` — `support/{ticketId}`

## انواع واقعی ابزار (زیر مسیر TOOL_CALCULATOR؛ ToolsModels.kt)
- [ ] دسترسی‌های اطراف — `NearbyAccess`
- [ ] رهن ترکیبی — `MixedRent`
- [ ] تبدیل رهن و اجاره — `DepositConvert`
- [ ] متراژ و قیمت — `AreaPrice`
- [ ] مقایسه دو آگهی — `Compare`
- [ ] تخفیف و مذاکره — `Discount`
- [ ] کمیسیون فروش — `SalesCommission`
- [ ] کمیسیون اجاره — `RentCommission`
- [ ] بودجه مشتری — `Budget`
- [ ] قیمت‌گذاری هوشمند — `Pricing`
- [ ] ارزیابی آنی آگهی — `Evaluate`
- [ ] فرصت‌های زیر بازار — `Opportunities`
- [ ] بازه قیمت محله — `Neighborhood`
- [ ] مسیر ویژه GeoToolsScreen و مقایسه پیشرفته در WorkspaceWebScreen؛ کنترل بازگشت، خطا، loading، داده واقعی.

## زیرصفحات/مودال‌های تأییدشده از سورس
هر نام زیر یک سطح UI یا یک usage واقعی است؛ اجزای مشترک را یک بار استاندارد و در هر صفحه بررسی کن. این بخش inventory اولیه source-level است، نه ادعای اینکه تمام حالت‌های داخلی پویا یا مقصدهای وب enumerated شده‌اند. قبل از هر slice، تمام composableها، stateهای show/open، tabها، pickerها و URLهای bridge همان feature را تکمیل کن. از حذف عملکرد برای کاهش ارتفاع جلوگیری کن.

### feature/crm/PropertyScreens.kt
- [ ] `MarketplacePublicationSheet`
- [ ] `DivarImportSheet`
- [ ] `ArchiveReactivationDueSheet`
- [ ] `PropertyCabinetsManageSheet`
- [ ] `PropertyCabinetFormSheet`
- [ ] `PropertyFoldersManageSheet`
- [ ] `PropertyFolderFormSheet`
- [ ] `PropertyFormSheet`
- [ ] `DfExportSheet`
- [ ] `PropertyTeamShareSheet`
- [ ] `AgencySpacePublishSheet`
- [ ] `DossierShareSheet`
- [ ] `PropertyLocationMapPickerSheet`
- [ ] `PublicShareSettingsSheet`
- [ ] `PropertyLinkContactSheet`
- [ ] `ContactPickerSheet`
- [ ] `PropertyContactMatchesSheet`
- [ ] `PropertySuggestionResultSheet`

### feature/crm/CrmScreens.kt
- [ ] `ContactBulkRestoreSheet`
- [ ] `ContactBulkArchiveSheet`
- [ ] `ArchiveReactivationDueSheet`
- [ ] `ContactsSearchFilterPanel`
- [ ] `DeviceContactsSheet`
- [ ] `ContactQuickLeadSheet`
- [ ] `ContactsExportSheet`
- [ ] `TodayNewTaskSheet`

### feature/crm/ContactDetailScreen.kt
- [ ] `ContactNoteSheet`
- [ ] `ContactReminderSheet`
- [ ] `SingleDeviceContactSheet`
- [ ] `ContactEditSheet`
- [ ] `ActivityLogSheet`
- [ ] `SendFilingSheet`
- [ ] `ContactTeamAssignSheet`
- [ ] `AgencySpacePublishSheet`
- [ ] `ContactMatchesSheet`
- [ ] `ContactSmartMessageSheet`
- [ ] `ContactArchiveSheet`
- [ ] `ArchiveReactivationDueSheet`
- [ ] `ContactRestoreSheet`

### feature/filing/ListingDetailScreen.kt
- [ ] `DossierShareSheet`
- [ ] `ContactPickerSheet`
- [ ] `ListingSendSheet`
- [ ] `ListingOwnerPhoneSheet`
- [ ] `ContactReminderSheet`
- [ ] `ListingEditSheet`
- [ ] `ListingNotesSheet`
- [ ] `PublicShareSettingsSheet`
- [ ] `ListingPersonalFolderPickerSheet`
- [ ] `AdvertiserAnalysisSheet`
- [ ] `ListingDeleteConfirmSheet`
- [ ] `ListingDetailCommandPanel`

### feature/filing/FilingScreens.kt
- [ ] `FilingSearchFilterPanel`
- [ ] `DfExportSheet`
- [ ] `ListingComparisonPanel`
- [ ] `FilingInputSheet`
- [ ] `ListingFiltersSheet`
- [ ] `ListingsSearchFilterPanel`
- [ ] `FilingDatasetSelectorSheet`

### feature/update/AppUpdateSheet.kt
- [ ] `AppUpdateSheet`

### feature/crm/components/ContactMatchesSheet.kt
- [ ] `ContactMatchesSheet`
- [ ] `TemplateQuickPicker`

### feature/crm/components/PropertyContactMatchesSheet.kt
- [ ] `PropertyContactMatchesSheet`

### feature/crm/components/PropertyFormSheet.kt
- [ ] `PropertyFormSheet`
- [ ] `PropertyLocationMapPickerSheet`

### feature/crm/components/ContactEditSheet.kt
- [ ] `ContactEditSheet`

### feature/crm/components/PropertyDetailTabs.kt
- [ ] `PropertyDossierPanel`
- [ ] `PropertyContactsPanel`
- [ ] `PropertySpecsPanel`
- [ ] `PropertyNotesPanel`
- [ ] `PropertyDocumentsPanel`
- [ ] `PropertyFolderPicker`
- [ ] `PropertyFileAccessPanel`
- [ ] `PropertyAmenitiesPanel`
- [ ] `PropertyLinkContactSheet`

### feature/contracts/ContractsScreens.kt
- [ ] `ContractFiltersBottomSheet`

### feature/crm/DealsScreens.kt
- [ ] `DealsSearchFilterPanel`
- [ ] `DealCreateSheet`
- [ ] `DealStagesEditorSheet`
- [ ] `DealNextActionSheet`
- [ ] `DealFollowUpSheet`
- [ ] `DealEditSheet`
- [ ] `DealFinanceSheet`
- [ ] `DealLostReasonSheet`
- [ ] `DealCommissionSplitSheet`

### feature/settings/SettingsScreen.kt
- [ ] `AvatarPickerSheet`
- [ ] `ProfileEditSheet`
- [ ] `DigestHourPicker`

### feature/forum/ForumScreen.kt
- [ ] `ForumMessageContextSheet`
- [ ] `ForumReportSheet`
- [ ] `ForumProfileSheet`
- [ ] `ForumSearchPanel`

### feature/team/AgencySpaceScreens.kt
- [ ] `AgencySpaceAnalyticsPanel`
- [ ] `AgencyCollaborationSheet`
- [ ] `AgencyUrgentSheet`
- [ ] `AgencySharedMapSheet`
- [ ] `AgencySmartAlertsSheet`
- [ ] `AgencyTeamMatchesSheet`
- [ ] `AgencySpaceFilterSheet`
- [ ] `AgencyCollaborationRequestSheet`
- [ ] `AgencyAvailabilitySheet`
- [ ] `AgencyPropertyNotesSheet`
- [ ] `AgencyPropertyActivitySheet`
- [ ] `AgencySpaceEditAccessSheet`

## سطوح خارج از route و پوشش تکمیلی الزامی
- [ ] Splash/session restore، AppUpdateGate و AppUpdateSheet (نسخه اختیاری/اجباری، دانلود/خطا/نصب)
- [ ] PostCallInAppOverlay و مجوزهای مرتبط، حالت پس از تماس
- [ ] تمام variantهای routeهای پارامتری: customerType / openMatches / openEdit / openCreate / kind / matches / mapHandoff / tab / mode و deep link معتبر/نامعتبر
- [ ] تمام زیرتب‌ها، فرم‌ها، تأییدیه‌ها، وضعیت‌ها و گردش‌های پرداخت/اشتراک، مجوز/نقش، تیم، استخراج، AI، پشتیبانی، رندر وب واقعی؛ جزئیات از source هر slice استخراج شود.
- [ ] کنترل پوشش مسیرها بعد از هر تغییر NavHost: اختلاف مجموعه routeهای composable با checklist صفر یا تغییر مستند و تاییدشده باشد.

## کنترل مرجع بصری (برای همه صفحه‌ها)
- [ ] فقط از تراکم و سلسله‌مراتب تصاویر مرجع الگوبرداری شده؛ امکانات و برند فایلینگ دیوار تغییر نکرده است.
- [ ] هدر فشرده، CTA اصلی زودهنگام، تب‌های یک‌ردیفی در عرض معمول، بدون کارت و تزئین اضافی.
- [ ] رنگ‌ها و فونت فعلی، RTL، Light/Dark، حالت‌های empty/loading/error و تمام عملیات قبلی محفوظ‌اند.
- [ ] 360/393dp، فونت بزرگ، IME، Back و TalkBack بررسی شده یا NOT RUN مستند است.
