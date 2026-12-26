package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnnouncementUi
import com.example.data.MemberProfile
import com.example.data.MemberRole
import com.example.data.NoticeAudience
import com.example.data.RoomMatchUi
import com.example.i18n.AppStrings
import com.example.ui.BannerFeedback
import com.example.ui.components.BrandEmblem
import com.example.ui.components.ChangePasswordDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.components.RolePill
import com.example.ui.components.StatusPill
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanTintContainer
import com.example.ui.theme.DangerRose
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipTintContainer

private enum class MemberTab { HOME, ROOMS, NOTICES, PROFILE }

@Composable
fun MemberDashboardScreen(
  member: MemberProfile,
  matches: List<RoomMatchUi>,
  announcements: List<AnnouncementUi>,
  languageCode: String,
  feedback: BannerFeedback?,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onDismissFeedback: () -> Unit,
  onJoinOrLeaveMatch: (RoomMatchUi) -> Unit,
  onChangePassword: (current: String, newPass: String, confirm: String, onDone: () -> Unit) -> Unit,
  onSignOut: () -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(MemberTab.HOME) }
  var showPasswordDialog by remember { mutableStateOf(false) }

  BackHandler(enabled = currentTab != MemberTab.HOME) {
    currentTab = MemberTab.HOME
  }

  val isVip = member.role == MemberRole.VIP
  val accentColor = if (isVip) VipGold else CyanGlow
  val accentContainer = if (isVip) VipTintContainer else CyanTintContainer
  val context = LocalContext.current

  val navItems = listOf(
    Triple(MemberTab.HOME, strings.navHome, Icons.Filled.Home to Icons.Outlined.Home),
    Triple(MemberTab.ROOMS, strings.navRooms, Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
    Triple(MemberTab.NOTICES, strings.navNotices, Icons.Filled.Campaign to Icons.Outlined.Campaign),
    Triple(MemberTab.PROFILE, strings.navProfile, Icons.Filled.Person to Icons.Outlined.Person),
  )

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(AbyssNavy)) {
    val isExpanded = maxWidth >= 600.dp

    Scaffold(
      containerColor = AbyssNavy,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!isExpanded) {
          NavigationBar(containerColor = MidnightCard, tonalElevation = 0.dp) {
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) icons.first else icons.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = TextOnAccent,
                  selectedTextColor = accentColor,
                  indicatorColor = accentColor,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
                modifier = Modifier.testTag("member_nav_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isExpanded) {
          NavigationRail(
            containerColor = MidnightCard,
            modifier = Modifier.fillMaxHeight(),
            header = {
              BrandEmblem(size = 44.dp, cornerRadius = 12.dp, modifier = Modifier.padding(top = 12.dp))
            },
          ) {
            Spacer(modifier = Modifier.height(16.dp))
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(if (selected) icons.first else icons.second, contentDescription = label)
                },
                label = { Text(label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = TextOnAccent,
                  selectedTextColor = accentColor,
                  indicatorColor = accentColor,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
              )
            }
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 760.dp)
              .padding(horizontal = 16.dp),
          ) {
            // Top bar
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isExpanded) {
                  BrandEmblem(size = 38.dp, cornerRadius = 10.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                }
                Column {
                  Text(
                    text = "${strings.welcomeBack}, ${member.ign}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = member.memberId,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                  )
                }
              }
              RolePill(role = member.role, strings = strings)
            }

            if (feedback != null) {
              FeedbackBanner(
                feedback = feedback,
                strings = strings,
                onDismiss = onDismissFeedback,
                modifier = Modifier.padding(bottom = 10.dp),
              )
            }

            when (currentTab) {
              MemberTab.HOME -> MemberHomeTab(
                member = member,
                matches = matches,
                announcements = announcements,
                accentColor = accentColor,
                accentContainer = accentContainer,
                strings = strings,
                onCopyId = {
                  val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  cb?.setPrimaryClip(ClipData.newPlainText("Member ID", member.memberId))
                },
                onViewRooms = { currentTab = MemberTab.ROOMS },
                onViewNotices = { currentTab = MemberTab.NOTICES },
                onJoinOrLeaveMatch = onJoinOrLeaveMatch,
              )

              MemberTab.ROOMS -> MemberRoomsTab(
                matches = matches,
                accentColor = accentColor,
                strings = strings,
                onJoinOrLeaveMatch = onJoinOrLeaveMatch,
              )

              MemberTab.NOTICES -> MemberNoticesTab(
                announcements = announcements,
                accentColor = accentColor,
                strings = strings,
              )

              MemberTab.PROFILE -> MemberProfileTab(
                member = member,
                languageCode = languageCode,
                accentColor = accentColor,
                strings = strings,
                onLanguageChange = onLanguageChange,
                onChangePasswordClick = { showPasswordDialog = true },
                onSignOut = onSignOut,
              )
            }
          }
        }
      }
    }
  }

  if (showPasswordDialog) {
    ChangePasswordDialog(
      strings = strings,
      accentColor = accentColor,
      onDismiss = { showPasswordDialog = false },
      onSave = { current, newPass, confirm ->
        onChangePassword(current, newPass, confirm) {
          showPasswordDialog = false
        }
      },
    )
  }
}

