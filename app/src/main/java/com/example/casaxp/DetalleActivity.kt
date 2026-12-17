
package com.example.casaxp

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetalleActivity : AppCompatActivity() {

    private var tareaId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        // Recuperar los datos enviados desde ListaActivity
        tareaId = intent.getStringExtra("tareaId") ?: ""

        val nombre = intent.getStringExtra("nombreTarea")
            ?: "Sin nombre"

        val integrante = intent.getStringExtra("integranteTarea")
            ?: "Sin responsable"

        val vecesHecha = intent.getIntExtra(
            "vecesHecha",
            0
        )

        // Referencias de la interfaz
        val txtNombre = findViewById<TextView>(
            R.id.txtDetalleNombre
        )

        val txtIntegrante = findViewById<TextView>(
            R.id.txtDetalleIntegrante
        )

        val txtVeces = findViewById<TextView>(
            R.id.txtDetalleVeces
        )

        // Mostrar los datos de la tarea
        txtNombre.text = nombre

        txtIntegrante.text = "Responsable: $integrante"

        txtVeces.text = "Veces completada: $vecesHecha"
    }

    // Eliminar la tarea desde Firestore
    fun eliminarTarea(view: View) {

        val usuario = FirebaseAuth.getInstance().currentUser

        if (usuario == null) {
            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (tareaId.isBlank()) {
            Toast.makeText(
                this,
                "Error: tarea sin ID de Firestore",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Evitar múltiples solicitudes de eliminación
        view.isEnabled = false

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(usuario.uid)
            .collection("tareas")
            .document(tareaId)
            .delete()
            .addOnCompleteListener(this) { resultado ->

                if (resultado.isSuccessful) {

                    Toast.makeText(
                        this,
                        "Tarea eliminada correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    // Volver a la lista
                    finish()

                } else {

                    view.isEnabled = true

                    Toast.makeText(
                        this,
                        "Error al eliminar: " +
                                (resultado.exception?.localizedMessage
                                    ?: "Error desconocido"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    // Regresar sin eliminar
    fun volverLista(view: View) {
        finish()
    }
}
