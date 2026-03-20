export interface TripDestinationDetail {
  destinationId: number;
  city: string;
  country: string;
  category?: string;
  description?: string;
  imageUrl?: string | null;
}

export interface Trip {
  tripId: number;
  tripName: string;
  startDate: string;
  endDate: string;
  totalBudget: number;
  status: string;
  guestCount: number;
  destination?: TripDestinationDetail;
  user?: { userId: number; name?: string; email?: string };
}