@Composable
private fun MemberHomeTab(
  member: MemberProfile,
  matches: List<RoomMatchUi>,
  announcements: List<AnnouncementUi>,
  accentColor: Color,
  accentContainer: Color,
  strings: AppStrings,
  onCopyId: () -> Unit,
  onViewRooms: () -> Unit,
  onViewNotices: () -> Unit,
  onJoinOrLeaveMatch: (RoomMatchUi) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero Digital Pass Card with generated arena banner art
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MidnightCard,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.55f)),
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(id = R.drawable.ff_arena_banner_1798282319558),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .matchParentSize()
              .clip(RoundedCornerShape(22.dp)),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.horizontalGradient(
                  listOf(
                    MidnightCard.copy(alpha = 0.94f),
                    MidnightCard.copy(alpha = 0.72f),
                    Color.Transparent,
                  )
                )
              )
          )
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (member.role == MemberRole.VIP) {
                  Icon(
                    Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = VipGold,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                  text = strings.digitalPassTitle,
                  style = MaterialTheme.typography.labelLarge,
                  color = accentColor,
                )
              }
              StatusPill(status = member.status, strings = strings)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = member.fullName,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = TextPrimary,
            )
            Text(
              text = "IGN: ${member.ign}",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(strings.memberIdLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = member.memberId,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                  )
                  IconButton(onClick = onCopyId) {
                    Icon(
                      imageVector = Icons.Filled.ContentCopy,
                      contentDescription = strings.copyId,
                      tint = TextSecondary,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(strings.uidLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                  text = member.ffUid,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = TextPrimary,
                )
              }
            }
          }
        }
      }
    }

    // Quick Stats Row
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        StatChipCard(
          label = strings.activeMatchesLabel,
          value = matches.size.toString(),
          icon = Icons.Filled.SportsEsports,
          accentColor = accentColor,
          containerColor = accentContainer,
          modifier = Modifier.weight(1f),
        )
        StatChipCard(
          label = strings.guildNoticesLabel,
          value = announcements.size.toString(),
          icon = Icons.Filled.Campaign,
          accentColor = EmeraldBright,
          containerColor = EmeraldContainer,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Latest Notice
    item {
      SectionHeader(title = strings.latestNoticeHeader, actionLabel = strings.viewAll, onAction = onViewNotices, accentColor = accentColor)
    }
    if (announcements.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.Campaign,
          title = strings.emptyNoticesTitle,
          subtitle = strings.emptyNoticesBody,
          accentColor = accentColor,
        )
      }
    } else {
      item {
        AnnouncementCard(item = announcements.first(), strings = strings)
      }
    }

    // Upcoming Rooms preview
    item {
      SectionHeader(title = strings.upcomingRoomsHeader, actionLabel = strings.viewAll, onAction = onViewRooms, accentColor = accentColor)
    }
    if (matches.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.SportsEsports,
          title = strings.emptyRoomsTitle,
          subtitle = strings.emptyRoomsBody,
          accentColor = accentColor,
        )
      }
    } else {
      items(matches.take(2), key = { it.id }) { match ->
        MemberRoomCard(
          match = match,
          accentColor = accentColor,
          strings = strings,
          onJoinOrLeave = { onJoinOrLeaveMatch(match) },
        )
      }
    }
  }
}

@Composable
private fun MemberRoomsTab(
  matches: List<RoomMatchUi>,
  accentColor: Color,
  strings: AppStrings,
  onJoinOrLeaveMatch: (RoomMatchUi) -> Unit,
) {
  if (matches.isEmpty()) {
    EmptyStateCard(
      icon = Icons.Filled.SportsEsports,
      title = strings.emptyRoomsTitle,
      subtitle = strings.emptyRoomsBody,
      accentColor = accentColor,
      modifier = Modifier.padding(top = 12.dp),
    )
    return
  }
  LazyColumn(
    contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(matches, key = { it.id }) { match ->
      MemberRoomCard(
        match = match,
        accentColor = accentColor,
        strings = strings,
        onJoinOrLeave = { onJoinOrLeaveMatch(match) },
      )
    }
  }
}

@Composable
private fun MemberNoticesTab(
  announcements: List<AnnouncementUi>,
  accentColor: Color,
  strings: AppStrings,
) {
  if (announcements.isEmpty()) {
    EmptyStateCard(
      icon = Icons.Filled.Campaign,
      title = strings.emptyNoticesTitle,
      subtitle = strings.emptyNoticesBody,
      accentColor = accentColor,
      modifier = Modifier.padding(top = 12.dp),
    )
    return
  }
  LazyColumn(
    contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(announcements, key = { it.id }) { notice ->
      AnnouncementCard(item = notice, strings = strings)
    }
  }
}

