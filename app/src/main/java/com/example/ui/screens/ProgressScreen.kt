package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OverallProgressStats
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SubjectSummary
import com.example.ui.components.formatTimerSeconds
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
  stats: OverallProgressStats,
  subjects: List<SubjectSummary>,
  attempts: List<QuizAttemptEntity>,
  dailyStreak: Int,
  language: AppLanguage,
  modifier: Modifier = Modifier,
) {
  val accuracy =
    if (stats.practicedQuestions > 0) (stats.correctQuestions * 100) / stats.practicedQuestions
    else 0
  val completion =
    if (stats.totalQuestions > 0) (stats.practicedQuestions * 100) / stats.totalQuestions
    else 0
  val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("progress_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = language.pick("2027 Exam Readiness", "2027 परीक्षा तैयारी प्रगति"),
            style = MaterialTheme.typography.titleLarge,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MetricCard(
              label = language.pick("Practiced", "अभ्यास"),
              value = "${stats.practicedQuestions}/${stats.totalQuestions}",
              modifier = Modifier.weight(1f),
            )
            MetricCard(
              label = language.pick("Accuracy", "सटीकता"),
              value = "$accuracy%",
              modifier = Modifier.weight(1f),
            )
            MetricCard(
              label = language.pick("Streak", "स्ट्रीक"),
              value = "${dailyStreak}d",
              modifier = Modifier.weight(1f),
            )
          }
          LinearProgressIndicator(
            progress = { (completion / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
          )
          Text(
            text =
              language.pick(
                "$completion% of question bank covered • ${stats.bookmarkedCount} bookmarked",
                "प्रश्न बैंक का $completion% पूरा • ${stats.bookmarkedCount} बुकमार्क",
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      Text(
        text = language.pick("Subject-wise Mastery", "विषयवार दक्षता"),
        style = MaterialTheme.typography.titleMedium,
      )
    }

    items(subjects, key = { it.id }) { subject ->
      val pct =
        if (subject.totalQuestions > 0) subject.practicedQuestions.toFloat() / subject.totalQuestions
        else 0f
      val subjAcc =
        if (subject.practicedQuestions > 0) (subject.correctQuestions * 100) / subject.practicedQuestions
        else 0
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = language.pick(subject.nameEn, subject.nameHi),
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = "${subject.practicedQuestions}/${subject.totalQuestions} ($subjAcc% Acc)",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          LinearProgressIndicator(
            progress = { pct.coerceIn(0f, 1f) },
            color = Color(subject.colorHex),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
          )
        }
      }
    }

    item {
      Spacer(Modifier.height(4.dp))
      Text(
        text =
          language.pick(
            "Mock Test History (${attempts.size})",
            "मॉक टेस्ट इतिहास (${attempts.size})",
          ),
        style = MaterialTheme.typography.titleMedium,
      )
    }

    if (attempts.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text =
              language.pick(
                "Take a 25, 50, or 100-question mock test to track your exam scores here.",
                "यहाँ अपने परीक्षा अंक देखने के लिए 25, 50 या 100 प्रश्नों का मॉक टेस्ट दें।",
              ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
      }
    } else {
      items(attempts, key = { it.id }) { attempt ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = language.pick(attempt.titleEn, attempt.titleHi),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text =
                  "${attempt.correctCount}/${attempt.totalQuestions} • ${formatTimerSeconds(attempt.timeTakenSeconds)} • ${dateFormatter.format(Date(attempt.timestampMillis))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "${attempt.scorePercent.roundToInt()}%",
              style =
                MaterialTheme.typography.titleLarge.copy(
                  fontFamily = MonoFontFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color =
                if (attempt.scorePercent >= 60f) BsebTheme.extended.correct
                else MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
