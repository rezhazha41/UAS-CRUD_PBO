package com.app.library

import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnection {
    private const val URL = "jdbc:postgresql://localhost:5432/library_inventory"
    private const val USER = "postgres"
    private const val PASSWORD = "123"

    fun getConnection(): Connection {
        return DriverManager.getConnection(URL, USER, PASSWORD)
    }

    // Alias for Repository classes
    fun connect(): Connection {
        return getConnection()
    }

    fun initializeTables() {
        val createBorrowingsTable = """
            CREATE TABLE IF NOT EXISTS borrowings (
                id SERIAL PRIMARY KEY,
                item_id INTEGER REFERENCES items(id),
                borrower_name VARCHAR(255) NOT NULL,
                borrower_contact VARCHAR(100),
                borrow_date DATE NOT NULL,
                due_date DATE NOT NULL,
                return_date DATE,
                status VARCHAR(50) NOT NULL,
                notes TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
        """.trimIndent()

        try {
            getConnection().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.execute(createBorrowingsTable)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
