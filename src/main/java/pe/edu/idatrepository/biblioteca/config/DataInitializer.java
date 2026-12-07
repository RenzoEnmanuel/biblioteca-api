package pe.edu.idatrepository.biblioteca.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.idatrepository.biblioteca.model.Rol;
import pe.edu.idatrepository.biblioteca.model.Usuario;
import pe.edu.idatrepository.biblioteca.repository.UsuarioRepository;

/** Crea la cuenta ADMIN inicial al arrancar la aplicación, si todavía no existe. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner crearAdmin(UsuarioRepository usuarios, PasswordEncoder encoder, Environment env) {
        return args -> {
            String username = env.getProperty("app.admin.username", "admin");
            if (!usuarios.existsByUsernameIgnoreCase(username)) {
                String password = env.getProperty("app.admin.password", "Admin123!");
                usuarios.save(Usuario.builder()
                        .username(username)
                        .password(encoder.encode(password))
                        .nombre("Administrador")
                        .correo("admin@biblioteca.local")
                        .rol(Rol.ADMIN)
                        .activo(true)
                        .build());
            }
        };
    }
}
