# Dietética Vida Natural — Final AED II

Sistema de escritorio desarrollado en **Java (Swing + JDBC)** y **MySQL** para la gestión de productos, control de stock, ventas con transacciones atómicas y reportes gerenciales, realizado como proyecto final de **Algoritmos y Estructuras de Datos II**.

## Arquitectura en 5 capas

```text
DieteticaVidaNatural/src/main/java/
├── config/   -> ConexionBD (fabrica de conexiones JDBC desde db.properties / env)
├── dao/      -> Acceso a datos SQL parametrizado (PreparedStatement, JOINs, baja logica)
├── model/    -> Entidades POO del dominio (Venta, DetalleVenta, Producto, Usuario, etc.)
├── service/  -> Logica de negocio, validaciones, permisos por rol y transacciones JDBC
└── ui/       -> Interfaz grafica en Java Swing (Nimbus Look & Feel)
```

## Funcionalidades principales

- **Autenticación por roles (`LoginFrame` / `MainFrame`):**
  - **Administrativo:** Gestión ABMC de productos (con baja lógica y reactivación) y registro de ventas con carrito, descuento atómico de stock (`autoCommit(false)` / `commit` / `rollback`) y emisión de comprobante.
  - **Gerente:** Reporte de productos con bajo stock (`SIN STOCK`, `CRÍTICO`, `EN EL LÍMITE`) y reporte de recaudación histórica o entre fechas con visualización de comprobantes.

## Requisitos previos

- **JDK 21+** (probado con JDK 21 / 23)
- **Maven** (o NetBeans con Maven integrado)
- **MySQL Server 8+**

## Configuración y ejecución

1. **Crear la base de datos y datos iniciales:**
   Ejecutar en MySQL Workbench los scripts ubicados en `DieteticaVidaNatural/sql/`:
   1. `dietetica_vida_natural_db.sql` (estructura de tablas y relaciones)
   2. `datos_iniciales.sql` (roles, usuarios de prueba, categorías, productos y ventas iniciales)

2. **Configurar las credenciales locales de MySQL:**
   Copiar `DieteticaVidaNatural/db.properties.example` como `DieteticaVidaNatural/db.properties` y completar usuario y contraseña locales:
   ```properties
   db.host=localhost
   db.port=3306
   db.name=dietetica_vida_natural_bd
   db.user=tu_usuario
   db.password=tu_password
   ```
   *(También se pueden definir mediante variables de entorno: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.)*

3. **Ejecutar el proyecto:**
   Abrir la carpeta `DieteticaVidaNatural` en **NetBeans** y ejecutar la clase principal `ui.MainApp` (o compilar con Maven).

## Documentación

En la carpeta `Documentacion/` se incluyen el Diagrama Entidad-Relación (`dietetica_vida_natural_der.png`), el Diagrama de Clases (`dietetica_vida_natural_dc.png`), la consigna y el informe final.
