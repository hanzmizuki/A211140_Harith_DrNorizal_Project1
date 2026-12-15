package com.example.a211140_harith_drnorizal_project1

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a211140_harith_drnorizal_project1.ui.AquaFlowViewModel
import com.example.a211140_harith_drnorizal_project1.ui.BillDetailScreen
import com.example.a211140_harith_drnorizal_project1.ui.BillsScreen
import com.example.a211140_harith_drnorizal_project1.ui.HomeScreen
import com.example.a211140_harith_drnorizal_project1.ui.ProfileScreen
import com.example.a211140_harith_drnorizal_project1.ui.RewardsScreen
import com.example.a211140_harith_drnorizal_project1.ui.UsageScreen
import com.example.a211140_harith_drnorizal_project1.ui.components.AquaTopBar

// LAB 4:ROUTES
enum class AquaFlowScreen(val title: String) {
    Home(title = "Home"),
    Usage(title = "Water Usage"),
    Bills(title = "My Bills"),
    BillDetail(title = "Bill Details"),
    Rewards(title = "AquaRewardS"),
    Profile(title = "My Profile")
}

const val BILL_ID_ARG = "billId"

@Composable
fun AquaFlowApp(
    viewModel: AquaFlowViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    // back stack supaya tahu skrin mana sedang dipapar
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentScreen = AquaFlowScreen.valueOf(
        backStackEntry?.destination?.route?.substringBefore("/") ?: AquaFlowScreen.Home.name
    )


    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            if (currentScreen != AquaFlowScreen.Home) {
                AquaTopBar(
                    title = currentScreen.title,
                    canNavigateBack = navController.previousBackStackEntry != null,
                    navigateUp = { navController.navigateUp() }
                )
            }

            //NAVHOST
            NavHost(
                navController = navController,
                startDestination = AquaFlowScreen.Home.name,
                modifier = Modifier.weight(1f)
            ) {
                composable(route = AquaFlowScreen.Home.name) {
                    HomeScreen(
                        uiState = uiState,
                        onManageClick = { navController.navigate(AquaFlowScreen.Profile.name) },
                        onProfileClick = { navController.navigate(AquaFlowScreen.Profile.name) },
                        onUsageClick = { navController.navigate(AquaFlowScreen.Usage.name) },
                        onBillsClick = { navController.navigate(AquaFlowScreen.Bills.name) },
                        onRewardsClick = { navController.navigate(AquaFlowScreen.Rewards.name) }
                    )
                }
                composable(route = AquaFlowScreen.Usage.name) {
                    UsageScreen(
                        uiState = uiState,
                        onAddUsage = { litres -> viewModel.addUsage(litres) },
                        onSetGoal = { goal -> viewModel.setGoal(goal) },
                        onShareClick = { summary -> shareUsage(context, summary) }
                    )
                }
                composable(route = AquaFlowScreen.Bills.name) {
                    BillsScreen(
                        uiState = uiState,
                        // HANTAR DATA: id bil dimasukkan dalam route
                        onBillClick = { billId ->
                            navController.navigate("${AquaFlowScreen.BillDetail.name}/$billId")
                        }
                    )
                }
                composable(
                    route = "${AquaFlowScreen.BillDetail.name}/{$BILL_ID_ARG}",
                    arguments = listOf(navArgument(BILL_ID_ARG) { type = NavType.IntType })
                ) { entry ->
                    // DATA
                    val billId = entry.arguments?.getInt(BILL_ID_ARG) ?: 0
                    BillDetailScreen(
                        billId = billId,
                        uiState = uiState,
                        onPayClick = { id -> viewModel.payBill(id) }
                    )
                }
                composable(route = AquaFlowScreen.Rewards.name) {
                    RewardsScreen(
                        uiState = uiState,
                        onJoinClick = { viewModel.joinRewards() },
                        onRedeemClick = { reward ->
                            if (viewModel.redeem(reward)) {
                                Toast.makeText(context, "Redeemed: ${reward.title}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
                composable(route = AquaFlowScreen.Profile.name) {
                    ProfileScreen(
                        profile = uiState.profile,
                        onSaveClick = { newProfile ->
                            viewModel.updateProfile(newProfile)

                            navController.popBackStack(AquaFlowScreen.Home.name, inclusive = false)
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MaterialTheme.colorScheme.primaryContainer)
        )

        //bottom nav (floating pill)
        BottomNav(
            currentScreen = currentScreen,
            onTabClick = { screen -> navigateToTab(navController, screen) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        )
    }
}


private fun navigateToTab(navController: NavHostController, screen: AquaFlowScreen) {
    navController.navigate(screen.name) {
        popUpTo(AquaFlowScreen.Home.name)
        launchSingleTop = true
    }
}


private fun shareUsage(context: Context, summary: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "My AquaFlow water usage")
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(Intent.createChooser(intent, "Share usage"))
}

// BOTTOM NAV (floating pill)
@Composable
fun BottomNav(
    currentScreen: AquaFlowScreen,
    onTabClick: (AquaFlowScreen) -> Unit,
    modifier: Modifier = Modifier
) {

    val activeTab = if (currentScreen == AquaFlowScreen.BillDetail) AquaFlowScreen.Bills else currentScreen


    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(R.drawable.home, "Home", activeTab == AquaFlowScreen.Home) { onTabClick(AquaFlowScreen.Home) }
            NavItem(R.drawable.info, "Usage", activeTab == AquaFlowScreen.Usage) { onTabClick(AquaFlowScreen.Usage) }
            NavItem(R.drawable.bill, "Bills", activeTab == AquaFlowScreen.Bills) { onTabClick(AquaFlowScreen.Bills) }
            NavItem(R.drawable.gift, "Reward", activeTab == AquaFlowScreen.Rewards) { onTabClick(AquaFlowScreen.Rewards) }
            NavItem(R.drawable.profile, "Profile", activeTab == AquaFlowScreen.Profile) { onTabClick(AquaFlowScreen.Profile) }
        }
    }
}

@Composable
fun NavItem(iconRes: Int, label: String, active: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    // bulatan biru untuk tab aktif and ikon sahaja (label jadi contentDescription)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(
                if (active) Modifier.background(colors.primary)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            colorFilter = ColorFilter.tint(if (active) colors.onPrimary else colors.onSurfaceVariant),
            modifier = Modifier.size(22.dp)
        )
    }
}
