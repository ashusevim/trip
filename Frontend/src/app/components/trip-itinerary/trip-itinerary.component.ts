import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { TripService } from '../../services/trip.service';
import { ItineraryService } from '../../services/itinerary.service';
import { Trip } from '../../models/trip.model';
import { TripGeminiInsightResponse } from '../../models/trip-gemini-insight.model';
import { ItineraryDay } from '../../models/itinerary.model';

@Component({
  selector: 'app-trip-itinerary',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './trip-itinerary.component.html',
  styleUrls: ['./trip-itinerary.component.css'],
})
export class TripItineraryComponent implements OnInit {
  trip: Trip | null = null;
  days: ItineraryDay[] = [];
  gemini: TripGeminiInsightResponse | null = null;
  geminiLoading = false;
  geminiError: string | null = null;
  /** Index -> true when thumbnail failed to load */
  placePhotoFailed: Record<number, true> = {};
  loadError: string | null = null;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private tripService: TripService,
    private itineraryService: ItineraryService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('tripId');
    const tripId = idParam ? parseInt(idParam, 10) : NaN;
    if (!Number.isFinite(tripId) || tripId < 1) {
      this.loading = false;
      this.loadError = 'Invalid trip link.';
      return;
    }

    this.tripService.getTripById(tripId).subscribe({
      next: (trip) => {
        this.trip = trip;
        const destId = trip.destination?.destinationId;
        if (destId == null) {
          this.days = [];
          this.loading = false;
          return;
        }
        this.itineraryService.getByDestinationId(destId).subscribe({
          next: (rows) => {
            this.days = rows ?? [];
            this.loading = false;
          },
          error: () => {
            this.days = [];
            this.loading = false;
          },
        });

        this.geminiLoading = true;
        this.geminiError = null;
        this.tripService.getGeminiInsights(tripId).subscribe({
          next: (insight) => {
            this.placePhotoFailed = {};
            this.gemini = insight;
            this.geminiLoading = false;
          },
          error: (err) => {
            this.gemini = null;
            this.geminiLoading = false;
            const body = err.error;
            this.geminiError =
              typeof body === 'string'
                ? body
                : body?.message ?? err.message ?? 'Could not load AI suggestions.';
          },
        });
      },
      error: (err) => {
        this.loading = false;
        const body = err.error;
        this.loadError =
          typeof body === 'string'
            ? body
            : body?.message ?? err.message ?? 'Could not load this trip.';
      },
    });
  }

  /** Map template day numbers onto this trip’s dates when possible. */
  calendarDateForDay(day: ItineraryDay): string {
    if (!this.trip?.startDate) {
      return day.date ?? '—';
    }
    const start = new Date(this.trip.startDate + 'T12:00:00');
    const offset = Math.max(0, (day.dayNumber ?? 1) - 1);
    start.setDate(start.getDate() + offset);
    return start.toISOString().split('T')[0];
  }

  backToTrips(): void {
    void this.router.navigate(['/my-trips']);
  }

  onPlacePhotoError(index: number): void {
    this.placePhotoFailed = { ...this.placePhotoFailed, [index]: true };
  }
}
