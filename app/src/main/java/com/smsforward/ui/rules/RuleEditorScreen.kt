package com.smsforward.ui.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleEditorScreen(
    ruleId: Long,
    onNavigateBack: () -> Unit,
    viewModel: RuleEditorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(ruleId) { viewModel.loadRule(ruleId) }
    LaunchedEffect(state.isSaved) { if (state.isSaved) onNavigateBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Kural Düzenle" else "Yeni Kural") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.save() },
                icon = { Icon(Icons.Default.Save, null) },
                text = { Text("Kaydet") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.label,
                onValueChange = viewModel::updateLabel,
                label = { Text("Kural Adı") },
                placeholder = { Text("Örn: Banka SMS'leri") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.senderFilter,
                onValueChange = viewModel::updateSenderFilter,
                label = { Text("Gönderen Filtresi") },
                placeholder = { Text("* = tümü, veya numara") },
                supportingText = { Text("* tüm numaraları eşler. Belirli numara veya pattern girin.") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.contentFilter,
                onValueChange = viewModel::updateContentFilter,
                label = { Text("İçerik Filtresi (Opsiyonel)") },
                placeholder = { Text("Anahtar kelime") },
                supportingText = { Text("Boş bırakılırsa tüm mesajlar eşlenir") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.recipientEmails,
                onValueChange = viewModel::updateRecipientEmails,
                label = { Text("Alıcı E-postalar") },
                placeholder = { Text("a@b.com, c@d.com") },
                supportingText = { Text("Virgülle ayırarak birden fazla e-posta girebilirsiniz") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.emailSubjectTemplate,
                onValueChange = viewModel::updateSubjectTemplate,
                label = { Text("E-posta Konu Şablonu") },
                supportingText = { Text("{sender} ve {date} placeholder'ları kullanılabilir") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Aktif", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = state.isEnabled, onCheckedChange = viewModel::updateEnabled)
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
