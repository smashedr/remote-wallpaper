package org.cssnr.remotewallpaper.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.cssnr.remotewallpaper.R
import org.cssnr.remotewallpaper.data.remote.Remote
import org.cssnr.remotewallpaper.data.remote.ScreenTarget
import org.cssnr.remotewallpaper.ui.theme.RemoteWallpaperTheme
import org.cssnr.remotewallpaper.ui.viewmodel.RemotesViewModel

@Composable
fun RemotesRoute(
    onAddRemote: () -> Unit,
    viewModel: RemotesViewModel = viewModel(),
) {
    val remotes by viewModel.remotes.collectAsStateWithLifecycle()
    RemotesScreen(
        remotes = remotes,
        onAddRemote = onAddRemote,
        onToggleEnabled = viewModel::setEnabled,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemotesScreen(
    remotes: List<Remote>,
    onAddRemote: () -> Unit,
    onToggleEnabled: (Remote, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.remotes)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddRemote) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_remote),
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        if (remotes.isEmpty()) {
            EmptyRemotesState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(remotes, key = { it.id }) { remote ->
                    RemoteListItem(
                        remote = remote,
                        onToggleEnabled = { onToggleEnabled(remote, it) },
                    )
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun EmptyRemotesState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Cloud,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.remotes_empty_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.remotes_empty_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RemoteListItem(
    remote: Remote,
    onToggleEnabled: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = remote.url,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = screenTargetLabel(remote.screenTarget),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = remote.enabled,
                onCheckedChange = onToggleEnabled,
            )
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

@Preview(showBackground = true)
@Composable
private fun RemotesScreenPreview() {
    RemoteWallpaperTheme {
        RemotesScreen(
            remotes = listOf(
                Remote(id = 1, url = "https://example.com/wallpaper.jpg", screenTargetName = ScreenTarget.BOTH.name),
                Remote(id = 2, url = "https://picsum.photos/1080/1920", screenTargetName = ScreenTarget.SYSTEM.name, enabled = false),
            ),
            onAddRemote = {},
            onToggleEnabled = { _, _ -> },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RemotesScreenEmptyPreview() {
    RemoteWallpaperTheme {
        RemotesScreen(
            remotes = emptyList(),
            onAddRemote = {},
            onToggleEnabled = { _, _ -> },
        )
    }
}
