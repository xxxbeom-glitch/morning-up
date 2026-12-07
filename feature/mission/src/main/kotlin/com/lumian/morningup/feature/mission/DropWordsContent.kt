package com.lumian.morningup.feature.mission

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Delete
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.FixedFontScale
import com.lumian.morningup.core.designsystem.theme.MissionColors
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.mission.DropKeypadLayout
import com.lumian.morningup.core.model.mission.DropWordsSpeed
import com.lumian.morningup.core.model.mission.FallingWord
import com.lumian.morningup.feature.mission.play.FeedbackKind
import com.lumian.morningup.feature.mission.play.MissionPlay
import kotlin.math.roundToInt

/** 이름표(테스트용). 음절 키는 `"$DROP_KEY_TAG$index"`. */
const val DROP_KEY_TAG = "dropKey"
const val DROP_DELETE_TAG = "dropDelete"
const val DROP_INPUT_TAG = "dropInput"
const val DROP_FIELD_TAG = "dropField"
const val DROP_PROGRESS_TAG = "dropProgress"

/** 피그마 M1 play area `372:7154`: 막대 아래 28 띄워 둬요. */
private val FieldTopGap = MorningDimens.space28

/** 단어 4줄의 위아래 여백(피그마 단어 y 28, 칸 높이 284에서 마지막 줄 아래 28). */
private val FieldRowInset = MorningDimens.space28

/** 키패드 영역 높이는 5x4(키 56, 간격 8, 피그마 `364:7163` 248, ISS-110)예요. 칸이 늘면 키가 작아져요(11-20 사용자 지시). */
private val KeypadAreaHeight = MissionKeyHeight * 4 + MorningDimens.space8 * 3

/** 키 간격, 글자 크기(sp). 4열, 5열은 8, 24, 6열은 8, 22(mission-levels 키패드 표, 결정 D79 피그마 4x4, 5x4 장). */
private data class KeyLook(val gap: Dp, val fontSp: Int)

private val KeyLookWide = KeyLook(MorningDimens.space8, 24)
private val KeyLookNarrow = KeyLook(MorningDimens.space8, 22)
private const val NARROW_COLUMNS = 6
private const val FOUR_COLUMNS = 4

private fun keyLook(columns: Int): KeyLook = if (columns >= NARROW_COLUMNS) KeyLookNarrow else KeyLookWide

/** 맞힌 단어는 1.2배로 커지며 사라져요. */
private const val POP_SCALE = 1.2f

/**
 * M1 Drop Words 내용(피그마 M1 `363:7432`). 배경 없는 화면 폭 칸에서 단어가 좌우 끝으로 가로로 흘러가고(넘치는 부분은
 * 잘라요), 그 아래 입력칸, 음절 키패드(단계별 4x4, 5x4, 6x4, 지우기 포함)예요. 확인 키는 없어요. 단어를 다 치면 바로 맞혀요.
 */
