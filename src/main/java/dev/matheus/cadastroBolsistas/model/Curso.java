package dev.matheus.cadastroBolsistas.model;

import dev.matheus.cadastroBolsistas.common.PublicIdGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

/*
 * curso de graduacao do bolsista. lista comeca fixa mas admin pode
 * adicionar novos em tempo de execucao (por isso e entidade, nao enum).
 * Identificador publico prefixado cur_.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "Curso")
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "public_id", unique = true, nullable = false, updatable = false, length = 36)
    private String publicId = PublicIdGenerator.generateCursoId();

    private String nome;

    private boolean ativo;

    @PrePersist
    public void prePersist() {
        if (this.publicId == null || this.publicId.isBlank()) {
            this.publicId = PublicIdGenerator.generateCursoId();
        }
    }

}
