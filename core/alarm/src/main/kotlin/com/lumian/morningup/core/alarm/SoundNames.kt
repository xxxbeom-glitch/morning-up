package com.lumian.morningup.core.alarm

import androidx.annotation.StringRes
import com.lumian.morningup.core.model.Alarm

/**
 * 알람음, 잠들기 콘텐츠의 화면 이름 리소스(TSK-273). 목록 정의(`Ringtones`, `SleepTracks`)는 id와 key만 갖고,
 * 글자는 `res/values/sound_names.xml`에 모아 언어별로 바꿀 수 있게 해요.
 * 모르는 id는 기본 알람음(기본벨 '봄') 이름(소리) 또는 0(잠들기)을 돌려줘요.
 */
object SoundNames {
    private val ringtoneGroups = mapOf(
        "bell" to R.string.ringtone_group_bell,
        "laurel" to R.string.ringtone_group_laurel,
        "musical" to R.string.ringtone_group_musical,
        "upbeat" to R.string.ringtone_group_upbeat,
        "orchestra" to R.string.ringtone_group_orchestra,
        "jazz" to R.string.ringtone_group_jazz,
        "christmas" to R.string.ringtone_group_christmas,
        "calm" to R.string.ringtone_group_calm,
        "hiphop" to R.string.ringtone_group_hiphop,
    )

    /** 탭 줄 이름 앞 이모지(피그마 S5 탭 `Tab Chip`, TSK-366). 묶음 제목 줄에는 붙이지 않아요. */
    private val ringtoneGroupEmoji = mapOf(
        "bell" to "🔔",
        "laurel" to "📢",
        "musical" to "🎭",
        "upbeat" to "🎉",
        "orchestra" to "🎻",
        "jazz" to "🎷",
        "christmas" to "🎄",
        "calm" to "🌿",
        "hiphop" to "🎤",
    )
    private val ringtones = mapOf(
        "bell_1" to R.string.ringtone_bell_1,
        "bell_2" to R.string.ringtone_bell_2,
        "bell_3" to R.string.ringtone_bell_3,
        "bell_4" to R.string.ringtone_bell_4,
        "bell_5" to R.string.ringtone_bell_5,
        "bell_6" to R.string.ringtone_bell_6,
        "laurel_1" to R.string.ringtone_laurel_1,
        "laurel_2" to R.string.ringtone_laurel_2,
        "laurel_3" to R.string.ringtone_laurel_3,
        "laurel_4" to R.string.ringtone_laurel_4,
        "laurel_5" to R.string.ringtone_laurel_5,
        "musical_1" to R.string.ringtone_musical_1,
        "musical_2" to R.string.ringtone_musical_2,
        "musical_3" to R.string.ringtone_musical_3,
        "musical_4" to R.string.ringtone_musical_4,
        "upbeat_1" to R.string.ringtone_upbeat_1,
        "upbeat_2" to R.string.ringtone_upbeat_2,
        "upbeat_3" to R.string.ringtone_upbeat_3,
        "upbeat_4" to R.string.ringtone_upbeat_4,
        "upbeat_5" to R.string.ringtone_upbeat_5,
        "upbeat_6" to R.string.ringtone_upbeat_6,
        "orchestra_1" to R.string.ringtone_orchestra_1,
        "orchestra_2" to R.string.ringtone_orchestra_2,
        "orchestra_3" to R.string.ringtone_orchestra_3,
        "orchestra_4" to R.string.ringtone_orchestra_4,
        "jazz_1" to R.string.ringtone_jazz_1,
        "jazz_2" to R.string.ringtone_jazz_2,
        "jazz_3" to R.string.ringtone_jazz_3,
        "jazz_4" to R.string.ringtone_jazz_4,
        "jazz_5" to R.string.ringtone_jazz_5,
        "christmas_1" to R.string.ringtone_christmas_1,
        "christmas_2" to R.string.ringtone_christmas_2,
        "christmas_3" to R.string.ringtone_christmas_3,
        "christmas_4" to R.string.ringtone_christmas_4,
        "christmas_5" to R.string.ringtone_christmas_5,
        "calm_1" to R.string.ringtone_calm_1,
        "calm_2" to R.string.ringtone_calm_2,
        "calm_3" to R.string.ringtone_calm_3,
        "calm_4" to R.string.ringtone_calm_4,
        "calm_5" to R.string.ringtone_calm_5,
        "hiphop_1" to R.string.ringtone_hiphop_1,
        "hiphop_2" to R.string.ringtone_hiphop_2,
        "hiphop_3" to R.string.ringtone_hiphop_3,
        "hiphop_4" to R.string.ringtone_hiphop_4,
        "hiphop_5" to R.string.ringtone_hiphop_5,
        "hiphop_6" to R.string.ringtone_hiphop_6,
    )
    private val sleepGroups = mapOf(
        "hard_to_sleep" to R.string.sleep_group_hard_to_sleep,
        "heavy_heart" to R.string.sleep_group_heavy_heart,
        "busy_mind" to R.string.sleep_group_busy_mind,
        "morning_meditation" to R.string.sleep_group_morning_meditation,
    )
    private val sleepTracks = mapOf(
        "night_rain" to R.string.sleep_track_night_rain,
        "waves" to R.string.sleep_track_waves,
        "forest_birds" to R.string.sleep_track_forest_birds,
        "campfire" to R.string.sleep_track_campfire,
        "deep_night" to R.string.sleep_track_deep_night,
        "cloud_walk" to R.string.sleep_track_cloud_walk,
        "slow_breath" to R.string.sleep_track_slow_breath,
        "starry_field" to R.string.sleep_track_starry_field,
        "quiet_room" to R.string.sleep_track_quiet_room,
        "moon_walk" to R.string.sleep_track_moon_walk,
        "dawn_waltz" to R.string.sleep_track_dawn_waltz,
        "rain_sonata" to R.string.sleep_track_rain_sonata,
        "two_am" to R.string.sleep_track_two_am,
        "alley_cafe" to R.string.sleep_track_alley_cafe,
        "night_bus" to R.string.sleep_track_night_bus,
        "slow_afternoon" to R.string.sleep_track_slow_afternoon,
    )

    @StringRes
    fun ringtoneGroup(key: String): Int = ringtoneGroups.getValue(key)

    /** 탭 줄에서 묶음 이름 앞에 붙이는 이모지. */
    fun ringtoneGroupEmoji(key: String): String = ringtoneGroupEmoji.getValue(key)

    @StringRes
    fun ringtone(id: String): Int = ringtones[id] ?: ringtones.getValue(Alarm.DEFAULT_SOUND_ID)

    @StringRes
    fun sleepGroup(key: String): Int = sleepGroups.getValue(key)

    @StringRes
    fun sleepTrack(id: String): Int = sleepTracks.getValue(id)

    /** 시험용: 이름이 있는 id와 key 전부. */
    internal val ringtoneIds: Set<String> get() = ringtones.keys
    internal val ringtoneGroupKeys: Set<String> get() = ringtoneGroups.keys
    internal val ringtoneEmojiKeys: Set<String> get() = ringtoneGroupEmoji.keys
    internal val sleepTrackIds: Set<String> get() = sleepTracks.keys
    internal val sleepGroupKeys: Set<String> get() = sleepGroups.keys
}
