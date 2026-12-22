package app.gamenative.ui.screen.settings

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gamenative.PrefManager
import app.gamenative.R
import app.gamenative.data.StickReturnMode
import app.gamenative.data.StickSettings
import app.gamenative.enums.AppTheme
import app.gamenative.ui.component.FocusOnOpen
import app.gamenative.ui.component.focusOnNavigationKey
import app.gamenative.ui.component.barBlurSource
import app.gamenative.ui.component.focusRing
import app.gamenative.ui.component.rememberBarBlurState
import app.gamenative.ui.component.themedBar
import app.gamenative.ui.component.themedHeaderOrNull
import app.gamenative.ui.theme.PluviaTheme
import app.gamenative.ui.theme.ThemeBackdrop
import app.gamenative.ui.theme.scaleAlpha
import app.gamenative.ui.util.TabSoundOnChange
import com.materialkolor.PaletteStyle

@Composable
fun SettingsScreen(
    appTheme: AppTheme,
    paletteStyle: PaletteStyle,
    onAppTheme: (AppTheme) -> Unit,
    onPaletteStyle: (PaletteStyle) -> Unit,
    onBack: () -> Unit,
) {
    SettingsScreenContent(
        appTheme = appTheme,
        paletteStyle = paletteStyle,
        onAppTheme = onAppTheme,
        onPaletteStyle = onPaletteStyle,
        onBack = onBack,
    )
}

