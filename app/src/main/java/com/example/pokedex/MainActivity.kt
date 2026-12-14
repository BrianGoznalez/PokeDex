@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.pokedex

import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PokeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = PokeRepository(app)
    private var all by mutableStateOf(listOf<Pokemon>())
    private var typeIds by mutableStateOf<Set<Int>?>(null)
    var types by mutableStateOf(listOf<String>()); private set
    var type by mutableStateOf("todos"); private set
    var query by mutableStateOf("")
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var selected by mutableStateOf<Pair<Pokemon, Detail>?>(null)

    val visible get() = all.filter { p ->
        val q = query.trim()
        (q.isEmpty() || p.name.contains(q, true) || p.id.toString() == q) &&
                (typeIds?.contains(p.id) ?: true)
    }

    init { load(false) }

    private fun io(block: suspend () -> Unit) = viewModelScope.launch {
        loading = true
        error = null
        try { block() } catch (e: Exception) { error = "Sin conexión. Desliza hacia abajo para reintentar." }
        loading = false
    }

    fun load(force: Boolean) = io {
        all = withContext(Dispatchers.IO) { repo.pokemon(force) }
        types = withContext(Dispatchers.IO) { repo.types() }
    }

    fun filter(name: String) = io {
        val ids = if (name == "todos") null else withContext(Dispatchers.IO) { repo.idsOfType(name) }
        typeIds = ids
        type = name
    }

    fun open(p: Pokemon) = io {
        selected = p to withContext(Dispatchers.IO) { repo.detail(p.id) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark = isSystemInDarkTheme()
            val context = LocalContext.current
            // Material You: colores tomados del fondo de pantalla (Android 12+)
            val colors = when {
                Build.VERSION.SDK_INT >= 31 ->
                    if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                dark -> darkColorScheme()
                else -> lightColorScheme()
            }
            MaterialTheme(colorScheme = colors) { PokeScreen() }
        }
    }
}

@Composable
fun PokeScreen(vm: PokeViewModel = viewModel()) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val loader = remember { ImageLoader.Builder(context).respectCacheHeaders(false).build() }

    Scaffold(topBar = { TopAppBar(title = { Text("PokéDex") }) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = vm.query, onValueChange = { vm.query = it },
                label = { Text("Nombre o número") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            ExposedDropdownMenuBox(expanded, { expanded = it }) {
                OutlinedTextField(
                    value = vm.type, onValueChange = {}, readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded, { expanded = false }) {
                    (listOf("todos") + vm.types).forEach { t ->
                        DropdownMenuItem(text = { Text(t) }, onClick = { expanded = false; vm.filter(t) })
                    }
                }
            }
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PullToRefreshBox(vm.loading, { vm.load(true) }, Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    GridCells.Adaptive(150.dp), Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vm.visible, key = { it.id }) { p ->
                        ElevatedCard(onClick = { vm.open(p) }) {
                            Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(p.image, p.name, loader, Modifier.size(110.dp))
                                Text("#${p.id} ${p.name}", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    vm.selected?.let { (p, d) ->
        ModalBottomSheet(onDismissRequest = { vm.selected = null }) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(p.image, p.name, loader, Modifier.size(200.dp))
                Text("#${p.id} ${p.name}", style = MaterialTheme.typography.headlineMedium)
                Text("Tipo: ${d.types.joinToString(", ")}")
                Text("Altura: ${d.height} m, peso: ${d.weight} kg")
            }
        }
    }
}
