package com.apex.trader.ui.markets

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apex.trader.data.model.MarketTicker
import com.apex.trader.ui.theme.*
import com.apex.trader.util.FormatUtils
import com.apex.trader.util.l10n

/**
 * Markets screen — live watchlist with data grid.
 * Matches the Stitch market_watchlist_mobile design:
 * - "LIVE WATCHLIST" label + "Markets" heading
 * - Filter button
 * - Column headers: Symbol, Price, Bid/Ask, 24h %
 * - Rows with ticker data, sparkline accent bars, hover borders
 */
@Composable
fun MarketsScreen(
    viewModel: MarketsViewModel,
    onTickerClick: (MarketTicker) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilterDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApexBackground),
    ) {
        // ── Page Header ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ApexSurfaceContainerLowest)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = l10n("live_watchlist"),
                        style = LabelXsStyle.copy(letterSpacing = 2.sp),
                        color = ApexGreen,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = l10n("markets_title"),
                        style = DisplayStyle,
                        color = ApexOnSurface,
                    )
                }

                // Filter Button
                OutlinedButton(
                    onClick = { showFilterDialog = true },
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ApexSurfaceVariant)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ApexOnSurface,
                    ),
                    modifier = Modifier.height(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter",
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = l10n("filter"),
                        style = LabelXsStyle,
                    )
                }
            }
        }

        // Separator
        Divider(color = ApexSurfaceVariant, thickness = 1.dp)

        // ── Column Headers ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ApexSurfaceContainerLowest)
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(
                text = l10n("symbol"),
                style = LabelXsStyle,
                color = ApexOnSurfaceVariant,
                modifier = Modifier.weight(1.2f),
            )
            Text(
                text = l10n("price"),
                style = LabelXsStyle,
                color = ApexOnSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
            Text(
                text = l10n("bid_ask"),
                style = LabelXsStyle,
                color = ApexOnSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
            Text(
                text = l10n("change_24h"),
                style = LabelXsStyle,
                color = ApexOnSurfaceVariant,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
        }

        Divider(color = ApexSurfaceVariant, thickness = 1.dp)

        // ── Loading / Error / Data ──
        when {
            uiState.isLoading && uiState.tickers.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = ApexGreen,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            uiState.error != null && uiState.tickers.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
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

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = uiState.tickers,
                        key = { it.symbol },
                    ) { ticker ->
                        MarketTickerRow(
                            ticker = ticker,
                            onClick = { onTickerClick(ticker) },
                        )
                        Divider(color = ApexSurfaceVariant, thickness = 1.dp)
                    }
                }
            }
        }

        if (showFilterDialog) {
            AlertDialog(
                onDismissRequest = { showFilterDialog = false },
                title = { Text("Sort Markets", style = HeaderSmStyle, color = ApexOnSurface) },
                text = {
                    Column {
                        SortOption.entries.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setSortOption(option)
                                        showFilterDialog = false
                                    }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = uiState.sortOption == option,
                                    onClick = {
                                        viewModel.setSortOption(option)
                                        showFilterDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = ApexGreen,
                                        unselectedColor = ApexOnSurfaceVariant
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(option.name, style = BodyMdStyle, color = ApexOnSurface)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showFilterDialog = false }) {
                        Text("Close", color = ApexGreen)
                    }
                },
                containerColor = ApexSurfaceContainerHigh,
            )
        }
    }
}

/**
 * Single market ticker row in the data grid.
 */
@Composable
private fun MarketTickerRow(
    ticker: MarketTicker,
    onClick: () -> Unit,
) {
    val isPositive = ticker.changePercent >= 0
    val changeColor by animateColorAsState(
        targetValue = if (isPositive) ApexGreen else ApexError,
        label = "changeColor",
    )
    val accentColor = if (isPositive) ApexGreen else ApexError

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(ApexSurface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Symbol + Name
        Column(
            modifier = Modifier.weight(1.2f),
        ) {
            Text(
                text = ticker.symbol,
                style = DataMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                color = ApexOnSurface,
            )
            Text(
                text = ticker.name.uppercase(),
                style = LabelXsStyle.copy(fontSize = 9.sp),
                color = ApexOnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Price
        Text(
            text = FormatUtils.formatPrice(ticker.price),
            style = DataMonoStyle,
            color = ApexOnSurface,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )

        // Bid / Ask
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = FormatUtils.formatPrice(ticker.bidPrice),
                style = DataMonoStyle.copy(fontSize = 11.sp),
                color = ApexOnSurfaceVariant,
            )
            Text(
                text = FormatUtils.formatPrice(ticker.askPrice),
                style = DataMonoStyle.copy(fontSize = 11.sp),
                color = ApexOnSurfaceVariant,
            )
        }

        // 24h % + Sparkline
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isPositive) Icons.Default.ArrowDropUp
                    else Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = changeColor,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = FormatUtils.formatPercent(
                        if (ticker.changePercent < 0) -ticker.changePercent
                        else ticker.changePercent
                    ),
                    style = DataMonoStyle,
                    color = changeColor,
                )
            }
            // Sparkline bar
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(accentColor.copy(alpha = 0.4f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(
                            fraction = (kotlin.math.abs(ticker.changePercent) / 5.0)
                                .coerceIn(0.1, 1.0)
                                .toFloat()
                        )
                        .background(accentColor),
                )
            }
        }
    }
}