@Composable
private fun MemberProfileTab(
  member: MemberProfile,
  languageCode: String,
  accentColor: Color,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onChangePasswordClick: () -> Unit,
  onSignOut: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, SubtleBorder),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(member.fullName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
          Text("${strings.memberIdLabel}: ${member.memberId}", style = MaterialTheme.typography.bodyMedium, color = accentColor)
          Text("${strings.uidLabel}: ${member.ffUid}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
          Text("IGN: ${member.ign}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
          Text("Mobile: ${member.mobileNumber}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
          Spacer(modifier = Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RolePill(role = member.role, strings = strings)
            StatusPill(status = member.status, strings = strings)
          }
        }
      }
    }
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, SubtleBorder),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(strings.languageTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
          LanguageSelectorPill(selectedCode = languageCode, onSelect = onLanguageChange)
        }
      }
    }
    item {
      OutlinedButton(
        onClick = onChangePasswordClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("member_change_password_button"),
      ) {
        Icon(Icons.Filled.Key, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.changePasswordTitle, color = accentColor, fontWeight = FontWeight.Bold)
      }
    }
    item {
      Button(
        onClick = onSignOut,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = TextPrimary),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("member_sign_out_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun MemberRoomCard(
  match: RoomMatchUi,
  accentColor: Color,
  strings: AppStrings,
  onJoinOrLeave: () -> Unit,
) {
  val cardAccent = if (match.vipOnly) VipGold else accentColor
  val isFull = match.joinedCount >= match.maxSlots && !match.isJoinedByMe
  val progress = if (match.maxSlots > 0) (match.joinedCount.toFloat() / match.maxSlots).coerceIn(0f, 1f) else 0f

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, if (match.vipOnly) VipGold.copy(alpha = 0.5f) else SubtleBorder),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = match.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = TextPrimary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (match.vipOnly) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = VipTintContainer,
            border = BorderStroke(1.dp, VipGold.copy(alpha = 0.55f)),
          ) {
            Text(
              text = strings.vipOnlyTag,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = VipGold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        MetaItem(icon = Icons.Filled.Map, text = match.mapName)
        MetaItem(icon = Icons.Filled.SportsEsports, text = match.mode)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        MetaItem(icon = Icons.Filled.Schedule, text = match.scheduleText)
        MetaItem(icon = Icons.Filled.EmojiEvents, text = match.prizeLabel, tint = VipGold)
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(strings.slotsLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
          Text("${match.joinedCount} / ${match.maxSlots}", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
        }
        LinearProgressIndicator(
          progress = { progress },
          color = cardAccent,
          trackColor = SlateSurface,
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
        )
      }

      if (match.isJoinedByMe) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (match.credentialsUnlocked) EmeraldContainer else SlateSurface,
          border = BorderStroke(1.dp, if (match.credentialsUnlocked) EmeraldBright.copy(alpha = 0.5f) else SubtleBorder),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (match.credentialsUnlocked) Icons.Filled.Key else Icons.Filled.Lock,
              contentDescription = null,
              tint = if (match.credentialsUnlocked) EmeraldBright else TextMuted,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (match.credentialsUnlocked && match.roomId.isNotBlank()) {
              Text(
                text = "${strings.roomIdLabel}: ${match.roomId}  ·  ${strings.roomPassLabel}: ${match.roomPassword}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = EmeraldBright,
              )
            } else {
              Text(
                text = strings.credsLockedHint,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }
        }
      }

      Button(
        onClick = onJoinOrLeave,
        enabled = !isFull,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (match.isJoinedByMe) SlateSurface else cardAccent,
          contentColor = if (match.isJoinedByMe) TextPrimary else TextOnAccent,
        ),
        border = if (match.isJoinedByMe) BorderStroke(1.dp, SubtleBorder) else null,
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text(
          text = when {
            match.isJoinedByMe -> strings.leaveMatch
            isFull -> strings.matchFull
            else -> strings.joinMatch
          },
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun AnnouncementCard(
  item: AnnouncementUi,
  strings: AppStrings,
  trailing: (@Composable () -> Unit)? = null,
) {
  val isVipOnly = item.audience == NoticeAudience.VIP_ONLY
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, if (isVipOnly) VipGold.copy(alpha = 0.45f) else if (item.isPinned) CyanGlow.copy(alpha = 0.4f) else SubtleBorder),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          if (item.isPinned) {
            Icon(Icons.Filled.PushPin, contentDescription = strings.pinnedTag, tint = CyanGlow, modifier = Modifier.size(16.dp))
          }
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (isVipOnly) VipTintContainer else CyanTintContainer,
          ) {
            Text(
              text = if (isVipOnly) strings.vipNoticeTag else strings.allMembersTag,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isVipOnly) VipGold else CyanGlow,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
        trailing?.invoke()
      }
      Text(item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
      Text(item.body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
      Text("— ${item.authorName}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
  }
}

@Composable
private fun StatChipCard(
  label: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, SubtleBorder),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  actionLabel: String,
  accentColor: Color,
  onAction: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    TextButton(onClick = onAction) {
      Text(actionLabel, color = accentColor, fontWeight = FontWeight.SemiBold)
    }
  }
}

@Composable
private fun MetaItem(icon: ImageVector, text: String, tint: Color = TextSecondary) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(4.dp))
    Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}
