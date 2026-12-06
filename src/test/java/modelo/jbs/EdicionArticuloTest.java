package modelo.jbs;

import java.lang.reflect.Field;
import modelo.Articulo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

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

    private void assertDenegada(String resultado) {
        assertEquals("index?faces-redirect=true", resultado);
        assertTrue(edicion.getOpe().isEmpty());
    }

    private void establecerCampo(String nombre, Object valor) throws Exception {
        Field campo = EdicionArticulo.class.getDeclaredField(nombre);
        campo.setAccessible(true);
        campo.set(edicion, valor);
    }

    private Object leerCampo(String nombre) throws Exception {
        Field campo = EdicionArticulo.class.getDeclaredField(nombre);
        campo.setAccessible(true);
        return campo.get(edicion);
    }
}
