package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioClienteTest {
    @Test
    void usuarioValidaCredencialesAntesDeAbrirConexion() {
        Usuario usuario = new Usuario();
        usuario.setClave(" ");
        usuario.setPsswd("password");

        assertThrows(IllegalArgumentException.class, usuario::buscarCvePwd);

        usuario.setClave("usuario");
        usuario.setPsswd(null);
        assertThrows(IllegalArgumentException.class, usuario::insertar);
    }

    @Test
    void usuarioBuscaEInsertaConParametrosYPermisosDeAdministrador() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(true);
        when(sentencia.executeUpdate()).thenReturn(1);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Usuario usuario = new Usuario();
            usuario.setClave("admin");
            usuario.setPsswd("secreto");

            assertTrue(usuario.buscarCvePwd());
            assertEquals(1, usuario.insertar());
            verify(sentencia, times(2)).setString(1, "admin");
            verify(sentencia, times(2)).setString(2, "secreto");
        }
    }

    @Test
    void usuarioInformaCredencialesAusentesYPropagaErroresJdbc() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(false);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Usuario usuario = new Usuario();
            usuario.setClave("desconocido");
            usuario.setPsswd("secreto");
            assertFalse(usuario.buscarCvePwd());

            when(sentencia.executeUpdate()).thenThrow(new SQLException("fallo"));
            assertThrows(SQLException.class, usuario::insertar);
        }
    }

    @Test
    void clienteBuscaYRecuperaSusDatosDeContacto() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement sentencia = mock(PreparedStatement.class);
        ResultSet resultados = mock(ResultSet.class);
        when(conexion.prepareStatement(anyString())).thenReturn(sentencia);
        when(sentencia.executeQuery()).thenReturn(resultados);
        when(resultados.next()).thenReturn(true);
        when(resultados.getString("clave")).thenReturn("cliente");
        when(resultados.getString("nombreUsuario")).thenReturn("Rosa");
        when(resultados.getString("apellidoP")).thenReturn("López");
        when(resultados.getString("apellidoM")).thenReturn("Díaz");
        when(resultados.getString("telefonoF")).thenReturn("5550000000");
        when(resultados.getString("telefonoC")).thenReturn(null);
        when(resultados.getString("correoE")).thenReturn("rosa@example.invalid");

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            Cliente cliente = clienteValido();

            assertTrue(cliente.buscarCvePwd());
            assertEquals("Rosa", cliente.getNombreUsuario());
            assertEquals("López", cliente.getApellidoP());
            assertEquals("Díaz", cliente.getApellidoM());
            assertEquals("5550000000", cliente.getTelefonoF());
            assertEquals(null, cliente.getTelefonoC());
            assertEquals("rosa@example.invalid", cliente.getCorreoE());
        }
    }

    @Test
    void clienteInsertaUsuarioYPerfilEnUnaTransaccion() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement usuarioStmt = mock(PreparedStatement.class);
        PreparedStatement clienteStmt = mock(PreparedStatement.class);
        when(conexion.getAutoCommit()).thenReturn(true);
        when(conexion.prepareStatement(anyString())).thenReturn(usuarioStmt, clienteStmt);
        when(clienteStmt.executeUpdate()).thenReturn(1);

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            assertEquals(1, clienteValido().insertar());

            verify(conexion).setAutoCommit(false);
            verify(conexion).commit();
            verify(conexion).setAutoCommit(true);
            verify(usuarioStmt).setString(1, "cliente");
            verify(clienteStmt).setString(7, "rosa@example.invalid");
        }
    }

    @Test
    void clienteRevierteLaTransaccionSiFallaElAltaDelPerfil() throws Exception {
        Connection conexion = mock(Connection.class);
        PreparedStatement usuarioStmt = mock(PreparedStatement.class);
        PreparedStatement clienteStmt = mock(PreparedStatement.class);
        when(conexion.getAutoCommit()).thenReturn(true);
        when(conexion.prepareStatement(anyString())).thenReturn(usuarioStmt, clienteStmt);
        when(clienteStmt.executeUpdate()).thenThrow(new SQLException("fallo al insertar perfil"));

        try (MockedConstruction<AccesoDatos> ignored = mockConstruction(
                AccesoDatos.class, (acceso, contexto) -> when(acceso.getConexion()).thenReturn(conexion))) {
            assertThrows(SQLException.class, () -> clienteValido().insertar());
            verify(conexion).rollback();
            verify(conexion).setAutoCommit(true);
        }
    }

    private static Cliente clienteValido() {
        Cliente cliente = new Cliente();
        cliente.setClave("cliente");
        cliente.setPsswd("secreto");
        cliente.setNombreUsuario("Rosa");
        cliente.setApellidoP("López");
        cliente.setApellidoM("Díaz");
        cliente.setTelefonoF("5550000000");
        cliente.setTelefonoC(null);
        cliente.setCorreoE("rosa@example.invalid");
        return cliente;
    }
}
