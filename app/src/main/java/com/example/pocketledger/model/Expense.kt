package com.example.pocketledger.model

import java.time.LocalDate

/** One expense. We keep this class for all the next labs. */
data class Expense(
    val id: Int,
    val amount: Double,
    val currency: String,
    val category: String,
    val date: LocalDate,
    val remark: String? = null, // nullable on purpose: not every expense has a note
)
