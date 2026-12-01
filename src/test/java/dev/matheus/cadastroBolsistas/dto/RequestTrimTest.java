package dev.matheus.cadastroBolsistas.dto;

import dev.matheus.cadastroBolsistas.dto.request.AdministradorRequest;
import dev.matheus.cadastroBolsistas.dto.request.PerfilRequest;
import dev.matheus.cadastroBolsistas.dto.request.RedefinirSenhaRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/* o trim que antes era feito no service (StringUtil.limpar) agora mora nos DTOs. */
class RequestTrimTest {

    @Test
    void administradorRequest_tiraEspacosDeNomeEEmail() {
        var r = new AdministradorRequest("  Ana  ", " ana@x.com ", "   ", null, null);
        assertEquals("Ana", r.nome());
        assertEquals("ana@x.com", r.email());
        assertNull(r.senha());
    }

    @Test
    void perfilRequest_tiraEspacosDeNomeEEmail() {
        var r = new PerfilRequest(" Ana ", " ana@x.com ", null, null, null);
        assertEquals("Ana", r.nome());
        assertEquals("ana@x.com", r.email());
    }

    @Test
    void redefinirSenhaRequest_tiraEspacosDeTodosOsCampos() {
        var r = new RedefinirSenhaRequest(" ana@x.com ", " 123456 ", " novaSenha ", " novaSenha ");
        assertEquals("ana@x.com", r.email());
        assertEquals("123456", r.codigo());
        assertEquals("novaSenha", r.novaSenha());
        assertEquals("novaSenha", r.confirmaSenha());
    }
}
