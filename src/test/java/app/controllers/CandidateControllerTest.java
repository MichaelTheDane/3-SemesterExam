package app.controllers;
/*
import app.DAO.CandidateDAO;
import app.DAO.SkillDAO;
import app.DTO.CandidateDTO;
import app.DTO.SkillDTO;
import app.entities.Candidate;
import app.entities.Skill;
import app.services.CandidateEnrichmentService;
import app.services.CandidateMapperService;
import app.services.SkillMapperService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidateController.class)
@AutoConfigureMockMvc(addFilters = false) // disable security filters for these tests
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CandidateDAO candidateDAO;

    @MockBean
    private SkillDAO skillDAO;

    @MockBean
    private CandidateMapperService candidateMapperService;

    @MockBean
    private SkillMapperService skillMapperService;

    @MockBean
    private CandidateEnrichmentService candidateEnrichmentService;

    // === GET /api/candidates ===
    @Test
    @DisplayName("GET /api/candidates returns all candidates with 200 OK")
    void getAllCandidates_returnsList() throws Exception {
        Candidate candidate = Candidate.builder()
                .id(1)
                .name("Alice")
                .phone("12345678")
                .education("CS")
                .build();

        CandidateDTO dto = new CandidateDTO(
                1,
                "Alice",
                "12345678",
                "CS",
                Set.of()
        );

        given(candidateDAO.findAll()).willReturn(List.of(candidate));
        given(candidateMapperService.toDTO(candidate)).willReturn(dto);

        mockMvc.perform(get("/api/candidates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Alice"));
    }

    // === GET /api/candidates/{id} – enriched ===
    @Test
    @DisplayName("GET /api/candidates/{id} returns candidate with enriched skills")
    void getCandidateById_returnsEnrichedCandidate() throws Exception {
        int id = 1;

        Candidate candidate = Candidate.builder()
                .id(id)
                .name("Bob")
                .phone("87654321")
                .education("Software Engineering")
                .build();

        SkillDTO javaSkill = new SkillDTO();
        javaSkill.setId(10);
        javaSkill.setName("Java");
        javaSkill.setSlug("java");
        javaSkill.setCategory("PROG_LANG");
        javaSkill.setPopularityScore(93);
        javaSkill.setAverageSalary(120000);

        CandidateDTO enrichedDto = new CandidateDTO(
                id,
                "Bob",
                "87654321",
                "Software Engineering",
                Set.of(javaSkill)
        );

        given(candidateDAO.findById(id)).willReturn(candidate);
        given(candidateEnrichmentService.enrichWithMarketData(candidate)).willReturn(enrichedDto);

        mockMvc.perform(get("/api/candidates/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Bob"))
                // enriched fields:
                .andExpect(jsonPath("$.skills[0].name").value("Java"))
                .andExpect(jsonPath("$.skills[0].popularityScore").value(93))
                .andExpect(jsonPath("$.skills[0].averageSalary").value(120000));
    }

    // === POST /api/candidates ===
    @Test
    @DisplayName("POST /api/candidates creates a new candidate and returns 201")
    void createCandidate_createsAndReturns() throws Exception {
        CandidateDTO requestDto = new CandidateDTO(
                null,
                "Charlie",
                "11112222",
                "IT",
                Set.of()
        );

        Candidate entity = Candidate.builder()
                .id(5)
                .name("Charlie")
                .phone("11112222")
                .education("IT")
                .build();

        Candidate savedEntity = Candidate.builder()
                .id(5)
                .name("Charlie")
                .phone("11112222")
                .education("IT")
                .build();

        CandidateDTO responseDto = new CandidateDTO(
                5,
                "Charlie",
                "11112222",
                "IT",
                Set.of()
        );

        given(candidateMapperService.toEntity(any(CandidateDTO.class))).willReturn(entity);
        given(candidateDAO.save(entity)).willReturn(savedEntity);
        given(candidateMapperService.toDTO(savedEntity)).willReturn(responseDto);

        String jsonBody = """
                {
                  "name": "Charlie",
                  "phone": "11112222",
                  "education": "IT",
                  "skills": []
                }
                """;

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Charlie"));
    }

    // === PUT /api/candidates/{id} ===
    @Test
    @DisplayName("PUT /api/candidates/{id} updates a candidate and returns 200")
    void updateCandidate_updatesAndReturns() throws Exception {
        int id = 7;

        Candidate existing = Candidate.builder()
                .id(id)
                .name("Old Name")
                .phone("00000000")
                .education("Old")
                .build();

        CandidateDTO requestDto = new CandidateDTO(
                id,
                "New Name",
                "99999999",
                "New Education",
                Set.of()
        );

        Candidate updatedEntity = Candidate.builder()
                .id(id)
                .name("New Name")
                .phone("99999999")
                .education("New Education")
                .build();

        Candidate merged = updatedEntity;

        CandidateDTO responseDto = new CandidateDTO(
                id,
                "New Name",
                "99999999",
                "New Education",
                Set.of()
        );

        given(candidateDAO.findById(id)).willReturn(existing);
        given(candidateMapperService.toEntity(any(CandidateDTO.class))).willReturn(updatedEntity);
        given(candidateDAO.update(updatedEntity)).willReturn(merged);
        given(candidateMapperService.toDTO(merged)).willReturn(responseDto);

        String jsonBody = """
                {
                  "id": 7,
                  "name": "New Name",
                  "phone": "99999999",
                  "education": "New Education",
                  "skills": []
                }
                """;

        mockMvc.perform(put("/api/candidates/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.phone").value("99999999"));
    }

    // === DELETE /api/candidates/{id} ===
    @Test
    @DisplayName("DELETE /api/candidates/{id} deletes candidate and returns 204")
    void deleteCandidate_deletesAndReturnsNoContent() throws Exception {
        int id = 9;
        Candidate existing = Candidate.builder().id(id).name("ToDelete").build();

        given(candidateDAO.findById(id)).willReturn(existing);
        doNothing().when(candidateDAO).delete(id);

        mockMvc.perform(delete("/api/candidates/{id}", id))
                .andExpect(status().isNoContent());
    }

    // === PUT /api/candidates/{candidateId}/skills/{skillId} ===
    @Test
    @DisplayName("PUT /api/candidates/{candidateId}/skills/{skillId} links skill and returns 200")
    void linkSkillToCandidate_linksAndReturns() throws Exception {
        int candidateId = 1;
        int skillId = 2;

        Candidate candidate = Candidate.builder()
                .id(candidateId)
                .name("Alice")
                .build();

        Skill skill = Skill.builder()
                .id(skillId)
                .name("Java")
                .build();

        Candidate updatedCandidate = Candidate.builder()
                .id(candidateId)
                .name("Alice")
                .skills(Set.of(skill))
                .build();

        CandidateDTO dto = new CandidateDTO(
                candidateId,
                "Alice",
                null,
                null,
                Set.of(new SkillDTO())
        );

        given(candidateDAO.findById(candidateId)).willReturn(candidate);
        given(skillDAO.findById(skillId));
        given(candidateDAO.update(any(Candidate.class))).willReturn(updatedCandidate);
        given(candidateMapperService.toDTO(updatedCandidate)).willReturn(dto);

        mockMvc.perform(put("/api/candidates/{candidateId}/skills/{skillId}", candidateId, skillId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(candidateId))
                .andExpect(jsonPath("$.skills[0].id").value(skillId));
    }
}
*/