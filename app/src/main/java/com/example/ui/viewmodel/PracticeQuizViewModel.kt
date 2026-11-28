package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.repository.BsebRepository
import com.example.ui.model.MockQuizConfig
import com.example.ui.model.MockQuizResult
import com.example.ui.model.MockQuizSessionState
import com.example.ui.model.PracticeFilter
import com.example.ui.model.PracticeMode
import com.example.ui.model.PracticeSessionState
import com.example.ui.model.QuizSourceFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PracticeQuizViewModel(private val repository: BsebRepository) : ViewModel() {

  private val _practiceState = MutableStateFlow(PracticeSessionState())
  val practiceState: StateFlow<PracticeSessionState> = _practiceState.asStateFlow()

  private val _quizState = MutableStateFlow(MockQuizSessionState())
  val quizState: StateFlow<MockQuizSessionState> = _quizState.asStateFlow()

  private var timerJob: Job? = null

  fun startChapterPractice(chapterId: String, titleEn: String, titleHi: String) {
    loadPractice(titleEn, titleHi, PracticeMode.CHAPTER) {
      repository.getQuestionsForChapter(chapterId)
    }
  }

  fun startImportant2027Practice(subjectId: String? = null) {
    loadPractice(
      titleEn = "Important 2027 Questions",
      titleHi = "महत्वपूर्ण 2027 प्रश्न",
      mode = PracticeMode.IMPORTANT_2027,
    ) {
      repository.getImportant2027Questions(subjectId)
    }
  }

  fun startDailyPractice() {
    loadPractice(
      titleEn = "Daily Practice (20 MCQs)",
      titleHi = "दैनिक अभ्यास (20 प्रश्न)",
      mode = PracticeMode.DAILY_PRACTICE,
    ) {
      repository.getDailyPracticeQuestions(20)
    }
  }

  fun startPyqPractice(subjectId: String?, year: Int) {
    val yrLabel = if (year > 0) " ($year)" else ""
    loadPractice(
      titleEn = "Verified PYQ Practice$yrLabel",
      titleHi = "सत्यापित पूर्व-वर्ष प्रश्न$yrLabel",
      mode = PracticeMode.PYQ,
    ) {
      repository.getVerifiedPyqs(subjectId, year)
    }
  }

  fun startBookmarksPractice() {
    loadPractice(
      titleEn = "Bookmarked Questions",
      titleHi = "बुकमार्क किए गए प्रश्न",
      mode = PracticeMode.BOOKMARKS,
    ) {
      repository.getBookmarkedQuestions()
    }
  }

  fun startOfflinePractice() {
    loadPractice(
      titleEn = "Offline Downloaded MCQs",
      titleHi = "ऑफलाइन डाउनलोड किए गए प्रश्न",
      mode = PracticeMode.OFFLINE_ONLY,
    ) {
      repository.getOfflineDownloadedQuestions()
    }
  }

  fun startSingleQuestionPractice(questionId: String) {
    loadPractice(
      titleEn = "Question Preview",
      titleHi = "प्रश्न अभ्यास",
      mode = PracticeMode.SINGLE_QUESTION,
    ) {
      listOfNotNull(repository.getQuestionById(questionId))
    }
  }

  private fun loadPractice(
    titleEn: String,
    titleHi: String,
    mode: PracticeMode,
    loader: suspend () -> List<QuestionEntity>,
  ) {
    viewModelScope.launch {
      _practiceState.value =
        PracticeSessionState(isLoading = true, titleEn = titleEn, titleHi = titleHi, mode = mode)
      repository.initialize()
      val items = loader()
      _practiceState.value =
        PracticeSessionState(
          isLoading = false,
          titleEn = titleEn,
          titleHi = titleHi,
          mode = mode,
          filter = PracticeFilter.ALL,
          allQuestions = items,
          visibleQuestions = items,
          currentIndex = 0,
          selectedAnswers = emptyMap(),
          errorMessage = if (items.isEmpty()) "No questions found for this selection." else null,
        )
    }
  }

  fun setPracticeFilter(filter: PracticeFilter) {
    _practiceState.update { state ->
      val filtered =
        when (filter) {
          PracticeFilter.ALL -> state.allQuestions
          PracticeFilter.UNPRACTICED -> state.allQuestions.filter { it.attemptedCount == 0 }
          PracticeFilter.PYQ_ONLY -> state.allQuestions.filter { it.isVerifiedPyq }
          PracticeFilter.IMPORTANT_2027 -> state.allQuestions.filter { it.isImportant2027 }
        }
      state.copy(
        filter = filter,
        visibleQuestions = filtered,
        currentIndex = 0,
      )
    }
  }

  fun selectPracticeOption(questionId: String, optionIndex: Int) {
    val current = _practiceState.value
    if (current.selectedAnswers.containsKey(questionId)) return
    val question = current.visibleQuestions.find { it.id == questionId } ?: return
    val isCorrect = question.correctIndex == optionIndex

    _practiceState.update { state ->
      val updatedMap = state.selectedAnswers + (questionId to optionIndex)
      val updateItem: (QuestionEntity) -> QuestionEntity = { q ->
        if (q.id == questionId) {
          q.copy(
            attemptedCount = q.attemptedCount + 1,
            correctCount = q.correctCount + if (isCorrect) 1 else 0,
            lastAnsweredCorrect = isCorrect,
          )
        } else q
      }
      state.copy(
        selectedAnswers = updatedMap,
        allQuestions = state.allQuestions.map(updateItem),
        visibleQuestions = state.visibleQuestions.map(updateItem),
      )
    }

    viewModelScope.launch {
      repository.recordQuestionAnswer(questionId, isCorrect)
      if (current.mode == PracticeMode.DAILY_PRACTICE) {
        repository.markDailyPracticeCompleted()
      }
    }
  }

  fun toggleBookmarkInPractice(questionId: String) {
    _practiceState.update { state ->
      val flip: (QuestionEntity) -> QuestionEntity = { q ->
        if (q.id == questionId) q.copy(isBookmarked = !q.isBookmarked) else q
      }
      state.copy(
        allQuestions = state.allQuestions.map(flip),
        visibleQuestions = state.visibleQuestions.map(flip),
      )
    }
    viewModelScope.launch { repository.toggleBookmark(questionId) }
  }

  fun goToPracticeIndex(index: Int) {
    _practiceState.update { state ->
      if (state.visibleQuestions.isEmpty()) state
      else state.copy(currentIndex = index.coerceIn(0, state.visibleQuestions.lastIndex))
    }
  }

  fun nextPracticeQuestion() = goToPracticeIndex(_practiceState.value.currentIndex + 1)
  fun previousPracticeQuestion() = goToPracticeIndex(_practiceState.value.currentIndex - 1)

  // --- Mock Quiz Engine ---

  fun startMockQuiz(config: MockQuizConfig) {
    timerJob?.cancel()
    viewModelScope.launch {
      _quizState.value = MockQuizSessionState(isLoading = true, config = config)
      repository.initialize()
      val questions =
        if (config.chapterId != null) {
          repository.buildChapterQuizQuestions(config.chapterId, config.questionCount)
        } else {
          val source =
            when (config.sourceFilter) {
              QuizSourceFilter.ALL -> "ALL"
              QuizSourceFilter.PYQ -> "PYQ"
              QuizSourceFilter.IMPORTANT_2027 -> "IMP2027"
              QuizSourceFilter.OFFLINE_ONLY -> "OFFLINE"
            }
          repository.buildMockQuizQuestions(
            count = config.questionCount,
            subjectId = config.subjectId,
            sourceFilter = source,
            offlineOnly = config.sourceFilter == QuizSourceFilter.OFFLINE_ONLY,
          )
        }

      if (questions.isEmpty()) {
        _quizState.value =
          MockQuizSessionState(
            isLoading = false,
            config = config,
            errorMessage = "No questions available for the selected filters.",
          )
        return@launch
      }

      _quizState.value =
        MockQuizSessionState(
          isLoading = false,
          isActive = true,
          config = config,
          questions = questions,
          currentIndex = 0,
          selectedAnswers = emptyMap(),
          markedForReview = emptySet(),
          remainingSeconds = config.durationSeconds,
          isFinished = false,
          result = null,
        )
      startCountdownTimer()
    }
  }

  fun retakeMockQuiz() {
    val config = _quizState.value.config ?: return
    startMockQuiz(config)
  }

  private fun startCountdownTimer() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val current = _quizState.value
          if (!current.isActive || current.isFinished) break
          val nextSec = current.remainingSeconds - 1
          if (nextSec <= 0) {
            _quizState.update { it.copy(remainingSeconds = 0) }
            submitMockQuiz()
            break
          } else {
            _quizState.update { it.copy(remainingSeconds = nextSec) }
          }
        }
      }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    _quizState.update { state ->
      if (state.isFinished) state
      else state.copy(selectedAnswers = state.selectedAnswers + (questionId to optionIndex))
    }
  }

  fun clearQuizOption(questionId: String) {
    _quizState.update { state ->
      if (state.isFinished) state
      else state.copy(selectedAnswers = state.selectedAnswers - questionId)
    }
  }

  fun toggleMarkForReview(questionId: String) {
    _quizState.update { state ->
      val next =
        if (state.markedForReview.contains(questionId)) state.markedForReview - questionId
        else state.markedForReview + questionId
      state.copy(markedForReview = next)
    }
  }

  fun goToQuizIndex(index: Int) {
    _quizState.update { state ->
      if (state.questions.isEmpty()) state
      else state.copy(currentIndex = index.coerceIn(0, state.questions.lastIndex))
    }
  }

  fun nextQuizQuestion() = goToQuizIndex(_quizState.value.currentIndex + 1)
  fun previousQuizQuestion() = goToQuizIndex(_quizState.value.currentIndex - 1)

  fun submitMockQuiz() {
    val state = _quizState.value
    if (state.isFinished || state.questions.isEmpty()) return
    timerJob?.cancel()

    val config = state.config ?: return
    var correct = 0
    var wrong = 0
    var skipped = 0

    state.questions.forEach { q ->
      val chosen = state.selectedAnswers[q.id]
      when {
        chosen == null -> skipped++
        chosen == q.correctIndex -> correct++
        else -> wrong++
      }
    }

    val total = state.questions.size
    val percent = if (total > 0) (correct * 100f) / total else 0f
    val timeTaken = (config.durationSeconds - state.remainingSeconds).coerceIn(0, config.durationSeconds)

    val result =
      MockQuizResult(
        titleEn = config.titleEn,
        titleHi = config.titleHi,
        totalQuestions = total,
        correctCount = correct,
        wrongCount = wrong,
        skippedCount = skipped,
        percentage = percent,
        timeTakenSeconds = timeTaken,
        durationSeconds = config.durationSeconds,
        questions = state.questions,
        selectedAnswers = state.selectedAnswers,
      )

    _quizState.update {
      it.copy(isActive = false, isFinished = true, result = result)
    }

    viewModelScope.launch {
      state.questions.forEach { q ->
        val chosen = state.selectedAnswers[q.id]
        if (chosen != null) {
          repository.recordQuestionAnswer(q.id, chosen == q.correctIndex)
        }
      }
      repository.saveQuizAttempt(
        QuizAttemptEntity(
          titleEn = config.titleEn,
          titleHi = config.titleHi,
          subjectId = config.subjectId,
          totalQuestions = total,
          correctCount = correct,
          wrongCount = wrong,
          skippedCount = skipped,
          scorePercent = percent,
          durationSeconds = config.durationSeconds,
          timeTakenSeconds = timeTaken,
          timestampMillis = System.currentTimeMillis(),
        )
      )
    }
  }

  fun stopQuizTimerOnExit() {
    timerJob?.cancel()
  }

  override fun onCleared() {
    super.onCleared()
    timerJob?.cancel()
  }

  companion object {
    fun factory(repository: BsebRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
          PracticeQuizViewModel(repository) as T
      }
  }
}
