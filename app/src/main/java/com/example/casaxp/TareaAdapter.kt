
package com.example.casaxp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TareaAdapter(
    private val tareas: List<Tarea>,
    private val alSeleccionar: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {

    class TareaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val txtNombre: TextView =
            itemView.findViewById(R.id.txtNombreTarea)

        val txtIntegrante: TextView =
            itemView.findViewById(R.id.txtIntegranteTarea)

        val txtVeces: TextView =
            itemView.findViewById(R.id.txtVecesHecha)

        val btnSumar: Button =
            itemView.findViewById(R.id.btnSumarTarea)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TareaViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea, parent, false)

        return TareaViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: TareaViewHolder,
        position: Int
    ) {

        val tarea = tareas[position]

        holder.txtNombre.text = tarea.nombre

        holder.txtIntegrante.text =
            "Responsable: ${tarea.integrante}"

        holder.txtVeces.text =
            "Veces completada: ${tarea.vecesHecha}"

        holder.btnSumar.isEnabled = true

        // Abrir el detalle de la tarea seleccionada
        holder.itemView.setOnClickListener {
            alSeleccionar(tarea)
        }

        // Actualizar el contador en Firestore
        holder.btnSumar.setOnClickListener {

            val contexto = holder.itemView.context

            val usuario =
                FirebaseAuth.getInstance().currentUser

            if (usuario == null) {
                Toast.makeText(
                    contexto,
                    "Debes iniciar sesión",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (tarea.id.isBlank()) {
                Toast.makeText(
                    contexto,
                    "La tarea no tiene ID de Firestore",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val nuevoValor = tarea.vecesHecha + 1

            // Evitar pulsaciones duplicadas durante el guardado
            holder.btnSumar.isEnabled = false

            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuario.uid)
                .collection("tareas")
                .document(tarea.id)
                .update("vecesHecha", nuevoValor.toLong())
                .addOnCompleteListener { resultado ->

                    if (resultado.isSuccessful) {

                        // Actualizar el objeto local
                        tarea.vecesHecha = nuevoValor

                        // Actualizar la fila correspondiente
                        val indice = tareas.indexOfFirst {
                            it === tarea
                        }

                        if (indice != -1) {
                            notifyItemChanged(indice)
                        }

                    } else {

                        holder.btnSumar.isEnabled = true

                        Toast.makeText(
                            contexto,
                            "Error al actualizar: " +
                                    (resultado.exception
                                        ?.localizedMessage
                                        ?: "Error desconocido"),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }

    override fun getItemCount(): Int {
        return tareas.size
    }
}
