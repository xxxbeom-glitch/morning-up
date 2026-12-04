package com.lumian.morningup.core.alarm

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.net.toUri
import com.lumian.morningup.core.model.AlarmPermission
import timber.log.Timber

/**
 * 권한 줄을 누르면 여는 기기 설정 화면(결정 126 줄별 이동 표). 기기마다 없는 화면이 있어서,
 * 열리지 않으면 앱 정보 화면으로 대신 보내요. 배터리가 꺼져 있을 때는 [batteryRequestIntent]로 시스템 확인 창을 띄워요(결정 112).
 */
object PermissionSettings {
    fun intentFor(context: Context, permission: AlarmPermission): Intent {
        val pkg = "package:${context.packageName}".toUri()
        return when (permission) {
            AlarmPermission.ExactAlarm ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg)
                } else {
                    appDetails(context)
                }
            AlarmPermission.Battery -> Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            AlarmPermission.DoNotDisturb -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            AlarmPermission.AlarmVolume -> Intent(Settings.ACTION_SOUND_SETTINGS)
            AlarmPermission.Notifications ->
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            AlarmPermission.FullScreen ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg)
                } else {
                    appDetails(context)
                }
            AlarmPermission.Overlay -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg)
            AlarmPermission.PowerGuard -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            AlarmPermission.Location -> appDetails(context)
        }
    }

    /** 시스템 확인 창 '배터리 사용 제한을 해제할까요?'(결정 112). */
    fun batteryRequestIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:${context.packageName}".toUri())

    /**
     * 앱 하나가 아니라 앱 목록으로 열리는 화면인지. 떠날 때 '목록에서 이르나를 찾아 켜 주세요'를 띄워요(결정 126).
     * 다른 앱 위에 표시는 안드로이드 11부터 목록으로 열려요.
     */
    fun opensList(permission: AlarmPermission): Boolean = when (permission) {
        AlarmPermission.DoNotDisturb -> true
        AlarmPermission.Overlay -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        else -> false
    }

    /**
     * 삼성 '절전 예외 앱'을 바로 누를 수 있는 '백그라운드 앱 사용 제한' 화면(ISS-173).
     * 그 화면이 없거나 막힌 기기는 배터리 첫 화면, 그마저 없으면 앱 정보 화면이에요.
     * 이미 열려 있던 배터리 화면이 아래로 내려간 채 되살아나지 않게 새로 열어요(ISS-164).
     */
    fun samsungSleepIntents(): List<Intent> = listOf(
        SAMSUNG_APP_POWER_MANAGEMENT,
        SAMSUNG_BATTERY,
    ).map { cls ->
        Intent().setClassName(SAMSUNG_DEVICE_CARE, cls).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
    }

    /** 앞에서부터 열리는 첫 화면을 열어요. 다 안 되면 앱 정보 화면이에요. */
    fun openFirst(context: Context, intents: List<Intent>): Boolean =
        intents.any { start(context, it) } || start(context, appDetails(context))

    /**
     * 방해 금지 모드 화면('알람 및 소리 > 알람'이 있는 곳). 권한 허용 앱 목록이 아니에요(ISS-164).
     * 설정 앱이 이미 떠 있어도 옛 화면이 보이지 않게 새로 열어요.
     */
    fun zenModeIntent(): Intent = Intent(ZEN_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)

    val isSamsung: Boolean get() = Build.MANUFACTURER.equals("samsung", ignoreCase = true)

    /**
     * 그 설정 화면을 열어요. 화면이 없거나 막혀 있으면 앱 정보 화면으로 보내요.
     * 앱 정보 화면마저 못 열면 false예요(나중용 권한 시트는 이때 '설정을 열지 못했어요' 토스트를 띄워요).
     */
    fun open(context: Context, intent: Intent): Boolean = start(context, intent) || start(context, appDetails(context))

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        Timber.w(e, "settings screen missing: %s", intent.action)
        false
    } catch (e: SecurityException) {
        Timber.w(e, "settings screen blocked: %s", intent.action)
        false
    }

    private const val ZEN_MODE_SETTINGS = "android.settings.ZEN_MODE_SETTINGS"
    private const val SAMSUNG_DEVICE_CARE = "com.samsung.android.lool"
    private const val SAMSUNG_APP_POWER_MANAGEMENT =
        "com.samsung.android.sm.battery.ui.setting.AppPowerManagementActivity"
    private const val SAMSUNG_BATTERY = "com.samsung.android.sm.battery.ui.BatteryActivity"

    fun appDetails(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
}
