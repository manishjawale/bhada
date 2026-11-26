package com.bhada.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhada.app.data.Catalog
import com.bhada.app.logic.Billing
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.Screen
import com.bhada.app.ui.components.BoltIcon
import com.bhada.app.ui.components.LocalToast
import com.bhada.app.ui.theme.Coral
import com.bhada.app.util.openWhatsApp

@Composable
fun HomeScreen(vm: AppViewModel) {
    val s = vm.state
    val ctx = LocalContext.current
    val toast = LocalToast.current
    val expected = s.tenants.sumOf { Billing.total(s, it) }
    val collected = s.tenants.filter { it.paid }.sumOf { Billing.total(s, it) }
    val beds = Billing.totalBeds(s)
    val tier = Catalog.tierFor(beds)
    val unpaid = s.tenants.filter { !it.paid }
    val kycPending = s.tenants.count { !it.kycVerified }
    val depositDue = s.tenants.sumOf { maxOf(0, it.deposit - it.depositPaid) }
    val needReading = s.units.count { u -> Billing.tenantsIn(s, u.id).isNotEmpty() && u.currReading <= u.prevReading }
    var showReminders by remember { mutableStateOf(false) }
    var confirmNewMonth by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth()
                .background(Coral, RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.propertyName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(Billing.monthLabel(), color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                }
                Surface(
                    shape = RoundedCornerShape(99.dp), color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.clickable { vm.go(Screen.Plan) }
                ) {
                    Text(
                        "${tier.name} · $beds${if (tier.monthly == 0) "/50" else ""} beds",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
            Text(Billing.inr(collected), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 14.dp))
            Text("collected of ${Billing.inr(expected)} this month", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
            LinearProgressIndicator(
                progress = { if (expected > 0) (collected / expected).toFloat() else 0f },
                color = Color.White, trackColor = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(8.dp)
            )
        }

        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile("Pending", Billing.inr(expected - collected), Modifier.weight(1f))
                Tile("Occupied", "${s.tenants.size} / $beds", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile("Deposits held", Billing.inr(s.tenants.sumOf { it.depositPaid }), Modifier.weight(1f))
                Tile("Vacant beds", "${maxOf(0, beds - s.tenants.size)}", Modifier.weight(1f))
            }
        }

        Text("Needs attention", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        var any = false
        if (unpaid.isNotEmpty()) { any = true; Alert("${unpaid.size} tenants haven't paid", "${Billing.inr(expected - collected)} pending · due on ${s.charges.dueDay}th") { vm.tenantFilter = "unpaid"; vm.go(Screen.Tenants) } }
        if (kycPending > 0) { any = true; Alert("$kycPending KYC pending", "Collect Aadhaar / ID proof") { vm.tenantFilter = "kyc"; vm.go(Screen.Tenants) } }
        if (depositDue > 0) { any = true; Alert("Deposit balance ${Billing.inr(depositDue)}", "Partly paid deposits") { vm.tenantFilter = "dep"; vm.go(Screen.Tenants) } }
        if (needReading > 0) { any = true; Alert("$needReading meters need a reading", "Needed to split electricity") { vm.go(Screen.Power) } }
        if (!any) Text("All clear for ${Billing.monthLabel()}.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 18.dp))

        Text("Quick actions", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 8.dp))
        Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = { vm.go(Screen.AddTenant) }, label = { Text("Add tenant") }, leadingIcon = { Icon(Icons.Filled.Add, null, Modifier.size(18.dp)) })
            AssistChip(onClick = { showReminders = true }, label = { Text("Reminders") }, leadingIcon = { Icon(Icons.Filled.Notifications, null, Modifier.size(18.dp)) })
            AssistChip(onClick = { vm.go(Screen.Power) }, label = { Text("Meters") }, leadingIcon = { Icon(BoltIcon, null, Modifier.size(18.dp)) })
        }
        OutlinedButton(onClick = { confirmNewMonth = true }, modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Text("Close month & start next month")
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showReminders) {
        AlertDialog(
            onDismissRequest = { showReminders = false },
            title = { Text(if (unpaid.isEmpty()) "Everyone has paid" else "${unpaid.size} reminders") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (unpaid.isEmpty()) Text("No pending rent this month.")
                    unpaid.forEach { t ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t.name, fontWeight = FontWeight.Bold)
                                Text("${Billing.where(s, t)} · ${Billing.inr(Billing.total(s, t))}", style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = {
                                if (!openWhatsApp(ctx, t.phone, Billing.billText(s, t))) toast("WhatsApp not found")
                            }) { Text("WhatsApp") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showReminders = false }) { Text("Close") } }
        )
    }
    if (confirmNewMonth) {
        AlertDialog(
            onDismissRequest = { confirmNewMonth = false },
            title = { Text("Start next month?") },
            text = { Text("Every tenant becomes unpaid again for the new month, days reset to 30, and this month's meter readings become last month's.") },
            confirmButton = { TextButton(onClick = { vm.startNewMonth(); confirmNewMonth = false; toast("New month started") }) { Text("Start") } },
            dismissButton = { TextButton(onClick = { confirmNewMonth = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Tile(label: String, value: String, modifier: Modifier) {
    Column(modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun Alert(title: String, sub: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp).clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(10.dp).background(Coral, RoundedCornerShape(5.dp)))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", fontSize = 20.sp)
        }
    }
}
