package com.erickale.inventario

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas del CRUD sobre SQLite real. Usan una base de datos aparte
 * (tienda_test.db) para no tocar los datos de la aplicación.
 */
@RunWith(AndroidJUnit4::class)
class MySQLiteTest {

    private val nombreBd = "tienda_test.db"
    private lateinit var context: Context
    private lateinit var db: MySQLite

    @Before
    fun preparar() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(nombreBd)
        db = MySQLite(context, nombreBd)
    }

    @After
    fun limpiar() {
        db.close()
        context.deleteDatabase(nombreBd)
    }

    @Test
    fun insertar_y_listar_ordena_por_nombre() {
        assertTrue(db.insertar("Zapatillas", 120.0, 3))
        assertTrue(db.insertar("arroz", 4.5, 20))

        val lista = db.listar()

        assertEquals(2, lista.size)
        assertEquals("arroz", lista[0].nombre)
        assertEquals("Zapatillas", lista[1].nombre)
    }

    @Test
    fun listar_filtra_por_texto() {
        db.insertar("Arroz", 4.5, 20)
        db.insertar("Azúcar", 3.8, 15)
        db.insertar("Leche", 5.2, 8)

        val lista = db.listar("arr")

        assertEquals(1, lista.size)
        assertEquals("Arroz", lista[0].nombre)
    }

    @Test
    fun actualizar_modifica_los_datos() {
        db.insertar("Aceite", 9.0, 10)
        val original = db.listar().first()

        assertTrue(db.actualizar(original.copy(precio = 10.5, cantidad = 7)))

        val modificado = db.listar().first()
        assertEquals(10.5, modificado.precio, 0.001)
        assertEquals(7, modificado.cantidad)
    }

    @Test
    fun eliminar_quita_el_registro() {
        db.insertar("Fideos", 3.0, 12)
        val producto = db.listar().first()

        assertTrue(db.eliminar(producto.id))
        assertTrue(db.listar().isEmpty())
    }

    @Test
    fun resumen_calcula_total_y_valor() {
        db.insertar("Arroz", 4.0, 10)
        db.insertar("Leche", 5.0, 4)

        val (total, valor) = db.resumen()

        assertEquals(2, total)
        assertEquals(60.0, valor, 0.001)
    }

    @Test
    fun rechaza_valores_negativos() {
        assertFalse(db.insertar("Invalido", -1.0, 5))
        assertFalse(db.insertar("Invalido", 5.0, -1))
        assertTrue(db.listar().isEmpty())
    }
}
