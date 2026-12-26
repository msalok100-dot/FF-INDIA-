package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.MemberRole
import com.example.i18n.AppStrings
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.InputSurface
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.OwnerAmber
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VipGold

@Composable
fun ChangePasswordDialog(
  strings: AppStrings,
  accentColor: Color = CyanGlow,
  onDismiss: () -> Unit,
  onSave: (current: String, newPass: String, confirm: String) -> Unit,
) {
  var currentPass by remember { mutableStateOf("") }
  var newPass by remember { mutableStateOf("") }
  var confirmPass by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightCard,
    titleContentColor = TextPrimary,
    title = { Text(strings.changePasswordTitle, fontWeight = FontWeight.Bold) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        GlowingInputField(
          value = currentPass,
          onValueChange = { currentPass = it },
          label = strings.currentPasswordLabel,
          placeholder = "••••••",
          leadingIcon = Icons.Filled.Lock,
          accentColor = accentColor,
          isPassword = true,
          testTag = "change_current_pass",
        )
        GlowingInputField(
          value = newPass,
          onValueChange = { newPass = it },
          label = strings.newPasswordLabel,
          placeholder = "••••••",
          leadingIcon = Icons.Filled.Key,
          accentColor = accentColor,
          isPassword = true,
          testTag = "change_new_pass",
        )
        GlowingInputField(
          value = confirmPass,
          onValueChange = { confirmPass = it },
          label = strings.confirmPasswordLabel,
          placeholder = "••••••",
          leadingIcon = Icons.Filled.Key,
          accentColor = accentColor,
          isPassword = true,
          testTag = "change_confirm_pass",
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(currentPass, newPass, confirmPass) },
        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = TextOnAccent),
      ) {
        Text(strings.saveBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(strings.cancelBtn, color = TextSecondary)
      }
    },
  )
}

@Composable
fun ResetMemberPasswordDialog(
  memberLabel: String,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var newPass by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightCard,
    title = { Text("${strings.resetPasswordBtn} · $memberLabel", fontWeight = FontWeight.Bold, color = TextPrimary) },
    text = {
      GlowingInputField(
        value = newPass,
        onValueChange = { newPass = it },
        label = strings.newPasswordLabel,
        placeholder = "Min 6 characters",
        leadingIcon = Icons.Filled.Key,
        accentColor = OwnerAmber,
        isPassword = true,
        testTag = "reset_member_pass_input",
      )
    },
    confirmButton = {
      Button(
        onClick = { onSave(newPass) },
        colors = ButtonDefaults.buttonColors(containerColor = OwnerAmber, contentColor = TextOnAccent),
      ) {
        Text(strings.saveBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(strings.cancelBtn, color = TextSecondary)
      }
    },
  )
}

@Composable
fun AddMemberDialog(
  strings: AppStrings,
  onDismiss: () -> Unit,
  onAdd: (fullName: String, ign: String, ffUid: String, mobile: String, tier: MemberRole, password: String) -> Unit,
) {
  var fullName by remember { mutableStateOf("") }
  var ign by remember { mutableStateOf("") }
  var ffUid by remember { mutableStateOf("") }
  var mobile by remember { mutableStateOf("") }
  var isVip by remember { mutableStateOf(false) }
  var password by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightCard,
    title = { Text(strings.addMemberTitle, fontWeight = FontWeight.Bold, color = TextPrimary) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlowingInputField(
          value = fullName,
          onValueChange = { fullName = it },
          label = strings.fullNameLabel,
          placeholder = strings.fullNameHint,
          leadingIcon = Icons.Filled.Person,
          accentColor = OwnerAmber,
          testTag = "add_member_name",
        )
        GlowingInputField(
          value = ign,
          onValueChange = { ign = it },
          label = strings.ignLabel,
          placeholder = strings.ignHint,
          leadingIcon = Icons.Filled.SportsEsports,
          accentColor = OwnerAmber,
          testTag = "add_member_ign",
        )
        GlowingInputField(
          value = ffUid,
          onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }.take(15) },
          label = strings.ffUidLabel,
          placeholder = strings.ffUidHint,
          leadingIcon = Icons.Filled.Badge,
          accentColor = OwnerAmber,
          keyboardType = KeyboardType.Number,
          testTag = "add_member_uid",
        )
        GlowingInputField(
          value = mobile,
          onValueChange = { mobile = it.filter { ch -> ch.isDigit() || ch == '+' }.take(13) },
          label = strings.mobileLabel,
          placeholder = strings.mobileHint,
          leadingIcon = Icons.Filled.PhoneAndroid,
          accentColor = OwnerAmber,
          keyboardType = KeyboardType.Phone,
          testTag = "add_member_mobile",
        )
        GlowingInputField(
          value = password,
          onValueChange = { password = it },
          label = strings.passwordLabel,
          placeholder = "••••••",
          leadingIcon = Icons.Filled.Lock,
          accentColor = OwnerAmber,
          isPassword = true,
          testTag = "add_member_password",
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = InputSurface,
          border = BorderStroke(1.dp, if (isVip) VipGold else SubtleBorder),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { isVip = !isVip },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              androidx.compose.material3.Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = null,
                tint = if (isVip) VipGold else TextSecondary,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(strings.roleVip, color = if (isVip) VipGold else TextPrimary, fontWeight = FontWeight.SemiBold)
            }
            Switch(
              checked = isVip,
              onCheckedChange = { isVip = it },
              colors = SwitchDefaults.colors(checkedThumbColor = TextOnAccent, checkedTrackColor = VipGold),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onAdd(fullName, ign, ffUid, mobile, if (isVip) MemberRole.VIP else MemberRole.NORMAL, password)
        },
        colors = ButtonDefaults.buttonColors(containerColor = OwnerAmber, contentColor = TextOnAccent),
      ) {
        Text(strings.addMemberBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelBtn, color = TextSecondary) }
    },
  )
}

