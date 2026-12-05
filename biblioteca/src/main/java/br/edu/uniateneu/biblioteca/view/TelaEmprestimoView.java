package br.edu.uniateneu.biblioteca.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import br.edu.uniateneu.biblioteca.controller.BibliotecaController;
import br.edu.uniateneu.biblioteca.model.Emprestimo;
import br.edu.uniateneu.biblioteca.model.Livro;
import br.edu.uniateneu.biblioteca.model.Usuario;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class TelaEmprestimoView {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BibliotecaController controller;
    private final Usuario usuario;
    private final ListView<String> listaLivros = new ListView<>();
    private final ListView<String> listaEmprestimos = new ListView<>();
    private java.util.List<Livro> disponiveis;

    public TelaEmprestimoView(BibliotecaController controller, Usuario usuario) {
        this.controller = controller;
        this.usuario = usuario;
    }

    public VBox criarLayout() {
        DatePicker dpDevolucao = new DatePicker(LocalDate.now().plusDays(7));
        Button btnEmprestar = new Button("Registrar empréstimo");
        Label lblFeedback = new Label();
        listaLivros.setPrefHeight(120);
        listaEmprestimos.setPrefHeight(120);

        btnEmprestar.setOnAction(e -> {
            int indice = listaLivros.getSelectionModel().getSelectedIndex();
            Livro livro = indice < 0 ? null : disponiveis.get(indice);
            try {
                controller.emprestar(usuario, livro, dpDevolucao.getValue());
                atualizar();
                lblFeedback.setText("Empréstimo registrado!");
                lblFeedback.setTextFill(Color.GREEN);
            } catch (IllegalArgumentException ex) {
                lblFeedback.setText(ex.getMessage());
                lblFeedback.setTextFill(Color.RED);
            }
        });

        VBox root = new VBox(8,
                new Label("Usuário: " + usuario.getNome()),
                new Label("Livros disponíveis:"), listaLivros,
                new Label("Devolução prevista:"), dpDevolucao,
                btnEmprestar, lblFeedback,
                new Label("Empréstimos registrados:"), listaEmprestimos);
        root.setPadding(new Insets(20));
        atualizar();
        return root;
    }

    public void atualizar() {
        disponiveis = controller.getLivrosDisponiveis();
        listaLivros.getItems().setAll(disponiveis.stream().map(Livro::getTitulo).toList());
        listaEmprestimos.getItems().setAll(controller.getEmprestimos().stream().map(this::descrever).toList());
    }

    private String descrever(Emprestimo e) {
        return e.getItem().getTitulo() + " - " + e.getUsuario().getNome()
                + " - devolver até " + e.getDataPrevistaDevolucao().format(DATA);
    }
}
