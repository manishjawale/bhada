package com.bhada.app.data

/** What the owner rents out. Decides which unit kinds the setup offers. */
enum class PropertyType { PG, FLAT, SHOP, MIXED }

enum class Parking { NONE, TWO_WHEELER, FOUR_WHEELER }

/** One room inside a unit, with its own bed count (e.g. Hall = 3 beds). */
data class Room(
    val id: String,
    val name: String,
    val beds: Int
)

/**
 * A rentable unit: a single PG room, a 1/2/3 BHK, a flat, a shop...
 * Each unit has ONE electricity meter, shared by every tenant living in it.
 */
data class RentUnit(
    val id: String,
    val kind: String,
    val name: String,
    val label: String,
    val pg: Boolean,
    val fixed: Boolean,
    val prevReading: Int = 0,
    val currReading: Int = 0,
    val rooms: List<Room>
)

data class Meals(
    val breakfast: Boolean = false,
    val lunch: Boolean = false,
    val dinner: Boolean = false
)

data class Tenant(
    val id: String,
    val name: String,
    val phone: String,
    val unitId: String,
    val roomId: String,
    val rent: Int,
    val deposit: Int,
    val depositPaid: Int = 0,
    val meals: Meals = Meals(),
    val parking: Parking = Parking.NONE,
    val vehicleNo: String = "",
    val kycVerified: Boolean = false,
    val kycDocUri: String = "",
    val paid: Boolean = false,
    val payMode: String = "",
    /** Days stayed this month, used to pro-rate rent, food and electricity. */
    val days: Int = 30
)

/** Owner's default charges, set during onboarding and editable later. */
data class Charges(
    val rentPerBed: Int = 6500,
    val depositMonths: Int = 2,
    val dueDay: Int = 5,
    val breakfast: Int = 900,
    val lunch: Int = 1500,
    val dinner: Int = 1500,
    val parking2w: Int = 300,
    val parking4w: Int = 800,
    val ratePerUnit: Double = 10.0
)

data class AppState(
    val phone: String = "",
    val propertyName: String = "",
    val type: PropertyType? = null,
    val counts: Map<String, Int> = emptyMap(),
    val units: List<RentUnit> = emptyList(),
    val charges: Charges = Charges(),
    val tenants: List<Tenant> = emptyList(),
    val onboarded: Boolean = false
)
