package cl.duoc.agencia.controller;

import cl.duoc.agencia.dto.LoginRequest;
import cl.duoc.agencia.dto.MensajeResponse;
import cl.duoc.agencia.dto.RecuperacionResponse;
import cl.duoc.agencia.dto.RecuperarRequest;
import cl.duoc.agencia.dto.RestablecerRequest;
import cl.duoc.agencia.model.Usuario;
import cl.duoc.agencia.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // 1. GET: Listar todos
    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.findAll());
    }

    // 2. GET: Buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id);
        if (usuario == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(usuario);
    }

    // 3. POST: Registrar (409 si el correo ya existe)
    @PostMapping
    public ResponseEntity<Usuario> registrar(@RequestBody Usuario usuario) {
        Usuario nuevo = usuarioService.registrar(usuario);
        if (nuevo == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
    }

    // 4. POST: Login (401 si el correo o la contraseña no coinciden)
    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@RequestBody LoginRequest credenciales) {
        Usuario usuario = usuarioService.login(credenciales.correo(), credenciales.password());
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(usuario);
    }

    // 5. POST: Recuperar contraseña (404 si el correo no está registrado).
    //    Como el proyecto no tiene servidor de correo, el código se devuelve en la respuesta
    //    y la app lo muestra simulando el correo que recibiría el usuario.
    @PostMapping("/recuperar")
    public ResponseEntity<RecuperacionResponse> recuperar(@RequestBody RecuperarRequest solicitud) {
        String codigo = usuarioService.generarCodigoRecuperacion(solicitud.correo());
        if (codigo == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(new RecuperacionResponse(
                "Código generado. Vence en " + UsuarioService.MINUTOS_VIGENCIA_CODIGO + " minutos.", codigo));
    }

    // 6. POST: Restablecer contraseña con el código (400 si es incorrecto o venció)
    @PostMapping("/restablecer")
    public ResponseEntity<MensajeResponse> restablecer(@RequestBody RestablecerRequest solicitud) {
        boolean cambiada = usuarioService.restablecerPassword(
                solicitud.correo(), solicitud.codigo(), solicitud.nuevaPassword());
        if (cambiada) {
            return ResponseEntity.ok(new MensajeResponse("Contraseña actualizada"));
        }
        return ResponseEntity.badRequest().body(new MensajeResponse("Código incorrecto o vencido"));
    }

    // 7. PUT: Actualizar
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        Usuario actualizado = usuarioService.actualizar(id, usuario);
        if (actualizado != null) {
            return ResponseEntity.ok(actualizado);
        }
        return ResponseEntity.notFound().build();
    }

    // 8. DELETE: Borrar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        if (usuarioService.borrar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
