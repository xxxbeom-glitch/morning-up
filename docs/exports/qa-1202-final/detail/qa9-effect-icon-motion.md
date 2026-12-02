# [QA 9] 막과 그림자, 아이콘, 움직임 재대조 (TSK-445, 12-02)

- **다시 본 수 19개: 같음(고쳐짐) 11개, 다름(남음) 5개, 제외 3개**
- 기준: [QA 8-3] `qa8-effect-icon-motion.md`의 '다름' 19줄. 피그마 값은 QA 8이 적은 값을 그대로 썼어요(피그마는 다시 열지 않음). 앱은 HEAD 07152c95 읽기 전용 사본, 라이트만.
- 경로 줄임: `ds/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/`, `edit/` `mission/` `settings/` = 각 feature 모듈의 `src/main/kotlin/com/lumian/morningup/feature/<모듈>/`.

## 결과표

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| 확정 화면 막의 실제 진하기 | 25곳 dim 55% × 칠 0.55 ≈ 30% | `ds/component/MorningDialog.kt:103`, `MorningModalSheet.kt:65`, `MorningDialogSheet.kt:164` Scrim 55% 그대로 | 제외(ISS-135 막 이중 곱셈, 사용자 확인 대기) | ISS-102 |
| Bottom Sheet(다이얼로그 시트) 그림자 | 없음 | `ds/component/MorningDialogSheet.kt:182-189` 그림자 없음 (개발 41 `5e799310`) | 같음 | ISS-114 |
| Bottom Sheet(시트 판) 그림자 | 없음 | `ds/component/MorningSheetSurface.kt:31-37` 그림자 없음 | 같음 | ISS-114 |
| 주크박스 카드(S1 소리 고르기) 그림자 | 효과 스타일 6개에 없는 값 | `edit/FirstRunJukebox.kt:233-239, 326` 흐림 32, 0/12, primary 14% 그대로 | 다름 | 없음 |
| Value Switch Row(Level) 아이콘 | 20 | `ds/component/MorningValueSwitchRow.kt:65` BoxIcon 16 그대로. 단 Level 형은 앱에서 쓰는 곳 0곳(모두 Count) | 제외(ISS-135 안 쓰는 부품, QA 8-4도 확정 장 0곳으로 대상 아님) | 없음 |
| Mission Key 지움, 확인 아이콘 | 24 | `mission/QuickMathScreen.kt:216, 222` iconLg 24 | 같음 | 없음(ISS-120에서 고침) |
| Mission Input(단어 키패드) 아이콘 | 24 | `mission/DropWordsContent.kt:255` iconLg 24 | 같음 | 없음(ISS-120에서 고침) |
| Play Button | 원 32, play 16 | `edit/FirstRunJukebox.kt:333-334` 원 28, 아이콘 14 그대로 | 제외(ISS-135 Play Button 32/28, ISS-132 넣지 않음) | ISS-132 |
| 권한 줄 '정확한 알람' 아이콘 | alarm-clock-filled 16 | `settings/PermissionPage.kt:138` 채움 그림 `ic_permission_exact`. T2가 Compact 줄(아이콘 없음)로 바뀌어 화면에도 선 아이콘이 없어요 | 같음 | ISS-107 |
| 권한 줄 '전원 종료 방지' 아이콘 | shield-filled 16 | `settings/PermissionPage.kt:145` 정의만 Lucide.Shield로 남음. 그리는 곳 없음(T2 Compact 줄은 아이콘 없음, PL2 시트 `PermissionStepSheet.kt:329`는 채움 그림만 그리고 전원 종료 방지 줄도 없음) | 같음(화면에 안 나옴) | ISS-107, ISS-112 |
| Smartphone 아이콘 | 피그마에 없음 | 안 씀. `edit/MissionExample.kt:591-616` 폰을 직접 그림 | 같음 | ISS-112 |
| Vibrate 아이콘 | 피그마에 없음 | `mission/ShakeShakeContent.kt:130` Lucide.Vibrate 그대로 | 다름 | ISS-112 |
| Lock 아이콘 | 피그마에 없음 | `settings/FirstRunMotion.kt:291` Lucide.Lock 그대로 | 다름 | ISS-112 |
| T3-4 배너 이징 | 내려옴 EASE_OUT, 올라감 EASE_IN | `settings/MotionSheets.kt:147, 186-196` 내려옴, 올라감 모두 EaseInOut 그대로 | 다름 | 없음 |
| S1-3A 빠른 계산 세부 | 체크 1.55에 0.6→1 EASE_OUT_BACK, 커서 깜빡임, 누름 표시 없음 | `edit/MissionExample.kt:210-250` 체크 1.55 0.6→1 EaseOutBack, 커서 0.2~0.5 깜빡임과 1.5 꺼짐, 누름 없음 | 같음 | 없음(ISS-122, 123에서 고침) |
| S1-4A 흔들기 세부 | TX ±10, 0.15초 간격 0.40~1.60, 잔상과 흔들림 선, 횟수 1.70~1.80 0/1→1/1 크기 0.8→1 | `edit/MissionExample.kt:513-588` TX ±10, 0.15초 간격, 잔상 ±14° 25%와 선, 횟수 1.7~1.8, 0.8→1 | 같음 | 없음 |
| S1-6A 퀴즈 세부 | 탭 점(0.2) 0.95~1.90, 이동 0.95→1.30, 눌림 1.35~1.70, 고름 1.40→1.55 | `edit/MissionExample.kt:317-376` 같은 시각과 값 | 같음 | 없음 |
| 단어 받기 세부 | 터질 때 1→1.4, 입력 1.10/1.40, 지움 1.90~2.00, 들어올 때 페이드, 터진 뒤 +13.5 이동 | `edit/MissionExample.kt:412-485` 1.4, 1.1/1.4, 지움 1.9~2.0, 터지는 동안 45/초로 계속 흐름(0.3초 13.5). **들어올 때 페이드는 없음**(칸 밖에서 미끄러져 들어오기만 함) | 다름(일부 남음) | 없음 |
| 스플래시 좌표 배율 | 0.375 | `settings/SplashMotion.kt:73` DP_PER_UNIT 0.375 | 같음 | ISS-108 |

