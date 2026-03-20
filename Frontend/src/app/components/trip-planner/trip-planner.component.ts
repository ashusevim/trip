


import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatChipsModule } from '@angular/material/chips';
import { DestinationService } from '../../services/destination.service';
import { TripService } from '../../services/trip.service';
import { Destination } from '../../models/destination.model';
import { TripRequestDto } from '../../models/trip-request.dto';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-trip-planner',
  standalone: true,
  imports: [CommonModule, FormsModule, MatChipsModule],
  templateUrl: './trip-planner.component.html',
  styleUrls: ['./trip-planner.component.css']
})
export class TripPlannerComponent implements OnInit {
  destinations: Destination[] = [];
  selectedDest: Destination | null = null;
  itineraryGenerated: boolean = false;
  minDate: string = '';

  tripRequest: TripRequestDto = {
    userId: 0,
    destinationId: 0,
    startDate: '',
    endDate: '',
    guestCount: 2
  };

  constructor(
    private destinationService: DestinationService,
    private tripService: TripService,
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService
  ) {
    // Initialize minDate to today's date in YYYY-MM-DD format
    this.minDate = new Date().toISOString().split('T')[0];
  }

  ngOnInit(): void {
    const uid = this.authService.getCurrentUserId();
    if (uid != null) {
      this.tripRequest.userId = uid;
    }

    this.destinationService.getDestinations().subscribe({
      next: (data) => {
        this.destinations = data;
        this.route.queryParams.subscribe(params => {
          if (params['destId']) {
            const idFromUrl = Number(params['destId']);
            this.tripRequest.destinationId = idFromUrl;
            this.updateSelectedDestination();
          }
        });
      },
      error: (err) => console.error('Destinations load nahi ho paye', err)
    });
  }

  updateSelectedDestination() {
    this.selectedDest = this.destinations.find(d => Number(d.destinationId) === Number(this.tripRequest.destinationId)) || null;
    this.itineraryGenerated = false; 
  }

  getDuration(): number {
    if (!this.tripRequest.startDate || !this.tripRequest.endDate) return 0;
    const start = new Date(this.tripRequest.startDate);
    const end = new Date(this.tripRequest.endDate);
    const diffTime = end.getTime() - start.getTime();
    const days = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return days > 0 ? days : 0;
  }

  getEstimatedCost(): number {
    if (this.selectedDest && this.getDuration() > 0) {
      return this.selectedDest.basePricePerPerson * this.tripRequest.guestCount * this.getDuration();
    }
    return 0;
  }

  // Helper method for template clarity
  isFormValid(): boolean {
    return (
      this.tripRequest.destinationId !== 0 &&
      !!this.tripRequest.startDate &&
      !!this.tripRequest.endDate &&
      this.getDuration() > 0
    );
  }

  onSubmit(): void {
    if (!this.isFormValid()) {
      alert('Please fill in all details correctly, including valid travel dates.');
      return;
    }

    const uid = this.authService.getCurrentUserId();
    if (uid == null) {
      alert('Please log in to plan a trip.');
      return;
    }
    this.tripRequest.userId = uid;

    console.log("Sending to Backend:", JSON.stringify(this.tripRequest));

    this.tripService.planTrip(this.tripRequest).subscribe({
      next: (res) => {
        this.itineraryGenerated = true;
        if (res?.tripId != null) {
          void this.router.navigate(['/itinerary', res.tripId]);
        }
      },
      error: (err) => {
        console.error('Full Error Object:', err);
        const body = err.error;
        const msg =
          typeof body === 'string'
            ? body
            : body?.message ?? err.message ?? 'Server side issue! Check Backend Console.';
        alert('Backend Error: ' + msg);
        this.itineraryGenerated = false;
      }
    });
  }
}