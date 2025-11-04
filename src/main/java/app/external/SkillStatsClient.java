package app.external;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SkillStatsClient {

    private static final String BASE_URL =
            "https://apiprovider.cphbusinessapps.dk/api/v1/skills/stats";

    private final RestTemplate restTemplate;

    @Autowired
    public SkillStatsClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, SkillStatsDTO> fetchStatsForSlugs(Set<String> slugs) {
        if (slugs == null || slugs.isEmpty()) {
            return Collections.emptyMap();
        }

        String joined = String.join(",", slugs);

        URI uri = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                .queryParam("slugs", joined)
                .build(true)
                .toUri();

        SkillStatsResponse response =
                restTemplate.getForObject(uri, SkillStatsResponse.class);

        if (response == null || response.getData() == null) {
            return Collections.emptyMap();
        }

        // Map slug -> stats DTO
        return response.getData().stream()
                .collect(Collectors.toMap(SkillStatsDTO::getSlug, Function.identity()));
    }
}
