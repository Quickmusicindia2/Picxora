package com.picxora.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picxora.app.data.local.BackendMode
import com.picxora.app.data.local.FirebaseConfig
import com.picxora.app.i18n.LocalStrings

@Composable
fun BackendConfigFields(
    backendMode: BackendMode,
    baseUrl: String,
    firebaseConfig: FirebaseConfig,
    isFirebaseBundled: Boolean,
    onSave: (BackendMode, String, FirebaseConfig) -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    val strings = LocalStrings.current
    var mode by remember(backendMode) { mutableStateOf(backendMode) }
    var urlDraft by remember(baseUrl) { mutableStateOf(baseUrl) }
    var apiKey by remember(firebaseConfig) { mutableStateOf(firebaseConfig.apiKey) }
    var appId by remember(firebaseConfig) { mutableStateOf(firebaseConfig.appId) }
    var projectId by remember(firebaseConfig) { mutableStateOf(firebaseConfig.projectId) }
    var storageBucket by remember(firebaseConfig) { mutableStateOf(firebaseConfig.storageBucket) }
    var saved by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == BackendMode.FIREBASE,
                onClick = { mode = BackendMode.FIREBASE; saved = false },
                label = { Text("Firebase") }
            )
            FilterChip(
                selected = mode == BackendMode.CUSTOM_SERVER,
                onClick = { mode = BackendMode.CUSTOM_SERVER; saved = false },
                label = { Text("Custom Server") }
            )
        }

        if (mode == BackendMode.FIREBASE) {
            if (isFirebaseBundled) {
                Text(
                    text = "✓ google-services.json detected. Firebase stores links & metadata; Cloudflare R2 Worker stores all binary photos/audio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = "Add google-services.json to android/app/ and rebuild, OR enter your Firebase Web/Android config below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = projectId,
                    onValueChange = { projectId = it; saved = false },
                    label = { Text("Project ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = appId,
                    onValueChange = { appId = it; saved = false },
                    label = { Text("App ID (1:...:android:...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it; saved = false },
                    label = { Text("API Key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = storageBucket,
                    onValueChange = { storageBucket = it; saved = false },
                    label = { Text("Storage Bucket (optional)") },
                    placeholder = { Text("project-id.appspot.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            OutlinedTextField(
                value = urlDraft,
                onValueChange = { urlDraft = it; saved = false },
                label = { Text(strings.serverUrlLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { urlDraft = "http://127.0.0.1:4000/"; saved = false },
                    label = { Text("Phone (127.0.0.1)") }
                )
                AssistChip(
                    onClick = { urlDraft = "http://10.0.2.2:4000/"; saved = false },
                    label = { Text("Emulator (10.0.2.2)") }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (onDismiss != null) {
                TextButton(onClick = onDismiss) { Text(strings.cancel) }
                Spacer(Modifier.width(8.dp))
            }
            Button(
                onClick = {
                    onSave(
                        mode,
                        urlDraft,
                        FirebaseConfig(apiKey, appId, projectId, storageBucket)
                    )
                    saved = true
                    onDismiss?.invoke()
                }
            ) {
                Text(if (saved) "✓ ${strings.save}" else strings.save)
            }
        }
    }
}

@Composable
fun BackendSettingsDialog(
    backendMode: BackendMode,
    baseUrl: String,
    firebaseConfig: FirebaseConfig,
    isFirebaseBundled: Boolean,
    onSave: (BackendMode, String, FirebaseConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.connectionSection, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                BackendConfigFields(
                    backendMode = backendMode,
                    baseUrl = baseUrl,
                    firebaseConfig = firebaseConfig,
                    isFirebaseBundled = isFirebaseBundled,
                    onSave = onSave,
                    onDismiss = onDismiss
                )
            }
        },
        confirmButton = {}
    )
}
