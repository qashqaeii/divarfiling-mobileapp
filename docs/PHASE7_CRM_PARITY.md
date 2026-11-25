# Phase 7 — CRM parity and reliability

## Completed implementation increments (source, verification pending)
- Native CRM automation: existing Django rule model and runner, owner-only rule CRUD, presets, active/inactive filters, exact preview, explicit version-bound manual execution, cooldown, last-run Jalali timestamps, sticky editor footer, safe disabled defaults. Last rule must be disabled rather than deleted because web scheduler can recreate a default.
- Shared automation runner: row locks, current user CRM scope, eligibility recheck, scheduler interval recheck.
- Native contact/property imports: CRM hub and direct list entries, document picker, explicit confirmation, CSV/XLSX (2 MiB, 1,000 rows, 100 columns), bounded XLSX archive expansion, existing Django import engines, owner+kind+file digest receipt, private property draft defaults. Exact same file returns original receipt; to intentionally import changed contents use a changed file. Web import and sample-template bridge retained.
- Offline CRM: single serialized push acknowledgement path, only submitted acknowledged IDs removed, conflicts preserved and retry fairness, full queue count, malformed payload isolation, cancellation propagation, repeated/missing pull cursor guard, contact/deal tombstone handling, no unfiltered cache for a filtered/unauthorized request. Full typed offline contact edits; only preconnection failures are queued, not definitive HTTP rejections or ambiguous timeouts.
- Added backend and Android regression tests for new paths (not yet executed).

## Existing native capabilities inventoried
Contact/profile/requirements and two-way paginated matching, personal property create/edit/archive/folders and sharing, rental renewal, reminders and calendar, deal journey/checklists/stages/finance, contract wizard/handover, agency roles and messages, smart commands, existing sync protocol. Existing screens and API paths were inspected; runtime parity not established.

## Remaining phase 7 work
- End-to-end contact and property matching/filter parity (multi-type requirements, scope, saved filters and pagination), contact merge, native import template/download improvements and row-level validation UX.
- Contract/deal/agency permissions and workflow parity audit, including every shared/read-only role and state transition.
- Complete voice-input parity audit across forms and assistant, calendar/reminder recurrence and offline UX.
- Sync conflict resolution UI (retained conflicts are not automatically overwritten or discarded), revision-aware edit conflicts, account/session transition races, reconciliation of server deletions without tombstones.
- Staging integration, full Android build, backend test suites and actual device testing (RTL, dark mode, large font, narrow phones, rotation, failure states).
- Backend migrations required: ai_workspace/0006 (phase 6), mobile_api/0008 (phase 7). Do not deploy until migrations and tests have passed.
- Release workflow intentionally remains manual, no production deployment, version bump or signed APK produced here.

## Acceptance checks
- Django: mobile_api.tests.test_crm_automation_mobile, mobile_api.tests.test_crm_import_mobile, existing CRM and sync regression tests; manage.py check; makemigrations --check.
- Android: testDirectDebugUnitTest, lintDirectDebug and signed full workflow. Verify newly added routes, sticky forms, rule preview/run, import receipt replay, cancellation, partial sync acknowledgement, archived contact removal.
