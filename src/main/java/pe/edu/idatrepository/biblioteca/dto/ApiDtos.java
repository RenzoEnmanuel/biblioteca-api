package pe.edu.idatrepository.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Objetos de transferencia de datos (DTO) de la API.
 * Los de entrada llevan validaciones de Bean Validation; los de salida evitan exponer las entidades.
 */
public final class ApiDtos {

    private ApiDtos() {
    }

    // ---------- Entrada ----------

    public record Registro(
            @Schema(example = "estudiante01") @NotBlank @Size(min = 4, max = 30) @Pattern(regexp = "[A-Za-z0-9._-]+") String username,
            @Schema(example = "ClaveSegura123") @NotBlank @Size(min = 8, max = 72) String password,
            @Schema(example = "Estudiante Uno") @NotBlank @Size(max = 80) String nombre,
            @Schema(example = "estudiante01@correo.com") @NotBlank @Email @Size(max = 120) String correo) {
    }

    public record Login(
            @Schema(example = "admin") @NotBlank String username,
            @Schema(example = "Admin123!") @NotBlank String password) {
    }

    public record LibroRequest(
            @Schema(example = "Clean Code") @NotBlank @Size(max = 180) String titulo,
            @Schema(example = "Robert C. Martin") @NotBlank @Size(max = 120) String autor,
            @Schema(example = "9780132350884") @NotBlank @Size(max = 20) String isbn,
            @Schema(example = "Prentice Hall") @Size(max = 100) String editorial,
            @Schema(example = "2008") @Min(1400) @Max(2100) Integer anioPublicacion,
            @Schema(example = "3") @Min(1) @Max(10000) int ejemplares) {
    }

    public record PrestamoRequest(
            @Schema(example = "1") @NotNull Long libroId,
            @Schema(example = "2") @NotNull Long usuarioId) {
    }

    // ---------- Salida ----------

    public record Token(
            String token,
            String tipo,
            long expiraEnSegundos,
            String username,
            String rol) {
    }

    public record LibroResponse(
            Long id,
            String titulo,
            String autor,
            String isbn,
            String editorial,
            Integer anioPublicacion,
            int ejemplares,
            int disponibles,
            boolean activo) {
    }

    public record PrestamoResponse(
            Long id,
            Long libroId,
            String titulo,
            String username,
            LocalDate fechaPrestamo,
            LocalDate fechaVencimiento,
            LocalDate fechaDevolucion,
            String estado) {
    }

    public record Mensaje(String mensaje) {
    }
}
