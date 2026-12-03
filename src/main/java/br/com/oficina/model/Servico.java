package br.com.oficina.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("SERVICO")
public class Servico extends ItemCatalogado {

    private Double tempoEstimadoHoras;

    private Integer garantiaDias = 90;

    public Servico() {
    }

    public Servico(String descricao,
                   BigDecimal valorUnitario,
                   Double tempoEstimadoHoras) {

        super(descricao, valorUnitario);

        setTempoEstimadoHoras(tempoEstimadoHoras);
    }

    public Servico(String descricao,
                   BigDecimal valorUnitario,
                   Double tempoEstimadoHoras,
                   Integer garantiaDias) {

        super(descricao, valorUnitario);

        setTempoEstimadoHoras(tempoEstimadoHoras);
        setGarantiaDias(garantiaDias);
    }

    public Double getTempoEstimadoHoras() {
        return tempoEstimadoHoras;
    }

    public void setTempoEstimadoHoras(Double tempoEstimadoHoras) {
        if (tempoEstimadoHoras != null &&
                (!Double.isFinite(tempoEstimadoHoras) ||
                        tempoEstimadoHoras < 0)) {

            throw new IllegalArgumentException(
                    "O tempo estimado deve ser válido e não negativo."
            );
        }

        this.tempoEstimadoHoras = tempoEstimadoHoras;
    }

    public Integer getGarantiaDias() {
        return garantiaDias;
    }

    public void setGarantiaDias(Integer garantiaDias) {
        if (garantiaDias == null || garantiaDias < 0) {
            throw new IllegalArgumentException(
                    "A garantia deve ser válida e não negativa."
            );
        }

        this.garantiaDias = garantiaDias;
    }

    @Override
    public String getTipoDescricao() {
        return "SERVIÇO";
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
}