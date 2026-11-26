package com.bhada.app.ui.main

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhada.app.data.Parking
import com.bhada.app.logic.Billing
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.components.AppCard
import com.bhada.app.ui.components.BillLines
import com.bhada.app.ui.components.LocalToast
import com.bhada.app.ui.components.NumField
import com.bhada.app.ui.components.Pill
import com.bhada.app.ui.components.SectionLabel
import com.bhada.app.util.dial
import com.bhada.app.util.openWhatsApp

@Composable
fun TenantDetailScreen(vm: AppViewModel, tenantId: String) {
    val s = vm.state
    val t = s.tenants.find { it.id == tenantId } ?: run { TenantsScreen(vm); return }
    val ctx = LocalContext.current
    val toast = LocalToast.current
    val unit = Billing.unit(s, t.unitId)
    val total = Billing.total(s, t)
    var payDialog by remember { mutableStateOf(false) }
    var moveOutDialog by remember { mutableStateOf(false) }

    val pickId = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) { }
            vm.updateTenant(t.id) { it.copy(kycDocUri = uri.toString()) }
            toast("ID attached")
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.back() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Column(Modifier.weight(1f)) {
                Text(t.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${Billing.where(s, t)} · +91 ${t.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { if (!dial(ctx, t.phone)) toast("Can't open dialer") }) { Icon(Icons.Filled.Call, contentDescription = "Call") }
        }

        AppCard {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${Billing.monthLabel()} bill", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Pill(if (t.paid) "Paid${if (t.payMode.isNotEmpty()) " · ${t.payMode}" else ""}" else "Due on ${s.charges.dueDay}th", good = t.paid)
                }
                Text(Billing.inr(total), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                BillLines(Billing.lines(s, t))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                    if (t.paid) {
                        OutlinedButton(onClick = { vm.updateTenant(t.id) { it.copy(paid = false, payMode = "") } }, modifier = Modifier.weight(1f)) { Text("Mark unpaid") }
                    } else {
                        Button(onClick = { payDialog = true }, modifier = Modifier.weight(1f)) { Text("Mark paid") }
                    }
                    OutlinedButton(
                        onClick = { if (!openWhatsApp(ctx, t.phone, Billing.billText(s, t))) toast("WhatsApp not found") },
                        modifier = Modifier.weight(1f)
                    ) { Text("Send on WhatsApp") }
                }
            }
        }

        if (unit != null && unit.pg) {
            SectionLabel("Food plan")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = t.meals.breakfast, onClick = { vm.updateTenant(t.id) { it.copy(meals = it.meals.copy(breakfast = !it.meals.breakfast)) } },
                    label = { Text("Breakfast ${Billing.inr(s.charges.breakfast)}") })
                FilterChip(selected = t.meals.lunch, onClick = { vm.updateTenant(t.id) { it.copy(meals = it.meals.copy(lunch = !it.meals.lunch)) } },
                    label = { Text("Lunch") })
                FilterChip(selected = t.meals.dinner, onClick = { vm.updateTenant(t.id) { it.copy(meals = it.meals.copy(dinner = !it.meals.dinner)) } },
                    label = { Text("Dinner") })
            }
        }

        SectionLabel("Parking")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Parking.entries.forEach { p ->
                FilterChip(selected = t.parking == p, onClick = { vm.updateTenant(t.id) { it.copy(parking = p) } }, label = { Text(Billing.parkingLabel(p)) })
            }
        }
        if (t.parking != Parking.NONE) {
            OutlinedTextField(
                value = t.vehicleNo, onValueChange = { v -> vm.updateTenant(t.id) { it.copy(vehicleNo = v.uppercase()) } },
                label = { Text("Vehicle number") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        SectionLabel("Stay")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField("Monthly rent", t.rent, Modifier.weight(1f)) { v -> vm.updateTenant(t.id) { it.copy(rent = v) } }
            NumField("Days this month", t.days, Modifier.weight(1f)) { v -> vm.updateTenant(t.id) { it.copy(days = vm.clampDays(v)) } }
        }

        SectionLabel("Deposit")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField("Agreed", t.deposit, Modifier.weight(1f)) { v -> vm.updateTenant(t.id) { it.copy(deposit = v) } }
            NumField("Received", t.depositPaid, Modifier.weight(1f)) { v -> vm.updateTenant(t.id) { it.copy(depositPaid = v) } }
        }
        Text(
            if (t.depositPaid < t.deposit) "Balance to collect: ${Billing.inr(t.deposit - t.depositPaid)}" else "Deposit fully received.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)
        )

        SectionLabel("KYC")
        AppCard {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (t.kycVerified) "Verified" else "Pending", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Switch(checked = t.kycVerified, onCheckedChange = { on -> vm.updateTenant(t.id) { it.copy(kycVerified = on) } })
                }
                Text(
                    if (t.kycDocUri.isNotEmpty()) "ID document attached." else "Attach Aadhaar (masked), PAN or college/office ID.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    OutlinedButton(onClick = { pickId.launch(arrayOf("image/*", "application/pdf")) }) { Text(if (t.kycDocUri.isEmpty()) "Attach ID" else "Replace ID") }
                    if (t.kycDocUri.isNotEmpty()) {
                        TextButton(onClick = {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(t.kycDocUri)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                            } catch (e: Exception) { toast("Can't open this file") }
                        }) { Text("View") }
                    }
                }
            }
        }

        TextButton(onClick = { moveOutDialog = true }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("Move out & settle deposit", color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (payDialog) {
        AlertDialog(
            onDismissRequest = { payDialog = false },
            title = { Text("Record payment of ${Billing.inr(total)}") },
            text = { Text("How did ${t.name} pay?") },
            confirmButton = {
                TextButton(onClick = { vm.updateTenant(t.id) { it.copy(paid = true, payMode = "UPI") }; payDialog = false; toast("Payment recorded") }) { Text("UPI") }
            },
            dismissButton = {
                TextButton(onClick = { vm.updateTenant(t.id) { it.copy(paid = true, payMode = "Cash") }; payDialog = false; toast("Payment recorded") }) { Text("Cash") }
            }
        )
    }
    if (moveOutDialog) {
        val (due, refund, owes) = Billing.settlement(s, t)
        AlertDialog(
            onDismissRequest = { moveOutDialog = false },
            title = { Text("Move out ${t.name}?") },
            text = {
                Column {
                    Text("Deposit received: ${Billing.inr(t.depositPaid)}")
                    Text("Unpaid this month: − ${Billing.inr(due)}")
                    Text("Refund to tenant: ${Billing.inr(refund)}", fontWeight = FontWeight.Bold)
                    if (owes > 0) Text("Tenant still owes ${Billing.inr(owes)}.", color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { TextButton(onClick = { moveOutDialog = false; vm.moveOut(t.id); toast("Tenant moved out") }) { Text("Confirm move-out") } },
            dismissButton = { TextButton(onClick = { moveOutDialog = false }) { Text("Cancel") } }
        )
    }
}
