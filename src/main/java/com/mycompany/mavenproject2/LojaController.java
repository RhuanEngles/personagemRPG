package com.mycompany.mavenproject2;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

/**
 * Loja entre andares — permite gastar moedas para subir atributos.
 */
public class LojaController implements Initializable {

    @FXML private Label lblMoedas;
    @FXML private Label lblAndar;
    @FXML private Label lblNivelAtaque;
    @FXML private Label lblNivelDefesa;
    @FXML private Label lblNivelVida;
    @FXML private Label lblNivelMana;
    @FXML private ImageView bgLoja;
    @FXML private ImageView imgAtaque, imgDefesa, imgVida, imgMana;

    private static final int CUSTO_BASE = 50;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        MusicManager.tocar("musicaloja.mp3");

        if (bgLoja != null) {
            var img = Assets.carregar("bg_loja.png");
            if (img != null) bgLoja.setImage(img);
        }

        // Carrega ícones dos itens da loja (usando balthazar como placeholder se não houver ícone específico)
        // Mas a breja já tem ícone! Vamos usar balthazar pros outros pra não ficar vazio.
        if (imgAtaque != null) imgAtaque.setImage(Assets.carregar("balthazar.png"));
        if (imgDefesa != null) imgDefesa.setImage(Assets.carregar("balthazar.png"));
        if (imgVida != null) imgVida.setImage(Assets.carregar("balthazar.png"));
        if (imgMana != null) imgMana.setImage(Assets.carregar("breja.png")); // Mana usa o ícone da breja!

        atualizarHUD();
    }

    private void atualizarHUD() {
        GameSession gs = GameSession.get();
        lblMoedas.setText("Moedas: " + gs.getMoedas());
        lblAndar.setText("Próximo andar: " + gs.getAndarAtual());
        lblNivelAtaque.setText("Ataque: " + gs.getAtaque());
        lblNivelDefesa.setText("Defesa: " + gs.getDefesa());
        lblNivelVida.setText("Vida máx: " + gs.getVidaMax());
        lblNivelMana.setText("Mana máx: " + gs.getManaMax());
    }

    private boolean cobrar(int custo) {
        return GameSession.get().gastarMoedas(custo);
    }

    @FXML
    private void comprarAtaque() {
        if (cobrar(CUSTO_BASE)) {
            GameSession gs = GameSession.get();
            gs.setAtaque(gs.getAtaque() + 3);
            JogadorDAO.salvarUpgrade(gs.getJogadorId(), "ataque", gs.getAtaque());
            atualizarHUD();
        }
    }

    @FXML
    private void comprarDefesa() {
        if (cobrar(CUSTO_BASE)) {
            GameSession gs = GameSession.get();
            gs.setDefesa(gs.getDefesa() + 2);
            JogadorDAO.salvarUpgrade(gs.getJogadorId(), "defesa", gs.getDefesa());
            atualizarHUD();
        }
    }

    @FXML
    private void comprarVida() {
        if (cobrar(CUSTO_BASE)) {
            GameSession gs = GameSession.get();
            gs.setVidaMax(gs.getVidaMax() + 20);
            gs.setVidaAtual(gs.getVidaMax());
            JogadorDAO.salvarUpgrade(gs.getJogadorId(), "vida", gs.getVidaMax());
            atualizarHUD();
        }
    }

    @FXML
    private void comprarMana() {
        if (cobrar(CUSTO_BASE)) {
            GameSession gs = GameSession.get();
            gs.setManaMax(gs.getManaMax() + 15);
            gs.setManaAtual(gs.getManaMax());
            JogadorDAO.salvarUpgrade(gs.getJogadorId(), "mana", gs.getManaMax());
            atualizarHUD();
        }
    }

    @FXML
    private void continuar() throws IOException {
        App.setRoot("combate");
    }
}
