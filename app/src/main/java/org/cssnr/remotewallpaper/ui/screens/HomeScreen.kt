package org.cssnr.remotewallpaper.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.cssnr.remotewallpaper.R
import org.cssnr.remotewallpaper.data.SettingsRepository
import org.cssnr.remotewallpaper.ui.viewmodel.HomeState
import org.cssnr.remotewallpaper.ui.viewmodel.HomeViewModel

@Composable
fun HomeRoute(
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    HomeScreen(
        state = current,
        onHomeEnabledChange = viewModel::setHomeEnabled,
        onLockEnabledChange = viewModel::setLockEnabled,
        onHomeIntervalChange = viewModel::setHomeIntervalMinutes,
        onLockIntervalChange = viewModel::setLockIntervalMinutes,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeState,
    onHomeEnabledChange: (Boolean) -> Unit = {},
    onLockEnabledChange: (Boolean) -> Unit = {},
    onHomeIntervalChange: (Int) -> Unit = {},
    onLockIntervalChange: (Int) -> Unit = {},
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            val isLandscape = maxWidth > maxHeight
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    WallpaperTargetPanel(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        title = stringResource(R.string.home_screen_title),
                        enabled = state.homeEnabled,
                        intervalMinutes = state.homeIntervalMinutes,
                        onEnabledChange = onHomeEnabledChange,
                        onIntervalChange = onHomeIntervalChange,
                    )
                    WallpaperTargetPanel(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        title = stringResource(R.string.lock_screen_title),
                        enabled = state.lockEnabled,
                        intervalMinutes = state.lockIntervalMinutes,
                        onEnabledChange = onLockEnabledChange,
                        onIntervalChange = onLockIntervalChange,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    WallpaperTargetPanel(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        title = stringResource(R.string.home_screen_title),
                        enabled = state.homeEnabled,
                        intervalMinutes = state.homeIntervalMinutes,
                        onEnabledChange = onHomeEnabledChange,
                        onIntervalChange = onHomeIntervalChange,
                    )
                    WallpaperTargetPanel(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        title = stringResource(R.string.lock_screen_title),
                        enabled = state.lockEnabled,
                        intervalMinutes = state.lockIntervalMinutes,
                        onEnabledChange = onLockEnabledChange,
                        onIntervalChange = onLockIntervalChange,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WallpaperTargetPanel(
    title: String,
    enabled: Boolean,
    intervalMinutes: Int,
    onEnabledChange: (Boolean) -> Unit,
    onIntervalChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.schedule_enabled),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.schedule_enabled_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.update_interval),
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(8.dp))
            IntervalSelector(
                selectedMinutes = intervalMinutes,
                enabled = enabled,
                onSelected = onIntervalChange,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IntervalSelector(
    selectedMinutes: Int,
    enabled: Boolean,
    onSelected: (Int) -> Unit,
) {
    val options = SettingsRepository.UPDATE_INTERVAL_OPTIONS_MINUTES
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = intervalLabel(selectedMinutes)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.update_interval)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = enabled)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { minutes ->
                DropdownMenuItem(
                    text = { Text(intervalLabel(minutes)) },
                    onClick = {
                        onSelected(minutes)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun intervalLabel(minutes: Int): String {
    return when (minutes) {
        15 -> stringResource(R.string.interval_15_minutes)
        30 -> stringResource(R.string.interval_30_minutes)
        60 -> stringResource(R.string.interval_1_hour)
        180 -> stringResource(R.string.interval_3_hours)
        360 -> stringResource(R.string.interval_6_hours)
        720 -> stringResource(R.string.interval_12_hours)
        1440 -> stringResource(R.string.interval_24_hours)
        else -> stringResource(R.string.interval_1_hour)
    }
}
