package br.com.oficina.dao;

import br.com.oficina.model.Veiculo;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class VeiculoDAO extends GenericDAO<Veiculo, Long> {

    public VeiculoDAO() {
        super(Veiculo.class);
    }

    public Optional<Veiculo> buscarPorPlacaExata(String placa) {
        if (placa == null || placa.isBlank()) {
            return Optional.empty();
        }
        String placaNormalizada = placa.trim().replace("-", "").toUpperCase(Locale.ROOT);
        return executarConsulta(em -> {
            String jpql = "SELECT v FROM Veiculo v WHERE v.placa = :placa";
            List<Veiculo> resultados = em.createQuery(jpql, Veiculo.class)
                    .setParameter("placa", placaNormalizada)
                    .getResultList();
            return resultados.stream().findFirst();
        });
    }

    public List<Veiculo> buscarPorPlacaOuCliente(String filtro) {
        return executarConsulta(em -> {
            String termo = "%" + (filtro == null ? "" : filtro.trim().toUpperCase(Locale.ROOT)) + "%";
            String jpql = """
                SELECT v FROM Veiculo v
                WHERE UPPER(v.placa) LIKE :termo
                   OR UPPER(v.cliente.nome) LIKE :termo
                ORDER BY v.placa ASC
                """;
            return em.createQuery(jpql, Veiculo.class)
                    .setParameter("termo", termo)
                    .getResultList();
        });
    }

    public List<Veiculo> listarPorCliente(Long clienteId) {
        return executarConsulta(em -> {
            String jpql = "SELECT v FROM Veiculo v WHERE v.cliente.id = :clienteId ORDER BY v.modelo ASC";
            return em.createQuery(jpql, Veiculo.class)
                    .setParameter("clienteId", clienteId)
                    .getResultList();
        });
    }
}