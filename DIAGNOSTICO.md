# Diagnóstico de migración

## Alcance y estado

Se revisaron `Proy U2.pdf` y las 782 entradas de `Proyecto.rar`. El PDF describe un proyecto NetBeans de JSF con inicio de sesión, gestión lógica de productos para administradores, consulta de catálogo y scripts PostgreSQL. Los adjuntos originales no se modificaron; el RAR se extrajo en este workspace para inspección.

Esta fase es únicamente diagnóstica: no se migraron APIs ni se cambió el comportamiento de la aplicación. La copia extraída solo recibió una limpieza de credenciales/datos de demostración para que no entren al repositorio. Los valores originales permanecen en el RAR de referencia.

## Estructura original

- `proyectoUII/`: aplicación web NetBeans/Ant. No hay `pom.xml` ni pruebas automatizadas.
  - `src/java/modelo/`: seis clases de dominio/acceso a datos; subpaquetes `jbs/` (cuatro Managed Beans), `validadores/` (tres validadores) y `filtro/` (un filtro Servlet).
  - `web/`: siete páginas XHTML, nueve fragmentos/plantillas Facelets, CSS, JavaScript, imágenes, `WEB-INF/web.xml` y `META-INF/context.xml`.
  - `nbproject/`: metadatos de NetBeans; `nbproject/private/` contiene configuración local de una estación antigua.
  - `build/` y `dist/`: salida generada, bibliotecas y WAR compilado; no son fuentes.
- `script/`: `creacion.sql` y `llenado.sql`.
- `VP/`: un proyecto Visual Paradigm y dos copias de respaldo.
- `imagenes/`: siete imágenes de diagramas.

## Dependencias y plataforma heredadas

| Componente | Evidencia/version | Situación frente al destino |
|---|---|---|
| Java | NetBeans fija `javac.source=1.6`, `javac.target=1.6`, plataforma `JDK_1.6` | El nivel de compilación debe pasar a Java 17. |
| Servidor | NetBeans declara `Tomcat 7.0.27`; proyecto web `1.6-web`; Ant mínimo 1.6.5 | Incompatible como base de despliegue Jakarta EE 10; reemplazar el empaquetado/despliegue por Maven y GlassFish 7.1.1. |
| Mojarra / JSF | `jsf-api.jar` y `jsf-impl.jar`: 2.1.1-FCS (JSF 2.1) | Sustituir por Faces 4.0 provisto por GlassFish; no empaquetar otra implementación/API en `WEB-INF/lib`. |
| JSTL | `jstl.jar` API 1.1.2 y `standard.jar` implementación 1.1.2 (JSTL 1.1) | Obsoletos para EE 10; usar la implementación Jakarta Tags suministrada por el servidor. |
| PostgreSQL JDBC | `postgresql-9.1-901.jdbc4.jar` | Driver de 2012/JDBC 4; seleccionar una versión actual compatible con Java 17 y PostgreSQL objetivo. |
| Build | Apache Ant/NetBeans; no existe descriptor Maven | Crear `pom.xml`, coordenadas, empaquetado WAR y dependencias con alcance apropiado. |

