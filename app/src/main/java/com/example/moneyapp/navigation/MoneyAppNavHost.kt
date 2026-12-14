package com.example.moneyapp.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.moneyapp.R
import com.example.moneyapp.domain.receipt.ParsedReceipt
import com.example.moneyapp.presentation.addexpense.AddExpenseRoot
import com.example.moneyapp.presentation.converter.ConverterRoot
import com.example.moneyapp.presentation.expenses.ExpensesRoot
import com.example.moneyapp.presentation.scan.ScanRoot
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable data object ConverterRoute
@Serializable data object ExpensesRoute
@Serializable data object ExpensesGraph
@Serializable data class AddExpenseRoute(
    val merchant: String? = null,
    val amount: String? = null,
    val currency: String? = null,
    val date: String? = null,
    val category: String? = null,)
fun ParsedReceipt?.toAddExpenseRoute() =
    AddExpenseRoute(
        merchant = this?.merchant,
        amount = this?.total?.toPlainString(),
        currency = this?.currency,
        date =  this?.date?.toString(),
        category = this?.category?.name
)
@Serializable data object ScanRoute

private enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    CONVERTER(ConverterRoute, ConverterRoute::class, R.string.tab_converter, R.drawable.ic_converter),
    EXPENSES(ExpensesGraph, ExpensesGraph::class, R.string.tab_expenses, R.drawable.ic_expenses),
}

@Composable
fun MoneyAppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                TopLevelDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute(destination.routeClass) } == true,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ConverterRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<ConverterRoute> { ConverterRoot() }

            navigation<ExpensesGraph>(startDestination = ExpensesRoute) {
                composable<ExpensesRoute> {
                    ExpensesRoot(
                        onAddClick = { navController.navigate(AddExpenseRoute()) },
                        onScanClick = { navController.navigate(ScanRoute) },
                    )
                }
                composable<ScanRoute> {
                    ScanRoot(
                        onBack = { navController.popBackStack() },
                        onContinue = { receipt ->
                            navController.navigate(receipt.toAddExpenseRoute()) {
                                popUpTo<ScanRoute> { inclusive = true }
                            }
                        },
                    )
                }
                composable<AddExpenseRoute> {
                    AddExpenseRoot(onDone = { navController.popBackStack() })
                }
            }
        }
    }
}

