package com.example.mypets.ui.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mypets.data.repository.AuthRepository
import com.example.mypets.domain.validation.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactUiState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val subjectError: String? = null,
    val messageError: String? = null
)

/** Jednorazowe zdarzenia dla UI (nie stan – nie powtarzają się po obrocie ekranu). */
sealed interface ContactEvent {
    data class SendEmail(val subject: String, val body: String) : ContactEvent
}

class ContactViewModel(authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ContactUiState(email = authRepository.currentUserEmail.orEmpty())
    )
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    private val _events = Channel<ContactEvent>(Channel.BUFFERED)
    val events: Flow<ContactEvent> = _events.receiveAsFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, nameError = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null) }
    fun onSubjectChange(v: String) = _uiState.update { it.copy(subject = v, subjectError = null) }
    fun onMessageChange(v: String) =
        _uiState.update { it.copy(message = v.take(Validators.MESSAGE_MAX), messageError = null) }

    fun submit() {
        val s = _uiState.value
        val nameError = Validators.personName(s.name)
        val emailError = Validators.email(s.email)
        val subjectError = Validators.subject(s.subject)
        val messageError = Validators.message(s.message)
        if (listOf(nameError, emailError, subjectError, messageError).any { it != null }) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    subjectError = subjectError,
                    messageError = messageError
                )
            }
            return
        }
        viewModelScope.launch {
            _events.send(ContactEvent.SendEmail(subject = s.subject.trim(), body = buildBody(s)))
        }
    }

    /** Wywoływane po otwarciu aplikacji pocztowej – czyścimy temat i treść. */
    fun onEmailAppOpened() = _uiState.update { it.copy(subject = "", message = "") }

    companion object {
        fun buildBody(s: ContactUiState): String = buildString {
            appendLine(s.message.trim())
            appendLine()
            appendLine("—")
            appendLine("Od: ${s.name.trim()}")
            append("E-mail do odpowiedzi: ${s.email.trim()}")
        }
    }
}
