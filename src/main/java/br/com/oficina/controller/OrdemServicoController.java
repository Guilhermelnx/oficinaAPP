package br.com.oficina.controller;

import br.com.oficina.dao.ItemCatalogadoDAO;
import br.com.oficina.dao.OrdemServicoDAO;
import br.com.oficina.dao.VeiculoDAO;
import br.com.oficina.model.ItemCatalogado;
import br.com.oficina.model.ItemOrdemServico;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.model.Peca;
import br.com.oficina.model.StatusOS;
import br.com.oficina.model.Veiculo;
import br.com.oficina.util.AlertaUtil;
import br.com.oficina.util.ReciboUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class OrdemServicoController {

    @FXML private Label lblStatusAtual;
    @FXML private ComboBox<Veiculo> cmbVeiculo;
    @FXML private TextField txtObservacoes;

    @FXML private ComboBox<ItemCatalogado> cmbItemCatalogo;
    @FXML private TextField txtQuantidade;
    @FXML private Button btnAdicionarItem;
    @FXML private Button btnRemoverItem;

    @FXML private TableView<ItemOrdemServico> tblItensOS;
    @FXML private TableColumn<ItemOrdemServico, String> colItemTipo;
    @FXML private TableColumn<ItemOrdemServico, String> colItemDescricao;
    @FXML private TableColumn<ItemOrdemServico, Integer> colItemQtd;
    @FXML private TableColumn<ItemOrdemServico, String> colItemValorUnit;
    @FXML private TableColumn<ItemOrdemServico, String> colItemSubtotal;

    @FXML private TextField txtDesconto;
    @FXML private Button btnAplicarDesconto;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTotal;

    @FXML private Button btnSalvar;
    @FXML private Button btnAprovar;
    @FXML private Button btnFinalizar;
    @FXML private Button btnCancelar;
    @FXML private Button btnGerarRecibo;
    @FXML private Button btnExcluir;

    @FXML private TextField txtBusca;
    @FXML private Label lblFaturamentoTotal;
    @FXML private TableView<OrdemServico> tblOrdens;
    @FXML private TableColumn<OrdemServico, Long> colOsId;
    @FXML private TableColumn<OrdemServico, String> colOsData;
    @FXML private TableColumn<OrdemServico, String> colOsPlaca;
    @FXML private TableColumn<OrdemServico, String> colOsCliente;
    @FXML private TableColumn<OrdemServico, String> colOsStatus;
    @FXML private TableColumn<OrdemServico, String> colOsTotal;

    private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();
    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final ItemCatalogadoDAO itemCatalogadoDAO = new ItemCatalogadoDAO();

    private final ObservableList<ItemOrdemServico> itensObs = FXCollections.observableArrayList();
    private final ObservableList<OrdemServico> ordensObs = FXCollections.observableArrayList();

    private final NumberFormat moedaBR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private final DateTimeFormatter dataHoraFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private OrdemServico osAtual;

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabelaItens();
        configurarTabelaOrdens();
        configurarBusca();

        cmbVeiculo.setOnShowing(e -> carregarVeiculos());
        cmbItemCatalogo.setOnShowing(e -> carregarCatalogo());

        carregarVeiculos();
        carregarCatalogo();
        limparFormulario();
        carregarOrdens("");
    }

    private void configurarCombos() {
        cmbVeiculo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Veiculo v) {
                if (v == null) return "";
                String dono = (v.getCliente() != null) ? v.getCliente().getNome() : "Sem cliente";
                String modelo = (v.getModelo() != null) ? " - " + v.getModelo() : "";
                return v.getPlaca() + modelo + " (" + dono + ")";
            }

            @Override
            public Veiculo fromString(String s) {
                return null;
            }
        });

        cmbItemCatalogo.setConverter(new StringConverter<>() {
            @Override
            public String toString(ItemCatalogado item) {
                if (item == null) return "";
                String extra = (item instanceof Peca p) ? " [Est: " + p.getQuantidadeEstoque() + "]" : "";
                return "[" + item.getTipoDescricao() + "] " + item.getDescricao()
                        + " — " + moedaBR.format(item.getValorUnitario()) + extra;
            }

            @Override
            public ItemCatalogado fromString(String s) {
                return null;
            }
        });
    }

    private void configurarTabelaItens() {
        colItemTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemCatalogado().getTipoDescricao()));
        colItemDescricao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemCatalogado().getDescricao()));
        colItemQtd.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getQuantidade()));
        colItemValorUnit.setCellValueFactory(c -> new SimpleStringProperty(moedaBR.format(c.getValue().getValorUnitarioPraticado())));
        colItemSubtotal.setCellValueFactory(c -> new SimpleStringProperty(moedaBR.format(c.getValue().getSubtotal())));

        tblItensOS.setItems(itensObs);
        tblItensOS.getSelectionModel().selectedItemProperty().addListener((obs, ant, novo) -> {
            boolean podeEditar = osAtual != null && osAtual.getStatus() == StatusOS.ORCAMENTO;
            btnRemoverItem.setDisable(novo == null || !podeEditar);
        });
    }

    private void configurarTabelaOrdens() {
        colOsId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colOsData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDataAbertura() != null ? c.getValue().getDataAbertura().format(dataHoraFmt) : ""
        ));
        colOsPlaca.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getVeiculo() != null ? c.getValue().getVeiculo().getPlaca() : ""
        ));
        colOsCliente.setCellValueFactory(c -> new SimpleStringProperty(
                (c.getValue().getVeiculo() != null && c.getValue().getVeiculo().getCliente() != null)
                        ? c.getValue().getVeiculo().getCliente().getNome() : ""
        ));
        colOsStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getDescricao()));
        colOsTotal.setCellValueFactory(c -> new SimpleStringProperty(moedaBR.format(c.getValue().calcularValorTotal())));

        tblOrdens.setItems(ordensObs);
        tblOrdens.getSelectionModel().selectedItemProperty().addListener((obs, ant, selecionada) -> {
            if (selecionada != null) {
                carregarOrdemNoFormulario(selecionada);
            }
        });
    }

    private void configurarBusca() {
        txtBusca.textProperty().addListener((obs, ant, novo) -> carregarOrdens(novo));
    }

    private void carregarVeiculos() {
        Veiculo atual = cmbVeiculo.getValue();
        cmbVeiculo.setItems(FXCollections.observableArrayList(veiculoDAO.listarTodos()));
        if (atual != null) {
            cmbVeiculo.setValue(atual);
        }
    }

    private void carregarCatalogo() {
        cmbItemCatalogo.setItems(FXCollections.observableArrayList(itemCatalogadoDAO.listarTodos()));
    }

    private void carregarOrdens(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            ordensObs.setAll(ordemServicoDAO.listarTodasComItens());
        } else {
            ordensObs.setAll(ordemServicoDAO.buscarHistoricoPorPlacaOuCliente(filtro));
        }
        atualizarFaturamento();
    }

    private void carregarOrdemNoFormulario(OrdemServico os) {
        this.osAtual = os;
        cmbVeiculo.setValue(os.getVeiculo());
        txtObservacoes.setText(os.getObservacoesProblema() != null ? os.getObservacoesProblema() : "");
        txtDesconto.setText(os.getDesconto() != null ? os.getDesconto().toPlainString() : "0.00");
        atualizarResumoEEstado();
    }

    @FXML
    private void adicionarItem() {
        try {
            ItemCatalogado item = cmbItemCatalogo.getValue();
            if (item == null) {
                throw new IllegalArgumentException("Selecione uma peça ou serviço do catálogo.");
            }
            int qtd = parseQuantidade(txtQuantidade.getText());
            osAtual.adicionarItem(item, qtd);

            txtQuantidade.setText("1");
            cmbItemCatalogo.getSelectionModel().clearSelection();
            atualizarResumoEEstado();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertaUtil.exibirAviso("Atenção", e.getMessage());
        }
    }

    @FXML
    private void removerItem() {
        ItemOrdemServico selecionado = tblItensOS.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            return;
        }
        try {
            osAtual.removerItem(selecionado);
            atualizarResumoEEstado();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertaUtil.exibirAviso("Atenção", e.getMessage());
        }
    }

    @FXML
    private void aplicarDesconto() {
        try {
            BigDecimal desconto = parseDesconto(txtDesconto.getText());
            osAtual.setDesconto(desconto);
            atualizarResumoEEstado();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertaUtil.exibirAviso("Desconto inválido", e.getMessage());
        }
    }

    @FXML
    private void salvarOrdem() {
        try {
            Veiculo veiculo = cmbVeiculo.getValue();
            if (veiculo == null) {
                throw new IllegalArgumentException("Selecione o veículo da ordem de serviço.");
            }
            if (osAtual.getStatus() == StatusOS.ORCAMENTO) {
                if (osAtual.getVeiculo() == null || !osAtual.getVeiculo().getId().equals(veiculo.getId())) {
                    osAtual.setVeiculo(veiculo);
                }
                osAtual.setDesconto(parseDesconto(txtDesconto.getText()));
            }
            osAtual.setObservacoesProblema(vazioParaNull(txtObservacoes.getText()));

            osAtual = ordemServicoDAO.salvar(osAtual);
            AlertaUtil.exibirSucesso("Sucesso", "Ordem de serviço #" + osAtual.getId() + " salva com sucesso.");
            carregarOrdens(txtBusca.getText());
            atualizarResumoEEstado();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertaUtil.exibirAviso("Validação", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao salvar", "Não foi possível salvar a OS: " + e.getMessage());
        }
    }

    @FXML
    private void aprovarOrdem() {
        try {
            if (osAtual.getId() == null) {
                salvarOrdem();
                if (osAtual.getId() == null) return;
            }
            osAtual.aprovarOrcamento();
            osAtual = ordemServicoDAO.salvar(osAtual);
            AlertaUtil.exibirSucesso("Aprovada", "Orçamento aprovado e colocado em execução.");
            carregarOrdens(txtBusca.getText());
            atualizarResumoEEstado();
        } catch (IllegalStateException e) {
            AlertaUtil.exibirAviso("Transição inválida", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro", "Falha ao aprovar OS: " + e.getMessage());
        }
    }

    @FXML
    private void finalizarOrdem() {
        try {
            osAtual.finalizarServico();
            osAtual = ordemServicoDAO.salvarFinalizacao(osAtual);
            carregarCatalogo();
            AlertaUtil.exibirSucesso("Finalizada", "OS finalizada e estoque das peças atualizado.");
            carregarOrdens(txtBusca.getText());
            atualizarResumoEEstado();
        } catch (IllegalStateException e) {
            AlertaUtil.exibirAviso("Não foi possível finalizar", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro", "Falha ao finalizar OS: " + e.getMessage());
        }
    }

    @FXML
    private void cancelarOrdem() {
        boolean confirmado = AlertaUtil.confirmar(
                "Cancelar Ordem de Serviço",
                "Deseja realmente cancelar esta ordem de serviço?"
        );
        if (!confirmado) return;

        try {
            osAtual.cancelarServico();
            osAtual = ordemServicoDAO.salvar(osAtual);
            AlertaUtil.exibirSucesso("Cancelada", "Ordem de serviço cancelada.");
            carregarOrdens(txtBusca.getText());
            atualizarResumoEEstado();
        } catch (IllegalStateException e) {
            AlertaUtil.exibirAviso("Atenção", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro", "Falha ao cancelar OS: " + e.getMessage());
        }
    }

    @FXML
    private void gerarRecibo() {
        if (osAtual == null || osAtual.getId() == null) {
            AlertaUtil.exibirAviso("Atenção", "Salve a ordem de serviço antes de gerar o comprovante.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Salvar Comprovante da Ordem de Serviço");
        String prefixo = (osAtual.getStatus() == StatusOS.FINALIZADO) ? "recibo_os_" : "orcamento_os_";
        chooser.setInitialFileName(prefixo + osAtual.getId() + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo de Texto (*.txt)", "*.txt"));

        File arquivo = chooser.showSaveDialog(tblOrdens.getScene().getWindow());
        if (arquivo == null) {
            return;
        }

        try {
            ReciboUtil.exportarParaArquivo(osAtual, arquivo.toPath());
            AlertaUtil.exibirSucesso("Comprovante gerado", "Arquivo salvo em:\n" + arquivo.getAbsolutePath());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao exportar", "Não foi possível salvar o arquivo: " + e.getMessage());
        }
    }

    @FXML
    private void excluirOrdem() {
        if (osAtual == null || osAtual.getId() == null) {
            return;
        }
        boolean confirmado = AlertaUtil.confirmar(
                "Excluir OS",
                "Deseja excluir permanentemente a OS #" + osAtual.getId() + "?"
        );
        if (!confirmado) return;

        try {
            ordemServicoDAO.excluir(osAtual.getId());
            AlertaUtil.exibirSucesso("Excluída", "Ordem de serviço removida.");
            limparFormulario();
            carregarOrdens(txtBusca.getText());
        } catch (Exception e) {
            AlertaUtil.exibirErro("Erro ao excluir", "Não foi possível excluir a OS: " + e.getMessage());
        }
    }

    @FXML
    private void limparFormulario() {
        osAtual = new OrdemServico();
        cmbVeiculo.getSelectionModel().clearSelection();
        cmbVeiculo.setValue(null);
        cmbItemCatalogo.getSelectionModel().clearSelection();
        txtObservacoes.clear();
        txtQuantidade.setText("1");
        txtDesconto.setText("0.00");
        tblOrdens.getSelectionModel().clearSelection();
        atualizarResumoEEstado();
    }

    private void atualizarResumoEEstado() {
        itensObs.setAll(osAtual.getItens());
        lblSubtotal.setText(moedaBR.format(osAtual.calcularSubtotal()));
        lblTotal.setText(moedaBR.format(osAtual.calcularValorTotal()));

        StatusOS status = osAtual.getStatus();
        boolean persistida = osAtual.getId() != null;
        boolean ehOrcamento = status == StatusOS.ORCAMENTO;
        boolean emExecucao = status == StatusOS.EM_EXECUCAO;

        lblStatusAtual.setText((persistida ? "OS #" + osAtual.getId() + " — " : "") + status.getDescricao().toUpperCase(Locale.ROOT));

        cmbVeiculo.setDisable(!ehOrcamento);
        cmbItemCatalogo.setDisable(!ehOrcamento);
        txtQuantidade.setDisable(!ehOrcamento);
        btnAdicionarItem.setDisable(!ehOrcamento);
        btnRemoverItem.setDisable(!ehOrcamento || tblItensOS.getSelectionModel().getSelectedItem() == null);
        txtDesconto.setDisable(!ehOrcamento);
        btnAplicarDesconto.setDisable(!ehOrcamento);

        btnSalvar.setDisable(status == StatusOS.FINALIZADO || status == StatusOS.CANCELADO);
        btnAprovar.setDisable(!ehOrcamento || osAtual.getItens().isEmpty());
        btnFinalizar.setDisable(!emExecucao);
        btnCancelar.setDisable(!persistida || status == StatusOS.FINALIZADO || status == StatusOS.CANCELADO);
        if (btnGerarRecibo != null) {
            btnGerarRecibo.setDisable(!persistida || osAtual.getItens().isEmpty());
        }
        btnExcluir.setDisable(!persistida);
    }

    private void atualizarFaturamento() {
        if (lblFaturamentoTotal != null) {
            BigDecimal faturamento = ordemServicoDAO.listarTodasComItens().stream()
                    .filter(os -> os.getStatus() == StatusOS.FINALIZADO)
                    .map(OrdemServico::calcularValorTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            lblFaturamentoTotal.setText(moedaBR.format(faturamento));
        }
    }

    private int parseQuantidade(String texto) {
        try {
            int qtd = Integer.parseInt(texto.trim());
            if (qtd <= 0) throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
            return qtd;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe uma quantidade inteira válida.");
        }
    }

    private BigDecimal parseDesconto(String texto) {
        if (texto == null || texto.isBlank()) return BigDecimal.ZERO;
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(",", "."));
            if (valor.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("O desconto não pode ser negativo.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um valor numérico válido para o desconto.");
        }
    }

    private String vazioParaNull(String valor) {
        if (valor == null) return null;
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }
}