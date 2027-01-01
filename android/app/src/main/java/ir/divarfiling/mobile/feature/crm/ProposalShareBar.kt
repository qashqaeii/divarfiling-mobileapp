package ir.divarfiling.mobile.feature.crm

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ir.divarfiling.mobile.core.design.DfIcons

@Composable
internal fun ProposalShareBar(
    channels: List<ContactShareChannel>,
    enabled: Boolean,
    send: (String) -> Unit,
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp, androidx.compose.ui.Alignment.CenterHorizontally)) {
        channels.distinctBy { it.key }.forEach { channel ->
            IconButton(onClick = { send(channel.key) }, enabled = enabled,
                modifier = Modifier.size(48.dp)) {
                val label = "ارسال با ${channel.label}"
                val tint = channel.accent.copy(alpha = if (enabled) 1f else .38f)
                val res = channel.iconRes
                if (res != null) Icon(painterResource(res), label, Modifier.size(24.dp), tint)
                else Icon(channel.vectorIcon ?: DfIcons.Send, label, Modifier.size(23.dp), tint)
            }
        }
        IconButton(onClick = { send("other") }, enabled = enabled) {
            Icon(DfIcons.Share2, "ارسال با برنامه‌های دیگر", Modifier.size(22.dp))
        }
        IconButton(onClick = { send("copy") }, enabled = enabled) {
            Icon(DfIcons.Copy, "کپی متن و لینک", Modifier.size(22.dp))
        }
    }
}
