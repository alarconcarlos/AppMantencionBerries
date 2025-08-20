package com.example.mantencionberries.ui.adapters // o el paquete que prefieras para adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mantencionberries.databinding.ItemReparacionBinding // Importa el ViewBinding generado
import com.example.mantencionberries.model.Reparacion
import java.text.SimpleDateFormat
import java.util.Locale

class ReparacionAdapter(private val onItemClicked: (Reparacion) -> Unit) :
    ListAdapter<Reparacion, ReparacionAdapter.ReparacionViewHolder>(ReparacionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReparacionViewHolder {
        val binding = ItemReparacionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReparacionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReparacionViewHolder, position: Int) {
        val reparacion = getItem(position)
        holder.bind(reparacion)
        holder.itemView.setOnClickListener {
            onItemClicked(reparacion)
        }
    }

    inner class ReparacionViewHolder(private val binding: ItemReparacionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        fun bind(reparacion: Reparacion) {
            binding.textViewReparacionId.text = "ID: ${reparacion.id}"
            binding.textViewReparacionEquipo.text = reparacion.nombreequipo ?: "Equipo no especificado"
            binding.textViewReparacionEstado.text = "Estado: ${getEstadoReparacionTexto(reparacion.estadoreparacion)}"
            binding.textViewReparacionFecha.text = "Solicitud: ${reparacion.fechasolicitud?.let { dateFormat.format(it) } ?: "N/A"}"
            binding.textViewReparacionDescripcion.text = reparacion.descripcionfalla ?: "Sin descripción de falla."
        }

        private fun getEstadoReparacionTexto(estado: Int?): String {
            return when (estado) {
                1 -> "Iniciada"
                2 -> "Reparando"
                3 -> "Finalizada"
                else -> "Desconocido"
            }
        }
    }
}

class ReparacionDiffCallback : DiffUtil.ItemCallback<Reparacion>() {
    override fun areItemsTheSame(oldItem: Reparacion, newItem: Reparacion): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Reparacion, newItem: Reparacion): Boolean {
        return oldItem == newItem
    }
}
