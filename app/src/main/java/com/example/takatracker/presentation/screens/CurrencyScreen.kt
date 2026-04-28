package com.example.takatracker.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

// ── Currency Info ─────────────────────────────────────────────────────────────
data class CurrencyInfo(
    val code: String,
    val name: String,
    val flag: String
)

// ── ViewModel ─────────────────────────────────────────────────────────────────
class CurrencyViewModel : ViewModel() {

    val allCurrencies = listOf(
        CurrencyInfo("BDT", "Bangladeshi Taka", "🇧🇩"),
        CurrencyInfo("USD", "US Dollar", "🇺🇸"),
        CurrencyInfo("EUR", "Euro", "🇪🇺"),
        CurrencyInfo("GBP", "British Pound", "🇬🇧"),
        CurrencyInfo("INR", "Indian Rupee", "🇮🇳"),
        CurrencyInfo("SAR", "Saudi Riyal", "🇸🇦"),
        CurrencyInfo("AED", "UAE Dirham", "🇦🇪"),
        CurrencyInfo("SGD", "Singapore Dollar", "🇸🇬"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "🇲🇾"),
        CurrencyInfo("CAD", "Canadian Dollar", "🇨🇦"),
        CurrencyInfo("AUD", "Australian Dollar", "🇦🇺"),
        CurrencyInfo("JPY", "Japanese Yen", "🇯🇵"),
        CurrencyInfo("CNY", "Chinese Yuan", "🇨🇳"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "🇰🇼"),
        CurrencyInfo("QAR", "Qatari Riyal", "🇶🇦"),
        CurrencyInfo("OMR", "Omani Rial", "🇴🇲"),
        CurrencyInfo("PKR", "Pakistani Rupee", "🇵🇰"),
        CurrencyInfo("LKR", "Sri Lankan Rupee", "🇱🇰"),
        CurrencyInfo("NPR", "Nepalese Rupee", "🇳🇵"),
        CurrencyInfo("THB", "Thai Baht", "🇹🇭"),
        CurrencyInfo("TRY", "Turkish Lira", "🇹🇷"),
        CurrencyInfo("CHF", "Swiss Franc", "🇨🇭"),
        CurrencyInfo("SEK", "Swedish Krona", "🇸🇪"),
        CurrencyInfo("NOK", "Norwegian Krone", "🇳🇴"),
        CurrencyInfo("ZAR", "South African Rand", "🇿🇦"),
        CurrencyInfo("RUB", "Russian Ruble", "🇷🇺"),
        CurrencyInfo("BRL", "Brazilian Real", "🇧🇷"),
        CurrencyInfo("MXN", "Mexican Peso", "🇲🇽"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "🇮🇩")
    )

    private val _rates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val rates: StateFlow<Map<String, Double>> = _rates

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage

    private val _isLiveRates = MutableStateFlow(false)
    val isLiveRates: StateFlow<Boolean> = _isLiveRates

    // Offline fallback rates (USD base)
    private val usdRates = mapOf(
        "BDT" to 110.0, "USD" to 1.0, "EUR" to 0.92,
        "GBP" to 0.79, "INR" to 83.0, "SAR" to 3.75,
        "AED" to 3.67, "SGD" to 1.34, "MYR" to 4.72,
        "CAD" to 1.36, "AUD" to 1.53, "JPY" to 149.0,
        "CNY" to 7.24, "KWD" to 0.31, "QAR" to 3.64,
        "OMR" to 0.38, "PKR" to 278.0, "LKR" to 313.0,
        "NPR" to 133.0, "THB" to 35.0, "TRY" to 32.0,
        "CHF" to 0.90, "SEK" to 10.4, "NOK" to 10.6,
        "ZAR" to 18.6, "RUB" to 91.0, "BRL" to 5.0,
        "MXN" to 17.1, "IDR" to 15700.0
    )

    // Force refresh — ignores cache
    fun forceRefresh(baseCurrency: String) {
        viewModelScope.launch {
            fetchFromApi(baseCurrency)
        }
    }

    fun fetchRates(baseCurrency: String) {
        viewModelScope.launch {
            fetchFromApi(baseCurrency)
        }
    }

