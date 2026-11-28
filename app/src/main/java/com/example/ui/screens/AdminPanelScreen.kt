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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectEntity
import com.example.data.repository.BulkImportResult
import com.example.ui.components.QuestionBadgeRow
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
  subjects: List<SubjectEntity>,
  chapters: List<ChapterEntity>,
  questions: List<QuestionEntity>,
  query: String,
  subjectFilter: String?,
  statusMessage: String?,
  bulkResult: BulkImportResult?,
  language: AppLanguage,
  onQueryChange: (String) -> Unit,
  onSubjectFilterChange: (String?) -> Unit,
  onSaveQuestion: (QuestionEntity, Boolean) -> Unit,
  onDeleteQuestion: (String) -> Unit,
  onUpdateAnswerKey: (String, Int) -> Unit,
  onTogglePyqVerification: (QuestionEntity, Int) -> Unit,
  onAddSubject: (String, String, String, String, String, Long) -> Unit,
  onAddChapter: (String, Int, String, String) -> Unit,
  onBulkImport: (String, String, String) -> Unit,
  onDismissStatus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var editingQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
  var showEditorDialog by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize().testTag("admin_panel_screen")) {
    if (statusMessage != null) {
      Surface(
        color = BsebTheme.extended.correctContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = statusMessage,
            style = MaterialTheme.typography.labelLarge,
            color = BsebTheme.extended.onCorrectContainer,
            modifier = Modifier.weight(1f),
          )
          OutlinedButton(onClick = onDismissStatus, modifier = Modifier.height(34.dp)) {
            Text("OK", style = MaterialTheme.typography.labelSmall)
          }
        }
      }
    }

    PrimaryTabRow(selectedTabIndex = selectedTab) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text(language.pick("Questions & Keys", "प्रश्न व उत्तर")) },
        modifier = Modifier.testTag("admin_tab_questions"),
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text(language.pick("Subjects/Chapters", "विषय/अध्याय")) },
        modifier = Modifier.testTag("admin_tab_structure"),
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = { Text(language.pick("Bulk Upload", "बल्क अपलोड")) },
        modifier = Modifier.testTag("admin_tab_bulk"),
      )
    }

    when (selectedTab) {
      0 ->
        AdminQuestionsTab(
          subjects = subjects,
          questions = questions,
          query = query,
          subjectFilter = subjectFilter,
          language = language,
          onQueryChange = onQueryChange,
          onSubjectFilterChange = onSubjectFilterChange,
          onAddNew = {
            editingQuestion = null
            showEditorDialog = true
          },
          onEdit = {
            editingQuestion = it
            showEditorDialog = true
          },
          onDelete = onDeleteQuestion,
          onUpdateAnswerKey = onUpdateAnswerKey,
          onTogglePyq = { q -> onTogglePyqVerification(q, 2024) },
        )
      1 ->
        AdminStructureTab(
          subjects = subjects,
          chapters = chapters,
          language = language,
          onAddSubject = onAddSubject,
          onAddChapter = onAddChapter,
        )
      2 ->
        AdminBulkUploadTab(
          subjects = subjects,
          chapters = chapters,
          bulkResult = bulkResult,
          language = language,
          onImport = onBulkImport,
        )
    }
  }

  if (showEditorDialog) {
    QuestionEditorDialog(
      initialQuestion = editingQuestion,
      subjects = subjects,
      chapters = chapters,
      language = language,
      onDismiss = { showEditorDialog = false },
      onSave = { q, isNew ->
        onSaveQuestion(q, isNew)
        showEditorDialog = false
      },
    )
  }
}

