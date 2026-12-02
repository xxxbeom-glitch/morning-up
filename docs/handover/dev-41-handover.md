# [개발 41] → [개발 42] 넘김 (12-02)

## 원칙 (Leader 지시, 사용자 '피그마가 최종')
- 앱과 피그마가 다르면 앱을 피그마에 맞춰요. 예전 사용자 결정으로 넣은 값이어도 마찬가지예요.
- 공통 부품과 토큰에서 고쳐요. 토큰을 더하면 `core/designsystem/src/test/resources/figma-tokens.json`도 같이 고쳐요(FigmaTokenParityTest가 비교해요).
- 라이트만 만들어요. 어두운 값(ISS-118 #0B0E1E 등)은 피그마 '라이트' 장 값인지 먼저 봐요. 다크 장 값이면 고치지 말고 이슈에 댓글만 남겨요.
- 폰은 쓰지 않아요. 캡처는 [QA 8]이 찍어요.
- 한 묶음이 끝나면 `./gradlew testDebugUnitTest :app:assembleDebug -q --continue --no-daemon`을 돌리고, 통과하면 커밋해서 `dev/overnight-11-17`에 푸시해요. 커밋 끝줄은 `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`이에요.
- 이슈는 고치면 `pm.py resolve ISS-xxx --as "[개발 42]" --fix "..." commits+=해시`로 닫아요.

## 손대지 않는 것 (Leader가 사용자 확인 목록으로 모음)
- ISS-089 Soft 눌림: 피그마는 100% 겹침이라 글이 안 보여요. 지금은 12% 겹침이에요.
- ISS-091 탭 묶음 내용: 피그마는 10묶음과 이모지, 앱은 7묶음이에요. 탭 부품(MorningTabChip)은 이미 넣었어요.
- ISS-109 Cal Sans 글꼴 파일이 없어요.
- ISS-135, ISS-136.

## 남은 일
1. ISS-118~134(17개). 목록과 피그마 노드는 `docs/exports/qa-1202-final/README.md` 표에 있고, 자세한 값은 `docs/exports/qa-1202-final/detail/qa8-*.md`에 있어요.
   - ISS-130 쉬기 줄 글은 피그마대로 '내일 다시 켜기'로 바꿔요.
   - ISS-128 Choice Chip: 투명도는 1745b83f에서 이미 1로 바꿨어요. 남은 것은 좌우 0 → 12예요.
2. 기존 이슈에 [QA 8]이 단 댓글(HEAD 값 → 피그마 값)이 있는 것:
   - 미션 글자 자간 0, Mission/* 스타일 7개(qa8-type-dimension.md 1절, 4절)
   - ExtraBold(800) 글꼴 파일 넣기(ISS-104)
   - 드럼롤 칸 폭 76/60/28/60과 오전/오후 28(ISS-121)
   - ISS-110 변수 밖 간격 23곳: 화면 장마다 같은 숫자인지 대조해요
   - ISS-094: 지금은 보이는 간격이 같아 그대로예요. [QA 8]이 확인하면 resolve해요
3. TSK-440([개발 42] 몫).

## [개발 41]이 끝낸 것 (모두 푸시함)
- 1745b83f 칩 투명도 1
- 2c15d7e6 X 배지(096)
- 3c27b2a4 Danger 눌림(089)
- 1329deaf Top Bar 56, 시트 머리 닫기 X(100). LocalSheetDismiss를 거쳐요
- 0f8dc5ba radius/16 토큰, 미션 답 줄과 입력칸, 키 사이 8(103, 110 일부)
- 5e799310 시트 그림자를 빼고 구독 CTA 그림자를 넣음(114)
- 31b313cb 편집 화면 '미션 포기 사용하기'를 끌 때 T3-4 시트를 열어요(117). 시트는 LabPage HideEscapeSheet를 앱이 슬롯으로 넘겨요
- 그 전: 72c44262, b172044c, 7494cf4f, 430bdebc, ff5d2076, e608b01e, f5da7aed, a3e0de7a, 8311084b, cb5e8e1f, 12aa1f08
- resolve 함: 084, 085, 086, 090, 092, 093, 096, 098, 100, 101, 102, 103, 106, 107, 111, 112, 113, 114, 116, 117

## 작업 팁
- 린트: 모듈 단위 `ktlintFormat`은 쓰지 마세요. 남의 파일까지 바뀌어요. `ktlintCheck`를 돌린 뒤 내 파일만 손으로 고쳐요.
- classes.jar가 잠기면 쉬고 있는(CPU 0) java 프로세스만 끄고 `--no-daemon`으로 다시 돌려요.
- 피그마는 `use_figma`로 읽기만 해요. 파일 `MazZLYfaQndMh9AxlRcz2v`, 화면 페이지 `30:2`예요.
- `grep -r`로 feature 폴더를 뒤지면 build 폴더 때문에 느려요. Grep 도구를 쓰세요.
