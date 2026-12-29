#!/system/bin/sh
# Runs as the already-authorized ADB shell; reads only named system statistics.
# No root, no system settings changes, no boot service.
code="$1"
case "$code" in ''|*[!0-9A-Fa-f]*) echo "Invalid session code"; exit 2;; esac
[ "${#code}" -eq 12 ] || { echo "Session code must be 12 hex characters."; exit 2; }
code=$(printf '%s' "$code" | tr 'a-f' 'A-F')
[ "$(id -u)" = 2000 ] || { echo "Run via ADB shell, not root."; exit 2; }
send_packet() {
 kind="$1"; shift
 # Preserve newline/tab via base64. Cap data before constructing argv.
 payload=$(printf '%s' "$1" | base64 | tr -d '\r\n')
 [ "${#payload}" -le 100000 ] || return 1
 am broadcast --user current --receiver-foreground -a id.dot.pulse.ADB_TELEMETRY -p id.dot.pulse --es session "$code" --es kind "$kind" --es payload "$payload" 2>&1
}
read_input() {
 count=0; raw=""; details=""
 for dir in /sys/class/power_supply/*; do
  [ -d "$dir" ] || continue
  name=${dir##*/}
  case "$name" in ''|*[!A-Za-z0-9_.-]*) continue;; esac
  type=$(cat "$dir/type" 2>/dev/null || true)
  online=$(cat "$dir/online" 2>/dev/null || true)
  [ "$online" = 1 ] || continue
  case "$type" in USB*|Wireless|Mains) ;; *) continue;; esac
  v=$(cat "$dir/voltage_now" 2>/dev/null || true)
  i=$(cat "$dir/current_now" 2>/dev/null || true)
  [ -n "$v" ] && [ -n "$i" ] || { details="$details$name: V/I tidak lengkap; "; continue; }
  case "$v" in *[!0-9]*) continue;; esac
  case "$i" in *[!0-9]*) continue;; esac
  [ "$(cat "$dir/online" 2>/dev/null)" = 1 ] || continue
  count=$((count+1)); raw=$(printf 'RAW\t%s\t%s\t1\t%s\t%s' "$name" "$type" "$v" "$i")
 done
 if [ "$count" -eq 1 ]; then printf '%s' "$raw"
 elif [ "$count" -gt 1 ]; then printf 'UNAVAILABLE\tSumber input ganda; tidak boleh dijumlahkan'
 else printf 'UNAVAILABLE\tSensor input tidak tersedia atau tidak online. %s' "$details"; fi
}
# Only output the power-attribution section, never raw device history.
read_usage() {
 dump=$(dumpsys -t 8 batterystats --charged 2>/dev/null | awk '
  index($0,"Estimated power use (mAh):") { if (active) exit; active=1; match($0,/^[[:space:]]*/); base=RLENGTH; print "Estimated power use (mAh):"; next }
  active && match($0,/^[[:space:]]*[Uu][Ii][Dd][[:space:]]+[[:alnum:]]+[[:space:]]*:[[:space:]]*[0-9]+([.][0-9]+)?([eE][+-]?[0-9]+)?([[:space:]]|$|[(])/){ n++; if(n<=900) print substr($0,RSTART,RLENGTH); else truncated=1; next }
  active && length($0)>0 { match($0,/^[[:space:]]*/); if(RLENGTH < length($0) && RLENGTH<=base) exit }
  END { if(truncated) print "DOTPULSE_TRUNCATED" }
 ')
 case "$dump" in *DOTPULSE_TRUNCATED*) printf 'UNAVAILABLE\tStatistik terlalu besar untuk bridge'; return;; esac
 [ -n "$dump" ] || { printf 'UNAVAILABLE\tFormat batterystats tidak tersedia'; return; }
 # UID mappings are optional; missing or blocked mapping remains raw UID in app.
 pkgs=$(cmd package list packages -U 2>/dev/null | awk '/^package:[A-Za-z0-9_.]+[[:space:]]+uid:[0-9]+$/ {if(n++<1200) print}')
 joined=$(printf '%s\n---PACKAGES---\n%s' "$dump" "$pkgs")
 if [ "${#joined}" -gt 65000 ]; then joined=$(printf '%s\n---PACKAGES---\n' "$dump"); fi
 if [ "${#joined}" -gt 65000 ]; then printf 'UNAVAILABLE\tStatistik terlalu besar untuk bridge'; else printf '%s' "$joined"; fi
}
echo "Dot Pulse ADB monitor; stop inside app or Ctrl+C. Maximum 720 polling iterations."
miss=0; ticks=0
while [ "$ticks" -lt 720 ]; do
 ticks=$((ticks+1))
 result=$(send_packet input "$(read_input)") || result=""
 case "$result" in
   *"result=203"*) miss=0; send_packet usage "$(read_usage)" >/dev/null || true;;
   *"result=202"*) miss=0;;
   *"result=204"*) echo "Dot Pulse session stopped or wrong code."; exit 0;;
   *) miss=$((miss+1)); [ "$miss" -lt 4 ] || { echo "No receiver acknowledgement; open Dot Pulse and activate ADB."; exit 1; };;
 esac
 sleep 5
done
echo "Session time limit reached."
