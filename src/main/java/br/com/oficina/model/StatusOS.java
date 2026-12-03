package br.com.oficina.model;

public enum StatusOS {

    ORCAMENTO("Orçamento"),
    EM_EXECUCAO("Em execução"),
    FINALIZADO("Finalizado"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusOS(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}