package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.R
import com.example.data.dao.AppCount
import com.example.data.db.NotificationEntity
import com.example.service.NotificationCaptureService
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GroupPosition
import com.example.ui.components.NotificationCard
import com.example.ui.components.rememberExpressiveCardShape
import com.example.util.AppIconProvider
import com.example.util.TimeFormatUtil
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    iconProvider: AppIconProvider,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()
    val expandedIds by viewModel.expandedIds.collectAsStateWithLifecycle()
    val appCounts by viewModel.appCounts.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val lazyPagingItems: LazyPagingItems<NotificationEntity> =
        viewModel.pagedNotifications.collectAsLazyPagingItems()

    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.snackbar_notification_deleted)
    val undoLabel = stringResource(R.string.snackbar_undo)
    val appNotAvailableMessage = stringResource(R.string.snackbar_app_not_available)

    LaunchedEffect(viewModel, deletedMessage, undoLabel) {
        viewModel.deletedSnackbarEvents.collect {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            when (result) {
                SnackbarResult.ActionPerformed -> viewModel.undoLastDelete()
                SnackbarResult.Dismissed -> viewModel.clearPendingDeleted()
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )

    val isInitialLoading by remember(lazyPagingItems) {
        derivedStateOf {
            lazyPagingItems.loadState.refresh is LoadState.Loading &&
                lazyPagingItems.itemCount == 0
        }
    }

    val isAppending by remember(lazyPagingItems) {
        derivedStateOf {
            lazyPagingItems.loadState.append is LoadState.Loading
        }
    }

    val isEmptyState by remember(lazyPagingItems) {
        derivedStateOf {
            lazyPagingItems.loadState.refresh is LoadState.NotLoading &&
                lazyPagingItems.itemCount == 0
        }
    }

    val isFilteredOrSearching by remember(searchQuery, selectedPackage) {
        derivedStateOf {
            searchQuery.isNotBlank() || selectedPackage != null
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("notification_lazy_column"),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "header_search_and_chips", contentType = "search_and_chips") {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SearchPillBar(
                        query = searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onClear = viewModel::clearSearch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    AppFilterChipRow(
                        totalCount = totalCount,
                        appCounts = appCounts,
                        selectedPackage = selectedPackage,
                        onSelectPackage = viewModel::onSelectPackage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 8.dp)
                    )
                }
            }

            if (isInitialLoading) {
                item(key = "loading_indicator_initial", contentType = "loading_indicator") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingIndicator(
                            modifier = Modifier.testTag("home_loading_indicator")
                        )
                    }
                }
            } else if (isEmptyState) {
                item(key = "empty_state_item", contentType = "empty_state") {
                    EmptyStateView(
                        isFilteredOrSearching = isFilteredOrSearching,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                var lastDayEpoch: Long? = null
                val count = lazyPagingItems.itemCount

                for (index in 0 until count) {
                    val peeked = lazyPagingItems.peek(index)
                    val currentDayEpoch = peeked?.let { TimeFormatUtil.getEpochDay(it.timestamp) }

                    if (currentDayEpoch != null && currentDayEpoch != lastDayEpoch) {
                        val headerTimestamp = peeked.timestamp
                        stickyHeader(
                            key = "day_header_$currentDayEpoch",
                            contentType = "day_header"
                        ) {
                            DaySectionHeader(timestamp = headerTimestamp)
                        }
                        lastDayEpoch = currentDayEpoch
                    }

                    item(
                        key = peeked?.id ?: "placeholder_$index",
                        contentType = "notification_card"
                    ) {
                        val notification = lazyPagingItems[index]
                        if (notification != null) {
                            val prev = if (index > 0) lazyPagingItems.peek(index - 1) else null
                            val next = if (index < count - 1) lazyPagingItems.peek(index + 1) else null

                            val itemDay = TimeFormatUtil.getEpochDay(notification.timestamp)
                            val prevDay = prev?.let { TimeFormatUtil.getEpochDay(it.timestamp) }
                            val nextDay = next?.let { TimeFormatUtil.getEpochDay(it.timestamp) }

                            val isFirstInGroup = prevDay != itemDay
                            val isLastInGroup = nextDay != itemDay

                            val groupPosition = when {
                                isFirstInGroup && isLastInGroup -> GroupPosition.SINGLE
                                isFirstInGroup -> GroupPosition.TOP
                                isLastInGroup -> GroupPosition.BOTTOM
                                else -> GroupPosition.MIDDLE
                            }

                            val isExpanded = notification.id in expandedIds
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { targetValue ->
                                    if (
                                        targetValue == SwipeToDismissBoxValue.StartToEnd ||
                                        targetValue == SwipeToDismissBoxValue.EndToStart
                                    ) {
                                        viewModel.deleteNotification(notification)
                                        true
                                    } else {
                                        false
                                    }
                                }
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = true,
                                    enableDismissFromEndToStart = true,
                                    backgroundContent = {
                                        SwipeDeleteBackground(
                                            dismissDirection = dismissState.dismissDirection,
                                            groupPosition = groupPosition,
                                            expanded = isExpanded
                                        )
                                    }
                                ) {
                                    NotificationCard(
                                        notification = notification,
                                        groupPosition = groupPosition,
                                        expanded = isExpanded,
                                        onOpenNotification = {
                                            val opened = NotificationCaptureService.openNotificationOrApp(
                                                context = context,
                                                notificationKey = notification.notificationKey,
                                                packageName = notification.packageName
                                            )
                                            if (!opened) {
                                                coroutineScope.launch {
                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                    snackbarHostState.showSnackbar(
                                                        message = appNotAvailableMessage,
                                                        duration = SnackbarDuration.Short
                                                    )
                                                }
                                            }
                                        },
                                        onToggleExpand = { viewModel.toggleExpanded(notification.id) },
                                        iconProvider = iconProvider
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.height(
                                        if (isLastInGroup) 8.dp else 2.dp
                                    )
                                )
                            }
                        }
                    }
                }

                if (isAppending) {
                    item(key = "loading_indicator_append", contentType = "loading_indicator") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingIndicator(
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("home_append_loading_indicator")
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SwipeDeleteBackground(
    dismissDirection: SwipeToDismissBoxValue,
    groupPosition: GroupPosition,
    expanded: Boolean,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val isSwiping = dismissDirection != SwipeToDismissBoxValue.Settled
    val shape = rememberExpressiveCardShape(
        groupPosition = groupPosition,
        expanded = expanded,
        pressed = isSwiping
    )
    val colorScheme = MaterialTheme.colorScheme

    val backgroundColor by animateColorAsState(
        targetValue = if (isSwiping) {
            colorScheme.errorContainer
        } else {
            colorScheme.surface.copy(alpha = 0f)
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "swipe_delete_bg_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSwiping) 1.0f else 0.6f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "swipe_delete_icon_scale"
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (isSwiping) 1f else 0f,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "swipe_delete_icon_alpha"
    )
    val alignment = when (dismissDirection) {
        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
        else -> Alignment.CenterEnd
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(backgroundColor)
            .padding(horizontal = 20.dp),
        contentAlignment = alignment
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_glyph_delete),
            contentDescription = null,
            tint = colorScheme.onErrorContainer,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                    alpha = iconAlpha
                }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val shape = RoundedCornerShape(28.dp)
    val transparentFromScheme = colorScheme.surfaceContainerHigh.copy(alpha = 0f)

    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            colorScheme.surfaceContainerHighest
        } else {
            colorScheme.surfaceContainerHigh
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "search_container_color"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 1.5.dp else 0.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "search_border_width"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            colorScheme.primary
        } else {
            colorScheme.primary.copy(alpha = 0f)
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "search_border_color"
    )
    val searchIconTint by animateColorAsState(
        targetValue = if (isFocused) colorScheme.primary else colorScheme.onSurfaceVariant,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "search_icon_tint"
    )
    val clearEnterSpec = remember(motionScheme) {
        fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
            scaleIn(animationSpec = motionScheme.fastSpatialSpec())
    }
    val clearExitSpec = remember(motionScheme) {
        fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
            scaleOut(animationSpec = motionScheme.fastSpatialSpec())
    }

    TextField(
        value = query,
        onValueChange = onQueryChange,
        interactionSource = interactionSource,
        modifier = modifier
            .height(56.dp)
            .border(
                width = borderWidth.coerceAtLeast(0.dp),
                color = borderColor,
                shape = shape
            )
            .testTag("search_pill_bar"),
        placeholder = {
            Text(
                text = stringResource(R.string.search_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.cd_search_icon),
                tint = searchIconTint
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = clearEnterSpec,
                exit = clearExitSpec
            ) {
                IconButton(
                    onClick = {
                        onClear()
                        focusManager.clearFocus()
                    },
                    modifier = Modifier.testTag("clear_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        maxLines = 1,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = shape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedTextColor = colorScheme.onSurface,
            unfocusedTextColor = colorScheme.onSurface,
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            focusedIndicatorColor = transparentFromScheme,
            unfocusedIndicatorColor = transparentFromScheme,
            disabledIndicatorColor = transparentFromScheme,
            cursorColor = colorScheme.primary
        )
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppFilterChipRow(
    totalCount: Int,
    appCounts: List<AppCount>,
    selectedPackage: String?,
    onSelectPackage: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val allLabel = stringResource(R.string.filter_all)
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val transparentContainer = colorScheme.surface.copy(alpha = 0f)
    val chipSizeSpec = remember(motionScheme) {
        motionScheme.fastSpatialSpec<IntSize>()
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = transparentContainer,
        labelColor = colorScheme.onSurfaceVariant,
        iconColor = colorScheme.onSurfaceVariant,
        selectedContainerColor = colorScheme.secondaryContainer,
        selectedLabelColor = colorScheme.onSecondaryContainer,
        selectedLeadingIconColor = colorScheme.onSecondaryContainer
    )

    val chipShapes = FilterChipDefaults.shapes(
        shape = RoundedCornerShape(10.dp),
        selectedShape = RoundedCornerShape(20.dp),
        pressedShape = RoundedCornerShape(14.dp)
    )

    val checkEnterSpec = remember(motionScheme) {
        fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
            scaleIn(animationSpec = motionScheme.fastSpatialSpec())
    }
    val checkExitSpec = remember(motionScheme) {
        fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
            scaleOut(animationSpec = motionScheme.fastSpatialSpec())
    }

    LazyRow(
        modifier = modifier.testTag("filter_chips_row"),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "chip_all") {
            val isAllSelected = selectedPackage == null
            FilterChip(
                selected = isAllSelected,
                onClick = { onSelectPackage(null) },
                shapes = chipShapes,
                label = {
                    Text(
                        text = if (totalCount > 0) "$allLabel ($totalCount)" else allLabel,
                        style = if (isAllSelected) {
                            MaterialTheme.typography.labelLargeEmphasized
                        } else {
                            MaterialTheme.typography.labelLarge
                        }
                    )
                },
                leadingIcon = {
                    AnimatedVisibility(
                        visible = isAllSelected,
                        enter = checkEnterSpec,
                        exit = checkExitSpec
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isAllSelected,
                    borderColor = colorScheme.outlineVariant,
                    selectedBorderColor = transparentContainer,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 0.dp
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 40.dp)
                    .animateContentSize(animationSpec = chipSizeSpec)
                    .testTag("filter_chip_all")
            )
        }

        items(
            items = appCounts,
            key = { it.packageName }
        ) { appCount ->
            val isSelected = selectedPackage == appCount.packageName
            FilterChip(
                selected = isSelected,
                onClick = { onSelectPackage(appCount.packageName) },
                shapes = chipShapes,
                label = {
                    Text(
                        text = "${appCount.appName} (${appCount.count})",
                        style = if (isSelected) {
                            MaterialTheme.typography.labelLargeEmphasized
                        } else {
                            MaterialTheme.typography.labelLarge
                        }
                    )
                },
                leadingIcon = {
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = checkEnterSpec,
                        exit = checkExitSpec
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = colorScheme.outlineVariant,
                    selectedBorderColor = transparentContainer,
                    borderWidth = 1.dp,
                    selectedBorderWidth = 0.dp
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 40.dp)
                    .animateContentSize(animationSpec = chipSizeSpec)
                    .testTag("filter_chip_${appCount.packageName}")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DaySectionHeader(
    timestamp: Long,
    modifier: Modifier = Modifier
) {
    val todayLabel = stringResource(R.string.day_today)
    val yesterdayLabel = stringResource(R.string.day_yesterday)
    val headerText = remember(timestamp, todayLabel, yesterdayLabel) {
        TimeFormatUtil.formatDayHeader(
            timestamp = timestamp,
            todayLabel = todayLabel,
            yesterdayLabel = yesterdayLabel
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = headerText,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
