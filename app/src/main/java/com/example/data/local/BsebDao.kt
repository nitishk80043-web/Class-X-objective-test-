package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class SubjectSummary(
  val id: String,
  val nameEn: String,
  val nameHi: String,
  val descriptionEn: String,
  val descriptionHi: String,
  val iconKey: String,
  val colorHex: Long,
  val sortOrder: Int,
  val isOfflineDownloaded: Boolean,
  val chapterCount: Int,
  val totalQuestions: Int,
  val practicedQuestions: Int,
  val correctQuestions: Int,
)

data class ChapterSummary(
  val id: String,
  val subjectId: String,
  val chapterNumber: Int,
  val titleEn: String,
  val titleHi: String,
  val isOfflineDownloaded: Boolean,
  val totalQuestions: Int,
  val practicedQuestions: Int,
  val correctQuestions: Int,
  val pyqCount: Int,
  val importantCount: Int,
)

data class OverallProgressStats(
  val totalQuestions: Int,
  val practicedQuestions: Int,
  val correctQuestions: Int,
  val bookmarkedCount: Int,
  val offlineQuestionsCount: Int,
  val verifiedPyqCount: Int,
  val important2027Count: Int,
)

@Dao
interface BsebDao {

  @Query(
    """
    SELECT s.id, s.nameEn, s.nameHi, s.descriptionEn, s.descriptionHi,
           s.iconKey, s.colorHex, s.sortOrder, s.isOfflineDownloaded,
           (SELECT COUNT(*) FROM chapters c WHERE c.subjectId = s.id) AS chapterCount,
           COALESCE((SELECT COUNT(*) FROM questions q WHERE q.subjectId = s.id), 0) AS totalQuestions,
           COALESCE((SELECT SUM(CASE WHEN q.attemptedCount > 0 THEN 1 ELSE 0 END) FROM questions q WHERE q.subjectId = s.id), 0) AS practicedQuestions,
           COALESCE((SELECT SUM(CASE WHEN q.lastAnsweredCorrect = 1 THEN 1 ELSE 0 END) FROM questions q WHERE q.subjectId = s.id), 0) AS correctQuestions
    FROM subjects s
    ORDER BY s.sortOrder ASC, s.nameEn ASC
    """
  )
  fun observeSubjectSummaries(): Flow<List<SubjectSummary>>

  @Query("SELECT * FROM subjects ORDER BY sortOrder ASC, nameEn ASC")
  fun observeAllSubjects(): Flow<List<SubjectEntity>>

  @Query("SELECT * FROM chapters ORDER BY subjectId ASC, chapterNumber ASC")
  fun observeAllChapters(): Flow<List<ChapterEntity>>

  @Query(
    """
    SELECT c.id, c.subjectId, c.chapterNumber, c.titleEn, c.titleHi, c.isOfflineDownloaded,
           COALESCE(COUNT(q.id), 0) AS totalQuestions,
           COALESCE(SUM(CASE WHEN q.attemptedCount > 0 THEN 1 ELSE 0 END), 0) AS practicedQuestions,
           COALESCE(SUM(CASE WHEN q.lastAnsweredCorrect = 1 THEN 1 ELSE 0 END), 0) AS correctQuestions,
           COALESCE(SUM(CASE WHEN q.isVerifiedPyq = 1 THEN 1 ELSE 0 END), 0) AS pyqCount,
           COALESCE(SUM(CASE WHEN q.isImportant2027 = 1 THEN 1 ELSE 0 END), 0) AS importantCount
    FROM chapters c
    LEFT JOIN questions q ON q.chapterId = c.id
    WHERE c.subjectId = :subjectId
    GROUP BY c.id
    ORDER BY c.chapterNumber ASC
    """
  )
  fun observeChapterSummaries(subjectId: String): Flow<List<ChapterSummary>>

