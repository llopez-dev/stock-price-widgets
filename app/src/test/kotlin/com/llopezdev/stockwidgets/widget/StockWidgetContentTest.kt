package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.assertHasText
import androidx.glance.testing.unit.hasText
import com.llopezdev.stockwidgets.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StockWidgetContentTest {
    private val context: Context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun noDataStateShowsTickerAndUnavailableFieldsWithoutInventingAQuote() =
        runGlanceAppWidgetUnitTest {
            setAppWidgetSize(DpSize(250.dp, 160.dp))
            provideComposable {
                StockWidgetContent(
                    context = context,
                    configuration = WidgetConfiguration("AAPL", StockChartRange.THREE_YEARS),
                    quoteState = StockWidgetQuoteState.NoData,
                )
            }

            onNode(hasText("AAPL")).assertHasText("AAPL")
            onNode(hasText(context.getString(R.string.widget_price_unavailable)))
                .assertHasText(context.getString(R.string.widget_price_unavailable))
            onNode(hasText(context.getString(R.string.widget_change_unavailable)))
                .assertHasText(context.getString(R.string.widget_change_unavailable))
            onNode(hasText(context.getString(R.string.widget_chart_unavailable)))
                .assertHasText(context.getString(R.string.widget_chart_unavailable))
            onNode(hasText("TEST_PRICE")).assertDoesNotExist()
        }

    @Test
    fun compactWidgetShowsTickerPriceAndDataStatus() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(160.dp, 100.dp))
        provideComposable {
            StockWidgetContent(
                context = context,
                configuration = WidgetConfiguration("MSFT", StockChartRange.ALL_TIME),
                quoteState = StockWidgetQuoteState.NoData,
            )
        }

        onNode(hasText("MSFT")).assertHasText("MSFT")
        onNode(hasText(context.getString(R.string.widget_market_data_not_connected)))
            .assertHasText(context.getString(R.string.widget_market_data_not_connected))
    }

    @Test
    fun availableStateDisplaysFormattedQuoteAndTimestamp() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(250.dp, 220.dp))
        provideComposable {
            StockWidgetContent(
                context = context,
                configuration = WidgetConfiguration("DEMO", StockChartRange.THREE_YEARS),
                quoteState = StockWidgetQuoteState.Available(testQuote()),
            )
        }

        onNode(hasText("TEST_PRICE TEST_CURRENCY"))
            .assertHasText("TEST_PRICE TEST_CURRENCY")
        onNode(hasText("TEST_CHANGE (TEST_PERCENT)"))
            .assertHasText("TEST_CHANGE (TEST_PERCENT)")
        onNode(hasText("TEST_TIMESTAMP")).assertHasText("TEST_TIMESTAMP")
    }

    @Test
    fun staleStateKeepsLastQuoteAndMarksItStale() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(250.dp, 220.dp))
        provideComposable {
            StockWidgetContent(
                context = context,
                configuration = WidgetConfiguration("DEMO", StockChartRange.ALL_TIME),
                quoteState = StockWidgetQuoteState.Stale(testQuote()),
            )
        }

        onNode(hasText("TEST_PRICE TEST_CURRENCY"))
            .assertHasText("TEST_PRICE TEST_CURRENCY")
        onNode(hasText(context.getString(R.string.widget_quote_stale)))
            .assertHasText(context.getString(R.string.widget_quote_stale))
    }

    @Test
    fun errorStateUsesCachedQuoteAsStaleWhenAvailable() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(250.dp, 220.dp))
        provideComposable {
            StockWidgetContent(
                context = context,
                configuration = WidgetConfiguration("DEMO", StockChartRange.THREE_YEARS),
                quoteState = StockWidgetQuoteState.Error(cachedQuote = testQuote()),
            )
        }

        onNode(hasText("TEST_PRICE TEST_CURRENCY"))
            .assertHasText("TEST_PRICE TEST_CURRENCY")
        onNode(hasText(context.getString(R.string.widget_quote_stale_error)))
            .assertHasText(context.getString(R.string.widget_quote_stale_error))
    }

    @Test
    fun loadingAndUncachedErrorHaveExplicitStates() {
        runGlanceAppWidgetUnitTest {
            setAppWidgetSize(DpSize(160.dp, 100.dp))
            provideComposable {
                StockWidgetContent(
                    context = context,
                    configuration = WidgetConfiguration("AAPL", StockChartRange.THREE_YEARS),
                    quoteState = StockWidgetQuoteState.Loading,
                )
            }

            onNode(hasText(context.getString(R.string.widget_loading_quote)))
                .assertHasText(context.getString(R.string.widget_loading_quote))
        }

        runGlanceAppWidgetUnitTest {
            setAppWidgetSize(DpSize(250.dp, 160.dp))
            provideComposable {
                StockWidgetContent(
                    context = context,
                    configuration = WidgetConfiguration("AAPL", StockChartRange.THREE_YEARS),
                    quoteState = StockWidgetQuoteState.Error(),
                )
            }

            onNode(hasText(context.getString(R.string.widget_quote_load_error)))
                .assertHasText(context.getString(R.string.widget_quote_load_error))
            onNode(hasText("TEST_PRICE")).assertDoesNotExist()
        }
    }

    @Test
    fun hiddenDisplayFieldsStayHiddenWhenConfigured() = runGlanceAppWidgetUnitTest {
        setAppWidgetSize(DpSize(250.dp, 220.dp))
        provideComposable {
            StockWidgetContent(
                context = context,
                configuration = WidgetConfiguration(
                    ticker = "DEMO",
                    chartRange = StockChartRange.THREE_YEARS,
                    showChange = false,
                    showChart = false,
                    showLastUpdated = false,
                ),
                quoteState = StockWidgetQuoteState.Available(testQuote()),
            )
        }

        onNode(hasText("TEST_PRICE TEST_CURRENCY"))
            .assertHasText("TEST_PRICE TEST_CURRENCY")
        onNode(hasText("TEST_CHANGE (TEST_PERCENT)")).assertDoesNotExist()
        onNode(hasText("TEST_TIMESTAMP")).assertDoesNotExist()
        onNode(hasText(context.getString(R.string.widget_chart_unavailable))).assertDoesNotExist()
    }

    private fun testQuote() = WidgetQuoteDisplay(
        price = "TEST_PRICE",
        currency = "TEST_CURRENCY",
        change = "TEST_CHANGE",
        percentageChange = "TEST_PERCENT",
        lastUpdated = "TEST_TIMESTAMP",
        isPositiveChange = true,
    )
}
