package modelo.jbs;

import java.lang.reflect.Field;
import modelo.Articulo;
import jakarta.faces.FacesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EdicionArticuloTest {
    @Mock
    private Identificado identificado;

    @InjectMocks
    private EdicionArticulo edicion;

    @BeforeEach
    void configurarAdministrador() {
        when(identificado.isAdministrador()).thenReturn(true);
    }

    @Test
    void prepararAltaLimpiaElArticuloDeUnaModificacionAnterior() throws Exception {
        edicion.prepararModificacion("SW00001");
        Articulo anterior = new Articulo();
        anterior.setClave("SW00001");
        anterior.setNombre("Producto anterior");
        establecerCampo("oArticulo", anterior);

        assertEquals("articuloEdicion", edicion.prepararAlta());

        Articulo nuevo = edicion.getArticulo();
        assertEquals("insertar", edicion.getOpe());
        assertNotSame(anterior, nuevo);
        assertNull(nuevo.getClave());
        assertNull(nuevo.getNombre());
        assertEquals("", leerCampo("claveArticulo"));
    }

    @Test
    void deniegaYRestableceCualquierOperacionSinAdministrador() throws Exception {
        when(identificado.isAdministrador()).thenReturn(false);

        assertDenegada(edicion.prepararAlta());
        assertDenegada(edicion.prepararModificacion("SW00001"));
        assertDenegada(edicion.prepararEliminacion("SW00001"));

        establecerCampo("sOpe", "modificar");
        establecerCampo("claveArticulo", "SW00001");
        Articulo anterior = new Articulo();
        anterior.setClave("SW00001");
        establecerCampo("oArticulo", anterior);

        assertDenegada(edicion.almacena());
        assertEquals("", edicion.getOpe());
        assertEquals("", leerCampo("claveArticulo"));
        assertNull(edicion.getArticulo().getClave());
    }

    @Test
    void persisteLasTresOperacionesYRestableceElEstadoTrasElExito() throws Exception {
        Articulo articulo = mock(Articulo.class);
        when(articulo.insertar()).thenReturn(1);
        when(articulo.modificar()).thenReturn(1);
        when(articulo.eliminar()).thenReturn(1);

        assertEquals("articuloEdicion", edicion.prepararAlta());
        establecerCampo("oArticulo", articulo);
        assertEquals("consultarCatalogo", edicion.almacena());
        verify(articulo).insertar();
        assertEquals("", edicion.getOpe());
        assertNull(edicion.getArticulo().getClave());

        assertEquals("articuloEdicion", edicion.prepararModificacion("SW00001"));
        establecerCampo("oArticulo", articulo);
        assertEquals("consultarCatalogo", edicion.almacena());
        verify(articulo).modificar();

        assertEquals("articuloEdicion", edicion.prepararEliminacion("SW00001"));
        establecerCampo("oArticulo", articulo);
        assertEquals("consultarCatalogo", edicion.almacena());
        verify(articulo).eliminar();
    }

    @Test
    void informaOperacionInvalidaFilasNulasYErroresDePersistencia() throws Exception {
        establecerCampo("sOpe", "desconocida");
        assertEquals("failure", edicion.almacena());

        Articulo sinFilas = mock(Articulo.class);
        when(sinFilas.insertar()).thenReturn(0);
        establecerCampo("sOpe", "insertar");
        establecerCampo("oArticulo", sinFilas);
        assertEquals("failure", edicion.almacena());
        assertEquals("insertar", edicion.getOpe());

        Articulo conError = mock(Articulo.class);
        when(conError.insertar()).thenThrow(new IllegalStateException("fallo"));
        establecerCampo("sOpe", "insertar");
        establecerCampo("oArticulo", conError);
        assertEquals("error", edicion.almacena());
    }

    @Test
    void validaClavesYPresentaLaOperacionSolicitada() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> edicion.prepararModificacion(null));
        assertThrows(IllegalArgumentException.class, () -> edicion.prepararEliminacion(" "));

        assertEquals("Agregar", edicion.getDescOpe());
        edicion.prepararModificacion("SW00001");
        assertEquals("Modificar", edicion.getDescOpe());
        edicion.prepararEliminacion("SW00001");
        assertEquals("Eliminar", edicion.getDescOpe());
    }

    @Test
    void cargaElArticuloSolicitadoYEnvuelveLosErroresDeConsulta() throws Exception {
        try (MockedConstruction<Articulo> articulos = mockConstruction(
                Articulo.class, (articulo, contexto) -> when(articulo.buscar()).thenReturn(true))) {
            EdicionArticulo bean = new EdicionArticulo();
            establecerCampo(bean, "identificado", identificado);
            bean.prepararModificacion("SW00001");

            assertSame(articulos.constructed().get(1), bean.getArticulo());
            verify(articulos.constructed().get(1)).setClave("SW00001");
            verify(articulos.constructed().get(1)).buscar();
        }

        try (MockedConstruction<Articulo> articulos = mockConstruction(
                Articulo.class, (articulo, contexto) -> when(articulo.buscar()).thenReturn(false))) {
            EdicionArticulo bean = new EdicionArticulo();
            establecerCampo(bean, "identificado", identificado);
            bean.prepararModificacion("SW00002");

            assertNull(bean.getArticulo().getClave());
            assertTrue(articulos.constructed().size() >= 2);
        }

        try (MockedConstruction<Articulo> ignored = mockConstruction(
                Articulo.class, (articulo, contexto) -> when(articulo.buscar())
                        .thenThrow(new IllegalStateException("fallo de consulta")))) {
            EdicionArticulo bean = new EdicionArticulo();
            establecerCampo(bean, "identificado", identificado);
            bean.prepararModificacion("SW00003");

            FacesException error = assertThrows(FacesException.class, bean::getArticulo);
            assertTrue(error.getCause() instanceof IllegalStateException);
        }
    }

    private void assertDenegada(String resultado) {
        assertEquals("index?faces-redirect=true", resultado);
        assertTrue(edicion.getOpe().isEmpty());
    }

    private void establecerCampo(String nombre, Object valor) throws Exception {
        establecerCampo(edicion, nombre, valor);
    }

    private static void establecerCampo(EdicionArticulo bean, String nombre, Object valor) throws Exception {
        Field campo = EdicionArticulo.class.getDeclaredField(nombre);
        campo.setAccessible(true);
        campo.set(bean, valor);
    }

    private Object leerCampo(String nombre) throws Exception {
        Field campo = EdicionArticulo.class.getDeclaredField(nombre);
        campo.setAccessible(true);
        return campo.get(edicion);
    }
}
