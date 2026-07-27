import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { ServiceOrderService } from '../../../core/services/service-order.service';
import { ServiceOrder } from '../../../core/models/service-order.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { LoadingSpinnerComponent } from '../../../shared/components/loading-spinner/loading-spinner.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [CommonModule, RouterModule, PageHeaderComponent, LoadingSpinnerComponent, StatusBadgeComponent, ConfirmDialogComponent],
  templateUrl: './order-detail.component.html',
  styleUrls: ['./order-detail.component.css']
})
export class OrderDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private serviceOrderService = inject(ServiceOrderService);
  private notificationService = inject(NotificationService);
  private cdr = inject(ChangeDetectorRef);

  order: ServiceOrder | null = null;
  isLoading = true;
  
  showConfirmDialog = false;
  showStatusDialog = false;
  statusToUpdate: string | null = null;

  ngOnInit() {
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id) {
        this.loadOrder(+id);
      }
    });
  }

  loadOrder(id: number) {
    this.isLoading = true;
    this.serviceOrderService.getById(id).subscribe({
      next: (data) => {
        this.order = data;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.router.navigate(['/service-orders']);
        this.cdr.detectChanges();
      }
    });
  }

  confirmDelete() {
    this.showConfirmDialog = true;
  }

  handleDeleteConfirmed(confirmed: boolean) {
    this.showConfirmDialog = false;
    if (confirmed && this.order) {
      this.serviceOrderService.delete(this.order.id).subscribe({
        next: () => {
          this.notificationService.success('Order deleted successfully');
          this.router.navigate(['/service-orders']);
        }
      });
    }
  }

  confirmStatusUpdate(status: string) {
    this.statusToUpdate = status;
    this.showStatusDialog = true;
  }

  handleStatusConfirmed(confirmed: boolean) {
    this.showStatusDialog = false;
    if (confirmed && this.statusToUpdate && this.order) {
      this.serviceOrderService.updateStatus(this.order.id, { status: this.statusToUpdate }).subscribe({
        next: (updatedOrder) => {
          this.order = updatedOrder;
          this.notificationService.success('Order status updated');
          this.cdr.detectChanges();
        }
      });
    }
    this.statusToUpdate = null;
  }
}

