package modelo;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Usuario {
    protected String clave;
    protected String psswd;

    public void setClave(String clave) { this.clave = clave; }
    public String getClave() { return clave; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getPsswd() { return psswd; }

    public boolean buscarCvePwd() throws SQLException {
        validarCredenciales();
        String sql = "SELECT clave FROM usuario WHERE clave = ? AND psswd = ? AND tipo = 0";

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            sentencia.setString(1, clave);
            sentencia.setString(2, psswd);
            try (ResultSet resultados = sentencia.executeQuery()) {
                return resultados.next();
            }
        }
    }

    public int insertar() throws SQLException {
        validarCredenciales();
        String sql = "INSERT INTO usuario (clave, psswd, tipo) VALUES (?, ?, 0)";

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            sentencia.setString(1, clave);
            sentencia.setString(2, psswd);
            return sentencia.executeUpdate();
        }
    }

    protected void validarCredenciales() {
        if (clave == null || clave.isBlank() || psswd == null || psswd.isBlank()) {
            throw new IllegalArgumentException("La clave y la contraseña son obligatorias.");
        }
    }
}
