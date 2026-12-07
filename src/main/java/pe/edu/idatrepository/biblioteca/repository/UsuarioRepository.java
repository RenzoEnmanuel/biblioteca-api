package pe.edu.idatrepository.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.idatrepository.biblioteca.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByCorreoIgnoreCase(String correo);
}
