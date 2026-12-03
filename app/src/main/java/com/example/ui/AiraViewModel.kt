package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.CloudflareOnlineAiService
import com.example.data.ai.OfflineAiAssistant
import com.example.data.ai.PlaceholderGeminiBackendConfig
import com.example.data.ai.SinhalaLanguageDetector
import com.example.data.local.AiraDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.MemoryEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.network.ConnectivityObserver
import com.example.data.repository.AiraRepository
import com.example.domain.ai.AiCompanionRouter
import com.example.domain.model.AppLanguage
import com.example.domain.model.ConnectionMode
import com.example.domain.model.UserProfile
import com.example.voice.SpeechInputManager
import com.example.voice.SpeechInputState
import com.example.voice.TextToSpeechManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AiraMainUiState(
    val userProfile: UserProfile = UserProfile(),
    val isPreferencesLoaded: Boolean = false,
    val isNetworkConnected: Boolean = false,
    val connectionMode: ConnectionMode = ConnectionMode.OFFLINE_NO_NETWORK,
    val messages: List<ChatMessageEntity> = emptyList(),
    val memories: List<MemoryEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val isGeneratingReply: Boolean = false,
    val lastAiNotice: String? = null,
    val aiErrorMessage: String? = null,
    val lastFailedPrompt: String? = null,
    val speechState: SpeechInputState = SpeechInputState.Idle,
    val isTtsSpeaking: Boolean = false,
    val isSinhalaTtsSupported: Boolean = false,
    val backendConfig: PlaceholderGeminiBackendConfig = PlaceholderGeminiBackendConfig()
)

class AiraViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AiraDatabase.getInstance(application)
    private val repository = AiraRepository(database)
    private val prefsRepository = UserPreferencesRepository(application)
    private val connectivityObserver = ConnectivityObserver(application)
    private val offlineAssistant = OfflineAiAssistant(repository)

    private val _backendConfig = MutableStateFlow(PlaceholderGeminiBackendConfig())
    private val onlineService = CloudflareOnlineAiService(
        endpointProvider = { _backendConfig.value.endpointUrl }
    )
    private val aiRouter = AiCompanionRouter(
        repository = repository,
        connectivityObserver = connectivityObserver,
        onlineAiService = onlineService,
        offlineAiAssistant = offlineAssistant
    )

    val speechInputManager = SpeechInputManager(application)
    val ttsManager = TextToSpeechManager(application)

    private val _isGeneratingReply = MutableStateFlow(false)
    private val _lastAiNotice = MutableStateFlow<String?>(null)
    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    private val _lastFailedPrompt = MutableStateFlow<String?>(null)
    private val _isPrefsLoaded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val profile = prefsRepository.userProfile.first()
            _backendConfig.value = _backendConfig.value.copy(endpointUrl = profile.backendEndpoint)
            _isPrefsLoaded.value = true
        }
    }

    private val baseDataFlow = combine(
        prefsRepository.userProfile,
        connectivityObserver.isConnected,
        repository.messages,
        repository.memories,
        repository.notes
    ) { profile, networkOnline, msgs, mems, nts ->
        BaseDataTuple(profile, networkOnline, msgs, mems, nts)
    }

    private val voiceStatusFlow = combine(
        speechInputManager.state,
        ttsManager.isSpeaking,
        ttsManager.isSinhalaSupported,
        _isGeneratingReply,
        _lastAiNotice
    ) { speech, speaking, sinhalaTts, generating, notice ->
        VoiceStatusTuple(speech, speaking, sinhalaTts, generating, notice)
    }

    private val errorStatusFlow = combine(
        _aiErrorMessage,
        _lastFailedPrompt,
        _isPrefsLoaded,
        _backendConfig
    ) { errorMsg, failedPrompt, loaded, config ->
        ErrorAndConfigTuple(errorMsg, failedPrompt, loaded, config)
    }

    val uiState: StateFlow<AiraMainUiState> = combine(
        baseDataFlow,
        repository.reminders,
        voiceStatusFlow,
        errorStatusFlow
    ) { base, rems, voice, errConfig ->
        val mode = aiRouter.resolveConnectionMode(base.profile, base.networkOnline)
        AiraMainUiState(
            userProfile = base.profile,
            isPreferencesLoaded = errConfig.loaded,
            isNetworkConnected = base.networkOnline,
            connectionMode = mode,
            messages = base.messages,
            memories = base.memories,
            notes = base.notes,
            reminders = rems,
            isGeneratingReply = voice.generating,
            lastAiNotice = voice.notice,
            aiErrorMessage = errConfig.errorMessage,
            lastFailedPrompt = errConfig.lastFailedPrompt,
            speechState = voice.speech,
            isTtsSpeaking = voice.speaking,
            isSinhalaTtsSupported = voice.sinhalaTts,
            backendConfig = errConfig.config
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AiraMainUiState()
    )

    fun completeOnboarding(name: String, language: AppLanguage) {
        viewModelScope.launch {
            prefsRepository.completeOnboarding(name, language)
            val existingMessages = repository.getRecentMessages(1)
            if (existingMessages.isEmpty()) {
                val greeting = if (language == AppLanguage.SINHALA) {
                    "ආයුබෝවන් ${name.trim().ifEmpty { "Friend" }}! මම AIRA, ඔබගේ පුද්ගලික AI සහායිකාව. අපි සිංහලෙන් හෝ ඉංග්‍රීසියෙන් කතා කරමු!"
                } else {
                    "Ayubowan & Hello ${name.trim().ifEmpty { "Friend" }}! I'm AIRA, your personal AI companion. I save your memories, notes, and reminders privately on your phone—even offline."
                }
                repository.addMessage(
                    ChatMessageEntity(
                        isFromUser = false,
                        content = greeting,
                        languageCode = if (language == AppLanguage.SINHALA) "si" else "en",
                        isOfflineGenerated = true,
                        statusNote = "Welcome • Local Room Storage"
                    )
                )
            }
        }
    }

    fun sendMessage(rawPrompt: String, speakReplyOverride: Boolean? = null) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isGeneratingReply.value) return

        val profile = uiState.value.userProfile
        val inputLang = if (SinhalaLanguageDetector.containsSinhala(prompt)) {
            "si"
        } else {
            profile.preferredLanguage.code
        }

        viewModelScope.launch {
            _isGeneratingReply.value = true
            _aiErrorMessage.value = null
            _lastFailedPrompt.value = null
            try {
                repository.addMessage(
                    ChatMessageEntity(
                        isFromUser = true,
                        content = prompt,
                        languageCode = inputLang
                    )
                )

                val result = aiRouter.askAira(prompt, profile)
                _lastAiNotice.value = result.noticeBanner

                repository.addMessage(
                    ChatMessageEntity(
                        isFromUser = false,
                        content = result.replyText,
                        languageCode = result.languageCode,
                        isOfflineGenerated = result.isOffline,
                        statusNote = result.noticeBanner
                    )
                )

                val shouldSpeak = speakReplyOverride ?: profile.autoSpeakReplies
                if (shouldSpeak) {
                    ttsManager.speak(result.replyText, result.languageCode, profile.speechRate)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiErrorMessage.value = e.localizedMessage
                    ?: "Could not reach AIRA Cloudflare AI backend. Please try again."
                _lastFailedPrompt.value = prompt
            } finally {
                _isGeneratingReply.value = false
            }
        }
    }

    fun retryLastMessage(speakReplyOverride: Boolean? = null) {
        val prompt = _lastFailedPrompt.value ?: return
        if (_isGeneratingReply.value) return
        val profile = uiState.value.userProfile

        viewModelScope.launch {
            _isGeneratingReply.value = true
            _aiErrorMessage.value = null
            try {
                val result = aiRouter.askAira(prompt, profile)
                _lastAiNotice.value = result.noticeBanner
                _lastFailedPrompt.value = null

                repository.addMessage(
                    ChatMessageEntity(
                        isFromUser = false,
                        content = result.replyText,
                        languageCode = result.languageCode,
                        isOfflineGenerated = result.isOffline,
                        statusNote = result.noticeBanner
                    )
                )

                val shouldSpeak = speakReplyOverride ?: profile.autoSpeakReplies
                if (shouldSpeak) {
                    ttsManager.speak(result.replyText, result.languageCode, profile.speechRate)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiErrorMessage.value = e.localizedMessage
                    ?: "Retry failed. Please check your connection or use Offline Mode."
            } finally {
                _isGeneratingReply.value = false
            }
        }
    }

    fun useOfflineReplyForLastFailedPrompt(speakReplyOverride: Boolean? = null) {
        val prompt = _lastFailedPrompt.value ?: return
        if (_isGeneratingReply.value) return
        val profile = uiState.value.userProfile

        viewModelScope.launch {
            _isGeneratingReply.value = true
            _aiErrorMessage.value = null
            _lastFailedPrompt.value = null
            try {
                val result = aiRouter.askOfflineFallback(prompt, profile)
                _lastAiNotice.value = result.noticeBanner

                repository.addMessage(
                    ChatMessageEntity(
                        isFromUser = false,
                        content = result.replyText,
                        languageCode = result.languageCode,
                        isOfflineGenerated = true,
                        statusNote = result.noticeBanner
                    )
                )

                val shouldSpeak = speakReplyOverride ?: profile.autoSpeakReplies
                if (shouldSpeak) {
                    ttsManager.speak(result.replyText, result.languageCode, profile.speechRate)
                }
            } finally {
                _isGeneratingReply.value = false
            }
        }
    }

    fun dismissAiError() {
        _aiErrorMessage.value = null
        _lastFailedPrompt.value = null
    }

    fun speakMessage(text: String, languageCode: String) {
        ttsManager.speak(text, languageCode, uiState.value.userProfile.speechRate)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun startVoiceListening() {
        ttsManager.stop()
        speechInputManager.startListening(uiState.value.userProfile.preferredLanguage)
    }

    fun stopVoiceListening() {
        speechInputManager.stopListening()
    }

    fun clearSpeechState() {
        speechInputManager.resetState()
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun addOrUpdateMemory(id: Long = 0L, title: String, content: String, category: String, importance: Int) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            if (id == 0L) {
                repository.addMemory(title, content, category, importance)
            } else {
                repository.updateMemory(
                    MemoryEntity(
                        id = id,
                        title = title.trim(),
                        content = content.trim(),
                        category = category.trim(),
                        importance = importance.coerceIn(1, 3)
                    )
                )
            }
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch { repository.deleteMemory(id) }
    }

    fun saveNote(id: Long = 0L, title: String, body: String, tag: String, isPinned: Boolean = false) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repository.saveNote(
                id = id,
                title = title.ifBlank { body.take(32) },
                body = body,
                tag = tag,
                isPinned = isPinned
            )
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch { repository.toggleNotePin(note) }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repository.deleteNote(id) }
    }

    fun saveReminder(id: Long = 0L, title: String, description: String, dueAtMillis: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveReminder(id, title, description, dueAtMillis)
        }
    }

    fun toggleReminderCompleted(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.setReminderCompleted(reminder.id, !reminder.isCompleted)
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch { repository.deleteReminder(id) }
    }

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch { prefsRepository.updateProfile(name, bio) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(language) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAutoSpeak(enabled) }
    }

    fun setForceOfflineMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setForceOfflineMode(enabled) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { prefsRepository.setSpeechRate(rate) }
    }

    fun setReminderNotifications(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setReminderNotifications(enabled) }
    }

    fun setBackendEndpoint(endpoint: String) {
        viewModelScope.launch {
            prefsRepository.setBackendEndpoint(endpoint)
            _backendConfig.value = _backendConfig.value.copy(
                endpointUrl = endpoint.trim().ifEmpty { UserProfile.DEFAULT_CLOUDFLARE_BACKEND_URL }
            )
        }
    }

    fun replayOnboarding() {
        viewModelScope.launch { prefsRepository.resetOnboarding() }
    }

    override fun onCleared() {
        super.onCleared()
        connectivityObserver.dispose()
        speechInputManager.stopListening()
        ttsManager.shutdown()
    }

    private data class BaseDataTuple(
        val profile: UserProfile,
        val networkOnline: Boolean,
        val messages: List<ChatMessageEntity>,
        val memories: List<MemoryEntity>,
        val notes: List<NoteEntity>
    )

    private data class VoiceStatusTuple(
        val speech: SpeechInputState,
        val speaking: Boolean,
        val sinhalaTts: Boolean,
        val generating: Boolean,
        val notice: String?
    )

    private data class ErrorAndConfigTuple(
        val errorMessage: String?,
        val lastFailedPrompt: String?,
        val loaded: Boolean,
        val config: PlaceholderGeminiBackendConfig
    )
}
