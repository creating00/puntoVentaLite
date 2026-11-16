# Importar y exportar datos

Abra la pantalla de configuración del sistema desde **Configuración** y pulse **Importar / Exportar datos**. Las operaciones se ejecutan en segundo plano y el selector acepta archivos SQLite `.db`, `.sqlite` y `.sqlite3`.

## Elegir la operación

| Acción | Resultado |
| --- | --- |
| Importar productos | Actualiza los productos con el mismo `CODIGO` y agrega los nuevos. Mantiene los IDs locales para conservar ventas y compras. |
| Exportar productos | Crea una base con productos, imágenes y los registros relacionados que realmente utilizan. Excluye usuarios, configuración, clientes, ventas y cajas. |
| Exportar base completa | Crea una copia consistente de todos los datos, incluidas cuentas y configuración. |
| Reemplazar toda la base | Sustituye todos los datos con una base completa compatible. Solo está disponible para administradores. Cierra las pantallas y vuelve al login. |

La importación muestra un resumen antes de confirmar. Actualiza todos los campos presentes en el origen, incluidos precios y stock; conserva los campos que el origen no trae. Los códigos vacíos o duplicados impiden la transferencia de productos. La exportación requiere un nombre de archivo nuevo y nunca sobrescribe uno existente.

## Relaciones y versiones

Rubros, proveedores y marcas se identifican por CUIT, código, descripción o nombre y reciben IDs locales. No se copian sus IDs directamente. Se transfieren relaciones declaradas como claves foráneas y relaciones con columnas `ID_<TABLA>`, como `ID_RUBRO`, `ID_PROVEEDOR` e `ID_MARCA`. Se requieren claves primarias enteras simples y un identificador natural sin ambigüedades. Una relación faltante o circular cancela la operación completa.

Los campos y tablas adicionales se conservan. Al reemplazar desde una base antigua se agregan las tablas y columnas compatibles que necesita la estructura actual. Cambios de nombre, claves o tipos incompatibles requieren una migración específica; no se convierten automáticamente. `user_version = 0` no permite determinar la antigüedad de una base, por eso también se compara su estructura.

Una exportación de productos sirve para importar productos, no para reemplazar toda la base. Después de importar, vuelva a abrir las pantallas del catálogo para actualizar las listas.

## Respaldos y recuperación

La base activa se encuentra en `user.home/PuntoVenta/puntoVenta.db` y no depende de la carpeta desde donde se ejecuta el programa.

Antes de importar o reemplazar se genera una copia completa en `respaldos/`, junto a la base activa, y se informa su ruta. Un error durante la importación revierte tanto datos como cambios de estructura. La base elegida como origen nunca se modifica. Las copias usan la API de backup SQLite e incluyen datos confirmados que todavía estén en WAL.

Para recuperar una base anterior, seleccione su respaldo mediante **Reemplazar toda la base**. Guarde el trabajo pendiente y cierre otros programas que estén usando la base antes de reemplazarla. Luego ingrese con una cuenta del archivo restaurado.

## Validación y alcance de reversión

Ejecute `mvn -Dtest=TransferenciaDatosProviderTest test` con JDK 18. Las pruebas usan bases temporales para verificar actualización por código, remapeo de relaciones, imágenes, marcas, versiones, rollback, exportaciones parciales y completas, WAL y archivos inválidos.

La base de ejemplo se verificó en una copia: 14 productos agregados y 1 actualizado; también se exportó el catálogo y se restauró una copia completa. Se verificaron los hashes de ambos archivos originales sin cambios.

`mvn package` pasó las 19 pruebas del proyecto y generó el JAR. La pantalla arrancó sobre una copia temporal sin errores; la inspección visual no pudo completarse porque el servicio de control de ventanas no estaba disponible.

Para retirar esta funcionalidad, quite `TransferenciaDatosProvider`, `TransferenciaDatosDialog`, su prueba y el botón añadido en `AgregarConfigFrame`. El cierre de recursos en `ConfiguracionProvider.ListaConfig` es independiente. Para revertir datos ya importados use el respaldo informado, no la reversión del código.
