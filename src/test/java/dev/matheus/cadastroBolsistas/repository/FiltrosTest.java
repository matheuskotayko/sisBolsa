package dev.matheus.cadastroBolsistas.repository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FiltrosTest {

    @Test
    void bolsista_tipoInvalido_falhaAoMontarAEspecificacao() {
        assertThrows(IllegalArgumentException.class, () -> Filtros.bolsista(null, null, "XYZ"));
    }

    @Test
    void bolsista_tipoValidoEmQualquerCaixa_montaAEspecificacao() {
        assertDoesNotThrow(() -> Filtros.bolsista(null, null, " bolsista "));
    }
}
