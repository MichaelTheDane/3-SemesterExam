package app.controllers;

// === Imports ===
import app.DAO.CandidateDAO;
import app.DAO.SkillDAO;
import app.DTO.CandidateDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.services.CandidateEnrichmentService;
import app.services.CandidateMapperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Autowired
    private CandidateMapperService candidateMapper;

    @Autowired
    private CandidateDAO candidateDAO;

    @Autowired
    private SkillDAO skillDAO;

    @Autowired
    private CandidateEnrichmentService enrichmentService;

    // === GET all candidates ===
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping
    public ResponseEntity<List<CandidateDTO>> getAllCandidates(
            @RequestParam(name = "category", required = false) String category) {

        List<Candidate> candidates;

        if (category != null && !category.isBlank()) {
            candidates = candidateDAO.findBySkillCategory(category);
        } else {
            candidates = candidateDAO.findAll();
        }

        List<CandidateDTO> result = candidates.stream()
                .map(candidateMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }



    // === GET by ID ===
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<?> getCandidateById(@PathVariable("id") int id) {
        Candidate found = candidateDAO.findById(id);

        if (found == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error (e1): Candidate with ID " + id + " not found.");
        }

        CandidateDTO enriched = enrichmentService.enrichWithMarketData(found);
        return ResponseEntity.ok(enriched);
    }

    // === POST new candidate ===
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createCandidate(@RequestBody CandidateDTO dto) {
        try {
            Candidate entity = candidateMapper.toEntity(dto);
            Candidate saved = candidateDAO.save(entity);
            return ResponseEntity.status(HttpStatus.CREATED).body(candidateMapper.toDTO(saved));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error (e2/e3): Invalid data or database error. Details: " + e.getMessage());
        }
    }

    // === UPDATE existing candidate ===
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCandidate(@PathVariable("id") int id, @RequestBody CandidateDTO dto) {
        Candidate existing = candidateDAO.findById(id);

        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error (e1): Candidate with ID " + id + " not found.");
        }

        Candidate updated = candidateMapper.toEntity(dto);
        updated.setId(id);
        Candidate result = candidateDAO.update(updated);

        return ResponseEntity.ok(candidateMapper.toDTO(result));
    }

    // === DELETE candidate ===
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCandidate(@PathVariable("id") int id) {
        Candidate existing = candidateDAO.findById(id);

        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error (e1): Candidate with ID " + id + " not found.");
        }

        candidateDAO.delete(id);
        return ResponseEntity.ok("Candidate with ID " + id + " deleted successfully.");
    }

    // === LINK skill to candidate ===
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{candidateId}/skills/{skillId}")
    public ResponseEntity<?> linkSkillToCandidate(@PathVariable("candidateId") int candidateId, @PathVariable("skillId") int skillId) {
        Candidate candidate = candidateDAO.findById(candidateId);
        if (candidate == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error (e1): Candidate with ID " + candidateId + " not found.");
        }

        Skill skill = skillDAO.findById(skillId);
        if (skill == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error (e4): Skill with ID " + skillId + " not found.");
        }

        candidate.getSkills().add(skill);
        candidateDAO.update(candidate);

        return ResponseEntity.ok("Linked skill ID " + skillId + " to candidate ID " + candidateId);
    }
}
