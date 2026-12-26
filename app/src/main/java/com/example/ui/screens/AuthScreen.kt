package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MemberProfile
import com.example.data.MemberRole
import com.example.i18n.AppStrings
import com.example.ui.AuthTab
import com.example.ui.PortalUiState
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
import com.example.ui.theme.OwnerTintContainer
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipGoldDeep
import com.example.ui.theme.VipTintContainer

@Composable
fun AuthScreen(
  uiState: PortalUiState,
  isOwnerConfigured: Boolean,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onTabSelect: (AuthTab) -> Unit,
  onDismissFeedback: () -> Unit,
  onSignIn: (identifier: String, password: String, expectedRole: MemberRole) -> Unit,
  onClaimOwner: (fullName: String, ownerId: String, mobile: String, password: String, confirm: String) -> Unit,
  onRegister: (fullName: String, ign: String, ffUid: String, mobile: String, tier: MemberRole, password: String, confirm: String) -> Unit,
  onClearRegSuccess: () -> Unit,
  onCheckStatus: (identifier: String) -> Unit,
) {
  val scrollState = rememberScrollState()
  val context = LocalContext.current

  // Luminous atmospheric cyan backdrop matching the FF India screenshot aesthetic
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(IceBackdropTop, IceBackdropMid, IceBackdropBottom)
        )
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // Main midnight glass card
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .shadow(
            elevation = 24.dp,
            shape = RoundedCornerShape(28.dp),
            ambientColor = CyanDeep.copy(alpha = 0.45f),
            spotColor = CyanDeep.copy(alpha = 0.45f),
          ),
        shape = RoundedCornerShape(28.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.25f)),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Iconic top gradient bar (amber -> cyan)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .background(
                brush = Brush.horizontalGradient(
                  listOf(OwnerAmber, CyanGlow, CyanBright)
                )
              )
          )

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 20.dp),
          ) {
            // Header with Emblem + Title + Active Mode Pill + Subtitle
            AuthHeader(
              activeTab = uiState.authTab,
              selectedLang = uiState.languageCode,
              strings = strings,
              onLanguageChange = onLanguageChange,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SubtleBorder.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(16.dp))

            // 2x2 Mode Switcher Grid
            ModeSwitcherGrid(
              selectedTab = uiState.authTab,
              strings = strings,
              onSelect = onTabSelect,
            )

            // Feedback banner
            AnimatedVisibility(visible = uiState.feedback != null) {
              uiState.feedback?.let { fb ->
                FeedbackBanner(
                  feedback = fb,
                  strings = strings,
                  onDismiss = onDismissFeedback,
                  modifier = Modifier.padding(top = 14.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Dynamic Form Body
            AnimatedContent(
              targetState = uiState.authTab,
              transitionSpec = { fadeIn() togetherWith fadeOut() },
              label = "auth_tab_content",
            ) { tab ->
              when (tab) {
                AuthTab.NORMAL -> NormalLoginForm(
                  isBusy = uiState.isBusy,
                  strings = strings,
                  onSignIn = { id, pass -> onSignIn(id, pass, MemberRole.NORMAL) },
                  onGoToRegister = { onTabSelect(AuthTab.REGISTER) },
                )

                AuthTab.VIP -> VipLoginForm(
                  isBusy = uiState.isBusy,
                  strings = strings,
                  onSignIn = { id, pass -> onSignIn(id, pass, MemberRole.VIP) },
                  onGoToRegister = { onTabSelect(AuthTab.REGISTER) },
                )

                AuthTab.REGISTER -> RegisterForm(
                  isBusy = uiState.isBusy,
                  strings = strings,
                  registeredMemberId = uiState.registeredMemberId,
                  statusLookupResult = uiState.statusLookupResult,
                  onRegister = onRegister,
                  onClearSuccess = onClearRegSuccess,
                  onGoToLogin = { onTabSelect(AuthTab.NORMAL) },
                  onCheckStatus = onCheckStatus,
                  onCopyText = { text -> copyToClipboard(context, text) },
                )

                AuthTab.OWNER -> OwnerLoginOrSetupForm(
                  isOwnerConfigured = isOwnerConfigured,
                  isBusy = uiState.isBusy,
                  strings = strings,
                  onSignIn = { id, pass -> onSignIn(id, pass, MemberRole.OWNER) },
                  onClaimOwner = onClaimOwner,
                )
              }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = SubtleBorder.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(16.dp))

            // Security footer badge matching screenshot
            SecurityFooterBadge(strings = strings)
          }
        }
      }
    }
  }
}

