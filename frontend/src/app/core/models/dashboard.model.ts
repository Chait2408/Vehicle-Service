import { ServiceOrder } from './service-order.model';

export interface DashboardSummary {
  totalCustomers: number;
  totalVehicles: number;
  todaysOrders: number;
  ordersByStatus: Record<string, number>;
  monthlyRevenue: number;
  recentOrders: ServiceOrder[];
}
