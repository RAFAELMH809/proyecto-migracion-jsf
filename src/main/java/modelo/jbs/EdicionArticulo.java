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
        if (!esAdministrador()) {
            return accesoDenegado();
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

    public String prepararModificacion(String clave) {
        if (!esAdministrador()) {
            return accesoDenegado();
        }
        return prepararOperacion("modificar", clave);
    }

    public String prepararEliminacion(String clave) {
        if (!esAdministrador()) {
            return accesoDenegado();
        }
        return prepararOperacion("eliminar", clave);
    }

    private String prepararOperacion(String operacion, String clave) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave del artículo es obligatoria.");
        }
        sOpe = operacion;
        claveArticulo = clave;
        oArticulo = new Articulo();
        return "articuloEdicion";
    }

    private boolean esAdministrador() {
        return identificado != null && identificado.isAdministrador();
    }

    private String accesoDenegado() {
        LOGGER.warning("Se rechazó una operación de artículos sin rol de administrador.");
        sOpe = "";
        claveArticulo = "";
        oArticulo = new Articulo();
        return "index?faces-redirect=true";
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

    public String prepararAlta() {
        if (!esAdministrador()) {
            return accesoDenegado();
        }
        sOpe = "insertar";
        claveArticulo = "";
        oArticulo = new Articulo();
        return "articuloEdicion";
    }
}
