package app.external;

import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class SkillStatsDTO {
    private String id;
    private String slug;
    private String name;
    private String categoryKey;
    private String description;
    private Integer popularityScore;
    private Integer averageSalary;
    private ZonedDateTime updatedAt;
}
