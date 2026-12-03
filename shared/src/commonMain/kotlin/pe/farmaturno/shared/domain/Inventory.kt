package pe.farmaturno.shared.domain

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable

@Serializable
enum class Category(val label: String) {
    PROTECTION("Protección"), CARE("Curación"), SUPPLIES("Insumos")
}

@Serializable
data class Lot(
    val product: String,
    val category: Category,
    val code: String,
    val units: Int,
    val expiry: LocalDate
) {
    fun status(today: LocalDate): LotStatus = when {
        units == 0 -> LotStatus.DEPLETED
        expiry < today -> LotStatus.EXPIRED
        expiry <= today.plus(DatePeriod(days = 30)) -> LotStatus.SOON
        else -> LotStatus.ACTIVE
    }
}

enum class LotStatus(val label: String) {
    ACTIVE("Vigente"), SOON("Por vencer"), EXPIRED("Vencido"), DEPLETED("Agotado")
}

@Serializable
data class Allocation(val lotCode: String, val units: Int)

@Serializable
enum class MovementType(val label: String) {
    IN("Entrada"), OUT("Salida")
}

@Serializable
data class Movement(
    val type: MovementType,
    val product: String,
    val date: LocalDate,
    val lines: List<Allocation>
) {
    val units: Int get() = lines.sumOf { it.units }
}

@Serializable
data class Inventory(val lots: List<Lot>, val history: List<Movement> = emptyList())

interface InventoryRepository {
    fun load(today: LocalDate): Inventory
    fun save(inventory: Inventory)
}

class InventoryError(message: String) : IllegalArgumentException(message)

private val expiryOrder = compareBy<Lot>({ it.expiry }, { it.code })

fun availableLots(inventory: Inventory, product: String, today: LocalDate): List<Lot> =
    inventory.lots.filter {
        it.product.equals(product.trim(), ignoreCase = true) && it.units > 0 && it.expiry >= today
    }.sortedWith(expiryOrder)

fun planDispatch(inventory: Inventory, product: String, units: Int, today: LocalDate): List<Allocation> {
    if (units !in 1..10_000) throw InventoryError("Ingresa entre 1 y 10 000 unidades.")
    val eligible = availableLots(inventory, product, today)
    if (eligible.sumOf { it.units.toLong() } < units) {
        throw InventoryError("El stock vigente no alcanza para esa cantidad.")
    }
    var remaining = units
    return buildList {
        for (lot in eligible) {
            if (remaining == 0) break
            val used = minOf(remaining, lot.units)
            add(Allocation(lot.code, used))
            remaining -= used
        }
    }
}

fun dispatch(inventory: Inventory, product: String, units: Int, today: LocalDate): Inventory {
    val plan = planDispatch(inventory, product, units, today)
    val byLot = plan.associate { it.lotCode to it.units }
    val name = inventory.lots.first { it.code == plan.first().lotCode }.product
    val movement = Movement(MovementType.OUT, name, today, plan)
    return Inventory(
        inventory.lots.map { it.copy(units = it.units - (byLot[it.code] ?: 0)) },
        listOf(movement) + inventory.history
    )
}

fun receive(inventory: Inventory, lot: Lot, today: LocalDate): Inventory {
    val product = lot.product.trim().replace(Regex("\\s+"), " ")
    val code = lot.code.trim().uppercase()
    if (product.length !in 3..55) throw InventoryError("El producto debe tener de 3 a 55 caracteres.")
    if (!code.matches(Regex("[A-Z0-9][A-Z0-9-]{2,15}"))) {
        throw InventoryError("Usa de 3 a 16 letras, números o guiones para el lote.")
    }
    if (inventory.lots.any { it.code == code }) throw InventoryError("El código de lote ya existe.")
    if (lot.units !in 1..10_000) throw InventoryError("Ingresa entre 1 y 10 000 unidades.")
    if (lot.expiry < today) throw InventoryError("El vencimiento debe ser hoy o posterior.")
    val existing = inventory.lots.firstOrNull { it.product.equals(product, ignoreCase = true) }
    if (existing != null && existing.category != lot.category) {
        throw InventoryError("El producto ya pertenece a la categoría ${existing.category.label}.")
    }
    val normalized = lot.copy(product = existing?.product ?: product, code = code)
    return Inventory(
        inventory.lots + normalized,
        listOf(Movement(MovementType.IN, normalized.product, today, listOf(Allocation(code, lot.units)))) +
            inventory.history
    )
}

fun demoInventory(today: LocalDate): Inventory = Inventory(
    listOf(
        Lot("Guantes de nitrilo", Category.PROTECTION, "GN-042", 12, today.plus(DatePeriod(days = 11))),
        Lot("Guantes de nitrilo", Category.PROTECTION, "GN-061", 36, today.plus(DatePeriod(days = 81))),
        Lot("Gasas estériles", Category.CARE, "GE-018", 8, today.plus(DatePeriod(days = 23))),
        Lot("Mascarillas de barrera", Category.PROTECTION, "MB-093", 16, today.plus(DatePeriod(days = -5))),
        Lot("Vasos dosificadores", Category.SUPPLIES, "VD-105", 60, today.plus(DatePeriod(days = 126)))
    )
)
