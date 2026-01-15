package com.app.library

import java.time.LocalDate

data class Borrowing(
    val id: Int = 0,
    val itemId: Int,
    val itemTitle: String = "", // Helper for display
    val borrowerName: String,
    val borrowerContact: String?,
    val borrowDate: LocalDate,
    val dueDate: LocalDate,
    val returnDate: LocalDate? = null,
    val status: String, // 'Dipinjam', 'Dikembalikan'
    val notes: String? = null
)
