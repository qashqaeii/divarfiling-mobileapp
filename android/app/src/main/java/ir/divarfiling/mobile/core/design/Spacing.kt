package ir.divarfiling.mobile.core.design

import androidx.compose.ui.unit.dp

object AppSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 40.dp

    val screenHorizontal = 16.dp
    val sectionGap = md
    val cardPadding = sm
    val cardGap = xs
    val titleSubtitleGap = xxs
    val iconTextGap = xs
    val listRowMinHeight = 64.dp
    val bottomNavHeight = 64.dp
    /** Minimum touch height for each primary navigation destination. */
    val bottomNavItemMinHeight = 56.dp
    /** Small selected-state indicator; no bulky icon background. */
    val bottomNavIndicatorWidth = 20.dp
    val bottomNavIndicatorHeight = 3.dp
    val fabClearance = 88.dp
    /** حداقل فاصله اسکرول لیست وقتی FAB extended روی همان Scaffold است */
    val listScrollBelowExtendedFab = fabClearance + md
    /** فاصله پایین لیست وقتی Sticky Action Bar ثابت روی محتوا قرار دارد */
    val stickyBarClearance = 96.dp
    val sheetFooterInset = 24.dp
}

typealias DfSpacing = AppSpacing
