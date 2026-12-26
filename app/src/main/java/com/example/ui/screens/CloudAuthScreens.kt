package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.CloudMemberProfile
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.example.i18n.AppStrings
import com.example.ui.BannerFeedback
import com.example.ui.FeedbackTone
import com.example.ui.components.BrandEmblem
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.GlowingInputField
import com.example.ui.components.GradientActionButton
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.components.RolePill
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyanBright
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanTintContainer
import com.example.ui.theme.DangerRose
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.IceBackdropBottom
import com.example.ui.theme.IceBackdropMid
import com.example.ui.theme.IceBackdropTop
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.ModeTrackSurface
import com.example.ui.theme.NoticeSurface
import com.example.ui.theme.OwnerAmber
import com.example.ui.theme.OwnerOrange
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold

@Composable
private fun FFIndiaPortalBackdrop(content: @Composable () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(IceBackdropTop, IceBackdropMid, IceBackdropBottom)))
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .imePadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .shadow(24.dp, RoundedCornerShape(28.dp), ambientColor = CyanDeep.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(28.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.25f)),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .background(Brush.horizontalGradient(listOf(OwnerAmber, CyanGlow, CyanBright)))
          )
          Column(modifier = Modifier.padding(20.dp)) {
            content()
          }
        }
      }
    }
  }
}

@Composable
fun GoogleAuthGateScreen(
  languageCode: String,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var isLoading by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      scope = scope,
      onAuthSuccess = onAuthSuccess,
      onUnauthenticated = {},
    )
  }

  FFIndiaPortalBackdrop {
    Row(verticalAlignment = Alignment.CenterVertically) {
      BrandEmblem(size = 56.dp, cornerRadius = 14.dp)
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.brandTitle,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
            color = TextPrimary,
          )
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyanTintContainer,
            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.5f)),
          ) {
            Text(
              text = "CLOUD SYNC",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = CyanGlow,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(strings.subtitleAllModes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    LanguageSelectorPill(selectedCode = languageCode, onSelect = onLanguageChange)
    Spacer(modifier = Modifier.height(16.dp))
    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.65f))
    Spacer(modifier = Modifier.height(16.dp))

    // Role overview grid preserving FF India's 4-mode visual identity
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      color = ModeTrackSurface,
      border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.85f)),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          RoleBadgePreview(strings.tabNormal, Icons.Filled.Person, CyanGlow, Modifier.weight(1f))
          RoleBadgePreview(strings.tabVip, Icons.Filled.WorkspacePremium, VipGold, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          RoleBadgePreview(strings.tabRegister, Icons.Filled.PersonAdd, EmeraldBright, Modifier.weight(1f))
          RoleBadgePreview(strings.tabOwner, Icons.Filled.Key, OwnerAmber, Modifier.weight(1f))
        }
      }
    }

    AnimatedVisibility(visible = errorText != null) {
      errorText?.let { msg ->
        FeedbackBanner(
          feedback = BannerFeedback(message = msg, tone = FeedbackTone.ERROR),
          strings = strings,
          onDismiss = { errorText = null },
          modifier = Modifier.padding(top = 14.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Primary Interactive Google Sign-In Button
    Button(
      onClick = {
        isLoading = true
        errorText = null
        onGoogleSignInClicked(
          context = context,
          credentialManager = credentialManager,
          scope = scope,
          onAuthSuccess = {
            isLoading = false
            onAuthSuccess()
          },
          onAuthError = { msg ->
            isLoading = false
            errorText = msg
          },
          onAuthCancelled = {
            isLoading = false
          },
        )
      },
      enabled = !isLoading,
      shape = RoundedCornerShape(14.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = CyanGlow,
        contentColor = TextOnAccent,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("google_sign_in_button"),
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(22.dp),
          color = TextOnAccent,
          strokeWidth = 2.5.dp,
        )
      } else {
        Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = when (languageCode) {
            "hi" -> "Google से साइन इन करें"
            "bn" -> "Google দিয়ে সাইন ইন করুন"
            else -> "Sign in with Google"
          },
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      color = NoticeSurface,
      border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.35f)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(strings.normalNoticeTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CyanBright)
        Text(
          text = when (languageCode) {
            "hi" -> "अपना Google अकाउंट जोड़ें। नए सदस्य साइन-इन के बाद IGN और Free Fire UID भरकर आवेदन कर सकते हैं। ओनर अप्रूवल मिलते ही डैशबोर्ड खुल जाएगा।"
            "bn" -> "আপনার Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন। নতুন সদস্যরা IGN ও Free Fire UID দিয়ে আবেদন করতে পারবেন এবং ওনার অনুমোদনের পর ড্যাশবোর্ড খুলবে।"
            else -> "Authenticate securely with your Google account. New players submit their IGN and Free Fire UID after signing in, and Owner approval unlocks the live guild portal."
          },
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(18.dp))
    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.55f))
    Spacer(modifier = Modifier.height(14.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Filled.CloudDone, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = when (languageCode) {
          "hi" -> "Firebase क्लाउड व Google सुरक्षा सक्रिय"
          "bn" -> "Firebase ক্লাউড ও Google নিরাপত্তা সক্রিয়"
          else -> "Protected by Firebase & Google Sign-In"
        },
        style = MaterialTheme.typography.labelLarge,
        color = TextPrimary,
      )
    }
  }
}

