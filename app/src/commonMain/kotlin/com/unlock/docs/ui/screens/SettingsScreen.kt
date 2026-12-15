package com.unlock.docs.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.unlock.docs.core.SettingsManager
import com.unlock.docs.i18n.AppLanguage
import com.unlock.docs.i18n.LocalStrings
import com.unlock.docs.ui.theme.GlassBackdrop
import com.unlock.docs.ui.theme.GlassCard
import com.unlock.docs.ui.theme.LocalGlassTokens
import com.unlock.docs.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentTheme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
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
            TopAppBar(
                title = {
                    Text(
                        strings.settings,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.iconPrimary,
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.glassFillElevated,
                        titleContentColor = colors.textPrimary,
                        navigationIconContentColor = colors.iconPrimary,
                        actionIconContentColor = colors.iconPrimary,
                    ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(space.screen)
                    .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(space.lg))

            var themeExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = themeExpanded,
                onExpandedChange = { themeExpanded = it },
            ) {
                OutlinedTextField(
                    value =
                        when (currentTheme) {
                            ThemeMode.LIGHT -> strings.light
                            ThemeMode.DARK -> strings.dark
                            ThemeMode.SYSTEM -> strings.system
                        },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.themeMode, color = colors.textSecondary) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = themeExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier =
                        Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                            .widthIn(max = space.panelMaxWidth)
                            .fillMaxWidth(0.8f),
                )
                ExposedDropdownMenu(
                    expanded = themeExpanded,
                    onDismissRequest = { themeExpanded = false },
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val label =
                            when (mode) {
                                ThemeMode.LIGHT -> strings.light
                                ThemeMode.DARK -> strings.dark
                                ThemeMode.SYSTEM -> strings.system
                            }
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                onThemeChange(mode)
                                themeExpanded = false
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(space.xxl))

            var languageExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = languageExpanded,
                onExpandedChange = { languageExpanded = it },
            ) {
                OutlinedTextField(
                    value = if (currentLanguage == AppLanguage.SYSTEM) strings.system else currentLanguage.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.language, color = colors.textSecondary) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageExpanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier =
                        Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                            .widthIn(max = space.panelMaxWidth)
                            .fillMaxWidth(0.8f),
                )
                ExposedDropdownMenu(
                    expanded = languageExpanded,
                    onDismissRequest = { languageExpanded = false },
                ) {
                    AppLanguage.entries.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(if (lang == AppLanguage.SYSTEM) strings.system else lang.displayName) },
                            onClick = {
                                onLanguageChange(lang)
                                languageExpanded = false
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(space.xxxl))

            GlassCard(
                modifier = Modifier.widthIn(max = space.panelMaxWidth).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(space.lg),
                    verticalArrangement = Arrangement.spacedBy(space.lg),
                ) {
                    Text(
                        strings.advancedFeatures.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                    )

                    var auditEnabled by remember { mutableStateOf(SettingsManager.isAuditLoggingEnabled()) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.auditLogging, color = colors.textPrimary)
                        Switch(
                            checked = auditEnabled,
                            onCheckedChange = {
                                auditEnabled = it
                                SettingsManager.setAuditLoggingEnabled(it)
                            },
                        )
                    }

                    var notificationsEnabled by remember { mutableStateOf(SettingsManager.isNotificationsEnabled()) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.notifications, color = colors.textPrimary)
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = {
                                notificationsEnabled = it
                                SettingsManager.setNotificationsEnabled(it)
                            },
                        )
                    }

                    var advancedRulesEnabled by remember { mutableStateOf(SettingsManager.isAdvancedRulesEnabled()) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.advancedRules, color = colors.textPrimary)
                        Switch(
                            checked = advancedRulesEnabled,
                            onCheckedChange = {
                                advancedRulesEnabled = it
                                SettingsManager.setAdvancedRulesEnabled(it)
                            },
                        )
                    }

                    var sessionResumptionEnabled by remember { mutableStateOf(SettingsManager.isSessionResumptionEnabled()) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.sessionResumption, color = colors.textPrimary)
                        Switch(
                            checked = sessionResumptionEnabled,
                            onCheckedChange = {
                                sessionResumptionEnabled = it
                                SettingsManager.setSessionResumptionEnabled(it)
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(space.xxxl))
        }
    }
}
}
