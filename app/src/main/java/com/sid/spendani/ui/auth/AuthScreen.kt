package com.sid.spendani.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sid.spendani.R
import com.sid.spendani.ui.components.NeonBackground
import com.sid.spendani.ui.components.NeonCard
import com.sid.spendani.ui.components.neonTitleStyle
import com.sid.spendani.ui.settings.LanguageSwitcher
import com.sid.spendani.ui.theme.NeonColors

@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var createAccount by rememberSaveable { mutableStateOf(false) }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    NeonBackground {
        Column(
            modifier = Modifier
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                LanguageSwitcher()
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.app_name),
                style = neonTitleStyle(MaterialTheme.typography.displayMedium),
            )
            Text(
                stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            NeonCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        stringResource(if (createAccount) R.string.auth_create_account else R.string.auth_sign_in),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; viewModel.clearMessages() },
                        label = { Text(stringResource(R.string.auth_email)) },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; viewModel.clearMessages() },
                        label = { Text(stringResource(R.string.auth_password)) },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = stringResource(
                                        if (showPassword) R.string.cd_hide_password else R.string.cd_show_password
                                    ),
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ui.errorRes?.let {
                        Text(stringResource(it), color = NeonColors.Pink, style = MaterialTheme.typography.bodyMedium)
                    }
                    ui.infoRes?.let {
                        Text(stringResource(it), color = NeonColors.Green, style = MaterialTheme.typography.bodyMedium)
                    }

                    Button(
                        onClick = { viewModel.submit(email, password, createAccount) },
                        enabled = !ui.loading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        if (ui.loading) {
                            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text(stringResource(if (createAccount) R.string.auth_create_account else R.string.auth_sign_in))
                        }
                    }

                    if (!createAccount) {
                        TextButton(
                            onClick = { viewModel.resetPassword(email) },
                            enabled = !ui.loading,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) { Text(stringResource(R.string.auth_forgot)) }
                    }
                }
            }

            TextButton(onClick = { createAccount = !createAccount; viewModel.clearMessages() }) {
                Text(
                    stringResource(if (createAccount) R.string.auth_have_account else R.string.auth_no_account),
                    color = NeonColors.Purple,
                )
            }
        }
    }
}

@Composable
fun ConfigMissingScreen() {
    NeonBackground {
        Column(
            modifier = Modifier.systemBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(80.dp))
            Text(stringResource(R.string.app_name), style = neonTitleStyle(MaterialTheme.typography.displayMedium))
            Spacer(Modifier.height(32.dp))
            NeonCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(R.string.config_missing_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = NeonColors.Amber,
                    )
                    Text(stringResource(R.string.config_missing_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
