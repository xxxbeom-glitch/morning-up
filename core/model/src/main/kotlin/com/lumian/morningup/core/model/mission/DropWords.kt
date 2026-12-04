package com.lumian.morningup.core.model.mission

import com.lumian.morningup.core.model.MissionSetting
import com.lumian.morningup.core.model.MissionType
import kotlin.random.Random

/**
 * mission-levels.md Drop Words 속도표. 속도 1~4: 한쪽 끝에서 반대쪽 끝까지 10, 8, 6, 4초, 한 번에 떠 있는 단어 3, 3, 4, 4개(12-04 TSK-455).
 * 시작할 때는 단어 [START_WORDS]개가 서로 다른 줄, 서로 다른 방향으로 한꺼번에 나와요.
 * 11-30부터 단어는 위에서 떨어지지 않고 화면 왼쪽이나 오른쪽 끝에서 가로로 흘러가요(TSK-393, 피그마 M1 play area).
 */
object DropWordsSpeed {
    private val FALL_MILLIS = listOf(10_000L, 8_000L, 6_000L, 4_000L)
    private val MAX_WORDS = listOf(3, 3, 4, 4)

    fun fallMillis(speed: Int): Long = FALL_MILLIS[speed.coerceIn(MissionSetting.SPEEDS) - 1]

    fun maxWords(speed: Int): Int = MAX_WORDS[speed.coerceIn(MissionSetting.SPEEDS) - 1]

    /** 단어가 흐르는 칸을 가로줄로 나눈 자리 수(피그마 M1 단어 4줄, 단어가 겹치지 않게). */
    const val LANES = 4

    /** 시작할 때 한꺼번에 나오는 단어 수(12-04 사용자 결정 "2개로 시작"). */
    const val START_WORDS = 2
}

/**
 * 흘러가는 단어 하나. [lane]은 가로줄 자리(0 맨 위 ~ 3 맨 아래), [fromLeft]면 왼쪽 끝에서 들어와 오른쪽으로 가요.
 */
data class FallingWord(
    val id: Int,
    val text: String,
    val lane: Int,
    val spawnedAt: Long,
    val fromLeft: Boolean = true,
) {
    /** 0이면 들어오는 끝 바로 밖, 1이면 반대쪽 끝 밖으로 다 나감. */
    fun progress(now: Long, fallMillis: Long): Float = ((now - spawnedAt).toFloat() / fallMillis).coerceIn(0f, 1f)
}

data class DropWordsState(
    val level: Int,
    val target: Int,
    /** 지금까지 맞힌 단어 수(반대쪽 끝으로 나간 단어로 줄지 않아요). */
    val correct: Int,
    val words: List<FallingWord>,
    /** 친 음절들(확인 키 없이 단어가 다 맞으면 바로 정답). */
    val input: String,
    /** 음절 칸([DropKeypadLayout.size]개, 단계마다 다름). 화면 왼쪽 위부터 차례로, 오른쪽 아래 지우기 칸은 빼요. */
    val keypad: List<String>,
    val fallMillis: Long,
    val finished: Boolean = false,
    val lastSpawnAt: Long,
    val nextId: Int,
)

/** 음절 하나를 친 결과. */
sealed interface DropInput {
    /** 어떤 단어의 앞부분과 맞아서 이어 치는 중. */
    data object Typing : DropInput

    data class Correct(val word: String) : DropInput

    data class Finished(val word: String) : DropInput

    /** 떠 있는 어떤 단어의 앞부분과도 안 맞음. 입력칸이 흔들리고 비워져요(벌 없음). */
    data object Wrong : DropInput

    /** 이미 끝났거나 키패드에 없는 음절. */
    data object Ignored : DropInput
}

