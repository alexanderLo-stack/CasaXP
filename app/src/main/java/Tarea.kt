
package com.example.casaxp

data class Tarea(
    val id: String = "",
    val nombre: String,
    val integrante: String,
    var vecesHecha: Int = 0
) {
    // Compatibilidad temporal con las tareas de la ES2
    constructor(
        nombreTarea: String,
        integranteTarea: String,
        contador: Int
    ) : this(
        id = "",
        nombre = nombreTarea,
        integrante = integranteTarea,
        vecesHecha = contador
    )
}
