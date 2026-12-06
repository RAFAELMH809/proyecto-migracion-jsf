package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.FacesException;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("oEdicion")
@SessionScoped
public class EdicionArticulo implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(EdicionArticulo.class.getName());

    @Inject
    private Identificado identificado;

    private String sOpe = "";
    private String claveArticulo = "";
    private Articulo oArticulo = new Articulo();

    public String almacena() {
        if (identificado == null || !identificado.isAdministrador()) {
            return "index?faces-redirect=true";
        }

        try {
            int filasAfectadas;
            switch (sOpe) {
                case "insertar" -> filasAfectadas = oArticulo.insertar();
                case "eliminar" -> filasAfectadas = oArticulo.eliminar();
                case "modificar" -> filasAfectadas = oArticulo.modificar();
                default -> {
                    return "failure";
                }
            }
            if (filasAfectadas < 1) {
                return "failure";
            }
            sOpe = "";
            claveArticulo = "";
            oArticulo = new Articulo();
            return "consultarCatalogo";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "No se pudo guardar el artículo.", e);
            return "error";
        }
    }

    public void setArticulo(Articulo oArticulo) {
        this.oArticulo = oArticulo;
    }

    public Articulo getArticulo() {
        if (oArticulo.getClave() == null || oArticulo.getClave().isBlank()) {
            if (claveArticulo != null && !claveArticulo.isBlank()) {
                oArticulo.setClave(claveArticulo);
                try {
                    if (!oArticulo.buscar()) {
                        oArticulo = new Articulo();
                    }
                } catch (Exception e) {
                    throw new FacesException("No se pudo cargar el artículo seleccionado.", e);
                }
            }
        }
        return oArticulo;
    }

    public String getDescOpe() {
        if (sOpe.equals("eliminar")) {
            return "Eliminar";
        }
        if (sOpe.equals("modificar")) {
            return "Modificar";
        }
        return "Agregar";
    }

    public String getOpe() { return sOpe; }
    public void setOpe(String sOpe) { this.sOpe = sOpe; }
    public String getClaveArticulo() { return claveArticulo; }
    public void setClaveArticulo(String claveArticulo) { this.claveArticulo = claveArticulo; }

    public String prepararAlta() {
        sOpe = "insertar";
        claveArticulo = "";
        oArticulo = new Articulo();
        return "articuloEdicion";
    }
}
