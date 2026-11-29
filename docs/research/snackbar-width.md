# 스낵바 너비: 꽉 채움과 좁힘 (TSK-371, [리서치 10], 11-29)

## 결론
- **스낵바는 다이얼로그와 달리 좁히지 않고, 화면 좌우 여백만 두고 꽉 채우는 게 보통이에요.** 사례 18개 중 16개가 꽉 채움이었고, 좁힌 2개는 버튼 없는 아주 짧은 알림이었어요.
- **추천: 지금 그대로 328(좌우 16) 유지.** 다만 규칙으로 '최소 280, 최대 600, 가로 가운데'를 적어 두고, 토스트(버튼 없음)도 같은 부품, 같은 폭으로 써요.

## 1. 우리 지금 값
| 대상 | 폭 | 근거 |
|---|---|---|
| 다이얼로그(가운데 팝업) | 화면 폭 − 좌우 24씩 = 312 (최소 280, 최대 560) | 결정 249 (11-28) |
| 바텀시트 | 화면 폭 전체 360 | 결정 249 |
| 스낵바 부품 `Snackbar` `137:693` | 328×52 (좌우 16), 글 왼쪽, 액션 '되돌리기' 오른쪽 | design-system.md |
| 토스트 H6 `138:358` | 같은 `Snackbar` 부품 328, 하단 메뉴 위 | 화면 페이지 |
| 카드, 목록, 홈 알람 카드 | 좌우 16 (328) | 카드형 규칙 |

즉 스낵바는 카드와 같은 가장자리(16)에 맞춰져 있고, 다이얼로그만 24로 더 들어가 있어요.

