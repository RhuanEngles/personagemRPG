package com.mycompany.mavenproject2;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;

/**
 * Tela de ranking — mostra o top 10 jogadores por pontuação.
 */
public class RankingController implements Initializable {

    @FXML private ListView<String> listaRanking;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        MusicManager.parar();

        List<String[]> ranking = JogadorDAO.getRanking();
        ObservableList<String> linhas = FXCollections.observableArrayList();

        int pos = 1;
        for (String[] r : ranking) {
            linhas.add(pos + "º - " + r[0] + " - " + r[1] + " pts");
            pos++;
        }
        if (linhas.isEmpty()) {
            linhas.add("Nenhuma partida registrada ainda.");
        }
        listaRanking.setItems(linhas);
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
