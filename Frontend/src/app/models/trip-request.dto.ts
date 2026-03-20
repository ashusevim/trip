export interface TripRequestDto {
  userId: number;
  destinationId: number;
  startDate: string; // We use string because JSON dates are sent as ISO strings
  endDate: string;
  guestCount: number;
}