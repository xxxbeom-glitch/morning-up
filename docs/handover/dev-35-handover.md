# [개발 35] → [개발 36] 넘김 메모 (12-01)

[개발 35]는 대화가 세 번 압축돼서, TSK-429를 시작하기 전에 새 방으로 넘겨요.

## 바로 할 일: TSK-429 (ISS-070~080 고치기)
- 이슈 자세한 내용: `docs/exports/qa-1201/README.md`, `python tools/pm/pm.py list` 의 ISS-070~080
- 순서(Leader 지시)
  1. ISS-070 high: 앱이 맨 앞일 때 울려도 울림 화면이 안 떠요. W2 대답 시간이 지나 다시 울릴 때도 같아요. 가장 먼저.
  2. ISS-071: 알림이 두 개씩 떠요.
  3. ISS-072: D0 버튼을 알약 208×60으로.
  4. ISS-074 다시 잠들기 방지 줄(결정 226), ISS-075 미션 시트 카운터(결정 227), ISS-076 진동 줄, ISS-073 Crazy Mode 카드와 미션 포기 줄
  5. ISS-077 설정 메인(피그마 1455:34400, 구독 배너와 구독 화면 길), ISS-078 선택 모드 작업 바, ISS-080 P6 그림 자리
  6. ISS-079 온보딩 O1~O4 (가장 크니 마지막)
- 규칙
  - 고치기 전에 관련 결정 문서(`docs/decisions-*.md`)와 넘김 문서(`docs/dev-handoff-11-30.md`)를 봐요. 나중 결정이 이겨요(예: 결정 260 S3 줄 유지, 결정 204 엔진은 보류). 이미 보류로 정한 것은 고치지 말고 이유를 Leader에게 알려요.
  - 디자인 방향은 바꾸지 않고 피그마 확정안대로(파일 키 `MazZLYfaQndMh9AxlRcz2v`, 읽기만). 라이트 모드만.
  - 한 단위마다 시험, 빌드 통과 → 그 단위 파일만 커밋, `dev/overnight-11-17`에 푸시 → Leader에게 짧게 알림.
  - 폰에는 명령하지 않아요. 설치는 [QA 5]가 해요.
  - 판단이 필요하면 추천안으로 먼저 하고 Leader에게 알려요(결정함에 올림).
  - 다른 방 파일(`docs/exports/board-artifact.html`, `docs/pm/events.jsonl`, `docs/pm/tasks.jsonl` 등)은 같이 커밋하지 않아요. 관리판은 `pm.py`로만.

## 빌드, 시험
```
./gradlew :core:model:test :core:alarm:testDebugUnitTest :core:ui:testDebugUnitTest :feature:mission:testDebugUnitTest :feature:edit:testDebugUnitTest :app:assembleDebug --console=plain -q
```
오래 걸리니 백그라운드로 돌려요. 한글이 든 파이썬 스크립트는 bash heredoc 대신 파일로 써서 `python 경로`로 실행해요(따옴표 오류 남).

## [개발 35]가 끝낸 일 (모두 푸시)
| 일 | 커밋 | 상태 |
|---|---|---|
| TSK-389, 414, 415, 416 | a5b6c65, e50c8cb, 1ce38af, 769a827 | 승인 |
| TSK-417 Flow Words(옛 Drop Words) 5단계, 가로 흐름 | eb43e8f | 승인 |
| TSK-421 앱 아이콘 66dp | bf1f8da | 승인 |
| TSK-418 미션 포기 따라 쓰기 화면, 길이 단계 | a25ad62, 4e53cc8 | 승인 |
| D79 키 간격 8 | 2ffdc74 | 끝 |
| TSK-423 M1 미리보기 좌우 흐름(D80), 이름 Flow Words(D78) | d973fc0 | 검토 중 |
| D81 M1 카드 설명 '양옆에서 흘러오는 단어를 따라 써요' | 03ac64c | 끝 |

- 비교 QA 기록: `docs/exports/dev35-qa/README.md`
- 보류: S3 줄 지우기(결정 260으로 유지), 출시 전 미션 포기 예문을 단계별 예문으로 되돌리기(지금은 시험 예문 하나, 결정 172), 2, 3단계 예문은 TSK-412 뒤.
- 미션 코드 이름 `DropWords`는 그대로 두고 화면 이름만 Flow Words예요.
