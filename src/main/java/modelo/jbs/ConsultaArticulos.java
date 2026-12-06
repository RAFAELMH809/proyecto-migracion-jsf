package modelo.jbs;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.faces.FacesException;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import modelo.Articulo;

@Named("oConsArticulos")
@ViewScoped
public class ConsultaArticulos implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre = "";
    private String marca = "";
    private String categoria = "";
    private List<String> marcas = List.of();
    private List<String> categorias = List.of();
    private Articulo[] lista = new Articulo[0];
    private long paginaActual = 1;
    private long totalResultados;

    @PostConstruct
    public void inicializar() {
        try {
            Articulo catalogo = new Articulo();
            marcas = catalogo.buscarMarcas();
            categorias = catalogo.buscarCategorias();
            actualizarPagina(catalogo);
        } catch (SQLException e) {
            throw new FacesException("No se pudo consultar el catálogo de artículos.", e);
        }
    }

    public String buscar() {
        paginaActual = 1;
        recargarPagina();
        return null;
    }

    public String limpiar() {
        nombre = "";
        marca = "";
        categoria = "";
        paginaActual = 1;
        recargarPagina();
        return null;
    }

    public String anterior() {
        if (paginaActual > 1) {
            paginaActual--;
            recargarPagina();
        }
        return null;
    }

    public String siguiente() {
        if (isHaySiguiente()) {
            paginaActual++;
            recargarPagina();
        }
        return null;
    }

    private void recargarPagina() {
        try {
            actualizarPagina(new Articulo());
        } catch (SQLException e) {
            throw new FacesException("No se pudo actualizar el catálogo de artículos.", e);
        }
    }

    private void actualizarPagina(Articulo catalogo) throws SQLException {
        lista = catalogo.buscarPagina(nombre, marca, categoria, paginaActual - 1);
        totalResultados = catalogo.contarCoincidencias(nombre, marca, categoria);
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public List<String> getMarcas() { return marcas; }
    public List<String> getCategorias() { return categorias; }
    public Articulo[] getLista() { return lista; }
    public long getPaginaActual() { return paginaActual; }
    public long getTotalResultados() { return totalResultados; }
    public boolean isSinCoincidencias() { return totalResultados == 0; }
    public boolean isHayAnterior() { return paginaActual > 1; }

    public long getTotalPaginas() {
        return totalResultados == 0
                ? 1
                : (totalResultados - 1) / Articulo.TAMANO_PAGINA + 1;
    }

    public boolean isHaySiguiente() {
        return paginaActual < getTotalPaginas();
    }
}
