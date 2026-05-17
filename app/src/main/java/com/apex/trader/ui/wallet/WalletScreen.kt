package com.apex.trader.ui.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.apex.trader.data.model.WalletBalance
import com.apex.trader.data.model.WalletTransaction
import com.apex.trader.ui.theme.*
import com.apex.trader.util.FormatUtils
import com.apex.trader.util.l10n

/**
 * Wallet screen — inspired by Robinhood / Tinkoff Investments wallet UIs:
 * - Total portfolio value card with gradient accent
 * - Deposit / Withdraw action buttons
 * - Toggle between Assets list and Activity (transactions)
 * - Asset rows with available/locked amounts
 * - Transaction rows with type icons, amounts, statuses
 */
@Composable
fun WalletScreen(
    viewModel: WalletViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
            Box(Modifier.fillMaxSize().background(ApexBackground), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ApexGreen, strokeWidth = 2.dp, modifier = Modifier.size(32.dp))
            }
        }
        uiState.error != null -> {
            Box(Modifier.fillMaxSize().background(ApexBackground), contentAlignment = Alignment.Center) {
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
                modifier = Modifier
                    .fillMaxSize()
                    .background(ApexBackground),
                contentPadding = PaddingValues(bottom = 80.dp),
            ) {
                // ── Header ──
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ApexSurfaceContainerLowest)
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                    ) {
                        Text(
                            text = "ACCOUNT WALLET",
                            style = LabelXsStyle.copy(letterSpacing = 2.sp),
                            color = ApexGreen,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = l10n("wallet_title"),
                            style = DisplayStyle,
                            color = ApexOnSurface,
                        )
                    }
                    HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)
                }

                // ── Total Value Card ──
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = ApexSurfaceContainer,
                        ),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(
                                colors = listOf(ApexOutlineVariant, ApexGreen.copy(alpha = 0.3f), ApexOutlineVariant)
                            )
                        ),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Glow
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 30.dp, y = (-30).dp)
                                    .clip(CircleShape)
                                    .background(ApexGreen.copy(alpha = 0.06f))
                            )
                            Column(
                                modifier = Modifier.padding(20.dp),
                            ) {
                                Text(l10n("total_value").uppercase(), style = LabelXsStyle, color = ApexOnSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = FormatUtils.formatCurrency(uiState.totalValueUsd),
                                    style = DisplayStyle.copy(fontSize = 28.sp),
                                    color = ApexOnSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${uiState.balances.size} assets",
                                    style = DataMonoStyle,
                                    color = ApexOnSurfaceVariant,
                                )

                                Spacer(Modifier.height(16.dp))

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    // Deposit Button
                                    OutlinedButton(
                                        onClick = { 
                                            amountInput = ""
                                            showDepositDialog = true 
                                        },
                                        modifier = Modifier.weight(1f).height(40.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = ApexGreen,
                                        ),
                                        border = ButtonDefaults.outlinedButtonBorder.copy(
                                            brush = SolidColor(ApexGreen.copy(alpha = 0.4f))
                                        ),
                                    ) {
                                        Icon(Icons.Default.ArrowDownward, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(l10n("deposit"), style = LabelXsStyle)
                                    }

                                    // Withdraw Button
                                    OutlinedButton(
                                        onClick = { 
                                            amountInput = ""
                                            showWithdrawDialog = true 
                                        },
                                        modifier = Modifier.weight(1f).height(40.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = ApexOnSurfaceVariant,
                                        ),
                                        border = ButtonDefaults.outlinedButtonBorder.copy(
                                            brush = SolidColor(ApexSurfaceVariant)
                                        ),
                                    ) {
                                        Icon(Icons.Default.ArrowUpward, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(l10n("withdraw"), style = LabelXsStyle)
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Tab Selector (Assets / Activity) ──
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        WalletTab.entries.forEach { tab ->
                            val isSelected = tab == uiState.selectedTab
                            val label = when(tab) {
                                WalletTab.ASSETS -> l10n("assets")
                                WalletTab.ACTIVITY -> l10n("activity")
                            }
                            Button(
                                onClick = { viewModel.setTab(tab) },
                                modifier = Modifier.weight(1f).height(36.dp),
                                shape = RoundedCornerShape(4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) ApexSurfaceVariant else ApexSurfaceContainer,
                                    contentColor = if (isSelected) ApexOnSurface else ApexOnSurfaceVariant,
                                ),
                                contentPadding = PaddingValues(0.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp),
                            ) {
                                Text(label, style = LabelXsStyle)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // ── Content based on selected tab ──
                when (uiState.selectedTab) {
                    WalletTab.ASSETS -> {
                        // Column headers
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ApexSurfaceContainerHigh)
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                            ) {
                                Text(l10n("symbol"), style = LabelXsStyle, color = ApexOnSurfaceVariant, modifier = Modifier.weight(1f))
                                Text(l10n("available").uppercase(), style = LabelXsStyle, color = ApexOnSurfaceVariant, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                                Text("LOCKED", style = LabelXsStyle, color = ApexOnSurfaceVariant, modifier = Modifier.weight(0.6f), textAlign = TextAlign.End)
                                Text("VALUE", style = LabelXsStyle, color = ApexOnSurfaceVariant, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                            }
                            HorizontalDivider(color = ApexOutlineVariant, thickness = 1.dp)
                        }

                        items(uiState.balances, key = { it.asset }) { balance ->
                            AssetRow(balance = balance)
                            HorizontalDivider(color = ApexSurfaceVariant.copy(alpha = 0.5f), thickness = 1.dp)
                        }
                    }

                    WalletTab.ACTIVITY -> {
                        if (uiState.transactions.isEmpty()) {
                            item {
                                Box(
                                    Modifier.fillMaxWidth().height(200.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("No transactions yet", style = BodySmStyle, color = ApexOutline)
                                }
                            }
                        } else {
                            items(uiState.transactions, key = { it.id }) { tx ->
                                TransactionRow(transaction = tx)
                                HorizontalDivider(color = ApexSurfaceVariant.copy(alpha = 0.5f), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDepositDialog) {
            AlertDialog(
                onDismissRequest = { showDepositDialog = false },
                title = { Text("Deposit USD", style = HeaderSmStyle, color = ApexOnSurface) },
                text = {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.matches(Regex("""^\d*[.,]?\d*$"""))) {
                                amountInput = newValue.replace(',', '.')
                            }
                        },
                        placeholder = { Text(l10n("amount"), color = ApexSurfaceVariant) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = DataMonoStyle.copy(color = ApexOnSurface),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { 
                            val amount = amountInput.toDoubleOrNull() ?: 0.0
                            if (amount > 0) {
                                viewModel.deposit(amount)
                                showDepositDialog = false
                                Toast.makeText(context, "Deposit transaction submitted.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ApexGreen)
                    ) {
                        Text(l10n("confirm"), color = OnApexGreen)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDepositDialog = false }) {
                        Text(l10n("cancel"), color = ApexOnSurfaceVariant)
                    }
                },
                containerColor = ApexSurfaceContainerHigh
            )
        }

        if (showWithdrawDialog) {
            AlertDialog(
                onDismissRequest = { showWithdrawDialog = false },
                title = { Text("Withdraw USD", style = HeaderSmStyle, color = ApexOnSurface) },
                text = {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { newValue ->
                            if (newValue.isEmpty() || newValue.matches(Regex("""^\d*[.,]?\d*$"""))) {
                                amountInput = newValue.replace(',', '.')
                            }
                        },
                        placeholder = { Text(l10n("amount"), color = ApexSurfaceVariant) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = DataMonoStyle.copy(color = ApexOnSurface),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { 
                            val amount = amountInput.toDoubleOrNull() ?: 0.0
                            if (amount > 0) {
                                viewModel.withdraw(amount)
                                showWithdrawDialog = false
                                Toast.makeText(context, "Withdrawal transaction submitted.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ApexGreen)
                    ) {
                        Text(l10n("confirm"), color = OnApexGreen)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWithdrawDialog = false }) {
                        Text(l10n("cancel"), color = ApexOnSurfaceVariant)
                    }
                },
                containerColor = ApexSurfaceContainerHigh
            )
        }
    }
}

/**
 * Asset balance row.
 */
@Composable
private fun AssetRow(balance: WalletBalance) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ApexSurface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon + Name
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = balance.iconSymbol.ifEmpty { balance.asset.take(1) },
                    fontSize = 14.sp,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ApexSurfaceVariant)
                        .wrapContentSize(Alignment.Center),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(balance.asset, style = DataMonoStyle.copy(fontWeight = FontWeight.Bold), color = ApexOnSurface)
                    Text(balance.assetName, style = LabelXsStyle.copy(fontSize = 9.sp), color = ApexOnSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Available
        Text(
            text = FormatUtils.formatQuantity(balance.available),
            style = DataMonoStyle,
            color = ApexOnSurface,
            modifier = Modifier.weight(0.8f),
            textAlign = TextAlign.End,
        )

        // Locked
        Text(
            text = if (balance.locked > 0) FormatUtils.formatQuantity(balance.locked) else "—",
            style = DataMonoStyle,
            color = if (balance.locked > 0) ApexOnSurfaceVariant else ApexOutline,
            modifier = Modifier.weight(0.6f),
            textAlign = TextAlign.End,
        )

        // Value
        Text(
            text = FormatUtils.formatCurrency(balance.totalValue),
            style = DataMonoStyle.copy(fontWeight = FontWeight.Medium),
            color = ApexOnSurface,
            modifier = Modifier.weight(0.8f),
            textAlign = TextAlign.End,
        )
    }
}

/**
 * Transaction row in the activity list.
 */
@Composable
private fun TransactionRow(transaction: WalletTransaction) {
    val (icon, iconColor) = when (transaction.type) {
        "DEPOSIT" -> Icons.Default.ArrowDownward to ApexGreen
        "WITHDRAWAL" -> Icons.Default.ArrowUpward to ApexError
        "TRADE_SETTLEMENT" -> Icons.Default.SwapHoriz to ApexGreenDim
        "FEE" -> Icons.Default.Receipt to ApexOnSurfaceVariant
        else -> Icons.Default.Help to ApexOutline
    }

    val statusColor = when (transaction.status) {
        "COMPLETED" -> ApexGreen
        "PENDING" -> ApexGreenDim.copy(alpha = 0.7f)
        "FAILED" -> ApexError
        else -> ApexOnSurfaceVariant
    }

    val amountColor = when {
        transaction.amount > 0 -> ApexGreen
        transaction.amount < 0 -> ApexError
        else -> ApexOnSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ApexSurface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = transaction.type,
                tint = iconColor,
                modifier = Modifier.size(16.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        // Info
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = transaction.type.replace("_", " "),
                    style = DataMonoStyle.copy(fontWeight = FontWeight.SemiBold),
                    color = ApexOnSurface,
                )

                // Amount
                Text(
                    text = "${if (transaction.amount > 0) "+" else ""}${FormatUtils.formatQuantity(transaction.amount)} ${transaction.asset}",
                    style = DataMonoStyle.copy(fontWeight = FontWeight.Bold),
                    color = amountColor,
                )
            }

            Spacer(Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = transaction.description,
                    style = BodySmStyle.copy(fontSize = 10.sp),
                    color = ApexOutline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                Spacer(Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status dot
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = FormatUtils.formatRelativeTime(transaction.timestamp),
                        style = BodySmStyle.copy(fontSize = 10.sp),
                        color = ApexOutline,
                    )
                }
            }
        }
    }
}