@Composable
private fun SettingsScreenContent(
    appTheme: AppTheme,
    paletteStyle: PaletteStyle,
    onAppTheme: (AppTheme) -> Unit,
    onPaletteStyle: (PaletteStyle) -> Unit,
    onBack: () -> Unit,
) {
    var experimental by rememberSaveable { mutableStateOf(false) }
    TabSoundOnChange(experimental)
    val generalScroll = rememberScrollState()
    val experimentalScroll = rememberScrollState()
    val hasBackdrop = PluviaTheme.hasBackdrop
    val rowsFocus = remember { FocusRequester() }
    val backFocus = remember { FocusRequester() }
    FocusOnOpen(rowsFocus, fallback = backFocus)
    val barBlur = if (hasBackdrop) rememberBarBlurState(footer = false) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusOnNavigationKey(rowsFocus, fallback = backFocus)
            .then(
                if (hasBackdrop) {
                    Modifier
                } else {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PluviaTheme.colors.surfacePanel,
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.background,
                            ),
                        ),
                    )
                },
            ),
    ) {
        ThemeBackdrop(modifier = Modifier.barBlurSource(barBlur))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding(),
        ) {
            SettingsHeader(
                onBack = onBack,
                backFocus = backFocus,
                modifier = Modifier
                    .then(
                        themedHeaderOrNull()?.let { Modifier.themedBar(it, contentBelow = true, blurState = barBlur) }
                            ?: Modifier,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )

            ScrollableTabRow(
                selectedTabIndex = if (experimental) 1 else 0,
                edgePadding = 0.dp,
                containerColor = PluviaTheme.colors.surfacePanel,
            ) {
                Tab(
                    selected = !experimental,
                    onClick = { experimental = false },
                    text = { Text(stringResource(R.string.settings_tab_general)) },
                )
                Tab(
                    selected = experimental,
                    onClick = { experimental = true },
                    text = { Text(stringResource(R.string.settings_tab_experimental)) },
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(rowsFocus)
                    .verticalScroll(if (experimental) experimentalScroll else generalScroll)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) content@{
                Spacer(modifier = Modifier.height(8.dp))

                if (experimental) {
                    SettingsSection(
                        title = stringResource(R.string.input_controls),
                        icon = Icons.Default.Science,
                        iconTint = PluviaTheme.colors.accentCyan,
                    ) {
                        ExperimentalSettings()
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    return@content
                }

                // Emulation section
                SettingsSection(
                    title = stringResource(R.string.settings_emulation_title),
                    icon = Icons.Default.Gamepad,
                    iconTint = PluviaTheme.colors.accentCyan,
                ) {
                    SettingsGroupEmulation()
                }

                SettingsSection(
                    title = stringResource(R.string.gamenative_account_title),
                    icon = Icons.Default.AccountCircle,
                    iconTint = PluviaTheme.colors.accentPurple,
                ) {
                    SettingsGroupGameNativeAccount()
                }

                // Game launcher accounts section
                SettingsSection(
                    title = stringResource(R.string.settings_accounts_title),
                    icon = Icons.Default.ManageAccounts,
                    iconTint = PluviaTheme.colors.accentCyan,
                ) {
                    SettingsGroupAccounts()
                }

                // Performance section
                SettingsSection(
                    title = stringResource(R.string.settings_performance_title),
                    icon = Icons.Default.Speed,
                    iconTint = PluviaTheme.colors.accentWarning,
                ) {
                    SettingsGroupPerformance()
                }

                // Interface section
                SettingsSection(
                    title = stringResource(R.string.settings_interface_title),
                    icon = Icons.Default.Palette,
                    iconTint = PluviaTheme.colors.accentPurple,
                ) {
                    SettingsGroupInterface(
                        appTheme = appTheme,
                        paletteStyle = paletteStyle,
                        onAppTheme = onAppTheme,
                        onPaletteStyle = onPaletteStyle,
                    )
                }

                // Info section
                SettingsSection(
                    title = stringResource(R.string.settings_info_title),
                    icon = Icons.Default.Info,
                    iconTint = PluviaTheme.colors.accentSuccess,
                ) {
                    SettingsGroupInfo()
                }

                // Debug section
                SettingsSection(
                    title = stringResource(R.string.settings_debug_title),
                    icon = Icons.Default.BugReport,
                    iconTint = PluviaTheme.colors.accentWarning,
                ) {
                    SettingsGroupDebug()
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SettingsHeader(
    onBack: () -> Unit,
    backFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BackButton(onClick = onBack, modifier = Modifier.focusRequester(backFocus))

        // Title
        Column {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                ),
                color = themedHeaderOrNull()?.contentColor ?: MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.settings_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = PluviaTheme.colors.textMuted,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Settings icon decoration
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PluviaTheme.colors.accentCyan.copy(alpha = 0.2f),
                            Color.Transparent,
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = PluviaTheme.colors.accentCyan.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    // the ring marks focus; a theme focus color also tints the fill and icon
    val focusColor = if (PluviaTheme.spec.focus != null) PluviaTheme.colors.focus else null

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "backButtonScale",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (isFocused && focusColor != null) {
                    focusColor.copy(alpha = 0.2f)
                } else {
                    PluviaTheme.colors.surfaceElevated
                },
            )
            .then(
                if (isFocused) {
                    Modifier
                } else {
                    Modifier.border(
                        1.dp,
                        PluviaTheme.colors.borderDefault.copy(alpha = 0.3f),
                        CircleShape,
                    )
                },
            )
            .focusRing(interactionSource, CircleShape, width = 2.dp)
            .selectable(
                selected = isFocused,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.back),
            tint = if (isFocused && focusColor != null) focusColor else themedHeaderOrNull()?.contentColor?.scaleAlpha(0.8f) ?: Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
internal fun ExperimentalSettings(onChange: (StickSettings) -> Unit = {}) {
    var settings by remember { mutableStateOf(StickSettings()) }
    fun update(next: StickSettings) {
        settings = next
        onChange(next)
    }
    Column(Modifier.padding(horizontal = 20.dp)) {
        StickSwitch(R.string.direct_sticks, settings.enabled) {
            PrefManager.directSticks = it
            update(settings.copy(enabled = it))
        }
        if (settings.enabled) {
            Text(
                stringResource(R.string.direct_return_mode),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Column(Modifier.selectableGroup()) {
                for (mode in StickReturnMode.entries) {
                    val selected = mode == settings.returnMode
                    val label = when (mode) {
                        StickReturnMode.CENTER -> R.string.direct_return_center
                        StickReturnMode.CUSTOM -> R.string.direct_return_custom
                        StickReturnMode.FREE -> R.string.direct_return_free
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected, role = Role.RadioButton) {
                                PrefManager.directReturnMode = mode
                                update(settings.copy(returnMode = mode))
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected, onClick = null)
                        Text(stringResource(label))
                    }
                }
            }
            if (settings.returnMode == StickReturnMode.CUSTOM) {
                StickSlider(R.string.direct_return_x, settings.returnX, 0..100) {
                    PrefManager.directReturnX = it
                    update(settings.copy(returnX = it))
                }
                StickSlider(R.string.direct_return_y, settings.returnY, 0..100) {
                    PrefManager.directReturnY = it
                    update(settings.copy(returnY = it))
                }
            }
            if (settings.returnMode == StickReturnMode.FREE) {
                Text(
                    text = stringResource(R.string.settings_experimental_controls_hint),
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            StickSwitch(R.string.direct_use_right, settings.useRight) {
                PrefManager.directUseRight = it
                update(settings.copy(useRight = it))
            }
            StickSlider(R.string.direct_radius, settings.radius, 10..100) {
                PrefManager.directRadius = it
                update(settings.copy(radius = it))
            }
            StickResponseGraph(settings) {
                PrefManager.directCurve = it
                update(settings.copy(curve = it))
            }
            if (settings.useRight) {
                StickSlider(R.string.direct_right_zone, settings.right) {
                    PrefManager.directRightZone = it
                    update(settings.copy(right = it))
                }
                StickSwitch(R.string.direct_invert_right, settings.invertRight) {
                    PrefManager.directInvertRight = it
                    update(settings.copy(invertRight = it))
                }
            } else {
                StickSlider(R.string.direct_left_zone, settings.left) {
                    PrefManager.directLeftZone = it
                    update(settings.copy(left = it))
                }
                StickSwitch(R.string.direct_invert_left, settings.invertLeft) {
                    PrefManager.directInvertLeft = it
                    update(settings.copy(invertLeft = it))
                }
            }
        }
    }
}

@Composable
private fun StickSwitch(label: Int, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

@Composable
private fun StickSlider(label: Int, zone: Float, range: IntRange = 0..30, onChange: (Float) -> Unit) {
    var percent by remember(zone) { mutableStateOf((zone * 100).roundToInt()) }
    Text(stringResource(label, percent))
    Slider(
        value = percent.toFloat(),
        onValueChange = { percent = it.roundToInt() },
        onValueChangeFinished = { onChange(percent / 100f) },
        valueRange = range.first.toFloat()..range.last.toFloat(),
        steps = range.last - range.first - 1,
    )
}

@Composable
private fun SettingsSection(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PluviaTheme.colors.surfaceElevated,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        ) {
            // Section header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Icon with glow background
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconTint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Text(
                    text = PluviaTheme.headingText(title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = PluviaTheme.headingWeight(FontWeight.SemiBold),
                        letterSpacing = 0.3.sp,
                    ),
                    color = PluviaTheme.headingColor(Color.White),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = PluviaTheme.colors.borderDefault.copy(alpha = 0.2f),
            )

            // Section content
            content()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
    device = "spec:width=1920px,height=1080px,dpi=440,orientation=landscape",
)
@Composable
private fun Preview_SettingsScreen() {
    val isPreview = LocalInspectionMode.current
    if (!isPreview) {
        val context = LocalContext.current
        PrefManager.init(context)
    }
    PluviaTheme {
        SettingsScreenContent(
            appTheme = AppTheme.DAY,
            paletteStyle = PaletteStyle.TonalSpot,
            onAppTheme = { },
            onPaletteStyle = { },
            onBack = { },
        )
    }
}
