package com.unlock.docs.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.unlock.docs.core.AppInfo
import com.unlock.docs.core.SettingsManager
import com.unlock.docs.i18n.AppLanguage
import com.unlock.docs.i18n.LocalStrings
import com.unlock.docs.ui.theme.GlassBackdrop
import com.unlock.docs.ui.theme.GlassDropdown
import com.unlock.docs.ui.theme.GlassIconButton
import com.unlock.docs.ui.theme.GlassNavigationRow
import com.unlock.docs.ui.theme.GlassSectionCard
import com.unlock.docs.ui.theme.GlassSegmentedControl
import com.unlock.docs.ui.theme.GlassSwitchRow
import com.unlock.docs.ui.theme.GlassTopBar
import com.unlock.docs.ui.theme.LocalGlassTokens
import com.unlock.docs.ui.theme.ThemeMode
import com.unlock.docs.ui.theme.glassContentColumn

@Composable
fun SettingsScreen(
    currentTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onNavigateToAbout: () -> Unit,
) {
    val strings = LocalStrings.current
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = space.contentInset, vertical = space.sm),
                ) {
                    GlassTopBar(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(space.controlHeight + space.sm)
                                    .padding(horizontal = space.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlassIconButton(onClick = onBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = strings.back,
                                    tint = colors.iconPrimary,
                                )
                            }
                            Text(
                                strings.settings,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            },
        ) { paddingValues ->
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(paddingValues)
                        .verticalScroll(scrollState)
                        .padding(horizontal = space.contentInset, vertical = space.screen)
                        .padding(bottom = space.xxxl + space.xxxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(space.lg))

                GlassSectionCard(title = strings.appearance) {
                    GlassSegmentedControl(
                        options = ThemeMode.entries,
                        selected = currentTheme,
                        onSelected = onThemeChange,
                        label = strings.themeMode,
                        modifier = Modifier.fillMaxWidth(),
                        optionLabel = { mode ->
                            when (mode) {
                                ThemeMode.LIGHT -> strings.light
                                ThemeMode.DARK -> strings.dark
                                ThemeMode.SYSTEM -> strings.system
                            }
                        },
                    )
                    GlassDropdown(
                        value = currentLanguage,
                        options = AppLanguage.entries,
                        onValueChange = onLanguageChange,
                        label = strings.language,
                        modifier = Modifier.fillMaxWidth(),
                        optionLabel = { lang ->
                            if (lang == AppLanguage.SYSTEM) strings.system else lang.displayName
                        },
                    )
                }

                Spacer(Modifier.height(space.sectionGap))

                GlassSectionCard(title = strings.recovery) {
                    var advancedRulesEnabled by remember {
                        mutableStateOf(SettingsManager.isAdvancedRulesEnabled())
                    }
                    GlassSwitchRow(
                        label = strings.advancedRules,
                        checked = advancedRulesEnabled,
                        onCheckedChange = {
                            advancedRulesEnabled = it
                            SettingsManager.setAdvancedRulesEnabled(it)
                        },
                    )
                    var sessionResumptionEnabled by remember {
                        mutableStateOf(SettingsManager.isSessionResumptionEnabled())
                    }
                    GlassSwitchRow(
                        label = strings.sessionResumption,
                        checked = sessionResumptionEnabled,
                        onCheckedChange = {
                            sessionResumptionEnabled = it
                            SettingsManager.setSessionResumptionEnabled(it)
                        },
                    )
                }

                Spacer(Modifier.height(space.sectionGap))

                GlassSectionCard(title = strings.privacyLogging) {
                    var auditEnabled by remember {
                        mutableStateOf(SettingsManager.isAuditLoggingEnabled())
                    }
                    GlassSwitchRow(
                        label = strings.auditLogging,
                        checked = auditEnabled,
                        onCheckedChange = {
                            auditEnabled = it
                            SettingsManager.setAuditLoggingEnabled(it)
                        },
                    )
                    var notificationsEnabled by remember {
                        mutableStateOf(SettingsManager.isNotificationsEnabled())
                    }
                    GlassSwitchRow(
                        label = strings.notifications,
                        checked = notificationsEnabled,
                        onCheckedChange = {
                            notificationsEnabled = it
                            SettingsManager.setNotificationsEnabled(it)
                        },
                    )
                }

                Spacer(Modifier.height(space.sectionGap))

                GlassSectionCard(title = strings.about) {
                    GlassNavigationRow(
                        title = strings.about,
                        subtitle = strings.version + " " + AppInfo.VERSION,
                        onClick = onNavigateToAbout,
                    )
                }

                Spacer(Modifier.height(space.xxxl))
            }
        }
    }
}
