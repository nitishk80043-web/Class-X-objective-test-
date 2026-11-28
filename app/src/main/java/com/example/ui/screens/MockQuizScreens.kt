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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.data.local.SubjectSummary
import com.example.ui.components.AnswerOptionCard
import com.example.ui.components.CountdownBadge
import com.example.ui.components.ExplanationCard
import com.example.ui.components.QuestionBadgeRow
import com.example.ui.components.formatTimerSeconds
import com.example.ui.model.AppLanguage
import com.example.ui.model.MockQuizConfig
import com.example.ui.model.MockQuizResult
import com.example.ui.model.MockQuizSessionState
import com.example.ui.model.QuizReviewFilter
import com.example.ui.model.QuizSourceFilter
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MockQuizSetupScreen(
  subjects: List<SubjectSummary>,
  language: AppLanguage,
  initialSubjectId: String? = null,
  onStartQuiz: (MockQuizConfig) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCount by remember { mutableIntStateOf(25) }
  var selectedSubjectId by remember(initialSubjectId) { mutableStateOf(initialSubjectId) }
  var selectedSource by remember { mutableStateOf(QuizSourceFilter.ALL) }
  var customMinutes by remember(selectedCount) {
    mutableIntStateOf(
      when (selectedCount) {
        25 -> 25
        50 -> 45
        else -> 90
      }
    )
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("mock_setup_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = language.pick("Configure Mock Test", "मॉक टेस्ट सेटअप करें"),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text =
            language.pick(
              "Choose 25, 50, or 100 objective questions with a live countdown timer.",
              "काउंटडाउन टाइमर के साथ 25, 50 या 100 वस्तुनिष्ठ प्रश्नों का टेस्ट चुनें।",
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Question Count: 25, 50, 100
    Text(
      text = language.pick("Number of Questions", "प्रश्नों की संख्या"),
      style = MaterialTheme.typography.titleMedium,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      listOf(25, 50, 100).forEach { count ->
        val isSelected = selectedCount == count
        Surface(
          onClick = { selectedCount = count },
          shape = RoundedCornerShape(16.dp),
          color =
            if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surface,
          border =
            BorderStroke(
              width = if (isSelected) 2.dp else 1.dp,
              color =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.weight(1f).testTag("quiz_count_$count"),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 16.dp),
          ) {
            Text(
              text = "$count",
              style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily),
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = language.pick("Questions", "प्रश्न"),
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isSelected) Color.White.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Countdown Timer Selection
    Text(
      text = language.pick("Countdown Timer", "टाइमर अवधि"),
      style = MaterialTheme.typography.titleMedium,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf(15, 25, 45, 90).forEach { mins ->
        FilterChip(
          selected = customMinutes == mins,
          onClick = { customMinutes = mins },
          leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(16.dp)) },
          label = { Text("$mins min") },
          modifier = Modifier.testTag("quiz_timer_$mins"),
        )
      }
    }

    // Subject Scope
    Text(
      text = language.pick("Select Subject", "विषय चुनें"),
      style = MaterialTheme.typography.titleMedium,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = selectedSubjectId == null,
        onClick = { selectedSubjectId = null },
        label = { Text(language.pick("All Subjects", "सभी विषय")) },
        modifier = Modifier.testTag("quiz_subject_all"),
      )
      subjects.forEach { subject ->
        FilterChip(
          selected = selectedSubjectId == subject.id,
          onClick = { selectedSubjectId = subject.id },
          label = { Text(language.pick(subject.nameEn, subject.nameHi)) },
          modifier = Modifier.testTag("quiz_subject_${subject.id}"),
        )
      }
    }

    // Question Source
    Text(
      text = language.pick("Question Pool", "प्रश्न प्रकार"),
      style = MaterialTheme.typography.titleMedium,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      QuizSourceFilter.entries.forEach { src ->
        val label =
          when (src) {
            QuizSourceFilter.ALL -> language.pick("All Syllabus", "संपूर्ण पाठ्यक्रम")
            QuizSourceFilter.PYQ -> language.pick("Verified PYQs", "सत्यापित PYQ")
            QuizSourceFilter.IMPORTANT_2027 -> language.pick("2027 Important", "2027 महत्वपूर्ण")
            QuizSourceFilter.OFFLINE_ONLY -> language.pick("Offline Saved", "ऑफलाइन सहेजे")
          }
        FilterChip(
          selected = selectedSource == src,
          onClick = { selectedSource = src },
          label = { Text(label) },
          modifier = Modifier.testTag("quiz_source_${src.name.lowercase()}"),
        )
      }
    }

    Spacer(Modifier.height(8.dp))
    val chosenSubject = subjects.find { it.id == selectedSubjectId }
    val titleEn =
      (chosenSubject?.nameEn ?: "Full Syllabus") + " Mock Test ($selectedCount Qs)"
    val titleHi =
      (chosenSubject?.nameHi ?: "संपूर्ण पाठ्यक्रम") + " मॉक टेस्ट ($selectedCount प्रश्न)"

    Button(
      onClick = {
        onStartQuiz(
          MockQuizConfig(
            titleEn = titleEn,
            titleHi = titleHi,
            questionCount = selectedCount,
            subjectId = selectedSubjectId,
            sourceFilter = selectedSource,
            durationSeconds = customMinutes * 60,
          )
        )
      },
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().height(52.dp).testTag("start_mock_quiz_button"),
    ) {
      Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(8.dp))
      Text(
        text = language.pick("Start Mock Test Now", "मॉक टेस्ट शुरू करें"),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MockQuizRunnerScreen(
  state: MockQuizSessionState,
  language: AppLanguage,
  onSelectOption: (String, Int) -> Unit,
  onClearOption: (String) -> Unit,
  onToggleMark: (String) -> Unit,
  onJumpToIndex: (Int) -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPalette by remember { mutableStateOf(false) }
  var showSubmitConfirm by remember { mutableStateOf(false) }

  if (state.isLoading) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val question = state.currentQuestion
  if (question == null) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
      Text(
        text = state.errorMessage ?: language.pick("No questions found.", "कोई प्रश्न उपलब्ध नहीं है।"),
        style = MaterialTheme.typography.bodyLarge,
      )
    }
    return
  }

  val total = state.questions.size
  val answeredCount = state.selectedAnswers.size
  val selectedOption = state.selectedAnswers[question.id]
  val isMarked = state.markedForReview.contains(question.id)
  val options = question.options(language == AppLanguage.HI)

  Column(modifier = modifier.fillMaxSize().testTag("mock_runner_screen")) {
    // Live Timer + Progress Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Q ${state.currentIndex + 1} / $total  •  ${language.pick("Answered", "उत्तर")}: $answeredCount",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
          )
          CountdownBadge(
            remainingSeconds = state.remainingSeconds,
            modifier = Modifier.testTag("quiz_countdown_timer"),
          )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
          progress = { (state.currentIndex + 1).toFloat() / total },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
        )
      }
    }

    // Question Body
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
            IconButton(
              onClick = { onToggleMark(question.id) },
              modifier = Modifier.testTag("quiz_mark_review_button"),
            ) {
              Icon(
                imageVector = if (isMarked) Icons.Default.Flag else Icons.Outlined.Flag,
                contentDescription = language.pick("Mark for Review", "समीक्षा के लिए चिह्नित करें"),
                tint = if (isMarked) BsebTheme.extended.pyqAccent else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(Modifier.height(8.dp))
          Text(
            text = question.questionText(language == AppLanguage.HI),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      options.forEachIndexed { idx, optText ->
        AnswerOptionCard(
          optionIndex = idx,
          optionText = optText,
          isSelected = selectedOption == idx,
          isCorrectOption = false,
          revealResult = false,
          enabled = true,
          onClick = { onSelectOption(question.id, idx) },
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        TextButton(
          onClick = { onClearOption(question.id) },
          enabled = selectedOption != null,
        ) {
          Text(language.pick("Clear Response", "उत्तर हटाएँ"))
        }
        TextButton(
          onClick = { showPalette = true },
          modifier = Modifier.testTag("quiz_palette_button"),
        ) {
          Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text(language.pick("Palette", "प्रश्न पैलेट"))
        }
      }
    }

    // Bottom Navigation + Submit
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onPrevious,
          enabled = state.currentIndex > 0,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("quiz_prev_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = language.pick("Previous", "पिछला"))
        }
        Button(
          onClick = { showSubmitConfirm = true },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_submit_button"),
        ) {
          Text(language.pick("Submit Test", "टेस्ट जमा करें"))
        }
        OutlinedButton(
          onClick = onNext,
          enabled = state.currentIndex < total - 1,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("quiz_next_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = language.pick("Next", "अगला"))
        }
      }
    }
  }

  if (showSubmitConfirm) {
    val skipped = total - answeredCount
    AlertDialog(
      onDismissRequest = { showSubmitConfirm = false },
      title = { Text(language.pick("Submit Mock Test?", "मॉक टेस्ट जमा करें?")) },
      text = {
        Text(
          language.pick(
            "Answered: $answeredCount | Skipped: $skipped. Are you ready to view your score?",
            "उत्तर दिए गए: $answeredCount | छोड़े गए: $skipped. क्या आप परिणाम देखना चाहते हैं?",
          )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSubmitConfirm = false
            onSubmit()
          },
          modifier = Modifier.testTag("confirm_submit_quiz_button"),
        ) {
          Text(language.pick("Submit", "जमा करें"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showSubmitConfirm = false }) {
          Text(language.pick("Continue Test", "टेस्ट जारी रखें"))
        }
      },
    )
  }

  if (showPalette) {
    ModalBottomSheet(onDismissRequest = { showPalette = false }) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Text(
          text = language.pick("Question Palette", "प्रश्न पैलेट"),
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          state.questions.forEachIndexed { idx, q ->
            val answered = state.selectedAnswers.containsKey(q.id)
            val marked = state.markedForReview.contains(q.id)
            val bg =
              when {
                idx == state.currentIndex -> MaterialTheme.colorScheme.primary
                marked -> BsebTheme.extended.pyqContainer
                answered -> BsebTheme.extended.correctContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
              }
            val fg =
              when {
                idx == state.currentIndex -> Color.White
                marked -> BsebTheme.extended.onPyqContainer
                answered -> BsebTheme.extended.onCorrectContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              }
            Surface(
              onClick = {
                onJumpToIndex(idx)
                showPalette = false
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

@Composable
fun MockQuizResultScreen(
  result: MockQuizResult?,
  language: AppLanguage,
  onRetake: () -> Unit,
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (result == null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Button(onClick = onBackHome) { Text(language.pick("Go Home", "होम जाएँ")) }
    }
    return
  }

  var filter by remember { mutableStateOf(QuizReviewFilter.ALL) }
  val filteredIndices =
    remember(result, filter) {
      result.questions.indices.filter { idx ->
        val q = result.questions[idx]
        val sel = result.selectedAnswers[q.id]
        when (filter) {
          QuizReviewFilter.ALL -> true
          QuizReviewFilter.CORRECT -> sel == q.correctIndex
          QuizReviewFilter.WRONG -> sel != null && sel != q.correctIndex
          QuizReviewFilter.SKIPPED -> sel == null
        }
      }
    }

  val ext = BsebTheme.extended
  val pctInt = result.percentage.roundToInt()

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("mock_result_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(20.dp),
        ) {
          Text(
            text = language.pick(result.titleEn, result.titleHi),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(10.dp))
          Text(
            text = "$pctInt%",
            style =
              MaterialTheme.typography.headlineLarge.copy(
                fontFamily = MonoFontFamily,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text =
              language.pick(
                "Score: ${result.correctCount} / ${result.totalQuestions}  •  Time: ${formatTimerSeconds(result.timeTakenSeconds)}",
                "अंक: ${result.correctCount} / ${result.totalQuestions}  •  समय: ${formatTimerSeconds(result.timeTakenSeconds)}",
              ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ResultStatPill(
              label = language.pick("Correct", "सही"),
              value = "${result.correctCount}",
              bg = ext.correctContainer,
              fg = ext.onCorrectContainer,
              modifier = Modifier.weight(1f),
            )
            ResultStatPill(
              label = language.pick("Wrong", "गलत"),
              value = "${result.wrongCount}",
              bg = ext.wrongContainer,
              fg = ext.onWrongContainer,
              modifier = Modifier.weight(1f),
            )
            ResultStatPill(
              label = language.pick("Skipped", "छोड़े"),
              value = "${result.skippedCount}",
              bg = MaterialTheme.colorScheme.surfaceVariant,
              fg = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
          Spacer(Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onRetake,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("retake_quiz_button"),
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(language.pick("Retake Test", "पुनः टेस्ट दें"))
            }
            OutlinedButton(
              onClick = onBackHome,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("result_home_button"),
            ) {
              Text(language.pick("Home", "होम"))
            }
          }
        }
      }
    }

    item {
      Text(
        text = language.pick("Answer Key & Solutions", "उत्तर कुंजी और व्याख्या"),
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuizReviewFilter.entries.forEach { f ->
          val label =
            when (f) {
              QuizReviewFilter.ALL -> language.pick("All", "सभी")
              QuizReviewFilter.WRONG -> language.pick("Wrong (${result.wrongCount})", "गलत (${result.wrongCount})")
              QuizReviewFilter.CORRECT -> language.pick("Correct (${result.correctCount})", "सही (${result.correctCount})")
              QuizReviewFilter.SKIPPED -> language.pick("Skipped (${result.skippedCount})", "छोड़े (${result.skippedCount})")
            }
          FilterChip(
            selected = filter == f,
            onClick = { filter = f },
            label = { Text(label) },
          )
        }
      }
    }

    itemsIndexed(filteredIndices, key = { _, idx -> result.questions[idx].id }) { _, qIdx ->
      val q = result.questions[qIdx]
      val chosen = result.selectedAnswers[q.id]
      val isCorrect = chosen == q.correctIndex
      val options = q.options(language == AppLanguage.HI)

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Q${qIdx + 1}. ${q.questionText(language == AppLanguage.HI)}",
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              language.pick(
                "Your Answer: ${chosen?.let { "${'A' + it}. ${options[it]}" } ?: "Skipped"}",
                "आपका उत्तर: ${chosen?.let { "${'A' + it}. ${options[it]}" } ?: "छोड़ा गया"}",
              ),
            style = MaterialTheme.typography.bodySmall,
            color =
              when {
                chosen == null -> MaterialTheme.colorScheme.onSurfaceVariant
                isCorrect -> ext.correct
                else -> ext.wrong
              },
          )
          Text(
            text =
              language.pick(
                "Correct Answer: ${'A' + q.correctIndex}. ${options[q.correctIndex]}",
                "सही उत्तर: ${'A' + q.correctIndex}. ${options[q.correctIndex]}",
              ),
            style = MaterialTheme.typography.labelMedium,
            color = ext.correct,
          )
          ExplanationCard(question = q, language = language)
        }
      }
    }
  }
}

@Composable
private fun ResultStatPill(
  label: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(shape = RoundedCornerShape(14.dp), color = bg, modifier = modifier) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 10.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
        color = fg,
      )
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg)
    }
  }
}
