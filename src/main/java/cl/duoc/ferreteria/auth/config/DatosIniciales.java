package cl.duoc.ferreteria.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.duoc.ferreteria.auth.model.Usuario;
import cl.duoc.ferreteria.auth.repository.UsuarioRepository;

// Como en clases: crea los usuarios de prueba al arrancar, con la clave cifrada en BCrypt.
// Se crean en este orden para que en una base nueva queden con ids 1, 2 y 3,
// los mismos usuario_id que ya tienen las boletas de prueba del backend.
// Guía 18: las claves salen de app.demo.* En desarrollo valen cliente123, vendedor123 y admin123;
// en producción (perfil prod) se entregan con DEMO_CLAVE_CLIENTE, DEMO_CLAVE_VENDEDOR y
// DEMO_CLAVE_ADMIN, sin valor por defecto. Ojo: solo se usan al crear un usuario que no existe,
// así que cambiar la variable después no cambia la clave de un usuario ya creado.
@Configuration
public class DatosIniciales {
  @Bean CommandLineRunner usuariosIniciales(UsuarioRepository repo,
      PasswordEncoder encoder,
      @Value("${app.demo.clave-cliente}") String claveCliente,
      @Value("${app.demo.clave-vendedor}") String claveVendedor,
      @Value("${app.demo.clave-admin}") String claveAdmin) {
    return args -> {
      crear(repo, encoder, "Cliente Demo", "11.111.111-1", "cliente@losmaestros.cl",
        "+56 9 5555 1111", claveCliente, "CLIENTE", "Contratista / Maestro de obra", true);
      crear(repo, encoder, "Vendedor Demo", "12.345.678-5", "vendedor@losmaestros.cl",
        "+56 9 5555 2222", claveVendedor, "VENDEDOR", "Interno", false);
      crear(repo, encoder, "Administrador Demo", "9.876.543-3", "admin@losmaestros.cl",
        "+56 9 5555 3333", claveAdmin, "ADMINISTRADOR", "Interno", false);
    };
  }

  // Si el correo ya existe no hace nada: se puede arrancar Auth muchas veces
  private void crear(UsuarioRepository repo, PasswordEncoder encoder, String nombre, String rut,
      String correo, String telefono, String clave, String rol, String tipoCliente,
      boolean cuentaCorriente) {
    if (repo.findByCorreoIgnoreCase(correo).isEmpty()) {
      repo.save(new Usuario(null, nombre, rut, correo, telefono, encoder.encode(clave),
        rol, tipoCliente, cuentaCorriente, null, null, null, null, null));
    }
  }
}
