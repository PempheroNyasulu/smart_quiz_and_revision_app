package com.quizrevision.smartquizandrevisionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizrevision.smartquizandrevisionapp.ui.components.AppCard
import com.quizrevision.smartquizandrevisionapp.ui.components.AppTopBar
import com.quizrevision.smartquizandrevisionapp.ui.components.PrimaryButton
import com.quizrevision.smartquizandrevisionapp.ui.components.ThinProgressBar
import com.quizrevision.smartquizandrevisionapp.ui.theme.*
import com.quizrevision.smartquizandrevisionapp.ui.viewmodel.QuizUiState
import com.quizrevision.smartquizandrevisionapp.ui.viewmodel.QuizViewModel

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onExit: () -> Unit,
    onAboutClick: () -> Unit,
    onQuizComplete: (score: Int, total: Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    QuizScreenContent(
        uiState = uiState,
        onExit = onExit,
        onAboutClick = onAboutClick,
        onOptionSelected = { viewModel.selectOption(it) },
        onSubmitAnswer = { viewModel.submitAnswer() },
        onNextQuestion = { viewModel.nextQuestion(onQuizComplete) }
    )
}

@Composable
fun QuizScreenContent(
    uiState: QuizUiState,
    onExit: () -> Unit,
    onAboutClick: () -> Unit,
    onOptionSelected: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit
) {
    if (uiState.isLoading) {
        Scaffold(
            containerColor = AppBackground,
            topBar = {
                AppTopBar(
                    title = "Quiz",
                    showClose = true,
                    onClose = onExit,
                    onAboutClick = onAboutClick
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        }
        return
    }

    if (uiState.questions.isEmpty()) {
        Scaffold(
            containerColor = AppBackground,
            topBar = {
                AppTopBar(
                    title = uiState.topicName.ifBlank { "Quiz" },
                    showClose = true,
                    onClose = onExit,
                    onAboutClick = onAboutClick
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No questions available for this topic yet.", color = TextDim)
            }
        }
        return
    }

    val question = uiState.questions[uiState.currentIndex]
    val completedCount = uiState.currentIndex + (if (uiState.hasSubmittedCurrent) 1 else 0)
    val progressPercent = ((completedCount * 100) / uiState.questions.size)

    Scaffold(
        containerColor = AppBackground,
        topBar = {
            Column {
                AppTopBar(
                    title = "Question ${uiState.currentIndex + 1} of ${uiState.questions.size}",
                    showClose = true,
                    onClose = onExit,
                    onAboutClick = onAboutClick
                )
                ThinProgressBar(percent = progressPercent)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = Dimens.Spacing24, vertical = Dimens.Spacing16)
        ) {
            Text(
                uiState.topicName,
                style = MaterialTheme.typography.bodySmall,
                color = Primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = Dimens.Spacing8)
            )

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    question.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 17.sp,
                    lineHeight = 24.sp
                )
            }

            Spacer(Modifier.height(Dimens.Spacing20))

            question.options.forEachIndexed { index, optionText ->
                val isSelected = uiState.selectedOption == index
                val isCorrectAnswer = index == question.correctIndex

                val borderColor = when {
                    !uiState.hasSubmittedCurrent && isSelected -> Primary
                    uiState.hasSubmittedCurrent && isCorrectAnswer -> Success
                    uiState.hasSubmittedCurrent && isSelected -> ErrorColor
                    else -> Border
                }
                val fillColor = when {
                    !uiState.hasSubmittedCurrent && isSelected -> PrimaryTint
                    uiState.hasSubmittedCurrent && isCorrectAnswer -> SuccessBackground
                    uiState.hasSubmittedCurrent && isSelected -> ErrorColor.copy(alpha = 0.08f)
                    else -> AppSurface
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Dimens.Spacing12)
                        .clip(RoundedCornerShape(Dimens.CornerRadius14))
                        .background(fillColor)
                        .border(1.5.dp, borderColor, RoundedCornerShape(Dimens.CornerRadius14))
                        .clickable(enabled = !uiState.hasSubmittedCurrent) { onOptionSelected(index) }
                        .padding(Dimens.Spacing16)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isSelected || (uiState.hasSubmittedCurrent && isCorrectAnswer)) borderColor else AppSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.hasSubmittedCurrent && isCorrectAnswer) {
                            Icon(Icons.Filled.Check, contentDescription = "Correct", tint = AppSurface, modifier = Modifier.size(14.dp))
                        } else if (uiState.hasSubmittedCurrent && isSelected && !isCorrectAnswer) {
                            Icon(Icons.Filled.Close, contentDescription = "Incorrect", tint = AppSurface, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(Modifier.width(Dimens.Spacing12))
                    Text(optionText, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = TextPrimary)
                }
            }

            if (uiState.hasSubmittedCurrent) {
                AppCard(backgroundColor = AccentBackground, modifier = Modifier.padding(top = Dimens.Spacing4)) {
                    Text(
                        question.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentTextOnTint,
                        fontSize = 12.5.sp
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = if (!uiState.hasSubmittedCurrent) "Submit answer"
                else if (uiState.currentIndex == uiState.questions.lastIndex) "See results"
                else "Next question",
                enabled = uiState.hasSubmittedCurrent || uiState.selectedOption != null,
                onClick = {
                    if (!uiState.hasSubmittedCurrent) {
                        onSubmitAnswer()
                    } else {
                        onNextQuestion()
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    QuizRevisionAppTheme {
        QuizScreenContent(
            uiState = QuizUiState(questions = emptyList()),
            onExit = {},
            onAboutClick = {},
            onOptionSelected = {},
            onSubmitAnswer = {},
            onNextQuestion = {}
        )
    }
}
