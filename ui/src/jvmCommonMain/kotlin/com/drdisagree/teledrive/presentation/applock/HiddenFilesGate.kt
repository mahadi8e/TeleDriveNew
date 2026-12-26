package com.drdisagree.teledrive.presentation.applock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.presentation.platform.LocalHiddenFilesGate
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.collection_hidden_title
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.hidden_files_verify_biometric
import com.drdisagree.teledrive.resources.lock_unlock
import org.jetbrains.compose.resources.stringResource

/** Compose the hidden collection only after successful device-lock verification or an explicitly unsecured device. */
@Composable
internal fun HiddenFilesGate(
    onBack: () -> Unit,
    lockEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val gate = LocalHiddenFilesGate.current
    if (!lockEnabled || gate == null) {
        content()
        return
    }

    // Do not save an authorization across process recreation or navigation.
    var unlocked by remember { mutableStateOf(false) }
    if (unlocked) {
        content()
        return
    }

    var pending by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    val title = stringResource(Res.string.collection_hidden_title)
    val subtitle = stringResource(Res.string.hidden_files_verify_biometric)
    LaunchedEffect(attempt) {
        pending = true
        message = null
        gate.require(
            title = title,
            subtitle = subtitle,
            onDenied = { reason ->
                pending = false
                message = reason
            },
            onConfirmed = {
                pending = false
                unlocked = true
            }
        )
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(20.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(message ?: subtitle, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            Button(onClick = { attempt++ }, enabled = !pending) {
                Text(stringResource(Res.string.lock_unlock))
            }
            TextButton(onClick = onBack) { Text(stringResource(Res.string.common_back)) }
        }
    }
}
