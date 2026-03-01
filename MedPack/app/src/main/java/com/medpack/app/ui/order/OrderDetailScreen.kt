package com.medpack.app.ui.order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.medpack.app.R
import com.medpack.app.domain.model.OrderStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String,
    onNavigateBack: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel()
) {
    val order by viewModel.order.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(orderId) {
        viewModel.loadOrder(orderId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.order_details)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { paddingValues ->
        order?.let { ord ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Order Info
                Text(
                    text = "Order #${ord.orderNumber}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Status
                Text(
                    text = "Status: ${ord.status.name}",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Customer Info
                Text(
                    text = stringResource(R.string.customer_details),
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Name: ${ord.buyerName}")
                Text("Email: ${ord.buyerEmail}")
                Text("Phone: ${ord.buyerPhone}")
                Text("Address: ${ord.buyerAddress}")
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Items
                Text(
                    text = stringResource(R.string.order_items),
                    style = MaterialTheme.typography.titleMedium
                )
                ord.items.forEach { item ->
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("${item.productName} x${item.quantity}")
                    Text("$${String.format("%.2f", item.unitPrice)} each - Subtotal: $${String.format("%.2f", item.subtotal)}")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Total
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.order_total), style = MaterialTheme.typography.titleLarge)
                    Text("$${String.format("%.2f", ord.total)}", style = MaterialTheme.typography.titleLarge)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action Buttons (for Office/Admin)
                if (ord.status == OrderStatus.PENDING) {
                    Button(
                        onClick = { viewModel.approveOrder(ord.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.approve_order))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { /* Show reject dialog */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.reject_order))
                    }
                }
                
                if (ord.status == OrderStatus.APPROVED) {
                    Button(
                        onClick = { viewModel.markAsSent(ord.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.mark_as_sent))
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text("Order not found")
            }
        }
    }
}
