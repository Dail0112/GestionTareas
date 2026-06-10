package ni.edu.uam.gestiondetarea

class GestorTareas {
    private val _tareas = mutableListOf<Tarea>()
    val tareas: List<Tarea> get() = _tareas

    private var ultimoId = 0

    fun agregarTarea(titulo: String, descripcion: String = ""): Boolean {
        if (titulo.isBlank()) return false
        ultimoId++
        _tareas.add(Tarea(id = ultimoId, titulo = titulo, descripcion = descripcion))
        return true
    }

    fun eliminarTarea(id: Int): Boolean {
        return _tareas.removeIf { it.id == id }
    }

    fun marcarComoCompletada(id: Int): Boolean {
        val indice = _tareas.indexOfFirst { it.id == id }
        if (indice != -1) {
            val tareaActual = _tareas[indice]
            _tareas[indice] = tareaActual.copy(estaCompletada = true)
            return true
        }
        return false
    }

    fun obtenerTareasPendientes(): List<Tarea> {
        return _tareas.filter { !it.estaCompletada }
    }

    fun contarTareasPendientes(): Int {
        return _tareas.count { !it.estaCompletada }
    }

    // --- Reto Adicional ---
    fun obtenerTareasCompletadas(): List<Tarea> {
        return _tareas.filter { it.estaCompletada }
    }

    fun obtenerTareasOrdenadasAlfabeticamente(): List<Tarea> {
        return _tareas.sortedBy { it.titulo.lowercase() }
    }

    fun calcularPorcentajeCompletadas(): Double {
        if (_tareas.isEmpty()) return 0.0
        val completadas = _tareas.count { it.estaCompletada }
        return (completadas.toDouble() / _tareas.size) * 100.0
    }
}