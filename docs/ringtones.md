# 알람음 파일 목록

TSK-453(2026-12-04, 사용자 지시)부터 앱 알람음은 `sounds/ringtones/newsounds/` 46곡(9묶음)만 써요. 옛 벨소리 24곡, '랜덤', 옛 '기본 알람음'(alarm_default.wav)은 앱에서 뺐어요.
저장돼 있던 옛 값은 DB v9(`Migration8To9`)에서 기본 알람음 `bell_1`(기본벨 '봄')으로 옮겨요. 진동만(시험 알람 F)은 그대로예요.

넣는 방법: `python tools/sound/import_newsounds.py` (ffmpeg, `-t 30 -map_metadata -1 -c:a libvorbis -q:a 4`).
원본 mp3 192kbps 30초 한 곡 약 720KB(46곡 33MB)를 ogg Vorbis q4(약 128kbps) 한 곡 약 460KB(46곡 약 21MB)로 줄였어요. ogg는 반복 재생 때 이음새 틈이 없어요.
곡을 바꾸면 `python tools/sound/ringtone_bars.py`로 첫 실행 주크박스 파형도 다시 만들어요.

| 원본 (`newsounds/`) | 앱 파일 (`res/raw/`) | 앱 안 id | S5 묶음 | 화면 이름 |
|---|---|---|---|---|
| 기본벨_봄.mp3 | ringtone_bell_1.ogg | `bell_1` | 기본벨 | 봄 |
| 기본벨_블랙홀.mp3 | ringtone_bell_2.ogg | `bell_2` | 기본벨 | 블랙홀 |
| 기본벨_비행.mp3 | ringtone_bell_3.ogg | `bell_3` | 기본벨 | 비행 |
| 기본벨_상쾌하구나.mp3 | ringtone_bell_4.ogg | `bell_4` | 기본벨 | 상쾌하구나 |
| 기본벨_전자음.mp3 | ringtone_bell_5.ogg | `bell_5` | 기본벨 | 전자음 |
| 기본벨_첫느낌.mp3 | ringtone_bell_6.ogg | `bell_6` | 기본벨 | 첫느낌 |
| 라우럴_개시끄러움.mp3 | ringtone_laurel_1.ogg | `laurel_1` | 라우럴 | 개시끄러움 |
| 라우럴_땐스땐스.mp3 | ringtone_laurel_2.ogg | `laurel_2` | 라우럴 | 땐스땐스 |
| 라우럴_락앤롤.mp3 | ringtone_laurel_3.ogg | `laurel_3` | 라우럴 | 락앤롤 |
| 라우럴_크레이지.mp3 | ringtone_laurel_4.ogg | `laurel_4` | 라우럴 | 크레이지 |
| 라우럴_하드코어.mp3 | ringtone_laurel_5.ogg | `laurel_5` | 라우럴 | 하드코어 |
| 뮤지컬_Madcap Day.mp3 | ringtone_musical_1.ogg | `musical_1` | 뮤지컬 | Madcap Day |
| 뮤지컬_Something Good Begins Today.mp3 | ringtone_musical_2.ogg | `musical_2` | 뮤지컬 | Something Good Begins Today |
| 뮤지컬_Still Here.mp3 | ringtone_musical_3.ogg | `musical_3` | 뮤지컬 | Still Here |
| 뮤지컬_Watch This.mp3 | ringtone_musical_4.ogg | `musical_4` | 뮤지컬 | Watch This |
| 신나는_도쿄여행.mp3 | ringtone_upbeat_1.ogg | `upbeat_1` | 신나는 | 도쿄여행 |
| 신나는_아이스크림.mp3 | ringtone_upbeat_2.ogg | `upbeat_2` | 신나는 | 아이스크림 |
| 신나는_에메랄드.mp3 | ringtone_upbeat_3.ogg | `upbeat_3` | 신나는 | 에메랄드 |
| 신나는_월급날.mp3 | ringtone_upbeat_4.ogg | `upbeat_4` | 신나는 | 월급날 |
| 신나는_점심시간.mp3 | ringtone_upbeat_5.ogg | `upbeat_5` | 신나는 | 점심시간 |
| 신나는_페스티벌.mp3 | ringtone_upbeat_6.ogg | `upbeat_6` | 신나는 | 페스티벌 |
| 오케스트라_배신자의 최후.mp3 | ringtone_orchestra_1.ogg | `orchestra_1` | 오케스트라 | 배신자의 최후 |
| 오케스트라_새로운 왕비는 과연 누구인가.mp3 | ringtone_orchestra_2.ogg | `orchestra_2` | 오케스트라 | 새로운 왕비는 과연 누구인가 |
| 오케스트라_승리자.mp3 | ringtone_orchestra_3.ogg | `orchestra_3` | 오케스트라 | 승리자 |
| 오케스트라_전사의 심장.mp3 | ringtone_orchestra_4.ogg | `orchestra_4` | 오케스트라 | 전사의 심장 |
| 재즈_After Midnight Perfume.mp3 | ringtone_jazz_1.ogg | `jazz_1` | 재즈 | After Midnight Perfume |
| 재즈_Always.mp3 | ringtone_jazz_2.ogg | `jazz_2` | 재즈 | Always |
| 재즈_Closer, Dear.mp3 | ringtone_jazz_3.ogg | `jazz_3` | 재즈 | Closer, Dear |
| 재즈_Midnight on the Chair.mp3 | ringtone_jazz_4.ogg | `jazz_4` | 재즈 | Midnight on the Chair |
| 재즈_Right Here Tonight.mp3 | ringtone_jazz_5.ogg | `jazz_5` | 재즈 | Right Here Tonight |
| 크리스마스_Christmas Bells A-Ring.mp3 | ringtone_christmas_1.ogg | `christmas_1` | 크리스마스 | Christmas Bells A-Ring |
| 크리스마스_Christmas Cheer.mp3 | ringtone_christmas_2.ogg | `christmas_2` | 크리스마스 | Christmas Cheer |
| 크리스마스_Christmas Day Bells.mp3 | ringtone_christmas_3.ogg | `christmas_3` | 크리스마스 | Christmas Day Bells |
| 크리스마스_Christmas Time Is Here.mp3 | ringtone_christmas_4.ogg | `christmas_4` | 크리스마스 | Christmas Time Is Here |
| 크리스마스_Snowflakes And Stars.mp3 | ringtone_christmas_5.ogg | `christmas_5` | 크리스마스 | Snowflakes And Stars |
| 평온한_고요한 새벽.mp3 | ringtone_calm_1.ogg | `calm_1` | 평온한 | 고요한 새벽 |
| 평온한_새벽비.mp3 | ringtone_calm_2.ogg | `calm_2` | 평온한 | 새벽비 |
| 평온한_쇼콜라케이크.mp3 | ringtone_calm_3.ogg | `calm_3` | 평온한 | 쇼콜라케이크 |
| 평온한_트래킹.mp3 | ringtone_calm_4.ogg | `calm_4` | 평온한 | 트래킹 |
| 평온한_프로포즈.mp3 | ringtone_calm_5.ogg | `calm_5` | 평온한 | 프로포즈 |
| 힙합_Golden Era.mp3 | ringtone_hiphop_1.ogg | `hiphop_1` | 힙합 | Golden Era |
| 힙합_Money.mp3 | ringtone_hiphop_2.ogg | `hiphop_2` | 힙합 | Money |
| 힙합_Party Tonight.mp3 | ringtone_hiphop_3.ogg | `hiphop_3` | 힙합 | Party Tonight |
| 힙합_Street Life.mp3 | ringtone_hiphop_4.ogg | `hiphop_4` | 힙합 | Street Life |
| 힙합_Trapper.mp3 | ringtone_hiphop_5.ogg | `hiphop_5` | 힙합 | Trapper |
| 힙합_Winner.mp3 | ringtone_hiphop_6.ogg | `hiphop_6` | 힙합 | Winner |
