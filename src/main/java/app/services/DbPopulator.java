package app.services;

import app.DAO.CandidateDAO;
import app.DAO.SkillDAO;
import app.entities.AppUser;
import app.entities.Candidate;
import app.entities.Skill;
import app.entities.AppUser.Role;
import app.repositories.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class DbPopulator {

    private final CandidateDAO candidateDAO;
    private final SkillDAO skillDAO;
    private final Populator populator;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DbPopulator(CandidateDAO candidateDAO,
                       SkillDAO skillDAO,
                       Populator populator,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.candidateDAO = candidateDAO;
        this.skillDAO = skillDAO;
        this.populator = populator;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        seedUsers();
        seedCandidatesAndSkills();
    }

    public void populate() {
        // 1) Generate skills
        List<Skill> skills = populator.generateSkills();

        // 2) Persist skills (these now get IDs)
        skillDAO.saveList(skills);

        // 3) Generate candidates using the SAME skill objects
        List<Candidate> candidates = populator.generateCandidates(10, skills);

        // 4) Persist candidates
        candidateDAO.saveList(candidates);

        System.out.println("✅ DB populated with " + skills.size() + " skills and " + candidates.size() + " candidates");
    }

    public void clearDb() {
        candidateDAO.deleteAll();
        skillDAO.deleteAll();
        System.out.println("✅ Candidates and skills cleared from DB");
    }

    private void seedUsers() {
        if (userRepository.findByUsername("admin").isEmpty()) {
            AppUser admin = AppUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(AppUser.Role.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("✅ Created default ADMIN user: admin / admin123");
        }

        if (userRepository.findByUsername("user").isEmpty()) {
            AppUser user = AppUser.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .role(AppUser.Role.USER)
                    .build();
            userRepository.save(user);
            System.out.println("✅ Created default USER: user / user123");
        }
    }

    private void seedCandidatesAndSkills() {
        if (candidateDAO.findAll().isEmpty()) {
            populate();
        } else {
            System.out.println("ℹ️ Candidates already present in DB, skipping auto-populate");
        }
    }
}