@Composable
private fun AdminQuestionsTab(
  subjects: List<SubjectEntity>,
  questions: List<QuestionEntity>,
  query: String,
  subjectFilter: String?,
  language: AppLanguage,
  onQueryChange: (String) -> Unit,
  onSubjectFilterChange: (String?) -> Unit,
  onAddNew: () -> Unit,
  onEdit: (QuestionEntity) -> Unit,
  onDelete: (String) -> Unit,
  onUpdateAnswerKey: (String, Int) -> Unit,
  onTogglePyq: (QuestionEntity) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = onAddNew,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_question_button"),
      ) {
        Icon(Icons.Default.Add, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(language.pick("Add New Question", "नया प्रश्न जोड़ें"))
      }

      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(language.pick("Filter questions to edit or update keys...", "संपादित करने के लिए प्रश्न खोजें...")) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_search_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = subjectFilter == null,
          onClick = { onSubjectFilterChange(null) },
          label = { Text(language.pick("All", "सभी")) },
        )
        subjects.forEach { s ->
          FilterChip(
            selected = subjectFilter == s.id,
            onClick = { onSubjectFilterChange(s.id) },
            label = { Text(language.pick(s.nameEn, s.nameHi)) },
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(questions, key = { it.id }) { q ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth().testTag("admin_question_card_${q.id}"),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            QuestionBadgeRow(question = q, language = language)
            Text(
              text = q.questionText(language == AppLanguage.HI),
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariFontFamily),
            )
            // Quick Answer Key Selector A/B/C/D
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = language.pick("Key:", "कुंजी:"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                FilterChip(
                  selected = q.correctIndex == idx,
                  onClick = { onUpdateAnswerKey(q.id, idx) },
                  label = { Text(letter, fontWeight = FontWeight.Bold) },
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = { onTogglePyq(q) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(38.dp),
              ) {
                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                  if (q.isVerifiedPyq) language.pick("Unmark PYQ", "PYQ हटाएँ")
                  else language.pick("Mark PYQ", "PYQ चिह्नित करें"),
                  style = MaterialTheme.typography.labelSmall,
                )
              }
              Spacer(Modifier.width(6.dp))
              IconButton(onClick = { onEdit(q) }, modifier = Modifier.testTag("admin_edit_${q.id}")) {
                Icon(Icons.Default.Edit, contentDescription = language.pick("Edit", "संपादित करें"))
              }
              IconButton(onClick = { onDelete(q.id) }, modifier = Modifier.testTag("admin_delete_${q.id}")) {
                Icon(
                  Icons.Default.Delete,
                  contentDescription = language.pick("Delete", "हटाएँ"),
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminStructureTab(
  subjects: List<SubjectEntity>,
  chapters: List<ChapterEntity>,
  language: AppLanguage,
  onAddSubject: (String, String, String, String, String, Long) -> Unit,
  onAddChapter: (String, Int, String, String) -> Unit,
) {
  var subjNameEn by remember { mutableStateOf("") }
  var subjNameHi by remember { mutableStateOf("") }
  var subjDescEn by remember { mutableStateOf("") }

  var selectedSubjId by remember(subjects) { mutableStateOf(subjects.firstOrNull()?.id.orEmpty()) }
  var chapterNumText by remember { mutableStateOf("6") }
  var chapterTitleEn by remember { mutableStateOf("") }
  var chapterTitleHi by remember { mutableStateOf("") }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = language.pick("Add New Subject", "नया विषय जोड़ें"),
          style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
          value = subjNameEn,
          onValueChange = { subjNameEn = it },
          label = { Text("Subject Name (English)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_subject_en_input"),
        )
        OutlinedTextField(
          value = subjNameHi,
          onValueChange = { subjNameHi = it },
          label = { Text("विषय का नाम (हिन्दी)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = subjDescEn,
          onValueChange = { subjDescEn = it },
          label = { Text("Description") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Button(
          onClick = {
            onAddSubject(subjNameEn, subjNameHi, subjDescEn, subjDescEn, "math", 0xFF1565C0L)
            subjNameEn = ""
            subjNameHi = ""
            subjDescEn = ""
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_subject_button"),
        ) {
          Text(language.pick("Create Subject", "विषय जोड़ें"))
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = language.pick("Add New Chapter (${chapters.size} total)", "नया अध्याय जोड़ें (${chapters.size} कुल)"),
          style = MaterialTheme.typography.titleMedium,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          subjects.forEach { s ->
            FilterChip(
              selected = selectedSubjId == s.id,
              onClick = { selectedSubjId = s.id },
              label = { Text(language.pick(s.nameEn, s.nameHi)) },
            )
          }
        }
        OutlinedTextField(
          value = chapterNumText,
          onValueChange = { chapterNumText = it.filter { c -> c.isDigit() }.take(3) },
          label = { Text("Chapter Number") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = chapterTitleEn,
          onValueChange = { chapterTitleEn = it },
          label = { Text("Chapter Title (English)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_chapter_en_input"),
        )
        OutlinedTextField(
          value = chapterTitleHi,
          onValueChange = { chapterTitleHi = it },
          label = { Text("अध्याय शीर्षक (हिन्दी)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Button(
          onClick = {
            onAddChapter(
              selectedSubjId,
              chapterNumText.toIntOrNull() ?: 1,
              chapterTitleEn,
              chapterTitleHi,
            )
            chapterTitleEn = ""
            chapterTitleHi = ""
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_chapter_button"),
        ) {
          Text(language.pick("Create Chapter", "अध्याय जोड़ें"))
        }
      }
    }
  }
}

@Composable
private fun AdminBulkUploadTab(
  subjects: List<SubjectEntity>,
  chapters: List<ChapterEntity>,
  bulkResult: BulkImportResult?,
  language: AppLanguage,
  onImport: (String, String, String) -> Unit,
) {
  var selectedSubjId by remember(subjects) { mutableStateOf(subjects.firstOrNull()?.id.orEmpty()) }
  val subjChapters = remember(selectedSubjId, chapters) { chapters.filter { it.subjectId == selectedSubjId } }
  var selectedChapterId by remember(selectedSubjId, subjChapters) {
    mutableStateOf(subjChapters.firstOrNull()?.id.orEmpty())
  }
  var bulkText by remember { mutableStateOf("") }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = language.pick("Target Subject & Chapter", "लक्ष्य विषय और अध्याय"),
      style = MaterialTheme.typography.titleSmall,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      subjects.forEach { s ->
        FilterChip(
          selected = selectedSubjId == s.id,
          onClick = { selectedSubjId = s.id },
          label = { Text(language.pick(s.nameEn, s.nameHi)) },
        )
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      subjChapters.forEach { ch ->
        FilterChip(
          selected = selectedChapterId == ch.id,
          onClick = { selectedChapterId = ch.id },
          label = { Text("${ch.chapterNumber}. ${language.pick(ch.titleEn, ch.titleHi)}") },
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = language.pick("Format (Pipe '|' or CSV per line):", "प्रारूप (प्रति पंक्ति '|' या CSV):"),
          style = MaterialTheme.typography.labelLarge,
        )
        Text(
          text = "QuestionEn | QuestionHi | OptA | OptB | OptC | OptD | Answer(A-D) | ExplanationHi | Imp2027(1/0) | PyqYear(0 or 2024)",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
          onClick = {
            bulkText =
              "What is the HCF of 12 and 18?|12 और 18 का म.स. क्या है?|2|3|6|12|C|12 और 18 का महत्तम समापवर्तक 6 है।|1|2024\n" +
                "SI unit of electric current is:|विद्युत धारा का SI मात्रक है:|Volt|Ampere|Ohm|Watt|B|विद्युत धारा का SI मात्रक ऐम्पियर (A) होता है।|1|0"
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("admin_load_sample_bulk_button"),
        ) {
          Text(language.pick("Load Sample Rows", "नमूना पंक्तियाँ भरें"))
        }
      }
    }

    OutlinedTextField(
      value = bulkText,
      onValueChange = { bulkText = it },
      label = { Text(language.pick("Paste Questions Here", "यहाँ प्रश्न पेस्ट करें")) },
      minLines = 6,
      maxLines = 12,
      modifier = Modifier.fillMaxWidth().testTag("admin_bulk_text_input"),
    )

    Button(
      onClick = { onImport(bulkText, selectedSubjId, selectedChapterId) },
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_bulk_import_button"),
    ) {
      Icon(Icons.Default.UploadFile, contentDescription = null)
      Spacer(Modifier.width(6.dp))
      Text(language.pick("Upload & Save Questions", "प्रश्न अपलोड करें"))
    }

    if (bulkResult != null) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = BsebTheme.extended.correctContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = "Imported: ${bulkResult.importedCount} | Skipped: ${bulkResult.skippedLines.size}",
            style = MaterialTheme.typography.labelLarge,
            color = BsebTheme.extended.onCorrectContainer,
          )
          bulkResult.skippedLines.take(5).forEach { err ->
            Text(text = err, style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }
  }
}
