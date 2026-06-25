package com.mycompany.mavenproject2;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

/**
 * Tela de créditos simples.
 */
public class CreditosController implements Initializable {

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        MusicManager.parar();
    }

    @FXML
    private void voltar() throws IOException {
        App.setRoot("menu");
    }
}
