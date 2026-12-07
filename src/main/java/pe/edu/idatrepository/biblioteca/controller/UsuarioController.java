package pe.edu.idatrepository.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.idatrepository.biblioteca.dto.UsuarioResponse;
import pe.edu.idatrepository.biblioteca.repository.UsuarioRepository;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuarios", description = "Consulta de usuarios (solo ADMIN)")
public class UsuarioController {

    private final UsuarioRepository usuarios;

    public UsuarioController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Operation(summary = "Listar usuarios", description = "Solo ADMIN. Útil para conocer el ID al registrar un préstamo",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN")
        })
    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarios.findAll().stream().map(UsuarioResponse::from).toList();
    }

    @Operation(summary = "Consultar un usuario", description = "Solo ADMIN",
        responses = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "Falta el token o es inválido"),
            @ApiResponse(responseCode = "403", description = "Requiere rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
        })
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarios.findById(id)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado"));
    }
}
