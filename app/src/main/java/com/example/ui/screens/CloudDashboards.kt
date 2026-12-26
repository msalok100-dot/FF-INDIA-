package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CloudAnnouncementUi
import com.example.data.CloudMemberProfile
import com.example.data.CloudRoomMatchUi
import com.example.data.CloudRoomSecretsDoc
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.example.data.NoticeAudience
import com.example.i18n.AppStrings
import com.example.ui.BannerFeedback
import com.example.ui.CloudUiState
import com.example.ui.components.BrandEmblem
import com.example.ui.components.CreateRoomDialog
import com.example.ui.components.EditRoomCredsDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.components.PostNoticeDialog
import com.example.ui.components.RolePill
import com.example.ui.components.StatusPill
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanTintContainer
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRose
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.InputSurface
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.OwnerAmber
import com.example.ui.theme.OwnerTintContainer
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold
import com.example.ui.theme.VipTintContainer

private enum class CloudMemberTab { HOME, ROOMS, NOTICES, PROFILE }
private enum class CloudOwnerTab { OVERVIEW, MEMBERS, ROOMS, NOTICES, SETTINGS }
private enum class CloudMemberFilter { ALL, PENDING, APPROVED, VIP, SUSPENDED }

@Composable
fun CloudMemberDashboard(
  member: CloudMemberProfile,
  matchesState: CloudUiState<List<CloudRoomMatchUi>>,
  announcementsState: CloudUiState<List<CloudAnnouncementUi>>,
  revealedSecrets: Map<String, CloudRoomSecretsDoc>,
  languageCode: String,
  feedback: BannerFeedback?,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onDismissFeedback: () -> Unit,
  onJoinOrLeaveMatch: (CloudRoomMatchUi) -> Unit,
  onRevealSecrets: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(CloudMemberTab.HOME) }
  BackHandler(enabled = currentTab != CloudMemberTab.HOME) { currentTab = CloudMemberTab.HOME }

  val isVip = member.role == MemberRole.VIP
  val accentColor = if (isVip) VipGold else CyanGlow
  val context = LocalContext.current
  val matches = (matchesState as? CloudUiState.Success)?.data ?: emptyList()
  val announcements = (announcementsState as? CloudUiState.Success)?.data ?: emptyList()

  val navItems = listOf(
    Triple(CloudMemberTab.HOME, strings.navHome, Icons.Filled.Home to Icons.Outlined.Home),
    Triple(CloudMemberTab.ROOMS, strings.navRooms, Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
    Triple(CloudMemberTab.NOTICES, strings.navNotices, Icons.Filled.Campaign to Icons.Outlined.Campaign),
    Triple(CloudMemberTab.PROFILE, strings.navProfile, Icons.Filled.Person to Icons.Outlined.Person),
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
                icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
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
      },
    ) { padding ->
      Row(modifier = Modifier.fillMaxSize().padding(padding)) {
        if (isExpanded) {
          NavigationRail(
            containerColor = MidnightCard,
            modifier = Modifier.fillMaxHeight(),
            header = { BrandEmblem(44.dp, 12.dp, Modifier.padding(top = 12.dp)) },
          ) {
            Spacer(modifier = Modifier.height(16.dp))
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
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
        Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
          Column(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).padding(horizontal = 16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isExpanded) {
                  BrandEmblem(38.dp, 10.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                }
                Column {
                  Text("${strings.welcomeBack}, ${member.ign}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(member.memberId, style = MaterialTheme.typography.bodySmall, color = accentColor)
                }
              }
              RolePill(role = member.role, strings = strings)
            }
            feedback?.let {
              FeedbackBanner(it, strings, onDismissFeedback, modifier = Modifier.padding(bottom = 10.dp))
            }
            when (currentTab) {
              CloudMemberTab.HOME -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MidnightCard,
                    border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.55f)),
                  ) {
                    Box {
                      Image(
                        painter = painterResource(id = R.drawable.ff_arena_banner_1798282319558),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().clip(RoundedCornerShape(22.dp)),
                      )
                      Box(
                        modifier = Modifier.matchParentSize().background(
                          Brush.horizontalGradient(listOf(MidnightCard.copy(alpha = 0.94f), MidnightCard.copy(alpha = 0.72f), Color.Transparent))
                        )
                      )
                      Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                          Text(strings.digitalPassTitle, style = MaterialTheme.typography.labelLarge, color = accentColor)
                          StatusPill(status = member.status, strings = strings)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(member.displayName, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text("IGN: ${member.ign}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(member.memberId, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accentColor)
                            IconButton(onClick = {
                              val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                              cb?.setPrimaryClip(ClipData.newPlainText("Member ID", member.memberId))
                            }) {
                              Icon(Icons.Filled.ContentCopy, contentDescription = strings.copyId, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                          }
                          Text("UID: ${member.ffUid}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        }
                      }
                    }
                  }
                }
                item {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CloudMiniStat(strings.activeMatchesLabel, matches.size.toString(), Icons.Filled.SportsEsports, accentColor, Modifier.weight(1f))
                    CloudMiniStat(strings.guildNoticesLabel, announcements.size.toString(), Icons.Filled.Campaign, EmeraldBright, Modifier.weight(1f))
                  }
                }
                if (announcements.isNotEmpty()) {
                  item { CloudNoticeCard(announcements.first(), strings) }
                } else {
                  item { EmptyStateCard(Icons.Filled.Campaign, strings.emptyNoticesTitle, strings.emptyNoticesBody, accentColor) }
                }
                if (matches.isNotEmpty()) {
                  items(matches.take(2), key = { it.id }) { m ->
                    CloudMemberRoomCard(m, revealedSecrets[m.id], accentColor, strings, { onJoinOrLeaveMatch(m) }, { onRevealSecrets(m.id) })
                  }
                } else {
                  item { EmptyStateCard(Icons.Filled.SportsEsports, strings.emptyRoomsTitle, strings.emptyRoomsBody, accentColor) }
                }
              }
              CloudMemberTab.ROOMS -> when (matchesState) {
                is CloudUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = accentColor) }
                is CloudUiState.Error -> EmptyStateCard(Icons.Filled.SportsEsports, strings.errorGeneric, matchesState.message, DangerRose)
                is CloudUiState.Success -> if (matches.isEmpty()) {
                  EmptyStateCard(Icons.Filled.SportsEsports, strings.emptyRoomsTitle, strings.emptyRoomsBody, accentColor)
                } else {
                  LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(matches, key = { it.id }) { m ->
                      CloudMemberRoomCard(m, revealedSecrets[m.id], accentColor, strings, { onJoinOrLeaveMatch(m) }, { onRevealSecrets(m.id) })
                    }
                  }
                }
              }
              CloudMemberTab.NOTICES -> when (announcementsState) {
                is CloudUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = accentColor) }
                is CloudUiState.Error -> EmptyStateCard(Icons.Filled.Campaign, strings.errorGeneric, announcementsState.message, DangerRose)
                is CloudUiState.Success -> if (announcements.isEmpty()) {
                  EmptyStateCard(Icons.Filled.Campaign, strings.emptyNoticesTitle, strings.emptyNoticesBody, accentColor)
                } else {
                  LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(announcements, key = { it.id }) { n -> CloudNoticeCard(n, strings) }
                  }
                }
              }
              CloudMemberTab.PROFILE -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                  Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MidnightCard, border = BorderStroke(1.dp, SubtleBorder)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(member.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                      Text("${strings.memberIdLabel}: ${member.memberId}", color = accentColor)
                      Text("IGN: ${member.ign} · UID: ${member.ffUid}", color = TextSecondary)
                      Text(member.email, color = TextMuted)
                      Spacer(Modifier.height(4.dp))
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RolePill(member.role, strings)
                        StatusPill(member.status, strings)
                      }
                    }
                  }
                }
                item {
                  Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MidnightCard, border = BorderStroke(1.dp, SubtleBorder)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                      Text(strings.languageTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                      LanguageSelectorPill(languageCode, onLanguageChange)
                    }
                  }
                }
                item {
                  Button(onClick = onSignOut, colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = TextPrimary), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CloudOwnerDashboard(
  owner: CloudMemberProfile,
  membersState: CloudUiState<List<CloudMemberProfile>>,
  matchesState: CloudUiState<List<CloudRoomMatchUi>>,
  announcementsState: CloudUiState<List<CloudAnnouncementUi>>,
  revealedSecrets: Map<String, CloudRoomSecretsDoc>,
  languageCode: String,
  feedback: BannerFeedback?,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onDismissFeedback: () -> Unit,
  onUpdateMember: (String, MemberStatus, MemberRole) -> Unit,
  onDeleteMember: (String) -> Unit,
  onCreateMatch: (String, String, String, String, String, Int, Boolean, String, String, () -> Unit) -> Unit,
  onRevealSecrets: (String) -> Unit,
  onToggleMatchCreds: (String, Boolean) -> Unit,
  onUpdateRoomSecrets: (String, String, String, () -> Unit) -> Unit,
  onDeleteMatch: (String) -> Unit,
  onPostNotice: (String, String, Boolean, Boolean, () -> Unit) -> Unit,
  onDeleteNotice: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(CloudOwnerTab.OVERVIEW) }
  var showCreateRoom by remember { mutableStateOf(false) }
  var showPostNotice by remember { mutableStateOf(false) }
  var editRoomTarget by remember { mutableStateOf<CloudRoomMatchUi?>(null) }

  BackHandler(enabled = currentTab != CloudOwnerTab.OVERVIEW) { currentTab = CloudOwnerTab.OVERVIEW }

  val allMembers = (membersState as? CloudUiState.Success)?.data ?: emptyList()
  val nonOwners = remember(allMembers) { allMembers.filter { it.role != MemberRole.OWNER } }
  val pending = remember(nonOwners) { nonOwners.filter { it.status == MemberStatus.PENDING } }
  val vipCount = remember(nonOwners) { nonOwners.count { it.role == MemberRole.VIP && it.status == MemberStatus.APPROVED } }
  val matches = (matchesState as? CloudUiState.Success)?.data ?: emptyList()
  val announcements = (announcementsState as? CloudUiState.Success)?.data ?: emptyList()

  val navItems = listOf(
    Triple(CloudOwnerTab.OVERVIEW, strings.navOverview, Icons.Filled.Dashboard to Icons.Outlined.Dashboard),
    Triple(CloudOwnerTab.MEMBERS, strings.navMembers, Icons.Filled.Group to Icons.Outlined.Group),
    Triple(CloudOwnerTab.ROOMS, strings.navRooms, Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
    Triple(CloudOwnerTab.NOTICES, strings.navNotices, Icons.Filled.Campaign to Icons.Outlined.Campaign),
    Triple(CloudOwnerTab.SETTINGS, strings.navSettings, Icons.Filled.Settings to Icons.Outlined.Settings),
  )

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(AbyssNavy)) {
    val isExpanded = maxWidth >= 600.dp
    Scaffold(
      containerColor = AbyssNavy,
      contentWindowInsets = WindowInsets.safeDrawing,
      floatingActionButton = {
        when (currentTab) {
          CloudOwnerTab.ROOMS -> FloatingActionButton(onClick = { showCreateRoom = true }, containerColor = OwnerAmber, contentColor = TextOnAccent) {
            Icon(Icons.Filled.Add, contentDescription = strings.hostRoomBtn)
          }
          CloudOwnerTab.NOTICES -> FloatingActionButton(onClick = { showPostNotice = true }, containerColor = EmeraldBright, contentColor = TextOnAccent) {
            Icon(Icons.Filled.Campaign, contentDescription = strings.postNoticeBtn)
          }
          else -> Unit
        }
      },
      bottomBar = {
        if (!isExpanded) {
          NavigationBar(containerColor = MidnightCard, tonalElevation = 0.dp) {
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = TextOnAccent,
                  selectedTextColor = OwnerAmber,
                  indicatorColor = OwnerAmber,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
              )
            }
          }
        }
      },
    ) { padding ->
      Row(modifier = Modifier.fillMaxSize().padding(padding)) {
        if (isExpanded) {
          NavigationRail(
            containerColor = MidnightCard,
            modifier = Modifier.fillMaxHeight(),
            header = { BrandEmblem(44.dp, 12.dp, Modifier.padding(top = 12.dp)) },
          ) {
            Spacer(modifier = Modifier.height(16.dp))
            navItems.forEach { (tab, label, icons) ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = TextOnAccent,
                  selectedTextColor = OwnerAmber,
                  indicatorColor = OwnerAmber,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
              )
            }
          }
        }
        Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
          Column(modifier = Modifier.fillMaxSize().widthIn(max = 820.dp).padding(horizontal = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isExpanded) {
                  BrandEmblem(38.dp, 10.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                }
                Column {
                  Text("${strings.brandTitle} · ${owner.displayName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(owner.memberId, style = MaterialTheme.typography.bodySmall, color = OwnerAmber)
                }
              }
              RolePill(MemberRole.OWNER, strings)
            }
            feedback?.let { FeedbackBanner(it, strings, onDismissFeedback, modifier = Modifier.padding(bottom = 10.dp)) }

            when (currentTab) {
              CloudOwnerTab.OVERVIEW -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CloudMiniStat(strings.pendingApprovalsLabel, pending.size.toString(), Icons.Filled.HourglassTop, OwnerAmber, Modifier.weight(1f))
                    CloudMiniStat(strings.totalMembersLabel, nonOwners.size.toString(), Icons.Filled.Group, CyanGlow, Modifier.weight(1f))
                  }
                  Spacer(Modifier.height(10.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CloudMiniStat(strings.vipMembersLabel, vipCount.toString(), Icons.Filled.WorkspacePremium, VipGold, Modifier.weight(1f))
                    CloudMiniStat(strings.activeMatchesLabel, matches.size.toString(), Icons.Filled.SportsEsports, EmeraldBright, Modifier.weight(1f))
                  }
                }
                item {
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { showCreateRoom = true }, colors = ButtonDefaults.buttonColors(OwnerAmber, TextOnAccent), modifier = Modifier.weight(1f).height(48.dp)) {
                      Text(strings.hostRoomBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Button(onClick = { showPostNotice = true }, colors = ButtonDefaults.buttonColors(EmeraldAction, TextPrimary), modifier = Modifier.weight(1f).height(48.dp)) {
                      Text(strings.postNoticeBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                  }
                }
                item {
                  Text(strings.pendingQueueTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                }
                if (pending.isEmpty()) {
                  item { EmptyStateCard(Icons.Filled.Check, strings.noPendingApprovals, strings.emptyMembersBody, EmeraldBright) }
                } else {
                  items(pending, key = { it.uid }) { m ->
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MidnightCard, border = BorderStroke(1.dp, OwnerAmber.copy(alpha = 0.45f))) {
                      Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${m.displayName} (${m.memberId})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text("IGN: ${m.ign} · UID: ${m.ffUid} · ${m.mobileNumber}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                          Button(onClick = { onUpdateMember(m.uid, MemberStatus.APPROVED, m.requestedTier) }, colors = ButtonDefaults.buttonColors(EmeraldAction, TextPrimary), modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(strings.approveBtn, fontWeight = FontWeight.Bold)
                          }
                          OutlinedButton(onClick = { onUpdateMember(m.uid, MemberStatus.REJECTED, m.role) }, border = BorderStroke(1.dp, DangerRose), modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(strings.rejectBtn, color = DangerRose, fontWeight = FontWeight.Bold)
                          }
                        }
                      }
                    }
                  }
                }
              }

              CloudOwnerTab.MEMBERS -> {
                var query by rememberSaveable { mutableStateOf("") }
                var filter by rememberSaveable { mutableStateOf(CloudMemberFilter.ALL) }
                val filtered = remember(nonOwners, query, filter) {
                  val q = query.trim().lowercase()
                  nonOwners.filter { m ->
                    val okF = when (filter) {
                      CloudMemberFilter.ALL -> true
                      CloudMemberFilter.PENDING -> m.status == MemberStatus.PENDING
                      CloudMemberFilter.APPROVED -> m.status == MemberStatus.APPROVED
                      CloudMemberFilter.VIP -> m.role == MemberRole.VIP
                      CloudMemberFilter.SUSPENDED -> m.status == MemberStatus.SUSPENDED || m.status == MemberStatus.REJECTED
                    }
                    val okQ = q.isEmpty() || m.displayName.lowercase().contains(q) || m.memberId.lowercase().contains(q) || m.ign.lowercase().contains(q) || m.mobileNumber.contains(q) || m.ffUid.contains(q)
                    okF && okQ
                  }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchMembersHint, color = TextMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = OwnerAmber) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = InputSurface, unfocusedContainerColor = InputSurface, focusedBorderColor = OwnerAmber, unfocusedBorderColor = SubtleBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth(),
                  )
                  Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                      CloudMemberFilter.ALL to strings.filterAll,
                      CloudMemberFilter.PENDING to strings.filterPending,
                      CloudMemberFilter.APPROVED to strings.filterApproved,
                      CloudMemberFilter.VIP to strings.filterVip,
                      CloudMemberFilter.SUSPENDED to strings.filterSuspended,
                    ).forEach { (f, lbl) ->
                      FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(lbl) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OwnerAmber, selectedLabelColor = TextOnAccent, containerColor = SlateSurface, labelColor = TextSecondary))
                    }
                  }
                  if (filtered.isEmpty()) {
                    EmptyStateCard(Icons.Filled.Group, strings.emptyMembersTitle, strings.emptyMembersBody, OwnerAmber)
                  } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 84.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                      items(filtered, key = { it.uid }) { m ->
                        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MidnightCard, border = BorderStroke(1.dp, if (m.role == MemberRole.VIP) VipGold.copy(alpha = 0.45f) else SubtleBorder)) {
                          Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                              Column(Modifier.weight(1f)) {
                                Text(m.displayName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("${m.memberId} · ${m.mobileNumber}", style = MaterialTheme.typography.bodySmall, color = CyanGlow)
                                Text("IGN: ${m.ign} · UID: ${m.ffUid}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                              }
                              Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                RolePill(m.role, strings)
                                StatusPill(m.status, strings)
                              }
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                              if (m.status == MemberStatus.PENDING) {
                                CloudChipAction(strings.approveBtn, Icons.Filled.Check, EmeraldAction, TextPrimary) { onUpdateMember(m.uid, MemberStatus.APPROVED, m.requestedTier) }
                                CloudChipAction(strings.rejectBtn, Icons.Filled.Close, DangerContainer, DangerRose) { onUpdateMember(m.uid, MemberStatus.REJECTED, m.role) }
                              }
                              if (m.status == MemberStatus.APPROVED) {
                                CloudChipAction(if (m.role == MemberRole.VIP) strings.makeNormalBtn else strings.makeVipBtn, Icons.Filled.WorkspacePremium, VipTintContainer, VipGold) {
                                  onUpdateMember(m.uid, m.status, if (m.role == MemberRole.VIP) MemberRole.NORMAL else MemberRole.VIP)
                                }
                              }
                              CloudChipAction(
                                if (m.status == MemberStatus.SUSPENDED) strings.reactivateBtn else strings.suspendBtn,
                                if (m.status == MemberStatus.SUSPENDED) Icons.Filled.Check else Icons.Filled.Block,
                                if (m.status == MemberStatus.SUSPENDED) EmeraldContainer else DangerContainer,
                                if (m.status == MemberStatus.SUSPENDED) EmeraldBright else DangerRose,
                              ) { onUpdateMember(m.uid, if (m.status == MemberStatus.SUSPENDED) MemberStatus.APPROVED else MemberStatus.SUSPENDED, m.role) }
                              IconButton(onClick = { onDeleteMember(m.uid) }) {
                                Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = DangerRose, modifier = Modifier.size(20.dp))
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }

              CloudOwnerTab.ROOMS -> if (matches.isEmpty()) {
                EmptyStateCard(Icons.Filled.SportsEsports, strings.emptyRoomsTitle, strings.emptyRoomsBody, OwnerAmber)
              } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 84.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  items(matches, key = { it.id }) { m ->
                    LaunchedEffect(m.id) { onRevealSecrets(m.id) }
                    val sec = revealedSecrets[m.id]
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MidnightCard, border = BorderStroke(1.dp, if (m.vipOnly) VipGold.copy(alpha = 0.5f) else SubtleBorder)) {
                      Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                          Column(Modifier.weight(1f)) {
                            Text(m.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text("${m.mapName} · ${m.mode} · ${m.scheduleText}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("${strings.slotsLabel}: ${m.joinedCount}/${m.maxSlots} · ${m.prizeLabel}", style = MaterialTheme.typography.bodySmall, color = OwnerAmber)
                          }
                          if (m.vipOnly) RolePill(MemberRole.VIP, strings)
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = InputSurface, border = BorderStroke(1.dp, SubtleBorder)) {
                          Text(
                            text = "${strings.roomIdLabel}: ${sec?.roomId?.ifBlank { "-" } ?: "..."}  ·  ${strings.roomPassLabel}: ${sec?.roomPassword?.ifBlank { "-" } ?: "..."}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (m.credentialsUnlocked) EmeraldBright else TextSecondary,
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                          )
                        }
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                          CloudChipAction(
                            if (m.credentialsUnlocked) strings.lockCredsBtn else strings.unlockCredsBtn,
                            if (m.credentialsUnlocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            if (m.credentialsUnlocked) SlateSurface else EmeraldContainer,
                            if (m.credentialsUnlocked) TextPrimary else EmeraldBright,
                          ) { onToggleMatchCreds(m.id, !m.credentialsUnlocked) }
                          CloudChipAction(strings.editCredsBtn, Icons.Filled.Edit, CyanTintContainer, CyanGlow) { editRoomTarget = m }
                          IconButton(onClick = { onDeleteMatch(m.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = DangerRose, modifier = Modifier.size(20.dp))
                          }
                        }
                      }
                    }
                  }
                }
              }

              CloudOwnerTab.NOTICES -> if (announcements.isEmpty()) {
                EmptyStateCard(Icons.Filled.Campaign, strings.emptyNoticesTitle, strings.emptyNoticesBody, EmeraldBright)
              } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 84.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  items(announcements, key = { it.id }) { n ->
                    CloudNoticeCard(n, strings, trailing = {
                      IconButton(onClick = { onDeleteNotice(n.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = DangerRose, modifier = Modifier.size(20.dp))
                      }
                    })
                  }
                }
              }

              CloudOwnerTab.SETTINGS -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                  Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MidnightCard, border = BorderStroke(1.dp, OwnerAmber.copy(alpha = 0.45f))) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(owner.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                      Text(owner.memberId, color = OwnerAmber)
                      Text(owner.email, color = TextSecondary)
                    }
                  }
                }
                item {
                  Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MidnightCard, border = BorderStroke(1.dp, SubtleBorder)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                      Text(strings.languageTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                      LanguageSelectorPill(languageCode, onLanguageChange)
                    }
                  }
                }
                item {
                  Button(onClick = onSignOut, colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = TextPrimary), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateRoom) {
    CreateRoomDialog(strings, { showCreateRoom = false }) { t, map, mode, sched, prize, slots, vip, rId, rPass ->
      onCreateMatch(t, map, mode, sched, prize, slots, vip, rId, rPass) { showCreateRoom = false }
    }
  }
  if (showPostNotice) {
    PostNoticeDialog(strings, { showPostNotice = false }) { t, b, vip, pin ->
      onPostNotice(t, b, vip, pin) { showPostNotice = false }
    }
  }
  editRoomTarget?.let { target ->
    val current = revealedSecrets[target.id]
    EditRoomCredsDialog(current?.roomId ?: "", current?.roomPassword ?: "", strings, { editRoomTarget = null }) { rId, rPass ->
      onUpdateRoomSecrets(target.id, rId, rPass) { editRoomTarget = null }
    }
  }
}

