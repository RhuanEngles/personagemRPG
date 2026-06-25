package com.mycompany.mavenproject2;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

public class MenuController implements Initializable {

    @FXML private TextField nomeField;
    @FXML private ImageView imgLogo;
    @FXML private ImageView imgFundo;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // No menu não toca nenhuma das 3 músicas de cenário (boss/loja/luta) — silêncio.
        MusicManager.parar();

        if (imgLogo != null) {
            var logo = Assets.carregar("logo_wizard.png");
            if (logo != null) imgLogo.setImage(logo);
        }
        if (imgFundo != null) {
            var fundo = Assets.carregar("bg_menu.png");
            if (fundo != null) imgFundo.setImage(fundo);
        }

        // pré-preenche com nome da sessão anterior, se houver
        if (!GameSession.get().getNomeJogador().isEmpty()) {
            nomeField.setText(GameSession.get().getNomeJogador());
        }
    }

    @FXML
    private void irJogar() throws IOException {
        String nome = nomeField.getText().trim();
        if (nome.isEmpty()) {
            Alert a = new Alert(Alert.AlertType.WARNING, "Digite um nome para jogar!");
            a.setTitle("HighWizzard");
            a.setHeaderText(null);
            a.showAndWait();
            return;
        }

        // Busca/cria jogador no banco (ou em memória)
        int id = JogadorDAO.buscarOuCriar(nome);

        // CORREÇÃO: resetar() ANTES de setar nome/id, pois resetar() cria nova instância
        GameSession gs = GameSession.get();
        gs.resetar();

        // Agora seta nome e id na instância já resetada
        gs = GameSession.get();
        gs.setNomeJogador(nome);
        gs.setJogadorId(id);

        // CORREÇÃO: restaura upgrades permanentes comprados em runs anteriores
        int nivelAtaque = JogadorDAO.getNivelUpgrade(id, "ataque");
        if (nivelAtaque > 0) gs.setAtaque(nivelAtaque);

        int nivelDefesa = JogadorDAO.getNivelUpgrade(id, "defesa");
        if (nivelDefesa > 0) gs.setDefesa(nivelDefesa);

        int nivelVida = JogadorDAO.getNivelUpgrade(id, "vida");
        if (nivelVida > 0) {
            gs.setVidaMax(nivelVida);
            gs.setVidaAtual(nivelVida);
        }

        int nivelMana = JogadorDAO.getNivelUpgrade(id, "mana");
        if (nivelMana > 0) {
            gs.setManaMax(nivelMana);
            gs.setManaAtual(nivelMana);
        }

        // Restaura itens que o jogador já tinha salvo de uma sessão anterior
        List<Item> salvos = JogadorDAO.carregarInventario(id);
        gs.getInventario().addAll(salvos);

        App.setRoot("combate");
    }

    @FXML
    private void irRanking() throws IOException {
        App.setRoot("ranking");
    }

    @FXML
    private void irCreditos() throws IOException {
        App.setRoot("creditos");
    }

    @FXML
    private void encerrar() {
        MusicManager.parar();
        javafx.application.Platform.exit();
    }
}
