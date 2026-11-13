# Repository Guidelines

## Project Structure & Module Organization

This Java Swing point-of-sale application uses Maven and NetBeans GUI forms.

- `src/main/java/model/`: business entities such as `Producto`, `Venta`, and `Cliente`.
- `src/main/java/provider/`: data access and persistence operations.
- `src/main/java/config/`: database connections, integrations, validation, and reporting helpers.
- `src/main/java/vistas/`: Swing screens and paired `.form` files; dialogs live in `vistas/JDialogs/`.
- `src/main/resources/icono/` and `report/`: images and JasperReports templates (`.jrxml`) and compiled reports (`.jasper`).
- `puntoVenta.db`: local SQLite database. Maven generates artifacts in `target/`.

## Build, Test, and Development Commands

Use Maven and JDK 18. The compiler configuration enables Java 18 preview features, so a newer JDK may require build configuration changes.

- `mvn clean package`: compile, package the executable JAR, and copy dependencies into `target/lib/`.
- `mvn test`: run automated tests when present; currently no test suite or test framework is configured.
- `java --enable-preview -jar target/puntoVentaLite-1.0-SNAPSHOT.jar`: launch the configured `vistas.LoginFrame` entry point after packaging. Run from the repository root so relative configuration and database paths resolve.

For visual editing, open `pom.xml` in NetBeans and use its GUI designer.

## Coding Style & Naming Conventions

Use UTF-8, four-space indentation, and opening braces on the declaration line. Follow existing Spanish domain terminology, PascalCase class names, and camelCase methods and variables. Preserve existing database field mappings such as `id_producto`. Use established suffixes such as `ProductoProvider` and `AgregarProductoFrame`.

Keep `.java` and `.form` changes synchronized; edit generated layout code through NetBeans. No formatter or linter is configured.

## Testing Guidelines

For new automated tests, use `src/test/java/` and names ending in `Test`; configure the chosen framework in `pom.xml`. No coverage threshold exists. Verify affected login, product, sale, cash-register, and report flows manually using disposable data. Document steps and results in the PR.

## Commit & Pull Request Guidelines

The available history contains one descriptive commit, with no established prefix convention. Write concise, imperative subjects describing one coherent change. PRs should explain behavior changes, link relevant issues, list verification results, and include screenshots for UI changes.

## Security & Configuration

Keep Firebase service-account JSON, API credentials, and customer data out of commits. Back up `puntoVenta.db` before testing writes, and avoid committing incidental database changes or generated `target/` artifacts.