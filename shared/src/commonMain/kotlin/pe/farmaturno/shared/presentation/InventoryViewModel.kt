package pe.farmaturno.shared.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import pe.farmaturno.shared.domain.Category
import pe.farmaturno.shared.domain.Inventory
import pe.farmaturno.shared.domain.InventoryError
import pe.farmaturno.shared.domain.InventoryRepository
import pe.farmaturno.shared.domain.Lot
import pe.farmaturno.shared.domain.dispatch
import pe.farmaturno.shared.domain.receive

internal fun localToday(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

internal class InventoryViewModel(private val repository: InventoryRepository) : ViewModel() {
    var inventory: Inventory? by mutableStateOf(load())
        private set

    fun reload() { inventory = load() }

    fun add(product: String, category: Category, code: String, quantity: String, date: String): String? =
        save {
            val units = quantity.toIntOrNull() ?: throw InventoryError("Ingresa un número entero de unidades.")
            val expiry = try {
                LocalDate.parse(date.trim())
            } catch (_: IllegalArgumentException) {
                throw InventoryError("Ingresa una fecha válida en formato AAAA-MM-DD.")
            }
            receive(it, Lot(product, category, code, units, expiry), localToday())
        }

    fun issue(product: String, quantity: String): String? = save {
        val units = quantity.toIntOrNull() ?: throw InventoryError("Ingresa un número entero de unidades.")
        dispatch(it, product, units, localToday())
    }

    private fun load(): Inventory? = runCatching { repository.load(localToday()) }.getOrNull()

    private fun save(transform: (Inventory) -> Inventory): String? {
        val current = inventory ?: return "El inventario sigue sin estar disponible."
        return try {
            val next = transform(current)
            repository.save(next)
            inventory = next
            null
        } catch (error: InventoryError) {
            error.message
        } catch (_: Exception) {
            "No se pudo guardar el movimiento. Vuelve a intentarlo."
        }
    }
}
