package br.com.oficina.controller;

import br.com.oficina.dao.ClienteDAO;
import br.com.oficina.dao.VeiculoDAO;
import br.com.oficina.model.Cliente;
import br.com.oficina.model.Veiculo;
import br.com.oficina.util.AlertaUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

public class VeiculoController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtPlaca;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAno;
    @FXML private TextField txtBusca;

    @FXML private Button btnSalvar;
    @FXML private Button btnLimpar;
    @FXML private Button btnExcluir;

    @FXML private TableView<Veiculo> tblVeiculos;
    @FXML private TableColumn<Veiculo, Long> colId;
    @FXML private TableColumn<Veiculo, String> colPlaca;
    @FXML private TableColumn<Veiculo, String> colMarca;
    @FXML private TableColumn<Veiculo, String> colModelo;
    @FXML private TableColumn<Veiculo, Integer> colAno;
    @FXML private TableColumn<Veiculo, String> colCliente;

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ObservableList<Veiculo> veiculosObs = FXCollections.observableArrayList();

    private Veiculo veiculoSelecionado;

    @FXML
    public void initialize() {
        cmbCliente.setOnShowing(e -> carregarClientes());
        configurarComboCliente();
        configurarTabela();
        configurarBusca();
        configurarSelecaoTabela();
        carregarClientes();
        buscarVeiculos("");
        atualizarEstadoBotoes();
    }

    private void configurarComboCliente() {
        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return cliente == null ? "" : cliente.getNome();
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        colPlaca.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPlaca()));
        colMarca.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMarca()));
        colModelo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getModelo()));
        colAno.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getAno()));
        colCliente.setCellValueFactory(cell -> {
            Cliente dono = cell.getValue().getCliente();
            return new SimpleStringProperty(dono != null ? dono.getNome() : "");
        });

        tblVeiculos.setItems(veiculosObs);
    }

    private void configurarBusca() {
        if (txtBusca != null) {
            txtBusca.textProperty().addListener((obs, antigo, novo) -> buscarVeiculos(novo));
        }
    }

    private void configurarSelecaoTabela() {
        tblVeiculos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) -> {
            if (selecionado != null) {
                preencherFormulario(selecionado);
            }
        });
    }

    private void carregarClientes() {
        List<Cliente> clientes = clienteDAO.listarTodos();
        cmbCliente.setItems(FXCollections.observableArrayList(clientes));
    }

    private void preencherFormulario(Veiculo veiculo) {
        veiculoSelecionado = veiculo;
        cmbCliente.setValue(veiculo.getCliente());
        txtPlaca.setText(veiculo.getPlaca());
        txtMarca.setText(veiculo.getMarca());
        txtModelo.setText(veiculo.getModelo());
        txtAno.setText(veiculo.getAno() != null ? String.valueOf(veiculo.getAno()) : "");
        atualizarEstadoBotoes();
    }

    @FXML
    private void limparFormulario() {
        veiculoSelecionado = null;
        cmbCliente.getSelectionModel().clearSelection();
        cmbCliente.setValue(null);
        txtPlaca.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAno.clear();
        tblVeiculos.getSelectionModel().clearSelection();
        atualizarEstadoBotoes();
    }

    @FXML
    private void salvarVeiculo() {
        try {
            Cliente cliente = cmbCliente.getValue();
            if (cliente == null) {
                throw new IllegalArgumentException("Selecione um cliente proprietário.");
            }

            String placaFormatada = normalizarPlaca(txtPlaca.getText());
            if (placaFormatada.isEmpty()) {
                throw new IllegalArgumentException("A placa do veículo é obrigatória.");
            }

            Integer ano = parseAnoOpcional(txtAno.getText());

            Veiculo alvo = (veiculoSelecionado != null) ? veiculoSelecionado : new Veiculo();
            alvo.setCliente(cliente);
            alvo.setPlaca(placaFormatada);
            alvo.setMarca(vazioParaNull(txtMarca.getText()));
            alvo.setModelo(vazioParaNull(txtModelo.getText()));
            alvo.setAno(ano);

            veiculoDAO.salvar(alvo);
            AlertaUtil.exibirSucesso("Sucesso", "Veículo salvo com sucesso.");
            limparFormulario();
            buscarVeiculos(txtBusca != null ? txtBusca.getText() : "");
        } catch (IllegalArgumentException e) {
            AlertaUtil.exibirAviso("Validação", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao salvar", "Não foi possível salvar o veículo: " + e.getMessage());
        }
    }

    @FXML
    private void excluirVeiculo() {
        if (veiculoSelecionado == null) {
            AlertaUtil.exibirAviso("Atenção", "Selecione um veículo na tabela para excluir.");
            return;
        }

        if (veiculoSelecionado.getId() == null) {
            AlertaUtil.exibirAviso("Atenção", "O veículo selecionado não possui ID salvo no banco.");
            return;
        }

        boolean confirmado = AlertaUtil.confirmar(
                "Confirmar exclusão",
                "Deseja realmente excluir o veículo de placa " + veiculoSelecionado.getPlaca() + "?"
        );
        if (!confirmado) {
            return;
        }

        try {
            veiculoDAO.excluir(veiculoSelecionado.getId());
            AlertaUtil.exibirSucesso("Sucesso", "Veículo excluído com sucesso.");
            limparFormulario();
            buscarVeiculos(txtBusca != null ? txtBusca.getText() : "");
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao excluir", "Não foi possível excluir o veículo: " + e.getMessage());
        }
    }

    private void buscarVeiculos(String filtro) {
        String termo = (filtro == null) ? "" : filtro.trim().toLowerCase(Locale.ROOT);
        List<Veiculo> todos = veiculoDAO.listarTodos();

        if (termo.isEmpty()) {
            veiculosObs.setAll(todos);
            return;
        }

        List<Veiculo> filtrados = todos.stream()
                .filter(v -> contem(v.getPlaca(), termo)
                        || contem(v.getMarca(), termo)
                        || contem(v.getModelo(), termo)
                        || (v.getCliente() != null && contem(v.getCliente().getNome(), termo)))
                .toList();

        veiculosObs.setAll(filtrados);
    }

    private boolean contem(String valor, String termo) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(termo);
    }

    private String normalizarPlaca(String placa) {
        if (placa == null) {
            return "";
        }
        return placa.trim().replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    private Integer parseAnoOpcional(String textoAno) {
        if (textoAno == null || textoAno.trim().isEmpty()) {
            return null;
        }
        try {
            int ano = Integer.parseInt(textoAno.trim());
            if (ano < 1900 || ano > 2100) {
                throw new IllegalArgumentException("Informe um ano válido entre 1900 e 2100.");
            }
            return ano;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo Ano deve conter apenas números.");
        }
    }

    private String vazioParaNull(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }

    private void atualizarEstadoBotoes() {
        if (btnExcluir != null) {
            btnExcluir.setDisable(veiculoSelecionado == null);
        }
    }
}