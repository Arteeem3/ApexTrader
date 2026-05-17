package com.apex.trader.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Language { RU, EN }

class L10n {
    var language by mutableStateOf(Language.RU)

    val strings: Map<String, String>
        get() = if (language == Language.RU) ruStrings else enStrings

    operator fun get(key: String): String = strings[key] ?: key

    private val ruStrings = mapOf(
        "app_title" to "APEX TRADER",
        "login_tab" to "ВХОД",
        "register_tab" to "РЕГИСТРАЦИЯ",
        "login_label" to "ЛОГИН",
        "password_label" to "ПАРОЛЬ",
        "confirm_password_label" to "ПОДТВЕРЖДЕНИЕ ПАРОЛЯ",
        "login_placeholder" to "Введите логин",
        "login_button" to "ВОЙТИ",
        "register_button" to "ЗАРЕГИСТРИРОВАТЬСЯ",
        "demo_accounts" to "ДЕМО АККАУНТЫ",
        "markets_title" to "Рынки",
        "live_watchlist" to "ПРЯМОЙ ЭФИР",
        "portfolio_title" to "Портфель",
        "orders_title" to "Ордера",
        "wallet_title" to "Кошелек",
        "filter" to "Фильтр",
        "symbol" to "СИМВОЛ",
        "price" to "ЦЕНА",
        "bid_ask" to "БИД / АСК",
        "change_24h" to "24Ч %",
        "buy" to "КУПИТЬ",
        "sell" to "ПРОДАТЬ",
        "amount" to "КОЛИЧЕСТВО",
        "total_value" to "Общая стоимость",
        "cash_balance" to "Доступные средства",
        "unrealized_pnl" to "Нереализованный P&L",
        "empty_portfolio" to "Ваш портфель пуст",
        "error_connection" to "Ошибка соединения",
        "retry" to "Повторить",
        "logout" to "Выйти",
        "filled" to "Исполнен",
        "pending" to "Ожидает",
        "cancelled" to "Отменен",
        "all" to "Все",
        "assets" to "Активы",
        "activity" to "История",
        "deposit" to "Депозит",
        "withdraw" to "Вывод",
        "available" to "Доступно",
        "confirm" to "Подтвердить",
        "cancel" to "Отмена",
    )

    private val enStrings = mapOf(
        "app_title" to "APEX TRADER",
        "login_tab" to "LOGIN",
        "register_tab" to "REGISTER",
        "login_label" to "LOGIN",
        "password_label" to "PASSWORD",
        "confirm_password_label" to "CONFIRM PASSWORD",
        "login_placeholder" to "Enter login",
        "login_button" to "LOGIN",
        "register_button" to "REGISTER",
        "demo_accounts" to "DEMO ACCOUNTS",
        "markets_title" to "Markets",
        "live_watchlist" to "LIVE WATCHLIST",
        "portfolio_title" to "Portfolio",
        "orders_title" to "Orders",
        "wallet_title" to "Wallet",
        "filter" to "Filter",
        "symbol" to "SYMBOL",
        "price" to "PRICE",
        "bid_ask" to "BID / ASK",
        "change_24h" to "24H %",
        "buy" to "BUY",
        "sell" to "SELL",
        "amount" to "AMOUNT",
        "total_value" to "Total Value",
        "cash_balance" to "Cash Balance",
        "unrealized_pnl" to "Unrealized P&L",
        "empty_portfolio" to "Your portfolio is empty",
        "error_connection" to "Connection error",
        "retry" to "Retry",
        "logout" to "Logout",
        "filled" to "Filled",
        "pending" to "Pending",
        "cancelled" to "Cancelled",
        "all" to "All",
        "assets" to "Assets",
        "activity" to "Activity",
        "deposit" to "Deposit",
        "withdraw" to "Withdraw",
        "available" to "Available",
        "confirm" to "Confirm",
        "cancel" to "Cancel",
    )

    companion object {
        val current = L10n()
    }
}

val LocalL10n = compositionLocalOf { L10n.current }

@Composable
fun l10n(key: String): String = LocalL10n.current[key]
