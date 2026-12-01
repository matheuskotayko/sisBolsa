package dev.matheus.cadastroBolsistas;

import dev.matheus.cadastroBolsistas.model.Administrador;
import dev.matheus.cadastroBolsistas.model.Bolsista;
import dev.matheus.cadastroBolsistas.model.Professor;
import dev.matheus.cadastroBolsistas.model.Usuario;
import dev.matheus.cadastroBolsistas.repository.AdministradorRepository;
import dev.matheus.cadastroBolsistas.repository.BolsistaRepository;
import dev.matheus.cadastroBolsistas.repository.Filtros;
import dev.matheus.cadastroBolsistas.repository.LaboratorioRepository;
import dev.matheus.cadastroBolsistas.repository.ProfessorRepository;
import dev.matheus.cadastroBolsistas.repository.RelatorioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/*
 * grava de verdade no postgres (e desfaz no fim): o INSERT de bolsista e professor
 * novos chegou a quebrar por colunas antigas NOT NULL que a entidade nao preenche, e
 * os testes de service, que mockam o repositorio, nao viam isso. precisa do banco no ar.
 */
@SpringBootTest
@Transactional
class PersistenciaTest {

    @Autowired
    private BolsistaRepository bolsistas;

    @Autowired
    private ProfessorRepository professores;

    @Autowired
    private AdministradorRepository administradores;

    @Autowired
    private RelatorioRepository relatorios;

    @Autowired
    private LaboratorioRepository laboratorios;

    private static void preencher(Usuario u, String email) {
        u.setNome("Teste Persistencia");
        u.setEmail(email);
        u.setSenha("hash");
    }

    @Test
    void bolsistaNovoPersiste() {
        Bolsista b = new Bolsista();
        preencher(b.getUsuario(), "bolsista.persistencia@teste.com");

        Bolsista salvo = bolsistas.saveAndFlush(b);

        assertNotNull(salvo.getId());
        assertNotNull(salvo.getPublicId());
    }

    @Test
    void professorNovoPersiste() {
        Professor p = new Professor();
        preencher(p.getUsuario(), "professor.persistencia@teste.com");

        assertNotNull(professores.saveAndFlush(p).getId());
    }

    @Test
    void administradorNovoPersiste() {
        Administrador a = new Administrador();
        preencher(a.getUsuario(), "admin.persistencia@teste.com");

        assertNotNull(administradores.saveAndFlush(a).getId());
    }

    @Test
    void emailRepetidoEntrePerfisEhRecusado() {
        Bolsista b = new Bolsista();
        preencher(b.getUsuario(), "admin@sisbolsa.com");

        assertThrows(DataIntegrityViolationException.class, () -> bolsistas.saveAndFlush(b));
    }

    @Test
    void buscaDeLaboratorioPeloNomeDoCoordenadorResolve() {
        assertDoesNotThrow(() -> laboratorios.findAll(Filtros.laboratorio("Roberto")));
    }

    @Test
    void consultasDeRelatorioResolvem() {
        assertDoesNotThrow(() -> {
            relatorios.horasBolsistasMesCorrente();
            relatorios.projetosAtivosPorLaboratorio();
            relatorios.bolsistasPorCargo();
            relatorios.laboratoriosOcupacao();
        });
    }
}
