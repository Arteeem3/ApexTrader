package com.apex.trader.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apex.trader.data.model.Position
import com.apex.trader.ui.theme.*
import com.apex.trader.util.FormatUtils
import com.apex.trader.util.l10n

/**
 * Portfolio screen matching the Stitch portfolio_dashboard_mobile design:
 * - Total Market Value card with PnL
 * - Cash Balance row
 * - Open Positions table with Symbol, Qty, Unrealized PnL
 */
@Composable
fun PortfolioScreen(
    viewModel: PortfolioViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val portfolio = uiState.portfolio

    when {
        uiState.isLoading && portfolio == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApexBackground),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = ApexGreen,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(32.dp),
                )
            }
        }

        uiState.error != null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApexBackground),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = ApexOnSurfaceVariant,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = uiState.error ?: l10n("error_connection"),
                        style = BodySmStyle,
                        color = ApexOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { viewModel.refresh() },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ApexGreen),
                    ) {
                        Text(l10n("retry"), style = LabelXsStyle)
                    }
                }
            }
        }

        portfolio != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApexBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // ── Total Market Value Card ──
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ApexSurfaceContainer,
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ApexOutlineVariant)
                    ),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Subtle glow effect
                        Box(
                            modifier = Modifier
                                .size(128.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 40.dp, y = (-40).dp)
                                .clip(RoundedCornerShape(64.dp))
                                .background(ApexGreen.copy(alpha = 0.05f))
                                .blur(24.dp)
                        )

                        Column(
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Text(
                                text = l10n("total_value").uppercase(),
                                style = LabelXsStyle,
                                color = ApexOnSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = FormatUtils.formatCurrency(portfolio.totalMarketValue),
                                style = DisplayStyle.copy(
                                    fontSize = 28.sp,
                                    letterSpacing = (-0.02).sp,
                                ),
                                color = ApexOnSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = ApexGreen,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${FormatUtils.formatPnl(portfolio.totalPnl)} (${FormatUtils.formatPercent(portfolio.totalPnlPercent)})",
                                    style = DataMonoStyle,
                                    color = ApexGreen,
                                )
                            }
                        }
                    }
                }

                // ── Cash Balance Row ──
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ApexSurfaceContainer,
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ApexOutlineVariant)
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = l10n("cash_balance").uppercase(),
                            style = LabelXsStyle,
                            color = ApexOnSurfaceVariant,
                        )
                        Text(
                            text = FormatUtils.formatCurrency(portfolio.cashBalance),
                            style = DataMonoStyle.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = ApexOnSurface,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // ── Open Positions ──
                Text(
                    text = "Open Positions",
                    style = HeaderSmStyle,
                    color = ApexOnSurface,
                    modifier = Modifier.padding(start = 4.dp),
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ApexSurfaceContainer,
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ApexOutlineVariant)
                    ),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ApexSurfaceContainerHigh)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = l10n("symbol"),
                                style = LabelXsStyle,
                                color = ApexOnSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "QTY",
                                style = LabelXsStyle,
                                color = ApexOnSurfaceVariant,
                                modifier = Modifier.weight(0.7f),
                                textAlign = TextAlign.End,
                            )
                            Text(
                                text = l10n("unrealized_pnl").uppercase(),
                                style = LabelXsStyle,
                                color = ApexOnSurfaceVariant,
                                modifier = Modifier.weight(1.2f),
                                textAlign = TextAlign.End,
                            )
                        }

                        Divider(color = ApexOutlineVariant, thickness = 1.dp)

                        // Position Rows
                        if (portfolio.positions.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(l10n("empty_portfolio"), style = BodySmStyle, color = ApexOnSurfaceVariant)
                            }
                        } else {
                            portfolio.positions.forEachIndexed { index, position ->
                                PositionRow(position = position)
                                if (index < portfolio.positions.size - 1) {
                                    Divider(color = ApexOutlineVariant, thickness = 1.dp)
                                }
                            }
                        }
                    }
                }

                // Bottom padding for nav bar
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

/**
 * Single position row in the Open Positions table.
 */
@Composable
private fun PositionRow(position: Position) {
    val isPositive = position.unrealizedPnl > 0
    val isNegative = position.unrealizedPnl < 0
    val pnlColor = when {
        isPositive -> ApexGreen
        isNegative -> ApexError
        else -> ApexOnSurfaceVariant
    }
    val accentColor = when {
        isPositive -> ApexGreen
        isNegative -> ApexError
        else -> ApexSurfaceBright
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Symbol with color accent bar
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = position.symbol,
                style = DataMonoStyle.copy(fontWeight = FontWeight.Bold),
                color = ApexOnSurface,
            )
        }

        // Quantity
        Text(
            text = FormatUtils.formatQuantity(position.quantity),
            style = DataMonoStyle,
            color = ApexOnSurfaceVariant,
            modifier = Modifier.weight(0.7f),
            textAlign = TextAlign.End,
        )

        // Unrealized PnL
        Row(
            modifier = Modifier.weight(1.2f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = FormatUtils.formatPnl(position.unrealizedPnl),
                style = DataMonoStyle,
                color = pnlColor,
            )
            if (isPositive || isNegative) {
                Icon(
                    imageVector = if (isPositive) Icons.Default.ArrowDropUp
                    else Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = pnlColor,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
