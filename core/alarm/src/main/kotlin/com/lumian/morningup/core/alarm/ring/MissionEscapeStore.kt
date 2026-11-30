package com.lumian.morningup.core.alarm.ring

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.lumian.morningup.core.alarm.R
import com.lumian.morningup.core.model.engine.MissionEscape
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor
import javax.inject.Inject
import javax.inject.Singleton

/** 지금 알림에 붙일 미션 비상구 내용. [wrong]이면 첫 줄이 '조금 달라요'예요. [tier]는 길이 단계(결정 253)예요. */
data class EscapeView(val index: Int, val sentence: String, val wrong: Boolean, val tier: Int = 1)

/**
 * 미션 비상구 상태(결정 149~151). 지금 예문, 바로 전 예문, '틀림' 표시, 이번 달 쓴 횟수.
 * 재부팅 직후에도 읽도록 기기 보호 저장소에 둬요. 쓴 글 자체는 어디에도 남기지 않아요.
 * 알림을 그리는 [RingNotifications]와 바꾸는 [MissionEscapeNotifier]가 같이 써요.
 */
@Singleton
class MissionEscapeStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val prefs: SharedPreferences by lazy {
        context.createDeviceProtectedStorageContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    /**
     * 길이 단계별 출시 예문(결정 253). 1단계는 `R.array.escape_sentences` 40~60자 예문 20개(결정 150)예요.
     * 2단계(70~90자), 3단계(100~120자) 예문은 TSK-412 뒤에 넣어요. 그때까지는 모든 단계가 1단계 예문을 써요.
     * 출시 전에 [sentences]가 이것을 부르게 되돌려요.
     */
    @Suppress("UnusedPrivateMember", "UNUSED_PARAMETER")
    private fun releaseSentences(tier: Int): Array<String> = context.resources.getStringArray(R.array.escape_sentences)

    /** 따라 쓸 예문. 시험하는 동안은 단계와 상관없이 [MissionEscape.TEST_SENTENCE] 하나예요(결정 172). */
    @Suppress("UNUSED_PARAMETER")
    private fun sentences(tier: Int): Array<String> = arrayOf(MissionEscape.TEST_SENTENCE)

    /** 지금 알림에 붙일 내용. 비상구가 닫혀 있으면 null이에요. */
    fun current(): EscapeView? {
        val index = prefs.getInt(KEY_CURRENT, NONE)
        val tier = prefs.getInt(KEY_TIER, 1)
        val sentence = sentences(tier).getOrNull(index) ?: return null
        return EscapeView(index, sentence, prefs.getBoolean(KEY_WRONG, false), tier)
    }

    /** 7일 안에 써서 끈 횟수로 길이 단계를 정하고(결정 253), 바로 전 예문을 빼고 새로 골라 열어요(4절). */
    fun openFresh(now: Long = System.currentTimeMillis()): Int {
        val tier = MissionEscape.tierOf(uses(), now)
        val all = sentences(tier)
        val sameTier = prefs.getInt(KEY_TIER, 1) == tier
        val previous = prefs.getInt(KEY_LAST, NONE).takeIf { sameTier && it in all.indices }
        return MissionEscape.pick(all.size, previous).also { picked ->
            prefs.edit {
                putInt(KEY_CURRENT, picked)
                putInt(KEY_LAST, picked)
                putInt(KEY_TIER, tier)
                putBoolean(KEY_WRONG, false)
            }
        }
    }

    /** 써서 끈 때 기록(밀리초). 7일보다 오래된 것은 쓸 때 지워요. 쓴 글은 남기지 않아요. */
    internal fun uses(): List<Long> =
        prefs.getString(KEY_USES, null).orEmpty().split(',').mapNotNull { it.toLongOrNull() }

    fun markWrong() = prefs.edit { putBoolean(KEY_WRONG, true) }

    fun close() = prefs.edit {
        putInt(KEY_CURRENT, NONE)
        putBoolean(KEY_WRONG, false)
    }

    /** 써서 끈 횟수를 이번 달 몫으로 하나 세고 '이번 달 n번째'를 돌려줘요(7절). 달이 바뀌면 1부터 다시 세요. */
    fun countUse(now: TemporalAccessor): Pair<String, Int> {
        val month = MONTH.format(now)
        val count = if (prefs.getString(KEY_MONTH, null) == month) prefs.getInt(KEY_MONTH_COUNT, 0) + 1 else 1
        // 길이 단계(결정 253)를 세려고 이번에 쓴 때를 더하고 7일 지난 것은 지워요.
        val at = runCatching { Instant.from(now).toEpochMilli() }.getOrElse { System.currentTimeMillis() }
        val uses = MissionEscape.recentUses(uses(), at) + at
        prefs.edit {
            putString(KEY_MONTH, month)
            putInt(KEY_MONTH_COUNT, count)
            putString(KEY_USES, uses.joinToString(","))
        }
        return month to count
    }

    private companion object {
        const val PREFS = "mission_escape"
        const val KEY_CURRENT = "current_sentence"
        const val KEY_LAST = "last_sentence"
        const val KEY_WRONG = "wrong"
        const val KEY_TIER = "tier"
        const val KEY_USES = "uses"
        const val KEY_MONTH = "month"
        const val KEY_MONTH_COUNT = "month_count"
        const val NONE = -1
        val MONTH: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM")
    }
}
