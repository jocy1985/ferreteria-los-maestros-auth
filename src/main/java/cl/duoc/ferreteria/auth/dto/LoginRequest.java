package cl.duoc.ferreteria.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// JSON que recibe POST /api/v1/auth/login
public record LoginRequest(
    @NotBlank @Email String correo,
    @NotBlank String clave
) {}