@Composable
private fun AuthHeader(
  activeTab: AuthTab,
  selectedLang: String,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
) {
  val (pillLabel, pillBg, pillFg) = when (activeTab) {
    AuthTab.NORMAL -> Triple(strings.tabNormal, CyanTintContainer, CyanGlow)
    AuthTab.VIP -> Triple(strings.tabVip, VipTintContainer, VipGold)
    AuthTab.REGISTER -> Triple(strings.tabRegister, EmeraldContainer, EmeraldBright)
    AuthTab.OWNER -> Triple(strings.tabOwner, OwnerTintContainer, OwnerAmber)
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BrandEmblem(size = 56.dp, cornerRadius = 14.dp)
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = strings.brandTitle,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 22.sp,
            ),
            color = TextPrimary,
          )
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = pillBg,
            border = BorderStroke(1.dp, pillFg.copy(alpha = 0.55f)),
          ) {
            Text(
              text = pillLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = pillFg,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              maxLines = 1,
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = strings.subtitleAllModes,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Spacer(modifier = Modifier.height(14.dp))
    LanguageSelectorPill(
      selectedCode = selectedLang,
      onSelect = onLanguageChange,
    )
  }
}

@Composable
private fun ModeSwitcherGrid(
  selectedTab: AuthTab,
  strings: AppStrings,
  onSelect: (AuthTab) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = ModeTrackSurface,
    border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.85f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ModeTileButton(
          label = strings.tabNormal,
          icon = Icons.Filled.Person,
          selected = selectedTab == AuthTab.NORMAL,
          activeGradient = listOf(CyanGlow, CyanBright),
          idleTint = TextSecondary,
          testTag = "tab_normal_login",
          onClick = { onSelect(AuthTab.NORMAL) },
          modifier = Modifier.weight(1f),
        )
        ModeTileButton(
          label = strings.tabVip,
          icon = Icons.Filled.WorkspacePremium,
          selected = selectedTab == AuthTab.VIP,
          activeGradient = listOf(VipGold, VipGoldDeep),
          idleTint = VipGold,
          testTag = "tab_vip_login",
          onClick = { onSelect(AuthTab.VIP) },
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ModeTileButton(
          label = strings.tabRegister,
          icon = Icons.Filled.PersonAdd,
          selected = selectedTab == AuthTab.REGISTER,
          activeGradient = listOf(EmeraldBright, EmeraldAction),
          idleTint = TextPrimary,
          testTag = "tab_register",
          onClick = { onSelect(AuthTab.REGISTER) },
          modifier = Modifier.weight(1f),
        )
        ModeTileButton(
          label = strings.tabOwner,
          icon = Icons.Filled.Key,
          selected = selectedTab == AuthTab.OWNER,
          activeGradient = listOf(OwnerAmber, OwnerOrange),
          idleTint = OwnerAmber,
          testTag = "tab_owner_login",
          onClick = { onSelect(AuthTab.OWNER) },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ModeTileButton(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  activeGradient: List<Color>,
  idleTint: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(14.dp))
      .then(
        if (selected) {
          Modifier
            .background(Brush.horizontalGradient(activeGradient))
        } else {
          Modifier.background(Color.Transparent)
        }
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 8.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) TextOnAccent else idleTint,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
          fontSize = 13.sp,
        ),
        color = if (selected) TextOnAccent else TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun NormalLoginForm(
  isBusy: Boolean,
  strings: AppStrings,
  onSignIn: (String, String) -> Unit,
  onGoToRegister: () -> Unit,
) {
  var identifier by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    GlowingInputField(
      value = identifier,
      onValueChange = { identifier = it },
      label = strings.normalIdentifierLabel,
      placeholder = strings.normalIdentifierHint,
      leadingIcon = Icons.Filled.Person,
      accentColor = CyanGlow,
      testTag = "normal_id_input",
    )
    GlowingInputField(
      value = password,
      onValueChange = { password = it },
      label = strings.passwordLabel,
      placeholder = "••••••••",
      leadingIcon = Icons.Filled.Lock,
      accentColor = CyanGlow,
      isPassword = true,
      testTag = "normal_password_input",
    )

    Spacer(modifier = Modifier.height(2.dp))
    GradientActionButton(
      text = strings.normalLoginBtn,
      icon = Icons.Filled.VerifiedUser,
      gradientColors = listOf(CyanGlow, CyanBright),
      enabled = !isBusy,
      testTag = "normal_login_submit",
      onClick = { onSignIn(identifier, password) },
    )

    // Inline Register Prompt Box
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      color = SlateSurface.copy(alpha = 0.7f),
      border = BorderStroke(1.dp, SubtleBorder),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = strings.applyPrompt,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = onGoToRegister,
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldAction,
            contentColor = TextPrimary,
          ),
          modifier = Modifier.testTag("apply_cta_button"),
        ) {
          Text(
            text = strings.applyBtn,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }
    }

    NoticeInfoCard(
      title = strings.normalNoticeTitle,
      body = strings.normalNoticeBody,
      accentColor = CyanBright,
    )
  }
}

