package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectEntity
import com.example.ui.model.AppLanguage

@Composable
fun QuestionEditorDialog(
  initialQuestion: QuestionEntity?,
  subjects: List<SubjectEntity>,
  chapters: List<ChapterEntity>,
  language: AppLanguage,
  onDismiss: () -> Unit,
  onSave: (QuestionEntity, Boolean) -> Unit,
) {
  val isNew = initialQuestion == null
  var subjectId by remember {
    mutableStateOf(initialQuestion?.subjectId ?: subjects.firstOrNull()?.id.orEmpty())
  }
  val availableChapters = remember(subjectId, chapters) { chapters.filter { it.subjectId == subjectId } }
  var chapterId by remember(subjectId) {
    mutableStateOf(
      if (initialQuestion != null && initialQuestion.subjectId == subjectId) initialQuestion.chapterId
      else availableChapters.firstOrNull()?.id.orEmpty()
    )
  }

  var questionEn by remember { mutableStateOf(initialQuestion?.questionEn.orEmpty()) }
  var questionHi by remember { mutableStateOf(initialQuestion?.questionHi.orEmpty()) }
  var optA by remember { mutableStateOf(initialQuestion?.optionAEn.orEmpty()) }
  var optB by remember { mutableStateOf(initialQuestion?.optionBEn.orEmpty()) }
  var optC by remember { mutableStateOf(initialQuestion?.optionCEn.orEmpty()) }
  var optD by remember { mutableStateOf(initialQuestion?.optionDEn.orEmpty()) }
  var correctIndex by remember { mutableIntStateOf(initialQuestion?.correctIndex ?: 0) }
  var explanationHi by remember { mutableStateOf(initialQuestion?.explanationHi.orEmpty()) }
  var explanationEn by remember { mutableStateOf(initialQuestion?.explanationEn.orEmpty()) }
  var isImportant2027 by remember { mutableStateOf(initialQuestion?.isImportant2027 ?: true) }
  var isVerifiedPyq by remember { mutableStateOf(initialQuestion?.isVerifiedPyq ?: false) }
  var pyqYearText by remember {
    mutableStateOf(initialQuestion?.pyqYear?.takeIf { it > 0 }?.toString().orEmpty())
  }
  var pyqShift by remember { mutableStateOf(initialQuestion?.pyqShift ?: "1st Sitting") }
  var validationError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        if (isNew) language.pick("Add New MCQ", "नया प्रश्न जोड़ें")
        else language.pick("Edit MCQ", "प्रश्न संपादित करें")
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(language.pick("Subject", "विषय"), style = MaterialTheme.typography.labelMedium)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          subjects.forEach { s ->
            FilterChip(
              selected = subjectId == s.id,
              onClick = { subjectId = s.id },
              label = { Text(language.pick(s.nameEn, s.nameHi)) },
            )
          }
        }
        Text(language.pick("Chapter", "अध्याय"), style = MaterialTheme.typography.labelMedium)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          availableChapters.forEach { ch ->
            FilterChip(
              selected = chapterId == ch.id,
              onClick = { chapterId = ch.id },
              label = { Text("${ch.chapterNumber}. ${language.pick(ch.titleEn, ch.titleHi)}") },
            )
          }
        }

        OutlinedTextField(
          value = questionEn,
          onValueChange = { questionEn = it },
          label = { Text(language.pick("Question (English)", "प्रश्न (अंग्रेजी)")) },
          modifier = Modifier.fillMaxWidth().testTag("admin_q_en_input"),
        )
        OutlinedTextField(
          value = questionHi,
          onValueChange = { questionHi = it },
          label = { Text(language.pick("Question (Hindi)", "प्रश्न (हिन्दी)")) },
          modifier = Modifier.fillMaxWidth().testTag("admin_q_hi_input"),
        )
        OutlinedTextField(
          value = optA,
          onValueChange = { optA = it },
          label = { Text("Option A") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_opt_a_input"),
        )
        OutlinedTextField(
          value = optB,
          onValueChange = { optB = it },
          label = { Text("Option B") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_opt_b_input"),
        )
        OutlinedTextField(
          value = optC,
          onValueChange = { optC = it },
          label = { Text("Option C") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_opt_c_input"),
        )
        OutlinedTextField(
          value = optD,
          onValueChange = { optD = it },
          label = { Text("Option D") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("admin_opt_d_input"),
        )

        Text(language.pick("Correct Answer Key", "सही उत्तर कुंजी"), style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
            FilterChip(
              selected = correctIndex == idx,
              onClick = { correctIndex = idx },
              label = { Text(letter) },
            )
          }
        }

        OutlinedTextField(
          value = explanationHi,
          onValueChange = { explanationHi = it },
          label = { Text(language.pick("Hindi Explanation", "हिन्दी व्याख्या")) },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = explanationEn,
          onValueChange = { explanationEn = it },
          label = { Text(language.pick("English Explanation", "अंग्रेजी व्याख्या")) },
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(language.pick("Important for 2027", "2027 के लिए महत्वपूर्ण"))
          Switch(checked = isImportant2027, onCheckedChange = { isImportant2027 = it })
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(language.pick("Verified BSEB PYQ", "सत्यापित पूर्व-वर्ष प्रश्न"))
          Switch(checked = isVerifiedPyq, onCheckedChange = { isVerifiedPyq = it })
        }

        if (isVerifiedPyq) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = pyqYearText,
              onValueChange = { pyqYearText = it.filter { ch -> ch.isDigit() }.take(4) },
              label = { Text("Year (e.g. 2024)") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = pyqShift,
              onValueChange = { pyqShift = it },
              label = { Text("Sitting") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
        }

        if (validationError != null) {
          Text(
            text = validationError!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (subjectId.isBlank() || chapterId.isBlank()) {
            validationError = "Please select a subject and chapter."
            return@Button
          }
          if ((questionEn.isBlank() && questionHi.isBlank()) ||
            optA.isBlank() || optB.isBlank() || optC.isBlank() || optD.isBlank()
          ) {
            validationError = "Please enter the question and all 4 options."
            return@Button
          }
          val qEnFinal = questionEn.ifBlank { questionHi }.trim()
          val qHiFinal = questionHi.ifBlank { questionEn }.trim()
          val saved =
            (initialQuestion ?: QuestionEntity(
              id = "",
              subjectId = subjectId,
              chapterId = chapterId,
              questionEn = qEnFinal,
              questionHi = qHiFinal,
              optionAEn = optA,
              optionAHi = optA,
              optionBEn = optB,
              optionBHi = optB,
              optionCEn = optC,
              optionCHi = optC,
              optionDEn = optD,
              optionDHi = optD,
              correctIndex = correctIndex,
              explanationHi = explanationHi,
              explanationEn = explanationEn,
            )).copy(
              subjectId = subjectId,
              chapterId = chapterId,
              questionEn = qEnFinal,
              questionHi = qHiFinal,
              optionAEn = optA.trim(),
              optionAHi = if (isNew || initialQuestion?.optionAHi == initialQuestion?.optionAEn) optA.trim() else initialQuestion.optionAHi,
              optionBEn = optB.trim(),
              optionBHi = if (isNew || initialQuestion?.optionBHi == initialQuestion?.optionBEn) optB.trim() else initialQuestion.optionBHi,
              optionCEn = optC.trim(),
              optionCHi = if (isNew || initialQuestion?.optionCHi == initialQuestion?.optionCEn) optC.trim() else initialQuestion.optionCHi,
              optionDEn = optD.trim(),
              optionDHi = if (isNew || initialQuestion?.optionDHi == initialQuestion?.optionDEn) optD.trim() else initialQuestion.optionDHi,
              correctIndex = correctIndex,
              explanationHi = explanationHi.trim().ifBlank { "सही उत्तर विकल्प ${'A' + correctIndex} है।" },
              explanationEn = explanationEn.trim().ifBlank { "Correct answer is Option ${'A' + correctIndex}." },
              isImportant2027 = isImportant2027,
              isVerifiedPyq = isVerifiedPyq,
              pyqYear = if (isVerifiedPyq) (pyqYearText.toIntOrNull() ?: 2024) else 0,
              pyqShift = if (isVerifiedPyq) pyqShift.ifBlank { "1st Sitting" } else "",
            )
          onSave(saved, isNew)
        },
        modifier = Modifier.testTag("admin_save_question_button"),
      ) {
        Text(language.pick("Save", "सहेजें"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(language.pick("Cancel", "रद्द करें"))
      }
    },
  )
}
