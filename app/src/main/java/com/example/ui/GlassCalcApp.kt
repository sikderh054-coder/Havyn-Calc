package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AuroraGlassBackground
import com.example.ui.components.GlassCard
import com.example.ui.screens.AgeScreen
import com.example.ui.screens.DiscountScreen
import com.example.ui.screens.HistoryPanel
import com.example.ui.screens.SplitBillScreen
import com.example.ui.screens.StandardCalculatorScreen
import com.example.ui.theme.GlassTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val NavPillShape = RoundedCornerShape(percent = 50)
private val LogoMarkShape = RoundedCornerShape(11.dp)
private val HistoryCardShape = RoundedCornerShape(30.dp)
private val ModalSheetShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassCalcApp(viewModel: CalculatorViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val isDarkMode by remember(viewModel) {
        viewModel.preferences.map { it.isDarkMode }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = true)

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    // Pre-warm all 4 tabs right after the first frame so every tab switch is instant (0ms)
    var warmedTabs by remember { mutableStateOf(setOf(AppTab.CALCULATOR)) }
    LaunchedEffect(Unit) {
        val pending = listOf(AppTab.DISCOUNT, AppTab.SPLIT, AppTab.AGE)
        for (tab in pending) {
            withFrameNanos { }
            warmedTabs = warmedTabs + tab
        }
    }
    LaunchedEffect(selectedTab) {
        focusManager.clearFocus()
        if (selectedTab !in warmedTabs) {
            warmedTabs = warmedTabs + selectedTab
        }
    }

    val copiedMessage = stringResource(R.string.copied_toast)
    val savedMessage = stringResource(R.string.saved_toast)

    val copyToClipboard = remember(context, scope, snackbarHostState, copiedMessage) {
        { text: String ->
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Havyn Result", text))
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(copiedMessage)
            }
            Unit
        }
    }

    val notifySaved = remember(scope, snackbarHostState, savedMessage) {
        {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(savedMessage)
            }
            Unit
        }
    }

    // Back handler for secondary tabs returns smoothly to Standard Calculator
    BackHandler(enabled = selectedTab != AppTab.CALCULATOR && !showHistorySheet && !showAboutDialog) {
        viewModel.selectTab(AppTab.CALCULATOR)
    }

    AuroraGlassBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 720.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                },
                topBar = {
                    GlassTopBar(
                        viewModel = viewModel,
                        isDarkMode = isDarkMode,
                        showHistoryButton = !isExpanded,
                        onToggleTheme = viewModel::toggleDarkMode,
                        onOpenHistory = { showHistorySheet = true },
                        onOpenAbout = { showAboutDialog = true }
                    )
                },
                bottomBar = {
                    GlassBottomNavigationBar(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Pre-warmed keep-alive tab container: instant 0ms switches, isolated recomposition
                    Box(
                        modifier = Modifier
                            .weight(if (isExpanded) 1.18f else 1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = if (isExpanded) {
                            Modifier.fillMaxSize().widthIn(max = 560.dp)
                        } else {
                            Modifier.fillMaxSize()
                        }

                        Box(modifier = contentModifier) {
                            if (AppTab.CALCULATOR in warmedTabs) {
                                KeepAliveTabSlot(active = selectedTab == AppTab.CALCULATOR) {
                                    CalcTabHost(viewModel = viewModel, onCopyText = copyToClipboard)
                                }
                            }
                            if (AppTab.DISCOUNT in warmedTabs) {
                                KeepAliveTabSlot(active = selectedTab == AppTab.DISCOUNT) {
                                    DiscountTabHost(
                                        viewModel = viewModel,
                                        onCopyResult = copyToClipboard,
                                        onNotifySaved = notifySaved
                                    )
                                }
                            }
                            if (AppTab.SPLIT in warmedTabs) {
                                KeepAliveTabSlot(active = selectedTab == AppTab.SPLIT) {
                                    SplitTabHost(
                                        viewModel = viewModel,
                                        onCopyResult = copyToClipboard,
                                        onNotifySaved = notifySaved
                                    )
                                }
                            }
                            if (AppTab.AGE in warmedTabs) {
                                KeepAliveTabSlot(active = selectedTab == AppTab.AGE) {
                                    AgeTabHost(
                                        viewModel = viewModel,
                                        onCopyResult = copyToClipboard,
                                        onNotifySaved = notifySaved
                                    )
                                }
                            }
                        }
                    }

                    // Persistent Smart Labeled History side panel on tablets / expanded screens
                    if (isExpanded) {
                        GlassCard(
                            modifier = Modifier
                                .weight(0.82f)
                                .fillMaxHeight()
                                .padding(end = 16.dp),
                            shape = HistoryCardShape,
                            contentPadding = PaddingValues(vertical = 8.dp),
                            elevation = 10.dp
                        ) {
                            HistoryPanelHost(viewModel = viewModel)
                        }
                    }
                }
            }

            // History Modal Sheet for compact screens (phones)
            if (showHistorySheet && !isExpanded) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val palette = GlassTheme.palette
                ModalBottomSheet(
                    onDismissRequest = { showHistorySheet = false },
                    sheetState = sheetState,
                    containerColor = if (palette.isDark) Color(0xF5141416) else Color(0xF7F5F5F7),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = ModalSheetShape
                ) {
                    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f)) {
                        HistoryPanelHost(
                            viewModel = viewModel,
                            onAfterUseResult = { showHistorySheet = false },
                            onClose = { showHistorySheet = false }
                        )
                    }
                }
            }

            if (showAboutDialog) {
                AboutHavynDialog(
                    onDismiss = { showAboutDialog = false },
                    onOpenInstagram = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.instagram.com/aura_of_wine_?jplx=MWlkbGs2Z2piaTJrMw==")
                        )
                        runCatching { context.startActivity(intent) }
                    }
                )
            }
        }
    }
}

