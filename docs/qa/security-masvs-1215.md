# 이르나 보안 점검 (OWASP MASVS v2, TSK-515)

12-15 [QA 26]. 읽기만 하고 코드는 고치지 않았어요. 빌드, 폰 설치, 폰 조작은 하지 않았어요.
기준 브랜치 `dev/overnight-11-17`(커밋 05c4dce4 시점).

## 결론

- **큰 보안 위험은 없어요.** 서버, 로그인, 결제가 없고, 밖으로 나가는 것은 HTTPS로 보내는 약 5km 칸 위치 하나뿐이에요. 비밀값(키, 비밀번호, 토큰)은 코드와 git 기록 어디에도 없어요.
- 고칠 것은 **중간 1개, 낮음 4개**예요. 중간 1개는 보안 구멍이 아니라 **플레이 심사 위험**이에요(접근성 신고 글이 실제 동작과 달라요).
- 나머지는 다른 앱이 홈 화면 편집 시트를 열 수 있는 것, 백업에 진단 기록이 따라가는 것, 서명 키 백업 방식처럼 영향이 작은 것들이에요.

## 1. 항목 표

| MASVS 분류 | 점검 내용 | 판정 | 근거(파일:줄) |
|---|---|---|---|
| STORAGE | 저장 데이터에 민감 정보가 있는지 | 맞음 | 알람 설정과 진단 기록만 있어요. 이름, 연락처, 좌표 없음. `core/data/.../db/AlarmEntity.kt:20-65`, `core/data/.../db/Daos.kt:31-37` |
| STORAGE | 날씨 좌표를 저장하는지 | 맞음 | 날씨 종류와 받은 시각만 저장, 좌표는 저장 안 함. `core/alarm/.../weather/WeatherRepository.kt:139-146` |
| STORAGE | 기기 보호 저장소(잠금 풀기 전에도 열리는 칸) 사용 | 맞음 | 알람이 재부팅 직후에도 울려야 해서 써요. 담긴 값이 민감하지 않아 괜찮아요. `core/data/.../di/DataModule.kt:32`, `WeatherRepository.kt:50` |
| STORAGE | 자동 백업 범위 | 고칠 것(낮음) | DB 파일째 백업해서 진단 기록 표도 같이 가요. 주석은 "진단 기록은 따라가지 않아요"라고 적혀 있어 서로 달라요. `app/src/main/res/xml/data_extraction_rules.xml:5,9`, `backup_rules.xml:4`, `core/data/.../db/MorningDatabase.kt:17` |
| STORAGE | 로그에 정보가 새는지 | 맞음 | Timber는 디버그 빌드에서만 심어요. 출시판은 로그 0. `app/src/main/kotlin/.../MorningUpApplication.kt:29-30`, `core/alarm/.../ring/FlowLog.kt:25` |
| STORAGE | 문의하기 zip 공유 | 맞음 | FileProvider 비공개(exported=false), 캐시 `support/` 폴더만, 보낼 때 그 파일만 권한 줌. 위치, 연락처, 메일 주소는 안 넣음. `feature/settings/src/main/AndroidManifest.xml:14-18`, `feature/settings/.../SupportReport.kt:31-34` |
| CRYPTO | 암호 기능 사용 | 해당 없음 | 직접 쓰는 암호화가 없어요. 설치 번호는 `UUID.randomUUID()`로 충분해요. `feature/settings/.../SupportViewModel.kt:134` |
| AUTH | 로그인, 계정, 생체 인증 | 해당 없음 | 계정이 없어요. 구독 화면은 꺼져 있고 결제 코드가 없어요. `app/src/main/kotlin/.../ui/MorningNavHost.kt:82,437` |
| NETWORK | 암호화 안 된 주소(http) | 맞음 | 통신은 `https://api.open-meteo.com` 하나. targetSdk 36이라 평문 통신은 기본으로 막혀요. `WeatherRepository.kt:98,103`, `gradle/libs.versions.toml:4` |
| NETWORK | 네트워크 보안 설정, 인증서 고정 | 해당 없음 | 별도 설정 파일 없음(기본값이 안전). 보내는 값이 반올림 위치뿐이라 인증서 고정까지는 필요 없어요 |
| NETWORK | 날씨 API 키가 코드나 BuildConfig에 있는지 | 맞음 | Open-Meteo는 키가 필요 없어요. BuildConfig에는 기능 스위치 3개만 있어요. `app/build.gradle.kts:24,45-46,76-77` |
| PLATFORM | exported=true 부품 보호 | 맞음 | 3곳 모두 확인. ① MainActivity는 런처 입구라 열려 있어야 해요 ② SystemEventReceiver는 받는 동작을 목록으로 걸러요 ③ 디버그 수신기는 DUMP 권한(adb만)으로 막혀 있고 디버그 빌드에만 있어요. `app/src/main/AndroidManifest.xml:27-35`, `core/alarm/src/main/AndroidManifest.xml:84-96`, `core/alarm/.../receiver/Receivers.kt:99-101`, `app/src/debug/AndroidManifest.xml:6-9` |
| PLATFORM | MainActivity가 받는 추가 값(extra) | 고칠 것(낮음) | 다른 앱이 "알람 편집 열기", "배터리 시트 열기" 값을 넣어 우리 앱을 열 수 있어요. 화면만 열리고 바뀌는 건 없어요. `app/src/main/kotlin/.../MainActivity.kt:103-104,254-262` |
| PLATFORM | PendingIntent 가변성 | 맞음 | 전부 `FLAG_IMMUTABLE`, 전부 우리 부품을 직접 가리켜요(FLAG_MUTABLE 0개). `core/alarm/.../AlarmIntents.kt:31`, `core/alarm/.../ring/RingNotifications.kt:167,174,189,283` 등 |
| PLATFORM | 울림 화면, 서비스, 나머지 수신기 | 맞음 | 모두 exported=false. `app/src/main/AndroidManifest.xml:38-46`, `core/alarm/src/main/AndroidManifest.xml:28-82` |
| PLATFORM | 웹뷰 | 해당 없음 | 웹뷰 없음. FAQ, 라이선스는 바깥 브라우저로 열어요. `feature/settings/.../InfoPages.kt:36` |
| PLATFORM | 접근성 서비스 범위 | 맞음 | 창 바뀜 신호만 받고 화면 내용 읽기 꺼짐, 시스템 바인드 권한으로 보호. `core/alarm/src/main/res/xml/power_guard_service.xml:4-6`, `core/alarm/src/main/AndroidManifest.xml:28-39` |
| PLATFORM | 접근성 신고 글과 실제 동작 | 고칠 것(중간) | 신고 초안은 "'뒤로'로 닫는다"인데 코드는 '홈' 누르기, 시스템 창 닫기, 울림 화면 다시 열기도 해요. `core/alarm/.../guard/PowerGuardService.kt:100-104`, `docs/release/play-declarations-draft.md:53,58` |
| CODE | 출시판 코드 줄이기, 난독화 | 맞음 | `isMinifyEnabled`, `isShrinkResources` true. `app/build.gradle.kts:78-80` |
| CODE | proguard 규칙 | 맞음 | 직렬화 클래스만 지키는 좁은 규칙. 넓게 다 살리는 `-keep class **` 없음. `app/proguard-rules.pro:6-9` |
| CODE | 디버그 전용 코드가 출시판에 섞이는지 | 맞음 | 디버그 수신기는 `app/src/debug`에만 있어요. `BuildConfig.DEBUG`로 갈리는 곳(무음 시험, 테마 바꾸기)은 출시판에서 꺼져요. `core/alarm/.../ring/RingMute.kt:11`, `MainActivity.kt:126` |
| CODE | 의존성 버전 | 맞음 | AGP 8.13.0, Kotlin 2.2.10, Compose BOM 2025.09.00, Room 2.7.2, DataStore 1.1.7, Hilt 2.57.1, Timber 5.0.1. 알려진 취약점이 있는 버전은 못 찾았어요. 네트워크 라이브러리(OkHttp 등)는 안 써요. 다만 1년 넘은 버전이 있어요(아래 낮음 4). `gradle/libs.versions.toml:10-32` |
| CODE | 다른 앱이 보낸 값 처리 | 맞음 | 받는 값은 숫자 ID와 정해진 이름 목록으로만 바꿔 써요. `core/alarm/.../AlarmIntents.kt:55` |
| RESILIENCE | 루팅 감지, 변조 감지 | 해당 없음 | 결제, 서버가 없는 무료 앱이라 지금은 필요 없어요. 구독을 켤 때 다시 봐요 |
| PRIVACY | 위치 최소화 | 맞음 | 대략 위치 권한만, 약 5km 칸으로 반올림해서 보내요. 날씨를 끄면 안 보내요. `WeatherRepository.kt:79-80,99-100,155` |
| PRIVACY | 진단 기록 내용 | 맞음 | 알람 사건과 시스템 창 이름만. 화면 글, 다른 앱 목록은 안 남겨요. `PowerGuardService.kt:76-78` |
| 저장소 | 비밀값이 git에 커밋된 적 있는지 | 맞음 | 전체 기록(커밋 1,523개)에서 키 파일(.jks, .keystore, keystore.properties, 서비스 계정 json, .pem)과 키 모양 문자열(구글 API 키, 개인 키, 토큰, 비밀번호 대입) 검색 결과 0건 |
| 저장소 | 비밀 파일 무시 규칙 | 맞음 | `.gitignore:14-16,27`. 저장소 안 `.secrets/`도 무시되고 추적 0건 |
| 출시 도구 | `play_upload.py` 키 다루기 | 맞음 | 키는 저장소 밖 홈 폴더에서 읽고, 화면에 키 내용을 찍지 않아요. 서비스 계정은 테스트 트랙 권한만. `tools/release/play_upload.py:8-10,23,35-37` |
| 출시 도구 | 서명 키 만들기와 백업 | 고칠 것(낮음) | 비밀번호가 `keystore.properties`에 평문으로 있고, 백업 폴더에 키와 비밀번호가 같이 복사돼요. `tools/release/make-upload-key.ps1:25-26,29-35,38-40` |

