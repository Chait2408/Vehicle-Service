import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'customers', loadComponent: () => import('./features/customers/customer-list/customer-list.component').then(m => m.CustomerListComponent) },
  { path: 'customers/new', loadComponent: () => import('./features/customers/customer-form/customer-form.component').then(m => m.CustomerFormComponent) },
  { path: 'customers/:id', loadComponent: () => import('./features/customers/customer-detail/customer-detail.component').then(m => m.CustomerDetailComponent) },
  { path: 'customers/:id/edit', loadComponent: () => import('./features/customers/customer-form/customer-form.component').then(m => m.CustomerFormComponent) },
  { path: 'vehicles', loadComponent: () => import('./features/vehicles/vehicle-list/vehicle-list.component').then(m => m.VehicleListComponent) },
  { path: 'vehicles/new', loadComponent: () => import('./features/vehicles/vehicle-form/vehicle-form.component').then(m => m.VehicleFormComponent) },
  { path: 'vehicles/:id/edit', loadComponent: () => import('./features/vehicles/vehicle-form/vehicle-form.component').then(m => m.VehicleFormComponent) },
  { path: 'service-types', loadComponent: () => import('./features/service-types/service-type-list/service-type-list.component').then(m => m.ServiceTypeListComponent) },
  { path: 'service-types/new', loadComponent: () => import('./features/service-types/service-type-form/service-type-form.component').then(m => m.ServiceTypeFormComponent) },
  { path: 'service-types/:id/edit', loadComponent: () => import('./features/service-types/service-type-form/service-type-form.component').then(m => m.ServiceTypeFormComponent) },
  { path: 'service-orders', loadComponent: () => import('./features/service-orders/order-list/order-list.component').then(m => m.OrderListComponent) },
  { path: 'service-orders/new', loadComponent: () => import('./features/service-orders/order-form/order-form.component').then(m => m.OrderFormComponent) },
  { path: 'service-orders/:id', loadComponent: () => import('./features/service-orders/order-detail/order-detail.component').then(m => m.OrderDetailComponent) },
  { path: 'service-orders/:id/edit', loadComponent: () => import('./features/service-orders/order-form/order-form.component').then(m => m.OrderFormComponent) },
  { path: '**', redirectTo: 'dashboard' }
];
