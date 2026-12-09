package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.routes.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.HewanFormState
import com.example.ternakku.viewmodel.PenyediaViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        FormHewanBody(
            formState = viewModel.formState,
            onValueChange = viewModel::updateForm,
            onSaveClick = { viewModel.saveHewan(navigateBack) },
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            modifier = modifier.padding(innerPadding)
        )
    }
}

@Composable
fun FormHewanBody(
    formState: HewanFormState,
    onValueChange: (HewanFormState) -> Unit,
    onSaveClick: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var expandedJenis by remember { mutableStateOf(false) }
    val daftarJenisHewan = listOf(
        "Sapi", "Kerbau", "Kuda", "Kambing",
        "Domba", "Babi", "Ayam", "Bebek / Itik",
        "Burung Puyuh", "Kelinci", "Ikan Lele", "Ikan Nila",
        "Ikan Gurami", "Udang", "Lebah Madu", "Lainnya"
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val isNamaTrailingSpace = formState.nama.endsWith(" ")
        OutlinedTextField(
            value = formState.nama,
            onValueChange = { input ->
                if (!input.startsWith(" ") && input.all { it.isLetter() || it.isWhitespace() }) {
                    onValueChange(formState.copy(nama = input))
                }
            },
            label = { Text(stringResource(R.string.label_nama_hewan)) },
            isError = isNamaTrailingSpace,
            supportingText = {
                if (isNamaTrailingSpace) {
                    Text(stringResource(R.string.error_trailing_space))
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        ExposedDropdownMenuBox(
            expanded = expandedJenis,
            onExpandedChange = { expandedJenis = !expandedJenis }
        ) {
            OutlinedTextField(
                value = formState.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.label_jenis_hewan)) },
                placeholder = { Text(stringResource(R.string.placeholder_jenis_hewan)) },
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJenis)
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedJenis,
                onDismissRequest = { expandedJenis = false }
            ) {
                daftarJenisHewan.forEach { jenis ->
                    DropdownMenuItem(
                        text = { Text(jenis) },
                        onClick = {
                            onValueChange(formState.copy(jenis = jenis))
                            expandedJenis = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = formState.tanggalLahir,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_tanggal_lahir)) },
            placeholder = { Text(stringResource(R.string.placeholder_tanggal_lahir)) },
            shape = RoundedCornerShape(16.dp),
            trailingIcon = {
                Row {
                    if (formState.tanggalLahir.isNotEmpty()) {
                        IconButton(onClick = { onValueChange(formState.copy(tanggalLahir = "")) }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.hapus_tanggal))
                        }
                    }
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pilih_tanggal))
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = formState.harga,
            onValueChange = { input ->
                val clean = input.filter { it.isDigit() }.trimStart('0')
                val nilai = clean.toLongOrNull() ?: 0L
                if (clean.isEmpty() || nilai <= 2_000_000_000L) {
                    onValueChange(formState.copy(harga = clean))
                }
            },
            label = { Text(stringResource(R.string.label_harga)) },
            prefix = { Text(stringResource(R.string.prefix_rp)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text(stringResource(R.string.label_status), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("tersedia", "terjual").forEach { opsi ->
                FilterChip(
                    selected = formState.status == opsi,
                    onClick = { onValueChange(formState.copy(status = opsi)) },
                    label = { Text(opsi.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSaveClick,
            enabled = formState.isEntryValid && !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.simpan))
            }
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = remember {
            val local = Calendar.getInstance()
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = parseDateToMillis(formState.tanggalLahir),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatted = formatMillisToDate(millis)
                        onValueChange(formState.copy(tanggalLahir = formatted))
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

private fun parseDateToMillis(dateStr: String): Long? {
    if (dateStr.isBlank()) return null
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        formatter.parse(dateStr)?.time
    } catch (_: Exception) {
        null
    }
}