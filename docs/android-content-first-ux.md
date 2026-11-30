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
