package com.example.financeflowcompose.model

import android.app.Application
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel

data class FinanceEntry(
    val type: String,
    val value: String,
    val date: String,
    val description: String
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val banco: SQLiteDatabase = application.openOrCreateDatabase(
        "finance.sqlite",
        0,
        null
    )

    private val _entries = mutableStateListOf<FinanceEntry>()
    val entries: List<FinanceEntry> get() = _entries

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
            """.trimIndent()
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