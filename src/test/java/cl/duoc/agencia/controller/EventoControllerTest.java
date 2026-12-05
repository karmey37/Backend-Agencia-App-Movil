package cl.duoc.agencia.controller;

import cl.duoc.agencia.model.Evento;
import cl.duoc.agencia.model.Organizacion;
import cl.duoc.agencia.service.EventoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventoControllerTest {

    @Mock
    private EventoService service;

    @InjectMocks
    private EventoController controller;

    private Evento crear(Long id) {
        Organizacion org = new Organizacion(1L, "Org", "EMPRESA", "Retail", "Santiago", "", "", "");
        return new Evento(id, "Feria", "FERIA_EMPRESARIAL", LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 10), "Santiago", "", 100, "", org);
    }

    @Test
    void listar_devuelve200() {
        when(service.findAll()).thenReturn(List.of(crear(1L), crear(2L)));

        var respuesta = controller.listar();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(2, respuesta.getBody().size());
    }

    @Test
    void buscarPorId_devuelve200o404() {
        when(service.buscarPorId(1L)).thenReturn(crear(1L));
        when(service.buscarPorId(99L)).thenReturn(null);

        assertEquals(HttpStatus.OK, controller.buscarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.buscarPorId(99L).getStatusCode());
    }

    @Test
    void registrar_devuelve201() {
        Evento entrada = crear(null);
        when(service.registrar(entrada)).thenReturn(crear(9L));

        var respuesta = controller.registrar(entrada);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(9L, respuesta.getBody().getId());
    }

    @Test
    void actualizar_devuelve200o404() {
        Evento entrada = crear(null);
        when(service.actualizar(1L, entrada)).thenReturn(crear(1L));
        when(service.actualizar(99L, entrada)).thenReturn(null);

        assertEquals(HttpStatus.OK, controller.actualizar(1L, entrada).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.actualizar(99L, entrada).getStatusCode());
    }

    @Test
    void borrar_devuelve204o404() {
        when(service.borrar(1L)).thenReturn(true);
        when(service.borrar(99L)).thenReturn(false);

        assertEquals(HttpStatus.NO_CONTENT, controller.borrar(1L).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.borrar(99L).getStatusCode());
    }
}
