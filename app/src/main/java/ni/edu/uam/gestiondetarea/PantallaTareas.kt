package ni.edu.uam.gestiondetarea

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaTareas(gestor: GestorTareas = remember { GestorTareas() }) {
    // Estados de UI mutables para forzar la recomposición en Compose
    var listaTareasState by remember { mutableStateOf(gestor.tareas.toList()) }
    var textoTitulo by remember { mutableStateOf("") }

    // Estado de filtro: 0 = Todas, 1 = Pendientes, 2 = Completadas, 3 = Ordenadas
    var filtroActivo by remember { mutableStateOf(0) }

    val tareasFiltradas = when (filtroActivo) {
        1 -> gestor.obtenerTareasPendientes()
        2 -> gestor.obtenerTareasCompletadas()
        3 -> gestor.obtenerTareasOrdenadasAlfabeticamente()
        else -> listaTareasState
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gestor de Tareas") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Entrada de texto y botón de agregar
            OutlinedTextField(
                value = textoTitulo,
                onValueChange = { textoTitulo = it },
                label = { Text("Nueva tarea") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("CampoEntradaTarea")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (gestor.agregarTarea(textoTitulo)) {
                        listaTareasState = gestor.tareas.toList()
                        textoTitulo = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("BotonAgregarTarea")
            ) {
                Text("Agregar Tarea")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Indicadores de Estadísticas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pendientes: ${gestor.contarTareasPendientes()}",
                    modifier = Modifier.testTag("TextoContadorPendientes")
                )
                Text(
                    text = "Progreso: ${String.format("%.0f", gestor.calcularPorcentajeCompletadas())}%",
                    modifier = Modifier.testTag("TextoPorcentajeProgreso")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fila de Filtros (Reto Adicional)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(onClick = { filtroActivo = 0 }, modifier = Modifier.weight(1f)) { Text("Todas") }
                Button(onClick = { filtroActivo = 1 }, modifier = Modifier.weight(1f)) { Text("Pend") }
                Button(onClick = { filtroActivo = 2 }, modifier = Modifier.weight(1f)) { Text("Compl") }
                Button(onClick = { filtroActivo = 3 }, modifier = Modifier.weight(1f)) { Text("A-Z") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Listado de tareas
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("ListaDeTareas"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tareasFiltradas, key = { it.id }) { tarea ->
                    ItemTarea(
                        tarea = tarea,
                        onCompletar = {
                            gestor.marcarComoCompletada(tarea.id)
                            listaTareasState = gestor.tareas.toList()
                        },
                        onEliminar = {
                            gestor.eliminarTarea(tarea.id)
                            listaTareasState = gestor.tareas.toList()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemTarea(
    tarea: Tarea,
    onCompletar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("TarjetaTarea_${tarea.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (tarea.estaCompletada) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tarea.titulo, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if (tarea.estaCompletada) "Estado: Completada" else "Estado: Pendiente",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row {
                if (!tarea.estaCompletada) {
                    Button(onClick = onCompletar, modifier = Modifier.testTag("BotonCompletar_${tarea.id}")) {
                        Text("✓")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Button(onClick = onEliminar, modifier = Modifier.testTag("BotonEliminar_${tarea.id}")) {
                    Text("X")
                }
            }
        }
    }
}