package com.lumian.morningup.core.model

/**
 * S5 알람음 목록 정의(TSK-453, 피그마 S5 `153:1884`, S5-2 `162:1494`). 9묶음 46곡이에요.
 * 원본은 `sounds/ringtones/newsounds`(파일 이름 '묶음_곡이름.mp3')이고, `tools/sound/import_newsounds.py`가
 * `:core:alarm`의 `res/raw/ringtone_<id>.ogg`로 넣어요. id는 '묶음 key_순서'(예: `bell_1`)이고 알람에 저장되는 값이에요.
 * 곡 이름은 `:core:alarm`의 `res/values/sound_names.xml`, 묶음 이모지는 `SoundNames`에 있어요.
 * 맨 앞 곡(기본벨 '봄')이 기본 알람음 [Alarm.DEFAULT_SOUND_ID]예요. 목록에 없는 id는 이 곡으로 봐요.
 * 12-04 사용자 지시로 옛 벨소리 24곡, '랜덤', 옛 '기본 알람음'은 뺐어요. 저장된 옛 값은 DB v9에서 기본 알람음으로 옮겨요.
 */
data class Ringtone(val id: String)

/** S5의 묶음. [key]로 화면 이름(탭 줄, 묶음 제목)을 찾아요. */
data class RingtoneGroup(val key: String, val ringtones: List<Ringtone>)

object Ringtones {
    val groups: List<RingtoneGroup> = listOf(
        RingtoneGroup(
            key = "bell",
            ringtones = listOf(
                Ringtone("bell_1"),
                Ringtone("bell_2"),
                Ringtone("bell_3"),
                Ringtone("bell_4"),
                Ringtone("bell_5"),
                Ringtone("bell_6"),
            ),
        ),
        RingtoneGroup(
            key = "laurel",
            ringtones = listOf(
                Ringtone("laurel_1"),
                Ringtone("laurel_2"),
                Ringtone("laurel_3"),
                Ringtone("laurel_4"),
                Ringtone("laurel_5"),
            ),
        ),
        RingtoneGroup(
            key = "musical",
            ringtones = listOf(
                Ringtone("musical_1"),
                Ringtone("musical_2"),
                Ringtone("musical_3"),
                Ringtone("musical_4"),
            ),
        ),
        RingtoneGroup(
            key = "upbeat",
            ringtones = listOf(
                Ringtone("upbeat_1"),
                Ringtone("upbeat_2"),
                Ringtone("upbeat_3"),
                Ringtone("upbeat_4"),
                Ringtone("upbeat_5"),
                Ringtone("upbeat_6"),
            ),
        ),
        RingtoneGroup(
            key = "orchestra",
            ringtones = listOf(
                Ringtone("orchestra_1"),
                Ringtone("orchestra_2"),
                Ringtone("orchestra_3"),
                Ringtone("orchestra_4"),
            ),
        ),
        RingtoneGroup(
            key = "jazz",
            ringtones = listOf(
                Ringtone("jazz_1"),
                Ringtone("jazz_2"),
                Ringtone("jazz_3"),
                Ringtone("jazz_4"),
                Ringtone("jazz_5"),
            ),
        ),
        RingtoneGroup(
            key = "christmas",
            ringtones = listOf(
                Ringtone("christmas_1"),
                Ringtone("christmas_2"),
                Ringtone("christmas_3"),
                Ringtone("christmas_4"),
                Ringtone("christmas_5"),
            ),
        ),
        RingtoneGroup(
            key = "calm",
            ringtones = listOf(
                Ringtone("calm_1"),
                Ringtone("calm_2"),
                Ringtone("calm_3"),
                Ringtone("calm_4"),
                Ringtone("calm_5"),
            ),
        ),
        RingtoneGroup(
            key = "hiphop",
            ringtones = listOf(
                Ringtone("hiphop_1"),
                Ringtone("hiphop_2"),
                Ringtone("hiphop_3"),
                Ringtone("hiphop_4"),
                Ringtone("hiphop_5"),
                Ringtone("hiphop_6"),
            ),
        ),
    )

    val all: List<Ringtone> = groups.flatMap { it.ringtones }

    private val ids: Set<String> = all.mapTo(HashSet()) { it.id }

    /** 지금 목록에 있는 id인지. */
    fun contains(id: String?): Boolean = id != null && id in ids

    /** 저장된 id에 맞는 소리. 목록에 없는 id(옛 곡, '랜덤', 진동만 등)는 기본 알람음으로 봐요. */
    fun find(id: String?): Ringtone = all.firstOrNull { it.id == id } ?: all.first { it.id == Alarm.DEFAULT_SOUND_ID }
}
