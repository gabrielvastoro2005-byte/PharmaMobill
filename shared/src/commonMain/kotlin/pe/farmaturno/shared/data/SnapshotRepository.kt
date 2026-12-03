package pe.farmaturno.shared.data

import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import pe.farmaturno.shared.domain.Inventory
import pe.farmaturno.shared.domain.InventoryRepository
import pe.farmaturno.shared.domain.demoInventory

interface TextStore {
    fun read(): String?
    fun write(text: String)
}

class SnapshotRepository(private val store: TextStore) : InventoryRepository {
    private val json = Json { ignoreUnknownKeys = true }

    override fun load(today: LocalDate): Inventory {
        val saved = store.read()
        if (saved != null) return json.decodeFromString<Inventory>(saved)
        return demoInventory(today).also(::save)
    }

    override fun save(inventory: Inventory) {
        store.write(json.encodeToString(inventory))
    }
}
