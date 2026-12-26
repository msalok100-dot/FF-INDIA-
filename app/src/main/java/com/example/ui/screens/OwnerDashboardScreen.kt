package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnnouncementUi
import com.example.data.MemberProfile
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.example.data.RoomMatchUi
import com.example.i18n.AppStrings
import com.example.ui.BannerFeedback
import com.example.ui.components.AddMemberDialog
import com.example.ui.components.BrandEmblem
import com.example.ui.components.ChangePasswordDialog
import com.example.ui.components.CreateRoomDialog
import com.example.ui.components.EditRoomCredsDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.LanguageSelectorPill
import com.example.ui.components.PostNoticeDialog
import com.example.ui.components.ResetMemberPasswordDialog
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

private enum class OwnerTab { OVERVIEW, MEMBERS, ROOMS, NOTICES, SETTINGS }
private enum class MemberFilter { ALL, PENDING, APPROVED, VIP, SUSPENDED }

@Composable
fun OwnerDashboardScreen(
  owner: MemberProfile,
  allMembers: List<MemberProfile>,
  matches: List<RoomMatchUi>,
  announcements: List<AnnouncementUi>,
  languageCode: String,
  feedback: BannerFeedback?,
  strings: AppStrings,
  onLanguageChange: (String) -> Unit,
  onDismissFeedback: () -> Unit,
  onAddMember: (String, String, String, String, MemberRole, String, () -> Unit) -> Unit,
  onUpdateMember: (Long, MemberStatus, MemberRole) -> Unit,
  onResetMemberPassword: (Long, String, () -> Unit) -> Unit,
  onDeleteMember: (Long) -> Unit,
  onCreateMatch: (String, String, String, String, String, Int, Boolean, String, String, () -> Unit) -> Unit,
  onToggleMatchCreds: (Long, Boolean) -> Unit,
  onUpdateMatchCreds: (Long, String, String, () -> Unit) -> Unit,
  onDeleteMatch: (Long) -> Unit,
  onPostNotice: (String, String, Boolean, Boolean, () -> Unit) -> Unit,
  onDeleteNotice: (Long) -> Unit,
  onChangePassword: (String, String, String, () -> Unit) -> Unit,
  onSignOut: () -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(OwnerTab.OVERVIEW) }
  var showAddMember by remember { mutableStateOf(false) }
  var showCreateRoom by remember { mutableStateOf(false) }
  var showPostNotice by remember { mutableStateOf(false) }
  var showChangePassword by remember { mutableStateOf(false) }
  var resetTarget by remember { mutableStateOf<MemberProfile?>(null) }
  var editRoomTarget by remember { mutableStateOf<RoomMatchUi?>(null) }

  BackHandler(enabled = currentTab != OwnerTab.OVERVIEW) {
    currentTab = OwnerTab.OVERVIEW
  }

  val nonOwners = remember(allMembers) { allMembers.filter { it.role != MemberRole.OWNER } }
  val pendingMembers = remember(nonOwners) { nonOwners.filter { it.status == MemberStatus.PENDING } }
  val vipCount = remember(nonOwners) { nonOwners.count { it.role == MemberRole.VIP && it.status == MemberStatus.APPROVED } }

  val navItems = listOf(
    Triple(OwnerTab.OVERVIEW, strings.navOverview, Icons.Filled.Dashboard to Icons.Outlined.Dashboard),
    Triple(OwnerTab.MEMBERS, strings.navMembers, Icons.Filled.Group to Icons.Outlined.Group),
    Triple(OwnerTab.ROOMS, strings.navRooms, Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
    Triple(OwnerTab.NOTICES, strings.navNotices, Icons.Filled.Campaign to Icons.Outlined.Campaign),
    Triple(OwnerTab.SETTINGS, strings.navSettings, Icons.Filled.Settings to Icons.Outlined.Settings),
  )

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(AbyssNavy)) {
    val isExpanded = maxWidth >= 600.dp

    Scaffold(
      containerColor = AbyssNavy,
      contentWindowInsets = WindowInsets.safeDrawing,
      floatingActionButton = {
        when (currentTab) {
          OwnerTab.MEMBERS -> FloatingActionButton(
            onClick = { showAddMember = true },
            containerColor = OwnerAmber,
            contentColor = TextOnAccent,
            modifier = Modifier.testTag("fab_add_member"),
          ) { Icon(Icons.Filled.PersonAdd, contentDescription = strings.addMemberBtn) }
          OwnerTab.ROOMS -> FloatingActionButton(
            onClick = { showCreateRoom = true },
            containerColor = OwnerAmber,
            contentColor = TextOnAccent,
            modifier = Modifier.testTag("fab_host_room"),
          ) { Icon(Icons.Filled.Add, contentDescription = strings.hostRoomBtn) }
          OwnerTab.NOTICES -> FloatingActionButton(
            onClick = { showPostNotice = true },
            containerColor = EmeraldBright,
            contentColor = TextOnAccent,
            modifier = Modifier.testTag("fab_post_notice"),
          ) { Icon(Icons.Filled.Campaign, contentDescription = strings.postNoticeBtn) }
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
                icon = {
                  Icon(if (selected) icons.first else icons.second, contentDescription = label)
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = TextOnAccent,
                  selectedTextColor = OwnerAmber,
                  indicatorColor = OwnerAmber,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
                modifier = Modifier.testTag("owner_nav_${tab.name.lowercase()}"),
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

        Column(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 820.dp)
              .padding(horizontal = 16.dp),
          ) {
            // Owner Header
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp),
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
                    text = "${strings.brandTitle} · ${owner.fullName}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(owner.memberId, style = MaterialTheme.typography.bodySmall, color = OwnerAmber)
                }
              }
              RolePill(role = MemberRole.OWNER, strings = strings)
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
              OwnerTab.OVERVIEW -> OwnerOverviewTab(
                pendingMembers = pendingMembers,
                totalMembersCount = nonOwners.size,
                vipCount = vipCount,
                roomsCount = matches.size,
                strings = strings,
                onOpenAddMember = { showAddMember = true },
                onOpenHostRoom = { showCreateRoom = true },
                onOpenPostNotice = { showPostNotice = true },
                onApprove = { m -> onUpdateMember(m.id, MemberStatus.APPROVED, m.requestedTier) },
                onReject = { m -> onUpdateMember(m.id, MemberStatus.REJECTED, m.role) },
                onViewAllMembers = { currentTab = OwnerTab.MEMBERS },
              )

              OwnerTab.MEMBERS -> OwnerMembersTab(
                members = nonOwners,
                strings = strings,
                onApprove = { m -> onUpdateMember(m.id, MemberStatus.APPROVED, m.requestedTier) },
                onReject = { m -> onUpdateMember(m.id, MemberStatus.REJECTED, m.role) },
                onToggleVip = { m ->
                  val newRole = if (m.role == MemberRole.VIP) MemberRole.NORMAL else MemberRole.VIP
                  onUpdateMember(m.id, m.status, newRole)
                },
                onToggleSuspend = { m ->
                  val newStatus = if (m.status == MemberStatus.SUSPENDED) MemberStatus.APPROVED else MemberStatus.SUSPENDED
                  onUpdateMember(m.id, newStatus, m.role)
                },
                onResetPassword = { resetTarget = it },
                onDelete = { onDeleteMember(it.id) },
              )

              OwnerTab.ROOMS -> OwnerRoomsTab(
                matches = matches,
                strings = strings,
                onToggleCreds = onToggleMatchCreds,
                onEditCreds = { editRoomTarget = it },
                onDeleteMatch = onDeleteMatch,
              )

              OwnerTab.NOTICES -> OwnerNoticesTab(
                announcements = announcements,
                strings = strings,
                onDelete = onDeleteNotice,
              )

              OwnerTab.SETTINGS -> OwnerSettingsTab(
                owner = owner,
                languageCode = languageCode,
                strings = strings,
                onLanguageChange = onLanguageChange,
                onChangePasswordClick = { showChangePassword = true },
                onSignOut = onSignOut,
              )
            }
          }
        }
      }
    }
  }

  if (showAddMember) {
    AddMemberDialog(
      strings = strings,
      onDismiss = { showAddMember = false },
      onAdd = { name, ign, uid, mobile, tier, pass ->
        onAddMember(name, ign, uid, mobile, tier, pass) { showAddMember = false }
      },
    )
  }

  if (showCreateRoom) {
    CreateRoomDialog(
      strings = strings,
      onDismiss = { showCreateRoom = false },
      onCreate = { title, map, mode, schedule, prize, slots, vipOnly, rId, rPass ->
        onCreateMatch(title, map, mode, schedule, prize, slots, vipOnly, rId, rPass) {
          showCreateRoom = false
        }
      },
    )
  }

  if (showPostNotice) {
    PostNoticeDialog(
      strings = strings,
      onDismiss = { showPostNotice = false },
      onPost = { title, body, vipOnly, pinned ->
        onPostNotice(title, body, vipOnly, pinned) { showPostNotice = false }
      },
    )
  }

  if (showChangePassword) {
    ChangePasswordDialog(
      strings = strings,
      accentColor = OwnerAmber,
      onDismiss = { showChangePassword = false },
      onSave = { current, newPass, confirm ->
        onChangePassword(current, newPass, confirm) { showChangePassword = false }
      },
    )
  }

  resetTarget?.let { target ->
    ResetMemberPasswordDialog(
      memberLabel = target.memberId,
      strings = strings,
      onDismiss = { resetTarget = null },
      onSave = { newPass ->
        onResetMemberPassword(target.id, newPass) { resetTarget = null }
      },
    )
  }

  editRoomTarget?.let { target ->
    EditRoomCredsDialog(
      initialRoomId = target.roomId,
      initialRoomPass = target.roomPassword,
      strings = strings,
      onDismiss = { editRoomTarget = null },
      onSave = { rId, rPass ->
        onUpdateMatchCreds(target.id, rId, rPass) { editRoomTarget = null }
      },
    )
  }
}