@Composable
private fun VipLoginForm(
  isBusy: Boolean,
  strings: AppStrings,
  onSignIn: (String, String) -> Unit,
  onGoToRegister: () -> Unit,
) {
  var identifier by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    GlowingInputField(
      value = identifier,
      onValueChange = { identifier = it },
      label = strings.vipIdentifierLabel,
      placeholder = strings.vipIdentifierHint,
      leadingIcon = Icons.Filled.WorkspacePremium,
      accentColor = VipGold,
      testTag = "vip_id_input",
    )
    GlowingInputField(
      value = password,
      onValueChange = { password = it },
      label = strings.passwordLabel,
      placeholder = "••••••••",
      leadingIcon = Icons.Filled.Lock,
      accentColor = VipGold,
      isPassword = true,
      testTag = "vip_password_input",
    )
    Spacer(modifier = Modifier.height(2.dp))
    GradientActionButton(
      text = strings.vipLoginBtn,
      icon = Icons.Filled.WorkspacePremium,
      gradientColors = listOf(VipGold, VipGoldDeep),
      enabled = !isBusy,
      testTag = "vip_login_submit",
      onClick = { onSignIn(identifier, password) },
    )
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      color = VipTintContainer.copy(alpha = 0.55f),
      border = BorderStroke(1.dp, VipGold.copy(alpha = 0.4f)),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.applyPrompt,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          modifier = Modifier.weight(1f),
        )
        TextButton(
          onClick = onGoToRegister,
          modifier = Modifier.testTag("vip_apply_button"),
        ) {
          Text(
            text = strings.applyBtn,
            color = VipGold,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
    NoticeInfoCard(
      title = strings.vipNoticeTitle,
      body = strings.vipNoticeBody,
      accentColor = VipGold,
    )
  }
}