/**
 * Drop Words 규칙(mission-levels.md, design-system M1).
 * - 단어는 화면 왼쪽이나 오른쪽 끝에서 들어와 가로로 흘러가고, 반대쪽 끝으로 나가면 벌 없이 사라져요(11-30 TSK-393).
 *   빈 자리가 생기면 차례로 새 단어가 들어와요.
 * - 확인 키가 없어요. 친 글자가 떠 있는 어떤 단어의 앞부분과도 안 맞는 순간 비워요. 단어를 다 치면 바로 정답이에요.
 * - 정답마다 키패드를 새로 만들어요(그 순간 떠 있는 단어 음절 + 가짜 음절). 치는 도중에는 키패드를 바꾸지 않고,
 *   입력이 비어 있을 때 새 단어 음절이 빠져 있으면 그 음절만 제자리에 끼워 넣어요.
 * - 맞힌 단어가 [target]개가 되면 끝나요.
 * - 최근 사흘 동안 낸 단어([avoid], 오래된 것부터)는 처음 섞을 때 맨 뒤로 보내요. 새 단어가 모자랄 때만 오래된 것부터
 *   다시 나와요(TSK-205). 단어를 내릴 때마다 [onDrawn]으로 알려 기록하게 해요.
 */
class DropWordsGame(
    level: Int,
    speed: Int,
    target: Int,
    words: List<String>,
    private val random: Random,
    avoid: List<String> = emptyList(),
    private val onDrawn: (String) -> Unit = {},
) {
    private val range = MissionSetting.rangeOf(MissionType.DropWords)
    private val level = level.coerceIn(range.levels)
    private val keypadLayout = DropKeypadLayout.of(this.level)

    // 개수 범위는 MissionSetting.normalized()가 맞춰 줘요. 시험 알람(forTest)은 5개 아래도 와서 여기서는 1 이상만 봐요(결정 67).
    private val target = target.coerceIn(1, range.counts.last)
    private val fallMillis = DropWordsSpeed.fallMillis(speed)
    private val maxWords = DropWordsSpeed.maxWords(speed)
    private val bank = words.filter(Hangul::isHangulWord).distinct().ifEmpty { error("단어가 없어요") }
    private var deck = firstDeck(avoid)

    /** 바로 전에 내린 단어. 다시 섞을 때 맨 앞에 오면 뒤로 보내 연달아 같은 단어가 나오지 않게 해요(11-19 사용자 지시 7). */
    private var lastDrawn: String? = null

    fun start(now: Long): DropWordsState {
        val empty = DropWordsState(
            level = level,
            target = target,
            correct = 0,
            words = emptyList(),
            input = "",
            keypad = emptyList(),
            fallMillis = fallMillis,
            lastSpawnAt = now,
            nextId = 1,
        )
        var first = spawn(empty, now)
        repeat(minOf(DropWordsSpeed.START_WORDS, maxWords) - 1) {
            first = spawn(first, now, fromLeft = !first.words.last().fromLeft)
        }
        return first.copy(keypad = SyllableKeypad.build(needed(first), keypadLayout, random))
    }

    /** 시간이 흘렀어요. 반대쪽 끝으로 나간 단어를 지우고, 빈 자리에 새 단어를 들이고, 입력이 비어 있으면 빠진 음절을 넣어요. */
    fun tick(state: DropWordsState, now: Long): DropWordsState {
        if (state.finished) return state
        var s = state.copy(words = state.words.filter { it.progress(now, fallMillis) < 1f })
        if (s.input.isNotEmpty() && s.words.none { it.text.startsWith(s.input) }) s = s.copy(input = "")
        val gap = fallMillis / maxWords
        if (s.words.isEmpty() || (s.words.size < maxWords && now - s.lastSpawnAt >= gap)) s = spawn(s, now)
        if (s.input.isEmpty()) s = s.copy(keypad = SyllableKeypad.fill(s.keypad, needed(s), keypadLayout, random))
        return s
    }

    fun type(state: DropWordsState, syllable: String, now: Long): Pair<DropWordsState, DropInput> {
        if (state.finished || syllable !in state.keypad) return state to DropInput.Ignored
        val candidate = state.input + syllable
        val hit = state.words.filter { it.text == candidate }.minByOrNull { it.spawnedAt }
        return when {
            hit != null -> answer(state, hit, now)
            state.words.any { it.text.startsWith(candidate) } -> state.copy(input = candidate) to DropInput.Typing
            else -> state.copy(input = "") to DropInput.Wrong
        }
    }

    /** 단어 하나를 맞혔을 때. 다 맞히면 끝, 아니면 새 키패드. */
    private fun answer(state: DropWordsState, hit: FallingWord, now: Long): Pair<DropWordsState, DropInput> {
        val correct = state.correct + 1
        val left = state.copy(correct = correct, input = "", words = state.words - hit)
        if (correct >= state.target) return left.copy(finished = true) to DropInput.Finished(hit.text)
        val next = tick(left, now)
        val keypad = SyllableKeypad.build(needed(next), keypadLayout, random)
        return next.copy(keypad = keypad) to DropInput.Correct(hit.text)
    }

    fun delete(state: DropWordsState): DropWordsState =
        if (state.finished) state else state.copy(input = state.input.dropLast(1))

    /**
     * 입력 칸 안 엔터(결정 90). 다 친 단어는 이미 바로 맞힌 것으로 쳤으니, 엔터는 덜 친 글자를 틀린 것으로 비워요.
     * 빈 칸이면 아무 일 없어요.
     */
    fun submit(state: DropWordsState): Pair<DropWordsState, DropInput> =
        if (state.finished || state.input.isEmpty()) {
            state to DropInput.Ignored
        } else {
            state.copy(input = "") to DropInput.Wrong
        }

    /** 키패드에 꼭 있어야 하는 단어. 먼저 떨어질(먼저 내려온) 단어부터. */
    private fun needed(state: DropWordsState): List<String> = state.words.sortedBy { it.spawnedAt }.map { it.text }

    private fun spawn(state: DropWordsState, now: Long, fromLeft: Boolean = random.nextBoolean()): DropWordsState {
        val onScreen = state.words.map { it.text }.toSet()
        val text = drawWord(onScreen)
        val usedLanes = state.words.map { it.lane }.toSet()
        val lane = (0 until DropWordsSpeed.LANES).filter {
            it !in usedLanes
        }.ifEmpty { (0 until DropWordsSpeed.LANES).toList() }
            .random(random)
        val word = FallingWord(id = state.nextId, text = text, lane = lane, spawnedAt = now, fromLeft = fromLeft)
        return state.copy(words = state.words + word, lastSpawnAt = now, nextId = state.nextId + 1)
    }

    /** 섞어 둔 단어를 차례로 꺼내요. 다 쓰면 다시 섞고, 화면에 떠 있는 단어는 건너뛰어요. */
    private fun drawWord(onScreen: Set<String>): String {
        repeat(bank.size * 2) {
            if (deck.isEmpty()) deck = reshuffled()
            val next = deck.removeFirst()
            if (next !in onScreen) return drawn(next)
        }
        return drawn(bank.random(random))
    }

    private fun drawn(word: String): String {
        lastDrawn = word
        onDrawn(word)
        return word
    }

    /** 처음 덱: 최근에 안 낸 단어를 섞어 앞에, 최근에 낸 단어는 오래된 것부터 뒤에 둬요. */
    private fun firstDeck(avoid: List<String>): ArrayDeque<String> {
        val recent = avoid.filter { it in bank }.distinct()
        val fresh = bank.filterNot { it in recent.toSet() }
        return ArrayDeque(fresh.shuffled(random) + recent)
    }

    private fun reshuffled(): ArrayDeque<String> {
        val shuffled = bank.shuffled(random)
        val repeatsLast = bank.size > 1 && shuffled.first() == lastDrawn
        return ArrayDeque(if (repeatsLast) shuffled.drop(1) + shuffled.first() else shuffled)
    }
}