@Composable
fun CreateRoomDialog(
  strings: AppStrings,
  onDismiss: () -> Unit,
  onCreate: (title: String, map: String, mode: String, schedule: String, prize: String, maxSlots: Int, vipOnly: Boolean, roomId: String, roomPass: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var mapName by remember { mutableStateOf("Bermuda") }
  var mode by remember { mutableStateOf("Clash Squad 4v4") }
  var schedule by remember { mutableStateOf("Tonight · 8:30 PM") }
  var prize by remember { mutableStateOf("Guild Glory") }
  var maxSlots by remember { mutableStateOf("8") }
  var vipOnly by remember { mutableStateOf(false) }
  var roomId by remember { mutableStateOf("") }
  var roomPass by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightCard,
    title = { Text(strings.hostRoomTitle, fontWeight = FontWeight.Bold, color = TextPrimary) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlowingInputField(title, { title = it }, strings.matchTitleLabel, "FFI Night Scrim", Icons.Filled.Title, OwnerAmber)
        GlowingInputField(mapName, { mapName = it }, strings.mapLabel, "Bermuda / Purgatory", Icons.Filled.Map, OwnerAmber)
        GlowingInputField(mode, { mode = it }, strings.modeLabel, "Clash Squad / BR", Icons.Filled.SportsEsports, OwnerAmber)
        GlowingInputField(schedule, { schedule = it }, strings.scheduleLabel, "Tonight · 8:30 PM", Icons.Filled.Schedule, OwnerAmber)
        GlowingInputField(prize, { prize = it }, strings.prizeLabel, "Custom Glory", Icons.Filled.EmojiEvents, OwnerAmber)
        GlowingInputField(maxSlots, { maxSlots = it.filter { ch -> ch.isDigit() }.take(3) }, strings.maxSlotsLabel, "8", Icons.Filled.Person, OwnerAmber, keyboardType = KeyboardType.Number)
        GlowingInputField(roomId, { roomId = it }, strings.roomIdLabel, "12345678", Icons.Filled.Badge, CyanGlow, keyboardType = KeyboardType.Number)
        GlowingInputField(roomPass, { roomPass = it }, strings.roomPassLabel, "9900", Icons.Filled.Key, CyanGlow)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { vipOnly = !vipOnly }
            .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = vipOnly,
            onCheckedChange = { vipOnly = it },
            colors = CheckboxDefaults.colors(checkedColor = VipGold, checkmarkColor = TextOnAccent),
          )
          Text(strings.vipOnlyTag, color = VipGold, fontWeight = FontWeight.Bold)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onCreate(
            title,
            mapName,
            mode,
            schedule,
            prize,
            maxSlots.toIntOrNull() ?: 8,
            vipOnly,
            roomId,
            roomPass,
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = OwnerAmber, contentColor = TextOnAccent),
      ) {
        Text(strings.hostRoomBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelBtn, color = TextSecondary) }
    },
  )
}

@Composable
fun EditRoomCredsDialog(
  initialRoomId: String,
  initialRoomPass: String,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onSave: (String, String) -> Unit,
) {
  var roomId by remember { mutableStateOf(initialRoomId) }
  var roomPass by remember { mutableStateOf(initialRoomPass) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightCard,
    title = { Text(strings.editCredsBtn, fontWeight = FontWeight.Bold, color = TextPrimary) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlowingInputField(roomId, { roomId = it }, strings.roomIdLabel, "Room ID", Icons.Filled.Badge, CyanGlow)
        GlowingInputField(roomPass, { roomPass = it }, strings.roomPassLabel, "Password", Icons.Filled.Key, CyanGlow)
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(roomId, roomPass) },
        colors = ButtonDefaults.buttonColors(containerColor = CyanGlow, contentColor = TextOnAccent),
      ) {
        Text(strings.saveBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelBtn, color = TextSecondary) }
    },
  )
}

@Composable
fun PostNoticeDialog(
  strings: AppStrings,
  onDismiss: () -> Unit,
  onPost: (title: String, body: String, vipOnly: Boolean, isPinned: Boolean) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var vipOnly by remember { mutableStateOf(false) }
  var isPinned by remember { mutableStateOf(true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightCard,
    title = { Text(strings.postNoticeTitle, fontWeight = FontWeight.Bold, color = TextPrimary) },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        GlowingInputField(title, { title = it }, strings.noticeTitleLabel, "Weekend Tournament", Icons.Filled.Campaign, EmeraldBright)
        Column {
          Text(strings.noticeBodyLabel, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = InputSurface,
              unfocusedContainerColor = InputSurface,
              focusedBorderColor = EmeraldBright,
              unfocusedBorderColor = SubtleBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
          )
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { isPinned = !isPinned },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(checked = isPinned, onCheckedChange = { isPinned = it }, colors = CheckboxDefaults.colors(checkedColor = EmeraldBright, checkmarkColor = TextOnAccent))
          Text(strings.pinNoticeLabel, color = TextPrimary)
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { vipOnly = !vipOnly },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(checked = vipOnly, onCheckedChange = { vipOnly = it }, colors = CheckboxDefaults.colors(checkedColor = VipGold, checkmarkColor = TextOnAccent))
          Text(strings.vipAudienceLabel, color = VipGold)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onPost(title, body, vipOnly, isPinned) },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = TextOnAccent),
      ) {
        Text(strings.postNoticeBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelBtn, color = TextSecondary) }
    },
  )
}
