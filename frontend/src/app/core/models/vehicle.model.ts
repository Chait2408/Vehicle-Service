export interface Vehicle {
  id: number;
  customerId: number;
  customerName: string;
  make: string;
  model: string;
  year: number;
  licencePlate: string;
  color?: string;
  createdAt: string;
  updatedAt: string;
}

export interface VehicleRequest {
  customerId: number;
  make: string;
  model: string;
  year: number;
  licencePlate: string;
  color?: string;
}
