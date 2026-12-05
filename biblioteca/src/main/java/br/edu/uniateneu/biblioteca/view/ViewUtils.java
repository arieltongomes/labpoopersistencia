package br.edu.uniateneu.biblioteca.view;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;

import java.util.function.Function;

/**
 * Utilitários compartilhados entre as views JavaFX para feedback visual e formatação de ComboBox.
 */
final class ViewUtils {

    private ViewUtils() {
    }

    static void exibirErro(Label label, String mensagem) {
        label.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
        label.setText(mensagem);
    }

    static void exibirSucesso(Label label, String mensagem) {
        label.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        label.setText(mensagem);
    }

    static <T> void configurarComboBox(ComboBox<T> comboBox, Function<T, String> formatter) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : formatter.apply(item);
            }

            @Override
            public T fromString(String string) {
                return null;
            }
        });
        comboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.apply(item));
            }
        });
    }
}
