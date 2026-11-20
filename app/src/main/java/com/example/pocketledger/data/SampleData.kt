package com.example.pocketledger.data

import com.example.pocketledger.model.Expense
import java.time.LocalDate
import java.time.YearMonth

/**
 * Sample expenses (no database yet).
 * Dates are built from the current month so "this month's total" is never empty.
 */
object SampleData {

    private fun day(d: Int): LocalDate {
        val today = LocalDate.now()
        // never go past today, so the dates are not in the future
        return YearMonth.from(today).atDay(minOf(d, today.dayOfMonth))
    }

    val expenses: List<Expense> = listOf(
        Expense(1, 3.50, "USD", "Food", day(1), "Coffee and bread"),
        Expense(2, 12.00, "USD", "Food", day(2), "Lunch with friends"),
        Expense(3, 2.00, "USD", "Transport", day(2)),
        Expense(4, 45.00, "USD", "Shopping", day(4), "New shirt"),
        Expense(5, 8.75, "USD", "Food", day(5)),
        Expense(6, 15.00, "USD", "Transport", day(7), "Grab to campus"),
        Expense(7, 60.00, "USD", "Bills", day(8), "Phone and internet"),
        Expense(8, 9.90, "USD", "Fun", day(9), "Movie ticket"),
        Expense(9, 5.25, "USD", "Food", day(10)),
        Expense(10, 22.00, "USD", "Fun", day(12), "Game top-up"),
        Expense(11, 30.00, "USD", "Shopping", day(14)),
        Expense(12, 4.00, "USD", "Transport", day(15)),
    )
}
