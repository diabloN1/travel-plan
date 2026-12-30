import { DestinationResponse } from './destination.model';

export interface TravelRequest {
  title: string;
  description?: string | null;
  maxSeats: number;
  destinationsIds: string[];
}

export interface TravelResponse {
  id: string;
  managerId: string;
  title: string;
  description: string | null;
  maxSeats: number;
  createdAt: string;
  destinations: DestinationResponse[];
}