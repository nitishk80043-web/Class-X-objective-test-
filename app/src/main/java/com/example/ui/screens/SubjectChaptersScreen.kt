package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterSummary
import com.example.data.local.SubjectSummary
import com.example.ui.components.BadgePill
import com.example.ui.components.subjectIconForKey
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily

@Composable
fun SubjectChaptersScreen(
  subject: SubjectSummary?,
  chapters: List<ChapterSummary>,
  language: AppLanguage,
  onPracticeChapter: (ChapterSummary) -> Unit,
  onQuizChapter: (ChapterSummary) -> Unit,
  onSubjectMockTest: (String) -> Unit,
  onToggleSubjectOffline: (String, Boolean) -> Unit,
  onToggleChapterOffline: (String, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("subject_chapters_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (subject != null) {
      item {
        val accent = Color(subject.colorHex)
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
              ) {
                Icon(
                  imageVector = subjectIconForKey(subject.iconKey),
                  contentDescription = subject.nameEn,
                  tint = accent,
                  modifier = Modifier.size(28.dp),
                )
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = language.pick(subject.nameEn, subject.nameHi),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    language.pick(
                      "${subject.chapterCount} Chapters • ${subject.totalQuestions} Verified MCQs",
                      "${subject.chapterCount} अध्याय • ${subject.totalQuestions} वस्तुनिष्ठ प्रश्न",
                    ),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(
                onClick = { onSubjectMockTest(subject.id) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("subject_mock_test_button"),
              ) {
                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(language.pick("Subject Mock Test", "विषय मॉक टेस्ट"))
              }
              OutlinedButton(
                onClick = { onToggleSubjectOffline(subject.id, !subject.isOfflineDownloaded) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("subject_offline_button"),
              ) {
                Icon(
                  imageVector =
                    if (subject.isOfflineDownloaded) Icons.Default.CloudDone
                    else Icons.Default.CloudDownload,
                  contentDescription = language.pick("Offline Download", "ऑफलाइन डाउनलोड"),
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  if (subject.isOfflineDownloaded) language.pick("Saved", "सहेजा")
                  else language.pick("Save Offline", "ऑफलाइन")
                )
              }
            }
          }
        }
      }
    }

    items(chapters, key = { it.id }) { chapter ->
      ChapterCard(
        chapter = chapter,
        language = language,
        onPractice = { onPracticeChapter(chapter) },
        onQuiz = { onQuizChapter(chapter) },
        onToggleOffline = { onToggleChapterOffline(chapter.id, !chapter.isOfflineDownloaded) },
      )
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun ChapterCard(
  chapter: ChapterSummary,
  language: AppLanguage,
  onPractice: () -> Unit,
  onQuiz: () -> Unit,
  onToggleOffline: () -> Unit,
) {
  val progress =
    if (chapter.totalQuestions > 0) chapter.practicedQuestions.toFloat() / chapter.totalQuestions
    else 0f

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 1.dp,
    modifier = Modifier.fillMaxWidth().testTag("chapter_card_${chapter.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.Top) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
          Text(
            text = "${chapter.chapterNumber}",
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = language.pick(chapter.titleEn, chapter.titleHi),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BadgePill(
              text = "${chapter.totalQuestions} MCQs",
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (chapter.pyqCount > 0) {
              BadgePill(
                text = "${chapter.pyqCount} PYQ",
                icon = Icons.Default.Verified,
                containerColor = BsebTheme.extended.pyqContainer,
                contentColor = BsebTheme.extended.onPyqContainer,
              )
            }
            if (chapter.importantCount > 0) {
              BadgePill(
                text = "${chapter.importantCount} Imp",
                icon = Icons.Default.Star,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
        IconButton(
          onClick = onToggleOffline,
          modifier = Modifier.testTag("chapter_offline_toggle_${chapter.id}"),
        ) {
          Icon(
            imageVector =
              if (chapter.isOfflineDownloaded) Icons.Default.CloudDone
              else Icons.Default.CloudDownload,
            contentDescription = language.pick("Toggle Chapter Offline", "अध्याय ऑफलाइन सहेजें"),
            tint =
              if (chapter.isOfflineDownloaded) BsebTheme.extended.correct
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            language.pick(
              "Practiced: ${chapter.practicedQuestions}/${chapter.totalQuestions}",
              "अभ्यास: ${chapter.practicedQuestions}/${chapter.totalQuestions}",
            ),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text =
            language.pick(
              "Correct: ${chapter.correctQuestions}",
              "सही: ${chapter.correctQuestions}",
            ),
          style = MaterialTheme.typography.labelSmall,
          color = BsebTheme.extended.correct,
        )
      }
      Spacer(Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
      )
      Spacer(Modifier.height(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
          onClick = onPractice,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("practice_chapter_${chapter.id}"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text(language.pick("Practice", "अभ्यास करें"))
        }
        OutlinedButton(
          onClick = onQuiz,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_chapter_${chapter.id}"),
        ) {
          Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text(language.pick("Chapter Quiz", "अध्याय टेस्ट"))
        }
      }
    }
  }
}
