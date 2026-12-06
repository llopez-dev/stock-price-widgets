package com.llopezdev.stockwidgets.marketdata

import com.llopezdev.stockwidgets.widget.WidgetConfiguration
import org.json.JSONException
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

internal class FinnhubQuoteRepository(
    private val apiKey: String,
    private val connectionFactory: (URL) -> HttpURLConnection = {
        it.openConnection() as HttpURLConnection
    },
) {
    fun getQuote(symbol: String): StockQuote {
        if (apiKey.isBlank()) {
            throw FinnhubQuoteException("Finnhub API key is not configured.")
        }

        val normalizedSymbol = WidgetConfiguration.normalizeTicker(symbol)
            ?: throw FinnhubQuoteException("Invalid stock symbol.")
        val encodedSymbol = URLEncoder.encode(normalizedSymbol, StandardCharsets.UTF_8.name())
        val connection = connectionFactory(URL("$QUOTE_ENDPOINT?symbol=$encodedSymbol"))
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECTION_TIMEOUT_MILLIS
            connection.readTimeout = READ_TIMEOUT_MILLIS
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Finnhub-Token", apiKey)

            val responseCode = connection.responseCode
            val responseStream = if (responseCode in HTTP_SUCCESS_RANGE) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val responseBody = responseStream
                ?.bufferedReader(StandardCharsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()

            if (responseCode == HTTP_TOO_MANY_REQUESTS || responseCode >= HTTP_SERVER_ERROR_MIN) {
                throw FinnhubQuoteException(
                    message = "Finnhub temporarily rejected the quote request.",
                    retryable = true,
                )
            }
            if (responseCode !in HTTP_SUCCESS_RANGE) {
                throw FinnhubQuoteException("Finnhub rejected the quote request.")
            }

            return FinnhubQuoteParser.parse(normalizedSymbol, responseBody)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val QUOTE_ENDPOINT = "https://finnhub.io/api/v1/quote"
        const val CONNECTION_TIMEOUT_MILLIS = 10_000
        const val READ_TIMEOUT_MILLIS = 10_000
        const val HTTP_TOO_MANY_REQUESTS = 429
        const val HTTP_SERVER_ERROR_MIN = 500
        val HTTP_SUCCESS_RANGE = 200..299
    }
}

internal class FinnhubQuoteException(
    message: String,
    val retryable: Boolean = false,
    cause: Throwable? = null,
) : Exception(message, cause)

internal object FinnhubQuoteParser {
    fun parse(symbol: String, responseBody: String): StockQuote {
        val response = try {
            JSONObject(responseBody)
        } catch (exception: JSONException) {
            throw FinnhubQuoteException(
                "Finnhub returned an invalid quote response.",
                cause = exception,
            )
        }

        val price = response.optDouble("c", Double.NaN)
        val change = response.optDouble("d", Double.NaN)
        val percentageChange = response.optDouble("dp", Double.NaN)
        val timestampSeconds = response.optLong("t", 0L)
        if (!price.isFinite() || price <= 0.0 ||
            !change.isFinite() || !percentageChange.isFinite() ||
            timestampSeconds <= 0L || timestampSeconds > Long.MAX_VALUE / 1_000L
        ) {
            throw FinnhubQuoteException("Finnhub returned no usable quote for $symbol.")
        }

        return StockQuote(
            symbol = symbol,
            price = price,
            change = change,
            percentageChange = percentageChange,
            timestampMillis = timestampSeconds * 1_000L,
        )
    }
}
