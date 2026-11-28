package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterSummary
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectSummary
import com.example.ui.components.BookmarkIconButton
import com.example.ui.components.QuestionBadgeRow
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAndBookmarksScreen(
  initialTab: Int,
  query: String,
  selectedSubjectId: String?,
  subjects: List<SubjectSummary>,
  searchResults: List<QuestionEntity>,
  bookmarkedQuestions: List<QuestionEntity>,
  language: AppLanguage,
  onQueryChange: (String) -> Unit,
  onSelectSubjectFilter: (String?) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onOpenQuestionPractice: (String) -> Unit,
  onPracticeAllBookmarks: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
  val subjectMap = remember(subjects) { subjects.associateBy { it.id } }

  Column(modifier = modifier.fillMaxSize().testTag("search_bookmarks_screen")) {
    PrimaryTabRow(selectedTabIndex = activeTab) {
      Tab(
        selected = activeTab == 0,
        onClick = { activeTab = 0 },
        text = { Text(language.pick("Keyword Search", "कीवर्ड खोज")) },
        modifier = Modifier.testTag("tab_search"),
      )
      Tab(
        selected = activeTab == 1,
        onClick = { activeTab = 1 },
        text = {
          Text(
            language.pick(
              "Bookmarks (${bookmarkedQuestions.size})",
              "बुकमार्क (${bookmarkedQuestions.size})",
            )
          )
        },
        modifier = Modifier.testTag("tab_bookmarks"),
      )
    }

    if (activeTab == 0) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = query,
          onValueChange = onQueryChange,
          placeholder = {
            Text(
              language.pick(
                "Type keyword in Hindi or English (e.g., Ohm, Gandhiji)...",
                "हिंदी या अंग्रेजी में शब्द लिखें (जैसे: ओम, गाँधीजी)...",
              )
            )
          },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Default.Clear, contentDescription = language.pick("Clear", "साफ़ करें"))
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("search_keyword_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedSubjectId == null,
            onClick = { onSelectSubjectFilter(null) },
            label = { Text(language.pick("All", "सभी")) },
          )
          subjects.forEach { s ->
            FilterChip(
              selected = selectedSubjectId == s.id,
              onClick = { onSelectSubjectFilter(s.id) },
              label = { Text(language.pick(s.nameEn, s.nameHi)) },
            )
          }
        }
      }

      val list = searchResults
      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(list, key = { it.id }) { q ->
          QuestionCompactResultCard(
            question = q,
            subjectLabel = subjectMap[q.subjectId]?.let { language.pick(it.nameEn, it.nameHi) },
            language = language,
            onToggleBookmark = { onToggleBookmark(q.id) },
            onClick = { onOpenQuestionPractice(q.id) },
          )
        }
      }
    } else {
      if (bookmarkedQuestions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Bookmark,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
              modifier = Modifier.size(54.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text =
                language.pick(
                  "No bookmarked questions yet. Tap the bookmark icon during practice to save important MCQs.",
                  "अभी कोई प्रश्न बुकमार्क नहीं है। अभ्यास के दौरान महत्वपूर्ण प्रश्न सहेजने के लिए बुकमार्क आइकन दबाएँ।",
                ),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(modifier = Modifier.padding(16.dp)) {
            Button(
              onClick = onPracticeAllBookmarks,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("practice_bookmarks_button"),
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text(
                language.pick(
                  "Practice All Bookmarked (${bookmarkedQuestions.size})",
                  "सभी बुकमार्क प्रश्नों का अभ्यास करें (${bookmarkedQuestions.size})",
                )
              )
            }
          }
          LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(bookmarkedQuestions, key = { it.id }) { q ->
              QuestionCompactResultCard(
                question = q,
                subjectLabel = subjectMap[q.subjectId]?.let { language.pick(it.nameEn, it.nameHi) },
                language = language,
                onToggleBookmark = { onToggleBookmark(q.id) },
                onClick = { onOpenQuestionPractice(q.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuestionCompactResultCard(
  question: QuestionEntity,
  subjectLabel: String?,
  language: AppLanguage,
  onToggleBookmark: () -> Unit,
  onClick: () -> Unit,
) {
  val opts = question.options(language == AppLanguage.HI)
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        QuestionBadgeRow(
          question = question,
          language = language,
          subjectLabel = subjectLabel,
          modifier = Modifier.weight(1f),
        )
        BookmarkIconButton(
          isBookmarked = question.isBookmarked,
          language = language,
          onClick = onToggleBookmark,
        )
      }
      Text(
        text = question.questionText(language == AppLanguage.HI),
        style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariFontFamily),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text =
          language.pick(
            "Ans (${'A' + question.correctIndex}): ${opts[question.correctIndex]}",
            "उत्तर (${'A' + question.correctIndex}): ${opts[question.correctIndex]}",
          ),
        style = MaterialTheme.typography.labelMedium,
        color = BsebTheme.extended.correct,
      )
    }
  }
}

@Composable
fun OfflineDownloadsScreen(
  subjects: List<SubjectSummary>,
  chapters: List<ChapterSummary>,
  offlineModeOnly: Boolean,
  offlineQuestionsCount: Int,
  language: AppLanguage,
  onToggleOfflineModeOnly: (Boolean) -> Unit,
  onToggleSubjectOffline: (String, Boolean) -> Unit,
  onToggleChapterOffline: (String, Boolean) -> Unit,
  onPracticeOffline: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val chaptersBySubject = remember(chapters) { chapters.groupBy { it.subjectId } }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("offline_manager_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text =
              language.pick(
                "Offline Study Packs ($offlineQuestionsCount MCQs Ready)",
                "ऑफलाइन अध्ययन पैक ($offlineQuestionsCount प्रश्न तैयार)",
              ),
            style = MaterialTheme.typography.titleMedium,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = language.pick("Offline-Only Quiz Mode", "केवल ऑफलाइन क्विज़ मोड"),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text =
                  language.pick(
                    "Practice strictly downloaded chapters without internet",
                    "केवल डाउनलोड किए गए अध्यायों से अभ्यास करें",
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = offlineModeOnly,
              onCheckedChange = onToggleOfflineModeOnly,
              modifier = Modifier.testTag("offline_mode_switch"),
            )
          }
          Button(
            onClick = onPracticeOffline,
            enabled = offlineQuestionsCount > 0,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("practice_offline_button"),
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(language.pick("Practice Offline Questions", "ऑफलाइन प्रश्नों का अभ्यास करें"))
          }
        }
      }
    }

    subjects.forEach { subject ->
      val subjChapters = chaptersBySubject[subject.id].orEmpty()
      item(key = "subj_${subject.id}") {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = language.pick(subject.nameEn, subject.nameHi),
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "${subject.totalQuestions} MCQs",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OutlinedButton(
                onClick = { onToggleSubjectOffline(subject.id, !subject.isOfflineDownloaded) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(40.dp).testTag("offline_subject_${subject.id}"),
              ) {
                Icon(
                  imageVector =
                    if (subject.isOfflineDownloaded) Icons.Default.CloudDone
                    else Icons.Default.CloudDownload,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  if (subject.isOfflineDownloaded) language.pick("Saved", "सहेजा")
                  else language.pick("Download All", "सभी सहेजें"),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
            subjChapters.forEach { ch ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${ch.chapterNumber}. ${language.pick(ch.titleEn, ch.titleHi)} (${ch.totalQuestions})",
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onToggleChapterOffline(ch.id, !ch.isOfflineDownloaded) },
                  modifier = Modifier.testTag("offline_chapter_${ch.id}"),
                ) {
                  Icon(
                    imageVector =
                      if (ch.isOfflineDownloaded) Icons.Default.CloudDone
                      else Icons.Default.CloudDownload,
                    contentDescription = language.pick("Toggle Chapter Offline", "अध्याय ऑफलाइन"),
                    tint =
                      if (ch.isOfflineDownloaded) BsebTheme.extended.correct
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
