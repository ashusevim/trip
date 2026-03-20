import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Destination } from '../models/destination.model';

@Injectable({ providedIn: 'root' })
export class DestinationService {
  private apiUrl = 'http://localhost:8080/api/destinations';

  constructor(private http: HttpClient) {}

  // Gets all destinations or filters by category (Nature, Beach, etc.)
  getDestinations(category?: string): Observable<Destination[]> {
    let params = new HttpParams();
    if (category) {
      params = params.set('category', category);
    }
    return this.http.get<Destination[]>(this.apiUrl, { params });
  }
}