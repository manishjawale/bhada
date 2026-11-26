package com.bhada.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.bhada.app.data.AppState
import com.bhada.app.data.Catalog
import com.bhada.app.data.Meals
import com.bhada.app.data.Parking
import com.bhada.app.data.PropertyType
import com.bhada.app.data.RentUnit
import com.bhada.app.data.Room
import com.bhada.app.data.Store
import com.bhada.app.data.Tenant
import com.bhada.app.logic.Billing
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

sealed interface Screen {
    // Onboarding
    data object Phone : Screen
    data object Otp : Screen
    data object Type : Screen
    data object Counts : Screen
    data object RoomSetup : Screen
    data object ChargesSetup : Screen
    data object Done : Screen

    // Main app
    data object Home : Screen
    data object Tenants : Screen
    data class TenantDetail(val id: String) : Screen
    data object AddTenant : Screen
    data object Rooms : Screen
    data object Power : Screen
    data object Plan : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    var state by mutableStateOf(store.load())
        private set

    var screen by mutableStateOf<Screen>(if (state.onboarded) Screen.Home else Screen.Phone)
        private set

    var tenantFilter by mutableStateOf("all")
    var otp by mutableStateOf("")

    private fun newId(prefix: String) = prefix + UUID.randomUUID().toString().take(8)

    private fun update(f: (AppState) -> AppState) {
        state = f(state)
        store.save(state)
    }

    fun go(s: Screen) {
        screen = s
    }

    /** Returns false when there is nowhere to go back to (system handles it). */
    fun back(): Boolean {
        screen = when (screen) {
            Screen.Otp -> Screen.Phone
            Screen.Type -> Screen.Otp
            Screen.Counts -> Screen.Type
            Screen.RoomSetup -> Screen.Counts
            Screen.ChargesSetup -> Screen.RoomSetup
            Screen.Done -> Screen.ChargesSetup
            is Screen.TenantDetail, Screen.AddTenant -> Screen.Tenants
            Screen.Tenants, Screen.Rooms, Screen.Power, Screen.Plan -> Screen.Home
            else -> return false
        }
        return true
    }

    // ---------------- Onboarding ----------------

    fun setPhone(p: String) = update { it.copy(phone = p.filter(Char::isDigit).take(10)) }

    fun setPropertyName(n: String) = update { it.copy(propertyName = n) }

    fun setType(t: PropertyType) = update {
        if (it.type == t) it else it.copy(type = t, counts = emptyMap(), units = emptyList())
    }

    fun changeCount(key: String, delta: Int) = update {
        val v = (it.counts[key] ?: 0) + delta
        it.copy(counts = it.counts + (key to v.coerceIn(0, 200)))
    }

    /** Build one RentUnit per counted item, keeping any rooms the owner already edited. */
    fun syncUnits() = update { s ->
        val out = mutableListOf<RentUnit>()
        Catalog.kinds(s.type).forEach { kind ->
            val existing = s.units.filter { it.kind == kind.key }
            repeat(s.counts[kind.key] ?: 0) { i ->
                out += existing.getOrNull(i) ?: newUnit(kind.key, i)
            }
        }
        s.copy(units = out)
    }

    private fun newUnit(kindKey: String, index: Int): RentUnit {
        val k = Catalog.kind(kindKey)
        val rooms = if (k.fixed) {
            listOf(Room(newId("r"), "Whole unit", 1))
        } else {
            Catalog.DEFAULT_ROOMS.getValue(kindKey).map { (n, b) -> Room(newId("r"), n, b) }
        }
        return RentUnit(newId("u"), kindKey, "${k.tag}-${index + 1}", k.label, k.pg, k.fixed, rooms = rooms)
    }

    private fun updateUnit(unitId: String, f: (RentUnit) -> RentUnit) = update { s ->
        s.copy(units = s.units.map { if (it.id == unitId) f(it) else it })
    }

    fun renameUnit(unitId: String, name: String) = updateUnit(unitId) { it.copy(name = name) }

    /** Returns a message when the change was limited, else null. */
    fun changeBeds(unitId: String, roomId: String, delta: Int): String? {
        var msg: String? = null
        updateUnit(unitId) { u ->
            u.copy(rooms = u.rooms.map { r ->
                if (r.id != roomId) r else {
                    val min = if (state.onboarded) Billing.occupied(state, unitId, roomId) else 0
                    val nb = (r.beds + delta).coerceIn(min, 20)
                    if (delta < 0 && nb == r.beds && min > 0) msg = "$min beds are occupied in ${r.name}"
                    r.copy(beds = nb)
                }
            })
        }
        return msg
    }

    fun addRoom(unitId: String) = updateUnit(unitId) { u ->
        val rooms = if (u.fixed) u.rooms.map { it.copy(name = "Room 1") } else u.rooms
        u.copy(fixed = false, rooms = rooms + Room(newId("r"), "Room ${rooms.size + 1}", 1))
    }

    fun deleteRoom(unitId: String, roomId: String): String? {
        if (Billing.occupied(state, unitId, roomId) > 0) return "Move tenants out of this room first"
        updateUnit(unitId) { u -> if (u.rooms.size <= 1) u else u.copy(rooms = u.rooms.filter { it.id != roomId }) }
        return null
    }

    fun copyLayoutToSameKind(unitId: String) = update { s ->
        val src = s.units.first { it.id == unitId }
        s.copy(units = s.units.map { u ->
            if (u.kind == src.kind && u.id != src.id) {
                u.copy(rooms = src.rooms.map { Room(newId("r"), it.name, it.beds) })
            } else u
        })
    }

