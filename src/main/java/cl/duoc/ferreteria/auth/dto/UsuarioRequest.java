package cl.duoc.ferreteria.auth.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Datos que envía el ADMINISTRADOR en el CRUD de usuarios
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequest {

    // Largos máximos del Anexo 1 (nombre 50, apellidos 100, correo 100, dirección 300)
    @NotBlank
    @Size(max = 50)
    private String nombre;

    @NotBlank
    @Size(max = 100)
    private String apellidos;

    // Formato chileno, igual que el frontend: 12.345.678-5 o 12345678-5 (el dígito verificador lo revisa RutValidador en el servicio)
    @NotBlank
    @Pattern(regexp = "\\d{1,2}\\.?\\d{3}\\.?\\d{3}-?[0-9kK]", message = "debe tener formato 12.345.678-5")
    private String rut;

    @NotBlank
    @Email
    @Size(max = 100)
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

    // Opcional; si viene, debe ser una fecha pasada (formato JSON "2000-05-31")
    @Past
    private LocalDate fechaNacimiento;

    // Región y comuna salen de las listas de src/data/zonas.js del frontend
    @NotBlank
    private String region;

    @NotBlank
    private String comuna;

    @NotBlank
    @Size(max = 300)
    private String direccion;
}
