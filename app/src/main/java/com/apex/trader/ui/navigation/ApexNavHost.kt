package com.apex.trader.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.apex.trader.data.model.MarketTicker
import com.apex.trader.data.repository.TradingRepository
import com.apex.trader.ui.auth.AuthViewModel
import com.apex.trader.ui.auth.LoginScreen
import com.apex.trader.ui.components.ApexBottomNavBar
import com.apex.trader.ui.components.ApexTopBar
import com.apex.trader.ui.components.BottomNavTab
import com.apex.trader.ui.markets.MarketsScreen
import com.apex.trader.ui.markets.MarketsViewModel
import com.apex.trader.ui.orders.OrdersScreen
import com.apex.trader.ui.orders.OrdersViewModel
import com.apex.trader.ui.portfolio.PortfolioScreen
import com.apex.trader.ui.portfolio.PortfolioViewModel
import com.apex.trader.ui.theme.ApexBackground
import com.apex.trader.ui.trade.TradeScreen
import com.apex.trader.ui.trade.TradeViewModel
import com.apex.trader.ui.wallet.WalletScreen
import com.apex.trader.ui.wallet.WalletViewModel

/**
 * Root navigation host for the entire app.
 * Handles login → main flow and bottom navigation tabs.
 */
@Composable
fun ApexNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val authViewModel: AuthViewModel = viewModel()
    val repository = remember { authViewModel.getRepository() }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        enterTransition = { fadeIn(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) },
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.MAIN) {
            MainScreen(
                repository = repository,
                onNavigateToTrade = { ticker ->
                    navController.navigate(Routes.tradeRoute(ticker.symbol))
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.TRADE,
            arguments = listOf(
                navArgument("symbol") { type = NavType.StringType }
            ),
        ) { backStackEntry ->
            val symbol = backStackEntry.arguments?.getString("symbol") ?: ""
            val tradeViewModel: TradeViewModel = viewModel()

            LaunchedEffect(symbol) {
                val result = repository.getMarketTickers()
                result.getOrNull()?.find { it.symbol == symbol }?.let { ticker ->
                    tradeViewModel.setTicker(ticker)
                }
            }

            val userName = remember { repository.getCurrentLogin() }

            Scaffold(
                topBar = {
                    ApexTopBar(
                        userName = userName,
                        showBackButton = true,
                        onBackClick = { navController.popBackStack() },
                    )
                },
                bottomBar = {
                    ApexBottomNavBar(
                        selectedTab = BottomNavTab.MARKETS,
                        onTabSelected = { navController.popBackStack() },
                    )
                },
                containerColor = ApexBackground,
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    TradeScreen(viewModel = tradeViewModel)
                }
            }
        }
    }
}

/**
 * Main screen with bottom navigation hosting Markets, Portfolio, Orders, Wallet tabs.
 */
@Composable
private fun MainScreen(
    repository: TradingRepository,
    onNavigateToTrade: (MarketTicker) -> Unit,
    onLogout: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(BottomNavTab.MARKETS) }

    val marketsViewModel: MarketsViewModel = viewModel()
    val portfolioViewModel: PortfolioViewModel = viewModel()
    val ordersViewModel: OrdersViewModel = viewModel()
    val walletViewModel: WalletViewModel = viewModel()

    val userName = remember { repository.getCurrentLogin() }

    Scaffold(
        topBar = {
            ApexTopBar(
                userName = userName,
                onLogoutClick = { onLogout() }
            )
        },
        bottomBar = {
            ApexBottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        },
        containerColor = ApexBackground,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                },
                label = "tabContent",
            ) { tab ->
                when (tab) {
                    BottomNavTab.MARKETS -> {
                        MarketsScreen(
                            viewModel = marketsViewModel,
                            onTickerClick = onNavigateToTrade,
                        )
                    }

                    BottomNavTab.PORTFOLIO -> {
                        PortfolioScreen(
                            viewModel = portfolioViewModel,
                        )
                    }

                    BottomNavTab.ORDERS -> {
                        OrdersScreen(
                            viewModel = ordersViewModel,
                        )
                    }

                    BottomNavTab.WALLET -> {
                        WalletScreen(
                            viewModel = walletViewModel,
                        )
                    }
                }
            }
        }
    }
}
