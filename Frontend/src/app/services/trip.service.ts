import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { TripRequestDto } from '../models/trip-request.dto';
import { TripGeminiInsightResponse } from '../models/trip-gemini-insight.model';
import { Trip } from '../models/trip.model';

@Injectable({ providedIn: 'root' })
export class TripService {
  private apiUrl = 'http://localhost:8080/api/trips';

  constructor(private http: HttpClient) {}

  // Sends the DTO to the /plan endpoint
  planTrip(tripData: TripRequestDto): Observable<Trip> {
    return this.http.post<Trip>(`${this.apiUrl}/plan`, tripData);
  }

  // Fetches all trips for a specific user
  getUserTrips(userId: number): Observable<Trip[]> {
    return this.http.get<Trip[]>(`${this.apiUrl}/user/${userId}`);
  }

  /** Full trip with destination and itinerary days (requires JWT). */
  getTripById(tripId: number): Observable<Trip> {
    return this.http.get<Trip>(`${this.apiUrl}/${tripId}`);
  }

  /** Gemini suggestions for activities and tips (requires JWT). */
  getGeminiInsights(tripId: number): Observable<TripGeminiInsightResponse> {
    return this.http.get<TripGeminiInsightResponse>(`${this.apiUrl}/${tripId}/gemini-insights`);
  }
}