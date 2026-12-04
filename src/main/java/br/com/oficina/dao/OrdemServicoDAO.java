package br.com.oficina.dao;

import br.com.oficina.model.OrdemServico;
import br.com.oficina.model.StatusOS;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrdemServicoDAO extends GenericDAO<OrdemServico, Long> {

    public OrdemServicoDAO() {
        super(OrdemServico.class);
    }

    // Consulta JPQL Obrigatória 1: Histórico de manutenção por placa ou nome do cliente
    public List<OrdemServico> buscarHistoricoPorPlacaOuCliente(String filtro) {
        return executarConsulta(em -> {
            String termo = "%" + (filtro == null ? "" : filtro.trim()) + "%";
            String jpql = """
                SELECT DISTINCT os FROM OrdemServico os
                LEFT JOIN FETCH os.itens
                WHERE UPPER(os.veiculo.placa) LIKE UPPER(:filtro)
                   OR LOWER(os.veiculo.cliente.nome) LIKE LOWER(:filtro)
                ORDER BY os.dataAbertura DESC
                """;
            return em.createQuery(jpql, OrdemServico.class)
                    .setParameter("filtro", termo)
                    .getResultList();
        });
    }

    // Consulta JPQL Obrigatória 2: Resumo agrupado por status e período
    public List<Object[]> gerarResumoFinanceiroPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return executarConsulta(em -> {
            String jpql = """
                SELECT os.status, COUNT(os), SUM(os.desconto)
                FROM OrdemServico os
                WHERE os.dataAbertura BETWEEN :inicio AND :fim
                GROUP BY os.status
                """;
            return em.createQuery(jpql, Object[].class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .getResultList();
        });
    }

    // Complemento com Java Stream API para calcular o faturamento líquido dos serviços finalizados
    public BigDecimal calcularFaturamentoLiquidoFinalizados(LocalDateTime inicio, LocalDateTime fim) {
        List<OrdemServico> finalizadas = executarConsulta(em -> {
            String jpql = """
                SELECT DISTINCT os FROM OrdemServico os
                LEFT JOIN FETCH os.itens
                WHERE os.status = :status
                  AND os.dataAbertura BETWEEN :inicio AND :fim
                """;
            return em.createQuery(jpql, OrdemServico.class)
                    .setParameter("status", StatusOS.FINALIZADO)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .getResultList();
        });

        return finalizadas.stream()
                .map(OrdemServico::calcularValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}