package cl.duoc.agencia.controller;

import cl.duoc.agencia.dto.LoginRequest;
import cl.duoc.agencia.dto.RecuperarRequest;
import cl.duoc.agencia.dto.RestablecerRequest;
import cl.duoc.agencia.model.Usuario;
import cl.duoc.agencia.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService service;

    @InjectMocks
    private UsuarioController controller;

    private Usuario crear(Long id) {
        return new Usuario(id, "Camila", "a@agencia.cl", "Ejec1234", "EJECUTIVO", "", null);
    }

    @Test
    void listar_devuelve200() {
        when(service.findAll()).thenReturn(List.of(crear(1L)));

        assertEquals(HttpStatus.OK, controller.listar().getStatusCode());
    }

    @Test
    void buscarPorId_devuelve200o404() {
        when(service.buscarPorId(1L)).thenReturn(crear(1L));
        when(service.buscarPorId(99L)).thenReturn(null);

        assertEquals(HttpStatus.OK, controller.buscarPorId(1L).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.buscarPorId(99L).getStatusCode());
    }

    @Test
    void registrar_nuevo_devuelve201() {
        Usuario entrada = crear(null);
        when(service.registrar(entrada)).thenReturn(crear(5L));

        var respuesta = controller.registrar(entrada);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(5L, respuesta.getBody().getId());
    }

    @Test
    void registrar_correoDuplicado_devuelve409() {
        Usuario entrada = crear(null);
        when(service.registrar(entrada)).thenReturn(null);

        assertEquals(HttpStatus.CONFLICT, controller.registrar(entrada).getStatusCode());
    }

    @Test
    void login_devuelve200o401() {
        when(service.login("a@agencia.cl", "Ejec1234")).thenReturn(crear(1L));
        when(service.login("a@agencia.cl", "mala")).thenReturn(null);

        assertEquals(HttpStatus.OK, controller.login(new LoginRequest("a@agencia.cl", "Ejec1234")).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, controller.login(new LoginRequest("a@agencia.cl", "mala")).getStatusCode());
    }

    @Test
    void recuperar_correoExistente_devuelve200ConElCodigo() {
        when(service.generarCodigoRecuperacion("a@agencia.cl")).thenReturn("123456");

        var respuesta = controller.recuperar(new RecuperarRequest("a@agencia.cl"));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals("123456", respuesta.getBody().codigo());
    }

    @Test
    void recuperar_correoInexistente_devuelve404() {
        when(service.generarCodigoRecuperacion("x@agencia.cl")).thenReturn(null);

        assertEquals(HttpStatus.NOT_FOUND, controller.recuperar(new RecuperarRequest("x@agencia.cl")).getStatusCode());
    }

    @Test
    void restablecer_devuelve200o400() {
        when(service.restablecerPassword("a@agencia.cl", "123456", "Nueva123")).thenReturn(true);
        when(service.restablecerPassword("a@agencia.cl", "000000", "Nueva123")).thenReturn(false);

        assertEquals(HttpStatus.OK,
                controller.restablecer(new RestablecerRequest("a@agencia.cl", "123456", "Nueva123")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.restablecer(new RestablecerRequest("a@agencia.cl", "000000", "Nueva123")).getStatusCode());
    }

    @Test
    void actualizar_devuelve200o404() {
        Usuario entrada = crear(null);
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
