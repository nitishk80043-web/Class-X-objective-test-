package com.example.ui.navigation

object Routes {
  const val HOME = "home"
  const val SUBJECT_CHAPTERS = "subject_chapters/{subjectId}"
  const val PRACTICE = "practice"
  const val MOCK_SETUP = "mock_setup"
  const val MOCK_RUNNER = "mock_runner"
  const val MOCK_RESULT = "mock_result"
  const val PYQ_BANK = "pyq_bank"
  const val SEARCH_BOOKMARKS = "search_bookmarks"
  const val OFFLINE_MANAGER = "offline_manager"
  const val PROGRESS = "progress"
  const val ADMIN_PANEL = "admin_panel"

  fun subjectChapters(subjectId: String): String = "subject_chapters/$subjectId"
}
