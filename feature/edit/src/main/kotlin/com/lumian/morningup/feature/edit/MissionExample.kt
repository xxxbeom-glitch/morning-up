@file:Suppress("MagicNumber") // 예제 그림의 자리와 움직임 시각(피그마 Motion Slot 키프레임)이라 이름 붙인 상수로 빼면 더 읽기 어려워요.

package com.lumian.morningup.feature.edit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.theme.MorningLightArea
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.MissionType

/**
 * 미션 설정 시트 예제 영역(결정 87, 11-18 사용자 지시). 피그마 Motion Slot S1-3A(`1515:15868`), S1-4A(`1515:15870`),
 * S1-6A(`1515:15874`), 단어 받기(`1696:8245`)의 자리와 키프레임을 그대로 옮겼어요(ISS-122, 123).
 * 문제와 단어는 그 단계의 예시(edit_mission_examples_*)라 단계를 바꾸면 예제도 바뀌어요.
 * '애니메이션 줄이기'가 켜져 있으면 답을 넣은 뒤 모습으로 멈춰요.
 */
@Composable
internal fun MissionExample(type: MissionType, level: Int, speed: Int, count: Int, modifier: Modifier = Modifier) {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        val still = MorningTheme.reduceMotion
        val cycle = when (type) {
            // 피그마 Motion Slot 길이(TSK-437): 빠른 계산 3.2초(1515:15868), 깜짝 퀴즈 3.2초(1515:15874), 흔들기 3.6초(1515:15870).
            MissionType.QuickMath -> 3_200
            MissionType.PopQuiz -> 3_200
            // 속도 1~4: 한 바퀴 5초(시안 D80), 3.7초, 2.7초, 2초. 빨라지면 단어가 같은 길을 더 짧게 흘러요.
            MissionType.DropWords -> listOf(5_000, 3_700, 2_700, 2_000)[(speed - 1).coerceIn(0, 3)]
            MissionType.ShakeShake -> 3_600
        }
        // 멈춤이면 답을 넣은 뒤 모습이에요. Flow Words는 첫 단어를 다 쓴 1.45초 모습이에요.
        val rest = if (type == MissionType.DropWords) 0.29f else 0.85f
        val t by key(type, cycle) { loop(cycle, still, rest = rest) }
        // 피그마 'example box': 처음 0.25초 EASE_OUT으로 나타나고 마지막 0.3초 EASE_IN으로 사라져요.
        // 단어 받기(`1696:8246`)는 0~5%(0.25초) EASE_OUT으로 나타나기만 하고 끝까지 1로 남아요(ISS-123).
        val slotSeconds = when (type) {
            MissionType.ShakeShake -> 3.6f
            MissionType.DropWords -> FLOW_CYCLE_SECONDS
            else -> 3.2f
        }
        val now = t * slotSeconds
        // 단어 받기는 시트를 처음 열 때만 0.25초 EASE_OUT으로 나타나요. 5초 한 바퀴가 다시 돌 때는 칸이 깜빡이지 않아요(ISS-123, 12-02 사용자 결정).
        val firstShow = remember { Animatable(if (still) 1f else 0f) }
        LaunchedEffect(Unit) { firstShow.animateTo(1f, tween(250, easing = FigmaEaseOut)) }
        val boxAlpha = when {
            still -> 1f
            type == MissionType.DropWords -> firstShow.value
            now < 0.25f -> FigmaEaseOut.transform(now / 0.25f)
            now > slotSeconds - 0.3f -> 1f - FigmaEaseIn.transform((now - (slotSeconds - 0.3f)) / 0.3f)
            else -> 1f
        }
        Box(modifier.graphicsLayer { alpha = boxAlpha.coerceIn(0f, 1f) }) {
            when (type) {
                MissionType.QuickMath -> QuickMathExample(now, level)
                MissionType.PopQuiz -> PopQuizExample(now, level)
                MissionType.DropWords -> DropWordsExample(now, level)
                MissionType.ShakeShake -> ShakeExample(now, count)
            }
        }
    }
}

