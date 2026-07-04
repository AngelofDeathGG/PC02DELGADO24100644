package com.example.pc02delgado24100644.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pc02delgado24100644.data.api.RetrofitClient
import com.example.pc02delgado24100644.data.model.Conversion
import com.example.pc02delgado24100644.data.repository.FirestoreRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private const val APP_ID = "07e80cf50c6b45288c3e6dff91d76e72"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen() {
    var amount by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("PEN") }
    var result by remember { mutableStateOf("") }
    var isExpandedFrom by remember { mutableStateOf(false) }
    var isExpandedTo by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    val currencies = listOf("USD", "EUR", "PEN", "GBP", "JPY")
    val user = FirebaseAuth.getInstance().currentUser ?: return
    val scope = rememberCoroutineScope()

    val conversions by FirestoreRepository.getConversions(user.uid)
        .collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conversor de Monedas") },
                actions = {
                    Text(user.email ?: "", modifier = Modifier.padding(end = 8.dp))
                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Monto") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExposedDropdownMenuBox(
                    expanded = isExpandedFrom,
                    onExpandedChange = { isExpandedFrom = !isExpandedFrom },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = fromCurrency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("De") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpandedFrom) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = isExpandedFrom,
                        onDismissRequest = { isExpandedFrom = false }
                    ) {
                        currencies.forEach { currency ->
                            DropdownMenuItem(
                                text = { Text(currency) },
                                onClick = {
                                    fromCurrency = currency
                                    isExpandedFrom = false
                                }
                            )
                        }
                    }
                }

                Text("→", fontSize = 24.sp)

                ExposedDropdownMenuBox(
                    expanded = isExpandedTo,
                    onExpandedChange = { isExpandedTo = !isExpandedTo },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = toCurrency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("A") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpandedTo) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = isExpandedTo,
                        onDismissRequest = { isExpandedTo = false }
                    ) {
                        currencies.forEach { currency ->
                            DropdownMenuItem(
                                text = { Text(currency) },
                                onClick = {
                                    toCurrency = currency
                                    isExpandedTo = false
                                }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    if (amountValue == null || amountValue <= 0) {
                        result = "Ingrese un monto válido"
                        return@Button
                    }
                    loading = true
                    result = ""
                    scope.launch {
                        try {
                            val response = RetrofitClient.api.getLatestRates(APP_ID)
                            val rates = response.rates
                            val fromRate = rates[fromCurrency] ?: 0.0
                            val toRate = rates[toCurrency] ?: 0.0
                            val rate = toRate / fromRate
                            val converted = amountValue * rate

                            FirestoreRepository.saveRates(rates)
                            FirestoreRepository.saveConversion(
                                Conversion(
                                    uid = user.uid,
                                    amount = amountValue,
                                    fromCurrency = fromCurrency,
                                    toCurrency = toCurrency,
                                    result = converted,
                                    rate = rate,
                                    timestamp = Timestamp.now()
                                )
                            )

                            result = "$amountValue $fromCurrency equivalen a ${"%.2f".format(converted)} $toCurrency"
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(24.dp).width(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Convertir", fontSize = 18.sp)
                }
            }

            if (result.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = result,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 20.sp
                    )
                }
            }

            if (conversions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Historial de conversiones", fontSize = 18.sp)
                conversions.forEach { conv ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${conv.amount} ${conv.fromCurrency} → ${conv.toCurrency}",
                                fontSize = 16.sp
                            )
                            Text(
                                "${"%.2f".format(conv.result)} ${conv.toCurrency}",
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
