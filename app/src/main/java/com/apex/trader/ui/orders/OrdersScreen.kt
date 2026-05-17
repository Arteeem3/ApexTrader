package com.apex.trader.ui.orders

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apex.trader.data.model.OrderRecord
import com.apex.trader.ui.theme.*
import com.apex.trader.util.FormatUtils
import com.apex.trader.util.l10n

/**
 * Orders screen — trade history with filtering.
 * Inspired by Binance/Tinkoff order history UIs:
 * - Filter chips (All / Filled / Open / Cancelled)
 * - Summary stats (total trades, total volume)
 * - Order cards with status badge, side indicator, details
 */
@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filteredOrders = viewModel.getFilteredOrders()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApexBackground),
    ) {
        // ── Header ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ApexSurfaceContainerLowest)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = "ORDER HISTORY",
                style = LabelXsStyle.copy(letterSpacing = 2.sp),
                color = ApexGreen,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = l10n("orders_title"),
                style = DisplayStyle,
                color = ApexOnSurface,
            )
        }

        HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)

        // ── Filter Chips ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ApexSurfaceContainerLowest)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OrderFilter.entries.forEach { filter ->
                val isSelected = filter == uiState.selectedFilter
                val count = when (filter) {
                    OrderFilter.ALL -> uiState.orders.size
                    OrderFilter.FILLED -> uiState.orders.count { it.status == "FILLED" }
                    OrderFilter.PENDING -> uiState.orders.count { it.status == "PENDING" || it.status == "PARTIALLY_FILLED" }
                    OrderFilter.CANCELLED -> uiState.orders.count { it.status == "CANCELLED" || it.status == "REJECTED" }
                }

                val label = when (filter) {
                    OrderFilter.ALL -> l10n("all")
                    OrderFilter.FILLED -> l10n("filled")
                    OrderFilter.PENDING -> l10n("pending")
                    OrderFilter.CANCELLED -> l10n("cancelled")
                }

                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setFilter(filter) },
                    label = {
                        Text(
                            text = "$label ($count)",
                            style = LabelXsStyle,
                        )
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ApexGreenContainer.copy(alpha = 0.15f),
                        selectedLabelColor = ApexGreen,
                        containerColor = ApexSurfaceContainer,
                        labelColor = ApexOnSurfaceVariant,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = ApexSurfaceVariant,
                        selectedBorderColor = ApexGreen.copy(alpha = 0.3f),
                        enabled = true,
                        selected = isSelected,
                    ),
                    modifier = Modifier.height(28.dp),
                )
            }
        }

        HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)

        // ── Summary Stats ──
        if (uiState.orders.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ApexSurfaceContainer)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val filledOrders = uiState.orders.filter { it.status == "FILLED" }
                val totalVolume = filledOrders.sumOf { it.total }
                val totalFees = filledOrders.sumOf { it.fee }

                Column {
                    Text("TOTAL TRADES", style = LabelXsStyle, color = ApexOnSurfaceVariant)
                    Text("${filledOrders.size}", style = DataMonoStyle.copy(fontWeight = FontWeight.Bold), color = ApexOnSurface)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("TOTAL VOLUME", style = LabelXsStyle, color = ApexOnSurfaceVariant)
                    Text(FormatUtils.formatCurrency(totalVolume), style = DataMonoStyle.copy(fontWeight = FontWeight.Bold), color = ApexOnSurface)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("FEES PAID", style = LabelXsStyle, color = ApexOnSurfaceVariant)
                    Text(FormatUtils.formatCurrency(totalFees), style = DataMonoStyle, color = ApexOnSurfaceVariant)
                }
            }
            HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)
        }

        // ── Orders List ──
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ApexGreen, strokeWidth = 2.dp, modifier = Modifier.size(32.dp))
                }
            }
            filteredOrders.isEmpty() && uiState.error != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = ApexOnSurfaceVariant,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(uiState.error ?: l10n("error_connection"), style = BodySmStyle, color = ApexOnSurfaceVariant)
                        Spacer(Modifier.height(16.dp))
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
            filteredOrders.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No orders found", style = HeaderSmStyle, color = ApexOnSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text("Place your first trade in Markets", style = BodySmStyle, color = ApexOutline)
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp),
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderCard(order = order)
                        HorizontalDivider(color = ApexSurfaceVariant.copy(alpha = 0.5f), thickness = 1.dp)
                    }
                }
            }
        }
    }
}

/**
 * Single order card in the history list.
 */
@Composable
private fun OrderCard(order: OrderRecord) {
    val isBuy = order.side == "BUY"
    val sideColor by animateColorAsState(
        targetValue = if (isBuy) ApexGreen else ApexError,
        label = "sideColor",
    )

    val statusColor = when (order.status) {
        "FILLED" -> ApexGreen
        "PENDING", "PARTIALLY_FILLED" -> ApexGreenDim.copy(alpha = 0.7f)
        "CANCELLED" -> ApexOnSurfaceVariant
        "REJECTED" -> ApexError
        else -> ApexOnSurfaceVariant
    }

    val statusBgColor = when (order.status) {
        "FILLED" -> ApexGreen.copy(alpha = 0.1f)
        "PENDING", "PARTIALLY_FILLED" -> ApexGreenDim.copy(alpha = 0.08f)
        "CANCELLED" -> ApexOnSurfaceVariant.copy(alpha = 0.08f)
        "REJECTED" -> ApexError.copy(alpha = 0.1f)
        else -> ApexSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ApexSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Side indicator bar
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(sideColor)
        )

        Spacer(Modifier.width(12.dp))

        // Order info
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.symbol,
                        style = DataMonoStyle.copy(fontWeight = FontWeight.Bold),
                        color = ApexOnSurface,
                    )
                    Spacer(Modifier.width(6.dp))
                    // Side badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(sideColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = order.side,
                            style = LabelXsStyle.copy(fontSize = 9.sp),
                            color = sideColor,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    // Type badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(ApexSurfaceVariant)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = order.type,
                            style = LabelXsStyle.copy(fontSize = 9.sp),
                            color = ApexOnSurfaceVariant,
                        )
                    }
                }

                // Status badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(statusBgColor)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = order.status.replace("_", " "),
                        style = LabelXsStyle.copy(fontSize = 9.sp),
                        color = statusColor,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Details row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Qty", style = LabelXsStyle, color = ApexOutline)
                    Text(
                        text = FormatUtils.formatQuantity(order.quantity),
                        style = DataMonoStyle,
                        color = ApexOnSurface,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Price", style = LabelXsStyle, color = ApexOutline)
                    Text(
                        text = FormatUtils.formatPrice(order.price),
                        style = DataMonoStyle,
                        color = ApexOnSurface,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total", style = LabelXsStyle, color = ApexOutline)
                    Text(
                        text = FormatUtils.formatCurrency(order.total),
                        style = DataMonoStyle,
                        color = ApexOnSurface,
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Timestamp + fee
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = FormatUtils.formatRelativeTime(order.timestamp),
                    style = BodySmStyle.copy(fontSize = 10.sp),
                    color = ApexOutline,
                )
                if (order.fee > 0) {
                    Text(
                        text = "Fee: ${FormatUtils.formatCurrency(order.fee)}",
                        style = BodySmStyle.copy(fontSize = 10.sp),
                        color = ApexOutline,
                    )
                }
            }
        }
    }
}