@Composable
private fun RoleBadgePreview(
  label: String,
  icon: ImageVector,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.height(44.dp),
    shape = RoundedCornerShape(12.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
    }
  }
}

@Composable
fun CloudOnboardingScreen(
  isOwner: Boolean,
  defaultName: String,
  email: String,
  isBusy: Boolean,
  feedback: BannerFeedback?,
  languageCode: String,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onDismissFeedback: () -> Unit,
  onActivateOwner: (String, String) -> Unit,
  onSubmitMember: (String, String, String, String, MemberRole) -> Unit,
  onSignOut: () -> Unit,
) {
  var fullName by rememberSaveable { mutableStateOf(defaultName) }
  var ign by rememberSaveable { mutableStateOf("") }
  var ffUid by rememberSaveable { mutableStateOf("") }
  var mobile by rememberSaveable { mutableStateOf("") }
  var desiredTier by rememberSaveable { mutableStateOf(MemberRole.NORMAL) }

  FFIndiaPortalBackdrop {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        BrandEmblem(size = 48.dp, cornerRadius = 12.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = if (isOwner) strings.ownerSetupTitle else strings.tabRegister,
            style = MaterialTheme.typography.titleLarge,
            color = if (isOwner) OwnerAmber else EmeraldBright,
          )
          Text(email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
      }
      OutlinedButton(
        onClick = onSignOut,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.height(48.dp),
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOutBtn, tint = TextSecondary, modifier = Modifier.size(16.dp))
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
    LanguageSelectorPill(selectedCode = languageCode, onSelect = onLanguageChange)

    AnimatedVisibility(visible = feedback != null) {
      feedback?.let {
        FeedbackBanner(feedback = it, strings = strings, onDismiss = onDismissFeedback, modifier = Modifier.padding(top = 12.dp))
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (isOwner) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlowingInputField(fullName, { fullName = it }, strings.fullNameLabel, strings.fullNameHint, Icons.Filled.Person, OwnerAmber)
        GlowingInputField(mobile, { mobile = it.filter { ch -> ch.isDigit() }.take(13) }, strings.mobileLabel, strings.mobileHint, Icons.Filled.PhoneAndroid, OwnerAmber, keyboardType = KeyboardType.Phone)
        GradientActionButton(
          text = strings.ownerClaimBtn,
          icon = Icons.Filled.VerifiedUser,
          gradientColors = listOf(OwnerAmber, OwnerOrange),
          enabled = !isBusy,
          testTag = "activate_owner_button",
          onClick = { onActivateOwner(fullName, mobile) },
        )
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlowingInputField(fullName, { fullName = it }, strings.fullNameLabel, strings.fullNameHint, Icons.Filled.Person, EmeraldBright)
        GlowingInputField(ign, { ign = it }, strings.ignLabel, strings.ignHint, Icons.Filled.SportsEsports, EmeraldBright)
        GlowingInputField(ffUid, { ffUid = it.filter { ch -> ch.isDigit() }.take(15) }, strings.ffUidLabel, strings.ffUidHint, Icons.Filled.Badge, EmeraldBright, keyboardType = KeyboardType.Number)
        GlowingInputField(mobile, { mobile = it.filter { ch -> ch.isDigit() }.take(13) }, strings.mobileLabel, strings.mobileHint, Icons.Filled.PhoneAndroid, EmeraldBright, keyboardType = KeyboardType.Phone)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(
            modifier = Modifier.weight(1f).height(48.dp).clickable { desiredTier = MemberRole.NORMAL },
            shape = RoundedCornerShape(12.dp),
            color = if (desiredTier == MemberRole.NORMAL) CyanGlow.copy(alpha = 0.16f) else SlateSurface,
            border = BorderStroke(1.dp, if (desiredTier == MemberRole.NORMAL) CyanGlow else SubtleBorder),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
              Icon(Icons.Filled.Person, contentDescription = null, tint = if (desiredTier == MemberRole.NORMAL) CyanGlow else TextSecondary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.roleNormal, color = if (desiredTier == MemberRole.NORMAL) CyanGlow else TextSecondary, fontWeight = FontWeight.Bold)
            }
          }
          Surface(
            modifier = Modifier.weight(1f).height(48.dp).clickable { desiredTier = MemberRole.VIP },
            shape = RoundedCornerShape(12.dp),
            color = if (desiredTier == MemberRole.VIP) VipGold.copy(alpha = 0.16f) else SlateSurface,
            border = BorderStroke(1.dp, if (desiredTier == MemberRole.VIP) VipGold else SubtleBorder),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
              Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = if (desiredTier == MemberRole.VIP) VipGold else TextSecondary, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(strings.roleVip, color = if (desiredTier == MemberRole.VIP) VipGold else TextSecondary, fontWeight = FontWeight.Bold)
            }
          }
        }
        GradientActionButton(
          text = strings.registerSubmitBtn,
          icon = Icons.Filled.PersonAdd,
          gradientColors = listOf(EmeraldBright, EmeraldAction),
          enabled = !isBusy,
          testTag = "submit_cloud_application",
          onClick = { onSubmitMember(fullName, ign, ffUid, mobile, desiredTier) },
        )
      }
    }
  }
}