@Composable
private fun RegisterForm(
  isBusy: Boolean,
  strings: AppStrings,
  registeredMemberId: String?,
  statusLookupResult: MemberProfile?,
  onRegister: (String, String, String, String, MemberRole, String, String) -> Unit,
  onClearSuccess: () -> Unit,
  onGoToLogin: () -> Unit,
  onCheckStatus: (String) -> Unit,
  onCopyText: (String) -> Unit,
) {
  var fullName by rememberSaveable { mutableStateOf("") }
  var ign by rememberSaveable { mutableStateOf("") }
  var ffUid by rememberSaveable { mutableStateOf("") }
  var mobile by rememberSaveable { mutableStateOf("") }
  var desiredTier by rememberSaveable { mutableStateOf(MemberRole.NORMAL) }
  var password by rememberSaveable { mutableStateOf("") }
  var confirmPassword by rememberSaveable { mutableStateOf("") }
  var lookupQuery by rememberSaveable { mutableStateOf("") }
  var copied by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    if (registeredMemberId != null) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = EmeraldContainer,
        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = EmeraldBright,
            modifier = Modifier.size(36.dp),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = strings.regSuccessTitle,
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldBright,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = strings.regSuccessBody,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MidnightCard,
            border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = registeredMemberId,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CyanGlow,
              )
              Spacer(modifier = Modifier.width(12.dp))
              TextButton(
                onClick = {
                  onCopyText(registeredMemberId)
                  copied = true
                },
                modifier = Modifier.testTag("copy_member_id_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = null,
                  tint = EmeraldBright,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (copied) strings.copiedLabel else strings.copyId,
                  color = EmeraldBright,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = {
              copied = false
              onClearSuccess()
            }) {
              Text(strings.tabRegister, color = TextSecondary)
            }
            Button(
              onClick = {
                onClearSuccess()
                onGoToLogin()
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = CyanGlow,
                contentColor = TextOnAccent,
              ),
            ) {
              Text(strings.tabNormal, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    } else {
      GlowingInputField(
        value = fullName,
        onValueChange = { fullName = it },
        label = strings.fullNameLabel,
        placeholder = strings.fullNameHint,
        leadingIcon = Icons.Filled.Person,
        accentColor = EmeraldBright,
        testTag = "reg_name_input",
      )
      GlowingInputField(
        value = ign,
        onValueChange = { ign = it },
        label = strings.ignLabel,
        placeholder = strings.ignHint,
        leadingIcon = Icons.Filled.SportsEsports,
        accentColor = EmeraldBright,
        testTag = "reg_ign_input",
      )
      GlowingInputField(
        value = ffUid,
        onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }.take(15) },
        label = strings.ffUidLabel,
        placeholder = strings.ffUidHint,
        leadingIcon = Icons.Filled.Badge,
        accentColor = EmeraldBright,
        keyboardType = KeyboardType.Number,
        testTag = "reg_uid_input",
      )
      GlowingInputField(
        value = mobile,
        onValueChange = { mobile = it.filter { ch -> ch.isDigit() || ch == '+' }.take(13) },
        label = strings.mobileLabel,
        placeholder = strings.mobileHint,
        leadingIcon = Icons.Filled.PhoneAndroid,
        accentColor = EmeraldBright,
        keyboardType = KeyboardType.Phone,
        testTag = "reg_mobile_input",
      )

      // Requested tier segmented selector
      Column {
        Text(
          text = strings.desiredTierLabel,
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
          color = TextPrimary,
          modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          TierOptionCard(
            label = strings.roleNormal,
            icon = Icons.Filled.Person,
            selected = desiredTier == MemberRole.NORMAL,
            accentColor = CyanGlow,
            onClick = { desiredTier = MemberRole.NORMAL },
            modifier = Modifier.weight(1f),
          )
          TierOptionCard(
            label = strings.roleVip,
            icon = Icons.Filled.WorkspacePremium,
            selected = desiredTier == MemberRole.VIP,
            accentColor = VipGold,
            onClick = { desiredTier = MemberRole.VIP },
            modifier = Modifier.weight(1f),
          )
        }
      }

      GlowingInputField(
        value = password,
        onValueChange = { password = it },
        label = strings.passwordLabel,
        placeholder = "••••••",
        leadingIcon = Icons.Filled.Lock,
        accentColor = EmeraldBright,
        isPassword = true,
        testTag = "reg_password_input",
      )
      GlowingInputField(
        value = confirmPassword,
        onValueChange = { confirmPassword = it },
        label = strings.confirmPasswordLabel,
        placeholder = "••••••",
        leadingIcon = Icons.Filled.Lock,
        accentColor = EmeraldBright,
        isPassword = true,
        testTag = "reg_confirm_input",
      )

      GradientActionButton(
        text = strings.registerSubmitBtn,
        icon = Icons.Filled.PersonAdd,
        gradientColors = listOf(EmeraldBright, EmeraldAction),
        enabled = !isBusy,
        testTag = "reg_submit_button",
        onClick = {
          onRegister(fullName, ign, ffUid, mobile, desiredTier, password, confirmPassword)
        },
      )
    }

    // Track application status section
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      color = SlateSurface.copy(alpha = 0.65f),
      border = BorderStroke(1.dp, SubtleBorder),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = strings.checkStatusTitle,
          style = MaterialTheme.typography.titleSmall,
          color = CyanGlow,
        )
        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GlowingInputField(
            value = lookupQuery,
            onValueChange = { lookupQuery = it },
            label = "",
            placeholder = strings.checkStatusHint,
            leadingIcon = Icons.Filled.Search,
            accentColor = CyanGlow,
            testTag = "status_lookup_input",
            modifier = Modifier.weight(1f),
          )
          Button(
            onClick = { onCheckStatus(lookupQuery) },
            enabled = !isBusy,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = CyanTintContainer,
              contentColor = CyanGlow,
            ),
            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.5f)),
            modifier = Modifier
              .height(52.dp)
              .testTag("status_lookup_button"),
          ) {
            Text(strings.checkStatusBtn, fontWeight = FontWeight.Bold)
          }
        }
        statusLookupResult?.let { profile ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MidnightCard,
            border = BorderStroke(1.dp, SubtleBorder),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${profile.fullName} · ${profile.memberId}",
                  style = MaterialTheme.typography.labelLarge,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  RolePill(role = profile.role, strings = strings)
                  StatusPill(status = profile.status, strings = strings)
                }
              }
            }
          }
        }
      }
    }

    NoticeInfoCard(
      title = strings.registerNoticeTitle,
      body = strings.registerNoticeBody,
      accentColor = EmeraldBright,
    )
  }
}

@Composable
private fun TierOptionCard(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(48.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    color = if (selected) accentColor.copy(alpha = 0.16f) else SlateSurface,
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) accentColor else SubtleBorder,
    ),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) accentColor else TextSecondary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) accentColor else TextSecondary,
      )
    }
  }
}

