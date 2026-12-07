
package com.example.casaxp

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detalle)

        // Recibir datos enviados desde ListaActivity
        val nombre = intent.getStringExtra("nombreTarea")
            ?: "Sin tarea seleccionada"

        val integrante = intent.getStringExtra("integranteTarea")
            ?: "Sin responsable"

        val vecesHecha = intent.getIntExtra(
            "vecesHecha",
            0
        )

        // Conectar los TextView del diseño
        val txtNombre = findViewById<TextView>(
            R.id.txtDetalleNombre
        )

        val txtIntegrante = findViewById<TextView>(
            R.id.txtDetalleIntegrante
        )

        val txtVeces = findViewById<TextView>(
            R.id.txtDetalleVeces
        )

        // Mostrar información real
        txtNombre.text = nombre

        txtIntegrante.text =
            "Responsable: $integrante"

        txtVeces.text =
            "Veces completada: $vecesHecha"
    }

    // Regresar a la lista
    fun volverLista(view: View) {
        finish()
    }
}
