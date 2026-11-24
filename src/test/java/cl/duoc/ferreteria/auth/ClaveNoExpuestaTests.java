package cl.duoc.ferreteria.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import cl.duoc.ferreteria.auth.dto.LoginResponse;
import cl.duoc.ferreteria.auth.dto.UsuarioResponse;
import cl.duoc.ferreteria.auth.model.Usuario;
import tools.jackson.databind.json.JsonMapper;

// Movida desde el backend: convierte a JSON cada respuesta con usuario y revisa que
// no aparezca la clave (ni el hash BCrypt). No necesita MySQL
class ClaveNoExpuestaTests {

    private static final String HASH = "$2a$10$hashDePruebaQueNoDebeSalir";

    private final JsonMapper mapper = JsonMapper.builder().build();

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Cliente Demo");
        usuario.setCorreo("cliente@losmaestros.cl");
        usuario.setClave(HASH);
        usuario.setRol("CLIENTE");
        return usuario;
    }

    private void comprobarSinClave(Object respuesta) {
        String json = mapper.writeValueAsString(respuesta);
        assertTrue(json.contains("cliente@losmaestros.cl"), "La respuesta debe traer al usuario");
        assertFalse(json.toLowerCase().contains("clave"), "Campo clave expuesto: " + json);
        assertFalse(json.contains(HASH), "Hash de la clave expuesto: " + json);
    }

    @Test
    void usuarioSinClave() {
        comprobarSinClave(UsuarioResponse.desde(usuario()));
    }

    @Test
    void loginSinClave() {
        comprobarSinClave(new LoginResponse("token.de.prueba", UsuarioResponse.desde(usuario())));
    }
}
