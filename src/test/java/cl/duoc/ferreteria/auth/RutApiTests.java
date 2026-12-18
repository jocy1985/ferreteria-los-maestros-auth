package cl.duoc.ferreteria.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import cl.duoc.ferreteria.auth.model.Usuario;
import cl.duoc.ferreteria.auth.security.JwtService;

// Guía 18: un RUT con formato correcto pero dígito verificador incorrecto responde 400 en
// registro, POST y PUT de usuarios. Ninguna solicitud llega a guardar: el servicio la rechaza
// antes. Necesita MySQL (levanta la aplicación), igual que JwtServiceTests
@SpringBootTest
@AutoConfigureMockMvc
class RutApiTests {

    private static final String ERROR = "rut: dígito verificador inválido";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwt;

    private String tokenAdmin() {
        Usuario admin = new Usuario();
        admin.setId(3L);
        admin.setCorreo("admin@losmaestros.cl");
        admin.setRol("ADMINISTRADOR");
        return jwt.generar(admin);
    }

    // Formato válido (pasa el @Pattern) pero el dígito correcto de 12.345.678 es 5, no 9
    private static final String USUARIO_RUT_MALO = """
            {"nombre":"Prueba Rut","rut":"12.345.678-9","correo":"rut.malo@correo.cl",
             "telefono":"9 1234 5678","clave":"clave123","tipoCliente":"Particular",
             "rol":"CLIENTE","cuentaCorriente":false,"apellidos":"Prueba",
             "region":"Región Metropolitana de Santiago","comuna":"San Miguel",
             "direccion":"Gran Avenida 1234"}""";

    @Test
    void registroConDigitoIncorrectoDa400() throws Exception {
        mvc.perform(post("/api/v1/auth/registro")
                .contentType(MediaType.APPLICATION_JSON).content(USUARIO_RUT_MALO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(ERROR));
    }

    @Test
    void crearUsuarioConDigitoIncorrectoDa400() throws Exception {
        mvc.perform(post("/api/v1/usuarios").header("Authorization", "Bearer " + tokenAdmin())
                .contentType(MediaType.APPLICATION_JSON).content(USUARIO_RUT_MALO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(ERROR));
    }

    // El usuario 1 lo crea DatosIniciales; el PUT se rechaza antes de modificarlo
    @Test
    void actualizarUsuarioConDigitoIncorrectoDa400() throws Exception {
        mvc.perform(put("/api/v1/usuarios/1").header("Authorization", "Bearer " + tokenAdmin())
                .contentType(MediaType.APPLICATION_JSON).content(USUARIO_RUT_MALO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(ERROR));
    }
}
