
package com.example.casaxp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaActivity : AppCompatActivity() {

    private val tareas = mutableListOf<Tarea>()

    private lateinit var adaptador: TareaAdapter
    private lateinit var recyclerTareas: RecyclerView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_lista)

        if (auth.currentUser == null) {
            volverAlLogin()
            return
        }

        recyclerTareas = findViewById(R.id.recyclerTareas)

        recyclerTareas.layoutManager =
            LinearLayoutManager(this)

        adaptador = TareaAdapter(tareas) { tarea ->

            val intent = Intent(
                this,
                DetalleActivity::class.java
            )

            // ID del documento para eliminarlo después
            intent.putExtra("tareaId", tarea.id)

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

        cargarTareasFirestore()
    }

    private fun cargarTareasFirestore() {

        val usuario = auth.currentUser

        if (usuario == null) {
            volverAlLogin()
            return
        }

        db.collection("usuarios")
            .document(usuario.uid)
            .collection("tareas")
            .orderBy("nombre")
            .get()
            .addOnCompleteListener(this) { resultado ->

                if (resultado.isSuccessful) {

                    tareas.clear()

                    val documentos = resultado.result

                    if (documentos != null) {
                        for (documento in documentos) {

                            val nuevaTarea = Tarea(
                                id = documento.id,
                                nombre = documento.getString("nombre")
                                    ?: "",
                                integrante = documento.getString("integrante")
                                    ?: "",
                                vecesHecha = documento
                                    .getLong("vecesHecha")
                                    ?.toInt() ?: 0
                            )

                            tareas.add(nuevaTarea)
                        }
                    }

                    adaptador.notifyDataSetChanged()

                    Toast.makeText(
                        this,
                        "Tareas en Firestore: ${tareas.size}",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Error al cargar: " +
                                (resultado.exception?.localizedMessage
                                    ?: "Error desconocido"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun abrirAgregar(view: View) {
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
        auth.signOut()
        volverAlLogin()
    }

    private fun volverAlLogin() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
