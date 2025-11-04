package app.services;

import app.DTO.CandidateDTO;
import app.DTO.SkillDTO;
import app.entities.Candidate;
import app.entities.Skill;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CandidateMapperService {

    public CandidateDTO toDTO(Candidate candidate) {
        if (candidate == null) return null;

        Set<SkillDTO> skillDTOs = (candidate.getSkills() == null)
                ? Collections.emptySet()
                : candidate.getSkills().stream()
                .map(this::toSkillDTO)
                .collect(Collectors.toSet());

        return new CandidateDTO(
                candidate.getId(),
                candidate.getName(),
                candidate.getPhone(),
                candidate.getEducation(),
                skillDTOs
        );
    }

    public Candidate toEntity(CandidateDTO dto) {
        if (dto == null) return null;

        Set<Skill> skills = (dto.getSkills() == null)
                ? Collections.emptySet()
                : dto.getSkills().stream()
                .map(this::toSkillEntity)
                .collect(Collectors.toSet());

        return Candidate.builder()
                .id(dto.getId())
                .name(dto.getName())
                .phone(dto.getPhone())
                .education(dto.getEducation())
                .skills(skills)
                .build();
    }

    private SkillDTO toSkillDTO(Skill skill) {
        if (skill == null) return null;

        SkillDTO dto = new SkillDTO();
        dto.setId(skill.getId());
        dto.setName(skill.getName());
        dto.setDescription(skill.getDescription());
        dto.setCategory(skill.getCategory().name());
        dto.setSlug(skill.getSlug());

        // Enriched fields will be filled later by the enrichment service:
        dto.setPopularityScore(null);
        dto.setAverageSalary(null);
        dto.setUpdatedAt(null);

        return dto;
    }

    private Skill toSkillEntity(SkillDTO dto) {
        if (dto == null) return null;

        return Skill.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .slug(dto.getSlug())
                .category(Skill.Category.valueOf(dto.getCategory()))
                .build();
    }
}
