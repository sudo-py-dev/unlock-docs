package com.unlock.docs.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import com.unlock.docs.ui.theme.GlassLinearProgress
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import com.unlock.docs.core.CuratedWordlist
import com.unlock.docs.core.DefaultWordlists
import com.unlock.docs.core.WordlistDownloader
import com.unlock.docs.i18n.LocalStrings
import com.unlock.docs.ui.theme.GlassButton
import com.unlock.docs.ui.theme.GlassButtonStyle
import com.unlock.docs.ui.theme.GlassCard
import com.unlock.docs.ui.theme.GlassDialogContainer
import com.unlock.docs.ui.theme.GlassIconButton
import com.unlock.docs.ui.theme.GlassLevel
import com.unlock.docs.ui.theme.LocalGlassTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@Composable
fun WordlistManagerDialog(
    onDismiss: () -> Unit,
    onWordlistSelected: (String) -> Unit,
) {
    val strings = LocalStrings.current
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing

    GlassDialogContainer(onDismissRequest = onDismiss) {
        Text(
            strings.curatedWordlists,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = space.sheetMaxHeight),
            verticalArrangement = Arrangement.spacedBy(space.md),
        ) {
            items(DefaultWordlists) { wordlist ->
                WordlistCard(wordlist, onWordlistSelected)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            GlassButton(onClick = onDismiss, style = GlassButtonStyle.Secondary) {
                Text(strings.close, color = colors.textPrimary)
            }
        }
    }
}

@Composable
fun WordlistCard(
    wordlist: CuratedWordlist,
    onWordlistSelected: (String) -> Unit,
) {
    val strings = LocalStrings.current
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing
    val coroutineScope = rememberCoroutineScope()
    var isDownloaded by remember { mutableStateOf(WordlistDownloader.isDownloaded(wordlist)) }
    var downloadProgress by remember { mutableStateOf<Float?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    GlassCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(enabled = isDownloaded) {
                    WordlistDownloader.getLocalPath(wordlist)?.let { onWordlistSelected(it) }
                },
        level = GlassLevel.Muted,
    ) {
        Column(modifier = Modifier.padding(space.md).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(wordlist.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(wordlist.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(
                        "${wordlist.expectedSizeMb} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                }

                if (isDownloaded) {
                    Icon(Icons.Default.Done, contentDescription = strings.downloaded, tint = colors.iconPrimary)
                } else if (downloadProgress == null) {
                    GlassIconButton(
                        onClick = {
                            downloadProgress = 0f
                            error = null
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    WordlistDownloader.downloadWordlist(wordlist).collect { progress ->
                                        downloadProgress = progress
                                    }
                                    isDownloaded = true
                                    downloadProgress = null
                                } catch (e: Exception) {
                                    error = strings.downloadFailed + ": " + e.message
                                    downloadProgress = null
                                }
                            }
                        },
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = strings.download, tint = colors.iconPrimary)
                    }
                }
            }

            if (downloadProgress != null) {
                Spacer(Modifier.height(space.sm))
                GlassLinearProgress(
                    progress = downloadProgress ?: 0f,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            error?.let {
                Text(it, color = colors.danger, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
