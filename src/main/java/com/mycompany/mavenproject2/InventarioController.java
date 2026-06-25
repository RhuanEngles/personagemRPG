package com.mycompany.mavenproject2;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

/**
 * Janela de inventário (modal), aberta a partir do combate.
 */
public class InventarioController implements Initializable {

    @FXML private ListView<Item> listaItens;
    @FXML private Label lblVazio;
    @FXML private Button btnUsar;
    @FXML private Button btnFechar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listaItens.setCellFactory(lv -> new ItemCell());

        atualizarLista();

        listaItens.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldV, newV) -> btnUsar.setDisable(newV == null));
        btnUsar.setDisable(true);
    }

    private void atualizarLista() {
        ObservableList<Item> itens = FXCollections.observableArrayList(GameSession.get().getInventario());
        listaItens.setItems(itens);
        if (lblVazio != null) lblVazio.setVisible(itens.isEmpty());
    }

    @FXML
    private void usarItemSelecionado() {
        Item selecionado = listaItens.getSelectionModel().getSelectedItem();
        if (selecionado == null) return;

        boolean consumido = selecionado.usar();
        if (consumido) {
            GameSession gs = GameSession.get();
            gs.getInventario().remove(selecionado);
            JogadorDAO.salvarInventario(gs.getJogadorId(), gs.getInventario());
            atualizarLista();
        }
    }

    @FXML
    private void fechar() {
        listaItens.getScene().getWindow().hide();
    }

    /** Célula customizada: mostra o ícone do item (quando existe) + nome/descrição. */
    private static class ItemCell extends ListCell<Item> {
        private final ImageView icone = new ImageView();
        private final Label texto = new Label();
        private final HBox linha = new HBox(10.0, icone, texto);

        ItemCell() {
            icone.setFitWidth(32.0);
            icone.setFitHeight(32.0);
            icone.setPreserveRatio(true);
            linha.setPadding(new Insets(4.0));
        }

        @Override
        protected void updateItem(Item item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            texto.setText(item.getNome() + " — " + item.getDescricao());

            String iconKey = item.getIconKey();
            var img = iconKey != null ? Assets.carregar(iconKey) : null;
            icone.setImage(img);
            icone.setVisible(img != null);

            setGraphic(linha);
        }
    }
}
