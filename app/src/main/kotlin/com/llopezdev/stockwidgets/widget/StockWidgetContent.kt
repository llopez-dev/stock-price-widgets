package com.llopezdev.stockwidgets.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceComposable
import androidx.glance.GlanceModifier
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
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.llopezdev.stockwidgets.R

internal data class WidgetQuoteDisplay(
    val price: String,
    val currency: String,
    val percentageChange: String,
    val isPositiveChange: Boolean?,
)

internal sealed interface StockWidgetQuoteState {
    data object Loading : StockWidgetQuoteState
    data object NoData : StockWidgetQuoteState
    data class Available(val quote: WidgetQuoteDisplay) : StockWidgetQuoteState
    data class Stale(val quote: WidgetQuoteDisplay) : StockWidgetQuoteState
    data class Error(
        val cachedQuote: WidgetQuoteDisplay? = null,
        val message: String? = null,
    ) : StockWidgetQuoteState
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
            .padding(if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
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
                    fontSize = if (compact) 15.sp else 19.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(if (compact) 3.dp else 6.dp))

        when (quoteState) {
            StockWidgetQuoteState.Loading -> {
                Text(
                    text = context.getString(R.string.widget_loading_quote),
                    style = TextStyle(
                        color = ColorProvider(secondaryTextColor),
                        fontSize = if (compact) 14.sp else 16.sp,
                    ),
                )
            }

            StockWidgetQuoteState.NoData -> {
                UnavailableQuoteContent(
                    context = context,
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
                        compact = compact,
                        message = quoteState.message
                            ?: context.getString(R.string.widget_quote_load_error),
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        accentColor = accentColor,
                    )
                } else {
                    QuoteContent(
                        context = context,
                        quote = cachedQuote,
                        compact = compact,
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                    )
                }
            }

            is StockWidgetQuoteState.Available -> {
                QuoteContent(
                    context = context,
                    quote = quoteState.quote,
                    compact = compact,
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                )
            }

            is StockWidgetQuoteState.Stale -> {
                QuoteContent(
                    context = context,
                    quote = quoteState.quote,
                    compact = compact,
                    primaryTextColor = primaryTextColor,
                    secondaryTextColor = secondaryTextColor,
                )
            }
        }
    }
}

@GlanceComposable
@Composable
private fun UnavailableQuoteContent(
    context: Context,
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
            fontSize = if (compact) 19.sp else 26.sp,
            fontWeight = FontWeight.Bold,
        ),
    )

    if (!compact) {
        Text(
            text = context.getString(R.string.widget_percentage_change_unavailable),
            style = TextStyle(color = ColorProvider(secondaryTextColor), fontSize = 18.sp),
        )
    }

    Spacer(modifier = GlanceModifier.height(if (compact) 2.dp else 4.dp))
    Text(
        text = message,
        style = TextStyle(
            color = ColorProvider(accentColor),
            fontSize = if (compact) 11.sp else 14.sp,
        ),
    )
}

@GlanceComposable
@Composable
private fun QuoteContent(
    context: Context,
    quote: WidgetQuoteDisplay,
    compact: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
) {
    Text(
        text = context.getString(
            R.string.widget_price_format,
            quote.price,
            quote.currency,
        ),
        style = TextStyle(
            color = ColorProvider(primaryTextColor),
            fontSize = if (compact) 24.sp else 34.sp,
            fontWeight = FontWeight.Bold,
        ),
    )

    Spacer(modifier = GlanceModifier.height(if (compact) 2.dp else 4.dp))
    val changeColor = when (quote.isPositiveChange) {
        true -> Color(0xFF81C784)
        false -> Color(0xFFE57373)
        null -> secondaryTextColor
    }
    Text(
        text = context.getString(
            R.string.widget_percentage_change_format,
            quote.percentageChange,
        ),
        style = TextStyle(
            color = ColorProvider(changeColor),
            fontSize = if (compact) 16.sp else 20.sp,
            fontWeight = FontWeight.Bold,
        ),
    )
}
