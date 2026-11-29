# 설정 맨 위 구독 배너: 위치와 크기 조사 (TSK-370, [리서치 10], 11-29)

## 결론
- **위치는 맨 위 그대로 두고, 높이만 124 → 80으로 줄여 가로 한 줄 띠로 바꾸는 것을 추천해요.**
- 맨 위는 사례 21개 중 13개(프로필 바로 아래까지 치면 15개)가 쓰는 가장 흔한 자리이고, 광고 없는 앱이 구독 입구를 맨 위에 두는 것 자체는 부담 요인이 아니에요.
- 부담은 자리보다 **크기와 '버튼이 화면 주인공처럼 보이는 것'**에서 나와요. 지금 카드는 폭 가득한 흰 버튼 때문에 설정 화면의 첫 번째 할 일처럼 읽혀요.

## 1. 지금 시안 측정 (피그마 `T1 설정 / 세 층 / 구독 전 / Light` `1455:34400`)
| 항목 | 값 |
|---|---|
| 화면 | 360×960 (Top Bar 아래 y 124부터 카드 시작) |
| 배너 | `card/구독 (볼륨) / 배경 B 깊은 밤` 328×124, y 124~248, 둥글기 16 |
| 안 내용 | 제목 'Crazy Mode' 16 + PLUS+ 라벨, 부제 12 한 줄, 폭 가득 흰 '시작하기' 버튼 296×40 |
| 차지 비율 | 프레임 높이의 12.9%, 첫 화면(상태바와 하단 메뉴 뺀 약 770)의 약 16%, 면적은 설정 카드 4장 중 가장 진한 색 |
| 다른 카드와 비교 | 핵심 카드 128, 알람/화면 카드 308. 배너는 핵심 카드와 거의 같은 높이 |
| 구독 뒤 | 배너를 빼고 핵심 카드 셋째 줄 '구독 관리'(오른쪽 '구독 중' >) `1455:34499` |

스크린샷: `docs/research/sub-banner/t1-before.jpg`, `t1-after.jpg`

## 2. 사례 (Mobbin, iOS, 11-29 검색)
높이 비율은 스크린샷 눈대중(첫 화면 높이 대비)이에요.

