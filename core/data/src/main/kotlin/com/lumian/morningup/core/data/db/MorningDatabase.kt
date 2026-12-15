package com.lumian.morningup.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.CrazyMode
import com.lumian.morningup.core.model.Ringtones
import com.lumian.morningup.core.model.WakeCheckSettings

/**
 * 앱 데이터베이스 `morningup.db`. 기기 보호 저장소에 있어서 재부팅 뒤 잠금을 풀기 전에도 읽혀요(ADR 0002).
 * 알람 표와 진단 기록 표가 한 파일에 있어서, 자동 백업과 새 폰 옮기기(`app/src/main/res/xml/data_extraction_rules.xml`)에
 * 진단 기록도 같이 가요(TSK-517). 진단 기록을 빼려면 DB 파일을 나눠야 해요.
 * 구조를 바꾸면 version을 올리고 Migration과 테스트를 같이 더해요. 구조 파일은 `core/data/schemas`.
 */
@Database(
    entities = [AlarmEntity::class, DiagnosticLogEntity::class],
    version = 12,
    exportSchema = true,
)
abstract class MorningDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao

    abstract fun diagnosticLogDao(): DiagnosticLogDao

    companion object {
        const val NAME = "morningup.db"

        /**
         * 앱이 여는 모든 구조 옮기기. 빌더에 이것만 넘겨요. [legacyWakeCheck]는 v4 → v5에서 알람에 넣을 옛 전체
         * 다시 잠들기 방지 값이에요(앱은 설정 저장소에서 읽어요, 결정 180). [legacyCrazy]는 v9 → v10에서 그때 있던 알람에
         * 넣을 옛 앱 전체 Crazy Mode 값이에요(결정 265).
         */
        fun migrations(
            legacyWakeCheck: () -> LegacyWakeCheck = { LegacyWakeCheck() },
            legacyCrazy: () -> CrazyMode = { CrazyMode() },
        ): List<Migration> =
            listOf(
                Migration1To2,
                Migration2To3,
                Migration3To4,
                Migration4To5(legacyWakeCheck),
                Migration5To6,
                Migration6To7,
                Migration7To8,
                Migration8To9,
                Migration9To10(legacyCrazy),
                Migration10To11,
                Migration11To12,
            )
    }
}

/**
 * v1 → v2: `alarms.missions` 칸을 쉼표 이름 목록에서 미션 설정 JSON으로 바꿔요(4단계, 미션마다 단계와 개수).
 * 칸 이름과 종류는 그대로라 표 구조는 같고, 줄마다 글자만 고쳐요. 미션은 처음 값(1단계, 3문제 등)으로 채워요.
 */
object Migration1To2 : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val rows = buildList {
            db.query("SELECT id, missions FROM alarms").use { cursor ->
                while (cursor.moveToNext()) add(cursor.getLong(0) to cursor.getString(1).orEmpty())
            }
        }
        rows.forEach { (id, old) ->
            val updated = MissionCodec.encode(MissionCodec.decodeLegacy(old))
            db.execSQL("UPDATE alarms SET missions = ? WHERE id = ?", arrayOf<Any>(updated, id))
        }
    }
}

/** v2 → v3: S6 진동 패턴과 S7 부드럽게 깨우기 길이 칸을 더해요(7단계). 지금 알람은 기본, 30초로 채워요. */
@Suppress("MagicNumber") // 판 번호예요.
object Migration2To3 : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN vibrationPattern TEXT NOT NULL DEFAULT 'basic'")
        db.execSQL("ALTER TABLE alarms ADD COLUMN gentleSeconds INTEGER NOT NULL DEFAULT 30")
    }
}

/**
 * v3 → v4: S5에서 '사용 안 함'(진동만)을 빼서(11-19 사용자 결정), 그렇게 저장된 알람을 '랜덤'으로 바꿔요.
 * 표 구조는 그대로이고 글자만 고쳐요.
 */
@Suppress("MagicNumber") // 판 번호예요.
object Migration3To4 : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("UPDATE alarms SET soundId = 'random' WHERE soundId = 'silent'")
    }
}

/**
 * v4 → v5에서 모든 알람에 넣을 옛 전체 다시 잠들기 방지 값(결정 180). [askAfterMinutes]와 [answerSeconds]가 null이면
 * 결정 145 전 판이라 알람마다 칸에 남은 값을 그대로 둬요. 처음 값은 새로 깐 앱과 같아요.
 */
