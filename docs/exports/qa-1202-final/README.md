# 12-02 [QA 8] 피그마 최종 디자인 시스템 대조 (TSK-445, 라이트)

- 사용자 지시: "피그마에서 정한 최종 디자인 시스템대로 앱 하나하나 QA". **피그마가 최종**이라 앱 값이 다르면 앱이 틀린 것으로 봤어요(예전 결정이라 유지하는 예외 없음).
- 피그마 파일 `MazZLYfaQndMh9AxlRcz2v`(디자인 시스템 페이지, 변수, 글자 스타일, 화면 페이지 확정 구역). 앱은 HEAD `d2430f24` 읽기 전용 사본. 라이트만 봤어요.
- 일꾼 7개가 구성별로 대조했고, 원본 결과는 [`detail/`](detail/)에 있어요. 모든 이슈는 **앱을 피그마에 맞추는 방향**(expected=피그마 값, actual=앱 값)으로 썼어요.

## 1. 결론

- **같음 494, 다름 255**(앱에 없음 41, 대상 아님 66).
- 다름 255개 중 **93개는 잠들기 화면 한 덩어리**(Z1 바탕, 타일 16개, Z2 색)라 고치는 일은 하나예요(ISS-118).
- 앱 색 토큰 79개, 라운드 토큰 6개, 글자 토큰 15개, 그림자 3개는 피그마와 **값이 모두 같아요**. 다름은 토큰이 없는 곳(화면마다 숫자로 흉내 낸 곳)과 부품 모양에서 나와요.
- 가장 큰 문제 5개:
  1. 잠들기 Z1 바탕이 밝은 라이트, 타일과 Z2 색이 피그마와 전혀 다름 (ISS-118, 93항목)
  2. 홈, 울림 하늘에 빛 덩어리가 없고 해, 달, 라이트 밤 장면, 비와 눈 값이 다름 (ISS-124, 18항목) / W1 바탕이 민 하늘 (ISS-125)
  3. 미션 글자: 자간이 남고(-1%, -2%) ExtraBold 글꼴이 없음 (ISS-105, ISS-104 방향 바꿈)
  4. 시간 드럼롤 칸 폭(76/60/28/60)과 오전/오후 글자 28이 다름 (ISS-121)
  5. 울림 D0 미루기가 버튼이 아니라 작은 글자 (ISS-119), 라디오 모양과 줄 높이 (ISS-127)
- 기존 이슈 18개에 댓글, 새 이슈 19개(그중 확인 묶음 2개: Leader 확인 ISS-135, 사용자 확인 ISS-136). 다시 연 이슈는 없어요(ISS-084~117이 모두 열린 상태).
- HEAD에서 이미 피그마와 같아진 것(상태는 건드리지 않음, 개발 방이 resolve하면 돼요): ISS-084 라운드 토큰, 085 Body/Large, 086 시트 제목, 090 미션 체크, 092 스낵바, 093 다이얼로그 그림자, 098 선택 모드, 101 권한 띠 '켜기', 102 막 55%.

## 2. 구성별 판정

| 구성 | 같음 | 다름 | 앱에 없음 | 대상 아님 | 결과 파일 |
|---|---|---|---|---|---|
| 색 변수와 쓰임 | 174 | 103 | 5 | 30 | [qa8-color.md](detail/qa8-color.md) |
| 글자, 간격, 라운드, 크기 | 154 | 46 | 13 | 13 | [qa8-type-dimension.md](detail/qa8-type-dimension.md) |
| 막과 그림자, 아이콘, 움직임 | 54 | 19 | 5 | 8 | [qa8-effect-icon-motion.md](detail/qa8-effect-icon-motion.md) |
| 부품 A (버튼, 입력, 설정) | 25 | 11 | 3 | 5 | [qa8-components-a.md](detail/qa8-components-a.md) |
| 부품 B (내비, 카드, 시트, 알림) | 23 | 25 | 8 | 3 | [qa8-components-b.md](detail/qa8-components-b.md) |
| 부품 C (미션 플레이, 배경, 하늘, 온보딩 틀) | 40 | 37 | 6 | 1 | [qa8-components-c.md](detail/qa8-components-c.md) |
| 화면 장에 쓰인 부품 + T3-4 | 24 | 14 | 1 | 6 | [qa8-screens.md](detail/qa8-screens.md) |
| **합계** | **494** | **255** | **41** | **66** | |

