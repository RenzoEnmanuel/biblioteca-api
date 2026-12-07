package pe.edu.idatrepository.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.PrestamoRequest;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.PrestamoResponse;
import pe.edu.idatrepository.biblioteca.service.BibliotecaService;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@Tag(name = "Préstamos", description = "Préstamos y devoluciones (ADMIN); historial personal (ADMIN y USUARIO)")
public class PrestamoController {

    private final BibliotecaService service;

    public PrestamoController(BibliotecaService service) {
        this.service = service;
    }

    @Operation(summary = "Registrar préstamo", description = "Solo ADMIN. Plazo de 14 días; descuenta un ejemplar disponible",
        responses = {
            @ApiResponse(responseCode = "201", description = "Préstamo registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Libro o usuario no encontrado"),
            @ApiResponse(responseCode = "409", description = "Sin ejemplares disponibles o el usuario ya tiene el libro")
        })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public PrestamoResponse prestar(@Valid @RequestBody PrestamoRequest request) {
        return service.prestar(request);
    }

    @Operation(summary = "Registrar devolución", description = "Solo ADMIN. Libera el ejemplar prestado",
        responses = {
            @ApiResponse(responseCode = "200", description = "Devolución registrada"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Préstamo no encontrado"),
            @ApiResponse(responseCode = "409", description = "El préstamo ya fue devuelto")
        })
    @PatchMapping("/{id}/devolucion")
    @PreAuthorize("hasRole('ADMIN')")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return service.devolver(id);
    }

    @Operation(summary = "Mi historial de préstamos", description = "Devuelve los préstamos de la cuenta autenticada",
        responses = {
            @ApiResponse(responseCode = "200", description = "Préstamos de la cuenta autenticada"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido")
        })
    @GetMapping("/mios")
    @PreAuthorize("hasAnyRole('ADMIN','USUARIO')")
    public List<PrestamoResponse> mios(Authentication autenticacion) {
        return service.historial(autenticacion.getName(), false);
    }

    @Operation(summary = "Historial completo de préstamos", description = "Solo ADMIN",
        responses = {
            @ApiResponse(responseCode = "200", description = "Todos los préstamos"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN")
        })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PrestamoResponse> todos(Authentication autenticacion) {
        return service.historial(autenticacion.getName(), true);
    }
}
