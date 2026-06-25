package com.mycompany.mavenproject2;

import javafx.scene.image.Image;

/**
 * Utilitário central para carregar imagens de /images de forma segura.
 *
 * Algumas artes podem não existir ainda (ex: cenários ou sprites pendentes)
 * — quando o arquivo não é encontrado, devolvemos null e a UI mostra um
 * placeholder visual em vez de quebrar o jogo.
 */
public final class Assets {

    private Assets() {}

    /** Tenta carregar uma imagem de /images/&lt;fileName&gt;. Retorna null se não existir. */
    public static Image carregar(String fileName) {
        try {
            var url = Assets.class.getResource("images/" + fileName);
            if (url == null) {
                System.err.println("Imagem não encontrada: images/" + fileName);
                return null;
            }
            return new Image(url.toExternalForm());
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem " + fileName + ": " + e.getMessage());
            return null;
        }
    }
}
