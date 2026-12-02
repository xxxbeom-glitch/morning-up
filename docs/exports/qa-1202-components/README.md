# 12-02 [QA 7] 공통 부품별 피그마와 앱 대조 (TSK-439, 라이트)

- 사용자 지시(12-02): "컴퍼넌트 별 디자인이 잘 반영됐는지에 대한 QA도 필요해". 12-01 화면 단위 QA(`docs/exports/qa-1201/`)에 이어 이번에는 **부품 단위**로 봤어요.
- 피그마: 파일 `MazZLYfaQndMh9AxlRcz2v`, `디자인 시스템` 페이지(`137:704`) 부품을 Figma MCP로 읽음(변수 이름, Light 값, 글자 스타일까지). 시트 제목은 `S4 다시 잠들기 방지 시트`(`461:8297`) 실제 장으로 한 번 더 확인.
- 앱: `core/designsystem/.../theme/MorningTokens.kt`, `component/*.kt`, 각 feature 화면 코드. 12-02 11시 작업 사본 기준(칩은 [개발 40]이 TSK-436으로, 라디오는 [개발 39]가 TSK-435로 고치는 중이라 그 두 부품은 진행 중 값).
- 방법: 코드 값과 피그마 값 대조. 폰 캡처는 아래 '폰 확인' 절 참고.
- 판정: 같음 / 다름 / 앱에 없음 / 피그마에 없음.

## 한눈에

| 묶음 | 부품 수 | 같음 | 다름 | 앱에 없음 | 피그마에 없음 |
|---|---|---|---|---|---|
| 기초 값(라운드, 글자, 색, 그림자) | 4 | 2 | 2 | 0 | 0 |
| 버튼 | 8 | 1 | 7 | 0 | 0 |
| 고르기 부품(칩, 토글, 라디오, 체크) | 8 | 2 | 5 | 1 | 0 |
| 설정 줄과 값 바꾸기 | 5 | 1 | 4 | 0 | 0 |
| 시트, 다이얼로그, 알림 | 6 | 1 | 4 | 0 | 1 |
| 내비게이션(상단바, 하단 메뉴, 탭) | 4 | 2 | 2 | 0 | 0 |
| 카드와 기타 | 8 | 5 | 2 | 1 | 0 |
| **합계** | **43** | **14** | **26** | **2** | **1** |

가장 큰 것은 **라운드 변수 4개가 앱에 안 들어간 것**이에요(11-29 D56에서 피그마는 줄였는데 앱 토큰은 옛 값). 카드, 버튼, 칩, 시트, 드럼롤 띠, 다이얼로그가 모두 2~4 더 둥글게 나와요. 토큰 비교 시험(`FigmaTokenParityTest`)의 기준 파일도 11-17 값이라 이 차이를 잡지 못해요.

## 1. 기초 값

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| 라운드 변수 | `radius/card` 20, `tile` 12, `button` 12, `chip` 10 (D56, 11-29) | `MorningTokens.kt` card 24, tile 16, button 16, chip 12 | 4개 모두 옛 값. `checkbox` 6, `full` 999는 같음 | **다름 (ISS)** |
| 글자 스타일 | 18개. `Body/Large` Medium 16/24, `Control/Value` SemiBold 15/24 -1%, `Headline/Number Muted` Regular 28/36, `Badge/Plus` Regular 11/14 | 15개. `Body/Large` 15/22. 나머지 3개는 토큰 없이 부품 안에 숫자로 씀(`Control/Value`는 값 같음) | `Body/Large` 크기와 줄 높이 다름(CTA 글자 버튼, Dialog Sheet 설명에 씀) | **다름 (ISS)** |
| 색 변수 (Light) | 쓰는 변수 29개 | 값 모두 같음. `status/error-fill`, `status/on-error`, `control/stepper-button`, `button/ghost-bg`는 앱 토큰 이름이 없고 같은 값(`statusError`, `DangerOn`, `surfaceCard`, `MissionColors.Pill`)을 씀 | 이름만 다름, 값 같음 | 같음 |
| 그림자 | `shadow/card` 2/12 5%, `float` 4/20 8%, `knob` 1/3 18% | 같은 값 | 없음 | 같음 |

## 2. 버튼

