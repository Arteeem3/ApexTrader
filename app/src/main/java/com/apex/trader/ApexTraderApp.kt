package com.apex.trader

import android.app.Application

import com.apex.trader.data.repository.TradingRepository

/**
 * Application class for Apex Trader.
 */
class ApexTraderApp : Application() {

    val repository: TradingRepository by lazy {
        TradingRepository()
    }

    override fun onCreate() {
        super.onCreate()
        // Initialize any app-level components here
        // e.g. logging, crash reporting, DI container
    }
}
