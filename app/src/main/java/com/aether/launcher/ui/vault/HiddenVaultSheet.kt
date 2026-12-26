package com.aether.launcher.ui.vault

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aether.launcher.data.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenVaultSheet(
    allApps: List<InstalledApp>,
    hiddenPackages: Set<String>,
    requiredPin: String,
    onToggleHide: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var unlocked by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Hidden Apps Vault", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            if (!unlocked) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it },
                    label = { Text("Enter 4-digit PIN (Default: 1234)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (pin == requiredPin) {
                            unlocked = true
                            error = ""
                        } else {
                            error = "Incorrect PIN"
                            pin = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Unlock Vault") }
            } else {
                Text("Toggle apps to hide or restore from Home & Drawer:", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allApps, key = { it.packageName }) { app ->
                        val isHidden = hiddenPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(app.label, modifier = Modifier.weight(1f))
                            Switch(checked = isHidden, onCheckedChange = { onToggleHide(app.packageName) })
                        }
                    }
                }
            }
        }
    }
}
