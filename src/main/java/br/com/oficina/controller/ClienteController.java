package br.com.oficina.controller;

import br.com.oficina.dao.ClienteDAO;
import br.com.oficina.model.Cliente;
import br.com.oficina.util.AlertaUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClienteController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtTelefone;

    @FXML
    private TextField txtCpfCnpj;

    @FXML
    private TextField txtBusca;

    @FXML
    private Button btnExcluir;

    @FXML
    private TableView<Cliente> tabelaClientes;

    @FXML
    private TableColumn<Cliente, Long> colId;

    @FXML
    private TableColumn<Cliente, String> colNome;

    @FXML
    private TableColumn<Cliente, String> colTelefone;

    @FXML
    private TableColumn<Cliente, String> colCpfCnpj;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ObservableList<Cliente> clientesObs = FXCollections.observableArrayList();
    private Cliente clienteSelecionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(dados -> new SimpleObjectProperty<>(dados.getValue().getId()));
        colNome.setCellValueFactory(dados -> new SimpleStringProperty(dados.getValue().getNome()));
        colTelefone.setCellValueFactory(dados -> new SimpleStringProperty(dados.getValue().getTelefone()));
        colCpfCnpj.setCellValueFactory(dados -> new SimpleStringProperty(dados.getValue().getCpfCnpj()));

        tabelaClientes.setItems(clientesObs);

        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                preencherFormulario(novo);
            }
        });

        txtBusca.textProperty().addListener((obs, valorAntigo, novoValor) -> buscarClientes(novoValor));

        carregarTodosClientes();
    }

    @FXML
    private void salvarCliente() {
        try {
            Cliente alvo = (clienteSelecionado != null) ? clienteSelecionado : new Cliente();
            alvo.setNome(txtNome.getText());
            alvo.setTelefone(vazioParaNull(txtTelefone.getText()));
            alvo.setCpfCnpj(vazioParaNull(txtCpfCnpj.getText()));

            clienteDAO.salvar(alvo);
            AlertaUtil.exibirSucesso("Sucesso", "Cliente salvo com sucesso.");
            limparFormulario();
            buscarClientes(txtBusca.getText());
        } catch (IllegalArgumentException e) {
            AlertaUtil.exibirAviso("Validação", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao salvar", "Não foi possível salvar o cliente: " + e.getMessage());
        }
    }

    @FXML
    private void excluirCliente() {
        if (clienteSelecionado == null || clienteSelecionado.getId() == null) {
            AlertaUtil.exibirAviso("Atenção", "Selecione um cliente na tabela para excluir.");
            return;
        }

        boolean confirmado = AlertaUtil.confirmar(
                "Confirmar exclusão",
                "Deseja realmente excluir o cliente \"" + clienteSelecionado.getNome() + "\"?"
        );
        if (!confirmado) {
            return;
        }

        try {
            clienteDAO.excluir(clienteSelecionado.getId());
            AlertaUtil.exibirSucesso("Excluído", "Cliente removido com sucesso.");
            limparFormulario();
            buscarClientes(txtBusca.getText());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao excluir", "Não foi possível excluir o cliente: " + e.getMessage());
        }
    }

    @FXML
    private void limparFormulario() {
        clienteSelecionado = null;
        txtNome.clear();
        txtTelefone.clear();
        txtCpfCnpj.clear();
        btnExcluir.setDisable(true);
        tabelaClientes.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }

    private void preencherFormulario(Cliente cliente) {
        clienteSelecionado = cliente;
        txtNome.setText(cliente.getNome());
        txtTelefone.setText(cliente.getTelefone());
        txtCpfCnpj.setText(cliente.getCpfCnpj());
        btnExcluir.setDisable(false);
    }

    private void carregarTodosClientes() {
        clientesObs.setAll(clienteDAO.listarTodos());
    }

    private void buscarClientes(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            carregarTodosClientes();
            return;
        }
        clientesObs.setAll(clienteDAO.buscarPorNomeOuCpfCnpj(filtro));
    }

    private String vazioParaNull(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }
}