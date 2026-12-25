package org.cssnr.remotewallpaper.ui.screens

import android.webkit.URLUtil
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.cssnr.remotewallpaper.R
import org.cssnr.remotewallpaper.data.remote.Remote
import org.cssnr.remotewallpaper.ui.components.SettingsGroup
import org.cssnr.remotewallpaper.ui.components.SettingsTile
import org.cssnr.remotewallpaper.ui.theme.RemoteWallpaperTheme
import org.cssnr.remotewallpaper.ui.viewmodel.RemotesViewModel

private val FIELD_CORNER_RADIUS = 20.dp
private val HORIZONTAL_MARGIN = 16.dp

@Composable
fun AddRemoteRoute(
    onBack: () -> Unit,
    viewModel: RemotesViewModel = viewModel(),
) {
    RemoteFormRoute(
        remoteId = null,
        onBack = onBack,
        onSave = { url, lockScreen, homeScreen, enabled ->
            viewModel.addRemote(
                url = url,
                lockScreen = lockScreen,
                homeScreen = homeScreen,
                enabled = enabled,
                onDone = onBack,
            )
        },
        viewModel = viewModel,
    )
}

@Composable
fun EditRemoteRoute(
    remoteId: Long,
    onBack: () -> Unit,
    viewModel: RemotesViewModel = viewModel(),
) {
    RemoteFormRoute(
        remoteId = remoteId,
        onBack = onBack,
        onSave = { url, lockScreen, homeScreen, enabled ->
            viewModel.updateRemote(
                id = remoteId,
                url = url,
                lockScreen = lockScreen,
                homeScreen = homeScreen,
                enabled = enabled,
                onDone = onBack,
            )
        },
        viewModel = viewModel,
    )
}

@Composable
private fun RemoteFormRoute(
    remoteId: Long?,
    onBack: () -> Unit,
    onSave: (url: String, lockScreen: Boolean, homeScreen: Boolean, enabled: Boolean) -> Unit,
    viewModel: RemotesViewModel,
) {
    // Derived from the database rather than saved state: on recreation the LaunchedEffect reloads it.
    var initial by remember(remoteId) { mutableStateOf<Remote?>(null) }
    var loaded by remember(remoteId) { mutableStateOf(remoteId == null) }

    LaunchedEffect(remoteId) {
        initial = remoteId?.let { viewModel.getRemote(it) }
        loaded = true
    }

    if (!loaded) {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(title = { Text(stringResource(R.string.edit_remote_title)) })
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    if (remoteId != null && initial == null) {
        // Remote was deleted while the edit screen was open.
        LaunchedEffect(Unit) { onBack() }
        return
    }

    AddRemoteScreen(
        initial = initial,
        onBack = onBack,
        onSave = onSave,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRemoteScreen(
    onBack: () -> Unit,
    onSave: (url: String, lockScreen: Boolean, homeScreen: Boolean, enabled: Boolean) -> Unit,
    initial: Remote? = null,
    modifier: Modifier = Modifier,
) {
    val isEditing = initial != null
    var url by rememberSaveable(initial?.id) { mutableStateOf(initial?.url.orEmpty()) }
    var lockScreen by rememberSaveable(initial?.id) { mutableStateOf(initial?.lockScreen ?: true) }
    var homeScreen by rememberSaveable(initial?.id) { mutableStateOf(initial?.homeScreen ?: true) }
    var enabled by rememberSaveable(initial?.id) { mutableStateOf(initial?.enabled ?: true) }
    var urlError by rememberSaveable { mutableStateOf<Int?>(null) }
    // Focus the URL field once on a fresh add, never on edit or after state restoration.
    var shouldFocusUrl by rememberSaveable(initial?.id) { mutableStateOf(initial == null) }
    val urlFocusRequester = remember { FocusRequester() }
    LaunchedEffect(shouldFocusUrl) {
        if (shouldFocusUrl) {
            urlFocusRequester.requestFocus()
            shouldFocusUrl = false
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditing) R.string.edit_remote_title else R.string.add_remote_title,
                        ),
                    )
                },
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
                .padding(vertical = 12.dp),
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
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                    )
                },
                supportingText = urlError?.let { errorRes ->
                    { Text(stringResource(errorRes)) }
                },
                isError = urlError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(FIELD_CORNER_RADIUS),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    errorContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLeadingIconColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HORIZONTAL_MARGIN)
                    .focusRequester(urlFocusRequester),
            )

            SettingsGroup(
                tiles = listOf(
                    SettingsTile.Toggle(
                        icon = rememberVectorPainter(Icons.Filled.Lock),
                        title = stringResource(R.string.remote_lock_screen),
                        summary = stringResource(R.string.remote_lock_screen_summary),
                        checked = lockScreen,
                        onCheckedChange = { lockScreen = it },
                    ),
                    SettingsTile.Toggle(
                        icon = rememberVectorPainter(Icons.Filled.Home),
                        title = stringResource(R.string.remote_home_screen),
                        summary = stringResource(R.string.remote_home_screen_summary),
                        checked = homeScreen,
                        onCheckedChange = { homeScreen = it },
                    ),
                    SettingsTile.Toggle(
                        icon = rememberVectorPainter(Icons.Filled.CheckCircle),
                        title = stringResource(R.string.remote_enabled),
                        summary = stringResource(R.string.remote_enabled_summary),
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                    ),
                ),
            )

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
                    onSave(trimmed, lockScreen, homeScreen, enabled)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HORIZONTAL_MARGIN),
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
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
            onSave = { _, _, _, _ -> },
        )
    }
}
