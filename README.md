# Proyecto UII

Aplicación web de catálogo y venta de software, migrada a Jakarta EE 10 con Jakarta Faces 4.0. Se empaqueta como WAR para Eclipse GlassFish 7.1.1 y utiliza PostgreSQL.

## Requisitos y versiones

- JDK 17.
- Apache Maven 3.8 o posterior.
- Eclipse GlassFish 7.1.1 ejecutándose con Java 17.
- PostgreSQL 16 para la base de la aplicación.
- Docker Desktop para ejecutar la suite de integración mediante el script incluido.

Versiones principales fijadas en `pom.xml`: Jakarta EE API 10.0.0, PostgreSQL JDBC 42.7.15, JUnit 5.12.2, Mockito 5.17.0, JaCoCo 0.8.13 y plugins Maven Compiler 3.13.0, Surefire/Failsafe 3.5.3 y WAR 3.4.0. La API Jakarta EE se proporciona por GlassFish; el driver JDBC de PostgreSQL se empaqueta con la aplicación.

## Configuración de PostgreSQL

Crear la base de datos `tiendasw` con codificación UTF-8. En PowerShell, por ejemplo:

```powershell
createdb -U postgres -E UTF8 tiendasw
psql -U postgres -d tiendasw -f script\creacion.sql
```

`creacion.sql` crea las tablas y el rol de aplicación `usrtiendasw`; ejecútalo con una cuenta administradora. Asigna una contraseña al rol desde `psql` (`\password usrtiendasw`) y después carga los datos:

```powershell
psql -U postgres -d tiendasw -f script\llenado.sql
psql -U postgres -d tiendasw -f script\catalogo_21_productos.sql
```

`llenado.sql` carga los cuatro productos iniciales y las cuentas de demostración. `catalogo_21_productos.sql` agrega de forma idempotente los productos `SW00005` a `SW00025`; con los cuatro iniciales, el catálogo queda con **25 productos activos**.

El rol `usrtiendasw` se crea sin contraseña. Asígnale una con `\password usrtiendasw` desde `psql`; no guardes contraseñas reales en los scripts ni en el repositorio. La aplicación lee las variables de entorno del proceso GlassFish:

- `TIENDASW_DB_URL`, por ejemplo `jdbc:postgresql://localhost:5432/tiendasw`.
- `TIENDASW_DB_USER`, por ejemplo `usrtiendasw`.
- `TIENDASW_DB_PASSWORD`, contraseña configurada para ese rol.

Configúralas antes de iniciar o reiniciar GlassFish para que el proceso las herede. La aplicación abre conexiones JDBC directamente; no requiere configurar un pool en GlassFish.

### Cuentas de demostración

La carga inicial crea `admin` (administrador) y `opp026` (cliente); ambas tienen la contraseña temporal de demostración `CAMBIAR`. Sustituye esas contraseñas por otras antes de compartir el entorno y no reutilices credenciales personales o de producción. No se incluyen credenciales reales en el repositorio.

## Compilación y despliegue en GlassFish

Desde la raíz del proyecto:

```powershell
mvn clean package
```

El WAR generado es `target/proyectoUII.war`. Configura las variables `TIENDASW_DB_URL`, `TIENDASW_DB_USER` y `TIENDASW_DB_PASSWORD` en la sesión que se utilizará para iniciar GlassFish, e inicia el dominio:

```powershell
$env:TIENDASW_DB_URL = 'jdbc:postgresql://localhost:5432/tiendasw'
$env:TIENDASW_DB_USER = 'usrtiendasw'
$env:TIENDASW_DB_PASSWORD = '<contraseña_configurada_en_PostgreSQL>'
& "$env:GLASSFISH_HOME\bin\asadmin.bat" start-domain
```

Despliega el WAR con:

```powershell
& "$env:GLASSFISH_HOME\bin\asadmin.bat" deploy target\proyectoUII.war
```

También se puede desplegar `target/proyectoUII.war` desde la consola de administración de GlassFish. Con la configuración predeterminada, la aplicación queda disponible en `http://localhost:8080/proyectoUII/faces/index.xhtml`.

## Catálogo: filtros y paginación

El catálogo permite buscar por una parte del nombre sin distinguir mayúsculas y minúsculas, y combinar la búsqueda con filtros de marca y categoría. Las opciones de marca y categoría se consultan en PostgreSQL. Se muestran diez productos por página, ordenados por nombre y clave, con el total de resultados; los productos con baja lógica no aparecen. La suite de integración comprueba las combinaciones de filtros, el recuento y la paginación con más de diez registros.

Las portadas de los productos añadidos están en `src/main/webapp/imagenes` como `SW00005.jpg` a `SW00025.jpg`.

## Consideraciones de seguridad

La autenticación heredada compara contraseñas en texto plano y el filtro de acceso existente no está registrado. Mantén la aplicación en un entorno local controlado y no la expongas fuera de él; las cuentas y contraseñas de demostración no son adecuadas para producción.

## Pruebas automatizadas

Las pruebas unitarias se ejecutan con Surefire; para ejecutarlas y generar el reporte JaCoCo:

```powershell
mvn clean verify
```

El reporte HTML se genera en `target/site/jacoco/index.html`. Para ejecutar también las pruebas de integración contra PostgreSQL temporal, se requiere Docker Desktop:

```powershell
.\script\pruebas-postgres.ps1
```

El script genera una contraseña aleatoria para un contenedor temporal con PostgreSQL 16, asigna un puerto local dinámico ligado a `127.0.0.1` y crea la base desechable `tiendasw_test`. Configura las variables de prueba solo mientras Maven corre, ejecuta `mvn clean verify -Ppostgres-integration` y elimina el contenedor y las variables al terminar. Las pruebas crean y eliminan el esquema `tiendasw_it`; no apuntes la configuración manual a `tiendasw` ni a una base con datos que quieras conservar.

Para una instancia PostgreSQL 16 desechable propia, exporta en la sesión de PowerShell las variables siguientes y activa el perfil de integración:

```powershell
$env:TIENDASW_TEST_DB_URL = 'jdbc:postgresql://localhost:5432/tiendasw_test?currentSchema=tiendasw_it'
$env:TIENDASW_TEST_DB_USER = '<usuario_de_pruebas>'
$env:TIENDASW_TEST_DB_PASSWORD = '<contraseña_de_pruebas>'
mvn clean verify -Ppostgres-integration
```

Los valores entre `<...>` son marcadores que debes reemplazar; no uses credenciales reales o una base de datos con información que quieras conservar.

### Resultados verificados

La última ejecución de `.\script\pruebas-postgres.ps1` aprobó **42 pruebas unitarias** y **12 pruebas de integración**, sin fallos ni errores. El reporte JaCoCo de esa ejecución registró:

- Instrucciones: **97.45%**.
- Líneas: **97.70%**.
- Ramas: **88.07%**.

La base de pruebas se ejecuta en un contenedor desechable y el informe queda en `target/site/jacoco/index.html`.
