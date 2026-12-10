package com.lumian.morningup.core.alarm.ring

import android.content.ContentResolver
import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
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
 * S5와 첫 실행 주크박스에서 고른 소리를 알람 소리 통로로 들려줘요(이어폰으로 울리기 때는 이어폰으로만, [PreviewOutput]). 크기는 그 알람의 볼륨(0~100)이에요(11-19 사용자 결정).
 * 시간 제한 없이 곡(30초 루프)을 되풀이해요. [stop]을 부르거나 다른 곡을 고를 때까지 울려요(TSK-463 8번, 전엔 10초).
 */
class RingtonePreviewer(private val context: Context) {
    private var player: MediaPlayer? = null

    /** 이어폰으로 울리기가 켜져 있고 이어폰이 있으면 이어폰으로만 들려줘요(ISS-232). */
    private val output by lazy { PreviewOutput(context) }

    /** 소리가 나는 중인지. 곡을 열지 못했으면 false예요. */
    val isPlaying: Boolean get() = player != null

    /** 지금 곡 안에서 어디까지 들었는지(0~1). 되풀이하면 0부터 다시 올라가요. 안 울리면 0이에요. */
    val progress: Float
        get() = player?.let { mp ->
            runCatching {
                val total = mp.duration
                if (total > 0) (mp.currentPosition.toFloat() / total).coerceIn(0f, 1f) else 0f
            }.getOrDefault(0f)
        } ?: 0f

    fun preview(id: String, volumePercent: Int = FULL_PERCENT) {
        stop()
        val mp = MediaPlayer()
        val decision = output.decide()
        val result = runCatching {
            mp.setAudioAttributes(output.attributes(decision))
            mp.setDataSource(context, RingtoneFiles.uriFor(context, id))
            mp.prepare()
            val fraction = volumePercent.coerceIn(0, FULL_PERCENT) / FULL_PERCENT.toFloat()
            RingMute.volume(fraction).let { mp.setVolume(it, it) }
            mp.isLooping = true
            // 초점을 받아 다른 앱 음악을 멈춘 뒤 들려줘요(ISS-232).
            output.begin(mp, decision, "ringtone_preview")
            mp.start()
        }
        if (result.isSuccess) {
            player = mp
        } else {
            output.failed("ringtone_preview", result.exceptionOrNull())
            mp.release()
        }
    }

    fun stop() {
        player?.run {
            runCatching { stop() }
            release()
        }
        player = null
        output.stopped()
    }

    private companion object {
        const val FULL_PERCENT = 100
    }
}
