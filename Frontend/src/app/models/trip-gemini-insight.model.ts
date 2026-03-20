export interface PlaceToVisit {
  name: string;
  note?: string | null;
  imageUrl?: string | null;
}

export interface TripGeminiInsightResponse {
  available: boolean;
  unavailableReason?: string | null;
  summary?: string | null;
  placesToVisit: PlaceToVisit[];
  topActivities: string[];
  thingsYouCanDo: string[];
  practicalTips: string[];
}