@Composable
private fun CloudMemberRoomCard(
  match: CloudRoomMatchUi,
  secrets: CloudRoomSecretsDoc?,
  accentColor: Color,
  strings: AppStrings,
  onJoinOrLeave: () -> Unit,
  onRevealSecrets: () -> Unit,
) {
  val cardAccent = if (match.vipOnly) VipGold else accentColor
  val isFull = match.joinedCount >= match.maxSlots && !match.joinedByMe
  val progress = (match.joinedCount.toFloat() / match.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

  Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MidnightCard, border = BorderStroke(1.dp, if (match.vipOnly) VipGold.copy(alpha = 0.5f) else SubtleBorder)) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(match.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, modifier = Modifier.weight(1f))
        if (match.vipOnly) RolePill(MemberRole.VIP, strings)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        CloudMeta(Icons.Filled.Map, match.mapName)
        CloudMeta(Icons.Filled.SportsEsports, match.mode)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        CloudMeta(Icons.Filled.Schedule, match.scheduleText)
        CloudMeta(Icons.Filled.EmojiEvents, match.prizeLabel, VipGold)
      }
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(strings.slotsLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
          Text("${match.joinedCount} / ${match.maxSlots}", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
        }
        LinearProgressIndicator(progress = { progress }, color = cardAccent, trackColor = SlateSurface, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)))
      }
      if (match.joinedByMe) {
        LaunchedEffect(match.id, match.credentialsUnlocked) {
          if (match.credentialsUnlocked && secrets == null) onRevealSecrets()
        }
        Surface(shape = RoundedCornerShape(12.dp), color = if (match.credentialsUnlocked) EmeraldContainer else SlateSurface, border = BorderStroke(1.dp, if (match.credentialsUnlocked) EmeraldBright.copy(alpha = 0.5f) else SubtleBorder)) {
          Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (match.credentialsUnlocked) Icons.Filled.Key else Icons.Filled.Lock, contentDescription = null, tint = if (match.credentialsUnlocked) EmeraldBright else TextMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            if (match.credentialsUnlocked && secrets != null) {
              Text("${strings.roomIdLabel}: ${secrets.roomId}  ·  ${strings.roomPassLabel}: ${secrets.roomPassword}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldBright)
            } else {
              Text(strings.credsLockedHint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
          }
        }
      }
      Button(
        onClick = onJoinOrLeave,
        enabled = !isFull,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (match.joinedByMe) SlateSurface else cardAccent, contentColor = if (match.joinedByMe) TextPrimary else TextOnAccent),
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text(when { match.joinedByMe -> strings.leaveMatch; isFull -> strings.matchFull; else -> strings.joinMatch }, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun CloudNoticeCard(
  item: CloudAnnouncementUi,
  strings: AppStrings,
  trailing: (@Composable () -> Unit)? = null,
) {
  val isVipOnly = item.audience == NoticeAudience.VIP_ONLY
  Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MidnightCard, border = BorderStroke(1.dp, if (isVipOnly) VipGold.copy(alpha = 0.45f) else if (item.pinned) CyanGlow.copy(alpha = 0.4f) else SubtleBorder)) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          if (item.pinned) Icon(Icons.Filled.PushPin, contentDescription = strings.pinnedTag, tint = CyanGlow, modifier = Modifier.size(16.dp))
          Surface(shape = RoundedCornerShape(20.dp), color = if (isVipOnly) VipTintContainer else CyanTintContainer) {
            Text(if (isVipOnly) strings.vipNoticeTag else strings.allMembersTag, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isVipOnly) VipGold else CyanGlow, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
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
private fun CloudMiniStat(label: String, value: String, icon: ImageVector, accent: Color, modifier: Modifier = Modifier) {
  Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = MidnightCard, border = BorderStroke(1.dp, SubtleBorder)) {
    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
      Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
      }
      Spacer(Modifier.width(10.dp))
      Column {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
private fun CloudMeta(icon: ImageVector, text: String, tint: Color = TextSecondary) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    Spacer(Modifier.width(4.dp))
    Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
private fun CloudChipAction(text: String, icon: ImageVector, bg: Color, fg: Color, onClick: () -> Unit) {
  Surface(onClick = onClick, shape = RoundedCornerShape(10.dp), color = bg, border = BorderStroke(1.dp, fg.copy(alpha = 0.4f))) {
    Row(Modifier.padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
      Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg, maxLines = 1)
    }
  }
}
