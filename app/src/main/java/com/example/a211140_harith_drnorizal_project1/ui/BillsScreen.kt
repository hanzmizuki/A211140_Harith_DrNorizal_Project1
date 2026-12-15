package com.example.a211140_harith_drnorizal_project1.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a211140_harith_drnorizal_project1.R
import com.example.a211140_harith_drnorizal_project1.data.AquaFlowUiState
import com.example.a211140_harith_drnorizal_project1.data.Bill
import com.example.a211140_harith_drnorizal_project1.data.DataSource
import com.example.a211140_harith_drnorizal_project1.data.UserProfile
import com.example.a211140_harith_drnorizal_project1.ui.components.Badge
import com.example.a211140_harith_drnorizal_project1.ui.components.BottomNavSpace
import com.example.a211140_harith_drnorizal_project1.ui.components.DetailRow
import com.example.a211140_harith_drnorizal_project1.ui.components.IconCircle
import com.example.a211140_harith_drnorizal_project1.ui.components.formatRm
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme

// LAB 4: BILLS SCREEN
// Tekan satu bil -> onBillClick(bill.id) -> NavHost navigate ke "BillDetail/{billId}"
@Composable
fun BillsScreen(
    uiState: AquaFlowUiState,
    onBillClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = BottomNavSpace)
    ) {
        // jumlah tertunggak (berubah bila bil dibayar dalam Bill Detail)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Outstanding balance", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = formatRm(uiState.outstanding),
                    color = colors.primary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(text = "Account ${uiState.profile.accountNo}", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Bill history", color = colors.primary, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        uiState.bills.forEach { bill ->
            BillItem(bill = bill, onClick = { onBillClick(bill.id) })
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun BillItem(bill: Bill, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircle(iconRes = R.drawable.bill)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = bill.month, color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
                Text(text = "Due ${bill.dueDate}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = formatRm(bill.amount), color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                PaidBadge(isPaid = bill.isPaid)
            }
        }
    }
}

@Composable
fun PaidBadge(isPaid: Boolean) {
    val colors = MaterialTheme.colorScheme
    if (isPaid) {
        Badge(text = "Paid", containerColor = colors.primary, contentColor = colors.onPrimary)
    } else {
        Badge(text = "Unpaid", containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer)
    }
}

// LAB 4: BILL DETAIL SCREEN
// billId diambil dari route argument, kemudian cari bil tu dalam uiState.bills
@Composable
fun BillDetailScreen(
    billId: Int,
    uiState: AquaFlowUiState,
    onPayClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val bill = uiState.bills.find { it.id == billId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = BottomNavSpace)
    ) {
        if (bill == null) {
            Text(text = "Bill not found.", color = colors.error, style = MaterialTheme.typography.bodyLarge)
            return@Column
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = bill.month, color = colors.primary, style = MaterialTheme.typography.titleLarge)
                        Text(text = "Bill #${bill.id}", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    PaidBadge(isPaid = bill.isPaid)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = formatRm(bill.amount), color = colors.onSurface, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                DetailRow(label = "Account holder", value = uiState.profile.name)
                DetailRow(label = "Account no.", value = uiState.profile.accountNo)
                DetailRow(label = "Meter no.", value = uiState.profile.meterNo)
                DetailRow(label = "Water used", value = "%,d L".format(bill.litresUsed))
                DetailRow(label = "Due date", value = bill.dueDate)

                Spacer(modifier = Modifier.height(16.dp))

                if (!bill.isPaid) {
                    Button(onClick = { onPayClick(bill.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Pay ${formatRm(bill.amount)}", style = MaterialTheme.typography.labelLarge)
                    }
                    if (uiState.isRewardsMember) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pay on time to earn +${DataSource.POINTS_PAY_BILL} points",
                            color = colors.primary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                } else {
                    Text(
                        text = "This bill has been paid. Thank you!",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BillsScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BillsScreen(uiState = AquaFlowUiState(), onBillClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BillDetailScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BillDetailScreen(
                billId = 1,
                uiState = AquaFlowUiState(profile = UserProfile("John Smith", "ASI12313", "Bangi", "MTR-0098712")),
                onPayClick = {}
            )
        }
    }
}
