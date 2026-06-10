package ni.edu.uam.gestiondetarea

data class Tarea(
    val id: Int,
    val titulo: String,
    val descripcion: String = "",
    val estaCompletada: Boolean = false
)