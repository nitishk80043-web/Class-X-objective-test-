package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
  @PrimaryKey val id: String,
  val nameEn: String,
  val nameHi: String,
  val descriptionEn: String,
  val descriptionHi: String,
  val iconKey: String,
  val colorHex: Long,
  val sortOrder: Int,
  val isOfflineDownloaded: Boolean = false,
)

@Entity(
  tableName = "chapters",
  indices = [Index("subjectId")],
)
data class ChapterEntity(
  @PrimaryKey val id: String,
  val subjectId: String,
  val chapterNumber: Int,
  val titleEn: String,
  val titleHi: String,
  val isOfflineDownloaded: Boolean = false,
)

@Entity(
  tableName = "questions",
  indices = [Index("subjectId"), Index("chapterId"), Index("isVerifiedPyq"), Index("pyqYear")],
)
data class QuestionEntity(
  @PrimaryKey val id: String,
  val subjectId: String,
  val chapterId: String,
  val questionEn: String,
  val questionHi: String,
  val optionAEn: String,
  val optionAHi: String,
  val optionBEn: String,
  val optionBHi: String,
  val optionCEn: String,
  val optionCHi: String,
  val optionDEn: String,
  val optionDHi: String,
  val correctIndex: Int, // 0 = A, 1 = B, 2 = C, 3 = D
  val explanationHi: String,
  val explanationEn: String,
  val isImportant2027: Boolean = false,
  val isVerifiedPyq: Boolean = false,
  val pyqYear: Int = 0,
  val pyqShift: String = "",
  val isBookmarked: Boolean = false,
  val attemptedCount: Int = 0,
  val correctCount: Int = 0,
  val lastAnsweredCorrect: Boolean? = null,
) {
  fun options(isHindi: Boolean): List<String> =
    if (isHindi) listOf(optionAHi, optionBHi, optionCHi, optionDHi)
    else listOf(optionAEn, optionBEn, optionCEn, optionDEn)

  fun questionText(isHindi: Boolean): String =
    if (isHindi) questionHi.ifBlank { questionEn } else questionEn.ifBlank { questionHi }

  fun primaryExplanation(isHindi: Boolean): String =
    if (isHindi) explanationHi.ifBlank { explanationEn } else explanationEn.ifBlank { explanationHi }
}

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val titleEn: String,
  val titleHi: String,
  val subjectId: String? = null,
  val totalQuestions: Int,
  val correctCount: Int,
  val wrongCount: Int,
  val skippedCount: Int,
  val scorePercent: Float,
  val durationSeconds: Int,
  val timeTakenSeconds: Int,
  val timestampMillis: Long,
)
