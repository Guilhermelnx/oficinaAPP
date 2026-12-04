package br.com.oficina.dao;

import br.com.oficina.model.ItemCatalogado;
import br.com.oficina.model.Peca;
import br.com.oficina.model.Servico;
import java.util.List;

public class ItemCatalogadoDAO extends GenericDAO<ItemCatalogado, Long> {

    public ItemCatalogadoDAO() {
        super(ItemCatalogado.class);
    }

    public List<ItemCatalogado> buscarPorDescricao(String filtro) {
        return executarConsulta(em -> {
            String termo = "%" + (filtro == null ? "" : filtro.trim().toLowerCase()) + "%";
            String jpql = "SELECT i FROM ItemCatalogo i WHERE LOWER(i.descricao) LIKE :termo ORDER BY i.descricao ASC";
            return em.createQuery(jpql, ItemCatalogado.class)
                    .setParameter("termo", termo)
                    .getResultList();
        });
    }

    public List<Peca> listarPecas() {
        return executarConsulta(em ->
                em.createQuery("SELECT p FROM Peca p ORDER BY p.descricao ASC", Peca.class).getResultList()
        );
    }

    public List<Servico> listarServicos() {
        return executarConsulta(em ->
                em.createQuery("SELECT s FROM Servico s ORDER BY s.descricao ASC", Servico.class).getResultList()
        );
    }
}