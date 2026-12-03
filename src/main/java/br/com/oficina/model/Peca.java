package br.com.oficina.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("PECA")
public class Peca extends ItemCatalogado {

    private String codigoFabricante;

    private Integer quantidadeEstoque = 0;

    public Peca() {
    }

    public Peca(String descricao,
                BigDecimal valorUnitario,
                String codigoFabricante) {

        super(descricao, valorUnitario);

        setCodigoFabricante(codigoFabricante);
    }

    public Peca(String descricao,
                BigDecimal valorUnitario,
                String codigoFabricante,
                Integer quantidadeEstoque) {

        super(descricao, valorUnitario);

        setCodigoFabricante(codigoFabricante);
        setQuantidadeEstoque(quantidadeEstoque);
    }

    public String getCodigoFabricante() {
        return codigoFabricante;
    }

    public void setCodigoFabricante(String codigoFabricante) {
        this.codigoFabricante = codigoFabricante;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        if (quantidadeEstoque == null || quantidadeEstoque < 0) {
            throw new IllegalArgumentException(
                    "A quantidade em estoque não pode ser nula ou negativa."
            );
        }

        this.quantidadeEstoque = quantidadeEstoque;
    }

    @Override
    public String getTipoDescricao() {
        return "PEÇA";
    }

    @Override
    public BigDecimal calcularSubtotal(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        return getValorUnitario().multiply(
                BigDecimal.valueOf(quantidade)
        );
    }

    public void baixarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        if (qtd > quantidadeEstoque) {
            throw new IllegalArgumentException(
                    "Estoque insuficiente."
            );
        }

        this.quantidadeEstoque -= qtd;
    }
}