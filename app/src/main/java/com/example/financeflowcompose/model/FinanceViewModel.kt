package com.example.financeflowcompose.model

import android.app.Application
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import java.util.Locale

data class FinanceEntry(
    val type: String,
    val value: String,
    val date: String,
    val description: String
) {
    fun isCreditType(): Boolean {
        val normalized = type.trim().lowercase(Locale.ROOT)
        return normalized in setOf("crédito", "credito", "credit")
    }

    fun isDebitType(): Boolean {
        val normalized = type.trim().lowercase(Locale.ROOT)
        return normalized in setOf("débito", "debito", "debit")
    }

    fun amountAsDouble(): Double {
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
}

data class FinanceSummary(
    val totalIncome: Double,
    val totalExpense: Double
) {
    val balance: Double = totalIncome - totalExpense
}

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val banco: SQLiteDatabase = application.openOrCreateDatabase(
        "finance.sqlite",
        0,
        null
    )

    private val _entries = mutableStateListOf<FinanceEntry>()
    val entries: List<FinanceEntry> get() = _entries
    val summary: FinanceSummary
        get() = FinanceSummary(
            totalIncome = entries.filter { it.isCreditType() }.sumOf { it.amountAsDouble() },
            totalExpense = entries.filter { it.isDebitType() }.sumOf { it.amountAsDouble() }
        )

    init {
        createTableIfNeeded()
        loadFinanceEntries()
    }

    private fun createTableIfNeeded() {
        banco.execSQL(
            """
            CREATE TABLE IF NOT EXISTS finance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT,
                value TEXT,
                date TEXT,
                description TEXT
            )
            """
        )
    }

    fun saveEntry(
        type: String,
        value: String,
        date: String,
        description: String
    ) {
        val register = ContentValues().apply {
            put("type", type)
            put("value", value)
            put("date", date)
            put("description", description)
        }
        banco.insert("finance", null, register)
        _entries.add(
            0,
            FinanceEntry(
                type = type,
                value = value,
                date = date,
                description = description
            )
        )
    }

    private fun loadFinanceEntries() {
        val cursor = banco.rawQuery(
            "SELECT type, value, date, description FROM finance ORDER BY id DESC",
            null
        )
        _entries.clear()
        cursor.use {
            while (it.moveToNext()) {
                _entries.add(
                    FinanceEntry(
                        type = it.getString(0),
                        value = it.getString(1),
                        date = it.getString(2),
                        description = it.getString(3)
                    )
                )
            }
        }
    }
}