package modelo.jbs;

import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginJBTest {
    @Test
    void iniciaSesionDeClienteYLimpiaLaContrasena() throws Exception {
        Identificado identificado = mock(Identificado.class);
        try (MockedConstruction<Cliente> clientes = mockConstruction(
                     Cliente.class, (cliente, contexto) -> when(cliente.buscarCvePwd()).thenReturn(true));
             MockedConstruction<Usuario> usuarios = mockConstruction(Usuario.class)) {
            LoginJB login = login(identificado, "cliente", "secreto");

            assertEquals("index", login.login());
            Cliente cliente = clientes.constructed().get(0);
            verify(cliente).setClave("cliente");
            verify(cliente).setPsswd("secreto");
            verify(cliente).setPsswd(null);
            verify(identificado).setUsuario(cliente);
            assertEquals(0, usuarios.constructed().size());
        }
    }

    @Test
    void usaLaAutenticacionDeAdministradorComoAlternativa() throws Exception {
        Identificado identificado = mock(Identificado.class);
        try (MockedConstruction<Cliente> clientes = mockConstruction(
                     Cliente.class, (cliente, contexto) -> when(cliente.buscarCvePwd()).thenReturn(false));
             MockedConstruction<Usuario> usuarios = mockConstruction(
                     Usuario.class, (usuario, contexto) -> when(usuario.buscarCvePwd()).thenReturn(true))) {
            assertEquals("index", login(identificado, "admin", "secreto").login());

            Usuario usuario = usuarios.constructed().get(0);
            verify(usuario).setPsswd(null);
            verify(identificado).setUsuario(usuario);
            assertEquals(1, clientes.constructed().size());
        }
    }

    @Test
    void rechazaCredencialesInvalidasYDevuelveErrorAnteExcepcion() throws Exception {
        Identificado identificado = mock(Identificado.class);
        try (MockedConstruction<Cliente> clientes = mockConstruction(
                     Cliente.class, (cliente, contexto) -> when(cliente.buscarCvePwd()).thenReturn(false));
             MockedConstruction<Usuario> usuarios = mockConstruction(
                     Usuario.class, (usuario, contexto) -> when(usuario.buscarCvePwd()).thenReturn(false))) {
            assertEquals("failure", login(identificado, "nadie", "secreto").login());
            assertEquals(1, clientes.constructed().size());
            assertEquals(1, usuarios.constructed().size());
        }

        try (MockedConstruction<Cliente> clientes = mockConstruction(
                Cliente.class, (cliente, contexto) -> when(cliente.buscarCvePwd())
                        .thenThrow(new IllegalStateException("sin base de datos")))) {
            assertEquals("error", login(identificado, "cliente", "secreto").login());
            assertEquals(1, clientes.constructed().size());
        }
    }

    @Test
    void invalidaLaSesionAlCerrarSesion() {
        FacesContext facesContext = mock(FacesContext.class);
        ExternalContext externalContext = mock(ExternalContext.class);
        when(facesContext.getExternalContext()).thenReturn(externalContext);
        try (MockedStatic<FacesContext> contexto = mockStatic(FacesContext.class)) {
            contexto.when(FacesContext::getCurrentInstance).thenReturn(facesContext);

            assertEquals("index", new LoginJB().logout());
            verify(externalContext).invalidateSession();
        }
    }

    private static LoginJB login(Identificado identificado, String clave, String password) throws Exception {
        LoginJB login = new LoginJB();
        login.setCve(clave);
        login.setPwd(password);
        Field campo = LoginJB.class.getDeclaredField("identificado");
        campo.setAccessible(true);
        campo.set(login, identificado);
        return login;
    }
}