## 2. 고칠 것 (위험도 순)

### 중간 1. 접근성 신고 글이 실제 동작과 달라요
- **왜 위험한지**: 보안 구멍은 아니에요. 그런데 구글은 접근성 기능을 아주 엄하게 심사해요. 신고 글에는 "전원 메뉴를 '뒤로'로 닫는다"라고 적었는데, 실제로는 '홈' 누르기, 시스템 창 닫기, 울림 화면 다시 열기까지 해요. 심사에서 신고와 동작이 다르면 거절되거나 나중에 앱이 내려갈 수 있어요. 초안 안내 글에 옛 이름(morning-up)도 남아 있어요(앱 화면은 이르나로 바뀜).
- **고치는 법**: `docs/release/play-declarations-draft.md` 4절 영어 신고 글을 "전원 메뉴가 열리면 홈, 뒤로 동작으로 닫고 울림 화면을 다시 띄운다"로 고치고, 안내 글 인용을 지금 앱 문구(`PowerGuardSheet.kt`)로 바꿔요. 영상 2도 실제 동작대로 찍어요. 코드는 안 바꿔도 돼요.

### 낮음 1. 다른 앱이 우리 앱의 편집 화면, 배터리 시트를 열 수 있어요
- **왜 위험한지**: 첫 화면(MainActivity)은 런처 입구라 누구나 열 수 있어요. 이때 "이 알람 편집 열기", "배터리 시트 열기" 값을 같이 넣으면 그 화면이 바로 떠요. 알람이 바뀌거나 정보가 새지는 않아서 피해는 거의 없어요. 장난으로 화면을 띄우는 정도예요.
- **고치는 법**: 알림에서 여는 길을 비공개 입구(exported=false인 별도 activity 또는 activity-alias)로 옮기고, 공개 입구에서는 이 값을 무시해요. 아니면 지금처럼 두고 "받아들임"으로 기록해도 돼요.

