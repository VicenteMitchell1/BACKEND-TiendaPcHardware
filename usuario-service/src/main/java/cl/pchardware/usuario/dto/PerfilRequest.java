package cl.pchardware.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Past;
import lombok.Data;

import java.time.LocalDate;

/**
 * Datos que el propio usuario puede cambiar en "Mi perfil". El rol, el estado y el RUT no se editan aquí.
 * La fecha de nacimiento y el domicilio son opcionales en la petición: si no vienen, se conservan.
 */
@Data
public class PerfilRequest {
    @Email(message = "El email no tiene un formato válido")
    @NotBlank(message = "El email es obligatorio")
    @Size(max = 100, message = "El email admite hasta 100 caracteres")
    private String email;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
    private String nombre;

    @Size(max = 100, message = "El apellido admite hasta 100 caracteres")
    private String apellido;

    /** Opcional; debe ser una fecha pasada (formato yyyy-MM-dd). */
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    private LocalDate fechaNacimiento;

    // Domicilio (Anexo 1): la comuna debe pertenecer a la región; la dirección admite hasta 300 caracteres.
    private String region;
    private String comuna;
    @Size(max = 300, message = "La dirección admite hasta 300 caracteres")
    private String direccion;
}
