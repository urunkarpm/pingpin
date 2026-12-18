# Changelog

All notable changes to **PingPin** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [3.2.3] - 2026-12-18

### Fixed & Hardened (Alarm Lifecycle, Direct Boot & Query Performance)
- **Single-Task Alarm State Sync**: Updated `AlarmActivity` to refresh Compose state (`activeAlarmId`, `activeIsCheckIn`, `activePortalUrl`) on `onNewIntent` and consistently clear active alarms on back press.
- **Snooze & Working-Day Hardening**: Preserved tomorrow's recurring alarm when snoozing, ensured `workingDaysMask == 0` cancels pending check-in/check-out/eve reminders, and routed non-check-out snoozes safely.
- **Idempotent Alarm Sound Stop**: Guarded `AlarmSoundService.stopAlarm()` against duplicate execution between `ACTION_STOP_ALARM` and `onDestroy()`.
- **Direct Boot & Preference Safety**: Guarded Room DB and WorkManager scheduling in `BootReceiver` behind `UserManagerCompat.isUserUnlocked()` and respected the user's `enabled` alarm preference.
- **Batch Attendance Queries**: Added `getByDates()` in `AttendanceRecordDao`/`AttendanceRepository` to eliminate N+1 database queries in `MakeupWfoManager`.

---

## [3.2.2] - 2026-10-26

### Fixed & Hardened (Silent Alarm Resolution & Self-Healing Pipeline)
- **Self-Healing Alarm Scheduler**: Added persistent Room database fallback in `verifyAndRescheduleAlarmsIfNeeded()` to automatically recover and schedule check-in/check-out alarms even if `SharedPreferences` are desynchronized or cleared.
- **Background & Process-Lifecycle Rescheduling**: Armed alarms on app process startup (`PingPinApplication`) and added periodic 15-minute background validation checks in `WifiCheckWorker` to guarantee one-shot alarm chains never permanently break.
- **Reboot Resilience with `goAsync()`**: Wrapped `BootReceiver` database operations in `goAsync()` to prevent the Android OS from killing the broadcast receiver before alarms are restored on device reboot.
- **Audio Permission & Ringtone Concurrency Fix**: Declared `MODIFY_AUDIO_SETTINGS` permission in `AndroidManifest.xml` to allow alarm volume boosting without security exceptions, and resolved audio playback concurrency in `AlarmSoundService`.
- **In-App Alarm Verification & Testing**: Added next-alarm display indicators and an interactive 5-second test alarm pipeline trigger in Settings -> Health for instant end-to-end diagnosis.

---

## [3.2.1] - 2026-10-13

### Fixed & Hardened (Multitask Alarm Fix & Reliability)
- **Multitask Re-Ringing Prevention**: Excluded `AlarmActivity` from the Recent Apps / Multitasking screen (`android:excludeFromRecents="true"`, `android:autoRemoveFromRecents="true"`), pruned tasks with `finishAndRemoveTask()`, added history launch detection (`FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY`), trigger expiration checks, and dismissal broadcast synchronization to prevent alarms from re-ringing when reopened from multitask after process kill.
- **Alarm Cancel Option**: Dedicated Cancel action on the full-screen alarm interface for both Check-In and Check-Out alarms.
- **Smart Leave Suppression**: Automatically skips the evening check-out alarm when the user marks "Leave" in the morning.

---

## [3.2.0] - 2026-10-02

### Added & Refined (Alarm Cancel Option, Smart Leave Alarm Skip & Settings Polish)
- **Alarm Cancel Option**: Dedicated Cancel action on the full-screen alarm interface for both Check-In and Check-Out alarms.
- **Smart Leave Suppression**: Automatically skips the evening check-out alarm when the user marks "Leave" in the morning.
- **Settings & OTA Module Polish**: Restored the GitHub OTA Update Module tab layout in Settings (`SettingsCategory.UPDATES`) so updates and version info stack cleanly.
- **Automation Color Theme**: Aligned Automation settings tab colors to `CrimsonRed` matching the calendar missed day theme.

---

## [2.9.0] - 2026-09-29

