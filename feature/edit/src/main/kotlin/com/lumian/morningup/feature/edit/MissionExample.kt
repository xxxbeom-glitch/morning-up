@file:Suppress("MagicNumber") // 예제 그림의 자리와 움직임 비율이라 이름 붙인 상수로 빼면 더 읽기 어려워요.

package com.lumian.morningup.feature.edit

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Smartphone
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.MissionType
import kotlin.math.PI
import kotlin.math.sin

/**
 * 미션 설정 시트 예제 영역(결정 87, 11-18 사용자 지시). 실제 미션 화면을 단순하게 줄인 그림으로,
 * 무슨 게임인지 알 수 있게 진짜 문제, 단어, 보기를 넣고 푸는 모습을 짧게 되풀이해요.
 * 문제와 단어는 그 단계의 예시(edit_mission_examples_*)라 단계를 바꾸면 예제도 바뀌어요.
 * '애니메이션 줄이기'가 켜져 있으면 답을 넣은 뒤 모습으로 멈춰요.
 */
@Composable
internal fun MissionExample(type: MissionType, level: Int, speed: Int, count: Int, modifier: Modifier = Modifier) {
    val still = MorningTheme.reduceMotion
    val cycle = when (type) {
        // 피그마 Motion Slot 길이(TSK-437): 빠른 계산 3.2초(1515:15868), 깜짝 퀴즈 3.2초(1515:15874), 흔들기 3.6초(1515:15870).
        MissionType.QuickMath -> 3_200
        MissionType.PopQuiz -> 3_200
        // 속도 1~4: 한 바퀴 5초(시안 D80), 3.7초, 2.7초, 2초. 빨라지면 단어가 같은 길을 더 짧게 흘러요.
        MissionType.DropWords -> listOf(5_000, 3_700, 2_700, 2_000)[(speed - 1).coerceIn(0, 3)]
        MissionType.ShakeShake -> 3_600
    }
    // 단계나 속도가 바뀌면 처음부터 새 빠르기로 다시 돌려요.
    // 멈춤이면 답을 넣은 뒤 모습이에요. Flow Words는 첫 단어를 다 쓴 1.2초 모습이에요.
    val rest = if (type == MissionType.DropWords) 0.24f else 0.85f
    val t by key(type, cycle) { loop(cycle, still, rest = rest) }
    // 피그마 'example box': 바퀴 처음에 나타나고 끝에서 사라져요(Flow Words는 자체 흐려짐을 써요).
    val (fadeIn, fadeOut) = when (type) {
        MissionType.ShakeShake -> 0.06944f to 0.91667f
        MissionType.DropWords -> 0f to 1f
        else -> 0.07813f to 0.90625f
    }
    val boxAlpha = when {
        still -> 1f
        fadeIn > 0f && t < fadeIn -> t / fadeIn
        t > fadeOut -> (1f - t) / (1f - fadeOut)
        else -> 1f
    }
    Box(modifier.padding(16.dp).graphicsLayer { alpha = boxAlpha.coerceIn(0f, 1f) }) {
        when (type) {
            MissionType.QuickMath -> QuickMathExample(t, level)
            MissionType.PopQuiz -> PopQuizExample(t, level)
            MissionType.DropWords -> DropWordsExample(t, level)
            MissionType.ShakeShake -> ShakeExample(t, count)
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

private fun example(list: Array<String>, level: Int): String =
    list.getOrElse(level - 1) { list.first() }.removePrefix("예: ")

/** Quick Math 예시 문제의 답(edit_mission_examples_quick_math 순서). */
private val MathAnswers = listOf("12", "85", "168", "226", "988", "1445", "8051")


@Composable
private fun QuickMathExample(t: Float, level: Int) {
    val colors = MorningTheme.colors
    val problem = example(stringArrayResource(R.array.edit_mission_examples_quick_math), level)
    val answer = MathAnswers.getOrElse(level - 1) { MathAnswers.first() }
    // 키패드 없이(11-18 사용자 지시): 답이 한 글자씩 들어가고(피그마 0.19~0.36), 입력 칸 안 확인을 눌러
    // 0.484에 맞혀요(피그마 정답 체크가 튀어나오는 때).
    val typed = if (t < 0.1875f) 0 else ((t - 0.1875f) / 0.17188f * (answer.length - 1) + 1f).toInt().coerceAtMost(answer.length)
    val solved = t >= 0.48438f
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "$problem = ?",
            style = MorningTheme.typography.headlineLarge,
            color = colors.textPrimary,
            maxLines = 1,
        )
        Spacer(Modifier.height(24.dp))
        InputBox(
            text = answer.take(typed),
            solved = solved,
            pressingEnter = t >= 0.44f && !solved,
        )
    }
}

/** 미션 입력 칸을 줄인 모양: 글자, 오른쪽 안 확인 버튼. 맞히면 연한 파랑이에요. */
@Composable
private fun InputBox(text: String, solved: Boolean, pressingEnter: Boolean, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (solved) colors.primarySubtle else colors.surfaceCard)
            .padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MorningTheme.typography.bodyMediumStrong,
            color = if (solved) colors.primaryText else colors.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer { if (pressingEnter) scaleX = 0.88f.also { scaleY = it } }
                .clip(CircleShape)
                .background(if (solved || pressingEnter) colors.primaryDefault else colors.controlTrackOff),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Lucide.Check,
                contentDescription = null,
                tint = MorningFixedColors.White,
                modifier = Modifier.size(MorningDimens.iconSm),
            )
        }
    }
}