/** 0에서 1로 되풀이하는 시간. 멈춤이면 [rest]에 머물러요. */
@Composable
private fun loop(millis: Int, still: Boolean, rest: Float): State<Float> {
    if (still) return remember(rest) { mutableFloatStateOf(rest) }
    val transition = rememberInfiniteTransition(label = "missionExample")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(millis, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
}

/** 피그마 키프레임 이징: 기본(0.5, 0, 0.5, 1), EASE_OUT, EASE_IN, EASE_IN_AND_OUT, EASE_OUT_BACK. */
private val FigmaEase = CubicBezierEasing(0.5f, 0f, 0.5f, 1f)
private val FigmaEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val FigmaEaseIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val FigmaEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val FigmaEaseOutBack = CubicBezierEasing(0.45f, 1.45f, 0.8f, 1f)

/** [now]초가 [from]~[to] 사이 어디인지(0~1)를 [easing]으로. */
private fun span(now: Float, from: Float, to: Float, easing: Easing = FigmaEase): Float =
    easing.transform(((now - from) / (to - from)).coerceIn(0f, 1f))

/** 키프레임 (초, 값) 목록 사이를 칸마다 [easing]으로 이어요. 처음 앞, 끝 뒤는 그 값 그대로예요. */
private fun keyframes(now: Float, frames: List<Pair<Float, Float>>, easing: (Int) -> Easing = { FigmaEase }): Float {
    if (now <= frames.first().first) return frames.first().second
    for (i in 1 until frames.size) {
        val (t0, v0) = frames[i - 1]
        val (t1, v1) = frames[i]
        if (now <= t1) return v0 + (v1 - v0) * span(now, t0, t1, easing(i))
    }
    return frames.last().second
}

private fun example(list: Array<String>, level: Int): String =
    list.getOrElse(level - 1) { list.first() }.removePrefix("예: ")

/** Quick Math 예시 문제의 답(edit_mission_examples_quick_math 순서). */
private val MathAnswers = listOf("12", "85", "168", "226", "988", "1445", "8051")

/** 예제 답 칸(피그마 '예제 답' 160x48, 모서리 12, 글자와 커서 사이 2). */
private val AnswerWidth = 160.dp
private val AnswerHeight = 48.dp
private val AnswerRadius = MorningDimens.radiusTile
private val CaretWidth = 2.dp
private val CaretGap = MorningDimens.space2

/** 예제 글자(피그마 S1-3A, S1-4A, S1-6A, `Example` 글자 스타일). 줄 높이 AUTO는 글꼴 기본값이에요. */
private object ExampleText {
    /** 빠른 계산 문제 ExtraBold 32/40(`I1515:23310;1507:27`). 긴 식은 칸에 맞게 24로 줄여요. */
    @Composable
    fun problem(long: Boolean): TextStyle = MorningTheme.typography.missionProblem.copy(
        fontSize = if (long) 24.sp else 32.sp,
        lineHeight = if (long) 32.sp else 40.sp,
    )

    /** 빠른 계산 답 ExtraBold 24 AUTO(`I1515:23310;1507:29`). */
    val mathAnswer: TextStyle
        @Composable get() = MorningTheme.typography.missionProblem.copy(
            fontSize = 24.sp,
            lineHeight = TextUnit.Unspecified,
        )

    /** `Example/Answer` ExtraBold 22 AUTO(`1696:8251`). */
    val answer: TextStyle
        @Composable get() = MorningTheme.typography.missionProblem.copy(
            fontSize = 22.sp,
            lineHeight = TextUnit.Unspecified,
        )

    /** 퀴즈 문제 ExtraBold 22 AUTO(`1290:29292`). */
    val question: TextStyle
        @Composable get() = answer

    /** 퀴즈 보기 Bold 15 AUTO(`1290:29295`). */
    val option: TextStyle
        @Composable get() = MorningTheme.typography.missionWord.copy(
            fontSize = 15.sp,
            lineHeight = TextUnit.Unspecified,
        )

    /** `Example/Word` Bold 18 AUTO, 자간 0(`1696:8248`). */
    val word: TextStyle
        @Composable get() = MorningTheme.typography.missionWord.copy(
            fontSize = 18.sp,
            lineHeight = TextUnit.Unspecified,
        )

    /** 흔들기 횟수 ExtraBold 20 AUTO(`I1515:23319;1507:79`). */
    val count: TextStyle
        @Composable get() = MorningTheme.typography.missionProblem.copy(
            fontSize = 20.sp,
            lineHeight = TextUnit.Unspecified,
        )
}

/**
 * S1-3A 빠른 계산(3.2초): 커서가 0.2~0.25에 꺼졌다 0.45~0.5에 다시 켜지고(깜빡임), 답이 0.6초부터 1.1초까지 한 글자씩
 * 들어가요. 1.5~1.55에 커서가 꺼지고 1.55초에 정답 체크가 0.6→1 EASE_OUT_BACK으로 튀어나와요. 누름 표시는 없어요.
 */
@Composable
private fun QuickMathExample(now: Float, level: Int) {
    val colors = MorningTheme.colors
    val problem = example(stringArrayResource(R.array.edit_mission_examples_quick_math), level)
    val answer = MathAnswers.getOrElse(level - 1) { MathAnswers.first() }
    val typed = typedCount(now, answer.length, first = 0.6f, last = 1.1f)
    val caretAlpha = keyframes(now, listOf(0.2f to 1f, 0.25f to 0f, 0.45f to 0f, 0.5f to 1f, 1.5f to 1f, 1.55f to 0f))
    val checkAlpha = span(now, 1.55f, 1.75f, FigmaEaseOut)
    val checkScale = 0.6f + 0.4f * span(now, 1.55f, 1.85f, FigmaEaseOutBack)
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "$problem =",
            style = ExampleText.problem(long = problem.length > LONG_PROBLEM),
            color = colors.textPrimary,
            maxLines = 1,
        )
        Spacer(Modifier.height(MorningDimens.space12))
        AnswerBox(
            text = answer.take(typed),
            style = ExampleText.mathAnswer,
            caretHeight = 24.dp,
            caretAlpha = caretAlpha,
        ) {
            Icon(
                Lucide.Check,
                contentDescription = null,
                tint = colors.primaryDefault,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = MorningDimens.space12)
                    .size(MorningDimens.iconMd)
                    .graphicsLayer {
                        alpha = checkAlpha
                        scaleX = checkScale
                        scaleY = checkScale
                    },
            )
        }
    }
}

