package modelo.filtro;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import modelo.jbs.Identificado;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FiltroAccesoTest {
    @Test
    void inicializaLaConfiguracionYRedirigeUnaSesionAnonima() throws Exception {
        FilterConfig config = mock(FilterConfig.class);
        ServletContext context = mock(ServletContext.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FilterChain chain = mock(FilterChain.class);
        when(config.getServletContext()).thenReturn(context);
        when(request.getSession()).thenReturn(session);

        FiltroAcceso filtro = new FiltroAcceso();
        filtro.init(config);
        filtro.doFilter(request, response, chain);
        filtro.destroy();

        verify(response).sendRedirect("../index.xhtml");
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void permiteUnaSesionIdentificadaYPropagaElErrorDeLaCadena() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FilterChain chain = mock(FilterChain.class);
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("oIdentificado")).thenReturn(new Identificado());

        FiltroAcceso filtro = new FiltroAcceso();
        filtro.doFilter(request, response, chain);
        verify(chain).doFilter(request, response);

        ServletException error = new ServletException("fallo del recurso");
        org.mockito.Mockito.doThrow(error).when(chain).doFilter(request, response);
        assertThrows(ServletException.class, () -> filtro.doFilter(request, response, chain));
    }

    @Test
    void propagaErroresAlRedirigir() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession()).thenReturn(session);
        IOException error = new IOException("fallo de respuesta");
        org.mockito.Mockito.doThrow(error).when(response).sendRedirect("../index.xhtml");

        assertThrows(IOException.class,
                () -> new FiltroAcceso().doFilter(request, response, mock(FilterChain.class)));
    }
}
