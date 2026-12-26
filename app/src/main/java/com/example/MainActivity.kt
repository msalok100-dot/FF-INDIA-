package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.signOutGoogle
import com.example.data.FirestoreRepository
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.example.data.PreferencesManager
import com.example.i18n.Locales
import com.example.ui.CloudPortalViewModel
import com.example.ui.CloudUiState
import com.example.ui.screens.CloudMemberDashboard
import com.example.ui.screens.CloudOnboardingScreen
import com.example.ui.screens.CloudOwnerDashboard
import com.example.ui.screens.CloudStatusGateScreen
import com.example.ui.screens.GoogleAuthGateScreen
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.FFIndiaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val databaseId = getString(R.string.firestore_database_id)
    val firestore = FirebaseFirestore.getInstance(databaseId)
    val repository = FirestoreRepository(firestore)
    val preferences = PreferencesManager(applicationContext)

    setContent {
      var languageCode by remember { mutableStateOf(preferences.getLanguageCode()) }
      val strings = Locales.forCode(languageCode)
      val updateLanguage: (String) -> Unit = { code ->
        preferences.setLanguageCode(code)
        languageCode = code
      }

      FFIndiaTheme(languageCode = languageCode) {
        AppRoot(
          repository = repository,
          languageCode = languageCode,
          strings = strings,
          onLanguageChange = updateLanguage,
        )
      }
    }
  }
}

@Composable
private fun AppRoot(
  repository: FirestoreRepository,
  languageCode: String,
  strings: com.example.i18n.AppStrings,
  onLanguageChange: (String) -> Unit,
) {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    GoogleAuthGateScreen(
      languageCode = languageCode,
      strings = strings,
      onLanguageChange = onLanguageChange,
      onAuthSuccess = { currentUser = Firebase.auth.currentUser },
    )
  } else {
    val uid = user.uid
    key(uid) {
      val vm: CloudPortalViewModel = viewModel(
        key = uid,
        factory = CloudPortalViewModel.Factory(repository),
      )
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      val credentialManager = remember(context) { CredentialManager.create(context) }
      val doSignOut: () -> Unit = {
        signOutGoogle(credentialManager, scope) {
          currentUser = null
        }
      }

      val profileState by vm.profileState.collectAsStateWithLifecycle()
      val allMembersState by vm.allMembersState.collectAsStateWithLifecycle()
      val matchesState by vm.matchesState.collectAsStateWithLifecycle()
      val announcementsState by vm.announcementsState.collectAsStateWithLifecycle()
      val revealedSecrets by vm.revealedSecrets.collectAsStateWithLifecycle()
      val busy by vm.busy.collectAsStateWithLifecycle()
      val feedback by vm.feedback.collectAsStateWithLifecycle()

      when (val pState = profileState) {
        is CloudUiState.Loading -> Box(
          modifier = Modifier.fillMaxSize().background(AbyssNavy),
          contentAlignment = Alignment.Center,
        ) { CircularProgressIndicator(color = CyanGlow) }

        is CloudUiState.Error -> CloudOnboardingScreen(
          isOwner = vm.isBootstrappedOwner,
          defaultName = user.displayName ?: "",
          email = user.email ?: "",
          isBusy = busy,
          feedback = com.example.ui.BannerFeedback(pState.message, tone = com.example.ui.FeedbackTone.ERROR),
          languageCode = languageCode,
          strings = strings,
          onLanguageChange = onLanguageChange,
          onDismissFeedback = vm::clearFeedback,
          onActivateOwner = vm::activateOwner,
          onSubmitMember = vm::submitApplication,
          onSignOut = doSignOut,
        )

        is CloudUiState.Success -> {
          val profile = pState.data
          when {
            profile == null -> CloudOnboardingScreen(
              isOwner = vm.isBootstrappedOwner,
              defaultName = user.displayName ?: "",
              email = user.email ?: "",
              isBusy = busy,
              feedback = feedback,
              languageCode = languageCode,
              strings = strings,
              onLanguageChange = onLanguageChange,
              onDismissFeedback = vm::clearFeedback,
              onActivateOwner = vm::activateOwner,
              onSubmitMember = vm::submitApplication,
              onSignOut = doSignOut,
            )

            profile.status != MemberStatus.APPROVED -> CloudStatusGateScreen(
              profile = profile,
              languageCode = languageCode,
              strings = strings,
              onLanguageChange = onLanguageChange,
              onSignOut = doSignOut,
            )

            profile.role == MemberRole.OWNER -> CloudOwnerDashboard(
              owner = profile,
              membersState = allMembersState,
              matchesState = matchesState,
              announcementsState = announcementsState,
              revealedSecrets = revealedSecrets,
              languageCode = languageCode,
              feedback = feedback,
              strings = strings,
              onLanguageChange = onLanguageChange,
              onDismissFeedback = vm::clearFeedback,
              onUpdateMember = { targetUid, status, role ->
                vm.updateMember(targetUid, status, role, strings.memberUpdatedMsg)
              },
              onDeleteMember = vm::deleteMember,
              onCreateMatch = { t, map, mode, sched, prize, slots, vip, rId, rPass, onDone ->
                vm.createMatch(t, map, mode, sched, prize, slots, vip, rId, rPass, strings.roomCreatedMsg, onDone)
              },
              onRevealSecrets = vm::revealSecrets,
              onToggleMatchCreds = vm::toggleMatchCreds,
              onUpdateRoomSecrets = vm::updateRoomSecrets,
              onDeleteMatch = vm::deleteMatch,
              onPostNotice = { t, b, vip, pin, onDone ->
                vm.postAnnouncement(profile.displayName, t, b, vip, pin, strings.noticePostedMsg, onDone)
              },
              onDeleteNotice = vm::deleteAnnouncement,
              onSignOut = doSignOut,
            )

            else -> CloudMemberDashboard(
              member = profile,
              matchesState = matchesState,
              announcementsState = announcementsState,
              revealedSecrets = revealedSecrets,
              languageCode = languageCode,
              feedback = feedback,
              strings = strings,
              onLanguageChange = onLanguageChange,
              onDismissFeedback = vm::clearFeedback,
              onJoinOrLeaveMatch = vm::joinOrLeaveMatch,
              onRevealSecrets = vm::revealSecrets,
              onSignOut = doSignOut,
            )
          }
        }
      }
    }
  }
}
