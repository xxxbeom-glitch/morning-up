# [QA 8-3] 막과 그림자, 아이콘, 움직임 대조 (TSK-445, 12-02)

- **같음 54개, 다름 19개**, 앱에 없음 5개, 대상 아님 8개
- 기준: 피그마 `MazZLYfaQndMh9AxlRcz2v`(디자인 시스템 `137:704`, 화면 `30:2`), 라이트만 봤어요. 앱은 HEAD d2430f24 읽기 전용 사본이에요.
- 경로 줄임: `ds/` = `core/designsystem/src/main/kotlin/com/lumian/morningup/core/designsystem/`, `feature/<모듈>/…/` = 그 모듈의 `src/main/kotlin/.../` 폴더예요.

## 1. 효과 스타일과 막

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| shadow/card | #1A1F26 5%, 0/2, 흐림 12, 퍼짐 0 (변수 shadow/ink-5, effect/offset/2, effect/blur/12) | `ds/theme/MorningTokens.kt:252-255` ShadowTokens, `ds/theme/MorningShadows.kt` card | 같음 |
| shadow/float | 8%, 0/4, 흐림 20 (ink-8) | 같은 파일 float | 같음 |
| shadow/knob | 18%, 0/1, 흐림 3 (ink-18) | 같은 파일 knob | 같음 |
| blur/60 (Home Sky, Ring Plain, Sky Background) | LAYER_BLUR 60 | 토큰 없음 | 앱에 없음 |
| blur/100 (잠들기 glow) | LAYER_BLUR 100 | 토큰 없음 | 앱에 없음 |
| shadow/illust-glow | #B4B8FF 80%, 0/0, 흐림 4 | 토큰 없음 | 앱에 없음 |
| background/dim 변수 값 | palette/14202E-a55 (55%) | `ds/theme/MorningFixedColors.kt:8` Scrim 0x8C14202E (55%) | 같음 |
| background/dim-soft | 14202E-a35, 쓰는 곳 없음 | 없음 | 대상 아님(피그마에서도 안 쓰임) |
| background/scrim | 14202E 불투명, 쓰는 곳 없음 | 없음 | 대상 아님(피그마에서도 안 쓰임) |
| 확정 화면 막의 실제 진하기 | scrim 레이어 25곳이 dim(55%) 위에 칠 투명도 0.55를 또 곱함 → 약 30% (Z2-1만 55%) | `ds/component/MorningDialog.kt:103`, `MorningModalSheet.kt:60`, `MorningDialogSheet.kt:166` 모두 55% | 다름 (피그마 확인 필요, ISS-102) |
| W1 막 (WakeDimMorning 45%, WakeDimNight 60%) | 디자인 시스템 변수에 없음 | `ds/theme/MorningFixedColors.kt` | 대상 아님(변수 아님, 화면 장 QA에서 대조) |

