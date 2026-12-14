package modelo;

import java.util.ArrayList;
import java.util.Date;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObjetosModeloTest {
    @Test
    void conservaLosDatosDeDireccionIncluyendoCamposOpcionalesNulos() {
        Direccion direccion = new Direccion();
        direccion.setCalle("Reforma");
        direccion.setNumExt("10");
        direccion.setNumInt(null);
        direccion.setColonia("Centro");
        direccion.setCiudad("Puebla");
        direccion.setEstado("Puebla");
        direccion.setCodigopostal("72000");

        assertEquals("Reforma", direccion.getCalle());
        assertEquals("10", direccion.getNumExt());
        assertNull(direccion.getNumInt());
        assertEquals("Centro", direccion.getColonia());
        assertEquals("Puebla", direccion.getCiudad());
        assertEquals("Puebla", direccion.getEstado());
        assertEquals("72000", direccion.getCodigopostal());
    }

    @Test
    void conservaLaFechaEstadoArticulosYClienteDeLaVenta() {
        Venta venta = new Venta();
        Date fecha = new Date(0);
        ArrayList<Articulo> articulos = new ArrayList<>();
        Articulo articulo = new Articulo();
        Cliente cliente = new Cliente();

        assertFalse(venta.getApartado());
        assertTrue(venta.getArticulos().isEmpty());
        venta.setFecha(fecha);
        venta.setApartado(true);
        venta.setClaveVenta("V-1");
        venta.setArticulos(articulos);
        venta.setCliente(cliente);
        articulos.add(articulo);

        assertSame(fecha, venta.getFecha());
        assertTrue(venta.getApartado());
        assertEquals("V-1", venta.getClaveVenta());
        assertSame(articulos, venta.getArticulos());
        assertSame(articulo, venta.getArticulos().get(0));
        assertSame(cliente, venta.getCliente());
    }
}
