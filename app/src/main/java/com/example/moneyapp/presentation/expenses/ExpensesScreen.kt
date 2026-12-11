package com.example.moneyapp.presentation.expenses

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneyapp.R
import com.example.moneyapp.presentation.util.formatted
import com.example.moneyapp.presentation.util.labelRes
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ExpensesRoot(
    onAddClick: () -> Unit,
    onScanClick: () -> Unit,
    viewModel: ExpensesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ExpensesScreen(
        state = state,
        onAddClick = onAddClick,
        onDelete = viewModel::onDelete,
        onScanClick = onScanClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    state: ExpensesUiState,
    onAddClick: () -> Unit,
    onScanClick: () -> Unit,
    onDelete: (Long) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.tab_expenses)) },
                actions = {
                    IconButton(onClick = onScanClick) {
                        Icon(
                            painterResource(R.drawable.ic_scan),
                            contentDescription = stringResource((R.string.scan_title))
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.expense_add))
            }
        },
    ) { padding ->
        if (state.expenses.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.expenses_empty), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                item {
                    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(stringResource(R.string.expenses_month_total), style = MaterialTheme.typography.titleSmall)
                            Text(state.monthTotal.formatted(locale), style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }
                items(state.expenses, key = { it.id }) { expense ->
                    ListItem(
                        headlineContent = { Text(expense.merchant) },
                        supportingContent = {
                            Text("${stringResource(expense.category.labelRes())} · ${expense.date.format(dateFormatter)}")
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(expense.converted.formatted(locale), style = MaterialTheme.typography.titleMedium)
                                    if (expense.original.currency != expense.converted.currency) {
                                        Text(
                                            expense.original.formatted(locale),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                IconButton(onClick = { onDelete(expense.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.expense_delete))
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}