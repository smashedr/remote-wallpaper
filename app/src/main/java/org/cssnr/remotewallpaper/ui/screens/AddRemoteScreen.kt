package org.cssnr.remotewallpaper.ui.screens

import android.webkit.URLUtil
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.cssnr.remotewallpaper.R
import org.cssnr.remotewallpaper.data.remote.ScreenTarget
import org.cssnr.remotewallpaper.ui.theme.RemoteWallpaperTheme
import org.cssnr.remotewallpaper.ui.viewmodel.RemotesViewModel

@Composable
fun AddRemoteRoute(
    onBack: () -> Unit,
    viewModel: RemotesViewModel = viewModel(),
) {
    AddRemoteScreen(
        onBack = onBack,
        onSave = { url, target, enabled ->
            viewModel.addRemote(url = url, screenTarget = target, enabled = enabled, onDone = onBack)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRemoteScreen(
    onBack: () -> Unit,
    onSave: (url: String, screenTarget: ScreenTarget, enabled: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var url by rememberSaveable { mutableStateOf("") }
    var screenTarget by rememberSaveable { mutableStateOf(ScreenTarget.SYSTEM) }
    var enabled by rememberSaveable { mutableStateOf(true) }
    var urlError by rememberSaveable { mutableStateOf<Int?>(null) }
    var targetMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_remote_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = {
                    url = it
                    urlError = null
                },
                label = { Text(stringResource(R.string.remote_url)) },
                placeholder = { Text(stringResource(R.string.remote_url_placeholder)) },
                supportingText = {
                    val errorRes = urlError
                    if (errorRes != null) {
                        Text(stringResource(errorRes))
                    }
                },
                isError = urlError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = screenTargetLabel(screenTarget),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.remote_screen_target)) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                // Overlay to capture taps without fighting the text field focus.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { targetMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = targetMenuExpanded,
                    onDismissRequest = { targetMenuExpanded = false },
                ) {
                    ScreenTarget.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(screenTargetLabel(option)) },
                            onClick = {
                                screenTarget = option
                                targetMenuExpanded = false
                            },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.remote_enabled),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.remote_enabled_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val trimmed = url.trim()
                    val error = when {
                        trimmed.isEmpty() -> R.string.remote_url_required
                        !isValidHttpUrl(trimmed) -> R.string.remote_url_invalid
                        else -> null
                    }
                    if (error != null) {
                        urlError = error
                        return@Button
                    }
                    onSave(trimmed, screenTarget, enabled)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

@Composable
private fun screenTargetLabel(target: ScreenTarget): String = when (target) {
    ScreenTarget.SYSTEM -> stringResource(R.string.remote_screen_system)
    ScreenTarget.HOME -> stringResource(R.string.remote_screen_home)
    ScreenTarget.LOCK -> stringResource(R.string.remote_screen_lock)
    ScreenTarget.BOTH -> stringResource(R.string.remote_screen_both)
}

private fun isValidHttpUrl(value: String): Boolean {
    val lower = value.lowercase()
    return (lower.startsWith("http://") || lower.startsWith("https://")) && URLUtil.isValidUrl(value)
}

@Preview(showBackground = true)
@Composable
private fun AddRemoteScreenPreview() {
    RemoteWallpaperTheme {
        AddRemoteScreen(
            onBack = {},
            onSave = { _, _, _ -> },
        )
    }
}