| 부품 | 피그마 | 앱 (`MorningButton`) | 차이 | 판정 |
|---|---|---|---|---|
| Button 기본(Large 56, Medium 48, Circle 112) 크기, 글자 | 좌우 16, Large `Title/Medium`, Medium `Body/Medium Strong`, 칠 `primary/default`, 눌림 `primary/pressed`, 글 `primary/on` | 같음 | 모서리만 라운드 변수 차이(16 vs 12) | 같음 (라운드 제외) |
| Button 기본 비활성 | 칠 `background/raised`, 글 `text/disabled` | 파란 칠 그대로 투명도 0.45 | 흐린 파랑 vs 회색 칸 | **다름 (ISS)** |
| Button Alt Secondary | 칠 `background/raised`, 글 `text/primary`, 눌림 `border/default` | 글 `text/body`, 눌림 `control/track-off` | 글 색 한 단계, 눌림 칠 진함 | **다름 (ISS)** |
| Button Alt Danger | 칠 `status/error-fill`, 눌림은 위에 `text/primary` 겹침(어두워짐) | 눌림에도 같은 빨강 | 눌림 모습 없음 | **다름 (ISS)** |
| Button Alt Soft | 칠 `primary/subtle`, 글 `primary/text`, 눌림은 `primary/default` 겹침 | 눌림에도 같은 칠 | 눌림 모습 없음 | **다름 (ISS, 위와 묶음)** |
| Ghost Pill Button | 높이 40, 좌우 20, 칠 흰색 14%(눌림 24%), 글 `text/on-sky` 100% | 칠 같음, 글 흰색 88% | 글 투명도 | **다름 (ISS, 작은 것 묶음)** |
| CTA Sub Button(글자 버튼 '나중에 하기') | 높이 48, 위아래 12 좌우 16, `Body/Large` 16/24 `text/secondary` | `MorningSheetTextButton`: `Body/Medium Strong` 14 `text/tertiary`, 위아래 12 좌우 16 | 글 크기, 굵기, 색 | **다름 (ISS)** |
| Icon Button | 48 원, 아이콘 24, 기본 `text/primary`, Active 칠 `primary/subtle` + 아이콘 `primary/text` | Active 아이콘 `primary/default` | Active 아이콘 색 한 단계 | **다름 (ISS, 작은 것 묶음)** |

## 3. 고르기 부품

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Toggle (Default 48×28, Small 36×20) | 안쪽 3, 손잡이 22/14 원 + `shadow/knob`, 켬 세로선 1.5×8(작은 것 6), Icon=Yes 체크/X 14 | 같음(`MorningToggle`) | 없음 | 같음 |
| Toggle 비활성 | Setting Row Disabled 안 토글 투명도 0.50 | 0.45 | 0.05 | **다름 (ISS, 작은 것 묶음)** |
| Day Chip (요일) | 36×36, `radius/chip` 10, 고름 `primary/subtle` + 안쪽 1 `primary/default` 테두리 + `Body/Small Strong` `primary/text`, 안 고름 `background/raised` + `Body/Small` `text/tertiary` + 칸 투명도 0.5 | 작업 사본에서 같게 고쳐지는 중(TSK-436). 모서리는 토큰 12 | 모서리(라운드 변수) | 다름 → **TSK-436 댓글** |
| Choice Chip (다시 울림 등) | 높이 36, 좌우 12, `radius/chip` 10, 안 고름 칸 **투명도 1**(흐리지 않음) | 안 고름 칸 투명도 0.5, 모서리 12 | 안 고른 칩이 반쯤 흐림, 모서리 | 다름 → **TSK-436 댓글** |
| Tab Chip (알람음, 자주 묻는 질문 탭) | 11-29 새 부품. `surface/card` 칠, 고름 `primary/default` 1.5 테두리 + `Body/Small Strong` `primary/text`, 안 고름 `border/default` 1 테두리 + `text/tertiary` | 알람음 화면은 옛 밑줄 탭(`SoundPage.GroupTabs`) | 탭 모양 자체가 옛 것 | **앱에 없음 (ISS)** |
| Radio | 24 틀 안 지름 20. 고름 = `primary/default` 2 **테두리 원 + 파란 점 10**(칠 없음), 안 고름 = `control/track-off` 2 테두리 | 고름 = 파랑으로 **꽉 찬 원 + 흰 점 8**, 안 고름 = `text/disabled` 1.5 테두리 | 고른 모양, 테두리 두께와 색 | 다름 → **TSK-435 댓글** |
| Select Mark (체크박스) | 20, 모서리 6, On `primary/default` + 체크 14 `text/inverse`, Off `text/disabled` 1.5 테두리 | 같음 | 없음 | 같음 |
| Mission Check (미션 고르기 체크) | 24 **둥근 사각(모서리 `radius/chip` 10)**, On 체크 16 `primary/on`, Off `text/disabled` 1.5 테두리 | 원(`CircleShape`) | 모양 | **다름 (ISS)** |

