package com.llopezdev.stockwidgets.marketdata

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FinnhubQuoteRepositoryTest {
    @Test
    fun fetchesCurrentPriceAndDailyChangeWithoutPuttingTokenInUrl() {
        var connection: StubConnection? = null
        var requestUrl: URL? = null
        val repository = FinnhubQuoteRepository("local-test-token") { url ->
            requestUrl = url
            StubConnection(url, HTTP_OK, VALID_QUOTE).also { connection = it }
        }

        val quote = repository.getQuote(" aapl ")

        assertEquals("AAPL", quote.symbol)
        assertEquals(183.12, quote.price, 0.0)
        assertEquals(-1.12, quote.change, 0.0)
        assertEquals(-0.61, quote.percentageChange, 0.0)
        assertEquals(QUOTE_TIMESTAMP_SECONDS * 1_000L, quote.timestampMillis)
        assertEquals("local-test-token", connection?.headers?.get("X-Finnhub-Token"))
        assertTrue(requestUrl?.query?.contains("symbol=AAPL") == true)
        assertFalse(requestUrl?.query?.contains("token=") == true)
    }

    @Test
    fun rejectsAnEmptyProviderResponseInsteadOfCreatingAQuote() {
        val repository = FinnhubQuoteRepository("local-test-token") { url ->
            StubConnection(url, HTTP_OK, EMPTY_QUOTE)
        }

        val exception = org.junit.Assert.assertThrows(FinnhubQuoteException::class.java) {
            repository.getQuote("AAPL")
        }

        assertFalse(exception.retryable)
    }

    @Test
    fun marksRateLimitResponsesAsRetryable() {
        val repository = FinnhubQuoteRepository("local-test-token") { url ->
            StubConnection(url, HTTP_TOO_MANY_REQUESTS, """{"error":"rate limit"}""")
        }

        val exception = org.junit.Assert.assertThrows(FinnhubQuoteException::class.java) {
            repository.getQuote("AAPL")
        }

        assertTrue(exception.retryable)
    }

    @Test
    fun doesNotMakeARequestWithoutAnApiKey() {
        var requestStarted = false
        val repository = FinnhubQuoteRepository("") {
            requestStarted = true
            StubConnection(it, HTTP_OK, VALID_QUOTE)
        }

        org.junit.Assert.assertThrows(FinnhubQuoteException::class.java) {
            repository.getQuote("AAPL")
        }

        assertFalse(requestStarted)
    }

    private class StubConnection(
        url: URL,
        private val statusCode: Int,
        private val body: String,
    ) : HttpURLConnection(url) {
        val headers = mutableMapOf<String, String>()

        override fun connect() = Unit

        override fun disconnect() = Unit

        override fun usingProxy() = false

        override fun setRequestProperty(field: String, newValue: String) {
            headers[field] = newValue
        }

        override fun getResponseCode() = statusCode

        override fun getInputStream(): InputStream =
            ByteArrayInputStream(body.toByteArray(Charsets.UTF_8))

        override fun getErrorStream(): InputStream? =
            if (statusCode >= HTTP_BAD_REQUEST) {
                ByteArrayInputStream(body.toByteArray(Charsets.UTF_8))
            } else {
                null
            }
    }

    private companion object {
        const val HTTP_OK = 200
        const val HTTP_BAD_REQUEST = 400
        const val HTTP_TOO_MANY_REQUESTS = 429
        const val QUOTE_TIMESTAMP_SECONDS = 1_735_689_600L
        const val VALID_QUOTE =
            """{"c":183.12,"d":-1.12,"dp":-0.61,"pc":184.24,"t":1735689600}"""
        const val EMPTY_QUOTE =
            """{"c":0,"d":0,"dp":0,"pc":0,"t":0}"""
    }
}
