# Diagnóstico del proyecto heredado `proyectoUII`

Fecha del análisis: 16/12/2026
Origen: `Proyecto.rar` (NetBeans 7.2, compilado el 15/10/2012)

## 1. Estado actual

| Aspecto | Valor original |
|---|---|
| Sistema de construcción | Ant generado por NetBeans (`build.xml`, `nbproject/`) |
| JDK | 1.6 (`javac.source/target=1.6`, `platform.active=JDK_1.6`) |
| Plataforma | Java EE 6 Web (`j2ee.platform=1.6-web`) |
| Servidor | Apache Tomcat 7.0.27 (`j2ee.server.type=Tomcat`) |
| JSF | Mojarra 2.0 empaquetado en el WAR (`jsf-api.jar`, `jsf-impl.jar`) |
| JSTL | 1.1 (`jstl.jar`, `standard.jar`) |
| Driver JDBC | `postgresql-9.1-901.jdbc4.jar` |
| Base de datos | PostgreSQL, BD `tiendasw`, codificación LATIN1 |
| Acceso a datos | JDBC directo (`AccesoDatos`, `DriverManager`, SQL concatenado) |

Estructura del código:

```
src/java/modelo/            AccesoDatos, Articulo, Usuario, Cliente, Venta, Direccion
src/java/modelo/jbs/        LoginJB, Identificado, ConsultaArticulos, EdicionArticulo  (@ManagedBean)
src/java/modelo/validadores ValidarUsuarioNombre, ValidarUsuarioPsswd, ValidarFechaSalida (@FacesValidator)
src/java/modelo/filtro      FiltroAcceso (servlet filter)
web/                        7 vistas .xhtml, 9 plantillas en WEB-INF/facelets/templates
```

Las dependencias no se declaran en el proyecto: vienen de las bibliotecas globales de NetBeans (`libs.jsf20`, `libs.jstl11`, `libs.PostgreSQLDriver`), por lo que el proyecto no compila fuera de esa instalación.

## 2. Dependencias incompatibles o descontinuadas

| Dependencia | Problema | Sustituto |
|---|---|---|
| JSF 2.0 (`jsf-api.jar`, `jsf-impl.jar`) | Usa `javax.faces`, no corre en un contenedor Jakarta EE 9+. Además GlassFish ya trae su propia implementación y chocaría con la del WAR | Jakarta Faces 4.0 provisto por GlassFish 7 (no se empaqueta) |
| JSTL 1.1 (`jstl.jar`, `standard.jar`) | Namespace `java.sun.com/jsp/jstl/core` y paquetes `javax.servlet.jsp.jstl` | Jakarta Tags 3.0 provisto por GlassFish (`jakarta.tags.core`) |
| `postgresql-9.1-901.jdbc4.jar` | Driver de 2011. No soporta autenticación `scram-sha-256`, que es el valor por omisión desde PostgreSQL 14, y no está probado con Java 17 | `org.postgresql:postgresql` 42.7.x |
| Servlet 3.0 / Java EE 6 | `javax.servlet` | Jakarta Servlet 6.0 (Jakarta EE 10) |
| Tomcat 7 + `META-INF/context.xml` | Descriptor exclusivo de Tomcat, GlassFish lo ignora | `WEB-INF/glassfish-web.xml` con `context-root=/proyectoUII` |
| Ant de NetBeans 7.2 | Depende de rutas locales (`C:\Users\MRLS\...`, Tomcat en Program Files) y de bibliotecas del IDE | Maven con `maven.compiler.release=17` |

### APIs de Java obsoletas (compilan en 17 pero con advertencias)

| Archivo | Uso | Corrección |
|---|---|---|
| `AccesoDatos.java` | `new Float(..)`, `new Long(..)`, `new Integer(..)`, `new Double(..)` (deprecated for removal) | `Float.valueOf(..)`, etc. |
| `AccesoDatos.java` | `Class.forName(..).newInstance()` | Con JDBC 4 el driver se registra solo; basta `Class.forName(..)` |
| `AccesoDatos.java` | `finalize()` (deprecated desde Java 9, marcado para eliminación) | Eliminar; la conexión ya se cierra en `desconectar()` |
| `AccesoDatos.java` | `Vector` y `StringBuffer` sin tipo | Se conservan, solo generan advertencias de tipos crudos |
| Validadores | `implements Validator` sin tipo genérico (en Faces 4 es `Validator<T>`) | Declarar el tipo (`Validator<Object>`) |

