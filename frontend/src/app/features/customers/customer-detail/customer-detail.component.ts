import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { CustomerService } from '../../../core/services/customer.service';
import { Customer } from '../../../core/models/customer.model';
import { Vehicle } from '../../../core/models/vehicle.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-customer-detail',
  standalone: true,
  imports: [CommonModule, RouterModule, PageHeaderComponent, LoadingSpinnerComponent, ConfirmDialogComponent],
  templateUrl: './customer-detail.component.html',
  styleUrls: ['./customer-detail.component.css']
})
export class CustomerDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private customerService = inject(CustomerService);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  customer: Customer | null = null;
  vehicles: Vehicle[] = [];
  isLoading = true;
  showConfirmDialog = false;

  ngOnInit() {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.loadCustomer(+id);
      }
    });
  }

  loadCustomer(id: number) {
    this.isLoading = true;
    this.customerService.getById(id).subscribe({
      next: (customer) => {
        this.customer = customer;
        this.loadVehicles(id);
        this.cdr.detectChanges();
      },
      error: () => this.router.navigate(['/customers'])
    });
  }

  loadVehicles(id: number) {
    this.customerService.getVehicles(id).subscribe({
      next: (vehicles) => {
        this.vehicles = vehicles;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  confirmDelete() {
    this.showConfirmDialog = true;
  }

  handleDeleteConfirmed(confirmed: boolean) {
    this.showConfirmDialog = false;
    if (confirmed && this.customer) {
      this.customerService.delete(this.customer.id).subscribe({
        next: () => {
          this.notificationService.success('Customer deleted successfully');
          this.router.navigate(['/customers']);
        }
      });
    }
  }
}

