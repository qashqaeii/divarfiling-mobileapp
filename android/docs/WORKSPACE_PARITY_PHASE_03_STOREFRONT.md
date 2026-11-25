# Phase 03 — Consultant and agency storefronts

## Implemented scope

- Native storefront dashboard reachable from Marketplace Publisher and agency advanced settings (agency scoped route).
- Consultant profile: headline, bio, unique slug, specialties, cities/districts, transaction modes, experience, work phone visibility, social links visibility, brand accent, public visibility.
- Agency profile: headline, bio, office phone visibility, office map and cooperation settings, brand accent, public visibility. Uses existing agency entitlement for all reads/writes.
- Featured active listings, up to 24, validated against the relevant storefront scope.
- Cover, consultant photo and agency logo upload/delete. Images are bounded and decoded/re-encoded server-side; identity uses existing workspace settings, not a parallel profile.
- Native preview of saved public-facing fields even for private storefronts; copy/share/open public link when enabled.
- Real server counters: lifetime views, active listings, total/new/recent (7-day) requests and profile completion.
- Scoped request inbox, search, status filter, pagination, mark followed-up/reopen, call via dialer, open linked property/contact when available.
- Shared Compose design system, Persian labels, RTL, dark/light theme components, modal footer, loading/error/empty/retry and mutation feedback.

## Server contract

GET/PATCH marketplace/storefront/manage/{kind}; POST/DELETE cover and identity; GET inbox and PATCH inbox/{id}. No new database migration. Explicit consent is required when activating a private storefront. Agency access follows existing entitlement. Featured listing membership and input constraints validated server-side. Public web routes unchanged. Fixed maximum-length consultant slug collision handling.

## Acceptance

Android and Django contract/permission test sources committed. Static route/DTO/callback verification performed; no Android workflow wait, actual device run or Django test execution in this session. No production deployment.

Device checklist: navigate from personal files > marketplace > storefront; open agency from settings; verify denied advisor/expired agency access; edit both profiles; upload/remove cover, portrait/logo; preview privately; activate with consent; copy/share/open public URL; test featured listing restrictions; filter/search/paginate leads; mark followed-up and reopen; verify counts and no cross-scope data; inspect narrow displays and dark/light RTL.

Next phase: marketplace customer requests and leads, including CRM conversion, assignment, matching and notifications.
