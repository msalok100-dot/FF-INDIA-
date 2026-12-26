package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CloudAnnouncementUi
import com.example.data.CloudMemberProfile
import com.example.data.CloudRoomMatchUi
import com.example.data.CloudRoomSecretsDoc
import com.example.data.FirestoreRepository
import com.example.data.MemberRole
import com.example.data.MemberStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
  data object Loading : CloudUiState<Nothing>
  data class Success<T>(val data: T) : CloudUiState<T>
  data class Error(val message: String) : CloudUiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class CloudPortalViewModel(
  private val repository: FirestoreRepository,
) : ViewModel() {

  val isBootstrappedOwner: Boolean = repository.isCurrentUserBootstrappedOwner()

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  private val _feedback = MutableStateFlow<BannerFeedback?>(null)
  val feedback: StateFlow<BannerFeedback?> = _feedback.asStateFlow()

  private val _revealedSecrets = MutableStateFlow<Map<String, CloudRoomSecretsDoc>>(emptyMap())
  val revealedSecrets: StateFlow<Map<String, CloudRoomSecretsDoc>> = _revealedSecrets.asStateFlow()

  val profileState: StateFlow<CloudUiState<CloudMemberProfile?>> = repository.observeOwnProfile()
    .map<CloudMemberProfile?, CloudUiState<CloudMemberProfile?>> { CloudUiState.Success(it) }
    .catch { error ->
      val root = unwrapFirestoreOrThrow(error)
      emit(CloudUiState.Error(root.message ?: "Failed to load profile"))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

  val allMembersState: StateFlow<CloudUiState<List<CloudMemberProfile>>> =
    (if (isBootstrappedOwner) repository.observeAllMembersForOwner() else flowOf(emptyList()))
      .map<List<CloudMemberProfile>, CloudUiState<List<CloudMemberProfile>>> { CloudUiState.Success(it) }
      .catch { error ->
        val root = unwrapFirestoreOrThrow(error)
        emit(CloudUiState.Error(root.message ?: "Failed to load members"))
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

  val matchesState: StateFlow<CloudUiState<List<CloudRoomMatchUi>>> = profileState
    .flatMapLatest { state ->
      val profile = (state as? CloudUiState.Success)?.data
      if (profile == null || profile.status != MemberStatus.APPROVED) {
        flowOf(emptyList())
      } else {
        repository.observeMatches(profile.role)
      }
    }
    .map<List<CloudRoomMatchUi>, CloudUiState<List<CloudRoomMatchUi>>> { CloudUiState.Success(it) }
    .catch { error ->
      val root = unwrapFirestoreOrThrow(error)
      emit(CloudUiState.Error(root.message ?: "Failed to load rooms"))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

  val announcementsState: StateFlow<CloudUiState<List<CloudAnnouncementUi>>> = profileState
    .flatMapLatest { state ->
      val profile = (state as? CloudUiState.Success)?.data
      if (profile == null || profile.status != MemberStatus.APPROVED) {
        flowOf(emptyList())
      } else {
        repository.observeAnnouncements(profile.role)
      }
    }
    .map<List<CloudAnnouncementUi>, CloudUiState<List<CloudAnnouncementUi>>> { CloudUiState.Success(it) }
    .catch { error ->
      val root = unwrapFirestoreOrThrow(error)
      emit(CloudUiState.Error(root.message ?: "Failed to load announcements"))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

  fun clearFeedback() {
    _feedback.value = null
  }

  fun activateOwner(displayName: String, mobile: String) {
    viewModelScope.launch {
      _busy.value = true
      _feedback.value = null
      val res = repository.activateOwnerProfile(displayName, mobile)
      _busy.value = false
      res.onFailure {
        _feedback.value = BannerFeedback(it.localizedMessage ?: "Failed to activate owner", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun submitApplication(
    fullName: String,
    ign: String,
    ffUid: String,
    mobile: String,
    requestedTier: MemberRole,
  ) {
    viewModelScope.launch {
      _busy.value = true
      _feedback.value = null
      val res = repository.submitMemberApplication(fullName, ign, ffUid, mobile, requestedTier)
      _busy.value = false
      res.onFailure { err ->
        val key = err.message?.takeIf { it.startsWith("err_") }
        _feedback.value = BannerFeedback(
          message = if (key == null) err.localizedMessage ?: "Submission failed" else "",
          errorKey = key,
          tone = FeedbackTone.ERROR,
        )
      }
    }
  }

  fun updateMember(targetUid: String, status: MemberStatus, role: MemberRole, successMsg: String) {
    viewModelScope.launch {
      val res = repository.updateMemberByOwner(targetUid, status, role)
      res.onSuccess {
        _feedback.value = BannerFeedback(message = successMsg, tone = FeedbackTone.SUCCESS)
      }.onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Update failed", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun deleteMember(targetUid: String) {
    viewModelScope.launch {
      repository.deleteMemberByOwner(targetUid).onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Delete failed", tone = FeedbackTone.ERROR)
      }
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
    successMsg: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      val res = repository.createMatch(
        title, mapName, mode, scheduleText, prizeLabel, maxSlots, vipOnly, roomId, roomPassword
      )
      res.onSuccess {
        _feedback.value = BannerFeedback(message = successMsg, tone = FeedbackTone.SUCCESS)
        onDone()
      }.onFailure { err ->
        val key = err.message?.takeIf { it.startsWith("err_") }
        _feedback.value = BannerFeedback(
          message = if (key == null) err.localizedMessage ?: "Create failed" else "",
          errorKey = key,
          tone = FeedbackTone.ERROR,
        )
      }
    }
  }

  fun revealSecrets(matchId: String) {
    viewModelScope.launch {
      repository.fetchRoomSecrets(matchId).onSuccess { secrets ->
        _revealedSecrets.update { it + (matchId to secrets) }
      }.onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Unable to fetch credentials", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun toggleMatchCreds(matchId: String, unlocked: Boolean) {
    viewModelScope.launch {
      repository.toggleMatchCredentials(matchId, unlocked).onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Toggle failed", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun updateRoomSecrets(matchId: String, roomId: String, roomPassword: String, onDone: () -> Unit) {
    viewModelScope.launch {
      repository.updateRoomSecrets(matchId, roomId, roomPassword).onSuccess {
        _revealedSecrets.update { it + (matchId to CloudRoomSecretsDoc(roomId, roomPassword)) }
        onDone()
      }.onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Update failed", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun joinOrLeaveMatch(match: CloudRoomMatchUi) {
    viewModelScope.launch {
      val res = repository.joinOrLeaveMatch(match.id, join = !match.joinedByMe)
      res.onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Action failed", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun deleteMatch(matchId: String) {
    viewModelScope.launch {
      repository.deleteMatch(matchId).onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Delete failed", tone = FeedbackTone.ERROR)
      }
    }
  }

  fun postAnnouncement(
    authorName: String,
    title: String,
    body: String,
    vipOnly: Boolean,
    pinned: Boolean,
    successMsg: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      repository.postAnnouncement(authorName, title, body, vipOnly, pinned).onSuccess {
        _feedback.value = BannerFeedback(message = successMsg, tone = FeedbackTone.SUCCESS)
        onDone()
      }.onFailure { err ->
        val key = err.message?.takeIf { it.startsWith("err_") }
        _feedback.value = BannerFeedback(
          message = if (key == null) err.localizedMessage ?: "Post failed" else "",
          errorKey = key,
          tone = FeedbackTone.ERROR,
        )
      }
    }
  }

  fun deleteAnnouncement(id: String) {
    viewModelScope.launch {
      repository.deleteAnnouncement(id).onFailure {
        _feedback.value = BannerFeedback(message = it.localizedMessage ?: "Delete failed", tone = FeedbackTone.ERROR)
      }
    }
  }

  private fun unwrapFirestoreOrThrow(error: Throwable): Throwable {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    return firestoreError ?: error
  }

  class Factory(private val repository: FirestoreRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CloudPortalViewModel(repository) as T
    }
  }
}
