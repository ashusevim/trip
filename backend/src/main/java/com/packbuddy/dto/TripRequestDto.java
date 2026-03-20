package com.packbuddy.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class TripRequestDto {
    private Long userId;
    private Long destinationId;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer guestCount;
	public TripRequestDto(Long userId, Long destinationId, LocalDate startDate, LocalDate endDate, Integer guestCount) {
		super();
		this.userId = userId;
		this.destinationId = destinationId;
		this.startDate = startDate;
		this.endDate = endDate;
		this.guestCount = guestCount;
	}
	public TripRequestDto() {
		super();
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public Long getDestinationId() {
		return destinationId;
	}
	public void setDestinationId(Long destinationId) {
		this.destinationId = destinationId;
	}
	public LocalDate getStartDate() {
		return startDate;
	}
	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}
	public LocalDate getEndDate() {
		return endDate;
	}
	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}
	public Integer getGuestCount() {
		return guestCount;
	}
	public void setGuestCount(Integer guestCount) {
		this.guestCount = guestCount;
	}
    
}