package cl.duoc.ferreteria.auth.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

// Swagger de Auth. Lleva el botón Authorize (como el backend de clases) porque
// /api/v1/usuarios y /api/v1/auth/renovar exigen token
@Configuration
@OpenAPIDefinition(
  info = @Info(
    title = "Ferretería Los Maestros - Auth API",
    version = "1.0",
    description = "Login, registro de clientes, emisión y renovación de JWT, y CRUD de usuarios"),
  security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
  name = "bearerAuth",
  type = SecuritySchemeType.HTTP,
  scheme = "bearer",
  bearerFormat = "JWT"
)
public class OpenApiConfig {}
