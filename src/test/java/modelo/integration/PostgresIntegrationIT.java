package modelo.integration;

import java.lang.reflect.Field;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import modelo.AccesoDatos;
import modelo.Articulo;
import modelo.Cliente;
import modelo.Usuario;
import modelo.jbs.Identificado;
import modelo.jbs.LoginJB;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestMethodOrder(OrderAnnotation.class)
class PostgresIntegrationIT {
    private static final String DATABASE_NAME = "tiendasw_test";
    private static final String SCHEMA = "tiendasw_it";
    private static final LocalDate FECHA_INICIAL = LocalDate.of(2015, 3, 15);
    private static final String ADMIN_PASSWORD = "Admin123";
    private static final String CLIENT_PASSWORD = "Client123";

    private static String jdbcUrl;
    private static String databaseUser;
    private static String databasePassword;
    private static boolean esquemaCreado;

    @BeforeAll
    static void crearEsquemaAislado() throws Exception {
        jdbcUrl = variableObligatoria("TIENDASW_TEST_DB_URL");
        databaseUser = variableObligatoria("TIENDASW_TEST_DB_USER");
        databasePassword = variableObligatoria("TIENDASW_TEST_DB_PASSWORD");
        validarDestinoSeguro(jdbcUrl);

        try (Connection conexion = DriverManager.getConnection(
                     sinEsquemaActual(jdbcUrl), databaseUser, databasePassword);
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("CREATE SCHEMA IF NOT EXISTS " + SCHEMA);
            esquemaCreado = true;
            sentencia.execute("DROP TABLE IF EXISTS " + SCHEMA
                    + ".articulo, " + SCHEMA + ".cliente, " + SCHEMA + ".usuario CASCADE");
            sentencia.execute("CREATE TABLE " + SCHEMA + ".usuario ("
                    + "clave varchar(20) PRIMARY KEY, psswd varchar(12) NOT NULL, tipo int2 NOT NULL)");
            sentencia.execute("CREATE TABLE " + SCHEMA + ".cliente ("
                    + "clave varchar(20) PRIMARY KEY REFERENCES " + SCHEMA + ".usuario(clave), "
                    + "nombreUsuario varchar(20) NOT NULL, apellidoP varchar(20) NOT NULL, "
                    + "apellidoM varchar(20) NOT NULL, telefonoF varchar(10) NOT NULL, "
                    + "telefonoC varchar(10), correoE varchar(60) NOT NULL)");
            sentencia.execute("CREATE TABLE " + SCHEMA + ".articulo ("
                    + "clave varchar(7) PRIMARY KEY, nombre varchar(50) NOT NULL, "
                    + "marca varchar(50) NOT NULL, fechasalida date NOT NULL, tipo varchar(10) NOT NULL, "
                    + "precio float4 NOT NULL, existencia int4 NOT NULL, requisitosHW text NOT NULL, "
                    + "requisitosSW text NOT NULL, descripcion text NOT NULL, imagen varchar(20) NOT NULL, "
                    + "bajaLogica int2 NOT NULL)");
        }

        insertarUsuariosDePrueba();
        insertarArticuloDePrueba();
    }

    @AfterAll
    static void eliminarEsquemaDePruebas() throws SQLException {
        if (!esquemaCreado) {
            return;
        }
        try (Connection conexion = DriverManager.getConnection(
                     sinEsquemaActual(jdbcUrl), databaseUser, databasePassword);
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        }
    }

    @Test
    @Order(1)
    void conectaAlaBasePostgresqlDePruebas() throws Exception {
        try (AccesoDatos acceso = new AccesoDatos()) {
            assertNotNull(acceso.getConexion());
            assertFalse(acceso.getConexion().isClosed());
        }
    }

    @Test
    @Order(2)
    void autenticaAdministradorValido() throws Exception {
        Identificado identificado = new Identificado();
        LoginJB login = login("admin_test", ADMIN_PASSWORD, identificado);

        assertEquals("index", login.login());
        assertTrue(identificado.isAdministrador());
    }

