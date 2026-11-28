package com.example.data.local

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class DatabaseSeeder(
  private val context: Context,
  private val database: AppDatabase,
) {
  private val dao = database.bsebDao()
  private val _isSeeded = MutableStateFlow(false)
  val isSeeded: StateFlow<Boolean> = _isSeeded.asStateFlow()

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    if (_isSeeded.value) return@withContext
    if (dao.getSubjectsCount() > 0 && dao.getQuestionsCount() > 0) {
      _isSeeded.value = true
      return@withContext
    }

    val subjects = mutableListOf<SubjectEntity>()
    val chapters = mutableListOf<ChapterEntity>()
    val questions = mutableListOf<QuestionEntity>()

    context.assets.open("subjects_chapters.tsv").bufferedReader().useLines { lines ->
      lines.forEach { raw ->
        val line = raw.trim()
        if (line.isEmpty()) return@forEach
        val parts = line.split("|")
        when (parts.firstOrNull()) {
          "SUBJECT" -> if (parts.size >= 9) {
            subjects +=
              SubjectEntity(
                id = parts[1],
                nameEn = parts[2],
                nameHi = parts[3],
                descriptionEn = parts[4],
                descriptionHi = parts[5],
                iconKey = parts[6],
                colorHex = parts[7].removePrefix("0x").toLongOrNull(16) ?: 0xFF1565C0L,
                sortOrder = parts[8].toIntOrNull() ?: 99,
                isOfflineDownloaded = parts[1] == "math" || parts[1] == "science",
              )
          }
          "CHAPTER" -> if (parts.size >= 6) {
            val subjectId = parts[2]
            val num = parts[3].toIntOrNull() ?: 1
            chapters +=
              ChapterEntity(
                id = parts[1],
                subjectId = subjectId,
                chapterNumber = num,
                titleEn = parts[4],
                titleHi = parts[5],
                isOfflineDownloaded = (subjectId == "math" || subjectId == "science") && num <= 2,
              )
          }
        }
      }
    }

    val assetFiles =
      listOf(
        "questions_math.psv",
        "questions_science.psv",
        "questions_sst.psv",
        "questions_hindi.psv",
        "questions_english.psv",
        "questions_sanskrit.psv",
      )

    for (fileName in assetFiles) {
      context.assets.open(fileName).bufferedReader().useLines { lines ->
        lines.forEach { raw ->
          val line = raw.trimEnd('\r', '\n')
          if (line.isBlank()) return@forEach
          val p = line.split("|")
          if (p.size < 20) return@forEach
          val correctIdx = p[13].toIntOrNull()?.coerceIn(0, 3) ?: 0
          questions +=
            QuestionEntity(
              id = p[0],
              subjectId = p[1],
              chapterId = p[2],
              questionEn = p[3],
              questionHi = p[4],
              optionAEn = p[5],
              optionAHi = p[6],
              optionBEn = p[7],
              optionBHi = p[8],
              optionCEn = p[9],
              optionCHi = p[10],
              optionDEn = p[11],
              optionDHi = p[12],
              correctIndex = correctIdx,
              explanationHi = p[14],
              explanationEn = p[15],
              isImportant2027 = p[16] == "1",
              isVerifiedPyq = p[17] == "1",
              pyqYear = p[18].toIntOrNull() ?: 0,
              pyqShift = p[19],
            )
        }
      }
    }

    database.withTransaction {
      if (dao.getSubjectsCount() == 0) {
        dao.upsertSubjects(subjects)
        dao.upsertChapters(chapters)
        dao.upsertQuestions(questions)
      }
    }
    _isSeeded.value = true
  }
}
