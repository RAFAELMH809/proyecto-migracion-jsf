package modelo.jbs;

import java.util.List;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;
import jakarta.faces.FacesException;
import modelo.Articulo;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

class ConsultaArticulosTest {
    @Test
    void reiniciaLaPaginaAlBuscarOLimpiarYConservaFiltrosAlPaginar() throws Exception {
        try (MockedConstruction<Articulo> articulos = mockConstruction(Articulo.class, (mock, contexto) -> {
            when(mock.buscarMarcas()).thenReturn(List.of("Nova"));
            when(mock.buscarCategorias()).thenReturn(List.of("Software"));
            when(mock.buscarPagina(any(), any(), any(), anyLong())).thenReturn(new Articulo[0]);
            when(mock.contarCoincidencias(any(), any(), any())).thenReturn(25L);
        })) {
            ConsultaArticulos consulta = new ConsultaArticulos();
            consulta.inicializar();

            assertEquals(1, consulta.getPaginaActual());
            assertEquals(3, consulta.getTotalPaginas());
            assertEquals(List.of("Nova"), consulta.getMarcas());

            consulta.siguiente();
            assertEquals(2, consulta.getPaginaActual());

            consulta.setNombre("Producto");
            consulta.setMarca("Nova");
            consulta.setCategoria("Software");
            consulta.buscar();
            assertEquals(1, consulta.getPaginaActual());

            consulta.siguiente();
            assertEquals(2, consulta.getPaginaActual());
            consulta.limpiar();
            assertEquals(1, consulta.getPaginaActual());
            assertEquals("", consulta.getNombre());
            assertEquals("", consulta.getMarca());
            assertEquals("", consulta.getCategoria());

            verify(articulos.constructed().get(2))
                    .buscarPagina("Producto", "Nova", "Software", 0);
            verify(articulos.constructed().get(3))
                    .buscarPagina("Producto", "Nova", "Software", 1);
            verify(articulos.constructed().get(4))
                    .buscarPagina("", "", "", 0);
        }
    }

    @Test
    void representaCatalogoVacioYNoNavegaFueraDeSusLimites() throws Exception {
        try (MockedConstruction<Articulo> articulos = mockConstruction(Articulo.class, (mock, contexto) -> {
            when(mock.buscarMarcas()).thenReturn(List.of());
            when(mock.buscarCategorias()).thenReturn(List.of());
            when(mock.buscarPagina(any(), any(), any(), anyLong())).thenReturn(new Articulo[0]);
            when(mock.contarCoincidencias(any(), any(), any())).thenReturn(0L);
        })) {
            ConsultaArticulos consulta = new ConsultaArticulos();
            consulta.inicializar();

            assertTrue(consulta.isSinCoincidencias());
            assertEquals(1, consulta.getTotalPaginas());
            assertFalse(consulta.isHayAnterior());
            assertFalse(consulta.isHaySiguiente());
            consulta.anterior();
            consulta.siguiente();
            assertEquals(1, consulta.getPaginaActual());
            verify(articulos.constructed().get(0), times(1))
                    .buscarPagina("", "", "", 0);
        }
    }

    @Test
    void navegaHaciaAtrasYNoAvanzaMasAllaDeLaUltimaPagina() throws Exception {
        try (MockedConstruction<Articulo> articulos = mockConstruction(Articulo.class, (mock, contexto) -> {
            when(mock.buscarMarcas()).thenReturn(List.of("Nova"));
            when(mock.buscarCategorias()).thenReturn(List.of("Software"));
            when(mock.buscarPagina(any(), any(), any(), anyLong())).thenReturn(new Articulo[0]);
            when(mock.contarCoincidencias(any(), any(), any())).thenReturn(11L);
        })) {
            ConsultaArticulos consulta = new ConsultaArticulos();
            consulta.inicializar();
            consulta.siguiente();
            assertTrue(consulta.isHayAnterior());
            assertFalse(consulta.isHaySiguiente());

            consulta.siguiente();
            assertEquals(2, consulta.getPaginaActual());
            consulta.anterior();
            assertEquals(1, consulta.getPaginaActual());
            assertFalse(consulta.isHayAnterior());
            assertEquals(3, articulos.constructed().size());
        }
    }

    @Test
    void envuelveErroresSqlDeInicializacionYRecarga() throws Exception {
        try (MockedConstruction<Articulo> ignored = mockConstruction(
                Articulo.class, (mock, contexto) -> when(mock.buscarMarcas())
                        .thenThrow(new SQLException("fallo en marcas")))) {
            FacesException error = assertThrows(FacesException.class, () -> new ConsultaArticulos().inicializar());
            assertTrue(error.getCause() instanceof SQLException);
        }

        AtomicInteger construcciones = new AtomicInteger();
        try (MockedConstruction<Articulo> articulos = mockConstruction(Articulo.class, (mock, contexto) -> {
            when(mock.buscarMarcas()).thenReturn(List.of());
            when(mock.buscarCategorias()).thenReturn(List.of());
            when(mock.buscarPagina(any(), any(), any(), anyLong())).thenReturn(new Articulo[0]);
            when(mock.contarCoincidencias(any(), any(), any())).thenReturn(0L);
            if (construcciones.incrementAndGet() > 1) {
                when(mock.buscarPagina(any(), any(), any(), anyLong()))
                        .thenThrow(new SQLException("fallo en pagina"));
            }
        })) {
            ConsultaArticulos consulta = new ConsultaArticulos();
            consulta.inicializar();
            FacesException error = assertThrows(FacesException.class, consulta::buscar);
            assertTrue(error.getCause() instanceof SQLException);
            assertEquals(2, articulos.constructed().size());
        }
    }
}
