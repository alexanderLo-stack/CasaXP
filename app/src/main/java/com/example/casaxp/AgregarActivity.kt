
package com.example.casaxp

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AgregarActivity : AppCompatActivity() {

    private lateinit var edtNombre: EditText
    private lateinit var edtDescripcion: EditText
    private lateinit var edtTiempo: EditText
    private lateinit var spinnerCategoria: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)

        edtNombre = findViewById(R.id.edtNombreTarea)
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
            edtNombre.error = "Ingresa el nombre de una tarea"
            edtNombre.requestFocus()
            return
        }

        val categoria = spinnerCategoria.selectedItem.toString()

        Toast.makeText(
            this,
            "Búsqueda: $nombre | Categoría: $categoria",
            Toast.LENGTH_LONG
        ).show()
    }

    fun guardarTarea(view: View) {
        val nombre = edtNombre.text.toString().trim()
        val descripcion = edtDescripcion.text.toString().trim()
        val tiempo = edtTiempo.text.toString().trim().toIntOrNull()

        if (nombre.isEmpty()) {
            edtNombre.error = "El nombre es obligatorio"
            edtNombre.requestFocus()
            return
        }

        if (descripcion.isEmpty()) {
            edtDescripcion.error = "Ingresa una descripción"
            edtDescripcion.requestFocus()
            return
        }

        if (tiempo == null || tiempo <= 0) {
            edtTiempo.error = "Ingresa un tiempo válido"
            edtTiempo.requestFocus()
            return
        }

        val categoria = spinnerCategoria.selectedItem.toString()

        val prioridad = when (
            findViewById<RadioGroup>(R.id.rgPrioridad)
                .checkedRadioButtonId
        ) {
            R.id.rbPrioridadBaja -> "Baja"
            R.id.rbPrioridadAlta -> "Alta"
            else -> "Media"
        }

        val guardado = AlmacenTareas.agregar(
            this,
            Tarea(
                nombre = nombre,
                integrante = "Yo",
                vecesHecha = 0
            )
        )

        if (guardado) {
            Toast.makeText(
                this,
                "Guardada: $nombre ($categoria, $prioridad)",
                Toast.LENGTH_LONG
            ).show()

            finish()
        } else {
            Toast.makeText(
                this,
                "Error: no se pudo guardar la tarea",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun volverLista(view: View) {
        finish()
    }
}
