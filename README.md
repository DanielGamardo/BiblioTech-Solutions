# BiblioTech Solutions

Aplicación de consola desarrollada en **Java** con conexión **JDBC a MySQL** para la gestión de una biblioteca (Práctica 2 - Acceso a Datos, 2º DAM).

## ¿Qué hace el programa?
Permite gestionar el catálogo de libros, consultar autores y registrar préstamos de forma segura desde la consola mediante un menú interactivo:

1. **Consultar libros por fecha:** Muestra los libros publicados después de un año concreto.
2. **Insertar libro:** Añade nuevos libros a la base de datos.
3. **Modificar autor:** Cambia el autor asignado a un libro a partir de su ID.
4. **Eliminar libro:** Borra un libro del catálogo comprobando restricciones.
5. **Listado de préstamos:** Muestra los préstamos activos junto con el título del libro, el autor y el usuario.
6. **Libros por autor:** Lista cuántos libros tiene registrados cada autor.
7. **Buscar por autor (`buscarPerAutor`):** Devuelve una lista con los libros que coinciden con el nombre del autor.
8. **Procedimiento almacenado:** Ejecuta `obtener_libros_por_autor` en MySQL mediante `CallableStatement`.
9. **Crear préstamo (Transacción):** Registra un préstamo con varios libros a la vez, actualiza su disponibilidad y guarda el movimiento en el histórico. Si algo falla, hace `ROLLBACK` automático.

## Tecnologías y seguridad
* **Java + JDBC** (gestionado con Maven y `mysql-connector-j`).
* **MySQL:** Base de datos relacional con triggers para validar mayoría de edad, fechas de devolución, años no futuros e integridad del histórico.
* **Seguridad:** Todas las consultas usan `PreparedStatement` y `CallableStatement` para evitar ataques de *SQL Injection*.

## Cómo ejecutarlo
1. Ejecutar el script `BiblioTech-Solutions.sql` en MySQL Workbench para crear la base de datos `bibliotech`, las tablas, los triggers y los datos de prueba.
2. Configurar el usuario y contraseña de MySQL en la clase `Conexion.java`.
3. Ejecutar la clase `Main.java`.

---
**Autor:** Daniel Gamardo Landaeta (2º DAM)
