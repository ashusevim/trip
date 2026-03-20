import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

// Existing imports
import { TripPlannerComponent } from './components/trip-planner/trip-planner.component';
import { DestinationListComponent } from './components/destination-list/destination-list.component';
import { TripListComponent } from './components/trip-list/trip-list.component';
import { TripItineraryComponent } from './components/trip-itinerary/trip-itinerary.component';

import { SignupComponent } from './signup/signup.component';
import { LoginComponent } from './login/login.component';
import { HomeComponent } from './home/home.component';

const routes: Routes = [
  { path: '', pathMatch: 'full', component: HomeComponent },
  { path: 'home', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: SignupComponent },
  { path: 'destinations', component: DestinationListComponent },
  { path: 'trip-planner', component: TripPlannerComponent },
  { path: 'my-trips', component: TripListComponent },
  { path: 'itinerary/:tripId', component: TripItineraryComponent },
  /** Short / legacy links used in older nav markup */
  { path: 'plan', redirectTo: 'trip-planner', pathMatch: 'full' },
  { path: 'profile', redirectTo: 'my-trips', pathMatch: 'full' },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }