package cl.duoc.ferreteria.auth.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Auth es el único dueño de Usuario: el backend de la tienda no tiene esta clase.
// Los datos que llegan de afuera se validan en los DTO (RegistroRequest y UsuarioRequest)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String rut;

    // unique: la base también impide correos repetidos
    @Column(nullable = false, unique = true)
    private String correo;

    @Column(nullable = false)
    private String telefono;

    // Hash BCrypt, nunca la clave legible
    @Column(nullable = false)
    private String clave;

    // ADMINISTRADOR, VENDEDOR o CLIENTE
    @Column(nullable = false)
    private String rol;

    private String tipoCliente;

    @Column(nullable = false)
    private Boolean cuentaCorriente;
}
