package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActionResult
import com.example.data.AnnouncementUi
import com.example.data.AuthResult
import com.example.data.FFIndiaRepository
import com.example.data.MemberProfile
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.example.data.NoticeAudience
import com.example.data.PreferencesManager
import com.example.data.RoomMatchUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthTab {
  NORMAL,
  VIP,
  REGISTER,
  OWNER,
}

enum class FeedbackTone {
  INFO,
  SUCCESS,
  ERROR,
}

data class BannerFeedback(
  val message: String,
  val errorKey: String? = null,
  val tone: FeedbackTone = FeedbackTone.INFO,
)

data class PortalUiState(
  val languageCode: String = "hi",
  val authTab: AuthTab = AuthTab.NORMAL,
  val sessionMember: MemberProfile? = null,
  val isBusy: Boolean = false,
  val feedback: BannerFeedback? = null,
  val registeredMemberId: String? = null,
  val statusLookupResult: MemberProfile? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FFIndiaViewModel(
  private val repository: FFIndiaRepository,
  private val preferences: PreferencesManager,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    PortalUiState(languageCode = preferences.getLanguageCode())
  )
  val uiState: StateFlow<PortalUiState> = _uiState.asStateFlow()

  private val sessionFlow = _uiState.flatMapLatest { state ->
    val id = state.sessionMember?.id
    if (id == null) flowOf(null) else repository.observeMember(id)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val isOwnerConfigured: StateFlow<Boolean> = repository.isOwnerConfigured
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

  val allMembers: StateFlow<List<MemberProfile>> = repository.allMembers
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val matches: StateFlow<List<RoomMatchUi>> = _uiState
    .flatMapLatest { state ->
      val user = state.sessionMember ?: return@flatMapLatest flowOf(emptyList())
      repository.observeMatchesFor(user.id, user.role)
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val announcements: StateFlow<List<AnnouncementUi>> = _uiState
    .flatMapLatest { state ->
      val user = state.sessionMember ?: return@flatMapLatest flowOf(emptyList())
      repository.observeAnnouncementsFor(user.role)
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  init {
    // Keep session profile live-synced if Owner upgrades/suspends while active
    viewModelScope.launch {
      sessionFlow.collect { latest ->
        val current = _uiState.value.sessionMember ?: return@collect
        if (latest == null) {
          _uiState.update { it.copy(sessionMember = null) }
        } else if (latest.status != MemberStatus.APPROVED) {
          _uiState.update {
            it.copy(
              sessionMember = null,
              authTab = AuthTab.NORMAL,
              feedback = BannerFeedback(
                message = "",
                errorKey = if (latest.status == MemberStatus.SUSPENDED) "err_account_suspended" else "err_account_rejected",
                tone = FeedbackTone.ERROR,
              ),
            )
          }
        } else if (latest != current) {
          _uiState.update { it.copy(sessionMember = latest) }
        }
      }
    }
  }

  fun setLanguage(code: String) {
    preferences.setLanguageCode(code)
    _uiState.update { it.copy(languageCode = code) }
  }

  fun selectAuthTab(tab: AuthTab) {
    _uiState.update {
      it.copy(
        authTab = tab,
        feedback = null,
        statusLookupResult = null,
      )
    }
  }

  fun clearFeedback() {
    _uiState.update { it.copy(feedback = null) }
  }

  fun clearRegistrationSuccess() {
    _uiState.update { it.copy(registeredMemberId = null) }
  }

  fun signIn(identifier: String, password: String, expectedRole: MemberRole) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, feedback = null) }
      when (val result = repository.login(identifier, password, expectedRole)) {
        is AuthResult.Success -> _uiState.update {
          it.copy(
            isBusy = false,
            sessionMember = result.profile,
            feedback = null,
            registeredMemberId = null,
            statusLookupResult = null,
          )
        }
        is AuthResult.Error -> _uiState.update {
          it.copy(
            isBusy = false,
            feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR),
          )
        }
      }
    }
  }

  fun claimOwner(
    fullName: String,
    ownerIdInput: String,
    mobile: String,
    password: String,
    confirmPassword: String,
  ) {
    if (password != confirmPassword) {
      _uiState.update {
        it.copy(feedback = BannerFeedback(message = "", errorKey = "err_password_mismatch", tone = FeedbackTone.ERROR))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, feedback = null) }
      when (val result = repository.claimOwnerAccount(fullName, ownerIdInput, mobile, password)) {
        is AuthResult.Success -> _uiState.update {
          it.copy(isBusy = false, sessionMember = result.profile, feedback = null)
        }
        is AuthResult.Error -> _uiState.update {
          it.copy(
            isBusy = false,
            feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR),
          )
        }
      }
    }
  }

  fun registerMember(
    fullName: String,
    ign: String,
    ffUid: String,
    mobile: String,
    requestedTier: MemberRole,
    password: String,
    confirmPassword: String,
  ) {
    if (password != confirmPassword) {
      _uiState.update {
        it.copy(feedback = BannerFeedback(message = "", errorKey = "err_password_mismatch", tone = FeedbackTone.ERROR))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, feedback = null, registeredMemberId = null) }
      when (val result = repository.registerApplicant(fullName, ign, ffUid, mobile, requestedTier, password)) {
        is ActionResult.Success -> _uiState.update {
          it.copy(
            isBusy = false,
            registeredMemberId = result.data,
            feedback = null,
          )
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(
            isBusy = false,
            feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR),
          )
        }
      }
    }
  }

  fun checkApplicationStatus(identifier: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, feedback = null, statusLookupResult = null) }
      when (val result = repository.lookupApplicationStatus(identifier)) {
        is ActionResult.Success -> _uiState.update {
          it.copy(isBusy = false, statusLookupResult = result.data)
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(
            isBusy = false,
            feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR),
          )
        }
      }
    }
  }

  fun signOut() {
    _uiState.update {
      it.copy(
        sessionMember = null,
        feedback = null,
        authTab = AuthTab.NORMAL,
      )
    }
  }

  fun changeOwnPassword(
    currentPassword: String,
    newPassword: String,
    confirmPassword: String,
    successMessage: String,
    onDone: () -> Unit,
  ) {
    val user = _uiState.value.sessionMember ?: return
    if (newPassword != confirmPassword) {
      _uiState.update {
        it.copy(feedback = BannerFeedback(message = "", errorKey = "err_password_mismatch", tone = FeedbackTone.ERROR))
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, feedback = null) }
      when (val result = repository.changeOwnPassword(user.id, currentPassword, newPassword)) {
        is ActionResult.Success -> {
          _uiState.update {
            it.copy(isBusy = false, feedback = BannerFeedback(message = successMessage, tone = FeedbackTone.SUCCESS))
          }
          onDone()
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(
            isBusy = false,
            feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR),
          )
        }
      }
    }
  }

  fun ownerAddMember(
    fullName: String,
    ign: String,
    ffUid: String,
    mobile: String,
    tier: MemberRole,
    password: String,
    successPrefix: String,
    onDone: () -> Unit,
  ) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, feedback = null) }
      when (val result = repository.ownerAddApprovedMember(actor.role, fullName, ign, ffUid, mobile, tier, password)) {
        is ActionResult.Success -> {
          _uiState.update {
            it.copy(
              isBusy = false,
              feedback = BannerFeedback(
                message = "$successPrefix (${result.data})",
                tone = FeedbackTone.SUCCESS,
              ),
            )
          }
          onDone()
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(
            isBusy = false,
            feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR),
          )
        }
      }
    }
  }

  fun ownerUpdateMember(memberDbId: Long, status: MemberStatus, role: MemberRole, successMessage: String) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      when (val result = repository.ownerUpdateMember(actor.role, memberDbId, status, role)) {
        is ActionResult.Success -> _uiState.update {
          it.copy(feedback = BannerFeedback(message = successMessage, tone = FeedbackTone.SUCCESS))
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR))
        }
      }
    }
  }

  fun ownerResetPassword(memberDbId: Long, newPassword: String, successMessage: String, onDone: () -> Unit) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      when (val result = repository.ownerResetMemberPassword(actor.role, memberDbId, newPassword)) {
        is ActionResult.Success -> {
          _uiState.update { it.copy(feedback = BannerFeedback(message = successMessage, tone = FeedbackTone.SUCCESS)) }
          onDone()
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR))
        }
      }
    }
  }

  fun ownerDeleteMember(memberDbId: Long) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      repository.ownerDeleteMember(actor.role, memberDbId)
    }
  }

  fun createMatch(
    title: String,
    mapName: String,
    mode: String,
    scheduleText: String,
    prizeLabel: String,
    maxSlots: Int,
    vipOnly: Boolean,
    roomId: String,
    roomPassword: String,
    successMessage: String,
    onDone: () -> Unit,
  ) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      when (
        val result = repository.createMatch(
          actorRole = actor.role,
          title = title,
          mapName = mapName,
          mode = mode,
          scheduleText = scheduleText,
          prizeLabel = prizeLabel,
          maxSlots = maxSlots,
          vipOnly = vipOnly,
          roomId = roomId,
          roomPassword = roomPassword,
        )
      ) {
        is ActionResult.Success -> {
          _uiState.update { it.copy(feedback = BannerFeedback(message = successMessage, tone = FeedbackTone.SUCCESS)) }
          onDone()
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR))
        }
      }
    }
  }

  fun toggleMatchCredentials(matchId: Long, unlocked: Boolean) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      repository.toggleMatchCredentials(actor.role, matchId, unlocked)
    }
  }

  fun updateMatchCredentials(matchId: Long, roomId: String, roomPassword: String, onDone: () -> Unit) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      repository.updateMatchCredentials(actor.role, matchId, roomId, roomPassword)
      onDone()
    }
  }

  fun deleteMatch(matchId: Long) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      repository.deleteMatch(actor.role, matchId)
    }
  }

  fun joinOrLeaveMatch(match: RoomMatchUi) {
    val user = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      val result = if (match.isJoinedByMe) {
        repository.leaveMatch(user.id, match.id)
      } else {
        repository.joinMatch(user.id, user.role, match.id)
      }
      if (result is ActionResult.Error) {
        _uiState.update {
          it.copy(feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR))
        }
      }
    }
  }

  fun postAnnouncement(
    title: String,
    body: String,
    vipOnly: Boolean,
    isPinned: Boolean,
    successMessage: String,
    onDone: () -> Unit,
  ) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      val audience = if (vipOnly) NoticeAudience.VIP_ONLY else NoticeAudience.ALL
      when (val result = repository.postAnnouncement(actor.role, actor.fullName, title, body, audience, isPinned)) {
        is ActionResult.Success -> {
          _uiState.update { it.copy(feedback = BannerFeedback(message = successMessage, tone = FeedbackTone.SUCCESS)) }
          onDone()
        }
        is ActionResult.Error -> _uiState.update {
          it.copy(feedback = BannerFeedback(message = "", errorKey = result.errorKey, tone = FeedbackTone.ERROR))
        }
      }
    }
  }

  fun deleteAnnouncement(id: Long) {
    val actor = _uiState.value.sessionMember ?: return
    viewModelScope.launch {
      repository.deleteAnnouncement(actor.role, id)
    }
  }

  class Factory(
    private val repository: FFIndiaRepository,
    private val preferences: PreferencesManager,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return FFIndiaViewModel(repository, preferences) as T
    }
  }
}