  @Query(
    """
    SELECT c.id, c.subjectId, c.chapterNumber, c.titleEn, c.titleHi, c.isOfflineDownloaded,
           COALESCE(COUNT(q.id), 0) AS totalQuestions,
           COALESCE(SUM(CASE WHEN q.attemptedCount > 0 THEN 1 ELSE 0 END), 0) AS practicedQuestions,
           COALESCE(SUM(CASE WHEN q.lastAnsweredCorrect = 1 THEN 1 ELSE 0 END), 0) AS correctQuestions,
           COALESCE(SUM(CASE WHEN q.isVerifiedPyq = 1 THEN 1 ELSE 0 END), 0) AS pyqCount,
           COALESCE(SUM(CASE WHEN q.isImportant2027 = 1 THEN 1 ELSE 0 END), 0) AS importantCount
    FROM chapters c
    LEFT JOIN questions q ON q.chapterId = c.id
    GROUP BY c.id
    ORDER BY c.subjectId ASC, c.chapterNumber ASC
    """
  )
  fun observeAllChapterSummaries(): Flow<List<ChapterSummary>>

  @Query(
    """
    SELECT COUNT(*) AS totalQuestions,
           COALESCE(SUM(CASE WHEN attemptedCount > 0 THEN 1 ELSE 0 END), 0) AS practicedQuestions,
           COALESCE(SUM(CASE WHEN lastAnsweredCorrect = 1 THEN 1 ELSE 0 END), 0) AS correctQuestions,
           COALESCE(SUM(CASE WHEN isBookmarked = 1 THEN 1 ELSE 0 END), 0) AS bookmarkedCount,
           COALESCE((SELECT COUNT(*) FROM questions q INNER JOIN chapters c ON q.chapterId = c.id WHERE c.isOfflineDownloaded = 1), 0) AS offlineQuestionsCount,
           COALESCE(SUM(CASE WHEN isVerifiedPyq = 1 THEN 1 ELSE 0 END), 0) AS verifiedPyqCount,
           COALESCE(SUM(CASE WHEN isImportant2027 = 1 THEN 1 ELSE 0 END), 0) AS important2027Count
    FROM questions
    """
  )
  fun observeOverallStats(): Flow<OverallProgressStats>

  @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY id ASC")
  fun observeQuestionsByChapter(chapterId: String): Flow<List<QuestionEntity>>

  @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY id ASC")
  suspend fun getQuestionsByChapter(chapterId: String): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY subjectId ASC, id ASC")
  fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>>

  @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY subjectId ASC, id ASC")
  suspend fun getBookmarkedQuestions(): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE isImportant2027 = 1 ORDER BY subjectId ASC, id ASC")
  suspend fun getImportant2027Questions(): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE isImportant2027 = 1 AND subjectId = :subjectId ORDER BY id ASC")
  suspend fun getImportant2027QuestionsBySubject(subjectId: String): List<QuestionEntity>

  @Query(
    """
    SELECT q.* FROM questions q
    INNER JOIN chapters c ON q.chapterId = c.id
    WHERE c.isOfflineDownloaded = 1
    ORDER BY q.subjectId ASC, q.id ASC
    """
  )
  suspend fun getOfflineDownloadedQuestions(): List<QuestionEntity>

  @Query(
    """
    SELECT * FROM questions
    WHERE isVerifiedPyq = 1
      AND (:subjectId IS NULL OR subjectId = :subjectId)
      AND (:year = 0 OR pyqYear = :year)
    ORDER BY pyqYear DESC, subjectId ASC, id ASC
    """
  )
  fun observeVerifiedPyqs(subjectId: String?, year: Int): Flow<List<QuestionEntity>>

  @Query(
    """
    SELECT * FROM questions
    WHERE isVerifiedPyq = 1
      AND (:subjectId IS NULL OR subjectId = :subjectId)
      AND (:year = 0 OR pyqYear = :year)
    ORDER BY pyqYear DESC, subjectId ASC, id ASC
    """
  )
  suspend fun getVerifiedPyqs(subjectId: String?, year: Int): List<QuestionEntity>

  @Query("SELECT DISTINCT pyqYear FROM questions WHERE isVerifiedPyq = 1 AND pyqYear > 0 ORDER BY pyqYear DESC")
  fun observeAvailablePyqYears(): Flow<List<Int>>

