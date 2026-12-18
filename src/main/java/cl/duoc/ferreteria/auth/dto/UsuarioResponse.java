package cl.duoc.ferreteria.auth.dto;

import java.time.LocalDate;

import cl.duoc.ferreteria.auth.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lo que la API muestra de un usuario: nunca incluye la clave
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String rut;
    private String correo;
    private String telefono;
    private String rol;
    private String tipoCliente;
    private Boolean cuentaCorriente;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String region;
    private String comuna;
    private String direccion;

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getRut(), usuario.getCorreo(),
                usuario.getTelefono(), usuario.getRol(), usuario.getTipoCliente(), usuario.getCuentaCorriente(),
                usuario.getApellidos(), usuario.getFechaNacimiento(), usuario.getRegion(),
                usuario.getComuna(), usuario.getDireccion());
    }
}