### Added & Refined (Executive PDF Export Redesign, Stacked Analytics & Fluid Motion)
- **Executive PDF Attendance Report Redesign**: Completely overhauled the monthly WFO attendance export with modern corporate styling, slate dark headers, subtle zebra striping, and high-contrast bordered status pills (Present, Late, Extra WFO, Upcoming, Absent).
- **Dynamic Layout Budgeting & Auto-Balancing Signatures**: Enforced compact row budgeting (20dp) ensuring clean, balanced single-page layout for standard monthly reports, complete with table summary totals and auto-balanced Employee & HR Administrator attestation signature blocks.
- **Tamper-Evident Digital Verification Seal**: Added an official verification stamp featuring unique document reference IDs and verification hashes to provide audit-grade credibility.
- **Insights Screen Stacked Weekday Analytics**: Replaced basic weekday ratio bars with segmented stacked vertical bars displaying Completed, Missed, Upcoming, and Extra WFO counts for each weekday, accompanied by an intuitive mini-legend.
- **Metric Parity Across Insights & PDF**: Aligned calculations between the Insights dashboard and PDF exports, accurately respecting user install dates, past vs. upcoming days, and uncapped extra WFO compliance.
- **Fluid LiquidGlass Navigation Bar**: Enhanced the bottom navigation bar with a 400ms fluid cubic-bezier morph transition (`NavTabSwitch`), providing seamless, organic icon-to-text morphing and active pill expansion.
- **HomeScreen Animated Streak Flame**: Integrated a physics-modeled animated flame icon using native Compose infinite transitions with subtle vertical breathing, horizontal stretch, gentle rotation wiggle, and glowing flicker effect using `graphicsLayer` without external heavy dependencies.
- **Portal Diagnostics Console Refinement**: Live automation diagnostics console in `PortalActivity` now automatically expands on problem states (warnings/errors) while preserving manual user toggle state.
- **Comprehensive Unit Testing**: Added unit tests in `ExtraWfoTest.kt` verifying exact calculation and metric parity between Insights UI and PDF report generator.

---

## [2.8.0] - 2026-09-28

### Added & Refined (In-App Auto Portal Overhaul & Performance Tuning)
- **In-App Portal Diagnostics & Real-Time Console**: Integrated an expandable live automation diagnostics console directly into `PortalActivity`. Live-streams DOM scanning attempts, detected buttons, keyword matches, and real-time status feedback.
- **Removed Overlay Window Requirement (`SYSTEM_ALERT_WINDOW`)**: Eliminated the invasive "Display over other apps" permission requirement and decommissioned `FloatingPortalService`, establishing a clean, permission-light in-app portal workflow.
- **Hardened Web Automation Engine**: Upgraded `PortalAutoCheckInEngine` to traverse nested iframes and Shadow DOM structures, with fuzzy keyword matching and detailed diagnostic reports for unmapped portal buttons.
- **Calendar & Day Selector Performance Optimization**: Reused static `DayCellSquircleShape` to eliminate redundant memory allocations on calendar grid scrolls, and streamlined WFO/working day selectors to zero-overhead static layouts conforming to the Doherty Threshold (<400ms tactile response).
- **Unit Testing Suite**: Added dedicated unit test suite (`PortalAutoCheckInEngineTest`) verifying portal URL matching, login script injection, and check-in confirmation flows.

---

## [2.7.2] - 2026-09-24

### Enhanced & Fixed (Alarm Dismissal Fix & Vertical Sliders)
- **Instant Audio & Vibration Teardown**: Tapping Dismiss on the alarm notification immediately halts audio playback, vibration, and wake locks via direct singleton instance signaling (fixing Android 12+ `ForegroundServiceStartNotAllowedException`).
- **Side-by-Side Vertical Sliders**: Replaced horizontal sliders on the Alarm screen with smooth, side-by-side vertical slide controls extending up to half the screen height with unobstructed labels.
- **Accessibility & Layout Stability**: Capped maximum font scale at 1.15f and added vertical scrolling on the Alarm screen to prevent text overlapping or UI clipping when large display density/fonts are enabled.

---

## [2.7.1] - 2026-09-24

### Optimized & Signed Release (Ponytail Performance & Play Protect Hardening)
- **Signed Release APK (Play Protect Compliant)**: Configured release keystore signing (`upload-keystore.jks`) to resolve Play Protect untrusted developer warnings on Android devices.
- **Ponytail Performance Polish**: Eliminated heavy `Modifier.blur(...)` GPU rendering bottlenecks, replaced 24/7 infinite transition CPU recomposition loops, and optimized calendar cell graphics layers for smooth 120fps interactions.
- **Extra WFO Attendance Detection & Insights**: Full support for tracking office visits on non-WFO days with uncapped compliance calculations and Electric Blue calendar badging.

---

## [2.7.0] - 2026-09-24

