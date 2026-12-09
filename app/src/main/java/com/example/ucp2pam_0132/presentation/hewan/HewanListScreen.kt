package com.example.ucp2pam_0132.presentation.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
fun HewanListScreen(
    viewModel: HewanViewModel,
    onAddHewan: () -> Unit,
    onHewanClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding))
    ) {
        Text(
            text = stringResource(R.string.hewan_list_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colorResource(R.color.ternakku_primary)
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        Button(
            onClick = onAddHewan,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.add_hewan_button))
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                color = colorResource(R.color.ternakku_error),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            OutlinedButton(
                onClick = {
                    viewModel.clearMessages()
                    viewModel.loadHewan()
                }
            ) {
                Text(stringResource(R.string.retry_button))
            }
        }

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

            uiState.hewanList.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(stringResource(R.string.empty_hewan_list))
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.spacing_medium)
                    )
                ) {
                    items(
                        items = uiState.hewanList,
                        key = { hewan -> hewan.id }
                    ) { hewan ->
                        HewanItem(
                            hewan = hewan,
                            onClick = {
                                onHewanClick(hewan.id)
                            },
                            onDelete = {
                                viewModel.deleteHewan(hewan.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanItem(
    hewan: Hewan,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.ternakku_surface)
        )
    ) {
        Column(
            modifier = Modifier.padding(
                dimensionResource(R.dimen.card_padding)
            )
        ) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            Text(
                text = stringResource(
                    R.string.hewan_type_label,
                    hewan.jenis
                )
            )

            Text(
                text = stringResource(
                    R.string.hewan_birth_label,
                    hewan.tanggalLahir ?: "Belum diisi"
                )
            )

            Text(
                text = stringResource(
                    R.string.hewan_price_label,
                    hewan.harga
                )
            )

            Text(
                text = stringResource(
                    R.string.hewan_status_label,
                    hewan.status
                )
            )

            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDelete
                ) {
                    Text(stringResource(R.string.delete_button))
                }
            }
        }
    }
}