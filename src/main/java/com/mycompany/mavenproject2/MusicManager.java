package com.mycompany.mavenproject2;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

/**
 * Controla a trilha sonora de fundo do jogo.
 */
public final class MusicManager {

    private static MediaPlayer player;
    private static String trackAtual;
    private static double volume = 0.50;

    private MusicManager() {}

    /** Toca uma música da pasta /musicas. Se já estiver tocando, não reinicia. */
    public static void tocar(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isEmpty()) return;

        // Se já está tocando essa música, não faz nada
        if (nomeArquivo.equals(trackAtual) && player != null 
            && player.getStatus() == MediaPlayer.Status.PLAYING) {
            return;
        }

        parar();

        try {
            URL url = MusicManager.class.getResource("musicas/" + nomeArquivo);
            if (url == null) {
                System.err.println("Arquivo de áudio não encontrado: " + nomeArquivo);
                return;
            }

            Media media = new Media(url.toExternalForm());
            player = new MediaPlayer(media);
            player.setVolume(volume);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            
            // Tenta dar play. Se falhar (falta de codec no sistema), o jogo não trava.
            player.setOnError(() -> {
                System.err.println("Erro no player de áudio: " + player.getError().getMessage());
            });
            
            player.play();
            trackAtual = nomeArquivo;
            System.out.println("Tocando: " + nomeArquivo);
        } catch (Exception e) {
            System.err.println("Não foi possível carregar o áudio " + nomeArquivo + ": " + e.getMessage());
        }
    }

    public static void parar() {
        if (player != null) {
            try {
                player.stop();
                player.dispose();
            } catch (Exception ignored) {}
            player = null;
        }
        trackAtual = null;
    }

    public static void setVolume(double v) {
        volume = Math.max(0.0, Math.min(1.0, v));
        if (player != null) player.setVolume(volume);
    }
}
