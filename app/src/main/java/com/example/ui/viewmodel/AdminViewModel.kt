package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChapterEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.SubjectEntity
import com.example.data.repository.BsebRepository
import com.example.data.repository.BulkImportResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(private val repository: BsebRepository) : ViewModel() {

  val subjects: StateFlow<List<SubjectEntity>> =
    repository.observeAllSubjectsRaw().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val chapters: StateFlow<List<ChapterEntity>> =
    repository.observeAllChaptersRaw().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _adminQuery = MutableStateFlow("")
  val adminQuery: StateFlow<String> = _adminQuery.asStateFlow()

  private val _adminSubjectFilter = MutableStateFlow<String?>(null)
  val adminSubjectFilter: StateFlow<String?> = _adminSubjectFilter.asStateFlow()

  val adminQuestions: StateFlow<List<QuestionEntity>> =
    combine(_adminQuery, _adminSubjectFilter) { q, s -> q to s }
      .flatMapLatest { (q, s) -> repository.searchQuestions(q, s, limit = 150) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _bulkResult = MutableStateFlow<BulkImportResult?>(null)
  val bulkResult: StateFlow<BulkImportResult?> = _bulkResult.asStateFlow()

  fun setAdminQuery(query: String) {
    _adminQuery.value = query
  }

  fun setAdminSubjectFilter(subjectId: String?) {
    _adminSubjectFilter.value = subjectId
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun clearBulkResult() {
    _bulkResult.value = null
  }

  fun saveQuestion(question: QuestionEntity, isNew: Boolean) {
    viewModelScope.launch {
      val finalQuestion =
        if (isNew && question.id.isBlank()) {
          question.copy(id = "adm_${UUID.randomUUID().toString().take(8)}")
        } else {
          question
        }
      repository.upsertQuestion(finalQuestion)
      _statusMessage.value =
        if (isNew) "Question added successfully." else "Question updated successfully."
    }
  }

  fun deleteQuestion(questionId: String) {
    viewModelScope.launch {
      repository.deleteQuestion(questionId)
      _statusMessage.value = "Question deleted."
    }
  }

  fun updateAnswerKey(questionId: String, correctIndex: Int) {
    viewModelScope.launch {
      repository.updateAnswerKey(questionId, correctIndex)
      _statusMessage.value = "Answer key updated to Option ${'A' + correctIndex}."
    }
  }

  fun togglePyqVerification(question: QuestionEntity, year: Int) {
    viewModelScope.launch {
      val nextPyq = !question.isVerifiedPyq
      repository.upsertQuestion(
        question.copy(
          isVerifiedPyq = nextPyq,
          pyqYear = if (nextPyq) (if (year > 0) year else 2024) else 0,
          pyqShift = if (nextPyq) question.pyqShift.ifBlank { "1st Sitting" } else "",
        )
      )
      _statusMessage.value =
        if (nextPyq) "Marked as Verified BSEB PYQ." else "Removed Verified PYQ tag."
    }
  }

  fun addSubject(
    nameEn: String,
    nameHi: String,
    descriptionEn: String,
    descriptionHi: String,
    iconKey: String,
    colorHex: Long,
  ) {
    if (nameEn.isBlank()) {
      _statusMessage.value = "Subject English name cannot be empty."
      return
    }
    viewModelScope.launch {
      val slug =
        nameEn.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "subj" }
      val id = "${slug}_${UUID.randomUUID().toString().take(4)}"
      val nextOrder = (subjects.value.maxOfOrNull { it.sortOrder } ?: 0) + 1
      repository.upsertSubject(
        SubjectEntity(
          id = id,
          nameEn = nameEn.trim(),
          nameHi = nameHi.trim().ifBlank { nameEn.trim() },
          descriptionEn = descriptionEn.trim().ifBlank { "Bihar Board Class 10 Subject" },
          descriptionHi = descriptionHi.trim().ifBlank { "बिहार बोर्ड कक्षा 10 विषय" },
          iconKey = iconKey,
          colorHex = colorHex,
          sortOrder = nextOrder,
        )
      )
      _statusMessage.value = "Subject '$nameEn' added."
    }
  }

  fun addChapter(subjectId: String, chapterNumber: Int, titleEn: String, titleHi: String) {
    if (subjectId.isBlank() || titleEn.isBlank()) {
      _statusMessage.value = "Select a subject and enter chapter title."
      return
    }
    viewModelScope.launch {
      val id = "${subjectId}_ch_${UUID.randomUUID().toString().take(5)}"
      repository.upsertChapter(
        ChapterEntity(
          id = id,
          subjectId = subjectId,
          chapterNumber = chapterNumber.coerceAtLeast(1),
          titleEn = titleEn.trim(),
          titleHi = titleHi.trim().ifBlank { titleEn.trim() },
        )
      )
      _statusMessage.value = "Chapter '$titleEn' added."
    }
  }

  fun importBulk(rawText: String, subjectId: String, chapterId: String) {
    if (rawText.isBlank()) {
      _statusMessage.value = "Paste CSV or pipe-delimited question rows first."
      return
    }
    viewModelScope.launch {
      val result = repository.importQuestionsBulk(rawText, subjectId, chapterId)
      _bulkResult.value = result
      _statusMessage.value = "Imported ${result.importedCount} question(s)."
    }
  }

  companion object {
    fun factory(repository: BsebRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          AdminViewModel(repository) as T
      }
  }
}