### 낮음 2. 백업에 진단 기록도 따라가요
- **왜 위험한지**: 백업 규칙 주석은 "진단 기록은 따라가지 않아요"인데, 진단 기록 표가 알람과 같은 DB 파일(`morningup.db`)에 있어서 실제로는 구글 드라이브 백업과 새 폰 옮기기에 같이 가요. 내용은 알람 사건과 시스템 창 이름뿐이라 민감하지 않지만, 문서와 실제가 달라요. 새 폰에서 옛 폰 기록이 섞이는 문제도 있어요.
- **고치는 법**: 진단 기록을 다른 DB 파일로 나누고 백업 목록에서 빼요. 손이 많이 들면 주석과 데이터 보안 문서에 "진단 기록도 백업에 포함"이라고 바로 적어요.

### 낮음 3. 서명 키 비밀번호가 평문으로, 키와 같은 곳에 백업돼요
- **왜 위험한지**: `~/.irna-signing/keystore.properties`에 비밀번호가 그대로 적혀 있고, 백업 폴더에 키 파일과 이 파일이 함께 복사돼요. 이 PC나 백업 드라이브를 누가 가져가면 업로드 키를 바로 쓸 수 있어요. 키를 만들 때 비밀번호가 명령줄에 잠깐 보이는 점도 있어요. 플레이 앱 서명을 쓰면 업로드 키는 구글에 요청해 바꿀 수 있어서 피해는 작아요.
- **고치는 법**: 백업 폴더에는 키 파일만 두고 비밀번호는 비밀번호 관리자에만 둬요. 또는 백업 드라이브를 BitLocker로 잠가요. 서비스 계정 키도 1년에 한 번 새로 만들고 옛 키를 지워요.

