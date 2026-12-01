package dev.matheus.cadastroBolsistas.dto.response;

import dev.matheus.cadastroBolsistas.model.Curso;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Curso disponível para vínculo de bolsistas.")
public record CursoResponse(
        @Schema(description = "Identificador público único do curso", example = "cur_339957a8146dae40d6a8")
        String id,

        @Schema(description = "Nome do curso", example = "Ciência da Computação")
        String nome) {

    public static CursoResponse from(Curso c) {
        if (c == null) return null;
        return new CursoResponse(c.getPublicId(), c.getNome());
    }
}
