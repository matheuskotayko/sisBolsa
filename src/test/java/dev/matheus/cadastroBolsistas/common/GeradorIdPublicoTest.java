package dev.matheus.cadastroBolsistas.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeradorIdPublicoTest {

    @Test
    void gerar_devolvePrefixoMaisVinteCaracteresUrlSafe() {
        assertTrue(GeradorIdPublico.gerar("bol").matches("bol_[0-9a-zA-Z]{20}"));
    }

    @Test
    void gerar_naoRepete() {
        assertNotEquals(GeradorIdPublico.gerar("bol"), GeradorIdPublico.gerar("bol"));
    }
}
