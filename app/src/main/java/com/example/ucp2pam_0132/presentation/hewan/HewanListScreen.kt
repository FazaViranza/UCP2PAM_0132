
package com.example.ucp2pam_0132.presentation.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.ucp2pam_0132.R
import com.example.ucp2pam_0132.domain.model.Hewan

@Composable
fun HewanListScreen(
    viewModel: HewanViewModel,
    onAddHewan: () -> Unit,
    onHewanClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedJenis by remember { mutableStateOf("Semua jenis") }
    var selectedStatus by remember { mutableStateOf("Semua status") }
    var minHarga by remember { mutableStateOf("") }
    var maxHarga by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    val jenisOptions = listOf("Semua jenis") +
            uiState.hewanList
                .map { it.jenis }
                .distinctBy { it.lowercase() }
                .sorted()

    val statusOptions = listOf(
        "Semua status",
        "tersedia",
        "terjual"
    )

    val minHargaValue = minHarga.toLongOrNull()
    val maxHargaValue = maxHarga.toLongOrNull()

    val hargaRangeInvalid =
        minHargaValue != null &&
                maxHargaValue != null &&
                minHargaValue > maxHargaValue

    val filteredHewan = uiState.hewanList.filter { hewan ->

        val queryMatches =
            searchQuery.isBlank() ||
                    hewan.nama.contains(searchQuery, ignoreCase = true) ||
                    hewan.jenis.contains(searchQuery, ignoreCase = true) ||
                    hewan.status.contains(searchQuery, ignoreCase = true)

        val jenisMatches =
            selectedJenis == "Semua jenis" ||
                    hewan.jenis.equals(selectedJenis, ignoreCase = true)

        val statusMatches =
            selectedStatus == "Semua status" ||
                    hewan.status.equals(selectedStatus, ignoreCase = true)

        val minMatches =
            minHargaValue == null || hewan.harga >= minHargaValue

        val maxMatches =
            maxHargaValue == null || hewan.harga <= maxHargaValue

        queryMatches &&
                jenisMatches &&
                statusMatches &&
                minMatches &&
                maxMatches &&
                !hargaRangeInvalid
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

        // SEARCH
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Cari ternak") },
            placeholder = {
                Text("Nama, jenis, atau status...")
            },
            singleLine = true
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_small)
            )
        )

        // FILTER JENIS DAN STATUS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_small)
            )
        ) {
            FilterDropdown(
                label = "Jenis",
                value = selectedJenis,
                options = jenisOptions,
                modifier = Modifier.weight(1f),
                onSelected = { selectedJenis = it }
            )

            FilterDropdown(
                label = "Status",
                value = selectedStatus,
                options = statusOptions,
                modifier = Modifier.weight(1f),
                onSelected = { selectedStatus = it }
            )
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_small)
            )
        )

        // FILTER HARGA
        Text(
            text = "Rentang Harga (Rp)",
            style = MaterialTheme.typography.titleSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_small)
            )
        ) {
            OutlinedTextField(
                value = minHarga,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        minHarga = it
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Minimum") },
                placeholder = { Text("0") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )

            OutlinedTextField(
                value = maxHarga,
                onValueChange = {
                    if (it.all { char -> char.isDigit() }) {
                        maxHarga = it
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Maksimum") },
                placeholder = { Text("Tanpa batas") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true
            )
        }

        if (hargaRangeInvalid) {
            Text(
                text = "Harga minimum tidak boleh melebihi maksimum.",
                color = colorResource(R.color.ternakku_error),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_small)
            )
        )

        // RESET FILTER
        OutlinedButton(
            onClick = {
                searchQuery = ""
                selectedJenis = "Semua jenis"
                selectedStatus = "Semua status"
                minHarga = ""
                maxHarga = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset Search & Filter")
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

            filteredHewan.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Tidak ada ternak yang cocok dengan pencarian."
                    )
                }
            }

            else -> {
                Text(
                    text = "${filteredHewan.size} dari ${uiState.hewanList.size} ternak",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.spacing_small)
                    )
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.spacing_medium)
                    )
                ) {
                    items(
                        items = filteredHewan,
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
private fun FilterDropdown(
    label: String,
    value: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            readOnly = true,
            singleLine = true,
            trailingIcon = {
                Text(if (expanded) "▲" else "▼")
            }
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    expanded = !expanded
                }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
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
