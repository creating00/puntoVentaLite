# Preparar el instalador de Windows

Compile con JDK 18 mediante `mvn package`. Copie **`target/puntoVentaLite-1.0-SNAPSHOT-all.jar`** a `app/` del instalador y configure el lanzador para ese archivo. Incluye dependencias, JDBC y `db/puntoVenta.db`; no necesita `target/lib/`. El instalador debe incluir un runtime Java 18 compatible. No distribuya la base de trabajo de la raíz del proyecto.

## Base y primer inicio

La ruta única es `Paths.get(System.getProperty("user.home"), "PuntoVenta", "puntoVenta.db")`, normalmente `%USERPROFILE%\PuntoVenta\puntoVenta.db`. Los respaldos quedan en `PuntoVenta/respaldos/`.

El arranque crea la carpeta, valida una copia temporal del recurso y la publica sin sobrescribir archivos existentes. La plantilla se genera desde `src/main/resources/db/schema.sql`, sin copiar páginas ni registros de una base real. Contiene roles, permisos, configuración vacía y el administrador solicitado: **`soporte` / `123`**, con contraseña PBKDF2 y sal. No contiene productos, clientes, ventas, empleados, certificados ni claves de servicios.

Los siguientes inicios conservan datos y contraseñas; no reponen la cuenta inicial si fue modificada o eliminada. Para trasladar una base antigua ubicada junto al JAR use la importación completa desde Configuración.

## Actualizaciones y fallos

Las migraciones compatibles agregan tablas o columnas dentro de una transacción, con respaldo previo. Conservan filas, campos adicionales y versiones superiores. Los cambios incompatibles de tipo o clave detienen el arranque y requieren una migración específica.

La plantilla de versión 2 exige únicamente las tablas y campos utilizados por la aplicación. `ESTANTE` e `IDESTANTE` son extensiones opcionales: si ya existen, se conservan con sus claves y relaciones originales. No se intenta agregar ni renombrar `ESTANTE.ID`. Si recibió ese error con el paquete anterior, actualice el JAR y el instalador; no borre ni sustituya su base para solucionarlo.

Si falla la creación o copia, falta el recurso o el archivo existente está vacío o corrupto, se informa la ruta y el motivo, sin abrir el login ni crear una base alternativa. Las clases locales de backup con tokens quedan excluidas del paquete; el menú usa exportaciones locales.

## Verificación

`mvn test`: 32 pruebas aprobadas, incluidas preservación de datos y migraciones con variantes de estantes existentes. Para verificar el JAR con perfiles descartables y dos directorios de ejecución:

```powershell
java --source 18 -cp target/puntoVentaLite-1.0-SNAPSHOT-all.jar tools/VerificarDistribucion.java target/puntoVentaLite-1.0-SNAPSHOT-all.jar
```

La prueba del artefacto verifica recurso, dependencias, dos inicios, contraseña modificada, compatibilidad de estantes y errores que bloquean el arranque. No utiliza el perfil real. `java -jar ... --comprobar-base` permite comprobar la inicialización sin abrir ventanas.

Para regenerar la plantilla, ejecute `tools/CrearBaseInicial.java` con las clases y dependencias compiladas, indicando un archivo nuevo; rechaza sobrescrituras. Revise el resultado antes de sustituir el recurso.

Para revertir el código restaure conexiones, entradas de inicio y `pom.xml`, y retire `BaseDatos`, `Inicio`, el recurso y sus herramientas/pruebas. Esto no elimina la base del usuario; para revertir datos use un respaldo compatible.
