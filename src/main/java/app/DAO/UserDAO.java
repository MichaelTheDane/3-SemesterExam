package app.DAO;

import app.entities.AppUser;
import jakarta.persistence.EntityManager;

public class UserDAO {

    private final EntityManager em;

    public UserDAO(EntityManager em) {
        this.em = em;
    }

    public AppUser save(AppUser user) {
        em.getTransaction().begin();
        em.persist(user);
        em.getTransaction().commit();
        return user;
    }

    public AppUser findByUsername(String username) {
        try {
            return em.createQuery("SELECT u FROM AppUser u WHERE u.username = :username", AppUser.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
