package br.com.oficina.controller;

import br.com.oficina.util.AlertaUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class MainController {

    private static final String ESTILO_BOTAO_PADRAO =
            "-fx-background-color: #334155; -fx-text-fill: white; -fx-cursor: hand;";
    private static final String ESTILO_BOTAO_ATIVO =
            "-fx-background-color: #0284c7; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;";

    @FXML
    private StackPane areaConteudo;

    @FXML
    private Button btnClientes;

    @FXML
    private Button btnVeiculos;

    @FXML
    private Button btnCatalogo;

    @FXML
    private Button btnOrdens;

    private final Map<String, Parent> cacheTelas = new HashMap<>();

    @FXML
    public void initialize() {
        abrirClientes();
    }

    @FXML
    private void abrirClientes() {
        abrirTela("/fxml/cliente-view.fxml", "Clientes", btnClientes);
    }

    @FXML
    private void abrirVeiculos() {
        abrirTela("/fxml/veiculo-view.fxml", "Veículos", btnVeiculos);
    }

    @FXML
    private void abrirCatalogo() {
        abrirTela("/fxml/catalogo-view.fxml", "Peças & Serviços", btnCatalogo);
    }

    @FXML
    private void abrirOrdensServico() {
        abrirTela("/fxml/os-view.fxml", "Orçamentos / OS", btnOrdens);
    }

    private void abrirTela(String caminhoFxml, String nomeModulo, Button botaoAtivo) {
        Parent view = cacheTelas.get(caminhoFxml);
        if (view == null) {
            URL url = getClass().getResource(caminhoFxml);
            if (url == null) {
                AlertaUtil.exibirAviso(
                        "Módulo pendente",
                        "A tela de " + nomeModulo + " (" + caminhoFxml + ") ainda não foi adicionada."
                );
                return;
            }
            try {
                view = new FXMLLoader(url).load();
                cacheTelas.put(caminhoFxml, view);
            } catch (IOException e) {
                AlertaUtil.exibirErro(
                        "Erro ao abrir tela",
                        "Não foi possível carregar " + nomeModulo + ": " + e.getMessage()
                );
                return;
            }
        }

        areaConteudo.getChildren().setAll(view);
        atualizarEstiloBotoes(botaoAtivo);
    }

    private void atualizarEstiloBotoes(Button botaoAtivo) {
        Button[] botoes = {btnClientes, btnVeiculos, btnCatalogo, btnOrdens};
        for (Button botao : botoes) {
            if (botao != null) {
                botao.setStyle(botao == botaoAtivo ? ESTILO_BOTAO_ATIVO : ESTILO_BOTAO_PADRAO);
            }
        }
    }
}