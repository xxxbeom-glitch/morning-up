# [개발 35] → [개발 36] 넘김 메모 (12-01 갱신)

[개발 35]는 대화가 다섯 번 압축돼서, ISS-073부터 새 방으로 넘겨요. TSK-429(ISS-070~080 고치기)는 [개발 35]가 claim해 둔 상태예요.

## 바로 할 일 (Leader 지시 순서)
1. **ISS-073** Crazy Mode 카드와 '미션 포기 사용하기' 줄 (아래 'ISS-073 메모' 먼저 읽기)
2. 5번 묶음: ISS-077 설정 메인(피그마 `1455:34400`, 구독 배너와 구독 화면 길), ISS-078 선택 모드 작업 바, ISS-080 P6 그림 자리
3. 마지막: ISS-079 온보딩 O1~O4 (가장 큼)
- 이슈 자세한 내용: `docs/exports/qa-1201/README.md`, `python tools/pm/pm.py show ISS-0xx`

## 규칙
- 고치기 전에 관련 결정 문서(`docs/decisions-*.md`, 특히 226, 227 뒤 결정)와 `docs/dev-handoff-11-30.md`를 봐요. 나중 결정이 이겨요(결정 260 S3 줄 유지, 결정 204 엔진 보류). 이미 보류로 정한 것은 고치지 말고 이유를 Leader에게 알려요.
- 디자인 방향은 바꾸지 않고 피그마 확정안대로(파일 키 `MazZLYfaQndMh9AxlRcz2v`, 읽기만). 라이트 모드만.
- 한 단위마다 시험, 빌드 통과 → 그 단위 파일만 커밋, `dev/overnight-11-17`에 푸시 → `pm.py comment ISS-0xx "글" --as "[개발 36]"`(글은 위치 인자, `--note` 없음) → Leader에게 짧게 알림.
- 폰에는 명령하지 않아요. 설치는 [QA 5]가 해요. 강제 푸시, main 병합, PR은 하지 않아요.
- 판단이 필요하면 추천안으로 먼저 하고 Leader에게 알려요.
- 다른 방 파일(`docs/exports/board-artifact.html`, `docs/pm/*.jsonl`, `docs/pm/board.html`, `docs/exports/adb-watch.log`)은 같이 커밋하지 않아요. 관리판은 `pm.py`로만.
- 원형 Hold Button은 W 화면에 쓰지 않아요.

## 빌드, 시험
```
./gradlew :core:model:test :core:data:testDebugUnitTest :core:designsystem:testDebugUnitTest :core:alarm:testDebugUnitTest :core:ui:testDebugUnitTest :feature:ring:testDebugUnitTest :feature:mission:testDebugUnitTest :feature:edit:testDebugUnitTest :app:assembleDebug --console=plain -q
```
- 오래 걸리니 백그라운드로 돌려요. 돌리는 중에 소스를 고치면 엉뚱하게 실패해요.
- 한글이 든 파이썬 스크립트는 파일로 써서 `python 경로`로 실행해요.
- 실패한 시험은 `feature/edit/build/test-results/testDebugUnitTest/*.xml`에서 `<failure`를 찾아요.
- 카운터 값(RollingText)은 `clearAndSetSemantics { contentDescription }`라 `onNodeWithText("3분")`으로 못 찾아요. `onNodeWithContentDescription`(여럿이면 `useUnmergedTree = true`)을 써요.
- 카운터 +, - 버튼 태그는 `태그 + VALUE_INC_SUFFIX / VALUE_DEC_SUFFIX`, 누를 때는 `performSemanticsAction(SemanticsActions.OnClick)`.

## ISS-073 메모 (아직 손대지 않음)
- 피그마 S0 카드 순서(`1412:11466` 안 cards):
  - 기상 미션 카드: 미션 칸, 미루기(> '5분, 3번'), 다시 잠들기 방지(> '3분 후'), **미션 포기 사용하기(토글)** `1542:12813`
  - **Crazy Mode 카드** `1542:12814`: 테두리 plus-violet 1.5, 헤더 그라데이션 칠(64), 제목 옆 PLUS+ 라벨(결정 212, 항목에는 라벨 없음). 줄은 캐치미 토글(설명 '알람 해제 버튼이 여기저기 튕겨 다녀요') `1542:12819`, 좀비모드 >(설명 '알람을 해제하자마자 다시 시작해요') `1542:12820`.
  - 좀비모드 시트 S9-2 `1385:11549`: 횟수 카운터 1~99번, 처음 3번(결정 215, 217).
  - 캐치미 값은 '레벨 n', 1~10, 처음 레벨 5(결정 213, 215).
  - 미션 없는 알람에서는 '미션 포기 사용하기'를 숨겨요.