## 3. Inventario de `javax.*`

### Código Java

| Archivo | Imports `javax.*` | Destino |
|---|---|---|
| `filtro/FiltroAcceso.java` | `javax.servlet.*`, `javax.servlet.http.*` | `jakarta.servlet.*`, `jakarta.servlet.http.*` |
| `jbs/ConsultaArticulos.java` | `javax.faces.bean.ManagedBean`, `javax.faces.bean.RequestScoped` | `jakarta.inject.Named`, `jakarta.enterprise.context.RequestScoped` |
| `jbs/EdicionArticulo.java` | `javax.faces.bean.ManagedBean`, `javax.faces.bean.SessionScoped` | `jakarta.inject.Named`, `jakarta.enterprise.context.SessionScoped` |
| `jbs/Identificado.java` | `javax.faces.bean.ManagedBean`, `javax.faces.bean.SessionScoped` | `jakarta.inject.Named`, `jakarta.enterprise.context.SessionScoped` |
| `jbs/LoginJB.java` | `javax.faces.bean.ManagedBean`, `javax.faces.bean.RequestScoped`, `javax.faces.context.FacesContext`, `javax.servlet.http.HttpSession` | `jakarta.inject.Named`, `jakarta.enterprise.context.RequestScoped`, `jakarta.faces.context.FacesContext`, `jakarta.servlet.http.HttpSession` |
| `validadores/ValidarFechaSalida.java` | `javax.faces.application.FacesMessage`, `javax.faces.component.UIComponent`, `javax.faces.context.FacesContext`, `javax.faces.validator.FacesValidator`, `javax.faces.validator.Validator`, `javax.faces.validator.ValidatorException` | `jakarta.faces.*` equivalentes |
| `validadores/ValidarUsuarioNombre.java` | Igual que el anterior | `jakarta.faces.*` |
| `validadores/ValidarUsuarioPsswd.java` | Igual que el anterior | `jakarta.faces.*` |

Total: 8 de 14 clases tienen imports `javax.*` (30 imports). Las clases del modelo solo usan `java.sql`, `java.util` y `java.text`, que no cambian.

### Descriptores

| Archivo | Referencia | Destino |
|---|---|---|
| `WEB-INF/web.xml` | Esquema `http://java.sun.com/xml/ns/javaee`, `web-app_3_0.xsd`, `version="3.0"` | `https://jakarta.ee/xml/ns/jakartaee`, `web-app_6_0.xsd`, `version="6.0"` |
| `WEB-INF/web.xml` | `javax.faces.PROJECT_STAGE` | `jakarta.faces.PROJECT_STAGE` |
| `WEB-INF/web.xml` | `javax.faces.webapp.FacesServlet` | `jakarta.faces.webapp.FacesServlet` |

### Namespaces en las vistas

| Namespace antiguo | Nuevo (Faces 4.0) |
|---|---|
| `http://java.sun.com/jsf/facelets` | `jakarta.faces.facelets` |
| `http://java.sun.com/jsf/html` | `jakarta.faces.html` |
| `http://java.sun.com/jsf/core` | `jakarta.faces.core` |
| `http://java.sun.com/jsp/jstl/core` | `jakarta.tags.core` |

Archivos afectados (16):

- Vistas: `index.xhtml`, `login.xhtml`, `consultarCatalogo.xhtml`, `articuloEdicion.xhtml`, `registrarCliente.xhtml`, `consultarCatalogo_1.xhtml`, `consultarCatalogo_2.xhtml`
- Plantillas: `plantilla.xhtml`, `plantillaIndex.xhtml`, `encabezado.xhtml`, `menu.xhtml`, `login.xhtml`, `top.xhtml`, `right.xhtml`, `bottom.xhtml`, `pie.xhtml`

## 4. Componentes a actualizar

### Managed beans

| Clase | Nombre EL | Ámbito actual | Ámbito CDI propuesto | Notas |
|---|---|---|---|---|
| `LoginJB` | `oLogin` | `@RequestScoped` | `@Named("oLogin") @RequestScoped` | Ver punto crítico abajo |
| `Identificado` | `oIdentificado` | `@SessionScoped` | `@Named("oIdentificado") @SessionScoped` | Guarda el usuario de la sesión |
| `ConsultaArticulos` | `oConsArticulos` | `@RequestScoped` | `@Named("oConsArticulos") @RequestScoped` | Sin cambios de lógica |
| `EdicionArticulo` | `oEdicion` | `@SessionScoped` | `@Named("oEdicion") @SessionScoped` | Contiene un `Articulo`, que debe ser `Serializable` |

