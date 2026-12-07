package modelo.jbs;

import java.util.List;
import modelo.Articulo;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
}