### Added & Refined (Extra WFO Tracking & Insights Overhaul)
- **Extra WFO Attendance Detection**: Added full support for tracking office visits made on non-WFO days. Check-ins on non-WFO days now contribute accurately to overall attendance metrics without calculation errors.
- **Uncapped Compliance Rate**: Updated compliance calculation on the Insights page to accurately reflect over-achievement (>100% compliance) when users visit the office more than designated WFO target days.
- **Electric Blue Calendar & Log Badging**: Added dedicated `ElectricBlue` (`#0284C7`) visual markers, squircle borders, status dots, and legend filter options (`EXTRA_WFO`) across calendar cells and monthly log views.
- **Executive PDF Export Statement**: PDF reports now include non-WFO attendance records in detailed log tables, highlight `EXCEEDED TARGET` compliance statuses, and display `EXTRA WFO` status pills in `ElectricBlue`.

---

## [2.6.2] - 2026-09-23

### Refined & Polish (Laws of UX & Smooth Blur)
- **Laws of UX Tactile Overhaul**: Standardized touch interaction feedback (`HapticFeedbackType.LongPress`) across `GlassCard`, `PingPinSwitch`, and day selectors (`WfoDaysSelector`, `WorkingDaysSelector`) to meet the **Doherty Threshold** (<400ms response) and **Peak-End Rule**.
- **Fitts's Law Touch Target Sizing**: Enforced 48dp minimum touch target bounds across day selector pills and interactive controls.
- **60/120fps Smooth Blur Animation**: Replaced instant blur modifier toggling with native Compose `animateDpAsState` spring transitions for bottom sheets and calendar overlays, eliminating visual pop-in/pop-out delay.

---

## [2.5.0] - 2026-09-13

### Added & Refined
- **Liquid Glassmorphism UI**: Added iOS-style liquid glass components (`GlassCard`) and navigation bar (`LiquidGlassNavBar`) with prominent, non-fading hairline borders tuned for both Light and Dark modes.
- **Initial Setup Redesign**: Modernized the initial onboarding wizard (`OnboardingScreen`) with clean glass cards, refined typography, and smooth step navigation.
- **Settings Screen Bouncy Navigation**: Added bouncy spring animations to the upper navigation tab bar on the Settings page and subtle tile interactions on the bottom navigation bar.
- **Selector Streamlining**: Cleaned up WFO Days and Working Days configuration selectors in initial setup and settings by removing unnecessary preset chips and the "All 7 Days" option.
- **8 PM Eve-of-WFO Reminder Notification**: Automatically sends a status-bar notification at 8:00 PM on the evening prior to any scheduled WFO day as a gentle, non-intrusive reminder.

---

## [2.4.5] - 2026-09-06

### Optimized & Streamlined
- **Ponytail Over-Engineering Cleanups**: Simplified `AppInstallManager` by removing duplicate in-memory `@Volatile` cache layers over Android's native `SharedPreferences`. Streamlined LaunchedEffect auto-save state checks in `SettingsScreen`.
- **UI & Calendar Polish**: Upgraded calendar date cells to sleek 12.dp squircles, integrated dynamic status filter chips with live counts, and refined expand/collapse transition animations.

---

## [2.4.4] - 2026-09-06

### Optimized & Enhanced
- **120Hz High Refresh Rate Engine**: Enforced peak native display refresh rates (120Hz / 90Hz / 144Hz) across MainActivity, PortalActivity, and AlarmActivity for butter-smooth interactions.
- **GPU Hardware Accelerated Ponytail Overlay**: Enabled GPU composition (`FLAG_HARDWARE_ACCELERATED`) and smooth displacement delta touch pacing on the Floating Portal overlay, eliminating drag lag and IPC thrashing.
- **Zero-Layout-Pass Navigation Animations**: Converted LiquidGlassNavBar selection indicator movements to hardware-accelerated GPU graphicsLayer translations.
- **Streamlined Settings**: Cleaned up test section UI and removed obsolete preview controls.

---

## [2.4.3] - 2026-09-01

### Fixed & Hardened
- **RemoteViews Inflation Crash Fix**: Eliminated `BadForegroundServiceNotificationException` crash caused by unsupported `<View>` tags and theme attributes in custom notification layouts when foreground service started. Replaced with `<ImageView>` elements for 100% crash-free inflation across all Android versions and OEMs.
- **Alarm Stability on Physical Devices**: Fixed the root cause of the alarm process crashing and closing after 1 second when triggered on physical devices.

---

## [2.4.2] - 2026-09-01