**Punto crítico (login):** `LoginJB.login()` crea a mano un `new Identificado()` y lo guarda con `session.setAttribute("oIdentificado", ...)`. Funcionaba porque JSF 2.0 guardaba sus beans de sesión justamente como atributos de sesión con su nombre. Con CDI el bean `oIdentificado` vive en el contexto de sesión de CDI, no en ese atributo, así que la vista seguiría viendo un `Identificado` vacío y el usuario nunca quedaría identificado. Hay que inyectar `Identificado` en `LoginJB` (`@Inject`) y llamar a `setUsuario(...)`. El `logout()` con `session.invalidate()` sigue siendo válido porque también destruye el contexto de sesión de CDI. `FiltroAcceso` lee el mismo atributo, así que también debe obtener `Identificado` por inyección.

Para que los beans de sesión sean serializables (requisito de CDI para ámbitos con pasivación), `Articulo` y `Usuario` deben implementar `Serializable` y el campo `AccesoDatos oAD` marcarse `transient`.

### Validadores y convertidores

- `@FacesValidator("modelo.ValidarUsuarioNombre")`, `("modelo.ValidarUsuarioPsswd")` y `("modelo.ValidarFechaSalida")` se mantienen con el mismo id; solo cambia el paquete.
- Convertidores estándar usados: `f:convertNumber` (precio, moneda) y `f:convertDateTime` (fecha de salida). Validadores estándar: `required`, `f:validateLength`. No necesitan cambios.

### Descriptores

| Archivo | Acción |
|---|---|
| `web.xml` | Migrar a Servlet 6.0 / `jakarta.faces.*`. Se conserva el mapeo `/faces/*`, el `welcome-file` y el timeout de 30 min |
| `beans.xml` | No existe. Crear con `bean-discovery-mode="annotated"` (Jakarta EE 10, versión 4.0) |
| `faces-config.xml` | No existe; la navegación es implícita (`return "index"`, `action="articuloEdicion"`). Crear vacío versión 4.0 solo para declarar la versión de Faces |
| `persistence.xml` | No existe: el proyecto no usa JPA |
| `META-INF/context.xml` | Exclusivo de Tomcat. Sustituir por `glassfish-web.xml` |
| `glassfish-web.xml` | Nuevo, con `context-root=/proyectoUII` para conservar las URLs |

## 5. Base de datos

- `creacion.sql` es compatible con PostgreSQL actual (tipos `varchar`, `text`, `float4`, `int4`, `int2`, `date`). No hay índices aparte de las llaves primarias.
- `creacion.sql` crea las tablas antes que el usuario `usrtiendasw` y deja comentada la creación de la BD; hay que ejecutarlo en orden: crear usuario, crear BD, crear tablas y permisos.
- `llenado.sql` estaba guardado en LATIN1 (los acentos se ven corruptos en UTF-8). Se convirtió a UTF-8 y empieza con `SET client_encoding = 'UTF8';` para que la carga sea correcta aunque la BD sea LATIN1.
- **Error en los datos iniciales:** se inserta el usuario `opp026` (tipo 1) pero el cliente se inserta con clave `opp`, que no existe en `usuario`. La llave foránea `FKcliente229643` rechaza el registro, así que en la versión original el cliente de prueba no queda creado y solo puede entrar `admin`. Se propone corregir la clave del cliente a `opp026` sin tocar el esquema.
- PostgreSQL 14+ usa `scram-sha-256`; con el driver nuevo no hay problema.

## 6. Comportamientos heredados que se van a conservar

Se documentan para que no se confundan con errores de la migración:

