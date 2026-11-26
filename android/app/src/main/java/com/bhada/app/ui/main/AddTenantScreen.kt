package com.bhada.app.ui.main

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhada.app.data.Meals
import com.bhada.app.data.Parking
import com.bhada.app.logic.Billing
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.Screen
import com.bhada.app.ui.components.LocalToast
import com.bhada.app.ui.components.NumField
import com.bhada.app.ui.components.SectionLabel

@Composable
fun AddTenantScreen(vm: AppViewModel) {
    val s = vm.state
    val toast = LocalToast.current
    val first = remember { vm.firstFreeBed() }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var loc by remember { mutableStateOf(first) }
    val startUnit = first?.let { Billing.unit(s, it.first) }
    var rent by remember { mutableIntStateOf(startUnit?.let { Billing.defaultRent(s, it) } ?: s.charges.rentPerBed) }
    var deposit by remember { mutableIntStateOf(rent * s.charges.depositMonths) }
    var days by remember { mutableIntStateOf(30) }
    var meals by remember { mutableStateOf(Meals()) }
    var parking by remember { mutableStateOf(Parking.NONE) }
    var error by remember { mutableStateOf("") }

    if (first == null) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("Every bed is full", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("Add beds or rooms in the Rooms tab, or move someone out first.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 10.dp))
            Button(onClick = { vm.go(Screen.Rooms) }) { Text("Open Rooms") }
        }
        return
    }

    val selectedUnit = loc?.let { Billing.unit(s, it.first) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.back() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Add tenant", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        OutlinedTextField(value = name, onValueChange = { name = it; error = "" }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(10) }, label = { Text("WhatsApp number") },
            prefix = { Text("+91 ") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )

        SectionLabel("Room and bed")
        s.units.forEach { u ->
            u.rooms.forEach { r ->
                val free = r.beds - Billing.occupied(s, u.id, r.id)
                if (free > 0) {
                    val key = u.id to r.id
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            loc = key; rent = Billing.defaultRent(s, u); deposit = rent * s.charges.depositMonths
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = loc == key, onClick = null)
                        Text(if (u.fixed) u.name else "${u.name} · ${r.name}", modifier = Modifier.weight(1f).padding(start = 8.dp))
                        Text("$free free", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        SectionLabel("Charges")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField("Monthly rent", rent, Modifier.weight(1f)) { rent = it }
            NumField("Deposit", deposit, Modifier.weight(1f)) { deposit = it }
        }
        NumField("Days left this month", days, Modifier.fillMaxWidth().padding(top = 8.dp)) { days = vm.clampDays(it) }

        if (selectedUnit?.pg == true) {
            SectionLabel("Food plan")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(meals.breakfast, { meals = meals.copy(breakfast = !meals.breakfast) }, { Text("Breakfast") })
                FilterChip(meals.lunch, { meals = meals.copy(lunch = !meals.lunch) }, { Text("Lunch") })
                FilterChip(meals.dinner, { meals = meals.copy(dinner = !meals.dinner) }, { Text("Dinner") })
            }
        }
        SectionLabel("Parking")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Parking.entries.forEach { p -> FilterChip(parking == p, { parking = p }, { Text(Billing.parkingLabel(p)) }) }
        }

        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        Button(
            onClick = {
                val l = loc
                when {
                    name.isBlank() -> error = "Enter the tenant name."
                    phone.length != 10 -> error = "Enter a 10-digit WhatsApp number."
                    l == null -> error = "Pick a room."
                    else -> {
                        val id = vm.addTenant(name, phone, l.first, l.second, rent, deposit, days, if (selectedUnit?.pg == true) meals else Meals(), parking)
                        toast("Tenant added")
                        vm.go(Screen.TenantDetail(id))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(52.dp)
        ) { Text("Add tenant", fontWeight = FontWeight.Bold) }
        Text("Attach KYC from the tenant's page.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(24.dp))
    }
}
