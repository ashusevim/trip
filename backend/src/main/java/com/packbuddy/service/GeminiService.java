package com.packbuddy.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packbuddy.dto.GeminiInsightPayload;
import com.packbuddy.dto.PlaceInsightItem;
import com.packbuddy.dto.PlaceToVisitDto;
import com.packbuddy.dto.TripGeminiInsightResponse;
import com.packbuddy.entities.Destination;
import com.packbuddy.entities.Itinerary;
import com.packbuddy.entities.Trip;
import com.packbuddy.repositories.ItineraryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GeminiService {

    private static final String GEMINI_HOST = "https://generativelanguage.googleapis.com";
    private static final String RATE_LIMIT_HELP = "https://ai.google.dev/gemini-api/docs/rate-limits";

    private final ItineraryRepository itineraryRepository;
    private final WikipediaThumbnailService wikipediaThumbnailService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final String apiKey;
    private final String primaryModelId;
    private final List<String> fallbackModelIds;

    public GeminiService(
            ItineraryRepository itineraryRepository,
            WikipediaThumbnailService wikipediaThumbnailService,
            ObjectMapper objectMapper,
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.api.model:gemini-2.5-flash}") String modelId,
            @Value("${gemini.api.fallback-models:gemini-2.5-flash-lite,gemini-1.5-flash,gemini-2.0-flash}") String fallbackModels) {
        this.itineraryRepository = itineraryRepository;
        this.wikipediaThumbnailService = wikipediaThumbnailService;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.primaryModelId = modelId != null ? modelId.trim() : "gemini-2.5-flash";
        this.fallbackModelIds = parseModelList(fallbackModels);
        this.restClient = RestClient.builder().baseUrl(GEMINI_HOST).build();
    }

    private static List<String> parseModelList(String csv) {
        List<String> out = new ArrayList<>();
        if (csv == null) {
            return out;
        }
        for (String part : csv.split(",")) {
            String m = part.trim();
            if (!m.isEmpty()) {
                out.add(m);
            }
        }
        return out;
    }

    /** Unique order: primary first, then fallbacks (no duplicates). */
    private List<String> modelsToTry() {
        Set<String> seen = new LinkedHashSet<>();
        List<String> order = new ArrayList<>();
        if (!primaryModelId.isEmpty()) {
            if (seen.add(primaryModelId)) {
                order.add(primaryModelId);
            }
        }
        for (String m : fallbackModelIds) {
            if (seen.add(m)) {
                order.add(m);
            }
        }
        return order;
    }

    public TripGeminiInsightResponse buildInsightsForTrip(Trip trip) {
        if (apiKey.isEmpty()) {
            return TripGeminiInsightResponse.notConfigured();
        }
        Destination dest = trip.getDestination();
        if (dest == null) {
            return TripGeminiInsightResponse.failure("Trip has no destination.");
        }

        long days = ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate());
        if (days <= 0) {
            days = 1;
        }

        List<Itinerary> templateDays =
                itineraryRepository.findByDestinationDestinationIdOrderByDayNumberAsc(dest.getDestinationId());
        String templateContext = templateDays.stream()
                .map(d -> "Day " + d.getDayNumber() + ": " + Objects.toString(d.getActivities(), "(no text)"))
                .collect(Collectors.joining("\n"));

        String prompt = """
                You are a concise travel planner. Use real-world knowledge about the destination.

                Respond with ONLY valid JSON (no markdown fences) with exactly these top-level keys:
                summary (string),
                placesToVisit (array of 6–10 items; each item either {"name":"short Wikipedia-style title","note":"why visit"} or a single string line),
                topActivities (array of strings),
                thingsYouCanDo (array of strings),
                practicalTips (array of strings).

                Example shape (fill with real content):
                {"summary":"...","placesToVisit":[{"name":"City Palace","note":"Architecture and lake views"}],"topActivities":[],"thingsYouCanDo":[],"practicalTips":[]}

                placesToVisit must be real landmarks or neighborhoods in or near the destination, not generic advice. Prefer clear "name" values so they match encyclopedia titles.

                Trip name: %s
                Destination: %s, %s
                Category: %s
                Destination notes: %s
                Dates: %s to %s (%d days)
                Travelers: %d
                Total budget (currency implied INR if unspecified): %s

                Existing template itinerary lines for this destination (may be sparse; enhance, do not copy verbatim):
                %s
                """
                .formatted(
                        trip.getTripName(),
                        dest.getCity(),
                        dest.getCountry(),
                        Objects.toString(dest.getCategory(), "general"),
                        Objects.toString(dest.getDescription(), "none"),
                        trip.getStartDate(),
                        trip.getEndDate(),
                        days,
                        trip.getGuestCount() != null ? trip.getGuestCount() : 1,
                        trip.getTotalBudget() != null ? trip.getTotalBudget() : "unspecified",
                        templateContext.isBlank() ? "(none)" : templateContext);

        Map<String, Object> generationConfig = Map.of("responseMimeType", "application/json");
        Map<String, Object> body = Map.of(
                "contents",
                List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig",
                generationConfig);

        List<String> models = modelsToTry();
        if (models.isEmpty()) {
            return TripGeminiInsightResponse.failure("No Gemini model configured (gemini.api.model).");
        }

        String last429Detail = null;
        for (int i = 0; i < models.size(); i++) {
            String model = models.get(i);
            try {
                String raw = generateContent(model, body);
                return parseGenerateResponse(raw, dest);
            } catch (RestClientResponseException e) {
                HttpStatusCode status = e.getStatusCode();
                String errBody = e.getResponseBodyAsString();
                String apiMsg = extractApiErrorMessage(errBody);
                if (status.value() == 429) {
                    last429Detail = apiMsg != null ? apiMsg : errBody;
                    boolean moreModels = i < models.size() - 1;
                    if (moreModels) {
                        continue;
                    }
                    return TripGeminiInsightResponse.failure(quotaExhaustedMessage(models, last429Detail));
                }
                return TripGeminiInsightResponse.failure(
                        "Gemini API error (" + status.value() + "): "
                                + (apiMsg != null ? apiMsg : truncate(errBody, 400)));
            } catch (RestClientException e) {
                return TripGeminiInsightResponse.failure("Could not reach Gemini: " + e.getMessage());
            } catch (Exception e) {
                return TripGeminiInsightResponse.failure("Failed to parse Gemini output: " + e.getMessage());
            }
        }
        return TripGeminiInsightResponse.failure(
                quotaExhaustedMessage(models, last429Detail != null ? last429Detail : "Too many requests."));
    }

    private String generateContent(String model, Map<String, Object> body) {
        return restClient
                .post()
                .uri("/v1beta/models/{model}:generateContent?key={key}", model, apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    private TripGeminiInsightResponse parseGenerateResponse(String raw, Destination dest) throws Exception {
        if (raw == null || raw.isBlank()) {
            return TripGeminiInsightResponse.failure("Empty response from Gemini.");
        }

        JsonNode root = objectMapper.readTree(raw);
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode() || textNode.asText().isBlank()) {
            String err = root.path("error").path("message").asText(null);
            return TripGeminiInsightResponse.failure(
                    err != null ? err : "Unexpected Gemini response shape.");
        }

        GeminiInsightPayload payload = objectMapper.readValue(textNode.asText(), GeminiInsightPayload.class);
        return toInsightResponse(payload, dest);
    }

    private TripGeminiInsightResponse toInsightResponse(GeminiInsightPayload p, Destination dest) {
        TripGeminiInsightResponse r = new TripGeminiInsightResponse();
        r.setAvailable(true);
        r.setSummary(p.getSummary());
        r.setTopActivities(safeStrings(p.getTopActivities()));
        r.setThingsYouCanDo(safeStrings(p.getThingsYouCanDo()));
        r.setPracticalTips(safeStrings(p.getPracticalTips()));
        r.setPlacesToVisit(enrichPlaces(p.getPlacesToVisit(), dest));
        return r;
    }

    private static List<String> safeStrings(List<String> list) {
        return list != null ? list : List.of();
    }

    private List<PlaceToVisitDto> enrichPlaces(List<PlaceInsightItem> items, Destination dest) {
        List<PlaceToVisitDto> out = new ArrayList<>();
        if (items == null) {
            return out;
        }
        for (PlaceInsightItem it : items) {
            if (it.getName() == null || it.getName().isBlank()) {
                continue;
            }
            PlaceToVisitDto dto = new PlaceToVisitDto();
            dto.setName(it.getName().trim());
            dto.setNote(it.getNote());
            dto.setImageUrl(wikipediaThumbnailService.findThumbnailUrl(it.getName(), dest));
            out.add(dto);
        }
        return out;
    }

    private String extractApiErrorMessage(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode n = objectMapper.readTree(json);
            JsonNode err = n.path("error");
            String m = err.path("message").asText(null);
            if (m != null && !m.isBlank()) {
                return m;
            }
        } catch (Exception ignored) {
            // not JSON
        }
        return null;
    }

    private String quotaExhaustedMessage(List<String> modelsTried, String apiDetail) {
        String tried = String.join(", ", modelsTried);
        String detail = apiDetail != null ? truncate(apiDetail.replaceAll("\\s+", " ").trim(), 600) : "";
        return "Gemini quota or rate limit (429) for every model tried (" + tried + "). "
                + (detail.isEmpty() ? "" : detail + " ")
                + "Enable billing or wait for the reset; see " + RATE_LIMIT_HELP;
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        if (s.length() <= max) {
            return s;
        }
        return s.substring(0, max) + "…";
    }
}
