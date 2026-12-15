package com.unlock.docs.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import com.unlock.docs.ui.theme.GlassCircularProgress
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.unlock.docs.ui.theme.GlassButton
import com.unlock.docs.ui.theme.GlassButtonStyle
import com.unlock.docs.ui.theme.GlassDialog
import com.unlock.docs.ui.theme.GlassIconButton
import com.unlock.docs.ui.theme.GlassLinearProgress
import com.unlock.docs.ui.theme.GlassSlider
import com.unlock.docs.ui.theme.GlassTabRow
import com.unlock.docs.ui.theme.GlassTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import com.unlock.docs.core.UnlockEngine
import com.unlock.docs.core.AuditLogger
import com.unlock.docs.core.NotificationManager
import com.unlock.docs.core.RuleEngine
import com.unlock.docs.core.SessionManager
import com.unlock.docs.core.SettingsManager
import com.unlock.docs.core.format.HandlerRegistry
import com.unlock.docs.i18n.LocalStrings
import com.unlock.docs.ui.components.FilePicker
import com.unlock.docs.ui.theme.GlassCard
import com.unlock.docs.ui.theme.GlassLevel
import com.unlock.docs.ui.theme.LocalGlassTokens
import com.unlock.docs.ui.theme.glassContentColumn
import com.unlock.docs.ui.theme.GlassTopBar
import com.unlock.docs.utils.PatternGenerator
import com.unlock.docs.utils.WordlistReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.asFlow

