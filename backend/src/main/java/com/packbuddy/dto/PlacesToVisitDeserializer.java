package com.packbuddy.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Accepts Gemini {@code placesToVisit} as either
 * {@code ["Place — note"]} or {@code [{"name":"...","note":"..."}]}.
 */
public class PlacesToVisitDeserializer extends JsonDeserializer<List<PlaceInsightItem>> {

    @Override
    public List<PlaceInsightItem> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);
        List<PlaceInsightItem> out = new ArrayList<>();
        if (node == null || !node.isArray()) {
            return out;
        }
        for (JsonNode el : node) {
            if (el.isTextual()) {
                String line = el.asText("");
                if (!line.isBlank()) {
                    out.add(new PlaceInsightItem(line.trim(), null));
                }
            } else if (el.isObject()) {
                String name = el.path("name").asText("").trim();
                String noteNode = el.path("note").asText(null);
                String note = noteNode != null && !noteNode.isBlank() ? noteNode.trim() : null;
                if (name.isEmpty()) {
                    continue;
                }
                out.add(new PlaceInsightItem(name, note));
            }
        }
        return out;
    }
}