  @Query(
    """
    SELECT * FROM questions
    WHERE (:query = '' OR questionEn LIKE '%' || :query || '%'
           OR questionHi LIKE '%' || :query || '%'
           OR explanationHi LIKE '%' || :query || '%'
           OR explanationEn LIKE '%' || :query || '%'
           OR optionAEn LIKE '%' || :query || '%'
           OR optionAHi LIKE '%' || :query || '%'
           OR optionBEn LIKE '%' || :query || '%'
           OR optionBHi LIKE '%' || :query || '%'
           OR optionCEn LIKE '%' || :query || '%'
           OR optionCHi LIKE '%' || :query || '%'
           OR optionDEn LIKE '%' || :query || '%'
           OR optionDHi LIKE '%' || :query || '%')
      AND (:subjectId IS NULL OR subjectId = :subjectId)
    ORDER BY subjectId ASC, id ASC
    LIMIT :limit
    """
  )
  fun searchQuestions(query: String, subjectId: String?, limit: Int = 120): Flow<List<QuestionEntity>>

  @Query("SELECT * FROM questions WHERE id = :questionId LIMIT 1")
  suspend fun getQuestionById(questionId: String): QuestionEntity?

  @Query("SELECT * FROM questions ORDER BY RANDOM() LIMIT :limit")
  suspend fun getRandomQuestions(limit: Int): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY RANDOM() LIMIT :limit")
  suspend fun getRandomQuestionsBySubject(subjectId: String, limit: Int): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY RANDOM() LIMIT :limit")
  suspend fun getRandomQuestionsByChapter(chapterId: String, limit: Int): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE isImportant2027 = 1 ORDER BY RANDOM() LIMIT :limit")
  suspend fun getRandomImportantQuestions(limit: Int): List<QuestionEntity>

  @Query("SELECT * FROM questions WHERE isVerifiedPyq = 1 ORDER BY RANDOM() LIMIT :limit")
  suspend fun getRandomPyqQuestions(limit: Int): List<QuestionEntity>

  @Query(
    """
    SELECT q.* FROM questions q
    INNER JOIN chapters c ON q.chapterId = c.id
    WHERE c.isOfflineDownloaded = 1
    ORDER BY RANDOM() LIMIT :limit
    """
  )
  suspend fun getRandomOfflineQuestions(limit: Int): List<QuestionEntity>

  @Query("SELECT * FROM quiz_attempts ORDER BY timestampMillis DESC")
  fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuizAttempt(attempt: QuizAttemptEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSubject(subject: SubjectEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSubjects(subjects: List<SubjectEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertChapter(chapter: ChapterEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertChapters(chapters: List<ChapterEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuestion(question: QuestionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuestions(questions: List<QuestionEntity>)

  @Query("DELETE FROM questions WHERE id = :questionId")
  suspend fun deleteQuestion(questionId: String)

  @Query("UPDATE questions SET correctIndex = :correctIndex WHERE id = :questionId")
  suspend fun updateAnswerKey(questionId: String, correctIndex: Int)

  @Query("UPDATE questions SET isBookmarked = NOT isBookmarked WHERE id = :questionId")
  suspend fun toggleBookmark(questionId: String)

  @Query(
    """
    UPDATE questions
    SET attemptedCount = attemptedCount + 1,
        correctCount = correctCount + CASE WHEN :isCorrect THEN 1 ELSE 0 END,
        lastAnsweredCorrect = :isCorrect
    WHERE id = :questionId
    """
  )
  suspend fun recordQuestionAnswer(questionId: String, isCorrect: Boolean)

  @Query("UPDATE chapters SET isOfflineDownloaded = :downloaded WHERE id = :chapterId")
  suspend fun setChapterOffline(chapterId: String, downloaded: Boolean)

  @Query("UPDATE chapters SET isOfflineDownloaded = :downloaded WHERE subjectId = :subjectId")
  suspend fun setAllChaptersOfflineForSubject(subjectId: String, downloaded: Boolean)

  @Query("UPDATE subjects SET isOfflineDownloaded = :downloaded WHERE id = :subjectId")
  suspend fun setSubjectOffline(subjectId: String, downloaded: Boolean)

  @Query("SELECT COUNT(*) FROM subjects")
  suspend fun getSubjectsCount(): Int

  @Query("SELECT COUNT(*) FROM chapters")
  suspend fun getChaptersCount(): Int

  @Query("SELECT COUNT(*) FROM questions")
  suspend fun getQuestionsCount(): Int
}
