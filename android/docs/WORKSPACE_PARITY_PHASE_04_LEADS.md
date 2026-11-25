# Phase 04 — Marketplace customer requests and leads

## Implementation
- Native Compose inbox for listing inquiries and storefront requests, server-side pagination, search, source and status filters, new/all counters and property-specific filtering.
- Detail sheet with original request, call action, linked property/contact (only when authorized), explicit CRM conversion with duplicate-phone safeguards and no new contact when already linked.
- Advisor assignment reuses CRM agency assignment, active subscription/hub access and role checks; assignment updates the CRM owner and notifies the receiving advisor.
- Lead status, follow-up dates (1/3/7/14 days), and lead-specific CRM activity timeline.
- Owned active CRM property matching against consented, open buyer requests, including non-published personal files. Sale budget, separate rental deposit/monthly rent ceilings, city, district, area, rooms and required amenities are checked on server.
- Public buyer matches are anonymous: no name, phone, private message or contact conversion without separate authorization. Applicant requests are not edited by publishers.
- Native notification center/FCM integration for new leads, assigned leads and matched buyer requests. Deep links route to inbox or the matched property's match tab. Uses existing notification preferences, deduplication and notification scheduler (bounded rotating batches); no new ChatGPT schedule or production deployment.
- New endpoints under `marketplace/publisher/inbox`, `inbox/{kind}/{id}`, `advisors`, `matches/{property_id}`.

## Acceptance
Backend and Android contract tests added. Repository changes committed to main. Actual test execution, APK build, device rendering and FCM delivery require validation; do not claim runtime verification before those checks. Existing notification scheduler must be running on server and FCM configured. 
Test: mixed source inbox, source collision, property filter, permission denial, conversion twice, duplicate phone ambiguity, assign with active agency and verify advisor receives lead, follow-up and timeline, reject foreign property, independent deposit/rent limits including zero, no applicant identity in matches, new lead push and matched deep link. Next phase: Divar connection and owner phone retrieval.
