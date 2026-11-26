package com.bhada.app.logic

import com.bhada.app.data.AppState
import com.bhada.app.data.Catalog
import com.bhada.app.data.Parking
import com.bhada.app.data.RentUnit
import com.bhada.app.data.Room
import com.bhada.app.data.Tenant
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class BillLine(val label: String, val amount: Double, val note: String = "")

object Billing {

    /** Indian digit grouping: 1,25,000 */
    fun inr(amount: Double): String {
        val n = amount.roundToLong()
        val digits = kotlin.math.abs(n).toString()
        val grouped = if (digits.length <= 3) digits else {
            val head = digits.dropLast(3)
            head.reversed().chunked(2).joinToString(",").reversed() + "," + digits.takeLast(3)
        }
        return (if (n < 0) "-₹" else "₹") + grouped
    }
    fun inr(amount: Int): String = inr(amount.toDouble())

    fun monthLabel(): String =
        YearMonth.now().format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))

    fun unit(s: AppState, id: String): RentUnit? = s.units.find { it.id == id }

    fun room(s: AppState, t: Tenant): Room? = unit(s, t.unitId)?.rooms?.find { it.id == t.roomId }

    fun tenantsIn(s: AppState, unitId: String): List<Tenant> = s.tenants.filter { it.unitId == unitId }

    fun occupied(s: AppState, unitId: String, roomId: String): Int =
        s.tenants.count { it.unitId == unitId && it.roomId == roomId }

    fun unitBeds(u: RentUnit): Int = u.rooms.sumOf { it.beds }

    fun totalBeds(s: AppState): Int = s.units.sumOf { unitBeds(it) }

    fun totalRooms(s: AppState): Int = s.units.sumOf { if (it.fixed) 0 else it.rooms.size }

    fun meterUnits(u: RentUnit): Int = max(0, u.currReading - u.prevReading)

    /** Unit's meter bill split among its tenants in proportion to days stayed. */
    fun electricity(s: AppState, t: Tenant): Double {
        val u = unit(s, t.unitId) ?: return 0.0
        val totalDays = tenantsIn(s, u.id).sumOf { it.days }
        if (totalDays == 0) return 0.0
        return meterUnits(u) * s.charges.ratePerUnit * t.days / totalDays
    }

    fun parkingAmount(s: AppState, t: Tenant): Int = when (t.parking) {
        Parking.TWO_WHEELER -> s.charges.parking2w
        Parking.FOUR_WHEELER -> s.charges.parking4w
        Parking.NONE -> 0
    }

    fun parkingLabel(p: Parking): String = when (p) {
        Parking.TWO_WHEELER -> "Two-wheeler"
        Parking.FOUR_WHEELER -> "Four-wheeler"
        Parking.NONE -> "No vehicle"
    }

    fun lines(s: AppState, t: Tenant): List<BillLine> {
        val c = s.charges
        val f = min(1.0, t.days / 30.0)
        val u = unit(s, t.unitId)
        val out = mutableListOf(
            BillLine("Rent", t.rent * f, if (f < 1.0) "${t.days} of 30 days" else "Full month")
        )
        if (u != null && u.pg) {
            if (t.meals.breakfast) out += BillLine("Breakfast", c.breakfast * f)
            if (t.meals.lunch) out += BillLine("Lunch", c.lunch * f)
            if (t.meals.dinner) out += BillLine("Dinner", c.dinner * f)
        }
        if (t.parking != Parking.NONE) {
            out += BillLine("Parking (${parkingLabel(t.parking)})", parkingAmount(s, t).toDouble(), t.vehicleNo)
        }
        if (u != null) {
            val rate = if (c.ratePerUnit % 1.0 == 0.0) c.ratePerUnit.toInt().toString() else c.ratePerUnit.toString()
            out += BillLine(
                "Electricity share",
                electricity(s, t),
                "${meterUnits(u)} units × ₹$rate for ${u.name}, split by days among ${tenantsIn(s, u.id).size}"
            )
        }
        return out
    }

    fun total(s: AppState, t: Tenant): Double = lines(s, t).sumOf { it.amount }

    fun where(s: AppState, t: Tenant): String {
        val u = unit(s, t.unitId) ?: return "—"
        return if (u.fixed) u.name else "${u.name} · ${room(s, t)?.name.orEmpty()}"
    }

    fun defaultRent(s: AppState, u: RentUnit): Int =
        if (u.pg) s.charges.rentPerBed else Catalog.DEFAULT_RENT[u.kind] ?: s.charges.rentPerBed

    fun billText(s: AppState, t: Tenant): String = buildString {
        appendLine("Namaskar ${t.name},")
        appendLine("Your ${monthLabel()} bill for ${where(s, t)}:")
        lines(s, t).forEach { appendLine("${it.label}: ${inr(it.amount)}") }
        appendLine("Total: ${inr(total(s, t))}")
        appendLine("Please pay by ${s.charges.dueDay}th via UPI or cash.")
        append("— ${s.propertyName}")
    }

    fun settlement(s: AppState, t: Tenant): Triple<Double, Double, Double> {
        val due = if (t.paid) 0.0 else total(s, t)
        val refund = max(0.0, t.depositPaid - due)
        val stillOwes = max(0.0, due - t.depositPaid)
        return Triple(due, refund, stillOwes)
    }
}
