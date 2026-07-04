package com.example.pc02delgado24100644

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import com.example.pc02delgado24100644.ui.theme.PC02DELGADO24100644Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PC02DELGADO24100644Theme {
                CurrencyConverterScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterScreen() {
    var amount by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("PEN") }
    var result by remember { mutableStateOf("") }
    var isExpandedFrom by remember { mutableStateOf(false) }
    var isExpandedTo by remember { mutableStateOf(false) }

    val currencies = listOf("USD", "EUR", "PEN", "MXN", "COP", "CLP", "BRL", "GBP")

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Conversor de Monedas") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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

            ExposedDropdownMenuBox(
                expanded = isExpandedFrom,
                onExpandedChange = { isExpandedFrom = !isExpandedFrom }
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

            ExposedDropdownMenuBox(
                expanded = isExpandedTo,
                onExpandedChange = { isExpandedTo = !isExpandedTo }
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

            Button(
                onClick = {
                    result = "Convirtiendo $amount $fromCurrency a $toCurrency..."
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Convertir", fontSize = 18.sp)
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
        }
    }
}
