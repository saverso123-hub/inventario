package com.erickale.inventario

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val cantidad: Int
)

class MySQLite(
    context: Context,
    nombreBd: String = NOMBRE_BD
) : SQLiteOpenHelper(context, nombreBd, null, VERSION_BD) {

    companion object {
        const val NOMBRE_BD = "tienda.db"
        private const val VERSION_BD = 1
        private const val TABLA = "productos"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLA (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                precio REAL NOT NULL CHECK (precio >= 0),
                cantidad INTEGER NOT NULL CHECK (cantidad >= 0)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }

    private fun valores(nombre: String, precio: Double, cantidad: Int) = ContentValues().apply {
        put("nombre", nombre)
        put("precio", precio)
        put("cantidad", cantidad)
    }

    // CREATE
    fun insertar(nombre: String, precio: Double, cantidad: Int): Boolean =
        writableDatabase.insert(
            TABLA, null, valores(nombre, precio, cantidad)
        ) != -1L

    // READ
    fun listar(filtro: String = ""): List<Producto> {
        val lista = mutableListOf<Producto>()
        val sql = "SELECT id, nombre, precio, cantidad FROM $TABLA " +
            "WHERE nombre LIKE ? ORDER BY nombre COLLATE NOCASE"
        readableDatabase.rawQuery(sql, arrayOf("%$filtro%")).use { c ->
            while (c.moveToNext()) {
                lista.add(Producto(c.getInt(0), c.getString(1), c.getDouble(2), c.getInt(3)))
            }
        }
        return lista
    }

    // Total de productos y valor del inventario (precio x cantidad)
    fun resumen(): Pair<Int, Double> {
        readableDatabase.rawQuery(
            "SELECT COUNT(*), COALESCE(SUM(precio * cantidad), 0) FROM $TABLA", null
        ).use { c ->
            c.moveToFirst()
            return Pair(c.getInt(0), c.getDouble(1))
        }
    }

    // UPDATE
    fun actualizar(p: Producto): Boolean =
        writableDatabase.update(
            TABLA, valores(p.nombre, p.precio, p.cantidad),
            "id = ?", arrayOf(p.id.toString())
        ) > 0

    // DELETE
    fun eliminar(id: Int): Boolean =
        writableDatabase.delete(TABLA, "id = ?", arrayOf(id.toString())) > 0
}
