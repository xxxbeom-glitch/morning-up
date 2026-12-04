# [QA 12] 넘김 메모 (TSK-451, [QA 11]에서, 12-04 12:35)

## 할 일
크몽 시험 전에 개발본이 피그마 확정 장과 기획대로인지 화면마다 1:1로 대조해요. 코드는 고치지 않아요. 다른 곳은 `add-issue`로 올려요.
- owner [QA 11] → 이어받는 방이 `comment`로 이어 적어요. 다 끝나면 `submit TSK-451`, reviewer는 Leader예요.

## 대조 방법 (Leader 지시, 그대로 지켜요)
1. 모든 화면 ID와 상태를 `screens-all.md` 표로 두고 '맞음 / 다름 / 확인 못 함'을 채워요. '아직 안 봄'이 0이 될 때까지 해요.
2. 요소 단위로 봐요(글, 줄바꿈, 색, 간격, 버튼, 그림). '대체로 같음'은 쓰지 않아요.
3. 폰 캡처와 피그마를 폭 360으로 나란히 놓아요: `python tools/cmp.py 출력.png raw/f_노드.png raw/폰.png 라벨F 라벨P`(라벨은 영어). 작게 볼 때는 `python tools/sm.py 입력 출력 216`.
4. 피그마는 get_screenshot(파일 `MazZLYfaQndMh9AxlRcz2v`, maxDimension 1080)을 쓰고, 바로 curl로 `raw/f_노드.png`에 받아요. 확정 157장 목록은 `tools/frames.txt`에 있어요.
5. 판정 순서: 피그마 확정 장 → plan-11-wording, decisions(앱이 문구표대로면 피그마가 옛 것, 디자인 몫) → 12-04 사용자 메모(피그마보다 새 지시면 앱이 맞음).
6. 11-27 피드백 두 문서와 일정판 메모 반영 여부는 `feedback-check.md`에 적어요. 안 된 것은 이슈로 올려요.
7. 구간이 끝날 때마다 Leader에게 결과 표 경로를 보내요. 꽉 차면 이 메모처럼 다음 방에 넘겨요.

## 폰 (Z플립5만)
- `D="adb-R3CW70PJDHZ-VLWR4K._adb-tls-connect._tcp"`. **S24+(R3CX108LP4R)는 절대 건드리지 않아요.** Git Bash에서는 `export MSYS_NO_PATHCONV=1`을 먼저 해요.
- 캡처: `adb -s $D exec-out screencap -d 4630946592180194435 -p > 파일`. 1dp = 3px예요.
- 실행은 `am start -n com.lumian.irnaclock.debug/com.lumian.morningup.MainActivity`로 해요. monkey는 쓰지 않아요. 설치는 `--user 0`로 해요. 소리 0, 라이트 모드예요.
- 지금 설치본: 12:01 디버그판(12:15 설치). TSK-457(권한 안내 실제 캡처) 브랜치는 아직 안 들어갔어요.
- 디버그 통로: `C="-n com.lumian.irnaclock.debug/com.lumian.morningup.debug.DebugCommandReceiver"`
  - `-a com.lumian.morningup.debug.ALARM_CASE --es case D --ez silent true`: 다음 분에 울려요. A는 미션 없음, C는 Flow Words, D는 Quick Math예요.
  - `WAKE_CHECK --ez recheck true --ei recheck_count 1`: **지금 켜 둔 상태예요(recheckEnabled=true).** 처음 값은 모르니 끝날 때 Leader에게 알려요.
  - `LAB --ei minute_seconds N`: 지금 60(원래 값)으로 되돌려 놨어요. W3을 볼 때는 30으로 바꾸고, 끝나면 60으로 되돌려요.
- 좌표(1080 폭): 미션 시작과 알람 해제 (540,1505), W1 확인 (540,1539), W2와 W3 누르기 (540,1475), W4 버튼 (540,1445), 홈 띠 '해제' (936,246), 설정 탭 (624,2349), 알람 탭 (456,2349). 화면 아래 끝(y 2500 넘음)을 누르면 최근 앱 화면이 열려요.
- 흐름 로그: `adb logcat -d -s MorningFlow:I`
- 회전은 처음 0/0이고 12:32에도 0/0이에요. 끝날 때 다시 확인해요.
- 시험 알람(오전 11:23, 11:32, 11:35 등, 꺼짐)이 남아 있어요. 다 끝나면 지워요. Z플립5 알람은 지워도 돼요.
- '다음 알람 항상 표시'는 켰다가 다시 껐어요(꺼짐).
- 권한 변경(T2-2 시트, PL2-4 위치)은 사용자 지시가 있어야 해요. 그래서 '확인 못 함'으로 뒀어요.

## 남은 일
1. **아직 안 봄 39장**(`screens-all.md`)
   - 밤 장면: D0 밤 3장, W1~W4 밤 12장, H0 하늘 해질녘과 밤은 18~19시 뒤에 봐요. 폰 시계를 바꾸지 말고 그 시각에 띄워요.
   - 날씨(눈, 비) 장면은 날씨를 바꿀 수 없으면 '확인 못 함'으로 둬요.
   - H8-2 이번만 쉬기: 켜진 반복 알람을 하나 만들어 '이번만 쉬기'를 눌러요. 시험 뒤에는 지워요.
   - S0 미션 없음(`402:10951`): case A 알람이나 미션을 뺀 알람의 편집 화면을 봐요.
   - M1 Flow Words 단계 2~5 키패드와 플레이: 시험 case C는 단어 3개라 다음 단계가 안 나와요. 실제 알람을 미션 M1로 만들어 1분 뒤에 울려요.
   - 푸시 알림 두 캔버스(`1331:11361`, `1331:11566`): 알림창으로 대조해요.
2. **12:01 판으로 다시 볼 것**: 구간 1~3 판정은 10:37 판으로 했어요. [개발 44]가 11:59에 고친 ISS-142~159(홈 위 글, 스위치, W4 X, W2와 W4 위치 등)를 새 판에서 다시 보고 표를 고쳐요. 홈 위 '다음 알람까지 n시간 n분 남음'(ISS-143)은 고쳐진 것을 확인했어요.
3. `feedback-check.md`의 '볼 차례' 줄(약 25곳)과 12-04 메모 1~3을 채워요.
4. README.md에 구간 5, 1, 2, 3, 4와 전체 표를 모아요.
5. 정리: 시험 알람 지우기, WAKE_CHECK 되돌릴지 Leader에게 묻기, 회전 0/0 확인.
6. 내 파일만 커밋해서 dev/overnight-11-17에 푸시해요. raw 폴더와 Leader 파일(cmp_t1*, fig_t1*, now*.png)은 빼요. `docs/pm/issues.jsonl`, `events.jsonl`은 다른 방 변경과 섞이니 커밋하지 않아요. 메시지 끝에 `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`를 붙여요.
7. `submit TSK-451` 하고 Leader에게 요약을 보내요.

## 지금까지 결과
- 구간 표: `sec5_*.md`, `sec1_home.md`, `sec2_edit.md`, `sec3_ring.md`, `sec4_settings.md`
- 전체: 맞음 40 / 다름 46 / 아직 안 봄 39 / 확인 못 함 32 (12:32)
- 이 방에서 올린 이슈: ISS-159~171. ISS-169(좀비모드 해제 지연)는 TSK-328과 겹쳐 Leader 판단이 필요해요. ISS-162(미션 포기 시험 문장)는 출시판에도 들어가요.
