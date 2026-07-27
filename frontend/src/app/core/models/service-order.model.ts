export interface ServiceOrder {
  id: number;
  vehicleId: number;
  vehicleSummary: string;
  customerName: string;
  status: string;
  orderDate: string;
  totalAmount: number;
  notes?: string;
  items: ServiceItem[];
  createdAt: string;
  updatedAt: string;
}

export interface ServiceItem {
  id: number;
  serviceTypeName: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
  notes?: string;
}

export interface ServiceOrderRequest {
  vehicleId: number;
  orderDate: string;
  notes?: string;
  items: ServiceItemRequest[];
}

export interface ServiceItemRequest {
  serviceTypeId: number;
  quantity: number;
  unitPrice: number;
  notes?: string;
}

export interface StatusUpdateRequest {
  status: string;
}

export const OrderStatus = {
  PENDING: 'PENDING',
  IN_PROGRESS: 'IN_PROGRESS',
  COMPLETED: 'COMPLETED',
  DELIVERED: 'DELIVERED',
  CANCELLED: 'CANCELLED'
} as const;
