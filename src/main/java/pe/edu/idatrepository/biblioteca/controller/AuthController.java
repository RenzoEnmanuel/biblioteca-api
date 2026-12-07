package pe.edu.idatrepository.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.Login;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.Registro;
import pe.edu.idatrepository.biblioteca.dto.ApiDtos.Token;
import pe.edu.idatrepository.biblioteca.service.BibliotecaService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión (rutas públicas)")
public class AuthController {

    private final BibliotecaService service;

    public AuthController(BibliotecaService service) {
        this.service = service;
    }

    @Operation(summary = "Registrar usuario", description = "Crea una cuenta con rol USUARIO y devuelve un JWT",
        responses = {
            @ApiResponse(responseCode = "201", description = "Usuario creado; devuelve el JWT"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "El usuario o el correo ya existe")
        })
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Token registro(@Valid @RequestBody Registro registro) {
        return service.registrar(registro);
    }

    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y devuelve un JWT",
        responses = {
            @ApiResponse(responseCode = "200", description = "Autenticación correcta; devuelve el JWT"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
        })
    @PostMapping("/login")
    public Token login(@Valid @RequestBody Login login) {
        return service.login(login);
    }
}
