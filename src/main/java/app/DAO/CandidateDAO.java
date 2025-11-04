package app.DAO;

import app.DTO.CandidateDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.services.CandidateMapperService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
@Transactional
public class CandidateDAO {

    @PersistenceContext
    private EntityManager em;
    private final CandidateMapperService mapper = new CandidateMapperService();

    // === Mapper interactions ===
    public Candidate toEntity(CandidateDTO dto) {
        return mapper.toEntity(dto);
    }

    public CandidateDTO toDTO(Candidate candidate) {
        return mapper.toDTO(candidate);
    }

    // === CRUD operations ===
    public Candidate save(Candidate candidate) {
        em.persist(candidate);
        return candidate;
    }

    public List<Candidate> saveList(List<Candidate> candidates) {
        for (Candidate c : candidates) {
            em.persist(c);
        }
        return candidates;
    }

    public Candidate findById(int id) {
        return em.find(Candidate.class, id);
    }

    public List<Candidate> findAll() {
        TypedQuery<Candidate> query = em.createQuery("SELECT c FROM Candidate c", Candidate.class);
        return query.getResultList();
    }

    public Candidate update(Candidate candidate) {
        return em.merge(candidate);
    }

    public void delete(int id) {
        Candidate candidate = em.find(Candidate.class, id);
        if (candidate != null) em.remove(candidate);
    }

    public void deleteAll() {
        em.createQuery("DELETE FROM Candidate").executeUpdate();
    }

    // === Linking candidates and skills ===
    public void addSkillToCandidate(int candidateId, Skill skill) {
        Candidate candidate = em.find(Candidate.class, candidateId);
        if (candidate == null) throw new IllegalArgumentException("Candidate not found with ID " + candidateId);

        Skill managedSkill = em.contains(skill) ? skill : em.merge(skill);
        candidate.getSkills().add(managedSkill);
        em.merge(candidate);
    }

    public void removeSkillFromCandidate(int candidateId, Skill skill) {
        Candidate candidate = em.find(Candidate.class, candidateId);
        if (candidate == null) throw new IllegalArgumentException("Candidate not found with ID " + candidateId);

        candidate.getSkills().remove(skill);
        em.merge(candidate);
    }
    public List<Candidate> findBySkillCategory(String category) {
        // Defensive check in case the category is invalid
        try {
            Skill.Category enumCategory = Skill.Category.valueOf(category.toUpperCase());

            // Use JPQL to filter candidates with at least one skill in the category
            TypedQuery<Candidate> query = em.createQuery(
                    "SELECT DISTINCT c FROM Candidate c JOIN c.skills s WHERE s.category = :category",
                    Candidate.class
            );
            query.setParameter("category", enumCategory);

            return query.getResultList();

        } catch (IllegalArgumentException e) {
            // Invalid category name provided
            return List.of();
        }
    }
    @Transactional(readOnly = true)
    public List<Candidate> findAllWithSkills() {
        TypedQuery<Candidate> query = em.createQuery(
                "SELECT DISTINCT c FROM Candidate c LEFT JOIN FETCH c.skills",
                Candidate.class
        );
        return query.getResultList();
    }

}
