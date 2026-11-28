package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.BsebTopBar
import com.example.ui.model.AppLanguage
import com.example.ui.model.MockQuizConfig
import com.example.ui.model.QuizSourceFilter
import com.example.ui.navigation.Routes
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MockQuizResultScreen
import com.example.ui.screens.MockQuizRunnerScreen
import com.example.ui.screens.MockQuizSetupScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.PyqScreen
import com.example.ui.screens.SearchAndBookmarksScreen
import com.example.ui.screens.SubjectChaptersScreen
import com.example.ui.theme.BsebMasterTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.PracticeQuizViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val repository = (application as BsebApplication).repository

    setContent {
      val appViewModel: AppViewModel = viewModel(factory = AppViewModel.factory(repository))
      val practiceQuizViewModel: PracticeQuizViewModel =
        viewModel(factory = PracticeQuizViewModel.factory(repository))
      val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModel.factory(repository))

      val preferences by appViewModel.preferences.collectAsStateWithLifecycle()

      BsebMasterTheme(darkTheme = preferences.isDarkMode) {
        BsebAppRoot(
          appViewModel = appViewModel,
          practiceQuizViewModel = practiceQuizViewModel,
          adminViewModel = adminViewModel,
        )
      }
    }
  }
}

private data class NavTabItem(
  val route: String,
  val tag: String,
  val labelEn: String,
  val labelHi: String,
  val icon: ImageVector,
)

