# Android final quality gate

Scope: premium polish phases 1–10, without changing the brand or API contract.
Reference baseline: 4aee9dddb8dea12e2c194d2607ad1fdfaa50fa88.
Phase 9 baseline: d2275a11b93a6cfcaf9ca1a7acf13f36f0fba0ba.

## Build gate (GitHub Actions)

The existing Build Release APK workflow runs on push and PR to main. It must pass
`lintDirectDebug testDirectDebugUnitTest assembleDirectDebug` on the exact commit
under review. The debug verification job now retains available lint/test reports
for 14 days, including on failures. The job summary records the actual step
outcome and source commit. An artifact by itself is not proof of a successful build.

A signed release is a separate manual workflow. Use full mode only after the
debug gate and device acceptance pass. Verify the APK signature and confirm
the version/code and upgrade path before distribution. Do not publish or bump
the version just to mark this document complete.

## Device acceptance matrix

Status at handoff: NOT RUN (no device/emulator in this connector session).
Test at 320/360/393dp and a wider screen, light/dark, normal and 1.5x font scale,
with RTL, keyboard and Android gesture navigation. Capture screenshots or videos
for any failures; record device, OS, build SHA and reproduction steps.

| Area | Required acceptance |
|---|---|
| Home/auth | Login password/OTP/register/recovery, back, keyboard, long names, home KPI/quick actions, initial/loading/error states |
| Navigation | Every tab and deep link, back stack, IME, bottom bar insets, no overlapping controls |
| Filing | Long location group titles/counts, dataset pagination, search/filter, compare, favorites, gallery, map, image retry and signed URLs |
| Extraction | Start, active robot/progress, cancel, limit/license gates, successful dataset open and another extraction, cloud status and schedules |
| CRM | Contact, requirement fields and money caret, archive/selection, import from Divar, matching both directions and pagination, submit/share |
| Today/calendar/deals | Completed/overdue task actions, reminder without phone, create/reminder/visit, day/week/month, deal dossier and status |
| Agency | Owner/secretary/advisor boundaries, team seats/invites, advisor 360, performance and shared space |
| Professional | Insights, calculator result scroll, contracts/handover, marketplace, AI and poster canvas |
| System | Notifications with empty/nonempty inbox, support reply/attachment and refresh, settings, plan checkout and payment return |
| Post-call/update | Incoming/outgoing/missed, app foreground/background/closed, permission states, duplicate contact, save/busy, forced/optional APK update, integrity/installer |
| Accessibility | TalkBack labels/order, 48dp actionable targets, large text, contrast, RTL mixed text, reduced animation settings |
| Performance | Repeated scroll/navigation, list keys, network slow/offline/retry, rotation/resume, frame pacing and image memory |

## Exit criteria

- Exact main SHA has passing debug lint, unit tests and assemble.
- No unresolved crashes, data loss, broken payment/permission workflows, or
  blocked primary actions.
- Device matrix passes; visual evidence reviewed in both themes.
- Remaining visual issues and measurements documented, with no unsupported
  claim of WCAG conformance, frame-rate or device coverage.
- Release version bump and production distribution separately authorized.

## Handoff evidence

Source/diff review: targeted static review completed; not a compiler run.
GitHub push-run result: NOT VERIFIED through connector (PR-run lookup does not
report main push executions). Inspect the Actions run for the exact SHA.
Release build, device acceptance, performance and screenshot checks: NOT RUN.
