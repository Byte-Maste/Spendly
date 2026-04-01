package com.example.spendly.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spendly.data.AppDatabase
import com.example.spendly.data.Order
import com.example.spendly.ui.components.OrderCard
import com.example.spendly.ui.components.SummaryCard
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedDashboardScreen(onConnectService: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    
    // State
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var totalSpend by remember { mutableStateOf(0.0) }
    var platformBreakdown by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    
    // Date Filtering
    var startDate by remember { mutableStateOf(Calendar.getInstance().apply { add(Calendar.YEAR, -1) }.timeInMillis) }
    var endDate by remember { mutableStateOf(System.currentTimeMillis()) }
    
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = startDate,
            initialSelectedEndDateMillis = endDate
        )
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    startDate = datePickerState.selectedStartDateMillis ?: startDate
                    endDate = datePickerState.selectedEndDateMillis ?: endDate
                    showDatePicker = false
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(state = datePickerState)
        }
    }

    LaunchedEffect(startDate, endDate) {
        db.orderDao().getOrdersByDateRange(startDate, endDate).collectLatest { fetchedOrders ->
            orders = fetchedOrders
            totalSpend = fetchedOrders.sumOf { it.amount }
            platformBreakdown = fetchedOrders.groupBy { it.platform }.mapValues { it.value.sumOf { o -> o.amount } }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onConnectService) {
                Icon(Icons.Default.Add, contentDescription = "Connect Service")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spendly Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Filter Date")
                }
            }
            
            // ... (rest of UI remains similar)
            Spacer(modifier = Modifier.height(16.dp))

            // Summary
            SummaryCard(totalSpend = totalSpend, platformBreakdown = platformBreakdown)

            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Recent Orders",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // Order List
            LazyColumn {
                items(orders) { order ->
                    OrderCard(order = order)
                }
                if (orders.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No orders found. Connect a service to sync!", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}
