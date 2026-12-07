package pe.edu.idatrepository.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.LibroRequest;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.LibroResponse;
import pe.edu.idatrepository.biblioteca.service.BibliotecaService;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@Tag(name = "Libros", description = "Catálogo público; altas, ediciones y bajas solo para ADMIN")
public class LibroController {

    private final BibliotecaService service;

    public LibroController(BibliotecaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar o buscar libros", description = "Público. El parámetro q filtra por título o autor",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista de libros activos")
        })
    @GetMapping
    public List<LibroResponse> catalogo(@RequestParam(required = false) String q) {
        return service.catalogo(q);
    }

    @Operation(summary = "Consultar un libro", description = "Público",
        responses = {
            @ApiResponse(responseCode = "200", description = "Libro encontrado"),
            @ApiResponse(responseCode = "404", description = "Libro no encontrado")
        })
    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) {
        return service.obtenerLibro(id);
    }

    @Operation(summary = "Crear libro", description = "Solo ADMIN",
        responses = {
            @ApiResponse(responseCode = "201", description = "Libro creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
            @ApiResponse(responseCode = "409", description = "El ISBN ya está registrado")
        })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public LibroResponse crear(@Valid @RequestBody LibroRequest request) {
        return service.crear(request);
    }

    @Operation(summary = "Actualizar libro y ejemplares", description = "Solo ADMIN",
        responses = {
            @ApiResponse(responseCode = "200", description = "Libro actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o ejemplares menores a los prestados"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Libro no encontrado")
        })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Dar de baja un libro", description = "Solo ADMIN. Baja lógica: el libro deja de aparecer en el catálogo",
        responses = {
            @ApiResponse(responseCode = "204", description = "Libro dado de baja"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Libro no encontrado")
        })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminarLibro(id);
    }
}
