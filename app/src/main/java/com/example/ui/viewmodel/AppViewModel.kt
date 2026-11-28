package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChapterSummary
import com.example.data.local.OverallProgressStats
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SubjectSummary
import com.example.data.local.UserPreferences
import com.example.data.repository.BsebRepository
import com.example.ui.model.AppLanguage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(private val repository: BsebRepository) : ViewModel() {

  val isSeeded: StateFlow<Boolean> = repository.isSeeded

  val preferences: StateFlow<UserPreferences> =
    repository.userPreferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserPreferences(),
    )

  val subjects: StateFlow<List<SubjectSummary>> =
    repository.observeSubjects().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val allChapterSummaries: StateFlow<List<ChapterSummary>> =
    repository.observeAllChapterSummaries().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val overallStats: StateFlow<OverallProgressStats> =
    repository.observeOverallStats().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = OverallProgressStats(0, 0, 0, 0, 0, 0, 0),
    )

  val bookmarkedQuestions: StateFlow<List<QuestionEntity>> =
    repository.observeBookmarkedQuestions().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val quizAttempts: StateFlow<List<QuizAttemptEntity>> =
    repository.observeQuizAttempts().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val availablePyqYears: StateFlow<List<Int>> =
    repository.observeAvailablePyqYears().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _selectedSubjectId = MutableStateFlow("math")
  val selectedSubjectId: StateFlow<String> = _selectedSubjectId.asStateFlow()

  val selectedSubjectChapters: StateFlow<List<ChapterSummary>> =
    _selectedSubjectId
      .flatMapLatest { id -> repository.observeChapters(id) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _pyqSubjectFilter = MutableStateFlow<String?>(null)
  val pyqSubjectFilter: StateFlow<String?> = _pyqSubjectFilter.asStateFlow()

  private val _pyqYearFilter = MutableStateFlow(0)
  val pyqYearFilter: StateFlow<Int> = _pyqYearFilter.asStateFlow()

  val filteredPyqs: StateFlow<List<QuestionEntity>> =
    combine(_pyqSubjectFilter, _pyqYearFilter) { subjectId, year -> subjectId to year }
      .flatMapLatest { (subjectId, year) -> repository.observeVerifiedPyqs(subjectId, year) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _searchSubjectFilter = MutableStateFlow<String?>(null)
  val searchSubjectFilter: StateFlow<String?> = _searchSubjectFilter.asStateFlow()

  val searchResults: StateFlow<List<QuestionEntity>> =
    combine(_searchQuery, _searchSubjectFilter) { query, subjectId -> query to subjectId }
      .flatMapLatest { (query, subjectId) -> repository.searchQuestions(query, subjectId) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  init {
    viewModelScope.launch { repository.initialize() }
  }

  fun selectSubject(subjectId: String) {
    _selectedSubjectId.value = subjectId
  }

  fun setPyqSubjectFilter(subjectId: String?) {
    _pyqSubjectFilter.value = subjectId
  }

  fun setPyqYearFilter(year: Int) {
    _pyqYearFilter.value = year
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setSearchSubjectFilter(subjectId: String?) {
    _searchSubjectFilter.value = subjectId
  }

  fun toggleDarkMode() = viewModelScope.launch { repository.toggleDarkMode() }

  fun setDarkMode(enabled: Boolean) = viewModelScope.launch { repository.setDarkMode(enabled) }

  fun toggleLanguage() = viewModelScope.launch { repository.toggleLanguage() }

  fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repository.setLanguage(lang) }

  fun setOfflineModeOnly(enabled: Boolean) =
    viewModelScope.launch { repository.setOfflineModeOnly(enabled) }

  fun toggleBookmark(questionId: String) =
    viewModelScope.launch { repository.toggleBookmark(questionId) }

  fun setChapterOffline(chapterId: String, downloaded: Boolean) =
    viewModelScope.launch { repository.setChapterOffline(chapterId, downloaded) }

  fun setSubjectOffline(subjectId: String, downloaded: Boolean) =
    viewModelScope.launch { repository.setSubjectOffline(subjectId, downloaded) }

  companion object {
    fun factory(repository: BsebRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AppViewModel(repository) as T
      }
  }
}
