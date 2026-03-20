package com.packbuddy.dto;

import java.util.Collections;
import java.util.List;

/** API response for Gemini-powered trip ideas (itinerary page). */
public class TripGeminiInsightResponse {

    private boolean available;
    private String unavailableReason;
    private String summary;
    private List<PlaceToVisitDto> placesToVisit = Collections.emptyList();
    private List<String> topActivities = Collections.emptyList();
    private List<String> thingsYouCanDo = Collections.emptyList();
    private List<String> practicalTips = Collections.emptyList();

    public static TripGeminiInsightResponse notConfigured() {
        TripGeminiInsightResponse r = new TripGeminiInsightResponse();
        r.available = false;
        r.unavailableReason =
                "Gemini is not configured. Set the GEMINI_API_KEY environment variable (or gemini.api.key) and restart the server.";
        return r;
    }

    public static TripGeminiInsightResponse failure(String reason) {
        TripGeminiInsightResponse r = new TripGeminiInsightResponse();
        r.available = false;
        r.unavailableReason = reason;
        return r;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getUnavailableReason() {
        return unavailableReason;
    }

    public void setUnavailableReason(String unavailableReason) {
        this.unavailableReason = unavailableReason;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<PlaceToVisitDto> getPlacesToVisit() {
        return placesToVisit;
    }

    public void setPlacesToVisit(List<PlaceToVisitDto> placesToVisit) {
        this.placesToVisit = placesToVisit != null ? placesToVisit : Collections.emptyList();
    }

    public List<String> getTopActivities() {
        return topActivities;
    }

    public void setTopActivities(List<String> topActivities) {
        this.topActivities = topActivities != null ? topActivities : Collections.emptyList();
    }

    public List<String> getThingsYouCanDo() {
        return thingsYouCanDo;
    }

    public void setThingsYouCanDo(List<String> thingsYouCanDo) {
        this.thingsYouCanDo = thingsYouCanDo != null ? thingsYouCanDo : Collections.emptyList();
    }

    public List<String> getPracticalTips() {
        return practicalTips;
    }

    public void setPracticalTips(List<String> practicalTips) {
        this.practicalTips = practicalTips != null ? practicalTips : Collections.emptyList();
    }
}
