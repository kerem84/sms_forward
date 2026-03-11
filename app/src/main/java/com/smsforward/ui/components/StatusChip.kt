package com.smsforward.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smsforward.data.local.entity.ForwardStatus
import com.smsforward.ui.theme.Error
import com.smsforward.ui.theme.Success
import com.smsforward.ui.theme.Warning

@Composable
fun StatusChip(status: ForwardStatus, modifier: Modifier = Modifier) {
    val (label, icon, color) = when (status) {
        ForwardStatus.PENDING -> Triple("Bekliyor", Icons.Default.HourglassBottom, Warning)
        ForwardStatus.SENDING -> Triple("Gönderiliyor", Icons.Default.Send, MaterialTheme.colorScheme.primary)
        ForwardStatus.SENT -> Triple("Gönderildi", Icons.Default.CheckCircle, Success)
        ForwardStatus.FAILED -> Triple("Başarısız", Icons.Default.Error, Error)
    }

    AssistChip(
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        leadingIcon = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = color)
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.1f),
            labelColor = color
        ),
        border = null,
        modifier = modifier
    )
}
