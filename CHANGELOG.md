# Registro de cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [2.0.0] - 2026-12-16

### Añadido

- `pom.xml` con empaquetado `war`, `maven.compiler.release=17`, `jakarta.jakartaee-web-api` 10.0.0 (provided) y `postgresql` 42.7.15.
- `WEB-INF/beans.xml` (CDI 4.0, `bean-discovery-mode="annotated"`), `WEB-INF/faces-config.xml` (Faces 4.0) y `WEB-INF/glassfish-web.xml` con context root `/proyectoUII`.
- `Dockerfile`, `docker-compose.yml` y `.dockerignore` para levantar PostgreSQL 16 y GlassFish 7.1.1 con `docker compose up -d --build`.
- Panel de estadísticas: clase `Estadistica`, bean `EstadisticasJB` (`oEstadisticas`) y vista `estadisticas.xhtml` con resumen del inventario y tres gráficos (artículos por categoría, valor por categoría y existencias por artículo).
- Enlace "Estadísticas" en `menu.xhtml`, visible solo para el administrador, y estilos `.tablaEstadistica`, `.txtDato` y `.grafica` en `estilos.css`.
- Chart.js 4.4.7 en `src/main/webapp/js/chart.umd.js`, servido localmente.
- `docs/diagnostico.md` con el análisis del proyecto heredado y el plan de migración.
- `README.md`, `CHANGELOG.md` y `.gitignore`.

### Cambiado

- Proyecto Ant de NetBeans migrado a Maven; el código pasa a `src/main/java` y las vistas y recursos a `src/main/webapp`.
- Servidor de Tomcat 7 a GlassFish 7.1.1.
- Paquetes `javax.*` a `jakarta.*` en `FiltroAcceso`, `ConsultaArticulos`, `EdicionArticulo`, `Identificado`, `LoginJB`, `ValidarFechaSalida`, `ValidarUsuarioNombre` y `ValidarUsuarioPsswd`.
- `@ManagedBean` a `@Named` con ámbitos CDI: `LoginJB` (`oLogin`) y `ConsultaArticulos` (`oConsArticulos`) en `@RequestScoped`; `Identificado` (`oIdentificado`) y `EdicionArticulo` (`oEdicion`) en `@SessionScoped`.
- `LoginJB` recibe `Identificado` por `@Inject` y le asigna el usuario, en lugar de crearlo y guardarlo con `session.setAttribute`.
- `FiltroAcceso` recibe `Identificado` por `@Inject`. Sigue sin registrarse en `web.xml`, igual que en el original.
- `web.xml` actualizado a Servlet 6.0 con `jakarta.faces.PROJECT_STAGE` y `jakarta.faces.webapp.FacesServlet`.
- Namespaces de los 16 `.xhtml` (vistas y plantillas) a `jakarta.faces.*` y `jakarta.tags.core`.
- `AccesoDatos` lee `DB_URL`, `DB_USER` y `DB_PASSWORD` del entorno (con los valores originales como respaldo), usa `Class.forName` sin `newInstance()`, `valueOf` en lugar de los constructores de envolventes y se elimina `finalize()`.
- `Articulo` y `Usuario` implementan `Serializable` y el campo `oAD` pasa a `transient`.
- Validadores propios declarados como `Validator<Object>`.
- `llenado.sql` convertido de LATIN1 a UTF-8 y con `SET client_encoding` al inicio.
- URLs de `h:graphicImage` absolutas respecto al contexto de la aplicación.

### Corregido

- `llenado.sql`: la clave del cliente de prueba era `opp` y violaba la llave foránea con `usuario`; ahora es `opp026`.
- Las imágenes dejaban de cargarse bajo `/faces/*` con Faces 4.
- Acentos de los datos iniciales, que quedaban corruptos al leer `llenado.sql` como UTF-8.

### Eliminado

- Jars empaquetados: JSF 2.0, JSTL 1.1 y driver PostgreSQL 9.1.
- Proyecto Ant de NetBeans: `build.xml`, `nbproject/`, `build/` y `dist/`.
- `META-INF/context.xml` de Tomcat.

## [1.0.0] - 2012-10-15

Versión original (JSF 2.0, Tomcat 7, NetBeans 7.2).

- Plantillas Facelets para la estructura de las páginas.
- Login con control de sesión.
- Consulta pública del catálogo de productos.
- Altas, bajas lógicas y cambios de productos, solo para el administrador autenticado.
- Convertidores y validadores estándar y propios.
- Persistencia en PostgreSQL con JDBC directo.
