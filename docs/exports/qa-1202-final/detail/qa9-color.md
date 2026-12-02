# [QA 9] 색(라이트) 재대조 (qa8-color.md, HEAD 07152c95)

**다시 본 수 106개: 같음(고쳐짐) 103개, 다름(남음) 1개, 제외 2개.**

- 대상: [QA 8] `qa8-color.md`의 `다름` 103개(변수 101 + 쓰임 2)와, '다른 항목' 목록에 올라 있던 `앱에 없음` 3개(미루기 알약 2색, 확인 키 눌림 칠)를 함께 봤어요.
- 앱: 읽기 전용 사본 HEAD 07152c95. 경로 줄임 `.../`는 `src/main/kotlin/com/lumian/morningup/<모듈>/`예요.
- 잠들기 93개는 스크립트로 봤어요. [QA 8] 표의 피그마 hex 93개를 `feature/sleep/.../SleepArt.kt` 안의 `0xAARRGGBB` 값과 하나씩 맞춰 보니 **93개 모두 있고, 타일마다 같은 줄(같은 트랙)에 피그마 순서대로** 들어 있어요. 알파도 맞아요(타일 그림자 `0xA6` = 65%, 아래 흐림 0 → 92% → 100%, 빛 덩어리 100%).
- 쓰는 곳도 봤어요. Z1 바탕 `SleepScreen.kt:99`, 빛 덩어리 `:100, :158-172`, 아래 흐림 `:136`, 타일 `:254-262`(`drawTileArt` + `TileShade`), Z2 바탕 `SleepPlayerScreen.kt:133`(`thumb.second → thumb.first → NightBase`), Z2 빛 `:213-232`(얼룩 0, 2, 1번 색), 숨 빛 `:123`(빗소리는 `#A0CDF0`).
- Z1 글자색: `SleepScreen`은 `textPrimary` 등을 쓰지만, 잠들기 탭을 열면 `app/.../ui/MorningUpApp.kt:56-58`이 다크 테마로 감싸서 어두운 바탕 위에 밝은 글로 나와요. Z2는 `SleepPlayerScreen.kt:101`이 다크로 감싸요.

## 결과표

