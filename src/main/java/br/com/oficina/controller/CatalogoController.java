package br.com.oficina.controller;

import br.com.oficina.dao.ItemCatalogadoDAO;
import br.com.oficina.model.ItemCatalogado;
import br.com.oficina.model.Peca;
import br.com.oficina.model.Servico;
import br.com.oficina.util.AlertaUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CatalogoController {

    @FXML private RadioButton rbPeca;
    @FXML private RadioButton rbServico;
    @FXML private ToggleGroup grupoTipo;

    @FXML private TextField txtDescricao;
    @FXML private TextField txtValorUnitario;
    @FXML private TextField txtCodigoFabricante;
    @FXML private TextField txtQuantidadeEstoque;
    @FXML private TextField txtTempoEstimado;
    @FXML private TextField txtGarantiaDias;

    @FXML private Label lblCodigoFabricante;
    @FXML private Label lblQuantidadeEstoque;
    @FXML private Label lblTempoEstimado;
    @FXML private Label lblGarantiaDias;

    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TextField txtBusca;

    @FXML private Button btnSalvar;
    @FXML private Button btnLimpar;
    @FXML private Button btnExcluir;

    @FXML private TableView<ItemCatalogado> tblItens;
    @FXML private TableColumn<ItemCatalogado, Long> colId;
    @FXML private TableColumn<ItemCatalogado, String> colTipo;
    @FXML private TableColumn<ItemCatalogado, String> colDescricao;
    @FXML private TableColumn<ItemCatalogado, String> colValor;
    @FXML private TableColumn<ItemCatalogado, String> colDetalhes;

    private final ItemCatalogadoDAO ItemCatalogadoDAO = new ItemCatalogadoDAO();
    private final ObservableList<ItemCatalogado> itensObs = FXCollections.observableArrayList();
    private final NumberFormat moedaBR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private ItemCatalogado itemSelecionado;

    @FXML
    public void initialize() {
        configurarAlternanciaTipo();
        configurarFiltroTipo();
        configurarTabela();
        configurarBusca();
        configurarSelecaoTabela();
        alternarCamposPorTipo(isModoPeca());
        buscarItens();
        atualizarEstadoBotoes();
    }

    private void configurarAlternanciaTipo() {
        if (grupoTipo != null) {
            grupoTipo.selectedToggleProperty().addListener((obs, antigo, novo) -> {
                if (itemSelecionado == null) {
                    alternarCamposPorTipo(isModoPeca());
                }
            });
        }
    }

    private void configurarFiltroTipo() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "PEÇA", "SERVIÇO"));
        cmbFiltroTipo.setValue("TODOS");
        cmbFiltroTipo.valueProperty().addListener((obs, antigo, novo) -> buscarItens());
    }

    private void configurarTabela() {
        colId.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoDescricao()));
        colDescricao.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescricao()));
        colValor.setCellValueFactory(cell -> {
            BigDecimal valor = cell.getValue().getValorUnitario();
            return new SimpleStringProperty(valor != null ? moedaBR.format(valor) : "");
        });
        colDetalhes.setCellValueFactory(cell -> new SimpleStringProperty(formatarDetalhes(cell.getValue())));

        tblItens.setItems(itensObs);
    }

    private void configurarBusca() {
        if (txtBusca != null) {
            txtBusca.textProperty().addListener((obs, antigo, novo) -> buscarItens());
        }
    }

    private void configurarSelecaoTabela() {
        tblItens.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) -> {
            if (selecionado != null) {
                preencherFormulario(selecionado);
            }
        });
    }

    private boolean isModoPeca() {
        return rbPeca == null || rbPeca.isSelected();
    }

    private void alternarCamposPorTipo(boolean peca) {
        setVisivel(lblCodigoFabricante, txtCodigoFabricante, peca);
        setVisivel(lblQuantidadeEstoque, txtQuantidadeEstoque, peca);

        setVisivel(lblTempoEstimado, txtTempoEstimado, !peca);
        setVisivel(lblGarantiaDias, txtGarantiaDias, !peca);
    }

    private void setVisivel(Label label, TextField campo, boolean visivel) {
        if (label != null) {
            label.setVisible(visivel);
            label.setManaged(visivel);
        }
        if (campo != null) {
            campo.setVisible(visivel);
            campo.setManaged(visivel);
        }
    }

    private void preencherFormulario(ItemCatalogado item) {
        itemSelecionado = item;
        txtDescricao.setText(item.getDescricao());
        txtValorUnitario.setText(item.getValorUnitario() != null ? item.getValorUnitario().toPlainString() : "");

        if (item instanceof Peca peca) {
            rbPeca.setSelected(true);
            alternarCamposPorTipo(true);
            txtCodigoFabricante.setText(peca.getCodigoFabricante() != null ? peca.getCodigoFabricante() : "");
            txtQuantidadeEstoque.setText(peca.getQuantidadeEstoque() != null ? String.valueOf(peca.getQuantidadeEstoque()) : "0");
            txtTempoEstimado.clear();
            txtGarantiaDias.clear();
        } else if (item instanceof Servico servico) {
            rbServico.setSelected(true);
            alternarCamposPorTipo(false);
            txtTempoEstimado.setText(servico.getTempoEstimadoHoras() != null ? String.valueOf(servico.getTempoEstimadoHoras()) : "");
            txtGarantiaDias.setText(servico.getGarantiaDias() != null ? String.valueOf(servico.getGarantiaDias()) : "90");
            txtCodigoFabricante.clear();
            txtQuantidadeEstoque.clear();
        }

        atualizarEstadoBotoes();
    }

    @FXML
    private void limparFormulario() {
        itemSelecionado = null;
        txtDescricao.clear();
        txtValorUnitario.clear();
        txtCodigoFabricante.clear();
        txtQuantidadeEstoque.clear();
        txtTempoEstimado.clear();
        txtGarantiaDias.clear();
        tblItens.getSelectionModel().clearSelection();
        rbPeca.setSelected(true);
        alternarCamposPorTipo(true);
        atualizarEstadoBotoes();
    }

    @FXML
    private void salvarItem() {
        try {
            String descricao = txtDescricao.getText() != null ? txtDescricao.getText().trim() : "";
            if (descricao.isEmpty()) {
                throw new IllegalArgumentException("A descrição do item é obrigatória.");
            }

            BigDecimal valorUnitario = parseValorPositivo(txtValorUnitario.getText());
            boolean peca = isModoPeca();

            ItemCatalogado alvo;
            if (peca) {
                Peca alvoPeca = (itemSelecionado instanceof Peca p) ? p : new Peca();
                alvoPeca.setCodigoFabricante(vazioParaNull(txtCodigoFabricante.getText()));
                alvoPeca.setQuantidadeEstoque(parseEstoque(txtQuantidadeEstoque.getText()));
                alvo = alvoPeca;
            } else {
                Servico alvoServico = (itemSelecionado instanceof Servico s) ? s : new Servico();
                alvoServico.setTempoEstimadoHoras(parseTempoOpcional(txtTempoEstimado.getText()));
                alvoServico.setGarantiaDias(parseGarantia(txtGarantiaDias.getText()));
                alvo = alvoServico;
            }

            alvo.setDescricao(descricao);
            alvo.setValorUnitario(valorUnitario);

            ItemCatalogadoDAO.salvar(alvo);
            AlertaUtil.exibirSucesso("Sucesso", "Item do catálogo salvo com sucesso.");
            limparFormulario();
            buscarItens();
        } catch (IllegalArgumentException e) {
            AlertaUtil.exibirAviso("Validação", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao salvar", "Não foi possível salvar o item: " + e.getMessage());
        }
    }

    @FXML
    private void excluirItem() {
        if (itemSelecionado == null) {
            AlertaUtil.exibirAviso("Atenção", "Selecione um item na tabela para excluir.");
            return;
        }

        if (itemSelecionado.getId() == null) {
            AlertaUtil.exibirAviso("Atenção", "O item selecionado não possui ID salvo no banco.");
            return;
        }

        boolean confirmado = AlertaUtil.confirmar(
                "Confirmar exclusão",
                "Deseja realmente excluir \"" + itemSelecionado.getDescricao() + "\"?"
        );
        if (!confirmado) {
            return;
        }

        try {
            ItemCatalogadoDAO.excluir(itemSelecionado.getId());
            AlertaUtil.exibirSucesso("Sucesso", "Item excluído com sucesso.");
            limparFormulario();
            buscarItens();
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao excluir", "Não foi possível excluir o item: " + e.getMessage());
        }
    }

    private void buscarItens() {
        String filtroTipo = cmbFiltroTipo != null && cmbFiltroTipo.getValue() != null
                ? cmbFiltroTipo.getValue()
                : "TODOS";
        String termo = txtBusca != null && txtBusca.getText() != null
                ? txtBusca.getText().trim().toLowerCase(Locale.ROOT)
                : "";

        List<ItemCatalogado> todos = ItemCatalogadoDAO.listarTodos();

        List<ItemCatalogado> filtrados = todos.stream()
                .filter(item -> {
                    if (!"TODOS".equals(filtroTipo) && !filtroTipo.equalsIgnoreCase(item.getTipoDescricao())) {
                        return false;
                    }
                    if (termo.isEmpty()) {
                        return true;
                    }
                    boolean bateDescricao = item.getDescricao() != null
                            && item.getDescricao().toLowerCase(Locale.ROOT).contains(termo);
                    boolean bateCodigo = (item instanceof Peca peca)
                            && peca.getCodigoFabricante() != null
                            && peca.getCodigoFabricante().toLowerCase(Locale.ROOT).contains(termo);
                    return bateDescricao || bateCodigo;
                })
                .toList();

        itensObs.setAll(filtrados);
    }

    private String formatarDetalhes(ItemCatalogado item) {
        if (item instanceof Peca peca) {
            String cod = peca.getCodigoFabricante() != null ? " | Cód: " + peca.getCodigoFabricante() : "";
            return "Estoque: " + peca.getQuantidadeEstoque() + cod;
        }
        if (item instanceof Servico servico) {
            String tempo = servico.getTempoEstimadoHoras() != null ? " | ~" + servico.getTempoEstimadoHoras() + "h" : "";
            return "Garantia: " + servico.getGarantiaDias() + " dias" + tempo;
        }
        return "";
    }

    private BigDecimal parseValorPositivo(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("O valor unitário é obrigatório.");
        }
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(",", "."));
            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("O valor unitário deve ser maior que zero.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um valor unitário numérico válido.");
        }
    }

    private int parseEstoque(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return 0;
        }
        try {
            int qtd = Integer.parseInt(texto.trim());
            if (qtd < 0) {
                throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa.");
            }
            return qtd;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("A quantidade em estoque deve ser um número inteiro válido.");
        }
    }

    private Double parseTempoOpcional(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            double horas = Double.parseDouble(texto.trim().replace(",", "."));
            if (horas <= 0) {
                throw new IllegalArgumentException("O tempo estimado deve ser maior que zero.");
            }
            return horas;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um tempo estimado numérico válido.");
        }
    }

    private int parseGarantia(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return 90;
        }
        try {
            int dias = Integer.parseInt(texto.trim());
            if (dias < 0) {
                throw new IllegalArgumentException("A garantia em dias não pode ser negativa.");
            }
            return dias;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("A garantia deve ser um número inteiro válido.");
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
            btnExcluir.setDisable(itemSelecionado == null);

        }
        if (rbPeca != null) rbPeca.setDisable(itemSelecionado != null);
        if (rbServico != null) rbServico.setDisable(itemSelecionado != null);

    }
}