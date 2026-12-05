package cl.duoc.agencia.service;

import cl.duoc.agencia.model.Usuario;
import cl.duoc.agencia.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    private Usuario crear(Long id, String correo) {
        return new Usuario(id, "Camila Rojas", correo, "Ejec1234", "EJECUTIVO", "Zona Centro", null);
    }

    @Test
    void findAll_devuelveTodosLosUsuarios() {
        when(repository.findAll()).thenReturn(List.of(crear(1L, "a@agencia.cl"), crear(2L, "b@agencia.cl")));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void buscarPorId_existenteEInexistente() {
        Usuario usuario = crear(1L, "a@agencia.cl");
        when(repository.findById(1L)).thenReturn(Optional.of(usuario));
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertSame(usuario, service.buscarPorId(1L));
        assertNull(service.buscarPorId(99L));
    }

    @Test
    void registrar_correoNuevo_normalizaElCorreoYAsignaPerfilPorDefecto() {
        Usuario entrada = new Usuario(55L, "Nuevo", "  Nuevo@Agencia.CL ", "Clave123", null, null, null);
        when(repository.existsByCorreoIgnoreCase("nuevo@agencia.cl")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario guardado = service.registrar(entrada);

        assertNull(guardado.getId());
        assertEquals("nuevo@agencia.cl", guardado.getCorreo());
        assertEquals("EJECUTIVO", guardado.getPerfil());
        verify(repository).save(entrada);
    }

    @Test
    void registrar_conPerfilIndicado_loRespeta() {
        Usuario entrada = new Usuario(null, "Sup", "sup@agencia.cl", "Clave123", "SUPERVISOR", null, null);
        when(repository.existsByCorreoIgnoreCase("sup@agencia.cl")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("SUPERVISOR", service.registrar(entrada).getPerfil());
    }

    @Test
    void registrar_conCadaUnoDeLosCuatroRoles_loGuardaEnMayusculas() {
        when(repository.existsByCorreoIgnoreCase(any())).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        for (String perfil : List.of("ejecutivo", "Supervisor", "GERENTE", " coordinador ")) {
            Usuario entrada = new Usuario(null, "N", "n@agencia.cl", "Clave123", perfil, null, null);
            assertEquals(perfil.trim().toUpperCase(), service.registrar(entrada).getPerfil());
        }
    }

    @Test
    void registrar_perfilInexistente_lanza400YNoGuarda() {
        when(repository.existsByCorreoIgnoreCase("n@agencia.cl")).thenReturn(false);
        Usuario entrada = new Usuario(null, "N", "n@agencia.cl", "Clave123", "ADMIN", null, null);

        assertThrows(ResponseStatusException.class, () -> service.registrar(entrada));
        verify(repository, never()).save(any());
    }

    @Test
    void actualizar_perfilInexistente_lanza400() {
        when(repository.findById(1L)).thenReturn(Optional.of(crear(1L, "a@agencia.cl")));
        Usuario detalles = new Usuario(null, "N", "a@agencia.cl", "", "JEFE", null, null);

        assertThrows(ResponseStatusException.class, () -> service.actualizar(1L, detalles));
        verify(repository, never()).save(any());
    }

    @Test
    void registrar_correoDuplicado_devuelveNullYNoGuarda() {
        when(repository.existsByCorreoIgnoreCase("a@agencia.cl")).thenReturn(true);

        assertNull(service.registrar(crear(null, "a@agencia.cl")));
        verify(repository, never()).save(any());
    }

    @Test
    void login_credencialesCorrectas_guardaElUltimoAcceso() {
        Usuario usuario = crear(1L, "a@agencia.cl");
        when(repository.findByCorreoIgnoreCase("a@agencia.cl")).thenReturn(Optional.of(usuario));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = service.login(" A@agencia.cl ", "Ejec1234");

        assertNotNull(resultado);
        assertNotNull(resultado.getUltimoAcceso());
        verify(repository).save(usuario);
    }

    @Test
    void login_passwordIncorrecta_devuelveNull() {
        when(repository.findByCorreoIgnoreCase("a@agencia.cl")).thenReturn(Optional.of(crear(1L, "a@agencia.cl")));

        assertNull(service.login("a@agencia.cl", "otra"));
        verify(repository, never()).save(any());
    }

    @Test
    void login_correoInexistente_devuelveNull() {
        when(repository.findByCorreoIgnoreCase("")).thenReturn(Optional.empty());

        assertNull(service.login(null, "x"));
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
    void actualizar_conPassword_copiaTodosLosCampos() {
        Usuario existente = crear(1L, "a@agencia.cl");
        Usuario detalles = new Usuario(null, "Nuevo Nombre", "B@agencia.cl", "Nueva123", "SUPERVISOR", "Nacional", null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = service.actualizar(1L, detalles);

        assertEquals("Nuevo Nombre", resultado.getNombre());
        assertEquals("b@agencia.cl", resultado.getCorreo());
        assertEquals("Nueva123", resultado.getPassword());
        assertEquals("SUPERVISOR", resultado.getPerfil());
        assertEquals("Nacional", resultado.getZona());
    }

    @Test
    void actualizar_sinPasswordNiPerfil_mantieneLosActuales() {
        Usuario existente = crear(1L, "a@agencia.cl");
        Usuario detalles = new Usuario(null, "Otro", "a@agencia.cl", "", null, "Zona Sur", null);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = service.actualizar(1L, detalles);

        assertEquals("Ejec1234", resultado.getPassword());
        assertEquals("EJECUTIVO", resultado.getPerfil());
    }

    // ---------- recuperación de contraseña ----------

    @Test
    void generarCodigo_correoExistente_guardaCodigoDe6DigitosConVencimiento() {
        Usuario usuario = crear(1L, "a@agencia.cl");
        when(repository.findByCorreoIgnoreCase("a@agencia.cl")).thenReturn(Optional.of(usuario));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        String codigo = service.generarCodigoRecuperacion(" A@agencia.cl ");

        assertNotNull(codigo);
        assertTrue(codigo.matches("\\d{6}"));
        assertEquals(codigo, usuario.getCodigoRecuperacion());
        assertTrue(usuario.getCodigoExpira().isAfter(LocalDateTime.now()));
        verify(repository).save(usuario);
    }

    @Test
    void generarCodigo_correoInexistente_devuelveNull() {
        when(repository.findByCorreoIgnoreCase("x@agencia.cl")).thenReturn(Optional.empty());

        assertNull(service.generarCodigoRecuperacion("x@agencia.cl"));
        verify(repository, never()).save(any());
    }

    private Usuario conCodigo(String codigo, LocalDateTime expira) {
        Usuario usuario = crear(1L, "a@agencia.cl");
        usuario.setCodigoRecuperacion(codigo);
        usuario.setCodigoExpira(expira);
        return usuario;
    }

    @Test
    void restablecer_codigoCorrectoYVigente_cambiaLaPasswordYBorraElCodigo() {
        Usuario usuario = conCodigo("123456", LocalDateTime.now().plusMinutes(5));
        when(repository.findByCorreoIgnoreCase("a@agencia.cl")).thenReturn(Optional.of(usuario));
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertTrue(service.restablecerPassword("a@agencia.cl", "123456", "Nueva123"));
        assertEquals("Nueva123", usuario.getPassword());
        assertNull(usuario.getCodigoRecuperacion());
        assertNull(usuario.getCodigoExpira());
    }

    @Test
    void restablecer_codigoIncorrecto_devuelveFalse() {
        when(repository.findByCorreoIgnoreCase("a@agencia.cl"))
                .thenReturn(Optional.of(conCodigo("123456", LocalDateTime.now().plusMinutes(5))));

        assertFalse(service.restablecerPassword("a@agencia.cl", "000000", "Nueva123"));
        verify(repository, never()).save(any());
    }

    @Test
    void restablecer_codigoVencido_devuelveFalse() {
        when(repository.findByCorreoIgnoreCase("a@agencia.cl"))
                .thenReturn(Optional.of(conCodigo("123456", LocalDateTime.now().minusMinutes(1))));

        assertFalse(service.restablecerPassword("a@agencia.cl", "123456", "Nueva123"));
    }

    @Test
    void restablecer_sinCodigoSolicitado_devuelveFalse() {
        when(repository.findByCorreoIgnoreCase("a@agencia.cl"))
                .thenReturn(Optional.of(conCodigo(null, null)));

        assertFalse(service.restablecerPassword("a@agencia.cl", "123456", "Nueva123"));
    }

    @Test
    void restablecer_codigoSinVencimiento_devuelveFalse() {
        when(repository.findByCorreoIgnoreCase("a@agencia.cl"))
                .thenReturn(Optional.of(conCodigo("123456", null)));

        assertFalse(service.restablecerPassword("a@agencia.cl", "123456", "Nueva123"));
    }

    @Test
    void restablecer_passwordCortaONula_devuelveFalseSinConsultar() {
        assertFalse(service.restablecerPassword("a@agencia.cl", "123456", "123"));
        assertFalse(service.restablecerPassword("a@agencia.cl", "123456", null));
        verify(repository, never()).findByCorreoIgnoreCase(any());
    }

    @Test
    void actualizar_inexistente_devuelveNull() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.actualizar(99L, crear(null, "x@agencia.cl")));
        verify(repository, never()).save(any());
    }
}
