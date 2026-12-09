package com.lumian.morningup.feature.edit

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.component.VALUE_DEC_SUFFIX
import com.lumian.morningup.core.designsystem.component.VALUE_INC_SUFFIX
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.CrazyMode
import com.lumian.morningup.core.model.LabSettings
import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import com.lumian.morningup.core.model.mission.QuizCategory
import com.lumian.morningup.core.model.RingAgain
import com.lumian.morningup.core.model.Snooze
import com.lumian.morningup.core.model.TrickSpeed
import com.lumian.morningup.core.model.WakeCheck
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

// 상단바가 64+8로 커져서 기본 화면(470dp)에서는 미션 목록 끝이 잘려요. 실제 폰 높이로 돌려요.
@Config(qualifiers = "w411dp-h891dp")
@RunWith(RobolectricTestRunner::class)
class EditScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(state: EditUiState, actions: EditActions = EditActions(), onDetail: (EditDetail) -> Unit = {}) {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                EditScreen(state = state, actions = actions, onOpenDetail = onDetail)
            }
        }
    }

    @Test
    fun noMission_showsFourEmptySlots_noPreview_noPowerOffRow() {
        var opened: EditDetail? = null
        // 새 알람은 다시 울림이 켜져 있어서(결정 163) 꺼진 줄을 보려고 꺼 둬요.
        val draft = EditViewModel.newAlarm().copy(ringAgain = RingAgain(count = 0))
        show(EditUiState(loading = false, draft = draft), onDetail = { opened = it })
        // 꺼진 줄은 값이 모두 '사용 안 함'이에요. 전원 종료 방지 줄은 설정 탭으로 옮겨서 없어요(결정 101).
        compose.onAllNodesWithText("사용 안 함").onFirst().assertExists()
        // 결정 87, 95: '미션 선택' 줄과 '미리 해보기' 대신 빈 칸 4개.
        (0 until 4).forEach { compose.onNodeWithTag("${MISSION_SLOT_TAG}Empty$it").assertExists() }
        compose.onNodeWithText("미션 선택").assertDoesNotExist()
        compose.onNodeWithText("미리 해보기").assertDoesNotExist()
        compose.onNodeWithText("전원 종료 방지").assertDoesNotExist()
        compose.onAllNodes(isToggleable() and isNotEnabled()).assertCountEquals(0)
        assertThat(opened).isNull()
    }

    @Test
    fun withMission_fillsSlot_andRingAgainOpensSheet() {
        var opened: EditDetail? = null
        val draft = EditViewModel.newAlarm().copy(missions = listOf(MissionSetting(MissionType.DropWords)))
        show(EditUiState(loading = false, draft = draft), onDetail = { opened = it })
        compose.onNodeWithTag("${MISSION_SLOT_TAG}DropWords").assertExists()
        (1 until 4).forEach { compose.onNodeWithTag("${MISSION_SLOT_TAG}Empty$it").assertExists() }
        compose.onNodeWithText("미리 해보기").assertDoesNotExist()
        // 다시 울림은 페이지 대신 S3 시트가 열려요(결정 78).
        compose.onNodeWithTag(RING_AGAIN_ROW_TAG).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        assertThat(opened).isNull()
        // 결정 232: S3는 칩 대신 '간격' 카운터예요. 헤더는 제목만이라 설명 글이 없어요.
        compose.onNodeWithTag(RING_AGAIN_INTERVAL_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true).assertExists()
        compose.onNodeWithText("해제하지 않고 두면 저절로 다시 울려요").assertDoesNotExist()
    }

    @Test
    fun ringAgainSheet_offersCounters_andWakeCheckRowOpensSheet() {
        val intervalSteps = mutableListOf<Int>()
        val countSteps = mutableListOf<Int>()
        val asks = mutableListOf<Int>()
        val draft = EditViewModel.newAlarm().copy(ringAgain = RingAgain(intervalMinutes = 5, count = null))
        show(
            EditUiState(loading = false, draft = draft),
            EditActions(
                onRingAgainIntervalStep = { intervalSteps += it },
                onRingAgainCountStep = { countSteps += it },
                onWakeCheckAskStep = { asks += it },
            ),
        )
        compose.onNodeWithTag(RING_AGAIN_ROW_TAG).performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        // 결정 232: 간격, 횟수 모두 카운터. 무제한은 횟수 맨 끝 값이라 + 가 막혀요.
        compose.onNodeWithContentDescription("5분").assertExists()
        compose.onNodeWithContentDescription("무제한").assertExists()
        compose.onNodeWithTag(RING_AGAIN_COUNT_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(RING_AGAIN_INTERVAL_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithTag(RING_AGAIN_COUNT_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(intervalSteps).containsExactly(-1)
        assertThat(countSteps).containsExactly(-1)
        compose.onNodeWithText("완료").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        // 결정 226(ISS-074): 다시 잠들기 방지 줄은 '값 + >'라 누르면 S4 시트가 열려요. 꺼진 새 알람은 시트 값이 '안 함'이고
        // - 는 막혀 있어요. 헤더는 제목만이에요.
        compose.onNodeWithText("다시 잠들기 방지").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("알람 해제 후 다시 잠들었는지 확인해요").assertDoesNotExist()
        compose.onNodeWithTag(WAKE_CHECK_ASK_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(WAKE_CHECK_ASK_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(asks).containsExactly(1)
    }

    @Test
    fun snoozeAndWakeCheckRows_areValueChevron_offShowsNone() {
        // 결정 217, 226(ISS-074): 미루기와 다시 잠들기 방지는 토글 없는 '값 + >' 줄. 꺼져 있으면 값이 '안 함'이에요.
        show(EditUiState(loading = false, draft = EditViewModel.newAlarm()), EditActions())
        compose.onNodeWithText("다시 잠들기 방지").performScrollTo()
        // 캐치미, 지연 해제 줄도 꺼지면 '안 함'이라 2개보다 많아요(TSK-450 V7).
        assertThat(compose.onAllNodesWithText("안 함").fetchSemanticsNodes().size).isAtLeast(2)
        compose.onAllNodes(isToggleable()).fetchSemanticsNodes().forEach { node ->
            val text = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString()
            assertThat(text).doesNotContain("미루기")
            assertThat(text).doesNotContain("다시 잠들기 방지")
        }
    }

    @Test
    fun snoozeSheet_none_showsLockedCountRow_onShowsMinutesAndCount() {
        val steps = mutableListOf<Int>()
        show(
            EditUiState(loading = false, draft = EditViewModel.newAlarm()),
            EditActions(onSnoozeMinutesStep = { steps += it }),
        )
        compose.onNodeWithText("미루기").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("간격").assertExists()
        // FB-05: '횟수' 줄은 처음부터 보이고, 간격을 고르기 전엔 +, - 모두 잠겨요.
        compose.onNodeWithText("횟수", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag(SNOOZE_COUNT_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(SNOOZE_COUNT_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(SNOOZE_MINUTES_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(steps).containsExactly(1)
    }

    @Test
    fun snoozeSheet_on_showsMinutesAndCount() {
        val draft = EditViewModel.newAlarm().copy(snooze = Snooze(enabled = true, minutes = 30, count = 3))
        show(EditUiState(loading = false, draft = draft), EditActions())
        compose.onNodeWithText("30분, 3번").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithContentDescription("30분").assertExists()
        compose.onNodeWithContentDescription("3번").assertExists()
        // 30분이 맨 위라 + 는 막혀 있어요.
        compose.onNodeWithTag(SNOOZE_MINUTES_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
    }

    @Test
    fun wakeCheckSheet_intervalAndCountRows_valueIsIntervalAndCount() {
        // 결정 269, 270: S4 시트는 '간격', '횟수' 두 줄, 줄 값은 '3분, 3번'(W2 포함 모두 묻는 번 수)이에요.
        val draft = EditViewModel.newAlarm().copy(wakeCheck = WakeCheck(enabled = true, recheckCount = 2))
        show(EditUiState(loading = false, draft = draft), EditActions())
        compose.onNodeWithText("3분, 3번").performScrollTo().assertExists()
        compose.onNodeWithText("다시 잠들기 방지").performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("간격").assertExists()
        compose.onNodeWithText("횟수").assertExists()
        compose.onNodeWithTag(WAKE_CHECK_COUNT_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h748dp")
    fun wakeCheckSheet_narrowScreen_rowFits() {
        // ISS-058: Z플립5 너비에서도 '간격' 카운터가 다 보여요.
        val draft = EditViewModel.newAlarm().copy(wakeCheck = WakeCheck(enabled = true))
        show(EditUiState(loading = false, draft = draft), EditActions())
        compose.onNodeWithText("다시 잠들기 방지").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithContentDescription("3분").assertIsDisplayed()
        compose.onNodeWithTag(WAKE_CHECK_ASK_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun missionCard_crazyRows_noCrazyCard_ringAgainCardHoldsSnooze() {
        // 결정 272: Crazy Mode 카드(제목, PLUS+)는 없고, 캐치미, 지연 해제는 기상 미션 카드에, 미루기, 다시 잠들기 방지는
        // 새 '다시 울림' 카드에 있어요. 순서는 기상 미션 → 캐치미 → 지연 해제 → 다시 울림 카드 → 미루기 → 다시 잠들기 방지.
        val draft = EditViewModel.newAlarm()
        show(EditUiState(loading = false, draft = draft), EditActions())
        compose.onNodeWithText("Crazy Mode").assertDoesNotExist()
        compose.onNodeWithText("PLUS+").assertDoesNotExist()
        fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().positionInRoot.y
        val order = listOf("기상 미션", "캐치미", "지연 해제", "미루기", "다시 잠들기 방지").map(::top)
        assertThat(order).isInStrictOrder()
        val ringAgainTitle = compose.onAllNodesWithText("다시 울림").fetchSemanticsNodes().minOf { it.positionInRoot.y }
        assertThat(ringAgainTitle).isGreaterThan(top("지연 해제"))
        assertThat(ringAgainTitle).isLessThan(top("미루기"))
        assertThat(compose.onAllNodesWithText("안 함").fetchSemanticsNodes().size).isAtLeast(2)
    }

    @Test
    fun crazyModeCard_on_showsLevelAndCount() {
        // FB-07: 지연 해제 줄 값은 알람의 지연 시간, 두 줄 모두 이름 아래 설명이 늘 보여요.
        val draft = EditViewModel.newAlarm().copy(crazy = CrazyMode(releaseDelaySeconds = 15))
        val lab = LabSettings(trickEnabled = true, trickSpeed = TrickSpeed(100))
        show(EditUiState(loading = false, draft = draft, lab = lab), EditActions())
        compose.onNodeWithText("레벨 5").performScrollTo().assertExists()
        compose.onNodeWithText("15초").assertExists()
        compose.onNodeWithText("해제 버튼이 화면을 날아다녀요").assertExists()
        compose.onNodeWithText("해제 버튼이 몇 초 늦게 켜져요").assertExists()
    }

    @Test
    fun crazyModeCard_catchMeSheet_andZombieSheetCounter() {
        val catchSteps = mutableListOf<Int>()
        val steps = mutableListOf<Int>()
        show(
            EditUiState(loading = false, draft = EditViewModel.newAlarm()),
            EditActions(onCatchMeStep = { catchSteps += it }, onRecheckStep = { steps += it }),
        )
        // S1-9A: '레벨' 한 줄. 꺼져 있으면 '안 함', - 는 흐리고 + 로 켜요.
        compose.onNodeWithText("캐치미").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("레벨").assertExists()
        // 결정 274: 체험 버튼과 PLUS+ 대신 '미리보기' + '선택 완료'. '선택 완료'는 시트를 닫아요.
        compose.onNodeWithText("14일간 무료 체험하기").assertDoesNotExist()
        compose.onNodeWithText("PLUS+").assertDoesNotExist()
        compose.onNodeWithText("미리보기").assertExists()
        compose.onNodeWithText("선택 완료").assertExists()
        compose.onNodeWithTag(CATCH_ME_LEVEL_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(CATCH_ME_LEVEL_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true)
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(catchSteps).containsExactly(1)
    }

    @Test
    fun crazySheets_useSheetDraft_confirmOnSelect_discardOnClose() {
        // TSK-501: 시트는 임시 값(crazySheet)을 그리고, 미리보기도 그 값으로 해요. '선택 완료'만 알람에 넣고,
        // X로 닫으면 버려요(미션 시트와 같음).
        val opened = mutableListOf<CrazySheetKind>()
        var confirmed = 0
        var closed = 0
        var previewSpeed: TrickSpeed? = null
        val draft = EditViewModel.newAlarm()
        show(
            EditUiState(
                loading = false,
                draft = draft,
                crazySheet = CrazySheetDraft(CrazySheetKind.CatchMe, 0, trickEnabled = true, trickSpeed = TrickSpeed(100)),
            ),
            EditActions(
                onOpenCrazySheet = { opened += it },
                onConfirmCrazySheet = { confirmed++ },
                onCloseCrazySheet = { closed++ },
                onTrickPreview = { previewSpeed = it },
            ),
        )
        compose.onNodeWithText("캐치미").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        assertThat(opened).containsExactly(CrazySheetKind.CatchMe)
        // 알람 값은 '안 함'(- 흐림)이어도 시트는 임시 값(켜짐, 레벨 5)을 그려서 - 가 켜져 있어요.
        compose.onNodeWithTag(CATCH_ME_LEVEL_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true).assertIsEnabled()
        compose.onNodeWithText("미리보기").performSemanticsAction(SemanticsActions.OnClick)
        assertThat(previewSpeed).isEqualTo(TrickSpeed(100))
        compose.onNodeWithContentDescription(RuntimeEnvironment.getApplication().getString(android.R.string.cancel))
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(closed).isEqualTo(1)
        assertThat(confirmed).isEqualTo(0)
        compose.onNodeWithText("지연 해제").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        assertThat(opened).containsExactly(CrazySheetKind.CatchMe, CrazySheetKind.Zombie).inOrder()
        compose.onNodeWithText("선택 완료").performSemanticsAction(SemanticsActions.OnClick)
        assertThat(confirmed).isEqualTo(1)
        assertThat(closed).isEqualTo(1)
    }

    @Test
    fun crazyModeCard_zombieSheetCounter() {
        val steps = mutableListOf<Int>()
        show(
            EditUiState(loading = false, draft = EditViewModel.newAlarm()),
            EditActions(onReleaseDelayStep = { steps += it }),
        )
        compose.onNodeWithText("지연 해제").performScrollTo().performSemanticsAction(SemanticsActions.OnClick)
        // S1-8A(FB-07): '지연 시간' 한 줄. 꺼져 있으면 '안 함', - 는 흐리고 + 로 켜요(5초).
        compose.onNodeWithText("지연 시간").assertExists()
        compose.onNodeWithText("횟수").assertDoesNotExist()
        compose.onNodeWithTag(ZOMBIE_COUNT_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(ZOMBIE_COUNT_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true)
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(steps).containsExactly(1)
    }

    @Test
    fun escapeRow_hiddenWithoutMissions() {
        show(EditUiState(loading = false, draft = EditViewModel.newAlarm()), EditActions())
        compose.onNodeWithText("미션 포기 사용하기").assertDoesNotExist()
    }

    @Test
    fun escapeRow_withMissions_offOpensHideSheet_andHideTurnsOff() {
        var used: Boolean? = null
        val withMission = EditViewModel.newAlarm().copy(missions = listOf(MissionSetting(MissionType.QuickMath)))
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                EditScreen(
                    state = EditUiState(loading = false, draft = withMission),
                    actions = EditActions(onEscapeUsed = { used = it }),
                    hideEscapeSheet = { _, onHide -> TextButton(onHide) { Text("시트 끄기") } },
                )
            }
        }
        // 12-02 사용자 결정(ISS-117): 끌 때는 바로 끄지 않고 T3-4 확인 시트를 먼저 열어요.
        compose.onNodeWithText("미션 포기 사용하기").performScrollTo().performClick()
        assertThat(used).isNull()
        compose.onNodeWithText("시트 끄기").performClick()
        assertThat(used).isFalse()
    }

    @Test
    fun soundCard_vibrationRow_volumeOpensSheet_andChipsSetGentle() {
        var gentle: Int? = null
        var gentleOff = false
        var vibrate: Boolean? = null
        val draft = EditViewModel.newAlarm().copy(volumePercent = 80, vibrate = true, gentleWake = false)
        show(
            EditUiState(loading = false, draft = draft),
            EditActions(onGentleSeconds = { gentle = it }, onGentle = { gentleOff = !it }, onVibrate = { vibrate = it }),
        )
        // 결정 97, 98, 233(ISS-076): 카드 이름 '알람 사운드', 줄은 알람음, 볼륨, 진동 토글. 볼륨 값에 진동은 없어요.
        compose.onNodeWithText("알람 사운드").assertExists()
        compose.onNodeWithText("알람 화면 배경").assertDoesNotExist()
        compose.onNodeWithText("80%, 진동").assertDoesNotExist()
        compose.onNodeWithText("진동").performScrollTo().performClick()
        assertThat(vibrate).isFalse()
        compose.onNodeWithText("80%").performScrollTo().performClick()
        // 시트 안에는 진동 줄이 없어요.
        compose.onNode(hasText("진동") and hasAnyAncestor(hasTestTag(EDIT_SHEET_TAG))).assertDoesNotExist()
        // 시트 제목 '볼륨'이 줄 이름과 함께 두 곳에 보여요(설명 글은 TSK-285로 뺌).
        assertThat(compose.onAllNodesWithText("볼륨").fetchSemanticsNodes().size).isEqualTo(2)
        compose.onNodeWithText("10초").performClick()
        assertThat(gentle).isEqualTo(10)
        compose.onNode(hasText("안 함") and hasAnyAncestor(hasTestTag(EDIT_SHEET_TAG))).performClick()
        assertThat(gentleOff).isTrue()
    }

    @Test
    fun confirmExit_showsDialog_andLeaveDiscards() {
        var discarded = false
        show(EditUiState(loading = false, confirmExit = true), EditActions(onDiscard = { discarded = true }))
        compose.onNodeWithText("저장하지 않고 나갈까요?").assertExists()
        compose.onNodeWithText("나가기").performClick()
        assertThat(discarded).isTrue()
    }

    @Test
    fun save_callsSave() {
        var saved = false
        show(EditUiState(loading = false), EditActions(onSave = { saved = true }))
        // 저장 버튼은 내용 맨 끝에 있어서 내려야 보여요.
        compose.onNodeWithText("저장").performScrollTo().performClick()
        assertThat(saved).isTrue()
    }

    @Test
    fun slots_openSheet_removeBadgeRemoves_andEmptyOpensPickSheet() {
        val opened = mutableListOf<MissionType>()
        val removed = mutableListOf<MissionType>()
        val missions = listOf(MissionSetting(MissionType.QuickMath), MissionSetting(MissionType.ShakeShake))
        val draft = EditViewModel.newAlarm().copy(missions = missions)
        show(
            EditUiState(loading = false, draft = draft),
            EditActions(onOpenMissionSheet = { opened += it }, onRemoveMission = { removed += it }),
        )
        compose.onNodeWithTag("${MISSION_SLOT_TAG}QuickMath").performClick()
        compose.onNodeWithTag("${MISSION_REMOVE_TAG}ShakeShake").performClick()
        assertThat(opened).containsExactly(MissionType.QuickMath)
        assertThat(removed).containsExactly(MissionType.ShakeShake)
        // 빈 칸 → S1-1 미션 추가 시트. 이미 넣은 미션 줄은 누를 수 없고, 다른 줄은 시트를 닫고 설정 시트를 열어요.
        compose.onNodeWithTag("${MISSION_SLOT_TAG}Empty2").performClick()
        compose.onNodeWithText("미션 추가").assertExists()
        compose.onNodeWithTag("${MISSION_PICK_ROW_TAG}QuickMath").assertIsNotEnabled()
        compose.onNodeWithTag("${MISSION_PICK_ROW_TAG}PopQuiz").assertIsEnabled().performClick()
        assertThat(opened).containsExactly(MissionType.QuickMath, MissionType.PopQuiz).inOrder()
    }

    @Test
    fun missionSheet_showsOnEditScreen_withPreviewInside() {
        var previewed: List<MissionSetting>? = null
        val setting = MissionSetting(MissionType.QuickMath)
        show(
            EditUiState(
                loading = false,
                draft = EditViewModel.newAlarm().copy(missions = listOf(setting)),
                missionSheet = MissionSheet(setting, selected = true),
            ),
            EditActions(onPreview = { previewed = it }),
        )
        // 미리보기는 미션 설정 시트 안에 남아요(결정 88).
        compose.onNodeWithText("미리보기").performClick()
        assertThat(previewed).containsExactly(setting)
    }

    @Test
    fun missionPage_threePicked_showsValues_andFourthStillOpen() {
        val picked = listOf(
            MissionSetting(MissionType.QuickMath, level = 2, count = 4),
            MissionSetting(MissionType.DropWords, level = 1, count = 10, speed = 2),
            MissionSetting(MissionType.ShakeShake, count = 25),
        )
        val opened = mutableListOf<MissionType>()
        show(
            EditUiState(
                loading = false,
                detail = EditDetail.Mission,
                draft = EditViewModel.newAlarm().copy(missions = picked),
            ),
            EditActions(onOpenMissionSheet = { opened += it }),
        )
        compose.onNodeWithText("2단계, 4문제").assertExists()
        compose.onNodeWithText("1단계, 속도 2, 10문제").assertExists()
        compose.onNodeWithText("25번").assertExists()
        compose.onNodeWithTag("${MISSION_CARD_TAG}QuickMath").assertIsSelected().assertIsEnabled()
        // 칸이 4개라(결정 87) 셋을 골라도 남은 하나를 더 고를 수 있어요.
        compose.onNodeWithTag("${MISSION_CARD_TAG}PopQuiz").assertIsEnabled()
        compose.onNodeWithTag("${MISSION_CARD_TAG}QuickMath").performClick()
        assertThat(opened).containsExactly(MissionType.QuickMath)
    }

    @Test
    fun missionPage_noMission_showsDescriptions_andShakeDisabledWithoutSensor() {
        show(EditUiState(loading = false, detail = EditDetail.Mission, shakeAvailable = false))
        compose.onNodeWithText("양옆에서 흘러오는 단어를 따라 써요").assertExists()
        compose.onNodeWithText("다양한 분야의 랜덤 퀴즈").assertExists()
        compose.onNodeWithTag("${MISSION_CARD_TAG}DropWords").assertIsEnabled()
        compose.onNodeWithTag("${MISSION_CARD_TAG}ShakeShake").assertIsNotEnabled()
    }

    @Test
    fun sheet_countersStartAtOne_plusSendsDelta_andSelectConfirms() {
        var confirmed = 0
        var level = 0
        val sheet = MissionSheet(MissionSetting.default(MissionType.DropWords), selected = false)
        show(
            EditUiState(loading = false, detail = EditDetail.Mission, missionSheet = sheet),
            EditActions(onConfirmMission = { confirmed++ }, onMissionLevel = { level += it }),
        )
        // 11-18: 줄 아래 설명 글은 빼고, 머리 아래 예제 영역(스켈레톤 그림)으로 보여 줘요.
        compose.onNodeWithTag(SHEET_EXAMPLE_TAG, useUnmergedTree = true).assertExists()
        compose.onNodeWithText("예: 사과, 나무").assertDoesNotExist()
        // ISS-075(S1-5A): 드럼롤 대신 카운터 세 줄. 처음 값은 모두 1, Drop Words 개수 이름은 '단어 수'예요.
        compose.onNodeWithText("난이도").assertExists()
        compose.onNodeWithText("속도").assertExists()
        compose.onNodeWithText("단어 수").assertExists()
        assertThat(compose.onAllNodesWithContentDescription("1단계", useUnmergedTree = true).fetchSemanticsNodes()).hasSize(2)
        compose.onNodeWithContentDescription("1개").assertExists()
        // 1단계라 - 는 막혀 있고, + 를 누르면 차이(+1)를 보내요.
        compose.onNodeWithTag(SHEET_LEVEL_TAG + VALUE_DEC_SUFFIX, useUnmergedTree = true).assertIsNotEnabled()
        compose.onNodeWithTag(SHEET_LEVEL_TAG + VALUE_INC_SUFFIX, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.onNodeWithText("선택 완료").performClick()
        assertThat(level).isEqualTo(1)
        assertThat(confirmed).isEqualTo(1)
    }

    @Test
    fun sheet_countersShowValues_andSelectedShowsDeselect() {
        var deselected = 0
        var previewed: List<MissionSetting>? = null
        val setting = MissionSetting(MissionType.QuickMath, level = 7, count = 10)
        show(
            EditUiState(
                loading = false,
                detail = EditDetail.Mission,
                draft = EditViewModel.newAlarm().copy(missions = listOf(setting)),
                missionSheet = MissionSheet(setting, selected = true),
            ),
            EditActions(onDeselectMission = { deselected++ }, onPreview = { previewed = it }),
        )
        compose.onNodeWithContentDescription("7단계").assertExists()
        compose.onNodeWithContentDescription("10문제").assertExists()
        compose.onNodeWithTag(SHEET_SPEED_TAG, useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("선택 완료").assertDoesNotExist()
        compose.onNodeWithText("미리보기").performClick()
        compose.onNodeWithText("선택 해제").performClick()
        assertThat(previewed).containsExactly(setting)
        assertThat(deselected).isEqualTo(1)
    }

    /** TSK-284: Pop Quiz 시트 맨 아래 '분야' 줄. 마지막 하나는 빠지지 않고 토스트를 띄워요. */
    @Test
    fun popQuizSheet_categoryRow_countAndLastOneShowsNotice() {
        val picked = mutableListOf<QuizCategory?>()
        val setting = MissionSetting(MissionType.PopQuiz, quizCategories = setOf(QuizCategory.Science))
        show(
            EditUiState(
                loading = false,
                detail = EditDetail.Mission,
                missionSheet = MissionSheet(setting, selected = false),
            ),
            EditActions(onQuizCategory = { picked += it }),
        )
        compose.onNodeWithTag(SHEET_CATEGORY_TAG, useUnmergedTree = true).assertExists()
        compose.onNodeWithText("분야", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("과학 용어").performClick()
        assertThat(picked).isEmpty()
        compose.onNodeWithText("분야를 하나 이상 골라 주세요", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("국사").performClick()
        compose.onNodeWithText("전체").performClick()
        assertThat(picked).containsExactly(QuizCategory.KoreanHistory, null).inOrder()
    }

    @Test
    fun quickMathSheet_hasNoCategoryRow() {
        val sheet = MissionSheet(MissionSetting.default(MissionType.QuickMath), selected = false)
        show(EditUiState(loading = false, detail = EditDetail.Mission, missionSheet = sheet))
        compose.onNodeWithTag(SHEET_CATEGORY_TAG, useUnmergedTree = true).assertDoesNotExist()
    }

    private fun hasStateDescription(value: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)
}
