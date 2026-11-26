package com.bhada.app.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhada.app.data.Catalog
import com.bhada.app.logic.Billing
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.components.AppCard
import com.bhada.app.ui.components.DecimalField
import com.bhada.app.ui.components.LocalToast
import com.bhada.app.ui.components.NumField
import com.bhada.app.ui.components.PlanChip
import com.bhada.app.ui.components.SectionLabel
import com.bhada.app.ui.components.UnitCard
import com.bhada.app.ui.onboarding.ChargesForm

@Composable
fun RoomsScreen(vm: AppViewModel) {
    val s = vm.state
    val toast = LocalToast.current
    val beds = Billing.totalBeds(s)
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item { Column {
            Text("Rooms & beds", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 18.dp))
            Text(
                "${s.units.size} rooms/flats · $beds beds · ${s.tenants.size} occupied. A room can't go below the beds already taken.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp)
            )
            PlanChip(beds)
        } }
        items(s.units, key = { it.id }) { u ->
            UnitCard(
                unit = u, live = true,
                sameKindCount = s.units.count { it.kind == u.kind },
                occupied = { r -> Billing.occupied(s, u.id, r) },
                onRename = { vm.renameUnit(u.id, it) },
                onBeds = { r, d -> vm.changeBeds(u.id, r, d)?.let(toast) },
                onAddRoom = { vm.addRoom(u.id) },
                onDeleteRoom = { r -> vm.deleteRoom(u.id, r)?.let(toast) },
                onCopyLayout = {}
            )
        }
        item { Column {
            SectionLabel("Add more")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Catalog.kinds(s.type).forEach { k ->
                    AssistChip(onClick = { vm.addUnit(k.key); toast("${k.label} added") }, label = { Text("+ ${k.label}") })
                }
            }
            Spacer(Modifier.height(24.dp))
        } }
    }
}

@Composable
fun PowerScreen(vm: AppViewModel) {
    val s = vm.state
    val withTenants = s.units.filter { Billing.tenantsIn(s, it.id).isNotEmpty() }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp).imePadding()) {
        item { Column {
            Text("Electricity split", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 18.dp))
            Text(
                "One meter per room or flat. Enter this month's reading; the bill is shared by days each tenant stayed.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp)
            )
            DecimalField("Rate per unit", s.charges.ratePerUnit, Modifier.fillMaxWidth(), "₹ / unit") { v -> vm.updateCharges { it.copy(ratePerUnit = v) } }
            if (withTenants.isEmpty()) Text("Add tenants to split electricity.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 20.dp))
        } }
        items(withTenants, key = { it.id }) { u ->
            AppCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(u.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("${Billing.meterUnits(u)} units · ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Billing.inr(Billing.meterUnits(u) * s.charges.ratePerUnit), fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                        NumField("Last reading", u.prevReading, Modifier.weight(1f)) { vm.setReading(u.id, prev = it) }
                        NumField("This month", u.currReading, Modifier.weight(1f)) { vm.setReading(u.id, curr = it) }
                    }
                    Billing.tenantsIn(s, u.id).forEach { t ->
                        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t.name)
                                Text(Billing.room(s, t)?.name.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            NumField("Days", t.days, Modifier.width(96.dp)) { v -> vm.updateTenant(t.id) { it.copy(days = vm.clampDays(v)) } }
                            Text(Billing.inr(Billing.electricity(s, t)), fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp).padding(start = 8.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun PlanScreen(vm: AppViewModel) {
    val s = vm.state
    val beds = Billing.totalBeds(s)
    val current = Catalog.tierFor(beds)
    var confirmReset by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).imePadding()) {
        Text("Plan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(
            "You have $beds beds across ${s.units.size} rooms/flats. Price depends only on beds, not on features.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 6.dp)
        )
        Catalog.TIERS.forEach { t ->
            val cur = t == current
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, if (cur) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                color = if (cur) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t.name + if (cur) " · your plan" else "", fontWeight = FontWeight.Bold)
                        Text(t.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        when (t.monthly) { 0 -> "Free"; null -> "₹2.5/bed"; else -> "${Billing.inr(t.monthly)}/mo" },
                        fontWeight = FontWeight.ExtraBold, fontSize = 18.sp
                    )
                }
            }
        }

        SectionLabel("Property")
        androidx.compose.material3.OutlinedTextField(
            value = s.propertyName, onValueChange = vm::setPropertyName, singleLine = true,
            label = { Text("Property name") }, modifier = Modifier.fillMaxWidth()
        )
        Text("Default charges", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp))
        ChargesForm(vm)

        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) { Text("Reset app and set up again") }
        Spacer(Modifier.height(24.dp))
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset everything?") },
            text = { Text("This deletes the property, rooms and all tenants from this phone. It can't be undone.") },
            confirmButton = { TextButton(onClick = { confirmReset = false; vm.resetAll() }) { Text("Delete and reset") } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}
