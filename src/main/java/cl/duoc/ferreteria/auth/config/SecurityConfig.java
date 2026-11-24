package cl.duoc.ferreteria.auth.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import cl.duoc.ferreteria.auth.security.JwtAuthenticationFilter;

// Une el SecurityConfig del auth de clases (BCrypt, login público) con el del backend de clases
// (filtro JWT, STATELESS, 401), porque este Auth además protege su CRUD de usuarios
@Configuration
public class SecurityConfig {
  @Bean PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean SecurityFilterChain filterChain(HttpSecurity http,
      JwtAuthenticationFilter jwtFilter) throws Exception {
    return http.csrf(csrf -> csrf.disable())
      .cors(Customizer.withDefaults())
      .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
        .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
          "/v3/api-docs/**").permitAll()
        // /error: ruta interna donde Spring reenvía los errores. Si cae en denyAll sin identidad,
        // un error se convierte en 401 (así le pasaba al 403 antes de tener accessDeniedHandler)
        .requestMatchers("/error").permitAll()
        // Sin token todavía: iniciar sesión y crear cuenta
        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/registro").permitAll()
        // Renovar exige un token vigente
        .requestMatchers(HttpMethod.POST, "/api/v1/auth/renovar").authenticated()
        .requestMatchers("/api/v1/usuarios/**").hasRole("ADMINISTRADOR")
        .anyRequest().denyAll())
      .exceptionHandling(e -> e
        // 401: sin token (o ruta no declarada sin identidad). En clases era HttpStatusEntryPoint, sin cuerpo
        .authenticationEntryPoint((request, response, excepcion) -> {
          response.setStatus(HttpStatus.UNAUTHORIZED.value());
          response.setContentType("application/json;charset=UTF-8");
          response.getWriter().write("{\"error\":\"Debes iniciar sesión\"}");
        })
        // 403: token válido pero rol insuficiente. Se responde con nuestro formato { "error": ... }
        .accessDeniedHandler((request, response, excepcion) -> {
          response.setStatus(HttpStatus.FORBIDDEN.value());
          response.setContentType("application/json;charset=UTF-8");
          response.getWriter().write("{\"error\":\"No tienes permisos para esta operación\"}");
        }))
      .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
      .build();
  }

  // CORS: solo el frontend de Vite. En clases Auth solo permitía POST; aquí también el CRUD de usuarios
  // Guía 18: el origen permitido sale de app.cors.allowed-origin (localhost:5173 en desarrollo,
  // http://IP_PUBLICA en producción) en vez de ir escrito en el código
  @Bean CorsConfigurationSource corsConfigurationSource(
      @Value("${app.cors.allowed-origin}") String allowedOrigin) {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOrigins(List.of(allowedOrigin));
    c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    c.setAllowedHeaders(List.of("Content-Type", "Authorization"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", c);
    return source;
  }
}
