package com.lumian.morningup.core.ui

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 결정 277(TSK-514): 홈 하늘은 라이트면 하루 종일 한낮(해), 다크면 하루 종일 밤(달, 별)이에요. */
class HomeSkySceneModeTest {

    private val hours = (0 until 24).map { LocalTime.of(it, 30) }

    @Test
    fun light_isNoonWithSun_allDay() {
        hours.forEach {
            assertEquals(SkyScene.Noon, skySceneAt(it, dark = false))
            assertFalse(showsMoon(it, dark = false))
        }
    }

    @Test
    fun dark_isNightWithMoon_allDay() {
        hours.forEach {
            assertEquals(SkyScene.Night, skySceneAt(it, dark = true))
            assertTrue(showsMoon(it, dark = true))
        }
    }
}
