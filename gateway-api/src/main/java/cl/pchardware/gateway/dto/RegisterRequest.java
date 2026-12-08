package cl.pchardware.gateway.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RegisterRequest {
    @Email @NotBlank private String email;
    @NotBlank private String password;
    @NotBlank private String nombre;
    private String apellido;
    private String rut;

    // Se reenvían tal cual a usuario-service, que valida la fecha (anterior a hoy) y el domicilio
    // (región existente, comuna de esa región y dirección de hasta 300 caracteres).
    @Schema(example = "2003-03-05", description = "Opcional, formato yyyy-MM-dd")
    private String fechaNacimiento;
    @Schema(example = "Región Metropolitana de Santiago", requiredMode = Schema.RequiredMode.REQUIRED)
    private String region;
    @Schema(example = "Puente Alto", requiredMode = Schema.RequiredMode.REQUIRED)
    private String comuna;
    @Schema(example = "Av. Concha y Toro 1340", requiredMode = Schema.RequiredMode.REQUIRED)
    private String direccion;
}