GlassFish 7.1 requiere Java 17 o superior y Jakarta Faces 4.0 es la versión de Faces para Jakarta EE 10. Referencias: [notas de GlassFish 7.1.1](https://glassfish.org/docs/7.1.1/release-notes.html) y [especificación Jakarta Faces 4.0](https://jakarta.ee/specifications/faces/4.0/).

## Migración `javax` → `jakarta`

En las fuentes Java se encontraron referencias `javax.faces.*` en `LoginJB`, `ConsultaArticulos`, `EdicionArticulo`, `Identificado` y los tres validadores; `FiltroAcceso` importa `javax.servlet.*` y `javax.servlet.http.*`. No se encontraron imports Java `javax.persistence` ni otros paquetes empresariales en el código fuente. `java.sql` no forma parte del cambio de namespace.

También requieren conversión:

- `web/WEB-INF/web.xml`: descriptor Servlet 3.0 con `javax.faces.PROJECT_STAGE` y `javax.faces.webapp.FacesServlet`; pasar al esquema Jakarta EE 10/Servlet 6.0 y nombres `jakarta.faces.*`.
- Las 16 fuentes XHTML: los namespaces `java.sun.com/jsf/{facelets,html,core}` y el URI JSTL antiguo. Faces 4 renombró los URN de tags a `jakarta.faces.*` y eliminó los Managed Beans nativos `@ManagedBean`.
- `web/META-INF/context.xml`: descriptor específico de Tomcat; no es una configuración portable de GlassFish.
- NetBeans Ant/NetBeans XML: reemplazarlos por Maven/configuración de despliegue, no migrarlos como descriptores de ejecución.

## Clases y vistas que requieren intervención

- Managed Beans: `LoginJB` (request), `ConsultaArticulos` (request), `EdicionArticulo` (session), `Identificado` (session). `@ManagedBean` y los scopes de `javax.faces.bean` desaparecieron en Faces 4; migrar a CDI (`@Named` y scopes CDI) preservando nombres EL y duración.
- Validadores JSF: `ValidarFechaSalida`, `ValidarUsuarioNombre`, `ValidarUsuarioPsswd`. Cambiar imports y tipos a Jakarta Faces y comprobar firmas/registro.
- Filtro Servlet: `FiltroAcceso`; migrar a `jakarta.servlet.*`. No aparece declarado ni mapeado en `web.xml`, por lo que actualmente no está aplicando la protección que su nombre sugiere.
- Vistas: `articuloEdicion.xhtml`, `consultarCatalogo*.xhtml`, `login.xhtml`, `registrarCliente.xhtml`, `index.xhtml` y las nueve plantillas de `WEB-INF/facelets/templates/`. Además de URN, hay usos mezclados de EL `${...}` y `#{...}` con tags JSTL `c:choose/c:if`; validar su evaluación/estado en Faces 4. Las variantes `_1` y `_2` parecen copias/iteraciones antiguas y requieren decidir cuál es canónica antes de tocarlas.
- `registrarCliente.xhtml` no tiene bean de respaldo visible y apunta a una navegación `clienteRegistrado` que no aparece entre las vistas; actualmente parece una pantalla incompleta, no una operación conectada al backend.

No existe `faces-config.xml`; la configuración de Faces se concentra en anotaciones y `web.xml`.

## PostgreSQL: scripts y modelo

`creacion.sql` define `articulo`, `cliente`, `venta`, `direccion` y `usuario`, con claves primarias y foráneas. No declara índices explícitos (las PK sí generan sus índices; PostgreSQL no crea automáticamente índices en las columnas FK). La instrucción para crear la base está comentada: el script presupone que la base ya existe y que se ejecuta en ella.

Riesgos e inconsistencias observados:

- `llenado.sql` inserta un usuario y luego un cliente con claves distintas, incompatible con la FK `cliente.clave → usuario.clave`; la carga completa puede fallar.
- `venta` usa `articuloclave` como PK, limitando el modelo a una venta por artículo; revisar cardinalidades antes de portar los datos.
- El tercer artículo tiene año `1012` en la fecha de salida, probable errata que debe confirmarse.
- `precio float4`, `int2/int4` y la marca de baja lógica son válidos en PostgreSQL, pero conviene revisar precisión, restricciones y tipos al validar el esquema.
- La base se crea como `LATIN1`, mientras `llenado.sql` no es UTF-8 y el proyecto declara fuentes UTF-8; riesgo de corrupción de acentos al importar/migrar.
- Las contraseñas se almacenan/validan como texto plano y hay credenciales en el código y scripts originales. También hay datos de contacto de ejemplo. En la copia que se incluirá en Git esos valores fueron sustituidos por marcadores/datos neutros; no se cambiaron las reglas funcionales ni el original RAR.
- El acceso a datos construye SQL concatenando entradas, gestiona conexiones manualmente y usa `finalize()` para cerrar una conexión; son riesgos de seguridad y compatibilidad que deben considerarse antes de desplegar, aunque su corrección funcional queda fuera de este diagnóstico.

## Incompatibilidades y riesgos prioritarios

1. Bloqueo de compilación/despliegue: bytecode Java 6, APIs `javax`, JSF 2.1 y runtime Tomcat 7 frente al stack Jakarta EE 10.
2. `@ManagedBean` fue eliminado en Faces 4: cambiar solo los imports no bastará; el ciclo CDI y las expresiones EL deben seguir funcionando.
3. Las bibliotecas JSF/JSTL antiguas están empaquetadas en `build`, y no deben duplicarse con los módulos que ofrece GlassFish.
4. El `context.xml` y referencias absolutas de NetBeans son específicas del entorno anterior.
5. El filtro no registrado deja una brecha entre la intención de control de acceso y su configuración real.
6. La carga PostgreSQL puede fallar por la FK y la codificación; hay que fijar un entorno/versión de servidor PostgreSQL para ensayar antes de aceptar cambios de esquema.
7. El acceso a datos concatenado, credenciales en texto plano y el cierre con `finalize()` son riesgos importantes, independientes del cambio de namespace.

## Plan de migración propuesto

Estimación para una persona desarrolladora, con PostgreSQL y GlassFish disponibles; no incluye rediseño funcional ni pruebas con usuarios:

| Prioridad | Trabajo | Esfuerzo |
|---|---|---:|
| P0 | Baseline reproducible: Maven/WAR, Java 17, dependencias EE 10 con APIs del servidor en `provided`, y despliegue vacío en GlassFish 7.1.1. | 1–2 días |
| P1 | Migrar imports, Managed Beans a CDI, scopes, validadores, filtro y `web.xml`; confirmar qué protección se necesita sin añadir funciones. | 1–2 días |
| P1 | Migrar URN de Facelets/JSF/JSTL y revisar las 16 vistas/plantillas y las copias `_1`/`_2`. | 0.5–1 día |
| P1 | Actualizar el driver PostgreSQL, conectar/configurar el acceso y validar DDL, semillas y codificación sobre la versión acordada. | 1–1.5 días |
| P2 | Pruebas de compilación, despliegue y humo para login, catálogo y operaciones de producto; verificar errores y logs. | 1–1.5 días |

**Total estimado: 4.5–8 días.** La corrección de SQL concatenado, almacenamiento de contraseñas y modelo de ventas puede requerir trabajo adicional y debe priorizarse antes de exponer la aplicación; no se ejecutó en esta fase.

## Trabajo de repositorio realizado

- Se extrajo el RAR en el workspace conservando su estructura; los adjuntos originales de Descargas quedaron intactos.
- Se creó `.gitignore` para salidas compiladas/despliegue, configuración local de NetBeans y material de credenciales.
- Se preparó el primer commit con las fuentes y materiales originales, excluyendo `build/`, `dist/`, JAR/WAR/clases y configuración privada. Los literales de credenciales y datos de contacto de prueba se sustituyeron únicamente en los archivos rastreados.
- No se añadió `pom.xml` ni se migró código; esos cambios quedan para la siguiente fase.