/** 칸에 32로 다 안 들어가는 식의 길이(4단계 '(24 × 7) + 58'부터). */
private const val LONG_PROBLEM = 12

/** [first]초에 첫 글자, [last]초에 마지막 글자가 들어가도록 고르게 나눈 글자 수(각 글자는 0.05초에 나타나요). */
private fun typedCount(now: Float, length: Int, first: Float, last: Float): Int {
    if (now < first + TYPE_STEP_SECONDS / 2) return 0
    if (length <= 1) return length
    val step = (last - first) / (length - 1)
    return (((now - first - TYPE_STEP_SECONDS / 2) / step).toInt() + 1).coerceAtMost(length)
}

private const val TYPE_STEP_SECONDS = 0.05f

/** 예제 답 칸: 흰 160x48, 가운데 글자와 파란 커서(사이 2). [extra]는 칸 위에 얹는 것(정답 체크). */
@Composable
private fun AnswerBox(
    text: String,
    style: TextStyle,
    caretHeight: Dp,
    caretAlpha: Float,
    textAlpha: Float = 1f,
    extra: @Composable BoxScope.() -> Unit = {},
) {
    val colors = MorningTheme.colors
    Box(
        modifier = Modifier
            .size(AnswerWidth, AnswerHeight)
            .background(colors.surfaceCard, RoundedCornerShape(AnswerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    style = style,
                    color = colors.textPrimary,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer { alpha = textAlpha },
                )
                Spacer(Modifier.width(CaretGap))
            }
            Box(
                Modifier
                    .size(CaretWidth, caretHeight)
                    .graphicsLayer { alpha = caretAlpha }
                    .background(colors.primaryDefault),
            )
        }
        extra()
    }
}

/** 퀴즈 보기 안쪽 여백(피그마 위아래 10, 좌우 16, `1290:29295`). */
private val OptionPaddingV = MorningDimens.space10
private val OptionPaddingH = MorningDimens.space16
private val TapDotSize = 32.dp

