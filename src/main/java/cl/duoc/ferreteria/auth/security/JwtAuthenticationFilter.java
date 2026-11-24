package cl.duoc.ferreteria.auth.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Igual al filtro de clases, con un cambio aprobado por el equipo:
// si llega un Bearer que no valida (alterado o expirado) se responde 401 de inmediato,
// en vez de seguir como anónimo.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtService jwt;
  public JwtAuthenticationFilter(JwtService jwt) { this.jwt = jwt; }

  // Login y registro no usan token: si el navegador manda un Bearer viejo, se ignora
  // (si no, un login válido respondería 401). En /renovar sí se valida
  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String ruta = request.getServletPath();
    return ruta.equals("/api/v1/auth/login") || ruta.equals("/api/v1/auth/registro");
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request,
      HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      try {
        Claims claims = jwt.validar(header.substring(7));
        String correo = claims.getSubject();
        String rol = claims.get("rol", String.class);
        // ROLE_: convierte ADMINISTRADOR en ROLE_ADMINISTRADOR, lo que espera hasRole
        var auth = new UsernamePasswordAuthenticationToken(correo, null,
          List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
        SecurityContextHolder.getContext().setAuthentication(auth);
      } catch (JwtException | IllegalArgumentException e) {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"Token inválido o expirado\"}");
        return;
      }
    }
    chain.doFilter(request, response);
  }
}