    @Test
    @Order(3)
    void autenticaClienteValido() throws Exception {
        Identificado identificado = new Identificado();
        LoginJB login = login("client_test", CLIENT_PASSWORD, identificado);

        assertEquals("index", login.login());
        assertTrue(identificado.isCliente());
        assertEquals("Cliente", ((Cliente) identificado.getUsuario()).getNombreUsuario());
    }

    @Test
    @Order(4)
    void rechazaCredencialesInvalidas() throws Exception {
        Identificado identificado = new Identificado();
        LoginJB login = login("admin_test", "Incorrecta", identificado);

        assertEquals("failure", login.login());
        assertFalse(identificado.isIdentificado());
    }

    @Test
    @Order(5)
    void consultaElCatalogoSinProductosDadosDeBaja() throws Exception {
        Articulo[] catalogo = new Articulo().buscarTodos();

        assertEquals(25, catalogo.length);
        assertTrue(Arrays.stream(catalogo).anyMatch(articulo -> "SW00001".equals(articulo.getClave())));
        assertFalse(Arrays.stream(catalogo).anyMatch(articulo -> articulo.getBajaLogica() != 0));
    }

    @Test
    @Order(6)
    void registraUnProducto() throws Exception {
        Articulo articulo = articulo("SW00002", "Nuevo producto", LocalDate.of(2020, 6, 1));

        assertEquals(1, articulo.insertar());

        Articulo recuperado = new Articulo();
        recuperado.setClave("SW00002");
        assertTrue(recuperado.buscar());
        assertEquals("Nuevo producto", recuperado.getNombre());
        assertEquals("SW00002", recuperado.getImagen());
    }

    @Test
    @Order(7)
    void modificaElProductoYConservaSuFechaLocalDate() throws Exception {
        TimeZone zonaOriginal = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Honolulu"));
        try {
            Articulo articulo = new Articulo();
            articulo.setClave("SW00001");
            assertTrue(articulo.buscar());
            assertEquals(FECHA_INICIAL, articulo.getFechaSalida());

            articulo.setExistencia(25);
            assertEquals(1, articulo.modificar());

            Articulo actualizado = new Articulo();
            actualizado.setClave("SW00001");
            assertTrue(actualizado.buscar());
            assertEquals(25, actualizado.getExistencia());
            assertEquals(FECHA_INICIAL, actualizado.getFechaSalida());
        } finally {
            TimeZone.setDefault(zonaOriginal);
        }
    }

    @Test
    @Order(8)
    void eliminaLogicamenteUnProductoDelCatalogo() throws Exception {
        Articulo articulo = new Articulo();
        articulo.setClave("SW00002");

        assertEquals(1, articulo.eliminar());
        assertFalse(Arrays.stream(new Articulo().buscarTodos())
                .anyMatch(producto -> "SW00002".equals(producto.getClave())));
    }

    @Test
    @Order(9)
    void buscaPorNombreParcialIgnorandoMayusculas() throws Exception {
        Articulo catalogo = new Articulo();

        assertEquals(9, catalogo.contarCoincidencias("pRoDuCtO 0", null, null));
        assertEquals(9, catalogo.buscarPagina("pRoDuCtO 0", null, null, 0).length);
        assertEquals(0, catalogo.contarCoincidencias("no existe", null, null));
        assertEquals(0, catalogo.buscarPagina("no existe", null, null, 0).length);
    }

    @Test
    @Order(10)
    void combinaNombreMarcaYCategoriaYExcluyeBajasLogicas() throws Exception {
        Articulo catalogo = new Articulo();

        assertEquals(3, catalogo.contarCoincidencias("producto 0", "Nova", "Software"));
        Articulo[] resultados = catalogo.buscarPagina("producto 0", "Nova", "Software", 0);
        assertEquals(3, resultados.length);
        assertTrue(Arrays.stream(resultados).allMatch(articulo ->
                articulo.getNombre().toLowerCase(Locale.ROOT).contains("producto 0")
                        && "Nova".equals(articulo.getMarca())
                        && "Software".equals(articulo.getTipo())
                        && articulo.getBajaLogica() == 0));
    }

