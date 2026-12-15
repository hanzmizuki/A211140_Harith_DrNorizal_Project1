package com.example.a211140_harith_drnorizal_project1.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a211140_harith_drnorizal_project1.R
import com.example.a211140_harith_drnorizal_project1.data.AquaFlowUiState
import com.example.a211140_harith_drnorizal_project1.ui.components.BottomNavSpace
import com.example.a211140_harith_drnorizal_project1.ui.components.Chip
import com.example.a211140_harith_drnorizal_project1.ui.components.DetailRow
import com.example.a211140_harith_drnorizal_project1.ui.components.ExpandIcon
import com.example.a211140_harith_drnorizal_project1.ui.components.UsageProgressBar
import com.example.a211140_harith_drnorizal_project1.ui.components.formatLitres
import com.example.a211140_harith_drnorizal_project1.ui.components.formatRm
import com.example.a211140_harith_drnorizal_project1.ui.components.smoothResize
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme

// LAB 4: HOME SCREEN
// Skrin ni tak simpan data sendiri. Semua data datang dari uiState (ViewModel),
// dan butang panggil lambda supaya NavHost yang buat navigation.
@Composable
fun HomeScreen(
    uiState: AquaFlowUiState,
    onManageClick: () -> Unit,
    onProfileClick: () -> Unit,
    onUsageClick: () -> Unit,
    onBillsClick: () -> Unit,
    onRewardsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = BottomNavSpace)
    ) {
        HeaderSection(
            name = uiState.profile.name,
            points = uiState.points,
            isVerified = uiState.profile.isVerified,
            onProfileClick = onProfileClick
        )
        Spacer(modifier = Modifier.height(16.dp))
        AccountCard(uiState = uiState, onManageClick = onManageClick, onBillsClick = onBillsClick)
        Spacer(modifier = Modifier.height(16.dp))
        UsageSummaryCard(uiState = uiState, onUsageClick = onUsageClick)
        Spacer(modifier = Modifier.height(16.dp))
        RewardsCard(isMember = uiState.isRewardsMember, onRewardsClick = onRewardsClick)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

//HEADER APP
@Composable
fun HeaderSection(
    name: String,
    points: Int,
    isVerified: Boolean,
    onProfileClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val headerShape = MaterialTheme.shapes.large.copy(
        topStart = CornerSize(0.dp),
        topEnd = CornerSize(0.dp)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(headerShape)
            .background(colors.primaryContainer)   // #0072DD (core colour)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column {
            // Nama aqua
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.aqua),
                    contentDescription = "AquaFlow logo",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AquaFlow",
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "A211140 Harith",
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.onPrimaryContainer.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            //profile,unverified,coin and mail part
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LAB 4: tekan chip -> pergi ke Profile screen
                Chip(
                    text = "Profile",
                    filled = false,
                    chipColor = colors.onPrimaryContainer,
                    onClick = onProfileClick
                )
                // LAB 4: "Unverified" hilang bila profile dah ada email yang sah
                if (!isVerified) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Chip(
                        text = "Unverified",
                        filled = true,
                        chipColor = colors.tertiaryContainer,      // oren dari tema (tertiary)
                        textColor = colors.onTertiaryContainer,
                        onClick = onProfileClick                   // tekan untuk verify kat Profile
                    )
                }
                Spacer(modifier = Modifier.weight(1f)) //push ke kanan

                // coin (LAB 4: point datang dari ViewModel)
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.surface)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.coin),
                        contentDescription = "Point",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "$points", color = colors.primary, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Image(
                    painter = painterResource(id = R.drawable.noti),
                    contentDescription = "Notifications",
                    colorFilter = ColorFilter.tint(colors.onPrimaryContainer),
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome Back,",
                color = colors.onPrimaryContainer.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic
            )
            // LAB 4: nama dari ViewModel, bukan hardcode lagi
            Text(
                text = name,
                color = colors.onPrimaryContainer,
                style = MaterialTheme.typography.headlineSmall,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

//Account Card
//  ElevatedCard + tekan kad untuk expand/collapse butiran akaun
@Composable
fun AccountCard(
    uiState: AquaFlowUiState,
    onManageClick: () -> Unit,
    onBillsClick: () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val profile = uiState.profile
    // FIX: firstOrNull() supaya app tak crash kalau senarai bil kosong
    val latestBill = uiState.bills.firstOrNull()

    ElevatedCard(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .smoothResize()   // animateContentSize: kad membesar/mengecil dengan lancar
                .padding(20.dp)
        ) {
            //button inside card named "Manage" -> LAB 4: pergi ke Profile screen
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "My Account (1)",
                    color = colors.primary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onManageClick,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(text = "Manage", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Row: logo (Image) + nama/akaun + jumlah tertunggak + anak panah
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = profile.name, color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
                    Text(text = profile.accountNo, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Text(text = formatRm(uiState.outstanding), color = colors.onSurface, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.width(4.dp))
                ExpandIcon(expanded = expanded)
            }

            // expanded
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = colors.surfaceContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        DetailRow(label = "Address", value = profile.address)
                        DetailRow(label = "Meter no.", value = profile.meterNo)
                        if (latestBill != null) {
                            DetailRow(label = "Last bill", value = formatRm(latestBill.amount))
                            DetailRow(label = "Due date", value = latestBill.dueDate)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = onBillsClick,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(text = "View my bills", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// LAB 4: ringkasan usage sahaja. Tracker penuh dipindah ke Usage screen.
@Composable
fun UsageSummaryCard(uiState: AquaFlowUiState, onUsageClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isOverGoal = uiState.monthLitres > uiState.monthlyGoal

    val animatedProgress by animateFloatAsState(targetValue = uiState.progress, label = "home progress")
    val animatedBarColor by animateColorAsState(
        targetValue = if (isOverGoal) colors.error else colors.primary,
        label = "home bar color"
    )

    ElevatedCard(
        onClick = onUsageClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Water Usage",
                    color = colors.primary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onUsageClick) {
                    Text(text = "Open tracker", style = MaterialTheme.typography.labelLarge)
                }
            }
            Text(
                text = "${formatLitres(uiState.monthLitres)} L of ${formatLitres(uiState.monthlyGoal)} L this month",
                color = colors.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            UsageProgressBar(progress = animatedProgress, barColor = animatedBarColor)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${uiState.percentUsed}% of goal used",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}


// LAB 4: "Join now" sekarang bawa ke Rewards screen
/* REWARDS CARD  */
@Composable
fun RewardsCard(isMember: Boolean, onRewardsClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onRewardsClick,
        colors = CardDefaults.cardColors(
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "AquaRewardS", color = colors.primary, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isMember) "You're a member. Keep collecting points!"
                    else "Earn reward points from simple activities.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRewardsClick,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(text = if (isMember) "View rewards" else "Join now", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Image(
                painter = painterResource(id = R.drawable.giftpromo),
                contentDescription = "Reward gift",
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                uiState = AquaFlowUiState(),
                onManageClick = {},
                onProfileClick = {},
                onUsageClick = {},
                onBillsClick = {},
                onRewardsClick = {}
            )
        }
    }
}
