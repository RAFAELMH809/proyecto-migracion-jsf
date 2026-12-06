package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
