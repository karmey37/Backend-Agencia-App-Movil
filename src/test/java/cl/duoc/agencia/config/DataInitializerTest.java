package cl.duoc.agencia.config;

import cl.duoc.agencia.model.Organizacion;
import cl.duoc.agencia.model.Usuario;
import cl.duoc.agencia.repository.OrganizacionRepository;
import cl.duoc.agencia.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private OrganizacionRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Test
    void conBaseVacia_cargaOrganizacionesYUnaCuentaPorRol() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(usuarioRepository.existsByCorreoIgnoreCase(anyString())).thenReturn(false);
        CommandLineRunner runner = new DataInitializer().cargarDatosDemo(repository, usuarioRepository);

        runner.run();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Organizacion>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertEquals(3, captor.getValue().size());

        ArgumentCaptor<Usuario> captorUsuarios = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository, times(6)).save(captorUsuarios.capture());
        List<String> perfiles = captorUsuarios.getAllValues().stream().map(Usuario::getPerfil).distinct().toList();
        assertEquals(List.of("EJECUTIVO", "SUPERVISOR", "GERENTE", "COORDINADOR"), perfiles);
    }

    @Test
    void conDatosExistentes_noInsertaNada() throws Exception {
        when(repository.count()).thenReturn(3L);
        when(usuarioRepository.existsByCorreoIgnoreCase(anyString())).thenReturn(true);
        CommandLineRunner runner = new DataInitializer().cargarDatosDemo(repository, usuarioRepository);

        runner.run();

        verify(repository, never()).saveAll(anyList());
        verify(usuarioRepository, never()).save(any());
    }
}
