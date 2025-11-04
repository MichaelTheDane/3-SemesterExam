package app.DAO;

import app.DTO.SkillDTO;
import app.entities.Skill;
import app.services.SkillMapperService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class SkillDAO {

    @PersistenceContext
    private EntityManager em;
    private final SkillMapperService mapper = new SkillMapperService();

    // === Mapper interactions ===
    public Skill toEntity(SkillDTO dto) {
        return mapper.toEntity(dto);
    }

    public SkillDTO toDTO(Skill skill) {
        return mapper.toDTO(skill);
    }

    // === CRUD operations ===
    public Skill save(Skill skill) {
        em.persist(skill);
        return skill;
    }

    public List<Skill> saveList(List<Skill> skills) {
        for (Skill s : skills) {
            em.persist(s);
        }
        return skills;
    }

    public Skill findById(int id) {
        return em.find(Skill.class, id);
    }

    public List<Skill> findAll() {
        TypedQuery<Skill> query = em.createQuery("SELECT s FROM Skill s", Skill.class);
        return query.getResultList();
    }

    public Skill update(Skill skill) {
        return em.merge(skill);
    }

    public void delete(int id) {
        Skill skill = em.find(Skill.class, id);
        if (skill != null) em.remove(skill);
    }

    public void deleteAll() {
        em.createQuery("DELETE FROM Skill").executeUpdate();
    }
}
