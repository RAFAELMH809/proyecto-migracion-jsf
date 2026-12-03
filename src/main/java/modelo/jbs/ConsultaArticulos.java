package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.FacesException;
import jakarta.inject.Named;

@Named("oConsArticulos")
@RequestScoped
public class ConsultaArticulos implements Serializable {
    private static final long serialVersionUID = 1L;
    private Articulo[] arrArticulo;

    public Articulo[] getLista() {
        if (arrArticulo == null) {
            try {
                arrArticulo = new Articulo().buscarTodos();
            } catch (Exception e) {
                throw new FacesException("No se pudo consultar el catálogo de artículos.", e);
            }
        }
        return arrArticulo;
    }
}
