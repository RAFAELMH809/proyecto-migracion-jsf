package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArticuloCatalogoTest {
    @Test
    void paginaConFiltrosParametrizadosYLimiteFijo() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(false);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            new Articulo().buscarPagina("  XeNoN  ", "O'Reilly", "Software", 2);

            ArgumentCaptor<String> consulta = ArgumentCaptor.forClass(String.class);
            verify(conexion).prepareStatement(consulta.capture());
            assertTrue(consulta.getValue().contains("bajalogica = 0"));
            assertTrue(consulta.getValue().contains("nombre ILIKE ?"));
            assertTrue(consulta.getValue().contains("marca = ? AND tipo = ?"));
            assertTrue(consulta.getValue().contains("ORDER BY nombre ASC, clave ASC LIMIT ? OFFSET ?"));
            verify(sentencia).setString(1, "%XeNoN%");
            verify(sentencia).setString(2, "O'Reilly");
            verify(sentencia).setString(3, "Software");
            verify(sentencia).setInt(4, Articulo.TAMANO_PAGINA);
            verify(sentencia).setLong(5, 20L);
        }
    }

    @Test
    void rechazaIndiceDePaginaNegativoAntesDeConectarse() {
        try (MockedConstruction<AccesoDatos> accesos = mockConstruction(AccesoDatos.class)) {
            assertThrows(IllegalArgumentException.class,
                    () -> new Articulo().buscarPagina(null, null, null, -1));
            assertTrue(accesos.constructed().isEmpty());
        }
    }

    @Test
    void cuentaResultadosConLosMismosFiltrosParametrizados() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(true);
        when(resultados.getLong(1)).thenReturn(3L);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            assertEquals(3L, new Articulo().contarCoincidencias("producto", "Nova", "Software"));

            ArgumentCaptor<String> consulta = ArgumentCaptor.forClass(String.class);
            verify(conexion).prepareStatement(consulta.capture());
            assertTrue(consulta.getValue().contains("SELECT COUNT(*)"));
            assertTrue(consulta.getValue().contains("bajalogica = 0"));
            assertTrue(consulta.getValue().contains("nombre ILIKE ? AND marca = ? AND tipo = ?"));
            assertTrue(!consulta.getValue().contains("LIMIT"));
            verify(sentencia).setString(1, "%producto%");
            verify(sentencia).setString(2, "Nova");
            verify(sentencia).setString(3, "Software");
        }
    }
}
