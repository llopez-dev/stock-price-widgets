package com.llopezdev.stockwidgets.marketdata

internal data class StockQuote(
    val symbol: String,
    val price: Double,
    val change: Double,
    val percentageChange: Double,
    val timestampMillis: Long,
)

internal data class CachedQuoteEntry(
    val quote: StockQuote?,
    val refreshFailed: Boolean,
)
