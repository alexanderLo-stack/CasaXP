
package com.example.casaxp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ListaActivity : AppCompatActivity() {

    private val tareas = mutableListOf<Tarea>()

    private lateinit var adaptador: TareaAdapter
    private lateinit var recyclerTareas: RecyclerView

    private var esperandoNuevaTarea = false
    private var cantidadAntesDeAgregar = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)

        if (FirebaseAuth.getInstance().currentUser == null) {
            volverAlLogin()
            return
        }

        recyclerTareas = findViewById(R.id.recyclerTareas)

        recyclerTareas.layoutManager = LinearLayoutManager(this)

        adaptador = TareaAdapter(tareas) { tarea ->
            val intent = Intent(this, DetalleActivity::class.java)

            intent.putExtra("nombreTarea", tarea.nombre)
            intent.putExtra("integranteTarea", tarea.integrante)
            intent.putExtra("vecesHecha", tarea.vecesHecha)

            startActivity(intent)
        }

        recyclerTareas.adapter = adaptador
    }

    override fun onResume() {
        super.onResume()

        if (!::adaptador.isInitialized) return
        if (FirebaseAuth.getInstance().currentUser == null) return

        // Recuperar las tareas persistidas
        val guardadas = AlmacenTareas.cargar(this)

        tareas.clear()
        tareas.addAll(guardadas)

        adaptador.notifyDataSetChanged()

        // Mostrar la última tarea al regresar de AgregarActivity
        if (
            esperandoNuevaTarea &&
            tareas.size > cantidadAntesDeAgregar
        ) {
            recyclerTareas.post {
                recyclerTareas.scrollToPosition(tareas.lastIndex)
            }
        }

        esperandoNuevaTarea = false

        Toast.makeText(
            this,
            "Tareas disponibles: ${adaptador.itemCount}",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onPause() {
        if (
            ::adaptador.isInitialized &&
            FirebaseAuth.getInstance().currentUser != null
        ) {
            // Persistir las modificaciones del contador +1
            AlmacenTareas.guardar(this, tareas)
        }

        super.onPause()
    }

    fun abrirAgregar(view: View) {
        cantidadAntesDeAgregar = tareas.size
        esperandoNuevaTarea = true

        startActivity(
            Intent(this, AgregarActivity::class.java)
        )
    }

    fun abrirIA(view: View) {
        startActivity(
            Intent(this, IAActivity::class.java)
        )
    }

    fun cerrarSesion(view: View) {
        AlmacenTareas.guardar(this, tareas)

        FirebaseAuth.getInstance().signOut()

        volverAlLogin()
    }

    private fun volverAlLogin() {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
