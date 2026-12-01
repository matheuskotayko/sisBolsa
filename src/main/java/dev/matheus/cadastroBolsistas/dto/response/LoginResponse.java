package dev.matheus.cadastroBolsistas.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta do login: o token JWT e os dados do usuário autenticado.")
public record LoginResponse(
        @Schema(description = "Token JWT; enviar nas demais chamadas como Authorization: Bearer <token>", example = "eyJhbGciOiJIUzM4NCJ9...")
        String token,

        @Schema(description = "Dados do usuário autenticado")
        UsuarioResponse usuario
) {
}
