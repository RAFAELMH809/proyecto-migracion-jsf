package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Cliente extends Usuario {
    private String nombreUsuario;
    private String apellidoP;
    private String apellidoM;
    private String telefonoF;
    private String telefonoC;
    private String correoE;

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getApellidoP() { return apellidoP; }
    public void setApellidoP(String apellidoP) { this.apellidoP = apellidoP; }
    public String getApellidoM() { return apellidoM; }
    public void setApellidoM(String apellidoM) { this.apellidoM = apellidoM; }
    public String getTelefonoF() { return telefonoF; }
    public void setTelefonoF(String telefonoF) { this.telefonoF = telefonoF; }
    public String getTelefonoC() { return telefonoC; }
    public void setTelefonoC(String telefonoC) { this.telefonoC = telefonoC; }
    public String getCorreoE() { return correoE; }
    public void setCorreoE(String correoE) { this.correoE = correoE; }

    @Override
    public boolean buscarCvePwd() throws SQLException {
        validarCredenciales();
        String sql = "SELECT c.clave, c.nombreUsuario, c.apellidoP, c.apellidoM, "
                + "c.telefonoF, c.telefonoC, c.correoE "
                + "FROM cliente c JOIN usuario u ON u.clave = c.clave "
                + "WHERE u.clave = ? AND u.psswd = ? AND u.tipo = 1";

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            sentencia.setString(1, clave);
            sentencia.setString(2, psswd);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (!resultados.next()) {
                    return false;
                }
                clave = resultados.getString("clave");
                nombreUsuario = resultados.getString("nombreUsuario");
                apellidoP = resultados.getString("apellidoP");
                apellidoM = resultados.getString("apellidoM");
                telefonoF = resultados.getString("telefonoF");
                telefonoC = resultados.getString("telefonoC");
                correoE = resultados.getString("correoE");
                return true;
            }
        }
    }

    @Override
    public int insertar() throws SQLException {
        validarCredenciales();
        String sqlUsuario = "INSERT INTO usuario (clave, psswd, tipo) VALUES (?, ?, 1)";
        String sqlCliente = "INSERT INTO cliente "
                + "(clave, nombreUsuario, apellidoP, apellidoM, telefonoF, telefonoC, correoE) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (AccesoDatos acceso = new AccesoDatos()) {
            Connection conexion = acceso.getConexion();
            boolean autoCommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            try (PreparedStatement usuario = conexion.prepareStatement(sqlUsuario);
                 PreparedStatement cliente = conexion.prepareStatement(sqlCliente)) {
                usuario.setString(1, clave);
                usuario.setString(2, psswd);
                usuario.executeUpdate();

                cliente.setString(1, clave);
                cliente.setString(2, nombreUsuario);
                cliente.setString(3, apellidoP);
                cliente.setString(4, apellidoM);
                cliente.setString(5, telefonoF);
                cliente.setString(6, telefonoC);
                cliente.setString(7, correoE);
                int filas = cliente.executeUpdate();
                conexion.commit();
                return filas;
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(autoCommit);
            }
        }
    }
}