@Composable
fun CloudStatusGateScreen(
  profile: CloudMemberProfile,
  languageCode: String,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  var copied by remember { mutableStateOf(false) }
  val statusColor = when (profile.status) {
    MemberStatus.PENDING -> OwnerAmber
    MemberStatus.REJECTED, MemberStatus.SUSPENDED -> DangerRose
    MemberStatus.APPROVED -> EmeraldBright
  }

  FFIndiaPortalBackdrop {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      BrandEmblem(size = 56.dp, cornerRadius = 14.dp)
      Spacer(modifier = Modifier.height(14.dp))
      Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = statusColor, modifier = Modifier.size(36.dp))
      Spacer(modifier = Modifier.height(8.dp))
      StatusPill(status = profile.status, strings = strings)
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = when (profile.status) {
          MemberStatus.PENDING -> strings.errors["err_account_pending"] ?: ""
          MemberStatus.REJECTED -> strings.errors["err_account_rejected"] ?: ""
          MemberStatus.SUSPENDED -> strings.errors["err_account_suspended"] ?: ""
          MemberStatus.APPROVED -> strings.statusApproved
        },
        style = MaterialTheme.typography.bodyLarge,
        color = TextPrimary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(profile.memberId, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyanGlow)
            TextButton(onClick = {
              val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              cb?.setPrimaryClip(ClipData.newPlainText("FF India Member ID", profile.memberId))
              copied = true
            }) {
              Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(if (copied) strings.copiedLabel else strings.copyId, color = EmeraldBright)
            }
          }
          Text("${profile.displayName} · IGN: ${profile.ign}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
          Text("UID: ${profile.ffUid} · ${profile.mobileNumber}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          RolePill(role = profile.requestedTier, strings = strings)
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
      LanguageSelectorPill(selectedCode = languageCode, onSelect = onLanguageChange)
      Spacer(modifier = Modifier.height(16.dp))
      Button(
        onClick = onSignOut,
        colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = TextPrimary),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
      }
    }
  }
}
