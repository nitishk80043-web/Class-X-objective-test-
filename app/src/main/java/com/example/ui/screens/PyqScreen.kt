package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectSummary
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.ExplanationCard
import com.example.ui.components.QuestionBadgeRow
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily

@Composable
fun PyqScreen(
  subjects: List<SubjectSummary>,
  years: List<Int>,
  questions: List<QuestionEntity>,
  selectedSubjectId: String?,
  selectedYear: Int,
  language: AppLanguage,
  onSelectSubject: (String?) -> Unit,
  onSelectYear: (Int) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onStartPyqPractice: () -> Unit,
  onStartPyqQuiz: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val subjectMap = remember(subjects) { subjects.associateBy { it.id } }
  var expandedIds by remember { mutableStateOf(setOf<String>()) }

  Column(modifier = modifier.fillMaxSize().testTag("pyq_screen")) {
    // Verified Banner + Action Buttons
    Surface(
      color = BsebTheme.extended.pyqContainer.copy(alpha = 0.45f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Verified,
            contentDescription = null,
            tint = BsebTheme.extended.pyqAccent,
            modifier = Modifier.size(22.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text =
              language.pick(
                "Verified BSEB Class 10 Previous Year Questions (${questions.size})",
                "सत्यापित बिहार बोर्ड कक्षा 10 पूर्व-वर्ष प्रश्न (${questions.size})",
              ),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = onStartPyqPractice,
            enabled = questions.isNotEmpty(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("pyq_start_practice_button"),
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(language.pick("Practice Mode", "अभ्यास मोड"))
          }
          OutlinedButton(
            onClick = onStartPyqQuiz,
            enabled = questions.isNotEmpty(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("pyq_start_quiz_button"),
          ) {
            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(language.pick("PYQ Mock Test", "PYQ मॉक टेस्ट"))
          }
        }
      }
    }

    // Subject Filter Row
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = selectedSubjectId == null,
        onClick = { onSelectSubject(null) },
        label = { Text(language.pick("All Subjects", "सभी विषय")) },
        modifier = Modifier.testTag("pyq_subject_all"),
      )
      subjects.forEach { subject ->
        FilterChip(
          selected = selectedSubjectId == subject.id,
          onClick = { onSelectSubject(subject.id) },
          label = { Text(language.pick(subject.nameEn, subject.nameHi)) },
          modifier = Modifier.testTag("pyq_subject_${subject.id}"),
        )
      }
    }

    // Year Filter Row
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = selectedYear == 0,
        onClick = { onSelectYear(0) },
        label = { Text(language.pick("All Years", "सभी वर्ष")) },
        modifier = Modifier.testTag("pyq_year_all"),
      )
      years.forEach { yr ->
        FilterChip(
          selected = selectedYear == yr,
          onClick = { onSelectYear(yr) },
          label = { Text("$yr") },
          modifier = Modifier.testTag("pyq_year_$yr"),
        )
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(questions, key = { it.id }) { q ->
        val subj = subjectMap[q.subjectId]
        val subjLabel = subj?.let { language.pick(it.nameEn, it.nameHi) }
        val isExpanded = expandedIds.contains(q.id)
        val opts = q.options(language == AppLanguage.HI)

        Surface(
          onClick = {
            expandedIds = if (isExpanded) expandedIds - q.id else expandedIds + q.id
          },
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              QuestionBadgeRow(
                question = q,
                language = language,
                subjectLabel = subjLabel,
                modifier = Modifier.weight(1f),
              )
              BookmarkIconButton(
                isBookmarked = q.isBookmarked,
                language = language,
                onClick = { onToggleBookmark(q.id) },
              )
            }
            Text(
              text = q.questionText(language == AppLanguage.HI),
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariFontFamily),
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (isExpanded) {
              opts.forEachIndexed { idx, opt ->
                val isAns = idx == q.correctIndex
                Text(
                  text = "${'A' + idx}. $opt",
                  style =
                    MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = DevanagariFontFamily,
                      fontWeight = if (isAns) FontWeight.Bold else FontWeight.Normal,
                    ),
                  color =
                    if (isAns) BsebTheme.extended.correct
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              ExplanationCard(question = q, language = language)
            } else {
              Text(
                text =
                  language.pick(
                    "Answer: (${'A' + q.correctIndex}) ${opts[q.correctIndex]} • Tap for details",
                    "उत्तर: (${'A' + q.correctIndex}) ${opts[q.correctIndex]} • विवरण के लिए टैप करें",
                  ),
                style = MaterialTheme.typography.labelMedium,
                color = BsebTheme.extended.correct,
              )
            }
          }
        }
      }
    }
  }
}
