package com.packbuddy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.util.List;

/** Shape of JSON returned inside Gemini's text part (JSON mode). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiInsightPayload {

    private String summary;
    private List<String> topActivities;
    private List<String> thingsYouCanDo;
    @JsonDeserialize(using = PlacesToVisitDeserializer.class)
    private List<PlaceInsightItem> placesToVisit;
    private List<String> practicalTips;

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getTopActivities() {
        return topActivities;
    }

    public void setTopActivities(List<String> topActivities) {
        this.topActivities = topActivities;
    }

    public List<String> getThingsYouCanDo() {
        return thingsYouCanDo;
    }

    public void setThingsYouCanDo(List<String> thingsYouCanDo) {
        this.thingsYouCanDo = thingsYouCanDo;
    }

    public List<PlaceInsightItem> getPlacesToVisit() {
        return placesToVisit;
    }

    public void setPlacesToVisit(List<PlaceInsightItem> placesToVisit) {
        this.placesToVisit = placesToVisit;
    }

    public List<String> getPracticalTips() {
        return practicalTips;
    }

    public void setPracticalTips(List<String> practicalTips) {
        this.practicalTips = practicalTips;
    }
}
