package cl.duoc.ferreteria.auth.dto;

// Respuesta del login y de la renovación: el token y los datos del usuario, nunca la clave
public record LoginResponse(
    String token,
    UsuarioResponse usuario
) {}