    @Test
    @Order(11)
    void paginaEnBloquesDeDiezConOrdenEstableYTotalCompleto() throws Exception {
        Articulo catalogo = new Articulo();
        Articulo[] primera = catalogo.buscarPagina(null, null, null, 0);
        Articulo[] segunda = catalogo.buscarPagina(null, null, null, 1);
        Articulo[] tercera = catalogo.buscarPagina(null, null, null, 2);

        assertEquals(10, primera.length);
        assertEquals(10, segunda.length);
        assertEquals(5, tercera.length);
        assertEquals(0, catalogo.buscarPagina(null, null, null, 3).length);
        assertEquals(25, catalogo.contarCoincidencias(null, null, null));

        List<Articulo> paginaCompleta = new ArrayList<>();
        paginaCompleta.addAll(Arrays.asList(primera));
        paginaCompleta.addAll(Arrays.asList(segunda));
        paginaCompleta.addAll(Arrays.asList(tercera));
        for (int indice = 1; indice < paginaCompleta.size(); indice++) {
            Articulo anterior = paginaCompleta.get(indice - 1);
            Articulo actual = paginaCompleta.get(indice);
            int comparacionNombre = anterior.getNombre().compareTo(actual.getNombre());
            assertTrue(comparacionNombre < 0
                    || (comparacionNombre == 0 && anterior.getClave().compareTo(actual.getClave()) < 0));
        }
    }

    @Test
    @Order(12)
    void opcionesDeFiltroProvienenSoloDeArticulosActivos() throws Exception {
        Articulo catalogo = new Articulo();

        assertEquals(List.of("Nova", "Orion"), catalogo.buscarMarcas());
        assertEquals(List.of("Accesorios", "Software", "Utilidades"), catalogo.buscarCategorias());
    }

