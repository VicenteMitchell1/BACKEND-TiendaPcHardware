package cl.pchardware.usuario.service;

import cl.pchardware.usuario.exception.BadRequestException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Regiones y comunas del domicilio del usuario. Es la misma lista que usan boleta-service
 * (RegionesDespacho) y el frontend (src/utils/regiones.js): si se agrega una región o comuna,
 * hay que agregarla en los tres lugares.
 */
public final class Regiones {

    private static final Map<String, List<String>> COMUNAS = Map.of(
            "Región Metropolitana de Santiago", List.of(
                    "Cerrillos", "Santiago", "Providencia", "Las Condes", "Maipú", "Ñuñoa", "Puente Alto",
                    "La Florida", "San Bernardo", "Vitacura", "Pudahuel", "Estación Central"),
            "Región de Valparaíso", List.of(
                    "Valparaíso", "Viña del Mar", "Concón", "Quilpué", "Villa Alemana", "Quillota", "San Antonio", "Los Andes"),
            "Región del Biobío", List.of(
                    "Concepción", "Talcahuano", "Hualpén", "San Pedro de la Paz", "Chiguayante", "Coronel", "Los Ángeles"),
            "Región de Coquimbo", List.of("La Serena", "Coquimbo", "Ovalle", "Vicuña", "Illapel"),
            "Región de Los Lagos", List.of("Puerto Montt", "Puerto Varas", "Osorno", "Castro", "Ancud"));

    private Regiones() {}

    /** Domicilio validado, con la región y la comuna escritas como en el catálogo. */
    public record Domicilio(String region, String comuna, String direccion) {}

    /**
     * Valida el domicilio completo: la región debe existir, la comuna pertenecer a ella (sin distinguir
     * mayúsculas ni espacios al inicio o al final) y la dirección tener entre 1 y 300 caracteres. Lanza 400 si no.
     */
    public static Domicilio validar(String region, String comuna, String direccion) {
        String regionOficial = buscar(COMUNAS.keySet(), region)
                .orElseThrow(() -> new BadRequestException("La región es obligatoria y debe ser una región válida."));
        String comunaOficial = buscar(COMUNAS.get(regionOficial), comuna)
                .orElseThrow(() -> new BadRequestException(
                        "La comuna " + (comuna == null ? "" : comuna.trim() + " ") + "no pertenece a la " + regionOficial + "."));
        String dir = direccion == null ? "" : direccion.trim();
        if (dir.isEmpty()) throw new BadRequestException("La dirección es obligatoria.");
        if (dir.length() > 300) throw new BadRequestException("La dirección admite hasta 300 caracteres.");
        return new Domicilio(regionOficial, comunaOficial, dir);
    }

    private static Optional<String> buscar(Collection<String> opciones, String valor) {
        if (valor == null) return Optional.empty();
        String v = valor.trim();
        return opciones.stream().filter(o -> o.equalsIgnoreCase(v)).findFirst();
    }
}
