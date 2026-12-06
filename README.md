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
