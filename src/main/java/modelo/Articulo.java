package modelo;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Articulo implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int TAMANO_PAGINA = 10;

    private static final String COLUMNAS = "clave, nombre, marca, fechasalida, tipo, precio, "
            + "existencia, requisitoshw, requisitossw, descripcion, imagen, bajalogica";

    private String clave;
    private String nombre;
    private String marca;
    private LocalDate fechaSalida;
    private String tipo;
    private float precio;
    private int existencia;
    private String requisitosHW;
    private String requisitosSW;
    private String descripcion;
    private String imagen;
    private int bajaLogica;

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public LocalDate getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDate fechaSalida) { this.fechaSalida = fechaSalida; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public float getPrecio() { return precio; }
    public void setPrecio(float precio) { this.precio = precio; }
    public int getExistencia() { return existencia; }
    public void setExistencia(int existencia) { this.existencia = existencia; }
    public String getRequisitosHW() { return requisitosHW; }
    public void setRequisitosHW(String requisitosHW) { this.requisitosHW = requisitosHW; }
    public String getRequisitosSW() { return requisitosSW; }
    public void setRequisitosSW(String requisitosSW) { this.requisitosSW = requisitosSW; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getBajaLogica() { return bajaLogica; }
    public void setBajaLogica(int bajaLogica) { this.bajaLogica = bajaLogica; }

    public Articulo[] buscarTodos() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM articulo WHERE bajalogica = 0";
        List<Articulo> articulos = new ArrayList<>();

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                articulos.add(desdeResultado(resultados));
            }
        }
        return articulos.toArray(Articulo[]::new);
    }

    public Articulo[] buscarPagina(String nombre, String marca, String categoria, long indicePagina)
            throws SQLException {
        if (indicePagina < 0) {
            throw new IllegalArgumentException("El índice de página no puede ser negativo.");
        }
        long desplazamiento = Math.multiplyExact(indicePagina, (long) TAMANO_PAGINA);
        List<String> parametros = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM articulo"
                + condicionesCatalogo(nombre, marca, categoria, parametros)
                + " ORDER BY nombre ASC, clave ASC LIMIT ? OFFSET ?";
        List<Articulo> articulos = new ArrayList<>();

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            int indiceParametro = asignarFiltros(sentencia, parametros);
            sentencia.setInt(indiceParametro++, TAMANO_PAGINA);
            sentencia.setLong(indiceParametro, desplazamiento);
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    articulos.add(desdeResultado(resultados));
                }
            }
        }
        return articulos.toArray(Articulo[]::new);
    }

    public long contarCoincidencias(String nombre, String marca, String categoria) throws SQLException {
        List<String> parametros = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM articulo"
                + condicionesCatalogo(nombre, marca, categoria, parametros);

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            asignarFiltros(sentencia, parametros);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (!resultados.next()) {
                    throw new SQLException("La consulta del total del catálogo no devolvió resultados.");
                }
                return resultados.getLong(1);
            }
        }
    }

    public List<String> buscarMarcas() throws SQLException {
        return buscarValoresCatalogo("marca");
    }

    public List<String> buscarCategorias() throws SQLException {
        return buscarValoresCatalogo("tipo");
    }

    private List<String> buscarValoresCatalogo(String columna) throws SQLException {
        String sql = "SELECT DISTINCT " + columna + " FROM articulo "
                + "WHERE bajalogica = 0 AND " + columna + " IS NOT NULL AND TRIM("
                + columna + ") <> '' ORDER BY " + columna + " ASC";
        List<String> valores = new ArrayList<>();

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql);
             ResultSet resultados = sentencia.executeQuery()) {
            while (resultados.next()) {
                valores.add(resultados.getString(1));
            }
        }
        return valores;
    }

    private static String condicionesCatalogo(
            String nombre, String marca, String categoria, List<String> parametros) {
        StringBuilder condiciones = new StringBuilder(" WHERE bajalogica = 0");
        if (nombre != null && !nombre.isBlank()) {
            condiciones.append(" AND nombre ILIKE ?");
            parametros.add("%" + nombre.trim() + "%");
        }
        if (marca != null && !marca.isBlank()) {
            condiciones.append(" AND marca = ?");
            parametros.add(marca);
        }
        if (categoria != null && !categoria.isBlank()) {
            condiciones.append(" AND tipo = ?");
            parametros.add(categoria);
        }
        return condiciones.toString();
    }

    private static int asignarFiltros(PreparedStatement sentencia, List<String> parametros)
            throws SQLException {
        int indice = 1;
        for (String parametro : parametros) {
            sentencia.setString(indice++, parametro);
        }
        return indice;
    }

    public boolean buscar() throws SQLException {
        validarClave();
        String sql = "SELECT " + COLUMNAS + " FROM articulo WHERE clave = ? AND bajalogica = 0";

        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            sentencia.setString(1, clave);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (!resultados.next()) {
                    return false;
                }
                copiar(desdeResultado(resultados));
                return true;
            }
        }
    }

    public int insertar() throws SQLException {
        validarDatos();
        if (imagen == null || imagen.isBlank()) {
            imagen = clave;
        }

        String sql = "INSERT INTO articulo (clave, nombre, marca, fechasalida, tipo, precio, "
                + "existencia, requisitoshw, requisitossw, descripcion, imagen, bajalogica) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            sentencia.setString(1, clave);
            asignarCamposEditables(sentencia, 2);
            sentencia.setString(11, imagen);
            return sentencia.executeUpdate();
        }
    }

    public int modificar() throws SQLException {
        validarDatos();
        validarClave();

        String sql = "UPDATE articulo SET nombre = ?, marca = ?, fechasalida = ?, tipo = ?, "
                + "precio = ?, existencia = ?, requisitoshw = ?, requisitossw = ?, "
                + "descripcion = ?, imagen = ?, bajalogica = ? WHERE clave = ?";
        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            asignarCamposEditables(sentencia, 1);
            sentencia.setString(10, imagen);
            sentencia.setInt(11, bajaLogica);
            sentencia.setString(12, clave);
            return sentencia.executeUpdate();
        }
    }

    public int eliminar() throws SQLException {
        validarClave();
        String sql = "UPDATE articulo SET bajalogica = 1 WHERE clave = ? AND bajalogica = 0";
        try (AccesoDatos acceso = new AccesoDatos();
             PreparedStatement sentencia = acceso.getConexion().prepareStatement(sql)) {
            sentencia.setString(1, clave);
            return sentencia.executeUpdate();
        }
    }

    public boolean isDisponible() {
        return fechaSalida != null && fechaSalida.isBefore(LocalDate.now()) && existencia > 0;
    }

    public boolean isPublicado() {
        return fechaSalida != null && fechaSalida.isBefore(LocalDate.now());
    }

    public String getMsg() {
        return isDisponible() ? "Agregar al carrito" : "Apartar";
    }

    public String getChk() {
        return isDisponible() ? "cbCantidad" : "cbApartado";
    }

    private static Articulo desdeResultado(ResultSet resultados) throws SQLException {
        Articulo articulo = new Articulo();
        articulo.clave = resultados.getString("clave");
        articulo.nombre = resultados.getString("nombre");
        articulo.marca = resultados.getString("marca");
        articulo.fechaSalida = resultados.getObject("fechasalida", LocalDate.class);
        articulo.tipo = resultados.getString("tipo");
        articulo.precio = resultados.getFloat("precio");
        articulo.existencia = resultados.getInt("existencia");
        articulo.requisitosHW = resultados.getString("requisitoshw");
        articulo.requisitosSW = resultados.getString("requisitossw");
        articulo.descripcion = resultados.getString("descripcion");
        articulo.imagen = resultados.getString("imagen");
        articulo.bajaLogica = resultados.getInt("bajalogica");
        return articulo;
    }

    private void copiar(Articulo articulo) {
        clave = articulo.clave;
        nombre = articulo.nombre;
        marca = articulo.marca;
        fechaSalida = articulo.fechaSalida;
        tipo = articulo.tipo;
        precio = articulo.precio;
        existencia = articulo.existencia;
        requisitosHW = articulo.requisitosHW;
        requisitosSW = articulo.requisitosSW;
        descripcion = articulo.descripcion;
        imagen = articulo.imagen;
        bajaLogica = articulo.bajaLogica;
    }

    private void asignarCamposEditables(PreparedStatement sentencia, int inicio) throws SQLException {
        sentencia.setString(inicio, nombre);
        sentencia.setString(inicio + 1, marca);
        sentencia.setObject(inicio + 2, fechaSalida);
        sentencia.setString(inicio + 3, tipo);
        sentencia.setFloat(inicio + 4, precio);
        sentencia.setInt(inicio + 5, existencia);
        sentencia.setString(inicio + 6, requisitosHW);
        sentencia.setString(inicio + 7, requisitosSW);
        sentencia.setString(inicio + 8, descripcion);
    }

    private void validarClave() {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave del artículo es obligatoria.");
        }
    }

    private void validarDatos() {
        validarClave();
        if (nombre == null || nombre.isBlank()
                || marca == null || marca.isBlank()
                || fechaSalida == null
                || tipo == null || tipo.isBlank()
                || precio <= 0
                || existencia < 0
                || requisitosHW == null || requisitosHW.isBlank()
                || requisitosSW == null || requisitosSW.isBlank()
                || descripcion == null || descripcion.isBlank()
                || (imagen != null && imagen.length() > 20)
                || bajaLogica < 0 || bajaLogica > 1) {
            throw new IllegalArgumentException("Faltan datos válidos para guardar el artículo.");
        }
    }
}
