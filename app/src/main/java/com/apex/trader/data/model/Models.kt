package com.apex.trader.data.model

import kotlinx.serialization.Serializable

/**
 * Represents a stock/crypto ticker in the market watchlist.
 */
@Serializable
data class MarketTicker(
    val symbol: String,
    val name: String,
    val price: Double,
    val bidPrice: Double,
    val askPrice: Double,
    val changePercent: Double, // positive = gain, negative = loss
    val volume: Long = 0L,
)

/**
 * Represents an open position in the user's portfolio.
 */
@Serializable
data class Position(
    val symbol: String,
    val quantity: Int,
    val avgEntryPrice: Double,
    val currentPrice: Double,
    val unrealizedPnl: Double,
)

/**
 * Portfolio overview data.
 */
@Serializable
data class PortfolioSummary(
    val totalMarketValue: Double,
    val cashBalance: Double,
    val totalPnl: Double,
    val totalPnlPercent: Double,
    val positions: List<Position>,
)

/**
 * Order types supported by the trading system.
 */
enum class OrderType {
    MARKET,
    LIMIT,
    STOP,
}

/**
 * Order side — buy or sell.
 */
enum class OrderSide {
    BUY,
    SELL,
}

/**
 * Order status.
 */
enum class OrderStatus {
    FILLED,
    PENDING,
    PARTIALLY_FILLED,
    CANCELLED,
    REJECTED,
}

/**
 * Represents a trade order to be submitted.
 */
@Serializable
data class TradeOrder(
    val symbol: String,
    val side: String, // "BUY" or "SELL"
    val type: String, // "MARKET", "LIMIT", "STOP"
    val quantity: Double,
    val price: Double? = null, // null for MARKET orders
)

/**
 * Represents a completed or pending order in the history.
 */
@Serializable
data class OrderRecord(
    val id: String,
    val symbol: String,
    val side: String,
    val type: String,
    val quantity: Double,
    val price: Double,
    val total: Double,
    val status: String, // "FILLED", "PENDING", "PARTIALLY_FILLED", "CANCELLED"
    val timestamp: Long,
    val filledQuantity: Double = 0.0,
    val fee: Double = 0.0,
)

/**
 * Error response from API.
 */
@Serializable
data class ApiErrorResponse(
    val error: ApiErrorDetail
)

@Serializable
data class ApiErrorDetail(
    val code: String,
    val message: String
)

/**
 * Authentication request (used for login).
 */
@Serializable
data class AuthRequest(
    val login: String,
    val password: String,
)

/**
 * Authentication request for registration.
 */
@Serializable
data class RegisterRequest(
    val login: String,
    val password: String,
    val displayName: String,
)

/**
 * Registration response.
 */
@Serializable
data class RegisterResponse(
    val userId: String,
    val login: String,
    val displayName: String,
)

/**
 * User data from API.
 */
@Serializable
data class UserDto(
    val userId: String,
    val displayName: String,
)

/**
 * Login response.
 */
@Serializable
data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresInSec: Long,
    val user: UserDto,
)

/**
 * Instrument definition.
 */
@Serializable
data class Instrument(
    val symbol: String,
    val name: String,
    val currency: String,
    val lotSize: Int,
    val isTradingEnabled: Boolean,
)

/**
 * Latest quote for an instrument.
 */
@Serializable
data class Quote(
    val symbol: String,
    val price: String,
    val bid: String,
    val ask: String,
    val change24h: String,
    val timestamp: String,
)

/**
 * Response for multiple quotes.
 */
@Serializable
data class QuotesResponse(
    val items: List<Quote>
)

/**
 * Response for instruments.
 */
@Serializable
data class InstrumentsResponse(
    val items: List<Instrument>
)

/**
 * Historical candle point from the API.
 */
@Serializable
data class Candle(
    val ts: String,
    val open: String,
    val high: String,
    val low: String,
    val close: String,
    val volume: Long,
) {
    fun toPricePoint(): PricePoint {
        val timestamp = try {
            java.time.Instant.parse(ts).toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
        return PricePoint(
            timestamp = timestamp,
            open = open.toDoubleOrNull() ?: 0.0,
            high = high.toDoubleOrNull() ?: 0.0,
            low = low.toDoubleOrNull() ?: 0.0,
            close = close.toDoubleOrNull() ?: 0.0,
            volume = volume,
        )
    }
}

/**
 * Quote history response.
 */
@Serializable
data class QuoteHistoryResponse(
    val symbol: String,
    val interval: String,
    val items: List<Candle>,
)

/**
 * API Portfolio structure.
 */
@Serializable
data class ApiPortfolio(
    val accountId: String,
    val currency: String,
    val cashBalance: String,
    val marketValue: String,
    val positions: List<ApiPosition>,
)

/**
 * API Position structure.
 */
@Serializable
data class ApiPosition(
    val symbol: String,
    val qty: Long,
    val avgPrice: String,
    val lastPrice: String,
    val marketValue: String,
    val unrealizedPnl: String,
)

/**
 * Market order execution request.
 */
@Serializable
data class MarketOrderRequest(
    val symbol: String,
    val side: String,
    val qty: Long,
)

/**
 * Market order execution response.
 */
@Serializable
data class ExecuteOrderResponse(
    val orderId: String,
    val tradeId: String,
    val status: String,
    val symbol: String,
    val side: String,
    val qty: Long,
    val executedPrice: String,
    val executedAt: String,
)

/**
 * Historical price point for charts (internal UI model).
 */
@Serializable
data class PricePoint(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long = 0L,
)

/**
 * Wallet balance for a specific asset.
 */
@Serializable
data class WalletBalance(
    val asset: String,
    val assetName: String,
    val available: Double,
    val locked: Double, // in open orders
    val totalValue: Double, // in USD
    val iconSymbol: String = "", // for display
)

/**
 * Wallet transaction (deposit / withdrawal / trade settlement).
 */
@Serializable
data class WalletTransaction(
    val id: String,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "TRADE_SETTLEMENT", "FEE"
    val asset: String,
    val amount: Double,
    val status: String, // "COMPLETED", "PENDING", "FAILED"
    val timestamp: Long,
    val txHash: String? = null,
    val description: String = "",
)

/**
 * User account info (Internal legacy).
 */
@Serializable
data class UserAccount(
    val id: String,
    val institutionId: String,
    val displayName: String,
    val accountType: String, // "INDIVIDUAL", "INSTITUTIONAL", "DEMO"
    val createdAt: Long,
)
