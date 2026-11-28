package com.example

import com.example.data.local.QuestionEntity
import com.example.ui.components.formatTimerSeconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BsebLogicUnitTest {

  private fun assetsDir(): File {
    val direct = File("src/main/assets")
    return if (direct.exists()) direct else File("app/src/main/assets")
  }

  @Test
  fun `curriculum seed assets contain 6 subjects 30 chapters and 50 plus MCQs per chapter`() {
    val dir = assetsDir()
    val metaLines = File(dir, "subjects_chapters.tsv").readLines().filter { it.isNotBlank() }
    val subjects = metaLines.filter { it.startsWith("SUBJECT|") }.map { it.split("|")[1] }.toSet()
    val chapters = metaLines.filter { it.startsWith("CHAPTER|") }.map { it.split("|")[1] to it.split("|")[2] }.toMap()

    assertEquals(6, subjects.size)
    assertEquals(30, chapters.size)

    val counts = mutableMapOf<String, Int>()
    val ids = mutableSetOf<String>()
    var pyqCount = 0

    val files =
      listOf(
        "questions_math.psv",
        "questions_science.psv",
        "questions_sst.psv",
        "questions_hindi.psv",
        "questions_english.psv",
        "questions_sanskrit.psv",
      )

    for (name in files) {
      File(dir, name).readLines().filter { it.isNotBlank() }.forEach { line ->
        val p = line.split("|")
        assertEquals("Malformed line in $name: ${p.firstOrNull()}", 20, p.size)
        val qid = p[0]
        val sid = p[1]
        val cid = p[2]
        val cidx = p[13].toInt()
        assertTrue("Duplicate id $qid", ids.add(qid))
        assertTrue("Unknown subject $sid", sid in subjects)
        assertEquals("Chapter $cid mismatch for $sid", sid, chapters[cid])
        assertTrue("Invalid correctIdx $cidx for $qid", cidx in 0..3)
        counts[cid] = (counts[cid] ?: 0) + 1
        if (p[17] == "1") pyqCount++
      }
    }

    assertTrue("Expected >= 1500 total questions, got ${ids.size}", ids.size >= 1500)
    assertTrue("Expected verified PYQs > 0", pyqCount > 0)
    chapters.keys.forEach { cid ->
      val count = counts[cid] ?: 0
      assertTrue("Chapter $cid has only $count questions (< 50)", count >= 50)
    }
  }

  @Test
  fun `question entity helpers and timer formatting work properly`() {
    val q =
      QuestionEntity(
        id = "q1",
        subjectId = "math",
        chapterId = "math_1",
        questionEn = "HCF of 6 and 9?",
        questionHi = "6 और 9 का म.स.?",
        optionAEn = "1",
        optionAHi = "1",
        optionBEn = "3",
        optionBHi = "3",
        optionCEn = "6",
        optionCHi = "6",
        optionDEn = "9",
        optionDHi = "9",
        correctIndex = 1,
        explanationHi = "सही उत्तर 3 है।",
        explanationEn = "Correct answer is 3.",
      )
    assertEquals("HCF of 6 and 9?", q.questionText(isHindi = false))
    assertEquals("6 और 9 का म.स.?", q.questionText(isHindi = true))
    assertEquals(listOf("1", "3", "6", "9"), q.options(isHindi = true))
    assertEquals("25:00", formatTimerSeconds(25 * 60))
    assertEquals("01:05", formatTimerSeconds(65))
  }
}
