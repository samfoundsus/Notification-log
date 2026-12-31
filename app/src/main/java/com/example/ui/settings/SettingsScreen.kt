package com.example.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.data.repository.AutoDeleteOption
import com.example.data.repository.ContrastOption
import com.example.data.repository.ThemeOption
import com.example.ui.components.ExpressiveLinearProgress
import com.example.ui.components.ExpressiveLoadingIndicator
import com.example.ui.components.ExpressiveSwitch
import com.example.ui.components.GroupPosition
import com.example.ui.components.openExternalUrl
import com.example.ui.components.rememberExpressiveCardShape
import com.example.ui.components.rememberExpressivePressShape

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    isNotificationAccessEnabled: Boolean,
    onOpenNotificationAccessSettings: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val savedCount by viewModel.savedNotificationsCount.collectAsStateWithLifecycle()
    val updateCheckState by viewModel.updateCheckState.collectAsStateWithLifecycle()
    val isClearingAll by viewModel.isClearingAll.collectAsStateWithLifecycle()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )
    val backInteractionSource = remember { MutableInteractionSource() }
    val backButtonShape = rememberExpressivePressShape(
        interactionSource = backInteractionSource,
        defaultCorner = 24.dp,
        pressedCorner = 12.dp
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val allClearedMessage = stringResource(R.string.snackbar_all_cleared)

    LaunchedEffect(viewModel, allClearedMessage) {
        viewModel.allClearedEvents.collect {
            snackbarHostState.showSnackbar(message = allClearedMessage)
        }
    }

    var showThemeDialog by rememberSaveable { mutableStateOf(false) }
    var showAutoDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAllDialog by rememberSaveable { mutableStateOf(false) }
    var showLicenses by rememberSaveable { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val savedCountText = stringResource(R.string.settings_saved_count_format, savedCount)
    val hasGithubRepo = BuildConfig.GITHUB_REPO.isNotBlank()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = colorScheme.surface,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNavigateBack()
                        },
                        interactionSource = backInteractionSource,
                        modifier = Modifier
                            .clip(backButtonShape)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            tint = colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    scrolledContainerColor = colorScheme.surfaceContainer,
                    titleContentColor = colorScheme.onSurface,
                    navigationIconContentColor = colorScheme.onSurface
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("settings_list"),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
        ) {
            // Appearance
            item {
                SettingsSectionHeader(text = stringResource(R.string.settings_section_appearance))
                ContrastSettingsCard(
                    selectedContrast = settings.contrastOption,
                    onSelectContrast = { option ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.updateContrast(option)
                    },
                    groupPosition = GroupPosition.TOP
                )
                Spacer(modifier = Modifier.height(4.dp))
                SettingsRowCard(
                    title = stringResource(R.string.settings_theme_title),
                    subtitle = themeLabel(settings.themeOption),
                    groupPosition = GroupPosition.MIDDLE,
                    onClick = { showThemeDialog = true },
                    testTag = "settings_row_theme"
                )
                Spacer(modifier = Modifier.height(4.dp))
                SettingsRowCard(
                    title = stringResource(R.string.settings_dynamic_color_title),
                    subtitle = stringResource(R.string.settings_dynamic_color_subtitle),
                    groupPosition = GroupPosition.BOTTOM,
                    checkedHighlight = settings.dynamicColorEnabled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.updateDynamicColorEnabled(!settings.dynamicColorEnabled)
                    },
                    testTag = "settings_row_dynamic_color_switch",
                    trailingContent = {
                        ExpressiveSwitch(
                            checked = settings.dynamicColorEnabled,
                            onCheckedChange = { viewModel.updateDynamicColorEnabled(it) },
                            modifier = Modifier.testTag("dynamic_color_switch")
                        )
                    }
                )
            }

            // List view
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SettingsSectionHeader(text = stringResource(R.string.settings_section_list_view))
                SettingsRowCard(
                    title = stringResource(R.string.settings_hide_ongoing_title),
                    subtitle = stringResource(R.string.settings_hide_ongoing_subtitle),
                    groupPosition = GroupPosition.SINGLE,
                    checkedHighlight = settings.hideOngoingAndSystem,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.updateHideOngoingAndSystem(!settings.hideOngoingAndSystem)
                    },
                    testTag = "settings_row_hide_ongoing_switch",
                    trailingContent = {
                        ExpressiveSwitch(
                            checked = settings.hideOngoingAndSystem,
                            onCheckedChange = { viewModel.updateHideOngoingAndSystem(it) },
                            modifier = Modifier.testTag("hide_ongoing_switch")
                        )
                    }
                )
            }

            // Storage & retention
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SettingsSectionHeader(text = stringResource(R.string.settings_section_storage))
                SettingsRowCard(
                    title = stringResource(R.string.settings_auto_delete_enable_title),
                    subtitle = stringResource(R.string.settings_auto_delete_enable_subtitle),
                    groupPosition = GroupPosition.TOP,
                    checkedHighlight = settings.autoDeleteEnabled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.updateAutoDeleteEnabled(!settings.autoDeleteEnabled)
                    },
                    testTag = "settings_row_auto_delete_switch",
                    trailingContent = {
                        ExpressiveSwitch(
                            checked = settings.autoDeleteEnabled,
                            onCheckedChange = { viewModel.updateAutoDeleteEnabled(it) },
                            modifier = Modifier.testTag("auto_delete_switch")
                        )
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                SettingsRowCard(
                    title = stringResource(R.string.settings_auto_delete_title),
                    subtitle = "${autoDeleteLabel(settings.autoDeleteOption)} · $savedCountText",
                    groupPosition = GroupPosition.MIDDLE,
                    onClick = { showAutoDeleteDialog = true },
                    testTag = "settings_row_auto_delete_period"
                )
                Spacer(modifier = Modifier.height(4.dp))
                SettingsRowCard(
                    title = stringResource(R.string.settings_clear_all_title),
                    subtitle = savedCountText,
                    groupPosition = GroupPosition.BOTTOM,
                    onClick = { showClearAllDialog = true },
                    testTag = "settings_row_clear_all",
                    belowContent = if (isClearingAll) {
                        {
                            Spacer(modifier = Modifier.height(10.dp))
                            ExpressiveLinearProgress(modifier = Modifier.fillMaxWidth())
                        }
                    } else {
                        null
                    }
                )
            }

            // Updates (hidden entirely in local builds where GITHUB_REPO is empty)
            if (hasGithubRepo) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    SettingsSectionHeader(text = stringResource(R.string.settings_section_updates))
                    UpdateCheckRowCard(
                        state = updateCheckState,
                        onCheckClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.checkForUpdates()
                        },
                        onDownloadClick = { url ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            openExternalUrl(context, url)
                        },
                        groupPosition = GroupPosition.TOP
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SettingsRowCard(
                        title = stringResource(R.string.settings_auto_check_updates_title),
                        subtitle = stringResource(R.string.settings_auto_check_updates_subtitle),
                        groupPosition = GroupPosition.BOTTOM,
                        checkedHighlight = settings.autoCheckUpdates,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateAutoCheckUpdates(!settings.autoCheckUpdates)
                        },
                        testTag = "settings_row_auto_check_updates",
                        trailingContent = {
                            ExpressiveSwitch(
                                checked = settings.autoCheckUpdates,
                                onCheckedChange = { viewModel.updateAutoCheckUpdates(it) },
                                modifier = Modifier.testTag("auto_check_updates_switch")
                            )
                        }
                    )
                }
            }

            // System
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SettingsSectionHeader(text = stringResource(R.string.settings_section_system))
                SettingsRowCard(
                    title = stringResource(R.string.settings_notification_access_title),
                    subtitle = stringResource(
                        if (isNotificationAccessEnabled) {
                            R.string.settings_notification_access_enabled
                        } else {
                            R.string.settings_notification_access_disabled
                        }
                    ),
                    groupPosition = GroupPosition.SINGLE,
                    onClick = onOpenNotificationAccessSettings,
                    testTag = "settings_row_notification_access"
                )
            }

            // About
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SettingsSectionHeader(text = stringResource(R.string.settings_section_about))
                SettingsRowCard(
                    title = stringResource(R.string.settings_app_version_title),
                    subtitle = BuildConfig.VERSION_NAME,
                    groupPosition = GroupPosition.TOP,
                    onClick = null,
                    testTag = "settings_row_app_version"
                )
                Spacer(modifier = Modifier.height(4.dp))
                LicensesRowCard(
                    expanded = showLicenses,
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showLicenses = !showLicenses
                    },
                    groupPosition = GroupPosition.BOTTOM
                )
            }
        }
    }

    if (showThemeDialog) {
        OptionSelectionDialog(
            title = stringResource(R.string.settings_theme_title),
            options = ThemeOption.entries,
            selectedOption = settings.themeOption,
            optionLabel = { themeLabel(it) },
            onSelectOption = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.updateTheme(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showAutoDeleteDialog) {
        OptionSelectionDialog(
            title = stringResource(R.string.settings_auto_delete_title),
            options = AutoDeleteOption.entries,
            selectedOption = settings.autoDeleteOption,
            optionLabel = { autoDeleteLabel(it) },
            onSelectOption = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.updateAutoDeleteOption(it)
                showAutoDeleteDialog = false
            },
            onDismiss = { showAutoDeleteDialog = false }
        )
    }

    if (showClearAllDialog) {
        val cancelInteraction = remember { MutableInteractionSource() }
        val deleteInteraction = remember { MutableInteractionSource() }
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = colorScheme.surfaceContainerHigh,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = stringResource(R.string.settings_clear_all_dialog_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_clear_all_dialog_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearAllDialog = false },
                    interactionSource = cancelInteraction,
                    shape = rememberExpressivePressShape(cancelInteraction, 20.dp, 10.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("clear_all_cancel_button")
                ) {
                    Text(
                        text = stringResource(R.string.dialog_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showClearAllDialog = false
                        viewModel.clearAllNotifications()
                    },
                    interactionSource = deleteInteraction,
                    shape = rememberExpressivePressShape(deleteInteraction, 20.dp, 10.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = colorScheme.error
                    ),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("clear_all_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.dialog_delete),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 16.dp, top = 0.dp, bottom = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContrastSettingsCard(
    selectedContrast: ContrastOption,
    onSelectContrast: (ContrastOption) -> Unit,
    groupPosition: GroupPosition
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val cardShape = rememberExpressiveCardShape(groupPosition = groupPosition)
    val subtitle = when (selectedContrast) {
        ContrastOption.DEFAULT -> stringResource(R.string.settings_contrast_subtitle_default)
        ContrastOption.MEDIUM -> stringResource(R.string.settings_contrast_subtitle_medium)
        ContrastOption.HIGH -> stringResource(R.string.settings_contrast_subtitle_high)
    }

    val options = listOf(
        ContrastOption.DEFAULT to stringResource(R.string.settings_contrast_default),
        ContrastOption.MEDIUM to stringResource(R.string.settings_contrast_medium),
        ContrastOption.HIGH to stringResource(R.string.settings_contrast_high)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_row_contrast"),
        shape = cardShape,
        color = colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_contrast_title),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Crossfade(
                targetState = subtitle,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "contrast_subtitle_crossfade"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEachIndexed { index, (option, label) ->
                    val selected = option == selectedContrast
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val cornerSpec = motionScheme.fastSpatialSpec<Dp>()

                    val startCornerTarget = when {
                        selected -> 20.dp
                        isPressed -> 12.dp
                        index == 0 -> 20.dp
                        else -> 8.dp
                    }
                    val endCornerTarget = when {
                        selected -> 20.dp
                        isPressed -> 12.dp
                        index == options.lastIndex -> 20.dp
                        else -> 8.dp
                    }

                    val startCorner by animateDpAsState(
                        targetValue = startCornerTarget,
                        animationSpec = cornerSpec,
                        label = "contrast_seg_start_$index"
                    )
                    val endCorner by animateDpAsState(
                        targetValue = endCornerTarget,
                        animationSpec = cornerSpec,
                        label = "contrast_seg_end_$index"
                    )
                    val segmentShape = RoundedCornerShape(
                        topStart = startCorner.coerceAtLeast(0.dp),
                        bottomStart = startCorner.coerceAtLeast(0.dp),
                        topEnd = endCorner.coerceAtLeast(0.dp),
                        bottomEnd = endCorner.coerceAtLeast(0.dp)
                    )
                    val segmentColor by animateColorAsState(
                        targetValue = if (selected) {
                            colorScheme.primary
                        } else if (isPressed) {
                            colorScheme.surfaceContainerHighest
                        } else {
                            colorScheme.surfaceContainerHigh
                        },
                        animationSpec = motionScheme.fastEffectsSpec(),
                        label = "contrast_seg_bg_$index"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            colorScheme.onPrimary
                        } else {
                            colorScheme.onSurface
                        },
                        animationSpec = motionScheme.fastEffectsSpec(),
                        label = "contrast_seg_fg_$index"
                    )

                    Surface(
                        shape = segmentShape,
                        color = segmentColor,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 40.dp)
                            .clip(segmentShape)
                            .selectable(
                                selected = selected,
                                interactionSource = interactionSource,
                                indication = LocalIndication.current,
                                role = Role.RadioButton,
                                onClick = { onSelectContrast(option) }
                            )
                            .testTag("contrast_segment_${option.storageKey}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(motionScheme.fastEffectsSpec()) +
                                    scaleIn(motionScheme.fastSpatialSpec()),
                                exit = fadeOut(motionScheme.fastEffectsSpec()) +
                                    scaleOut(motionScheme.fastSpatialSpec())
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = contentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = contentColor,
                                textAlign = TextAlign.Center,
                                softWrap = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UpdateCheckRowCard(
    state: UpdateCheckUiState,
    onCheckClick: () -> Unit,
    onDownloadClick: (String) -> Unit,
    groupPosition: GroupPosition
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberExpressiveCardShape(
        groupPosition = groupPosition,
        pressed = isPressed
    )
    val actionInteractionSource = remember { MutableInteractionSource() }
    val actionShape = rememberExpressivePressShape(
        interactionSource = actionInteractionSource,
        defaultCorner = 20.dp,
        pressedCorner = 10.dp
    )

    val subtitle = when (state) {
        UpdateCheckUiState.Idle -> stringResource(R.string.settings_check_updates_idle)
        UpdateCheckUiState.Checking -> stringResource(R.string.settings_check_updates_checking)
        UpdateCheckUiState.UpToDate -> stringResource(R.string.settings_check_updates_up_to_date)
        is UpdateCheckUiState.Available -> stringResource(
            R.string.settings_check_updates_available,
            state.version
        )
        UpdateCheckUiState.Failed -> stringResource(R.string.settings_check_updates_failed)
    }

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) {
            colorScheme.surfaceContainerHigh
        } else {
            colorScheme.surfaceContainer
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "update_row_bg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                enabled = state !is UpdateCheckUiState.Checking,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onCheckClick
            )
            .testTag("settings_row_check_updates"),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_check_updates_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Crossfade(
                    targetState = subtitle,
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "update_status_crossfade"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state is UpdateCheckUiState.Available) {
                            colorScheme.primary
                        } else {
                            colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            when (state) {
                UpdateCheckUiState.Checking -> {
                    Spacer(modifier = Modifier.width(12.dp))
                    ExpressiveLoadingIndicator(
                        size = 28.dp,
                        modifier = Modifier.testTag("update_check_loading")
                    )
                }
                is UpdateCheckUiState.Available -> {
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = { onDownloadClick(state.downloadUrl) },
                        interactionSource = actionInteractionSource,
                        shape = actionShape,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = colorScheme.primary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 36.dp)
                            .testTag("update_download_button")
                    ) {
                        Text(
                            text = stringResource(R.string.settings_check_updates_action),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LicensesRowCard(
    expanded: Boolean,
    onToggle: () -> Unit,
    groupPosition: GroupPosition
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberExpressiveCardShape(
        groupPosition = groupPosition,
        expanded = expanded,
        pressed = isPressed
    )
    val containerColor by animateColorAsState(
        targetValue = if (isPressed || expanded) {
            colorScheme.surfaceContainerHigh
        } else {
            colorScheme.surfaceContainer
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "licenses_card_bg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onToggle
            )
            .testTag("settings_row_licenses"),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_licenses_title),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.settings_licenses_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(motionScheme.fastEffectsSpec()) +
                    expandVertically(motionScheme.defaultSpatialSpec()),
                exit = fadeOut(motionScheme.fastEffectsSpec()) +
                    shrinkVertically(motionScheme.fastSpatialSpec())
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.settings_licenses_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsRowCard(
    title: String,
    subtitle: String,
    groupPosition: GroupPosition,
    onClick: (() -> Unit)?,
    testTag: String,
    modifier: Modifier = Modifier,
    checkedHighlight: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
    belowContent: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberExpressiveCardShape(
        groupPosition = groupPosition,
        expanded = false,
        pressed = isPressed && onClick != null
    )

    val baseTargetColor = if (checkedHighlight) {
        lerp(colorScheme.surfaceContainer, colorScheme.primaryContainer, 0.35f)
    } else {
        colorScheme.surfaceContainer
    }
    val targetColor = if (isPressed && onClick != null) {
        lerp(baseTargetColor, colorScheme.onSurface, 0.06f)
    } else {
        baseTargetColor
    }
    val containerColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "settings_row_container_color"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .testTag(testTag),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                if (trailingContent != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    trailingContent()
                }
            }
            if (belowContent != null) {
                belowContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> OptionSelectionDialog(
    title: String,
    options: List<T>,
    selectedOption: T,
    optionLabel: @Composable (T) -> String,
    onSelectOption: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val cancelInteraction = remember { MutableInteractionSource() }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = colorScheme.surfaceContainerHigh,
        titleContentColor = colorScheme.onSurface,
        textContentColor = colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                options.forEach { option ->
                    val selected = option == selectedOption
                    val rowInteraction = remember { MutableInteractionSource() }
                    val rowShape = rememberExpressivePressShape(rowInteraction, 16.dp, 10.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(rowShape)
                            .selectable(
                                selected = selected,
                                interactionSource = rowInteraction,
                                indication = LocalIndication.current,
                                onClick = { onSelectOption(option) },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colorScheme.primary,
                                unselectedColor = colorScheme.outline
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionLabel(option),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                interactionSource = cancelInteraction,
                shape = rememberExpressivePressShape(cancelInteraction, 20.dp, 10.dp),
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Text(
                    text = stringResource(R.string.dialog_cancel),
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.primary
                )
            }
        }
    )
}

@Composable
private fun themeLabel(option: ThemeOption): String = when (option) {
    ThemeOption.SYSTEM -> stringResource(R.string.settings_theme_system)
    ThemeOption.LIGHT -> stringResource(R.string.settings_theme_light)
    ThemeOption.DARK -> stringResource(R.string.settings_theme_dark)
}

@Composable
private fun autoDeleteLabel(option: AutoDeleteOption): String = when (option) {
    AutoDeleteOption.OFF -> stringResource(R.string.settings_auto_delete_off)
    AutoDeleteOption.DAYS_7 -> stringResource(R.string.settings_auto_delete_7_days)
    AutoDeleteOption.DAYS_30 -> stringResource(R.string.settings_auto_delete_30_days)
    AutoDeleteOption.DAYS_90 -> stringResource(R.string.settings_auto_delete_90_days)
}
