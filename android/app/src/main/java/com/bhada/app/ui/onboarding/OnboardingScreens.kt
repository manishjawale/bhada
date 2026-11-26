package com.bhada.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhada.app.data.Catalog
import com.bhada.app.data.PropertyType
import com.bhada.app.logic.Billing
import com.bhada.app.ui.AppViewModel
import com.bhada.app.ui.Screen
import com.bhada.app.ui.components.DecimalField
import com.bhada.app.ui.components.LocalToast
import com.bhada.app.ui.components.NumField
import com.bhada.app.ui.components.PlanChip
import com.bhada.app.ui.components.SectionLabel
import com.bhada.app.ui.components.Stepper
import com.bhada.app.ui.components.UnitCard
import com.bhada.app.ui.theme.Coral
import com.bhada.app.ui.theme.WindowYellow

@Composable
private fun StepHeader(vm: AppViewModel, step: Int, title: String, sub: String) = Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { vm.back() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
        LinearProgressIndicator(progress = { step / 5f }, modifier = Modifier.weight(1f).height(6.dp))
        Spacer(Modifier.width(12.dp))
    }
    Spacer(Modifier.height(8.dp))
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
    Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
}

@Composable
private fun BottomBar(content: @Composable () -> Unit) {
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun PhoneScreen(vm: AppViewModel) {
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding()) {
        Box(
            Modifier.fillMaxWidth().height(220.dp).background(Coral),
            contentAlignment = Alignment.Center
        ) { BuildingArt() }
        Column(Modifier.padding(20.dp)) {
            Text("Every bed, bill and tenant in one app", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "Set up your PG or rental in two minutes. No sales call, no paperwork. Free up to 50 beds.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )
            OutlinedTextField(
                value = vm.state.phone, onValueChange = { vm.setPhone(it); error = "" },
                label = { Text("Your WhatsApp number") }, prefix = { Text("+91 ") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = error.isNotEmpty(), supportingText = { if (error.isNotEmpty()) Text(error) },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (Regex("^[6-9]\\d{9}$").matches(vm.state.phone)) vm.go(Screen.Otp)
                    else error = "Enter a 10-digit mobile number."
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Get code on WhatsApp", fontWeight = FontWeight.Bold) }
            TextButton(onClick = { vm.loadDemo() }, modifier = Modifier.fillMaxWidth()) { Text("Just looking? Explore a sample PG") }
        }
    }
}

@Composable
private fun BuildingArt() {
    Box(Modifier.size(width = 150.dp, height = 170.dp).background(Color.White, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(4) { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(4) { c ->
                        Box(Modifier.size(20.dp, 16.dp).background(if ((r * 4 + c) % 3 == 0) Color(0xFFF1DDD9) else WindowYellow, RoundedCornerShape(3.dp)))
                    }
                }
            }
        }
    }
}

@Composable
fun OtpScreen(vm: AppViewModel) {
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp).imePadding()) {
        StepHeader(vm, 1, "Enter the 4-digit code", "We sent it on WhatsApp to +91 ${vm.state.phone}.")
        OutlinedTextField(
            value = vm.otp, onValueChange = { vm.otp = it.filter(Char::isDigit).take(4); error = "" },
            label = { Text("Code") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            isError = error.isNotEmpty(), supportingText = { if (error.isNotEmpty()) Text(error) },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                // TODO(production): verify the code with your server, which sends it via WhatsApp Business API.
                if (vm.otp.length == 4) vm.go(Screen.Type) else error = "Enter the 4-digit code."
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Verify", fontWeight = FontWeight.Bold) }
        Text("Demo build: any 4 digits work.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun TypeScreen(vm: AppViewModel) {
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).imePadding()) {
        StepHeader(vm, 2, "What do you rent out?", "This decides the rest of the setup. You can add more later.")
        Catalog.TYPES.forEach { info ->
            val sel = vm.state.type == info.type
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { vm.setType(info.type); error = "" }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(info.title, fontWeight = FontWeight.Bold)
                    Text(info.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        OutlinedTextField(
            value = vm.state.propertyName, onValueChange = vm::setPropertyName, singleLine = true,
            label = { Text("Property name") }, placeholder = { Text("e.g. Sai Krupa PG, Kothrud") },
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
        )
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
        Button(
            onClick = { if (vm.state.type == null) error = "Pick one option." else vm.go(Screen.Counts) },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp)
        ) { Text("Continue", fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun CountsScreen(vm: AppViewModel) {
    var error by remember { mutableStateOf("") }
    val kinds = Catalog.kinds(vm.state.type)
    val n = kinds.sumOf { vm.state.counts[it.key] ?: 0 }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            StepHeader(vm, 3, "How many of each?", "Only the count here. You set beds room by room on the next screen.")
            kinds.forEach { k ->
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(k.label, fontWeight = FontWeight.Bold)
                        Text(
                            if (k.fixed) "1 tenant / family each" else "${Catalog.DEFAULT_ROOMS.getValue(k.key).size} rooms each, editable",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Stepper(vm.state.counts[k.key] ?: 0, onMinus = { vm.changeCount(k.key, -1) }, onPlus = { vm.changeCount(k.key, 1); error = "" })
                }
            }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        }
        BottomBar {
            Text("$n rooms / flats / units", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Button(
                onClick = { if (n == 0) error = "Add at least one room, flat or shop." else { vm.syncUnits(); vm.go(Screen.RoomSetup) } },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp)
            ) { Text("Next: set beds", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun RoomSetupScreen(vm: AppViewModel) {
    val s = vm.state
    val toast = LocalToast.current
    val beds = Billing.totalBeds(s)
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            item { Column { Spacer(Modifier.height(16.dp)); StepHeader(vm, 4, "Beds in each room", "Every room is separate. Bedroom 3, Hall 3, Kitchen 2? Set it exactly as it is.") } }
            items(s.units, key = { it.id }) { u ->
                UnitCard(
                    unit = u, live = false,
                    sameKindCount = s.units.count { it.kind == u.kind },
                    occupied = { 0 },
                    onRename = { vm.renameUnit(u.id, it) },
                    onBeds = { r, d -> vm.changeBeds(u.id, r, d)?.let(toast) },
                    onAddRoom = { vm.addRoom(u.id) },
                    onDeleteRoom = { r -> vm.deleteRoom(u.id, r)?.let(toast) },
                    onCopyLayout = { vm.copyLayoutToSameKind(u.id); toast("Layout copied") }
                )
            }
        }
        BottomBar {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$beds beds total", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                PlanChip(beds)
            }
            Button(
                onClick = { if (beds == 0) toast("Add at least one bed.") else vm.go(Screen.ChargesSetup) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp)
            ) { Text("Continue", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun ChargesForm(vm: AppViewModel) {
    val c = vm.state.charges
    val meals = vm.state.type == PropertyType.PG || vm.state.type == PropertyType.MIXED
    val half = Modifier.fillMaxWidth()
    SectionLabel("Rent and deposit")
    NumField(if (meals) "Rent per bed" else "Default rent per unit", c.rentPerBed, half, "/ month") { v -> vm.updateCharges { it.copy(rentPerBed = v) } }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
        NumField("Deposit", c.depositMonths, Modifier.weight(1f), "× rent") { v -> vm.updateCharges { it.copy(depositMonths = v) } }
        NumField("Rent due on", c.dueDay, Modifier.weight(1f), "day") { v -> vm.updateCharges { it.copy(dueDay = v.coerceIn(1, 28)) } }
    }
    if (meals) {
        SectionLabel("Food (optional, per tenant, per month)")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField("Breakfast", c.breakfast, Modifier.weight(1f)) { v -> vm.updateCharges { it.copy(breakfast = v) } }
            NumField("Lunch", c.lunch, Modifier.weight(1f)) { v -> vm.updateCharges { it.copy(lunch = v) } }
            NumField("Dinner", c.dinner, Modifier.weight(1f)) { v -> vm.updateCharges { it.copy(dinner = v) } }
        }
    }
    SectionLabel("Parking (per month)")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumField("Two-wheeler", c.parking2w, Modifier.weight(1f)) { v -> vm.updateCharges { it.copy(parking2w = v) } }
        NumField("Four-wheeler", c.parking4w, Modifier.weight(1f)) { v -> vm.updateCharges { it.copy(parking4w = v) } }
    }
    SectionLabel("Electricity")
    DecimalField("Rate per unit", c.ratePerUnit, half, "₹ / unit") { v -> vm.updateCharges { it.copy(ratePerUnit = v) } }
    Text(
        "One meter per room / flat. Its bill is split among the tenants living there by days stayed.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
fun ChargesSetupScreen(vm: AppViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).imePadding()) {
        StepHeader(vm, 5, "Your default charges", "Used for every new tenant. You can change them per tenant.")
        ChargesForm(vm)
        Button(onClick = { vm.go(Screen.Done) }, modifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(52.dp)) {
            Text("Finish setup", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DoneScreen(vm: AppViewModel) {
    val s = vm.state
    val beds = Billing.totalBeds(s)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(220.dp).background(Coral), contentAlignment = Alignment.Center) { BuildingArt() }
        Column(Modifier.padding(20.dp)) {
            Text("${s.propertyName.ifBlank { "Your property" }} is ready", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "${s.units.size} rooms/flats · ${Billing.totalRooms(s)} rooms inside · $beds beds",
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp)
            )
            PlanChip(beds)
            Button(onClick = { vm.finishOnboarding(true) }, modifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(52.dp)) {
                Text("Explore with sample tenants", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = { vm.finishOnboarding(false) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp)) {
                Text("Start empty, add my tenants")
            }
        }
    }
}
