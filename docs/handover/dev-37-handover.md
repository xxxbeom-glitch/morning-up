# [개발 37] 넘김 메모 (12-01)

## 한 일 (TSK-429 안)
| 이슈 | 커밋 | 설치 | 메모 |
|---|---|---|---|
| ISS-077 설정 메인 | 08774c6 | Z플립5 함 | 구독 배너(`SubscriptionBanner.kt`), T1-9 구독하기(`SubscribePage.kt`, 결제 없음), T1-5 앱 정보(`InfoPages.kt` `AppInfoPage`) |
| ISS-078 H3-1 선택 막대 | 6aa8eb7 | Z플립5 함 | 화면 좌우 20, 아래 24, 폭 전체 알약, 칸 weight, 라벨 text/primary |
| ISS-080 P6 동의 시트 | 아래 커밋 표 참고 | 아래 참고 | `PowerGuardSheet.kt` 다시 씀: 손잡이, 왼쪽 제목, 닫기 X, Motion Slot 움직임(4초 반복), 버튼 하나. '나중에' 없음 |

추천대로 먼저 정한 것(Leader에 알림): 저작권 줄 숨김, 약관 줄은 주소가 정해질 때까지 숨김, 실험실 진입 없앰, 한 주 시작 요일은 UI만 지움, 설정 카드 그림자 없음, 선택 중 목록 아래 여백 그대로, P6 앱 아이콘은 빛 번짐 없이 벡터로(`ic_power_sheet_app_icon.xml`).

따로 알릴 것: 루트 `ktlintCheck`는 `:core:alarm`(BatteryReminder.kt, Receivers.kt, RingNotifications.kt)에서 원래부터 실패해요. 그래서 모듈별로 `:feature:x:ktlintCheck`를 돌렸어요.

## 남은 일: ISS-079 온보딩 (가장 큼)
- 이슈 글: 스플래시 색, 제목 정렬과 건너뛰기 위치, 알림 카드 버튼, 소리 주크박스 대신 목록, 미션 카드 대신 라디오, 권한 세 장 대신 한 장 목록(전체 화면 항목 없음). 피그마에 없는 '알람 화면 배경' 단계가 있고, 미리보기 07:00과 시각 칸 오전 6:30이 다름.
- 폰 그림: `docs/exports/qa-1201/o1.jpg`, `o2.jpg`, `o3.jpg`
- 피그마 확정 (`확정 / 1 온보딩 (O)` 559:7789, 흐름 순서, `docs/pm/naming.md` 온보딩 확정 표):
  - O1 스플래시 741:12713
  - O4-1 알람 시간 1479:12470
  - O4-1a 알림 권한 카드 1479:12491
  - O4-3 벨소리 재생 중 1459:33450 (주크박스)
  - O4-4 미션 1479:12523 (카드)
  - O2-2 전체 화면 알림 1479:12540, O2-3 배터리 1479:12554, O2-4 다른 앱 위 1479:12567 (권한 한 장씩)
- 코드 위치: `feature/edit/.../FirstRunAlarm.kt`(알람 단계), `feature/settings/.../FirstRunPermissions.kt`(권한), `SplashMotion.kt`, `SplashHandwriting.kt`, `OnboardingPage.kt`, `app/.../ui/FirstRunHost.kt`
- '알람 화면 배경'(O4-2) 단계는 naming.md 1장에는 있지만 확정 줄에 없어요. 추천: 확정 흐름대로 빼고 Leader에 알림.
- 다 끝나면 `pm.py submit TSK-429 --note "..." --as "[개발 3x]"`

## 규칙 메모
- 이슈마다: 시험, 빌드 → 내 파일만 커밋, `dev/overnight-11-17` 푸시 → Z플립5 `tools/adb/flip.sh run install -r --user 0 app/build/outputs/apk/debug/app-debug.apk` → `pm.py comment 키 "글" --as` → Leader 알림
- [QA 5]가 폰을 쓰는 중이면 설치하지 않아요. 소리 0, 회전과 설정 그대로(Z플립5 회전 0, 0).
- 빌드는 백그라운드, 도는 중에는 소스를 고치지 않아요. 한글 든 파이썬은 파일로 써서 실행해요.
- 같이 커밋하지 않을 파일: board-artifact.html, docs/pm/*.jsonl, board.html, adb-watch.log
- 라이트만 해요. 아이콘은 Lucide만.