/**
 * Keeps a tab composed and measured in memory so switching back to it is instantaneous (0ms).
 * Inactive tabs are placed offscreen and stripped from semantics so they never intercept taps,
 * focus, or TalkBack navigation.
 */
@Composable
private fun KeepAliveTabSlot(
    active: Boolean,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = if (active) 1f else 0f }
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    if (active) {
                        placeable.place(0, 0)
                    } else {
                        // Place cleanly outside the viewport while keeping state & layout warm
                        placeable.place(-placeable.width * 4 - 10_000, 0)
                    }
                }
            }
            .then(if (active) Modifier else Modifier.clearAndSetSemantics {})
    ) {
        content()
    }
}

@Composable
private fun CalcTabHost(
    viewModel: CalculatorViewModel,
    onCopyText: (String) -> Unit
) {
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val wordLanguage by remember(viewModel) {
        viewModel.preferences.map { it.wordLanguage }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = com.example.domain.WordLanguage.ENGLISH)

    StandardCalculatorScreen(
        state = calcState,
        wordLanguage = wordLanguage,
        onSelectLanguage = viewModel::setWordLanguage,
        onDigit = viewModel::onDigit,
        onDecimal = viewModel::onDecimal,
        onOperator = viewModel::onOperator,
        onPercent = viewModel::onPercent,
        onToggleSign = viewModel::onToggleSign,
        onParentheses = viewModel::onParentheses,
        onBackspace = viewModel::onBackspace,
        onClear = viewModel::onClear,
        onEquals = viewModel::onEquals,
        onCopyText = onCopyText
    )
}

