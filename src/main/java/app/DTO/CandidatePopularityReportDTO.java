package app.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandidatePopularityReportDTO {
    private Integer candidateId;
    private Double averagePopularityScore;
}
