package br.com.oficina.dao;

import br.com.oficina.model.Cliente;
import java.util.List;
import java.util.Optional;

public class ClienteDAO extends GenericDAO<Cliente, Long> {

    public ClienteDAO() {
        super(Cliente.class);
    }

    public List<Cliente> buscarPorNomeOuCpfCnpj(String filtro) {
        return executarConsulta(em -> {
            String termo = "%" + (filtro == null ? "" : filtro.trim().toLowerCase()) + "%";
            String jpql = """
                SELECT c FROM Cliente c
                WHERE LOWER(c.nome) LIKE :termo
                   OR LOWER(COALESCE(c.cpfCnpj, '')) LIKE :termo
                ORDER BY c.nome ASC
                """;
            return em.createQuery(jpql, Cliente.class)
                    .setParameter("termo", termo)
                    .getResultList();
        });
    }

    public Optional<Cliente> buscarPorCpfCnpj(String cpfCnpj) {
        if (cpfCnpj == null || cpfCnpj.isBlank()) {
            return Optional.empty();
        }
        return executarConsulta(em -> {
            String jpql = "SELECT c FROM Cliente c WHERE c.cpfCnpj = :cpfCnpj";
            List<Cliente> resultados = em.createQuery(jpql, Cliente.class)
                    .setParameter("cpfCnpj", cpfCnpj.trim())
                    .getResultList();
            return resultados.stream().findFirst();
        });
    }
}