package app.services;

import app.DTO.CandidateDTO;
import app.DTO.SkillDTO;
import app.entities.Candidate;
import app.external.SkillStatsClient;
import app.external.SkillStatsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CandidateEnrichmentService {

    private final CandidateMapperService candidateMapperService;
    private final SkillStatsClient skillStatsClient;

    @Autowired
    public CandidateEnrichmentService(CandidateMapperService candidateMapperService,
                                      SkillStatsClient skillStatsClient) {
        this.candidateMapperService = candidateMapperService;
        this.skillStatsClient = skillStatsClient;
    }

    /**
     * Enriches a single Candidate with external market data for each skill.
     * - Calls external API once with all slugs.
     * - If candidate has no skills → skills list is empty.
     * - If a skill has no stats in external API → its enrichment fields remain null.
     */
    public CandidateDTO enrichWithMarketData(Candidate candidate) {
        // 1) Basic mapping
        CandidateDTO dto = candidateMapperService.toDTO(candidate);

        if (dto.getSkills() == null || dto.getSkills().isEmpty()) {
            // Acceptance: If candidate has no skills, enrichment returns empty list
            dto.setSkills(Collections.emptySet());
            return dto;
        }

        // 2) Collect slugs
        Set<String> slugs = dto.getSkills().stream()
                .map(SkillDTO::getSlug)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.toSet());

        if (slugs.isEmpty()) {
            // No usable slugs => no enrichment possible
            return dto;
        }

        // 3) Call external API once with all slugs
        Map<String, SkillStatsDTO> statsBySlug = skillStatsClient.fetchStatsForSlugs(slugs);

        // 4) Enrich skills
        dto.getSkills().forEach(skillDTO -> {
            SkillStatsDTO stats = statsBySlug.get(skillDTO.getSlug());
            if (stats != null) {
                skillDTO.setPopularityScore(stats.getPopularityScore());
                skillDTO.setAverageSalary(stats.getAverageSalary());
                skillDTO.setUpdatedAt(stats.getUpdatedAt());
            }
            // If unknown skill (no stats), we leave enrichment fields as null – per acceptance criteria
        });

        return dto;
    }

    /**
     * Computes the average popularityScore for a candidate's skills,
     * using the external stats (via enrichWithMarketData).
     *
     * @param candidate Candidate entity from DB
     * @return average popularity score, or null if:
     *         - candidate has no skills, or
     *         - none of the skills have popularity data
     */
    public Double computeAveragePopularityForCandidate(Candidate candidate) {
        CandidateDTO enriched = enrichWithMarketData(candidate);

        if (enriched.getSkills() == null || enriched.getSkills().isEmpty()) {
            return null;
        }

        var popularityScores = enriched.getSkills().stream()
                .map(SkillDTO::getPopularityScore)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average();

        if (popularityScores.isEmpty()) {
            return null;
        }

        double avg = popularityScores.getAsDouble();
        return Double.isNaN(avg) ? null : avg;
    }
}
