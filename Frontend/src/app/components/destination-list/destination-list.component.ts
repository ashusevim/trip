

import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule, ActivatedRoute } from '@angular/router';
import { map, switchMap } from 'rxjs/operators';
import { DestinationService } from '../../services/destination.service';
import { Destination } from '../../models/destination.model';

@Component({
  selector: 'app-destination-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './destination-list.component.html',
  styleUrls: ['./destination-list.component.css']
})
export class DestinationListComponent implements OnInit {
  allDestinations: Destination[] = [];
  filteredDestinations: Destination[] = [];

  /**
   * When API {@code imageUrl} is missing or fails to load, use imagery that matches the category badge
   * (Mountain / Beach / Nature / Heritage) so the card never shows a misleading picture vs label.
   */
  private static readonly CATEGORY_STOCK_IMAGE: Record<string, string> = {
    mountain:
      'https://images.unsplash.com/photo-1454496522488-7a8e488e8606?w=800&h=600&fit=crop&q=80',
    beach:
      'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800&h=600&fit=crop&q=80',
    nature:
      'https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=800&h=600&fit=crop&q=80',
    heritage:
      'https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=800&h=600&fit=crop&q=80',
  };

  // Tracks image availability for destinations expected to have real local pictures.
  // If an image is missing (e.g., "Maldives" but no maldives.jpg exists), we hide that destination.
  private imageAvailabilityByDestinationId = new Map<number, boolean>();

  searchTerm: string = '';
  selectedCategory: string = 'All';
  maxPrice: number = 100000;
  isLoading: boolean = true;

  constructor(
    private destinationService: DestinationService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.queryParams
      .pipe(
        map((params) => (params['vibe'] || '').trim()),
        switchMap((vibe) => {
          this.isLoading = true;
          this.selectedCategory = vibe || 'All';
          return this.destinationService.getDestinations(vibe || undefined);
        })
      )
      .subscribe({
        next: (data: Destination[]) => {
          this.allDestinations = data;
          this.isLoading = false;
          this.onFilterChange();
        },
        error: (err) => {
          console.error('Error fetching destinations', err);
          this.isLoading = false;
          this.allDestinations = [];
          this.filteredDestinations = [];
        }
      });
  }

  getImagePath(dest: Destination): string {
    const remote = dest.imageUrl?.trim();
    if (remote) return remote;
    return this.stockImageForCategory(dest.category);
  }

  stockImageForCategory(category: string | null | undefined): string {
    const key = (category || '').trim().toLowerCase();
    return (
      DestinationListComponent.CATEGORY_STOCK_IMAGE[key] ??
      DestinationListComponent.CATEGORY_STOCK_IMAGE['nature']
    );
  }

  onFilterChange(): void {
    const term = this.searchTerm.toLowerCase().trim();
    const cat = (this.selectedCategory || 'All').trim();

    this.filteredDestinations = this.allDestinations.filter((dest: Destination) => {
      if (!this.isImageAvailable(dest)) {
        return false;
      }

      const matchesSearch =
        !term ||
        dest.city.toLowerCase().includes(term) ||
        dest.country.toLowerCase().includes(term);

      const destCat = (dest.category || '').trim().toLowerCase();
      const matchesCategory =
        cat === 'All' || destCat === cat.toLowerCase();

      const matchesPrice = dest.basePricePerPerson <= Number(this.maxPrice);

      return matchesSearch && matchesCategory && matchesPrice;
    });
  }

  isImageAvailable(dest: Destination): boolean {
    // Default to visible when the image status is unknown (we only hide on explicit error).
    return this.imageAvailabilityByDestinationId.get(dest.destinationId) !== false;
  }

  handleImageErrorWithDestination(event: Event, dest: Destination): void {
    const img = event.target as HTMLImageElement;
    const fallback = this.stockImageForCategory(dest.category);
    if (!img.dataset['categoryFallbackTried']) {
      img.dataset['categoryFallbackTried'] = '1';
      img.src = fallback;
      return;
    }
    this.imageAvailabilityByDestinationId.set(dest.destinationId, false);
    this.onFilterChange();
  }

  onSearch(): void {
    this.onFilterChange();
  }

  resetFilters(): void {
    this.searchTerm = '';
    this.maxPrice = 100000;
    this.router.navigate(['/destinations'], { queryParams: {} });
  }
}
