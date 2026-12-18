package com.urunkarpm.pingpin.data

object AppChangelog {
    const val CURRENT_VERSION_CHANGELOG = """
### Alarm Lifecycle, Direct Boot & Query Performance (v3.2.3)
- **Single-Task Alarm State Sync**: Updated `AlarmActivity` to refresh Compose state (`activeAlarmId`, `activeIsCheckIn`, `activePortalUrl`) on `onNewIntent` and consistently clear active alarms on back press.
- **Snooze & Working-Day Hardening**: Preserved tomorrow's recurring alarm when snoozing, ensured `workingDaysMask == 0` cancels pending check-in/check-out/eve reminders, and routed non-check-out snoozes safely.
- **Idempotent Alarm Sound Stop**: Guarded `AlarmSoundService.stopAlarm()` against duplicate execution between `ACTION_STOP_ALARM` and `onDestroy()`.
- **Direct Boot & Preference Safety**: Guarded Room DB and WorkManager scheduling in `BootReceiver` behind `UserManagerCompat.isUserUnlocked()` and respected the user's `enabled` alarm preference.
- **Batch Attendance Queries**: Added `getByDates()` in `AttendanceRecordDao`/`AttendanceRepository` to eliminate N+1 database queries in `MakeupWfoManager`.
"""

