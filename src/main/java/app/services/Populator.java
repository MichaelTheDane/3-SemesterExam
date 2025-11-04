package app.services;

import app.entities.Candidate;
import app.entities.Skill;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class Populator {

    private static final Random RANDOM = new Random();

    // === Predefined lists ===
    private static final List<String> NAMES = List.of(
            "Arannis Liadon",
            "Thorin Oakenshield",
            "Lyra Moonshadow",
            "Kael Stormborn",
            "Mira Ravensong",
            "Dorian Blackthorn",
            "Elandra Whisperwind",
            "Finn Copperfield",
            "Seraphine Vale",
            "Garrick Thorne"
    );

    private static final List<String> EDUCATIONS = List.of(
            "B.Sc. Computer Science",
            "M.Sc. Software Engineering",
            "B.Sc. Information Systems",
            "B.Sc. Data Science",
            "M.Sc. Computer Engineering"
    );

    // === Create skills ONCE and reuse the same instances ===
    public List<Skill> generateSkills() {
        List<Skill> skills = new ArrayList<>();

        skills.add(Skill.builder()
                .name("Java")
                .slug("java")
                .description("Object-oriented programming language")
                .category(Skill.Category.PROG_LANG)
                .build());

        skills.add(Skill.builder()
                .name("Python")
                .slug("python")
                .description("High-level scripting and data language")
                .category(Skill.Category.PROG_LANG)
                .build());

        skills.add(Skill.builder()
                .name("SQL")
                .slug("sql")
                .description("Database querying language")
                .category(Skill.Category.DB)
                .build());

        skills.add(Skill.builder()
                .name("Docker")
                .slug("docker")
                .description("Containerization and DevOps tool")
                .category(Skill.Category.DEVOPS)
                .build());

        skills.add(Skill.builder()
                .name("React")
                .slug("React")
                .description("Frontend JavaScript framework")
                .category(Skill.Category.FRONTEND)
                .build());

        skills.add(Skill.builder()
                .name("JUnit")
                .slug("JUnit")
                .description("Unit testing framework for Java")
                .category(Skill.Category.TESTING)
                .build());

        skills.add(Skill.builder()
                .name("TensorFlow")
                .slug("tensorflow")
                .description("Machine learning library")
                .category(Skill.Category.DATA)
                .build());

        skills.add(Skill.builder()
                .name("Spring Boot")
                .slug("springboot")
                .description("Java backend framework")
                .category(Skill.Category.FRAMEWORK)
                .build());

        return skills;
    }

    // === Use the SAME Skill instances for candidates ===
    public Candidate generateCandidate(List<Skill> skillPool) {
        String name = getRandomElement(NAMES);
        String phone = generatePhone();
        String education = getRandomElement(EDUCATIONS);

        // each candidate gets 2–4 random skills from the *existing* list
        Set<Skill> randomSkills = RANDOM.ints(0, skillPool.size())
                .distinct()
                .limit(2 + RANDOM.nextInt(3))
                .mapToObj(skillPool::get)
                .collect(Collectors.toSet());

        return Candidate.builder()
                .name(name)
                .phone(phone)
                .education(education)
                .skills(randomSkills)
                .build();
    }

    public List<Candidate> generateCandidates(int num, List<Skill> skillPool) {
        List<Candidate> candidates = new ArrayList<>();
        for (int i = 0; i < num; i++) {
            candidates.add(generateCandidate(skillPool));
        }
        return candidates;
    }

    // === Helpers ===
    private static String getRandomElement(List<String> list) {
        return list.get(RANDOM.nextInt(list.size()));
    }

    private static String generatePhone() {
        return "2" + RANDOM.ints(8, 0, 10)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining());
    }
}
