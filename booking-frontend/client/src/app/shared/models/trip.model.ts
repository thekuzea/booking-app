import { Plane } from './plane.model';

export interface Location {
  id: string;
  country: string;
  city: string;
  timezone: string;
}

export interface PassengerSeat {
  column: string;
  row: number;
  isAvailable: boolean;
  assignedProfileUsername?: string;
}

export interface Trip {
  id: string;
  countryOfDeparture: string;
  cityOfDeparture: string;
  departureTimestamp: string;
  countryOfArrival: string;
  cityOfArrival: string;
  arrivalTimestamp: string;
  passengers: PassengerSeat[];
  plane: Plane | null;
}

export interface TripRequest {
  countryOfDeparture: string;
  cityOfDeparture: string;
  departureTimestamp: string;
  countryOfArrival: string;
  cityOfArrival: string;
  arrivalTimestamp: string;
  isOneway: boolean;
  tripClass: 'ECONOMY' | 'BUSINESS';
  planeId?: string;
}

export interface TripSearchRequest extends Omit<TripRequest, 'departureTimestamp' | 'arrivalTimestamp'> {
  departureTimestamp: string;
  departureTimestampEndExclusive: string;
  arrivalTimestamp: string;
  arrivalTimestampEndExclusive: string;
}

export interface TripSearchResults {
  ONEWAY?: Trip[];
  BI_DIRECTIONAL?: Trip[];
}

export interface TripBookingRequest {
  tripId: string;
  profileId: string;
  column: string;
  row: number;
}
