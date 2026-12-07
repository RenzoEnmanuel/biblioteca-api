package pe.edu.idatrepository.biblioteca.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Entidad que representa a una persona con cuenta en el sistema (tabla "usuarios"). */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String username;

    /** Se guarda siempre cifrada con BCrypt, nunca en texto plano. */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    /** Constructor requerido por JPA. */
    protected Usuario() {
    }

    private Usuario(Builder b) {
        this.username = b.username;
        this.password = b.password;
        this.nombre = b.nombre;
        this.correo = b.correo;
        this.rol = b.rol;
        this.activo = b.activo;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    /** Builder para crear usuarios de forma legible. */
    public static class Builder {
        private String username;
        private String password;
        private String nombre;
        private String correo;
        private Rol rol;
        private boolean activo = true;

        public Builder username(String valor) {
            this.username = valor;
            return this;
        }

        public Builder password(String valor) {
            this.password = valor;
            return this;
        }

        public Builder nombre(String valor) {
            this.nombre = valor;
            return this;
        }

        public Builder correo(String valor) {
            this.correo = valor;
            return this;
        }

        public Builder rol(Rol valor) {
            this.rol = valor;
            return this;
        }

        public Builder activo(boolean valor) {
            this.activo = valor;
            return this;
        }

        public Usuario build() {
            return new Usuario(this);
        }
    }
}
