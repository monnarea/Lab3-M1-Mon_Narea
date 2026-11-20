package com.example.pocketledger.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pocketledger.R
import com.example.pocketledger.data.SampleData
import com.example.pocketledger.model.Expense
import java.time.YearMonth
import java.util.Locale

/** Money text like "$12.50". Only USD is used in this lab. */
fun formatMoney(amount: Double, currency: String): String {
    val symbol = if (currency == "USD") "$" else "$currency "
    return symbol + String.format(Locale.US, "%.2f", amount)
}

/** Whole screen: Scaffold + TopAppBar + one scrolling LazyColumn. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(expenses: List<Expense>, modifier: Modifier = Modifier) {
    // Everything below is calculated from the list, nothing is typed in by hand.
    val thisMonth = remember(expenses) {
        val now = YearMonth.now()
        expenses.filter { YearMonth.from(it.date) == now }
    }
    val total = remember(thisMonth) { thisMonth.sumOf { it.amount } }
    val currency = expenses.firstOrNull()?.currency ?: "USD"
    val byCategory = remember(thisMonth) {
        thisMonth.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }
    val recent = remember(expenses) {
        expenses.sortedWith(compareByDescending<Expense> { it.date }.thenByDescending { it.id })
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            item { MonthTotal(total = total, currency = currency) }
            item { CategorySpending(categories = byCategory, currency = currency) }
            item { SectionTitle("Recent expenses") }
            items(recent, key = { it.id }) { expense ->
                ExpenseRow(expense)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
    )
}

/** D1: summary card with a big (hero) number. */
@Composable
fun MonthTotal(total: Double, currency: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "This month's total",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = formatMoney(total, currency),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

/*
 * D2: horizontal bars. The bar width is (category amount / biggest category amount),
 * so bigger spending looks bigger.
 */
@Composable
fun CategorySpending(
    categories: List<Pair<String, Double>>,
    currency: String,
    modifier: Modifier = Modifier,
) {
    val max = categories.maxOfOrNull { it.second } ?: 1.0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Spending by category",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        categories.forEach { (name, amount) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.width(84.dp),
                )
                // track (full width) with the filled bar inside it
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (amount / max).toFloat())
                            .height(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Text(
                    text = formatMoney(amount, currency),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .width(76.dp)
                        .padding(start = 8.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DashboardScreenPreview() {
    MaterialTheme {
        DashboardScreen(expenses = SampleData.expenses)
    }
}
