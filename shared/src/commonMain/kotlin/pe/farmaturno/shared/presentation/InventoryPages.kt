package pe.farmaturno.shared.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import pe.farmaturno.shared.domain.*

@Composable
internal fun InventoryPage(inventory: Inventory, today: LocalDate, onReceive: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var filterName by rememberSaveable { mutableStateOf("") }
    val soon = inventory.lots.count { it.status(today) == LotStatus.SOON }
    val expired = inventory.lots.count { it.status(today) == LotStatus.EXPIRED }
    val relevant = inventory.lots.filter { lot ->
        (filterName.isEmpty() || lot.status(today).name == filterName) &&
            (lot.product.contains(query.trim(), ignoreCase = true) || lot.code.contains(query.trim(), ignoreCase = true))
    }.sortedWith(compareBy<Lot>(
        { if (it.status(today) == LotStatus.DEPLETED) 2 else if (it.status(today) == LotStatus.EXPIRED) 1 else 0 },
        { it.expiry }, { it.code }
    ))

    Page {
        PageTitle("Inventario", "Controla el stock y los vencimientos por lote.")
        Surface(color = Pine, shape = PanelShape, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.DateRange, null, Modifier.size(16.dp), tint = Lime)
                    Text("Estado del inventario", fontSize = 13.sp, color = Lime, fontWeight = FontWeight.SemiBold)
                }
                Row(Modifier.fillMaxWidth()) {
                    Metric("Lotes", inventory.lots.size, Modifier.weight(1f))
                    Metric("Por vencer", soon, Modifier.weight(1f))
                    Metric("Vencidos", expired, Modifier.weight(1f))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Lotes registrados")
            Spacer(Modifier.weight(1f))
            FilledTonalButton(
                onClick = onReceive, contentPadding = PaddingValues(horizontal = 11.dp),
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = Lime, contentColor = Pine)
            ) {
                Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
                Text("Nuevo lote", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Buscar producto o lote", color = Muted, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = if (query.isEmpty()) null else ({
                IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "Limpiar búsqueda") }
            }),
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = PanelShape
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            val filters = listOf(null, LotStatus.SOON, LotStatus.EXPIRED, LotStatus.ACTIVE, LotStatus.DEPLETED)
            for (status in filters) {
                val value = status?.name.orEmpty()
                FilterChip(
                    selected = value == filterName, onClick = { filterName = value },
                    label = { Text(status?.label ?: "Todos") }
                )
            }
        }
        if (relevant.isEmpty()) Panel { Text("No hay lotes para esta búsqueda.", color = Muted) }
        relevant.forEach { LotCard(it, today) }
    }
}

@Composable
private fun Metric(label: String, count: Int, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(count.toString(), fontSize = 27.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold, color = White)
        Text(label, fontSize = 11.sp, color = Color(0xFFD9E5D9))
    }
}

@Composable
private fun LotCard(lot: Lot, today: LocalDate) {
    val status = lot.status(today)
    val colors = when (status) {
        LotStatus.SOON -> Color(0xFFFFE9BB) to Color(0xFF694608)
        LotStatus.EXPIRED -> Color(0xFFF9DFD9) to Danger
        LotStatus.ACTIVE -> Color(0xFFE5EFD8) to Pine
        LotStatus.DEPLETED -> Color(0xFFEEF0EA) to Muted
    }
    val icon = when (lot.category) {
        Category.PROTECTION -> Icons.Outlined.HealthAndSafety
        Category.CARE -> Icons.Outlined.Healing
        Category.SUPPLIES -> Icons.Outlined.Medication
    }
    Surface(shape = PanelShape, border = BorderStroke(1.dp, Line), color = White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Glyph(icon, Color(0xFFE9E9F4), Color(0xFF46446C))
                Column(Modifier.weight(1f)) {
                    Text(lot.product, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 18.sp)
                    Text("Lote ${lot.code}", fontSize = 12.sp, color = Muted)
                }
                Text("${lot.units} u.", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
            }
            Row(
                Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Vence ${lot.expiry.shortLabel()}", fontSize = 12.sp, color = Muted)
                Text(
                    status.label,
                    Modifier.background(colors.first, CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
                    color = colors.second, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
internal fun HistoryPage(inventory: Inventory) {
    Page {
        PageTitle("Historial", "Consulta las entradas y salidas guardadas.")
        if (inventory.history.isEmpty()) {
            Panel { Text("Los movimientos aparecerán aquí después de registrar una entrada o salida.", color = Muted) }
        }
        inventory.history.forEach { movement ->
            val outgoing = movement.type == MovementType.OUT
            val sign = if (outgoing) "−" else "+"
            val bg = if (outgoing) Color(0xFFFFE9BB) else Color(0xFFE5EFD8)
            val icon = if (outgoing) Icons.Outlined.Outbox else Icons.Outlined.MoveToInbox
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Glyph(icon, bg, Pine)
                    Column(Modifier.weight(1f)) {
                        Text(movement.product, fontWeight = FontWeight.Bold)
                        Text("${movement.type.label} · ${movement.date.shortLabel()}", fontSize = 12.sp, color = Muted)
                    }
                    Text("$sign${movement.units} u.", fontWeight = FontWeight.Bold, color = Pine)
                }
                HorizontalDivider(color = Line)
                movement.lines.forEach { allocation ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lote ${allocation.lotCode}", fontSize = 13.sp, color = Muted)
                        Text("$sign${allocation.units} u.", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
