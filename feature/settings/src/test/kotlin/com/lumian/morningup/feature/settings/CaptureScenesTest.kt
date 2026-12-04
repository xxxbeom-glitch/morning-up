package com.lumian.morningup.feature.settings

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CaptureScenesTest {
    private val all = with(CaptureScenes) {
        listOf(dnd, sleep, battery, powerSaving, volume, fullScreen, overlay)
    }

    @Test
    fun sceneCounts_matchFigma1816_26366() {
        assertThat(all.map { it.size }).containsExactly(3, 7, 3, 7, 3, 2, 2).inOrder()
    }

    @Test
    fun firstSceneHasTap_lastSceneIsResultWithoutTap() {
        all.forEach { scenes ->
            assertThat(scenes.first().tapX).isNotNull()
            assertThat(scenes.last().tapX).isNull()
        }
    }
}