@Composable
private fun OwnerOverviewTab(
  pendingMembers: List<MemberProfile>,
  totalMembersCount: Int,
  vipCount: Int,
  roomsCount: Int,
  strings: AppStrings,
  onOpenAddMember: () -> Unit,
  onOpenHostRoom: () -> Unit,
  onOpenPostNotice: () -> Unit,
  onApprove: (MemberProfile) -> Unit,
  onReject: (MemberProfile) -> Unit,
  onViewAllMembers: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OwnerKpiCard(strings.pendingApprovalsLabel, pendingMembers.size.toString(), Icons.Filled.HourglassTop, OwnerAmber, OwnerTintContainer, Modifier.weight(1f))
        OwnerKpiCard(strings.totalMembersLabel, totalMembersCount.toString(), Icons.Filled.Group, CyanGlow, CyanTintContainer, Modifier.weight(1f))
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OwnerKpiCard(strings.vipMembersLabel, vipCount.toString(), Icons.Filled.WorkspacePremium, VipGold, VipTintContainer, Modifier.weight(1f))
        OwnerKpiCard(strings.activeMatchesLabel, roomsCount.toString(), Icons.Filled.SportsEsports, EmeraldBright, EmeraldContainer, Modifier.weight(1f))
      }
    }

    item {
      Text(strings.quickActionsTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
      Spacer(modifier = Modifier.height(8.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        QuickActionTile(strings.addMemberBtn, Icons.Filled.PersonAdd, OwnerAmber, onOpenAddMember, Modifier.weight(1f))
        QuickActionTile(strings.hostRoomBtn, Icons.Filled.SportsEsports, CyanGlow, onOpenHostRoom, Modifier.weight(1f))
        QuickActionTile(strings.postNoticeBtn, Icons.Filled.Campaign, EmeraldBright, onOpenPostNotice, Modifier.weight(1f))
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(strings.pendingQueueTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        TextButton(onClick = onViewAllMembers) {
          Text(strings.viewAll, color = OwnerAmber)
        }
      }
    }

    if (pendingMembers.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.Check,
          title = strings.noPendingApprovals,
          subtitle = strings.emptyMembersBody,
          accentColor = EmeraldBright,
        )
      }
    } else {
      items(pendingMembers, key = { it.id }) { member ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MidnightCard,
          border = BorderStroke(1.dp, OwnerAmber.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(member.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text("${member.memberId} · IGN: ${member.ign} · UID: ${member.ffUid}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
              }
              RolePill(role = member.requestedTier, strings = strings)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = { onApprove(member) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction, contentColor = TextPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp),
              ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.approveBtn, fontWeight = FontWeight.Bold)
              }
              OutlinedButton(
                onClick = { onReject(member) },
                border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(48.dp),
              ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = DangerRose, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.rejectBtn, color = DangerRose, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OwnerMembersTab(
  members: List<MemberProfile>,
  strings: AppStrings,
  onApprove: (MemberProfile) -> Unit,
  onReject: (MemberProfile) -> Unit,
  onToggleVip: (MemberProfile) -> Unit,
  onToggleSuspend: (MemberProfile) -> Unit,
  onResetPassword: (MemberProfile) -> Unit,
  onDelete: (MemberProfile) -> Unit,
) {
  var query by rememberSaveable { mutableStateOf("") }
  var filter by rememberSaveable { mutableStateOf(MemberFilter.ALL) }

  val filtered = remember(members, query, filter) {
    val q = query.trim().lowercase()
    members.filter { m ->
      val matchesFilter = when (filter) {
        MemberFilter.ALL -> true
        MemberFilter.PENDING -> m.status == MemberStatus.PENDING
        MemberFilter.APPROVED -> m.status == MemberStatus.APPROVED
        MemberFilter.VIP -> m.role == MemberRole.VIP
        MemberFilter.SUSPENDED -> m.status == MemberStatus.SUSPENDED || m.status == MemberStatus.REJECTED
      }
      val matchesQuery = q.isEmpty() ||
        m.fullName.lowercase().contains(q) ||
        m.memberId.lowercase().contains(q) ||
        m.ign.lowercase().contains(q) ||
        m.mobileNumber.contains(q) ||
        m.ffUid.contains(q)
      matchesFilter && matchesQuery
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
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = InputSurface,
        unfocusedContainerColor = InputSurface,
        focusedBorderColor = OwnerAmber,
        unfocusedBorderColor = SubtleBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
      ),
      modifier = Modifier.fillMaxWidth().testTag("owner_search_members"),
    )

    Row(
      modifier = Modifier.horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val chipDefs = listOf(
        MemberFilter.ALL to strings.filterAll,
        MemberFilter.PENDING to strings.filterPending,
        MemberFilter.APPROVED to strings.filterApproved,
        MemberFilter.VIP to strings.filterVip,
        MemberFilter.SUSPENDED to strings.filterSuspended,
      )
      chipDefs.forEach { (f, label) ->
        FilterChip(
          selected = filter == f,
          onClick = { filter = f },
          label = { Text(label) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = OwnerAmber,
            selectedLabelColor = TextOnAccent,
            containerColor = SlateSurface,
            labelColor = TextSecondary,
          ),
        )
      }
    }

    if (filtered.isEmpty()) {
      EmptyStateCard(
        icon = Icons.Filled.Group,
        title = strings.emptyMembersTitle,
        subtitle = strings.emptyMembersBody,
        accentColor = OwnerAmber,
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filtered, key = { it.id }) { m ->
          OwnerMemberCard(
            member = m,
            strings = strings,
            onApprove = { onApprove(m) },
            onReject = { onReject(m) },
            onToggleVip = { onToggleVip(m) },
            onToggleSuspend = { onToggleSuspend(m) },
            onResetPassword = { onResetPassword(m) },
            onDelete = { onDelete(m) },
          )
        }
      }
    }
  }
}

@Composable
private fun OwnerMemberCard(
  member: MemberProfile,
  strings: AppStrings,
  onApprove: () -> Unit,
  onReject: () -> Unit,
  onToggleVip: () -> Unit,
  onToggleSuspend: () -> Unit,
  onResetPassword: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, if (member.role == MemberRole.VIP) VipGold.copy(alpha = 0.45f) else SubtleBorder),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(member.fullName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
          Text("${member.memberId} · ${member.mobileNumber}", style = MaterialTheme.typography.bodySmall, color = CyanGlow)
          Text("IGN: ${member.ign} · UID: ${member.ffUid}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          RolePill(role = member.role, strings = strings)
          StatusPill(status = member.status, strings = strings)
        }
      }

      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (member.status == MemberStatus.PENDING) {
          SmallActionButton(strings.approveBtn, Icons.Filled.Check, EmeraldAction, TextPrimary, onApprove)
          SmallActionButton(strings.rejectBtn, Icons.Filled.Close, DangerContainer, DangerRose, onReject)
        }
        if (member.status == MemberStatus.APPROVED) {
          SmallActionButton(
            text = if (member.role == MemberRole.VIP) strings.makeNormalBtn else strings.makeVipBtn,
            icon = Icons.Filled.WorkspacePremium,
            bg = VipTintContainer,
            fg = VipGold,
            onClick = onToggleVip,
          )
        }
        SmallActionButton(
          text = if (member.status == MemberStatus.SUSPENDED) strings.reactivateBtn else strings.suspendBtn,
          icon = if (member.status == MemberStatus.SUSPENDED) Icons.Filled.Check else Icons.Filled.Block,
          bg = if (member.status == MemberStatus.SUSPENDED) EmeraldContainer else DangerContainer,
          fg = if (member.status == MemberStatus.SUSPENDED) EmeraldBright else DangerRose,
          onClick = onToggleSuspend,
        )
        SmallActionButton(strings.resetPasswordBtn, Icons.Filled.Key, SlateSurface, TextPrimary, onResetPassword)
        IconButton(onClick = onDelete) {
          Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = DangerRose, modifier = Modifier.size(20.dp))
        }
      }
    }
  }
}