### 부품에 걸린 그림자

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| Bottom Nav | shadow/float | `ds/component/MorningBottomNav.kt:67` float | 같음 |
| Snackbar | shadow/float | `ds/component/MorningMessage.kt:120` float | 같음 |
| Wake Dialog | shadow/float | `feature/ring/…/RingScreens.kt:291` float | 같음 |
| Action Bar(선택 모드) | shadow/float | `feature/home/…/HomeScreen.kt:708` float | 같음 |
| Alarm Card | shadow/card | `feature/home/…/HomeScreen.kt:465` card | 같음 |
| 알람 편집 card/* | shadow/card | `ds/component/MorningSettingsCard.kt:35` card | 같음 |
| card/Crazy Mode | shadow/card | `feature/edit/…/CrazyModeCard.kt:65` card | 같음 |
| Permission Banner | shadow/card | `…/PermissionBanner.kt:81` card | 같음 |
| 재확인 배너(Accordion Card 계열) | shadow/card | `…/RecheckBanner.kt:77` card | 같음 |
| T2 권한 카드 | shadow/card (388:7368) | `…/PermissionPage.kt:370` card | 같음 |
| 방해 금지 안내 카드 | shadow/card | `…/DndGuidePage.kt:195` card | 같음 |
| Toggle 손잡이 | shadow/knob | `ds/component/MorningToggle.kt:142` knob | 같음 |
| Dialog | 그림자 없음 (137:709) | `ds/component/MorningDialog.kt` 그림자 없음 | 같음 (ISS-093 그림자 부분 해결) |
| Bottom Sheet(다이얼로그 시트) | 그림자 없음 | `ds/component/MorningDialogSheet.kt:189` float | 다름 (ISS-114) |
| Bottom Sheet(시트 판) | 그림자 없음 | `ds/component/MorningSheetSurface.kt:36` float | 다름 (ISS-114) |
| 주크박스 카드(S1 소리 고르기) | 효과 스타일 6개에 없는 값 | `feature/edit/…/FirstRunJukebox.kt:227-233` 흐림 32, 0/12, primary 14% | 다름 |

## 2. 아이콘

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| 아이콘 세트 | icon/* 53개, Lucide 모양 (구역 400:1032) | `com.composables.icons.lucide` 만 씀, Material 없음 | 같음 |
| icon/sm | 16 | `ds/theme/MorningTokens.kt:220-229` | 같음 |
| icon/md | 20 | 같은 곳 | 같음 |
| icon/lg | 24 | 같은 곳 | 같음 |
| size/icon-box | 40 | 같은 곳 | 같음 |
| 선 굵기, 끝 | 선 2, ROUND, 색 text/primary | Lucide 기본 선 2, 둥근 끝 | 같음 |
| Icon Button | 24 | `ds/component/MorningIconButton.kt` iconLg | 같음 |
| Top Bar | 24 | `ds/component/MorningTopBar.kt` iconLg | 같음 |
| Bottom Nav(alarm, moon, settings) | 24 | `ds/component/MorningBottomNav.kt` iconLg | 같음 |
| Setting Row chevron | 20 | `ds/component/…SettingRow` ChevronSize 20 | 같음 |
| Nav Row chevron | 16 | `…/PermissionPage.kt`, `SettingsScreen.kt` ChevronSize 16 | 같음 |
| Value Switch Row(Level) chevron, ± | 20 | `ds/component/MorningValueSwitchRow.kt:66` BoxIcon 16 | 다름 |
| Count Stepper ± | 16 | `ds/component/MorningValueSwitchRow.kt:66` 16 | 같음 |
| Sheet Header X | 16 | `…/MotionSheets.kt`, `PowerGuardSheet.kt` CloseIconSize 16 | 같음 |
| Toggle check, x | 14 | `ds/component/MorningToggle.kt` KnobIconSize 14 | 같음 |
| Select Mark | 14 | SelectMark 14 | 같음 |
| Mission Slot X 배지 | 12 | `feature/edit/…/EditMissionSlots` BadgeIcon 12 | 같음 |
| Mission Slot plus | 24 | 같은 파일 AddIcon 24 | 같음 |
| Mission List Row chevron | 20 | 같은 파일 ChevronSize 20 | 같음 |
| Accordion, FAQ chevron | 16 | `…/InfoPages.kt` ChevronDown 16 | 같음 |
| Mission Key delete, check | 24 | `feature/mission/…/QuickMathScreen.kt:209,215` iconMd 20 | 다름 |
| Mission Input check | 24 | `feature/mission/…/DropWordsContent.kt:253` iconMd 20 | 다름 |
| Play Button | 원 32, play 16 | `feature/edit/…/FirstRunJukebox.kt:276-296` 원 28, `:328` PlayIconSize 14 | 다름 |
| 권한 줄 '정확한 알람' | alarm-clock-filled 16 | `…/PermissionPage.kt:160` Lucide.AlarmClock 선, 20 | 다름 (ISS-107) |
| 권한 줄 '전원 종료 방지' | shield-filled 16 | `…/PermissionPage.kt:167` Lucide.Shield 선 | 다름 (ISS-107, ISS-112) |
| 권한 줄 나머지 채움 아이콘 | *-filled 16 | res/drawable `ic_permission_*` 8개 | 같음 |
| 배너 경고 | circle-alert-filled 20 | drawable `ic_banner_alert_shape`, `mark`, BannerIcon 20 | 같음 |
| 잠들기 재생, 멈춤 | play, pause 채움 | `feature/sleep/…/FilledIcon.kt` filled(), `SleepPlayerScreen.kt:239-240` | 같음 |
| Smartphone | 피그마에 없음 | `feature/edit/…/MissionExample.kt:346` | 다름 (ISS-112) |
| Vibrate | 피그마에 없음 | `ShakeContent:136` | 다름 (ISS-112) |
| Lock | 피그마에 없음 | `feature/settings/…/FirstRunMotion.kt:290` | 다름 (ISS-112) |
| 미션 화면 닫기 X | 맞는 피그마 부품을 못 찾음 | MissionFrame X iconMd 20 | 대상 아님(피그마 부품 확정 못 함, 아래 확인 필요) |

## 3. 움직임

| 항목 | 피그마 값 (노드 id) | 앱 값 (파일:줄) | 판정 |
|---|---|---|---|
| 스위치 움직임 | 견본 tsk-327 A안 (피그마 장에 값 없음) | `ds/motion/MorningMotion.kt` SWITCH_STRETCH 31/24, PRESS 120, FILL 170 | 같음 |
| 라디오 움직임 | 피그마 장에 값 없음, 견본 B안 세로 1.4 | 토큰 `MorningMotion.kt:57-60` 1.4/0.86, 부품 `ds/component/MorningRadioRow.kt:148-149` 1.15/0.95 | 대상 아님(피그마 값 없음, TSK-435 진행 중) |
| 체크 움직임 | 견본 A안 | `MorningMotion.kt` CHECK 0.84/220/90/120 | 같음 |
| 누름 크기 | 0.96 | `ds/motion/PressModifiers.kt` pressScale 0.96, SpatialFast | 같음 |
| Motion Waves 4 | 0.1 쉼, 0.45 EASE_OUT ×4(사이 0.01), 0.3 쉼, 0.6 EASE_IN_OUT (643:6974) | `feature/settings/…/FirstRunMotionTokens.kt` 100/450/10/300/600 | 같음 |
| Motion Fullscreen | 1.2 → 0.35/0.15 EASE_OUT → 0.25 → 0.04 LINEAR ×9, 0.45, ×9, 1.2, DISSOLVE 0.4 (632:7251) | 같은 파일 1200/350/150/250/40/10/9번/450/1200/400 | 같음 |
| Motion Battery Dialog | 0.2/0.6 GENTLE, 0.6/0.15 EASE_OUT, 0.1/0.5 GENTLE, 0.8/0.5 GENTLE (853:7426) | 같은 파일, GENTLE 감쇠 0.75 강도 100 | 같음 |
| Motion Overlay Toggle | 0.2/0.6 GENTLE, 0.6/0.15, 0.1/0.5, 1.6/DISSOLVE 0.4 (853:7119) | 같은 파일 600/150/100/500/1600/400 | 같음 |
| Motion Notification Dialog | Battery Dialog와 같음 (1265:29028) | `FirstRunMotion.kt:488` | 같음 |
| T3-4 길이, 시각 | 4.6초, 투명도 0.5→0.75 / 3.85→4.1, 세로 -110→0 (0.5→1.15), 0→-110 (3.6→4.1) (슬롯 15848) | `feature/settings/…/MotionSheets.kt:154-200` 4600ms, 같은 시각 | 같음 |
| T3-4 이징 | 내려옴 EASE_OUT, 올라감 EASE_IN | 같은 곳 EaseInOut, linear | 다름 |
| P5 위치 권한 | 3.2초, 키 전부 (15850) | `MotionSheets.kt:288-375` 3200ms, 키 전부 같음 | 같음 |
| P6 전원 종료 방지 | 4초, 키 전부 (15852) | `PowerGuardSheet.kt:161-235` 4000ms, 키 전부 같음 | 같음 |
| S1-3A 길이 | 3.2초, 상자 0→0.25 / 2.9→3.2 (15868) | `feature/edit/…/MissionExample.kt:121-180` 3200 | 같음 |
| S1-3A 세부 | 정답 체크 1.55에 0.6→1 팝(EASE_OUT_BACK), 커서 깜빡임, 누름 표시 없음 | 체크 바로 나타남, 0.44부터 확인 누름 0.88 추가, 커서 없음 | 다름 |
| S1-4A 길이 | 3.6초 (15870) | `MissionExample.kt:336-379` 3600 | 같음 |
| S1-4A 세부 | 폰 TX ±10만, 0.15초 간격 0.40~1.60, 잔상과 흔들림 선, 횟수 0/1→1/1 1.70~1.80 크기 0.8→1 | 회전 ±16°, 이동 ±24, 잔상과 선 없음, 횟수가 0.111~0.5 동안 차례로 오름 | 다름 |
| S1-6A 길이 | 3.2초 (15874) | `MissionExample.kt:182-240` 3200 | 같음 |
| S1-6A 세부 | 탭 점(투명도 0.2) 0.95~1.90, 이동 0.95→1.30, 눌림 1.35~1.70, 고름 1.40→1.55 | 탭 점 없음, 0.42에 바로 칠함, 눌림 0.95 | 다름 |
| 단어 받기 길이 | 5초, 상자 0→0.25 / 4.7→5.0 (1696:8245) | `MissionExample.kt:243-312` 5000(속도별 3700/2700/2000) | 같음 |
| 단어 받기 세부 | 터질 때 크기 1→1.4, 입력 '사' 1.10, '사과' 1.40, 지움 1.90~2.00, 들어올 때 페이드, 터진 뒤 +13.5 이동 | 크기 1.2, 입력 0.5/1.0초, 지움 1.5초, 페이드 없음, 터진 뒤 멈춤 | 다름 |
| T2-2 슬롯 3개 | 알림 4.16초, 전체 화면 알림 3.9초, 다른 앱 위에 표시 4.16초 (15842, 15844, 15846) | 없음 | 앱에 없음 (TSK-437 진행 중) |
| T2 펼침 슬롯 5개 | 5.2초 ×3, 음량 5.46초, 수면 모드 5.2초 (15854, 15856, 15858, 15860, 1583:20169) | 없음 | 앱에 없음 (TSK-437 진행 중) |
| O2 슬롯 3개 | 15862, 15864, 15866 | 없음 | 대상 아님(확정 화면에 안 쓰임, 11-29 온보딩 되돌림) |
| '안 씀' 묶음 2개 | 668:15430, 673:6981 | 없음 | 대상 아님('안 씀') |
| 확정 화면에 안 쓰이는 모션 세트 | Icon Shake(625:7608), Waves(628:6964), Onboarding Motion(628:6982), Battery Path(666:7746), Sheet Motion(688:7065), Fullscreen Sheet(697:7050), Weather Cloud(876:7135), Weather Night(877:7151) | 없음 | 대상 아님(확정 화면에 인스턴스 없음) |
| 스플래시 좌표 배율 | 규칙 0.375 (Splash 962:7319 등 5종, O1은 1495:19240로 바뀜) | `feature/…/SplashMotion.kt:73` DP_PER_UNIT 0.25 | 다름 (ISS-108) |

## 다른 항목

1. **시트에 피그마에 없는 그림자가 있어요**
   - 피그마: Bottom Sheet 그림자 없음
   - 앱: `MorningDialogSheet.kt:189`, `MorningSheetSurface.kt:36` shadow/float
   - 기존 이슈: ISS-114 / 심각도: low
2. **막이 피그마 화면보다 진해요** (피그마 확인 필요와 같이 봐야 해요)
   - 피그마: 확정 화면 25곳이 dim 55% × 칠 0.55 ≈ 30%
   - 앱: Scrim 55% (`MorningDialog.kt:103`, `MorningModalSheet.kt:60`, `MorningDialogSheet.kt:166`)
   - 기존 이슈: ISS-102 / 심각도: medium
3. **주크박스 카드 그림자가 디자인 시스템에 없는 값이에요**
   - 피그마: 효과 스타일 6개 중 맞는 것 없음
   - 앱: `FirstRunJukebox.kt:227-233` 흐림 32, 아래 12, primary 14%
   - 기존 이슈: 없음 / 심각도: low
4. **Value Switch Row(Level) 아이콘이 작아요**
   - 피그마: 20 / 앱: `MorningValueSwitchRow.kt:66` 16
   - 기존 이슈: QA 7 결과에 있음 / 심각도: low
5. **미션 키패드 지움, 확인 아이콘이 작아요**
   - 피그마: Mission Key 24 / 앱: `QuickMathScreen.kt:209,215` 20
   - 기존 이슈: 없음 / 심각도: medium
6. **단어 입력 확인 아이콘이 작아요**
   - 피그마: Mission Input 24 / 앱: `DropWordsContent.kt:253` 20
   - 기존 이슈: 없음 / 심각도: low
7. **재생 버튼이 작아요**
   - 피그마: Play Button 원 32, 아이콘 16 / 앱: `FirstRunJukebox.kt:276-296,328` 원 28, 아이콘 14
   - 기존 이슈: 없음 / 심각도: low
8. **권한 줄 '정확한 알람' 아이콘이 선 아이콘이고 커요**
   - 피그마: alarm-clock-filled 16 / 앱: `PermissionPage.kt:160` Lucide.AlarmClock 선 20
   - 기존 이슈: ISS-107 / 심각도: low
9. **권한 줄 '전원 종료 방지' 아이콘이 채움이 아니에요**
   - 피그마: shield-filled 16 / 앱: `PermissionPage.kt:167` Lucide.Shield 선
   - 기존 이슈: ISS-107, ISS-112 / 심각도: low
10. **피그마에 없는 아이콘 3개를 써요**
    - 피그마: icon/* 53개에 없음
    - 앱: Smartphone(`MissionExample.kt:346`), Vibrate(`ShakeContent:136`), Lock(`FirstRunMotion.kt:290`)
    - 기존 이슈: ISS-112 / 심각도: low
11. **T3-4 배너 이징이 달라요**
    - 피그마: 내려옴 EASE_OUT, 올라감 EASE_IN / 앱: `MotionSheets.kt:154-200` EaseInOut, linear
    - 기존 이슈: 없음 / 심각도: low
12. **빠른 계산 예제(S1-3A)에 체크 팝과 커서가 없고 누름 표시가 더 있어요**
    - 피그마: 체크 1.55초에 0.6→1 EASE_OUT_BACK, 커서 깜빡임, 누름 표시 없음
    - 앱: `MissionExample.kt:121-180` 체크 바로 나타남, 확인 누름 0.88, 커서 없음
    - 기존 이슈: 없음 / 심각도: low
13. **흔들기 예제(S1-4A) 폰 움직임과 횟수 표시가 달라요**
    - 피그마: TX ±10만, 잔상과 흔들림 선, 횟수 1.70~1.80에 0/1→1/1 크기 0.8→1
    - 앱: `MissionExample.kt:336-379` 회전 ±16°, 이동 ±24, 잔상과 선 없음, 횟수 0.111~0.5에 차례로 오름
    - 기존 이슈: 없음 / 심각도: medium
14. **퀴즈 예제(S1-6A)에 탭 점이 없고 시각이 달라요**
    - 피그마: 탭 점 0.95~1.90, 눌림 1.35~1.70, 고름 1.40→1.55
    - 앱: `MissionExample.kt:182-240` 탭 점 없음, 0.42에 칠함, 눌림 0.95
    - 기존 이슈: 없음 / 심각도: low
15. **단어 받기 예제 크기와 입력 시각이 달라요**
    - 피그마(1696:8245): 터질 때 1.4, 입력 1.10/1.40, 지움 1.90~2.00, 들어올 때 페이드, 터진 뒤 이동
    - 앱: `MissionExample.kt:243-312` 1.2, 입력 0.5/1.0, 지움 1.5, 페이드 없음, 터진 뒤 멈춤
    - 기존 이슈: 없음 / 심각도: low
16. **스플래시 좌표 배율이 규칙과 달라요**
    - 피그마: 배율 0.375 / 앱: `SplashMotion.kt:73` DP_PER_UNIT 0.25
    - 기존 이슈: ISS-108 / 심각도: medium

(표의 '다름' 19개 = 위 16개 항목. 시트 그림자 2곳, 권한 아이콘, 피그마에 없는 아이콘 3개를 한 항목씩으로 묶었어요.)

## 앱에 없음 (참고)
- 효과 blur/60, blur/100, shadow/illust-glow 토큰. 화면에서는 따로 그려서 쓰는지 화면 장 QA에서 같이 봐 주세요.
- 슬롯 8개(T2-2 3개, T2 펼침 5개): [개발 40] TSK-437에서 넣는 중이에요.

## 피그마 확인 필요
- **막 이중 곱셈**: 확정 화면 scrim 레이어 25곳이 `background/dim`(이미 55%)에 칠 투명도 0.55를 또 곱해서 약 30%예요. `docs/design-system.md`(TSK-369)는 'scrim 변수 100% 위에 칠 55% = 55%'를 의도로 적었어요. Z2-1만 칠 1이에요. 어느 쪽이 맞는지 정해야 앱(55%)을 맞출 수 있어요.
- **아이콘 개수**: 구역 400:1032의 실제 부품은 57개가 아니라 53개예요.
- **겹치는 아이콘**: icon/alarm(110:52)과 icon/alarm-clock(137:510)의 경로가 같아요. icon/power가 둘이에요(1344:7166 primary/default, 402:11217 text/primary).
- **bell-off-filled** 안에 선 굵기 2와 5가 섞여 있고, **square-badge-filled**는 선 끝이 NONE이에요(나머지는 ROUND).
- **안 쓰이는 아이콘**: chart, timer-off, headphones, languages, circle-help, flag, crown, power 2개, volume-filled, moon-filled, shield-filled(디자인 시스템 페이지만), external-link, image-plus는 확정 화면과 부품 어디에도 안 쓰여요. triangle-alert는 S0-2, S0-3에서 32로만 쓰여요.
- **미션 화면 닫기 X**: 앱 MissionFrame X(20)에 맞는 피그마 부품을 못 찾았어요.
- **S1-5A**: 확정 장이 아직 떨어지는 슬롯 15872예요. 앱은 좌우 흐름 1696:8245([제안] 장에만 있음)를 따라요(D80). 확정 장을 바꿔야 해요.
- **S1-6A**: 슬롯 15874가 확정 Light 화면에 인스턴스로 없어요.
- **안 쓰이는 모션 세트**: Icon Shake, Waves, Onboarding Motion, Battery Path, Sheet Motion, Fullscreen Sheet, Weather Cloud, Weather Night, Splash 5종(O1은 1495:19240으로 바뀜)이 확정 화면에 안 쓰여요. 남길지 '안 씀'으로 옮길지 정해야 해요.
