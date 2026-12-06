package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.StylishTextViewModel
import com.example.ui.components.CopiedFloatingToast
import com.example.ui.screens.KamuScreen
import com.example.ui.screens.StyleFontScreen
import com.example.ui.screens.WordRepeaterScreen
import com.example.ui.theme.LocalSoftColors
import com.example.ui.theme.StylishTextTheme

enum class StylishTab(
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    STYLE_FONT(
        labelRes = R.string.nav_style_font,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_style_font",
    ),
    WORD_REPEATER(
        labelRes = R.string.nav_word_repeater,
        selectedIcon = Icons.Rounded.Repeat,
        unselectedIcon = Icons.Outlined.Repeat,
        testTag = "nav_word_repeater",
    ),
    KAMU(
        labelRes = R.string.nav_kamu,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_kamu",
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StylishTextViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            StylishTextTheme(themeMode = themeMode) {
                StylishTextApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun StylishTextApp(
    viewModel: StylishTextViewModel,
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val softColors = LocalSoftColors.current

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val styleFontState by viewModel.styleFontState.collectAsStateWithLifecycle()
    val wordRepeaterState by viewModel.wordRepeaterState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(StylishTab.STYLE_FONT) }
    val stateHolder = rememberSaveableStateHolder()

    BackHandler(enabled = selectedTab != StylishTab.STYLE_FONT) {
        selectedTab = StylishTab.STYLE_FONT
    }

    val copyWithFeedback: (String) -> Unit = { text ->
        if (text.isBlank()) {
            viewModel.showToast(context.getString(R.string.empty_copy_hint))
        } else {
            clipboardManager.setText(AnnotatedString(text))
            viewModel.showToast(context.getString(R.string.copied_toast))
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            softColors.headerGlowStart,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background,
        ),
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush),
    ) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    StylishBottomNavBar(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        StylishNavRail(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Crossfade(
                            targetState = selectedTab,
                            animationSpec = tween(durationMillis = 180),
                            label = "tab_crossfade",
                        ) { tab ->
                            stateHolder.SaveableStateProvider(key = tab.name) {
                                when (tab) {
                                    StylishTab.STYLE_FONT -> StyleFontScreen(
                                        uiState = styleFontState,
                                        onInputChange = viewModel::onStyleInputChange,
                                        onClearClick = viewModel::clearStyleInput,
                                        onCopyStyle = copyWithFeedback,
                                    )

                                    StylishTab.WORD_REPEATER -> WordRepeaterScreen(
                                        uiState = wordRepeaterState,
                                        onWordChange = viewModel::onRepeaterWordChange,
                                        onCountChange = viewModel::onRepeaterCountChange,
                                        onAdjustCount = viewModel::adjustRepeaterCount,
                                        onSeparatorSelected = viewModel::onSeparatorSelected,
                                        onNumberingToggle = viewModel::onUseNumberingChanged,
                                        onCopyResult = { copyWithFeedback(wordRepeaterState.result.output) },
                                        onClearClick = viewModel::clearWordRepeater,
                                    )

                                    StylishTab.KAMU -> KamuScreen(
                                        themeMode = themeMode,
                                        onThemeModeChange = viewModel::setThemeMode,
                                        onShowMessage = viewModel::showToast,
                                    )
                                }
                            }
                        }
                    }
                }

                CopiedFloatingToast(
                    message = toastMessage,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun StylishBottomNavBar(
    selectedTab: StylishTab,
    onSelectTab: (StylishTab) -> Unit,
) {
    val softColors = LocalSoftColors.current
    Box(
        modifier = Modifier.shadow(
            elevation = 14.dp,
            ambientColor = softColors.softShadow,
            spotColor = softColors.softShadow,
        ),
    ) {
        HorizontalDivider(color = softColors.cardBorder, thickness = 1.dp)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            StylishTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag(tab.testTag),
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
private fun StylishNavRail(
    selectedTab: StylishTab,
    onSelectTab: (StylishTab) -> Unit,
) {
    val softColors = LocalSoftColors.current
    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Spacer(modifier = Modifier.weight(1f))
        StylishTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = stringResource(tab.labelRes),
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .background(softColors.cardBorder),
    )
}
