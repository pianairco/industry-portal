package ir.piana.business.portal.data.repository;


import ir.piana.business.portal.data.entity.OauthClient;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class OauthClientRepository {
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void save(OauthClient client) {
        entityManager.persist(client);
    }

    public OauthClient findByClientId(String clientId) {
        try {
            return entityManager.createQuery(
                            "SELECT c FROM OauthClient c WHERE c.clientId = :clientId",
                            OauthClient.class)
                    .setParameter("clientId", clientId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Transactional
    public OauthClient update(OauthClient client) {
        return entityManager.merge(client);
    }

    @Transactional
    public void delete(OauthClient client) {
        if (!entityManager.contains(client)) {
            client = entityManager.merge(client);
        }
        entityManager.remove(client);
    }
}
