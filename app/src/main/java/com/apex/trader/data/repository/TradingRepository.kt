package com.apex.trader.data.repository

import com.apex.trader.data.model.*
import com.apex.trader.data.remote.ApiService
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * Repository that communicates with the real API based on OpenAPI spec.
 * Features not supported by the API (Wallet, Order History) are simulated locally
 * to satisfy the core application functionality requirements.
 */
class TradingRepository(
    private val apiService: ApiService = ApiService()
) {
    companion object {
        @Volatile
        private var instance: TradingRepository? = null

        fun getInstance(): TradingRepository {
            return instance ?: synchronized(this) {
                instance ?: TradingRepository().also { instance = it }
            }
        }
    }

    private var isAuthenticated = false
    private var currentLogin: String = ""

    // ── Local Mock Storage for Missing API Endpoints ──
    private val localOrders = mutableListOf<OrderRecord>()
    private val localTransactions = mutableListOf<WalletTransaction>()
    private val localBalances = mutableMapOf<String, WalletBalance>()

    init {
        // Initialize local wallet with some base funds
        localBalances["USD"] = WalletBalance(
            asset = "USD",
            assetName = "US Dollar",
            available = 10000.0,
            locked = 0.0,
            totalValue = 10000.0,
            iconSymbol = "$"
        )
    }

    // ── Auth ──

    suspend fun authenticate(login: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.authenticate(AuthRequest(login = login, password = password))
            apiService.setSessionToken(response.accessToken)
            isAuthenticated = true
            currentLogin = login
            Result.success(response)
        } catch (e: ResponseException) {
            val errorMsg = try {
                val jsonStr = e.response.bodyAsText()
                val apiError = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(jsonStr)
                apiError.error.message
            } catch (ex: Exception) {
                null
            }
            val status = e.response.status.value
            Result.failure(Exception(errorMsg ?: "Ошибка сервера ($status)"))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Ошибка соединения: $message"))
        }
    }

    suspend fun register(login: String, password: String): Result<RegisterResponse> {
        return try {
            // DisplayName can just be login for now since our UI doesn't collect it
            val response = apiService.register(RegisterRequest(login = login, password = password, displayName = login))
            Result.success(response)
        } catch (e: ResponseException) {
            val errorMsg = try {
                val jsonStr = e.response.bodyAsText()
                val apiError = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(jsonStr)
                apiError.error.message
            } catch (ex: Exception) {
                null
            }
            val status = e.response.status.value
            Result.failure(Exception(errorMsg ?: "Ошибка регистрации ($status)"))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Ошибка соединения: $message"))
        }
    }

    fun restoreSession(token: String, login: String) {
        apiService.setSessionToken(token)
        isAuthenticated = true
        currentLogin = login
    }

    fun getApiService(): ApiService = apiService
    fun getCurrentLogin(): String = currentLogin

    fun observeQuotes(symbols: List<String>) = apiService.observeQuotes(symbols)

    // ── Markets ──

    suspend fun getMarketTickers(): Result<List<MarketTicker>> {
        return try {
            // 1. Fetch instruments
            val instruments = apiService.getInstruments().items
            
            // 2. Fetch quotes for these instruments
            val symbols = instruments.map { it.symbol }
            if (symbols.isEmpty()) {
                return Result.success(emptyList())
            }
            
            val quotes = apiService.getQuotes(symbols).items
            val quotesMap = quotes.associateBy { it.symbol }

            // 3. Combine into MarketTicker
            val tickers = instruments.map { inst ->
                val quote = quotesMap[inst.symbol]
                MarketTicker(
                    symbol = inst.symbol,
                    name = inst.name,
                    price = quote?.price?.toDoubleOrNull() ?: 0.0,
                    bidPrice = quote?.bid?.toDoubleOrNull() ?: 0.0,
                    askPrice = quote?.ask?.toDoubleOrNull() ?: 0.0,
                    changePercent = quote?.change24h?.toDoubleOrNull() ?: 0.0,
                    volume = 0L
                )
            }
            Result.success(tickers)
        } catch (e: ResponseException) {
            val errorMsg = try {
                val jsonStr = e.response.bodyAsText()
                val apiError = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(jsonStr)
                apiError.error.message
            } catch (ex: Exception) {
                null
            }
            val status = e.response.status.value
            Result.failure(Exception(errorMsg ?: "Ошибка сервера ($status)"))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Ошибка соединения: $message"))
        }
    }

    suspend fun getQuoteHistory(
        symbol: String,
        interval: String = "1m",
    ): Result<List<PricePoint>> {
        return try {
            val now = Instant.now()
            val from = when (interval) {
                "1m" -> now.minus(1, ChronoUnit.HOURS)
                "5m" -> now.minus(5, ChronoUnit.HOURS)
                "15m" -> now.minus(12, ChronoUnit.HOURS)
                "1h" -> now.minus(2, ChronoUnit.DAYS)
                "1d" -> now.minus(30, ChronoUnit.DAYS)
                else -> now.minus(1, ChronoUnit.HOURS)
            }
            // Add Z to match date-time format if needed, but ISO-8601 is produced by toString
            val response = apiService.getQuoteHistory(symbol, from.toString(), now.toString(), interval)
            
            if (response.items.isNotEmpty()) {
                Result.success(response.items.map { it.toPricePoint() })
            } else {
                Result.failure(Exception("Нет данных для $symbol"))
            }
        } catch (e: ResponseException) {
            val errorMsg = try {
                val jsonStr = e.response.bodyAsText()
                val apiError = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(jsonStr)
                apiError.error.message
            } catch (ex: Exception) {
                null
            }
            val status = e.response.status.value
            Result.failure(Exception(errorMsg ?: "Ошибка сервера ($status)"))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Ошибка соединения: $message"))
        }
    }

    suspend fun getPriceHistory(symbol: String, interval: String = "15m"): Result<List<PricePoint>> {
        return getQuoteHistory(symbol, interval)
    }

    // ── Portfolio ──

    suspend fun getPortfolio(): Result<PortfolioSummary> {
        return try {
            val apiPort = apiService.getPortfolio()
            
            val positions = apiPort.positions.map { apiPos ->
                Position(
                    symbol = apiPos.symbol,
                    quantity = apiPos.qty.toInt(),
                    avgEntryPrice = apiPos.avgPrice.toDoubleOrNull() ?: 0.0,
                    currentPrice = apiPos.lastPrice.toDoubleOrNull() ?: 0.0,
                    unrealizedPnl = apiPos.unrealizedPnl.toDoubleOrNull() ?: 0.0,
                )
            }

            val totalPnl = positions.sumOf { it.unrealizedPnl }
            val marketValue = apiPort.marketValue.toDoubleOrNull() ?: 0.0
            val cashBalance = apiPort.cashBalance.toDoubleOrNull() ?: 0.0
            val totalValue = marketValue + cashBalance
            
            val totalPnlPercent = if (totalValue > 0) (totalPnl / totalValue) * 100 else 0.0

            // Sync local wallet cash balance with real API portfolio
            localBalances["USD"] = WalletBalance(
                asset = "USD",
                assetName = "US Dollar",
                available = cashBalance,
                locked = 0.0,
                totalValue = cashBalance,
                iconSymbol = "$"
            )

            Result.success(PortfolioSummary(
                totalMarketValue = totalValue,
                cashBalance = cashBalance,
                totalPnl = totalPnl,
                totalPnlPercent = totalPnlPercent,
                positions = positions
            ))
        } catch (e: ResponseException) {
            val errorMsg = try {
                val jsonStr = e.response.bodyAsText()
                val apiError = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(jsonStr)
                apiError.error.message
            } catch (ex: Exception) {
                null
            }
            val status = e.response.status.value
            Result.failure(Exception(errorMsg ?: "Ошибка сервера ($status)"))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Ошибка соединения: $message"))
        }
    }

    // ── Orders ──

    suspend fun submitOrder(order: TradeOrder): Result<TradeOrder> {
        return try {
            if (order.type != "MARKET") {
                return Result.failure(Exception("Only MARKET orders are supported by API"))
            }
            
            val request = MarketOrderRequest(
                symbol = order.symbol,
                side = order.side,
                qty = order.quantity.toLong()
            )
            val response = apiService.submitMarketOrder(request)
            
            // Save locally for history
            val record = OrderRecord(
                id = response.orderId,
                symbol = response.symbol,
                side = response.side,
                type = "MARKET",
                quantity = response.qty.toDouble(),
                price = response.executedPrice.toDoubleOrNull() ?: 0.0,
                total = (response.executedPrice.toDoubleOrNull() ?: 0.0) * response.qty,
                status = response.status,
                timestamp = try { java.time.Instant.parse(response.executedAt).toEpochMilli() } catch(e:Exception) { System.currentTimeMillis() },
                filledQuantity = response.qty.toDouble(),
                fee = 0.0
            )
            localOrders.add(0, record)

            Result.success(order)
        } catch (e: ResponseException) {
            val errorMsg = try {
                val jsonStr = e.response.bodyAsText()
                val apiError = Json { ignoreUnknownKeys = true }.decodeFromString<ApiErrorResponse>(jsonStr)
                apiError.error.message
            } catch (ex: Exception) {
                null
            }
            val status = e.response.status.value
            Result.failure(Exception(errorMsg ?: "Ошибка сервера ($status)"))
        } catch (e: Exception) {
            val message = e.message ?: e.javaClass.simpleName
            Result.failure(Exception("Ошибка соединения: $message"))
        }
    }

    suspend fun getOrderHistory(): Result<List<OrderRecord>> {
        // Return locally simulated order history
        return Result.success(localOrders.toList())
    }

    // ── Wallet (Locally simulated) ──

    suspend fun getWalletBalances(): Result<List<WalletBalance>> {
        return Result.success(localBalances.values.toList())
    }

    suspend fun getWalletTransactions(): Result<List<WalletTransaction>> {
        return Result.success(localTransactions.toList())
    }

    suspend fun requestDeposit(asset: String, amount: Double): Result<WalletTransaction> {
        val tx = WalletTransaction(
            id = UUID.randomUUID().toString(),
            type = "DEPOSIT",
            asset = asset,
            amount = amount,
            status = "COMPLETED",
            timestamp = System.currentTimeMillis(),
            description = "Deposit via local simulation"
        )
        localTransactions.add(0, tx)
        
        val current = localBalances[asset]?.available ?: 0.0
        localBalances[asset] = WalletBalance(
            asset = asset,
            assetName = asset, // simplified
            available = current + amount,
            locked = 0.0,
            totalValue = current + amount,
            iconSymbol = asset.take(1)
        )
        return Result.success(tx)
    }

    suspend fun requestWithdrawal(asset: String, amount: Double): Result<WalletTransaction> {
        val current = localBalances[asset]?.available ?: 0.0
        if (current < amount) {
            return Result.failure(Exception("Insufficient funds"))
        }

        val tx = WalletTransaction(
            id = UUID.randomUUID().toString(),
            type = "WITHDRAWAL",
            asset = asset,
            amount = -amount,
            status = "COMPLETED",
            timestamp = System.currentTimeMillis(),
            description = "Withdrawal via local simulation"
        )
        localTransactions.add(0, tx)
        
        localBalances[asset] = WalletBalance(
            asset = asset,
            assetName = asset,
            available = current - amount,
            locked = 0.0,
            totalValue = current - amount,
            iconSymbol = asset.take(1)
        )
        return Result.success(tx)
    }
}
