package ir.divarfiling.mobile.core.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import ir.divarfiling.mobile.core.design.AppSpacing
import ir.divarfiling.mobile.core.design.DfIcons

@Composable
fun DfContextHelp(title: String, sections: List<Pair<String, String>>) {
    if (sections.isEmpty()) return
    var open by rememberSaveable(title) { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(DfIcons.Info, contentDescription = "راهنمای $title")
    }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text("راهنمای $title", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                sections.forEach { (heading, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                        Text(heading, style = MaterialTheme.typography.titleSmall)
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("بستن") } },
    )
}
