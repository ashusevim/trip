export interface Destination {
    destinationId: number;
    city: string;
    country: string;
    category: string;
    description: string;
    basePricePerPerson: number;
    /** Remote URL; when null/empty, UI uses {@code assets/images/destinations/{city-slug}.jpg}. */
    imageUrl: string | null;
    latitude: number;
    longitude: number;
}