package com.bhada.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bhada.app.logic.Billing
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.Screen
import com.bhada.app.ui.components.Pill

@Composable
fun TenantsScreen(vm: AppViewModel) {
    val s = vm.state
    var query by remember { mutableStateOf("") }
    val list = s.tenants.filter { t ->
        val byFilter = when (vm.tenantFilter) {
            "unpaid" -> !t.paid
            "kyc" -> !t.kycVerified
            "dep" -> t.depositPaid < t.deposit
            else -> true
        }
        byFilter && (query.isBlank() || (t.name + " " + Billing.where(s, t)).contains(query, ignoreCase = true))
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Text("Tenants", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = 18.dp, top = 18.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Search name or room") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)
            )
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("all" to "All", "unpaid" to "Unpaid", "kyc" to "KYC pending", "dep" to "Deposit due").forEach { (k, l) ->
                    FilterChip(selected = vm.tenantFilter == k, onClick = { vm.tenantFilter = k }, label = { Text(l) })
                }
            }
            if (list.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No tenants here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { vm.go(Screen.AddTenant) }) { Text("Add a tenant") }
                }
            }
            LazyColumn(Modifier.weight(1f)) {
                items(list, key = { it.id }) { t ->
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.go(Screen.TenantDetail(t.id)) }.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text(t.name.take(1).uppercase(), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary) }
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(t.name, fontWeight = FontWeight.Bold)
                            Text(
                                "${Billing.where(s, t)} · ${if (t.kycVerified) "KYC done" else "KYC pending"}",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Billing.inr(Billing.total(s, t)), fontWeight = FontWeight.Bold)
                            Pill(if (t.paid) "Paid" else "Due", good = t.paid)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
                item { Spacer(Modifier.height(90.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { vm.go(Screen.AddTenant) },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)
        ) { Icon(Icons.Filled.Add, contentDescription = "Add tenant") }
    }
}
