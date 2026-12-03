package pe.edu.upeu.pharmamobil.domain.model

fun Cliente.telefonoVisible(): String = telefono ?: "No registrado"

fun List<Producto>.disponibles(): List<Producto> = filter { it.stock > 0 }

fun List<Producto>.nombres(): List<String> = map { it.nombre }

fun List<Producto>.buscarPorId(id: Long): Producto? = find { it.id == id }

fun EstadoPedido.descripcion(): String = when (this) {
    EstadoPedido.Pendiente -> "Pendiente"
    EstadoPedido.Procesando -> "Procesando"
    EstadoPedido.Entregado -> "Entregado"
    is EstadoPedido.Rechazado -> "Rechazado: $motivo"
}
