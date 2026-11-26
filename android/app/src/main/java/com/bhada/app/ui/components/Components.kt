package com.bhada.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhada.app.data.Catalog
import com.bhada.app.data.RentUnit
import com.bhada.app.logic.BillLine
import com.bhada.app.logic.Billing
import com.bhada.app.ui.theme.paidColor

/** Show a short message at the bottom of the screen. */
val LocalToast = compositionLocalOf<(String) -> Unit> { {} }

val BoltIcon: ImageVector by lazy {
    ImageVector.Builder("Bolt", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(13f, 2f); lineTo(4f, 14f); lineTo(11f, 14f)
            lineTo(10f, 22f); lineTo(19f, 10f); lineTo(12f, 10f); close()
        }
    }.build()
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text, modifier = modifier.padding(top = 18.dp, bottom = 8.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun Stepper(value: Int, onMinus: () -> Unit, onPlus: () -> Unit, label: String = "") {
    Row(
        Modifier
            .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onMinus, modifier = Modifier.size(44.dp)) { Text("−", fontSize = 20.sp) }
        Text(
            "$value", modifier = Modifier.width(36.dp), fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        TextButton(onClick = onPlus, modifier = Modifier.size(44.dp)) { Text("+", fontSize = 20.sp) }
    }
}

/** Integer input that lets the field be empty while typing. */
@Composable
fun NumField(label: String, value: Int, modifier: Modifier = Modifier, suffix: String = "", onChange: (Int) -> Unit) {
    var text by remember { mutableStateOf(if (value == 0) "" else value.toString()) }
    LaunchedEffect(value) { if ((text.toIntOrNull() ?: 0) != value) text = value.toString() }
    OutlinedTextField(
        value = text,
        onValueChange = { v ->
            val d = v.filter(Char::isDigit).take(9)
            text = d
            onChange(d.toIntOrNull() ?: 0)
        },
        label = { Text(label) },
        suffix = { if (suffix.isNotEmpty()) Text(suffix) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

@Composable
fun DecimalField(label: String, value: Double, modifier: Modifier = Modifier, suffix: String = "", onChange: (Double) -> Unit) {
    fun fmt(d: Double) = if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()
    var text by remember { mutableStateOf(fmt(value)) }
    LaunchedEffect(value) { if ((text.toDoubleOrNull() ?: 0.0) != value) text = fmt(value) }
    OutlinedTextField(
        value = text,
        onValueChange = { v ->
            val d = v.filter { it.isDigit() || it == '.' }.take(8)
            text = d
            onChange(d.toDoubleOrNull() ?: 0.0)
        },
        label = { Text(label) },
        suffix = { if (suffix.isNotEmpty()) Text(suffix) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
fun Pill(text: String, good: Boolean) {
    val fg = if (good) paidColor() else MaterialTheme.colorScheme.primary
    Text(
        text,
        color = fg,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(fg.copy(alpha = 0.14f), RoundedCornerShape(99.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun PlanChip(beds: Int) {
    val t = Catalog.tierFor(beds)
    val txt = if (t.monthly == 0) "${t.name} · ${maxOf(0, 50 - beds)} left free"
    else "${t.name} · ${Billing.inr(Catalog.planCost(beds))}/mo"
    Pill(txt, good = t.monthly == 0)
}

@Composable
fun BillLines(lines: List<BillLine>) {
    lines.forEachIndexed { i, l ->
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(l.label)
                if (l.note.isNotEmpty()) Text(l.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(Billing.inr(l.amount), fontWeight = FontWeight.Bold)
        }
        if (i < lines.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun AppCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface
    ) { Box(Modifier.padding(14.dp)) { content() } }
}

/**
 * One unit (flat / room / shop) with every room's bed count editable.
 * Used during onboarding (live = false) and in the Rooms tab (live = true).
 */
@Composable
fun UnitCard(
    unit: RentUnit,
    live: Boolean,
    sameKindCount: Int,
    occupied: (roomId: String) -> Int,
    onRename: (String) -> Unit,
    onBeds: (roomId: String, delta: Int) -> Unit,
    onAddRoom: () -> Unit,
    onDeleteRoom: (roomId: String) -> Unit,
    onCopyLayout: () -> Unit
) {
    AppCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = unit.name, onValueChange = onRename, singleLine = true,
                    label = { Text("Name / flat no.") }, modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                val beds = Billing.unitBeds(unit)
                Column(horizontalAlignment = Alignment.End) {
                    Text(unit.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (unit.fixed) "1 tenant" else "$beds ${if (beds == 1) "bed" else "beds"}", fontWeight = FontWeight.Bold)
                }
            }
            if (unit.fixed) {
                val occ = if (live) (if (occupied(unit.rooms.first().id) > 0) " Occupied." else " Vacant.") else ""
                Text("Let to one tenant, family or business.$occ", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            } else {
                unit.rooms.forEach { r ->
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.name)
                            Text(
                                if (live) "${occupied(r.id)} of ${r.beds} occupied" else "beds in this room",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Stepper(r.beds, onMinus = { onBeds(r.id, -1) }, onPlus = { onBeds(r.id, 1) })
                        if (unit.rooms.size > 1) {
                            IconButton(onClick = { onDeleteRoom(r.id) }) { Icon(Icons.Filled.Close, contentDescription = "Remove ${r.name}") }
                        } else Spacer(Modifier.width(48.dp))
                    }
                }
            }
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onAddRoom) { Text("+ Add room") }
                if (!live && sameKindCount > 1) TextButton(onClick = onCopyLayout) { Text("Same layout for all $sameKindCount") }
            }
        }
    }
}

@Composable
fun VSpace(h: Int) = Spacer(Modifier.height(h.dp))