@Composable
private fun OwnerRoomsTab(
  matches: List<RoomMatchUi>,
  strings: AppStrings,
  onToggleCreds: (Long, Boolean) -> Unit,
  onEditCreds: (RoomMatchUi) -> Unit,
  onDeleteMatch: (Long) -> Unit,
) {
  if (matches.isEmpty()) {
    EmptyStateCard(
      icon = Icons.Filled.SportsEsports,
      title = strings.emptyRoomsTitle,
      subtitle = strings.emptyRoomsBody,
      accentColor = OwnerAmber,
      modifier = Modifier.padding(top = 12.dp),
    )
    return
  }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 84.dp, top = 4.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(matches, key = { it.id }) { match ->
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MidnightCard,
        border = BorderStroke(1.dp, if (match.vipOnly) VipGold.copy(alpha = 0.5f) else SubtleBorder),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(match.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
              Text("${match.mapName} · ${match.mode} · ${match.scheduleText}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
              Text("${strings.slotsLabel}: ${match.joinedCount}/${match.maxSlots} · ${match.prizeLabel}", style = MaterialTheme.typography.bodySmall, color = OwnerAmber)
            }
            if (match.vipOnly) {
              RolePill(role = MemberRole.VIP, strings = strings)
            }
          }
          Surface(shape = RoundedCornerShape(10.dp), color = InputSurface, border = BorderStroke(1.dp, SubtleBorder)) {
            Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "${strings.roomIdLabel}: ${match.roomId.ifBlank { "-" }}  ·  ${strings.roomPassLabel}: ${match.roomPassword.ifBlank { "-" }}",
                style = MaterialTheme.typography.labelMedium,
                color = if (match.credentialsUnlocked) EmeraldBright else TextSecondary,
              )
            }
          }
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SmallActionButton(
              text = if (match.credentialsUnlocked) strings.lockCredsBtn else strings.unlockCredsBtn,
              icon = if (match.credentialsUnlocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
              bg = if (match.credentialsUnlocked) SlateSurface else EmeraldContainer,
              fg = if (match.credentialsUnlocked) TextPrimary else EmeraldBright,
              onClick = { onToggleCreds(match.id, !match.credentialsUnlocked) },
            )
            SmallActionButton(strings.editCredsBtn, Icons.Filled.Edit, CyanTintContainer, CyanGlow) { onEditCreds(match) }
            IconButton(onClick = { onDeleteMatch(match.id) }) {
              Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = DangerRose, modifier = Modifier.size(20.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OwnerNoticesTab(
  announcements: List<AnnouncementUi>,
  strings: AppStrings,
  onDelete: (Long) -> Unit,
) {
  if (announcements.isEmpty()) {
    EmptyStateCard(
      icon = Icons.Filled.Campaign,
      title = strings.emptyNoticesTitle,
      subtitle = strings.emptyNoticesBody,
      accentColor = EmeraldBright,
      modifier = Modifier.padding(top = 12.dp),
    )
    return
  }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 84.dp, top = 4.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(announcements, key = { it.id }) { notice ->
      AnnouncementCard(
        item = notice,
        strings = strings,
        trailing = {
          IconButton(onClick = { onDelete(notice.id) }) {
            Icon(Icons.Filled.Delete, contentDescription = strings.deleteBtn, tint = DangerRose, modifier = Modifier.size(20.dp))
          }
        },
      )
    }
  }
}

@Composable
private fun OwnerSettingsTab(
  owner: MemberProfile,
  languageCode: String,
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
        border = BorderStroke(1.dp, OwnerAmber.copy(alpha = 0.45f)),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(owner.fullName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
          Text("${strings.memberIdLabel}: ${owner.memberId}", style = MaterialTheme.typography.bodyMedium, color = OwnerAmber)
          Text("Mobile: ${owner.mobileNumber}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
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
        border = BorderStroke(1.dp, OwnerAmber.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("owner_change_password_button"),
      ) {
        Icon(Icons.Filled.Key, contentDescription = null, tint = OwnerAmber, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.changePasswordTitle, color = OwnerAmber, fontWeight = FontWeight.Bold)
      }
    }
    item {
      Button(
        onClick = onSignOut,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DangerRose, contentColor = TextPrimary),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("owner_sign_out_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(strings.signOutBtn, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun OwnerKpiCard(
  label: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  bg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, SubtleBorder),
  ) {
    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@Composable
private fun QuickActionTile(
  label: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.height(78.dp),
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = MidnightCard,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(8.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SmallActionButton(
  text: String,
  icon: ImageVector,
  bg: Color,
  fg: Color,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(4.dp))
      Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg, maxLines = 1)
    }
  }
}
