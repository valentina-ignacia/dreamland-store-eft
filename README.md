# DreamLand Store

## Descripción

DreamLand Store es una aplicación de escritorio destinada a la administración de una tienda de videojuegos físicos y consolas. Permite gestionar productos, controlar existencias, registrar proveedores y calcular automáticamente los precios de venta, manteniendo la información almacenada en una base de datos MySQL.

## Integrantes

- Valentina Mora.
- Liset Tejada.

## Tecnologías utilizadas

- Java 21.
- JavaFX 21.
- Maven.
- MySQL.
- JDBC.
- Scene Builder.
- IntelliJ IDEA.
- Git y GitHub.

## Funcionalidades

- Registro, consulta, actualización y eliminación de productos.
- Registro y selección de proveedores.
- Búsqueda dinámica por código, nombre, marca y proveedor.
- Filtrado por tipo de producto.
- Ordenamiento de columnas.
- Cálculo automático del precio de venta.
- Validación de datos ingresados.
- Control de capacidad por tipo de producto.
- Identificación visual de los estados de los productos.
- Persistencia de datos en MySQL.

## Reglas de negocio

| Tipo | Recargo sobre el costo de compra | Capacidad máxima |
|---|---:|---:|
| Videojuego | 30 % | 100 |
| Consola | 20 % | 30 |

Los productos descontinuados no se consideran dentro de la capacidad máxima.

## Arquitectura del proyecto

El proyecto utiliza el patrón MVC junto con DAO y Repository.

- **model:** clases y entidades del negocio.
- **dao:** contratos e implementaciones de acceso a datos.
- **repository:** gestión de colecciones y reglas de negocio.
- **conexion:** configuración de la conexión con MySQL.
- **controller:** gestión de eventos y comunicación entre la interfaz y el modelo.
- **view:** archivos FXML de la interfaz gráfica.
- **css:** estilos visuales de la aplicación.
- **sql:** script de creación de la base de datos.
- **docs:** modelo entidad-relación.

## Instalación y ejecución

1. Clonar el repositorio.
2. Abrir el proyecto en IntelliJ IDEA.
3. Configurar Java 21 como SDK.
4. Cargar las dependencias de Maven.
5. Ejecutar el archivo `sql/dreamland_mysql.sql` en MySQL Workbench.
6. Configurar el usuario y contraseña de MySQL en `ConexionBD.java`.
7. Ejecutar la clase `Launcher.java`.

## Información académica

- Asignatura: Programación Orientada a Objetos.
- Código: DSY1102.
- Evaluación Final Transversal (EFT).
- Duoc UC.
- Año: 2026.