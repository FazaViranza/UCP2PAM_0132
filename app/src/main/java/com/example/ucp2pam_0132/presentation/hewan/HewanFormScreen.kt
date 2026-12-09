package com.example.ucp2pam_0132.presentation.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.ui.platform.LocalFocusManager


private val defaultJenis = listOf(
    "Sapi",
    "Kambing",
    "Domba",
    "Ayam",
    "Bebek",
    "Kerbau"
)

private const val OTHER_TYPE = "Lainnya"

private fun parseBirthDate(input: String): String? {
    if (input.isEmpty()) return null

    if (input.length != 8 || !input.all { it.isDigit() }) {
        return null
    }

    return try {
        val inputFormat = SimpleDateFormat("ddMMyyyy", Locale.US).apply {
            isLenient = false
        }

        val parsedDate = inputFormat.parse(input) ?: return null

        val selectedDate = SimpleDateFormat(
            "yyyyMMdd",
            Locale.US
        ).format(parsedDate)

        val today = SimpleDateFormat(
            "yyyyMMdd",
            Locale.US
        ).format(Date())

        if (selectedDate > today) {
            return null
        }

        SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(parsedDate)

    } catch (_: Exception) {
        null
    }
}

private fun apiDateToInput(value: String?): String {
    if (value.isNullOrBlank()) return ""

    return try {
        val apiFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
        }

        val date = apiFormat.parse(value) ?: return ""

        SimpleDateFormat(
            "ddMMyyyy",
            Locale.US
        ).format(date)

    } catch (_: Exception) {
        ""
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled) expanded = !expanded
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            modifier = Modifier
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = enabled
                )
                .fillMaxWidth(),
            singleLine = true
        )

        ExposedDropdownMenu(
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


    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) {
                    expanded = true
                },
            label = { Text(label) },
            readOnly = true,
            enabled = enabled,
            singleLine = true,
            trailingIcon = {
                Text(
                    text = if (expanded) "▲" else "▼"
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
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
fun HewanFormScreen(
    hewan: Hewan? = null,
    jenisOptions: List<String> = emptyList(),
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

    var jenisManual by remember(hewan) {
        mutableStateOf("")
    }

    var pilihLainnya by remember(hewan) {
        mutableStateOf(false)
    }

    var tanggalLahir by remember(hewan) {
        mutableStateOf(apiDateToInput(hewan?.tanggalLahir))
    }

    var harga by remember(hewan) {
        mutableStateOf(hewan?.harga?.toString().orEmpty())
    }

    var status by remember(hewan) {
        mutableStateOf(hewan?.status ?: "tersedia")
    }

    val jenisList = remember(jenisOptions) {
        (defaultJenis + jenisOptions)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .sorted()
    }

    val finalJenis = if (pilihLainnya) {
        jenisManual.trim()
    } else {
        jenis.trim()
    }

    val parsedDate = parseBirthDate(tanggalLahir)
    val hargaValue = harga.toLongOrNull()

    val dateIsValid = tanggalLahir.isBlank() || parsedDate != null

    val canSave = nama.isNotBlank() &&
            finalJenis.isNotBlank() &&
            dateIsValid &&
            harga.isNotBlank() &&
            harga.all { it.isDigit() } &&
            hargaValue != null &&
            hargaValue >= 0 &&
            status in listOf("tersedia", "terjual")

    val primaryColor = colorResource(R.color.ternakku_primary)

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

        // Nama ternak: input manual
        OutlinedTextField(
            value = nama,
            onValueChange = {
                nama = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Nama Ternak")
            },
            singleLine = true,
            enabled = !isSaving
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        // Jenis ternak: dropdown
        DropdownField(
            label = "Jenis Ternak",
            value = if (pilihLainnya) OTHER_TYPE else jenis,
            options = jenisList + OTHER_TYPE,
            enabled = !isSaving,
            onSelected = { selected ->
                if (selected == OTHER_TYPE) {
                    pilihLainnya = true
                    jenis = ""
                    jenisManual = ""
                } else {
                    pilihLainnya = false
                    jenis = selected
                    jenisManual = ""
                }
            }
        )

        if (pilihLainnya) {
            Spacer(
                modifier = Modifier.height(
                    dimensionResource(R.dimen.spacing_small)
                )
            )

            OutlinedTextField(
                value = jenisManual,
                onValueChange = {
                    jenisManual = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Masukkan Jenis Ternak")
                },
                placeholder = {
                    Text("Contoh: Capybara")
                },
                singleLine = true,
                enabled = !isSaving
            )
        }

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_medium)
            )
        )

        // Tanggal lahir: DDMMYYYY, opsional
        OutlinedTextField(
            value = tanggalLahir,
            onValueChange = { input ->
                if (input.length <= 8 && input.all { it.isDigit() }) {
                    tanggalLahir = input
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Tanggal Lahir (DDMMYYYY)")
            },
            placeholder = {
                Text("Contoh: 09122026")
            },
            supportingText = {
                Text(
                    when {
                        tanggalLahir.isBlank() ->
                            "Opsional, boleh dikosongkan."

                        tanggalLahir.length < 8 ->
                            "Tanggal harus tepat 8 digit."

                        parsedDate == null ->
                            "Tanggal tidak valid atau melewati hari ini."

                        else ->
                            "Tanggal valid."
                    }
                )
            },
            isError = !dateIsValid,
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

        // Harga: angka bulat, tidak boleh minus
        OutlinedTextField(
            value = harga,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    harga = input
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Harga (Rupiah)")
            },
            placeholder = {
                Text("Contoh: 3000000")
            },
            supportingText = {
                Text("Masukkan angka tanpa titik atau koma. Harga 0 diperbolehkan.")
            },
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

        // Status: dropdown
        DropdownField(
            label = "Status",
            value = status,
            options = listOf("tersedia", "terjual"),
            enabled = !isSaving,
            onSelected = {
                status = it
            }
        )

        Spacer(
            modifier = Modifier.height(
                dimensionResource(R.dimen.spacing_large)
            )
        )

        Button(
            onClick = {
                if (!canSave || hargaValue == null) {
                    return@Button
                }

                onSave(
                    HewanRequest(
                        nama = nama.trim(),
                        jenis = finalJenis,
                        tanggal_lahir = parsedDate,
                        harga = hargaValue,
                        status = status
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            enabled = canSave && !isSaving
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = colorResource(R.color.ternakku_on_primary)
                )
            } else {
                Text(
                    if (hewan == null) {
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