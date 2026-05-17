package com.apex.trader.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.trader.ui.theme.*

/**
 * Navigation tabs for the bottom bar.
 */
enum class BottomNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    MARKETS("MARKETS", Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
    PORTFOLIO("PORTFOLIO", Icons.Filled.PieChart, Icons.Outlined.PieChart),
    ORDERS("ORDERS", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    WALLET("WALLET", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
}

/**
 * Custom bottom navigation bar matching the Apex Trader design.
 * Active tab gets green tint with subtle green background highlight.
 * Respects navigation bar insets for edge-to-edge.
 */
@Composable
fun ApexBottomNavBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ApexSlate900,
        tonalElevation = 0.dp,
    ) {
        Column {
            // Top border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ApexSlate800)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val color by animateColorAsState(
                        targetValue = if (isSelected) ApexGreenContainer else ApexOnSurfaceVariant.copy(alpha = 0.5f),
                        label = "tabColor"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .background(ApexGreenContainer.copy(alpha = 0.1f))
                                } else Modifier
                            )
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        IconButton(
                            onClick = { onTabSelected(tab) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = color,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            text = tab.label,
                            color = color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.08.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // Navigation bar spacer — pushes content above the system navigation bar
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    }
}
