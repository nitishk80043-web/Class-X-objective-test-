package com.example.data.repository

import com.example.data.local.BsebDao
import com.example.data.local.ChapterEntity
import com.example.data.local.ChapterSummary
import com.example.data.local.DatabaseSeeder
import com.example.data.local.OverallProgressStats
import com.example.data.local.PreferencesManager
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.SubjectSummary
import com.example.data.local.UserPreferences
import com.example.ui.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

data class BulkImportResult(
  val importedCount: Int,
  val skippedLines: List<String>,
)

class BsebRepository(
  private val dao: BsebDao,
  private val seeder: DatabaseSeeder,
  private val preferencesManager: PreferencesManager,
) {
  val isSeeded: StateFlow<Boolean> = seeder.isSeeded
  val userPreferences: Flow<UserPreferences> = preferencesManager.preferencesFlow

  suspend fun initialize() = seeder.ensureSeeded()

  fun observeSubjects(): Flow<List<SubjectSummary>> = dao.observeSubjectSummaries()

  fun observeAllSubjectsRaw(): Flow<List<SubjectEntity>> = dao.observeAllSubjects()

  fun observeAllChaptersRaw(): Flow<List<ChapterEntity>> = dao.observeAllChapters()

  fun observeChapters(subjectId: String): Flow<List<ChapterSummary>> =
    dao.observeChapterSummaries(subjectId)

  fun observeAllChapterSummaries(): Flow<List<ChapterSummary>> = dao.observeAllChapterSummaries()

  fun observeOverallStats(): Flow<OverallProgressStats> = dao.observeOverallStats()

  fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>> = dao.observeBookmarkedQuestions()

  fun observeVerifiedPyqs(subjectId: String?, year: Int): Flow<List<QuestionEntity>> =
    dao.observeVerifiedPyqs(subjectId, year)

  fun observeAvailablePyqYears(): Flow<List<Int>> = dao.observeAvailablePyqYears()

  fun searchQuestions(
    query: String,
    subjectId: String?,
    limit: Int = 120,
  ): Flow<List<QuestionEntity>> = dao.searchQuestions(query.trim(), subjectId, limit)

  fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()

  suspend fun getQuestionsForChapter(chapterId: String): List<QuestionEntity> =
    dao.getQuestionsByChapter(chapterId)

  suspend fun getImportant2027Questions(subjectId: String? = null): List<QuestionEntity> =
    if (subjectId == null) dao.getImportant2027Questions()
    else dao.getImportant2027QuestionsBySubject(subjectId)

  suspend fun getVerifiedPyqs(subjectId: String?, year: Int): List<QuestionEntity> =
    dao.getVerifiedPyqs(subjectId, year)

  suspend fun getBookmarkedQuestions(): List<QuestionEntity> = dao.getBookmarkedQuestions()

  suspend fun getOfflineDownloadedQuestions(): List<QuestionEntity> =
    dao.getOfflineDownloadedQuestions()

  suspend fun getDailyPracticeQuestions(limit: Int = 20): List<QuestionEntity> =
    dao.getRandomQuestions(limit)

  suspend fun getQuestionById(id: String): QuestionEntity? = dao.getQuestionById(id)

  suspend fun buildMockQuizQuestions(
    count: Int,
    subjectId: String?,
    sourceFilter: String,
    offlineOnly: Boolean,
  ): List<QuestionEntity> {
    val pool =
      when {
        offlineOnly -> dao.getOfflineDownloadedQuestions().let { list ->
          if (subjectId != null) list.filter { it.subjectId == subjectId } else list
        }
        sourceFilter == "PYQ" -> dao.getVerifiedPyqs(subjectId, 0)
        sourceFilter == "IMP2027" -> getImportant2027Questions(subjectId)
        subjectId != null -> dao.getRandomQuestionsBySubject(subjectId, count)
        else -> dao.getRandomQuestions(count)
      }
    return pool.shuffled().take(count)
  }

  suspend fun buildChapterQuizQuestions(chapterId: String, limit: Int): List<QuestionEntity> =
    dao.getRandomQuestionsByChapter(chapterId, limit)

  suspend fun toggleBookmark(questionId: String) = dao.toggleBookmark(questionId)

  suspend fun recordQuestionAnswer(questionId: String, isCorrect: Boolean) =
    dao.recordQuestionAnswer(questionId, isCorrect)

  suspend fun saveQuizAttempt(attempt: QuizAttemptEntity): Long = dao.insertQuizAttempt(attempt)

  suspend fun setChapterOffline(chapterId: String, downloaded: Boolean) =
    dao.setChapterOffline(chapterId, downloaded)

  suspend fun setSubjectOffline(subjectId: String, downloaded: Boolean) {
    dao.setSubjectOffline(subjectId, downloaded)
    dao.setAllChaptersOfflineForSubject(subjectId, downloaded)
  }

  suspend fun setDarkMode(enabled: Boolean) = preferencesManager.setDarkMode(enabled)
  suspend fun toggleDarkMode() = preferencesManager.toggleDarkMode()
  suspend fun setLanguage(language: AppLanguage) = preferencesManager.setLanguage(language)
  suspend fun toggleLanguage() = preferencesManager.toggleLanguage()
  suspend fun setOfflineModeOnly(enabled: Boolean) = preferencesManager.setOfflineModeOnly(enabled)
  suspend fun markDailyPracticeCompleted() = preferencesManager.markDailyPracticeCompleted()

  // Admin Operations
  suspend fun upsertSubject(subject: SubjectEntity) = dao.upsertSubject(subject)

  suspend fun upsertChapter(chapter: ChapterEntity) = dao.upsertChapter(chapter)

  suspend fun upsertQuestion(question: QuestionEntity) = dao.upsertQuestion(question)

  suspend fun deleteQuestion(questionId: String) = dao.deleteQuestion(questionId)

  suspend fun updateAnswerKey(questionId: String, correctIndex: Int) =
    dao.updateAnswerKey(questionId, correctIndex.coerceIn(0, 3))

  /**
   * Parses bulk uploaded lines in either:
   * - Full 20-column pipe format (`id|subjectId|chapterId|qEn|qHi|aEn|aHi|bEn|bHi|cEn|cHi|dEn|dHi|correctIdx|expHi|expEn|imp2027|isPyq|pyqYear|pyqShift`)
   * - Simplified 10-column pipe/CSV format (`questionEn|questionHi|optA|optB|optC|optD|correct(A-D or 0-3)|explanationHi|imp2027(0/1)|pyqYear(0 or YYYY)`)
   *   assigned to [defaultSubjectId] and [defaultChapterId].
   */
  suspend fun importQuestionsBulk(
    rawText: String,
    defaultSubjectId: String,
    defaultChapterId: String,
  ): BulkImportResult {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
    val validQuestions = mutableListOf<QuestionEntity>()
    val errors = mutableListOf<String>()

    lines.forEachIndexed { index, line ->
      val delimiter = if (line.contains("|")) "|" else ","
      val cols =
        if (delimiter == "|") line.split("|").map { it.trim() }
        else parseCsvLine(line).map { it.trim() }

      when {
        cols.size >= 18 -> {
          val correctIdx = parseAnswerIndex(cols[13])
          if (correctIdx == null || cols[3].isBlank()) {
            errors += "Line ${index + 1}: Invalid answer key or blank question."
          } else {
            validQuestions +=
              QuestionEntity(
                id = cols[0].ifBlank { "adm_${UUID.randomUUID().toString().take(8)}" },
                subjectId = cols[1].ifBlank { defaultSubjectId },
                chapterId = cols[2].ifBlank { defaultChapterId },
                questionEn = cols[3],
                questionHi = cols[4].ifBlank { cols[3] },
                optionAEn = cols[5],
                optionAHi = cols[6].ifBlank { cols[5] },
                optionBEn = cols[7],
                optionBHi = cols[8].ifBlank { cols[7] },
                optionCEn = cols[9],
                optionCHi = cols[10].ifBlank { cols[9] },
                optionDEn = cols[11],
                optionDHi = cols[12].ifBlank { cols[11] },
                correctIndex = correctIdx,
                explanationHi = cols[14],
                explanationEn = cols[15].ifBlank { cols[14] },
                isImportant2027 = cols[16] == "1" || cols[16].equals("true", true),
                isVerifiedPyq = cols[17] == "1" || cols[17].equals("true", true),
                pyqYear = cols.getOrNull(18)?.toIntOrNull() ?: 0,
                pyqShift = cols.getOrNull(19) ?: "",
              )
          }
        }
        cols.size >= 7 -> {
          val qEn = cols[0]
          val qHi = cols[1].ifBlank { qEn }
          val a = cols[2]
          val b = cols[3]
          val c = cols[4]
          val d = cols[5]
          val correctIdx = parseAnswerIndex(cols[6])
          val expHi = cols.getOrNull(7).orEmpty()
          val imp = cols.getOrNull(8)?.let { it == "1" || it.equals("true", true) } ?: true
          val pyqYear = cols.getOrNull(9)?.toIntOrNull() ?: 0
          if (qEn.isBlank() || a.isBlank() || b.isBlank() || c.isBlank() || d.isBlank() || correctIdx == null) {
            errors += "Line ${index + 1}: Missing options or invalid answer key (use A/B/C/D or 0-3)."
          } else {
            validQuestions +=
              QuestionEntity(
                id = "adm_${UUID.randomUUID().toString().take(8)}",
                subjectId = defaultSubjectId,
                chapterId = defaultChapterId,
                questionEn = qEn,
                questionHi = qHi,
                optionAEn = a,
                optionAHi = a,
                optionBEn = b,
                optionBHi = b,
                optionCEn = c,
                optionCHi = c,
                optionDEn = d,
                optionDHi = d,
                correctIndex = correctIdx,
                explanationHi = expHi.ifBlank { "सही उत्तर विकल्प ${'A' + correctIdx} है।" },
                explanationEn = expHi.ifBlank { "Correct answer is Option ${'A' + correctIdx}." },
                isImportant2027 = imp,
                isVerifiedPyq = pyqYear > 0,
                pyqYear = pyqYear,
                pyqShift = if (pyqYear > 0) "Verified" else "",
              )
          }
        }
        else -> {
          errors += "Line ${index + 1}: Expected at least 7 columns separated by '|' or ','."
        }
      }
    }

    if (validQuestions.isNotEmpty()) {
      dao.upsertQuestions(validQuestions)
    }
    return BulkImportResult(importedCount = validQuestions.size, skippedLines = errors)
  }

  private fun parseAnswerIndex(raw: String): Int? =
    when (raw.trim().uppercase()) {
      "0", "A" -> 0
      "1", "B" -> 1
      "2", "C" -> 2
      "3", "D" -> 3
      else -> null
    }

  private fun parseCsvLine(line: String): List<String> {
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    for (ch in line) {
      when {
        ch == '"' -> inQuotes = !inQuotes
        ch == ',' && !inQuotes -> {
          result += current.toString()
          current.clear()
        }
        else -> current.append(ch)
      }
    }
    result += current.toString()
    return result
  }
}