data class LegacyWakeCheck(
    val askAfterMinutes: Int? = null,
    val answerSeconds: Int? = null,
    val recheckEnabled: Boolean = true,
    val recheckWaitMinutes: Int = WakeCheckSettings.DEFAULT_RECHECK_WAIT_MINUTES,
    val recheckCount: Int = WakeCheckSettings.DEFAULT_RECHECK_COUNT,
)

/**
 * v4 → v5: W3 '한 번 더 확인', '확인까지', '묻는 횟수' 칸을 더하고(결정 180, 알람마다), 옛 전체 값을 같은 자리에서 모든
 * 알람에 넣어요. DB가 열리기 전에 끝나서, 앱이 알람을 먼저 읽고 다시 써도 처음 값으로 덮이지 않아요(ISS-055).
 */
@Suppress("MagicNumber") // 판 번호예요.
class Migration4To5(private val legacy: () -> LegacyWakeCheck) : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN recheckEnabled INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE alarms ADD COLUMN recheckWaitMinutes INTEGER NOT NULL DEFAULT 3")
        db.execSQL("ALTER TABLE alarms ADD COLUMN recheckCount INTEGER NOT NULL DEFAULT 1")
        val values = legacy()
        db.execSQL(
            "UPDATE alarms SET recheckEnabled = ?, recheckWaitMinutes = ?, recheckCount = ?",
            arrayOf<Any>(if (values.recheckEnabled) 1 else 0, values.recheckWaitMinutes, values.recheckCount),
        )
        val ask = values.askAfterMinutes
        val answer = values.answerSeconds
        if (ask != null && answer != null) {
            db.execSQL(
                "UPDATE alarms SET wakeCheckAskAfterMinutes = ?, wakeCheckAnswerSeconds = ?",
                arrayOf<Any>(ask, answer),
            )
        }
    }
}

/**
 * v5 → v6: '다시 잠들기 방지' 시트를 두 줄로 줄여서(결정 183) W2 대답할 시간은 1분, W3까지 기다리는 시간은 3분으로
 * 고정해요. 옛 값(대답할 시간 30초, 3분 / 확인까지 1분, 5분)을 모든 알람에서 고정값으로 바꿔요. 표 구조는 그대로예요.
 * '한 번 더 확인' 끔은 그대로 끔이고 시트에서 '안 함'으로 보여요. 켬이면 횟수도 그대로예요.
 */
@Suppress("MagicNumber") // 판 번호예요.
object Migration5To6 : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE alarms SET wakeCheckAnswerSeconds = ?, recheckWaitMinutes = ?",
            arrayOf<Any>(WakeCheckSettings.FIXED_ANSWER_SECONDS, WakeCheckSettings.FIXED_RECHECK_WAIT_MINUTES),
        )
    }
}

/**
 * v6 → v7: '한 번 더 확인' 줄을 '횟수'로 바꾸고 '안 함' 칸을 없앴어요(결정 186). 켜고 끄기는 실험실 스위치가 맡아요.
 * 옛 '안 함'(끔)은 횟수 1(켬)로 옮기고, 켬이던 알람은 횟수를 그대로 둬요. 표 구조는 그대로예요.
 */
@Suppress("MagicNumber") // 판 번호예요.
object Migration6To7 : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "UPDATE alarms SET recheckEnabled = 1, recheckCount = ? WHERE recheckEnabled = 0 OR recheckCount < ?",
            arrayOf<Any>(WakeCheckSettings.MIN_RECHECK_COUNT, WakeCheckSettings.MIN_RECHECK_COUNT),
        )
    }
}

/** v7 → v8: 알람마다 미루기 칸 세 개를 더해요(결정 195). 옛 알람은 꺼짐, 5분, 3번이에요. */
@Suppress("MagicNumber") // 판 번호예요.
object Migration7To8 : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN snoozeEnabled INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE alarms ADD COLUMN snoozeMinutes INTEGER NOT NULL DEFAULT 5")
        db.execSQL("ALTER TABLE alarms ADD COLUMN snoozeCount INTEGER NOT NULL DEFAULT 3")
    }
}