- `Articulo.modificar()` suma un día a la fecha antes de guardar. Compensa que `f:convertDateTime` usa GMT por omisión. Faces 4 mantiene ese comportamiento, así que el ajuste se conserva.
- Los patrones de fecha `yyy-MM-dd` y `YYYY-MM-dd` (año de semana) se dejan igual. El formulario de alta usa `YYYY-MM-dd`, por lo que fechas cercanas a fin o inicio de año pueden guardarse desplazadas (p. ej. 2020-02-15 queda como 2019-12-29).
- En `login.xhtml` (vista y plantilla) `f:validateLength` lleva un atributo `rendered` que ese tag no admite. Faces 4 lo registra como SEVERE al renderizar el login (`Unhandled by MetaTagHandler`), pero la validación funciona. Se deja igual que el original.
- Entrar a `articuloEdicion` sin operación seleccionada imprime trazas de `Articulo.buscar` en el log por el `printStackTrace` de `EdicionArticulo.getArticulo()`.
- `FiltroAcceso` no está registrado en `web.xml` ni anotado, por lo que nunca se ejecuta. El control de acceso real está en las vistas (`c:when ... oIdentificado.administrador`). Se migra el código, pero no se activa.
- `registrarCliente.xhtml` no está enlazado en el menú, su botón navega a `clienteRegistrado` (no existe) y `Cliente.insertar()` tiene un SQL inválido. Es funcionalidad que quedó a medias en 2012 y no forma parte de los requisitos.
- `consultarCatalogo_1.xhtml` (maqueta HTML estática) y `consultarCatalogo_2.xhtml` (versión previa que apunta a `usuarioEdicion` y `cveArticulo`, que no existen) no se usan.
- Las consultas se arman concatenando cadenas (riesgo de inyección SQL) y las contraseñas están en texto plano. Cambiarlo altera la capa de datos original; se deja anotado como deuda técnica.
- Hay recursos duplicados (`*_1.*`, `images2/`, `top - copia.jpg`, `b_c - ¬«»¿´.png`) que no afectan el funcionamiento.

## 7. Plan de migración

Prioridad 1 es bloqueante para compilar o desplegar.

| # | Paso | Prioridad | Esfuerzo |
|---|---|---|---|
| 1 | Pasar de Ant/NetBeans a Maven (`war`, `release 17`) con estructura estándar `src/main/java` y `src/main/webapp`. Dependencias: `jakarta.jakartaee-web-api 10.0.0` (provided) y `postgresql 42.7.x` | 1 | 2 h |
| 2 | Quitar del WAR los jars de JSF 2.0, JSTL 1.1 y el driver 9.1 | 1 | 0.5 h |
| 3 | Cambiar imports `javax.*` por `jakarta.*` en las 8 clases | 1 | 1 h |
| 4 | Sustituir `@ManagedBean` por `@Named` + ámbitos CDI, inyectar `Identificado` en `LoginJB` y `FiltroAcceso`, hacer serializables `Articulo` y `Usuario` | 1 | 2 h |
| 5 | Actualizar `web.xml`, crear `beans.xml`, `faces-config.xml` y `glassfish-web.xml`, quitar `context.xml` | 1 | 1 h |
| 6 | Cambiar namespaces en los 16 `.xhtml` | 1 | 1 h |
| 7 | Limpiar APIs deprecadas de `AccesoDatos` y tipar los validadores | 2 | 0.5 h |
| 8 | Leer URL, usuario y contraseña de la BD de variables de entorno, con los valores originales como respaldo | 2 | 0.5 h |
| 9 | Scripts SQL: orden de ejecución, codificación y corrección del cliente de prueba | 2 | 1 h |
| 10 | Entorno de pruebas con Docker (PostgreSQL + GlassFish 7) y despliegue | 2 | 1.5 h |
| 11 | Pruebas de regresión: inicio, catálogo público, login admin/cliente, alta, modificación, baja lógica, validadores, convertidores, logout | 1 | 2 h |
| | **Total Fase 2** | | **~13 h** |

Después: Fase 3 (extensión funcional) entre 4 y 8 h según la opción, y Fase 4 (documentación y `.gitignore`) alrededor de 2 h.

### Decisiones técnicas propuestas

- **Servidor:** GlassFish 7.1.1. Implementa Jakarta EE 10 (Faces 4.0, CDI 4.0, Servlet 6.0) y corre en JDK 17. GlassFish 8 exige JDK 21, por lo que no cumple el requisito de Java 17.
- **Construcción:** Maven. El proyecto Ant depende del IDE y de rutas de la máquina original; con Maven se compila desde cualquier equipo o CI con `mvn package`.
- **Acceso a datos:** se conserva `AccesoDatos` con JDBC directo. Pasar a JPA o a un pool JNDI de GlassFish cambiaría la arquitectura sin que lo pida ningún requisito.
- **Entorno de pruebas:** Docker. La compilación y las pruebas usan las imágenes `maven:3.9-eclipse-temurin-17`, `postgres:16` y GlassFish 7.1.1 sobre `eclipse-temurin:17-jdk`; el `docker-compose.yml` levanta todo con un comando.
