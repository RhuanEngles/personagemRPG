package com.mycompany.mavenproject2;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

/**
 * Tela final de fim de run (vitória ou derrota).
 */
public class GameOverController implements Initializable {

    @FXML private Label lblTitulo;
    @FXML private Label lblPontuacaoFinal;
    @FXML private Label lblMoedasFinal;
    @FXML private Label lblRecorde;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        MusicManager.parar();

        GameSession gs = GameSession.get();

        // CORREÇÃO: a vitória é determinada pela flag de boss desbloqueado + andar >= 6.
        // Não usamos gs.estaVivo() porque na tela de vitória o jogador pode ter vida
        // reduzida mas ainda venceu o boss. A run de vitória é salva antes de navegar
        // para esta tela, então basta verificar se o boss foi desbloqueado e o andar
        // chegou ao nível do boss (6). Quando é game over, o jogador não tem vida.
        boolean venceu = gs.isBossDesbloqueado() && gs.getAndarAtual() >= 6 && gs.estaVivo();

        lblTitulo.setText(venceu ? "Vitória!" : "Game Over");
        lblPontuacaoFinal.setText("Pontuação final: " + gs.getPontuacao());
        lblMoedasFinal.setText("Moedas coletadas: " + gs.getMoedas());

        if (lblRecorde != null) {
            String recorde = JogadorDAO.getProgresso(gs.getJogadorId(), "maior_andar");
            lblRecorde.setText(recorde != null ? "Recorde de andar: " + recorde : "");
        }
    }

    @FXML
    private void voltarMenu() throws IOException {
        App.setRoot("menu");
    }
}
