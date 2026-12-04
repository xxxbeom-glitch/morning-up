package com.lumian.morningup.core.alarm.ring

import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.RawRes
import androidx.core.net.toUri
import com.lumian.morningup.core.alarm.R
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.Ringtones

/**
 * 알람음 id와 `res/raw` 소리 파일을 잇는 곳(TSK-453, 46곡). 목록([Ringtones])에 소리를 더하면 여기에도 한 줄 더해요.
 * 모르는 id(옛 곡, 옛 '랜덤', '진동만' 등)는 기본 알람음([Alarm.DEFAULT_SOUND_ID], 기본벨 '봄')으로 울려요.
 */
object RingtoneFiles {
    private val files: Map<String, Int> = mapOf(
        "bell_1" to R.raw.ringtone_bell_1,
        "bell_2" to R.raw.ringtone_bell_2,
        "bell_3" to R.raw.ringtone_bell_3,
        "bell_4" to R.raw.ringtone_bell_4,
        "bell_5" to R.raw.ringtone_bell_5,
        "bell_6" to R.raw.ringtone_bell_6,
        "laurel_1" to R.raw.ringtone_laurel_1,
        "laurel_2" to R.raw.ringtone_laurel_2,
        "laurel_3" to R.raw.ringtone_laurel_3,
        "laurel_4" to R.raw.ringtone_laurel_4,
        "laurel_5" to R.raw.ringtone_laurel_5,
        "musical_1" to R.raw.ringtone_musical_1,
        "musical_2" to R.raw.ringtone_musical_2,
        "musical_3" to R.raw.ringtone_musical_3,
        "musical_4" to R.raw.ringtone_musical_4,
        "upbeat_1" to R.raw.ringtone_upbeat_1,
        "upbeat_2" to R.raw.ringtone_upbeat_2,
        "upbeat_3" to R.raw.ringtone_upbeat_3,
        "upbeat_4" to R.raw.ringtone_upbeat_4,
        "upbeat_5" to R.raw.ringtone_upbeat_5,
        "upbeat_6" to R.raw.ringtone_upbeat_6,
        "orchestra_1" to R.raw.ringtone_orchestra_1,
        "orchestra_2" to R.raw.ringtone_orchestra_2,
        "orchestra_3" to R.raw.ringtone_orchestra_3,
        "orchestra_4" to R.raw.ringtone_orchestra_4,
        "jazz_1" to R.raw.ringtone_jazz_1,
        "jazz_2" to R.raw.ringtone_jazz_2,
        "jazz_3" to R.raw.ringtone_jazz_3,
        "jazz_4" to R.raw.ringtone_jazz_4,
        "jazz_5" to R.raw.ringtone_jazz_5,
        "christmas_1" to R.raw.ringtone_christmas_1,
        "christmas_2" to R.raw.ringtone_christmas_2,
        "christmas_3" to R.raw.ringtone_christmas_3,
        "christmas_4" to R.raw.ringtone_christmas_4,
        "christmas_5" to R.raw.ringtone_christmas_5,
        "calm_1" to R.raw.ringtone_calm_1,
        "calm_2" to R.raw.ringtone_calm_2,
        "calm_3" to R.raw.ringtone_calm_3,
        "calm_4" to R.raw.ringtone_calm_4,
        "calm_5" to R.raw.ringtone_calm_5,
        "hiphop_1" to R.raw.ringtone_hiphop_1,
        "hiphop_2" to R.raw.ringtone_hiphop_2,
        "hiphop_3" to R.raw.ringtone_hiphop_3,
        "hiphop_4" to R.raw.ringtone_hiphop_4,
        "hiphop_5" to R.raw.ringtone_hiphop_5,
        "hiphop_6" to R.raw.ringtone_hiphop_6,
    )

    @RawRes
    fun rawFor(id: String?): Int = id?.let { files[it] } ?: files.getValue(Alarm.DEFAULT_SOUND_ID)

    fun uriFor(context: Context, id: String?): Uri =
        "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${rawFor(id)}".toUri()

    /** 목록의 모든 id에 소리 파일이 있는지(기본음 제외). 테스트에서 써요. */
    internal val ids: Set<String> get() = files.keys
}

/**
 * S5에서 줄을 누르면 그 소리를 [PREVIEW_MILLIS](10초) 동안 알람 소리 통로로 들려줘요.
 * 크기는 그 알람의 볼륨(0~100)이에요(11-19 사용자 결정).
 */
class RingtonePreviewer(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private val stopper = Runnable { stop() }

    fun preview(id: String, volumePercent: Int = FULL_PERCENT) {
        stop()
        val mp = MediaPlayer()
        val started = runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            mp.setDataSource(context, RingtoneFiles.uriFor(context, id))
            mp.prepare()
            val fraction = volumePercent.coerceIn(0, FULL_PERCENT) / FULL_PERCENT.toFloat()
            RingMute.volume(fraction).let { mp.setVolume(it, it) }
            mp.start()
        }.isSuccess
        if (started) {
            player = mp
            handler.postDelayed(stopper, PREVIEW_MILLIS)
        } else {
            mp.release()
        }
    }

    fun stop() {
        handler.removeCallbacks(stopper)
        player?.run {
            runCatching { stop() }
            release()
        }
        player = null
    }

    private companion object {
        const val PREVIEW_MILLIS = 10_000L
        const val FULL_PERCENT = 100
    }
}
