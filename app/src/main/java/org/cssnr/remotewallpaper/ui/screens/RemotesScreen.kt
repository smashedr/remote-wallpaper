package org.cssnr.remotewallpaper.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.charlex.compose.RevealDirection
import de.charlex.compose.RevealSwipe
import de.charlex.compose.RevealValue
import de.charlex.compose.rememberRevealState
import de.charlex.compose.reset
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.cssnr.remotewallpaper.R
import org.cssnr.remotewallpaper.data.remote.Remote
import org.cssnr.remotewallpaper.ui.theme.RemoteWallpaperTheme
import org.cssnr.remotewallpaper.ui.viewmodel.RemotesViewModel

@Composable
fun RemotesRoute(
    onAddRemote: () -> Unit,
    onEditRemote: (Long) -> Unit,
    viewModel: RemotesViewModel = viewModel(),
) {
    val remotes by viewModel.remotes.collectAsStateWithLifecycle()
    RemotesScreen(
        remotes = remotes,
        onAddRemote = onAddRemote,
        onEditRemote = onEditRemote,
        onToggleEnabled = viewModel::setEnabled,
        onDelete = viewModel::delete,
        onDeleteSelected = viewModel::deleteByIds,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemotesScreen(
    remotes: List<Remote>,
    onAddRemote: () -> Unit,
    onEditRemote: (Long) -> Unit,
    onToggleEnabled: (Remote, Boolean) -> Unit,
    onDelete: (Remote) -> Unit,
    onDeleteSelected: (Set<Long>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIds = rememberSaveable { mutableStateListOf<Long>() }
    val selectionActive = selectedIds.isNotEmpty()
    val allSelected = remotes.isNotEmpty() && selectedIds.size == remotes.size
    var revealedItemId by rememberSaveable { mutableStateOf<Long?>(null) }
    var pendingDelete by remember { mutableStateOf<Remote?>(null) }
    var pendingBulkDelete by remember { mutableStateOf(false) }

    fun clearSelection() {
        selectedIds.clear()
        revealedItemId = null
    }

    BackHandler(enabled = selectionActive) {
        clearSelection()
    }

    // Keep selection in sync when remotes are deleted elsewhere.
    LaunchedEffect(remotes) {
        selectedIds.retainAll(remotes.mapTo(mutableSetOf()) { it.id })
    }

    // Any open swipe is dismissed as soon as selection mode begins.
    LaunchedEffect(selectionActive) {
        if (selectionActive) revealedItemId = null
    }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.remotes)) }) },
        floatingActionButton = {
            if (selectionActive) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    floatingActionButton = {
                        FloatingToolbarDefaults.VibrantFloatingActionButton(
                            onClick = { clearSelection() },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cancel_selection),
                            )
                        }
                    },
                    colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.remotes_selected_count,
                            selectedIds.size,
                            selectedIds.size,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    IconButton(
                        onClick = {
                            if (allSelected) {
                                clearSelection()
                            } else {
                                selectedIds.clear()
                                selectedIds.addAll(remotes.map { it.id })
                            }
                        },
                    ) {
                        Icon(
                            imageVector = if (allSelected) Icons.Filled.Deselect else Icons.Filled.SelectAll,
                            contentDescription = stringResource(
                                if (allSelected) R.string.deselect_all else R.string.select_all,
                            ),
                        )
                    }
                    IconButton(onClick = { pendingBulkDelete = true }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.delete),
                        )
                    }
                }
            } else {
                FloatingActionButton(onClick = onAddRemote) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.add_remote),
                    )
                }
            }
        },
        floatingActionButtonPosition = if (selectionActive) FabPosition.Center else FabPosition.End,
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
                    val revealScope = rememberCoroutineScope()
                    val revealState = rememberRevealState(
                        maxRevealDp = 160.dp,
                        directions = setOf(RevealDirection.StartToEnd),
                    )
                    LaunchedEffect(revealState) {
                        snapshotFlow { revealState.anchoredDraggableState.currentValue }
                            .distinctUntilChanged()
                            .collect { value ->
                                if (value != RevealValue.Default) {
                                    revealedItemId = remote.id
                                } else if (revealedItemId == remote.id) {
                                    revealedItemId = null
                                }
                            }
                    }
                    LaunchedEffect(revealedItemId, selectionActive) {
                        if ((revealedItemId != remote.id || selectionActive) &&
                            revealState.anchoredDraggableState.currentValue != RevealValue.Default
                        ) {
                            revealState.reset()
                        }
                    }
                    val isSelected = remote.id in selectedIds
                    RevealSwipe(
                        modifier = Modifier.fillMaxWidth(),
                        state = revealState,
                        coroutineScope = revealScope,
                        enableSwipe = !selectionActive,
                        onContentClick = {
                            if (selectionActive) {
                                if (isSelected) {
                                    selectedIds.remove(remote.id)
                                } else {
                                    selectedIds.add(remote.id)
                                }
                            } else {
                                onToggleEnabled(remote, !remote.enabled)
                            }
                        },
                        onContentLongClick = {
                            if (!selectionActive) {
                                selectedIds.clear()
                                selectedIds.add(remote.id)
                                revealedItemId = null
                            }
                        },
                        backgroundStartActionLabel = stringResource(R.string.remote_actions),
                        backgroundEndActionLabel = null,
                        backgroundCardStartColor = Color.Transparent,
                        backgroundCardEndColor = Color.Transparent,
                        shape = MaterialTheme.shapes.medium,
                        card = { shape, content ->
                            Card(
                                modifier = Modifier.matchParentSize(),
                                colors = CardDefaults.cardColors(
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    containerColor = Color.Transparent,
                                ),
                                shape = shape,
                                content = content,
                            )
                        },
                        hiddenContentStart = {
                            Row(modifier = Modifier.fillMaxSize()) {
                                SwipeActionButton(
                                    modifier = Modifier.weight(1f),
                                    background = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    icon = Icons.Filled.Edit,
                                    label = stringResource(R.string.edit),
                                    onClick = {
                                        revealScope.launch { revealState.reset() }
                                        onEditRemote(remote.id)
                                    },
                                )
                                SwipeActionButton(
                                    modifier = Modifier.weight(1f),
                                    background = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                    icon = Icons.Filled.Delete,
                                    label = stringResource(R.string.delete),
                                    onClick = {
                                        revealScope.launch { revealState.reset() }
                                        pendingDelete = remote
                                    },
                                )
                            }
                        },
                    ) { shape ->
                        RemoteListItem(
                            remote = remote,
                            shape = shape,
                            selected = isSelected,
                            selectionActive = selectionActive,
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    pendingDelete?.let { remote ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_remote_title)) },
            text = { Text(stringResource(R.string.delete_remote_message, remote.url)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(remote)
                        pendingDelete = null
                    },
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (pendingBulkDelete) {
        AlertDialog(
            onDismissRequest = { pendingBulkDelete = false },
            title = { Text(stringResource(R.string.delete_remotes_title)) },
            text = {
                Text(
                    pluralStringResource(
                        R.plurals.delete_remotes_message,
                        selectedIds.size,
                        selectedIds.size,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSelected(selectedIds.toSet())
                        clearSelection()
                        pendingBulkDelete = false
                    },
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingBulkDelete = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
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
    shape: Shape,
    selected: Boolean,
    selectionActive: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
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
                    text = screenSummary(remote.lockScreen, remote.homeScreen),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // Visual state only: taps are handled by RevealSwipe so a single tap toggles
            // enable/disable (or selection) without also firing the control's own handler.
            if (selectionActive) {
                Checkbox(checked = selected, onCheckedChange = null)
            } else {
                Switch(checked = remote.enabled, onCheckedChange = null)
            }
        }
    }
}

@Composable
private fun SwipeActionButton(
    modifier: Modifier = Modifier,
    background: Color,
    contentColor: Color,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(background)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun screenSummary(lockScreen: Boolean, homeScreen: Boolean): String = when {
    lockScreen && homeScreen -> stringResource(R.string.remote_screens_both)
    lockScreen -> stringResource(R.string.remote_lock_screen)
    homeScreen -> stringResource(R.string.remote_home_screen)
    else -> stringResource(R.string.remote_screens_none)
}

@Preview(showBackground = true)
@Composable
private fun RemotesScreenPreview() {
    RemoteWallpaperTheme {
        RemotesScreen(
            remotes = listOf(
                Remote(id = 1, url = "https://example.com/wallpaper.jpg"),
                Remote(id = 2, url = "https://picsum.photos/1080/1920", lockScreen = false, homeScreen = true, enabled = false),
                Remote(id = 3, url = "https://example.com/lock.jpg", lockScreen = true, homeScreen = false),
                Remote(id = 4, url = "https://example.com/none.jpg", lockScreen = false, homeScreen = false),
            ),
            onAddRemote = {},
            onEditRemote = {},
            onToggleEnabled = { _, _ -> },
            onDelete = {},
            onDeleteSelected = {},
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
            onEditRemote = {},
            onToggleEnabled = { _, _ -> },
            onDelete = {},
            onDeleteSelected = {},
        )
    }
}
