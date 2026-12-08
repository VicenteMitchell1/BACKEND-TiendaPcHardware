package cl.pchardware.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Past;
import lombok.Data;

import java.time.LocalDate;

/** Alta y edición de usuarios por el administrador. La contraseña es obligatoria sólo al crear. */
@Data
public class UsuarioRequest {
    @Email(message = "El email no tiene un formato válido")
    @NotBlank(message = "El email es obligatorio")
    private String email;

    @Size(min = 4, max = 72, message = "La contraseña debe tener entre 4 y 72 caracteres")
    private String password;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String apellido;
    private String rut;
    /** ADMIN, VENDEDOR o CLIENTE (por defecto CLIENTE). */
    private String rol;
    private Boolean activo;

    /** Opcional; debe ser una fecha pasada (formato yyyy-MM-dd). */
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    private LocalDate fechaNacimiento;

    // Domicilio (Anexo 1): la comuna debe pertenecer a la región; la dirección admite hasta 300 caracteres.
    private String region;
    private String comuna;
    @Size(max = 300, message = "La dirección admite hasta 300 caracteres")
    private String direccion;
}
