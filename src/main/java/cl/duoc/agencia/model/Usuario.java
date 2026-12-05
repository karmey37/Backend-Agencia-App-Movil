package cl.duoc.agencia.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "usuarios")
public class Usuario {
    @Column(name = "id_usuario")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 100)
    private String correo;

    // Se recibe en el JSON (registro y login) pero nunca se devuelve
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 100)
    private String password;

    // Mismos valores del enum PerfilUsuario de la app (EJECUTIVO, SUPERVISOR, GERENTE, COORDINADOR)
    @Column(nullable = false, length = 20)
    private String perfil;

    @Column(length = 60)
    private String zona;

    // Se actualiza cada vez que el usuario inicia sesión desde la app
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    // Recuperación de contraseña: código de 6 dígitos y su vencimiento (nunca se exponen en el JSON)
    @JsonIgnore
    @Column(name = "codigo_recuperacion", length = 6)
    private String codigoRecuperacion;

    @JsonIgnore
    @Column(name = "codigo_expira")
    private LocalDateTime codigoExpira;

    // Constructor sin los datos de recuperación (cuentas nuevas y datos de ejemplo)
    public Usuario(Long id, String nombre, String correo, String password, String perfil,
                   String zona, LocalDateTime ultimoAcceso) {
        this(id, nombre, correo, password, perfil, zona, ultimoAcceso, null, null);
    }
}
