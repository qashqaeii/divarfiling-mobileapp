package ir.divarfiling.mobile.feature.crm.components

import androidx.compose.runtime.Composable
import ir.divarfiling.mobile.core.design.components.DfContextHelp

@Composable
fun CrmContextHelp(title: String, sections: List<Pair<String, String>>) {
    DfContextHelp(title, sections)
}
