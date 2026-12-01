package dev.matheus.cadastroBolsistas.model;

import dev.matheus.cadastroBolsistas.common.PublicIdGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

/*
 * Entidade de perfil para administradores do sistema.
 * Utiliza o padrao de composicao 1:1 com Usuario (chave primaria compartilhada via @MapsId)
 * e identificador publico com prefixo adm_.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "Administrador")
@Table(name = "administradores")
public class Administrador {

    @Id
    private UUID id;

    @Column(name = "public_id", unique = true, nullable = false, updatable = false, length = 36)
    private String publicId = PublicIdGenerator.generateAdministradorId();

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @MapsId
    @JoinColumn(name = "id")
    private Usuario usuario = novoUsuario();

    private String cargo;
    private String telefone;

    private static Usuario novoUsuario() {
        Usuario u = new Usuario();
        u.setTipoUsuario(TipoUsuario.ADMIN);
        u.setAtivo(true);
        return u;
    }

    @PrePersist
    public void prePersist() {
        if (this.publicId == null || this.publicId.isBlank()) {
            this.publicId = PublicIdGenerator.generateAdministradorId();
        }
    }

    public void setId(UUID id) {
        this.id = id;
        if (this.usuario != null) {
            this.usuario.setId(id);
        }
    }

    // Metodos delegados para facilitar acesso aos dados de identidade
    public String getNome() { return usuario != null ? usuario.getNome() : null; }
    public void setNome(String nome) {
        garantirUsuario();
        usuario.setNome(nome);
    }

    public String getEmail() { return usuario != null ? usuario.getEmail() : null; }
    public void setEmail(String email) {
        garantirUsuario();
        usuario.setEmail(email);
    }

    public String getSenha() { return usuario != null ? usuario.getSenha() : null; }
    public void setSenha(String senha) {
        garantirUsuario();
        usuario.setSenha(senha);
    }

    public boolean isAtivo() { return usuario != null && usuario.isAtivo(); }
    public void setAtivo(boolean ativo) {
        garantirUsuario();
        usuario.setAtivo(ativo);
    }

    public TipoUsuario getTipoUsuario() { return TipoUsuario.ADMIN; }
    public boolean isAdmin() { return true; }
    public boolean isProfessor() { return false; }
    public boolean isBolsista() { return false; }

    private void garantirUsuario() {
        if (this.usuario == null) {
            this.usuario = new Usuario();
            this.usuario.setTipoUsuario(TipoUsuario.ADMIN);
            this.usuario.setAtivo(true);
            if (this.id != null) {
                this.usuario.setId(this.id);
            }
        }
    }
}
