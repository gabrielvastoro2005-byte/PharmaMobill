package pe.farmaturno.shared

import kotlinx.datetime.LocalDate
import pe.farmaturno.shared.data.SnapshotRepository
import pe.farmaturno.shared.data.TextStore
import pe.farmaturno.shared.domain.*
import kotlin.test.*

class InventoryTest {
    private val today = LocalDate(2026, 12, 3)
    private val sample = demoInventory(today)

    @Test
    fun dispatchUsesBothLotsInExpiryOrderAndRecordsOneMovement() {
        val updated = dispatch(sample, "Guantes de nitrilo", 15, today)
        assertEquals(listOf(Allocation("GN-042", 12), Allocation("GN-061", 3)), updated.history.single().lines)
        assertEquals(listOf(0, 33), updated.lots.take(2).map { it.units })
        assertEquals(MovementType.OUT, updated.history.single().type)
        assertEquals(12, sample.lots.first().units)
    }

    @Test
    fun dispatchRejectsExpiredStockAndInsufficientValidStock() {
        assertFailsWith<InventoryError> { dispatch(sample, "Mascarillas de barrera", 1, today) }
        assertFailsWith<InventoryError> { dispatch(sample, "Guantes de nitrilo", 49, today) }
        assertTrue(sample.history.isEmpty())
    }

    @Test
    fun dispatchAcceptsStockExpiringTodayAndBreaksTiesByCode() {
        val available = Inventory(listOf(
            Lot("Gasas", Category.CARE, "GE-9", 8, today),
            Lot("Gasas", Category.CARE, "GE-1", 2, today)
        ))
        assertEquals(listOf(Allocation("GE-1", 2), Allocation("GE-9", 1)), planDispatch(available, "Gasas", 3, today))
    }

    @Test
    fun receiptNormalizesInputAndRejectsRepeatedLotCodes() {
        val stock = receive(sample, Lot("  Guantes   de nitrilo  ", Category.PROTECTION, " gn-801 ", 20, today), today)
        assertEquals("Guantes de nitrilo", stock.lots.last().product)
        assertEquals("GN-801", stock.lots.last().code)
        assertEquals(MovementType.IN, stock.history.single().type)
        assertFailsWith<InventoryError> { receive(stock, stock.lots.last(), today) }
    }

    @Test
    fun snapshotReopensWithTheSameStockAndMovement() {
        val store = object : TextStore {
            private var value: String? = null
            override fun read() = value
            override fun write(text: String) { value = text }
        }
        val first = SnapshotRepository(store)
        val expected = dispatch(first.load(today), "Guantes de nitrilo", 15, today)
        first.save(expected)
        assertEquals(expected, SnapshotRepository(store).load(LocalDate(2026, 12, 4)))
    }
}
