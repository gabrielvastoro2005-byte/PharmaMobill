package pe.farmaturno.shared.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.datetime.LocalDate
import pe.farmaturno.shared.domain.*

internal val Navy = Color(0xFF153D73)
internal val Paper = Color(0xFFF3F7FC)
internal val White = Color(0xFFFFFFFF)
internal val Ink = Color(0xFF112C4C)
internal val Muted = Color(0xFF4B617A)
internal val Line = Color(0xFFD7E2EF)
internal val SkyBlue = Color(0xFFD4E7FF)
internal val Danger = Color(0xFF8D2924)
internal val PanelShape = RoundedCornerShape(18.dp)

private val theme = lightColorScheme(
    primary = Navy, onPrimary = White, primaryContainer = SkyBlue, onPrimaryContainer = Ink,
    secondary = Navy, onSecondary = White, secondaryContainer = SkyBlue,
    onSecondaryContainer = Ink, surfaceTint = Navy,
    background = Paper, onBackground = Ink, surface = White, onSurface = Ink,
    onSurfaceVariant = Muted, surfaceVariant = Color(0xFFEAF1FA), outline = Muted,
    outlineVariant = Line, error = Danger
)

private enum class Section(val label: String, val icon: ImageVector) {
    INVENTORY("Inventario", Icons.Outlined.Inventory2),
    DISPATCH("Salida", Icons.Outlined.Outbox),
    HISTORY("Historial", Icons.Outlined.History)
}

@Composable
fun FarmaTurno(repository: InventoryRepository) {
    val model: InventoryViewModel = viewModel { InventoryViewModel(repository) }
    var route by rememberSaveable { mutableStateOf(Section.INVENTORY.name) }
    var showReceive by rememberSaveable { mutableStateOf(false) }
    val section = Section.valueOf(route)
    val inventory = model.inventory

    MaterialTheme(colorScheme = theme) {
        Scaffold(
            containerColor = Paper,
            topBar = { BrandHeader() },
            bottomBar = {
                NavigationBar(containerColor = White, tonalElevation = 0.dp) {
                    Section.entries.forEach { item ->
                        NavigationBarItem(
                            selected = section == item && !showReceive,
                            onClick = { route = item.name; showReceive = false },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        ) { padding ->
            val today = localToday()
            Box(Modifier.padding(padding).imePadding().fillMaxSize()) {
                when {
                    inventory == null -> Page {
                        PageTitle("Inventario", "Vuelve a cargar tus datos locales.")
                        PrimaryButton("Reintentar", Icons.Outlined.Refresh) { model.reload() }
                    }
                    showReceive -> ReceivePage(model::add) {
                        route = Section.HISTORY.name
                        showReceive = false
                    }
                    section == Section.INVENTORY -> InventoryPage(inventory, today) { showReceive = true }
                    section == Section.DISPATCH -> DispatchPage(inventory, today, model::issue) {
                        route = Section.HISTORY.name
                    }
                    else -> HistoryPage(inventory)
                }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        Modifier.fillMaxWidth().background(Paper).statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).background(Navy, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Outlined.Add, null, modifier = Modifier.size(23.dp), tint = SkyBlue) }
        Spacer(Modifier.width(9.dp))
        Text("FarmaTurno", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.background(SkyBlue, CircleShape).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Outlined.Storage, null, Modifier.size(15.dp), tint = Navy)
            Text("Datos locales", color = Navy, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun Page(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
            content = content
        )
    }
}

@Composable
internal fun PageTitle(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(detail, color = Muted, fontSize = 14.sp, lineHeight = 19.sp)
    }
}

@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = White, border = BorderStroke(1.dp, Line), shape = PanelShape
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
internal fun PrimaryButton(
    label: String,
    icon: ImageVector,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 49.dp),
        shape = RoundedCornerShape(13.dp)
    ) {
        Icon(icon, null, Modifier.size(19.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun Glyph(icon: ImageVector, bg: Color, fg: Color) {
    Box(Modifier.size(37.dp).background(bg, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(20.dp), tint = fg)
    }
}

internal fun LocalDate.shortLabel(): String {
    val monthNames = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return "${day.toString().padStart(2, '0')} ${monthNames[month.ordinal]} ${year}"
}

@Composable
internal fun SectionTitle(text: String) {
    Text(text, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
}
