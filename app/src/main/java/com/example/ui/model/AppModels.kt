package com.example.ui.model

import com.example.data.local.QuestionEntity

enum class AppLanguage {
  EN,
  HI;

  fun pick(en: String, hi: String): String = if (this == HI) hi.ifBlank { en } else en.ifBlank { hi }
}

enum class PracticeMode {
  CHAPTER,
  IMPORTANT_2027,
  DAILY_PRACTICE,
  PYQ,
  BOOKMARKS,
  OFFLINE_ONLY,
  SINGLE_QUESTION,
}

enum class PracticeFilter {
  ALL,
  UNPRACTICED,
  PYQ_ONLY,
  IMPORTANT_2027,
}

data class PracticeSessionState(
  val isLoading: Boolean = false,
  val titleEn: String = "",
  val titleHi: String = "",
  val mode: PracticeMode = PracticeMode.CHAPTER,
  val filter: PracticeFilter = PracticeFilter.ALL,
  val allQuestions: List<QuestionEntity> = emptyList(),
  val visibleQuestions: List<QuestionEntity> = emptyList(),
  val currentIndex: Int = 0,
  val selectedAnswers: Map<String, Int> = emptyMap(),
  val errorMessage: String? = null,
) {
  val currentQuestion: QuestionEntity?
    get() = visibleQuestions.getOrNull(currentIndex)
}

enum class QuizSourceFilter {
  ALL,
  PYQ,
  IMPORTANT_2027,
  OFFLINE_ONLY,
}

data class MockQuizConfig(
  val titleEn: String,
  val titleHi: String,
  val questionCount: Int,
  val subjectId: String?,
  val chapterId: String? = null,
  val sourceFilter: QuizSourceFilter = QuizSourceFilter.ALL,
  val durationSeconds: Int,
)

data class MockQuizSessionState(
  val isLoading: Boolean = false,
  val isActive: Boolean = false,
  val config: MockQuizConfig? = null,
  val questions: List<QuestionEntity> = emptyList(),
  val currentIndex: Int = 0,
  val selectedAnswers: Map<String, Int> = emptyMap(),
  val markedForReview: Set<String> = emptySet(),
  val remainingSeconds: Int = 0,
  val isFinished: Boolean = false,
  val result: MockQuizResult? = null,
  val errorMessage: String? = null,
) {
  val currentQuestion: QuestionEntity?
    get() = questions.getOrNull(currentIndex)
}

data class MockQuizResult(
  val titleEn: String,
  val titleHi: String,
  val totalQuestions: Int,
  val correctCount: Int,
  val wrongCount: Int,
  val skippedCount: Int,
  val percentage: Float,
  val timeTakenSeconds: Int,
  val durationSeconds: Int,
  val questions: List<QuestionEntity>,
  val selectedAnswers: Map<String, Int>,
)

enum class QuizReviewFilter {
  ALL,
  WRONG,
  CORRECT,
  SKIPPED,
}