    fun addUnit(kindKey: String) = update { s ->
        val n = s.units.count { it.kind == kindKey }
        val nu = newUnit(kindKey, n)
        val at = s.units.indexOfLast { it.kind == kindKey }
        val list = s.units.toMutableList().apply { if (at < 0) add(nu) else add(at + 1, nu) }
        s.copy(units = list, counts = s.counts + (kindKey to n + 1))
    }

    fun updateCharges(f: (com.bhada.app.data.Charges) -> com.bhada.app.data.Charges) =
        update { it.copy(charges = f(it.charges)) }

    fun finishOnboarding(withSample: Boolean) {
        update { s ->
            val name = s.propertyName.ifBlank { if (s.type == PropertyType.PG) "My PG" else "My property" }
            s.copy(propertyName = name, onboarded = true, tenants = emptyList())
        }
        if (withSample) seedSample()
        screen = Screen.Home
    }

    fun loadDemo() {
        state = AppState(
            type = PropertyType.PG,
            propertyName = "Sai Krupa PG, Kothrud",
            counts = mapOf("single" to 3, "b1" to 2, "b2" to 1)
        )
        syncUnits()
        // One kitchen with a single bed, to show room-wise beds
        state.units.filter { it.kind == "b1" }.getOrNull(1)?.let { u ->
            updateUnit(u.id) { it.copy(rooms = it.rooms.mapIndexed { i, r -> if (i == 2) r.copy(beds = 1) else r }) }
        }
        finishOnboarding(withSample = true)
    }

    private fun seedSample() = update { s ->
        var x = 11
        fun rnd(): Double { x = (x * 9301 + 49297) % 233280; return x / 233280.0 }
        val tenants = mutableListOf<Tenant>()
        var i = 0
        val units = s.units.map { u ->
            val prev = 1000 + (rnd() * 800).toInt()
            val curr = prev + ((30 + rnd() * 30) * max(1, Billing.unitBeds(u))).toInt()
            u.rooms.forEach { r ->
                val fill = kotlin.math.ceil(r.beds * (0.4 + rnd() * 0.5)).toInt()
                repeat(fill) {
                    if (i >= Catalog.SAMPLE_NAMES.size) return@repeat
                    val rent = Billing.defaultRent(s, u)
                    val dep = rent * s.charges.depositMonths
                    val park = if (rnd() > 0.6) (if (rnd() > 0.7) Parking.FOUR_WHEELER else Parking.TWO_WHEELER) else Parking.NONE
                    tenants += Tenant(
                        id = newId("t"), name = Catalog.SAMPLE_NAMES[i],
                        phone = "98" + (20000000 + (rnd() * 7e7).toInt()),
                        unitId = u.id, roomId = r.id, rent = rent, deposit = dep,
                        depositPaid = if (rnd() > 0.3) dep else rent,
                        meals = Meals(u.pg && rnd() > 0.3, u.pg && rnd() > 0.6, u.pg && rnd() > 0.2),
                        parking = park,
                        vehicleNo = if (park == Parking.NONE) "" else "MH12 ${if (park == Parking.FOUR_WHEELER) "KL" else "DX"} ${1200 + i * 37}",
                        kycVerified = rnd() > 0.3, paid = rnd() > 0.45, days = if (i == 3) 18 else 30
                    )
                    i++
                }
            }
            u.copy(prevReading = prev, currReading = curr)
        }
        s.copy(units = units, tenants = tenants)
    }

    // ---------------- Tenants ----------------

    fun updateTenant(id: String, f: (Tenant) -> Tenant) = update { s ->
        s.copy(tenants = s.tenants.map { if (it.id == id) f(it) else it })
    }

    fun addTenant(
        name: String, phone: String, unitId: String, roomId: String, rent: Int, deposit: Int,
        days: Int, meals: Meals, parking: Parking
    ): String {
        val t = Tenant(
            id = newId("t"), name = name.trim(), phone = phone, unitId = unitId, roomId = roomId,
            rent = rent, deposit = deposit, meals = meals, parking = parking, days = days.coerceIn(0, 30)
        )
        update { it.copy(tenants = it.tenants + t) }
        return t.id
    }

    fun moveOut(id: String) {
        update { s -> s.copy(tenants = s.tenants.filter { it.id != id }) }
        screen = Screen.Tenants
    }

    fun setReading(unitId: String, prev: Int? = null, curr: Int? = null) = updateUnit(unitId) {
        it.copy(prevReading = prev ?: it.prevReading, currReading = curr ?: it.currReading)
    }

    /** Close the month: everyone unpaid again, full month, meters carried forward. */
    fun startNewMonth() = update { s ->
        s.copy(
            tenants = s.tenants.map { it.copy(paid = false, payMode = "", days = 30) },
            units = s.units.map { it.copy(prevReading = max(it.prevReading, it.currReading), currReading = max(it.prevReading, it.currReading)) }
        )
    }

    fun firstFreeBed(): Pair<String, String>? {
        for (u in state.units) for (r in u.rooms) {
            if (r.beds > Billing.occupied(state, u.id, r.id)) return u.id to r.id
        }
        return null
    }

    fun resetAll() {
        store.clear()
        state = AppState()
        otp = ""
        screen = Screen.Phone
    }

    fun clampDays(d: Int) = min(30, max(0, d))
}