@Composable
internal fun ColumnScope.DropWordsContent(
    play: MissionPlay.Drop,
    nowMillis: Long,
    onKey: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val game = play.game
    val view = LocalView.current
    val feedback = play.feedback
    LaunchedEffect(feedback?.id) {
        when (feedback?.kind) {
            FeedbackKind.Correct, FeedbackKind.Finished -> view.perform(MorningHaptic.Confirm)
            // 결정 93: 큰 표시 없이 입력 칸 테두리와 글자만 빨개지고, 약 1초 뒤 칸이 비워져요.
            FeedbackKind.Wrong -> view.perform(MorningHaptic.Reject)
            null -> Unit
        }
    }
    Spacer(Modifier.height(FieldTopGap))
    BoxWithConstraints(
        modifier = Modifier
            .weight(1f)
            .fullBleed(MorningDimens.space20)
            .clipToBounds()
            .testTag(DROP_FIELD_TAG),
    ) {
        val width = maxWidth.value
        val rowStep = (maxHeight - FieldRowInset * 2 - WordHeight).value / (DropWordsSpeed.LANES - 1)
        game.words.forEach { word ->
            key(word.id) {
                FlowingWordText(
                    word = word,
                    progress = word.progress(nowMillis, game.fallMillis),
                    width = width,
                    rowStep = rowStep,
                )
            }
        }
        val popped = feedback?.word?.takeIf { feedback.kind != FeedbackKind.Wrong }
        if (popped != null) {
            key(feedback.id) {
                PoppedWord(
                    word = popped,
                    progress = popped.progress(nowMillis, game.fallMillis),
                    width = width,
                    rowStep = rowStep,
                )
            }
        }
    }
    // 맞힌 수 '3 / 5'(TSK-463 11번, 12-04 메모). 흐르는 칸과 입력 칸 사이 16 안에 넣어요: 위 8, 라벨 16, 아래 16(12-05 사용자 4→12, 시연 피드백 FB-11에서 16).
    // 피그마 시안이 없어 기존 토큰만 써요: Caption/Strong(12/16), 미션 화면 상태 글자색(흰 70%), 숫자 고정폭.
    Spacer(Modifier.height(MorningDimens.space8))
    Text(
        text = stringResource(R.string.mission_drop_progress, game.correct, game.target),
        style = MorningTheme.typography.captionStrong.copy(fontFeatureSettings = "tnum"),
        color = MissionColors.TextStatus,
        maxLines = 1,
        modifier = Modifier.align(Alignment.CenterHorizontally).testTag(DROP_PROGRESS_TAG),
    )
    Spacer(Modifier.height(MorningDimens.space16))
    MissionInputField(
        value = play.wrongInput ?: game.input,
        wrong = play.holding,
        tag = DROP_INPUT_TAG,
        placeholder = stringResource(R.string.mission_drop_placeholder),
        modifier = Modifier.align(Alignment.CenterHorizontally),
    )
    // ISS-207: 피그마 M1 `1591:13017` 입력칸(y 399, 56) 아래 19에 키패드(y 474). 토큰 20으로 맞춰요(1 차이는 맞음 범위).
    Spacer(Modifier.height(MorningDimens.space20))
    SyllableKeys(
        keypad = game.keypad,
        layout = DropKeypadLayout.of(game.level),
        onKey = onKey,
        onDelete = onDelete,
    )
    Spacer(Modifier.height(MorningDimens.space24))
}

/** 피그마 단어 한 줄 높이 28. */
private val WordHeight = 28.dp

/**
 * 부모의 좌우 여백([inset])을 넘어 화면 폭 끝까지 펴요(피그마 play area x 0, 폭 360). 단어가 화면 끝에서 들어오고 나가게 해요.
 */
private fun Modifier.fullBleed(inset: Dp): Modifier = layout { measurable, constraints ->
    val extra = (inset * 2).roundToPx()
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

/** 단어 하나. 박스 없이 글자만 자기 줄에서 가로로 흘러가요. */
@Composable
private fun FlowingWordText(word: FallingWord, progress: Float, width: Float, rowStep: Float) {
    Text(
        text = word.text,
        style = MissionText.word,
        maxLines = 1,
        softWrap = false,
        color = MissionColors.Text,
        modifier = Modifier.placeWord(word, progress, width, rowStep),
    )
}

@Composable
private fun PoppedWord(word: FallingWord, progress: Float, width: Float, rowStep: Float) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, MorningMotion.effects(MorningMotion.EffectsDefault)) }
    Text(
        text = word.text,
        style = MissionText.word,
        maxLines = 1,
        softWrap = false,
        color = MissionColors.Text,
        modifier = Modifier
            .placeWord(word, progress, width, rowStep)
            .graphicsLayer {
                val scale = 1f + (POP_SCALE - 1f) * anim.value
                scaleX = scale
                scaleY = scale
                alpha = 1f - anim.value
            },
    )
}

