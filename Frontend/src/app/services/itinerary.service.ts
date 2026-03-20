import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ItineraryDay } from '../models/itinerary.model';

@Injectable({ providedIn: 'root' })
export class ItineraryService {
  private apiUrl = 'http://localhost:8080/api/itineraries';

  constructor(private http: HttpClient) {}

  getByDestinationId(destinationId: number): Observable<ItineraryDay[]> {
    return this.http.get<ItineraryDay[]>(`${this.apiUrl}/destination/${destinationId}`);
  }
}
