package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OverallProgressStats
import com.example.data.local.SubjectSummary
import com.example.data.local.UserPreferences
import com.example.ui.components.OfflineBadge
import com.example.ui.components.subjectIconForKey
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily

@Composable
fun HomeScreen(
  subjects: List<SubjectSummary>,
  stats: OverallProgressStats,
  preferences: UserPreferences,
  onOpenSubject: (String) -> Unit,
  onOpenMockTest: () -> Unit,
  onOpenPyqs: () -> Unit,
  onOpenImportant2027: () -> Unit,
  onOpenDailyQuiz: () -> Unit,
  onOpenProgress: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenBookmarks: () -> Unit,
  onOpenOffline: () -> Unit,
  onOpenAdmin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val lang = preferences.language
  val accuracy =
    if (stats.practicedQuestions > 0) (stats.correctQuestions * 100) / stats.practicedQuestions
    else 0

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("home_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Hero App Branding Banner
    item {
      HeroBannerCard(
        language = lang,
        totalQuestions = stats.totalQuestions,
        verifiedPyqs = stats.verifiedPyqCount,
        onOpenDailyQuiz = onOpenDailyQuiz,
      )
    }

    // 2. Search Bar Entry
    item {
      Surface(
        onClick = onOpenSearch,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("home_search_bar"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 16.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = lang.pick("Search questions", "प्रश्न खोजें"),
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.width(12.dp))
          Text(
            text =
              lang.pick(
                "Search ${stats.totalQuestions}+ MCQs by keyword...",
                "${stats.totalQuestions}+ प्रश्न कीवर्ड से खोजें...",
              ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    // 3. Daily Quiz & Student Progress Snapshot
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HighlightStatCard(
          title = lang.pick("Daily Quiz", "दैनिक क्विज़"),
          subtitle =
            lang.pick(
              "20 Fresh MCQs • Streak ${preferences.dailyStreak}d",
              "20 ताज़ा प्रश्न • स्ट्रीक ${preferences.dailyStreak} दिन",
            ),
          icon = Icons.Default.Bolt,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          onClick = onOpenDailyQuiz,
          modifier = Modifier.weight(1f).testTag("home_daily_quiz_card"),
        )
        HighlightStatCard(
          title = lang.pick("Student Progress", "आपकी प्रगति"),
          subtitle =
            lang.pick(
              "${stats.practicedQuestions}/${stats.totalQuestions} • $accuracy% Acc",
              "${stats.practicedQuestions}/${stats.totalQuestions} • $accuracy% सही",
            ),
          icon = Icons.AutoMirrored.Filled.TrendingUp,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          onClick = onOpenProgress,
          modifier = Modifier.weight(1f).testTag("home_progress_card"),
        )
      }
    }

    // 4. Quick Preparation Tools Grid
    item {
      Text(
        text = lang.pick("Exam Preparation Tools", "परीक्षा तैयारी टूल्स"),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(Modifier.height(10.dp))
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth > 540.dp) 3 else 2
        val actions =
          listOf(
            QuickActionItem(
              tag = "quick_mock_test",
              title = lang.pick("Mock Test", "मॉक टेस्ट"),
              subtitle = lang.pick("25 / 50 / 100 Qs", "25 / 50 / 100 प्रश्न"),
              icon = Icons.Default.Timer,
              accent = Color(0xFF1565C0),
              onClick = onOpenMockTest,
            ),
            QuickActionItem(
              tag = "quick_pyq",
              title = lang.pick("Previous Year", "पूर्व वर्ष प्रश्न"),
              subtitle = lang.pick("${stats.verifiedPyqCount} Verified PYQs", "${stats.verifiedPyqCount} सत्यापित PYQ"),
              icon = Icons.Default.HistoryEdu,
              accent = Color(0xFFD97706),
              onClick = onOpenPyqs,
            ),
            QuickActionItem(
              tag = "quick_imp_2027",
              title = lang.pick("2027 Important", "2027 महत्वपूर्ण"),
              subtitle = lang.pick("${stats.important2027Count} Must-Do MCQs", "${stats.important2027Count} खास प्रश्न"),
              icon = Icons.Default.Star,
              accent = Color(0xFF0284C7),
              onClick = onOpenImportant2027,
            ),
            QuickActionItem(
              tag = "quick_bookmarks",
              title = lang.pick("Bookmarks", "बुकमार्क"),
              subtitle = lang.pick("${stats.bookmarkedCount} Saved", "${stats.bookmarkedCount} सहेजे गए"),
              icon = Icons.Default.Bookmark,
              accent = Color(0xFF7C3AED),
              onClick = onOpenBookmarks,
            ),
            QuickActionItem(
              tag = "quick_offline",
              title = lang.pick("Offline Access", "ऑफलाइन पैक"),
              subtitle = lang.pick("${stats.offlineQuestionsCount} Offline Qs", "${stats.offlineQuestionsCount} ऑफलाइन"),
              icon = Icons.Default.CloudDone,
              accent = Color(0xFF059669),
              onClick = onOpenOffline,
            ),
            QuickActionItem(
              tag = "quick_admin",
              title = lang.pick("Admin Panel", "एडमिन पैनल"),
              subtitle = lang.pick("Manage Qs & Keys", "प्रश्न व उत्तर कुंजी"),
              icon = Icons.Default.AdminPanelSettings,
              accent = Color(0xFF334155),
              onClick = onOpenAdmin,
            ),
          )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          actions.chunked(columns).forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              rowItems.forEach { item ->
                QuickActionCard(item = item, modifier = Modifier.weight(1f))
              }
              repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
          }
        }
      }
    }

    // 5. All Six Subjects (Chapter-wise Practice)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = lang.pick("All 6 Subjects (Chapter-wise)", "सभी 6 विषय (अध्यायवार अभ्यास)"),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text =
              lang.pick(
                "Tap any subject for chapters & 50+ MCQs each",
                "अध्याय और 50+ वस्तुनिष्ठ प्रश्नों के लिए विषय चुनें",
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(Modifier.height(10.dp))

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth > 540.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          subjects.chunked(columns).forEach { rowSubjects ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              rowSubjects.forEach { subject ->
                SubjectCard(
                  subject = subject,
                  language = lang,
                  onClick = { onOpenSubject(subject.id) },
                  modifier = Modifier.weight(1f),
                )
              }
              repeat(columns - rowSubjects.size) { Spacer(Modifier.weight(1f)) }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun HeroBannerCard(
  language: AppLanguage,
  totalQuestions: Int,
  verifiedPyqs: Int,
  onOpenDailyQuiz: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_home_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = 0.25f,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier
            .matchParentSize()
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color(0xFF0D47A1).copy(alpha = 0.92f),
                  Color(0xFF1565C0).copy(alpha = 0.80f),
                )
              )
            )
      )
      Column(modifier = Modifier.padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Image(
            painter = painterResource(id = R.drawable.img_app_icon_fg),
            contentDescription = "Bihar Board Class 10 Objective Master Logo",
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White),
          )
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.18f),
            ) {
              Text(
                text = language.pick("BSEB MATRIC EXAM 2027", "बिहार बोर्ड मैट्रिक 2027"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Bihar Board Class 10 Objective Master",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
        Spacer(Modifier.height(12.dp))
        Text(
          text =
            language.pick(
              "Practice $totalQuestions+ syllabus-accurate MCQs, $verifiedPyqs verified PYQs & timed board mock tests.",
              "$totalQuestions+ पाठ्यक्रम आधारित वस्तुनिष्ठ प्रश्न, $verifiedPyqs सत्यापित PYQ और मॉक टेस्ट का अभ्यास करें।",
            ),
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
          color = Color.White.copy(alpha = 0.92f),
        )
        Spacer(Modifier.height(14.dp))
        Button(
          onClick = onOpenDailyQuiz,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = Color(0xFF0D47A1),
            ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("hero_start_daily_button"),
        ) {
          Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text = language.pick("Start Today's Practice", "आज का अभ्यास शुरू करें"),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun HighlightStatCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(contentColor.copy(alpha = 0.14f)),
      ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = contentColor.copy(alpha = 0.85f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private data class QuickActionItem(
  val tag: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val accent: Color,
  val onClick: () -> Unit,
)

@Composable
private fun QuickActionCard(item: QuickActionItem, modifier: Modifier = Modifier) {
  Surface(
    onClick = item.onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 1.dp,
    modifier = modifier.testTag(item.tag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(item.accent.copy(alpha = 0.12f)),
      ) {
        Icon(
          imageVector = item.icon,
          contentDescription = item.title,
          tint = item.accent,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = item.subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun SubjectCard(
  subject: SubjectSummary,
  language: AppLanguage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accent = Color(subject.colorHex)
  val progress =
    if (subject.totalQuestions > 0) subject.practicedQuestions.toFloat() / subject.totalQuestions
    else 0f

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 2.dp,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("subject_card_${subject.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(accent.copy(alpha = 0.14f)),
        ) {
          Icon(
            imageVector = subjectIconForKey(subject.iconKey),
            contentDescription = subject.nameEn,
            tint = accent,
            modifier = Modifier.size(26.dp),
          )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = language.pick(subject.nameEn, subject.nameHi),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (subject.isOfflineDownloaded) {
              OfflineBadge(language = language)
            }
          }
          Text(
            text = language.pick(subject.descriptionEn, subject.descriptionHi),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            language.pick(
              "${subject.chapterCount} Chapters • ${subject.totalQuestions} MCQs",
              "${subject.chapterCount} अध्याय • ${subject.totalQuestions} प्रश्न",
            ),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "${subject.practicedQuestions}/${subject.totalQuestions}",
          style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
          color = BsebTheme.extended.correct,
        )
      }
      Spacer(Modifier.height(6.dp))
      LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        color = accent,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
      )
    }
  }
}
