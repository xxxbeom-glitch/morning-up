#!/usr/bin/env bash
# Z플립5 adb 안전 사용 도구 (규칙: docs/pm/adb-stable-rule.md)
# 사용:
#   tools/adb/flip.sh serial          -> 지금 쓸 기기 이름 출력(USB 먼저, 없으면 무선)
#   tools/adb/flip.sh run <adb 인자>   -> 그 기기로 adb 실행 (예: run shell getprop ro.product.model)
#   tools/adb/flip.sh watch [초] [분]  -> 연결 감시. 끊기면 무선만 다시 붙임. 로그: docs/exports/adb-watch.log
# 금지: adb kill-server, adb disconnect(인자 없이), adb usb, adb tcpip, adb reboot
set -u
USB_SERIAL="R3CW70PJDHZ"            # Z플립5 USB 일련번호
MDNS_NAME="adb-R3CW70PJDHZ"          # 무선 디버깅 mDNS 이름 앞부분
LOG="$(cd "$(dirname "$0")/../.." && pwd)/docs/exports/adb-watch.log"

state() { adb -s "$1" get-state 2>/dev/null; }

wireless_addr() {
  # mDNS에서 지금 주소(아이피:포트)를 찾음. 포트는 다시 켤 때마다 바뀜.
  adb mdns services 2>/dev/null | awk -v n="$MDNS_NAME" 'index($1,n)==1 && $2 ~ /tls-connect/ {print $3; exit}'
}

resolve() {
  if [ "$(state "$USB_SERIAL")" = "device" ]; then echo "$USB_SERIAL"; return 0; fi
  local a; a="$(wireless_addr)"
  if [ -n "$a" ]; then
    [ "$(state "$a")" = "device" ] || adb connect "$a" >/dev/null 2>&1
    [ "$(state "$a")" = "device" ] && { echo "$a"; return 0; }
  fi
  # mDNS 자동 연결 이름으로 붙어 있는 경우
  local m; m="$(adb devices | awk -v n="$MDNS_NAME" 'index($1,n)==1 && $2=="device" {print $1; exit}')"
  [ -n "$m" ] && { echo "$m"; return 0; }
  return 1
}

case "${1:-}" in
  serial) resolve || { echo "NONE"; exit 1; } ;;
  run)
    shift
    for c in kill-server usb tcpip reboot; do [ "${1:-}" = "$c" ] && { echo "금지된 명령: $c" >&2; exit 2; }; done
    s="$(resolve)" || { echo "Z플립5 연결 없음" >&2; exit 1; }
    adb -s "$s" "$@" ;;
  watch)
    every="${2:-30}"; mins="${3:-10}"; end=$(( $(date +%s) + mins*60 ))
    echo "$(date '+%m-%d %H:%M:%S') watch 시작 every=${every}s mins=$mins" >> "$LOG"
    while [ "$(date +%s)" -lt "$end" ]; do
      u="$(state "$USB_SERIAL")"; a="$(wireless_addr)"; w=""; [ -n "$a" ] && w="$(state "$a")"
      if [ -n "$a" ] && [ "$w" != "device" ]; then adb connect "$a" >/dev/null 2>&1; w="재연결:$(state "$a")"; fi
      # 가벼운 신호(화면은 깨우지 않음)로 무선 연결을 살려 둠
      s="$(resolve 2>/dev/null)" && { adb -s "$s" shell true >/dev/null 2>&1 && w="$w,ping"; }
      echo "$(date '+%H:%M:%S') usb=${u:-없음} wifi=${a:-없음}/${w:-없음}" >> "$LOG"
      sleep "$every"
    done
    echo "$(date '+%m-%d %H:%M:%S') watch 끝" >> "$LOG" ;;
  *) sed -n 2,8p "$0" ;;
esac
