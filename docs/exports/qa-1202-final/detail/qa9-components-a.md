# [QA 9] 부품 A (버튼과 입력, 설정) 재대조 (TSK-445, 12-02)

- **다시 본 수 12개: 같음(고쳐짐) 9개, 다름(남음) 1개, 제외 2개**
  - QA 8-4의 '다름' 11줄 + QA 8이 '선택 칩 좌우 여백' 항목 안에 덧붙여 적은 '퀴즈 분야 칩 종류' 1줄을 따로 셌어요.
- 기준: [QA 8-4] `qa8-components-a.md`. 피그마 값은 QA 8이 적은 값을 그대로 썼어요(피그마는 다시 열지 않음). 앱은 HEAD 07152c95 읽기 전용 사본, 라이트만.
- 경로 줄임: `ds/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/`, `edit/` `settings/` = 각 feature 모듈의 `src/main/kotlin/com/lumian/morningup/feature/<모듈>/`.

## 결과표

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| Button Alt Danger 눌림 | `text/primary` 겹침 100% (345:7611, 345:7615) | `ds/component/MorningButton.kt:52` 겹침 12% 그대로 | 제외(ISS-089 사용자 확인 대기, ISS-136 Danger 눌림 장 깨짐) | ISS-089 |
| Button Alt Soft 눌림 | `primary/default` 겹침 100% (345:7619, 345:7623) | `ds/component/MorningButton.kt:52, 82` 12% 그대로 | 제외(ISS-089 사용자 확인 대기, ISS-136 Soft 눌림 장 깨짐) | ISS-089 |
| Choice Chip 안 고른 칸 투명도 | 1 (469:761) | `ds/component/MorningChoiceChip.kt:55-68` 투명도 줄이는 값 없음(1) | 같음 | 없음(ISS-128에서 고침) |
| Choice Chip 좌우 여백 | `space/12` (469:761) | `ds/component/MorningChoiceChip.kt:61` padding(horizontal = space12) | 같음 | ISS-128 |
| 퀴즈 분야 칩 종류 (QA 8 항목 6 덧붙임) | S1-6A에서는 Day Chip(고름 1 `primary/default` 테두리, 안 고름 칸 0.5) | `edit/MissionPickPage.kt:323-339` 여전히 MorningChoiceChip | 다름 | 없음 |
| Setting Row 높이, 위아래 여백 | 값 있음 54(위아래 8), 값 없음 44(위아래 12) (112:105) | `ds/component/MorningSettingRow.kt:55` heightIn(min = sizeRowTall 54 / sizeRowPlain 44), 가운데 맞춤 | 같음 | ISS-094 |
| Nav Row 오류 표시 | `triangle-alert-filled` 16 (137:648) | `settings/SettingsScreen.kt:337-340, 360` 채운 삼각 경고 16 `status/error`, 값 글자는 `text/secondary` | 같음 | 없음(ISS-131에서 고침) |
| Permission Row Default | 아이콘 칸 40 `primary/subtle` + 아이콘 16 `primary/text`, 사이 2 (137:692) | 옛 아이콘 칸 줄이 없어짐. T2는 피그마 T2(1583:20251)대로 Accordion Card + Compact 줄(`settings/PermissionPage.kt:333-347`, `PermissionGuide.kt:162`) | 같음(그 자리 앱 줄이 확정 T2 구조로 바뀜) | ISS-107 |
| Radio | 원 20, 테두리 2, 고름 `primary/default` 테두리 + 점 10, 안 고름 `control/track-off` 2 (148:69) | `ds/component/MorningRadioRow.kt:53-55, 88-93, 150-157` 20, 2, 점 10, 고름 primary 테두리+점, 안 고름 controlTrackOff 2. 묶음 표시도 `MorningSettingsCard.kt:45-52` 같은 값 | 같음 | 없음 |
| Radio Row | 44, 좌우 24, 사이 8, `radius/tile` | `ds/component/MorningRadioRow.kt:185-210` 높이 sizeRowPlain 44 고정, 왼쪽 24, 사이 8, 오른쪽 24, radiusTile. 쓰는 곳은 높이, 좌우를 덮어쓰지 않음(MissionPickPage 칠, BackgroundPage 아래 여백만) | 같음 | 없음(ISS-127에서 고침) |
| Count Stepper 끝 값 | 아이콘 `text/primary` + 투명도 0.3 | `ds/component/MorningValueSwitchRow.kt:231, 239` textPrimary × 0.3 | 같음 | ISS-115 |
| Time Drumroll | AmPm 76(오른쪽 16) + Hour 60 + Colon 28 + Minute 60, AmPm `Headline/Number` 28/36, 숫자 40/48, 쌍점 아래 6 | `edit/EditScreen.kt:75-82, 488-540` 76(60+16)/60/28/60 토큰, 오전오후 headlineNumber, 숫자 displayMedium, ColonLift 6 | 같음 | 없음(ISS-121에서 고침) |

## 남은 다름

1. **퀴즈 분야 칩이 Day Chip이 아니라 Choice Chip이에요**
   - 피그마 값: S1-6A 분야 칩은 Day Chip(고름 `primary/subtle` + 1 `primary/default` 테두리, 안 고름 칸 투명도 0.5)
   - 앱 값: `edit/MissionPickPage.kt:323-339` MorningChoiceChip(테두리 없음, 투명도 1)
   - 관련 ISS: 없음 (QA 8이 '선택 칩 좌우 여백' 항목 안에 적은 덧붙임)
   - 심각도 제안: low

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-089 | 제외 (사용자 확인 대기) |
| ISS-094 | 모두 고쳐짐 |
| ISS-107 | 모두 고쳐짐 (이 파일 범위의 Permission Row Default) |
| ISS-115 | 모두 고쳐짐 |
| ISS-109 | 해당 줄(드럼롤 오전오후 글자) 고쳐짐 |
| 번호 없음 | 남음 1개 (퀴즈 분야 칩 종류) |

## 참고 (앱에 없음이었던 것)
- **Permission Row Compact + Accordion Card**: 개발 42가 새로 만들었어요(`settings/PermissionGuide.kt:162` CompactPermissionRow, 높이 20 `:66`). 이번 대상이 아니라 세부 값은 보지 않았어요.
- **Tab Chip**: ISS-091(사용자 확인 대기)이라 다시 보지 않았어요.
- **Play Button(미션 칸 재생)**: ISS-132로 넣지 않기로 했어요.
