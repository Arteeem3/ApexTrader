package com.apex.trader.data.remote

import com.apex.trader.data.model.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.websocket.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.websocket.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Ktor-based API service for communicating with the backend.
 * All endpoints match the OpenAPI specification for mobile.msuny-c.ru.
 */
class ApiService(
    private val baseUrl: String = "http://mobile.msuny-c.ru/api/v1",
    private val wsUrl: String = "ws://mobile.msuny-c.ru/api/v1/ws/quotes"
) {
    private val json = Json {
        prettyPrint = false
        isLenient = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val client = HttpClient(OkHttp) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(this@ApiService.json)
        }
        install(WebSockets)
        install(Logging) {
            logger = Logger.ANDROID
            level = LogLevel.BODY
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 120_000
            connectTimeoutMillis = 120_000
            socketTimeoutMillis = 120_000
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            header(HttpHeaders.UserAgent, "ApexTrader/1.0 (Android)")
        }
    }

    private var sessionToken: String? = null

    fun setSessionToken(token: String?) {
        sessionToken = token
    }

    fun getSessionToken(): String? = sessionToken

    // ── Auth ──

    suspend fun authenticate(request: AuthRequest): LoginResponse {
        return client.post("$baseUrl/auth/login") {
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterRequest): RegisterResponse {
        return client.post("$baseUrl/auth/register") {
            setBody(request)
        }.body()
    }

    // ── Quotes / Charts ──

    suspend fun getInstruments(): InstrumentsResponse {
        return client.get("$baseUrl/instruments").body()
    }

    suspend fun getQuotes(symbols: List<String>): QuotesResponse {
        val symbolsStr = symbols.joinToString(",")
        return client.get("$baseUrl/quotes") {
            parameter("symbols", symbolsStr)
        }.body()
    }

    suspend fun getQuoteHistory(
        symbol: String,
        from: String,
        to: String,
        interval: String = "1m",
    ): QuoteHistoryResponse {
        return client.get("$baseUrl/quotes/history") {
            sessionToken?.let { bearerAuth(it) }
            parameter("symbol", symbol)
            parameter("from", from)
            parameter("to", to)
            parameter("interval", interval)
        }.body()
    }

    // ── Portfolio ──

    suspend fun getPortfolio(): ApiPortfolio {
        return client.get("$baseUrl/portfolio") {
            sessionToken?.let { bearerAuth(it) }
        }.body()
    }

    // ── Orders ──

    suspend fun submitMarketOrder(request: MarketOrderRequest): ExecuteOrderResponse {
        return client.post("$baseUrl/orders/market") {
            sessionToken?.let { bearerAuth(it) }
            setBody(request)
        }.body()
    }

    // ── WebSocket ──

    fun observeQuotes(symbols: List<String>): Flow<Quote> = flow {
        client.webSocket(wsUrl, {
            sessionToken?.let { bearerAuth(it) }
        }) {
            val subscribeAction = """{"action":"SUBSCRIBE","symbols":${json.encodeToString(symbols)}}"""
            send(subscribeAction)

            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val text = frame.readText()
                    try {
                        val quote = json.decodeFromString<Quote>(text)
                        emit(quote)
                    } catch (e: Exception) {
                        // Ignore non-quote messages
                    }
                }
            }
        }
    }

    fun close() {
        client.close()
    }
}
