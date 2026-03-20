import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { TripPlannerComponent } from './components/trip-planner/trip-planner.component';
import { TripListComponent } from './components/trip-list/trip-list.component';
import { DestinationListComponent } from './components/destination-list/destination-list.component';
import { TripItineraryComponent } from './components/trip-itinerary/trip-itinerary.component';
import { HomeComponent } from './home/home.component';
import { LoginComponent } from './login/login.component';
import { SignupComponent } from './signup/signup.component';
import { NavbarComponent } from './navbar/navbar.component';
// src/app/app.module.ts
import { HTTP_INTERCEPTORS, provideHttpClient, withInterceptorsFromDi } from '@angular/common/http'; // Fix imports
import { JwtInterceptor } from './interceptors/jwt.interceptor'; // Import your interceptor

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    BrowserAnimationsModule,
    TripPlannerComponent,
    TripListComponent,
    HomeComponent,
    LoginComponent,
    SignupComponent,
    DestinationListComponent,
    TripItineraryComponent
  ],
  providers: [
    // Use withInterceptorsFromDi to ensure the class-based interceptor works
    provideHttpClient(withInterceptorsFromDi()), 
    { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }