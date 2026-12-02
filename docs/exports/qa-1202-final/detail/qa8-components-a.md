# [QA 8-4] 부품 A (버튼과 입력, 설정) 대조 결과

- 기준: 피그마가 최종, 라이트만. 앱은 HEAD(d2430f24) 사본 기준.
- 피그마 구역: `Button` 400:1033, `Input and Settings` 400:1034, 그리고 목록에 있어 구역 밖에서 찾은 부품(Hold Bar, Hold Button, Tab Chip, Radio Row, Select Mark, Count Stepper, Slider, Drumroll, Picker Band, Bottom CTA).

**같음 25개, 다름 11개, 앱에 없음 3개, 대상 아님 5개 (모두 44줄)**

## 결과표

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Button 크기 | Large 56 `size/button-lg`, Medium 48 `size/button`, Circle 112 (112:59) | Large 56, Medium 48, Circle 112 (`core/designsystem/.../component/MorningButton.kt:38-39`) | 같음 |
| Button 칠 상태 | Default `primary/default`, Pressed `primary/pressed`, Disabled `background/raised` + 글 `text/disabled` (112:59) | 같은 토큰 (`MorningButton.kt:79-88`) | 같음 |
| Button 글자 | Large, Circle `Title/Medium`, Medium `Body/Medium Strong`, 글 `primary/on` (112:59) | `titleMedium`, `bodyMediumStrong` (`MorningButton.kt:121`) | 같음 |
| Button 모서리, 좌우 여백 | `radius/button` 12, Circle `radius/full`, 좌우 `space/16` (112:59) | `radiusButton` (`MorningButton.kt:96`), 좌우 16 | 같음 |
| Icon Button Default | 48, `radius/full`, 칠 없음, 아이콘 24 `text/primary` (112:92) | 48, 칠 없음, `iconLg` 24 `textPrimary` (`component/MorningIconButton.kt`) | 같음 |
| Icon Button Active | `primary/subtle` + 아이콘 `primary/text` (112:92) | `primarySubtle` + `primaryText` (`MorningIconButton.kt:22`) | 같음 |
| Button Alt Secondary | `background/raised`, 글 `text/primary`, 눌림 `border/default`, 꺼짐 `background/raised` + `text/disabled` (137:647) | 같은 토큰 (`MorningButton.kt:79-88`) | 같음 |
| Button Alt Danger 기본, 꺼짐 | `status/error-fill` + `status/on-error`, 꺼짐 `background/raised` + `text/disabled` (137:647) | 같은 토큰 (`MorningButton.kt:79-88`) | 같음 |
| Button Alt Danger 눌림 | `text/primary` 겹침 100% (345:7611, 345:7615) | `PRESSED_OVERLAY_ALPHA = 0.12f` 겹침 (`MorningButton.kt:52`) | 다름 |
| Button Alt Soft 기본, 꺼짐 | `primary/subtle` + `primary/text`, 꺼짐 `background/raised` + `text/disabled` (137:647) | 같은 토큰 (`MorningButton.kt:79-88`) | 같음 |
| Button Alt Soft 눌림 | `primary/default` 겹침 100% (345:7619, 345:7623) | 12% 겹침 (`MorningButton.kt:52`) | 다름 |
| Play Button | 32 원 `surface/card`, 재생 아이콘 16 `primary/text`. 확정 장 S0-2, S0-3 권한 경고 창 미션 칸 오른쪽 위 8곳 (286:7379) | 미션 칸에 재생 버튼 없음. `feature/edit/.../FirstRunJukebox.kt:276-298`의 PlayButton(28, `primaryDefault`)은 다른 부품 | 앱에 없음 |
| CTA Sub Button | 48, 안쪽 12/16, `Body/Large` `text/secondary` (1290:29019) | `MorningOnboarding.kt:132-138`, `component/MorningDialogSheet.kt:268-282` 같은 값 | 같음 |
| Ghost Pill | 40, 좌우 20, `button/ghost-bg` 14%, 눌림 `button/ghost-pressed-bg` 24%, `Body/Medium Strong` `text/on-sky` (1605:20192) | 40, `space20`, Pill 14% / PillPressed 24%, `textOnSky` (`component/MorningGhostPillButton.kt`) | 같음 |
| Preview Button | 36, `radius/chip`, `primary/subtle`, `Body/Small Strong` `primary/text` (297:7400) | 같은 값 (`component/MorningPreviewButton.kt`). 부품은 쓰는 곳 없음, 홈은 `feature/home/.../HomeScreen.kt:530-550`에서 같은 값으로 따로 그림 | 같음 |
| Hold Bar | 208×60 `radius/full`, Idle `primary/default` + `primary/on`, Holding `primary/subtle` 위 진행 `primary/default`, `Title/Medium` | 같은 값 (`feature/ring/.../HoldBar.kt:58-160`) | 같음 |
| Hold Button | 144 링 + Circle 112, Idle/Holding/Done (1043:18985) | 없음 | 대상 아님(보관 장에서만 씀) |
| Toggle Default | 48×28, 손잡이 22 `surface/card` + `shadow/knob`, on-mark 1.5×8 x 10.75, 아이콘 14 (112:49) | 같은 값 (`component/MorningToggle.kt`) | 같음 |
| Toggle Small | 36×20, 손잡이 14, on-mark 1.5×6 x 8.75 (112:49) | 같은 값 (`MorningToggle.kt`) | 같음 |
| Toggle Disabled | 투명도 0.5 (112:49) | `DISABLED_ALPHA = 0.5f` (`MorningToggle.kt:56`) | 같음 |
| Day Chip | 36, `radius/chip`, 고름 `primary/subtle` + 1 `primary/default` 테두리 + `Body/Small Strong` `primary/text`, 안 고름 `background/raised` + `Body/Small` `text/tertiary` + 칸 투명도 0.5 (112:54) | 같은 값 (`component/MorningDayChip.kt`) | 같음 |
| Choice Chip 크기, 칠, 글자 | 36, `radius/chip`, 고름 `primary/subtle` + `Body/Small Strong` `primary/text`, 안 고름 `background/raised` + `Body/Small` `text/tertiary` (469:761) | 같은 값 (`component/MorningChoiceChip.kt:261`) | 같음 |
| Choice Chip 안 고른 칸 투명도 | 1 (469:761) | 0.5 (`MorningChoiceChip.kt:262, 286`) | 다름 |
| Choice Chip 좌우 여백 | `space/12` (469:761) | 없음. 폭을 정하지 않는 곳(`feature/edit/.../MissionPickPage.kt:324-330`)은 글에 딱 붙음 | 다름 |
| Tab Chip | 36, 좌우 12, `radius/chip`, `surface/card`, 고름 1.5 `primary/default` 테두리, 안 고름 1 `border/default` (S5, S5-2, T6에서 씀) | 없음. `feature/edit/.../SoundPage.kt:142-212`, `SleepScreen.kt:168`은 옛 밑줄 탭 | 앱에 없음 |
| Setting Row 높이, 위아래 여백 | 값 있음 54 `size/row-tall` 위아래 8, 값 없음 44 `size/row-plain` 위아래 12 (112:105) | `heightIn(min = sizeRow 36)`, 위아래 여백 없음 (`component/MorningSettingRow.kt:55`) | 다름 |
| Setting Row 나머지 | 사이 16, 라벨 `Body/Medium` `text/body`, 값 `Caption/Medium` `text/secondary`, chevron 20 `text/tertiary`, Disabled `text/disabled` + 토글 0.5 (112:105) | 같은 값 (`MorningSettingRow.kt:69`) | 같음 |
| Nav Row 크기, 글자 | 44, 사이 5, 라벨 `Body/Medium` `text/body`, 값 `Caption/Medium` `text/secondary`, chevron 16 `text/tertiary` (137:648) | 같은 값 (`feature/settings/.../SettingsScreen.kt:54-58, 297-348`) | 같음 |
| Nav Row 오류 표시 | `triangle-alert-filled` 16 아이콘 (137:648) | 값 글자를 `statusError` 빨강으로 (`SettingsScreen.kt:297-348`) | 다름 |
| Permission Row Default | 64, 아이콘 칸 40 `primary/subtle` + 아이콘 16 `primary/text`, 제목과 설명 사이 2 (137:692) | 칸 `spec.tint` 색, 아이콘 흰색 20, 사이 0 (`feature/settings/.../PermissionPage.kt:66-74, 392-457`) | 다름 |
| Permission Row Compact | 20 높이, 제목 `Body/Medium` `text/body`, Accordion Card 안(T2 1583:20251) | 없음. T2는 옛 64 줄 카드 셋 (`PermissionPage.kt:289-360`) | 앱에 없음 |
| Radio | 원 20, 테두리 2 안쪽. 고름 `primary/default` 테두리 + 점 10(칠 없음), 안 고름 `control/track-off` 2 (148:69) | 고름 채운 원 `primaryDefault` + 흰 점 8, 안 고름 1.5 `textDisabled` (`component/MorningRadioRow.kt`) | 다름 |
| Radio Row | 44, 좌우 24, 사이 8, `radius/tile` | 기본 36, 좌우 0 (`MorningRadioRow.kt`). 쓰는 곳마다 덮어씀: `SoundPage.kt:124-133` 44, `MissionPickPage.kt:113-120` 좌우 16, `DetailPages.kt:129, 264` 36 | 다름 |
| Select Mark | On `primary/default` 20, 모서리 6, 체크 14 `text/inverse`, Off 1.5 `text/disabled` | 같은 값 (`component/MorningSelectMark.kt`) | 같음 |
| Value Switch Row | Level, Count (341:1047) | Level 코드는 남았지만 안 씀 (`component/MorningValueSwitchRow.kt`) | 대상 아님(확정 장에서 0곳, 보관 장만) |
| Box Button | 32, 모서리 8, 아이콘 20 (343:7433) | 없음 | 대상 아님(확정 장에서 0곳) |
| Count Stepper 크기, 칠, 글자 | 줄 48, 막대 144×40 모서리 14 안쪽 4, 칸 32 `radius/chip` #FFFFFF, 아이콘 16, 값 15/24 -0.15 | 같은 값 (`MorningValueSwitchRow.kt`) | 같음 |
| Count Stepper 끝 값 | 아이콘 `text/primary` 그대로 + 투명도 0.3 | 아이콘 `textDisabled` (`MorningValueSwitchRow.kt:185`) | 다름 |
| Count Stepper 눌림 | 피그마에 상태 없음 | 칠 `controlTrackOff` (`MorningValueSwitchRow.kt:129`) | 대상 아님(피그마에 기준 없음) |
| Time Drumroll | 328×192, AmPm 76(오른쪽 16) + Hour 60 + Colon 28 + Minute 60. AmPm `Headline/Number` 28/36, 숫자 `Display/Medium` 40/48, 쌍점 아래 6 | AmPm 96 + 사이 8 + 72 + 24 + 72, 오전오후도 40, 쌍점 아래 4 (`feature/edit/.../EditScreen.kt:73-75, 450-530`) | 다름 |
| Slider(예제용) | 레일 8, 손잡이 흰색 + 2 테두리 (1244:22321) | 없음 | 대상 아님(바텀시트 예제와 보관 장에서만 씀, 실제 S6는 아래 줄) |
| S6 볼륨 슬라이더 | 아이콘 20, 트랙 6 `control/track-off`, 채움 `primary/default`, 손잡이 24 `control/knob` 그림자 1/3/18% (1412:11466) | 같은 값 (`feature/edit/.../DetailPages.kt:63-66, 157-251`) | 같음 |
| Picker Band | 328×64 `surface/card` `radius/tile` (1483:49524) | 64, `surfaceCard`, `radiusTile` (`EditScreen.kt:450-530`) | 같음 |
| Bottom CTA | 안쪽 위 16, 좌우 16, 아래 8, 사이 8, Button Large + CTA Sub (1483:49522) | 같은 값 (`core/designsystem/.../component/MorningOnboarding.kt:109-127`) | 같음 |

## 다른 항목

1. **시간 드럼롤 칸 폭과 오전오후 글자 크기가 다름**
   - 피그마: AmPm 76(오른쪽 16) / Hour 60 / Colon 28 / Minute 60, 오전오후 `Headline/Number` 28/36, 쌍점 아래 6
   - 앱: 96 + 8 + 72 + 24 + 72, 오전오후 40, 쌍점 아래 4 (`EditScreen.kt:73-75, 450-530`)
   - 기존 이슈: 없음(새 이슈). 글자 토큰 `Headline/Number Muted` 없음은 ISS-109
   - 심각도: medium
2. **라디오 모양이 다름(채운 원 대신 테두리 원)**
   - 피그마: 테두리 2 `primary/default` + 점 10 `primary/default`, 안 고름 `control/track-off` 2 (148:69)
   - 앱: 채운 원 + 흰 점 8, 안 고름 1.5 `textDisabled`
   - 기존 이슈: TSK-435 댓글로 알림, ISS 없음
   - 심각도: medium
3. **라디오 줄 높이와 여백이 다름, 쓰는 곳마다 덮어씀**
   - 피그마: 44, 좌우 24, 사이 8, `radius/tile`
   - 앱: 기본 36, 좌우 0. SoundPage 44, MissionPickPage 좌우 16, DetailPages 36 등 제각각
   - 기존 이슈: 없음
   - 심각도: medium
4. **설정 줄 높이가 낮음**
   - 피그마: 값 있음 54(위아래 8), 값 없음 44(위아래 12)
   - 앱: 최소 36, 여백 없음 (`MorningSettingRow.kt:55`)
   - 기존 이슈: ISS-094
   - 심각도: medium
5. **선택 칩 안 고른 칸이 반투명**
   - 피그마: 투명도 1 (469:761)
   - 앱: 0.5 (`MorningChoiceChip.kt:262, 286`)
   - 기존 이슈: TSK-436 댓글로 알림
   - 심각도: medium
6. **선택 칩 좌우 여백 없음**
   - 피그마: `space/12`
   - 앱: 없음. 퀴즈 분야 칩(`MissionPickPage.kt:324-330`)은 피그마 S1-6A에서 Day Chip인데 앱은 Choice Chip
   - 기존 이슈: 없음
   - 심각도: low
7. **권한 줄 아이콘 칸 색과 크기가 다름**
   - 피그마: 칸 `primary/subtle` + 아이콘 16 `primary/text`, 제목과 설명 사이 2
   - 앱: 칸 `spec.tint` 색 + 흰 아이콘 20, 사이 0
   - 기존 이슈: ISS-107
   - 심각도: medium
8. **Danger 버튼 눌림 겹침 세기가 다름**
   - 피그마: `text/primary` 100% (345:7611, 345:7615)
   - 앱: 12%
   - 기존 이슈: ISS-089
   - 심각도: low (피그마 확인 필요와 함께 봐야 함)
9. **Soft 버튼 눌림 겹침 세기가 다름**
   - 피그마: `primary/default` 100% (345:7619, 345:7623)
   - 앱: 12%
   - 기존 이슈: ISS-089
   - 심각도: low (피그마 확인 필요와 함께 봐야 함)
10. **설정 메뉴 줄 오류 표시 방식이 다름**
    - 피그마: `triangle-alert-filled` 16 아이콘 (137:648, 기본 숨김)
    - 앱: 값 글자를 빨강 `statusError`로
    - 기존 이슈: 없음
    - 심각도: low
11. **카운트 조절기 끝 값 아이콘 색이 다름**
    - 피그마: `text/primary` + 투명도 0.3
    - 앱: `textDisabled` (`MorningValueSwitchRow.kt:185`)
    - 기존 이슈: ISS-115와 반대 방향(그 이슈와 함께 정리 필요)
    - 심각도: low

### 앱에 없음
- **Tab Chip**: S5, S5-2, T6에서 씀. 앱은 옛 밑줄 탭(`SoundPage.kt:142-212`, `SleepScreen.kt:168`), T6에는 탭 없음. ISS-091.
- **Permission Row Compact + Accordion Card**: 확정 T2(1583:20251) 구조. 앱 T2는 옛 카드 셋(`PermissionPage.kt:289-360`). ISS-107과 같이 보면 돼요.
- **Play Button(미션 칸 재생)**: S0-2, S0-3 권한 경고 창 미션 칸 8곳. 앱 미션 칸에는 없음. 새 이슈 후보, low.

## 피그마 확인 필요

- **Soft 눌림 장 글이 안 보임**: 345:7619, 345:7623. `primary/default`를 100% 겹쳐서 파란 칠 위에 파란 글(`primary/text`)이 돼요. 앱을 맞추기 전에 디자인 방이 값을 정해야 해요.
- **Danger 눌림 장이 거의 검정**: 345:7611, 345:7615. `text/primary` 100% 겹침이라 빨강이 사라져요. 의도인지 확인이 필요해요.
- **Value Switch Row(341:1047), Box Button(343:7433)이 구역에 남아 있음**: 확정 장에서 쓰는 곳이 0곳이에요. 정리하면 ISS-095도 닫을 수 있어요.
- **Slider(예제용, 1244:22321)와 실제 S6 슬라이더(1412:11466) 모양이 서로 다름**: 예제는 레일 8 + 테두리 손잡이, S6는 트랙 6 + 그림자 손잡이. 앱은 S6와 같아요. 예제 부품을 S6에 맞출지 확인이 필요해요.
- **Count Stepper 눌림 상태 없음**: 앱은 `controlTrackOff`로 칠해요. 기준이 필요해요.

## 참고 (쓰지 않는 앱 코드)
- `MorningPreviewButton`: 부품을 쓰는 곳이 없어요. 홈 '이번만 쉬기'(`HomeScreen.kt:530-550`)가 같은 값으로 따로 그려요.
- `MorningValueSwitchRow` Level 타입, `MissionColors.TextPill`(88%): 쓰는 곳이 없어요.
- `MorningSettingRow` 주석은 toggleLocked 0.45라고 적혀 있지만 실제 값은 0.5예요(주석만 틀림).
