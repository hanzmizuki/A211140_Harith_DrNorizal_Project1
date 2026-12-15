package com.example.a211140_harith_drnorizal_project1.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a211140_harith_drnorizal_project1.R
import com.example.a211140_harith_drnorizal_project1.data.AquaFlowUiState
import com.example.a211140_harith_drnorizal_project1.data.DataSource
import com.example.a211140_harith_drnorizal_project1.data.LeakReport
import com.example.a211140_harith_drnorizal_project1.data.ReportStatus
import com.example.a211140_harith_drnorizal_project1.data.ReportType
import com.example.a211140_harith_drnorizal_project1.ui.components.Badge
import com.example.a211140_harith_drnorizal_project1.ui.components.BottomNavSpace
import com.example.a211140_harith_drnorizal_project1.ui.components.IconCircle
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme

// PROJECT 1: REPORT SCREEN (Form Input)
// Input borang disimpan dalam composable (state UI sementara).
// Tekan Submit -> onSubmit(...) -> ViewModel.addReport() -> NavHost bawa ke My Reports.
@Composable
fun ReportLeakScreen(
    defaultLocation: String,
    isRewardsMember: Boolean,
    onSubmit: (ReportType, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    // STATE UI borang (rememberSaveable: tak hilang bila skrin diputar)
    var selectedType by rememberSaveable { mutableStateOf(ReportType.PipeLeak) }
    var location by rememberSaveable { mutableStateOf(defaultLocation) }
    var description by rememberSaveable { mutableStateOf("") }
    var locationError by rememberSaveable { mutableStateOf(false) }
    var descriptionError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = BottomNavSpace)
    ) {
        // Kenapa lapor? (kaitan SDG 6)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Every drop counts", color = colors.primary, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Leaking pipes waste clean, treated water. Report it so it can be fixed faster (SDG 6).",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "What's the problem?", color = colors.primary, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                // FilterChip: pilih satu jenis masalah (scroll ke tepi kalau tak muat)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        locationError = false
                    },
                    label = { Text("Location") },
                    placeholder = { Text("e.g. Jalan 3/1, Bangi") },
                    singleLine = true,
                    isError = locationError,
                    shape = MaterialTheme.shapes.small,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                if (locationError) {
                    Text(text = "Please enter the location.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        descriptionError = false
                    },
                    label = { Text("Description") },
                    placeholder = { Text("e.g. Water flowing from a broken pipe") },
                    minLines = 3,
                    isError = descriptionError,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
                if (descriptionError) {
                    Text(text = "Please describe the problem.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        locationError = location.isBlank()
                        descriptionError = description.isBlank()
                        if (!locationError && !descriptionError) {
                            onSubmit(selectedType, location.trim(), description.trim())
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Submit report", style = MaterialTheme.typography.labelLarge)
                }
                if (isRewardsMember) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "+${DataSource.POINTS_REPORT} points for every report",
                        color = colors.primary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

// PROJECT 1: MY REPORTS SCREEN (Summary List)
// Papar semua laporan dari uiState.reports. Laporan yang baru di-ADD terus keluar paling atas.
@Composable
fun ReportsScreen(
    uiState: AquaFlowUiState,
    onNewReportClick: () -> Unit,
    onAdvanceStatus: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val resolved = uiState.reports.count { it.status == ReportStatus.Resolved }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = BottomNavSpace)
    ) {
        // Ringkasan (dikira terus dari list dalam ViewModel)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Active", style = MaterialTheme.typography.labelLarge)
                    Text(text = "${uiState.activeReports}", color = colors.primary, style = MaterialTheme.typography.headlineSmall)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Resolved", style = MaterialTheme.typography.labelLarge)
                    Text(text = "$resolved", color = colors.primary, style = MaterialTheme.typography.headlineSmall)
                }
                Button(onClick = onNewReportClick) {
                    Text(text = "New report", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Report history", color = colors.primary, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.reports.isEmpty()) {
            Text(text = "No reports yet.", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }

        uiState.reports.forEach { report ->
            ReportItem(report = report, onAdvanceStatus = { onAdvanceStatus(report.id) })
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun ReportItem(report: LeakReport, onAdvanceStatus: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconCircle(iconRes = R.drawable.info)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = report.type.label, color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
                    Text(text = "#${report.id} · ${report.date}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                StatusBadge(status = report.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = report.location, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
            Text(text = report.description, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)

            // butang tukar status (simulasi pihak berkuasa update laporan)
            if (report.status != ReportStatus.Resolved) {
                Spacer(modifier = Modifier.height(8.dp))
                FilledTonalButton(onClick = onAdvanceStatus, modifier = Modifier.align(Alignment.End)) {
                    Text(
                        text = if (report.status == ReportStatus.Pending) "Mark in progress" else "Mark resolved",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: ReportStatus) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        ReportStatus.Pending -> Badge(status.label, colors.tertiaryContainer, colors.onTertiaryContainer)
        ReportStatus.InProgress -> Badge(status.label, colors.secondary, colors.onSecondary)
        ReportStatus.Resolved -> Badge(status.label, colors.primary, colors.onPrimary)
    }
}

@Preview(showBackground = true)
@Composable
fun ReportLeakScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ReportLeakScreen(defaultLocation = "Bangi", isRewardsMember = true, onSubmit = { _, _, _ -> })
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ReportsScreen(uiState = AquaFlowUiState(), onNewReportClick = {}, onAdvanceStatus = {})
        }
    }
}