### Fixed & Hardened
- **Vivo / OriginOS & In-App Alarm Isolation**: Resolved task collision on Vivo & custom Android ROMs where alarms launched while inside the app were dismissed by MainActivity. Separated `AlarmActivity` to an independent `singleTask` with isolated taskAffinity so it remains permanently on screen.
- **Native Android Ringtone Engine**: Upgraded `AlarmSoundService` to native `Ringtone` framework audio looping with fallback to embedded media, guaranteeing continuous alarm ringing without permission denials or playback termination.

---

## [2.4.1] - 2026-09-01

### Fixed & Hardened
- **Alarm Activity & Screen Persistence**: Resolved auto-minimizing / task-switching bug where `AlarmActivity` dropped to background after 1 second. Cleaned task affinity and launch mode configurations to maintain solid on-screen presence until explicitly acted upon.
- **Continuous Non-Interruptible Sound Engine**: Fixed audio stutter/cancellation by ensuring `AlarmSoundService` runs seamless, non-interrupted ringtone looping with `OnCompletionListener` restart fallback and full-screen foreground persistence.

---

## [2.4.0] - 2026-09-01

### Added & Enhanced
- **Alarm Reliability & Continuous Playback**: Fixed premature keyguard dismissal so alarms stay on screen without disappearing after 1 second. Decoupled sound playback from activity lifecycle to ensure audio & vibration loop continuously until explicitly acted upon (Check-In, Check-Out, Snooze, or Dismiss).
- **Monday Morning & Deep Doze Protection**: Added foreground CPU WakeLock (`PowerManager.PARTIAL_WAKE_LOCK`) to `AlarmSoundService` to guarantee alarms fire and continue ringing after long weekend idle periods.
- **In-House Holiday2API Dynamic Integration**: Fully migrated holiday fetching to PingPin's dedicated in-house built API (`https://holiday2api.vercel.app`), ensuring live, accurate Indian gazetted, national, and regional holiday schedules across years.
- **Dynamic Multi-Year Calendar UI**: Enhanced holiday calendar bottom sheets, filters, and dashboard cards to dynamically adapt to any selected or current calendar year.

---

## [2.3.0] - 2026-08-31

### Fixed & Enhanced
- **Check-Out Alarm Automation Resolution**: Resolved automation engine issue where check-out actions triggered a "searching for check in button" error message. Action type resolution (`CHECK_OUT` vs `CHECK_IN`) is now explicitly propagated across all alarms, background sound services, and quick actions, with expanded default check-out keywords (`"mark check-out"`, `"out punch"`, `"punch out now"`, `"end shift"`).
- **Floating Mini-Window Maximization Fix**: Fixed race condition during full-screen maximization from mini floating portal window where `PortalActivity` rendered an uninitialized blank/black screen. Added synchronized `ConfigBundle` caching and guaranteed `WebView` initialization with active URL handoff.
- **Dynamic Floating Overlay Notifications**: Updated floating overlay foreground service notifications to reflect specific active action ("check-in" or "check-out").

---

## [2.2.0] - 2026-08-30

### Added & Enhanced
- **Holiday2API Integration**: Integrated `holiday2api.vercel.app` for dynamic multi-year Indian holidays (2024–2036), state-specific holiday filtering across all 36 States/UTs, upcoming holidays, and automatic background synchronization.
- **Offline-First Resilience**: Retained preloaded offline fallback datasets ensuring zero latency and 100% offline functionality.
- **Reactive Holiday State**: Updated home dashboard to reactively observe and refresh holiday calendars and long weekend badges seamlessly.

---

## [2.1.0] - 2026-08-27

### Added & Enhanced
- **Android Accessibility Principles**: Implemented comprehensive accessibility enhancements across UI components including screen reader (TalkBack) semantics, explicit element descriptions, custom action labels, semantic roles (`Role.Button`, `Role.Checkbox`, `Role.Tab`), merged legend descriptions, and minimum 48dp x 48dp touch target boundaries.
- **High-Contrast Calendar Day Numbers**: Made date numbers on non-WFO days (off-days, non-working days, and pre-install dates) solid high-contrast black (white in dark mode) so date numbers remain crisp and viewable everywhere.

---

## [2.0.0] - 2026-08-27

### Added
- **Weather & Commute Intelligence**: Integrated real-time weather forecasts (`WeatherService`), commute safety advisories, and Material 3 weather hero visuals into the daily home dashboard.
- **In-App Update Checker**: Introduced `UpdateAvailableDialog` and `UpdateChecker` targeting GitHub API releases to automatically inform users when newer versions of PingPin are released.
- **PDF Attendance Export Engine**: Formatted PDF export capabilities allowing users to customize date ranges and save clean PDF attendance logs.

