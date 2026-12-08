package cl.pchardware.usuario.config;

import cl.pchardware.usuario.model.Rol;
import cl.pchardware.usuario.model.Usuario;
import cl.pchardware.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) return;

        usuarioRepository.save(Usuario.builder().email("admin@duoc.cl").passwordHash(encoder.encode("admin")).nombre("Administrador").apellido("Sistema").rut("11111111-1").rol(Rol.ADMIN).activo(true).fechaNacimiento(null).region("Región Metropolitana de Santiago").comuna("Santiago").direccion("Av. España 8, Santiago Centro").build());
        usuarioRepository.save(Usuario.builder().email("profesor@profesor.duoc.cl").passwordHash(encoder.encode("duoc")).nombre("Profesor").apellido("Evaluador").rut("22222222-2").rol(Rol.ADMIN).activo(true).fechaNacimiento(null).region("Región Metropolitana de Santiago").comuna("Providencia").direccion("Av. Providencia 1234, depto 501").build());
        usuarioRepository.save(Usuario.builder().email("vendedor@duoc.cl").passwordHash(encoder.encode("vendedor")).nombre("Carlos").apellido("Vendedor").rut("33333333-3").rol(Rol.VENDEDOR).activo(true).fechaNacimiento(LocalDate.of(1995, 4, 12)).region("Región Metropolitana de Santiago").comuna("Maipú").direccion("Av. Pajaritos 2450").build());
        usuarioRepository.save(Usuario.builder().email("pancho@gmail.com").passwordHash(encoder.encode("gamer")).nombre("Panchito").apellido("Gamer").rut("18555444-9").rol(Rol.CLIENTE).activo(true).fechaNacimiento(LocalDate.of(2001, 9, 18)).region("Región de Valparaíso").comuna("Viña del Mar").direccion("Calle Valparaíso 750").build());
        usuarioRepository.save(Usuario.builder().email("alumno@duoc.cl").passwordHash(encoder.encode("1234")).nombre("Alumno").apellido("Control3").rut("44444444-4").rol(Rol.CLIENTE).activo(true).fechaNacimiento(LocalDate.of(2003, 3, 5)).region("Región Metropolitana de Santiago").comuna("Puente Alto").direccion("Av. Concha y Toro 1340").build());

        log.info("usuario-service: 5 usuarios seed creados.");
    }
}
