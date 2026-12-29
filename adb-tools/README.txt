DOT PULSE 1.2 — DIRECT ADB (NO SHIZUKU)

1. Install Dot Pulse 1.2 over 1.1/1.0. Open > Live > Aktifkan ADB.
   Copy the temporary 12-character session code.
2. Connect phone to PC using USB debugging or paired Wireless debugging.
   Verify "adb devices" shows device (not unauthorized).
3. Extract this ZIP and open PowerShell in the folder. Run:
   .\Start-DotPulseADB.ps1
   Type the code shown by the app.
4. Input charger appears only when the kernel exposes a valid online input
   voltage_now AND current_now. Apps tab > Refresh estimates attributed mAh.
5. To stop, press Hentikan ADB in Dot Pulse or Ctrl+C in PowerShell.

If PowerShell policy prevents execution, use direct ADB commands (no bypass):
   adb push dotpulse-adb.sh /data/local/tmp/dotpulse-adb.sh
   adb shell sh /data/local/tmp/dotpulse-adb.sh YOUR_SESSION_CODE

Optional detached launch (ADB connection may be disconnected afterwards,
but HyperOS can stop this shell process; not verified):
   .\Start-DotPulseADB.ps1 -Detached
Monitor stops on disconnect button/wrong token, repeated no app acknowledgement,
or after 720 cycles (~1 hour; may be longer if querying stats).
No boot persistence, no root, no Shizuku, no network permissions in the APK.
The receiver requires android.permission.DUMP (ADB shell has it).
The token expires when the app stops the session or closes; do not reuse/share.
Without collector, the regular battery/sensor monitor still works.
ADB needs to be authorized by you. Turn off USB/Wireless debugging after use if desired.
