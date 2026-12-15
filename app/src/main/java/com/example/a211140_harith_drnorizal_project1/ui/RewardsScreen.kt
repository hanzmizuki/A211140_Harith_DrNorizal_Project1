package com.example.a211140_harith_drnorizal_project1.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a211140_harith_drnorizal_project1.R
import com.example.a211140_harith_drnorizal_project1.data.AquaFlowUiState
import com.example.a211140_harith_drnorizal_project1.data.DataSource
import com.example.a211140_harith_drnorizal_project1.data.Reward
import com.example.a211140_harith_drnorizal_project1.ui.components.Badge
import com.example.a211140_harith_drnorizal_project1.ui.components.BottomNavSpace
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme

// LAB 4: REWARDS SCREEN
// Point dalam header Home & skrin ni datang dari state yang sama (ViewModel)
@Composable
fun RewardsScreen(
    uiState: AquaFlowUiState,
    onJoinClick: () -> Unit,
    onRedeemClick: (Reward) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = BottomNavSpace)
    ) {
        // Baki point + status ahli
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
                    Text(text = "Your points", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.coin),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "${uiState.points}", color = colors.primary, style = MaterialTheme.typography.headlineSmall)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (uiState.isRewardsMember) {
                        Text(text = "AquaRewardS member", color = colors.primary, style = MaterialTheme.typography.labelLarge)
                    } else {
                        Button(onClick = onJoinClick) {
                            Text(text = "Join now", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.giftpromo),
                    contentDescription = "Reward gift",
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cara kumpul point (dari Lab 3 RewardsCard)
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "How to earn points", color = colors.primary, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                RewardRow(activity = "Log your usage", points = "+${DataSource.POINTS_LOG_USAGE}")
                RewardRow(activity = "Pay your bill on time", points = "+${DataSource.POINTS_PAY_BILL}")
                RewardRow(activity = "Stay under goal for 7 days", points = "+20")
                if (!uiState.isRewardsMember) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Join AquaRewardS to start earning.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tebus point
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Redeem", color = colors.primary, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                DataSource.rewards.forEach { reward ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = reward.title, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
                            Text(text = "${reward.cost} points", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        FilledTonalButton(
                            onClick = { onRedeemClick(reward) },
                            enabled = uiState.isRewardsMember && uiState.points >= reward.cost
                        ) {
                            Text(text = "Redeem", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RewardRow(activity: String, points: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = activity, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Badge(
            text = points,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RewardsScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            RewardsScreen(uiState = AquaFlowUiState(isRewardsMember = true), onJoinClick = {}, onRedeemClick = {})
        }
    }
}