/**
 * S1-6A 깜짝 퀴즈(3.2초): 문제 아래 보기 두 개(정답과 다른 보기 하나). 탭 점(text/primary 20%, 32)이 0.95초에
 * 오른쪽 아래(+20, +36)에서 나타나 1.3초까지 정답 보기 가운데로 EASE_OUT으로 오고, 1.35~1.7에 0.8배로 눌렸다
 * 돌아오며 1.65~1.9에 사라져요. 정답 보기는 1.4~1.55에 고른 모습(primary/subtle 칠, primary/text 글)이 돼요.
 */
@Composable
private fun PopQuizExample(now: Float, level: Int) {
    val colors = MorningTheme.colors
    val question = example(stringArrayResource(R.array.edit_mission_examples_pop_quiz), level)
    val options = example(stringArrayResource(R.array.edit_mission_example_quiz_options), level).split("|")
    // 정답 자리는 단계마다 왼쪽, 오른쪽을 번갈아요.
    val answerAt = (level - 1) % 2
    val shown = listOf(
        options.getOrElse(1) {
            options.first()
        },
    ).toMutableList().apply { add(answerAt, options.first()) }
    val chosen = span(now, 1.4f, 1.55f, FigmaEaseOut)
    val tapAlpha = keyframes(now, listOf(0.95f to 0f, 1.1f to 0.2f, 1.65f to 0.2f, 1.9f to 0f))
    val tapMove = 1f - span(now, 0.95f, 1.3f, FigmaEaseOut)
    val tapScale = keyframes(now, listOf(1.35f to 1f, 1.45f to 0.8f, 1.7f to 1f))
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = MorningDimens.space16),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = question,
            style = ExampleText.question,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(MorningDimens.space12))
        Row(horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8)) {
            shown.forEachIndexed { index, option ->
                val right = index == answerAt
                Box(contentAlignment = Alignment.Center) {
                    QuizOption(option, fill = colors.surfaceCard, color = colors.textSecondary)
                    if (right) {
                        QuizOption(
                            option,
                            fill = colors.primarySubtle,
                            color = colors.primaryText,
                            modifier = Modifier.graphicsLayer { alpha = chosen },
                        )
                        Box(
                            Modifier
                                .graphicsLayer {
                                    translationX = 20.dp.toPx() * tapMove
                                    translationY = 36.dp.toPx() * tapMove
                                    scaleX = tapScale
                                    scaleY = tapScale
                                    alpha = tapAlpha
                                }
                                .size(TapDotSize)
                                .background(colors.textPrimary, CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizOption(text: String, fill: Color, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = ExampleText.option,
        color = color,
        maxLines = 1,
        modifier = modifier
            .background(fill, RoundedCornerShape(MorningDimens.radiusTile))
            .padding(horizontal = OptionPaddingH, vertical = OptionPaddingV),
    )
}

/** Flow Words 예제 한 바퀴(속도 1 기준 5초, 피그마 `1696:8245`)를 초로 나눈 때. */
private const val FLOW_CYCLE_SECONDS = 5f
private const val FLOW_POP_AT = 1.5f
private const val FLOW_POP_END = 1.8f
private const val FLOW_SECOND_AT = 2.0f

/** 단어가 흐르는 빠르기(초당 45, 결정 D80 시안). */
private val FlowSpeedPerSecond = 45.dp

/** 흐르는 칸(피그마 '흐르는 단어' y 6, 높이 98)과 두 줄 자리(y 27, 50), 답 칸 위 간격 6. */
private val FlowTop = MorningDimens.space6
private val FlowHeight = 98.dp
private val FlowFirstLane = 27.dp
private val FlowSecondLane = 50.dp
private val FlowAnswerGap = MorningDimens.space6

/**
 * M1 Flow Words 예제(결정 D80, 시안 TSK-422 `1696:8245`). 배경 없는 칸에서 단어가 한 번에 하나씩 일정한 속도로
 * 가로로 흘러요. 첫 단어는 왼쪽 끝에서 들어와 1.1초에 첫 글자, 1.4초에 마지막 글자가 써지고, 1.5초에 1.4배로 커지며
 * 흐려지면서(EASE_OUT) 1.8초까지 계속 흘러가요. 입력칸 글자는 1.9~2.0에 지워져요. 2.0초에 둘째 단어가 오른쪽 끝에서 들어와요.
 */
@Composable
private fun DropWordsExample(now: Float, level: Int) {
    val colors = MorningTheme.colors
    val words = example(stringArrayResource(R.array.edit_mission_example_drop_words), level).split("|")
    val first = words.first()
    val second = words.getOrElse(1) { first }
    val typed = if (now >= 2.0f) 0 else typedCount(now, first.length, first = 1.1f, last = 1.4f)
    val typedAlpha = 1f - span(now, 1.9f, 2.0f)
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(FlowTop))
        BoxWithConstraints(Modifier.height(FlowHeight).fillMaxWidth().clipToBounds()) {
            if (now < FLOW_POP_END) {
                val pop = span(now, FLOW_POP_AT, FLOW_POP_END, FigmaEaseOut)
                FlowWord(
                    text = first,
                    color = colors.textPrimary,
                    fromLeft = true,
                    travelled = FlowSpeedPerSecond * now,
                    top = FlowFirstLane,
                    scale = 1f + 0.4f * pop,
                    alpha = 1f - pop,
                )
            }
            if (now >= FLOW_SECOND_AT) {
                FlowWord(
                    text = second,
                    color = colors.textSecondary,
                    fromLeft = false,
                    travelled = FlowSpeedPerSecond * (now - FLOW_SECOND_AT),
                    top = FlowSecondLane,
                )
            }
        }
        Spacer(Modifier.height(FlowAnswerGap))
        AnswerBox(
            text = first.take(typed),
            style = ExampleText.answer,
            caretHeight = 22.dp,
            caretAlpha = 1f,
            textAlpha = typedAlpha,
        )
    }
}

/** 칸 왼쪽(또는 오른쪽) 끝 밖에서 들어와 [travelled]만큼 흐른 단어. */
@Composable
private fun FlowWord(
    text: String,
    color: Color,
    fromLeft: Boolean,
    travelled: Dp,
    top: Dp,
    scale: Float = 1f,
    alpha: Float = 1f,
) {
    Text(
        text = text,
        style = ExampleText.word,
        color = color,
        maxLines = 1,
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                val moved = travelled.roundToPx()
                val x = if (fromLeft) -placeable.width + moved else constraints.maxWidth - moved
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place(x, top.roundToPx())
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            },
    )
}

/** 피그마 '흔들리는 폰' 200x140(위 32), 폰 60x104(모서리 14, 선 3), 화면 44x72(모서리 6), 버튼 8, 잔상 ±14°, 흔들림 선 17x44. */
private val ShakeSceneTop = MorningDimens.space32
private val ShakeSceneWidth = 200.dp
private val ShakeSceneHeight = 140.dp
private val PhoneWidth = 60.dp
private val PhoneHeight = 104.dp
private val PhoneRadius = 14.dp
private val PhoneStroke = 3.dp
private val ScreenWidth = 44.dp
private val ScreenHeight = 72.dp
private val ScreenRadius = 6.dp
private val PhoneButton = 8.dp
private const val AFTERIMAGE_DEGREES = 14f
private val ShakeLineWidth = 17.dp
private val ShakeLineHeight = 44.dp
private val ShakeLineLeftX = 14.dp
private val ShakeLineRightX = 170.dp
private val ShakeLineY = 52.dp

/** 피그마 S1-4A 예제 `1515:15870`의 '예제 횟수' y 184(위치). */
private val ShakeCountTop = 184.dp

/**
 * S1-4A 흔들기(3.6초): 0.4~1.6초에 폰이 좌우 ±10으로 0.15초마다 흔들리고(EASE_IN_AND_OUT), 그동안 ±14° 잔상(25%)과
 * 양옆 흔들림 선이 보여요. 1.7~1.8에 횟수가 '0 / n'에서 'n / n'(primary)으로 바뀌며 0.8→1 EASE_OUT_BACK으로 커져요.
 */
@Composable
private fun ShakeExample(now: Float, count: Int) {
    val colors = MorningTheme.colors
    val shakeX = keyframes(
        now,
        listOf(
            0.4f to 0f, 0.55f to -10f, 0.7f to 10f, 0.85f to -10f, 1f to 10f,
            1.15f to -10f, 1.3f to 10f, 1.45f to -10f, 1.6f to 0f,
        ),
    ) { index -> if (index == 8) FigmaEaseOut else FigmaEaseInOut }
    val ghost = keyframes(now, listOf(0.4f to 0f, 0.55f to 1f, 1.45f to 1f, 1.65f to 0f))
    val doneAlpha = span(now, 1.7f, 1.8f)
    val doneScale = 0.8f + 0.2f * span(now, 1.7f, 2.0f, FigmaEaseOutBack)
    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = ShakeSceneTop)
                .size(ShakeSceneWidth, ShakeSceneHeight),
            contentAlignment = Alignment.Center,
        ) {
            // 피그마 회전 +14°(반시계)는 Compose rotationZ -14예요.
            ExamplePhone(
                Modifier.graphicsLayer {
                    rotationZ = -AFTERIMAGE_DEGREES
                    alpha = ghost * GHOST_ALPHA
                },
            )
            ExamplePhone(
                Modifier.graphicsLayer {
                    rotationZ = AFTERIMAGE_DEGREES
                    alpha = ghost * GHOST_ALPHA
                },
            )
            ExamplePhone(Modifier.graphicsLayer { translationX = shakeX.dp.toPx() })
            ShakeLines(
                left = true,
                color = colors.primaryDefault,
                modifier = Modifier.align(Alignment.TopStart).offset(x = ShakeLineLeftX, y = ShakeLineY).graphicsLayer {
                    alpha =
                        ghost
                },
            )
            ShakeLines(
                left = false,
                color = colors.primaryDefault,
                modifier = Modifier.align(
                    Alignment.TopStart,
                ).offset(x = ShakeLineRightX, y = ShakeLineY).graphicsLayer {
                    alpha =
                        ghost
                },
            )
        }
        Box(Modifier.align(Alignment.TopCenter).padding(top = ShakeCountTop), contentAlignment = Alignment.Center) {
            Text(
                text = "0 / $count",
                style = ExampleText.count,
                color = colors.textPrimary,
                modifier = Modifier.graphicsLayer { alpha = 1f - doneAlpha },
            )
            Text(
                text = "$count / $count",
                style = ExampleText.count,
                color = colors.primaryDefault,
                modifier = Modifier.graphicsLayer {
                    alpha = doneAlpha
                    scaleX = doneScale
                    scaleY = doneScale
                },
            )
        }
    }
}

