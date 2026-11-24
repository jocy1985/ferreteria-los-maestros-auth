package cl.duoc.ferreteria.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import cl.duoc.ferreteria.auth.model.Usuario;
import cl.duoc.ferreteria.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

// Generación y verificación del token (pauta 4b). Levanta la aplicación, por eso necesita MySQL
@SpringBootTest
class JwtServiceTests {

    @Autowired
    private JwtService jwt;

    private Usuario vendedor() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setCorreo("vendedor@losmaestros.cl");
        usuario.setRol("VENDEDOR");
        return usuario;
    }

    @Test
    void elTokenTraeCorreoRolEId() {
        Claims claims = jwt.validar(jwt.generar(vendedor()));
        assertEquals("vendedor@losmaestros.cl", claims.getSubject());
        assertEquals("VENDEDOR", claims.get("rol", String.class));
        assertEquals(2L, claims.get("id", Long.class));
    }

    @Test
    void unTokenAlteradoSeRechaza() {
        String token = jwt.generar(vendedor());
        // Se cambia un carácter dentro de la firma (la última parte del token)
        int posicion = token.length() - 10;
        char nuevo = token.charAt(posicion) == 'A' ? 'B' : 'A';
        String alterado = token.substring(0, posicion) + nuevo + token.substring(posicion + 1);
        assertThrows(JwtException.class, () -> jwt.validar(alterado));
    }
}
