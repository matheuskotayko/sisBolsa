package dev.matheus.cadastroBolsistas.common;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/*
 * monta o ResponseEntity<byte[]> dos download em pdf com content-type e
 * content-disposition corretos, em vez de escrever direto no
 * HttpServletResponse - assim o swagger consegue documentar o tipo binario
 * de verdade.
 */
public class ArquivoDownloadUtil {

    private ArquivoDownloadUtil() {
    }

    public static ResponseEntity<byte[]> pdf(String nomeArquivo, byte[] bytes) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + nomeArquivo)
                .body(bytes);
    }
}
