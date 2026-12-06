package modelo.jbs;

import modelo.Usuario;
import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import modelo.Cliente;

@Named("oLogin")
@RequestScoped
public class LoginJB implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(LoginJB.class.getName());

    @Inject
    private Identificado identificado;

    private String cve;
    private String pwd;

    public String getCve(){return cve;}
    public void setCve(String value){cve = value;}
    public String getPwd(){return pwd;}
    public void setPwd(String value){pwd = value;}

    public String login() {
        try {
            Usuario usuario = new Cliente();
            usuario.setClave(cve);
            usuario.setPsswd(pwd);
            if (!usuario.buscarCvePwd()) {
                usuario = new Usuario();
                usuario.setClave(cve);
                usuario.setPsswd(pwd);
                if (!usuario.buscarCvePwd()) {
                    return "failure";
                }
            }
            usuario.setPsswd(null);
            identificado.setUsuario(usuario);
            return "index";
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "No se pudo completar el inicio de sesión.", e);
            return "error";
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "index";
    }
}
