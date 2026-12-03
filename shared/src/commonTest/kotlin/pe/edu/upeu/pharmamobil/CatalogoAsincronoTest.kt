package pe.edu.upeu.pharmamobil

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import pe.edu.upeu.pharmamobil.domain.usecase.*
import kotlin.test.*

class CatalogoAsincronoTest {
    @Test
    fun consultaYFlujoConservanElOriginal() = runTest {
        val catalogo = catalogoSimulado()
        val original = catalogo.obtenerProductos()
        val emisiones = catalogo.observarProductos().toList()
        assertTrue(emisiones.first().isEmpty())
        assertEquals(original, emisiones[1])
        assertEquals(99, emisiones[2].first().stock)
        assertEquals(100, original.first().stock)
        println("suspend: ${original.size} productos; Flow: ${emisiones.map { it.firstOrNull()?.stock }}")
    }

    @Test
    fun flujoPublicaExitoYError() = runTest {
        val exito = catalogoSimulado().cargarProductos().toList()
        assertEquals(ResultadoCatalogo.Cargando, exito.first())
        assertIs<ResultadoCatalogo.Exito>(exito.last())
        val sinRed = CatalogoAsincrono { error("Sin conexión") }.cargarProductos().toList()
        assertEquals(listOf(ResultadoCatalogo.Cargando, ResultadoCatalogo.Error("Sin conexión")), sinRed)
        println("Éxito: ${exito.map { it::class.simpleName }}; error: $sinRed")
    }
}
