package cl.duoc.ferreteria.auth.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.ferreteria.auth.dto.UsuarioRequest;
import cl.duoc.ferreteria.auth.dto.UsuarioResponse;
import cl.duoc.ferreteria.auth.service.UsuarioService;
import jakarta.validation.Valid;

// Solo ADMINISTRADOR (SecurityConfig). Siempre responde UsuarioResponse, sin la clave
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
  private final UsuarioService service;
  public UsuarioController(UsuarioService service) { this.service = service; }

  @GetMapping public List<UsuarioResponse> listar() {
    return service.listar().stream().map(UsuarioResponse::desde).toList();
  }

  @GetMapping("/{id}") public UsuarioResponse buscar(@PathVariable Long id) {
    return UsuarioResponse.desde(service.buscar(id));
  }

  @PostMapping
  public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest usuario) {
    return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponse.desde(service.guardar(usuario)));
  }

  @PutMapping("/{id}")
  public UsuarioResponse actualizar(@PathVariable Long id,
      @Valid @RequestBody UsuarioRequest usuario) {
    return UsuarioResponse.desde(service.actualizar(id, usuario));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