    private static void insertarUsuariosDePrueba() throws SQLException {
        try (Connection conexion = conexionDeAplicacion();
             PreparedStatement usuario = conexion.prepareStatement(
                     "INSERT INTO usuario (clave, psswd, tipo) VALUES (?, ?, ?)");
             PreparedStatement cliente = conexion.prepareStatement(
                     "INSERT INTO cliente (clave, nombreUsuario, apellidoP, apellidoM, "
                             + "telefonoF, telefonoC, correoE) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            usuario.setString(1, "admin_test");
            usuario.setString(2, ADMIN_PASSWORD);
            usuario.setInt(3, 0);
            usuario.executeUpdate();

            usuario.setString(1, "client_test");
            usuario.setString(2, CLIENT_PASSWORD);
            usuario.setInt(3, 1);
            usuario.executeUpdate();

            cliente.setString(1, "client_test");
            cliente.setString(2, "Cliente");
            cliente.setString(3, "Prueba");
            cliente.setString(4, "Automatizada");
            cliente.setString(5, "5550000000");
            cliente.setString(6, null);
            cliente.setString(7, "cliente@example.invalid");
            cliente.executeUpdate();
        }
    }

    private static void insertarArticuloDePrueba() throws SQLException {
        try (Connection conexion = conexionDeAplicacion();
             PreparedStatement articulo = conexion.prepareStatement(
                     "INSERT INTO articulo (clave, nombre, marca, fechasalida, tipo, precio, existencia, "
                             + "requisitosHW, requisitosSW, descripcion, imagen, bajaLogica) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (int numero = 1; numero <= 25; numero++) {
                String clave = numero == 1
                        ? "SW00001"
                        : String.format(Locale.ROOT, "T%06d", numero);
                String nombre = numero == 2
                        ? "Producto 01"
                        : String.format(Locale.ROOT, "Producto %02d", numero);
                String marca = numero <= 12 ? "Nova" : "Orion";
                String categoria = numero % 3 == 0
                        ? "Accesorios"
                        : numero % 2 == 0 ? "Software" : "Utilidades";
                asignarArticulo(articulo, clave, nombre, marca, categoria, 0);
                articulo.executeUpdate();
            }
            asignarArticulo(articulo, "T999998", "Producto 02 archivado", "Nova", "Software", 1);
            articulo.executeUpdate();
            asignarArticulo(articulo, "T999999", "Archivado", "Obsoleta", "Retirado", 1);
            articulo.executeUpdate();
        }
    }

    private static void asignarArticulo(
            PreparedStatement sentencia, String clave, String nombre, String marca,
            String categoria, int bajaLogica) throws SQLException {
        sentencia.setString(1, clave);
        sentencia.setString(2, nombre);
        sentencia.setString(3, marca);
        sentencia.setObject(4, FECHA_INICIAL);
        sentencia.setString(5, categoria);
        sentencia.setFloat(6, 10.0f);
        sentencia.setInt(7, 5);
        sentencia.setString(8, "Requisito de hardware");
        sentencia.setString(9, "Requisito de software");
        sentencia.setString(10, "Descripción de prueba");
        sentencia.setString(11, clave);
        sentencia.setInt(12, bajaLogica);
    }

    private static Articulo articulo(String clave, String nombre, LocalDate fecha) {
        Articulo articulo = new Articulo();
        articulo.setClave(clave);
        articulo.setNombre(nombre);
        articulo.setMarca("Marca de prueba");
        articulo.setFechaSalida(fecha);
        articulo.setTipo("software");
        articulo.setPrecio(10.0f);
        articulo.setExistencia(2);
        articulo.setRequisitosHW("Requisito de hardware");
        articulo.setRequisitosSW("Requisito de software");
        articulo.setDescripcion("Descripción de prueba");
        return articulo;
    }

    private static LoginJB login(String usuario, String password, Identificado identificado)
            throws ReflectiveOperationException {
        LoginJB login = new LoginJB();
        login.setCve(usuario);
        login.setPwd(password);
        Field campo = LoginJB.class.getDeclaredField("identificado");
        campo.setAccessible(true);
        campo.set(login, identificado);
        return login;
    }

    private static Connection conexionDeAplicacion() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, databaseUser, databasePassword);
    }

    private static String variableObligatoria(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta configurar la variable " + nombre);
        }
        return valor;
    }

    private static void validarDestinoSeguro(String url) {
        if (!url.startsWith("jdbc:postgresql://")
                || !DATABASE_NAME.equals(nombreBase(url))
                || !SCHEMA.equals(valorParametro(url, "currentSchema"))) {
            throw new IllegalArgumentException(
                    "Las pruebas requieren la base tiendasw_test y el esquema tiendasw_it.");
        }
    }

    private static String nombreBase(String url) {
        int inicioRuta = url.indexOf('/', "jdbc:postgresql://".length());
        if (inicioRuta < 0) {
            return "";
        }
        String ruta = url.substring(inicioRuta + 1).split("[?;]", 2)[0];
        return URLDecoder.decode(ruta, StandardCharsets.UTF_8);
    }

    private static String valorParametro(String url, String parametro) {
        int indiceConsulta = url.indexOf('?');
        if (indiceConsulta < 0) {
            return "";
        }
        for (String parte : url.substring(indiceConsulta + 1).split("&")) {
            String[] claveValor = parte.split("=", 2);
            if (parametro.equals(claveValor[0])) {
                return claveValor.length == 2 ? claveValor[1] : "";
            }
        }
        return "";
    }

    private static String sinEsquemaActual(String url) {
        int indiceConsulta = url.indexOf('?');
        if (indiceConsulta < 0) {
            return url;
        }
        String base = url.substring(0, indiceConsulta);
        StringBuilder parametros = new StringBuilder();
        for (String parte : url.substring(indiceConsulta + 1).split("&")) {
            if (!parte.startsWith("currentSchema=")) {
                if (parametros.length() > 0) {
                    parametros.append('&');
                }
                parametros.append(parte);
            }
        }
        return parametros.length() == 0 ? base : base + "?" + parametros;
    }
}
