package br.com.oficina.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JPAUtil {

    // O nome "oficinaPU" deve ser idêntico ao <persistence-unit name="..."> do persistence.xml
    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("oficinaPU");

    private JPAUtil() {
        // Impede que a classe utilitária seja instanciada
    }

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    public static void fechar() {
        if (EMF != null && EMF.isOpen()) {
            EMF.close();
        }
    }
}