package com.apex.trader.ui.trade

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import com.apex.trader.data.model.OrderSide
import com.apex.trader.data.model.OrderType
import com.apex.trader.ui.theme.*
import com.apex.trader.util.FormatUtils
import com.apex.trader.util.l10n
import kotlin.math.roundToInt

/**
 * Trade/Order screen matching the Stitch trade_order_form_mobile design:
 * - Pair header (BTC-USD + price + change%)
 * - Chart area with time interval selector
 * - Order type tabs (Market/Limit/Stop)
 * - Price and Amount inputs
 * - Percentage shortcuts (25%, 50%, 75%, MAX)
 * - Estimated value
 * - BUY / SELL buttons
 */
@Composable
fun TradeScreen(
    viewModel: TradeViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showPairSelector by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ApexBackground),
    ) {
        // ── Pair Header ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ApexSurfaceContainerLowest)
                .clickable { showPairSelector = true }
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = uiState.symbol,
                        style = DisplayStyle,
                        color = ApexOnBackground,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Select pair",
                        tint = ApexOnSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = uiState.symbolName,
                    style = BodySmStyle,
                    color = ApexOnSurfaceVariant,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
            ) {
                val displayPrice = uiState.scrolledPricePoint?.close ?: uiState.currentPrice
                val displayChange = if (uiState.scrolledPricePoint != null) 0.0 else uiState.changePercent

                Text(
                    text = FormatUtils.formatPrice(displayPrice),
                    style = DisplayStyle,
                    color = ApexGreen,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val isPositive = displayChange >= 0
                    Icon(
                        imageVector = if (isPositive) Icons.Default.TrendingUp else Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = if (isPositive) ApexGreen else ApexError,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${if (isPositive) "+" else ""}${FormatUtils.formatPercent(displayChange)}",
                        style = DataMonoStyle,
                        color = if (isPositive) ApexGreen else ApexError,
                    )
                }
            }
        }

        HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)

        // ── Scrollable Content ──
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // ... (rest of the chart code)
            // ── Chart Area ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(ApexSurfaceContainerLowest),
            ) {
                // Chart Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        val intervals = listOf("1m", "5m", "15m", "1h", "1d")
                        intervals.forEach { interval ->
                            val isSelected = interval == uiState.selectedInterval
                            Text(
                                text = interval.uppercase(),
                                style = LabelXsStyle,
                                color = if (isSelected) ApexGreen else ApexOnSurfaceVariant,
                                modifier = Modifier
                                    .clickable { viewModel.onIntervalChange(interval) }
                                    .then(
                                        if (isSelected) Modifier
                                            .padding(bottom = 2.dp)
                                            .border(
                                                width = 1.dp,
                                                color = ApexGreen,
                                                shape = RoundedCornerShape(0.dp)
                                            )
                                        else Modifier
                                    ),
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.CandlestickChart,
                        contentDescription = "Chart type",
                        tint = ApexOnSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }

                HorizontalDivider(color = ApexSurfaceVariant.copy(alpha = 0.5f), thickness = 1.dp)

                // Chart Area (Real Data)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ApexSurfaceContainerLowest),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoadingHistory) {
                        CircularProgressIndicator(color = ApexGreen, strokeWidth = 2.dp, modifier = Modifier.size(32.dp))
                    } else if (uiState.priceHistory.isEmpty()) {
                        Text("No data available", style = BodySmStyle, color = ApexOnSurfaceVariant)
                    } else {
                        val history = uiState.priceHistory
                        val minPrice = history.minOf { it.low }
                        val maxPrice = history.maxOf { it.high }
                        val priceRange = if (maxPrice > minPrice) maxPrice - minPrice else 1.0

                        var scrubX by remember { mutableStateOf<Float?>(null) }

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 20.dp, bottom = 20.dp)
                                .pointerInput(history) {
                                    detectDragGestures(
                                        onDragStart = { offset -> scrubX = offset.x },
                                        onDrag = { change, _ -> 
                                            scrubX = change.position.x 
                                            change.consume()
                                        },
                                        onDragEnd = { 
                                            scrubX = null
                                            viewModel.onScrub(null)
                                        },
                                        onDragCancel = { 
                                            scrubX = null
                                            viewModel.onScrub(null)
                                        }
                                    )
                                }
                        ) {
                            val width = size.width
                            val height = size.height
                            val spacing = width / (history.size - 1).coerceAtLeast(1)

                            // Grid
                            val gridLines = 5
                            for (i in 0 until gridLines) {
                                val y = height - (i * height / (gridLines - 1))
                                drawLine(
                                    color = ApexSlate800.copy(alpha = 0.3f),
                                    start = androidx.compose.ui.geometry.Offset(0f, y),
                                    end = androidx.compose.ui.geometry.Offset(width, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            // Path for Line (Smoothed)
                            val path = Path().apply {
                                val points = history.mapIndexed { i, point ->
                                    androidx.compose.ui.geometry.Offset(
                                        i * spacing,
                                        height - ((point.close - minPrice) / priceRange * height).toFloat()
                                    )
                                }

                                if (points.isNotEmpty()) {
                                    moveTo(points[0].x, points[0].y)
                                    for (i in 0 until points.size - 1) {
                                        val p0 = points[i]
                                        val p1 = points[i + 1]
                                        cubicTo(
                                            x1 = p0.x + (p1.x - p0.x) / 2f, y1 = p0.y,
                                            x2 = p0.x + (p1.x - p0.x) / 2f, y2 = p1.y,
                                            x3 = p1.x, y3 = p1.y
                                        )
                                    }
                                }
                            }

                            // Area Path for Gradient
                            val areaPath = Path().apply {
                                addPath(path)
                                lineTo(width, height)
                                lineTo(0f, height)
                                close()
                            }

                            // Draw Area Gradient
                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(ApexGreen.copy(alpha = 0.2f), ApexGreen.copy(alpha = 0f))
                                )
                            )

                            // Draw Line
                            drawPath(
                                path = path,
                                color = ApexGreen,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // Scrubber Line
                            scrubX?.let { x ->
                                val index = (x / spacing).roundToInt().coerceIn(0, history.size - 1)
                                val actualX = index * spacing
                                val point = history[index]
                                viewModel.onScrub(point)

                                drawLine(
                                    color = ApexGreen.copy(alpha = 0.5f),
                                    start = Offset(actualX, 0f),
                                    end = Offset(actualX, height),
                                    strokeWidth = 1.dp.toPx()
                                )

                                drawCircle(
                                    color = ApexGreen,
                                    center = Offset(actualX, height - ((point.close - minPrice) / priceRange * height).toFloat()),
                                    radius = 4.dp.toPx()
                                )
                            }
                        }

                        // Price badge for current price
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(y = 40.dp, x = (-8).dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ApexGreen)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = FormatUtils.formatPrice(uiState.currentPrice),
                                style = DataMonoStyle.copy(fontSize = 10.sp),
                                color = OnApexGreen,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)

            // ── Order Form ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Order Type Selector
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ApexSurfaceContainer,
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ApexSurfaceVariant)
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    ) {
                        OrderType.entries.forEach { type ->
                            val isSelected = type == uiState.orderType
                            Button(
                                onClick = { viewModel.onOrderTypeChange(type) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp),
                                shape = RoundedCornerShape(2.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) ApexSurfaceVariant
                                    else ApexSurfaceContainer,
                                    contentColor = if (isSelected) ApexOnBackground
                                    else ApexOnSurfaceVariant,
                                ),
                                contentPadding = PaddingValues(0.dp),
                                elevation = if (isSelected) ButtonDefaults.buttonElevation(
                                    defaultElevation = 2.dp
                                ) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            ) {
                                Text(
                                    text = type.name.replaceFirstChar { it.uppercase() },
                                    style = LabelXsStyle,
                                )
                            }
                        }
                    }
                }

                // Price Input (disabled for Market orders)
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = l10n("price").uppercase(),
                        style = LabelXsStyle,
                        color = ApexOnSurfaceVariant,
                    )

                    if (uiState.orderType == OrderType.MARKET) {
                        // Market price display
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ApexSurfaceContainerLow)
                                .border(1.dp, ApexSurfaceVariant, RoundedCornerShape(4.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Market Price",
                                    style = BodyMdStyle,
                                    color = ApexOnSurfaceVariant,
                                )
                                Text(
                                    text = "USD",
                                    style = DataMonoStyle,
                                    color = ApexOnSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = uiState.limitPrice,
                            onValueChange = { newValue ->
                                if (newValue.isEmpty() || newValue.matches(Regex("""^\d*[.,]?\d*$"""))) {
                                    viewModel.onLimitPriceChange(newValue.replace(',', '.'))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(l10n("price"), style = BodyMdStyle, color = ApexSurfaceVariant)
                            },
                            textStyle = DataMonoStyle.copy(color = ApexOnSurface),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = ApexSurfaceVariant,
                                focusedBorderColor = ApexOutline,
                                unfocusedContainerColor = ApexSurface,
                                focusedContainerColor = ApexSurface,
                                cursorColor = ApexGreen,
                            ),
                        )
                    }
                }

                // Amount Input
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = l10n("amount").uppercase(),
                            style = LabelXsStyle,
                            color = ApexOnSurfaceVariant,
                        )
                        Text(
                            text = "${l10n("available")}: ${FormatUtils.formatQuantity(uiState.available)} ${uiState.symbol.substringBefore("-")}",
                            style = DataMonoStyle.copy(fontSize = 10.sp),
                            color = ApexOnSurfaceVariant,
                        )
                    }

                    OutlinedTextField(
                        value = uiState.amount,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.matches(Regex("""^\d*[.,]?\d*$"""))) {
                                viewModel.onAmountChange(newValue.replace(',', '.'))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("0.00", style = DataMonoStyle, color = ApexSurfaceVariant)
                        },
                        trailingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 8.dp),
                            ) {
                                Divider(
                                    modifier = Modifier
                                        .height(32.dp)
                                        .width(1.dp),
                                    color = ApexSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.symbol.substringBefore("-"),
                                    style = LabelXsStyle,
                                    color = ApexOnBackground,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.SwapVert,
                                    contentDescription = "Swap",
                                    tint = ApexOnSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        },
                        textStyle = DataMonoStyle.copy(color = ApexOnBackground),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(4.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = ApexOutlineVariant,
                            focusedBorderColor = ApexOutline,
                            unfocusedContainerColor = ApexSurface,
                            focusedContainerColor = ApexSurface,
                            cursorColor = ApexGreen,
                        ),
                    )
                }

                // Percentage Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "25%" to 0.25,
                        "50%" to 0.50,
                        "75%" to 0.75,
                        "MAX" to 1.0,
                    ).forEach { (label, percent) ->
                        OutlinedButton(
                            onClick = { viewModel.onPercentageClick(percent) },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            shape = RoundedCornerShape(2.dp),
                            contentPadding = PaddingValues(0.dp),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = androidx.compose.ui.graphics.SolidColor(ApexSurfaceVariant)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ApexOnSurfaceVariant,
                            ),
                        ) {
                            Text(
                                text = label,
                                style = DataMonoStyle.copy(fontSize = 10.sp),
                            )
                        }
                    }
                }

                // Error
                uiState.error?.let { error ->
                    Text(
                        text = error,
                        style = BodySmStyle,
                        color = ApexError,
                    )
                }

                // Estimated Value
                HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Estimated Value",
                        style = BodySmStyle,
                        color = ApexOnSurfaceVariant,
                    )
                    Text(
                        text = "~ ${FormatUtils.formatCurrency(uiState.estimatedValue)}",
                        style = DataMonoStyle,
                        color = ApexOnBackground,
                    )
                }

                // BUY / SELL Buttons
                HorizontalDivider(color = ApexSurfaceContainerLowest, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // BUY Button
                    Button(
                        onClick = { viewModel.submitOrder(OrderSide.BUY) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ApexGreen,
                            contentColor = OnApexGreen,
                        ),
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = "${l10n("buy")} ${uiState.symbol.substringBefore("-")}",
                                style = HeaderSmStyle,
                            )
                        }
                    }

                    // SELL Button
                    Button(
                        onClick = { viewModel.submitOrder(OrderSide.SELL) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ApexError,
                            contentColor = OnApexError,
                        ),
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = "${l10n("sell")} ${uiState.symbol.substringBefore("-")}",
                                style = HeaderSmStyle,
                            )
                        }
                    }
                }

                // Bottom padding for nav bar
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        if (showPairSelector) {
            AlertDialog(
                onDismissRequest = { showPairSelector = false },
                title = { Text("Select Pair", style = HeaderSmStyle, color = ApexOnSurface) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        uiState.availableTickers.forEach { ticker ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setTicker(ticker)
                                        showPairSelector = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(ticker.symbol, style = BodyMdStyle.copy(fontWeight = FontWeight.Bold), color = ApexOnSurface)
                                    Text(ticker.name, style = LabelXsStyle, color = ApexOnSurfaceVariant)
                                }
                                Text(
                                    text = FormatUtils.formatPrice(ticker.price),
                                    style = DataMonoStyle,
                                    color = ApexOnSurface
                                )
                            }
                            HorizontalDivider(color = ApexSurfaceVariant)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showPairSelector = false }) {
                        Text("Close", color = ApexGreen)
                    }
                },
                containerColor = ApexSurfaceContainerHigh,
            )
        }
    }
}