## 4. 설정 줄과 값 바꾸기

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Setting Row (On, Off, Disabled, Chevron) | 값 있음 높이 54(위아래 8), 값 없음 44(위아래 12), 글과 토글 사이 16, 라벨 `Body/Medium` `text/body`, 값 `Caption/Medium` `text/secondary`(끔 `text/disabled`), 사이 4, chevron 20 `text/tertiary` | 최소 높이 36, 위아래 여백 없음, 글과 토글 사이 12. 색, 글자, 사이 4, chevron 같음 | 줄 높이(54/44 vs 40/36)와 사이 12. 카드의 줄 사이 16이 일부를 메워서 화면에서는 차이가 작을 수 있음 | **다름 (ISS, 화면 확인 필요)** |
| Radio Row | 높이 44, 좌우 24, 사이 8, 고름 `Body/Medium Strong` `primary/text`, 안 고름 `Body/Medium` `text/primary` | 높이 36(카드 안 기준, 주석에 이유), 좌우 0 | 높이, 좌우 여백 | 다름 (카드 안은 앱 의도. 시트 목록에서 확인 필요, 이슈 안 올림) |
| Count Stepper (횟수) | 한 덩어리 막대 144×40, 모서리 14, 안쪽 4, 사이 8, 칸 32 모서리 `radius/chip` 10 `control/stepper-button`, 아이콘 16, 값 `Control/Value` 15/24, 끝 칸 아이콘 투명도 0.3 | `MorningValueSwitchRow` Count: 막대 14/4, 칸 32 흰색, 아이콘 16, 값 15sp -0.15, 끝 0.3, 줄 높이 48 | 칸 모서리만 라운드 변수(12 vs 10) | 같음 (라운드 제외) |
| Value Switch Row Level (단계 `<` `>`) | 막대 없이 떨어진 **Box Button 32, 모서리 8, `background/raised` 칠**, 아이콘 20 chevron, 사이 8, 값 `Body/Medium Strong` 64 폭 | Count와 같은 막대 모양(흰 칸, 아이콘 16) | 모양, 아이콘 크기, 값 글자 | **다름 (ISS)** |
| Slider (예제용, 볼륨) | 레일 8 `control/track-off`, 채운 레일 `primary/default`, 손잡이 24 흰색 + `primary/default` 2 테두리, 끝 글 `Caption/Medium` | `VolumeSlider`: 트랙 6, 손잡이 24, 퍼센트 `Caption/Strong` `text/body` | 트랙 두께 6 vs 8. 피그마 부품이 '예제용'이라 S6 실제 장과 한 번 더 맞춰 볼 것 | 다름 (낮음, 이슈 안 올림) |

## 5. 시트, 다이얼로그, 알림

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Sheet Header (바텀시트 머리) | 위 12 손잡이 36×4, 손잡이와 제목 사이 16, 제목 **`Title/Large` 20/28**, 설명 `Body/Small` `text/secondary`, 사이 4. 실제 장 S4(`461:8297`)도 제목 `Title/Large`, y 32 | `MorningSheetSurface` 손잡이 위아래 12(제목까지 12), 편집, 설정, 실험실 시트 제목은 `MorningSheetHeader` = **`Title/Medium` 16/24** | 제목 크기 20 → 16, 손잡이 아래 16 → 12. 시트 모서리도 라운드 변수(24 vs 20) | **다름 (ISS)** |
| Sheet Page Header (시트 안 하위 단계) | 뒤로 chevron 20 + `Title/Large` + 닫기 | 앱 하위 페이지는 시트 안 따로 그림(공통 부품 없음) | 공통 부품 없음, 값은 화면별 | 다름 (낮음, 화면 QA 몫) |
| Dialog | 폭 312, 안쪽 24, 모서리 `radius/card`, 칠 `surface/card`, **그림자 없음**, 제목 `Title/Medium`, 본문 `Body/Medium` `text/secondary` 가운데, 사이 8, 버튼까지 24, 버튼 사이 8 | 최대 폭 328(화면 여백 16), `shadow/float` 있음, 나머지 같음 | 폭 16 넓음, 그림자 | **다름 (ISS)** |
| Dialog Sheet | 부품은 `[보관] 옛 Dialog Sheet`(`709:17634`)로 보관됨. 지금 시트형 안내는 화면 장마다 그림 | `MorningDialogSheet`(그림 120, 제목 `Title/Large`, 설명 `Body/Large`) | 비교할 현재 부품 없음 | 피그마에 없음 |
| Snackbar | 328×52, 안쪽 16, 모서리 12, 칠 `text/primary`, 글 **`Body/Medium` 14** `text/inverse`, 되돌리기 `Body/Medium Strong` **`sky/2` #5FB2E3**, 사이 12 | 최소 높이 48, 안쪽 위아래 8 좌우 16, 글 `Body/Small` 13, 되돌리기 `Body/Small Strong` `primary/icon-subtle` #669EF2 | 글 크기, 되돌리기 색, 높이 | **다름 (ISS)** |
| 푸시 알림 | 화면 장(W2 알림 등)만 있음, 부품 없음 | 안드로이드 시스템 알림(`NotificationCompat`) | 부품 대조 대상 아님. 모양은 기기가 정함 | 같음 (대상 아님) |

