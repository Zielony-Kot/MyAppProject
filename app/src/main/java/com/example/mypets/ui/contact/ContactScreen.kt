package com.example.mypets.ui.contact

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mypets.config.ClinicConfig
import com.example.mypets.domain.validation.Validators
import com.example.mypets.ui.AppViewModelProvider
import com.example.mypets.ui.common.SectionTitle
import com.example.mypets.ui.common.ValidatedTextField
import com.example.mypets.util.ClinicIntents
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
    viewModel: ContactViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ContactEvent.SendEmail -> {
                    if (ClinicIntents.sendEmail(context, event.subject, event.body)) {
                        viewModel.onEmailAppOpened()
                    } else {
                        snackbar.showSnackbar("Nie znaleziono aplikacji pocztowej. Napisz na ${ClinicConfig.EMAIL}")
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Kontakt z przychodnią") }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ClinicConfig.NAME, style = MaterialTheme.typography.titleMedium)
                        Text("Rejestracja: ${ClinicConfig.PHONE_DISPLAY}")
                        Text(ClinicConfig.OPENING_HOURS, style = MaterialTheme.typography.bodySmall)
                        // Połączenie jednym kliknięciem z rejestracją
                        Button(
                            onClick = {
                                if (!ClinicIntents.dialClinic(context)) {
                                    scope.launch { snackbar.showSnackbar("Brak aplikacji telefonu na tym urządzeniu") }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null)
                            Text("Zadzwoń do rejestracji", Modifier.padding(start = 8.dp))
                        }
                    }
                }

                SectionTitle("Napisz wiadomość")
                ValidatedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Imię i nazwisko *",
                    error = state.nameError,
                    leadingIcon = Icons.Default.Person,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )
                ValidatedTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Twój e-mail *",
                    error = state.emailError,
                    leadingIcon = Icons.Default.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                )
                ValidatedTextField(
                    value = state.subject,
                    onValueChange = viewModel::onSubjectChange,
                    label = "Temat *",
                    error = state.subjectError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    )
                )
                ValidatedTextField(
                    value = state.message,
                    onValueChange = viewModel::onMessageChange,
                    label = "Treść wiadomości *",
                    error = state.messageError,
                    helperText = "${state.message.length}/${Validators.MESSAGE_MAX}",
                    singleLine = false,
                    minLines = 5,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Button(
                    onClick = viewModel::submit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Text("Wyślij wiadomość", Modifier.padding(start = 8.dp))
                }
                Text(
                    "Wiadomość zostanie przygotowana w Twojej aplikacji pocztowej – wystarczy ją wysłać.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
