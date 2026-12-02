package com.lumian.morningup.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun dimen(name: String): Dp = DimensionTokens.getValue(name).dp

/** 피그마 `Dimension` 모음. 이름은 피그마 이름의 낙타 표기예요. */
@Immutable
object MorningDimens {
    val space4 = dimen("space/4")
    val space8 = dimen("space/8")
    val space12 = dimen("space/12")
    val space16 = dimen("space/16")
    val space20 = dimen("space/20")
    val space24 = dimen("space/24")
    val space32 = dimen("space/32")
    val space40 = dimen("space/40")
    val space48 = dimen("space/48")

    /** 미션 단어 칸 위아래(피그마 `space/28`, M1 `372:7154`). */
    val space28 = dimen("space/28")

    /** 12-02 [디자인 83]이 피그마 남은 간격을 값 그대로 묶으려고 더한 변수(ISS-110). 4의 배수 밖 값도 피그마와 같은 이름으로 써요. */
    val space2 = dimen("space/2")
    val space6 = dimen("space/6")

    /** 피그마 `space/4-9` 4.9(옛 홈 0.7배 축소 미리보기 알람 줄 사이). */
    val space4Point9 = dimen("space/4-9")
    val space5 = dimen("space/5")
    val space7 = dimen("space/7")
    val space10 = dimen("space/10")
    val space14 = dimen("space/14")
    val space18 = dimen("space/18")
    val space25 = dimen("space/25")
    val space26 = dimen("space/26")
    val space36 = dimen("space/36")
    val space60 = dimen("space/60")
    val space120 = dimen("space/120")

    /** 미션 키 높이(피그마 `size/mission-key-h`, `373:7596`). */
    val sizeMissionKeyH = dimen("size/mission-key-h")

    /** 편집 미션 칸 높이(피그마 `size/mission-slot-h`, Mission Slot `524:11923`). 폭은 줄을 4칸으로 나눠요. */
    val sizeMissionSlotH = dimen("size/mission-slot-h")

    val layoutScreenMargin = dimen("layout/screen-margin")
    val layoutCardGap = dimen("layout/card-gap")
    val layoutCardPadding = dimen("layout/card-padding")
    val layoutHeaderTop = dimen("layout/header-top")

    /**
     * 화면 가운데 팝업(Dialog `137:709`, Wake Dialog `286:7376`)의 좌우 여백. 화면 폭에서 양옆 24씩 빼요
     * (360 폭이면 312). 결정 249(11-28, Material 3 기준). 최소 280, 최대 560.
     */
    val dialogScreenMargin = dimen("space/24")
    val dialogMinWidth = 280.dp
    val dialogMaxWidth = 560.dp

    val radiusCard = dimen("radius/card")
    val radiusTile = dimen("radius/tile")
    val radiusButton = dimen("radius/button")
    val radiusChip = dimen("radius/chip")
    val radiusCheckbox = dimen("radius/checkbox")
    val radiusFull = dimen("radius/full")

    /** 미션 답 줄, 입력칸 모서리(피그마 `radius/16`, `373:7609`). */
    val radius16 = dimen("radius/16")

    val sizeRow = dimen("size/row")
    val sizeRowPlain = dimen("size/row-plain")

    /** 두 줄(이름과 값) 줄 높이 54(피그마 Setting Row Show Value=Yes `112:105`). */
    val sizeRowTall = dimen("size/row-tall")
    val sizeButton = dimen("size/button")
    val sizeButtonLg = dimen("size/button-lg")
    val sizeButtonCircle = dimen("size/button-circle")
    val sizeChip = dimen("size/chip")
    val sizeIconBox = dimen("size/icon-box")
    val sizeCheckbox = dimen("size/checkbox")
    val sizeSwitchW = dimen("size/switch-w")
    val sizeSwitchH = dimen("size/switch-h")
    val sizeSwitchSmW = dimen("size/switch-sm-w")
    val sizeSwitchSmH = dimen("size/switch-sm-h")
    val sizeSwitchInset = dimen("size/switch-inset")

    val iconSm = dimen("icon/sm")
    val iconMd = dimen("icon/md")
    val iconLg = dimen("icon/lg")

    /** 시간 드럼롤 칸 폭(피그마 S0 `1692:13081`): 오전오후 76(오른쪽 16 띄움), 시와 분 60, 쌍점 28. */
    val sizeDrumrollAmpmW = dimen("size/drumroll-ampm-w")
    val sizeDrumrollNumberW = dimen("size/drumroll-number-w")
    val sizeDrumrollColonW = dimen("size/drumroll-colon-w")
}
