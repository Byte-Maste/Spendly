package com.example.spendly.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.spendly.data.ServiceType

@Composable
fun ServiceSelectionScreen(onServiceSelected: (ServiceType) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Select Service to Connect")
        Spacer(modifier = Modifier.height(24.dp))
        
        ServiceType.values().forEach { service ->
            Button(
                onClick = { onServiceSelected(service) },
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(text = "Connect ${service.displayName}")
            }
        }
    }
}
