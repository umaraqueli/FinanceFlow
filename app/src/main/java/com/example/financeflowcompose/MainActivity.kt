package com.example.financeflowcompose
import androidx.compose.ui.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.financeflowcompose.model.FinanceEntry
import com.example.financeflowcompose.model.FinanceViewModel
import com.example.financeflowcompose.ui.theme.FinanceFlowComposeTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinanceFlowComposeTheme {
                val navController = rememberNavController()
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStackEntry?.destination?.route
                val financeViewModel: FinanceViewModel = viewModel()

                Scaffold(
                    topBar = {
                        when (currentRoute) {
                            "home" -> FinanceTopBar(
                                title = stringResource(R.string.finance_flow_title),
                                showBack = false
                            )
                            "finances" -> FinanceTopBar(
                                title = stringResource(R.string.lancamentos),
                                showBack = true,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            MainPage(
                                viewModel = financeViewModel,
                                onNavigateToFinances = { navController.navigate("finances") }
                            )
                        }
                        composable("finances") {
                            FinancesScreen(financeViewModel = financeViewModel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceTopBar(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit = {}
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.voltar)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}


@Composable
fun MainPage(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier,
    onNavigateToFinances: () -> Unit
) {
    val context = LocalContext.current
    var value by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var typeError by remember { mutableStateOf(false) }
    var valueError by remember { mutableStateOf(false) }
    var descriptionError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TypeDropdown(
            value = type,
            isError = typeError,
            onValueChange = {
                type = it
                typeError = false
            }
        )
        OutlinedTextField(
            value = value,
            onValueChange = { input ->
                val sanitized = input.filter { it.isDigit() || it == ',' || it == '.' }
                value = sanitized
                if (sanitized.isNotBlank()) valueError = false
            },
            label = { Text(stringResource(R.string.valor)) },
            isError = valueError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        if (valueError) {
            Text(
                text = stringResource(R.string.informe_um_valor),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                if (it.isNotBlank()) descriptionError = false
            },
            label = { Text(stringResource(R.string.descricao)) },
            isError = descriptionError,
            modifier = Modifier.fillMaxWidth()
        )
        if (descriptionError) {
            Text(
                text = stringResource(R.string.descricao_required),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        DatePickerField(
            date = date,
            isError = dateError,
            errorMessage = stringResource(R.string.selecione_uma_data),
            onDateSelected = {
                date = it
                dateError = false
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                var hasError = false
                if (type.isBlank()) {
                    typeError = true
                    hasError = true
                }
                if (value.isBlank()) {
                    valueError = true
                    hasError = true
                }
                if (description.isBlank()) {
                    descriptionError = true
                    hasError = true
                }
                if (date.isBlank()) {
                    dateError = true
                    hasError = true
                }
                if (hasError) {
                    return@Button
                }
                viewModel.saveEntry(
                    type = type,
                    value = value,
                    date = date,
                    description = description
                )
                Toast.makeText(context, context.getString(R.string.toast_entry_saved), Toast.LENGTH_LONG).show()
                value = ""
                description = ""
                date = ""
                type = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.salvar))
        }

        Button(
            onClick = onNavigateToFinances,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text(stringResource(R.string.ver_lancamentos))
        }
    }
}

//https://developer.android.com/reference/kotlin/androidx/compose/material/ExposedDropdownMenuBoxScope
//https://composables.com/docs/androidx.compose.material3/material3/components/ExposedDropdownMenuBox
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeDropdown(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.tipo)) },
            placeholder = { Text(stringResource(R.string.clique_para_selecionar)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
            isError = isError
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf(
                stringResource(R.string.credito),
                stringResource(R.string.debito)
            ).forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }

    if (isError) {
        Text(
            text = stringResource(R.string.selecione_um_tipo),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    date: String,
    isError: Boolean,
    errorMessage: String,
    onDateSelected: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    OutlinedTextField(
        enabled = false,
        value = date,
        onValueChange = {},
        readOnly = true,
        label = { Text(stringResource(R.string.data)) },
        isError = isError,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog = true }
    )
    if (isError) {
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }

    if (showDialog) {
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        val formatted = sdf.format(Date(millis))
                        onDateSelected(formatted)
                    }
                    showDialog = false
                }) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun FinancesScreen(
    modifier: Modifier = Modifier,
    financeViewModel: FinanceViewModel
) {
    val entries = financeViewModel.entries
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TotalFinances(entries = entries)
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.nenhum_lancamento),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entries) { entry ->
                    FinanceItem(entry)
                }
            }
        }
    }
}


@Composable
fun FinanceItem(entry: FinanceEntry) {
    val isDebit = entry.isDebitType()
    val accentColor = if (isDebit) MaterialTheme.colorScheme.error else Color(0xFF0F9D58)
    val cardColor = if (isDebit) Color(0xFFFFEBEE) else Color(0xFFE4F6EA)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = entry.description,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = entry.type,
                    color = accentColor,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = entry.date,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.valor_prefix, entry.value),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
 }
}

@Composable
fun TotalFinances(entries: List<FinanceEntry>, modifier: Modifier = Modifier) {
    val totalIncome = remember(entries) {
        entries.filter { it.isCreditType() }
            .sumOf { it.amountAsDouble() }
    }
    val totalExpense = remember(entries) {
        entries.filter { it.isDebitType() }
            .sumOf { it.amountAsDouble() }
    }
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }
    val incomeText = formatter.format(totalIncome)
    val expenseText = formatter.format(totalExpense)
    val balance = totalIncome - totalExpense
    val balanceText = formatter.format(balance)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.resumo),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = stringResource(R.string.entradas), color = Color(0xFF0F9D58))
                Text(text = incomeText, color = Color(0xFF0F9D58), fontWeight = FontWeight.Medium)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = stringResource(R.string.saidas), color = MaterialTheme.colorScheme.error)
                Text(text = expenseText, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
            }
            Spacer(
                modifier = Modifier.padding(vertical = 4.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = stringResource(R.string.saldo), fontWeight = FontWeight.Bold)
                Text(
                    text = balanceText,
                    fontWeight = FontWeight.Bold,
                    color = if (balance >= 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

fun FinanceEntry.isCreditType(): Boolean {
    val normalized = type.trim().lowercase(Locale.ROOT)
    return normalized in setOf("crédito", "credito", "credit")
}

fun FinanceEntry.isDebitType(): Boolean {
    val normalized = type.trim().lowercase(Locale.ROOT)
    return normalized in setOf("débito", "debito", "debit")
}

fun FinanceEntry.amountAsDouble(): Double {
    val raw = value.trim()
    if (raw.isEmpty()) return 0.0

    val normalized = when {
        raw.contains(",") && raw.contains(".") -> {
            raw.replace(".", "").replace(",", ".")
        }
        raw.contains(",") -> {
            raw.replace(".", "").replace(",", ".")
        }
        else -> {
            raw.replace(",", "")
        }
    }
    return normalized.toDoubleOrNull() ?: 0.0
}
