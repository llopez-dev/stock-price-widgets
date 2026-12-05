package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceComposable
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.llopezdev.stockwidgets.R

internal data class WidgetQuoteDisplay(
    val price: String,
    val currency: String,
    val change: String,
    val percentageChange: String,
    val lastUpdated: String,
    val isPositiveChange: Boolean?,
    val sparkline: ImageProvider? = null,
)

internal sealed interface StockWidgetQuoteState {
    data object Loading : StockWidgetQuoteState
    data object NoData : StockWidgetQuoteState
    data class Available(val quote: WidgetQuoteDisplay) : StockWidgetQuoteState
    data class Stale(val quote: WidgetQuoteDisplay) : StockWidgetQuoteState
    data class Error(val cachedQuote: WidgetQuoteDisplay? = null) : StockWidgetQuoteState
}

@GlanceComposable
@Composable
internal fun StockWidgetContent(
    context: Context,
    configuration: WidgetConfiguration?,
    quoteState: StockWidgetQuoteState,
) {
    val size = LocalSize.current
    val compact = size.width < 220.dp || size.height < 150.dp
    val backgroundColor = Color(0xFF15171A)
    val primaryTextColor = Color(0xFFF5F7FA)
    val secondaryTextColor = Color(0xFFB8BEC7)
    val accentColor = Color(configuration?.accent?.colorArgb ?: WidgetAccent.BLUE.colorArgb)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(backgroundColor))
            .padding(if (compact) 12.dp else 16.dp),
    ) {
        if (configuration == null) {
            Text(
                text = context.getString(R.string.widget_unconfigured_title),
                style = TextStyle(
                    color = ColorProvider(accentColor),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = context.getString(R.string.widget_unconfigured_message),
                style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 12.sp),
            )
            return@Column
        }

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = configuration.ticker,
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    color = ColorProvider(accentColor),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = context.getString(configuration.chartRange.labelResource),
                style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 11.sp),
            )
        }
        Spacer(modifier = GlanceModifier.height(if (compact) 5.dp else 9.dp))

        when (quoteState) {
            StockWidgetQuoteState.Loading -> {
                Text(
                    text = context.getString(R.string.widget_loading_quote),
                    style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 13.sp),
                )
            }

            StockWidgetQuoteState.NoData -> {
                UnavailableQuoteContent(
                    context = context,
                    configuration = configuration,
                    compact = compact,
                    message = context.getString(R.string.widget_market_data_not_connected),
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                    accentColor = accentColor,
                )
            }

            is StockWidgetQuoteState.Error -> {
                val cachedQuote = quoteState.cachedQuote
                if (cachedQuote == null) {
                    UnavailableQuoteContent(
                        context = context,
                        configuration = configuration,
                        compact = compact,
                        message = context.getString(R.string.widget_quote_load_error),
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        accentColor = accentColor,
                    )
                } else {
                    QuoteContent(
                        context = context,
                        configuration = configuration,
                        quote = cachedQuote,
                        compact = compact,
                        stale = true,
                        refreshFailed = true,
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        accentColor = accentColor,
                    )
                }
            }

            is StockWidgetQuoteState.Available -> {
                QuoteContent(
                    context = context,
                    configuration = configuration,
                    quote = quoteState.quote,
                    compact = compact,
                    stale = false,
                    refreshFailed = false,
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                    accentColor = accentColor,
                )
            }

            is StockWidgetQuoteState.Stale -> {
                QuoteContent(
                    context = context,
                    configuration = configuration,
                    quote = quoteState.quote,
                    compact = compact,
                    stale = true,
                    refreshFailed = false,
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                    accentColor = accentColor,
                )
            }
        }
    }
}

@GlanceComposable
@Composable
private fun UnavailableQuoteContent(
    context: Context,
    configuration: WidgetConfiguration,
    compact: Boolean,
    message: String,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    accentColor: Color,
) {
    Text(
        text = context.getString(R.string.widget_price_unavailable),
        style = TextStyle(
            color = ColorProvider(primaryTextColor),
            fontSize = if (compact) 17.sp else 22.sp,
            fontWeight = FontWeight.Bold,
        ),
    )

    if (!compact) {
        if (configuration.showChange) {
            Text(
                text = context.getString(R.string.widget_change_unavailable),
                style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 12.sp),
            )
        }
        if (configuration.showChart) {
            Text(
                text = context.getString(R.string.widget_chart_unavailable),
                style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 12.sp),
            )
        }
        if (configuration.showLastUpdated) {
            Text(
                text = context.getString(R.string.widget_last_updated_unavailable),
                style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 11.sp),
            )
        }
    }

    Spacer(modifier = GlanceModifier.height(3.dp))
    Text(
        text = message,
        style = TextStyle(color = ColorProvider(accentColor), fontSize = 11.sp),
    )
}

@GlanceComposable
@Composable
private fun QuoteContent(
    context: Context,
    configuration: WidgetConfiguration,
    quote: WidgetQuoteDisplay,
    compact: Boolean,
    stale: Boolean,
    refreshFailed: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    accentColor: Color,
) {
    Text(
        text = context.getString(
            R.string.widget_price_format,
            quote.price,
            quote.currency,
        ),
        style = TextStyle(
            color = ColorProvider(primaryTextColor),
            fontSize = if (compact) 18.sp else 24.sp,
            fontWeight = FontWeight.Bold,
        ),
    )

    if (configuration.showChange) {
        val changeColor = when (quote.isPositiveChange) {
            true -> Color(0xFF81C784)
            false -> Color(0xFFE57373)
            null -> secondaryTextColor
        }
        Text(
            text = context.getString(
                R.string.widget_change_format,
                quote.change,
                quote.percentageChange,
            ),
            style = TextStyle(color = ColorProvider(changeColor), fontSize = 12.sp),
        )
    }

    if (configuration.showChart) {
        Spacer(modifier = GlanceModifier.height(3.dp))
        val sparkline = quote.sparkline
        if (sparkline == null) {
            Text(
                text = context.getString(R.string.widget_chart_unavailable),
                style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 11.sp),
            )
        } else {
            Image(
                provider = sparkline,
                contentDescription = context.getString(R.string.widget_sparkline_description),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(if (compact) 22.dp else 36.dp),
            )
        }
    }

    if (configuration.showLastUpdated) {
        Text(
            text = context.getString(R.string.widget_last_updated_format, quote.lastUpdated),
            style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 10.sp),
        )
    }

    if (stale) {
        Text(
            text = context.getString(
                if (refreshFailed) {
                    R.string.widget_quote_stale_error
                } else {
                    R.string.widget_quote_stale
                },
            ),
            style = TextStyle(color = ColorProvider(accentColor), fontSize = 10.sp),
        )
    }
}
