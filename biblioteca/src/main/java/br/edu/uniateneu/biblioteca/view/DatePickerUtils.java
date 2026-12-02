package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

/**
 * Utilitário para formatação (dd/MM/aaaa), sincronização e validação estrita de {@link DatePicker}.
 */
public final class DatePickerUtils {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String CHAVE_ESTADO = "biblioteca.datePicker.textoInvalido";

    private DatePickerUtils() {
    }

    public static void configurar(DatePicker datePicker) {
        datePicker.setPromptText("dd/MM/aaaa");

        datePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate data) {
                if (data != null) {
                    return FORMATO_DATA.format(data);
                }
                String invalido = obterTextoInvalido(datePicker);
                return invalido != null ? invalido : "";
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    definirTextoInvalido(datePicker, null);
                    return null;
                }
                String limpo = texto.trim();
                try {
                    LocalDate data = LocalDate.parse(limpo, FORMATO_DATA);
                    definirTextoInvalido(datePicker, null);
                    return data;
                } catch (DateTimeParseException ex) {
                    definirTextoInvalido(datePicker, limpo);
                    return null;
                }
            }
        });

        datePicker.valueProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                definirTextoInvalido(datePicker, null);
            }
        });

        datePicker.getEditor().textProperty().addListener((obs, antigo, novo) -> {
            if (novo == null || novo.isBlank()) {
                definirTextoInvalido(datePicker, null);
            }
        });

        definirData(datePicker, datePicker.getValue());
    }

    public static void definirData(DatePicker datePicker, LocalDate data) {
        definirTextoInvalido(datePicker, null);
        datePicker.setValue(data);
        if (datePicker.getEditor() != null) {
            datePicker.getEditor().setText(data != null ? FORMATO_DATA.format(data) : "");
        }
    }

    /**
     * Faz o parse explícito do texto atualmente presente no editor do {@link DatePicker}.
     * Rejeita entradas não vazias fora do formato dd/MM/aaaa sem reutilizar data anterior em cache.
     */
    public static LocalDate obterDataValidada(DatePicker datePicker, String nomeCampo) {
        String textoEditor = datePicker.getEditor() != null ? datePicker.getEditor().getText() : null;

        if (textoEditor == null || textoEditor.isBlank()) {
            definirData(datePicker, null);
            return null;
        }

        String limpo = textoEditor.trim();
        try {
            LocalDate data = LocalDate.parse(limpo, FORMATO_DATA);
            definirData(datePicker, data);
            return data;
        } catch (DateTimeParseException ex) {
            definirTextoInvalido(datePicker, limpo);
            datePicker.setValue(null);
            if (datePicker.getEditor() != null) {
                datePicker.getEditor().setText(limpo);
            }
            throw new IllegalArgumentException(nomeCampo + " inválida. Use o formato dd/MM/aaaa.");
        }
    }

    private static String obterTextoInvalido(DatePicker datePicker) {
        Object valor = datePicker.getProperties().get(CHAVE_ESTADO);
        return valor instanceof String s ? s : null;
    }

    private static void definirTextoInvalido(DatePicker datePicker, String texto) {
        if (texto == null) {
            datePicker.getProperties().remove(CHAVE_ESTADO);
        } else {
            datePicker.getProperties().put(CHAVE_ESTADO, texto);
        }
    }
}