@Composable
private fun BsebAppRoot(
  appViewModel: AppViewModel,
  practiceQuizViewModel: PracticeQuizViewModel,
  adminViewModel: AdminViewModel,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val isSeeded by appViewModel.isSeeded.collectAsStateWithLifecycle()
  val preferences by appViewModel.preferences.collectAsStateWithLifecycle()
  val subjects by appViewModel.subjects.collectAsStateWithLifecycle()
  val chapters by appViewModel.selectedSubjectChapters.collectAsStateWithLifecycle()
  val allChapters by appViewModel.allChapterSummaries.collectAsStateWithLifecycle()
  val overallStats by appViewModel.overallStats.collectAsStateWithLifecycle()
  val bookmarkedQuestions by appViewModel.bookmarkedQuestions.collectAsStateWithLifecycle()
  val quizAttempts by appViewModel.quizAttempts.collectAsStateWithLifecycle()
  val pyqYears by appViewModel.availablePyqYears.collectAsStateWithLifecycle()
  val filteredPyqs by appViewModel.filteredPyqs.collectAsStateWithLifecycle()
  val pyqSubjectFilter by appViewModel.pyqSubjectFilter.collectAsStateWithLifecycle()
  val pyqYearFilter by appViewModel.pyqYearFilter.collectAsStateWithLifecycle()
  val searchQuery by appViewModel.searchQuery.collectAsStateWithLifecycle()
  val searchSubjectFilter by appViewModel.searchSubjectFilter.collectAsStateWithLifecycle()
  val searchResults by appViewModel.searchResults.collectAsStateWithLifecycle()

  val practiceState by practiceQuizViewModel.practiceState.collectAsStateWithLifecycle()
  val quizState by practiceQuizViewModel.quizState.collectAsStateWithLifecycle()

  val adminSubjects by adminViewModel.subjects.collectAsStateWithLifecycle()
  val adminChapters by adminViewModel.chapters.collectAsStateWithLifecycle()
  val adminQuestions by adminViewModel.adminQuestions.collectAsStateWithLifecycle()
  val adminQuery by adminViewModel.adminQuery.collectAsStateWithLifecycle()
  val adminSubjectFilter by adminViewModel.adminSubjectFilter.collectAsStateWithLifecycle()
  val adminStatus by adminViewModel.statusMessage.collectAsStateWithLifecycle()
  val adminBulkResult by adminViewModel.bulkResult.collectAsStateWithLifecycle()

  var mockSetupInitialSubject by remember { mutableStateOf<String?>(null) }
  var searchBookmarksInitialTab by remember { mutableIntStateOf(0) }

  val lang = preferences.language

  LaunchedEffect(quizState.isFinished, currentRoute) {
    if (quizState.isFinished && currentRoute == Routes.MOCK_RUNNER) {
      navController.navigate(Routes.MOCK_RESULT) {
        popUpTo(Routes.MOCK_RUNNER) { inclusive = true }
      }
    }
  }

  val navTabs =
    listOf(
      NavTabItem(Routes.HOME, "nav_home", "Home", "होम", Icons.Default.Home),
      NavTabItem(Routes.MOCK_SETUP, "nav_mock", "Mock Test", "मॉक टेस्ट", Icons.Default.Timer),
      NavTabItem(Routes.PYQ_BANK, "nav_pyq", "PYQ Bank", "पूर्व-वर्ष", Icons.Default.HistoryEdu),
      NavTabItem(Routes.SEARCH_BOOKMARKS, "nav_search", "Search", "खोजें", Icons.Default.Search),
      NavTabItem(Routes.PROGRESS, "nav_progress", "Progress", "प्रगति", Icons.AutoMirrored.Filled.TrendingUp),
    )

  val showBottomNav = currentRoute in navTabs.map { it.route }

  val topBarTitle =
    when (currentRoute) {
      Routes.HOME -> lang.pick("BSEB Class 10 Master", "बिहार बोर्ड कक्षा 10 मास्टर")
      Routes.SUBJECT_CHAPTERS -> {
        val id = backStackEntry?.arguments?.getString("subjectId")
        subjects.find { it.id == id }?.let { lang.pick(it.nameEn, it.nameHi) }
          ?: lang.pick("Chapters", "अध्याय")
      }
      Routes.PRACTICE -> lang.pick(practiceState.titleEn, practiceState.titleHi).ifBlank {
        lang.pick("Practice Mode", "अभ्यास मोड")
      }
      Routes.MOCK_SETUP -> lang.pick("Mock Test Setup", "मॉक टेस्ट")
      Routes.MOCK_RUNNER -> lang.pick("Live Mock Test", "मॉक टेस्ट जारी")
      Routes.MOCK_RESULT -> lang.pick("Test Result", "परीक्षा परिणाम")
      Routes.PYQ_BANK -> lang.pick("Verified PYQs", "सत्यापित पूर्व-वर्ष प्रश्न")
      Routes.SEARCH_BOOKMARKS -> lang.pick("Search & Bookmarks", "खोज व बुकमार्क")
      Routes.OFFLINE_MANAGER -> lang.pick("Offline Downloads", "ऑफलाइन पैक")
      Routes.PROGRESS -> lang.pick("Student Progress", "छात्र प्रगति")
      Routes.ADMIN_PANEL -> lang.pick("Admin Dashboard", "एडमिन पैनल")
      else -> "BSEB 10 Objective Master"
    }

  val canNavigateBack = currentRoute != null && currentRoute != Routes.HOME

  fun navigateTopTab(route: String) {
    if (route == Routes.MOCK_SETUP) mockSetupInitialSubject = null
    if (route == Routes.SEARCH_BOOKMARKS) searchBookmarksInitialTab = 0
    navController.navigate(route) {
      popUpTo(Routes.HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 680.dp && showBottomNav

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        BsebTopBar(
          title = topBarTitle,
          language = lang,
          isDarkMode = preferences.isDarkMode,
          onToggleLanguage = { appViewModel.toggleLanguage() },
          onToggleDarkMode = { appViewModel.toggleDarkMode() },
          onNavigateBack =
            if (canNavigateBack) {
              {
                if (currentRoute == Routes.MOCK_RUNNER) {
                  practiceQuizViewModel.stopQuizTimerOnExit()
                }
                navController.popBackStack()
              }
            } else null,
        )
      },
      bottomBar = {
        if (showBottomNav && !useNavRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            navTabs.forEach { tab ->
              NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { navigateTopTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = lang.pick(tab.labelEn, tab.labelHi)) },
                label = { Text(lang.pick(tab.labelEn, tab.labelHi), maxLines = 1) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      if (!isSeeded && subjects.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
              text =
                if (lang == AppLanguage.HI) "बिहार बोर्ड प्रश्न बैंक लोड हो रहा है..."
                else "Preparing BSEB Class 10 Question Bank...",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
        return@Scaffold
      }

      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            navTabs.forEach { tab ->
              NavigationRailItem(
                selected = currentRoute == tab.route,
                onClick = { navigateTopTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = lang.pick(tab.labelEn, tab.labelHi)) },
                label = { Text(lang.pick(tab.labelEn, tab.labelHi), maxLines = 1) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = Routes.HOME,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
          composable(Routes.HOME) {
            HomeScreen(
              subjects = subjects,
              stats = overallStats,
              preferences = preferences,
              onOpenSubject = { subjectId ->
                appViewModel.selectSubject(subjectId)
                navController.navigate(Routes.subjectChapters(subjectId))
              },
              onOpenMockTest = {
                mockSetupInitialSubject = null
                navController.navigate(Routes.MOCK_SETUP)
              },
              onOpenPyqs = { navController.navigate(Routes.PYQ_BANK) },
              onOpenImportant2027 = {
                practiceQuizViewModel.startImportant2027Practice()
                navController.navigate(Routes.PRACTICE)
              },
              onOpenDailyQuiz = {
                practiceQuizViewModel.startDailyPractice()
                navController.navigate(Routes.PRACTICE)
              },
              onOpenProgress = { navController.navigate(Routes.PROGRESS) },
              onOpenSearch = {
                searchBookmarksInitialTab = 0
                navController.navigate(Routes.SEARCH_BOOKMARKS)
              },
              onOpenBookmarks = {
                searchBookmarksInitialTab = 1
                navController.navigate(Routes.SEARCH_BOOKMARKS)
              },
              onOpenOffline = { navController.navigate(Routes.OFFLINE_MANAGER) },
              onOpenAdmin = { navController.navigate(Routes.ADMIN_PANEL) },
            )
          }

          composable(
            route = Routes.SUBJECT_CHAPTERS,
            arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
          ) { entry ->
            val subjectId = entry.arguments?.getString("subjectId") ?: "math"
            LaunchedEffect(subjectId) { appViewModel.selectSubject(subjectId) }
            val subject = subjects.find { it.id == subjectId }
            SubjectChaptersScreen(
              subject = subject,
              chapters = chapters,
              language = lang,
              onPracticeChapter = { ch ->
                practiceQuizViewModel.startChapterPractice(ch.id, ch.titleEn, ch.titleHi)
                navController.navigate(Routes.PRACTICE)
              },
              onQuizChapter = { ch ->
                practiceQuizViewModel.startMockQuiz(
                  MockQuizConfig(
                    titleEn = "${ch.titleEn} Quiz",
                    titleHi = "${ch.titleHi} टेस्ट",
                    questionCount = 25,
                    subjectId = ch.subjectId,
                    chapterId = ch.id,
                    durationSeconds = 25 * 60,
                  )
                )
                navController.navigate(Routes.MOCK_RUNNER)
              },
              onSubjectMockTest = { id ->
                mockSetupInitialSubject = id
                navController.navigate(Routes.MOCK_SETUP)
              },
              onToggleSubjectOffline = { id, dl -> appViewModel.setSubjectOffline(id, dl) },
              onToggleChapterOffline = { id, dl -> appViewModel.setChapterOffline(id, dl) },
            )
          }

          composable(Routes.PRACTICE) {
            PracticeScreen(
              state = practiceState,
              language = lang,
              onSelectFilter = { practiceQuizViewModel.setPracticeFilter(it) },
              onSelectOption = { qId, idx -> practiceQuizViewModel.selectPracticeOption(qId, idx) },
              onToggleBookmark = { qId -> practiceQuizViewModel.toggleBookmarkInPractice(qId) },
              onJumpToIndex = { practiceQuizViewModel.goToPracticeIndex(it) },
              onNext = { practiceQuizViewModel.nextPracticeQuestion() },
              onPrevious = { practiceQuizViewModel.previousPracticeQuestion() },
            )
          }

          composable(Routes.MOCK_SETUP) {
            MockQuizSetupScreen(
              subjects = subjects,
              language = lang,
              initialSubjectId = mockSetupInitialSubject,
              onStartQuiz = { config ->
                practiceQuizViewModel.startMockQuiz(config)
                navController.navigate(Routes.MOCK_RUNNER)
              },
            )
          }

          composable(Routes.MOCK_RUNNER) {
            MockQuizRunnerScreen(
              state = quizState,
              language = lang,
              onSelectOption = { qId, idx -> practiceQuizViewModel.selectQuizOption(qId, idx) },
              onClearOption = { qId -> practiceQuizViewModel.clearQuizOption(qId) },
              onToggleMark = { qId -> practiceQuizViewModel.toggleMarkForReview(qId) },
              onJumpToIndex = { practiceQuizViewModel.goToQuizIndex(it) },
              onNext = { practiceQuizViewModel.nextQuizQuestion() },
              onPrevious = { practiceQuizViewModel.previousQuizQuestion() },
              onSubmit = { practiceQuizViewModel.submitMockQuiz() },
            )
          }

          composable(Routes.MOCK_RESULT) {
            MockQuizResultScreen(
              result = quizState.result,
              language = lang,
              onRetake = {
                practiceQuizViewModel.retakeMockQuiz()
                navController.navigate(Routes.MOCK_RUNNER) {
                  popUpTo(Routes.MOCK_RESULT) { inclusive = true }
                }
              },
              onBackHome = {
                navController.navigate(Routes.HOME) {
                  popUpTo(Routes.HOME) { inclusive = true }
                }
              },
            )
          }

          composable(Routes.PYQ_BANK) {
            PyqScreen(
              subjects = subjects,
              years = pyqYears,
              questions = filteredPyqs,
              selectedSubjectId = pyqSubjectFilter,
              selectedYear = pyqYearFilter,
              language = lang,
              onSelectSubject = { appViewModel.setPyqSubjectFilter(it) },
              onSelectYear = { appViewModel.setPyqYearFilter(it) },
              onToggleBookmark = { appViewModel.toggleBookmark(it) },
              onStartPyqPractice = {
                practiceQuizViewModel.startPyqPractice(pyqSubjectFilter, pyqYearFilter)
                navController.navigate(Routes.PRACTICE)
              },
              onStartPyqQuiz = {
                practiceQuizViewModel.startMockQuiz(
                  MockQuizConfig(
                    titleEn = "Verified PYQ Mock Test",
                    titleHi = "सत्यापित PYQ मॉक टेस्ट",
                    questionCount = 25,
                    subjectId = pyqSubjectFilter,
                    sourceFilter = QuizSourceFilter.PYQ,
                    durationSeconds = 25 * 60,
                  )
                )
                navController.navigate(Routes.MOCK_RUNNER)
              },
            )
          }

          composable(Routes.SEARCH_BOOKMARKS) {
            SearchAndBookmarksScreen(
              initialTab = searchBookmarksInitialTab,
              query = searchQuery,
              selectedSubjectId = searchSubjectFilter,
              subjects = subjects,
              searchResults = searchResults,
              bookmarkedQuestions = bookmarkedQuestions,
              language = lang,
              onQueryChange = { appViewModel.setSearchQuery(it) },
              onSelectSubjectFilter = { appViewModel.setSearchSubjectFilter(it) },
              onToggleBookmark = { appViewModel.toggleBookmark(it) },
              onOpenQuestionPractice = { qId ->
                practiceQuizViewModel.startSingleQuestionPractice(qId)
                navController.navigate(Routes.PRACTICE)
              },
              onPracticeAllBookmarks = {
                practiceQuizViewModel.startBookmarksPractice()
                navController.navigate(Routes.PRACTICE)
              },
            )
          }

          composable(Routes.OFFLINE_MANAGER) {
            OfflineDownloadsScreen(
              subjects = subjects,
              chapters = allChapters,
              offlineModeOnly = preferences.offlineModeOnly,
              offlineQuestionsCount = overallStats.offlineQuestionsCount,
              language = lang,
              onToggleOfflineModeOnly = { appViewModel.setOfflineModeOnly(it) },
              onToggleSubjectOffline = { id, dl -> appViewModel.setSubjectOffline(id, dl) },
              onToggleChapterOffline = { id, dl -> appViewModel.setChapterOffline(id, dl) },
              onPracticeOffline = {
                practiceQuizViewModel.startOfflinePractice()
                navController.navigate(Routes.PRACTICE)
              },
            )
          }

          composable(Routes.PROGRESS) {
            ProgressScreen(
              stats = overallStats,
              subjects = subjects,
              attempts = quizAttempts,
              dailyStreak = preferences.dailyStreak,
              language = lang,
            )
          }

          composable(Routes.ADMIN_PANEL) {
            AdminPanelScreen(
              subjects = adminSubjects,
              chapters = adminChapters,
              questions = adminQuestions,
              query = adminQuery,
              subjectFilter = adminSubjectFilter,
              statusMessage = adminStatus,
              bulkResult = adminBulkResult,
              language = lang,
              onQueryChange = { adminViewModel.setAdminQuery(it) },
              onSubjectFilterChange = { adminViewModel.setAdminSubjectFilter(it) },
              onSaveQuestion = { q, isNew -> adminViewModel.saveQuestion(q, isNew) },
              onDeleteQuestion = { adminViewModel.deleteQuestion(it) },
              onUpdateAnswerKey = { id, idx -> adminViewModel.updateAnswerKey(id, idx) },
              onTogglePyqVerification = { q, yr -> adminViewModel.togglePyqVerification(q, yr) },
              onAddSubject = { nEn, nHi, dEn, dHi, key, hex ->
                adminViewModel.addSubject(nEn, nHi, dEn, dHi, key, hex)
              },
              onAddChapter = { sId, num, tEn, tHi -> adminViewModel.addChapter(sId, num, tEn, tHi) },
              onBulkImport = { raw, sId, cId -> adminViewModel.importBulk(raw, sId, cId) },
              onDismissStatus = { adminViewModel.clearStatusMessage() },
            )
          }
        }
      }
    }
  }
}
