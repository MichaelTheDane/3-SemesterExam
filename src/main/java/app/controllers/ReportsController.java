package app.controllers;

import app.DAO.CandidateDAO;
import app.DTO.CandidatePopularityReportDTO;
import app.entities.Candidate;
import app.services.SkillStatsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportsController {

    private final CandidateDAO candidateDAO;
    private final SkillStatsService skillStatsService;

    public ReportsController(CandidateDAO candidateDAO, SkillStatsService skillStatsService) {
        this.candidateDAO = candidateDAO;
        this.skillStatsService = skillStatsService;
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/candidates/top-by-popularity")
    public ResponseEntity<?> getTopCandidateByPopularity() {
        // Load all candidates with skills
        List<Candidate> candidates = candidateDAO.findAllWithSkills();

        if (candidates.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No candidates found.");
        }

        Candidate bestCandidate = null;
        Double bestAverage = null;

        for (Candidate candidate : candidates) {
            Double avg = skillStatsService.computeAveragePopularityForSkills(candidate.getSkills());

            // Ignore candidates with no popularity data
            if (avg == null) continue;

            if (bestAverage == null || avg > bestAverage) {
                bestAverage = avg;
                bestCandidate = candidate;
            }
        }

        if (bestCandidate == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No candidates have skills with popularity data.");
        }

        CandidatePopularityReportDTO dto = new CandidatePopularityReportDTO(
                bestCandidate.getId(),
                bestAverage
        );

        return ResponseEntity.ok(dto);
    }
}
