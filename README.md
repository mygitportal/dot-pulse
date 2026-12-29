# Dot Pulse 1.3 beta
Native offline battery/thermal monitoring for POCO F7 / HyperOS. Package id.dot.pulse, versionCode 4, target 34, min 26. Update signed with same certificate as versions 1.0–1.2.

## What's changed
- Single process-wide TelemetryEngine owns sensor read, database write and scheduling for both Activity and RecordingService. The UI observes the same snapshots as the foreground notification; it no longer pauses writes because another independent sampler runs. Recording requests a fresh sample immediately, saves every 5 seconds while CPU is available, and shows count, last save age, last probe and stale/error indicators. Ordinary live polling remains 1/2/5 seconds; normal history 15 seconds. No duplicated repository writer.
- The original 1.2 recorder sampled only every 30 seconds; the Activity and service had separate Monitor and History instances. This code addresses that architecture and latency. Exact root cause on the physical POCO F7 is unconfirmed.
- When screen off Android/HyperOS may suspend or kill background work. Optional **Keep CPU awake** toggle (disabled by default) applies to the next session; PARTIAL_WAKE_LOCK is limited to 30 minutes and released on stop. It increases device power use and can affect measurements; no guarantee under OEM restrictions. Visible notification remains stoppable, no boot restart.
- History DB v1→v2 in-place migration adds expected_interval_ms with 30s default for legacy samples; all existing readings retained. New samples record expected cadence; graphs break across discontinuities instead of filling them. CSV adds expected_interval_ms.
- English and Indonesian interface, default system language; unsupported locale falls back to English. Settings > Language: System default / English / Indonesia. Android 13+ integrates with per-app locale settings; API 26–32 uses saved choice and Activity recreation. Switching language may require reactivating ADB session.
- Instrument-panel design: dark blue-slate (#101820), cool cyan (#9DDCE6) for active values, amber/red only for warnings, battery hero with actual fill meter, compact session controls at top, grouped signal rows, sections instead of repeated identical cards, clear status and touch targets. Native typography, tabular data, no flashy motion or gradients.

## Modules
- MainActivity: activity navigation, permissions, ADB event routing, file export/clipboard.
- TelemetryEngine: one worker, snapshots, observer lifecycle, history and session.
- SamplingPolicy: numerical, deterministic timing rules.
- RecordingService: foreground notification, optional bounded wake lock, session start/stop.
- Monitor / Reading: hardware API query and unit conversions.
- History / ChartView: SQLite, schema migration, graph.
- Language: runtime locale and localized numeric/status formatting.
- Ui / Screen + DashboardScreen, HistoryScreen, AppsScreen, SensorScreen, SettingsScreen: shared UI toolkit and independent screen rendering.
- ShellBridge / AdbData / adb-tools: narrow, authenticated direct ADB collector, unchanged wire protocol, no Shizuku or root.

## Direct ADB (same tools as 1.2)
Enable ADB in the app, copy temporary session code, authorize USB or Wireless debugging. In Windows run Start-DotPulseADB.ps1 from adb-tools with the code (or run adb push + adb shell as documented there). No extra app. Input power from one online kernel source voltage_now × current_now (µV/µA), never maximum current or battery current. Android battery statistics per UID estimated mAh only, not instantaneous watts. Missing/blocked measurement displays —. Native monitor continues without ADB. Collector is bounded and stops on wrong session, no acknowledgment, app stop or Ctrl+C.

## QA
- 43 sensor numeric checks, 20 ADB parser, 8 direct packet, 17 session scheduling/freshness = 88 JVM checks; mocked ADB heartbeat/request/stop; exact SQLite migration SQL on v1 fixture preserves rows; all pass.
- Native SDK 35 build, version/signature, APK and ZIP verified. Physical session/notification cadence, UI rendering, language change, F7 input sensor access, and actual update installation not yet tested by device.
- Verify after install: start monitoring, see saved sample counter increase every about 5s when device awake; switch to another app for 30s and return; check last sample and history. Stop via app or notification. For a screen-off experiment, optionally enable Keep CPU awake before starting a new session; note measurement overhead. Send Copy sensor snapshot if the counter stays fixed. Test app locale via Settings, default follows system.
- Build: SDK platform 35 / build-tools 35.0.0 + JDK. Set ANDROID_HOME; bash tests/check.sh; python3 tests/test_collector.py; python3 tests/test_migration.py; bash build-apk.sh. Sign separately with the existing private key. No key/password included in source.

## Design and API references
Design inspiration and principles, not copied source code:
- https://github.com/anthropics/skills/blob/main/skills/frontend-design/SKILL.md
- https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout
API:
- https://developer.android.com/guide/topics/resources/app-languages
- https://developer.android.com/reference/android/os/BatteryManager
- https://developer.android.com/reference/android/os/PowerManager
- https://developer.android.com/tools/adb
- https://developer.android.com/tools/dumpsys
- https://docs.kernel.org/power/power_supply_class.html