## 남은 다름

1. **주크박스 카드 그림자가 디자인 시스템에 없는 값이에요**
   - 피그마 값: 효과 스타일 6개(card, float, knob 등) 중 맞는 것 없음
   - 앱 값: `edit/FirstRunJukebox.kt:233-239, 326` 흐림 32, 아래 12, primary 14%
   - 관련 ISS: 없음 (QA 8도 새 항목)
   - 심각도 제안: low
2. **피그마에 없는 Vibrate 아이콘을 써요**
   - 피그마 값: icon/* 53개에 없음
   - 앱 값: `mission/ShakeShakeContent.kt:130` Lucide.Vibrate
   - 관련 ISS: ISS-112
   - 심각도 제안: low
3. **피그마에 없는 Lock 아이콘을 써요**
   - 피그마 값: icon/* 53개에 없음
   - 앱 값: `settings/FirstRunMotion.kt:291` Lucide.Lock
   - 관련 ISS: ISS-112
   - 심각도 제안: low
4. **T3-4 미션 포기 배너 이징이 달라요**
   - 피그마 값: 내려옴 EASE_OUT, 올라감 EASE_IN
   - 앱 값: `settings/MotionSheets.kt:147, 186-196` 둘 다 EaseInOut
   - 관련 ISS: 없음
   - 심각도 제안: low
5. **단어 받기 예제에서 단어가 들어올 때 페이드가 없어요** (나머지 세부는 고쳐짐)
   - 피그마 값(1696:8245): 들어올 때 페이드
   - 앱 값: `edit/MissionExample.kt:457-485` 칸 밖에서 미끄러져 들어오기만 하고 투명도 변화 없음
   - 관련 ISS: 없음
   - 심각도 제안: low

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-102 | 제외 (ISS-135 막 이중 곱셈) |
| ISS-114 | 모두 고쳐짐 |
| ISS-107 | 모두 고쳐짐 (권한 아이콘 둘 다 화면에서 맞음) |
| ISS-112 | 남음 2개 (Vibrate, Lock). Smartphone은 고쳐짐 |
| ISS-108 | 모두 고쳐짐 |
| ISS-132 | 제외 (Play Button 넣지 않음) |
| 번호 없음 | 남음 3개 (주크박스 그림자, T3-4 이징, 단어 받기 페이드) |

## 참고
- `ds/component/MorningDialogSheet.kt:81` 주석은 아직 '그림자 `shadow/float`'이라고 적혀 있어요. 코드에는 그림자가 없어서 주석만 틀려요.
- `settings/PermissionPage.kt:145`의 `RowIcon.Line(Lucide.Shield)`와 `RowIcon.Line` 타입은 이제 그리는 곳이 없는 코드예요.
- QA 8의 '앱에 없음' 중 T2 펼침 슬롯 5개는 개발 42가 `settings/PermissionMotions.kt`(새 파일)로 넣었어요(TSK-440). 이번 재대조 대상은 아니라 값은 보지 않았어요.