## 6. 내비게이션

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Top Bar | 높이 56, 제목 `Title/Medium` 가운데, 뒤로 48 버튼 아이콘 24 | 높이 64 + 위 8(11-18 사용자 요청으로 늘림) | 피그마 부품이 앱 결정을 안 따라감 | 다름 (피그마 쪽 고칠 것, ISS 묶음) |
| Bottom Nav | 알약 176×64(2탭 120), 안쪽 8, 사이 8, `surface/card` + `shadow/float`, 고른 탭 `primary/subtle` + 아이콘 `primary/default`, 나머지 `text/tertiary` | 같음 | 없음 | 같음 |
| Tab Item (밑줄 탭) | 위 14, 글과 밑줄 사이 12, 밑줄 32×2 | 알람음 화면에서 같은 값으로 씀 | 피그마는 이 탭을 Tab Chip으로 바꿈(위 3절) | 다름 (Tab Chip 이슈로 묶음) |
| Action Bar Item (선택 모드 아래 바) | 56×48, 아이콘 20, `Caption/Medium` `text/primary`, 사이 2 | 같음 | 없음 | 같음 |

## 7. 카드와 기타

| 부품 | 피그마 | 앱 | 차이 | 판정 |
|---|---|---|---|---|
| Alarm Card | 328×104, 안쪽 24, `surface/card` + `shadow/card`, 시각 `Headline/Number`, 요일 칸 사이 5, 토글 Default Icon=Yes. 선택 모드는 표시와 글 사이 **12**. '이번만 쉬기' 버튼 높이 36 **모서리 10** | 같은 값. 선택 모드 사이 **16**, '이번만 쉬기' 모서리 **12**(숫자로 박음) | 선택 모드 사이 4, 쉬기 버튼 모서리 2. 피그마 부품은 요일 7개를 다 보이고 앱은 정한 요일만(결정 75, 앱이 맞음) | **다름 (ISS)** |
| Day Label (카드 요일 글자) | On `Caption/Strong` `primary/text` | 같음 | 없음 | 같음 |
| Hold Bar (W2 10초 누르기) | 208×60 알약, Idle `primary/default`, Holding `primary/subtle` 위 진행 칠, `Title/Medium` | 같음 | 없음 | 같음 |
| Mission Slot (편집 기상 미션 칸) | 64, 모서리 `radius/tile` 12, X 배지 20 **`text/body` 칠, 테두리 없음**, X 12. Empty `background/raised` + plus 24 `text/tertiary` | 그림 모서리 22%(약 14), X 배지 검정 85% + 흰 1.5 테두리 | 배지 칠과 테두리, 그림 모서리 | **다름 (ISS)** |
| Mission List Row | 높이 72, 그림 48 모서리 10, 사이 16, 이름 `Body/Medium Strong`, 설명 `Body/Small` `text/secondary`, chevron 20 `text/tertiary` | 같음(그림 모서리 22% ≈ 10.6) | 없음 | 같음 |
| Crazy Mode Banner(구독 띠) | 328×80, 모서리 `radius/tile` | `SubscriptionBanner`가 이 부품 값으로 그림. 모서리만 라운드 변수 | 라운드 | 같음 (라운드 제외) |
| Accordion Card (T2, T6) | 안쪽 20/24, `radius/card`, `Title/Medium`, chevron 16 `text/tertiary` | 공통 부품 이름으로 찾지 못함(자주 묻는 질문은 `InfoPages.kt`에 화면별로 그림) | 부품으로 대조 못 함 | 앱에 없음 (화면 QA 몫, 이슈 안 올림) |
| 권한 띠(홈 H2, H0 띠) | 디자인 시스템 페이지에 부품 없음(화면 장 안에만) | `StatusBanner`, `PermissionBanner`: `radius/card`, 안쪽 20/16, 아이콘, `Body/Medium Strong` + `Caption/Medium` | 부품 기준 없음 | 같음 (라운드 제외, 화면 QA 12-01 통과) |

