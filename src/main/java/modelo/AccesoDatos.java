package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class AccesoDatos implements AutoCloseable {
    private final Connection conexion;

    public AccesoDatos() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de PostgreSQL.", e);
        }
        conexion = DriverManager.getConnection(
                obtenerVariable("TIENDASW_DB_URL"),
                obtenerVariable("TIENDASW_DB_USER"),
                obtenerVariable("TIENDASW_DB_PASSWORD"));
    }

    public Connection getConexion() {
        return conexion;
    }

    private static String obtenerVariable(String nombre) throws SQLException {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            throw new SQLException("Falta configurar la variable de entorno " + nombre);
        }
        return valor;
    }

    @Override
    public void close() throws SQLException {
        conexion.close();
    }
}