    const val FULL_CHANGELOG = """
## [3.2.3] - Current Release

### Alarm Lifecycle, Direct Boot & Query Performance
- **Single-Task Alarm State Sync**: Updated `AlarmActivity` to refresh Compose state (`activeAlarmId`, `activeIsCheckIn`, `activePortalUrl`) on `onNewIntent` and consistently clear active alarms on back press.
- **Snooze & Working-Day Hardening**: Preserved tomorrow's recurring alarm when snoozing, ensured `workingDaysMask == 0` cancels pending check-in/check-out/eve reminders, and routed non-check-out snoozes safely.
- **Idempotent Alarm Sound Stop**: Guarded `AlarmSoundService.stopAlarm()` against duplicate execution between `ACTION_STOP_ALARM` and `onDestroy()`.
- **Direct Boot & Preference Safety**: Guarded Room DB and WorkManager scheduling in `BootReceiver` behind `UserManagerCompat.isUserUnlocked()` and respected the user's `enabled` alarm preference.
- **Batch Attendance Queries**: Added `getByDates()` in `AttendanceRecordDao`/`AttendanceRepository` to eliminate N+1 database queries in `MakeupWfoManager`.

---

## [3.2.2]

### Silent Alarm Resolution & Self-Healing Pipeline
- **Self-Healing Alarm Scheduler**: Added persistent Room database fallback in `verifyAndRescheduleAlarmsIfNeeded()` to automatically recover and schedule check-in/check-out alarms even if `SharedPreferences` are desynchronized or cleared.
- **Background & Process-Lifecycle Rescheduling**: Armed alarms on app process startup (`PingPinApplication`) and added periodic 15-minute background validation checks in `WifiCheckWorker` to guarantee one-shot alarm chains never permanently break.
- **Reboot Resilience with `goAsync()`**: Wrapped `BootReceiver` database operations in `goAsync()` to prevent the Android OS from killing the broadcast receiver before alarms are restored on device reboot.
- **Audio Permission & Ringtone Concurrency Fix**: Declared `MODIFY_AUDIO_SETTINGS` permission in `AndroidManifest.xml` to allow alarm volume boosting without security exceptions, and resolved audio playback concurrency in `AlarmSoundService`.
- **In-App Alarm Verification & Testing**: Added next-alarm display indicators and an interactive 5-second test alarm pipeline trigger in Settings -> Health for instant end-to-end diagnosis.

---

## [3.2.1]

### Multitask Alarm Fix & Reliability
- **Multitask Re-Ringing Prevention**: Excluded `AlarmActivity` from the Recent Apps / Multitasking screen (`android:excludeFromRecents="true"`, `android:autoRemoveFromRecents="true"`), pruned tasks with `finishAndRemoveTask()`, added history launch detection (`FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY`), trigger expiration checks, and dismissal broadcast synchronization to prevent alarms from re-ringing when reopened from multitask after process kill.
- **Alarm Cancel Option**: Dedicated Cancel action on the full-screen alarm interface for both Check-In and Check-Out alarms.
- **Smart Leave Suppression**: Automatically skips the evening check-out alarm when the user marks "Leave" in the morning.

---

## [3.2.0]

### Alarm Screen Cancel Option, Smart Leave Alarm Skip & Settings Polish
- **Alarm Cancel Option**: Added a dedicated Cancel action on the full-screen alarm interface for both Check-In and Check-Out alarms.
- **Smart Leave Suppression**: Automatically skips the evening check-out alarm when the user marks "Leave" in the morning.
- **Settings & OTA Module Polish**: Restored the GitHub OTA Update Module tab layout in Settings (`SettingsCategory.UPDATES`) so updates and version info stack cleanly.
- **Automation Color Theme**: Aligned Automation settings tab colors to `CrimsonRed` matching the calendar missed day theme.

---

## [3.0.0]

### Universal UI Redesign, Floating Glass Dock & Human-Touch PDF Analytics
- **Unified Floating Glass Navigation Dock**: Redesigned bottom navigation bar (`LiquidGlassNavBar`) into a floating glass capsule with smooth `AnimatedContent` tab switching and 100% design alignment with the Settings category dock.
- **Official Brand Logos & Creator Attributions**: Added official vector logos for **Antigravity (AGY)** and **GitHub** along with an updated Creator section for Prasenjeet Urunkar.
- **Executive PDF Analytics Overhaul with Human Insights**: Re-architected PDF attendance statements with a **Smart Human Insights Narrative Digest**, 4 executive KPI stat cards, clean table formatting, and streamlined layout.
- **Modern Dual-Segment Theme Switch**: Replaced outdated switch controls on the Settings page with a sleek dual-segment pill toggle (`☀️ Light` / `🌙 Dark`) with tactile haptic feedback.
- **Pixel Art Branding & Transparent App Icons**: Updated app launcher and in-app branding with high-resolution transparent pixel art icons across all density buckets.
- **In-App HR Portal Integration**: Enhanced onboarding flow with direct in-app HR portal navigation and persistent session management.

---

## [2.9.0]
- Executive PDF Attendance Report Redesign, Stacked Analytics & Fluid Motion, Metric Parity across Insights & PDF.
- In-App Portal Diagnostics & Real-Time Console, Removed Overlay Window Requirement (`SYSTEM_ALERT_WINDOW`), Hardened Web Automation Engine, Calendar & Day Selector Performance Optimization, Unit Testing Suite.
- Instant audio & vibration teardown on notification dismissal, side-by-side vertical slide controls, accessibility font scaling cap.

---

## [2.7.1]
- Signed release APK, ponytail performance optimizations, extra WFO attendance detection.

---

## [2.7.0]

## [2.6.2]
- Laws of UX Tactile Overhaul, Fitts's Law Touch Target Sizing, 60/120fps Smooth Blur Animation.

---

## [2.6.1]
- Background Wi-Fi Attendance Fix, System Clock Redirection & Status Bar Alignment.

---

## [2.6.0]
- Edge-to-Edge Status Bar Blur, Selective Calendar Blur, De-congested Settings UX, Initial Setup Refinement, Navigation & Tablet Scalability, Grid Symmetry.


---

## [2.5.1]
- Calendar Legend Vertical Scroll Wheel selector, Edge-to-Edge Backdrop Blur, and Rain Probability graph fixes.

---

## [2.5.0]

### Added & Refined
- **Liquid Glassmorphism UI**: Added iOS-style liquid glass components (`GlassCard`) and navigation bar (`LiquidGlassNavBar`) with prominent, non-fading hairline borders tuned for both Light and Dark modes.
- **Initial Setup Redesign**: Modernized the initial onboarding wizard (`OnboardingScreen`) with clean glass cards, refined typography, and smooth step navigation.
- **Settings Screen Bouncy Navigation**: Added bouncy spring animations to the upper navigation tab bar on the Settings page and subtle tile interactions on the bottom navigation bar.
- **Selector Streamlining**: Cleaned up WFO Days and Working Days configuration selectors in initial setup and settings by removing unnecessary preset chips and the "All 7 Days" option.
- **8 PM Eve-of-WFO Reminder Notification**: Automatically sends a status-bar notification at 8:00 PM on the evening prior to any scheduled WFO day as a gentle, non-intrusive reminder.

---

## [2.4.5]

### Optimized & Streamlined
- **Ponytail Over-Engineering Cleanups**: Simplified `AppInstallManager` by removing duplicate in-memory `@Volatile` cache layers over Android's native `SharedPreferences`. Streamlined LaunchedEffect auto-save state checks in `SettingsScreen`.
- **UI & Calendar Polish**: Upgraded calendar date cells to sleek 12.dp squircles, integrated dynamic status filter chips with live counts, and refined expand/collapse transition animations.

---

## [2.4.3]

### Fixed & Hardened
- **RemoteViews Inflation Crash Fix**: Eliminated `BadForegroundServiceNotificationException` crash caused by unsupported `<View>` tags in custom notification layouts when foreground service started.
- **Alarm Screen & Process Persistence**: Fixed process crash that caused alarms to drop and sound to stop after 1 second on physical devices.

---

## [2.4.2]

### Fixed & Hardened
- **Vivo / OriginOS & In-App Alarm Isolation**: Resolved task collision on Vivo & custom Android ROMs where alarms launched while inside the app were dismissed by MainActivity. Separated `AlarmActivity` to an independent `singleTask` with isolated taskAffinity so it remains permanently on screen.
- **Native Android Ringtone Engine**: Upgraded `AlarmSoundService` to native `Ringtone` framework audio looping with fallback to embedded media, guaranteeing continuous alarm ringing without permission denials or playback termination.

---

## [2.4.1]

### Fixed & Hardened
- **Alarm Activity & Screen Persistence**: Resolved auto-minimizing / task-switching bug where `AlarmActivity` dropped to background after 1 second. Cleaned task affinity and launch mode configurations to maintain solid on-screen presence until explicitly acted upon.
- **Continuous Non-Interruptible Sound Engine**: Fixed audio stutter/cancellation by ensuring `AlarmSoundService` runs seamless, non-interrupted ringtone looping with `OnCompletionListener` restart fallback and full-screen foreground persistence.

---

## [2.4.0]

### Added & Enhanced
- **Alarm Reliability & Continuous Playback**: Fixed premature keyguard dismissal so alarms stay on screen without disappearing after 1 second. Decoupled sound playback from activity lifecycle to ensure audio & vibration loop continuously until explicitly acted upon (Check-In, Check-Out, Snooze, or Dismiss).
- **Monday Morning & Deep Doze Protection**: Added foreground CPU WakeLock (`PowerManager.PARTIAL_WAKE_LOCK`) to `AlarmSoundService` to guarantee alarms fire and continue ringing after long weekend idle periods.
- **In-House Holiday2API Integration**: Fully migrated holiday fetching to PingPin's dedicated in-house built API (`https://holiday2api.vercel.app`), ensuring live, accurate Indian gazetted, national, and regional holiday schedules across years.
- **Dynamic Multi-Year Calendar UI**: Enhanced holiday calendar bottom sheets, filters, and dashboard cards to dynamically adapt to any selected or current calendar year.

---

## [2.3.0]

### Fixed & Enhanced
- **Check-Out Alarm Automation Resolution**: Resolved automation engine issue where check-out actions triggered a "searching for check in button" error message. Action type resolution (`CHECK_OUT` vs `CHECK_IN`) is now explicitly propagated across all alarms, background sound services, and quick actions, with expanded default check-out keywords (`"mark check-out"`, `"out punch"`, `"punch out now"`, `"end shift"`).
- **Floating Mini-Window Maximization Fix**: Fixed race condition during full-screen maximization from mini floating portal window where `PortalActivity` rendered an uninitialized blank/black screen. Added synchronized `ConfigBundle` caching and guaranteed `WebView` initialization with active URL handoff.
- **Dynamic Floating Overlay Notifications**: Updated floating overlay foreground service notifications to reflect specific active action ("check-in" or "check-out").

---

## [2.2.0]

### Added & Enhanced
- **Holiday2API Integration**: Integrated `holiday2api.vercel.app` for dynamic multi-year Indian holidays (2024–2036), state-specific holiday filtering across all 36 States/UTs, upcoming holidays, and automatic background synchronization.
- **Offline-First Resilience**: Retained preloaded offline fallback datasets ensuring zero latency and 100% offline functionality.
- **Reactive Holiday State**: Updated home dashboard to reactively observe and refresh holiday calendars and long weekend badges seamlessly.

---

## [2.1.0]

### Added & Enhanced
- **High-Contrast Toggle Switches**: Redesigned all app toggle switches with custom `PingPinSwitch` featuring high-contrast track outlines, bright contrast thumb fills for AMOLED Dark & E-Ink Light themes, in-thumb icon indicators (sun/moon for theme switch, checkmark for feature toggles), tactile haptics, and spring animations.
- **Android Accessibility Principles**: Full accessibility audit compliance including TalkBack screen reader support, explicit element content descriptions, custom accessibility action labels, semantic roles (`Role.Button`, `Role.Checkbox`, `Role.Tab`), merged legend descriptions, and minimum 48dp x 48dp touch target boundaries.
- **High-Contrast Calendar Day Numbers**: Solid high-contrast black (white in dark mode) calendar numbers on non-WFO days for crisp readability across all light & dark themes.
- **Weather & Commute Intelligence**: Integrated real-time weather forecasts (`WeatherService`), commute safety advisories, and Material 3 weather visuals into the daily home dashboard.
- **In-App Update Checker**: Automated GitHub API release update notifications with 1-tap installation via `UpdateAvailableDialog`.
- **PDF Attendance Export Engine**: Formatted PDF export capabilities allowing users to customize date ranges and save clean PDF attendance logs.

---

## [2.0.0]

### Added & Enhanced
- **High-Contrast Calendar Day Numbers**: Made date numbers on non-WFO days (off-days, non-working days, and pre-install dates) solid high-contrast black (white in dark mode) so date numbers remain crisp and viewable everywhere on all backgrounds.
- **Weather & Commute Intelligence**: Integrated real-time weather forecasts (`WeatherService`), commute safety advisories, and Material 3 weather hero visuals into the daily home dashboard.
- **In-App Update Checker**: Introduced `UpdateAvailableDialog` and `UpdateChecker` targeting GitHub API releases to automatically inform users when newer versions of PingPin are released.
- **PDF Attendance Export Engine**: Formatted PDF export capabilities allowing users to customize date ranges and save clean PDF attendance logs.
- **Background Attendance & Wi-Fi Tracking**: Enhanced background service reliability for Wi-Fi check-in/check-out detection with WorkManager fallback polling and `BootReceiver` startup triggers.
- **Accessibility Enhancements**: Applied full accessibility audit fixes including explicit content descriptions, touch target sizing, high-contrast support, and dynamic scaling across UI components.
- **Calendar & Navigation Refinement**: Fixed padding and tile spacing in calendar views and optimized settings screen layouts.

---

## [1.9.0]

- **Alarm Lifecycle & Keyguard Isolation**: Removed premature `requestDismissKeyguard` call from `AlarmActivity.onCreate()` which caused OS lockscreen transitions to immediately minimize/dismiss the alarm after 1 second. Keyguard dismissal is now correctly deferred until the user initiates an explicit portal action.
- **Dedicated Alarm Task Affinity**: Assigned `AlarmActivity` to its own independent `taskAffinity` (`com.urunkarpm.pingpin.alarm`) and `singleInstance` launch mode, preventing alarm popups from interfering with or corrupting `MainActivity`'s task stack.
- **Persistent Alarm Foreground Audio**: Decoupled `AlarmSoundService` teardown from `AlarmActivity.onDestroy()`, guaranteeing continuous ringtone and vibration playback until the user explicitly marks Check-In, Check-Out, Snooze, or Dismiss.
- **Resilient Audio Fallback**: Added `MediaPlayer` error recovery with automatic fallback to the system default alarm ringtone if custom audio playback encounters an issue.

---

## [1.8.0]

### Added
- **Automatic Portal Redirection & Auto-Punch**: When opening the portal viewer, if redirected to a different page or login screen, PingPin handles authentication and automatically redirects the WebView directly to the target portal URL to perform the check-in or check-out action seamlessly without displaying error banners.
- **Framework-Aware Auto-Login Form Submission**: Enhanced credential auto-filling using native `HTMLInputElement` setters for Single-Page Applications (React, Vue, Angular), supporting both 1-step and 2-step (username -> next -> password -> submit) authentication flows.
- **Full Viewport Responsive Page Scaling**: Configured `MATCH_PARENT` layout parameters on WebView container with responsive zoom controls (`textZoom = 100`, `setSupportZoom(true)`) and dynamic `<meta name="viewport">` injection to eliminate page cropping.

---

## [1.7.0]

### Added
- **GitHub Release Update Checker & Installer**: Check for new app updates directly in Settings via GitHub Releases, download APKs, and install with 1-tap.
- **Explicit Onboarding Preference Tracking**: Added `OnboardingPreferences` to ensure initial setup is only marked complete after explicit confirmation at Step 7 ("COMPLETE & LAUNCH").
- **Auto-Cancellation of Makeup WFO Suggestions**: Automatically cancels pending or accepted makeup WFO suggestions and clears scheduled notification alarms when all required WFO days for the current week are completed or when a missed WFO date is marked present in the calendar.
- **Wizard Back Navigation**: Added Compose `BackHandler` support to the initial setup screen (`OnboardingScreen`) to step backward through setup wizard pages on system back action.

### Changed
- **Calendar Color Scheme Refinement**: Updated **WFO Day (Scheduled WFO)** to **Royal Purple** (`WfoDayPurple` - `#8B5CF6`) with soft lavender fills (`#F3E8FF` / `#4C1D95`) and purple status dots.
- **Today Day Cell Styling**: Today is now uniquely identified by a prominent 2.5dp **Electric Blue Ring** (`#3B82F6`), eliminating visual confusion between Present (Green), Today (Blue Ring), WFO Day (Purple), Makeup WFO (Amber), and Missed (Red).

### Fixed
- **Premature Setup Completion Bug**: Fixed an issue where clicking "Run Test" in Step 6 of initial setup saved a temporary configuration to Room DB and prematurely navigated to the App Home screen on Back press before settings and user profile were finalized.
- **Visual Overlap on Calendar Grid**: Resolved color overlap between Present (Green), WFO Day (Purple), and Today (Blue Ring) tiles.

---

## [1.6.0]

### Added
- Embedded `PortalActivity` WebView auto-punch engine (`PortalAutoCheckInEngine`).
- Adaptive Navigation Rail layout for larger screens and tablets.
- Architectural clarification separating local Wi-Fi calendar tracking from company HR portal check-in.

---

## [1.5.0]

### Added
- Expandable Weekly Calendar Strip (`ExpandableWeeklyCalendarCard`) with 7-day strip and monthly view toggle.
- Custom notification alarm chime sound (`beep.mp3`) and full-screen alarm alert UI (`AlarmActivity`).
"""
}
