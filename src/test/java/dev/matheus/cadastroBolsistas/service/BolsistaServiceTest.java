package dev.matheus.cadastroBolsistas.service;

import dev.matheus.cadastroBolsistas.model.TipoUsuario;
import dev.matheus.cadastroBolsistas.dto.request.BolsistaRequest;
import dev.matheus.cadastroBolsistas.exceptions.PermissaoNegadaException;
import dev.matheus.cadastroBolsistas.exceptions.RecursoNaoEncontradoException;
import dev.matheus.cadastroBolsistas.model.Bolsista;
import dev.matheus.cadastroBolsistas.model.Laboratorio;
import dev.matheus.cadastroBolsistas.model.Usuario;
import dev.matheus.cadastroBolsistas.repository.BolsistaRepository;
import dev.matheus.cadastroBolsistas.repository.LaboratorioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BolsistaServiceTest {

    @Mock
    private BolsistaRepository repository;

    @Mock
    private LaboratorioRepository laboratorioRepository;

    @Mock
    private LaboratorioService laboratorioService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private BolsistaService bolsistaService;

    private static BolsistaRequest bolsistaRequest(String laboratorioId) {
        return new BolsistaRequest("Lucas", "lucas@teste.com", "senha123", null, "Engenharia",
                "2024001", null, null, laboratorioId, "BOLSISTA", null, null, null, null, null);
    }

    @Test
    void podeGerenciar_adminSempreRetornaTrue() throws SQLException {
        Usuario admin = new Usuario();
        admin.setId(UUID.randomUUID());
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        Bolsista bolsista = new Bolsista();
        bolsista.setId(UUID.randomUUID());

        assertTrue(bolsistaService.podeGerenciar(admin, bolsista));
        verifyNoInteractions(laboratorioRepository);
    }

    @Test
    void podeGerenciar_professorCoordenadorDaboLaboratorio() throws SQLException {
        UUID profId = UUID.randomUUID();
        UUID labId = UUID.randomUUID();

        Usuario professor = new Usuario();
        professor.setId(profId);
        professor.setTipoUsuario(TipoUsuario.PROFESSOR);

        Bolsista bolsista = new Bolsista();
        bolsista.setId(UUID.randomUUID());
        bolsista.setLaboratorioId(labId);

        Laboratorio lab = new Laboratorio();
        lab.setId(labId);
        lab.setCoordenadorId(profId);

        when(laboratorioRepository.findById(labId)).thenReturn(Optional.of(lab));

        assertTrue(bolsistaService.podeGerenciar(professor, bolsista));
        verify(laboratorioRepository).findById(labId);
    }

    @Test
    void podeGerenciar_professorDeOutroLaboratorio() throws SQLException {
        UUID profId = UUID.randomUUID();
        UUID labId = UUID.randomUUID();

        Usuario professor = new Usuario();
        professor.setId(profId);
        professor.setTipoUsuario(TipoUsuario.PROFESSOR);

        Bolsista bolsista = new Bolsista();
        bolsista.setId(UUID.randomUUID());
        bolsista.setLaboratorioId(labId);

        Laboratorio lab = new Laboratorio();
        lab.setId(labId);
        lab.setCoordenadorId(UUID.randomUUID());

        when(laboratorioRepository.findById(labId)).thenReturn(Optional.of(lab));

        assertFalse(bolsistaService.podeGerenciar(professor, bolsista));
        verify(laboratorioRepository).findById(labId);
    }

    @Test
    void podeGerenciar_professorEBolsistaSemLaboratorio() throws SQLException {
        Usuario professor = new Usuario();
        professor.setId(UUID.randomUUID());
        professor.setTipoUsuario(TipoUsuario.PROFESSOR);

        Bolsista bolsista = new Bolsista();
        bolsista.setId(UUID.randomUUID());
        bolsista.setLaboratorioId(null);

        assertFalse(bolsistaService.podeGerenciar(professor, bolsista));
        verifyNoInteractions(laboratorioRepository);
    }

    @Test
    void podeGerenciar_bolsistaRetornaFalse() throws SQLException {
        Usuario bolsistaLogado = new Usuario();
        bolsistaLogado.setId(UUID.randomUUID());
        bolsistaLogado.setTipoUsuario(TipoUsuario.BOLSISTA);

        Bolsista bolsistaAlvo = new Bolsista();
        bolsistaAlvo.setId(UUID.randomUUID());

        assertFalse(bolsistaService.podeGerenciar(bolsistaLogado, bolsistaAlvo));
        verifyNoInteractions(laboratorioRepository);
    }

    @Test
    void podeGerenciar_usuarioNullRetornaFalse() throws SQLException {
        Bolsista bolsista = new Bolsista();
        bolsista.setId(UUID.randomUUID());

        assertFalse(bolsistaService.podeGerenciar(null, bolsista));
        verifyNoInteractions(laboratorioRepository);
    }

    @Test
    void podeGerenciar_bolsistaAlvoNullRetornaFalse() throws SQLException {
        Usuario professor = new Usuario();
        professor.setId(UUID.randomUUID());
        professor.setTipoUsuario(TipoUsuario.PROFESSOR);

        assertFalse(bolsistaService.podeGerenciar(professor, null));
        verifyNoInteractions(laboratorioRepository);
    }

    @Test
    void buscarComPermissaoDeVisualizacao_naoEncontrado_lancaRecursoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        Usuario admin = new Usuario();
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        assertThrows(RecursoNaoEncontradoException.class,
                () -> bolsistaService.buscarComPermissaoDeVisualizacao(id, admin));
    }

    @Test
    void buscarComPermissaoDeVisualizacao_donoDoProprioCadastro_dispensaPodeGerenciar() {
        UUID id = UUID.randomUUID();
        Bolsista alvo = new Bolsista();
        alvo.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(alvo));

        Usuario logado = new Usuario();
        logado.setId(id);
        logado.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertSame(alvo, bolsistaService.buscarComPermissaoDeVisualizacao(id, logado));
        verifyNoInteractions(laboratorioRepository);
    }

    @Test
    void buscarComPermissaoDeVisualizacao_semPermissao_lancaPermissaoNegada() {
        UUID id = UUID.randomUUID();
        Bolsista alvo = new Bolsista();
        alvo.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(alvo));

        Usuario outroBolsista = new Usuario();
        outroBolsista.setId(UUID.randomUUID());
        outroBolsista.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertThrows(PermissaoNegadaException.class,
                () -> bolsistaService.buscarComPermissaoDeVisualizacao(id, outroBolsista));
    }

    @Test
    void buscarComPermissaoDeEdicao_donoDoProprioCadastro_dispensaPodeGerenciar() {
        UUID id = UUID.randomUUID();
        Bolsista alvo = new Bolsista();
        alvo.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(alvo));

        Usuario logado = new Usuario();
        logado.setId(id);
        logado.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertSame(alvo, bolsistaService.buscarComPermissaoDeEdicao(id, logado));
    }

    @Test
    void buscarComPermissaoDeEdicao_semPermissao_lancaPermissaoNegada() {
        UUID id = UUID.randomUUID();
        Bolsista alvo = new Bolsista();
        alvo.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(alvo));

        Usuario outroBolsista = new Usuario();
        outroBolsista.setId(UUID.randomUUID());
        outroBolsista.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertThrows(PermissaoNegadaException.class,
                () -> bolsistaService.buscarComPermissaoDeEdicao(id, outroBolsista));
    }

    @Test
    void buscarComPermissaoDeExclusao_donoDoProprioCadastro_naoBastaSerDono() {
        UUID id = UUID.randomUUID();
        Bolsista alvo = new Bolsista();
        alvo.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(alvo));

        Usuario logado = new Usuario();
        logado.setId(id);
        logado.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertThrows(PermissaoNegadaException.class,
                () -> bolsistaService.buscarComPermissaoDeExclusao(id, logado));
    }

    @Test
    void buscarComPermissaoDeExclusao_quemGerencia_retornaOAlvo() {
        UUID id = UUID.randomUUID();
        Bolsista alvo = new Bolsista();
        alvo.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(alvo));

        Usuario admin = new Usuario();
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        assertSame(alvo, bolsistaService.buscarComPermissaoDeExclusao(id, admin));
    }

    @Test
    void exigirPodeCadastrarUsuario_bolsista_lancaPermissaoNegada() {
        Usuario bolsista = new Usuario();
        bolsista.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertThrows(PermissaoNegadaException.class, () -> bolsistaService.exigirPodeCadastrarUsuario(bolsista));
    }

    @Test
    void exigirPodeCadastrarUsuario_professor_naoLancaNada() {
        Usuario professor = new Usuario();
        professor.setTipoUsuario(TipoUsuario.PROFESSOR);

        assertDoesNotThrow(() -> bolsistaService.exigirPodeCadastrarUsuario(professor));
    }

    @Test
    void exigirPodeExportarUsuarios_bolsista_lancaPermissaoNegada() {
        Usuario bolsista = new Usuario();
        bolsista.setTipoUsuario(TipoUsuario.BOLSISTA);

        assertThrows(PermissaoNegadaException.class, () -> bolsistaService.exigirPodeExportarUsuarios(bolsista));
    }

    @Test
    void inserir_setaAtivoTrueAntesDeSalvar() throws SQLException {
        Bolsista bolsista = new Bolsista();
        bolsista.setAtivo(false);

        boolean result = bolsistaService.inserir(bolsista);

        assertTrue(result);
        ArgumentCaptor<Bolsista> captor = ArgumentCaptor.forClass(Bolsista.class);
        verify(repository).save(captor.capture());
        
        Bolsista capturado = captor.getValue();
        assertTrue(capturado.isAtivo());
    }

    @Test
    void validarSenha_exigindoESemSenha_lanca() {
        assertThrows(IllegalArgumentException.class, () -> bolsistaService.validarSenha("", true));
    }

    @Test
    void validarSenha_naoExigindoESemSenha_naoLanca() {
        assertDoesNotThrow(() -> bolsistaService.validarSenha("", false));
    }

    @Test
    void listarCargosEModalidades_expoemTodosOsValoresDoEnum() {
        assertEquals(dev.matheus.cadastroBolsistas.model.Cargo.values().length, bolsistaService.listarCargos().size());
        assertEquals(dev.matheus.cadastroBolsistas.model.ModalidadeBolsa.values().length, bolsistaService.listarModalidades().size());
        assertEquals(dev.matheus.cadastroBolsistas.model.Cargo.values()[0].name(), bolsistaService.listarCargos().get(0).valor());
    }

    @Test
    void buscarPorLaboratorio_laboratorioInexistente_lancaRecursoNaoEncontrado() {
        when(laboratorioService.buscarOuFalhar("lab_x")).thenThrow(new RecursoNaoEncontradoException("Laboratorio nao encontrado."));

        assertThrows(RecursoNaoEncontradoException.class, () -> bolsistaService.buscarPorLaboratorio("lab_x"));
    }

    @Test
    void aplicarCamposDeBolsista_semPermissaoNoLaboratorio_lanca() {
        String labPublicId = "lab_test12345678901234";
        UUID labId = UUID.randomUUID();
        Laboratorio lab = new Laboratorio();
        lab.setId(labId);
        lab.setPublicId(labPublicId);
        when(laboratorioRepository.findByPublicIdAndAtivoTrue(labPublicId)).thenReturn(Optional.of(lab));

        Usuario logado = new Usuario();
        logado.setId(UUID.randomUUID());
        logado.setTipoUsuario(TipoUsuario.PROFESSOR);
        when(laboratorioService.podeGerenciar(logado, labId)).thenReturn(false);

        Bolsista b = new Bolsista();
        BolsistaRequest body = bolsistaRequest(labPublicId);

        assertThrows(PermissaoNegadaException.class, () -> bolsistaService.aplicarCamposDeBolsista(b, body, logado));
    }

    @Test
    void aplicarCamposDeBolsista_comPermissao_aplicaCampos() {
        String labPublicId = "lab_test12345678901234";
        UUID labId = UUID.randomUUID();
        Laboratorio lab = new Laboratorio();
        lab.setId(labId);
        lab.setPublicId(labPublicId);
        when(laboratorioRepository.findByPublicIdAndAtivoTrue(labPublicId)).thenReturn(Optional.of(lab));

        Usuario logado = new Usuario();
        logado.setId(UUID.randomUUID());
        logado.setTipoUsuario(TipoUsuario.PROFESSOR);
        when(laboratorioService.podeGerenciar(logado, labId)).thenReturn(true);

        Bolsista b = new Bolsista();
        BolsistaRequest body = bolsistaRequest(labPublicId);

        bolsistaService.aplicarCamposDeBolsista(b, body, logado);

        assertEquals(labId, b.getLaboratorioId());
        assertEquals("Engenharia", b.getCurso());
        assertEquals(TipoUsuario.BOLSISTA, b.getTipoUsuario());
    }

    @Test
    void idsDosBolsistasCoordenadosPor_combinaLaboratoriosDoProfessor() {
        UUID profId = UUID.randomUUID();
        Laboratorio lab1 = new Laboratorio();
        lab1.setId(UUID.randomUUID());
        Laboratorio lab2 = new Laboratorio();
        lab2.setId(UUID.randomUUID());
        when(laboratorioService.listarPorCoordenador(profId)).thenReturn(new ArrayList<>(List.of(lab1, lab2)));

        Bolsista b1 = new Bolsista();
        b1.setId(UUID.randomUUID());
        Bolsista b2 = new Bolsista();
        b2.setId(UUID.randomUUID());
        when(repository.findByLaboratorioIdAndAtivoTrueOrderByNome(lab1.getId())).thenReturn(List.of(b1));
        when(repository.findByLaboratorioIdAndAtivoTrueOrderByNome(lab2.getId())).thenReturn(List.of(b2));

        List<UUID> ids = bolsistaService.idsDosBolsistasCoordenadosPor(profId);

        assertEquals(List.of(b1.getId(), b2.getId()), ids);
    }

    @Test
    void criar_validaSenhaCriptografaEInsere() {
        Usuario admin = new Usuario();
        admin.setId(UUID.randomUUID());
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        BolsistaRequest req = new BolsistaRequest("Lucas", "lucas@teste.com", "senha123", null, "Engenharia",
                "2024001", null, null, null, "BOLSISTA", null, null, null, null, null);

        when(passwordEncoder.encode("senha123")).thenReturn("hash123");

        Bolsista criado = bolsistaService.criar(req, admin);

        assertNotNull(criado);
        assertEquals("Lucas", criado.getNome());
        assertEquals("hash123", criado.getSenha());
        assertTrue(criado.isAtivo());
        verify(repository).save(criado);
    }

    @Test
    void atualizar_comSenhaNova_criptografaEAtualiza() {
        Usuario admin = new Usuario();
        admin.setId(UUID.randomUUID());
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        UUID id = UUID.randomUUID();
        Bolsista existente = new Bolsista();
        existente.setId(id);
        existente.setPublicId("bol_123");
        existente.setSenha("hashAntigo");
        existente.setAtivo(true);

        when(repository.findByPublicIdAndAtivoTrue("bol_123")).thenReturn(Optional.of(existente));
        when(passwordEncoder.encode("senhaNova123")).thenReturn("hashNovo");

        BolsistaRequest req = new BolsistaRequest("Lucas Atualizado", "lucas@teste.com", "senhaNova123", null, "Engenharia",
                "2024001", null, null, null, "BOLSISTA", null, null, null, null, null);

        Bolsista atualizado = bolsistaService.atualizar("bol_123", req, admin);

        assertEquals("Lucas Atualizado", atualizado.getNome());
        assertEquals("hashNovo", atualizado.getSenha());
        verify(repository).save(existente);
    }

    @Test
    void atualizar_semSenhaNova_mantemSenhaAtual() {
        Usuario admin = new Usuario();
        admin.setId(UUID.randomUUID());
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        UUID id = UUID.randomUUID();
        Bolsista existente = new Bolsista();
        existente.setId(id);
        existente.setPublicId("bol_123");
        existente.setSenha("hashAntigo");
        existente.setAtivo(true);

        when(repository.findByPublicIdAndAtivoTrue("bol_123")).thenReturn(Optional.of(existente));

        BolsistaRequest req = new BolsistaRequest("Lucas Atualizado", "lucas@teste.com", null, null, "Engenharia",
                "2024001", null, null, null, "BOLSISTA", null, null, null, null, null);

        Bolsista atualizado = bolsistaService.atualizar("bol_123", req, admin);

        assertEquals("Lucas Atualizado", atualizado.getNome());
        assertEquals("hashAntigo", atualizado.getSenha());
        verify(passwordEncoder, never()).encode(any());
        verify(repository).save(existente);
    }

    @Test
    void gerarCsv_paraAdmin_retornaLinhasFormatadas() {
        Usuario admin = new Usuario();
        admin.setId(UUID.randomUUID());
        admin.setTipoUsuario(TipoUsuario.ADMIN);

        Bolsista b = new Bolsista();
        b.setId(UUID.randomUUID());
        b.setNome("Lucas");
        b.setEmail("lucas@teste.com");
        b.setTipoUsuario(TipoUsuario.BOLSISTA);
        b.setCurso("Computação");
        b.setAtivo(true);

        when(repository.findByAtivoTrueOrderByNome()).thenReturn(List.of(b));

        String csv = bolsistaService.gerarCsv(admin);

        assertTrue(csv.contains("ID,Nome,Email,Tipo,Curso,Matricula,Cargo,Modalidade,Valor,DataInicio,DataFim,Laboratorio"));
        assertTrue(csv.contains("\"Lucas\""));
        assertTrue(csv.contains("\"Computação\""));
    }
}