enum class AttackMode { PATTERN, WORDLIST }

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@Composable
fun MainScreen(onNavigateToSettings: () -> Unit, onNavigateToAbout: () -> Unit) {
    val strings = LocalStrings.current
    val clipboardManager = LocalClipboardManager.current
    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing

    // Target File State
    var selectedPath by remember { mutableStateOf<String?>(null) }
    var showTargetPicker by remember { mutableStateOf(false) }

    // Engine State
    var result by remember { mutableStateOf<String?>(null) }
    var foundPassword by remember { mutableStateOf<String?>(null) }
    var isRunning by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(0L) }
    var currentChecked by remember { mutableStateOf(0L) }
    var totalProgress by remember { mutableStateOf(0L) }
    var showResultDialog by remember { mutableStateOf(false) }
    var showResumeDialog by remember { mutableStateOf(false) }
    var pendingResumeOffset by remember { mutableStateOf(0L) }

    // Mode State
    var currentMode by remember { mutableStateOf(AttackMode.PATTERN) }

    // Pattern State
    var pattern by remember { mutableStateOf("0123456789") }
    var minLen by remember { mutableStateOf("1") }
    var maxLen by remember { mutableStateOf("4") }

    // Wordlist State
    var wordlistPath by remember { mutableStateOf<String?>(null) }
    var showWordlistPicker by remember { mutableStateOf(false) }
    var showWordlistManager by remember { mutableStateOf(false) }

    // Thread State
    var threadCount by remember { mutableStateOf(1f) }

    val coroutineScope = rememberCoroutineScope()
    var attackJob by remember { mutableStateOf<Job?>(null) }

    fun stopBruteForce() {
        attackJob?.cancel()
        attackJob = null
        isRunning = false
        speed = 0L
        result = null
    }

    fun startBruteForce(path: String, offset: Long) {
        isRunning = true
        result = "${strings.progress}..."
        foundPassword = null
        currentChecked = offset
        totalProgress = if (currentMode == AttackMode.PATTERN) {
            PatternGenerator.countPasswords(
                pattern,
                minLen.toIntOrNull() ?: 1,
                maxLen.toIntOrNull() ?: 4
            )
        } else {
            wordlistPath?.let { WordlistReader.countPasswords(it) } ?: 0L
        }


        attackJob = coroutineScope.launch(Dispatchers.Default) {
            val startTime = kotlinx.datetime.Clock.System.now().epochSeconds
            val lower = path.lowercase()
            val handler = if (lower.endsWith(".zip")) HandlerRegistry.zipHandler else HandlerRegistry.officeHandler

            if (handler == null) {
                result = strings.unsupportedFormat
                isRunning = false
                return@launch
            }

            val engine = UnlockEngine(handler, path)
            // Session offsets are always in base-password space (before rule expansion).
            var baseProcessed = 0L

            val progressJob = launch {
                var lastProgress = 0L
                var lastSaveTime = 0L
                while (isActive) {
                    delay(1000)
                    val current = engine.progress.value + offset
                    currentChecked = current
                    speed = current - offset - lastProgress
                    lastProgress = current - offset

                    if (SettingsManager.isSessionResumptionEnabled()) {
                        val now = kotlinx.datetime.Clock.System.now().epochSeconds
                        if (now - lastSaveTime >= 10) {
                            SessionManager.saveSession(path, currentMode.name, offset + baseProcessed)
                            lastSaveTime = now
                        }
                    }
                }
            }

            try {
                val basePasswords =
                    if (currentMode == AttackMode.PATTERN) {
                        PatternGenerator.generatePasswords(
                            pattern,
                            minLen.toIntOrNull() ?: 1,
                            maxLen.toIntOrNull() ?: 4,
                        )
                    } else {
                        wordlistPath?.let { WordlistReader.readPasswords(it) }
                            ?: kotlinx.coroutines.flow.emptyFlow()
                    }

                val droppedPasswords =
                    if (offset > 0) {
                        // Long-safe skip in base-password space.
                        var skipped = 0L
                        basePasswords.filter { _ ->
                            if (skipped < offset) {
                                skipped++
                                false
                            } else {
                                true
                            }
                        }
                    } else {
                        basePasswords
                    }

                val countedBase = droppedPasswords.onEach { baseProcessed++ }

                val passwords = if (SettingsManager.isAdvancedRulesEnabled()) {
                    countedBase.flatMapConcat { word -> RuleEngine.applyRules(word).asFlow() }
                } else {
                    countedBase
                }

                val found = engine.unlock(passwords, concurrency = threadCount.toInt())
                progressJob.cancel()

                val endTime = kotlinx.datetime.Clock.System.now().epochSeconds
                val duration = endTime - startTime

                foundPassword = found
                result =
                    if (found != null) {
                        "${strings.passwordFound} $found"
                    } else {
                        strings.passwordNotFound
                    }

                if (SettingsManager.isAuditLoggingEnabled()) {
                    AuditLogger.logAttack(
                        filePath = path,
                        mode = currentMode.name,
                        durationSeconds = duration,
                        result = if (found != null) "FOUND" else "NOT FOUND"
                    )
                }

                if (SettingsManager.isNotificationsEnabled()) {
                    NotificationManager.notifyCompletion(success = found != null)
                }

                if (found != null || offset + baseProcessed >= totalProgress) {
                    SessionManager.clearSession(path)
                } else if (SettingsManager.isSessionResumptionEnabled()) {
                    SessionManager.saveSession(path, currentMode.name, offset + baseProcessed)
                }

                showResultDialog = true
            } catch (_: CancellationException) {
                progressJob.cancel()
                if (SettingsManager.isSessionResumptionEnabled()) {
                    SessionManager.saveSession(path, currentMode.name, offset + baseProcessed)
                }
            } finally {
                isRunning = false
                speed = 0L
                attackJob = null
            }
        }
    }

    Scaffold(
        containerColor = colors.transparent,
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
                                .height(tokens.spacing.controlHeight + space.sm)
                                .padding(horizontal = space.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            strings.appName,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlassIconButton(onClick = onNavigateToAbout) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = strings.about,
                                    tint = colors.iconPrimary,
                                )
                            }
                            GlassIconButton(onClick = onNavigateToSettings) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = strings.settings,
                                    tint = colors.iconPrimary,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = space.contentInset, vertical = space.screen),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space.sectionGap),
        ) {
            // Target File Selection Card
            GlassTextField(
                value = selectedPath ?: "",
                onValueChange = {},
                readOnly = true,
                label = strings.selectFile,
                placeholder = strings.fileNotSelected,
                trailing = {
                    GlassIconButton(onClick = { showTargetPicker = true }) {
                        Icon(Icons.Default.Folder, contentDescription = strings.selectFile, tint = colors.iconPrimary)
                    }
                },
                modifier = Modifier.glassContentColumn(space).animateContentSize(),
            )

            Column(
                modifier = Modifier.glassContentColumn(space),
                verticalArrangement = Arrangement.spacedBy(space.itemGap),
            ) {
                GlassTabRow(
                    tabs = listOf(strings.patternMode, strings.wordlistMode),
                    selectedIndex = currentMode.ordinal,
                    onSelected = { index ->
                        currentMode = AttackMode.entries[index]
                    },
                    modifier = Modifier.glassContentColumn(space),
                )

                // Attack Configuration Card
                GlassCard(modifier = Modifier.glassContentColumn(space).animateContentSize()) {
                    AnimatedContent(
                        targetState = currentMode,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                    slideOutHorizontally { width -> -width } + fadeOut()
                                )
                            } else {
                                (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                    slideOutHorizontally { width -> width } + fadeOut()
                                )
                            }.using(SizeTransform(clip = false))
                        },
                        label = "Attack Mode Transition"
                    ) { mode ->
                        Column(
                            modifier = Modifier.padding(space.lg).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(space.itemGapLoose),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (mode == AttackMode.PATTERN) {
                                GlassTextField(
                                    value = pattern,
                                    onValueChange = { pattern = it },
                                    label = strings.patternMode,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(space.itemGapLoose)) {
                                    GlassTextField(
                                        value = minLen,
                                        onValueChange = { minLen = it },
                                        label = strings.minLength,
                                        modifier = Modifier.weight(1f),
                                    )
                                    GlassTextField(
                                        value = maxLen,
                                        onValueChange = { maxLen = it },
                                        label = strings.maxLength,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                GlassTextField(
                                    value = wordlistPath ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = strings.wordlistMode,
                                    placeholder = strings.fileNotSelected,
                                    modifier = Modifier.fillMaxWidth(),
                                    trailing = {
                                        Row {
                                            GlassIconButton(onClick = { showWordlistPicker = true }) {
                                                Icon(
                                                    Icons.Default.Folder,
                                                    contentDescription = strings.localFile,
                                                    tint = colors.iconPrimary,
                                                    modifier = Modifier.size(space.iconMd),
                                                )
                                            }
                                            GlassIconButton(onClick = { showWordlistManager = true }) {
                                                Icon(
                                                    Icons.Default.CloudDownload,
                                                    contentDescription = strings.download,
                                                    tint = colors.iconPrimary,
                                                    modifier = Modifier.size(space.iconMd),
                                                )
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

            }

            // Thread Selection
            GlassSlider(
                value = threadCount,
                onValueChange = { threadCount = it },
                valueRange = 1f..8f,
                steps = 6,
                label = strings.threads,
                valueLabel = threadCount.toInt().toString(),
                modifier = Modifier.glassContentColumn(space),
            )

            // Start Button
            val canStart =
                selectedPath != null &&
                    (currentMode == AttackMode.PATTERN || wordlistPath != null)
            val isStartEnabled = isRunning || canStart

            AnimatedVisibility(
                visible = isRunning,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                ProgressCard(
                    currentChecked = currentChecked,
                    totalProgress = totalProgress,
                    speed = speed,
                    strings = strings,
                    modifier = Modifier
                        .glassContentColumn(space)
                        .padding(bottom = space.sm)
                )
            }

            GlassButton(
                onClick = {
                    if (isRunning) {
                        stopBruteForce()
                        return@GlassButton
                    }
                    val path = selectedPath
                    if (path != null) {
                        val savedOffset = SessionManager.getSession(path)
                        if (SettingsManager.isSessionResumptionEnabled() && savedOffset != null && savedOffset > 0) {
                            pendingResumeOffset = savedOffset
                            showResumeDialog = true
                        } else {
                            startBruteForce(path, 0L)
                        }
                    }
                },
                enabled = isStartEnabled,
                style = GlassButtonStyle.Primary,
                modifier = Modifier.glassContentColumn(space).fillMaxWidth(),
            ) {
                Text(
                    if (isRunning) strings.stopBruteForce else strings.startBruteForce,
                    color = if (isStartEnabled) colors.onControl else colors.onControlDisabled,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }

    if (showResumeDialog) {
        GlassDialog(
            onDismissRequest = { showResumeDialog = false },
            title = strings.resumeSessionTitle,
            text = strings.resumeSessionBody,
            confirmLabel = strings.resume,
            onConfirm = {
                showResumeDialog = false
                selectedPath?.let { startBruteForce(it, pendingResumeOffset) }
            },
            dismissLabel = strings.restart,
            onDismiss = {
                showResumeDialog = false
                selectedPath?.let {
                    SessionManager.clearSession(it)
                    startBruteForce(it, 0L)
                }
            },
        )
    }

    if (showResultDialog) {
        val success = result?.startsWith(strings.passwordFound) == true
        GlassDialog(
            onDismissRequest = { showResultDialog = false },
            title = strings.appName,
            text = result ?: "",
            confirmLabel = strings.ok,
            onConfirm = { showResultDialog = false },
            dismissLabel = if (foundPassword != null) strings.copy else null,
            onDismiss =
                if (foundPassword != null) {
                    {
                        clipboardManager.setText(AnnotatedString(foundPassword!!))
                        showResultDialog = false
                    }
                } else {
                    null
                },
            emphasizeText = !success,
        )
    }

    FilePicker(
        show = showTargetPicker,
        allowedExtensions = listOf("zip", "doc", "docx", "xls", "xlsx", "ppt", "pptx")
    ) { path ->
        showTargetPicker = false
        if (path != null) selectedPath = path
    }

    FilePicker(
        show = showWordlistPicker,
        allowedExtensions = listOf("txt", "csv")
    ) { path ->
        showWordlistPicker = false
        if (path != null) wordlistPath = path
    }

    if (showWordlistManager) {
        com.unlock.docs.ui.components.WordlistManagerDialog(
            onDismiss = { showWordlistManager = false },
            onWordlistSelected = { path ->
                wordlistPath = path
                showWordlistManager = false
            },
        )
    }
}

@Composable
private fun ProgressCard(
    currentChecked: Long,
    totalProgress: Long,
    speed: Long,
    strings: com.unlock.docs.i18n.AppStrings,
    modifier: Modifier = Modifier
) {
    val progressValue = if (totalProgress > 0) {
        (currentChecked.toFloat() / totalProgress.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    
    val animatedProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = progressValue,
        animationSpec = androidx.compose.material3.ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "ProgressAnimation"
    )

    val etaSeconds = if (speed > 0 && totalProgress > 0) {
        val remaining = totalProgress - currentChecked
        (remaining / speed).coerceAtLeast(0L)
    } else {
        -1L
    }

    val formattedEta = remember(etaSeconds) {
        if (etaSeconds < 0) {
            "--"
        } else if (etaSeconds < 60) {
            "${etaSeconds}s"
        } else {
            val minutes = etaSeconds / 60
            val remainingSeconds = etaSeconds % 60
            if (minutes < 60) {
                "${minutes}m ${remainingSeconds}s"
            } else {
                val hours = minutes / 60
                val remainingMinutes = minutes % 60
                "${hours}h ${remainingMinutes}m"
            }
        }
    }

    val tokens = LocalGlassTokens.current
    val colors = tokens.colors
    val space = tokens.spacing

    GlassCard(
        modifier = modifier,
        level = GlassLevel.Elevated,
    ) {
        Column(
            modifier = Modifier
                .padding(space.xl)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(space.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(space.sm)
                ) {
                    GlassCircularProgress(
                        modifier = Modifier.size(space.xl),
                    )
                    Text(
                        text = strings.progress + "...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                
                if (totalProgress > 0) {
                    Text(
                        text = "${(progressValue * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }

            if (totalProgress > 0) {
                GlassLinearProgress(
                    progress = animatedProgress,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                GlassLinearProgress(
                    progress = 0.35f,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = strings.speed,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(space.xl)
                    )
                    Spacer(modifier = Modifier.height(space.xs))
                    Text(
                        text = if (speed > 0) "$speed/s" else "--",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
                    Text(
                        text = strings.speed,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }

                Box(
                    modifier = Modifier
                        .width(space.hairline)
                        .height(space.xxxl)
                        .background(colors.border)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = strings.checked,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(space.xl)
                    )
                    Spacer(modifier = Modifier.height(space.xs))
                    Text(
                        text = if (totalProgress > 0) "$currentChecked/$totalProgress" else "$currentChecked",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.checked,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }

                Box(
                    modifier = Modifier
                        .width(space.hairline)
                        .height(space.xxxl)
                        .background(colors.border)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = strings.eta,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(space.xl)
                    )
                    Spacer(modifier = Modifier.height(space.xs))
                    Text(
                        text = formattedEta,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textSecondary
                    )
                    Text(
                        text = strings.eta,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }
            }
        }
    }
}