### 낮음 4. 라이브러리 버전이 1년쯤 지났어요
- **왜 위험한지**: 지금 알려진 취약점은 못 찾았어요. 다만 Compose BOM 2025.09, Room 2.7.2, DataStore 1.1.7 등은 2025년 가을 버전이라, 나중에 문제가 알려지면 늦게 받게 돼요.
- **고치는 법**: 출시 전 한 번, 그 뒤로 분기마다 버전을 올리고 시험을 돌려요. 개발 방 일로 따로 잡으면 좋아요.

### 나중에 볼 것 (지금은 해당 없음)
- 구독을 켤 때(`SubscriptionUi`): 구매 확인은 폰 안에서만 하지 말고 Google Play 서버 확인(또는 Play Integrity)을 붙여요. 그때 RESILIENCE 항목도 다시 점검해요.

## 3. 플레이 출시 대비 메모

### 3-1. 데이터 보안 섹션
이미 `docs/release/data-safety-answers.md`(TSK-092)에 정리돼 있고, 이번 점검 결과와 맞아요. 바꿀 점만 적어요.

| 항목 | 적을 내용 | 이번 점검 확인 |
|---|---|---|
| 수집 | 대략적인 위치 1개(선택, 임시 처리, 앱 기능, 공유 없음) | 맞음. 반올림 후 HTTPS 전송, 저장 안 함 |
| 전송 중 암호화 | 예 | 맞음. https만 |
| 삭제 요청 | 계정 없음, 보관 안 함 | 맞음 |
| 진단 기록 | 수집 아님(폰 안에만) | 맞음. 단 백업에 포함되는 점은 위 낮음 2로 정리 필요. 구글 백업은 데이터 보안 양식에서 수집으로 치지 않아요 |
| 문의하기 메일 | 사용자가 자기 메일 앱으로 직접 보냄 | 맞음. 앱이 서버로 보내지 않아요 |

### 3-2. 민감 권한 사용 이유 (초안)

| 권한 | 콘솔에 적을 이유(초안) |
|---|---|
| `USE_EXACT_ALARM` | 이르나는 알람 시계 앱이에요. 사용자가 정한 시각에 정확히 울려야 해서 정확한 알람을 써요. 다른 용도로는 쓰지 않아요. |
| `USE_FULL_SCREEN_INTENT` | 화면이 꺼져 있거나 잠겨 있을 때 알람이 울리면 울림 화면을 전체 화면으로 띄워 사용자가 바로 끄거나 미션을 할 수 있게 해요. 알람이 울릴 때만 써요. |
| `SYSTEM_ALERT_WINDOW` | 알람이 울리는 중 다른 앱을 쓰고 있어도 울림 화면이 앞으로 나오게 하려고 써요. 사용자가 설정에서 직접 켜야 하고, 켜지 않아도 알림으로 울려요. 광고나 다른 창을 띄우지 않아요. |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | 폰의 배터리 절약 기능이 앱을 멈추면 알람이 늦거나 안 울려요. 알람이 제시간에 울리도록 사용자에게 시스템 확인 창으로 한 번 물어요. 거절해도 앱은 쓸 수 있어요. |
| `ACCESS_COARSE_LOCATION` | 홈과 울림 화면의 하늘을 그날 날씨에 맞추려고 대략적인 위치를 써요. 약 5km 칸으로 반올림해서 날씨 정보 서비스에 보내고 저장하지 않아요. 선택 기능이라 거절해도 맑은 하늘로 보여요. 정확한 위치는 쓰지 않아요. |
| 접근성 API(참고) | 위 중간 1을 고친 신고 글로 넣어요. 선택 기능, 미션 중 전원 메뉴만 닫음, 화면 내용 안 읽음. |
| `FOREGROUND_SERVICE_SYSTEM_EXEMPTED`(참고) | 알람이 울리는 동안 소리와 진동을 이어 가는 서비스예요. 정확한 알람 앱이라 이 종류를 써요. 자세한 글은 `play-declarations-draft.md` 3절. |