@Composable
private fun DiscountTabHost(
    viewModel: CalculatorViewModel,
    onCopyResult: (String) -> Unit,
    onNotifySaved: () -> Unit
) {
    val discountState by viewModel.discountState.collectAsStateWithLifecycle()
    val wordLanguage by remember(viewModel) {
        viewModel.preferences.map { it.wordLanguage }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = com.example.domain.WordLanguage.ENGLISH)

    val onSave = remember(viewModel, onNotifySaved) {
        {
            viewModel.saveDiscountToHistory()
            onNotifySaved()
        }
    }

    DiscountScreen(
        state = discountState,
        wordLanguage = wordLanguage,
        onSelectLanguage = viewModel::setWordLanguage,
        onOriginalPriceChange = viewModel::onDiscountOriginalPriceChanged,
        onDiscountPercentChange = viewModel::onDiscountPercentChanged,
        onCopyResult = onCopyResult,
        onSaveToHistory = onSave
    )
}

@Composable
private fun SplitTabHost(
    viewModel: CalculatorViewModel,
    onCopyResult: (String) -> Unit,
    onNotifySaved: () -> Unit
) {
    val splitState by viewModel.splitState.collectAsStateWithLifecycle()
    val wordLanguage by remember(viewModel) {
        viewModel.preferences.map { it.wordLanguage }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = com.example.domain.WordLanguage.ENGLISH)

    val onSave = remember(viewModel, onNotifySaved) {
        {
            viewModel.saveSplitToHistory()
            onNotifySaved()
        }
    }

    SplitBillScreen(
        state = splitState,
        wordLanguage = wordLanguage,
        onSelectLanguage = viewModel::setWordLanguage,
        onTotalBillChange = viewModel::onSplitTotalChanged,
        onFriendsCountChange = viewModel::onSplitFriendsChanged,
        onTipPercentChange = viewModel::onSplitTipChanged,
        onCopyResult = onCopyResult,
        onSaveToHistory = onSave
    )
}

@Composable
private fun AgeTabHost(
    viewModel: CalculatorViewModel,
    onCopyResult: (String) -> Unit,
    onNotifySaved: () -> Unit
) {
    val ageState by viewModel.ageState.collectAsStateWithLifecycle()

    val onSave = remember(viewModel, onNotifySaved) {
        {
            viewModel.saveAgeToHistory()
            onNotifySaved()
        }
    }

    AgeScreen(
        state = ageState,
        onBirthDateSelected = viewModel::onBirthDateSelected,
        onAsOfDateSelected = viewModel::onAsOfDateSelected,
        onCopyResult = onCopyResult,
        onSaveToHistory = onSave
    )
}

@Composable
private fun HistoryPanelHost(
    viewModel: CalculatorViewModel,
    onAfterUseResult: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null
) {
    val historyEntries by viewModel.historyEntries.collectAsStateWithLifecycle()
    val historySearch by viewModel.historySearch.collectAsStateWithLifecycle()

    HistoryPanel(
        entries = historyEntries,
        searchQuery = historySearch,
        onSearchQueryChange = viewModel::updateHistorySearch,
        onUseResult = { entry ->
            viewModel.loadHistoryResult(entry)
            onAfterUseResult?.invoke()
        },
        onUpdateNote = viewModel::updateHistoryNote,
        onDeleteEntry = viewModel::deleteHistoryEntry,
        onClearAll = viewModel::clearAllHistory,
        onClose = onClose
    )
}

