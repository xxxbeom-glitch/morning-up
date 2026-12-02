package com.lumian.morningup.feature.settings

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumian.morningup.core.alarm.PermissionSettings
import com.lumian.morningup.core.alarm.weather.WeatherRepository
import com.lumian.morningup.core.designsystem.component.MorningModalSheet
import com.lumian.morningup.core.designsystem.component.MorningOverlay
import com.lumian.morningup.core.designsystem.component.MorningSettingRow
import com.lumian.morningup.core.designsystem.component.SettingRowState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** P5 위치 권한 시트 시험 태그. */
const val WEATHER_SHEET_TAG = "weather_location_sheet"

/** T1 '날씨 애니메이션' 카드. 위치 권한과 '배경 애니메이션' 켜고 끄기를 날씨 저장소에 이어요. */
@HiltViewModel
class WeatherSettingsViewModel @Inject constructor(private val weather: WeatherRepository) : ViewModel() {
    val enabled: StateFlow<Boolean> = weather.enabled
    val locationGranted: StateFlow<Boolean> = weather.locationGranted

    fun setEnabled(on: Boolean) = weather.setEnabled(on)

    fun refresh() = weather.refresh(force = false)
}

/**
 * T1 '날씨 테마' 줄(피그마 `1455:34417`, ISS-077). 설정 메인 둘째 카드 안 토글 한 줄이에요. '위치 권한' 줄은 빼고
 * 위치는 '권한' 화면 '선택 권한' 카드에만 둬요(결정 130 보충 2).
 * 권한 없이 토글을 켜면 P5 바텀시트(확정 장 1418:71916, 위치 권한 움직임)를 먼저 띄우고, '위치 권한 허용'에서 시스템 요청 창으로 물어요.
 * 거절되면(두 번 거절해 시스템이 더 묻지 않는 경우 포함) 앱 정보 화면으로 보내요.
 */
@Composable
internal fun WeatherRow(modifier: Modifier = Modifier, viewModel: WeatherSettingsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val enabled by viewModel.enabled.collectAsStateWithLifecycle()
    val granted by viewModel.locationGranted.collectAsStateWithLifecycle()
    var asking by remember { mutableStateOf(false) }
    var turnOnAfterGrant by remember { mutableStateOf(false) }
    val openAppDetails = {
        PermissionSettings.open(
            context,
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()),
        )
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        viewModel.refresh()
        if (ok && turnOnAfterGrant) viewModel.setEnabled(true)
        if (!ok) openAppDetails()
        turnOnAfterGrant = false
    }
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    MorningSettingRow(
        label = stringResource(R.string.settings_weather_motion),
        value = null,
        state = if (enabled && granted) SettingRowState.On else SettingRowState.Off,
        modifier = modifier,
        onCheckedChange = { on ->
            when {
                !on -> viewModel.setEnabled(false)
                granted -> viewModel.setEnabled(true)
                else -> {
                    turnOnAfterGrant = true
                    asking = true
                }
            }
        },
    )
    if (asking) {
        val close = {
            asking = false
            turnOnAfterGrant = false
        }
        MorningOverlay {
            MorningModalSheet(visible = true, onDismiss = close, tag = WEATHER_SHEET_TAG) {
                MotionSheetBody(
                    title = stringResource(R.string.weather_sheet_title),
                    message = stringResource(R.string.weather_sheet_msg),
                    confirmLabel = stringResource(R.string.weather_sheet_allow),
                    onConfirm = {
                        asking = false
                        request.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    onClose = close,
                ) { LocationPermissionMotion() }
            }
        }
    }
}
