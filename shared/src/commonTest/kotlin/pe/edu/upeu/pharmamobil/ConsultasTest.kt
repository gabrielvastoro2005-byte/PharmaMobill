package pe.edu.upeu.pharmamobil

import pe.edu.upeu.pharmamobil.domain.model.*
import kotlin.test.*

class ConsultasTest {
    @Test
    fun dominioCompartido() {
        val cliente = Cliente(1, "Ana", "ana@example.test", null)
        val original = Producto(1, "Paracetamol", 8.50, 100)
        val actualizado = original.copy(stock = 90)
        val catalogo = listOf(actualizado, Producto(2, "Loratadina", 10.0, 0))
        assertEquals("No registrado", cliente.telefonoVisible())
        assertEquals(100, original.stock)
        assertEquals(listOf(actualizado), catalogo.disponibles())
        assertEquals(listOf("Paracetamol", "Loratadina"), catalogo.nombres())
        assertEquals(actualizado, catalogo.buscarPorId(1))
        assertNull(catalogo.buscarPorId(3))
        assertEquals("Rechazado: Sin stock", EstadoPedido.Rechazado("Sin stock").descripcion())
        println("Teléfono: ${cliente.telefonoVisible()}; stock original: ${original.stock}; copia: ${actualizado.stock}")
        println("Disponibles: ${catalogo.disponibles().nombres()}; búsqueda inexistente: ${catalogo.buscarPorId(3)}")
    }
}
