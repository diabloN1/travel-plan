import { DestinationResponse } from './destination.model';
import { TransportationRequest } from './transportation.model';

export interface TravelRequest {
  title: string;
  description?: string | null;
  maxSeats: number;
  destinationsIds: string[];
  transportations: TransportationRequest[];
}

export interface TravelResponse {
  id: string;
  managerId: string;
  title: string;
  description: string | null;
  maxSeats: number;
  createdAt: string;
  destinations: DestinationResponse[];
  transportations: TransportationRequest[];
}
