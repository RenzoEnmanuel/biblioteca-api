package pe.edu.idatrepository.biblioteca.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.*;
import pe.edu.idatrepository.biblioteca.model.*;
import pe.edu.idatrepository.biblioteca.repository.LibroRepository;
import pe.edu.idatrepository.biblioteca.repository.PrestamoRepository;
import pe.edu.idatrepository.biblioteca.repository.UsuarioRepository;
import pe.edu.idatrepository.biblioteca.security.JwtService;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Lógica de negocio de la biblioteca: cuentas, catálogo, préstamos y devoluciones.
 * Los métodos que modifican datos son transaccionales para que Hibernate guarde los cambios.
 */
@Service
public class BibliotecaService {

    /** Días de plazo de un préstamo. */
    private static final int DIAS_PRESTAMO = 14;

    private final UsuarioRepository usuarios;
    private final LibroRepository libros;
    private final PrestamoRepository prestamos;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public BibliotecaService(UsuarioRepository usuarios,
                             LibroRepository libros,
                             PrestamoRepository prestamos,
                             PasswordEncoder encoder,
                             AuthenticationManager authManager,
                             JwtService jwt) {
        this.usuarios = usuarios;
        this.libros = libros;
        this.prestamos = prestamos;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
    }

    // =====================================================================
    // AUTENTICACIÓN
    // =====================================================================

    /** Registra una cuenta nueva. El rol asignado siempre es USUARIO. */
    @Transactional
    public Token registrar(Registro r) {
        if (usuarios.existsByUsernameIgnoreCase(r.username())) {
            throw new IllegalStateException("El nombre de usuario ya existe");
        }
        if (usuarios.existsByCorreoIgnoreCase(r.correo())) {
            throw new IllegalStateException("El correo ya está registrado");
        }
        Usuario nuevo = usuarios.save(Usuario.builder()
                .username(r.username())
                .password(encoder.encode(r.password()))
                .nombre(r.nombre())
                .correo(r.correo())
                .rol(Rol.USUARIO)
                .activo(true)
                .build());
        return generarToken(nuevo);
    }

    /** Valida usuario y contraseña con Spring Security y devuelve un JWT. */
    public Token login(Login r) {
        Authentication autenticacion = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(r.username(), r.password()));
        String username = ((UserDetails) autenticacion.getPrincipal()).getUsername();
        Usuario usuario = usuarios.findByUsernameIgnoreCase(username).orElseThrow();
        return generarToken(usuario);
    }

    private Token generarToken(Usuario u) {
        UserDetails detalles = User.withUsername(u.getUsername())
                .password(u.getPassword())
                .authorities("ROLE_" + u.getRol())
                .build();
        return new Token(jwt.generar(detalles), "Bearer", jwt.expiracion(), u.getUsername(), u.getRol().name());
    }

    // =====================================================================
    // CATÁLOGO DE LIBROS
    // =====================================================================

    /** Lista los libros activos; si se envía "q", filtra por título o autor. */
    @Transactional(readOnly = true)
    public List<LibroResponse> catalogo(String q) {
        List<Libro> lista = (q == null || q.isBlank())
                ? libros.findByActivoTrueOrderByTituloAsc()
                : libros.buscar(q);
        return lista.stream().map(this::aDto).toList();
    }

    @Transactional(readOnly = true)
    public LibroResponse obtenerLibro(Long id) {
        return aDto(buscarLibroActivo(id));
    }

    @Transactional
    public LibroResponse crear(LibroRequest r) {
        if (libros.existsByIsbnIgnoreCase(r.isbn())) {
            throw new IllegalStateException("El ISBN ya está registrado");
        }
        Libro libro = new Libro(r.titulo(), r.autor(), r.isbn(), r.editorial(), r.anioPublicacion(), r.ejemplares());
        return aDto(libros.save(libro));
    }

    /** CORREGIDO: ahora es @Transactional, por lo que los cambios sí se guardan en la base de datos. */
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest r) {
        Libro libro = buscarLibroActivo(id);
        libro.actualizar(r.titulo(), r.autor(), r.editorial(), r.anioPublicacion(), r.ejemplares());
        return aDto(libro);
    }

    /** CORREGIDO: ahora es @Transactional, por lo que la baja lógica sí se guarda. */
    @Transactional
    public void eliminarLibro(Long id) {
        Libro libro = libros.findById(id).orElseThrow(() -> new NoSuchElementException("Libro no encontrado"));
        libro.desactivar();
    }

    // =====================================================================
    // PRÉSTAMOS Y DEVOLUCIONES
    // =====================================================================

    /** Registra un préstamo (14 días) y descuenta un ejemplar disponible. */
    @Transactional
    public PrestamoResponse prestar(PrestamoRequest r) {
        Libro libro = buscarLibroActivo(r.libroId());
        Usuario usuario = usuarios.findById(r.usuarioId())
                .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado"));

        if (prestamos.existsByLibroIdAndUsuarioIdAndEstado(libro.getId(), usuario.getId(), EstadoPrestamo.ACTIVO)) {
            throw new IllegalStateException("El usuario ya tiene este libro prestado");
        }

        libro.prestar();
        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = prestamos.save(new Prestamo(libro, usuario, hoy, hoy.plusDays(DIAS_PRESTAMO)));
        return aDto(prestamo);
    }

    /** Registra la devolución y libera el ejemplar. */
    @Transactional
    public PrestamoResponse devolver(Long id) {
        Prestamo prestamo = prestamos.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Préstamo no encontrado"));
        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {
            throw new IllegalStateException("El préstamo ya fue devuelto");
        }
        prestamo.devolver();
        prestamo.getLibro().devolver();
        return aDto(prestamo);
    }

    /**
     * Historial de préstamos.
     * CORREGIDO: ahora es @Transactional(readOnly = true) y el repositorio trae libro y usuario con "join fetch",
     * evitando el error de carga perezosa (LazyInitializationException).
     *
     * @param admin true devuelve todos los préstamos; false solo los del usuario indicado
     */
    @Transactional(readOnly = true)
    public List<PrestamoResponse> historial(String username, boolean admin) {
        List<Prestamo> lista;
        if (admin) {
            lista = prestamos.historialCompleto();
        } else {
            Usuario usuario = usuarios.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado"));
            lista = prestamos.historialDeUsuario(usuario.getId());
        }
        return lista.stream().map(this::aDto).toList();
    }

    // =====================================================================
    // MÉTODOS AUXILIARES
    // =====================================================================

    private Libro buscarLibroActivo(Long id) {
        return libros.findById(id)
                .filter(Libro::isActivo)
                .orElseThrow(() -> new NoSuchElementException("Libro no encontrado"));
    }

    private LibroResponse aDto(Libro l) {
        return new LibroResponse(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getEditorial(),
                l.getAnioPublicacion(), l.getEjemplares(), l.getDisponibles(), l.isActivo());
    }

    private PrestamoResponse aDto(Prestamo p) {
        return new PrestamoResponse(p.getId(), p.getLibro().getId(), p.getLibro().getTitulo(),
                p.getUsuario().getUsername(), p.getFechaPrestamo(), p.getFechaVencimiento(),
                p.getFechaDevolucion(), p.getEstado().name());
    }
}