- 지금 코드의 값은 모두 **전체 설정(실험실)** 이에요: `core/model/.../LabSettings.kt`
  - 캐치미 = `trickEnabled`, `trickSpeed`(ms, 결정 181. 레벨 1~10과 `TrickSpeed.fromOldLevel` 로 옮길 수 있음)
  - 미션 포기 사용하기 = `!escapeHidden`(화면은 거꾸로, 결정 188)
  - 좀비모드 = `recheckEnabled`(전체) + 횟수는 알람별 `alarm.wakeCheck.recheckCount`. 지금은 S4 시트에 `labRecheck && check.enabled`일 때 '횟수' 줄(RecheckRow)이 보여요.
  - 편집 화면은 `EditViewModel`의 `labSettings` 흐름에서 `labRecheck`만 받아요.
- 정해야 할 것(추천안으로 먼저 하고 Leader에게 알림): 알람 편집의 세 줄을 실험실 전체 값에 바로 잇는지(추천: 모델을 바꾸지 않고 전체 값에 이음, 좀비모드 횟수는 알람별 그대로 S9-2 시트로 옮김), 무료 사용자가 PLUS+ 줄을 눌렀을 때(구독 안내 시트 모양은 결정 212로 아직 미확정).

## [개발 35]가 끝낸 일 (모두 푸시)
| 일 | 커밋 | 상태 |
|---|---|---|
| TSK-389, 414, 415, 416 | a5b6c65, e50c8cb, 1ce38af, 769a827 | 승인 |
| TSK-417 Flow Words 5단계, 가로 흐름 | eb43e8f | 승인 |
| TSK-421 앱 아이콘 66dp | bf1f8da | 승인 |
| TSK-418 미션 포기 따라 쓰기 화면, 길이 단계 | a25ad62, 4e53cc8 | 승인 |
| D79 키 간격 8 | 2ffdc74 | 끝 |
| TSK-423 M1 미리보기 좌우 흐름(D80), 이름 Flow Words(D78) | d973fc0 | 승인 |
| D81 M1 카드 설명 | 03ac64c | 끝 |
| ISS-070 앱이 맨 앞이면 다른 앱 위에 표시 없이도 울림 화면 | da8ac53 | comment(open) |
| Flow Words 입력칸 안내 글 | 2153907 | 끝 |
| ISS-072 D0 '미션 시작' 208×60 알약 | 0ba9a76 | comment(open) |
| ISS-071 알림 두 개 | 없음 | 결정함 D87 보류 |
| ISS-074 다시 잠들기 방지, 미루기 '값 + >'와 간격 카운터, 카운터 부품 결정 227 모양 | 76d3dab | comment |
| ISS-075 미션 시트 드럼롤 → 카운터 줄 | 446e758 | comment |
| ISS-076 진동을 알람 사운드 카드 토글 줄로 | 83a5e38 | comment |

- ISS-070, 072, 074~076은 comment만 남겼고 상태는 open이에요. 이슈 상태는 QA, Leader가 바꿔요.
- 후속으로 남긴 것(공통 일): 시트 헤더 제목 20 + X 버튼(앱 MorningSheetHeader는 titleMedium, X 없음), 결정 222 시트 간격(EditSheetFrame은 아직 머리 아래 16, 사이 4, 버튼 위 24), S3 다시 울림 카운터(결정 232).
- 결정 246 글이 서로 달라요: `docs/decisions-11-28.md`는 '볼륨 천천히 올리기'를 시트 밖 토글로, `docs/design-system.md`와 피그마 S6 `1412:11466`은 시트 안 그대로. ISS-076은 피그마대로 시트 안에 뒀어요.
- 비교 QA 기록: `docs/exports/dev35-qa/README.md`
- 보류: S3 줄 지우기(결정 260으로 유지), 출시 전 미션 포기 예문을 단계별로 되돌리기(결정 172), 2, 3단계 예문은 TSK-412 뒤.
- 미션 코드 이름 `DropWords`는 그대로 두고 화면 이름만 Flow Words예요.
