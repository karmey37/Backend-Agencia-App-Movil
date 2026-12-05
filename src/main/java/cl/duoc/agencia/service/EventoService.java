package cl.duoc.agencia.service;

import cl.duoc.agencia.model.Evento;
import cl.duoc.agencia.model.Organizacion;
import cl.duoc.agencia.repository.EventoRepository;
import cl.duoc.agencia.repository.OrganizacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EventoService {
    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private OrganizacionRepository organizacionRepository;

    // 1. Listar todos
    public List<Evento> findAll() {
        return eventoRepository.findAll();
    }

    // 2. Buscar por ID
    public Evento buscarPorId(Long id) {
        return eventoRepository.findById(id).orElse(null);
    }

    // 3. Registrar (Crear)
    public Evento registrar(Evento evento) {
        evento.setId(null); // el id lo genera la base de datos
        evento.setOrganizacion(organizacionExistente(evento.getOrganizacion()));
        return eventoRepository.save(evento);
    }

    // 4. Borrar
    public boolean borrar(Long id) {
        if (eventoRepository.existsById(id)) {
            eventoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // 5. Actualizar
    public Evento actualizar(Long id, Evento detalles) {
        return eventoRepository.findById(id).map(evento -> {
            evento.setNombre(detalles.getNombre());
            evento.setTipo(detalles.getTipo());
            evento.setFechaInicio(detalles.getFechaInicio());
            evento.setFechaTermino(detalles.getFechaTermino());
            evento.setComuna(detalles.getComuna());
            evento.setUbicacion(detalles.getUbicacion());
            evento.setAsistentesEstimados(detalles.getAsistentesEstimados());
            evento.setDescripcion(detalles.getDescripcion());
            evento.setOrganizacion(organizacionExistente(detalles.getOrganizacion()));
            return eventoRepository.save(evento);
        }).orElse(null);
    }

    // El evento debe apuntar a una organización que exista en la base de datos (si no, 400)
    private Organizacion organizacionExistente(Organizacion organizacion) {
        if (organizacion == null || organizacion.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El evento debe tener una organización");
        }
        return organizacionRepository.findById(organizacion.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La organización no existe"));
    }
}
