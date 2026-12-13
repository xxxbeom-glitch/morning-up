# 권한 안내 경로 재확인 (TSK-508, 12-13, [QA 24])

- 폰: Z플립5(무선), 앱 0.1.5-debug(12-13 11:30 빌드, 커밋 128d665b 기준), 라이트 모드
- 방법: adb로 권한을 끄고(appops, pm revoke, deviceidle, 방해 금지 `cmd notification set_dnd none`) 앱 화면을 확인. 버튼을 누른 뒤 `dumpsys activity`의 `topResumedActivity`로 열린 설정 화면 이름 확인. 켜기는 설정 화면의 이르나 스위치를 adb 탭으로 직접 켜거나(전체 화면 알림, 다른 앱 위 표시, 알림), 시스템 창 '확인/허용'을 탭(배터리, 알림 요청 창), 방해 금지는 adb로 끔. 돌아와서 앱이 다시 읽은 결과를 봤어요.
- 애니메이션: 화면 녹화(`*.mp4`)를 0.25초마다 잘라 움직임 칸만 모은 그림(`*_strip.jpg`)으로 끝 장까지 가고 처음으로 돌아오는지 확인.
- 캡처: `docs/exports/qa-1213-perm/`

## 결과 요약

| 곳 | ① 애니메이션 끝까지, 반복 | ② 버튼이 연 설정 화면 | ③ 끄면 '필요'/띠, 켜고 오면 '완료'/띠 사라짐 |
|---|---|---|---|
| T2 카드 1 알람 필수 권한 (알림 줄) → T2-2 알림 시트 | O (알림 창 그림 움직임, 약 4.2초 반복) | O 첫 번: 시스템 알림 요청 창 `GrantPermissionsActivity` / 한 번 거절 뒤: `AppNotificationSettingsActivity` | O |
| T2 카드 1 (전체 화면 알림 줄) → T2-2 시트 | O (2장, 약 3초 반복) | O `AppManageFullScreenIntentsActivity` | O |
| T2 카드 1 (다른 앱 위에 표시 줄) → T2-2 시트 | O (2장, 약 3초 반복) | O `OverlaySettingsActivity`(목록, 이르나 줄까지 내려가 열림) | O |
| T2 카드 2 방해 금지 | O (3장, 약 4초 반복) | O `ZenModeSettingsActivity` | O (방해 금지 켜면 빨간 느낌표, 끄고 오면 사라짐) |
| T2 카드 3 수면 모드 | O (4장, 약 5초 반복) | O 삼성 루틴 `LifestyleModeEditorActivity`(수면 편집) | 해당 없음 (직접 확인 카드라 상태를 읽지 않음, 설계대로) |
| T2 카드 4 배터리 | O (3장, 약 4초 반복) | O `InstalledAppDetails`(앱 정보) | O |
| T2 카드 5 알람 음량 | O (3장, 약 4초 반복) | O `SoundSettingsActivity` | 못 봄 (아래 '사용자 확인') |
| 홈 띠 H2-2 알림 | 해당 없음 | O 띠 → PL2 1단계 → 알림 줄 → 시스템 요청 창 | O 허용하면 띠 사라짐 |
| 홈 띠 H2-4 전체 화면 알림 | 해당 없음 | O 띠 → PL2 1단계 → `AppManageFullScreenIntentsActivity` | O |
| 홈 띠 H2-3 다른 앱 위에 표시 | 해당 없음 | O 띠 → PL2 1단계 → `OverlaySettingsActivity` | O |
| 홈 띠 H2-5 배터리 | 해당 없음 | O 띠 → PL2 2단계 → 시스템 창 `RequestIgnoreBatteryOptimizations` | O |
| 홈 띠 H2-6 방해 금지 | 해당 없음 | O 띠 → T2-1 방해 금지 안내 화면 → '방해 금지 설정 열기' `ZenModeSettingsActivity` | O |
| 홈 합친 띠 H2-10 → 목록 시트 H2-11 (방해 금지, 전체 화면, 배터리 3개 끔) | 해당 없음 | O 방해 금지 줄 `ZenModeSettingsActivity`, 전체 화면 줄 `AppManageFullScreenIntentsActivity`, 배터리 줄 `RequestIgnoreBatteryOptimizations` | O '권한 3개' → 하나 켤 때마다 '2개' → 1개 남으면 그 권한 띠(H2-12) → 다 켜면 띠 사라지고 '다음' 눌림 |

새 결함: 없음. 아래 '메모'의 띠 설명 잘림은 열린 ISS-142와 같은 문제라 그 이슈에 기록했어요.

## 메모

