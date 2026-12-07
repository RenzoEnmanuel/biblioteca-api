package pe.edu.idatrepository.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.idatrepository.biblioteca.model.EstadoPrestamo;
import pe.edu.idatrepository.biblioteca.model.Prestamo;

import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    /** Historial de un usuario. Trae libro y usuario en la misma consulta para evitar cargas perezosas. */
    @Query("select p from Prestamo p join fetch p.libro join fetch p.usuario "
            + "where p.usuario.id = :usuarioId order by p.fechaPrestamo desc")
    List<Prestamo> historialDeUsuario(@Param("usuarioId") Long usuarioId);

    /** Historial completo (solo ADMIN). */
    @Query("select p from Prestamo p join fetch p.libro join fetch p.usuario order by p.fechaPrestamo desc")
    List<Prestamo> historialCompleto();

    boolean existsByLibroIdAndUsuarioIdAndEstado(Long libroId, Long usuarioId, EstadoPrestamo estado);
}
