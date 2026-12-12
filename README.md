# Inventario

Aplicación Android para gestionar un inventario de productos. Implementa un CRUD
(crear, leer, actualizar y eliminar) sobre una base de datos SQLite local,
desarrollada en Kotlin con Android Studio.

Proyecto final del curso **Fundamentos de Aplicaciones Móviles**.

**Autor:** Erick Angelo Ale Valdivia

## Funcionalidades

- Registro, edición y eliminación de productos (nombre, precio y cantidad).
- Lista ordenada alfabéticamente con búsqueda en tiempo real.
- Resumen del inventario: total de productos y valor acumulado.
- Aviso visual de stock bajo (menos de 5 unidades).
- Validación de datos con mensajes de error en cada campo.
- Confirmación antes de eliminar un producto.
- Funciona sin conexión; los datos se guardan en el dispositivo.

## Requisitos

- Android Studio (versión reciente) con JDK 17 o superior, incluido en el IDE.
- Android SDK Platform 34. Si falta, Android Studio ofrece instalarlo al abrir el proyecto.
- Conexión a internet la primera vez, para descargar Gradle y las dependencias.
- Dispositivo o emulador con Android 7.0 (API 24) o superior.

## Cómo abrirlo

1. Descomprimir el archivo `.zip`.
2. En Android Studio: **File > Open** y seleccionar la carpeta `Inventario`.
3. Esperar a que termine la sincronización de Gradle.
4. Elegir un emulador o dispositivo y pulsar **Run**.

Si Android Studio sugiere actualizar el plugin de Gradle, se puede aceptar.

## Compilar sin Android Studio

El repositorio incluye un flujo de GitHub Actions (`.github/workflows/build.yml`)
que compila el APK de depuración en cada subida. Al terminar, el archivo
`Inventario-APK` se descarga desde la pestaña **Actions**.

## Estructura

```
app/src/main/java/com/erickale/inventario/
    MySQLite.kt          Base de datos (SQLiteOpenHelper) y operaciones CRUD
    ProductoAdapter.kt   Adaptador del RecyclerView
    MainActivity.kt      Pantalla principal, formulario y validaciones
app/src/main/res/
    layout/              activity_main, item_producto, dialog_producto
    values/              colores, textos y tema
app/src/androidTest/     Pruebas del CRUD sobre SQLite
docs/                    Informe del proyecto (Word)
```

## Base de datos

Archivo `tienda.db`, tabla `productos`:

| Campo    | Tipo    | Restricción                    |
|----------|---------|--------------------------------|
| id       | INTEGER | PRIMARY KEY AUTOINCREMENT      |
| nombre   | TEXT    | NOT NULL                       |
| precio   | REAL    | NOT NULL, CHECK (precio >= 0)  |
| cantidad | INTEGER | NOT NULL, CHECK (cantidad >= 0)|

## Pruebas

Las pruebas de `MySQLiteTest` verifican el CRUD, el filtro, el resumen y las
restricciones de la base de datos. Se ejecutan con un emulador o dispositivo
conectado: clic derecho sobre `MySQLiteTest` > **Run**.
