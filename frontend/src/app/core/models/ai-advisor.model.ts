export interface ServiceAdvisorRequest {
  vehicleId: number;
  complaint: string;
}

export interface ServiceAdvisorResponse {
  vehicleSummary: string;
  complaint: string;
  rawAdvice: string;
  aiAvailable: boolean;
}
