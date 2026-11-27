package com.quizrevision.smartquizandrevisionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizrevision.smartquizandrevisionapp.data.model.Course
import com.quizrevision.smartquizandrevisionapp.data.model.Question
import com.quizrevision.smartquizandrevisionapp.data.model.Topic
import com.quizrevision.smartquizandrevisionapp.navigation.Screen
import com.quizrevision.smartquizandrevisionapp.ui.components.AppBottomBar
import com.quizrevision.smartquizandrevisionapp.ui.components.AppCard
import com.quizrevision.smartquizandrevisionapp.ui.components.AppTopBar
import com.quizrevision.smartquizandrevisionapp.ui.components.GhostButton
import com.quizrevision.smartquizandrevisionapp.ui.components.PrimaryButton
import com.quizrevision.smartquizandrevisionapp.ui.theme.*
import com.quizrevision.smartquizandrevisionapp.ui.viewmodel.AIGenerateUiState
import com.quizrevision.smartquizandrevisionapp.ui.viewmodel.AIGenerateViewModel
import com.quizrevision.smartquizandrevisionapp.ui.viewmodel.GenerationStatus
import com.quizrevision.smartquizandrevisionapp.util.NotificationHelper

@Composable
fun AIGenerateScreen(
    viewModel: AIGenerateViewModel,
    onAboutClick: () -> Unit,
    onNavBarSelect: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.generationStatus) {
        if (uiState.generationStatus == GenerationStatus.SUCCESS && uiState.generatedQuestions.isNotEmpty()) {
            val topicName = uiState.selectedTopic?.name ?: "Topic"
            NotificationHelper.showGenerationCompletedNotification(
                context = context,
                topicName = topicName,
                count = uiState.generatedQuestions.size
            )
        }
    }

    AIGenerateScreenContent(
        uiState = uiState,
        onCourseSelected = { viewModel.selectCourse(it) },
        onTopicSelected = { viewModel.selectTopic(it) },
        onDifficultySelected = { viewModel.selectDifficulty(it) },
        onCountSelected = { viewModel.selectCount(it) },
        onGenerate = {
            val topicName = uiState.selectedTopic?.name ?: "Topic"
            NotificationHelper.showGenerationStartedNotification(
                context = context,
                topicName = topicName,
                count = uiState.selectedCount,
                difficulty = uiState.selectedDifficulty
            )
            viewModel.generateQuestions()
        },
        onSave = { viewModel.saveQuestions() },
        onDiscard = { viewModel.discardQuestions() },
        onAboutClick = onAboutClick,
        onNavBarSelect = onNavBarSelect
    )
}

