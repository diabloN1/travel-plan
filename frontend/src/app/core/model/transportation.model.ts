export type TransportationType =
  | 'WALK'
  | 'BUS'
  | 'TRAIN'
  | 'PLANE'
  | 'BOAT'
  | 'CAR';

export interface TransportationRequest {
  type: TransportationType;
  duration: number; // minutes
  fromDestinationId: string;
  toDestinationId: string;
}

export interface TransportationResponse extends TransportationRequest {
  id: string;
  fromDestinationName: string;
  toDestinationName: string;
}