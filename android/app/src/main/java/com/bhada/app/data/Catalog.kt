package com.bhada.app.data

import kotlin.math.ceil

data class UnitKind(
    val key: String,
    val label: String,
    val tag: String,
    val pg: Boolean = false,
    val fixed: Boolean = false
)

data class TypeInfo(val type: PropertyType, val title: String, val desc: String)

data class Tier(val name: String, val maxBeds: Int, val monthly: Int?, val desc: String)

object Catalog {

    val TYPES = listOf(
        TypeInfo(PropertyType.PG, "PG / Hostel", "Beds, meals, shared electricity"),
        TypeInfo(PropertyType.FLAT, "Flats / Rooms on rent", "1 RK to 3 BHK, families or groups"),
        TypeInfo(PropertyType.SHOP, "Shops / Commercial", "Shops, offices, godowns"),
        TypeInfo(PropertyType.MIXED, "Mixed building", "PG beds + flats + shops together")
    )

    private val PG_KINDS = listOf(
        UnitKind("single", "Single room", "R", pg = true),
        UnitKind("b1", "1 BHK", "1BHK", pg = true),
        UnitKind("b2", "2 BHK", "2BHK", pg = true),
        UnitKind("b3", "3 BHK", "3BHK", pg = true)
    )
    private val FLAT_KINDS = listOf(
        UnitKind("rk", "1 RK flat", "RK", fixed = true),
        UnitKind("f1", "1 BHK flat", "F1", fixed = true),
        UnitKind("f2", "2 BHK flat", "F2", fixed = true),
        UnitKind("f3", "3 BHK flat", "F3", fixed = true)
    )
    private val SHOP_KINDS = listOf(
        UnitKind("shop", "Shop", "S", fixed = true),
        UnitKind("office", "Office", "O", fixed = true),
        UnitKind("godown", "Godown", "G", fixed = true)
    )
    private val ALL = PG_KINDS + FLAT_KINDS + SHOP_KINDS

    fun kinds(type: PropertyType?): List<UnitKind> = when (type) {
        PropertyType.FLAT -> FLAT_KINDS
        PropertyType.SHOP -> SHOP_KINDS
        PropertyType.MIXED -> ALL
        else -> PG_KINDS
    }

    fun kind(key: String): UnitKind = ALL.first { it.key == key }

    /** Default rooms (name to beds) created for each PG unit. Owner edits every room. */
    val DEFAULT_ROOMS: Map<String, List<Pair<String, Int>>> = mapOf(
        "single" to listOf("Room" to 1),
        "b1" to listOf("Bedroom" to 3, "Hall" to 3, "Kitchen" to 2),
        "b2" to listOf("Bedroom 1" to 3, "Bedroom 2" to 3, "Hall" to 3, "Kitchen" to 2),
        "b3" to listOf("Bedroom 1" to 3, "Bedroom 2" to 3, "Bedroom 3" to 3, "Hall" to 3, "Kitchen" to 2)
    )

    val DEFAULT_RENT: Map<String, Int> = mapOf(
        "rk" to 7000, "f1" to 12000, "f2" to 18000, "f3" to 25000,
        "shop" to 15000, "office" to 20000, "godown" to 12000
    )

    /** Pricing is capped only on beds (flats/shops count as 1 each). */
    val TIERS = listOf(
        Tier("Free", 50, 0, "Up to 50 beds · every feature"),
        Tier("Growth", 150, 399, "51 to 150 beds"),
        Tier("Pro", 400, 899, "151 to 400 beds · many properties"),
        Tier("Scale", Int.MAX_VALUE, null, "400+ beds · ₹2.5 per bed")
    )

    fun tierFor(beds: Int): Tier = TIERS.first { beds <= it.maxBeds }

    fun planCost(beds: Int): Int = tierFor(beds).monthly ?: ceil(beds * 2.5).toInt()

    val SAMPLE_NAMES = listOf(
        "Aarav Patil", "Sneha Kulkarni", "Rohit Jadhav", "Priya Deshmukh", "Omkar Shinde",
        "Neha Joshi", "Vikas More", "Pooja Pawar", "Sagar Gaikwad", "Anjali Bhosale",
        "Kunal Chavan", "Rutuja Mane", "Tejas Kale", "Shruti Wagh", "Akash Salunkhe",
        "Mayuri Thorat", "Nikhil Sawant", "Aditi Pande", "Pratik Ghule", "Komal Bhagat"
    )
}
