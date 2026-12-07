
package com.example.casaxp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TareaAdapter(
    private val tareas: List<Tarea>,
    private val alSeleccionar: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {

    // Representa una tarjeta de tarea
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

    // Crear la tarjeta visual
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TareaViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea, parent, false)

        return TareaViewHolder(vista)
    }

    // Mostrar los datos de cada tarea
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

        // Incrementar solo esta tarea
        holder.btnSumar.setOnClickListener {

            tarea.vecesHecha += 1

            holder.txtVeces.text =
                "Veces completada: ${tarea.vecesHecha}"
        }

        // Abrir el detalle de la tarea seleccionada
        holder.itemView.setOnClickListener {
            alSeleccionar(tarea)
        }
    }

    // Cantidad de tareas
    override fun getItemCount(): Int {
        return tareas.size
    }
}