| 내용 | 판단 |
|---|---|
| 홈 단일 띠 H2-2 알림, H2-4 전체 화면 알림의 설명이 '…안 뜰 수'에서 말줄임 없이 잘려요(`h_fs.jpg`, `n_home.jpg`). 배터리 띠는 다 보여요 | 열린 ISS-142와 같은 증상. 글 링크형으로 바꾼 뒤에도 남아 ISS-142에 댓글로 남김 |
| 방해 금지를 '전체 차단'(adb `set_dnd none`)으로 켜면 방해 금지 카드와 함께 알람 음량 카드도 '필요'가 돼요(알람 음량이 0으로 읽힘). 끄면 둘 다 사라져요 | 갤럭시 방해 금지 화면에는 전체 차단이 없어 adb로만 생기는 상태. 결함으로 올리지 않음 |
| H2-6 띠 → T2-1 안내 화면의 '알람' 스위치가 전체 차단 상태에서도 켜짐으로 보여요 | 위와 같은 adb 전용 상태(우선 모드의 알람 허용은 켜져 있음). 실제 갤럭시 화면에서는 '알람' 허용을 끄는 길만 있어 어긋나지 않음 |
| H2-11 목록에서 방해 금지 줄을 고치고 돌아온 직후 전체 화면 줄을 한 번 눌렀는데 설정이 안 열렸어요. 같은 순서로 다시 했을 때는 바로 열림 | 재현 안 됨. 내 탭이 시트가 다시 그려지는 순간에 들어간 것으로 봄. 이슈 아님 |
| 알림 시트 버튼은 처음에 시스템 요청 창, 한 번 거절한 뒤에는 앱 알림 설정 화면을 엶 | 설계대로(결정 126) |
| 애니메이션 줄이기 설정, 다크 모드 | 이번 범위 밖, 안 봄 |

## 사용자 확인이 필요한 것 (adb로 못 한 것)

| 항목 | 이유 | 확인 방법 |
|---|---|---|
| 알람 음량 카드 ③ (음량 0 → '필요', 올리고 오면 '완료') | Z플립5는 알람 음량 최저가 1이라(범위 1~15) adb로 0을 만들 수 없음 | 기기에서 0이 되는 폰이 있으면 그 폰으로. Z플립5에서는 이 카드가 늘 '완료'로 나오는 게 맞음 |
| 방해 금지 카드 ③을 갤럭시 화면으로 | adb로는 전체 차단으로만 '필요'를 만듦. 실제 경로는 방해 금지 켜기 + '알람 및 소리 > 알람' 끄기 | 방해 금지 설정에서 '알람'을 끄고 방해 금지를 켠 뒤 T2 카드에 빨간 느낌표가 뜨는지, '알람'을 켜고 돌아오면 사라지는지 |
| 수면 모드 카드 | 직접 확인 카드라 앱이 상태를 읽지 않음 | 수면 편집 화면에서 '앱 사용 제한'에 이르나를 넣을 수 있는지만 보면 됨 |

## 끝난 뒤 상태

- 권한: 알림 허용, 전체 화면 알림 허용(앱 단위 appops는 처음 값 default로 되돌림), 다른 앱 위 표시 허용, 배터리 최적화 예외 등록, 방해 금지 꺼짐(zen_mode 0), 알람 음량 15(처음과 같음). 위치는 처음부터 꺼져 있어 그대로 둠
- 회전: 처음 accelerometer_rotation 0, user_rotation 0 → 끝 0, 0 (같음)

## 캡처 목록 (`docs/exports/qa-1213-perm/`)

- 애니메이션: `t2_dnd`, `t2_sleep`, `t2_battery`, `t2_volume`, `t2s_notifications`, `t2s_fullscreen`, `t2s_overlay` (각 `.mp4` 녹화와 `_strip.jpg` 0.25초 간격 그림), `t2s_fullscreen_frame.jpg`, `t2s_overlay_frame.jpg`(시트 전체 모습)
- 열린 설정: `dnd_open`, `sleep_open`, `bat_open`, `vol_open`, `fs_open`, `ov_open`, `n_open`(알림 요청 창), `n_open_settings`
- 완료 바뀜: `dnd_needed` → `dnd_done`, `bat_done`, `fs_done`, `ov_done`, `n_done`, `final_t2`
- 홈: `n_home`, `n_band_tap`, `n_pl_ask`, `n_pl_done`, `h_bat`, `h_bat_ask`, `h_bat_done`, `h_dnd`, `h_dnd_tap`, `h_dnd_done`, `h_fs`, `h_fs_done`, `h_ov`, `h_ov_done`, `h_merged`, `h_list`, `h_list_1`, `h_list_2`, `h_list_3`
