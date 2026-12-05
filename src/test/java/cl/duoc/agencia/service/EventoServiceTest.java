package cl.duoc.agencia.service;

import cl.duoc.agencia.model.Evento;
import cl.duoc.agencia.model.Organizacion;
import cl.duoc.agencia.repository.EventoRepository;
import cl.duoc.agencia.repository.OrganizacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventoServiceTest {

    @Mock
    private EventoRepository repository;

    @Mock
    private OrganizacionRepository organizacionRepository;

    @InjectMocks
    private EventoService service;

    private final Organizacion org = new Organizacion(1L, "Retail Andino S.A.", "EMPRESA", "Retail",
            "Santiago", "", "", "");

    private Evento crear(Long id, Organizacion organizacion) {
        return new Evento(id, "Feria Laboral", "FERIA_EMPRESARIAL", LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 11), "Santiago", "Parque O'Higgins", 500, "", organizacion);
    }

    @Test
    void findAll_devuelveTodosLosEventos() {
        when(repository.findAll()).thenReturn(List.of(crear(1L, org)));

        assertEquals(1, service.findAll().size());
    }

    @Test
    void buscarPorId_existenteEInexistente() {
        Evento evento = crear(1L, org);
        when(repository.findById(1L)).thenReturn(Optional.of(evento));
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertSame(evento, service.buscarPorId(1L));
        assertNull(service.buscarPorId(99L));
    }

    @Test
    void registrar_conOrganizacionExistente_guardaConIdNulo() {
        Evento entrada = crear(77L, new Organizacion(1L, null, null, null, null, null, null, null));
        when(organizacionRepository.findById(1L)).thenReturn(Optional.of(org));
        when(repository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        Evento guardado = service.registrar(entrada);

        assertNull(guardado.getId());
        assertSame(org, guardado.getOrganizacion());
    }

    @Test
    void registrar_sinOrganizacion_lanza400() {
        assertThrows(ResponseStatusException.class, () -> service.registrar(crear(null, null)));
        verify(repository, never()).save(any());
    }

    @Test
    void registrar_organizacionSinId_lanza400() {
        Organizacion sinId = new Organizacion(null, "X", "EMPRESA", "R", "C", "", "", "");

        assertThrows(ResponseStatusException.class, () -> service.registrar(crear(null, sinId)));
    }

    @Test
    void registrar_organizacionInexistente_lanza400() {
        when(organizacionRepository.findById(99L)).thenReturn(Optional.empty());
        Organizacion inexistente = new Organizacion(99L, null, null, null, null, null, null, null);

        assertThrows(ResponseStatusException.class, () -> service.registrar(crear(null, inexistente)));
        verify(repository, never()).save(any());
    }

    @Test
    void borrar_existenteEInexistente() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.existsById(99L)).thenReturn(false);

        assertTrue(service.borrar(1L));
        assertFalse(service.borrar(99L));
        verify(repository).deleteById(1L);
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void actualizar_existente_copiaTodosLosCampos() {
        Evento existente = crear(1L, org);
        Organizacion otra = new Organizacion(2L, "Municipalidad", "MUNICIPALIDAD", "Gobierno", "Puente Alto", "", "", "");
        Evento detalles = new Evento(null, "Jornada", "JORNADA_BENEFICIOS", LocalDate.of(2027, 1, 5),
                LocalDate.of(2027, 1, 6), "Puente Alto", "Plaza", 200, "nueva", otra);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(organizacionRepository.findById(2L)).thenReturn(Optional.of(otra));
        when(repository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        Evento resultado = service.actualizar(1L, detalles);

        assertEquals(1L, resultado.getId());
        assertEquals("Jornada", resultado.getNombre());
        assertEquals("JORNADA_BENEFICIOS", resultado.getTipo());
        assertEquals(LocalDate.of(2027, 1, 5), resultado.getFechaInicio());
        assertEquals(LocalDate.of(2027, 1, 6), resultado.getFechaTermino());
        assertEquals("Puente Alto", resultado.getComuna());
        assertEquals("Plaza", resultado.getUbicacion());
        assertEquals(200, resultado.getAsistentesEstimados());
        assertEquals("nueva", resultado.getDescripcion());
        assertSame(otra, resultado.getOrganizacion());
    }

    @Test
    void actualizar_inexistente_devuelveNull() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.actualizar(99L, crear(null, org)));
        verify(repository, never()).save(any());
    }
}