    private suspend fun fetchFromApi(baseCurrency: String) {
        _isLoading.value = true
        _statusMessage.value = "Fetching live rates..."

        var retryCount = 0
        val maxRetries = 3

        while (retryCount < maxRetries) {
            try {
                val result = withContext(Dispatchers.IO) {
                    val url = URL("https://v6.exchangerate-api.com/v6/08a662f3e87087011aecbb44/latest/$baseCurrency")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.connectTimeout = 8000
                    connection.readTimeout = 8000
                    connection.requestMethod = "GET"

                    val responseCode = connection.responseCode
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        connection.inputStream.bufferedReader().readText()
                    } else {
                        null
                    }
                }

                if (result != null) {
                    val json = JSONObject(result)
                    val apiResult = json.getString("result")

                    if (apiResult == "success") {
                        val conversionRates = json.getJSONObject("conversion_rates")
                        val ratesMap = mutableMapOf<String, Double>()
                        allCurrencies.forEach { currency ->
                            if (conversionRates.has(currency.code)) {
                                ratesMap[currency.code] =
                                    conversionRates.getDouble(currency.code)
                            }
                        }
                        _rates.value = ratesMap
                        _isLiveRates.value = true
                        _statusMessage.value = "✅ Live rates updated"
                        _isLoading.value = false // Ensure loading is stopped
                        return
                    } else {
                        val errorType = if (json.has("error-type"))
                            json.getString("error-type") else "unknown"
                        if (errorType == "invalid-key") {
                            _statusMessage.value = "❌ Invalid API key — add your key"
                        } else {
                            _statusMessage.value = "❌ API error: $errorType"
                        }
                    }
                } else {
                    _statusMessage.value = "⚠️ Server error — retrying..."
                }
            } catch (_: java.net.UnknownHostException) {
                _statusMessage.value = "📶 No internet — retrying..."
            } catch (_: java.net.SocketTimeoutException) {
                _statusMessage.value = "⏱ Request timed out — retrying..."
            } catch (_: Exception) {
                _statusMessage.value = "⚠️ Error — retrying..."
            }

            retryCount++
            if (retryCount == maxRetries) {
                _statusMessage.value = "⚠️ Failed to fetch live rates — using offline rates"
                loadOfflineRates(baseCurrency)
                _isLiveRates.value = false
            }
        }

        _isLoading.value = false // Ensure loading is stopped in all cases
    }

    private fun loadOfflineRates(baseCurrency: String) {
        val baseToUsd = 1.0 / (usdRates[baseCurrency] ?: 1.0)
        val ratesMap = mutableMapOf<String, Double>()
        usdRates.forEach { (code, usdRate) ->
            ratesMap[code] = usdRate * baseToUsd
        }
        _rates.value = ratesMap
    }

    fun convertAmount(
        amount: Double,
        fromCurrency: String,
        toCurrency: String
    ): Double {
        if (fromCurrency == toCurrency) return amount
        val rate = _rates.value[toCurrency] ?: return 0.0
        return amount * rate
    }
}

