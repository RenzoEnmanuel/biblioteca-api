package pe.edu.idatrepository.biblioteca.dto;

import pe.edu.idatrepository.biblioteca.model.Usuario;

/** Datos públicos de un usuario (nunca incluye la contraseña). */
public record UsuarioResponse(
        Long id,
        String username,
        String nombre,
        String correo,
        String rol,
        boolean activo) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombre(), u.getCorreo(), u.getRol().name(), u.isActivo());
    }
}
