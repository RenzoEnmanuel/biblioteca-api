package pe.edu.idatrepository.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.idatrepository.biblioteca.model.Libro;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbnIgnoreCase(String isbn);

    /** Catálogo completo de libros activos, ordenado por título. */
    List<Libro> findByActivoTrueOrderByTituloAsc();

    /** Busca libros activos cuyo título o autor contenga el texto indicado (sin distinguir mayúsculas). */
    @Query("select l from Libro l where l.activo = true "
            + "and (lower(l.titulo) like lower(concat('%', :q, '%')) "
            + "or lower(l.autor) like lower(concat('%', :q, '%')))")
    List<Libro> buscar(@Param("q") String q);
}
