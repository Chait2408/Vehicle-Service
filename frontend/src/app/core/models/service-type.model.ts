export interface ServiceType {
  id: number;
  name: string;
  description?: string;
  basePrice: number;
  estimatedHours: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ServiceTypeRequest {
  name: string;
  description?: string;
  basePrice: number;
  estimatedHours: number;
}