색 다름 103 = 변수 101 + 쓰임 2(W1 막, M2 빛 덩어리, 둘 다 사용자, Leader 확인 묶음으로). 같은 문제가 여러 파일에 겹쳐 나온 곳이 있어요(예: 미션 키 아이콘은 색, 아이콘, 부품 C 세 파일).

## 3. 이슈 표

| ISS 번호 | 부품(또는 토큰 묶음) | 앱 값 → 피그마 값 | 심각도 | 새로/댓글/다시 엶 |
|---|---|---|---|---|
| ISS-118 | 잠들기 Z1, Z2 (art/sleep, sleep-thumb, shader 93개) | 바탕 #F2F4F9 → #0B0E1E~#0E0C13, 타일 팔레트 섞음 → 변수 5색, Z2 섞음 → #2E6F8E~#090D18 외 90개 | medium | 새로 |
| ISS-119 | D0 미루기 (button/snooze-bg) | 글자 13 칠 없음 → 208x60 알약 #191B1E 10%, 글 16, 밤 흰 20% | medium | 새로 |
| ISS-120 | Mission Key, 입력칸 커서 | 아이콘 20 → 24, 확인 아이콘 #0A0D15 → #14202E, 지움 눌림 18% → 14% 외 3개 | medium | 새로 |
| ISS-121 | Time Drumroll, Picker Band | 칸 96/72/24/72 → 76/60/28/60, 오전오후 40 → 28, 온보딩 띠 60% → 100% 외 2개 | medium | 새로 |
| ISS-122 | 미션 예제 글자, 답 칸 | 문제 Bold 24 → ExtraBold 32, 답 칸 가득x40 r10 → 160x48 r12, 보기 여백 8 → 16 외 7개 | low | 새로 |
| ISS-123 | 예제 움직임, T3-4 이징 | S1-4A 회전 ±16 → TX ±10 + 잔상, S1-6A 탭 점 없음 → 있음, T3-4 EaseInOut → EASE_OUT/IN 외 2개 | medium | 새로 |
| ISS-124 | Sky Scene (Home Sky, Ring Plain, Weather Front) | 빛 덩어리 없음 → glow 80% 흐림 60, 라이트 밤 새벽 하늘 → night + 별, 달 halo 200 → 240 외 15개 | medium | 새로 |
| ISS-125 | W1 바탕 | RingSky 민 하늘 → Home Sky + Weather Front | medium | 새로 |
| ISS-126 | Background Tile, bg-preview | 비율 0.57 → 88x128, r12 → r10, 이름 글자 없음 → 있음 외 4개 | low | 새로 |
| ISS-127 | Radio, Radio Row | 채운 원 → 테두리 원 + 점 10, 줄 36 좌우 0 → 44 좌우 24 | medium | 새로 |
| ISS-128 | Choice Chip | 안 고른 칸 0.5 → 1, 좌우 0 → 12 | medium | 새로 |
| ISS-129 | T2 권한 화면, 권한 시트 | 옛 카드 셋 → Accordion + Compact 줄, 단계 번호 줄 없음 → 있음, CTA 사이 4 → 8 외 3개 | medium | 새로 |
| ISS-130 | 홈 (알람 카드, List Actions, Action Bar, 메뉴, H1) | 토글 아이콘 있음 → 없음, 쉬기 줄 아래 24 → 20 글 '이번만 쉬기' → '내일 다시 켜기', 버튼 사이 0 → 4 외 8개 | medium | 새로 |
| ISS-131 | T6 FAQ, T5 카드, Nav Row 오류 | 큰 카드 3장 → 탭 + 질문 카드, 질문 14 → Title/Medium 16 'Q.', 오류 빨강 글 → 경고 아이콘 외 1개 | medium | 새로 |
| ISS-132 | 편집 카드, 미션 줄, 섬네일, 재생 버튼 | 카드 아래 24 → 16, 그림과 글 16 → 12, 섬네일 그라데이션 → 단색 외 6개 | low | 새로 |
| ISS-133 | Plus Label, T1-9 구독 | 직선 그라데이션 → 방사, 카드 테두리 단색 → 각도 그라데이션, 아이콘 secondary → tertiary | low | 새로 |
| ISS-134 | O2-2 폰 속 알람 화면 | 하늘 sky2→sky5 → 빨강 #F2555A→#B3242A | low | 새로 |
| ISS-135 | Leader 확인 필요 묶음 | 피그마끼리 값이 안 맞는 곳 20건(막 이중 곱셈, caret 22/28, 안 쓰는 부품 등) | low | 새로 |
| ISS-136 | 사용자 확인 필요 묶음 | 피그마 장이 깨져 보이는 곳 8건(Soft, Danger 눌림 100% 겹침, 흰 칸에 흰 글 등) | medium | 새로 |
| ISS-089 | Button Alt Soft, Danger 눌림 | 덧칠 12% → 100% 겹침(글 안 보임, 사용자 확인 필요 ISS-136) | low | 댓글 |
| ISS-091 | Tab Chip | 옛 밑줄 탭 → 36 테두리 칩(S5, S5-2, T6) | low | 댓글 |
| ISS-094 | Setting Row | 최소 36 여백 0 → 54(위아래 8) / 44(위아래 12) | low | 댓글 |
| ISS-095 | Value Switch Row Level | 아이콘 16 → 20 (확정 장 0곳, ISS-135) | low | 댓글 |
| ISS-096 | Mission Slot | X 배지 #0B0F16 85% + 흰 테두리 → text/body 테두리 없음, 칸 정사각 → 64 | low | 댓글 |
| ISS-100 | Top Bar, 알람 카드 요일 | 64 + 위 8 → 56, 정한 요일만 → 7개 모두 | low | 댓글 |
| ISS-103 | 숫자 모서리 | 미션 답 줄, 입력칸 12 → 16, 예제 답 칸 10 → 12, 말풍선 12 → 10 외 2개 | medium | 댓글 |
| ISS-104 | ExtraBold 글꼴 | Bold → ExtraBold(글꼴 파일 넣기, 방향 바꿈) 6곳 | medium | 댓글 |
| ISS-105 | Mission/* 글자 | 자간 -2% → 0, Key 24/36 → 24/32, 퀴즈 답 20 → 18 외 6개 | medium | 댓글 |
| ISS-107 | 권한 줄 아이콘과 받침 | 선 20 → 채움 16, 받침 #0B6CF0 → #3FA9F5, tint + 흰 아이콘 → primary/subtle + primary/text | medium | 댓글 |
| ISS-108 | O1 스플래시 | 배율 0.25 → 0.375 | medium | 댓글 |
| ISS-109 | 글자 토큰 | 토큰 15개 → 스타일 31개, Badge/Plus Pretendard → Cal Sans | low | 댓글 |
| ISS-110 | 간격 | 변수에 없는 간격 25곳, 암산 키 사이 10 → 8, 단어 키패드 254 → 248 | low | 댓글 |
| ISS-112 | 아이콘 세트 | Smartphone, Vibrate, Lock, Shield 선 → 피그마 icon/* 53개 안에서 | low | 댓글 |
| ISS-114 | 시트, 주크박스 그림자 | shadow/float → 없음, 주크박스 흐림 32 primary 14% → 효과 스타일 안 값 | low | 댓글 |
| ISS-115 | Count Stepper 끝 값 | textDisabled → text/primary 30% | low | 댓글 |
| ISS-116 | 미션 예제 칸 높이 | 160/216 → 184(수학, 단어)/160/240 | low | 댓글 |
| ISS-117 | T3-4 여는 곳 | 여는 길 없음 → 피그마에도 연결 없음(디자인 결정 필요) | medium | 댓글 |

## 4. 다른 항목 (구성별 대표)

255개 전체는 [`detail/`](detail/) 각 파일의 결과표와 '다른 항목'에 있어요. 여기는 묶음 대표만 적어요.

### 색
| 항목 | 피그마 값 | 앱 값 | ISS |
|---|---|---|---|
| art/sleep 13, sleep-thumb 32, shader 48 | 변수 93개(어두운 밤, 타일별 5색) | 라이트 바탕, 팔레트 섞음 | ISS-118 |
| mission/on-confirm | #14202E | #0A0D15 | ISS-120 |
| mission/key-delete-pressed-bg, key-confirm-pressed-bg | 흰 14%, 흰 80% | 18%, 눌림 없음 | ISS-120 |
| button/snooze-bg, -night | #191B1E 10%, 흰 20% | 칠 없음 | ISS-119 |
| art/mission-thumb 4개 | 단색 | 그라데이션 | ISS-132 |
| art/system/F2555A, B3242A | 빨강 | 하늘 | ISS-134 |
| W1 막, M2 빛 덩어리 | 100% | 45/60%, 55/38/35% | ISS-136, ISS-135 |

### 글자, 간격, 라운드, 크기
| 항목 | 피그마 값 | 앱 값 | ISS |
|---|---|---|---|
| Mission/Word, Label, Key, Hint, 입력 값 | 자간 0, Key 24/32, Hint 16/18 | -1%, -2%, 24/36, 16/24 | ISS-105 |
| Mission/Problem, Count, 퀴즈 문제, 예제 | ExtraBold | Bold, SemiBold | ISS-104, ISS-122 |
| 퀴즈 분야, 답, 오답 아래 | 15, 18, 15 | 16, 20, 16 | ISS-105 |
| size/drumroll-* 4개, 오전/오후 글자 | 76/60/28/328, 28 | 96/72/24/264, 40 | ISS-121 |
| size/example-h, answer-w/h, 예제 글자 6곳 | 184/240, 160x48 | 160/216, 가득x40 | ISS-116, ISS-122 |
| 미션 답 줄, 입력칸 모서리 | 16 | 12 | ISS-103 |
| 암산 키 사이, 단어 키패드 높이, 간격 25곳 | 8, 248 | 10, 254 | ISS-110 |
| size/caret-h | 22(화면 28) | 24 | ISS-120, ISS-135 |
| size/mission-slot-h | 64 | 정사각 | ISS-096 |
| Badge/Plus | Cal Sans | Pretendard | ISS-109 |

### 막과 그림자, 아이콘, 움직임
| 항목 | 피그마 값 | 앱 값 | ISS |
|---|---|---|---|
| 시트 판, 권한 시트 그림자 | 없음 | shadow/float | ISS-114 |
| 주크박스 카드 그림자 | 효과 스타일 안 | 흐림 32 primary 14% | ISS-114 |
| Mission Key, Input 아이콘 | 24 | 20 | ISS-120 |
| 권한 줄 정확한 알람, 전원 종료 방지 | 채움 16 | 선 20 | ISS-107 |
| Smartphone, Vibrate, Lock | 세트에 없음 | 씀 | ISS-112 |
| Play Button | 32/16 | 28/14 | ISS-135 |
| S1-3A, S1-4A, S1-6A, 단어 받기, T3-4 이징 | 장 키 값 | 다른 시각, 크기 | ISS-123 |
| 스플래시 배율 | 0.375 | 0.25 | ISS-108 |
| 막 실제 진하기 | 약 30%(이중 곱셈) | 55% | ISS-135 |

### 부품 A, B, C, 화면
| 항목 | 피그마 값 | 앱 값 | ISS |
|---|---|---|---|
| Button Alt Soft, Danger 눌림 | 100% 겹침 | 12% | ISS-089, ISS-136 |
| Radio, Radio Row | 테두리 원, 44 좌우 24 | 채운 원, 36 좌우 0 | ISS-127 |
| Setting Row | 54/44 | 36 | ISS-094 |
| Choice Chip | 투명도 1, 좌우 12 | 0.5, 0 | ISS-128 |
| Permission Row, Compact, Accordion, Step=All, T2-2 번호 줄 | 확정 T2 구조 | 옛 카드 | ISS-129, ISS-107 |
| Nav Row 오류 | 경고 아이콘 | 빨강 글 | ISS-131 |
| Count Stepper 끝 값 | text/primary 30% | textDisabled | ISS-115 |
| Top Bar, 알람 카드 요일 | 56, 7개 | 64+8, 정한 요일만 | ISS-100 |
| 알람 카드 토글, Rest Offer, List Actions, Action Bar, Menu Item, H1, H3 그림자, 배너 아래 | 장 값 | 다름 | ISS-130 |
| 말풍선, 배터리 안내, 미션 썸네일 모서리 | 10 | 12, 22% | ISS-103 |
| Mission Card, Mission List Row, 편집 카드 아래 | 12, 2/16, 16 | 16, 0/0, 24 | ISS-132 |
| Mission Slot X 배지 | text/body, 테두리 없음 | #0B0F16 85% + 흰 1.5 | ISS-096 |
| Plus Label, 구독 카드 테두리, 환불 아이콘 | 방사, 각도 그라데이션, tertiary | 직선, 단색, secondary | ISS-133 |
| FAQ, 라이선스 카드 | 탭 + 질문 카드, Subtitle | 큰 카드, 제목만 | ISS-131 |
| Sky Background, Sun, Moon, Weather | glow, 단계, 입자 값 | 없음, 다름 | ISS-124 |
| W1 하늘 | Home Sky + 날씨 | 민 하늘 | ISS-125 |
| Background Tile | 88x128 r10 이름 원 체크 | 0.57 r12 이름 없음 사각 체크 | ISS-126 |
| Picker Band, Time Drumroll | 100%, 76/60/28/60 | 60%, 96/72/24/72 | ISS-121 |
| D0 미루기 | 알약 버튼 | 글자 | ISS-119 |
| Z2 종료 타이머 칩 오른쪽 | 20 | 16 | ISS-118 |

## 5. T3-4 미션 포기 시트 (ISS-117)

- **피그마에 여는 곳 연결이 없어요.** 화면 페이지 프로토타입 연결 143개 중 T3-4(`1414:48439`)로 가거나 나오는 연결 0개, 화살표 0개, 'T3-4'나 '미션 포기 알림'이 든 주석 0개예요.
- T3-4 시트 뒤 바탕은 옛 T3 실험실 장이고, 옛 T3 장들은 보관 페이지로 옮겨졌어요.
- 확정 장에서 같은 스위치는 S0 알람 편집 `card/기상 미션`의 `row/미션 포기 사용하기`(예: `1455:34697`)뿐이에요. 앱 S0 토글은 시트 없이 바로 꺼요(`EditScreen.kt:624-633`).
- 앱: `LabPage.kt`의 `HideEscapeSheet`는 T3-4 모양과 같지만, `navigate(LabDestination)`을 부르는 곳이 0곳이라 볼 길이 없어요.
- 결론: ISS-117은 그대로 열려 있어요. **어디서 열지 디자인 결정이 먼저 필요해요**(자연스러운 후보: S0 '미션 포기 사용하기'를 끌 때). ISS-117에 댓글, ISS-135 20번에 같이 올렸어요.

## 6. 사용자 확인 필요 (ISS-136)

피그마 장이 깨져 보여 앱을 어느 값에 맞출지 정할 수 없는 곳이에요.

| # | 노드 | 증상 |
|---|---|---|
| 1 | `345:7619`, `345:7623` | Button Alt Soft 눌림이 primary/default 100% 겹침이라 파란 칠에 파란 글(ISS-089) |
| 2 | `345:7611`, `345:7615` | Button Alt Danger 눌림이 text/primary 100% 겹침이라 거의 검정(ISS-089) |
| 3 | `341:1077` Pressed | Mission Card 눌림 칠 text/primary 100%라 검정 카드 |
| 4 | `373:7670`~`373:7676`, `494:8227`~`494:8230` | M2, M2-1 보기 칸이 흰 100%에 흰 글 |
| 5 | `220:3375` | Z2 종료 타이머 칩이 흰 100%에 밝은 글 |
| 6 | `269:9535` 등 6장 | W1 해제 뒤 막이 검정 100%(하늘 안 보임), 앱 45%, 60% |
| 7 | `189:1424` | Menu Item 원본 크기가 1696x1830으로 깨짐 |
| 8 | `1483:49675` 등 | Onboarding Background 인스턴스에 흰 100% 칠이 덮임 |

## 7. Leader 확인 필요 (ISS-135)

피그마 안에서 값이 서로 맞지 않거나 쓰는 곳이 없어 기준을 정해야 하는 곳이에요.

| # | 내용 | 출처 |
|---|---|---|
| 1 | 막 이중 곱셈: 확정 화면 scrim 25곳이 dim 55% x 칠 0.55 = 약 30%, 문서는 55% | effect-icon-motion |
| 2 | size/caret-h 22 vs 화면 커서 28 | type-dimension |
| 3 | Mission/Input Large 28은 원본에만, 화면은 Mission/Label 24 | type-dimension, components-c |
| 4 | Mission Input 원본 320x64 테두리 없음 vs 화면 200x56 흰 1px | components-c |
| 5 | 키패드 사이 확정 장 8 vs 수정안 10 | type-dimension |
| 6 | Typography `400:1030`, Dimension `400:1031` 구역 표시 값이 옛 값, 일부만 보임 | type-dimension |
| 7 | 권한 아이콘 받침 색이 장마다 다름(6D7CF2/3FA9F5, 4C8DF0/9B7BEA, F2675A/34C17A) | color |
| 8 | M2 빛 덩어리만 100%(다른 미션 55/38/35%) | color |
| 9 | Next Alarm Header Banner 아래 25(토큰 아님) | components-b |
| 10 | 알람 카드 토글 Icon=No로 바뀐 것인지 | components-b |
| 11 | Wake Dialog 28/10, Count Stepper 14, Guide 16, Skeleton 24, 배너 16/22에 변수, 스타일 없음. 화면 글 약 700개가 스타일 없음 | components-b, type-dimension |
| 12 | Slider 예제 레일 8 vs S6 6 | components-a, b |
| 13 | Count Stepper 눌림 상태 없음 | components-a |
| 14 | Play Button 부품 32 vs O4-3 손그림 28 | effect-icon-motion, screens |
| 15 | 화면에 안 쓰는 부품: Value Switch Row, Box Button, Mission Timer, Mission Ring, Mission Tile, Picker Band, Background Tile, Sheet Page Header, Info Box | components-a, b, c |
| 16 | 아이콘 53개(구역 표시 57), alarm과 alarm-clock 같음, power 2개, 안 쓰는 아이콘, 미션 닫기 X 부품 없음 | effect-icon-motion |
| 17 | S1-5A 확정 장이 옛 슬롯, S1-6A 슬롯이 확정 화면에 없음 | effect-icon-motion |
| 18 | 확정 화면에 안 쓰는 모션 세트(Icon Shake 등 8개, Splash 5종) | effect-icon-motion |
| 19 | 첫 실행 움직임 칸이 원본의 0.75배 인스턴스 | type-dimension |
| 20 | T3-4 여는 곳 연결 없음(ISS-117) | screens |

## 바뀐 기록
- 12-02 [QA 8]: 처음 씀. 이슈 새로 ISS-118~136, 댓글 ISS-089, 091, 094, 095, 096, 100, 103, 104, 105, 107, 108, 109, 110, 112, 114, 115, 116, 117.
