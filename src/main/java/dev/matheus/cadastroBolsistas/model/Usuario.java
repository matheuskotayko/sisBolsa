package dev.matheus.cadastroBolsistas.model;

import dev.matheus.cadastroBolsistas.common.PublicIdGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

import java.util.UUID;

/*
 * Entidade concreta de usuario responsavel por identidade e credenciais (ADMIN, BOLSISTA ou PROFESSOR).
 * Chave primaria do tipo UUID e identificador publico seguro.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "Usuario")
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "public_id", unique = true, nullable = false, updatable = false, length = 36)
    private String publicId = PublicIdGenerator.generateUsuarioId();

    private String nome;

    @NotNull(message = "E-mail e obrigatorio.")
    @Email(message = "Informe um e-mail valido.")
    private String email;

    @NotNull(message = "Senha e obrigatoria.")
    private String senha;

    private boolean ativo;

    @Column(name = "tipo_usuario")
    @Enumerated(EnumType.STRING)
    private TipoUsuario tipoUsuario;

    @Transient
    private String nomeLaboratorio;

    @PrePersist
    public void prePersist() {
        if (this.publicId == null || this.publicId.isBlank()) {
            this.publicId = PublicIdGenerator.generateUsuarioId();
        }
    }

    /* contrato do spring security: o login e o e-mail, o papel vira a authority ROLE_<tipo> */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + tipoUsuario.name()));
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return ativo;
    }

    public boolean isAdmin() {
        return tipoUsuario == TipoUsuario.ADMIN;
    }

    public boolean isBolsista() {
        return tipoUsuario == TipoUsuario.BOLSISTA;
    }

    public boolean isProfessor() {
        return tipoUsuario == TipoUsuario.PROFESSOR;
    }

}
