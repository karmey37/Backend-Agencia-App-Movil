package cl.duoc.agencia.dto;

// Cuerpo de POST /usuarios/restablecer
public record RestablecerRequest(String correo, String codigo, String nuevaPassword) {
}
