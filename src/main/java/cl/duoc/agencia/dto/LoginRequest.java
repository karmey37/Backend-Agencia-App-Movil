package cl.duoc.agencia.dto;

// Cuerpo de POST /usuarios/login
public record LoginRequest(String correo, String password) {
}
