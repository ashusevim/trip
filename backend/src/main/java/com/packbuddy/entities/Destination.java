package com.packbuddy.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "PB_DESTINATION")
@Data
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long destinationId;

    private String city;
    private String country;
    private String category; // New: Nature, Mountain, Beach, Heritage
    private String description;
    private Double basePricePerPerson; // New: To calculate estimated cost
    private String imageUrl;
    private Double latitude;
    private Double longitude;

    // Remove the @ManyToOne Trip mapping from here. 
    // Destinations should exist independently in a master table.

    @OneToMany(mappedBy = "destination")
    @OrderBy("dayNumber ASC")
    @JsonIgnore
    private List<Itinerary> itineraries;

    @OneToMany(mappedBy = "destination")
    @JsonIgnore
    private List<WeatherInfo> weatherInfos;

    @OneToMany(mappedBy = "destination")
    @JsonIgnore
    private List<Review> reviews;

	public Long getDestinationId() {
		return destinationId;
	}

	public void setDestinationId(Long destinationId) {
		this.destinationId = destinationId;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Double getBasePricePerPerson() {
		return basePricePerPerson;
	}

	public void setBasePricePerPerson(Double basePricePerPerson) {
		this.basePricePerPerson = basePricePerPerson;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public List<Itinerary> getItineraries() {
		return itineraries;
	}

	public void setItineraries(List<Itinerary> itineraries) {
		this.itineraries = itineraries;
	}

	public List<WeatherInfo> getWeatherInfos() {
		return weatherInfos;
	}

	public void setWeatherInfos(List<WeatherInfo> weatherInfos) {
		this.weatherInfos = weatherInfos;
	}

	public List<Review> getReviews() {
		return reviews;
	}

	public void setReviews(List<Review> reviews) {
		this.reviews = reviews;
	}
    
    
}