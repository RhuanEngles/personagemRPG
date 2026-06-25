package com.mycompany.mavenproject2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        DatabaseInitializer.initialize(); // cria tabelas se necessário (ou ativa modo memória)

        scene = new Scene(loadFXML("menu"), 1280, 720);
        scene.getStylesheets().add(App.class.getResource("style.css").toExternalForm());

        stage.setTitle("The High Wizard Peak");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    /** Abre um popup FXML centralizado na tela. */
    public static void abrirPopup(String fxml, String titulo, Runnable onClose) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        Parent root = loader.load();
        
        Stage stage = new Stage();
        stage.setTitle(titulo);
        stage.initOwner(primaryStage);
        stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        
        Scene popupScene = new Scene(root);
        popupScene.getStylesheets().add(App.class.getResource("style.css").toExternalForm());
        
        stage.setScene(popupScene);
        if (onClose != null) {
            stage.setOnHidden(e -> onClose.run());
        }
        stage.showAndWait();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return loader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
