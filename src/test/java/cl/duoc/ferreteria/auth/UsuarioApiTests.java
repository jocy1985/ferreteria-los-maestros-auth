package cl.duoc.ferreteria.auth;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import cl.duoc.ferreteria.auth.model.Usuario;
import cl.duoc.ferreteria.auth.security.JwtService;

// EFT: mantenedor de usuarios del administrador con los campos del Anexo 1 (apellidos, fecha de
// nacimiento, región, comuna y dirección). Necesita MySQL (levanta la aplicación), igual que RutApiTests
@SpringBootTest
@AutoConfigureMockMvc
class UsuarioApiTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwt;

    private String token(Long id, String correo, String rol) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setCorreo(correo);
        usuario.setRol(rol);
        return "Bearer " + jwt.generar(usuario);
    }

    private String tokenAdmin() {
        return token(3L, "admin@losmaestros.cl", "ADMINISTRADOR");
    }

    // RUT válido (12.345.678-5). El correo cambia en cada ejecución para no chocar con el UNIQUE
    private String usuario(String apellidos, String direccion) {
        String correo = "mantenedor." + System.nanoTime() + "@correo.cl";
        return """
            {"nombre":"Prueba","apellidos":%s,"rut":"12345678-5","correo":"%s",
             "telefono":"9 1234 5678","clave":"clave123","rol":"CLIENTE","tipoCliente":"Particular",
             "cuentaCorriente":false,"fechaNacimiento":"1990-05-31",
             "region":"Región Metropolitana de Santiago","comuna":"San Miguel","direccion":"%s"}"""
            .formatted(apellidos == null ? "null" : "\"" + apellidos + "\"", correo, direccion);
    }

    @Test
    void crearSinApellidosDa400() throws Exception {
        mvc.perform(post("/api/v1/usuarios").header("Authorization", tokenAdmin())
                .contentType(MediaType.APPLICATION_JSON).content(usuario(null, "Gran Avenida 1234")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(startsWith("apellidos:")));
    }

    @Test
    void direccionDeMasDe300CaracteresDa400() throws Exception {
        mvc.perform(post("/api/v1/usuarios").header("Authorization", tokenAdmin())
                .contentType(MediaType.APPLICATION_JSON).content(usuario("Pérez", "x".repeat(301))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(startsWith("direccion:")));
    }

    // Crea, revisa que la respuesta traiga los datos nuevos y no la clave, y lo elimina (204)
    @Test
    void creaUsuarioCompletoYLoElimina() throws Exception {
        MvcResult resultado = mvc.perform(post("/api/v1/usuarios").header("Authorization", tokenAdmin())
                .contentType(MediaType.APPLICATION_JSON).content(usuario("Pérez Soto", "Gran Avenida 1234")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apellidos").value("Pérez Soto"))
                .andExpect(jsonPath("$.comuna").value("San Miguel"))
                .andExpect(jsonPath("$.fechaNacimiento").value("1990-05-31"))
                .andExpect(jsonPath("$.clave").doesNotExist())
                .andReturn();

        String cuerpo = resultado.getResponse().getContentAsString();
        String id = cuerpo.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(delete("/api/v1/usuarios/" + id).header("Authorization", tokenAdmin()))
                .andExpect(status().isNoContent());
    }

    // El mantenedor es solo del administrador: un vendedor recibe 403
    @Test
    void vendedorNoPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/v1/usuarios").header("Authorization", token(2L, "vendedor@losmaestros.cl", "VENDEDOR")))
                .andExpect(status().isForbidden());
    }
}
