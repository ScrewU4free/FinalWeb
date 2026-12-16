# SOFT W-LEARN - Tienda de software (proyectoUII)

Aplicación web JSF de 2012 (Instituto Tecnológico de Orizaba, Maestría en Sistemas Computacionales, Lenguajes Web, semestre agosto-diciembre 2012, Proyecto 2), migrada a Java 17 y Jakarta EE 10.

Funcionalidades:

- Plantillas Facelets para la estructura de todas las páginas.
- Login y manejo de sesión.
- Catálogo de productos de consulta pública.
- Altas, bajas lógicas y cambios de productos, solo para el administrador autenticado.
- Convertidores, validadores estándar y validadores propios.
- Panel de estadísticas con gráficos (nuevo, solo administrador).

## Tecnologías

| Componente | Original (2012) | Actual |
|---|---|---|
| JDK | 1.6 | 17 |
| Framework web | JSF 2.0 (Mojarra empaquetado) | Jakarta Faces 4.0 (Mojarra 4, incluido en GlassFish) |
| Beans | Managed beans | CDI (`@Named` y ámbitos de `jakarta.enterprise.context`) |
| Servidor | Tomcat 7 | GlassFish 7.1.1 |
| Construcción | Ant / NetBeans | Maven |
| Driver PostgreSQL | 9.1 | 42.7.15 |
| Gráficos | - | Chart.js 4.4.7 (en `src/main/webapp/js`) |

## Requisitos

- JDK 17
- Maven 3.9 o superior
- GlassFish 7.1.x
- PostgreSQL 14 o superior (probado con 16)

Como alternativa basta Docker con Docker Compose: no hace falta instalar nada más.

## Inicio rápido con Docker

```
docker compose up -d --build
```

La aplicación queda en `http://localhost:8080/proyectoUII/`.

Se levantan dos servicios: `db` (PostgreSQL 16, que carga `script/creacion.sql` y `script/llenado.sql` automáticamente la primera vez) y `web` (GlassFish 7.1.1 con el war ya desplegado). La base de datos también se expone en el puerto 5432.

Para borrar los datos y empezar de cero:

```
docker compose down -v
```

## Instalación manual

### Base de datos

Como usuario `postgres`:

```sql
CREATE DATABASE tiendasw ENCODING 'LATIN1' LC_COLLATE 'C' LC_CTYPE 'C' TEMPLATE template0;
```

```
psql -U postgres -d tiendasw -f script/creacion.sql
psql -U postgres -d tiendasw -f script/llenado.sql
```

`creacion.sql` crea las tablas, el usuario `usrtiendasw` y sus permisos. `llenado.sql` carga los datos iniciales.

### Conexión

La aplicación lee la conexión de las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`. Si no existen usa `jdbc:postgresql://localhost/tiendasw`, `usrtiendasw` y `usrtiendasw`. Deben estar definidas en el entorno del proceso de GlassFish antes de ejecutar `start-domain`.

### Compilación

```
mvn clean package
```

Genera `target/proyectoUII.war`.

### Despliegue

```
asadmin start-domain
asadmin deploy target/proyectoUII.war
```

También se puede copiar el war a `domains/domain1/autodeploy/`. El context root es `/proyectoUII` (definido en `WEB-INF/glassfish-web.xml`), así que la aplicación queda en `http://localhost:8080/proyectoUII/`.

## Credenciales de prueba

| Usuario | Contraseña | Perfil |
|---|---|---|
| `admin` | `123456` | Administrador: altas, bajas, cambios y estadísticas |
| `opp026` | `123456` | Cliente |

## Uso

1. El catálogo se puede consultar sin iniciar sesión.
2. Con `admin`, cada producto del catálogo muestra los botones Modificar y Eliminar (baja lógica), y al final de la lista aparece Agregar.
3. Con `admin`, el menú incluye la opción Estadísticas: resumen del inventario y gráficos por categoría y por artículo.
4. Logout cierra la sesión.

## Estructura del proyecto

```
src/main/java/modelo        Acceso a datos y clases del modelo
    jbs                     Beans (login, catálogo, edición, estadísticas)
    validadores             Validadores propios
    filtro                  Filtro de acceso
src/main/webapp             Vistas .xhtml, estilos, imágenes y scripts
    WEB-INF/facelets/templates   Plantillas
script                      Scripts SQL de creación y llenado
docs                        Documentación técnica
imagenes                    Diagramas de diseño
VP                          Modelo de Visual Paradigm
```

## Decisiones técnicas

- Maven en lugar de Ant: el proyecto original dependía del IDE y de rutas de la máquina de origen.
- GlassFish 7.1: implementa Jakarta EE 10 y corre en JDK 17. GlassFish 8 exige JDK 21.
- CDI con los mismos nombres EL que tenían los managed beans.
- `Identificado` se inyecta en `LoginJB` en lugar de guardarse a mano como atributo de sesión.
- Se conserva JDBC directo en `AccesoDatos`.
- Las URLs de `h:graphicImage` son absolutas porque Faces 4 ya no despacha recursos estáticos bajo `/faces/*`.
- `llenado.sql` está en UTF-8 y define `client_encoding` para cargarse bien en una base LATIN1.
- Chart.js se sirve localmente, sin CDN.

El detalle está en [docs/diagnostico.md](docs/diagnostico.md).

## Comportamientos heredados

Algunos comportamientos del proyecto de 2012 se conservaron tal cual y no son errores de la migración; están descritos en la [sección 6 de docs/diagnostico.md](docs/diagnostico.md#6-comportamientos-heredados-que-se-van-a-conservar).

## Créditos

Proyecto original de 2012. Diseño del sitio: Oscar Pulido Prieto (según el pie de página). Clase `AccesoDatos`: Beatriz A. Olivares Zepahua.
