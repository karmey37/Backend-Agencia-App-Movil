package cl.duoc.agencia.service;

import cl.duoc.agencia.model.Usuario;
import cl.duoc.agencia.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class UsuarioService {
    // Los 4 roles de la app (mismo enum PerfilUsuario del frontend)
    public static final Set<String> PERFILES_VALIDOS = Set.of("EJECUTIVO", "SUPERVISOR", "GERENTE", "COORDINADOR");

    // Minutos que dura el código de recuperación de contraseña
    public static final int MINUTOS_VIGENCIA_CODIGO = 10;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final SecureRandom random = new SecureRandom();

    // 1. Listar todos
    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    // 2. Buscar por ID
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    // 3. Registrar: devuelve null si el correo ya está registrado
    public Usuario registrar(Usuario usuario) {
        String correo = normalizarCorreo(usuario.getCorreo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            return null;
        }
        usuario.setId(null); // el id lo genera la base de datos
        usuario.setCorreo(correo);
        usuario.setPerfil(perfilValido(usuario.getPerfil()));
        usuario.setUltimoAcceso(null);
        return usuarioRepository.save(usuario);
    }

    // 4. Login: si las credenciales son correctas guarda la fecha del acceso en la base de datos
    public Usuario login(String correo, String password) {
        return usuarioRepository.findByCorreoIgnoreCase(normalizarCorreo(correo))
                .filter(usuario -> usuario.getPassword().equals(password))
                .map(usuario -> {
                    usuario.setUltimoAcceso(LocalDateTime.now());
                    return usuarioRepository.save(usuario);
                })
                .orElse(null);
    }

    // 5. Borrar
    public boolean borrar(Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // 6. Actualizar (si no viene contraseña, se mantiene la actual)
    public Usuario actualizar(Long id, Usuario detalles) {
        return usuarioRepository.findById(id).map(usuario -> {
            usuario.setNombre(detalles.getNombre());
            usuario.setCorreo(normalizarCorreo(detalles.getCorreo()));
            if (detalles.getPassword() != null && !detalles.getPassword().isBlank()) {
                usuario.setPassword(detalles.getPassword());
            }
            if (detalles.getPerfil() != null && !detalles.getPerfil().isBlank()) {
                usuario.setPerfil(perfilValido(detalles.getPerfil()));
            }
            usuario.setZona(detalles.getZona());
            return usuarioRepository.save(usuario);
        }).orElse(null);
    }

    // 7. Recuperar contraseña: genera un código de 6 dígitos que vence en 10 minutos.
    //    Devuelve null si el correo no está registrado.
    public String generarCodigoRecuperacion(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(normalizarCorreo(correo))
                .map(usuario -> {
                    String codigo = String.format("%06d", random.nextInt(1_000_000));
                    usuario.setCodigoRecuperacion(codigo);
                    usuario.setCodigoExpira(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA_CODIGO));
                    usuarioRepository.save(usuario);
                    return codigo;
                })
                .orElse(null);
    }

    // 8. Restablecer contraseña: el código debe coincidir y estar vigente; se usa una sola vez
    public boolean restablecerPassword(String correo, String codigo, String nuevaPassword) {
        if (nuevaPassword == null || nuevaPassword.length() < 6) {
            return false;
        }
        return usuarioRepository.findByCorreoIgnoreCase(normalizarCorreo(correo))
                .filter(usuario -> usuario.getCodigoRecuperacion() != null
                        && usuario.getCodigoRecuperacion().equals(codigo))
                .filter(usuario -> usuario.getCodigoExpira() != null
                        && usuario.getCodigoExpira().isAfter(LocalDateTime.now()))
                .map(usuario -> {
                    usuario.setPassword(nuevaPassword);
                    usuario.setCodigoRecuperacion(null);
                    usuario.setCodigoExpira(null);
                    usuarioRepository.save(usuario);
                    return true;
                })
                .orElse(false);
    }

    // Sin perfil se usa EJECUTIVO; un perfil que no es uno de los 4 roles responde 400
    private String perfilValido(String perfil) {
        if (perfil == null || perfil.isBlank()) {
            return "EJECUTIVO";
        }
        String normalizado = perfil.trim().toUpperCase();
        if (!PERFILES_VALIDOS.contains(normalizado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Perfil inválido. Usa EJECUTIVO, SUPERVISOR, GERENTE o COORDINADOR");
        }
        return normalizado;
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}
