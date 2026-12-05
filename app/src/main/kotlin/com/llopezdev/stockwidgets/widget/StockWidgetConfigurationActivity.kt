package com.llopezdev.stockwidgets.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.llopezdev.stockwidgets.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class StockWidgetConfigurationActivity : ComponentActivity() {
    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var configurationStore: WidgetConfigurationStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(
            Activity.RESULT_CANCELED,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        configurationStore = WidgetConfigurationStore(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StockWidgetConfigurationScreen(
                        appWidgetId = appWidgetId,
                        configurationStore = configurationStore,
                        onSave = ::saveConfiguration,
                    )
                }
            }
        }
    }

    private suspend fun saveConfiguration(configuration: WidgetConfiguration): String? {
        val saved = withContext(Dispatchers.IO) {
            configurationStore.save(appWidgetId, configuration)
        }
        if (!saved) {
            return getString(R.string.widget_configuration_save_failed)
        }

        val glanceId = GlanceAppWidgetManager(this).getGlanceIdBy(appWidgetId)
        StockPriceWidget().update(this, glanceId)

        setResult(
            Activity.RESULT_OK,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
        )
        finish()
        return null
    }
}

@Composable
private fun StockWidgetConfigurationScreen(
    appWidgetId: Int,
    configurationStore: WidgetConfigurationStore,
    onSave: suspend (WidgetConfiguration) -> String?,
) {
    var ticker by rememberSaveable(appWidgetId) { mutableStateOf("") }
    var selectedChartRange by rememberSaveable(appWidgetId) {
        mutableStateOf(StockChartRange.THREE_YEARS)
    }
    var selectedAccent by rememberSaveable(appWidgetId) {
        mutableStateOf(WidgetAccent.BLUE)
    }
    var showChange by rememberSaveable(appWidgetId) { mutableStateOf(true) }
    var showChart by rememberSaveable(appWidgetId) { mutableStateOf(true) }
    var showLastUpdated by rememberSaveable(appWidgetId) { mutableStateOf(true) }
    var configurationLoaded by rememberSaveable(appWidgetId) { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(appWidgetId) {
        if (!configurationLoaded) {
            val savedConfiguration = withContext(Dispatchers.IO) {
                configurationStore.load(appWidgetId)
            }
            ticker = savedConfiguration?.ticker.orEmpty()
            selectedChartRange = savedConfiguration?.chartRange ?: StockChartRange.THREE_YEARS
            selectedAccent = savedConfiguration?.accent ?: WidgetAccent.BLUE
            showChange = savedConfiguration?.showChange ?: true
            showChart = savedConfiguration?.showChart ?: true
            showLastUpdated = savedConfiguration?.showLastUpdated ?: true
            configurationLoaded = true
        }
    }

    val normalizedTicker = WidgetConfiguration.normalizeTicker(ticker)
    if (!configurationLoaded) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(R.string.widget_configuration_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = ticker,
            onValueChange = { value ->
                ticker = value.uppercase(Locale.US)
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.widget_ticker_label)) },
            supportingText = {
                Text(stringResource(R.string.widget_ticker_supporting_text))
            },
            singleLine = true,
            isError = ticker.isNotBlank() && normalizedTicker == null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
            ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.widget_ticker_format_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (ticker.isNotBlank() && normalizedTicker == null) {
            Text(
                text = stringResource(R.string.widget_ticker_invalid),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.widget_chart_range_title),
            style = MaterialTheme.typography.titleMedium,
        )
        StockChartRange.entries.forEach { chartRange ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selectedChartRange == chartRange,
                        role = Role.RadioButton,
                        onClick = {
                            selectedChartRange = chartRange
                            errorMessage = null
                        },
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selectedChartRange == chartRange,
                    onClick = null,
                )
                Text(
                    text = stringResource(chartRange.labelResource),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.widget_appearance_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.widget_accent_title),
            style = MaterialTheme.typography.bodyMedium,
        )
        WidgetAccent.entries.forEach { accent ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selectedAccent == accent,
                        role = Role.RadioButton,
                        onClick = {
                            selectedAccent = accent
                            errorMessage = null
                        },
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selectedAccent == accent,
                    onClick = null,
                )
                Text(
                    text = stringResource(accent.labelResource),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.widget_display_fields_title),
            style = MaterialTheme.typography.titleMedium,
        )
        WidgetConfigurationToggle(
            label = R.string.widget_show_change,
            checked = showChange,
            onCheckedChange = { showChange = it },
        )
        WidgetConfigurationToggle(
            label = R.string.widget_show_chart,
            checked = showChart,
            onCheckedChange = { showChart = it },
        )
        WidgetConfigurationToggle(
            label = R.string.widget_show_last_updated,
            checked = showLastUpdated,
            onCheckedChange = { showLastUpdated = it },
        )

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val validTicker = normalizedTicker ?: return@Button
                val configuration = WidgetConfiguration(
                    ticker = validTicker,
                    chartRange = selectedChartRange,
                    accent = selectedAccent,
                    showChange = showChange,
                    showChart = showChart,
                    showLastUpdated = showLastUpdated,
                )
                isSaving = true
                errorMessage = null
                coroutineScope.launch {
                    errorMessage = onSave(configuration)
                    isSaving = false
                }
            },
            enabled = normalizedTicker != null && !isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 8.dp),
                    strokeWidth = 2.dp,
                )
                Text(stringResource(R.string.widget_saving))
            } else {
                Text(stringResource(R.string.widget_save))
            }
        }

    }
}

@Composable
private fun WidgetConfigurationToggle(
    label: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
        )
        Text(
            text = stringResource(label),
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