@Composable
fun AIGenerateScreenContent(
    uiState: AIGenerateUiState,
    onCourseSelected: (Course) -> Unit,
    onTopicSelected: (Topic) -> Unit,
    onDifficultySelected: (String) -> Unit,
    onCountSelected: (Int) -> Unit,
    onGenerate: () -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onAboutClick: () -> Unit,
    onNavBarSelect: (String) -> Unit
) {
    val difficulties = listOf("Easy", "Medium", "Hard")
    val counts = listOf(3, 5, 10)

    var courseExpanded by remember { mutableStateOf(false) }
    var topicExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }
    var countExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            AppTopBar(
                title = "Generate with AI",
                showAbout = true,
                onAboutClick = onAboutClick
            )
        },
        bottomBar = { AppBottomBar(currentRoute = Screen.AIGenerate.route, onSelect = onNavBarSelect) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.Spacing24, vertical = Dimens.Spacing16)
        ) {
            Text(
                "Generate custom practice questions using AI based on your selected course, topic, and difficulty level. Generated questions are saved locally on your device for offline review and quizzes.",
                color = TextDim,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(bottom = Dimens.Spacing16)
            )

            if (uiState.isOffline) {
                OfflineBanner()
                Spacer(Modifier.height(Dimens.Spacing12))
            }

            // Course Selector
            SelectorDropdownRow(
                label = "Course",
                selectedText = uiState.selectedCourse?.name ?: "Select Course",
                expanded = courseExpanded,
                onExpandedChange = { courseExpanded = it },
                items = uiState.courses,
                itemText = { it.name },
                onItemSelected = { onCourseSelected(it); courseExpanded = false }
            )

            // Topic Selector
            SelectorDropdownRow(
                label = "Topic",
                selectedText = uiState.selectedTopic?.name ?: "Select Topic",
                expanded = topicExpanded,
                onExpandedChange = { topicExpanded = it },
                items = uiState.topics,
                itemText = { it.name },
                onItemSelected = { onTopicSelected(it); topicExpanded = false }
            )

            // Difficulty Selector
            SelectorDropdownRow(
                label = "Difficulty",
                selectedText = uiState.selectedDifficulty,
                expanded = difficultyExpanded,
                onExpandedChange = { difficultyExpanded = it },
                items = difficulties,
                itemText = { it },
                onItemSelected = { onDifficultySelected(it); difficultyExpanded = false }
            )

            // Number of Questions Selector
            SelectorDropdownRow(
                label = "Number of questions",
                selectedText = "${uiState.selectedCount} questions",
                expanded = countExpanded,
                onExpandedChange = { countExpanded = it },
                items = counts,
                itemText = { "$it questions" },
                onItemSelected = { onCountSelected(it); countExpanded = false }
            )

            Spacer(Modifier.height(Dimens.Spacing8))

            PrimaryButton(
                text = if (uiState.generationStatus == GenerationStatus.LOADING) "Generating AI Questions…" else "Generate questions",
                enabled = !uiState.isOffline && uiState.generationStatus != GenerationStatus.LOADING,
                onClick = onGenerate,
                modifier = Modifier.padding(bottom = Dimens.Spacing20),
                leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )

            when (uiState.generationStatus) {
                GenerationStatus.SUCCESS -> {
                    GeneratedQuestionPreviewList(
                        questions = uiState.generatedQuestions,
                        topicName = uiState.selectedTopic?.name ?: "Topic",
                        savedSuccess = uiState.isSaved,
                        onSave = onSave,
                        onDiscard = onDiscard
                    )
                }
                GenerationStatus.LOADING -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(Dimens.Spacing32), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Accent)
                    }
                }
                GenerationStatus.ERROR -> {
                    uiState.errorMessage?.let { errorMsg ->
                        ErrorCard(message = errorMsg)
                    }
                }
                GenerationStatus.IDLE -> { /* idle */ }
            }

            Spacer(Modifier.height(Dimens.Spacing24))

            AppCard(backgroundColor = AppSurface) {
                Text(
                    "SECURITY & ARCHITECTURE NOTE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary,
                    modifier = Modifier.padding(bottom = Dimens.Spacing4)
                )
                Text(
                    "API keys are never exposed in client source code. Request payload and headers sanitize credentials. Reads API key safely from local.properties via BuildConfig.",
                    fontSize = 12.sp,
                    color = TextDim,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun <T> SelectorDropdownRow(
    label: String,
    selectedText: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<T>,
    itemText: (T) -> String,
    onItemSelected: (T) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = Dimens.Spacing12)) {
        Text(
            label.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextDim,
            modifier = Modifier.padding(bottom = Dimens.Spacing4)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.CornerRadius12))
                .background(AppSurface)
                .border(1.5.dp, Border, RoundedCornerShape(Dimens.CornerRadius12))
                .clickable { onExpandedChange(!expanded) }
                .padding(Dimens.Spacing16)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selectedText, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = TextPrimary)
                Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = TextDim, modifier = Modifier.size(18.dp))
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.background(AppSurface)
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(itemText(item), color = TextPrimary, fontWeight = FontWeight.Medium) },
                        onClick = { onItemSelected(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GeneratedQuestionPreviewList(
    questions: List<Question>,
    topicName: String,
    savedSuccess: Boolean,
    onSave: () -> Unit,
    onDiscard: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Spacing8),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "GENERATED QUESTIONS (${questions.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextDim
            )
            if (savedSuccess) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(Dimens.Spacing4))
                    Text("Saved to local storage", fontSize = 12.sp, color = Success, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (savedSuccess) {
            AppCard(backgroundColor = SuccessBackground, modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Spacing12)) {
                Text(
                    "Successfully saved ${questions.size} questions to local storage for '$topicName'!",
                    color = Success,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        questions.forEachIndexed { index, q ->
            AppCard(modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.Spacing12)) {
                Text(
                    "Q${index + 1}: ${q.text}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    modifier = Modifier.padding(bottom = Dimens.Spacing8)
                )
                Column(modifier = Modifier.padding(bottom = Dimens.Spacing8)) {
                    q.options.forEachIndexed { optIdx, opt ->
                        val prefix = ('A' + optIdx)
                        Text("$prefix) $opt", color = TextDim, fontSize = 13.sp, modifier = Modifier.padding(vertical = Dimens.Spacing2))
                    }
                }
                AppCard(backgroundColor = AccentBackground, modifier = Modifier.padding(top = Dimens.Spacing4)) {
                    Text(
                        "Explanation: ${q.explanation}",
                        color = AccentTextOnTint,
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        Row(modifier = Modifier.padding(top = Dimens.Spacing8)) {
            GhostButton(text = "Discard", onClick = onDiscard, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(Dimens.Spacing12))
            PrimaryButton(
                text = if (savedSuccess) "Saved" else "Add to my questions",
                onClick = onSave,
                enabled = !savedSuccess,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OfflineBanner() {
    AppCard(backgroundColor = OfflineBannerBackground, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = OfflineBannerText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(Dimens.Spacing8))
            Text(
                "No connection right now. You can still practice with your saved and previously generated questions offline.",
                color = OfflineBannerText,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        }
    }
}


@Composable
private fun ErrorCard(message: String) {
    AppCard(backgroundColor = OfflineBannerBackground, modifier = Modifier.fillMaxWidth()) {
        Text(
            message,
            color = ErrorColor,
            fontSize = 12.5.sp,
            lineHeight = 18.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AIGenerateScreenPreview() {
    QuizRevisionAppTheme {
        AIGenerateScreenContent(
            uiState = AIGenerateUiState(),
            onCourseSelected = {},
            onTopicSelected = {},
            onDifficultySelected = {},
            onCountSelected = {},
            onGenerate = {},
            onSave = {},
            onDiscard = {},
            onAboutClick = {},
            onNavBarSelect = {}
        )
    }
}
