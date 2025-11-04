package app.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillDTO {
    private Integer id;
    private String name;
    private String description;
    private String category;        // e.g. "PROG_LANG"
    private String slug;            // e.g. "java"

    // Enriched fields from external API:
    private Integer popularityScore;
    private Integer averageSalary;
    private ZonedDateTime updatedAt;
}
