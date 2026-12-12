package com.erickale.inventario

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private lateinit var db: MySQLite
    private lateinit var adapter: ProductoAdapter
    private lateinit var etBuscar: TextInputEditText
    private lateinit var vistaVacia: View
    private lateinit var tvTotal: TextView
    private lateinit var tvValor: TextView
    private lateinit var fab: ExtendedFloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = MySQLite(this)
        etBuscar = findViewById(R.id.etBuscar)
        vistaVacia = findViewById(R.id.vistaVacia)
        tvTotal = findViewById(R.id.tvTotal)
        tvValor = findViewById(R.id.tvValor)
        fab = findViewById(R.id.fabNuevo)

        adapter = ProductoAdapter(
            onEditar = { mostrarFormulario(it) },
            onEliminar = { confirmarEliminar(it) }
        )
        val rv = findViewById<RecyclerView>(R.id.rvProductos)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        fab.setOnClickListener { mostrarFormulario(null) }
        etBuscar.doAfterTextChanged { cargarLista() }

        cargarLista()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    private fun cargarLista() {
        val lista = db.listar(etBuscar.text.toString().trim())
        adapter.actualizarLista(lista)
        vistaVacia.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE

        val (total, valor) = db.resumen()
        tvTotal.text = total.toString()
        tvValor.text = "S/ %.2f".format(valor)
    }

    private fun mostrarMensaje(texto: String) {
        Snackbar.make(findViewById(R.id.raiz), texto, Snackbar.LENGTH_SHORT)
            .setAnchorView(fab)
            .show()
    }

    private fun mostrarFormulario(producto: Producto?) {
        val vista = layoutInflater.inflate(R.layout.dialog_producto, null)
        val tilNombre = vista.findViewById<TextInputLayout>(R.id.tilNombre)
        val tilPrecio = vista.findViewById<TextInputLayout>(R.id.tilPrecio)
        val tilCantidad = vista.findViewById<TextInputLayout>(R.id.tilCantidad)
        val etNombre = vista.findViewById<TextInputEditText>(R.id.etNombre)
        val etPrecio = vista.findViewById<TextInputEditText>(R.id.etPrecio)
        val etCantidad = vista.findViewById<TextInputEditText>(R.id.etCantidad)

        producto?.let {
            etNombre.setText(it.nombre)
            etPrecio.setText(it.precio.toString())
            etCantidad.setText(it.cantidad.toString())
        }

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle(if (producto == null) "Nuevo producto" else "Editar producto")
            .setView(vista)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null)
            .create()

        // El botón se enlaza después de mostrar el diálogo para que no se cierre
        // automáticamente cuando hay errores de validación.
        dialogo.setOnShowListener {
            dialogo.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val precio = etPrecio.text.toString().toDoubleOrNull()
                val cantidad = etCantidad.text.toString().toIntOrNull()

                tilNombre.error =
                    if (nombre.isEmpty()) "Ingresa el nombre" else null
                tilPrecio.error =
                    if (precio == null || precio < 0) "Precio no válido" else null
                tilCantidad.error =
                    if (cantidad == null || cantidad < 0) "Cantidad no válida" else null

                if (tilNombre.error != null || tilPrecio.error != null ||
                    tilCantidad.error != null
                ) return@setOnClickListener

                val ok = if (producto == null) {
                    db.insertar(nombre, precio!!, cantidad!!)
                } else {
                    db.actualizar(Producto(producto.id, nombre, precio!!, cantidad!!))
                }

                if (ok) {
                    dialogo.dismiss()
                    cargarLista()
                    mostrarMensaje(
                        if (producto == null) "Producto guardado" else "Producto actualizado"
                    )
                } else {
                    mostrarMensaje("No se pudo guardar el producto")
                }
            }
        }
        dialogo.show()
    }

    private fun confirmarEliminar(producto: Producto) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Deseas eliminar \"${producto.nombre}\"? Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                if (db.eliminar(producto.id)) {
                    cargarLista()
                    mostrarMensaje("Producto eliminado")
                }
            }
            .show()
    }
}
