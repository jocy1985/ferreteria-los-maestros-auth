package cl.duoc.ferreteria.auth.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.duoc.ferreteria.auth.dto.LoginRequest;
import cl.duoc.ferreteria.auth.dto.LoginResponse;
import cl.duoc.ferreteria.auth.dto.RegistroRequest;
import cl.duoc.ferreteria.auth.dto.UsuarioResponse;
import cl.duoc.ferreteria.auth.exception.ConflictoException;
import cl.duoc.ferreteria.auth.model.Usuario;
import cl.duoc.ferreteria.auth.repository.UsuarioRepository;
import cl.duoc.ferreteria.auth.security.JwtService;
import cl.duoc.ferreteria.auth.util.RutValidador;

// Login (Guía 17), registro de clientes y renovación del token
@Service
public class AuthService {
  private static final String ROL_CLIENTE = "CLIENTE";

  private final UsuarioRepository usuarios;
  private final PasswordEncoder encoder;
  private final JwtService jwt;

  public AuthService(UsuarioRepository usuarios,
      PasswordEncoder encoder, JwtService jwt) {
    this.usuarios = usuarios;
    this.encoder = encoder;
    this.jwt = jwt;
  }

  public LoginResponse login(LoginRequest request) {
    Usuario usuario = usuarios.findByCorreoIgnoreCase(request.correo().trim())
      .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
    // matches: compara la clave recibida con el hash BCrypt guardado
    if (!encoder.matches(request.clave(), usuario.getClave())) {
      throw new BadCredentialsException("Credenciales inválidas");
    }
    return new LoginResponse(jwt.generar(usuario), UsuarioResponse.desde(usuario));
  }

  // Registro público: siempre crea un CLIENTE, nunca acepta el rol desde la solicitud
  public UsuarioResponse registrar(RegistroRequest datos) {
    // Guía 18: el dígito verificador se revisa antes que el correo (400 antes que 409)
    RutValidador.validar(datos.getRut());
    String correo = datos.getCorreo().trim().toLowerCase();
    if (usuarios.existsByCorreo(correo)) {
      throw new ConflictoException("Ya existe una cuenta asociada a ese correo.");
    }
    Usuario usuario = new Usuario();
    usuario.setNombre(datos.getNombre().trim());
    usuario.setRut(datos.getRut().trim());
    usuario.setCorreo(correo);
    usuario.setTelefono(datos.getTelefono().trim());
    usuario.setTipoCliente(datos.getTipoCliente());
    usuario.setClave(encoder.encode(datos.getClave()));
    usuario.setRol(ROL_CLIENTE);
    usuario.setCuentaCorriente(false);
    return UsuarioResponse.desde(usuarios.save(usuario));
  }

  // Renovación: recibe el correo de un token todavía válido y entrega uno nuevo.
  // Se vuelve a leer el usuario para que el token nuevo traiga su rol actual
  public LoginResponse renovar(String correo) {
    Usuario usuario = usuarios.findByCorreoIgnoreCase(correo)
      .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
    return new LoginResponse(jwt.generar(usuario), UsuarioResponse.desde(usuario));
  }
}