### Fixed
- **Background Attendance & Wi-Fi Tracking**: Enhanced background service reliability for Wi-Fi check-in/check-out detection with WorkManager fallback polling and `BootReceiver` startup triggers.
- **Accessibility Enhancements**: Applied full accessibility audit fixes including explicit content descriptions, touch target sizing, high-contrast support, and dynamic scaling across UI components.
- **Calendar & Navigation Refinement**: Fixed padding and tile spacing in calendar views and optimized settings screen layouts.

---

## [1.9.0] - 2026-08-22

### Fixed
- **Alarm Alert Check-In & Check-Out Action Execution**: Replaced task stack termination (`finishAndRemoveTask()`) with standard activity finish (`finish()`) when launching portal or browser actions from `AlarmActivity`. Prevents the app from abruptly closing or going to background when tapping Check-In or Check-Out.
- **Dynamic Notification Action Resolution**: Resolved `ACTION_CHECK_IN` vs `ACTION_CHECK_OUT` dynamically based on alarm IDs (`CHECK_OUT_ALARM_ID`/`CHECK_OUT_SNOOZE_ID`), intent extras, and alarm titles across both `AlarmActivity` and `NotificationActionReceiver`.
- **Structured Coroutine Concurrency**: Bound portal action database operations to `lifecycleScope` in `AlarmActivity` for safe concurrency.

---

## [1.8.0] - 2026-08-20

### Added
- **Automatic Portal Redirection & Auto-Punch**: When opening the portal viewer, if redirected to a different page or login screen, PingPin handles authentication and automatically redirects the WebView directly to the target portal URL to perform the check-in or check-out action seamlessly without displaying error banners.
- **Framework-Aware Auto-Login Form Submission**: Enhanced credential auto-filling using native `HTMLInputElement` setters for Single-Page Applications (React, Vue, Angular), supporting both 1-step and 2-step (username -> next -> password -> submit) authentication flows.
- **Full Viewport Responsive Page Scaling**: Configured `MATCH_PARENT` layout parameters on WebView container with responsive zoom controls (`textZoom = 100`, `setSupportZoom(true)`) and dynamic `<meta name="viewport">` injection to eliminate page cropping.

---

## [1.7.0] - 2026-08-19

### Added
- **Explicit Onboarding Preference Tracking**: Added `OnboardingPreferences` to ensure initial setup is only marked complete after explicit confirmation at Step 7 ("COMPLETE & LAUNCH").
- **Auto-Cancellation of Makeup WFO Suggestions**: Automatically cancels pending or accepted makeup WFO suggestions and clears scheduled notification alarms when all required WFO days for the current week are completed or when a missed WFO date is marked present in the calendar.
- **Wizard Back Navigation**: Added Compose `BackHandler` support to the initial setup screen (`OnboardingScreen`) to step backward through setup wizard pages on system back action.
- **Unit Test Coverage**: Added comprehensive unit tests for `OnboardingPreferences` and `MakeupWfoManager` week completion cancellation.

### Changed
- **Calendar Color Scheme Refinement**: Updated **WFO Day (Scheduled WFO)** to **Royal Purple** (`WfoDayPurple` - `#8B5CF6`) with soft lavender fills (`#F3E8FF` / `#4C1D95`) and purple status dots.
- **Today Day Cell Styling**: Today is now uniquely identified by a prominent 2.5dp **Electric Blue Ring** (`#3B82F6`), eliminating all visual confusion between Present (Green), Today (Blue Ring), WFO Day (Purple), Makeup WFO (Amber), and Missed (Red).

### Fixed
- **Premature Setup Completion Bug**: Fixed an issue where clicking "Run Test" in Step 6 of initial setup saved a temporary configuration to Room DB and prematurely navigated to the App Home screen on Back press before settings and user profile were finalized.
- **Visual Overlap on Calendar Grid**: Resolved color overlap between Present (Green), WFO Day (Purple), and Today (Blue Ring) tiles.

---

## [1.6.0] - 2026-08-18

### Added
- Embedded `PortalActivity` WebView auto-punch engine (`PortalAutoCheckInEngine`).
- Adaptive Navigation Rail layout for larger screens and tablets.
- Architectural clarification separating local Wi-Fi calendar tracking from company HR portal check-in.

---

## [1.5.0] - 2026-08-14

### Added
- Expandable Weekly Calendar Strip (`ExpandableWeeklyCalendarCard`) with 7-day strip and monthly view toggle.
- Custom notification alarm chime sound (`beep.mp3`) and full-screen alarm alert UI (`AlarmActivity`).