## 8. 피그마 쪽에서 맞출 것 (앱이 결정대로인 곳)

| 부품 | 피그마 지금 | 결정 |
|---|---|---|
| Top Bar | 높이 56 | 11-18 사용자 요청 64 + 위 8 |
| Alarm Card 부품 | 요일 7개 모두 표시 | 결정 75, 정한 요일만 |
| Sheet Header 부품 | 오른쪽 위 닫기 X 32 | 11-27 '시트 헤더는 제목만'(실제 장은 X를 숨김) |

## 9. 폰 확인

코드와 피그마 값 대조로 판정했어요. 값이 코드에 숫자로 있어서 대부분 캡처 없이 확정이에요. 캡처가 있으면 좋은 부품만 모았어요(Leader 방 허락 뒤에만 S24+ 사용).

| 부품 | 볼 화면 | 이유 |
|---|---|---|
| Setting Row 높이 | S0 알람 편집 카드 | 카드 줄 사이 16이 높이 차이를 얼마나 메우는지 |
| Sheet Header | S3 다시 울림 시트 | 제목 16 vs 20 크기 느낌 |
| Snackbar | 홈 알람 지우기 뒤 | 글 크기와 되돌리기 색 |

## 이슈

아래 '올린 이슈' 표는 `pm.py add-issue` 결과예요. 칩(TSK-436)과 라디오(TSK-435)는 그 일에 댓글로 남겼어요.

### 올린 이슈 (task=TSK-439)

| 이슈 | 심각도 | 내용 |
|---|---|---|
| ISS-084 | medium | 라운드 변수 4개 옛 값(앱 24/16/16/12, 피그마 20/12/12/10). 비교 시험 기준 파일도 옛 값 |
| ISS-085 | low | `Body/Large` 15/22 → 16/24 |
| ISS-086 | low | 바텀시트 제목 `Title/Medium` → `Title/Large`, 손잡이 아래 12 → 16 |
| ISS-087 | low | 기본 버튼 비활성이 흐린 파랑 → 회색 칸 |
| ISS-088 | low | 보조 버튼 글 색, 눌림 칠 |
| ISS-089 | low | 위험, 연한 버튼 눌림 모습 없음 |
| ISS-090 | low | 미션 체크가 원 → 모서리 10 사각 |
| ISS-091 | low | 알람음 탭이 밑줄 탭 → Tab Chip |
| ISS-092 | low | 스낵바 글 크기, 되돌리기 색, 높이 |
| ISS-093 | low | 다이얼로그 폭 328 → 312, 그림자 |
| ISS-094 | low | 설정 줄 높이, 글과 토글 사이 |
| ISS-095 | low | 단계 바꾸기 줄 Box Button 모양 |
| ISS-096 | low | 미션 칸 X 배지, 그림 모서리 |
| ISS-097 | low | 글자 버튼 글자 스타일, 색 |
| ISS-098 | low | 알람 카드 선택 모드 사이, 쉬기 버튼 모서리 |
| ISS-099 | low | 작은 차이 3곳(토글 비활성, 아이콘 버튼 Active, Ghost Pill 글) |
| ISS-100 | low | 피그마 부품 3개가 앱 결정 안 따름(디자인 몫) |

댓글: TSK-436(Choice Chip 안 고른 칸 투명도, 칩 모서리), TSK-435(라디오 모양이 피그마와 다름).

## 바로 고칠 것 상위 5개

1. ISS-084 라운드 토큰 4개(값 4줄과 시험 기준 파일만 바꾸면 화면 전체가 맞음)
2. ISS-086 바텀시트 제목 크기와 손잡이 아래 간격(시트 전부에 보임)
3. TSK-436 댓글: Choice Chip 안 고른 칸 투명도 1로(사용자가 지적한 칩)
4. ISS-087 기본 버튼 비활성 모양(온보딩, 저장 버튼에 자주 보임)
5. ISS-091 알람음 탭 Tab Chip(11-29 사용자 지시가 앱에 안 들어감)
