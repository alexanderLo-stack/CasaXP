
package com.example.casaxp

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AgregarActivity : AppCompatActivity() {

    private lateinit var edtNombre: EditText
    private lateinit var edtIntegrante: EditText
    private lateinit var edtDescripcion: EditText
    private lateinit var edtTiempo: EditText
    private lateinit var spinnerCategoria: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        edtNombre = findViewById(R.id.edtNombreTarea)
        edtIntegrante = findViewById(R.id.edtIntegranteTarea)
        edtDescripcion = findViewById(R.id.edtDescripcionTarea)
        edtTiempo = findViewById(R.id.edtTiempoObjetivo)
        spinnerCategoria = findViewById(R.id.spnCategoriaTarea)

        val categorias = listOf(
            "Limpieza",
            "Cocina",
            "Orden",
            "Mantenimiento",
            "Otro"
        )

        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categorias
        )

        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerCategoria.adapter = adaptador
    }

    fun buscarTarea(view: View) {
        val nombre = edtNombre.text.toString().trim()

        if (nombre.isEmpty()) {
            edtNombre.error = "Ingresa el nombre"
            edtNombre.requestFocus()
            return
        }

        Toast.makeText(
            this,
            "Búsqueda: $nombre | Categoría: " +
                    spinnerCategoria.selectedItem.toString(),
            Toast.LENGTH_LONG
        ).show()
    }

    fun guardarTarea(view: View) {

        val nombre = edtNombre.text.toString().trim()
        val integrante = edtIntegrante.text.toString().trim()
        val descripcion = edtDescripcion.text.toString().trim()
        val tiempo = edtTiempo.text.toString().trim().toIntOrNull()

        if (nombre.isEmpty()) {
            edtNombre.error = "Ingresa el nombre"
            edtNombre.requestFocus()
            return
        }

        if (integrante.isEmpty()) {
            edtIntegrante.error = "Ingresa el integrante"
            edtIntegrante.requestFocus()
            return
        }

        if (descripcion.isEmpty()) {
            edtDescripcion.error = "Ingresa la descripción"
            edtDescripcion.requestFocus()
            return
        }

        if (tiempo == null || tiempo <= 0) {
            edtTiempo.error = "Ingresa minutos válidos"
            edtTiempo.requestFocus()
            return
        }

        val usuario = FirebaseAuth.getInstance().currentUser

        if (usuario == null) {
            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val datos = hashMapOf(
            "nombre" to nombre,
            "integrante" to integrante,
            "vecesHecha" to 0L
        )

        view.isEnabled = false

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(usuario.uid)
            .collection("tareas")
            .add(datos)
            .addOnCompleteListener(this) { resultado ->

                view.isEnabled = true

                if (resultado.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Tarea guardada en Firestore",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Error: " +
                                (resultado.exception?.localizedMessage
                                    ?: "No se pudo guardar"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    fun volverLista(view: View) {
        finish()
    }
}
