package cl.duoc.ferreteria.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Datos que envía el ADMINISTRADOR en el CRUD de usuarios
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequest {

    @NotBlank
    private String nombre;

    // Formato chileno, igual que el frontend: 12.345.678-5 o 12345678-5 (el dígito verificador lo revisa RutValidador en el servicio)
    @NotBlank
    @Pattern(regexp = "\\d{1,2}\\.?\\d{3}\\.?\\d{3}-?[0-9kK]", message = "debe tener formato 12.345.678-5")
    private String rut;

    @NotBlank
    @Email
    private String correo;

    // Celular chileno: 9 1234 5678, 912345678 o +56 9 1234 5678
    @NotBlank
    @Pattern(regexp = "(\\+?56)? ?9 ?\\d{4} ?\\d{4}", message = "debe ser un celular chileno, por ejemplo 9 1234 5678")
    private String telefono;

    // Obligatoria al crear; en el PUT es opcional (vacía = se conserva la actual). Lo revisa el servicio
    private String clave;

    @NotBlank
    @Pattern(regexp = "ADMINISTRADOR|VENDEDOR|CLIENTE", message = "debe ser ADMINISTRADOR, VENDEDOR o CLIENTE")
    private String rol;

    private String tipoCliente;

    @NotNull
    private Boolean cuentaCorriente;
}
