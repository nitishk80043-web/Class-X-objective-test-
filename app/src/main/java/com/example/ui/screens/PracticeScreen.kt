package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AnswerOptionCard
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.ExplanationCard
import com.example.ui.components.QuestionBadgeRow
import com.example.ui.model.AppLanguage
import com.example.ui.model.PracticeFilter
import com.example.ui.model.PracticeSessionState
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PracticeScreen(
  state: PracticeSessionState,
  language: AppLanguage,
  onSelectFilter: (PracticeFilter) -> Unit,
  onSelectOption: (String, Int) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onJumpToIndex: (Int) -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showNavigator by remember { mutableStateOf(false) }

  if (state.isLoading) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  Column(modifier = modifier.fillMaxSize().testTag("practice_screen")) {
    // Filter Chips Row
    if (state.allQuestions.size > 1) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PracticeFilter.entries.forEach { filter ->
          val label =
            when (filter) {
              PracticeFilter.ALL -> language.pick("All (${state.allQuestions.size})", "सभी (${state.allQuestions.size})")
              PracticeFilter.UNPRACTICED -> language.pick("Unpracticed", "नए प्रश्न")
              PracticeFilter.PYQ_ONLY -> language.pick("Verified PYQ", "सत्यापित PYQ")
              PracticeFilter.IMPORTANT_2027 -> language.pick("2027 Important", "2027 महत्वपूर्ण")
            }
          FilterChip(
            selected = state.filter == filter,
            onClick = { onSelectFilter(filter) },
            label = { Text(label) },
            modifier = Modifier.testTag("practice_filter_${filter.name.lowercase()}"),
          )
        }
      }
    }

    val question = state.currentQuestion
    if (question == null) {
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text =
            state.errorMessage
              ?: language.pick(
                "No questions match this filter.",
                "इस फ़िल्टर के लिए कोई प्रश्न नहीं मिला।",
              ),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      return@Column
    }

    val selectedOption = state.selectedAnswers[question.id]
    val hasAnswered = selectedOption != null
    val options = question.options(language == AppLanguage.HI)
    val total = state.visibleQuestions.size
    val progress = if (total > 0) (state.currentIndex + 1).toFloat() / total else 0f

    // Progress Header
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            language.pick(
              "Question ${state.currentIndex + 1} of $total",
              "प्रश्न ${state.currentIndex + 1} / $total",
            ),
          style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.primary,
        )
        TextButton(
          onClick = { showNavigator = true },
          modifier = Modifier.testTag("practice_navigator_button"),
        ) {
          Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text(language.pick("All Qs", "सभी प्रश्न"))
        }
      }
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
      )
    }

    // Question & Options Scrollable Area
    Column(
      modifier =
        Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            QuestionBadgeRow(
              question = question,
              language = language,
              modifier = Modifier.weight(1f),
            )
            BookmarkIconButton(
              isBookmarked = question.isBookmarked,
              language = language,
              onClick = { onToggleBookmark(question.id) },
            )
          }
          Spacer(Modifier.height(10.dp))
          Text(
            text = question.questionText(language == AppLanguage.HI),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          // Show secondary script lightly for clarity when helpful
          val secondaryText =
            if (language == AppLanguage.HI) question.questionEn else question.questionHi
          if (secondaryText.isNotBlank() && secondaryText != question.questionText(language == AppLanguage.HI)) {
            Spacer(Modifier.height(6.dp))
            Text(
              text = secondaryText,
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      options.forEachIndexed { idx, optText ->
        AnswerOptionCard(
          optionIndex = idx,
          optionText = optText,
          isSelected = selectedOption == idx,
          isCorrectOption = idx == question.correctIndex,
          revealResult = hasAnswered,
          enabled = !hasAnswered,
          onClick = { onSelectOption(question.id, idx) },
        )
      }

      if (hasAnswered) {
        val isCorrect = selectedOption == question.correctIndex
        val ext = BsebTheme.extended
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (isCorrect) ext.correctContainer else ext.wrongContainer,
          modifier = Modifier.fillMaxWidth().testTag("practice_feedback_banner"),
        ) {
          Text(
            text =
              if (isCorrect) {
                language.pick(
                  "Correct Answer! Option ${'A' + question.correctIndex}",
                  "सही उत्तर! विकल्प ${'A' + question.correctIndex}",
                )
              } else {
                language.pick(
                  "Incorrect. Correct Answer is Option ${'A' + question.correctIndex}",
                  "गलत उत्तर। सही उत्तर विकल्प ${'A' + question.correctIndex} है।",
                )
              },
            style = MaterialTheme.typography.labelLarge,
            color = if (isCorrect) ext.onCorrectContainer else ext.onWrongContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
        ExplanationCard(question = question, language = language)
      }
    }

    // Bottom Previous / Next Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onPrevious,
          enabled = state.currentIndex > 0,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("practice_prev_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(language.pick("Previous", "पिछला"))
        }
        Button(
          onClick = onNext,
          enabled = state.currentIndex < state.visibleQuestions.lastIndex,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("practice_next_button"),
        ) {
          Text(language.pick("Next", "अगला"))
          Spacer(Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }

  if (showNavigator) {
    ModalBottomSheet(onDismissRequest = { showNavigator = false }) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Text(
          text = language.pick("Jump to Question", "किसी भी प्रश्न पर जाएँ"),
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          state.visibleQuestions.forEachIndexed { idx, q ->
            val answered = state.selectedAnswers[q.id]
            val bg =
              when {
                idx == state.currentIndex -> MaterialTheme.colorScheme.primary
                answered == q.correctIndex -> BsebTheme.extended.correctContainer
                answered != null -> BsebTheme.extended.wrongContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
              }
            val fg =
              when {
                idx == state.currentIndex -> Color.White
                answered == q.correctIndex -> BsebTheme.extended.onCorrectContainer
                answered != null -> BsebTheme.extended.onWrongContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              }
            Surface(
              onClick = {
                onJumpToIndex(idx)
                showNavigator = false
              },
              shape = RoundedCornerShape(10.dp),
              color = bg,
              modifier = Modifier.size(48.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                  color = fg,
                )
              }
            }
          }
        }
        Spacer(Modifier.height(24.dp))
      }
    }
  }
}
