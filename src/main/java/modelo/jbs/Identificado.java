package modelo.jbs;

import modelo.Usuario;
import modelo.Cliente;
import java.io.Serializable;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

@Named("oIdentificado")
@SessionScoped
public class Identificado implements Serializable {
    private static final long serialVersionUID = 1L;
    private Usuario oUsu;

    public Usuario getUsuario() { return oUsu; }
    public void setUsuario(Usuario value) { oUsu = value; }

    public boolean isIdentificado() {
        return oUsu != null;
    }

    public boolean isCliente() {
        return oUsu instanceof Cliente;
    }

    public boolean isAdministrador() {
        return oUsu != null && oUsu.getClass() == Usuario.class;
    }
}
