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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.unlock.docs.core.AppInfo
import com.unlock.docs.i18n.LocalStrings
import com.unlock.docs.ui.theme.GlassBackdrop
import com.unlock.docs.ui.theme.GlassCard
import com.unlock.docs.ui.theme.GlassTopBar
import com.unlock.docs.ui.theme.LocalGlassTokens
import com.unlock.docs.ui.theme.glassContentColumn

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val strings = LocalStrings.current
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing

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
                            IconButton(onClick = onBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = colors.iconPrimary,
                                )
                            }
                            Text(
                                strings.about,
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
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = space.contentInset, vertical = space.screen)
                        .padding(bottom = space.xxxl + space.xxxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(space.lg))

                GlassCard(
                    modifier = Modifier.glassContentColumn(space),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .padding(space.lg)
                                .fillMaxWidth(),
                    ) {
                        Text(
                            strings.appName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        Spacer(Modifier.height(space.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                strings.version,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                            )
                            Text(
                                AppInfo.VERSION,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                            )
                        }

                        Spacer(Modifier.height(space.lg))

                        Text(
                            strings.libraries,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                        )
                        Spacer(Modifier.height(space.sm))
                        AppInfo.LIBRARIES.forEach { (name, version) ->
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = space.xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                )
                                Text(
                                    version,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textTertiary,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(space.xxxl))
            }
        }
    }
}