@Composable
private fun GlassTopBar(
    viewModel: CalculatorViewModel,
    isDarkMode: Boolean,
    showHistoryButton: Boolean,
    onToggleTheme: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val palette = GlassTheme.palette
    val rotation by animateFloatAsState(
        targetValue = if (isDarkMode) 0f else 180f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "theme_icon_spin"
    )
    val logoBgBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            if (palette.isDark) listOf(Color(0xFF2C2C2E), Color(0xFF141416))
            else listOf(Color(0xFF1C1C1E), Color(0xFF000000))
        )
    }
    val logoBorderBrush = remember(palette.isDark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (palette.isDark) 0.55f else 0.3f),
                Color.White.copy(alpha = 0.12f)
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimal monochrome Havyn liquid-glass mark
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val aboutCd = stringResource(R.string.cd_open_about)
            Box(
                modifier = Modifier
                    .testTag("top_logo_button")
                    .minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(LogoMarkShape)
                    .background(logoBgBrush)
                    .border(width = 0.9.dp, brush = logoBorderBrush, shape = LogoMarkShape)
                    .semantics { contentDescription = aboutCd }
                    .clickable(role = Role.Button, onClick = onOpenAbout),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "H",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )
        }

        // Right Controls: History + Smooth Light/Dark Mode Toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showHistoryButton) {
                val historyCount by remember(viewModel) {
                    viewModel.historyEntries.map { it.size }.distinctUntilChanged()
                }.collectAsStateWithLifecycle(initialValue = 0)

                Surface(
                    shape = CircleShape,
                    color = palette.cardFillTop,
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("top_history_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (historyCount > 0) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text(
                                            text = if (historyCount > 99) "99+" else historyCount.toString(),
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = stringResource(R.string.cd_open_history),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.cardFillTop,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("top_theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_theme),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.graphicsLayer { rotationZ = rotation }
                    )
                }
            }
        }
    }
}

private data class NavTabItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun GlassBottomNavigationBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val palette = GlassTheme.palette
    val items = remember {
        listOf(
            NavTabItem(AppTab.CALCULATOR, R.string.tab_calculator, Icons.Rounded.Calculate, Icons.Outlined.Calculate, "tab_calc"),
            NavTabItem(AppTab.DISCOUNT, R.string.tab_discount, Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer, "tab_discount"),
            NavTabItem(AppTab.SPLIT, R.string.tab_split, Icons.Rounded.Groups, Icons.Outlined.Groups, "tab_split"),
            NavTabItem(AppTab.AGE, R.string.tab_age, Icons.Rounded.Cake, Icons.Outlined.Cake, "tab_age")
        )
    }
    val navShadowColor = remember(palette.isDark) {
        Color.Black.copy(alpha = if (palette.isDark) 0.65f else 0.10f)
    }
    val navBorderBrush = remember(palette.cardSpecular, palette.navBarBorder) {
        Brush.linearGradient(
            listOf(
                palette.cardSpecular,
                palette.navBarBorder,
                palette.navBarBorder.copy(alpha = palette.navBarBorder.alpha * 0.4f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = NavPillShape,
                    ambientColor = navShadowColor,
                    spotColor = navShadowColor
                )
                .clip(NavPillShape)
                .background(palette.navBarFill)
                .border(width = 0.9.dp, brush = navBorderBrush, shape = NavPillShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = selectedTab == item.tab
                val tint = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                val pillBg = if (isSelected) palette.navActivePill else Color.Transparent

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(item.testTag)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                        .clip(NavPillShape)
                        .background(pillBg)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelectTab(item.tab) }
                        )
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = stringResource(item.labelRes),
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(2.dp))
                    Text(
                        text = stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutHavynDialog(
    onDismiss: () -> Unit,
    onOpenInstagram: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        val cardShape = RoundedCornerShape(30.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = 0.72f),
                    spotColor = Color.Black.copy(alpha = 0.72f)
                )
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF01C1C1E), Color(0xF2101012))
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.38f),
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.24f)
                        )
                    ),
                    shape = cardShape
                )
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Minimal monochrome H mark
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF2C2C2E), Color(0xFF141416))
                            )
                        )
                        .border(
                            width = 0.9.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "H",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("about_app_name_text")
                    )
                    Text(
                        text = "${stringResource(R.string.about_developer_label)}: ${stringResource(R.string.about_developer_name)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFB8B8BE),
                        modifier = Modifier.testTag("about_developer_text")
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                // Instagram button
                Surface(
                    onClick = onOpenInstagram,
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("about_instagram_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.about_instagram_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Close button
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("about_close_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.close_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
