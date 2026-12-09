package com.example.ucp2pam_0132.presentation.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ucp2pam_0132.R
import com.example.ucp2pam_0132.domain.model.Hewan

@Composable
fun HewanDetailScreen(
    id: Int,
    viewModel: HewanViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleteSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(id) {
        viewModel.loadHewanById(id)
    }

    LaunchedEffect(uiState.successMessage) {
        if (
            uiState.successMessage != null &&
            uiState.selectedHewan == null
        ) {
            onDeleteSuccess()
            viewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding))
    ) {
        Text(
            text = stringResource(R.string.hewan_detail_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colorResource(R.color.ternakku_primary)
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null -> {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    color = colorResource(R.color.ternakku_error)
                )

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.spacing_medium)
                    )
                )

                OutlinedButton(onClick = onBack) {
                    Text(stringResource(R.string.back_button))
                }
            }

            uiState.selectedHewan != null -> {
                HewanDetailContent(
                    hewan = uiState.selectedHewan!!,
                    onEdit = {
                        onEdit(id)
                    },
                    onDelete = {
                        viewModel.deleteHewan(id)
                    },
                    isSaving = uiState.isSaving
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.back_button))
        }
    }
}

@Composable
private fun HewanDetailContent(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isSaving: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.card_padding)
            )
        ) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.headlineSmall,
                color = colorResource(R.color.ternakku_primary)
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_large)
                )
            )

            DetailRow(
                label = stringResource(R.string.detail_jenis),
                value = hewan.jenis
            )

            DetailRow(
                label = stringResource(R.string.detail_tanggal_lahir),
                value = hewan.tanggalLahir ?: "Belum diisi"
            )

            DetailRow(
                label = stringResource(R.string.detail_harga),
                value = stringResource(
                    R.string.hewan_price_label,
                    hewan.harga
                )
            )

            DetailRow(
                label = stringResource(R.string.detail_status),
                value = hewan.status
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_large)
                )
            )

            Button(
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                Text(stringResource(R.string.edit_button))
            }

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(R.string.delete_button))
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical = dimensionResource(R.dimen.spacing_small)
            )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}