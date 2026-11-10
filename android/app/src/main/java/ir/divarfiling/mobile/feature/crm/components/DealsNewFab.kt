package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Legacy entry point kept for navigation parity; delegates to the opaque premium CTA. */
@Composable
fun DealsNewFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DealsSolidButton(
        text = "+ معامله جدید",
        onClick = onClick,
        modifier = modifier,
    )
}
