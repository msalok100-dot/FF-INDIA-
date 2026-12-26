package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.example.i18n.AppStrings
import com.example.ui.BannerFeedback
import com.example.ui.FeedbackTone
import com.example.ui.theme.CyanBorderSoft
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanTintContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRose
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.InputSurface
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.OwnerAmber
import com.example.ui.theme.OwnerTintContainer
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipTintContainer

@Composable
fun BrandEmblem(
  size: Dp = 56.dp,
  cornerRadius: Dp = 14.dp,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.size(size),
    shape = RoundedCornerShape(cornerRadius),
    border = BorderStroke(
      width = 1.5.dp,
      brush = Brush.linearGradient(listOf(OwnerAmber, CyanGlow)),
    ),
    color = MidnightCard,
    tonalElevation = 4.dp,
  ) {
    Image(
      painter = painterResource(id = R.drawable.ff_india_emblem_1798282293882),
      contentDescription = "FF India Guild Emblem",
      contentScale = ContentScale.Crop,
    )
  }
}

@Composable
fun LanguageSelectorPill(
  selectedCode: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val options = listOf("en" to "EN", "hi" to "हिंदी", "bn" to "বাংলা")
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = Color(0xFF0A1B2E),
    border = BorderStroke(1.dp, SubtleBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      options.forEach { (code, label) ->
        val selected = code == selectedCode
        val bg by animateColorAsState(
          targetValue = if (selected) CyanGlow else Color.Transparent,
          animationSpec = tween(200),
          label = "lang_bg",
        )
        val fg by animateColorAsState(
          targetValue = if (selected) TextOnAccent else TextSecondary,
          animationSpec = tween(200),
          label = "lang_fg",
        )
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable { onSelect(code) }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("lang_chip_$code"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = fg,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun GlowingInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  leadingIcon: ImageVector,
  accentColor: Color = CyanGlow,
  isPassword: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  testTag: String = "",
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  var passwordVisible by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxWidth()) {
    if (label.isNotBlank()) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
        color = TextPrimary,
        modifier = Modifier.padding(bottom = 8.dp),
      )
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .then(
          if (isFocused) {
            Modifier
              .border(2.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
              .padding(3.dp)
          } else {
            Modifier
          }
        )
    ) {
      OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
          Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = if (isFocused) accentColor else CyanBright.copy(alpha = 0.85f),
            modifier = Modifier.size(20.dp),
          )
        },
        trailingIcon = if (isPassword) {
          {
            IconButton(
              onClick = { passwordVisible = !passwordVisible },
              modifier = Modifier.testTag("${testTag}_toggle_visibility"),
            ) {
              Icon(
                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        } else {
          null
        },
        visualTransformation = if (isPassword && !passwordVisible) {
          PasswordVisualTransformation()
        } else {
          VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
          keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
        ),
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = InputSurface,
          unfocusedContainerColor = InputSurface,
          focusedBorderColor = accentColor,
          unfocusedBorderColor = SubtleBorder,
          focusedTextColor = TextPrimary,
          unfocusedTextColor = TextPrimary,
          cursorColor = accentColor,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .onFocusChanged { isFocused = it.isFocused }
          .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
      )
    }
  }
}

@Composable
fun GradientActionButton(
  text: String,
  icon: ImageVector,
  gradientColors: List<Color>,
  contentColor: Color = TextOnAccent,
  enabled: Boolean = true,
  testTag: String = "",
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(54.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(
        brush = Brush.horizontalGradient(
          if (enabled) gradientColors else listOf(SubtleBorder, SubtleBorder)
        )
      )
      .clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        onClick = onClick,
      )
      .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 16.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (enabled) contentColor else TextMuted,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = if (enabled) contentColor else TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun FeedbackBanner(
  feedback: BannerFeedback,
  strings: AppStrings,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val displayText = remember(feedback, strings) {
    feedback.errorKey?.let { strings.errors[it] ?: strings.errorGeneric } ?: feedback.message
  }
  val (bg, border, fg, icon) = when (feedback.tone) {
    FeedbackTone.ERROR -> Quadruple(DangerContainer, DangerRose.copy(alpha = 0.6f), DangerRose, Icons.Filled.Error)
    FeedbackTone.SUCCESS -> Quadruple(EmeraldContainer, EmeraldBright.copy(alpha = 0.6f), EmeraldBright, Icons.Filled.CheckCircle)
    FeedbackTone.INFO -> Quadruple(CyanTintContainer, CyanBorderSoft, CyanGlow, Icons.Filled.Info)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(1.dp, border),
  ) {
    Row(
      modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = displayText,
        style = MaterialTheme.typography.bodyMedium,
        color = TextPrimary,
        modifier = Modifier.weight(1f),
      )
      IconButton(onClick = onDismiss) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Dismiss",
          tint = TextSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun StatusPill(
  status: MemberStatus,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val (label, bg, fg) = when (status) {
    MemberStatus.PENDING -> Triple(strings.statusPending, OwnerTintContainer, OwnerAmber)
    MemberStatus.APPROVED -> Triple(strings.statusApproved, EmeraldContainer, EmeraldBright)
    MemberStatus.REJECTED -> Triple(strings.statusRejected, DangerContainer, DangerRose)
    MemberStatus.SUSPENDED -> Triple(strings.statusSuspended, DangerContainer, DangerRose)
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      maxLines = 1,
    )
  }
}

@Composable
fun RolePill(
  role: MemberRole,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val (label, bg, fg) = when (role) {
    MemberRole.OWNER -> Triple(strings.roleOwner, OwnerTintContainer, OwnerAmber)
    MemberRole.VIP -> Triple(strings.roleVip, VipTintContainer, VipGold)
    MemberRole.NORMAL -> Triple(strings.roleNormal, CyanTintContainer, CyanGlow)
  }
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.5f)),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      maxLines = 1,
    )
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accentColor: Color = CyanGlow,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, SubtleBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 32.dp, horizontal = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(28.dp),
        )
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }
  }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