@Composable
private fun PopQuizExample(t: Float, level: Int) {
    val colors = MorningTheme.colors
    val question = example(stringArrayResource(R.array.edit_mission_examples_pop_quiz), level)
    val options = example(stringArrayResource(R.array.edit_mission_example_quiz_options), level).split("|")
    // 정답 자리는 단계마다 달라요. 피그마처럼 0.42에 정답을 누르고 0.484부터 고른 표시예요.
    val answerAt = (level - 1) % options.size
    val shown = options.drop(1).toMutableList().apply { add(answerAt, options.first()) }
    val tapped = t >= 0.42188f
    val solved = t >= 0.48438f
    Column(Modifier.fillMaxSize()) {
        Text(
            text = question,
            style = MorningTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            // TSK-264로 예제 칸이 160이 되어 문제는 한 줄로 줄여요(넘치면 말줄임).
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            shown.chunked(2).forEachIndexed { row, pair ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEachIndexed { column, option ->
                        val right = row * 2 + column == answerAt
                        val pressed = right && tapped && !solved
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .graphicsLayer { if (pressed) scaleX = 0.95f.also { scaleY = it } }
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (right && tapped) colors.primarySubtle else colors.surfaceCard)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = option,
                                style = MorningTheme.typography.bodyMediumStrong,
                                color = if (right && solved) colors.primaryText else colors.textBody,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                            if (right && solved) {
                                Icon(
                                    Lucide.Check,
                                    contentDescription = null,
                                    tint = colors.primaryDefault,
                                    modifier = Modifier.align(Alignment.CenterEnd).size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Flow Words 예제 한 바퀴(속도 1 기준 5초, 피그마 `1696:8245`)를 초로 나눈 때. */
private const val FLOW_CYCLE_SECONDS = 5f
private const val FLOW_POP_AT = 1.5f
private const val FLOW_POP_SECONDS = 0.3f
private const val FLOW_SECOND_AT = 2.0f
private const val FLOW_FADE_AT = 4.7f

/** 단어가 흐르는 빠르기(초당 45, 결정 D80 시안). */
private val FlowSpeedPerSecond = 45.dp

/**
 * M1 Flow Words 예제(결정 D80, 시안 TSK-422 `1696:8245`). 배경 없는 4줄 칸에서 단어가 한 번에 하나씩 일정한 속도로
 * 가로로 흘러요. 첫 단어는 2줄째 왼쪽 끝에서 들어와 입력칸에 한 글자씩 써지고 1.5초에 커지며 사라져요.
 * 2.0초에 둘째 단어가 3줄째 오른쪽 끝에서 들어와요(앱은 방향이 단어마다 무작위라 두 방향을 한 번씩 보여 줘요).
 * 4.7초부터 흐려지고 5초에 처음으로 돌아가요.
 */
@Composable
private fun DropWordsExample(t: Float, level: Int) {
    val colors = MorningTheme.colors
    val words = example(stringArrayResource(R.array.edit_mission_example_drop_words), level).split("|")
    val first = words.first()
    val second = words.getOrElse(1) { first }
    val now = t * FLOW_CYCLE_SECONDS
    // 첫 단어를 한 글자씩: 0.5초에 첫 글자, 1.0초에 다 써요. 맞히면 입력칸은 비워져요.
    val typed = if (now >= FLOW_POP_AT) 0 else ((now - 0.5f) / 0.5f + 1f).toInt().coerceIn(0, first.length)
    val fade = if (now >= FLOW_FADE_AT) 1f - (now - FLOW_FADE_AT) / (FLOW_CYCLE_SECONDS - FLOW_FADE_AT) else 1f
    val wordStyle = MorningTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Column(Modifier.fillMaxSize().graphicsLayer { alpha = fade.coerceIn(0f, 1f) }) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            val laneStep = (maxHeight - 22.dp) / 3
            if (now < FLOW_POP_AT + FLOW_POP_SECONDS) {
                val pop = ((now - FLOW_POP_AT) / FLOW_POP_SECONDS).coerceIn(0f, 1f)
                FlowWord(
                    text = first,
                    style = wordStyle,
                    color = colors.textPrimary,
                    fromLeft = true,
                    travelled = FlowSpeedPerSecond * now.coerceAtMost(FLOW_POP_AT),
                    top = laneStep,
                    scale = 1f + 0.2f * pop,
                    alpha = 1f - pop,
                )
            }
            if (now >= FLOW_SECOND_AT) {
                FlowWord(
                    text = second,
                    style = wordStyle,
                    color = colors.textSecondary,
                    fromLeft = false,
                    travelled = FlowSpeedPerSecond * (now - FLOW_SECOND_AT),
                    top = laneStep * 2,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        InputBox(text = first.take(typed), solved = false, pressingEnter = false)
    }
}

/** 칸 왼쪽(또는 오른쪽) 끝 밖에서 들어와 [travelled]만큼 흐른 단어. */
@Composable
private fun FlowWord(
    text: String,
    style: TextStyle,
    color: Color,
    fromLeft: Boolean,
    travelled: Dp,
    top: Dp,
    scale: Float = 1f,
    alpha: Float = 1f,
) {
    Text(
        text = text,
        style = style,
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

@Composable
private fun ShakeExample(t: Float, count: Int) {
    val colors = MorningTheme.colors
    // 피그마 흔들기(3.6초): 0.111~0.444에 좌우로 0.3초마다 한 번씩 흔들고, 0.5에 횟수가 다 차요.
    val shaking = t >= 0.11111f && t < 0.44444f
    val done = (((t - 0.11111f) / 0.38889f).coerceIn(0f, 1f) * count).toInt()
    val angle = if (shaking) sin((t - 0.11111f) / 0.08333f * 2 * PI).toFloat() * 16f else 0f
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Lucide.Smartphone,
                contentDescription = null,
                tint = colors.textBody,
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer {
                        rotationZ = angle
                        translationX = angle * 1.5f
                    },
            )
        }
        Text(
            text = "$done / $count",
            style = MorningTheme.typography.titleMedium,
            color = if (done >= count) colors.primaryText else colors.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(colors.surfaceCard),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(done / count.toFloat().coerceAtLeast(1f))
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(colors.primaryDefault),
            )
        }
    }
}
