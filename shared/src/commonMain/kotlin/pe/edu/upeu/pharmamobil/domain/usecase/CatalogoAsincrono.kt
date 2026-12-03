package pe.edu.upeu.pharmamobil.domain.usecase

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import pe.edu.upeu.pharmamobil.domain.model.Producto

sealed interface ResultadoCatalogo {
    data object Cargando : ResultadoCatalogo
    data class Exito(val productos: List<Producto>) : ResultadoCatalogo
    data class Error(val mensaje: String) : ResultadoCatalogo
}

class CatalogoAsincrono(private val fuente: suspend () -> List<Producto>) {
    suspend fun obtenerProductos(): List<Producto> = fuente().toList()

    fun observarProductos(): Flow<List<Producto>> = flow {
        emit(emptyList())
        val productos = obtenerProductos()
        emit(productos)
        delay(300)
        emit(productos.mapIndexed { index, producto ->
            if (index == 0) producto.copy(stock = (producto.stock - 1).coerceAtLeast(0)) else producto
        })
    }

    fun cargarProductos(): Flow<ResultadoCatalogo> = flow<ResultadoCatalogo> {
        emit(ResultadoCatalogo.Cargando)
        emit(ResultadoCatalogo.Exito(obtenerProductos()))
    }.catch { error ->
        emit(ResultadoCatalogo.Error(error.message ?: "No se pudo cargar el catálogo"))
    }
}

fun catalogoSimulado() = CatalogoAsincrono {
    delay(1000)
    listOf(
        Producto(1, "Paracetamol", 8.50, 100),
        Producto(2, "Ibuprofeno", 12.00, 50),
        Producto(3, "Amoxicilina", 18.50, 20)
    )
}
