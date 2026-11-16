# Acceso local con SQLite

El inicio de sesión y el registro usan `puntoVenta.db` mediante JDBC. No consultan Firebase ni la API de login. Todas las conexiones usan `user.home/PuntoVenta/puntoVenta.db`, independientemente de la carpeta de ejecución.

## Ingresar o registrar una cuenta

1. Ejecute el JAR: `config.Inicio` prepara la base y abre `vistas.LoginFrame`. Una instalación nueva incluye el administrador `soporte` con contraseña `123`.
2. Para ingresar, seleccione **Administrador** o **Empleado** y escriba sus credenciales locales.
3. En **Registrar**, ingrese nombre, usuario, contraseña, confirmación y un rol de la lista. Se ofrecen los roles de `ROL` excepto **Administrador**. La cuenta se guarda en `EMPLEADO`; para ingresar seleccione **Empleado**.

El registro público no crea administradores. El primer inicio instala la plantilla con roles y la cuenta solicitada; las bases existentes se conservan sin restablecer cuentas. Las cuentas nuevas no reciben permisos adicionales: un administrador los asigna dentro del sistema. Solo pueden ingresar empleados activos.

## Registrar administradores dentro del sistema

Inicie sesión con un administrador existente y abra **Empleado → Agregar**. Seleccione **Administrador** y complete usuario y contraseña. La cuenta se guarda en `USUARIO` y luego ingresa eligiendo **Administrador** en el login. El guardado comprueba que exista una sesión de administrador local; abrir directamente la pantalla no autoriza el registro. Una instalación sin administradores debe provisionarse fuera del registro público.

## Cuentas existentes y contraseñas

Las cuentas ya guardadas en `USUARIO` siguen funcionando. Su contraseña anterior se convierte a PBKDF2 con sal al ingresar correctamente. Las cuentas nuevas usan ese formato desde el registro. Los empleados anteriores conservan compatibilidad con SHA-256. Las cuentas que solo existían en Firebase deben darse de alta localmente por la vía correspondiente; no se descargan usuarios remotos.

Los identificadores existentes se conservan para mantener el vínculo con permisos y empleados. Haga una copia de seguridad de `puntoVenta.db` antes del primer uso de esta versión, porque un acceso correcto actualiza la contraseña almacenada.

## Verificación

Con JDK 18, ejecute `mvn test`. Las pruebas usan bases SQLite temporales para comprobar persistencia, credenciales, autorización del registro, duplicados, migración y empleados inactivos. Para comprobar la interfaz, ejecute `mvn package` y luego `java --enable-preview -jar target/puntoVentaLite-1.0-SNAPSHOT-all.jar`. Para aislar pruebas use `-Duser.home=<carpeta-temporal>`. Verifique el acceso sin Internet y la apertura de la selección de caja.

Las pruebas ejecutan los proveedores contra SQLite real en archivos temporales y verifican que el registro público rechace el rol Administrador y que el registro interno requiera una sesión autorizada. La interfaz Swing no se verificó manualmente.

Validación realizada con JDK 18: `mvn test`, ocho pruebas sin fallos; `mvn -DskipTests package`, JAR generado correctamente.

## Revertir esta implementación

Restaure las versiones anteriores de `LoginFrame`, `LoginMysql`, `UsuarioProvider`, `EmpleadoLoginProvider`, `AgregarEmpleadoFrame`, `MenuFrame`, `NewMain` y `pom.xml`; retire `PasswordLocal`, `AutenticacionLocalProvider` y sus pruebas. Si ya inició sesión con esta versión, restaure también una copia previa de la base: el login anterior espera contraseñas sin el nuevo hash. Los archivos `.form` no requieren cambios.
