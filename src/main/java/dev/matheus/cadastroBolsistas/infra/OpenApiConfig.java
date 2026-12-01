package dev.matheus.cadastroBolsistas.infra;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * dados gerais do swagger e o esquema de autenticacao. as tags ficam no @Tag de
 * cada controller; as rotas publicas tiram o cadeado com @SecurityRequirements().
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI sisBolsaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SisBolsa API - Sistema de Gestão de Bolsistas e Laboratórios")
                        .version("1.0.0")
                        .description("""
                                ### Visão Geral
                                API REST para gestão de bolsistas, professores coordenadores, administradores, laboratórios de pesquisa, projetos acadêmicos e controle de frequência.

                                ### Identificadores públicos
                                Todas as rotas usam ids públicos no formato `prefixo_` + 20 caracteres (ex: `bol_...`, `prf_...`, `lab_...`, `prj_...`, `cur_...`, `frq_...`, `adm_...`, `usr_...`). A chave primária do banco nunca é exposta.

                                ### Autenticação
                                - Faça `POST /api/v1/auth/login`; a resposta traz o JWT no campo `token`. Envie nas demais chamadas como `Authorization: Bearer <token>` (botão **Authorize**).
                                - Cinco tentativas de login erradas seguidas bloqueiam o e-mail por 5 minutos (HTTP 429).

                                ### Perfis
                                - **`ADMIN`:** acesso a todos os recursos e relatórios.
                                - **`PROFESSOR`:** gerencia os laboratórios que coordena, seus projetos e bolsistas.
                                - **`BOLSISTA`:** registra a própria frequência, vê seu laboratório e projetos e emite o comprovante em PDF.
                                """))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT do campo token da resposta de POST /api/v1/auth/login.")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}
