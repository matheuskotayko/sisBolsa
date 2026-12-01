package dev.matheus.cadastroBolsistas.dto.response;

import dev.matheus.cadastroBolsistas.model.TipoUsuario;
import dev.matheus.cadastroBolsistas.model.Administrador;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados detalhados do Administrador.")
public record AdministradorResponse(
        @Schema(description = "Identificador público único", example = "adm_521deedbcc4343878ba6")
        String id,

        @Schema(description = "Nome completo", example = "Carlos Administrador")
        String nome,

        @Schema(description = "E-mail de acesso institucional", example = "carlos.admin@sisbolsa.com")
        String email,

        @Schema(description = "Tipo de perfil", example = "ADMIN")
        TipoUsuario tipoUsuario,

        @Schema(description = "Cargo institucional", example = "Coordenador Geral de TI")
        String cargo,

        @Schema(description = "Telefone de contato", example = "(55) 99999-1234")
        String telefone,

        @Schema(description = "Indica se está ativo no sistema", example = "true")
        boolean ativo
) {
    public static AdministradorResponse from(Administrador a) {
        if (a == null) return null;
        return new AdministradorResponse(
                a.getPublicId(),
                a.getNome(),
                a.getEmail(),
                a.getTipoUsuario(),
                a.getCargo(),
                a.getTelefone(),
                a.isAtivo()
        );
    }
}
