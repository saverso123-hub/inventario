package com.erickale.inventario

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class ProductoAdapter(
    private val onEditar: (Producto) -> Unit,
    private val onEliminar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ViewHolder>() {

    private var items: List<Producto> = emptyList()

    // Colores suaves para el avatar; se elige uno según el nombre del producto.
    private val coloresAvatar = intArrayOf(
        R.color.avatar_1, R.color.avatar_2, R.color.avatar_3, R.color.avatar_4, R.color.avatar_5
    )

    fun actualizarLista(nueva: List<Producto>) {
        items = nueva
        notifyDataSetChanged()
    }

    class ViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvInicial: TextView = vista.findViewById(R.id.tvInicial)
        val tvNombre: TextView = vista.findViewById(R.id.tvNombre)
        val tvPrecio: TextView = vista.findViewById(R.id.tvPrecio)
        val tvStock: TextView = vista.findViewById(R.id.tvStock)
        val btnEditar: Button = vista.findViewById(R.id.btnEditar)
        val btnEliminar: Button = vista.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = items[position]
        val ctx = holder.itemView.context
        val stockBajo = p.cantidad < 5

        val colorAvatar = coloresAvatar[p.nombre.lowercase().hashCode().mod(coloresAvatar.size)]
        (holder.tvInicial.background.mutate() as GradientDrawable)
            .setColor(ContextCompat.getColor(ctx, colorAvatar))
        holder.tvInicial.text = p.nombre.trim().take(1).uppercase()
        holder.tvNombre.text = p.nombre
        holder.tvPrecio.text = "S/ %.2f".format(p.precio)
        holder.tvStock.text =
            if (stockBajo) "Stock bajo: ${p.cantidad} unid." else "Stock: ${p.cantidad} unid."
        holder.tvStock.setTextColor(
            ContextCompat.getColor(ctx, if (stockBajo) R.color.alerta else R.color.texto_suave)
        )
        holder.btnEditar.setOnClickListener { onEditar(p) }
        holder.btnEliminar.setOnClickListener { onEliminar(p) }
    }

    override fun getItemCount() = items.size
}
