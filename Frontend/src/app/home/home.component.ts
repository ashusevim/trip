import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common'; 
import { RouterModule, Router } from '@angular/router'; 

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit, OnDestroy {
  images: string[] = [
    'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?q=80&w=2000',
    'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=2000',
    'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?q=80&w=2000'
  ];
  
  currentIndex = 0;
  intervalId: any;

  constructor(private router: Router) {}

  ngOnInit(): void {
    this.intervalId = setInterval(() => {
      this.currentIndex = (this.currentIndex + 1) % this.images.length;
    }, 5000);
  }

  // Action: Scroll to category section
  scrollToCategories() {
    const element = document.getElementById('categories');
    if (element) {
      element.scrollIntoView({ 
        behavior: 'smooth', // This creates the sliding effect
        block: 'start'      // Aligns the section to the top of the screen
      });
    } else {
      console.warn("Categories section not found! Check if id='categories' exists in HTML.");
    }
  }

  // Action: Navigate with the vibe parameter
  navigateToCategory(category: string): void {
    this.router.navigate(['/destinations'], { queryParams: { vibe: category } });
  }

  ngOnDestroy(): void {
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }
}