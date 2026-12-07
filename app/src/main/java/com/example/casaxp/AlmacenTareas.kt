
package com.example.casaxp

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

object AlmacenTareas {


    private const val PREFERENCIAS = "casaxp_tareas"

    private fun claveUsuario(): String {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "local"
        return "lista_$uid"
    }

    fun cargar(context: Context): MutableList<Tarea> {
        val preferencias = context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        )

        val clave = claveUsuario()

        if (!preferencias.contains(clave)) {
            val iniciales = mutableListOf(
                Tarea("Lavar los platos", "Benjamín", 0),
                Tarea("Barrer la casa", "Felipe", 0),
                Tarea("Limpiar el baño", "Benjamín", 0),
                Tarea("Sacar la basura", "Felipe", 0),
                Tarea("Ordenar la habitación", "Benjamín", 0)
            )

            guardar(context, iniciales)
            return iniciales
        }

        val texto = preferencias.getString(clave, "[]") ?: "[]"
        val tareas = mutableListOf<Tarea>()

        try {
            val arreglo = JSONArray(texto)

            for (i in 0 until arreglo.length()) {
                val objeto = arreglo.getJSONObject(i)

                tareas.add(
                    Tarea(
                        nombre = objeto.optString("nombre"),
                        integrante = objeto.optString("integrante"),
                        vecesHecha = objeto.optInt("vecesHecha", 0)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return tareas
    }

    fun guardar(
        context: Context,
        tareas: List<Tarea>
    ): Boolean {

        val arreglo = JSONArray()

        for (tarea in tareas) {
            val objeto = JSONObject()

            objeto.put("nombre", tarea.nombre)
            objeto.put("integrante", tarea.integrante)
            objeto.put("vecesHecha", tarea.vecesHecha)

            arreglo.put(objeto)
        }

        return context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(claveUsuario(), arreglo.toString())
            .commit()
    }

    fun agregar(
        context: Context,
        nuevaTarea: Tarea
    ): Boolean {

        val tareas = cargar(context)
        tareas.add(nuevaTarea)

        return guardar(context, tareas)
    }
}