## 2. 가이드
| 출처 | 너비 규칙 |
|---|---|
| Material 3 (폰, compact) | 화면 좌우 여백만 두고 꽉 채움, 큰 화면은 최대 폭(자료마다 600dp 안팎)에서 멈추고 가운데. 공식 스펙 페이지는 검색에 안 잡혀 보조 자료로 확인 ([Lumo UI Compose](https://www.mintlify.com/nomanr/lumo-ui/components/snackbar), [Firefox Acorn](https://acorn.firefox.com/latest/mobile/components/snackbar/android-pNOUdFi9), [m3 스낵바](https://material.io/components/snackbars)) |
| Material 1 (옛) | 폰은 화면 폭 전체, 태블릿은 최소 288 최대 568 ([M1 스펙](https://m1.material.io/components/snackbars-toasts.html)) |
| 안드로이드 기본 Toast | 글 길이에 맞춘 작은 알약(버튼 없음). 머티리얼은 이걸 스낵바로 대신하라고 함 |
| Apple HIG | 토스트, 스낵바 부품이 없음. 정보만 주는 알림은 화면을 막지 않는 방식을 권함 ([HIG 알림창](https://developer.apple.com/design/human-interface-guidelines/alerts)). iOS 앱들은 각자 띠나 알약을 만들어 씀 |
| 회사 디자인 시스템 | SAP Fiori 안드로이드는 아래 띠, iOS 토스트는 버튼 거의 없이 2~5초 ([SAP Fiori](https://www.sap.com/design-system/fiori-design-ios/v26-1/components/feedback/toast-message/usage)) |

## 3. 실제 앱 (Mobbin, iOS, 11-29)
여백은 스크린샷 눈대중(390pt 화면 기준)이에요.

| 앱 | 자리 | 폭 | 버튼 | 링크 |
|---|---|---|---|---|
| Google Photos | 아래 | 꽉 채움, 좌우 약 10 | 되돌리기 | [Mobbin](https://mobbin.com/screens/271108af-b336-489e-bac3-7b4639152cb4) |
| Spotify | 하단 메뉴 위 | 꽉 채움, 약 10 | 되돌리기 | [Mobbin](https://mobbin.com/screens/a2495459-509e-47ce-a925-e93e063d856c) |
| Linear | 하단 메뉴 위 | 꽉 채움, 약 16 | 되돌리기 | [Mobbin](https://mobbin.com/screens/3d9ccfd8-2425-49e9-a00b-27189140d3a3) |
| eBay | 하단 메뉴 위 | 꽉 채움, 약 16 | 되돌리기 | [Mobbin](https://mobbin.com/screens/a06ebfd3-a3db-4ebf-a1e4-0e07d8cac91c) |
| OpenPhone | 하단 메뉴 위 | 꽉 채움, 약 10 | 되돌리기 | [Mobbin](https://mobbin.com/screens/969deed2-c091-402c-b4e1-d8ad3e5296f8) |
| CVS Health | 아래 | 꽉 채움, 약 10 | 되돌리기 + 닫기 | [Mobbin](https://mobbin.com/screens/f8dca081-488d-4e7c-b79f-9f9281222c3a) |
| Meta AI | 입력창 위 | 꽉 채움, 약 10, 두 줄 | 되돌리기 | [Mobbin](https://mobbin.com/screens/30cf4541-187a-4638-86c0-22e435a51e4d) |
| Notion Mail | 아래 도구 위 | 꽉 채움, 약 16 | 되돌리기 | [Mobbin](https://mobbin.com/screens/10cf09ea-b1cf-42b4-b096-db6e9f37c011) |
| Kitchen Stories | 위 | 꽉 채움, 약 16, 두 줄 | 되돌리기 | [Mobbin](https://mobbin.com/screens/2c766245-5fbd-47db-aaf7-df4a8d37afed) |
| Klarna | 위 | 꽉 채움, 약 16 | 되돌리기 + 닫기 | [Mobbin](https://mobbin.com/screens/ac043613-ee27-4614-9bdc-cc0380e5b411) |
| CHOPT | 아래 | 꽉 채움, 약 10 | 되돌리기 | [Mobbin](https://mobbin.com/screens/fa70101b-9b13-4e56-8f78-f8566b246f46) |
| Medium | 위 | 꽉 채움, 약 10 | 되돌리기 | [Mobbin](https://mobbin.com/screens/ed637f28-2d0d-40a6-bb79-b7fe7d8505e8) |
| Neo Financial | 위 | 꽉 채움, 약 16 | 없음 | [Mobbin](https://mobbin.com/screens/5b5a3483-0e5b-430b-a679-a22ec2c4353a) |
| Tripadvisor | 아래 | 꽉 채움, 약 16 | 없음 | [Mobbin](https://mobbin.com/screens/1f4eb824-1fba-42d1-bdde-23a41d4d7913) |
| Starbucks | 하단 메뉴 바로 위 | 여백 0, 가장자리까지 | 되돌리기 | [Mobbin](https://mobbin.com/screens/61b33ba0-e230-45fe-aa76-00f98047abe4) |
| LinkedIn | 위 | 여백 0, 가장자리까지 | 되돌리기 | [Mobbin](https://mobbin.com/screens/25b887e8-1c04-4f3e-b83d-ab614dc4f83a) |
| Shop | 하단 메뉴 위 | **글에 맞춘 알약** | 없음 | [Mobbin](https://mobbin.com/screens/26edeaa3-1454-4c37-948a-bd6c8eb364ba) |
| TIDE | 위 | **글에 맞춘 알약** | 없음 | [Mobbin](https://mobbin.com/screens/c9484df0-281d-41de-9899-e71408b15bb0) |

| 모양 | 수 | 특징 |
|---|---|---|
| 좌우 여백 두고 꽉 채움 | 14 | 여백 10~16, 버튼 있든 없든 |
| 가장자리까지(여백 0) | 2 | 하단 메뉴나 상단에 붙은 띠 |
| 글에 맞춘 알약 | 2 | 모두 버튼 없는 아주 짧은 알림 |

## 4. 다이얼로그와 왜 다른가
| | 다이얼로그 | 스낵바 |
|---|---|---|
| 역할 | 화면을 막고 답을 받음 | 화면을 막지 않고 잠깐 알림 |
| 자리 | 화면 한가운데 떠 있음 | 아래(또는 위) 가장자리, 하단 메뉴 위 |
| 폭 기준 | 떠 있는 물체라 좌우를 넓게 띄워야 '떠 보임'(24) | 아래 콘텐츠와 같은 줄에 붙어 보여야 정돈돼 보임(카드 가장자리 16과 맞춤) |
| 글 | 제목, 본문, 버튼 2개 | 한 줄 글 + 버튼 하나 |

## 5. 추천
**스낵바와 토스트 모두 지금 그대로 화면 폭 − 좌우 16 = 328, 높이 52(두 줄이면 내용에 맞춤).**
| 항목 | 값 |
|---|---|
| 폭 | 화면 폭 − 좌우 16씩 (360 → 328) |
| 최소, 최대 | 최소 280, 최대 600, 넘으면 가운데 |
| 높이 | 한 줄 52, 두 줄은 내용에 맞춤(최대 두 줄) |
| 토스트(버튼 없음) | 같은 부품, 같은 폭. 따로 알약으로 만들지 않음 |
| 자리 | 하단 메뉴 위 12 (H6 지금 값 그대로) |

**이유**
1. 사례 18개 중 16개가 꽉 채움이고, 머티리얼 3도 폰에서는 꽉 채움이에요.
2. 카드, 홈 알람 카드, 목록 줄이 모두 좌우 16이라 스낵바도 16이면 가장자리가 한 줄로 맞아요. 다이얼로그(24)에 맞추면 아래 카드보다 안쪽으로 들어가 어긋나 보여요.
3. 우리 문구는 '알람 3개를 지웠어요', '다음 알람은 내일 7:00에 울려요'처럼 한국어로 길어지기 쉬워서, 글에 맞춘 알약은 메시지마다 폭이 들쭉날쭉해져요.
4. 글에 맞춘 알약은 '저장됨', '복사됨' 같은 두세 글자 알림에만 어울려요. 우리에게는 그런 알림이 거의 없어요.
5. 최대 600은 Z폴드 같은 넓은 화면에서 띠가 너무 길어지지 않게 하는 안전장치예요(다이얼로그 최대 560과 비슷한 수준).

피그마는 고치지 않았어요. 규칙 한 줄(최소 280, 최대 600)을 design-system.md에 적는 일은 디자인 방 몫이에요.
