package dev.matheus.cadastroBolsistas.controller;

import dev.matheus.cadastroBolsistas.model.TipoUsuario;
import dev.matheus.cadastroBolsistas.exceptions.LimiteAdminsAtingidoException;
import dev.matheus.cadastroBolsistas.exceptions.RecursoNaoEncontradoException;
import dev.matheus.cadastroBolsistas.exceptions.ContaBloqueadaException;
import dev.matheus.cadastroBolsistas.exceptions.CredenciaisInvalidasException;
import dev.matheus.cadastroBolsistas.model.Administrador;
import dev.matheus.cadastroBolsistas.dto.request.PerfilRequest;
import dev.matheus.cadastroBolsistas.dto.response.UsuarioResponse;
import dev.matheus.cadastroBolsistas.model.Professor;
import dev.matheus.cadastroBolsistas.model.Usuario;
import dev.matheus.cadastroBolsistas.infra.security.JwtAuthenticationFilter;
import dev.matheus.cadastroBolsistas.infra.security.TokenServiceJWT;
import dev.matheus.cadastroBolsistas.infra.SecurityConfig;
import dev.matheus.cadastroBolsistas.service.AdministradorService;
import dev.matheus.cadastroBolsistas.service.PerfilService;
import dev.matheus.cadastroBolsistas.service.LoginService;
import dev.matheus.cadastroBolsistas.service.PasswordResetService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/*
 * Cobre autenticacao, logout, perfil e cadastro inicial de admin na rota /api/v1/auth.
 */
