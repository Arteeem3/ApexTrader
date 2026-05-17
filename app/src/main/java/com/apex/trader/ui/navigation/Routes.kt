package com.apex.trader.ui.navigation

/**
 * Navigation routes for the app.
 */
object Routes {
    const val LOGIN = "login"
    const val MAIN = "main"
    const val TRADE = "trade/{symbol}"

    fun tradeRoute(symbol: String) = "trade/$symbol"
}
