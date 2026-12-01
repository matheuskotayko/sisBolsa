package dev.matheus.cadastroBolsistas.common;

import java.security.SecureRandom;

/*
 * id publico no estilo Stripe: prefixo do tipo + 20 caracteres aleatorios
 * url-safe (ex: bol_k8s2M4n9P1q3W5z7A0b2). e o id que sai na API; a chave
 * primaria (UUID) fica so no banco.
 */
public final class GeradorIdPublico {

    private static final String ALFABETO = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int TAMANHO = 20;
    private static final SecureRandom RANDOM = new SecureRandom();

    private GeradorIdPublico() {
    }

    public static String gerar(String prefixo) {
        StringBuilder sb = new StringBuilder(prefixo).append('_');
        for (int i = 0; i < TAMANHO; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }
}
