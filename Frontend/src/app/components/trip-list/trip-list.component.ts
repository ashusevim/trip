import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { TripService } from '../../services/trip.service';
import { AuthService } from '../../services/auth.service';
import { Trip } from '../../models/trip.model';

@Component({
  selector: 'app-trip-list',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './trip-list.component.html',
  styleUrls: ['./trip-list.component.css']
})
export class TripListComponent implements OnInit {
  trips: Trip[] = [];
  filteredTrips: Trip[] = []; // New array for filtered results
  selectedCategory: string | null = null;

  constructor(
    private tripService: TripService,
    private route: ActivatedRoute,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    // 1. Get the category from URL
    this.route.queryParams.subscribe(params => {
      this.selectedCategory = params['vibe'];
      this.loadUserTrips();
    });
  }

  loadUserTrips(): void {
    const userId = this.authService.getCurrentUserId();
    if (userId == null) {
      this.trips = [];
      this.filteredTrips = [];
      return;
    }
    this.tripService.getUserTrips(userId).subscribe({
      next: (data) => {
        this.trips = data;
        // 2. Filter data based on selected category
        if (this.selectedCategory) {
          // Note: This assumes your Trip model has a 'category' or 'type' field
          // If the field name is different in your DB, change 'tripName' below
          this.filteredTrips = this.trips.filter(trip => 
            trip.tripName?.toLowerCase().includes(this.selectedCategory!.toLowerCase()) ||
            (trip as any).category === this.selectedCategory
          );
        } else {
          this.filteredTrips = this.trips;
        }
      },
      error: (err) => console.error('Error fetching trips', err)
    });
  }

  /** Muted, text-only status styling (no pill backgrounds). */
  getStatusClass(status: string): string {
    switch (status?.toLowerCase()) {
      case 'planned':
        return 'text-stone-600';
      case 'completed':
        return 'text-stone-500';
      case 'cancelled':
        return 'text-red-800';
      default:
        return 'text-stone-600';
    }
  }
}