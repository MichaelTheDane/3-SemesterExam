package app.services;

import app.DTO.SkillDTO;
import app.entities.Skill;
import org.springframework.stereotype.Service;

@Service
public class SkillMapperService {

    // Entity -> DTO (used for API responses)
    public SkillDTO toDTO(Skill skill) {
        if (skill == null) return null;

        SkillDTO dto = new SkillDTO();
        dto.setId(skill.getId());
        dto.setName(skill.getName());
        dto.setDescription(skill.getDescription());
        dto.setCategory(skill.getCategory().name());
        dto.setSlug(skill.getSlug());

        // These are populated later by the enrichment service
        dto.setPopularityScore(null);
        dto.setAverageSalary(null);
        dto.setUpdatedAt(null);  // ZonedDateTime field in SkillDTO

        return dto;
    }

    // DTO -> Entity (used when creating/updating skills from requests)
    public Skill toEntity(SkillDTO dto) {
        if (dto == null) return null;

        return Skill.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .slug(dto.getSlug())
                .category(Skill.Category.valueOf(dto.getCategory()))
                // popularityScore, averageSalary, updatedAt are NOT persisted
                .build();
    }
}
