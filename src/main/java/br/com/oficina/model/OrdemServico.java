package br.com.oficina.model;

import jakarta.persistence.*;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "ordens_servico")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dataAbertura = LocalDateTime.now();

    private LocalDateTime dataFinalizacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOS status = StatusOS.ORCAMENTO;

    private String observacoesProblema;

    @Column(nullable = false)
    private BigDecimal desconto = BigDecimal.ZERO;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @OneToMany(
            mappedBy = "ordemServico",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ItemOrdemServico> itens = new ArrayList<>();

    public OrdemServico() {
    }

    public OrdemServico(Veiculo veiculo,
                        String observacoesProblema) {

        setVeiculo(veiculo);
        setObservacoesProblema(observacoesProblema);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public LocalDateTime getDataFinalizacao() {
        return dataFinalizacao;
    }

    public StatusOS getStatus() {
        return status;
    }

    public String getObservacoesProblema() {
        return observacoesProblema;
    }

    public void setObservacoesProblema(String observacoesProblema) {
        this.observacoesProblema = observacoesProblema;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        validarEdicao();

        if (desconto == null ||
                desconto.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "O desconto não pode ser nulo ou negativo."
            );
        }

        if (desconto.compareTo(calcularSubtotal()) > 0) {
            throw new IllegalArgumentException(
                    "O desconto não pode superar o subtotal."
            );
        }

        this.desconto = desconto;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        validarEdicao();

        if (veiculo == null) {
            throw new IllegalArgumentException(
                    "O veículo é obrigatório."
            );
        }

        if (this.veiculo != null &&
                this.veiculo != veiculo) {

            this.veiculo.getOrdensServico().remove(this);
        }

        this.veiculo = veiculo;

        if (!veiculo.getOrdensServico().contains(this)) {
            veiculo.getOrdensServico().add(this);
        }
    }

    public List<ItemOrdemServico> getItens() {
        return Collections.unmodifiableList(itens);
    }

    private void validarEdicao() {
        if (status != StatusOS.ORCAMENTO) {
            throw new IllegalStateException(
                    "Somente orçamentos podem ser alterados."
            );
        }
    }

    public void adicionarItem(ItemCatalogado item, int quantidade) {
        validarEdicao();

        ItemOrdemServico novoItem = new ItemOrdemServico(
                this,
                item,
                quantidade
        );

        itens.add(novoItem);
    }

    public void removerItem(ItemOrdemServico item) {
        validarEdicao();

        if (!itens.contains(item)) {
            throw new IllegalArgumentException(
                    "O item não pertence a esta ordem."
            );
        }

        BigDecimal novoSubtotal = calcularSubtotal()
                .subtract(item.getSubtotal());

        if (desconto.compareTo(novoSubtotal) > 0) {
            throw new IllegalStateException(
                    "Reduza o desconto antes de remover o item."
            );
        }

        itens.remove(item);
    }

    public BigDecimal calcularSubtotal() {
        return itens.stream()
                .map(ItemOrdemServico::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularValorTotal() {
        return calcularSubtotal().subtract(desconto);
    }

    public void aprovarOrcamento() {
        if (status != StatusOS.ORCAMENTO) {
            throw new IllegalStateException(
                    "Somente orçamentos podem ser aprovados."
            );
        }

        if (veiculo == null || itens.isEmpty()) {
            throw new IllegalStateException(
                    "Informe o veículo e adicione pelo menos um item."
            );
        }

        if (calcularValorTotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "O desconto não pode superar o subtotal."
            );
        }

        this.status = StatusOS.EM_EXECUCAO;
    }

    public void finalizarServico() {
        if (status != StatusOS.EM_EXECUCAO) {
            throw new IllegalStateException(
                    "A ordem de serviço precisa estar em execução."
            );
        }

        Map<Peca, Integer> pecasUtilizadas = new HashMap<>();

        for (ItemOrdemServico item : itens) {

            ItemCatalogado itemCatalogado = Hibernate.unproxy(
                    item.getItemCatalogado(),
                    ItemCatalogado.class
            );

            if (itemCatalogado instanceof Peca peca) {
                pecasUtilizadas.merge(
                        peca,
                        item.getQuantidade(),
                        Integer::sum
                );
            }
        }

        // Validação do estoque antes de realizar as baixas.
        for (Map.Entry<Peca, Integer> entrada :
                pecasUtilizadas.entrySet()) {

            Peca peca = entrada.getKey();
            int quantidade = entrada.getValue();

            if (peca.getQuantidadeEstoque() < quantidade) {
                throw new IllegalStateException(
                        "Estoque insuficiente para: " +
                                peca.getDescricao()
                );
            }
        }

        // Baixa das peças utilizadas.
        for (Map.Entry<Peca, Integer> entrada :
                pecasUtilizadas.entrySet()) {

            entrada.getKey().baixarEstoque(
                    entrada.getValue()
            );
        }

        this.dataFinalizacao = LocalDateTime.now();
        this.status = StatusOS.FINALIZADO;
    }

    public void cancelarServico() {
        if (status == StatusOS.FINALIZADO ||
                status == StatusOS.CANCELADO) {

            throw new IllegalStateException(
                    "Esta ordem não pode ser cancelada."
            );
        }

        this.status = StatusOS.CANCELADO;
    }
}