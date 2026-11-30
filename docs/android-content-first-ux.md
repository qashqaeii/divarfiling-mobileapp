# Android content-first UI/UX refresh

## Design principles
- Main work content first; one compact header, search, scoped filters, primary action. No mandatory scrolling through promotional or management modules.
- Preserve all routes, actions, permissions, pagination and server data. Secondary actions use compact sheets; no stacked dialogs for organizer management. Use existing theme, typography and native components; no new API.
- Verify at 320/360/411dp, RTL, light/dark, large fonts, keyboard open and bottom navigation; do not equate code changes with device acceptance.

## Roadmap
1. Personal files (this commit): move marketplace entry, import/export, metrics, organization and archive dashboard into tools/filters sheets; expose compact assistant, map and creation directly; first result follows the search/scope/actions; no card shadow or decorative gradient, duplicate action beside image rather than forcing badge wraps.
2. Contacts, owners and CRM list hierarchy.
3. Dataset hub, listings and global filing search.
4. Listing/property/contact detail and actions.
5. Home, today, reminders, calendar.
6. Map and intelligence navigation/results.
7. Extract, schedule and status.
8. Deals, contracts, team/agency, marketplace.
9. Tools, support, settings and shared sheets.
10. Build, regression, device visual acceptance and performance.

## Acceptance for step 1
- Current/all/archived scope, search, saved filters, city/type/status, archive due filters, folder/cabinet management, import, Divar link, export security, marketplace, assistant, map, creation, selection and bulk actions remain reachable.
- Verify first property visible without scrolling on typical phone with loaded results and normal font; small/large-font screens tested separately. No device test executed here.

## Step 2 — contacts, owners and CRM hub
- Contact search and scope first, compact assistant/create/tools; role-specific owner heading replaces banner. Advanced filters, saved searches, archive due controls, quick-filter counts and data transfer remain in separate sheets. Explicit paging remains available when local results are empty; filtered count describes loaded contacts, not server-wide matches.
- CRM hub compact main task row and four workspace tiles; all destinations are available while counts load; secondary routes remain in tool rows. Removed decorative gradients and action wells from contact cards; actual contact actions and archive/selection flows remain. No API or schema changes. Build/device verification pending.

## Step 3 — filing hub, datasets, listing cards and global search
- Dataset list first, search/filter in one row, inline extraction/global-search/stats actions; stats and filters in dedicated sheets. Local filtering keeps explicit pagination, even with no loaded match. Direct per-dataset analysis/map/export; existing delete confirmation retained.
- Listings use compact shared tabs, single search row, count and icon actions for summary/export/comparison; full summary and saved/active filters move to sheets. Horizontal image/price/title cards keep source status, secondary prices, specifications, amenities, market value, retention and share/Divar actions; no shadows or heavy image gradient. Global filing search forwards typed queries and separates map from header in layout. No backend changes. Build/device QA pending.

## Step 4 — property, extracted listing and contact detail
- Extracted listings: compact navigation/favorite header; explicit overview, specifications/location, owner/notes and analysis sections; all prior section callbacks retained. Smaller gallery after key data, single photo fills gallery width; full-screen gallery retained. Flat price cards and reduced visual chrome. Retention warning remains visible across tabs.
- Personal property: title and edit/back in compact header; media only in overview, compact price/metrics/actions, tabs before quick tools; all existing folder, archive, contacts, notes, documents, AI and marketplace routes preserved.
- Contacts: remove decorative hero background and action wells, four visible sections for dossier, follow-up/deals, files and history/documents; lazy lists and existing callbacks retained; explicit empty-state actions. Shared section selector supports large text and RTL. No API changes; build and on-device acceptance pending.

## Step 5 — daily work, reminders and calendar
- Home: today entry and up to three tasks ahead of other content, compact quick actions, no duplicate Today priority card, separate stats/performance sheet. Important update/sync/error banners and post-call onboarding remain; recent files, notifications and full task navigation preserved.
- Today: compact date header, inline new reminder and assistant, two-column count filters, search, tasks. Existing completion, postpone, call, WhatsApp and contact routes retained, including completed-count-only fallback. Flat cards and visible actions.
- Calendar: week-first, compact day/week/month and today controls, inline reminder creation, no duplicated overview, agenda shows range count only when known, reduced cell/card height. Correct Saturday-first weekday alignment for month and week. Selecting another day within the same requested week/month avoids redundant API fetch. Day/month modes, date selection, recurrence, edit/delete/complete/snooze retained. Added range tests; build and device acceptance pending.

## Step 6 — map and intelligence workspace
- Map: remove redundant navigation row; workspace destinations and contextual actions in header menu; single stable 56dp status/results row, scoped analysis remains direct. Native clipping, debounce, marker callbacks and drawing are untouched. Return to cells also reachable with a drawn selection. Detailed server error remains accessible. Legend and layer sheets use compact scaffold, preview is price-first and compact, results list retains paging/sort/search/scroll.
- Analysis: shared compact workspace tabs and header, pinned report selector and filter entry; all ten sections in three groups, active sale/rent and geometry scope retained. Legacy analysis is now an explicit alternate mode (independent filters). Price charts grouped into distribution/density/comparison without changing data/calculations. Code-only; CI and device visual acceptance pending.

## Step 7 — extraction and schedules
- Local extraction: compact summary of location, transaction/category, filters, batch and scheduling; dedicated sheets reuse existing callbacks. Changes are live, not transactional. Keep quota/license gates, desktop link, fixed start/cancel, result and progress; hide editing during an active run. Robot animation retained, smaller footprint.
- Schedule list: compact header, active/paused/running filters and counts; statistics in separate sheet, readable filter labels without chip overflow, single action row, confirm deletion, prevent immediate repeat during reported running state. Existing run history, enable/disable and API refresh remain.
- Cloud extraction: requests list first; new request in a dedicated form sheet, existing submission validation and dataset navigation retained. No extraction algorithm, API or backend changes. Build and on-device QA pending.

## Step 8 — deals, contracts, agency and marketplace
- Deals: compact create/finance/tools, separate filters/saved filters/statistics, stage strip includes zero-count stages and all-stage reset, grouped cards and explicit paging. Existing detail-stage transition and duplicate/create flows retained; no drag-and-drop or new backend workflow. Finance grouped into deals, metrics, payouts and forecast; no changes to financial calculations.
- Contracts: single status filter, compact header and create action, retain resume, filters, contract actions, signing and license gate.
- Agency: existing capability-gated destinations first, simplify shared header, roster stats collapsed by default and compact shared-space listing default; all existing permission checks and moderation actions remain.
- Marketplace: listing-first, optional stats sheet, expiration warning and all stats, storefront and leads retained. No changes to server permissions, publication or payment APIs. Build/device acceptance pending.

## Step 9 — settings, tools, support, subscriptions and common sheets
- Settings: four section navigation (account/license, notifications, post-call assistant, device/help); retain live settings, avatar/profile and logout. Simplify profile and row decoration.
- Tools: compact header, search first, smaller catalog cards, guide below input/results; no change to tool calculations or market routing.
- Notifications: explicit local filters for loaded action/unread/read groups (read state independent of action requirement); pagination and mark-read/deep-links retained. Counts describe loaded items, not global totals.
- Support: direct create button, one status/count filter; ticket status and timeline collapsible; messages, reply and attachments unchanged.
- Plans: flatten decorative elevation/agency gradient, preserve checkout, license and verified price gates. Shared sheet maximum height respects actual modal constraints as well as the configured screen fraction; keep header/footer and scroll body. No API changes. Build and device QA pending.
