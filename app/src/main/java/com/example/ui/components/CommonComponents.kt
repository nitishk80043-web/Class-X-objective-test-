package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuestionEntity
import com.example.ui.model.AppLanguage
import com.example.ui.theme.BsebTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoFontFamily

fun subjectIconForKey(iconKey: String): ImageVector =
  when (iconKey.lowercase()) {
    "math" -> Icons.Default.Calculate
    "science" -> Icons.Default.Science
    "sst" -> Icons.Default.Public
    "hindi" -> Icons.AutoMirrored.Filled.MenuBook
    "english" -> Icons.Default.Translate
    "sanskrit" -> Icons.AutoMirrored.Filled.MenuBook
    else -> Icons.AutoMirrored.Filled.MenuBook
  }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BsebTopBar(
  title: String,
  language: AppLanguage,
  isDarkMode: Boolean,
  onToggleLanguage: () -> Unit,
  onToggleDarkMode: () -> Unit,
  onNavigateBack: (() -> Unit)? = null,
) {
  CenterAlignedTopAppBar(
    title = {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    navigationIcon = {
      if (onNavigateBack != null) {
        IconButton(
          onClick = onNavigateBack,
          modifier = Modifier.testTag("top_bar_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = language.pick("Back", "वापस"),
          )
        }
      }
    },
    actions = {
      Surface(
        onClick = onToggleLanguage,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier =
          Modifier
            .padding(end = 4.dp)
            .height(36.dp)
            .testTag("language_toggle_button"),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 10.dp),
        ) {
          Text(
            text = if (language == AppLanguage.HI) "हिन्दी" else "EN",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
      IconButton(
        onClick = onToggleDarkMode,
        modifier = Modifier.testTag("dark_mode_toggle_button"),
      ) {
        Icon(
          imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
          contentDescription = language.pick("Toggle Theme", "थीम बदलें"),
        )
      }
    },
    colors =
      TopAppBarDefaults.centerAlignedTopAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
      ),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionBadgeRow(
  question: QuestionEntity,
  language: AppLanguage,
  subjectLabel: String? = null,
  modifier: Modifier = Modifier,
) {
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (!subjectLabel.isNullOrBlank()) {
      BadgePill(
        text = subjectLabel,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
    if (question.isVerifiedPyq) {
      val yrText = if (question.pyqYear > 0) " ${question.pyqYear}" else ""
      val shiftText = if (question.pyqShift.isNotBlank()) " • ${question.pyqShift}" else ""
      BadgePill(
        text =
          language.pick(
            "Verified PYQ$yrText$shiftText",
            "सत्यापित PYQ$yrText$shiftText",
          ),
        icon = Icons.Default.Verified,
        containerColor = BsebTheme.extended.pyqContainer,
        contentColor = BsebTheme.extended.onPyqContainer,
      )
    }
    if (question.isImportant2027) {
      BadgePill(
        text = language.pick("2027 Important", "2027 महत्वपूर्ण"),
        icon = Icons.Default.Star,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Composable
fun BadgePill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  icon: ImageVector? = null,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = containerColor,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = contentColor,
      )
    }
  }
}

@Composable
fun OfflineBadge(language: AppLanguage, modifier: Modifier = Modifier) {
  BadgePill(
    text = language.pick("Offline", "ऑफलाइन"),
    icon = Icons.Default.CloudDone,
    containerColor = BsebTheme.extended.correctContainer,
    contentColor = BsebTheme.extended.onCorrectContainer,
  )
}

@Composable
fun AnswerOptionCard(
  optionIndex: Int,
  optionText: String,
  isSelected: Boolean,
  isCorrectOption: Boolean,
  revealResult: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val letter = ('A' + optionIndex).toString()
  val ext = BsebTheme.extended

  val targetContainer =
    when {
      revealResult && isCorrectOption -> ext.correctContainer
      revealResult && isSelected && !isCorrectOption -> ext.wrongContainer
      isSelected -> MaterialTheme.colorScheme.primaryContainer
      else -> MaterialTheme.colorScheme.surface
    }
  val targetBorder =
    when {
      revealResult && isCorrectOption -> ext.correct
      revealResult && isSelected && !isCorrectOption -> ext.wrong
      isSelected -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.outlineVariant
    }
  val targetTextColor =
    when {
      revealResult && isCorrectOption -> ext.onCorrectContainer
      revealResult && isSelected && !isCorrectOption -> ext.onWrongContainer
      isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
      else -> MaterialTheme.colorScheme.onSurface
    }

  val containerColor by animateColorAsState(targetContainer, label = "opt_bg")
  val borderColor by animateColorAsState(targetBorder, label = "opt_border")

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(if (isSelected || (revealResult && isCorrectOption)) 2.dp else 1.dp, borderColor),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .testTag("option_card_$letter"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
              when {
                revealResult && isCorrectOption -> ext.correct
                revealResult && isSelected && !isCorrectOption -> ext.wrong
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surfaceVariant
              }
            ),
      ) {
        Text(
          text = letter,
          style = MaterialTheme.typography.labelLarge,
          color =
            if (isSelected || (revealResult && isCorrectOption)) Color.White
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.width(12.dp))
      Text(
        text = optionText,
        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily),
        color = targetTextColor,
        modifier = Modifier.weight(1f),
      )
      if (revealResult && isCorrectOption) {
        Spacer(Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Correct Answer",
          tint = ext.correct,
          modifier = Modifier.size(22.dp),
        )
      } else if (revealResult && isSelected && !isCorrectOption) {
        Spacer(Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Default.Cancel,
          contentDescription = "Incorrect Answer",
          tint = ext.wrong,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
fun ExplanationCard(
  question: QuestionEntity,
  language: AppLanguage,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    modifier = modifier.fillMaxWidth().testTag("explanation_card"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = language.pick("Explanation (सरल व्याख्या)", "सरल व्याख्या (Explanation)"),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(Modifier.height(6.dp))
      if (question.explanationHi.isNotBlank()) {
        Text(
          text = question.explanationHi,
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      if (question.explanationEn.isNotBlank() && question.explanationEn != question.explanationHi) {
        Spacer(Modifier.height(4.dp))
        Text(
          text = question.explanationEn,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun BookmarkIconButton(
  isBookmarked: Boolean,
  language: AppLanguage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  IconButton(
    onClick = onClick,
    modifier = modifier.testTag("bookmark_toggle_button"),
  ) {
    Icon(
      imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
      contentDescription =
        if (isBookmarked) language.pick("Remove Bookmark", "बुकमार्क हटाएँ")
        else language.pick("Bookmark Question", "प्रश्न बुकमार्क करें"),
      tint = if (isBookmarked) BsebTheme.extended.pyqAccent else MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

fun formatTimerSeconds(totalSeconds: Int): String {
  val mins = totalSeconds / 60
  val secs = totalSeconds % 60
  return "%02d:%02d".format(mins, secs)
}

@Composable
fun CountdownBadge(remainingSeconds: Int, modifier: Modifier = Modifier) {
  val isUrgent = remainingSeconds <= 60
  Surface(
    shape = RoundedCornerShape(20.dp),
    color =
      if (isUrgent) BsebTheme.extended.wrongContainer
      else MaterialTheme.colorScheme.primaryContainer,
    modifier = modifier,
  ) {
    Text(
      text = formatTimerSeconds(remainingSeconds),
      style =
        MaterialTheme.typography.labelLarge.copy(
          fontFamily = MonoFontFamily,
          fontSize = 14.sp,
        ),
      color =
        if (isUrgent) BsebTheme.extended.wrong
        else MaterialTheme.colorScheme.onPrimaryContainer,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}
