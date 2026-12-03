package pe.farmaturno.shared

import androidx.compose.ui.window.ComposeUIViewController
import pe.farmaturno.shared.presentation.FarmaTurno
import pe.farmaturno.shared.data.SnapshotRepository
import pe.farmaturno.shared.data.TextStore
import platform.Foundation.NSUserDefaults

fun MainViewController() = ComposeUIViewController {
    val defaults = NSUserDefaults.standardUserDefaults
    val repository = androidx.compose.runtime.remember {
        SnapshotRepository(object : TextStore {
            override fun read(): String? = defaults.stringForKey("farmaturno.inventory_v1")
            override fun write(text: String) {
                defaults.setObject(text, forKey = "farmaturno.inventory_v1")
            }
        })
    }
    FarmaTurno(repository)
}
