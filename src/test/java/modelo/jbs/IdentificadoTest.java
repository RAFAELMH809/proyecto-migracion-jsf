package modelo.jbs;

import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdentificadoTest {
    @Test
    void distingueAdministradorClienteYSesionSinUsuario() {
        Identificado identificado = new Identificado();

        assertFalse(identificado.isIdentificado());
        assertFalse(identificado.isAdministrador());
        assertFalse(identificado.isCliente());

        identificado.setUsuario(new Usuario());
        assertTrue(identificado.isIdentificado());
        assertTrue(identificado.isAdministrador());
        assertFalse(identificado.isCliente());

        identificado.setUsuario(new Cliente());
        assertTrue(identificado.isIdentificado());
        assertFalse(identificado.isAdministrador());
        assertTrue(identificado.isCliente());
    }

    @Test
    void noConsideraSubclasesDeUsuarioComoAdministradores() {
        Identificado identificado = new Identificado();
        identificado.setUsuario(new UsuarioEspecializado());

        assertFalse(identificado.isAdministrador());
        assertFalse(identificado.isCliente());
    }

    private static final class UsuarioEspecializado extends Usuario {
    }
}
