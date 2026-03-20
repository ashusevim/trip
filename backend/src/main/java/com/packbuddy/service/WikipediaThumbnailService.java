package com.packbuddy.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packbuddy.entities.Destination;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Resolves a lead thumbnail URL for a place using the public Wikipedia / Wikimedia APIs (no API key).
 * <a href="https://meta.wikimedia.org/wiki/User-Agent_policy">User-Agent policy</a>
 */
@Service
public class WikipediaThumbnailService {

    private static final String USER_AGENT = "PackBuddyTravelPlanner/1.0 (travel-itinerary-demo)";

    private final RestClient wikiClient;
    private final ObjectMapper objectMapper;

    public WikipediaThumbnailService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.wikiClient = RestClient.builder()
                .baseUrl("https://en.wikipedia.org")
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
    }

    /**
     * @return thumbnail HTTPS URL or {@code null} if search/summary fails or has no image
     */
    public String findThumbnailUrl(String placeName, Destination destination) {
        if (placeName == null || placeName.isBlank()) {
            return null;
        }
        String city = destination.getCity() != null ? destination.getCity() : "";
        String country = destination.getCountry() != null ? destination.getCountry() : "";
        String query = String.join(" ", placeName.trim(), city, country).trim();

        String title = searchFirstTitle(query);
        if (title == null || title.isBlank()) {
            return null;
        }
        return fetchThumbnailFromSummary(title);
    }

    private String searchFirstTitle(String srsearch) {
        try {
            String json = wikiClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/w/api.php")
                            .queryParam("action", "query")
                            .queryParam("list", "search")
                            .queryParam("format", "json")
                            .queryParam("srlimit", "1")
                            .queryParam("srsearch", srsearch)
                            .build())
                    .retrieve()
                    .body(String.class);
            if (json == null) {
                return null;
            }
            JsonNode root = objectMapper.readTree(json);
            JsonNode search = root.path("query").path("search");
            if (!search.isArray() || search.isEmpty()) {
                return null;
            }
            return search.get(0).path("title").asText(null);
        } catch (Exception e) {
            return null;
        }
    }

    private String fetchThumbnailFromSummary(String pageTitle) {
        String pathTitle = pageTitle.trim().replace(' ', '_');
        try {
            String json = wikiClient
                    .get()
                    .uri(uriBuilder -> uriBuilder.path("/api/rest_v1/page/summary/{title}").build(pathTitle))
                    .retrieve()
                    .body(String.class);
            if (json == null) {
                return null;
            }
            JsonNode root = objectMapper.readTree(json);
            return root.path("thumbnail").path("source").asText(null);
        } catch (Exception e) {
            return null;
        }
    }
}