| 항목 | 피그마 값 | 지금 앱 값 (파일:줄) | 판정 | ISS |
|---|---|---|---|---|
| `art/sleep/0B0E1E` | #0B0E1E | feature/sleep/.../SleepArt.kt:18 `LoungeTop` (SleepScreen.kt:99) | 같음 | ISS-118 |
| `art/sleep/0E0C13` | #0E0C13 | SleepArt.kt:19 `LoungeBottom` (SleepScreen.kt:99) | 같음 | ISS-118 |
| `art/sleep/1E2E66` | #1E2E66 | SleepArt.kt:33 빛 100% | 같음 | ISS-118 |
| `art/sleep/4A2C6E` | #4A2C6E | SleepArt.kt:34 빛 100% | 같음 | ISS-118 |
| `art/sleep/3A2238` | #3A2238 | SleepArt.kt:35 빛 100% | 같음 | ISS-118 |
| `art/sleep/0E0C13-a0` | #0E0C13 0% | SleepArt.kt:24 (SleepScreen.kt:136) | 같음 | ISS-118 |
| `art/sleep/0E0C13-a92` | #0E0C13 92% | SleepArt.kt:25 (SleepScreen.kt:136) | 같음 | ISS-118 |
| `art/sleep-thumb/0A0D1A-a0` | #0A0D1A 0% | SleepArt.kt:39 `0x000A0D1A` (SleepScreen.kt:259) | 같음 | ISS-118 |
| `art/sleep-thumb/0A0D1A-a65` | #0A0D1A 65% | SleepArt.kt:39 `0xA60A0D1A` | 같음 | ISS-118 |
| 빗소리 `sleep-thumb/1B2A4A`, `2E6F8E`, `shader/7FB8E6`, `B39DDB`, `3FA7A0` (5개) | 같은 값 | SleepArt.kt:93 `night_rain` | 같음 | ISS-118 |
| 파도 `0F3550`, `1F8A9A`, `7EE0D6`, `3E5BC2`, `C7F0FF` (5개) | 같은 값 | SleepArt.kt:94 `waves` | 같음 | ISS-118 |
| 숲 `1E3A2E`, `5C8A5A`, `E8C27A`, `9FD39B`, `F2A68C` (5개) | 같은 값 | SleepArt.kt:95 `forest_birds` | 같음 | ISS-118 |
| 모닥불 `2A1420`, `B5452E`, `FFB35C`, `E0567A`, `FFD9A0` (5개) | 같은 값 | SleepArt.kt:96 `campfire` | 같음 | ISS-118 |
| 깊은 밤 `shader/7A5CFF`, `E07AC8`, `2B4FA8` (3개) | 같은 값 | SleepArt.kt:98 `deep_night` (바탕 #120E2E → #3A2A7A) | 같음 | ISS-118 |
| 구름 `3A4A86`, `9A8FD6`, `FFC4E1`, `A7D8FF`, `F5E6FF` (5개) | 같은 값 | SleepArt.kt:99 `cloud_walk` | 같음 | ISS-118 |
| 느린 숨 `1E4A4A`, `6A7FC8`, `B4F0D8`, `D6B8FF`, `8FD6FF` (5개) | 같은 값 | SleepArt.kt:100 `slow_breath` | 같음 | ISS-118 |
| 별 들판 `0C1230`, `2A3570`, `FFE08A`, `6E7BFF`, `C8A4FF` (5개) | 같은 값 | SleepArt.kt:101 `starry_field` | 같음 | ISS-118 |
| 조용한 방 `1A2236`, `4A5E8E`, `B8C7FF`, `8E7CC3`, `E2D4F0` (5개) | 같은 값 | SleepArt.kt:102 `quiet_room` | 같음 | ISS-118 |
| 달 산책 `1C2A3E`, `6C88A8`, `F4EBD0`, `9CC3E6`, `C9B6E4` (5개) | 같은 값 | SleepArt.kt:103 `moon_walk` | 같음 | ISS-118 |
| 새벽 왈츠 `1E2440`, `7A6FB0`, `F2C6D8`, `8FB4E8`, `5A4E9A` (5개) | 같은 값 | SleepArt.kt:104 `dawn_waltz` | 같음 | ISS-118 |
| 빗속 소나타 `16283A`, `4F7EA0`, `BFE3F2`, `9A8FD0`, `2E5E7A` (5개) | 같은 값 | SleepArt.kt:105 `rain_sonata` | 같음 | ISS-118 |
| 빗속 창가 `1F2E36`, `5E6E8A`, `E8A87C`, `7EC4B8`, `C38FB0` (5개) | 같은 값 | SleepArt.kt:106 `two_am` | 같음 | ISS-118 |
| 늦은 오후 `4A2340`, `E07A5F`, `FFD38A`, `F4A3B4`, `9B6FD1` (5개) | 같은 값 | SleepArt.kt:107 `slow_afternoon` | 같음 | ISS-118 |
| 골목 카페 `2E1E1A`, `9A6A4E`, `F2C48A`, `C77A6A`, `6E8A7A` (5개) | 같은 값 | SleepArt.kt:108 `alley_cafe` | 같음 | ISS-118 |
| 밤 버스 `141A30`, `4A3A6E`, `FF9E7A`, `5A7AE0`, `E07AB0` (5개) | 같은 값 | SleepArt.kt:109 `night_bus` | 같음 | ISS-118 |
| `art/sleep/2E6F8E`, `1B2A4A` (Z2 바탕) | #2E6F8E → #1B2A4A → #090D18 | SleepArt.kt:93 + SleepPlayerScreen.kt:133 | 같음 | ISS-118 |
| `art/sleep/7FB8E6`, `3FA7A0`, `B39DDB` (Z2 빛) | 100% | SleepArt.kt:93 + SleepPlayerScreen.kt:213-232 | 같음 | ISS-118 |
| `art/sleep/A0CDF0` (Z2 숨) | #A0CDF0 | SleepArt.kt:93 `breath` (SleepPlayerScreen.kt:123) | 같음 | ISS-118 |
| `mission/on-confirm` | #14202E | core/designsystem/.../theme/MissionColors.kt:86 #14202E (QuickMathScreen.kt:221, MissionHostScreen.kt:206) | 같음 | ISS-120 |
| `mission/key-delete-pressed-bg` | 흰 14% | MissionColors.kt:77 흰 14% (QuickMathScreen.kt:170, DropWordsContent.kt:245) | 같음 | ISS-120 |
| `mission/key-confirm-pressed-bg` (다른 항목 10) | 흰 80% | MissionColors.kt:83 흰 80% (QuickMathScreen.kt:171) | 같음 | ISS-120 |
| `art/system/F2555A` | #F2555A | feature/settings/.../FirstRunMotionTokens.kt:86 (FirstRunMotion.kt:337) | 같음 | ISS-134 |
| `art/system/B3242A` | #B3242A | FirstRunMotionTokens.kt:87 (FirstRunMotion.kt:337) | 같음 | ISS-134 |
| `art/mission-thumb/6BB1F1` | 단색 #6BB1F1 | feature/edit/src/main/res/drawable/mission_thumb_drop_words.xml:8 단색, 도형 흰 100% | 같음 | ISS-132 |
| `art/mission-thumb/BCA1F1` | 단색 #BCA1F1 | mission_thumb_pop_quiz.xml:8 단색 | 같음 | ISS-132 |
| `art/mission-thumb/F5AB74` | 단색 #F5AB74 | mission_thumb_quick_math.xml:8 단색 | 같음 | ISS-132 |
| `art/mission-thumb/67CDB6` | 단색 #67CDB6 | mission_thumb_shake_shake.xml:8 단색 | 같음 | ISS-132 |
| `button/snooze-bg` (다른 항목 5) | #191B1E 10%, 208x60 알약 | core/designsystem/.../theme/MorningFixedColors.kt:35 `0x1A191B1E` (RingScreens.kt:295, 293 크기 208x60) | 같음 | ISS-119 |
| `button/snooze-bg-night` (다른 항목 5) | #FFFFFF 20% (`1578:12710`) | MorningFixedColors.kt:38 `0x33F2F5FA` = #F2F5FA 20% | 다름 | ISS-119 |
| W1 해제 완료 뒤 막 (쓰임) | `fixed/black` 100% | MorningFixedColors.kt 45%, 60% | 제외(ISS-136 W1 막 100%, 사용자 확인 대기) | ISS-136 |
| M2 Pop Quiz 빛 덩어리 (쓰임) | `art/ambient/*` 100% | MissionColors.kt 55/38/35% | 제외(ISS-135 M2 빛 덩어리, 사용자 확인 대기) | ISS-135 |

표에서 잠들기 타일은 트랙 하나(5색)를 한 줄로 묶었어요. 잠들기 변수 93개 = Z1 바탕과 빛 5개 + 아래 흐림 2개 + 타일 그림자 2개 + 타일 색 78개(15트랙 x 5색 + 깊은 밤 얼룩 3색, 깊은 밤 바탕 #120E2E는 [QA 8]에서 이미 같음) + Z2 6개예요. 스크립트 결과 93개 모두 같은 값이에요.

## 남은 다름

1. **밤 미루기 알약 칠이 흰색이 아니라 #F2F5FA예요**
   - 증상 한 줄: 밤 울림 D0의 'n분 뒤 다시' 알약 칠이 피그마 흰 20%가 아니라 살짝 회색빛 #F2F5FA 20%예요(글자도 `text/on-sky` 다크 값 #F2F5FA).
   - 피그마 값: `1578:12710` `button/snooze-bg-night` 라이트 #FFFFFF 20% (다크 값이 #F2F5FA 20%)
   - 앱 값: `core/designsystem/.../theme/MorningFixedColors.kt:38` `SnoozeBgNight = 0x33F2F5FA`, 쓰는 곳 `feature/ring/.../RingScreens.kt:295`. 밤 울림은 `RingRoute.kt:106`이 다크 테마로 감싸서 글자도 `textOnSky` 다크 값 #F2F5FA(`RingScreens.kt:305`)가 돼요.
   - 참고: 앱은 '라이트' 설정이면 밤에도 아침 하늘(D0 아침)만 보여 줘요(`RingRoute.kt:100-102`). 그래서 이 차이는 '자동' 설정의 밤에만 보이고, 20% 위라 눈으로는 거의 안 보여요. 피그마 라이트 장 기준으로는 다름이에요.
   - 관련 ISS: ISS-119
   - 심각도 제안: low

## ISS별 판정

| ISS | 판정 |
|---|---|
| ISS-118 (잠들기 Z1, Z2, 타일 색) | 모두 고쳐짐 (93개 같음) |
| ISS-119 (미루기 알약) | 남음 1개 (밤 칠 #F2F5FA vs 흰색, 낮 칠과 크기는 같음) |
| ISS-120 (미션 확인 키 아이콘 색, 지우기, 확인 키 눌림) | 모두 고쳐짐 |
| ISS-132 (미션 섬네일 단색) | 모두 고쳐짐 (색 기준) |
| ISS-134 (O2-2 빨강) | 모두 고쳐짐 |
| ISS-135 (M2 빛 덩어리) | 제외 |
| ISS-136 (W1 막 100%) | 제외 |