| 앱 | 분야 | 위치 | 모양, 대략 높이 비율 | 구독 뒤 | 링크 |
|---|---|---|---|---|---|
| Joi | 습관, 일정 | 맨 위 | 가로 띠, 오른쪽 작은 버튼 'Upgrade', 약 11%. 잠긴 줄마다 Pro 표 | - | [Mobbin](https://mobbin.com/screens/2597b305-1785-46a4-96f9-e6b12d96148b) |
| Raycast | 생산성 | 맨 위(로고 아래) | 가로 띠 + 'Try Free' 작은 버튼, 약 9%. 아래 '구독 Free' 줄 따로 | 줄 값만 바뀜 | [Mobbin](https://mobbin.com/screens/ce01e84e-b5d5-4e57-ad14-0b4acd421369) |
| Quizlet | 공부 | 맨 위 | 얇은 띠 'Start free trial', 약 8% | - | [Mobbin](https://mobbin.com/screens/14643db8-503f-4322-9315-965b1aeb582e) |
| Orbit | 구독 관리 | 맨 위 | 얇은 카드 + 오른쪽 'Upgrade' 알약, 약 8% | - | [Mobbin](https://mobbin.com/screens/b31baa13-5d48-4dcf-bec3-610da8904441) |
| Structured | 일정 | 맨 위 | 가로 띠, 구독 뒤 '만료까지 355일' 상태 카드로 바뀜, 약 9% | 상태 카드 | [Mobbin](https://mobbin.com/screens/af05ea9d-4709-4e15-bc5c-e88dc91cdc2c) |
| Opal | 집중, 습관 | 맨 위 | 큰 카드(혜택 4줄 + 폭 가득 버튼), 약 28% | - | [Mobbin](https://mobbin.com/screens/ca8fff07-00d7-4340-9796-1eb8daa4112a) |
| Matter | 읽기 | 맨 위 | 큰 검은 카드 + 폭 가득 'Go Pro', 약 22% | - | [Mobbin](https://mobbin.com/screens/af11de20-2de3-4031-9770-cd12d8af5a91) |
| Perplexity | AI | 프로필 아래 | 그림 큰 카드 + 폭 가득 'Get Pro', 약 37% | - | [Mobbin](https://mobbin.com/screens/debd04eb-9fd8-4d8d-ab66-9083e1bea668) |
| Ladder | 운동 | 맨 위 | 그림 큰 배너, 약 20% | - | [Mobbin](https://mobbin.com/screens/d3ee84ac-d44a-4b95-bacf-a585c8861a70) |
| Mammoth | SNS | 맨 위 | 요금표 통째, 약 50% | - | [Mobbin](https://mobbin.com/screens/cb236da8-ca17-4391-899c-be2697ba95db) |
| GoPro Quik | 사진 | 맨 위 | 그림 배너, 약 20% | - | [Mobbin](https://mobbin.com/screens/6cc7d281-d06b-461a-8e4a-fd8af1a54d3c) |
| Wispr Flow | 받아쓰기 | 맨 위 | 접힌 줄 하나 'Upgrade to Pro' + 설명, 약 10% | - | [Mobbin](https://mobbin.com/screens/af36a034-bc88-48f0-90eb-8af699250f0d) |
| Fixtured | 일정 | 계정 카드 아래 | 그림 띠, 약 11% | - | [Mobbin](https://mobbin.com/screens/abbb65d3-88dc-45ad-8a1a-716ceb425b8f) |
| Cosmos | 영감 모음 | 목록 중간('Upgrade' 묶음) | 줄 하나 + 'Learn more', 약 6% | - | [Mobbin](https://mobbin.com/screens/01bd95d4-6fdc-4867-81c7-719b39c820a1) |
| Brilliant | 공부 | 목록 두 번째 줄 | 배너 없이 줄 하나 'Premium' | 같은 줄 | [Mobbin](https://mobbin.com/screens/81350243-ef4c-4d4c-aab3-fb272d5f5e83) |
| Tide Guide | 날씨 | 맨 위 줄 | 줄 하나 'Pro', 구독 뒤 값 'Active' | 줄 값 | [Mobbin](https://mobbin.com/screens/e0f3be7d-acf4-4f14-a657-f62d9ea086d3) |
| Finch | 습관, 마음 | 목록 아래 'SUBSCRIPTION' 묶음 | 줄, 누르면 체험 상태 시트 | 상태 시트 | [Mobbin](https://mobbin.com/screens/af63bdda-575a-4da0-a6dc-6a22610239b7) |
| stoic. | 일기 | 맨 아래 'YOUR PREMIUM' 묶음 | 줄 3개(플랜, 관리, 전체 플랜) | 줄 | [Mobbin](https://mobbin.com/screens/b304fe42-c84c-43bd-9280-fcd370abbadc) |
| Jomo | 스크린타임 | 프로필 아래 | 구독 뒤 '현재 플랜, 체험 끝나는 날' 카드 + Manage | 상태 카드 | [Mobbin](https://mobbin.com/screens/073872e3-ffbd-4c98-868a-20215cb8c75c) |
| Numo | 집중 | 맨 위 | 구독 뒤 '월 플랜, 다음 결제일' 카드 + Manage | 상태 카드 | [Mobbin](https://mobbin.com/screens/8a4aa9b0-32fb-41eb-80ed-cafbcc4e1b08) |
| Flo | 건강 | 목록 중간 | 구독 뒤에도 '혜택 보기' 큰 카드 | 혜택 카드 | [Mobbin](https://mobbin.com/screens/69fc25fb-196b-4ccd-a50c-ae4ed6382684) |

알라미(Alarmy), 슬립 사이클은 Mobbin에 설정 화면이 없어 넣지 못했어요.

### 숫자로 보면
| 모양 | 앱 수 | 대략 높이 |
|---|---|---|
| 맨 위 얇은 띠(한 줄 + 작은 버튼) | 6 (Joi, Raycast, Quizlet, Orbit, Structured, Fixtured) | 8~11% |
| 맨 위 큰 카드(폭 가득 버튼, 그림) | 7 (Opal, Matter, Perplexity, Ladder, Mammoth, GoPro, 우리) | 16~50% |
| 줄 하나(맨 위, 중간, 아래) | 6 (Wispr, Cosmos, Brilliant, Tide Guide, Finch, stoic.) | 6% 안팎 |
| 구독 뒤 상태 카드나 줄로 바뀜 | Structured, Jomo, Numo, Raycast, Tide Guide, 우리 | |

큰 카드를 쓰는 앱은 AI, 콘텐츠처럼 **유료 기능이 앱의 중심**인 곳이 많고, 알람, 습관, 일정 같은 **도구형 앱은 얇은 띠나 줄**이 많아요.

## 3. 공개 자료 (출처)
| 내용 | 출처 |
|---|---|
| 설정에서 여는 구독 화면은 처음엔 안 샀지만 나중에 돌아오는 사람을 위한 '안전망' 역할 | [RevenueCat 코드랩](https://revenuecat.github.io/codelabs/monetization-strategies.html) |
| 앱 안에 늘 있는 'Get Pro' 버튼만으로 매출 10~20% 늘었다는 Avast 사례 | [RevenueCat 구독 앱 구독 화면 가이드](https://www.revenuecat.com/blog/growth/guide-to-mobile-paywalls-subscription-apps) |
| 구독 화면은 여러 자리에 띄워 보고 하나씩 빼며 전환이 유지되는 자리를 찾으라 | [RevenueCat 구독 화면 시험](https://www.revenuecat.com/blog/growth/paywall-tests-grow-app-revenue/) |
| 계속 조르는 문구는 '절박해 보이고', 배너 무시(banner blindness)가 생기면 쓸모 있는 안내까지 안 봄. 한계에 닿았을 때 같은 맥락형이 낫다 | [RevenueCat, 수익화가 UX를 해치나](https://www.revenuecat.com/blog/growth/is-monetization-hurting-your-apps-user-experience/) |
| 첫 실행 온보딩에 두면 체험 전환 3% → 15% (온보딩 쪽 효과가 가장 큼) | [RevenueCat 구독 화면 위치](https://www.revenuecat.com/blog/growth/paywall-placement/) |
| 광고처럼 보이는 모양(진한 그림, 움직임, 광고 근처)은 진짜 내용도 안 보게 만듦 | [NN/g 배너 무시](https://www.nngroup.com/articles/banner-blindness-old-and-new-findings/) |
| 늘 떠 있는 앱 설치 배너는 눈에 띄어도 무시되고 내용을 가림. 계속 보여 주지 말라 | [Baymard](https://baymard.com/blog/deemphasize-install-app-ads) |
| 영국 스마트폰 이용자 2,000명 중 54%는 앱 안 팝업(구매, 업그레이드)에 반응 안 함, 10%는 몇 초 만에 앱을 떠남 (업체 조사) | [Amplitude](https://amplitude.com/en-us/blog/uk-tech-frustration-survey) |
| 알라미 리뷰: 구독한 뒤에도 프리미엄 권유가 계속 나와 짜증, '알람 파워 높이기' 배너가 무슨 뜻인지 모르겠음 | [App Store 알라미](https://apps.apple.com/app/1163786766) |

설정 화면 배너만 따로 잰 공개 전환 수치는 찾지 못했어요. 위 자료는 '늘 있는 입구는 매출에 보탬이 된다'와 '팝업처럼 끼어들거나 계속 조르면 피로'라는 두 방향을 보여 줘요. 우리 배너는 팝업이 아니라 늘 같은 자리에 있는 카드라 피로 쪽 위험은 작고, 남는 위험은 '광고처럼 보여 무시되는 것'이에요.

## 4. 위치별 비교
| 안 | 위치, 크기 | 장점 | 단점 | 쓰는 앱 |
|---|---|---|---|---|
| A 지금 | 맨 위 큰 카드 328×124, 폭 가득 흰 버튼 | 가장 잘 보임, 브랜드 색이 강함 | 첫 화면 16% 차지, 흰 버튼이 화면의 주된 할 일처럼 보여 설정을 고치러 온 사람에게 한 번 거쳐 가는 느낌, 광고처럼 보여 무시될 수 있음 | Opal, Matter, Perplexity |
| **B 추천** | 맨 위 얇은 띠 328×80, 오른쪽 작은 버튼 | 맨 위라 잘 보임, 설정 줄이 바로 위로 올라와 찾기 쉬움, 도구형 앱의 흔한 모양 | A보다 덜 화려함, 부제가 한 줄로 줄어 문구를 줄여야 함 | Joi, Raycast, Quizlet, Orbit, Structured |
| C 목록 중간 | 핵심 카드 아래 띠나 줄 | 설정 찾기 방해 가장 적음 | 첫 화면에서 덜 보임, 수익이 구독뿐인 우리에겐 손해 | Cosmos, Fixtured, Flo |
| D 줄 하나 | 'Crazy Mode' 줄 + PLUS+ 표 | 가장 조용함 | 거의 안 눌림, 무엇인지 설명 못 함 | Brilliant, Tide Guide, Wispr Flow |
| E 맨 아래 | 앱 정보 위 묶음 | 부담 없음 | 스크롤해야 보여 사실상 안 보임 | stoic., Finch |

## 5. 추천: B안 (맨 위 유지, 높이 124 → 80)
**이유**
1. 수익이 구독뿐이고 광고가 없어서, 설정 맨 위는 우리가 가진 몇 안 되는 '늘 있는 입구'예요. 내리면 잃는 것이 커요(Avast 사례처럼 늘 있는 입구만으로도 매출이 오름).
2. 알람 앱 설정은 자주 들어오는 화면이 아니라서, 맨 위에 있어도 매번 막히는 느낌은 적어요. 부담을 주는 건 자리보다 크기와 강한 버튼이에요.
3. 도구형 앱(습관, 일정, 생산성)은 얇은 띠가 대세예요(8~11%). 지금 16%는 AI, 콘텐츠 앱 쪽 크기예요.
4. 진짜 설득은 크레이지모드 설명 시트의 '14일간 무료 체험하기'가 맡으니, 설정 배너는 '여기 있어요'만 알리면 돼요.

**크기 제안 (숫자)**
| 항목 | 지금 | 제안 |
|---|---|---|
| 카드 | 328×124 | 328×80 (첫 화면 약 10%) |
| 배치 | 위아래(제목, 부제, 폭 가득 버튼) | 가로: 왼쪽 글 묶음, 오른쪽 버튼 |
| 안쪽 여백 | 16 | 위아래 16, 좌우 20 |
| 제목 | Crazy Mode 16 + PLUS+ 라벨 | 그대로 |
| 부제 | 12/16 한 줄(두 문장) | 12/16 한 줄, 짧게: 예) '2주 무료 체험, 첫 달 100원' |
| 버튼 | 흰 296×40 | 흰 알약 76×32 '시작하기'(글자 13 Bold, #120E2E) |
| 배경 | 깊은 밤 그라데이션 | 그대로(움직임은 넣지 않음) |
| 카드 아래 간격 | 12 | 그대로 |

**같이 하면 좋은 것**
- 구독 뒤: 지금처럼 배너를 빼고 '구독 관리' 줄로. 체험 중에는 줄 값에 '체험 중, n일 남음'을 보여 주면 Structured, Jomo처럼 상태를 알려 줘 안심이 돼요.
- 닫기(X)는 넣지 않아요. 팝업이 아니라 자리 고정 카드라 닫기 없이도 부담이 작고, 닫으면 입구가 사라져요.
- 출시 뒤 데이터로 확인: 설정 진입 대비 배너 누름 비율, 배너 누름 대비 체험 시작 비율. 낮으면 124 큰 카드와 A/B로 비교해요.

## 6. 남은 확인
- 사용자가 지금 크기(A)가 마음에 든다고 했으니, B안은 디자인 방에서 '결정 필요' 구역에 복제본으로 그려 나란히 보고 정하면 좋아요. 이 일에서는 피그마를 고치지 않았어요.
- 아티팩트: https://claude.ai/artifact/JXuLNZRSxa7RSMmDkwiVCj