// ── Screen ────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(viewModel: CurrencyViewModel = viewModel()) {
    val rates by viewModel.rates.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val isLiveRates by viewModel.isLiveRates.collectAsState()

    var amount by remember { mutableStateOf("1000") }
    var fromCurrency by remember {
        mutableStateOf(
            viewModel.allCurrencies.first { it.code == "BDT" }
        )
    }
    var toCurrency by remember {
        mutableStateOf(
            viewModel.allCurrencies.first { it.code == "USD" }
        )
    }
    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Fetch when base currency changes
    LaunchedEffect(fromCurrency.code) {
        viewModel.fetchRates(fromCurrency.code)
    }

    val convertedAmount = remember(amount, fromCurrency, toCurrency, rates) {
        val amt = amount.toDoubleOrNull() ?: 0.0
        viewModel.convertAmount(amt, fromCurrency.code, toCurrency.code)
    }

    // ── Currency Picker Dialog ────────────────────────────────────────
    if (showFromPicker || showToPicker) {
        val isFrom = showFromPicker
        AlertDialog(
            onDismissRequest = {
                searchQuery = ""
                showFromPicker = false
                showToPicker = false
            },
            title = {
                Column {
                    Text(
                        if (isFrom) "Select From Currency"
                        else "Select To Currency",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name or code...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, null,
                                tint = Color(0xFF6C63FF))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6C63FF)
                        )
                    )
                }
            },
            text = {
                val filtered = viewModel.allCurrencies
                    .filter {
                        searchQuery.isEmpty() ||
                                it.code.contains(searchQuery, ignoreCase = true) ||
                                it.name.contains(searchQuery, ignoreCase = true)
                    }
                    .distinctBy { it.code }

                LazyColumn(
                    modifier = Modifier.height(350.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered) { currency ->
                        val isSelected = if (isFrom)
                            currency.code == fromCurrency.code
                        else
                            currency.code == toCurrency.code

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected)
                                        Color(0xFF6C63FF).copy(alpha = 0.1f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    if (isFrom) fromCurrency = currency
                                    else toCurrency = currency
                                    showFromPicker = false
                                    showToPicker = currency.code == toCurrency.code
                                    searchQuery = ""
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(currency.flag, fontSize = 24.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    currency.code,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isSelected)
                                        Color(0xFF6C63FF) else Color.Black
                                )
                                Text(currency.name,
                                    color = Color.Gray, fontSize = 12.sp)
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check, null,
                                    tint = Color(0xFF6C63FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showFromPicker = false
                    showToPicker = false
                    searchQuery = ""
                }) { Text("Close") }
            }
        )
    }

    // ── Main Content ──────────────────────────────────────────────────
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Status bar + Refresh button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status indicator
                if (statusMessage.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(
                                    if (isLiveRates) Color(0xFF00C853)
                                    else Color(0xFFFF9800)
                                )
                        )
                        Text(
                            if (isLiveRates) "Live rates" else "Offline rates",
                            fontSize = 12.sp,
                            color = if (isLiveRates) Color(0xFF00C853)
                            else Color(0xFFFF9800),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Refresh button
                TextButton(
                    onClick = {
                        viewModel.forceRefresh(fromCurrency.code)
                    },
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color(0xFF6C63FF),
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Default.Refresh, null,
                            tint = Color(0xFF6C63FF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Refresh",
                        color = Color(0xFF6C63FF),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Status message (detailed)
        if (statusMessage.isNotEmpty()) {
            item {
                val bgColor = when {
                    statusMessage.startsWith("✅") ->
                        Color(0xFF00C853).copy(alpha = 0.1f)
                    statusMessage.startsWith("❌") ->
                        Color(0xFFFF5252).copy(alpha = 0.1f)
                    else -> Color(0xFFFF9800).copy(alpha = 0.1f)
                }
                val textColor = when {
                    statusMessage.startsWith("✅") -> Color(0xFF00C853)
                    statusMessage.startsWith("❌") -> Color(0xFFFF5252)
                    else -> Color(0xFFFF9800)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor)
                ) {
                    Text(
                        statusMessage,
                        modifier = Modifier.padding(12.dp),
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // ── Main Converter Card ───────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A1A2E), Color(0xFF2D2B6B))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {

                        // FROM
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("FROM", color = Color.White.copy(0.6f),
                                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { showFromPicker = true },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp, vertical = 10.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(fromCurrency.flag, fontSize = 22.sp)
                                        Text(fromCurrency.code, color = Color.White,
                                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Icon(Icons.Default.KeyboardArrowDown, null,
                                            tint = Color.White.copy(0.7f),
                                            modifier = Modifier.size(18.dp))
                                    }
                                }
                                OutlinedTextField(
                                    value = amount,
                                    onValueChange = { amount = it },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color.White.copy(0.5f),
                                        unfocusedBorderColor = Color.White.copy(0.2f),
                                        cursorColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.End
                                    )
                                )
                            }
                        }

                        // Swap button
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            HorizontalDivider(color = Color.White.copy(0.2f))
                            Surface(
                                onClick = {
                                    val temp = fromCurrency
                                    fromCurrency = toCurrency
                                    toCurrency = temp
                                },
                                shape = androidx.compose.foundation.shape.CircleShape,
                                color = Color(0xFF6C63FF),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.SwapVert, "Swap",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp))
                                }
                            }
                        }

                        // TO
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("TO", color = Color.White.copy(0.6f),
                                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { showToPicker = true },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp, vertical = 10.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(toCurrency.flag, fontSize = 22.sp)
                                        Text(toCurrency.code, color = Color.White,
                                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Icon(Icons.Default.KeyboardArrowDown, null,
                                            tint = Color.White.copy(0.7f),
                                            modifier = Modifier.size(18.dp))
                                    }
                                }
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            String.format(Locale.getDefault(), "%,.2f", convertedAmount),
                                            color = Color(0xFFFFD700),
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }

                        // Rate info
                        if (rates.isNotEmpty() && !isLoading) {
                            val rate = rates[toCurrency.code] ?: 0.0
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.1f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "1 ${fromCurrency.code} = " +
                                                "${String.format(Locale.getDefault(), "%.4f", rate)} ${toCurrency.code}",
                                        color = Color.White.copy(0.8f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(
                                                    androidx.compose.foundation
                                                        .shape.CircleShape
                                                )
                                                .background(
                                                    if (isLiveRates)
                                                        Color(0xFF00C853)
                                                    else Color(0xFFFF9800)
                                                )
                                        )
                                        Text(
                                            if (isLiveRates) "Live" else "Offline",
                                            color = if (isLiveRates)
                                                Color(0xFF00C853)
                                            else Color(0xFFFF9800),
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Compare
        item {
            Text("Quick Compare",
                fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF6C63FF))
                }
            }
        } else {
            item {
                val amt = amount.toDoubleOrNull() ?: 0.0
                val popularCurrencies = viewModel.allCurrencies
                    .filter { it.code != fromCurrency.code }
                    .filter {
                        it.code in listOf(
                            "USD","EUR","GBP","INR","SAR",
                            "AED","JPY","CNY","SGD","CAD"
                        )
                    }
                    .distinctBy { it.code }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    popularCurrencies.forEach { currency ->
                        val converted = viewModel.convertAmount(
                            amt, fromCurrency.code, currency.code
                        )
                        val rate = rates[currency.code] ?: 0.0

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toCurrency = currency },
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(1.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (toCurrency.code == currency.code)
                                    Color(0xFF6C63FF).copy(alpha = 0.08f)
                                else Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(currency.flag, fontSize = 26.sp)
                                    Column {
                                        Text(currency.code,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (toCurrency.code == currency.code)
                                                Color(0xFF6C63FF) else Color.Black)
                                        Text(currency.name,
                                            color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        String.format(Locale.getDefault(), "%,.2f", converted),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = if (toCurrency.code == currency.code)
                                            Color(0xFF6C63FF) else Color.Black
                                    )
                                    Text(
                                        "1 ${fromCurrency.code} = " +
                                                String.format(Locale.getDefault(), "%.4f", rate),
                                        color = Color.Gray, fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}