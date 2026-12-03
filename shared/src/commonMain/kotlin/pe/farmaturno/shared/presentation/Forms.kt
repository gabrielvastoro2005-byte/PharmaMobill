package pe.farmaturno.shared.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDate
import pe.farmaturno.shared.domain.*

@Composable
internal fun ReceivePage(
    onSave: (String, Category, String, String, String) -> String?,
    onSaved: () -> Unit
) {
    var product by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.PROTECTION.name) }
    var lot by rememberSaveable { mutableStateOf("") }
    var units by rememberSaveable { mutableStateOf("") }
    var expiry by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Page {
        PageTitle("Registrar lote", "Agrega una entrada al inventario local.")
        Panel {
            FormField("Producto", product) { product = it; error = null }
            ChoiceField("Categoría", Category.valueOf(category).label, Category.entries.map { it.label }) { value ->
                category = Category.entries.first { it.label == value }.name
                error = null
            }
            FormField("Código de lote", lot) { lot = it; error = null }
            FormField("Unidades", units, KeyboardType.Number) { units = it; error = null }
            FormField("Vencimiento (AAAA-MM-DD)", expiry) { expiry = it; error = null }
        }
        FormError(error)
        PrimaryButton("Guardar entrada", Icons.Outlined.MoveToInbox) {
            error = onSave(product, Category.valueOf(category), lot, units, expiry)
            if (error == null) onSaved()
        }
    }
}

@Composable
internal fun DispatchPage(
    inventory: Inventory,
    today: LocalDate,
    onSave: (String, String) -> String?,
    onSaved: () -> Unit
) {
    val products = inventory.lots.filter { it.expiry >= today && it.units > 0 }.map { it.product }.distinct().sorted()
    var selected by rememberSaveable { mutableStateOf("") }
    var units by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val product = selected.takeIf { it in products }.orEmpty()
    val eligible = availableLots(inventory, product, today)
    val quantity = units.toIntOrNull()
    val preview = if (product.isNotEmpty() && quantity != null) {
        runCatching { planDispatch(inventory, product, quantity, today) }
    } else null

    Page {
        PageTitle("Registrar salida", "Usa primero el lote que vence antes.")
        if (products.isEmpty()) {
            Panel { Text("Registra un lote vigente para poder dar salida a unidades.", color = Muted) }
            return@Page
        }
        Panel {
            ChoiceField("Producto", product, products) { selected = it; error = null }
            FormField("Unidades", units, KeyboardType.Number) { units = it; error = null }
            if (product.isNotEmpty()) {
                Text("Disponible para salida: ${eligible.sumOf { it.units.toLong() }} u.", color = Muted, fontSize = 13.sp)
            }
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Glyph(Icons.Outlined.Schedule, SkyBlue, Navy)
                Column {
                    Text("Asignación FEFO", fontWeight = FontWeight.Bold)
                    Text("Por fecha de vencimiento", fontSize = 12.sp, color = Muted)
                }
            }
            val allocations = preview?.getOrNull()
            if (allocations == null) {
                Text(
                    preview?.exceptionOrNull()?.message ?: "Selecciona un producto e ingresa las unidades.",
                    fontSize = 13.sp, color = if (preview == null) Muted else Danger
                )
            } else {
                HorizontalDivider(color = Line)
                allocations.forEach { allocation ->
                    val lot = eligible.first { it.code == allocation.lotCode }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(lot.code, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Vence ${lot.expiry.shortLabel()}", color = Muted, fontSize = 12.sp)
                        }
                        Text("${allocation.units} u.", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        FormError(error)
        PrimaryButton("Confirmar salida", Icons.Outlined.Outbox, enabled = preview?.isSuccess == true) {
            error = onSave(product, units)
            if (error == null) onSaved()
        }
    }
}

@Composable
private fun FormField(label: String, value: String, keyboard: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = Modifier.fillMaxWidth(), shape = PanelShape
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceField(label: String, value: String, choices: List<String>, onChoice: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = value, onValueChange = {}, readOnly = true, singleLine = true,
            label = { Text(label) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            shape = PanelShape
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(text = { Text(choice) }, onClick = { onChoice(choice); expanded = false })
            }
        }
    }
}

@Composable
private fun FormError(error: String?) {
    if (error != null) Text(error, color = Danger, fontSize = 14.sp)
}
