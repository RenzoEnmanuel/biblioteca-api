package pe.edu.idatrepository.biblioteca.model;

import jakarta.persistence.*;

/** Entidad que representa un libro del catálogo (tabla "libros"). */
@Entity
@Table(name = "libros", uniqueConstraints = @UniqueConstraint(columnNames = "isbn"))
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String titulo;

    @Column(nullable = false, length = 120)
    private String autor;

    @Column(nullable = false, length = 20)
    private String isbn;

    @Column(length = 100)
    private String editorial;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    /** Total de ejemplares que posee la biblioteca. */
    @Column(nullable = false)
    private int ejemplares;

    /** Ejemplares que no están prestados en este momento. */
    @Column(nullable = false)
    private int disponibles;

    /** Baja lógica: un libro inactivo no aparece en el catálogo. */
    @Column(nullable = false)
    private boolean activo = true;

    /** Constructor requerido por JPA. */
    protected Libro() {
    }

    public Libro(String titulo, String autor, String isbn, String editorial, Integer anioPublicacion, int ejemplares) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
        this.ejemplares = ejemplares;
        this.disponibles = ejemplares; // al crearlo, todos los ejemplares están disponibles
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getEditorial() {
        return editorial;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public int getEjemplares() {
        return ejemplares;
    }

    public int getDisponibles() {
        return disponibles;
    }

    public boolean isActivo() {
        return activo;
    }

    /**
     * Actualiza los datos del libro. El ISBN no se modifica.
     * Si cambia la cantidad de ejemplares, se ajustan los disponibles.
     */
    public void actualizar(String titulo, String autor, String editorial, Integer anioPublicacion, int nuevosEjemplares) {
        int prestados = ejemplares - disponibles;
        if (nuevosEjemplares < prestados) {
            throw new IllegalArgumentException("Los ejemplares no pueden ser menores a los prestados");
        }
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
        this.ejemplares = nuevosEjemplares;
        this.disponibles = nuevosEjemplares - prestados;
    }

    /** Descuenta un ejemplar disponible al registrar un préstamo. */
    public void prestar() {
        if (!activo || disponibles < 1) {
            throw new IllegalStateException("No hay ejemplares disponibles");
        }
        disponibles--;
    }

    /** Libera un ejemplar al registrar una devolución. */
    public void devolver() {
        if (disponibles < ejemplares) {
            disponibles++;
        }
    }

    /** Baja lógica del libro. */
    public void desactivar() {
        this.activo = false;
    }
}
