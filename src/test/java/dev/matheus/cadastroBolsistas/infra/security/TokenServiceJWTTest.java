package dev.matheus.cadastroBolsistas.infra.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceJWTTest {

    private static final String SEGREDO = "segredo-de-teste-com-pelo-menos-32-bytes-ok";

    private final TokenServiceJWT service = new TokenServiceJWT(SEGREDO, 120);

    @Test
    void tokenGerado_levaIssuerSubjectERole() {
        Claims claims = service.validar(service.gerarToken("a@a.com", "ADMIN"));

        assertNotNull(claims);
        assertEquals("API SisBolsa", claims.getIssuer());
        assertEquals("a@a.com", claims.getSubject());
        assertEquals("ADMIN", claims.get("ROLE", String.class));
    }

    @Test
    void tokenDeOutroIssuer_eRecusado() {
        SecretKey chave = Keys.hmacShaKeyFor(SEGREDO.getBytes(StandardCharsets.UTF_8));
        String deOutro = Jwts.builder().issuer("outra-api").subject("a@a.com")
                .expiration(new Date(System.currentTimeMillis() + 60_000)).signWith(chave).compact();

        assertNull(service.validar(deOutro));
    }

    @Test
    void tokenExpiradoOuAdulterado_eRecusado() {
        assertNull(new TokenServiceJWT(SEGREDO, -1).validar(new TokenServiceJWT(SEGREDO, -1).gerarToken("a@a.com", "ADMIN")));
        // troca um caractere do payload: a assinatura deixa de bater
        String token = service.gerarToken("a@a.com", "ADMIN");
        String[] partes = token.split("\\.");
        char c = partes[1].charAt(10);
        String adulterado = partes[0] + "." + partes[1].substring(0, 10) + (c == 'A' ? 'B' : 'A')
                + partes[1].substring(11) + "." + partes[2];
        assertNull(service.validar(adulterado));
    }
}
