package cl.duoc.ferreteria.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.ferreteria.auth.dto.LoginRequest;
import cl.duoc.ferreteria.auth.dto.LoginResponse;
import cl.duoc.ferreteria.auth.dto.RegistroRequest;
import cl.duoc.ferreteria.auth.dto.UsuarioResponse;
import cl.duoc.ferreteria.auth.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService auth;
  public AuthController(AuthService auth) { this.auth = auth; }

  // Público: entrega el JWT (200) o 401 si las credenciales no coinciden
  @PostMapping("/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {
    return auth.login(request);
  }

  // Público: crea un CLIENTE (201) o 409 si el correo ya existe
  @PostMapping("/registro")
  public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(auth.registrar(datos));
  }

  // Requiere un token válido. Spring entrega la identidad que armó JwtAuthenticationFilter;
  // getName() es el correo (subject del token)
  @PostMapping("/renovar")
  public LoginResponse renovar(Authentication autenticacion) {
    return auth.renovar(autenticacion.getName());
  }
}