@Composable
private fun OwnerLoginOrSetupForm(
  isOwnerConfigured: Boolean,
  isBusy: Boolean,
  strings: AppStrings,
  onSignIn: (String, String) -> Unit,
  onClaimOwner: (String, String, String, String, String) -> Unit,
) {
  if (!isOwnerConfigured) {
    // Inline First-Run Owner Setup / Claim Form (no hardcoded credentials!)
    var fullName by rememberSaveable { mutableStateOf("") }
    var ownerId by rememberSaveable { mutableStateOf("") }
    var mobile by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
      NoticeInfoCard(
        title = strings.ownerSetupTitle,
        body = strings.ownerSetupBody,
        accentColor = OwnerAmber,
      )
      GlowingInputField(
        value = fullName,
        onValueChange = { fullName = it },
        label = strings.fullNameLabel,
        placeholder = strings.fullNameHint,
        leadingIcon = Icons.Filled.Person,
        accentColor = OwnerAmber,
        testTag = "owner_setup_name_input",
      )
      GlowingInputField(
        value = ownerId,
        onValueChange = { ownerId = it },
        label = strings.ownerIdSetupLabel,
        placeholder = strings.ownerIdSetupHint,
        leadingIcon = Icons.Filled.Key,
        accentColor = OwnerAmber,
        testTag = "owner_setup_id_input",
      )
      GlowingInputField(
        value = mobile,
        onValueChange = { mobile = it.filter { ch -> ch.isDigit() || ch == '+' }.take(13) },
        label = strings.mobileLabel,
        placeholder = strings.mobileHint,
        leadingIcon = Icons.Filled.PhoneAndroid,
        accentColor = OwnerAmber,
        keyboardType = KeyboardType.Phone,
        testTag = "owner_setup_mobile_input",
      )
      GlowingInputField(
        value = password,
        onValueChange = { password = it },
        label = strings.passwordLabel,
        placeholder = "••••••••",
        leadingIcon = Icons.Filled.Lock,
        accentColor = OwnerAmber,
        isPassword = true,
        testTag = "owner_setup_password_input",
      )
      GlowingInputField(
        value = confirmPassword,
        onValueChange = { confirmPassword = it },
        label = strings.confirmPasswordLabel,
        placeholder = "••••••••",
        leadingIcon = Icons.Filled.Lock,
        accentColor = OwnerAmber,
        isPassword = true,
        testTag = "owner_setup_confirm_input",
      )
      GradientActionButton(
        text = strings.ownerClaimBtn,
        icon = Icons.Filled.VerifiedUser,
        gradientColors = listOf(OwnerAmber, OwnerOrange),
        enabled = !isBusy,
        testTag = "owner_claim_submit",
        onClick = { onClaimOwner(fullName, ownerId, mobile, password, confirmPassword) },
      )
    }
  } else {
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
      GlowingInputField(
        value = identifier,
        onValueChange = { identifier = it },
        label = strings.ownerIdentifierLabel,
        placeholder = strings.ownerIdentifierHint,
        leadingIcon = Icons.Filled.Key,
        accentColor = OwnerAmber,
        testTag = "owner_id_input",
      )
      GlowingInputField(
        value = password,
        onValueChange = { password = it },
        label = strings.passwordLabel,
        placeholder = "••••••••",
        leadingIcon = Icons.Filled.Lock,
        accentColor = OwnerAmber,
        isPassword = true,
        testTag = "owner_password_input",
      )
      Spacer(modifier = Modifier.height(2.dp))
      if (isBusy) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = OwnerAmber, modifier = Modifier.size(32.dp))
        }
      } else {
        GradientActionButton(
          text = strings.ownerLoginBtn,
          icon = Icons.Filled.Key,
          gradientColors = listOf(OwnerAmber, OwnerOrange),
          testTag = "owner_login_submit",
          onClick = { onSignIn(identifier, password) },
        )
      }
      NoticeInfoCard(
        title = strings.ownerNoticeTitle,
        body = strings.ownerNoticeBody,
        accentColor = OwnerAmber,
      )
    }
  }
}

@Composable
private fun NoticeInfoCard(
  title: String,
  body: String,
  accentColor: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = NoticeSurface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }
  }
}

@Composable
private fun SecurityFooterBadge(strings: AppStrings) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.VerifiedUser,
        contentDescription = null,
        tint = EmeraldBright,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = strings.securityBadgeTitle,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = TextPrimary,
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = strings.securityBadgeSubtitle,
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted,
      textAlign = TextAlign.Center,
    )
  }
}

private fun copyToClipboard(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("FF India Member ID", text))
}
