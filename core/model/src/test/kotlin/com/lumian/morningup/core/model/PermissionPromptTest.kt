package com.lumian.morningup.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PermissionPromptTest {
    private fun report(vararg off: AlarmPermission) =
        PermissionReport(AlarmPermission.entries.associateWith { it !in off })

    @Test
    fun allOn_noBanner() {
        assertThat(report().banner).isNull()
    }

    @Test
    fun notificationsAndOverlayOff_isH2_1() {
        assertThat(report(AlarmPermission.Notifications, AlarmPermission.Overlay, AlarmPermission.Battery).banner)
            .isEqualTo(PermissionBanner.NotificationsAndOverlay)
    }

    @Test
    fun order_overlayThenNotificationsThenFullScreenThenBattery() {
        assertThat(report(AlarmPermission.Notifications, AlarmPermission.FullScreen).banner)
            .isEqualTo(PermissionBanner.Notifications)
        assertThat(report(AlarmPermission.Overlay, AlarmPermission.FullScreen, AlarmPermission.Battery).banner)
            .isEqualTo(PermissionBanner.Overlay)
        assertThat(report(AlarmPermission.FullScreen, AlarmPermission.Battery).banner)
            .isEqualTo(PermissionBanner.FullScreen)
        assertThat(report(AlarmPermission.Battery).banner).isEqualTo(PermissionBanner.Battery)
    }

    @Test
    fun locationDndAccessVolumeOff_noBanner() {
        val r = report(AlarmPermission.Location, AlarmPermission.DoNotDisturb, AlarmPermission.AlarmVolume)
        assertThat(r.banner).isNull()
        assertThat(r.bannerMore).isEqualTo(0)
    }

    @Test
    fun exactAlarmOff_bannerBeforeBattery() {
        // 정확한 알람은 안드로이드 12에서만 꺼질 수 있어요(TSK-177 답 8).
        assertThat(report(AlarmPermission.ExactAlarm, AlarmPermission.Battery).banner)
            .isEqualTo(PermissionBanner.ExactAlarm)
        assertThat(report(AlarmPermission.FullScreen, AlarmPermission.ExactAlarm).banner)
            .isEqualTo(PermissionBanner.FullScreen)
    }

    @Test
    fun restrictedThenSilenced_comeFirst_andCountOthers() {
        val all = report(AlarmPermission.Notifications, AlarmPermission.Overlay, AlarmPermission.Battery)
            .copy(backgroundRestricted = true, alarmsSilenced = true)
        assertThat(all.banners).containsExactly(
            PermissionBanner.BatteryRestricted,
            PermissionBanner.AlarmsSilenced,
            PermissionBanner.NotificationsAndOverlay,
            PermissionBanner.Battery,
        ).inOrder()
        assertThat(all.bannerMore).isEqualTo(3)
        val silenced = report(AlarmPermission.Battery).copy(alarmsSilenced = true)
        assertThat(silenced.banner).isEqualTo(PermissionBanner.AlarmsSilenced)
        assertThat(silenced.bannerMore).isEqualTo(1)
    }

    @Test
    fun mergedCount_matchesListSheetRows() {
        // ISS-191: 알림, 다른 앱 위 표시, 배터리가 꺼지면 띠는 '권한 3개', 시트도 3줄이에요.
        val r = report(AlarmPermission.Notifications, AlarmPermission.Overlay, AlarmPermission.Battery)
        assertThat(r.offPermissions).hasSize(3)
        assertThat(r.bannerMore + 1).isEqualTo(r.offPermissions.size)
        // 알림과 다른 앱 위 표시만 꺼지면 H2-1 한 띠 그대로예요(합치지 않음).
        assertThat(report(AlarmPermission.Notifications, AlarmPermission.Overlay).bannerMore).isEqualTo(0)
    }

    @Test
    fun startSteps_batteryOptional_deviceStatesNone_othersRequired() {
        assertThat(PermissionBanner.Battery.startStep).isEqualTo(PermissionStep.Optional)
        val noSheet =
            setOf(PermissionBanner.BatteryRestricted, PermissionBanner.AlarmsSilenced, PermissionBanner.ExactAlarm)
        noSheet.forEach { assertThat(it.startStep).isNull() }
        PermissionBanner.entries.filter { it != PermissionBanner.Battery && it !in noSheet }.forEach {
            assertThat(it.startStep).isEqualTo(PermissionStep.Required)
        }
    }

    @Test
    fun openingStep_skipsRequiredWhenAllRequiredOn() {
        assertThat(report(AlarmPermission.Battery).openingStep(PermissionStep.Required))
            .isEqualTo(PermissionStep.Optional)
    }

    @Test
    fun openingStep_optionalRequestStartsAtRequiredWhenRequiredOff() {
        assertThat(report(AlarmPermission.Overlay, AlarmPermission.Battery).openingStep(PermissionStep.Optional))
            .isEqualTo(PermissionStep.Required)
    }

    @Test
    fun openingStep_nothingToShow() {
        assertThat(report().openingStep(PermissionStep.Required)).isNull()
        assertThat(report().openingStep(PermissionStep.Optional)).isEqualTo(PermissionStep.Optional)
    }

    @Test
    fun stepAfterRequired_closesWhenOptionalAlreadyOn() {
        assertThat(report().stepAfterRequired()).isNull()
        assertThat(report(AlarmPermission.Location).stepAfterRequired()).isEqualTo(PermissionStep.Optional)
    }

    @Test
    fun saveWarning_silencedFirst_thenCannotDismiss_onlyWhenBothOff() {
        assertThat(report().saveWarning).isNull()
        assertThat(report(AlarmPermission.Notifications).saveWarning).isNull()
        assertThat(report(AlarmPermission.Overlay, AlarmPermission.FullScreen).saveWarning).isNull()
        assertThat(report(AlarmPermission.Notifications, AlarmPermission.Overlay).saveWarning)
            .isEqualTo(SaveWarning.CannotDismiss)
        val both = report(AlarmPermission.Notifications, AlarmPermission.Overlay).copy(alarmsSilenced = true)
        assertThat(both.saveWarning).isEqualTo(SaveWarning.AlarmsSilenced)
    }

    @Test
    fun offPermissions_mergedSheetRows_inBannerOrder_oneRowEach() {
        val r = PermissionReport(
            AlarmPermission.entries.associateWith { it != AlarmPermission.Battery && it != AlarmPermission.ExactAlarm },
            backgroundRestricted = true,
            alarmsSilenced = true,
        )
        assertThat(r.offPermissions)
            .containsExactly(AlarmPermission.Battery, AlarmPermission.DoNotDisturb, AlarmPermission.ExactAlarm)
            .inOrder()
        assertThat(r.isFixed(AlarmPermission.DoNotDisturb)).isFalse()
        assertThat(report(AlarmPermission.Notifications, AlarmPermission.Overlay).offPermissions)
            .containsExactly(AlarmPermission.Notifications, AlarmPermission.Overlay)
            .inOrder()
    }

    @Test
    fun isFixed_batteryNeedsRestrictionLifted() {
        val r = PermissionReport(AlarmPermission.entries.associateWith { true }, backgroundRestricted = true)
        assertThat(r.isFixed(AlarmPermission.Battery)).isFalse()
        assertThat(report().isFixed(AlarmPermission.Battery)).isTrue()
    }
}