private const val GHOST_ALPHA = 0.25f

/** 예제 폰 그림: 흰 몸통에 text/primary 선 3, 안 화면 primary/subtle, 아래 버튼. */
@Composable
private fun ExamplePhone(modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    val body = RoundedCornerShape(PhoneRadius)
    Box(
        modifier = modifier
            .size(PhoneWidth, PhoneHeight)
            .background(colors.surfaceCard, body)
            .border(PhoneStroke, colors.textPrimary, body),
    ) {
        Box(
            Modifier
                .offset(x = 8.dp, y = 12.dp)
                .size(ScreenWidth, ScreenHeight)
                .background(colors.primarySubtle, RoundedCornerShape(ScreenRadius)),
        )
        Box(
            Modifier
                .offset(x = 26.dp, y = 89.dp)
                .size(PhoneButton)
                .background(colors.textPrimary, CircleShape),
        )
    }
}

/** 흔들림 선 두 줄(피그마 벡터 17x44 경로 그대로, 선 3 둥근 끝). */
@Composable
private fun ShakeLines(left: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(ShakeLineWidth, ShakeLineHeight)) {
        val u = size.width / 17f
        fun p(x: Float, y: Float) = Offset((if (left) x else 17f - x) * u, y * u)
        val path = Path().apply {
            val a = p(17f, 6f)
            moveTo(a.x, a.y)
            val c1 = p(10.333f, 16.667f)
            val c2 = p(10.333f, 27.333f)
            val e1 = p(17f, 38f)
            cubicTo(c1.x, c1.y, c2.x, c2.y, e1.x, e1.y)
            val b = p(7f, 0f)
            moveTo(b.x, b.y)
            val d1 = p(-2.333f, 14.667f)
            val d2 = p(-2.333f, 29.333f)
            val e2 = p(7f, 44f)
            cubicTo(d1.x, d1.y, d2.x, d2.y, e2.x, e2.y)
        }
        drawPath(path, color, style = Stroke(width = PhoneStroke.toPx(), cap = StrokeCap.Round))
    }
}
