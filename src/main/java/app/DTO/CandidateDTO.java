package app.DTO;

import lombok.*;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateDTO {
    private Integer id;
    private String name;
    private String phone;
    private String education;
    private Set<SkillDTO> skills;
}