@WebMvcTest(controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthenticationFilter.class}))
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @TestConfiguration
    static class Config {
        /**
         * PasswordEncoder permanece aqui pois é usado nos @BeforeEach para montar
         * usuarios com senha hasheada realista nos testes de /perfil.
         * O AuthController em si NÃO injeta mais PasswordEncoder — encoding é no AdministradorService.
         */
        @Bean
        PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }
    }

    private static final String SENHA_ATUAL = "senha123";
    private static final UUID USUARIO_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private LoginService loginService;

    @MockitoBean
    private TokenServiceJWT tokenServiceJWT;

    @MockitoBean
    private PerfilService perfilService;

    @MockitoBean
    private AdministradorService administradorService;

    @MockitoBean
    private PasswordResetService passwordResetService;

    private Usuario usuarioLogado;

    @BeforeEach
    void setUp() {
        usuarioLogado = new Usuario();
        usuarioLogado.setId(USUARIO_ID);
        usuarioLogado.setNome("Thiago Rocha");
        usuarioLogado.setEmail("thiago@teste.com");
        usuarioLogado.setSenha(passwordEncoder.encode(SENHA_ATUAL));
        usuarioLogado.setAtivo(true);
        usuarioLogado.setTipoUsuario(TipoUsuario.BOLSISTA);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void logarComo(Usuario usuario) {
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getTipoUsuario()));
        var auth = new UsernamePasswordAuthenticationToken(usuario, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private String json(String... pares) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < pares.length; i += 2) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(pares[i]).append("\":\"").append(pares[i + 1]).append("\"");
        }
        return sb.append("}").toString();
    }

    @Test
    void login_comCredenciaisValidas_retornaTokenNoCorpoENoHeader() throws Exception {
        when(loginService.entrar("thiago@teste.com", "12345678")).thenReturn(usuarioLogado);
        when(tokenServiceJWT.gerarToken("thiago@teste.com", "BOLSISTA")).thenReturn("token-fake");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "thiago@teste.com", "senha", "12345678")))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Auth-Token", "token-fake"))
                .andExpect(jsonPath("$.token").value("token-fake"))
                .andExpect(jsonPath("$.usuario.email").value("thiago@teste.com"));
    }

    @Test
    void login_quandoContaBloqueadaPorRateLimiting_retorna429() throws Exception {
        when(loginService.entrar("bloqueado@teste.com", "qualquer")).thenThrow(new ContaBloqueadaException("bloqueada"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "bloqueado@teste.com", "senha", "qualquer")))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void login_naoDevolveASenhaNoCorpo() throws Exception {
        Usuario u = new Usuario();
        u.setEmail("thiago@teste.com");
        u.setSenha("hash-secreto");
        u.setTipoUsuario(TipoUsuario.BOLSISTA);
        when(loginService.entrar(any(), any())).thenReturn(u);
        when(tokenServiceJWT.gerarToken(any(), any())).thenReturn("t");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "thiago@teste.com", "senha", "12345678")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.senha").doesNotExist())
                .andExpect(jsonPath("$.usuario.password").doesNotExist());
    }

    @Test
    void login_comCredenciaisInvalidas_retorna401() throws Exception {
        when(loginService.entrar(any(), any())).thenThrow(new CredenciaisInvalidasException("incorretos"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "x@teste.com", "senha", "errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_comEmailEmBranco_retorna400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "   ", "senha", "12345678")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_comEmailFormatoInvalido_retorna400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "email-invalido", "senha", "12345678")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_comSenhaEmBranco_retorna400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "thiago@teste.com", "senha", "   ")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_comEspacosNoEmail_normalizaComTrim() throws Exception {
        Usuario u = new Usuario();
        u.setEmail("thiago@teste.com");
        u.setTipoUsuario(TipoUsuario.BOLSISTA);
        when(loginService.entrar("thiago@teste.com", "12345678")).thenReturn(u);
        when(tokenServiceJWT.gerarToken("thiago@teste.com", "BOLSISTA")).thenReturn("token-fake");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "   thiago@teste.com   ", "senha", "12345678")))
                .andExpect(status().isOk());

        verify(loginService).entrar("thiago@teste.com", "12345678");
    }

    @Test
    void logout_retorna204() throws Exception {
        logarComo(usuarioLogado);

        mockMvc.perform(post("/api/v1/auth/logout"))
                .andExpect(status().isNoContent());
    }

    @Test
    void me_comSessao_devolveOUsuario() throws Exception {
        logarComo(usuarioLogado);

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Thiago Rocha"));
    }

    @Test
    void perfil_comDadosValidos_delegaAoServicoEDevolveOResultado() throws Exception {
        when(perfilService.atualizar(any(Usuario.class), any(PerfilRequest.class)))
                .thenReturn(UsuarioResponse.from(usuarioLogado));
        logarComo(usuarioLogado);

        mockMvc.perform(patch("/api/v1/auth/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Thiago Editado", "email", "novo@teste.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("thiago@teste.com"));

        verify(perfilService).atualizar(eq(usuarioLogado), any(PerfilRequest.class));
    }

    @Test
    void perfil_comSenhaAtualErrada_recusa() throws Exception {
        when(perfilService.atualizar(any(Usuario.class), any(PerfilRequest.class)))
                .thenThrow(new IllegalArgumentException("A senha atual informada esta incorreta."));
        logarComo(usuarioLogado);

        mockMvc.perform(patch("/api/v1/auth/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Thiago Rocha", "email", "thiago@teste.com",
                                "senhaAtual", "chuteErrado", "senha", "hackeado123", "confirmaSenha", "hackeado123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("A senha atual informada esta incorreta."));

    }

    @Test
    void perfil_comConfirmacaoDiferente_recusa() throws Exception {
        logarComo(usuarioLogado);

        mockMvc.perform(patch("/api/v1/auth/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Thiago Rocha", "email", "thiago@teste.com",
                                "senhaAtual", SENHA_ATUAL, "senha", "novaSenha123", "confirmaSenha", "outraCoisa")))
                .andExpect(status().isBadRequest());

    }

    @Test
    void perfil_comSenhaNovaCurta_recusa() throws Exception {
        logarComo(usuarioLogado);

        mockMvc.perform(patch("/api/v1/auth/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Thiago Rocha", "email", "thiago@teste.com",
                                "senhaAtual", SENHA_ATUAL, "senha", "123", "confirmaSenha", "123")))
                .andExpect(status().isBadRequest());

    }

    @Test
    void perfil_comNomeCurto_recusa() throws Exception {
        logarComo(usuarioLogado);

        mockMvc.perform(patch("/api/v1/auth/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Jo", "email", "thiago@teste.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].campo").value("nome"))
                .andExpect(jsonPath("$[0].mensagem").value("O nome deve ter pelo menos 3 caracteres."));
    }

    @Test
    void perfil_quandoOUsuarioSumiuDoBanco_retorna404() throws Exception {
        when(perfilService.atualizar(any(Usuario.class), any(PerfilRequest.class)))
                .thenThrow(new RecursoNaoEncontradoException("Usuario nao encontrado."));
        logarComo(usuarioLogado);

        mockMvc.perform(patch("/api/v1/auth/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Thiago Rocha", "email", "thiago@teste.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void cadastroAdmin_dentroDoLimite_cria() throws Exception {
        Usuario u = new Usuario();
        u.setId(UUID.randomUUID());
        u.setNome("Novo Admin");
        u.setEmail("novo@teste.com");
        u.setTipoUsuario(TipoUsuario.ADMIN);

        Administrador adminCriado = new Administrador();
        adminCriado.setUsuario(u);

        // Senha crua agora é passada ao service (4 args); encoding é responsabilidade do AdministradorService
        when(administradorService.criarAdminAutocadastro("Novo Admin", "novo@teste.com", "123456"))
                .thenReturn(adminCriado);

        mockMvc.perform(post("/api/v1/auth/cadastro-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Novo Admin", "email", "novo@teste.com",
                                "senha", "123456", "confirmaSenha", "123456")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoUsuario").value("ADMIN"));

        verify(administradorService).criarAdminAutocadastro("Novo Admin", "novo@teste.com", "123456");
    }

    @Test
    void cadastroAdmin_noLimite_retorna409() throws Exception {
        // criarAdminAutocadastro já chama exigirVagaParaNovoAdmin internamente
        doThrow(new LimiteAdminsAtingidoException("O sistema ja possui o numero maximo de administradores permitido."))
                .when(administradorService).criarAdminAutocadastro(any(), any(), any());

        mockMvc.perform(post("/api/v1/auth/cadastro-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Quarto Admin", "email", "quarto@teste.com",
                                "senha", "123456", "confirmaSenha", "123456")))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastroAdmin_comEmailInvalido_recusa() throws Exception {
        mockMvc.perform(post("/api/v1/auth/cadastro-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Alguem", "email", "nao-e-email",
                                "senha", "123456", "confirmaSenha", "123456")))
                .andExpect(status().isBadRequest());

        verify(administradorService, never()).criarAdminAutocadastro(any(), any(), any());
    }

    @Test
    void cadastroAdmin_comSenhasDivergentes_retorna400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/cadastro-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("nome", "Alguem", "email", "alguem@teste.com",
                                "senha", "123456", "confirmaSenha", "outra")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void esqueciSenha_comEmailExistente_retorna200ECodigo() throws Exception {
        // buscarPorEmailOuFalhar retorna usuário normalmente (sem lançar exceção)
        when(loginService.buscarPorEmailOuFalhar("thiago@teste.com")).thenReturn(usuarioLogado);
        when(passwordResetService.gerarCodigo("thiago@teste.com")).thenReturn("123456");

        mockMvc.perform(post("/api/v1/auth/solicitacao-redefinicao-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "thiago@teste.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoDev").value("123456"))
                .andExpect(jsonPath("$.mensagem").exists());

        verify(passwordResetService).gerarCodigo("thiago@teste.com");
    }

    @Test
    void esqueciSenha_comEmailInexistente_retorna404() throws Exception {
        // buscarPorEmailOuFalhar lança RecursoNaoEncontradoException → handler mapeia para 404
        when(loginService.buscarPorEmailOuFalhar("inexistente@teste.com"))
                .thenThrow(new RecursoNaoEncontradoException("Nenhum usuário cadastrado encontrado com este e-mail."));

        mockMvc.perform(post("/api/v1/auth/solicitacao-redefinicao-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "inexistente@teste.com")))
                .andExpect(status().isNotFound());
    }

    @Test
    void redefinirSenha_comDadosValidos_chamaServiceERetorna200() throws Exception {
        mockMvc.perform(post("/api/v1/auth/redefinicao-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", "thiago@teste.com", "codigo", "123456",
                                "novaSenha", "novaSenha123", "confirmaSenha", "novaSenha123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").exists());

        verify(passwordResetService).redefinirSenha("thiago@teste.com", "123456", "novaSenha123");
    }
}
