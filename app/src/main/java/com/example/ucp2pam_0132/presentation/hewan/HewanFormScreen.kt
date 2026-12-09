package com.example.ucp2pam_0132.presentation.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.ucp2pam_0132.R
import com.example.ucp2pam_0132.data.remote.dto.HewanRequest
import com.example.ucp2pam_0132.domain.model.Hewan

@Composable
fun HewanFormScreen(
    hewan: Hewan? = null,
    isSaving: Boolean = false,
    onSave: (HewanRequest) -> Unit,
    onBack: () -> Unit
) {
    var nama by remember(hewan) {
        mutableStateOf(hewan?.nama.orEmpty())
    }
    var jenis by remember(hewan) {
        mutableStateOf(hewan?.jenis.orEmpty())
    }
    var tanggalLahir by remember(hewan) {
        mutableStateOf(hewan?.tanggalLahir.orEmpty())
    }
    var harga by remember(hewan) {
        mutableStateOf(hewan?.harga?.toString().orEmpty())
    }
    var status by remember(hewan) {
        mutableStateOf(hewan?.status.orEmpty())
    }
    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val primaryColor = colorResource(R.color.ternakku_primary)

    val requiredError = stringResource(R.string.form_required_error)
    val invalidPriceError = stringResource(R.string.invalid_price_error)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = if (hewan == null) {
                stringResource(R.string.add_hewan_title)
            } else {
                stringResource(R.string.edit_hewan_title)
            },
            style = MaterialTheme.typography.headlineMedium,
            color = primaryColor
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.nama_label)) },
            singleLine = true,
            enabled = !isSaving
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        OutlinedTextField(
            value = jenis,
            onValueChange = { jenis = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.jenis_label)) },
            placeholder = {
                Text(stringResource(R.string.jenis_hint))
            },
            singleLine = true,
            enabled = !isSaving
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        OutlinedTextField(
            value = tanggalLahir,
            onValueChange = { tanggalLahir = it },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(R.string.tanggal_lahir_label))
            },
            placeholder = {
                Text(stringResource(R.string.tanggal_lahir_hint))
            },
            singleLine = true,
            enabled = !isSaving
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        OutlinedTextField(
            value = harga,
            onValueChange = { harga = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.harga_label)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            enabled = !isSaving
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        OutlinedTextField(
            value = status,
            onValueChange = { status = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.status_label)) },
            placeholder = {
                Text(stringResource(R.string.status_hint))
            },
            singleLine = true,
            enabled = !isSaving
        )

        errorMessage?.let { message ->
            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            Text(
                text = message,
                color = colorResource(R.color.ternakku_error),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        Button(
            onClick = {
                val hargaValue = harga.toLongOrNull()

                errorMessage = when {
                    nama.isBlank() ||
                            jenis.isBlank() ||
                            tanggalLahir.isBlank() ||
                            harga.isBlank() ||
                            status.isBlank() -> {
                        requiredError
                    }

                    hargaValue == null || hargaValue < 0 -> {
                        invalidPriceError
                    }

                    else -> null
                }

                if (errorMessage == null && hargaValue != null) {
                    onSave(
                        HewanRequest(
                            nama = nama.trim(),
                            jenis = jenis.trim(),
                            tanggal_lahir = tanggalLahir.trim(),
                            harga = hargaValue,
                            status = status.trim()
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            enabled = !isSaving
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = colorResource(R.color.ternakku_on_primary)
                )
            } else {
                Text(
                    text = if (hewan == null) {
                        stringResource(R.string.save_hewan_button)
                    } else {
                        stringResource(R.string.update_hewan_button)
                    }
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_small)
            )
        )

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text(stringResource(R.string.back_button))
        }
    }
}
