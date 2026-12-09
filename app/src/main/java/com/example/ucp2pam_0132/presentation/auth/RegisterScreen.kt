
package com.example.ucp2pam_0132.presentation.auth

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0132.R

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isRegistered) {
        if (uiState.isRegistered) {
            onRegisterSuccess()
            viewModel.resetRegisterState()
        }
    }

    val primaryColor = colorResource(R.color.ternakku_primary)
    val errorColor = colorResource(R.color.ternakku_error)

    val isEmailValid = Patterns.EMAIL_ADDRESS
        .matcher(uiState.email.trim()).matches()

    val isPasswordValid = uiState.password.length >= 8

    val isConfirmPasswordValid =
        uiState.confirmPassword == uiState.password

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineLarge,
            color = primaryColor
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        Text(
            text = stringResource(R.string.register_subtitle),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_extra_large)
            )
        )

        // USERNAME
        OutlinedTextField(
            value = uiState.username,
            onValueChange = viewModel::onUsernameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.username_label)) },
            placeholder = { Text(stringResource(R.string.username_hint)) },
            singleLine = true,
            enabled = !uiState.isLoading,
            isError = uiState.username.isBlank() &&
                    uiState.username.isNotEmpty(),
            supportingText = {
                if (uiState.username.isNotBlank()) {
                    Text("Username sudah diisi.")
                }
            }
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        // EMAIL
        OutlinedTextField(
            value = uiState.email,
            onValueChange = viewModel::onEmailChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.email_label)) },
            placeholder = { Text(stringResource(R.string.email_hint)) },
            singleLine = true,
            enabled = !uiState.isLoading,
            isError = uiState.email.isNotBlank() && !isEmailValid,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            supportingText = {
                if (uiState.email.isNotBlank() && !isEmailValid) {
                    Text(
                        "Masukkan email dengan format yang benar.",
                        color = errorColor
                    )
                }
            }
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        // PASSWORD
        OutlinedTextField(
            value = uiState.password,
            onValueChange = viewModel::onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.password_label)) },
            placeholder = { Text(stringResource(R.string.password_hint)) },
            singleLine = true,
            enabled = !uiState.isLoading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            isError = uiState.password.isNotEmpty() && !isPasswordValid,
            supportingText = {
                if (uiState.password.isNotEmpty() && !isPasswordValid) {
                    Text(
                        "Password minimal 8 karakter.",
                        color = errorColor
                    )
                } else {
                    Text("Password minimal 8 karakter.")
                }
            }
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        // CONFIRM PASSWORD
        OutlinedTextField(
            value = uiState.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(R.string.confirm_password_label))
            },
            placeholder = {
                Text(stringResource(R.string.confirm_password_hint))
            },
            singleLine = true,
            enabled = !uiState.isLoading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            isError = uiState.confirmPassword.isNotBlank() &&
                    !isConfirmPasswordValid,
            supportingText = {
                if (uiState.confirmPassword.isNotBlank()) {
                    if (isConfirmPasswordValid) {
                        Text("Password cocok.")
                    } else {
                        Text(
                            "Password tidak sama.",
                            color = errorColor
                        )
                    }
                }
            }
        )

        // BACKEND ERROR
        uiState.errorMessage?.let { message ->
            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            Text(
                text = message,
                color = errorColor,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // SUCCESS MESSAGE
        uiState.successMessage?.let { message ->
            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            Text(
                text = message,
                color = primaryColor,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        // REGISTER BUTTON
        Button(
            onClick = viewModel::register,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            enabled = uiState.canRegister && !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.icon_size)
                    ),
                    color = colorResource(R.color.ternakku_on_primary),
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.register_button))
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        TextButton(
            onClick = onNavigateToLogin,
            enabled = !uiState.isLoading
        ) {
            Text(stringResource(R.string.go_to_login))
        }
    }
}
