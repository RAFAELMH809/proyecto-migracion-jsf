# Proyecto UII

Aplicación Jakarta EE 10 con Jakarta Faces 4.0 para GlassFish 7.1.1. El WAR se construye con Java 17 y Maven; GlassFish proporciona las APIs y la implementación de Jakarta EE.

## Construcción

Requisitos: JDK 17 y Maven 3.8 o posterior.

```powershell
mvn clean package
```

El artefacto se genera en `target/proyectoUII.war`. Desplegarlo en Eclipse GlassFish 7.1.1 usando Java 17.

## PostgreSQL

Crear primero una base PostgreSQL vacía con codificación UTF-8 (por ejemplo, `CREATE DATABASE tiendasw WITH ENCODING 'UTF8';`) y ejecutar, en ese orden, `script/creacion.sql` y `script/llenado.sql` con una cuenta administradora. El rol `usrtiendasw` se crea sin contraseña; asígnale una mediante `\password usrtiendasw` en `psql` antes de habilitar el acceso de la aplicación.

Configurar estas variables de entorno para el proceso de GlassFish antes de iniciarlo:

- `TIENDASW_DB_URL`, por ejemplo `jdbc:postgresql://localhost:5432/tiendasw`
- `TIENDASW_DB_USER`, por ejemplo `usrtiendasw`
- `TIENDASW_DB_PASSWORD`, contraseña configurada en PostgreSQL

No se incluyen contraseñas reales en el repositorio. La carga crea cuentas demostrativas (`admin` y `opp026`, ambas con contraseña temporal `CAMBIAR`); reemplazar esas contraseñas antes de cualquier uso no local. `llenado.sql` inserta la ficha del cliente con la misma clave que su usuario. La fecha del producto SW00003 se corrigió provisionalmente a 2012; confirmar el año con la fuente de negocio.

La autenticación heredada aún compara contraseñas de usuarios en texto plano y el filtro existente permanece sin registrar; no exponer la aplicación fuera de un entorno local controlado hasta resolver esos riesgos en una fase posterior.

GlassFish requiere que el driver PostgreSQL esté disponible para el proceso del servidor si se configura un pool JDBC. Esta aplicación carga el driver incluido en el WAR mediante JDBC; no necesita un pool GlassFish configurado.

## Pruebas automatizadas

Las pruebas unitarias se ejecutan con Surefire. Para ejecutar la suite y generar el reporte HTML de JaCoCo:

```powershell
mvn clean verify
```

El reporte se genera en `target/site/jacoco/index.html`. Para ejecutar también las pruebas de integración se requiere Docker Desktop. El script `script/pruebas-postgres.ps1` inicia un contenedor temporal con PostgreSQL 16, crea una base **exclusiva y desechable** llamada `tiendasw_test`, configura `TIENDASW_TEST_DB_URL`, `TIENDASW_TEST_DB_USER` y `TIENDASW_TEST_DB_PASSWORD` solo durante la ejecución, y elimina el contenedor al terminar:

```powershell
.\script\pruebas-postgres.ps1
```

El contenedor publica PostgreSQL en un puerto local temporal y no conserva un volumen. La suite crea y elimina el esquema `tiendasw_it`; no apuntes la configuración manual a `tiendasw` ni a una base con datos que quieras conservar. El reporte JaCoCo de la suite completa queda en `target/site/jacoco/index.html`.

Si ya tienes una instancia PostgreSQL 16 desechable, también puedes configurar las variables para una sola sesión de PowerShell y activar Failsafe manualmente:

```powershell
$env:TIENDASW_TEST_DB_URL = 'jdbc:postgresql://localhost:5432/tiendasw_test?currentSchema=tiendasw_it'
$env:TIENDASW_TEST_DB_USER = '<usuario_de_pruebas>'
$env:TIENDASW_TEST_DB_PASSWORD = '<contraseña_de_pruebas>'
mvn clean verify -Ppostgres-integration
```

Las pruebas de integración del catálogo cargan más de diez artículos, incluidos registros con baja lógica, para verificar filtros combinados, recuento y paginación.

## Catálogo

El catálogo permite buscar por coincidencia parcial del nombre sin distinguir mayúsculas y minúsculas, y combinar filtros de marca y categoría leídos de PostgreSQL. Muestra diez artículos por página, ordenados por nombre y clave, junto con el total; las consultas excluyen los artículos con baja lógica.

### Cargar 21 productos adicionales

Después de crear la base y cargar los cuatro productos originales, conecta pgAdmin a esa base, abre **Tools > Query Tool**, carga `script/catalogo_21_productos.sql` y ejecútalo con **F5**. El script inserta las claves `SW00005` a `SW00025` y omite claves ya existentes; no se ejecuta durante la compilación ni el despliegue. En la base inicial, el catálogo queda con 25 productos activos.

Las imágenes correspondientes están en `src/main/webapp/imagenes` como `SW00005.jpg` a `SW00025.jpg`. Sus nombres coinciden con la columna `imagen`, que la vista del catálogo usa para resolver la ruta. Son ilustraciones originales creadas para el proyecto, sin imágenes de terceros; se guardaron como JPEG optimizados a 224 x 280 píxeles.
