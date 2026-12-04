package br.com.oficina.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "itens_ordem_servico")
public class ItemOrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "os_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemCatalogado itemCatalogado;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(nullable = false)
    private BigDecimal valorUnitarioPraticado;

    public ItemOrdemServico() {
    }

    ItemOrdemServico(OrdemServico ordemServico,
                     ItemCatalogado itemCatalogado,
                     Integer quantidade) {

        if (ordemServico == null) {
            throw new IllegalArgumentException(
                    "A ordem de serviço é obrigatória."
            );
        }

        if (itemCatalogado == null) {
            throw new IllegalArgumentException(
                    "O item do catálogo é obrigatório."
            );
        }

        if (itemCatalogado.getValorUnitario() == null ||
                itemCatalogado.getValorUnitario()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "O item deve possuir um valor válido."
            );
        }

        this.ordemServico = ordemServico;
        this.itemCatalogado = itemCatalogado;

        setQuantidade(quantidade);

        this.valorUnitarioPraticado =
                itemCatalogado.getValorUnitario();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OrdemServico getOrdemServico() {
        return ordemServico;
    }

    public ItemCatalogado getItemCatalogado() {
        return itemCatalogado;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        if (ordemServico != null &&
                ordemServico.getStatus() != StatusOS.ORCAMENTO) {

            throw new IllegalStateException(
                    "Somente orçamentos podem ser alterados."
            );
        }

        this.quantidade = quantidade;
    }

    public BigDecimal getValorUnitarioPraticado() {
        return valorUnitarioPraticado;
    }

    public BigDecimal getSubtotal() {
        return valorUnitarioPraticado.multiply(
                BigDecimal.valueOf(quantidade)
        );
    }
}