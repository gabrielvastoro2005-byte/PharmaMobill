package pe.farmaturno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import pe.farmaturno.shared.presentation.FarmaTurno
import pe.farmaturno.shared.data.SnapshotRepository
import pe.farmaturno.shared.data.TextStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(0, 0),
            navigationBarStyle = SystemBarStyle.light(0, 0)
        )
        val preferences = getSharedPreferences("farmaturno", MODE_PRIVATE)
        val repository = SnapshotRepository(object : TextStore {
            override fun read(): String? = preferences.getString("inventory_v1", null)
            override fun write(text: String) {
                check(preferences.edit().putString("inventory_v1", text).commit()) {
                    "No se pudo guardar el inventario."
                }
            }
        })
        setContent { FarmaTurno(repository) }
    }
}