/**
 * 칸 안 자리([width], [rowStep]은 dp 값). 줄은 위아래 28 여백 안에 4줄을 고르게 놓고, 가로는 [progress] 0에서 들어오는 끝
 * 바로 밖(글자 전체가 칸 밖), 1에서 반대쪽 끝 바로 밖이에요.
 */
private fun Modifier.placeWord(word: FallingWord, progress: Float, width: Float, rowStep: Float): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        val fieldWidth = width.dp.toPx()
        val travel = fieldWidth + placeable.width
        val left = if (word.fromLeft) -placeable.width + travel * progress else fieldWidth - travel * progress
        val rowTop = FieldRowInset.toPx() + rowStep.dp.toPx() * word.lane
        val y = rowTop + (WordHeight.toPx() - placeable.height) / 2f
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(left.roundToInt(), y.roundToInt())
        }
    }

/**
 * 음절 키(단계별 4x4, 5x4, 6x4). 오른쪽 아래는 지우기(늘 그 자리). 쓴 음절도 흐리게 바꾸지 않아요.
 * 영역 높이는 5x4와 같고, 칸이 늘면 키와 간격, 글자가 작아져요.
 */
@Composable
private fun SyllableKeys(
    keypad: List<String>,
    layout: DropKeypadLayout,
    onKey: (String) -> Unit,
    onDelete: () -> Unit,
) {
    FixedFontScale { SyllableRows(keypad, layout, onKey, onDelete) }
}

@Composable
private fun SyllableRows(
    keypad: List<String>,
    layout: DropKeypadLayout,
    onKey: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val cells: List<String?> = keypad.take(layout.size) + listOf<String?>(null)
    val deleteLabel = stringResource(R.string.mission_math_delete)
    val look = keyLook(layout.columns)
    val keyHeight = (KeypadAreaHeight - look.gap * (layout.rows - 1)) / layout.rows
    val keyText = MissionText.key.copy(fontSize = look.fontSp.sp)
    // ISS-207: 피그마 4x4(`1591:13017`) 키는 72.5(줄 314)예요. 4열은 양옆 3씩 좁혀 같은 폭으로 둬요.
    val inset = if (layout.columns == FOUR_COLUMNS) MorningDimens.space6 / 2 else 0.dp
    Column(
        modifier = Modifier.padding(horizontal = inset),
        verticalArrangement = Arrangement.spacedBy(look.gap),
    ) {
        cells.chunked(layout.columns).forEachIndexed { row, rowCells ->
            Row(horizontalArrangement = Arrangement.spacedBy(look.gap)) {
                rowCells.forEachIndexed { column, syllable ->
                    val index = row * layout.columns + column
                    if (syllable == null) {
                        MissionKeyBox(
                            description = deleteLabel,
                            onClick = onDelete,
                            rest = MissionColors.FillWeak,
                            pressedFill = MissionColors.KeyDeletePressed,
                            height = keyHeight,
                            radius = MissionKeyRadius,
                            modifier = Modifier.weight(1f).testTag(DROP_DELETE_TAG),
                        ) {
                            Icon(
                                imageVector = Lucide.Delete,
                                contentDescription = null,
                                tint = MissionColors.Text,
                                // 피그마 Mission Key 지우기 아이콘 `icon/lg` 24(`373:7599`, ISS-120).
                                modifier = Modifier.size(MorningDimens.iconLg),
                            )
                        }
                    } else {
                        MissionKeyBox(
                            description = syllable,
                            onClick = { onKey(syllable) },
                            height = keyHeight,
                            radius = MissionKeyRadius,
                            modifier = Modifier.weight(1f).testTag("$DROP_KEY_TAG$index"),
                        ) {
                            Text(text = syllable, style = keyText, color = MissionColors.Text)
                        }
                    }
                }
            }
        }
    }
}
