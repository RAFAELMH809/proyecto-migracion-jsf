package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class ArticuloTest {
    @Test
    void rechazaDatosInvalidosAntesDeAbrirUnaConexion() {
        Articulo articulo = articuloValido();
        articulo.setExistencia(-1);

        assertThrows(IllegalArgumentException.class, articulo::insertar);

        Articulo sinClave = articuloValido();
        sinClave.setClave(" ");
        assertThrows(IllegalArgumentException.class, sinClave::insertar);
    }

    @Test
    void leeLaFechaComoLocalDateSinConversiónDeZonaHoraria() throws Exception {
        LocalDate fecha = LocalDate.of(2015, 3, 15);
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(true);
        when(resultados.getObject("fechasalida", LocalDate.class)).thenReturn(fecha);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Articulo articulo = new Articulo();
            articulo.setClave("SW00001");

            assertTrue(articulo.buscar());
            assertEquals(fecha, articulo.getFechaSalida());
        }
    }

    @Test
    void escribeLaFechaComoLocalDateEnElParametroJdbc() throws Exception {
        LocalDate fecha = LocalDate.of(2015, 3, 15);
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeUpdate()).thenReturn(1);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Articulo articulo = articuloValido();

            assertEquals(1, articulo.insertar());
            verify(sentencia).setObject(4, fecha);
        }
    }

    @Test
    void insertaLaImagenPorDefectoCuandoNoSeProporciona() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeUpdate()).thenReturn(1);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Articulo articulo = articuloValido();

            assertEquals(1, articulo.insertar());
            assertEquals("SW00001", articulo.getImagen());
            verify(sentencia).setString(11, "SW00001");
        }
    }

    @Test
    void modificaYEliminaUsandoLaClaveYConservandoLaBajaLogica() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeUpdate()).thenReturn(1, 0);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Articulo articulo = articuloValido();
            articulo.setImagen("imagen.jpg");
            articulo.setBajaLogica(1);
            assertEquals(1, articulo.modificar());
            verify(sentencia).setString(10, "imagen.jpg");
            verify(sentencia).setInt(11, 1);
            verify(sentencia).setString(12, "SW00001");

            assertEquals(0, articulo.eliminar());
            verify(sentencia).setString(1, "SW00001");
        }
    }

    @Test
    void validaLosCamposObligatoriosYLosLimitesDeDatosAntesDeConectarse() {
        List<Consumer<Articulo>> invalidaciones = List.of(
                articulo -> articulo.setClave(null),
                articulo -> articulo.setNombre(null),
                articulo -> articulo.setNombre(" "),
                articulo -> articulo.setMarca(null),
                articulo -> articulo.setMarca(" "),
                articulo -> articulo.setFechaSalida(null),
                articulo -> articulo.setTipo(null),
                articulo -> articulo.setTipo(" "),
                articulo -> articulo.setPrecio(0),
                articulo -> articulo.setPrecio(-1),
                articulo -> articulo.setExistencia(-1),
                articulo -> articulo.setRequisitosHW(null),
                articulo -> articulo.setRequisitosHW(" "),
                articulo -> articulo.setRequisitosSW(null),
                articulo -> articulo.setRequisitosSW(" "),
                articulo -> articulo.setDescripcion(null),
                articulo -> articulo.setDescripcion(" "),
                articulo -> articulo.setImagen("123456789012345678901"),
                articulo -> articulo.setBajaLogica(-1),
                articulo -> articulo.setBajaLogica(2));

        for (Consumer<Articulo> invalidacion : invalidaciones) {
            Articulo articulo = articuloValido();
            invalidacion.accept(articulo);
            assertThrows(IllegalArgumentException.class, articulo::insertar);
            assertThrows(IllegalArgumentException.class, articulo::modificar);
        }
    }

    @Test
    void exigeClaveParaBuscarYEliminarYDevuelveFalsoSiNoExiste() throws Exception {
        Articulo sinClave = new Articulo();
        assertThrows(IllegalArgumentException.class, sinClave::buscar);
        assertThrows(IllegalArgumentException.class, sinClave::eliminar);

        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(false);

        try (MockedConstruction<AccesoDatos> accesos = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Articulo articulo = new Articulo();
            articulo.setClave("inexistente");

            assertFalse(articulo.buscar());
            assertEquals(1, accesos.constructed().size());
        }
    }

    @Test
    void mapeaTodosLosCamposAlLeerLaFilaDeCatalogo() throws Exception {
        LocalDate fecha = LocalDate.of(2020, 5, 6);
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(true, false);
        when(resultados.getString("clave")).thenReturn("SW00001");
        when(resultados.getString("nombre")).thenReturn("Juego");
        when(resultados.getString("marca")).thenReturn("Nova");
        when(resultados.getObject("fechasalida", LocalDate.class)).thenReturn(fecha);
        when(resultados.getString("tipo")).thenReturn("Software");
        when(resultados.getFloat("precio")).thenReturn(20.5f);
        when(resultados.getInt("existencia")).thenReturn(4);
        when(resultados.getString("requisitoshw")).thenReturn("Hardware");
        when(resultados.getString("requisitossw")).thenReturn("Sistema");
        when(resultados.getString("descripcion")).thenReturn("Descripcion");
        when(resultados.getString("imagen")).thenReturn("SW00001");
        when(resultados.getInt("bajalogica")).thenReturn(0);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Articulo[] encontrados = new Articulo().buscarTodos();

            assertEquals(1, encontrados.length);
            Articulo articulo = encontrados[0];
            assertEquals("SW00001", articulo.getClave());
            assertEquals("Juego", articulo.getNombre());
            assertEquals("Nova", articulo.getMarca());
            assertEquals(fecha, articulo.getFechaSalida());
            assertEquals("Software", articulo.getTipo());
            assertEquals(20.5f, articulo.getPrecio());
            assertEquals(4, articulo.getExistencia());
            assertEquals("Hardware", articulo.getRequisitosHW());
            assertEquals("Sistema", articulo.getRequisitosSW());
            assertEquals("Descripcion", articulo.getDescripcion());
            assertEquals("SW00001", articulo.getImagen());
            assertEquals(0, articulo.getBajaLogica());
        }
    }

    @Test
    void distingueDisponibilidadPublicacionYReservaConFechasNulasOPosteriores() {
        Articulo articulo = articuloValido();
        articulo.setFechaSalida(LocalDate.now().minusDays(1));

        assertTrue(articulo.isPublicado());
        assertTrue(articulo.isDisponible());
        assertEquals("Agregar al carrito", articulo.getMsg());
        assertEquals("cbCantidad", articulo.getChk());

        articulo.setExistencia(0);
        assertTrue(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
        assertEquals("Apartar", articulo.getMsg());
        assertEquals("cbApartado", articulo.getChk());

        articulo.setFechaSalida(LocalDate.now().plusDays(1));
        assertFalse(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
        articulo.setFechaSalida(null);
        assertFalse(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
    }

    @Test
    void evitaDesbordamientoDelIndiceDePaginaAntesDeConectarse() {
        try (MockedConstruction<AccesoDatos> accesos = mockConstruction(AccesoDatos.class)) {
            assertThrows(ArithmeticException.class,
                    () -> new Articulo().buscarPagina(null, null, null, Long.MAX_VALUE));
            assertTrue(accesos.constructed().isEmpty());
        }
    }

    private static Articulo articuloValido() {
        Articulo articulo = new Articulo();
        articulo.setClave("SW00001");
        articulo.setNombre("Prueba");
        articulo.setMarca("Marca");
        articulo.setFechaSalida(LocalDate.of(2015, 3, 15));
        articulo.setTipo("software");
        articulo.setPrecio(10.0f);
        articulo.setExistencia(1);
        articulo.setRequisitosHW("Hardware");
        articulo.setRequisitosSW("Sistema");
        articulo.setDescripcion("Artículo para pruebas");
        return articulo;
    }
}