/**
 * v8 → v9: 알람음을 newsounds 46곡으로 바꿨어요(TSK-453, 12-04 사용자 지시). 옛 벨소리, 옛 '랜덤', 옛 '기본 알람음'을
 * 고른 알람은 기본 알람음([Alarm.DEFAULT_SOUND_ID], 기본벨 '봄')으로 옮겨요. 진동만(시험 알람 F)은 그대로예요.
 * 표 구조는 그대로이고 글자만 고쳐요.
 */
@Suppress("MagicNumber") // 판 번호예요.
object Migration8To9 : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val keep = Ringtones.all.map { it.id } + Alarm.SILENT_SOUND_ID
        db.execSQL(
            "UPDATE alarms SET soundId = ? WHERE soundId NOT IN (${keep.joinToString { "?" }})",
            arrayOf<Any>(Alarm.DEFAULT_SOUND_ID, *keep.toTypedArray()),
        )
    }
}

/**
 * v9 → v10: 캐치미, 좀비모드를 앱 전체 값(D88)에서 알람마다로 옮겨요(결정 265). 칸 세 개를 더하고, 이미 켜 둔 사용자가
 * 그대로 쓰도록 그때 있던 모든 알람에 옛 전체 값([legacy])을 복사해요. 그 뒤 새로 만드는 알람은 '안 함'이에요(결정 261).
 */
@Suppress("MagicNumber") // 판 번호예요.
class Migration9To10(private val legacy: () -> CrazyMode) : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN crazyCatchMe INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE alarms ADD COLUMN crazyCatchMeSpeed TEXT NOT NULL DEFAULT '1250'")
        db.execSQL("ALTER TABLE alarms ADD COLUMN crazyZombie INTEGER NOT NULL DEFAULT 0")
        val values = legacy()
        db.execSQL(
            "UPDATE alarms SET crazyCatchMe = ?, crazyCatchMeSpeed = ?, crazyZombie = ?",
            arrayOf<Any>(if (values.catchMe) 1 else 0, values.catchMeSpeed.key, if (values.zombie) 1 else 0),
        )
    }
}

/**
 * v10 → v11: 지연 해제(옛 좀비모드 자리, FB-07, 결정 262~265) 초를 알람마다 더해요. 새 기능이라 모두 0('안 함')으로 시작해요.
 * 옛 좀비모드(W3 다시 묻기)는 2차로 빼서 켤 화면이 없으니, 켜 둔 알람도 꺼요(코드는 2차를 위해 남겨요).
 */
@Suppress("MagicNumber") // 판 번호예요.
object Migration10To11 : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN crazyReleaseDelaySeconds INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE alarms SET crazyZombie = 0")
    }
}

/**
 * v11 → v12: 다시 잠들기 방지 간격과 횟수(결정 269, 270, 기획 17 2절). 표 구조는 그대로이고 값만 옮겨요.
 * - 간격 1~30분 → 1, 3, 5, 10분 중 가장 가까운 값(같으면 큰 쪽, 10분 넘으면 10분). W3까지 기다림도 같은 값이에요.
 * - 횟수(모두 묻는 번 수): 옛 좀비모드가 꺼져 있었으면 1번(W2만, 지금 동작 그대로), 켜져 있었으면 W3 횟수 + 1, 최대 5번.
 *   v11에서 모든 알람의 좀비모드를 껐으니 옮긴 뒤에는 모두 1번이에요. 횟수는 W3 수(recheckCount)와 켬(recheckEnabled)에 담아요.
 */
@Suppress("MagicNumber") // 판 번호와 간격 경계예요.
object Migration11To12 : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val ask = "CASE WHEN wakeCheckAskAfterMinutes <= 1 THEN 1 " +
            "WHEN wakeCheckAskAfterMinutes <= 3 THEN 3 " +
            "WHEN wakeCheckAskAfterMinutes <= 7 THEN 5 ELSE 10 END"
        db.execSQL("UPDATE alarms SET wakeCheckAskAfterMinutes = $ask")
        db.execSQL("UPDATE alarms SET recheckWaitMinutes = wakeCheckAskAfterMinutes")
        db.execSQL(
            "UPDATE alarms SET " +
                "recheckEnabled = CASE WHEN crazyZombie = 1 AND recheckEnabled = 1 THEN 1 ELSE 0 END, " +
                "recheckCount = MIN(MAX(recheckCount, ?), ?)",
            arrayOf<Any>(WakeCheckSettings.MIN_RECHECK_COUNT, WakeCheckSettings.MAX_ASK_COUNT - 1),
        )
    }
}
